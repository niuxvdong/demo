package com.example.esnode.service;

import com.example.esnode.dto.NodeHeartbeatRequest;
import com.example.esnode.model.NodeInfo;
import com.example.esnode.model.NodeStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NodeRegistryService {
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public static final String KEY_NODE_PREFIX = "node:"; // node:<id> -> JSON
    public static final String ZSET_ACTIVE = "nodes:active"; // sorted by lastHeartbeat epoch milli
    public static final String KEY_RR_COUNTER = "nodes:rr:counter";

    private final long heartbeatTtlSeconds;

    public NodeRegistryService(StringRedisTemplate redis,
                               ObjectMapper objectMapper,
                               @Value("${app.nodes.heartbeat-ttl-seconds:45}") long heartbeatTtlSeconds) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.heartbeatTtlSeconds = heartbeatTtlSeconds;
    }

    public NodeInfo upsertHeartbeat(NodeHeartbeatRequest req) {
        NodeInfo info = new NodeInfo();
        info.setId(req.getNodeId());
        info.setHost(req.getHost());
        info.setPort(req.getPort());
        info.setCpuLoad(clamp01(req.getCpuLoad()));
        info.setMemLoad(clamp01(req.getMemLoad()));
        info.setLoadAvg(Math.max(0.0, req.getLoadAvg()));
        info.setBaseWeight(req.getBaseWeight());
        info.setEffectiveWeight(computeEffectiveWeight(req.getBaseWeight(), info.getCpuLoad(), info.getMemLoad()));
        info.setLastHeartbeatEpochMillis(Instant.now().toEpochMilli());
        info.setStatus(NodeStatus.UP);
        info.setMetadata(req.getMetadata());

        String key = KEY_NODE_PREFIX + info.getId();
        String json;
        try {
            json = objectMapper.writeValueAsString(info);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize node info", e);
        }
        redis.opsForValue().set(key, json, Duration.ofSeconds(heartbeatTtlSeconds));
        // Add/update zset with current timestamp
        redis.opsForZSet().add(ZSET_ACTIVE, info.getId(), info.getLastHeartbeatEpochMillis());
        // Also prune stale entries from zset
        long cutoff = Instant.now().minusSeconds(heartbeatTtlSeconds).toEpochMilli();
        redis.opsForZSet().removeRangeByScore(ZSET_ACTIVE, 0, cutoff);
        return info;
    }

    public List<NodeInfo> getActiveNodes() {
        long cutoff = Instant.now().minusSeconds(heartbeatTtlSeconds).toEpochMilli();
        Set<String> activeIds = redis.opsForZSet().rangeByScore(ZSET_ACTIVE, cutoff, Double.POSITIVE_INFINITY);
        if (activeIds == null || activeIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<NodeInfo> nodes = new ArrayList<>(activeIds.size());
        for (String id : activeIds) {
            String json = redis.opsForValue().get(KEY_NODE_PREFIX + id);
            if (json == null) {
                continue;
            }
            try {
                NodeInfo info = objectMapper.readValue(json, NodeInfo.class);
                nodes.add(info);
            } catch (JsonProcessingException e) {
                // skip malformed entries
            }
        }
        // ensure only UP nodes and sort by id for deterministic order
        return nodes.stream()
                .filter(n -> n.getStatus() == NodeStatus.UP)
                .sorted(Comparator.comparing(NodeInfo::getId))
                .collect(Collectors.toList());
    }

    public NodeInfo getNodeById(String id) {
        String json = redis.opsForValue().get(KEY_NODE_PREFIX + id);
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, NodeInfo.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    public long getNextRoundRobinIndex(int modulo) {
        if (modulo <= 0) return -1;
        Long val = redis.opsForValue().increment(KEY_RR_COUNTER);
        if (val == null) val = 1L;
        return (val - 1) % modulo;
    }

    public static double computeEffectiveWeight(double baseWeight, double cpuLoad, double memLoad) {
        double normLoad = clamp01((cpuLoad + memLoad) / 2.0);
        double capacity = 1.0 - normLoad; // higher when less loaded
        double effective = baseWeight * (0.2 + 0.8 * capacity); // keep some base weight at high load
        // avoid zero weight
        return Math.max(0.0001, effective);
    }

    private static double clamp01(double v) {
        if (v < 0.0) return 0.0;
        if (v > 1.0) return 1.0;
        return v;
    }
}
