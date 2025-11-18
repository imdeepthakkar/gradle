package com.css.challenge.kitchen;

import com.css.challenge.client.Action;
import com.css.challenge.client.Order;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Kitchen {
    private final StorageUnit cooler = new Cooler();
    private final StorageUnit heater = new Heater();
    private final StorageUnit shelf = new Shelf();
    private final DiscardStrategy discardStrategy = new DiscardStrategy();
    private final List<Action> ledger;

    public Kitchen(List<Action> ledger) {
        this.ledger = ledger;
    }

    public synchronized void place(Order order) {
        Instant now = Instant.now();
        String idealTarget = mapTempToTarget(order.getTemp());
        OrderWrapper wrapper = new OrderWrapper(order, now, idealTarget);

        StorageUnit idealStorage = getStorageByTarget(idealTarget);
        if (idealStorage.add(wrapper)) {
            ledger.add(new Action(now, order.getId(), Action.PLACE, idealTarget));
            return;
        }

        wrapper.setCurrentStorage(Action.SHELF);
        if (shelf.add(wrapper)) {
            ledger.add(new Action(now, order.getId(), Action.PLACE, Action.SHELF));
            return;
        }

        // Try moving shelf orders to ideal storage
        for (OrderWrapper o : shelf.getAll()) {
            String moveTarget = mapTempToTarget(o.getTemp());
            StorageUnit moveStorage = getStorageByTarget(moveTarget);
            if (!moveStorage.isFull()) {
                shelf.remove(o.getId());
                o.setCurrentStorage(moveTarget);
                moveStorage.add(o);
                ledger.add(new Action(now, o.getId(), Action.MOVE, moveTarget));

                if (shelf.add(wrapper)) {
                    ledger.add(new Action(now, order.getId(), Action.PLACE, Action.SHELF));
                    return;
                }
            }
        }

        // Discard least fresh shelf order
        discardStrategy.update(shelf.getAll());
        OrderWrapper toDiscard = discardStrategy.select();
        if (toDiscard != null) {
            shelf.remove(toDiscard.getId());
            ledger.add(new Action(now, toDiscard.getId(), Action.DISCARD, Action.SHELF));
            shelf.add(wrapper);
            ledger.add(new Action(now, order.getId(), Action.PLACE, Action.SHELF));
        }
    }

    public synchronized void pickup(String orderId) {
        Instant now = Instant.now();
        for (StorageUnit unit : List.of(cooler, heater, shelf)) {
            OrderWrapper o = unit.get(orderId);
            if (o != null) {
                unit.remove(orderId);
                if (o.isExpired(now)) {
                    ledger.add(new Action(now, orderId, Action.DISCARD, o.getCurrentStorage()));
                } else {
                    ledger.add(new Action(now, orderId, Action.PICKUP, o.getCurrentStorage()));
                }
                return;
            }
        }
    }

    private String mapTempToTarget(String temp) {
        return switch (temp.toLowerCase()) {
            case "hot" -> Action.HEATER;
            case "cold" -> Action.COOLER;
            default -> Action.SHELF; // handles "room"
        };
    }

    private StorageUnit getStorageByTarget(String target) {
        return switch (target) {
            case Action.HEATER -> heater;
            case Action.COOLER -> cooler;
            case Action.SHELF -> shelf;
            default -> throw new IllegalArgumentException("Unknown storage target: " + target);
        };
    }
}