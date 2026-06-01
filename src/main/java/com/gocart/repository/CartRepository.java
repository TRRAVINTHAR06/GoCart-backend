package com.gocart.repository;

import com.gocart.model.Cart;
import com.gocart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserAndStatus(User user, Cart.CartStatus status);
    Optional<Cart> findBySessionIdAndStatus(String sessionId, Cart.CartStatus status);
}
