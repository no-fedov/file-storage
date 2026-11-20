package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.dto.UploadableFile;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.ArrayList;
import java.util.List;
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
        if (!path.endsWith("/")) {
            return minioResourceService.download(path);
        } else {
            try {
                List<String> paths = metaInfoResourceRepository
                        .searchByOwnerIdAndPath(userService.getCurrentUserId(), path)
                        .stream().map(MetaInfoResource::getCurrentName).toList();
                return zipStream(paths);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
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

        Thread.startVirtualThread(() -> {
            try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
                for (String path : paths) {
                    ZipEntry zipEntry = new ZipEntry(path);
                    try {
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
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
        return inputStream;
    }
}
