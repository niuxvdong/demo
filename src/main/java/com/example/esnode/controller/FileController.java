package com.example.esnode.controller;

import com.example.esnode.model.FileInfo;
import com.example.esnode.service.FileMetadataService;
import com.example.esnode.service.storage.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService storageService;
    private final FileMetadataService metadataService;

    public FileController(FileStorageService storageService, FileMetadataService metadataService) {
        this.storageService = storageService;
        this.metadataService = metadataService;
    }

    @PostMapping(value = "/upload")
    public ResponseEntity<FileInfo> upload(@RequestParam("file") MultipartFile file) throws Exception {
        FileInfo info = storageService.store(file);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/{id}/meta")
    public ResponseEntity<FileInfo> meta(@PathVariable String id) {
        FileInfo info = metadataService.get(id);
        if (info == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(info);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable String id) throws Exception {
        FileInfo info = metadataService.get(id);
        if (info == null) return ResponseEntity.notFound().build();
        Resource resource = storageService.loadAsResource(info);
        String filename = info.getFileName() != null ? info.getFileName() : info.getId();
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8.name()).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(info.getContentType() != null ? MediaType.parseMediaType(info.getContentType()) : MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> delete(@PathVariable String id) throws Exception {
        FileInfo info = metadataService.get(id);
        if (info == null) return ResponseEntity.ok(false);
        boolean ok = storageService.delete(info);
        return ResponseEntity.ok(ok);
    }
}
