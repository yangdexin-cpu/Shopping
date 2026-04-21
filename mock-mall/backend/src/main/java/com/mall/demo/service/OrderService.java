package com.mall.demo.service;

import com.mall.demo.dto.CheckoutRequest;
import com.mall.demo.model.CartLine;
import com.mall.demo.model.OrderRecord;
import com.mall.demo.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    private final MockCatalogRepository catalog;
    private final CartService cartService;

    private final Map<String, List<OrderRecord>> ordersBySession = new ConcurrentHashMap<>();

    public OrderService(MockCatalogRepository catalog, CartService cartService) {
        this.catalog = catalog;
        this.cartService = cartService;
    }

    public synchronized OrderRecord checkout(String sessionId, CheckoutRequest req) {
        List<CartLine> lines = cartService.snapshot(sessionId);
        if (lines.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "购物车为空");
        }
        int subtotal = 0;
        List<OrderRecord.OrderLineView> orderLines = new ArrayList<>();
        for (CartLine line : lines) {
            Product p = catalog.product(line.productId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "购物车存在无效商品"));
            if (line.quantity() > p.stock()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "库存不足：" + p.name());
            }
            int lt = p.priceCents() * line.quantity();
            subtotal += lt;
            orderLines.add(new OrderRecord.OrderLineView(
                    p.id(), p.name(), p.image(), p.priceCents(), line.quantity()
            ));
        }
        int discount = CartService.couponDiscount(subtotal, req.couponCode());
        int payable = Math.max(0, subtotal - discount);
        String id = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        OrderRecord order = new OrderRecord(
                id,
                Instant.now(),
                "已付款（演示）",
                payable,
                req.receiverName(),
                req.phone(),
                req.address(),
                orderLines
        );
        ordersBySession.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(0, order);
        cartService.clear(sessionId);
        return order;
    }

    public List<OrderRecord> list(String sessionId) {
        return List.copyOf(ordersBySession.getOrDefault(sessionId, List.of()));
    }

    public OrderRecord get(String sessionId, String orderId) {
        return ordersBySession.getOrDefault(sessionId, List.of()).stream()
                .filter(o -> o.id().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
    }
}
