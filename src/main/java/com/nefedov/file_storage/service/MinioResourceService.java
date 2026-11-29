package com.nefedov.file_storage.service;

import com.nefedov.file_storage.config.MinioConfig;
import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.entity.User;
import com.nefedov.file_storage.mapper.ResourceInfoMapper;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import com.nefedov.file_storage.repository.UserRepository;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioResourceService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final ResourceInfoMapper resourceInfoMapper;
    private final MetaInfoResourceRepository metaInfoResourceRepository;
    private final MinioResourcePathStrategy strategy;
    private final UserService userService;
    private final UserRepository userRepository;

    public ResourceInfo info(String path) {
        return getResourceInfo(path);
    }

    @Transactional
    public void delete(String path) {
        try {
            String objectName = strategy.getObjectNameByPath(path);
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .build());
            Long currentUserId = userService.getCurrentUserId();
            metaInfoResourceRepository.deleteByCurrentName(currentUserId, path);
        } catch (Exception e) {
            log.error("Failed to delete resource: path {}", path, e);
            throw new RuntimeException(e);
        }
    }

    public InputStream download(String path) {
        String correctPath = strategy.correctPath(path);
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(correctPath)
                    .build());
        } catch (Exception e) {
            log.error("Failed to download resource: path {}", path, e);
            throw new RuntimeException(e);
        }
    }

    public ResourceInfo upload(InputStream inputStream, String path) {
        Long currentUserId = userService.getCurrentUserId();
        User owner = userRepository.findById(currentUserId).orElseThrow();
        String correctPath = strategy.correctPath(path);
        MetaInfoResource metaInfoResource = new MetaInfoResource(path, correctPath, 0L, owner);
        try {
            if (path.endsWith("/")) {
                uploadFolder(correctPath);
            } else {
                uploadObject(inputStream, correctPath);
            }
            metaInfoResourceRepository.save(metaInfoResource);
            return getResourceInfo(path);
        } catch (Exception e) {
            log.error("Failed to upload resource: {}", path, e);
            throw new RuntimeException("Failed to upload resource", e);
        }
    }

    private void uploadFolder(String path) throws MinioException {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(path)
                        .stream(new ByteArrayInputStream(new byte[]{}), 0L, -1L)
                        .build());
    }

    private void uploadObject(InputStream inputStream, String path) throws MinioException {
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(path)
                .stream(inputStream, -1L, 10485760L)
                .build());
    }

    private ResourceInfo getResourceInfo(String path) {
        MetaInfoResource metaInfoResource = metaInfoResourceRepository
                .findByOwnerIdAndCurrentName(userService.getCurrentUserId(), path)
                .orElseThrow();
        StatObjectResponse objectInfo = getObjectInfo(minioConfig.getBucketName(), strategy.getObjectNameByPath(path));
        metaInfoResource.setSize(objectInfo.size());
        return resourceInfoMapper.toDto(metaInfoResource);
    }

    private StatObjectResponse getObjectInfo(String bucketName, String objectName) {
        try {
            return minioClient.statObject(StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build());
        } catch (MinioException e) {
            throw new RuntimeException(e);
        }
    }
}
