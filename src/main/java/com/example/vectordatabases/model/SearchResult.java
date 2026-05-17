package com.example.vectordatabases.model;

import java.util.Map;

public record SearchResult(
        String content,
        Map<String, Object> metadata,
        double similarityScore) {
}
