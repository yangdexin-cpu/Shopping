package com.mall.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CartUpsertRequest(
        @NotBlank String productId,
        @Min(1) int quantity
) {
}
