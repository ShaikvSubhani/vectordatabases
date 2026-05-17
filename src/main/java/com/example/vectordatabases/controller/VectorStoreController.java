package com.example.vectordatabases.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.vectordatabases.model.BulkLoadRequest;
import com.example.vectordatabases.model.BulkLoadResponse;
import com.example.vectordatabases.model.SearchResponse;
import com.example.vectordatabases.model.SearchResult;

@RestController
@RequestMapping("/api/vector-store")
public class VectorStoreController {

    private final VectorStore vectorStore;

    public VectorStoreController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @GetMapping("/search")
    public SearchResponse semanticSearch(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "3") int limit) {

        // Perform semantic search and limit to top-K results
        List<Document> results = vectorStore.similaritySearch(query).stream()
                .limit(limit)
                .collect(Collectors.toList());

        // Convert to SearchResult objects with similarity scores
        List<SearchResult> searchResults = results.stream()
                .map(doc -> new SearchResult(
                        doc.getText(),
                        doc.getMetadata(),
                        getSimilarityScore(doc)))
                .collect(Collectors.toList());

        return new SearchResponse(
                query,
                limit,
                searchResults.size(),
                searchResults);
    }

    @PostMapping("/bulk-load")
    public BulkLoadResponse bulkLoadDocuments(@RequestBody BulkLoadRequest request) {
        // Convert DocumentRequest objects to Spring AI Document objects
        List<Document> documents = request.documents().stream()
                .map(docReq -> new Document(docReq.content(), docReq.metadata()))
                .collect(Collectors.toList());

        // Add documents to vector store (ETL Pattern)
        vectorStore.add(documents);

        // Prepare explanation
        String explanation = """
                Why we store Metadata alongside vectors:

                1. FILTERING: Query documents by category, author, date, etc.
                   Example: Find only 'tech' documents or documents from 'John'

                2. CONTEXT: Provide additional information when retrieving results
                   Example: Show document type, source, timestamp with search results

                3. BUSINESS LOGIC: Apply different rules based on metadata
                   Example: Prioritize recent documents, filter by user permissions

                4. ANALYTICS: Track document sources, categories, usage patterns
                   Example: "How many 'animal' vs 'tech' documents do we have?"

                5. HYBRID SEARCH: Combine vector similarity with metadata filters
                   Example: Find similar documents that are also in 'tech' category
                """;

        return new BulkLoadResponse(
                documents.size(),
                "Successfully added " + documents.size() + " documents to vector store",
                explanation);
    }

    @PostMapping("/load-sample-data")
    public BulkLoadResponse loadSampleData() {
        // Sample data as shown in the exercise
        List<Document> docs = List.of(
                new Document("Java is a compiled language", Map.of("type", "tech", "language", "Java")),
                new Document("A cat is a small feline", Map.of("type", "animal", "species", "feline")),
                new Document("Python is an interpreted language", Map.of("type", "tech", "language", "Python")),
                new Document("Dogs are loyal companions", Map.of("type", "animal", "species", "canine")),
                new Document("Spring Boot simplifies Java development", Map.of("type", "tech", "framework", "Spring")),
                new Document("Birds can fly in the sky", Map.of("type", "animal", "ability", "flight")));

        vectorStore.add(docs);

        String explanation = """
                Sample data loaded with metadata:

                Tech Documents (3):
                - Java: compiled language
                - Python: interpreted language
                - Spring Boot: Java framework

                Animal Documents (3):
                - Cat: small feline
                - Dog: loyal companion
                - Bird: can fly

                Each document has 'type' metadata for filtering!
                """;

        return new BulkLoadResponse(
                docs.size(),
                "Successfully loaded " + docs.size() + " sample documents",
                explanation);
    }

    @GetMapping("/info")
    public Map<String, String> getInfo() {
        return Map.of(
                "vectorStore", vectorStore.getClass().getSimpleName(),
                "status", "Ready",
                "description", "PGVector-backed vector store for semantic search");
    }

    private double getSimilarityScore(Document doc) {
        // Try to extract similarity score from metadata
        // PGVector stores this as "distance" - convert to similarity
        Object distance = doc.getMetadata().get("distance");
        if (distance instanceof Number) {
            // Convert distance to similarity (1 - distance for cosine)
            return 1.0 - ((Number) distance).doubleValue();
        }
        return 0.0;
    }
}
