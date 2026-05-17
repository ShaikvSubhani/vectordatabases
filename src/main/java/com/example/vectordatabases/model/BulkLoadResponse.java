package com.example.vectordatabases.model;

public record BulkLoadResponse(
        int documentsAdded,
        String message,
        String explanation) {
}
