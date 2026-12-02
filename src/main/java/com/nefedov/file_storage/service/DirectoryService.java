package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.entity.User;
import com.nefedov.file_storage.mapper.ResourceInfoMapper;
import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import com.nefedov.file_storage.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DirectoryService {

    private final MinioService minioService;
    private final MetaInfoResourceRepository metaInfoResourceRepository;
    private final ResourceInfoMapper resourceInfoMapper;
    private final UserService userService;
    private final UserRepository userRepository;

    public List<ResourceInfo> info(String path) {
        Long userId = userService.getCurrentUserId();
        List<MetaInfoResource> directoryResources = metaInfoResourceRepository.findByDirectory(userId, path);
        return resourceInfoMapper.toDto(directoryResources);
    }

    @Transactional
    public ResourceInfo mkdir(String path) {
        Long userId = userService.getCurrentUserId();
        User currentUser = userRepository.findById(userId).orElseThrow();
        String objectName = minioService.getObjectName(userId, path);
        minioService.createDirectory(objectName);
        MetaInfoResource metaInfo = new MetaInfoResource(path, objectName, 0L, currentUser);
        metaInfoResourceRepository.save(metaInfo);
        return resourceInfoMapper.toDto(metaInfo);
    }
}
