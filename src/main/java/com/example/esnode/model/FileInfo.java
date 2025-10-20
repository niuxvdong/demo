package com.example.esnode.model;

import java.time.Instant;

public class FileInfo {
    private String id;
    private String fileName;
    private String contentType;
    private long size;
    private String storageType; // local | minio
    private String storagePath; // local path or minio object name
    private String bucket; // for minio
    private long createdAt;

    public FileInfo() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public static FileInfo now() {
        FileInfo info = new FileInfo();
        info.setCreatedAt(Instant.now().toEpochMilli());
        return info;
    }
}
