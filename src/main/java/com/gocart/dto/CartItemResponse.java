package com.gocart.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItemResponse {
    private Long itemId;
    private Long productId;
    private String productName;
    private String barcode;
    private String imageUrl;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private Double itemWeight;
}
