package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.dto.UploadableFile;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.entity.PendingDeletion;
import com.nefedov.file_storage.entity.User;
import com.nefedov.file_storage.mapper.ResourceInfoMapper;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import com.nefedov.file_storage.repository.PendingDeletionRepository;
import com.nefedov.file_storage.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceService {

    private final UserService userService;
    private final MinioService minioService;
    private final UserRepository userRepository;
    private final ResourceInfoMapper mapper;
    private final MetaInfoResourceRepository metaInfoResourceRepository;
    private final PendingDeletionRepository pendingDeletionRepository;

    public ResourceInfo info(PathResource path) {
        Long userId = userService.getCurrentUserId();
        MetaInfoResource metaInfo = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, path.getValue())
                .orElseThrow(() -> new RuntimeException("Resource not found: '%s'".formatted(path)));
        return mapper.toDto(metaInfo);
    }

    @Transactional
    public void delete(PathResource path) {
        Long userId = userService.getCurrentUserId();
        List<MetaInfoResource> resources;
        RuntimeException exception = new RuntimeException("Resource not found: '%s'".formatted(path.getValue()));
        if (path.isDirectory()) {
            resources = metaInfoResourceRepository.findDirectoryContentsRecursive(userId, path.getValue());
            if (resources.isEmpty()) {
                throw exception;
            }
        } else {
            resources = List.of(metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, path.getValue())
                    .orElseThrow(() -> exception));
        }
        List<PendingDeletion> pendingDeletions = resources.stream()
                .map(e -> new PendingDeletion(e.getObjectName(), e.getOwner()))
                .toList();
        pendingDeletionRepository.saveAll(pendingDeletions);
        metaInfoResourceRepository.deleteAllInBatch(resources);
    }

    public InputStream download(PathResource path) {
        Long userId = userService.getCurrentUserId();
        if (path.isDirectory())
            try {
                List<String> paths = metaInfoResourceRepository
                        .findDirectoryContentsRecursive(userId, path.getValue())
                        .stream()
                        .map(MetaInfoResource::getCurrentName)
                        .toList();
                log.info("Resources for ZIP archive:");
                paths.forEach(e -> log.info("ZIP resource: {}", e));
                return zipStream(paths);
            } catch (IOException e) {
                log.error("Failed to create archive: {}", path);
                throw new RuntimeException("Failed to create archive: " + path, e);
            }
        return minioService.download(path.getValue());
    }

    public ResourceInfo move(String from, String to) {
        Long userId = userService.getCurrentUserId();
        MetaInfoResource metaInfoResource = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, from)
                .orElseThrow();
        metaInfoResource.setCurrentName(to);
        metaInfoResourceRepository.save(metaInfoResource);
        return mapper.toDto(metaInfoResource);
    }

    public List<ResourceInfo> search(PathResource path) {
        Long userId = userService.getCurrentUserId();
        List<MetaInfoResource> metaInfoResources = metaInfoResourceRepository.searchByOwnerIdAndPath(userId, path.getValue());
        return mapper.toDto(metaInfoResources);
    }

    public List<ResourceInfo> upload(List<? extends UploadableFile> files, PathResource path) throws IOException {
        Long userId = userService.getCurrentUserId();
        User user = userRepository.findById(userId).orElseThrow();
        List<MetaInfoResource> metaInfoResources = new ArrayList<>();
        createDirectoriesIfMissing(files, path, user);
        for (UploadableFile file : files) {
            String currentName = path.getValue().concat(file.originalName());
            String objectName = minioService.getObjectName(userId, currentName);
            MetaInfoResource metaInfoResource = new MetaInfoResource(currentName, objectName, file.size(), user);
            metaInfoResourceRepository.save(metaInfoResource);
            minioService.upload(objectName, file.openStream(), file.size());
            metaInfoResources.add(metaInfoResource);
        }
        return mapper.toDto(metaInfoResources);
    }

    private void createDirectoriesIfMissing(List<? extends UploadableFile> files, PathResource path, User owner) {
        Set<String> missingDirectories = new HashSet<>();
        for (UploadableFile file : files) {
            PathResource pathResource = new PathResource(path.getValue().concat(file.originalName()));
            PathResource parent = pathResource.parent();
            while (!parent.isRoot()) {
                missingDirectories.add(parent.getValue());
                parent = parent.parent();
            }
        }
        missingDirectories.forEach(System.out::println);
        // TODO: зашкварчик ходим в бд неопрнднлнггое колво раз
        missingDirectories.stream().filter(e -> metaInfoResourceRepository.findByOwnerIdAndCurrentName(owner.getId(), e).isEmpty())
                .forEach(e -> {
                    String objectName = minioService.getObjectName(owner.getId(), e);
                    MetaInfoResource metaInfoResource = new MetaInfoResource(e, objectName, 0L, owner);
                    metaInfoResourceRepository.save(metaInfoResource);
                    minioService.createDirectory(objectName);
                });
    }

    private InputStream zipStream(List<String> paths) throws IOException {
        PipedInputStream inputStream = new PipedInputStream();
        PipedOutputStream outputStream = new PipedOutputStream(inputStream);
        CompletableFuture<Void> completion = new CompletableFuture<>();

        Thread.startVirtualThread(() -> {
            try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
                for (String path : paths) {
                    ZipEntry zipEntry = new ZipEntry(path);
                    zos.putNextEntry(zipEntry);
                    if (!path.endsWith("/")) {
                        try (InputStream objectStream = minioService.download(path)) {
                            int read;
                            while ((read = objectStream.read()) != -1) {
                                zos.write(read);
                            }
                        }
                    }
                    zos.closeEntry();
                }
                completion.complete(null);
                log.info("ZIP archive successfully created. Files count: {}", paths.size());
            } catch (Exception e) {
                log.error("Failed to create ZIP archive", e);
                completion.completeExceptionally(e);
                try {
                    outputStream.close();
                } catch (IOException closeException) {
                    log.warn("Failed to close ZIP output stream", closeException);
                }
            }
        });
        return new FilterInputStream(inputStream) {

            private void checkCompletion() throws IOException {
                try {
                    completion.join();
                } catch (CompletionException e) {
                    throw new IOException("Failed to create ZIP archive", e.getCause());
                }
            }

            @Override
            public int read() throws IOException {
                int result = super.read();
                if (result == -1) {
                    checkCompletion();
                }
                return result;
            }

            @Override
            public int read(byte[] buffer, int offset, int length)
                    throws IOException {
                int result = super.read(buffer, offset, length);
                if (result == -1) {
                    checkCompletion();
                }
                return result;
            }
        };
    }
}
