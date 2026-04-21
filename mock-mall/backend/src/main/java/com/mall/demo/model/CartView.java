package com.mall.demo.model;

import java.util.List;

public record CartView(
        List<CartLineView> lines,
        int subtotalCents,
        int discountCents,
        int payableCents
) {
    public record CartLineView(
            String productId,
            String name,
            String image,
            int unitPriceCents,
            int quantity,
            int lineTotalCents,
            int stock
    ) {
    }
}
