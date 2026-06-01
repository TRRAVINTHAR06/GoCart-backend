package com.gocart.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class CheckoutRequest {
    private String sessionId;
    private Double actualWeight;
}
