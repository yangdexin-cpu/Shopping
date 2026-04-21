package com.mall.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mall.demo.model.Category;
import com.mall.demo.model.Product;
import com.mall.demo.service.MockCatalogRepository;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final MockCatalogRepository catalog;

    public CatalogController(MockCatalogRepository catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return catalog.categories();
    }

    @GetMapping("/products/featured")
    public List<Product> featured() {
        return catalog.featured();
    }

    @GetMapping("/products/hot")
    public List<Product> hot(@RequestParam(defaultValue = "8") int limit) {
        return catalog.getHotProducts(limit);
    }

    @GetMapping("/products/{id}")
    public Product product(@PathVariable String id) {
        return catalog.product(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "商品不存在"));
    }

    @GetMapping("/products/{id}/recommendations")
    public List<Product> recommendations(
            @PathVariable String id,
            @RequestParam(required = false) String categoryId,
            @RequestParam(defaultValue = "6") int limit
    ) {
        return catalog.getRecommendations(id, categoryId, limit);
    }

    @GetMapping("/products")
    public List<Product> byCategory(@RequestParam(required = false) String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            return catalog.search("", null, null, null, null, null, null);
        }
        return catalog.productsByCategory(categoryId);
    }

    @GetMapping("/products/search")
    public List<Product> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Integer minPriceCents,
            @RequestParam(required = false) Integer maxPriceCents,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder
    ) {
        return catalog.search(q, categoryId, minPriceCents, maxPriceCents, tags, sortBy, sortOrder);
    }

    @GetMapping("/tags")
    public List<String> tags() {
        return catalog.getAllTags();
    }
}
