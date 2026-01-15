package com.example.load_optimizer.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ParetoSolution {
    private List<String> selectedOrderIds;
    private long totalPayoutCents;
    private int totalWeightLbs;
    private int totalVolumeCuft;
    private double utilizationWeightPercent;
    private double utilizationVolumePercent;
}
