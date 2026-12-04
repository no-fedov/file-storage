package com.nefedov.file_storage.service;

import com.nefedov.file_storage.config.MinioConfig;
import com.nefedov.file_storage.exception.MinioServiceException;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final static long UNKNOWN_PART_SIZE = 5L * 1024 * 1024;
    private final static String OBJECT_NAME_TEMPLATE = "user-%s-files/%s-V%s";

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    public String getObjectName(Long userId, String path) {
        return OBJECT_NAME_TEMPLATE.formatted(userId, path, UUID.randomUUID().toString());
    }

    public void delete(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.error("Failed to delete object: '{}'", objectName, e);
            throw new MinioServiceException("Failed to delete object: '%s'".formatted(objectName), e);
        }
    }

    public InputStream download(String objectName) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.error("Failed to download object: '{}'", objectName, e);
            throw new MinioServiceException("Failed to download object: '%s'".formatted(objectName), e);
        }
    }

    public void upload(String objectName, InputStream inputStream, long size) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(inputStream, size, UNKNOWN_PART_SIZE)
                    .build());
        } catch (Exception e) {
            log.error("Failed to upload object: {}", objectName, e);
            throw new MinioServiceException("Failed to upload object: '%s'".formatted(objectName), e);
        }
    }

    public void createDirectory(String objectName) {
        upload(objectName, InputStream.nullInputStream(), 0L);
    }
}
