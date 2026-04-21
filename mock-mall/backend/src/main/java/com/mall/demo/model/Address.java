package com.mall.demo.model;

public record Address(
        String id,
        String receiverName,
        String phone,
        String province,
        String city,
        String district,
        String detail,
        boolean isDefault
) {
}
