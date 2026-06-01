package com.gocart.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRequest {
    @NotBlank private String name;
    @NotBlank private String barcode;
    @NotNull @DecimalMin("0.01") private BigDecimal price;
    @NotNull @DecimalMin("0.1") private Double weight;
    @NotNull @Min(0) private Integer stock;
    private String imageUrl;
    @NotBlank private String category;
    private String description;
    private Integer lowStockThreshold;
}
