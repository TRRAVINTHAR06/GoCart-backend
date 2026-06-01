package com.gocart.service;

import com.gocart.dto.*;
import com.gocart.exception.*;
import com.gocart.model.*;
import com.gocart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final CartService cartService;
    private static final AtomicLong counter = new AtomicLong(1000);

    @Transactional
    public BillResponse generateBill(CheckoutRequest request) {
        Cart cart = cartService.checkoutCart(request.getSessionId());
        double expectedWeight = cart.getTotalWeight();
        Double actualWeight = request.getActualWeight();
        boolean weightVerified = true;

        if (actualWeight != null) {
            double tolerance = expectedWeight * 0.05; // 5% tolerance
            weightVerified = Math.abs(expectedWeight - actualWeight) <= tolerance;
        }

        BigDecimal subtotal = cart.getTotalAmount();
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.18)).setScale(2, RoundingMode.HALF_UP); // 18% GST
        BigDecimal total = subtotal.add(tax);

        Bill bill = Bill.builder()
                .billNumber(generateBillNumber())
                .user(cart.getUser()).guestSessionId(cart.getSessionId())
                .subtotal(subtotal).tax(tax).totalAmount(total)
                .expectedWeight(expectedWeight).actualWeight(actualWeight)
                .weightVerified(weightVerified)
                .status(weightVerified ? Bill.BillStatus.PENDING : Bill.BillStatus.WEIGHT_MISMATCH)
                .qrCode(UUID.randomUUID().toString())
                .build();

        for (CartItem ci : cart.getItems()) {
            BillItem bi = BillItem.builder().bill(bill)
                    .productName(ci.getProduct().getName()).productBarcode(ci.getProduct().getBarcode())
                    .quantity(ci.getQuantity()).unitPrice(ci.getUnitPrice())
                    .subtotal(ci.getSubtotal()).itemWeight(ci.getItemWeight()).build();
            bill.getItems().add(bi);
        }

        return toResponse(billRepository.save(bill));
    }
    public List<BillResponse> getAllBills() {
        return billRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BillResponse getBillById(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + id));
        return toResponse(bill);
    }
    

    public BillResponse markAsPaid(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));
        bill.setStatus(Bill.BillStatus.PAID);
        return toResponse(billRepository.save(bill));
    }

    private String generateBillNumber() {
        return "GC-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + counter.incrementAndGet();
    }

    public BillResponse toResponse(Bill bill) {
        List<BillItemResponse> items = bill.getItems().stream().map(bi ->
                BillItemResponse.builder().productName(bi.getProductName())
                        .productBarcode(bi.getProductBarcode()).quantity(bi.getQuantity())
                        .unitPrice(bi.getUnitPrice()).subtotal(bi.getSubtotal())
                        .itemWeight(bi.getItemWeight()).build()
        ).toList();

        String paymentStatus = bill.getPayment() != null ? bill.getPayment().getStatus().name() : "NOT_PAID";

        return BillResponse.builder().id(bill.getId()).billNumber(bill.getBillNumber())
                .items(items).subtotal(bill.getSubtotal()).tax(bill.getTax())
                .discount(bill.getDiscount()).totalAmount(bill.getTotalAmount())
                .expectedWeight(bill.getExpectedWeight()).actualWeight(bill.getActualWeight())
                .weightVerified(bill.getWeightVerified()).status(bill.getStatus().name())
                .qrCode(bill.getQrCode()).paymentStatus(paymentStatus)
                .createdAt(bill.getCreatedAt()).build();
    }
}
