package com.example.esnode.service;

import com.example.esnode.model.NodeInfo;
import com.example.esnode.model.NodeSelectionStrategy;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

@Service
public class NodeSelectionService {
    private final NodeRegistryService registryService;
    private final Random random = new SecureRandom();

    public NodeSelectionService(NodeRegistryService registryService) {
        this.registryService = registryService;
    }

    public NodeInfo selectNode(NodeSelectionStrategy strategy) {
        List<NodeInfo> nodes = registryService.getActiveNodes();
        if (nodes.isEmpty()) return null;
        switch (strategy) {
            case RANDOM:
                return nodes.get(random.nextInt(nodes.size()));
            case ROUND_ROBIN:
                return selectRoundRobin(nodes);
            case WEIGHTED:
                return selectWeighted(nodes);
            case LEAST_LOADED:
                return selectLeastLoaded(nodes);
            default:
                return nodes.get(0);
        }
    }

    private NodeInfo selectRoundRobin(List<NodeInfo> nodes) {
        long idx = registryService.getNextRoundRobinIndex(nodes.size());
        if (idx < 0) return nodes.get(0);
        return nodes.get((int) idx);
    }

    private NodeInfo selectWeighted(List<NodeInfo> nodes) {
        double total = 0.0;
        for (NodeInfo n : nodes) {
            total += Math.max(0.0001, n.getEffectiveWeight());
        }
        double r = random.nextDouble() * total;
        double cum = 0.0;
        for (NodeInfo n : nodes) {
            cum += Math.max(0.0001, n.getEffectiveWeight());
            if (r <= cum) {
                return n;
            }
        }
        return nodes.get(nodes.size() - 1);
    }

    private NodeInfo selectLeastLoaded(List<NodeInfo> nodes) {
        return nodes.stream()
                .min(Comparator.comparingDouble(n -> (n.getCpuLoad() + n.getMemLoad()) / 2.0))
                .orElse(nodes.get(0));
    }
}
