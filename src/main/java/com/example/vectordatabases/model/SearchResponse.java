package com.example.vectordatabases.model;


import java.util.List;

public record SearchResponse(
        String query,
        int topK,
        int resultsFound,
        List<SearchResult> results) {
}
