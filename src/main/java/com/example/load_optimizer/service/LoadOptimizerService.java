package com.example.load_optimizer.service;

import com.example.load_optimizer.model.*;
import com.example.load_optimizer.optimizer.BitmaskOptimizer;
import com.example.load_optimizer.optimizer.SubsetResult;
import com.example.load_optimizer.util.CityNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoadOptimizerService {

    private final BitmaskOptimizer optimizer;
    private final ParetoFrontierService paretoService;

    /**
     * Main entry point to compute Pareto-optimal order combinations.
     */
    public OptimizeResponse optimize(OptimizeRequest request) {

        Truck truck = request.getTruck();
        List<Order> allOrders = request.getOrders();

        // 1. Remove orders with invalid pickup/delivery
        List<Order> validDateOrders = allOrders.stream()
                .filter(o -> o.getPickupDate() != null && o.getDeliveryDate() != null)
                .filter(o -> !o.getPickupDate().isAfter(o.getDeliveryDate()))
                .toList();

        if (validDateOrders.isEmpty()) {
            return emptyResponse(truck.getId());
        }

        // 2. Normalize route fields
        List<Order> normalized = normalizeCities(validDateOrders);

        // 3. Use first order as the "lane"
        Order base = normalized.get(0);
        String baseOrig = CityNormalizer.normalize(base.getOrigin());
        String baseDest = CityNormalizer.normalize(base.getDestination());

        // Keep only orders with same lane
        List<Order> laneFiltered = normalized.stream()
                .filter(o -> CityNormalizer.normalize(o.getOrigin()).equals(baseOrig))
                .filter(o -> CityNormalizer.normalize(o.getDestination()).equals(baseDest))
                .toList();

        if (laneFiltered.isEmpty()) {
            return emptyResponse(truck.getId());
        }

        // 4. If ANY hazmat exists, treat hazmat order as solo possibilities
        List<Order> hazmats = laneFiltered.stream()
                .filter(Order::isHazmat)
                .toList();

        List<SubsetResult> allResults;

        if (!hazmats.isEmpty()) {
            // hazmat rule: one hazmat order alone
            allResults = hazmats.stream()
                    .map(h -> new SubsetResult(
                            h.getPayoutCents(),
                            h.getWeightLbs(),
                            h.getVolumeCuft(),
                            List.of(h)))
                    .collect(Collectors.toList());
        } else {
            // normal case: full DP/bitmask search
            allResults = optimizer.generateValidSubsets(laneFiltered, truck);
        }

        if (allResults.isEmpty()) {
            return emptyResponse(truck.getId());
        }

        // 5. Build Pareto frontier
        var paretoSolutions = paretoService.computePareto(allResults, truck);

        // 6. Convert to final response
        return OptimizeResponse.builder()
                .truckId(truck.getId())
                .solutions(paretoSolutions)
                .build();
    }

    private OptimizeResponse emptyResponse(String truckId) {
        return OptimizeResponse.builder()
                .truckId(truckId)
                .solutions(List.of())
                .build();
    }

    /**
     * Normalize origin/destination fields.
     */
    private List<Order> normalizeCities(List<Order> orders) {
        return orders.stream().map(o -> {
            o.setOrigin(CityNormalizer.normalize(o.getOrigin()));
            o.setDestination(CityNormalizer.normalize(o.getDestination()));
            return o;
        }).toList();
    }
}
