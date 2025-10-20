package com.example.esnode.controller;

import com.example.esnode.dto.IndexDocRequest;
import com.example.esnode.dto.SearchRequestDto;
import com.example.esnode.service.ElasticsearchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/es")
public class ElasticsearchController {

    private final ElasticsearchService esService;

    public ElasticsearchController(ElasticsearchService esService) {
        this.esService = esService;
    }

    @PostMapping("/index/{indexName}")
    public ResponseEntity<Boolean> createIndex(@PathVariable String indexName) {
        return ResponseEntity.ok(esService.createIndex(indexName));
    }

    @DeleteMapping("/index/{indexName}")
    public ResponseEntity<Boolean> deleteIndex(@PathVariable String indexName) {
        return ResponseEntity.ok(esService.deleteIndex(indexName));
    }

    @PostMapping("/doc")
    public ResponseEntity<String> indexDoc(@Valid @RequestBody IndexDocRequest request) {
        String id = esService.indexDocument(request.getIndexName(), request.getId(), request.getDocument());
        return ResponseEntity.ok(id);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> search(@RequestParam String indexName,
                                                            @RequestParam(required = false, defaultValue = "content") String field,
                                                            @RequestParam(name = "q", required = false) String query) {
        return ResponseEntity.ok(esService.search(indexName, field, query));
    }

    @DeleteMapping("/doc/{indexName}/{id}")
    public ResponseEntity<Boolean> deleteDoc(@PathVariable String indexName, @PathVariable String id) {
        return ResponseEntity.ok(esService.deleteDocument(indexName, id));
    }
}
