package com.mall.demo.dto;

import jakarta.validation.constraints.Min;

public record CartQtyRequest(
        @Min(0) int quantity
) {
}
