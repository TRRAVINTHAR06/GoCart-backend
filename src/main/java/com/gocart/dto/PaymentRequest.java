package com.gocart.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class PaymentRequest {
    @NotNull private Long billId;
    @NotBlank private String paymentMethod;
    private String gatewayReference;
}
