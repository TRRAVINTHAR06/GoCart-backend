package com.gocart.service;

import com.gocart.dto.*;
import com.gocart.exception.*;
import com.gocart.model.*;
import com.gocart.repository.*;
import com.gocart.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getOrCreateCart(request.getSessionId());
        Product product = productRepository.findByBarcode(request.getBarcode())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.getBarcode()));
        if (product.getStock() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock. Available: " + product.getStock());
        }

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId())).findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQty = item.getQuantity() + request.getQuantity();
            if (product.getStock() < newQty) throw new BadRequestException("Insufficient stock for total quantity.");
            item.setQuantity(newQty);
            item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(newQty)));
            item.setItemWeight(product.getWeight() * newQty);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart).product(product).quantity(request.getQuantity())
                    .unitPrice(product.getPrice())
                    .subtotal(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())))
                    .itemWeight(product.getWeight() * request.getQuantity())
                    .build();
            cart.getItems().add(newItem);
        }

        recalculateCart(cart);
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(String barcode, String sessionId) {
        Cart cart = getOrCreateCart(sessionId);
        Product product = productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + barcode));
        cart.getItems().removeIf(i -> i.getProduct().getId().equals(product.getId()));
        recalculateCart(cart);
        return toResponse(cartRepository.save(cart));
    }

    public CartResponse getCart(String sessionId) {
        Cart cart = getOrCreateCart(sessionId);
        return toResponse(cart);
    }

    @Transactional
    public Cart checkoutCart(String sessionId) {
        Cart cart = getOrCreateCart(sessionId);
        if (cart.getItems().isEmpty()) throw new BadRequestException("Cart is empty.");
        cart.setStatus(Cart.CartStatus.CHECKED_OUT);
        return cartRepository.save(cart);
    }

    private Cart getOrCreateCart(String sessionId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetailsImpl userDetails) {
            User user = userRepository.findById(userDetails.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            return cartRepository.findByUserAndStatus(user, Cart.CartStatus.ACTIVE)
                    .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
        }
        if (sessionId == null || sessionId.isBlank()) throw new BadRequestException("Session ID required for guest.");
        return cartRepository.findBySessionIdAndStatus(sessionId, Cart.CartStatus.ACTIVE)
                .orElseGet(() -> cartRepository.save(Cart.builder().sessionId(sessionId).build()));
    }

    private void recalculateCart(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        double weight = 0.0;
        for (CartItem item : cart.getItems()) {
            total = total.add(item.getSubtotal());
            weight += item.getItemWeight();
        }
        cart.setTotalAmount(total);
        cart.setTotalWeight(weight);
    }

    public CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(i ->
                CartItemResponse.builder()
                        .itemId(i.getId()).productId(i.getProduct().getId())
                        .productName(i.getProduct().getName()).barcode(i.getProduct().getBarcode())
                        .imageUrl(i.getProduct().getImageUrl()).quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice()).subtotal(i.getSubtotal())
                        .itemWeight(i.getItemWeight()).build()
        ).toList();

        return CartResponse.builder().cartId(cart.getId()).items(items)
                .totalAmount(cart.getTotalAmount()).totalWeight(cart.getTotalWeight())
                .itemCount(items.size()).status(cart.getStatus().name()).build();
    }
}
