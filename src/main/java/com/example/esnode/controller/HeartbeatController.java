package com.example.esnode.controller;

import com.example.esnode.dto.NodeHeartbeatRequest;
import com.example.esnode.model.NodeInfo;
import com.example.esnode.service.NodeRegistryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/heartbeat")
public class HeartbeatController {

    private final NodeRegistryService registryService;

    public HeartbeatController(NodeRegistryService registryService) {
        this.registryService = registryService;
    }

    @PostMapping
    public ResponseEntity<NodeInfo> heartbeat(@Valid @RequestBody NodeHeartbeatRequest req) {
        NodeInfo info = registryService.upsertHeartbeat(req);
        return ResponseEntity.ok(info);
    }
}
