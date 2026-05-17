package com.example.vectordatabases.model;

import java.util.List;

public record BulkLoadRequest(List<DocumentRequest> documents) {
}
