package com.mall.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.mall.demo.dto.CheckoutRequest;
import com.mall.demo.model.OrderRecord;
import com.mall.demo.service.CartService;
import com.mall.demo.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderRecord checkout(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @Valid @RequestBody CheckoutRequest body
    ) {
        requireSession(sessionId);
        return orderService.checkout(sessionId.trim(), body);
    }

    @GetMapping
    public List<OrderRecord> list(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @RequestParam(required = false) String status
    ) {
        requireSession(sessionId);
        return orderService.list(sessionId.trim(), status);
    }

    @GetMapping("/statuses")
    public List<String> statuses() {
        return orderService.getStatuses();
    }

    @GetMapping("/{id}")
    public OrderRecord get(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String id
    ) {
        requireSession(sessionId);
        return orderService.get(sessionId.trim(), id);
    }

    @PostMapping("/{id}/reorder")
    public Map<String, String> reorder(
            @RequestHeader(CartService.SESSION_HEADER) String sessionId,
            @PathVariable String id
    ) {
        requireSession(sessionId);
        orderService.reorder(sessionId.trim(), id);
        return Map.of("message", "已加入购物车");
    }

    private static void requireSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少请求头 " + CartService.SESSION_HEADER);
        }
    }
}
