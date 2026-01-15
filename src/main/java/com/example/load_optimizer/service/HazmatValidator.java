package com.example.load_optimizer.service;

import com.example.load_optimizer.model.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HazmatValidator {

    /** Checks if any hazmat order exists */
    public boolean containsHazmat(List<Order> orders) {
        return orders.stream().anyMatch(Order::isHazmat);
    }

    /**
     * Hazmat rule chosen:
     * - If a hazmat order exists, it must be the ONLY order.
     */
    public boolean isValidCombination(List<Order> orders) {
        long hazmatCount = orders.stream().filter(Order::isHazmat).count();
        if (hazmatCount == 0)
            return true;

        // If hazmatCount >= 1 → must be EXACTLY 1 order in the combination
        return orders.size() == 1 && hazmatCount == 1;
    }
}
