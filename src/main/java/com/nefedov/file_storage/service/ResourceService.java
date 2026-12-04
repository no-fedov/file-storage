package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.dto.UploadableFile;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.entity.PendingDeletion;
import com.nefedov.file_storage.entity.User;
import com.nefedov.file_storage.exception.MinioServiceException;
import com.nefedov.file_storage.exception.ResourceAlreadyExistsException;
import com.nefedov.file_storage.exception.ResourceNotFoundException;
import com.nefedov.file_storage.mapper.ResourceInfoMapper;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import com.nefedov.file_storage.repository.PendingDeletionRepository;
import com.nefedov.file_storage.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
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
    private final DirectoryService directoryService;

    public ResourceInfo info(PathResource path) {
        Long userId = userService.getCurrentUserId();
        MetaInfoResource metaInfo = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, path.getValue())
                .orElseThrow(() -> new ResourceNotFoundException(path.getValue()));
        return mapper.toDto(metaInfo);
    }

    @Transactional
    public void delete(PathResource path) {
        Long userId = userService.getCurrentUserId();
        List<MetaInfoResource> resources;
        if (path.isDirectory()) {
            resources = metaInfoResourceRepository.findDirectoryContentsRecursive(userId, path.getValue());
        } else {
            resources = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, path.getValue())
                    .map(List::of)
                    .orElseGet(List::of);
        }
        if (resources.isEmpty()) {
            throw new ResourceNotFoundException(path.getValue());
        }
        List<PendingDeletion> pendingDeletions = resources.stream()
                .map(e -> new PendingDeletion(e.getObjectName(), e.getOwner()))
                .toList();
        // TODO: по логам много запросов, пачкой надо сохранить?
        pendingDeletionRepository.saveAll(pendingDeletions);
        metaInfoResourceRepository.deleteAllInBatch(resources);
        log.trace("Sending for deleting resources: {}", resources);
    }

    public InputStream download(PathResource path) {
        Long userId = userService.getCurrentUserId();
        MetaInfoResource meta = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, path.getValue())
                .orElseThrow(() -> new ResourceNotFoundException(path.getValue()));
        if (!path.isDirectory()) {
            return minioService.download(meta.getObjectName());
        }
        try {
            List<MetaInfoResource> metas = metaInfoResourceRepository.findDirectoryContentsRecursive(userId,
                    path.getValue());
            return zipStream(metas);
        } catch (IOException e) {
            log.error("Failed to create archive: {}", path);
            throw new RuntimeException("Failed to create archive: " + path, e);
        }
    }

    @Transactional
    public ResourceInfo move(PathResource from, PathResource to) {
        Long userId = userService.getCurrentUserId();
        MetaInfoResource currentResource = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, from.getValue())
                .orElseThrow(() -> new ResourceNotFoundException(from.getValue()));
        try {
            if (!from.isDirectory()) {
                return moveResource(currentResource, from, to);
            } else {
                return moveDirectory(currentResource, from, to);
            }
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceAlreadyExistsException(to.name());
        }
    }

    public List<ResourceInfo> search(PathResource path) {
        Long userId = userService.getCurrentUserId();
        List<MetaInfoResource> metaInfoResources = metaInfoResourceRepository.searchByOwnerIdAndPath(userId, path.getValue());
        return mapper.toDto(metaInfoResources);
    }

    public List<ResourceInfo> upload(List<? extends UploadableFile> files, PathResource path) throws IOException {
        Long userId = userService.getCurrentUserId();
        User user = userRepository.findById(userId).orElseThrow();
        List<MetaInfoResource> savedResources = new ArrayList<>();
        createDirectoriesIfMissing(files, path, user);
        for (UploadableFile file : files) {
            String currentName = path.getValue().concat(file.originalName());
            String objectName = minioService.getObjectName(userId, currentName);
            MetaInfoResource metaInfoResource = new MetaInfoResource(currentName, objectName, file.size(), user);
            try {
                metaInfoResourceRepository.save(metaInfoResource);
                minioService.upload(objectName, file.openStream(), file.size());
            } catch (DataIntegrityViolationException | MinioServiceException ex) {
                metaInfoResourceRepository.deleteAllInBatch(savedResources);
                List<PendingDeletion> pendingDeletions = savedResources.stream()
                        .map(e -> new PendingDeletion(e.getObjectName(), user))
                        .toList();
                pendingDeletionRepository.saveAll(pendingDeletions);
                if (ex instanceof DataIntegrityViolationException) {
                    throw new ResourceAlreadyExistsException(currentName);
                }
                throw ex;
            }
            savedResources.add(metaInfoResource);
        }
        return mapper.toDto(savedResources);
    }

    private ResourceInfo moveDirectory(MetaInfoResource currentResource,
                                       PathResource from,
                                       PathResource to) {
        Long userId = currentResource.getOwner().getId();
        PathResource parent = to.parent();
        validateDirectory(parent, userId);
        List<MetaInfoResource> resources = metaInfoResourceRepository.findDirectoryContentsRecursive(userId, from.getValue());
        for (MetaInfoResource resource : resources) {
            String oldDirectory = from.getValue();
            String newName = resource.getCurrentName().replaceFirst(oldDirectory, to.getValue());
            resource.setCurrentName(newName);
        }
        metaInfoResourceRepository.saveAll(resources);
        return mapper.toDto(currentResource);
    }

    private ResourceInfo moveResource(MetaInfoResource currentResource,
                                      PathResource from,
                                      PathResource to) {
        Long userId = currentResource.getOwner().getId();
        String newCurrentName;
        if (to.isDirectory()) {
            validateDirectory(to, userId);
            newCurrentName = to.getValue().concat(from.name());
        } else {
            PathResource parent = to.parent();
            validateDirectory(parent, userId);
            newCurrentName = to.getValue();
        }
        currentResource.setCurrentName(newCurrentName);
        metaInfoResourceRepository.save(currentResource);
        return mapper.toDto(currentResource);
    }

    private void validateDirectory(PathResource path, Long userId) {
        if (path.isRoot()) {
            return;
        }
        metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, path.getValue())
                .orElseThrow(() -> new ResourceNotFoundException(path.getValue()));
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
        List<String> existsDirectories = metaInfoResourceRepository.findExists(owner.getId(), missingDirectories)
                .stream()
                .map(MetaInfoResource::getCurrentName)
                .toList();
        missingDirectories.removeAll(existsDirectories);
        missingDirectories.forEach(directoryService::mkdir);
    }

    private InputStream zipStream(List<MetaInfoResource> metas) throws IOException {
        PipedInputStream inputStream = new PipedInputStream();
        PipedOutputStream outputStream = new PipedOutputStream(inputStream);
        CompletableFuture<Void> completion = new CompletableFuture<>();

        Thread.startVirtualThread(() -> {
            try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
                for (MetaInfoResource meta : metas) {
                    PathResource path = new PathResource(meta.getCurrentName());
                    zos.putNextEntry(new ZipEntry(meta.getCurrentName()));
                    if (!path.isDirectory()) {
                        try (InputStream objectStream = minioService.download(meta.getObjectName())) {
                            objectStream.transferTo(zos);
                        }
                    }
                    zos.closeEntry();
                }
                completion.complete(null);
                log.info("ZIP archive successfully created. Files count: {}", metas.size());
            } catch (Exception e) {
                log.warn("Failed to create ZIP archive", e);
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
