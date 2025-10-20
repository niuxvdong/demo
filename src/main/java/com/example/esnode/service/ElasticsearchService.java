package com.example.esnode.service;

import org.elasticsearch.action.support.WriteRequest.RefreshPolicy;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ElasticsearchService {
    private final ElasticsearchRestTemplate template;

    public ElasticsearchService(ElasticsearchRestTemplate template) {
        this.template = template;
    }

    public boolean createIndex(String index) {
        IndexOperations ops = template.indexOps(IndexCoordinates.of(index));
        if (!ops.exists()) {
            return ops.create();
        }
        return true;
    }

    public boolean deleteIndex(String index) {
        IndexOperations ops = template.indexOps(IndexCoordinates.of(index));
        if (ops.exists()) {
            return ops.delete();
        }
        return true;
    }

    public String indexDocument(String index, String id, Map<String, Object> doc) {
        IndexQuery iq = new IndexQueryBuilder()
                .withId(id)
                .withObject(doc)
                .withRefreshPolicy(RefreshPolicy.IMMEDIATE)
                .build();
        return template.index(iq, IndexCoordinates.of(index));
    }

    public List<Map<String, Object>> search(String index, String field, String queryString) {
        QueryBuilder qb;
        if (queryString == null || queryString.isEmpty()) {
            qb = QueryBuilders.matchAllQuery();
        } else {
            qb = QueryBuilders.matchQuery(field, queryString);
        }
        NativeSearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(qb)
                .withMaxResults(100)
                .build();
        SearchHits<Map> hits = template.search(query, Map.class, IndexCoordinates.of(index));
        List<Map<String, Object>> results = new ArrayList<>();
        for (SearchHit<Map> hit : hits) {
            Map<String, Object> map = hit.getContent();
            if (map == null) map = new HashMap<>();
            map.put("_id", hit.getId());
            results.add(map);
        }
        return results;
    }

    public boolean deleteDocument(String index, String id) {
        String deletedId = template.delete(id, IndexCoordinates.of(index));
        template.indexOps(IndexCoordinates.of(index)).refresh();
        return deletedId != null && !deletedId.isEmpty();
    }
}
