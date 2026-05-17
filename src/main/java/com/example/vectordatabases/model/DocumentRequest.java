package com.example.vectordatabases.model;

import java.util.Map;

public record DocumentRequest(
        String content,
        Map<String, Object> metadata) {
}