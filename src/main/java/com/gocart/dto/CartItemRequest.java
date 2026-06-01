package com.gocart.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class CartItemRequest {
    @NotBlank private String barcode;
    @NotNull @Min(1) private Integer quantity;
    private String sessionId;
}
