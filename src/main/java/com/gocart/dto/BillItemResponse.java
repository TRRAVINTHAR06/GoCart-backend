package com.gocart.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BillItemResponse {
    private String productName;
    private String productBarcode;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private Double itemWeight;
}
