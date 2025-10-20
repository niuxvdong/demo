package com.example.esnode.service.storage;

import com.example.esnode.model.FileInfo;
import com.example.esnode.service.FileMetadataService;
import io.minio.*;
import io.minio.messages.Bucket;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "minio")
public class MinioFileStorageService implements FileStorageService {

    private final MinioClient client;
    private final String bucket;
    private final FileMetadataService metadataService;

    public MinioFileStorageService(@Value("${app.storage.minio.endpoint}") String endpoint,
                                   @Value("${app.storage.minio.access-key}") String accessKey,
                                   @Value("${app.storage.minio.secret-key}") String secretKey,
                                   @Value("${app.storage.minio.bucket}") String bucket,
                                   FileMetadataService metadataService) throws Exception {
        this.client = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        this.bucket = bucket;
        this.metadataService = metadataService;
        ensureBucket();
    }

    private void ensureBucket() throws Exception {
        boolean found = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!found) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }

    @Override
    public FileInfo store(MultipartFile file) throws Exception {
        String id = UUID.randomUUID().toString().replace("-", "");
        String objectName = id;
        InputStream is = file.getInputStream();
        PutObjectArgs args = PutObjectArgs.builder()
                .bucket(bucket)
                .object(objectName)
                .contentType(file.getContentType())
                .stream(is, file.getSize(), -1)
                .build();
        client.putObject(args);
        FileInfo info = FileInfo.now();
        info.setId(id);
        info.setFileName(file.getOriginalFilename());
        info.setContentType(file.getContentType());
        info.setSize(file.getSize());
        info.setStorageType("minio");
        info.setBucket(bucket);
        info.setStoragePath(objectName);
        metadataService.save(info);
        return info;
    }

    @Override
    public Resource loadAsResource(FileInfo info) throws Exception {
        GetObjectArgs args = GetObjectArgs.builder().bucket(bucket).object(info.getStoragePath()).build();
        InputStream stream = client.getObject(args);
        return new InputStreamResource(stream);
    }

    @Override
    public boolean delete(FileInfo info) throws Exception {
        RemoveObjectArgs args = RemoveObjectArgs.builder().bucket(bucket).object(info.getStoragePath()).build();
        client.removeObject(args);
        metadataService.delete(info.getId());
        return true;
    }

    @Override
    public String getType() {
        return "minio";
    }
}
