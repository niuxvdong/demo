package com.example.esnode.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.DeleteRequest;
import co.elastic.clients.elasticsearch.core.DeleteResponse;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;
import co.elastic.clients.elasticsearch.indices.DeleteIndexResponse;
import co.elastic.clients.json.JsonData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class ElasticsearchService {
    private final ElasticsearchClient esClient;
    private final ObjectMapper objectMapper;

    public ElasticsearchService(ElasticsearchClient esClient, ObjectMapper objectMapper) {
        this.esClient = esClient;
        this.objectMapper = objectMapper;
    }

    public boolean createIndex(String index) {
        try {
            CreateIndexResponse response = esClient.indices().create(CreateIndexRequest.of(c -> c.index(index)));
            return response.acknowledged();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deleteIndex(String index) {
        try {
            DeleteIndexResponse response = esClient.indices().delete(DeleteIndexRequest.of(d -> d.index(index)));
            return response.acknowledged();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String indexDocument(String index, String id, Map<String, Object> doc) {
        try {
            IndexResponse response = esClient.index(i -> i.index(index)
                    .id(id)
                    .document(doc)
                    .refresh(Refresh.True));
            return response.id();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Map<String, Object>> search(String index, String field, String queryString) {
        try {
            Query query;
            if (queryString == null || queryString.isEmpty()) {
                query = Query.of(q -> q.matchAll(m -> m));
            } else {
                query = Query.of(q -> q.match(m -> m.field(field).query(queryString)));
            }
            SearchResponse<JsonData> response = esClient.search(s -> s
                            .index(index)
                            .query(query)
                            .size(100),
                    JsonData.class);
            List<Map<String, Object>> results = new ArrayList<>();
            for (Hit<JsonData> hit : response.hits().hits()) {
                Map<String, Object> map = hit.source() != null ? hit.source().to(Map.class) : new HashMap<>();
                map.put("_id", hit.id());
                results.add(map);
            }
            return results;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deleteDocument(String index, String id) {
        try {
            DeleteResponse response = esClient.delete(DeleteRequest.of(d -> d.index(index).id(id)));
            return response.result().jsonValue().toLowerCase().contains("deleted");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
