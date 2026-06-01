package com.gocart.repository;

import com.gocart.model.Bill;
import com.gocart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByBillNumber(String billNumber);
    List<Bill> findByUserOrderByCreatedAtDesc(User user);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b WHERE b.status = 'PAID'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b WHERE b.status = 'PAID' AND b.createdAt >= :startOfDay")
    BigDecimal getTodayRevenue(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COUNT(b) FROM Bill b WHERE b.status = 'PAID'")
    Long countPaidBills();

    @Query("SELECT COUNT(b) FROM Bill b WHERE b.status = 'PAID' AND b.createdAt >= :startOfDay")
    Long countTodayPaidBills(@Param("startOfDay") LocalDateTime startOfDay);
}
