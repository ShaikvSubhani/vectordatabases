package com.example.vectordatabases.controller;

import com.example.vectordatabases.model.SearchResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import com.example.vectordatabases.model.SearchResult;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/filtered-search")
public class FilteredSearchController {

    private final VectorStore vectorStore;

    public FilteredSearchController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @GetMapping("/by-type")
    public SearchResponse searchByType(
            @RequestParam("q") String query,
            @RequestParam("type") String type,
            @RequestParam(value = "limit", defaultValue = "3") int limit) {

        // Step 1: Perform semantic search
        List<Document> allResults = vectorStore.similaritySearch(query);

        // Step 2: Filter by metadata (type == 'tech' or 'animal')
        List<Document> filteredResults = allResults.stream()
                .filter(doc -> type.equals(doc.getMetadata().get("type")))
                .limit(limit)
                .collect(Collectors.toList());

        // Step 3: Convert to SearchResult objects
        List<SearchResult> searchResults = filteredResults.stream()
                .map(doc -> new SearchResult(
                        doc.getText(),
                        doc.getMetadata(),
                        getSimilarityScore(doc)))
                .collect(Collectors.toList());

        return new SearchResponse(
                query + " (filtered by type=" + type + ")",
                limit,
                searchResults.size(),
                searchResults);
    }

    @GetMapping("/tech-only")
    public SearchResponse searchTechOnly(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "3") int limit) {

        // Hybrid search: Semantic + Metadata filter for 'tech' only
        List<Document> allResults = vectorStore.similaritySearch(query);

        List<Document> techResults = allResults.stream()
                .filter(doc -> "tech".equals(doc.getMetadata().get("type")))
                .limit(limit)
                .collect(Collectors.toList());

        List<SearchResult> searchResults = techResults.stream()
                .map(doc -> new SearchResult(
                        doc.getText(),
                        doc.getMetadata(),
                        getSimilarityScore(doc)))
                .collect(Collectors.toList());

        return new SearchResponse(
                query + " (tech documents only)",
                limit,
                searchResults.size(),
                searchResults);
    }

    @GetMapping("/animal-only")
    public SearchResponse searchAnimalOnly(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "3") int limit) {

        // Hybrid search: Semantic + Metadata filter for 'animal' only
        List<Document> allResults = vectorStore.similaritySearch(query);

        List<Document> animalResults = allResults.stream()
                .filter(doc -> "animal".equals(doc.getMetadata().get("type")))
                .limit(limit)
                .collect(Collectors.toList());

        List<SearchResult> searchResults = animalResults.stream()
                .map(doc -> new SearchResult(
                        doc.getText(),
                        doc.getMetadata(),
                        getSimilarityScore(doc)))
                .collect(Collectors.toList());

        return new SearchResponse(
                query + " (animal documents only)",
                limit,
                searchResults.size(),
                searchResults);
    }

    @GetMapping("/compare")
    public ComparisonResponse compareFiltered(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "3") int limit) {

        // Perform search without filter
        List<Document> allResults = vectorStore.similaritySearch(query).stream()
                .limit(limit)
                .collect(Collectors.toList());

        // Filter for tech only
        List<Document> techResults = vectorStore.similaritySearch(query).stream()
                .filter(doc -> "tech".equals(doc.getMetadata().get("type")))
                .limit(limit)
                .collect(Collectors.toList());

        // Filter for animal only
        List<Document> animalResults = vectorStore.similaritySearch(query).stream()
                .filter(doc -> "animal".equals(doc.getMetadata().get("type")))
                .limit(limit)
                .collect(Collectors.toList());

        return new ComparisonResponse(
                query,
                toSearchResults(allResults),
                toSearchResults(techResults),
                toSearchResults(animalResults));
    }

    private List<SearchResult> toSearchResults(List<Document> documents) {
        return documents.stream()
                .map(doc -> new SearchResult(
                        doc.getText(),
                        doc.getMetadata(),
                        getSimilarityScore(doc)))
                .collect(Collectors.toList());
    }

    private double getSimilarityScore(Document doc) {
        Object distance = doc.getMetadata().get("distance");
        if (distance instanceof Number) {
            return 1.0 - ((Number) distance).doubleValue();
        }
        return 0.0;
    }

    // Inner record for comparison response
    public record ComparisonResponse(
            String query,
            List<SearchResult> unfiltered,
            List<SearchResult> techOnly,
            List<SearchResult> animalOnly) {
    }

}
