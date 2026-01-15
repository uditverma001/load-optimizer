package com.example.load_optimizer.util;

import java.util.HashMap;
import java.util.Map;

public class CityNormalizer {

    private static final Map<String, String> STANDARD_MAP = new HashMap<>();

    static {
        STANDARD_MAP.put("la", "los angeles");
        STANDARD_MAP.put("l.a.", "los angeles");
        STANDARD_MAP.put("losangeles", "los angeles");

        STANDARD_MAP.put("nyc", "new york");
        STANDARD_MAP.put("newyork", "new york");
        STANDARD_MAP.put("new york city", "new york");

        STANDARD_MAP.put("sf", "san francisco");
        STANDARD_MAP.put("sfo", "san francisco");
        STANDARD_MAP.put("sanfrancisco", "san francisco");

        STANDARD_MAP.put("dfw", "dallas");
        STANDARD_MAP.put("dallasfortworth", "dallas");
        STANDARD_MAP.put("dallas-fort-worth", "dallas");
        STANDARD_MAP.put("fortworth", "dallas");
    }

    /** Normalizes city name for consistent comparison. */
    public static String normalize(String raw) {
        if (raw == null)
            return "";

        // Remove punctuation & spaces
        String cleaned = raw.toLowerCase().trim()
                .replace(",", "")
                .replace(".", "")
                .replace("-", "")
                .replace("  ", " ");

        if (STANDARD_MAP.containsKey(cleaned)) {
            return STANDARD_MAP.get(cleaned);
        }

        return cleaned;
    }
}
