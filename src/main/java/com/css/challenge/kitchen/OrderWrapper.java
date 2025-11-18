package com.css.challenge.kitchen;

import com.css.challenge.client.Order;
import java.time.Duration;
import java.time.Instant;

public class OrderWrapper {
    private final Order order;
    private final Instant placedAt;
    private String currentStorage;

    public OrderWrapper(Order order, Instant placedAt, String currentStorage) {
        this.order = order;
        this.placedAt = placedAt;
        this.currentStorage = currentStorage;
    }

    public double getRemainingFreshness(Instant now) {
        long age = Duration.between(placedAt, now).getSeconds();
        double decayRate = currentStorage.equalsIgnoreCase(order.getTemp()) ? 1.0 : 2.0;
        return order.getFreshness() - (age * decayRate);
    }

    public boolean isExpired(Instant now) {
        return getRemainingFreshness(now) <= 0;
    }

    public String getId() {
        return order.getId();
    }

    public String getTemp() {
        return order.getTemp();
    }

    public String getCurrentStorage() {
        return currentStorage;
    }

    public void setCurrentStorage(String storage) {
        this.currentStorage = storage;
    }

    public Order getOrder() {
        return order;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }
}
