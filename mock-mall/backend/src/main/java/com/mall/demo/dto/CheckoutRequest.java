package com.mall.demo.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CheckoutRequest(
        @NotBlank String receiverName,
        @NotBlank
        @Pattern(regexp = "^1\\d{10}$", message = "手机号需为11位且以1开头")
        String phone,
        @NotBlank String address,
        String couponCode,
        List<String> productIds
) {
}
