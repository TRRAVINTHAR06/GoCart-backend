package com.gocart.repository;

import com.gocart.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByBarcode(String barcode);
    boolean existsByBarcode(String barcode);
    List<Product> findByCategory(String category);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByActiveTrue();

    @Query("SELECT p FROM Product p WHERE p.stock <= p.lowStockThreshold AND p.active = true")
    List<Product> findLowStockProducts();

    long countByActiveTrue();
}
