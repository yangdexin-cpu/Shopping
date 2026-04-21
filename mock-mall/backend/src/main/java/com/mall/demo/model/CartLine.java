package com.mall.demo.model;

public record CartLine(
        String productId,
        int quantity
) {
}
