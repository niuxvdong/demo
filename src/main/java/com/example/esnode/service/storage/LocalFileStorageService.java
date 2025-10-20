package com.example.esnode.service.storage;

import com.example.esnode.model.FileInfo;
import com.example.esnode.service.FileMetadataService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    private final Path basePath;
    private final FileMetadataService metadataService;

    public LocalFileStorageService(@Value("${app.storage.local.base-path:uploads}") String basePath,
                                   FileMetadataService metadataService) throws IOException {
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
        this.metadataService = metadataService;
        Files.createDirectories(this.basePath);
    }

    @Override
    public FileInfo store(MultipartFile file) throws Exception {
        String id = UUID.randomUUID().toString().replace("-", "");
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null) {
            String clean = StringUtils.cleanPath(originalName);
            int dot = clean.lastIndexOf('.');
            if (dot >= 0) ext = clean.substring(dot);
            originalName = clean;
        }
        String filename = id + ext;
        Path dest = basePath.resolve(filename);
        file.transferTo(dest.toFile());

        FileInfo info = FileInfo.now();
        info.setId(id);
        info.setFileName(originalName);
        info.setContentType(file.getContentType());
        info.setSize(file.getSize());
        info.setStorageType("local");
        info.setStoragePath(dest.toString());
        metadataService.save(info);
        return info;
    }

    @Override
    public Resource loadAsResource(FileInfo info) throws Exception {
        File f = new File(info.getStoragePath());
        return new FileSystemResource(f);
    }

    @Override
    public boolean delete(FileInfo info) throws Exception {
        File f = new File(info.getStoragePath());
        boolean deleted = !f.exists() || f.delete();
        if (deleted) {
            metadataService.delete(info.getId());
        }
        return deleted;
    }

    @Override
    public String getType() {
        return "local";
    }
}
