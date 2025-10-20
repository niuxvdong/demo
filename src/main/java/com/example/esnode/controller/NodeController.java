package com.example.esnode.controller;

import com.example.esnode.model.NodeInfo;
import com.example.esnode.model.NodeSelectionStrategy;
import com.example.esnode.service.NodeRegistryService;
import com.example.esnode.service.NodeSelectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nodes")
public class NodeController {

    private final NodeSelectionService selectionService;
    private final NodeRegistryService registryService;

    public NodeController(NodeSelectionService selectionService, NodeRegistryService registryService) {
        this.selectionService = selectionService;
        this.registryService = registryService;
    }

    @GetMapping("/select")
    public ResponseEntity<NodeInfo> select(@RequestParam(name = "strategy", defaultValue = "WEIGHTED") NodeSelectionStrategy strategy) {
        NodeInfo node = selectionService.selectNode(strategy);
        if (node == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(node);
    }

    @GetMapping("/active")
    public ResponseEntity<List<NodeInfo>> active() {
        return ResponseEntity.ok(registryService.getActiveNodes());
    }
}
