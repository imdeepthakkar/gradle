package com.css.challenge.kitchen;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Heater implements StorageUnit {
    private final Map<String, OrderWrapper> orders = new ConcurrentHashMap<>();
    private static final int CAPACITY = 6;

    @Override
    public boolean add(OrderWrapper order) {
        if (isFull()) return false;
        orders.put(order.getId(), order);
        return true;
    }

    @Override
    public boolean remove(String orderId) {
        return orders.remove(orderId) != null;
    }

    @Override
    public OrderWrapper get(String orderId) {
        return orders.get(orderId);
    }

    @Override
    public boolean isFull() {
        return orders.size() >= CAPACITY;
    }

    @Override
    public List<OrderWrapper> getAll() {
        return new ArrayList<>(orders.values());
    }
}