package com.gocart.controller;

import com.gocart.dto.*;
import com.gocart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @RequestParam(required = false) String sessionId) {
        return ResponseEntity.ok(ApiResponse.success("Cart fetched", cartService.getCart(sessionId)));
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(@Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", cartService.addItem(request)));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @RequestParam String barcode,
            @RequestParam(required = false) String sessionId) {
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", cartService.removeItem(barcode, sessionId)));
    }
}
