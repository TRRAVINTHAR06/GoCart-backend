package com.gocart.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {
    @NotBlank(message = "Name is required") private String name;
    @NotBlank @Email(message = "Invalid email") private String email;
    @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") private String password;
    @NotBlank(message = "Phone is required") private String phone;
}
