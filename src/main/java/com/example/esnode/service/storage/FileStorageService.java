package com.example.esnode.service.storage;

import com.example.esnode.model.FileInfo;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    FileInfo store(MultipartFile file) throws Exception;
    Resource loadAsResource(FileInfo info) throws Exception;
    boolean delete(FileInfo info) throws Exception;
    String getType();
}
