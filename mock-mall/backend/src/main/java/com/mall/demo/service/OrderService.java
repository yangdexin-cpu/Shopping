package com.mall.demo.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mall.demo.dto.CheckoutRequest;
import com.mall.demo.model.CartLine;
import com.mall.demo.model.OrderRecord;
import com.mall.demo.model.Product;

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
        List<CartLine> allLines = cartService.snapshot(sessionId);
        if (allLines.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "购物车为空");
        }

        List<CartLine> linesToCheckout;
        if (req.productIds() != null && !req.productIds().isEmpty()) {
            linesToCheckout = allLines.stream()
                    .filter(line -> req.productIds().contains(line.productId()))
                    .toList();
            if (linesToCheckout.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "选中的商品不存在或已被移除");
            }
        } else {
            linesToCheckout = allLines;
        }

        int subtotal = 0;
        List<OrderRecord.OrderLineView> orderLines = new ArrayList<>();
        List<String> productIdsToRemove = new ArrayList<>();

        for (CartLine line : linesToCheckout) {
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
            productIdsToRemove.add(p.id());
        }
        int discount = CartService.couponDiscount(subtotal, req.couponCode());
        int actualSubtotal = Math.max(0, subtotal - discount);
        int shipping = actualSubtotal >= CartService.FREE_SHIPPING_THRESHOLD ? 0 : CartService.SHIPPING_FEE;
        int payable = actualSubtotal + shipping;
        String id = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        OrderRecord order = new OrderRecord(
                id,
                Instant.now(),
                "已付款（演示）",
                payable,
                subtotal,
                discount,
                shipping,
                req.receiverName(),
                req.phone(),
                req.address(),
                req.couponCode(),
                orderLines
        );
        ordersBySession.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(0, order);
        if (req.productIds() != null && !req.productIds().isEmpty()) {
            cartService.removeBatch(sessionId, productIdsToRemove);
        } else {
            cartService.clear(sessionId);
        }
        return order;
    }

    public List<OrderRecord> list(String sessionId, String status) {
        List<OrderRecord> orders = List.copyOf(ordersBySession.getOrDefault(sessionId, List.of()));
        if (status == null || status.isBlank()) {
            return orders;
        }
        return orders.stream()
                .filter(o -> o.status().equals(status))
                .toList();
    }

    public OrderRecord get(String sessionId, String orderId) {
        return ordersBySession.getOrDefault(sessionId, List.of()).stream()
                .filter(o -> o.id().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
    }

    public synchronized void reorder(String sessionId, String orderId) {
        OrderRecord order = get(sessionId, orderId);
        for (OrderRecord.OrderLineView line : order.lines()) {
            Product p = catalog.product(line.productId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "商品已下架：" + line.name()));
            int currentQty = cartService.view(sessionId, null).lines().stream()
                    .filter(l -> l.productId().equals(line.productId()))
                    .mapToInt(l -> l.quantity())
                    .sum();
            int newQty = currentQty + line.quantity();
            if (newQty > p.stock()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "库存不足：" + p.name());
            }
            cartService.add(sessionId, line.productId(), line.quantity());
        }
    }

    public List<String> getStatuses() {
        return OrderRecord.ALL_STATUSES;
    }
}
