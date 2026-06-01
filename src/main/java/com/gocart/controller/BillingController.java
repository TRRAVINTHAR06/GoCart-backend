package com.gocart.controller;

import com.gocart.dto.*;
import com.gocart.service.BillService;
import com.gocart.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BillingController {

    private final BillService billService;
    private final PaymentService paymentService;

    @PostMapping("/cart/checkout")
    public ResponseEntity<ApiResponse<BillResponse>> checkout(@RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Bill generated", billService.generateBill(request)));
    }

    @GetMapping("/bills/{id}")
    public ResponseEntity<ApiResponse<BillResponse>> getBill(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Bill fetched", billService.getBillById(id)));
    }
    @GetMapping("/bills")
    public ResponseEntity<?> getAllBills() {
        return ResponseEntity.ok(
            ApiResponse.success(
                "Bills fetched",
                billService.getAllBills()
            )
        );
    }

    @PostMapping("/payment")
    public ResponseEntity<ApiResponse<BillResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment processed", paymentService.processPayment(request)));
    }
}
