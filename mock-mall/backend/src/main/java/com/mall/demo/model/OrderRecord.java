package com.mall.demo.model;

import java.time.Instant;
import java.util.List;

public record OrderRecord(
        String id,
        Instant createdAt,
        String status,
        int totalCents,
        int subtotalCents,
        int discountCents,
        int shippingCents,
        String receiverName,
        String phone,
        String address,
        String couponCode,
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

    public static List<String> ALL_STATUSES = List.of(
            "待付款", "已付款（演示）", "待发货", "已发货", "已完成", "已取消"
    );
}
