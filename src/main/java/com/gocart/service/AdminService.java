package com.gocart.service;

import com.gocart.dto.*;
import com.gocart.exception.*;
import com.gocart.model.User;
import com.gocart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BillRepository billRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toUserResponse).toList();
    }

    @Transactional
    public UserResponse createEmployee(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered.");
        }
        User user = User.builder()
                .name(request.getName()).email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone()).role(User.Role.EMPLOYEE).build();
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setActive(!user.isActive());
        return toUserResponse(userRepository.save(user));
    }

    public AnalyticsResponse getAnalytics() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        return AnalyticsResponse.builder()
                .totalRevenue(billRepository.getTotalRevenue())
                .todayRevenue(billRepository.getTodayRevenue(startOfToday))
                .totalOrders(billRepository.countPaidBills())
                .todayOrders(billRepository.countTodayPaidBills(startOfToday))
                .totalProducts(productRepository.countByActiveTrue())
                .lowStockProducts((long) productRepository.findLowStockProducts().size())
                .totalCustomers(userRepository.countByRole(User.Role.CUSTOMER))
                .build();
    }

    private UserResponse toUserResponse(User u) {
        return UserResponse.builder().id(u.getId()).name(u.getName()).email(u.getEmail())
                .phone(u.getPhone()).role(u.getRole().name()).active(u.isActive())
                .createdAt(u.getCreatedAt()).build();
    }
}
