package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.mapper.ResourceInfoMapper;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DirectoryService {

    private final MinioResourceService minioResourceService;
    private final MetaInfoResourceRepository metaInfoResourceRepository;
    private final ResourceInfoMapper resourceInfoMapper;
    private final UserService userService;

    public List<ResourceInfo> info(String path) {
        Long userId = userService.getCurrentUserId();
        List<MetaInfoResource> directoryResources = metaInfoResourceRepository.findByDirectory(userId, path);
        return resourceInfoMapper.toDto(directoryResources);
    }

    public ResourceInfo mkdir(String path) {
        minioResourceService.upload(InputStream.nullInputStream(), path);
        return  minioResourceService.info(path);
    }

}
