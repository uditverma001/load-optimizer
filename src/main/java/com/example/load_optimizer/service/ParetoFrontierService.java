package com.example.load_optimizer.service;

import com.example.load_optimizer.model.ParetoSolution;
import com.example.load_optimizer.model.Truck;
import com.example.load_optimizer.optimizer.SubsetResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ParetoFrontierService {

    /**
     * Compute all Pareto-optimal solutions.
     */
    public List<ParetoSolution> computePareto(List<SubsetResult> subsets, Truck truck) {

        List<ParetoSolution> frontier = new ArrayList<>();

        for (SubsetResult a : subsets) {
            boolean dominated = false;

            for (SubsetResult b : subsets) {
                if (dominates(b, a, truck)) {
                    dominated = true;
                    break;
                }
            }

            if (!dominated) {
                frontier.add(toParetoSolution(a, truck));
            }
        }

        return frontier;
    }

    /** Returns true if b dominates a */
    private boolean dominates(SubsetResult b, SubsetResult a, Truck truck) {

        boolean betterOrEqual = b.getPayout() >= a.getPayout() &&
                b.getTotalWeight() <= truck.getMaxWeightLbs() &&
                b.getTotalVolume() <= truck.getMaxVolumeCuft();

        boolean strictlyBetter = b.getPayout() > a.getPayout() ||
                utilization(b.getTotalWeight(), truck.getMaxWeightLbs()) > utilization(a.getTotalWeight(),
                        truck.getMaxWeightLbs())
                ||
                utilization(b.getTotalVolume(), truck.getMaxVolumeCuft()) > utilization(a.getTotalVolume(),
                        truck.getMaxVolumeCuft());

        return betterOrEqual && strictlyBetter;
    }

    private double utilization(int used, int max) {
        return (max == 0) ? 0 : (used * 100.0 / max);
    }

    private ParetoSolution toParetoSolution(SubsetResult r, Truck truck) {
        return ParetoSolution.builder()
                .selectedOrderIds(
                        r.getOrders().stream().map(o -> o.getId()).toList())
                .totalPayoutCents(r.getPayout())
                .totalWeightLbs(r.getTotalWeight())
                .totalVolumeCuft(r.getTotalVolume())
                .utilizationWeightPercent(
                        utilization(r.getTotalWeight(), truck.getMaxWeightLbs()))
                .utilizationVolumePercent(
                        utilization(r.getTotalVolume(), truck.getMaxVolumeCuft()))
                .build();
    }
}
