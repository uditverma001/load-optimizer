package com.example.load_optimizer.controller;

import com.example.load_optimizer.model.OptimizeRequest;
import com.example.load_optimizer.model.OptimizeResponse;
import com.example.load_optimizer.service.LoadOptimizerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/optimize")
@RequiredArgsConstructor
public class LoadOptimizerController {

    private final LoadOptimizerService optimizerService;

    /**
     * POST /optimize
     * Accepts OptimizeRequest json and returns Pareto-optimal load combinations.
     */
    @PostMapping
    public ResponseEntity<OptimizeResponse> optimize(@RequestBody OptimizeRequest request) {
        OptimizeResponse response = optimizerService.optimize(request);
        return ResponseEntity.ok(response);
    }
}
