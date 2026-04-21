package com.mall.demo.model;

import java.util.List;

public record CartView(
        List<CartLineView> lines,
        int subtotalCents,
        int discountCents,
        int shippingCents,
        int payableCents,
        int freeShippingThresholdCents,
        boolean freeShipping,
        int amountToFreeShippingCents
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
