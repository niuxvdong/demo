package com.example.esnode.service;

import com.example.esnode.model.FileInfo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class FileMetadataService {
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    public static final String KEY_FILE_META_PREFIX = "file:meta:";

    public FileMetadataService(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public void save(FileInfo info) {
        try {
            String json = mapper.writeValueAsString(info);
            redis.opsForValue().set(KEY_FILE_META_PREFIX + info.getId(), json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize file info", e);
        }
    }

    public FileInfo get(String id) {
        String json = redis.opsForValue().get(KEY_FILE_META_PREFIX + id);
        if (json == null) return null;
        try {
            return mapper.readValue(json, FileInfo.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    public void delete(String id) {
        redis.delete(KEY_FILE_META_PREFIX + id);
    }
}
