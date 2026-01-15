package com.example.load_optimizer.util;

import com.example.load_optimizer.model.Order;

public class DateUtil {

    /**
     * Returns true if two orders have overlapping date windows.
     */
    public static boolean overlaps(Order a, Order b) {
        return !(a.getDeliveryDate().isBefore(b.getPickupDate()) ||
                b.getDeliveryDate().isBefore(a.getPickupDate()));
    }

    /**
     * Validates a single order's date window.
     */
    public static boolean isValidWindow(Order order) {
        return !order.getPickupDate().isAfter(order.getDeliveryDate());
    }
}
