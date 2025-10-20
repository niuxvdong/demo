package com.example.esnode.dto;

import jakarta.validation.constraints.NotBlank;

public class SearchRequestDto {
    @NotBlank
    private String indexName;

    private String field = "content";

    private String query;

    public String getIndexName() {
        return indexName;
    }

    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
