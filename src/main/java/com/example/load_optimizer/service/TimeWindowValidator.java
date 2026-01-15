package com.example.load_optimizer.service;

import com.example.load_optimizer.model.Order;
import com.example.load_optimizer.util.DateUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TimeWindowValidator {

    public boolean isValid(Order order) {
        return DateUtil.isValidWindow(order);
    }

    /** Ensures all selected orders do NOT overlap in time. */
    public boolean allNonOverlapping(List<Order> orders) {
        for (int i = 0; i < orders.size(); i++) {
            for (int j = i + 1; j < orders.size(); j++) {
                if (DateUtil.overlaps(orders.get(i), orders.get(j))) {
                    return false;
                }
            }
        }
        return true;
    }
}
