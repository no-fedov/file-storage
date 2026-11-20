package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.dto.UploadableFile;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceService {

    private final MinioResourceService minioResourceService;
    private final MetaInfoResourceRepository metaInfoResourceRepository;
    private final UserService userService;

    public ResourceInfo info(String path) {
        return minioResourceService.info(path);
    }

    public void delete(String path) {
        Long userId = userService.getCurrentUserId();
        if (!deleteRecursively(userId, path)) {
            throw new RuntimeException("Failed to delete resource: " + path);
        }
    }

    public InputStream download(String path) {
        Long userId = userService.getCurrentUserId();
        if (path.endsWith("/"))
            try {
                List<String> paths = metaInfoResourceRepository
                        .findDirectoryContentsRecursive(userId, path)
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
        return minioResourceService.download(path);
    }

    public ResourceInfo move(String from, String to) {
        Long userId = userService.getCurrentUserId();
        MetaInfoResource metaInfoResource = metaInfoResourceRepository.findByOwnerIdAndCurrentName(userId, from)
                .orElseThrow();
        metaInfoResource.setCurrentName(to);
        metaInfoResourceRepository.save(metaInfoResource);
        return minioResourceService.info(to);
    }

    public List<ResourceInfo> search(String path) {
        Long userId = userService.getCurrentUserId();
        List<ResourceInfo> resourceInfos = metaInfoResourceRepository.searchByOwnerIdAndPath(userId, path)
                .stream().map(MetaInfoResource::getCurrentName)
                .map(minioResourceService::info).toList();
        return resourceInfos;
    }

    public List<ResourceInfo> upload(List<? extends UploadableFile> files, String path) throws IOException {
        List<ResourceInfo> result = new ArrayList<>();
        for (UploadableFile file : files) {
            ResourceInfo upload = minioResourceService.upload(file.openStream(), path.concat(file.originalName()));
            result.add(upload);
        }
        return result;
    }

    private boolean deleteRecursively(Long userId, String path) {
        boolean success = true;
        if (path.endsWith("/")) {
            List<MetaInfoResource> resources =
                    metaInfoResourceRepository.findByDirectory(userId, path);

            for (MetaInfoResource resource : resources) {
                boolean deleted = deleteRecursively(
                        userId,
                        resource.getCurrentName()
                );
                if (!deleted) {
                    success = false;
                }
            }
        }
        if (!success) {
            return false;
        }
        try {
            minioResourceService.delete(path);
            metaInfoResourceRepository.deleteByCurrentName(userId, path);
            return true;
        } catch (Exception e) {
            log.error("Failed to delete resource: {}", path, e);
            return false;
        }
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
                        try (InputStream objectStream = minioResourceService.download(path)) {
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
