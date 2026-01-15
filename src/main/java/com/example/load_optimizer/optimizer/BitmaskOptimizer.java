package com.example.load_optimizer.optimizer;

import com.example.load_optimizer.model.Order;
import com.example.load_optimizer.model.Truck;
import com.example.load_optimizer.service.HazmatValidator;
import com.example.load_optimizer.service.RouteValidator;
import com.example.load_optimizer.service.TimeWindowValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BitmaskOptimizer {

    private final RouteValidator routeValidator;
    private final TimeWindowValidator timeValidator;
    private final HazmatValidator hazmatValidator;

    /**
     * Returns all VALID subsets that meet all constraints.
     */
    public List<SubsetResult> generateValidSubsets(List<Order> orders, Truck truck) {

        int n = orders.size();
        int maxMask = 1 << n;

        List<SubsetResult> results = new ArrayList<>();

        // Pre-cache for speed
        Order baseRouteOrder = orders.get(0);

        for (int mask = 1; mask < maxMask; mask++) {

            long payout = 0;
            int weight = 0;
            int volume = 0;

            List<Order> selected = new ArrayList<>();

            boolean isValid = true;

            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {

                    Order o = orders.get(i);

                    // Check individual validity
                    if (!timeValidator.isValid(o)) {
                        isValid = false;
                        break;
                    }

                    // Route compatibility (always compare to first order)
                    if (!routeValidator.isCompatible(baseRouteOrder, o)) {
                        isValid = false;
                        break;
                    }

                    selected.add(o);

                    weight += o.getWeightLbs();
                    if (weight > truck.getMaxWeightLbs()) {
                        isValid = false;
                        break;
                    }

                    volume += o.getVolumeCuft();
                    if (volume > truck.getMaxVolumeCuft()) {
                        isValid = false;
                        break;
                    }

                    payout += o.getPayoutCents();
                }
            }

            if (!isValid)
                continue;

            // Hazmat rule: hazmat → only that single order allowed
            if (!hazmatValidator.isValidCombination(selected)) {
                continue;
            }

            // Time window conflicts must not overlap
            if (!timeValidator.allNonOverlapping(selected)) {
                continue;
            }

            results.add(new SubsetResult(payout, weight, volume, selected));
        }

        return results;
    }
}
