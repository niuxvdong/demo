package com.example.esnode.model;

import java.time.Instant;
import java.util.Map;

public class NodeInfo {
    private String id;
    private String host;
    private int port;

    // Load metrics are normalized 0.0 to 1.0 where 1.0 means fully utilized
    private double cpuLoad;
    private double memLoad;
    private double loadAvg;

    private double baseWeight; // static weight configured for the node
    private double effectiveWeight; // computed using baseWeight and live metrics

    private long lastHeartbeatEpochMillis;
    private NodeStatus status = NodeStatus.UP;

    private Map<String, String> metadata;

    public NodeInfo() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public double getCpuLoad() {
        return cpuLoad;
    }

    public void setCpuLoad(double cpuLoad) {
        this.cpuLoad = cpuLoad;
    }

    public double getMemLoad() {
        return memLoad;
    }

    public void setMemLoad(double memLoad) {
        this.memLoad = memLoad;
    }

    public double getLoadAvg() {
        return loadAvg;
    }

    public void setLoadAvg(double loadAvg) {
        this.loadAvg = loadAvg;
    }

    public double getBaseWeight() {
        return baseWeight;
    }

    public void setBaseWeight(double baseWeight) {
        this.baseWeight = baseWeight;
    }

    public double getEffectiveWeight() {
        return effectiveWeight;
    }

    public void setEffectiveWeight(double effectiveWeight) {
        this.effectiveWeight = effectiveWeight;
    }

    public long getLastHeartbeatEpochMillis() {
        return lastHeartbeatEpochMillis;
    }

    public void setLastHeartbeatEpochMillis(long lastHeartbeatEpochMillis) {
        this.lastHeartbeatEpochMillis = lastHeartbeatEpochMillis;
    }

    public NodeStatus getStatus() {
        return status;
    }

    public void setStatus(NodeStatus status) {
        this.status = status;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public String address() {
        return host + ":" + port;
    }

    public static NodeInfo upFromHeartbeat(NodeInfo base) {
        base.setStatus(NodeStatus.UP);
        base.setLastHeartbeatEpochMillis(Instant.now().toEpochMilli());
        return base;
    }
}
