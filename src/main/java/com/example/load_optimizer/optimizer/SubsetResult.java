package com.example.load_optimizer.optimizer;

import com.example.load_optimizer.model.Order;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SubsetResult {
    private long payout;
    private int totalWeight;
    private int totalVolume;
    private List<Order> orders;
}
