package com.mall.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.mall.demo.dto.CartQtyRequest;
import com.mall.demo.dto.CartUpsertRequest;
import com.mall.demo.model.CartView;
import com.mall.demo.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartView get(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @RequestParam(required = false) String coupon,
            @RequestParam(required = false) String productIds
    ) {
        requireSession(sessionId);
        List<String> ids = parseProductIds(productIds);
        return cartService.view(sessionId.trim(), coupon, ids);
    }

    private List<String> parseProductIds(String productIds) {
        if (productIds == null || productIds.isBlank()) {
            return null;
        }
        return List.of(productIds.split(","))
                .stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    @PostMapping
    public CartView add(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @Valid @RequestBody CartUpsertRequest body
    ) {
        requireSession(sessionId);
        return cartService.add(sessionId.trim(), body.productId(), body.quantity());
    }

    @PatchMapping("/{productId}")
    public CartView patchQty(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String productId,
            @Valid @RequestBody CartQtyRequest body
    ) {
        requireSession(sessionId);
        return cartService.setQty(sessionId.trim(), productId, body.quantity());
    }

    @DeleteMapping("/{productId}")
    public CartView remove(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String productId
    ) {
        requireSession(sessionId);
        return cartService.remove(sessionId.trim(), productId);
    }

    @PostMapping("/batch-remove")
    public CartView batchRemove(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @RequestBody Map<String, List<String>> body
    ) {
        requireSession(sessionId);
        List<String> productIds = body.get("productIds");
        if (productIds == null || productIds.isEmpty()) {
            return cartService.view(sessionId.trim(), null);
        }
        return cartService.removeBatch(sessionId.trim(), productIds);
    }

    @DeleteMapping("/clear")
    public CartView clear(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId
    ) {
        requireSession(sessionId);
        return cartService.clear(sessionId.trim());
    }

    private static void requireSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少请求头 " + CartService.SESSION_HEADER);
        }
    }
}
