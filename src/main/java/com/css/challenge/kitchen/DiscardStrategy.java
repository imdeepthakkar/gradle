package com.css.challenge.kitchen;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class DiscardStrategy {
    private final PriorityQueue<OrderWrapper> queue = new PriorityQueue<>(
            Comparator.comparingDouble(o -> o.getRemainingFreshness(Instant.now()))
    );

    public void update(List<OrderWrapper> shelfOrders) {
        queue.clear();
        queue.addAll(shelfOrders);
    }

    public OrderWrapper select() {
        return queue.peek();
    }
}

