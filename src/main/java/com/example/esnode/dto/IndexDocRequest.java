package com.example.esnode.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public class IndexDocRequest {
    @NotBlank
    private String indexName;

    private String id;

    private Map<String, Object> document;

    public String getIndexName() {
        return indexName;
    }

    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Map<String, Object> getDocument() {
        return document;
    }

    public void setDocument(Map<String, Object> document) {
        this.document = document;
    }
}
