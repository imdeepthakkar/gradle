package com.css.challenge.kitchen;

import java.util.List;

public interface StorageUnit {
    boolean add(OrderWrapper order);
    boolean remove(String orderId);
    OrderWrapper get(String orderId);
    boolean isFull();
    List<OrderWrapper> getAll();
}
