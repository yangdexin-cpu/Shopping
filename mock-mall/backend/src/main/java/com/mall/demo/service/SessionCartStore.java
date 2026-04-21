package com.mall.demo.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionCartStore {

    private final Map<String, Map<String, Integer>> sessionToProductQty = new ConcurrentHashMap<>();

    public Map<String, Integer> lines(String sessionId) {
        return sessionToProductQty.computeIfAbsent(sessionId, k -> new ConcurrentHashMap<>());
    }

    public void clear(String sessionId) {
        sessionToProductQty.remove(sessionId);
    }
}
