package com.gocart.service;

import com.gocart.dto.*;
import com.gocart.exception.*;
import com.gocart.model.*;
import com.gocart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final BillService billService;

    @Transactional
    public BillResponse processPayment(PaymentRequest request) {
        Bill bill = billRepository.findById(request.getBillId())
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + request.getBillId()));

        if (bill.getStatus() == Bill.BillStatus.PAID) {
            throw new BadRequestException("Bill is already paid.");
        }
        if (bill.getStatus() == Bill.BillStatus.WEIGHT_MISMATCH) {
            throw new BadRequestException("Cannot process payment. Weight mismatch detected. Please see staff.");
        }

        Payment.PaymentMethod method;
        try {
            method = Payment.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment method: " + request.getPaymentMethod());
        }

        Payment payment = Payment.builder()
                .transactionId(UUID.randomUUID().toString())
                .bill(bill).amount(bill.getTotalAmount())
                .paymentMethod(method).status(Payment.PaymentStatus.SUCCESS)
                .gatewayReference(request.getGatewayReference() != null
                        ? request.getGatewayReference() : "SIM-" + UUID.randomUUID().toString().substring(0, 8))
                .paidAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);
        bill.setPayment(payment);
        bill.setStatus(Bill.BillStatus.PAID);
        billRepository.save(bill);

        return billService.toResponse(bill);
    }
}
