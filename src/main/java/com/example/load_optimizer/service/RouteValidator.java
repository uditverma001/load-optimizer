package com.example.load_optimizer.service;

import com.example.load_optimizer.model.Order;
import com.example.load_optimizer.util.CityNormalizer;
import org.springframework.stereotype.Component;

@Component
public class RouteValidator {

    public boolean isCompatible(Order a, Order b) {
        String aOrig = CityNormalizer.normalize(a.getOrigin());
        String bOrig = CityNormalizer.normalize(b.getOrigin());
        String aDest = CityNormalizer.normalize(a.getDestination());
        String bDest = CityNormalizer.normalize(b.getDestination());

        return aOrig.equals(bOrig) && aDest.equals(bDest);
    }

    public boolean allCompatible(Order base, Order other) {
        return isCompatible(base, other);
    }
}
