package com.example.load_optimizer.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OptimizeResponse {
    private String truckId;
    private List<ParetoSolution> solutions;
}
