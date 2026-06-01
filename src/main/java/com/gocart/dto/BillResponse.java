package com.gocart.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BillResponse {
    private Long id;
    private String billNumber;
    private List<BillItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    private Double expectedWeight;
    private Double actualWeight;
    private Boolean weightVerified;
    private String status;
    private String qrCode;
    private String paymentStatus;
    private LocalDateTime createdAt;
}
