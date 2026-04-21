package com.mall.demo.model;

import java.util.List;

public record Product(
        String id,
        String name,
        String categoryId,
        int priceCents,
        Integer originalPriceCents,
        String image,
        List<String> tags,
        String summary,
        String detailHtml,
        double rating,
        int reviewCount,
        int monthlySales,
        int stock
) {
}
