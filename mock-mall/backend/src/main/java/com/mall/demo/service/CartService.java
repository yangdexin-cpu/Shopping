package com.mall.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mall.demo.model.CartLine;
import com.mall.demo.model.CartView;
import com.mall.demo.model.Product;

@Service
public class CartService {

    public static final String SESSION_HEADER = "X-Mall-Session";
    public static final int FREE_SHIPPING_THRESHOLD = 9900;
    public static final int SHIPPING_FEE = 1000;

    private final MockCatalogRepository catalog;
    private final SessionCartStore store;

    public CartService(MockCatalogRepository catalog, SessionCartStore store) {
        this.catalog = catalog;
        this.store = store;
    }

    public CartView view(String sessionId, String couponCode, List<String> productIds) {
        Map<String, Integer> lines = store.lines(sessionId);
        List<CartView.CartLineView> views = new ArrayList<>();
        int subtotal = 0;
        for (Map.Entry<String, Integer> e : lines.entrySet()) {
            if (productIds != null && !productIds.isEmpty() && !productIds.contains(e.getKey())) {
                continue;
            }
            Product p = catalog.product(e.getKey())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "购物车存在无效商品"));
            int qty = e.getValue();
            int line = p.priceCents() * qty;
            subtotal += line;
            views.add(new CartView.CartLineView(
                    p.id(), p.name(), p.image(), p.priceCents(), qty, line, p.stock()
            ));
        }
        int discount = couponDiscount(subtotal, couponCode);
        int actualSubtotal = Math.max(0, subtotal - discount);
        int shipping = actualSubtotal >= FREE_SHIPPING_THRESHOLD ? 0 : SHIPPING_FEE;
        int payable = actualSubtotal + shipping;
        boolean freeShipping = actualSubtotal >= FREE_SHIPPING_THRESHOLD;
        int amountToFreeShipping = freeShipping ? 0 : FREE_SHIPPING_THRESHOLD - actualSubtotal;

        return new CartView(views, subtotal, discount, shipping, payable,
                FREE_SHIPPING_THRESHOLD, freeShipping, amountToFreeShipping);
    }

    public CartView view(String sessionId, String couponCode) {
        return view(sessionId, couponCode, null);
    }

    public CartView add(String sessionId, String productId, int quantity) {
        Product p = catalog.product(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在"));
        Map<String, Integer> lines = store.lines(sessionId);
        int next = lines.getOrDefault(productId, 0) + quantity;
        if (next > p.stock()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "超过库存上限");
        }
        lines.put(productId, next);
        return view(sessionId, null);
    }

    public CartView setQty(String sessionId, String productId, int quantity) {
        Product p = catalog.product(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在"));
        Map<String, Integer> lines = store.lines(sessionId);
        if (quantity <= 0) {
            lines.remove(productId);
            return view(sessionId, null);
        }
        if (quantity > p.stock()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "超过库存上限");
        }
        lines.put(productId, quantity);
        return view(sessionId, null);
    }

    public CartView remove(String sessionId, String productId) {
        store.lines(sessionId).remove(productId);
        return view(sessionId, null);
    }

    public CartView removeBatch(String sessionId, List<String> productIds) {
        Map<String, Integer> lines = store.lines(sessionId);
        for (String productId : productIds) {
            lines.remove(productId);
        }
        return view(sessionId, null);
    }

    public CartView clear(String sessionId) {
        store.clear(sessionId);
        return view(sessionId, null);
    }

    public List<CartLine> snapshot(String sessionId) {
        Map<String, Integer> lines = store.lines(sessionId);
        List<CartLine> out = new ArrayList<>();
        lines.forEach((pid, qty) -> out.add(new CartLine(pid, qty)));
        return out;
    }

    /**
     * 演示优惠券：MALL-88 减 8800 分（88 元），满 200 元可用
     */
    public static int couponDiscount(int subtotalCents, String couponCode) {
        if (couponCode == null || couponCode.isBlank()) {
            return 0;
        }
        if ("MALL-88".equalsIgnoreCase(couponCode.trim()) && subtotalCents >= 20000) {
            return Math.min(8800, subtotalCents);
        }
        return 0;
    }
}
