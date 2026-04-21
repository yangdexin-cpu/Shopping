package com.mall.demo.model;

import java.time.Instant;
import java.util.List;

public record OrderRecord(
        String id,
        Instant createdAt,
        String status,
        int totalCents,
        String receiverName,
        String phone,
        String address,
        List<OrderLineView> lines
) {
    public record OrderLineView(
            String productId,
            String name,
            String image,
            int unitPriceCents,
            int quantity
    ) {
    }
}
