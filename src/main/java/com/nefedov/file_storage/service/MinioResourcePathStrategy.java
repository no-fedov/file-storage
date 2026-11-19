package com.nefedov.file_storage.service;

import com.nefedov.file_storage.repository.MetaInfoResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class MinioResourcePathStrategy {

    private static final String USER_RESOURCE_TEMPLATE = "user-%d-files/%s";

    private final MetaInfoResourceRepository metaInfoResourceRepository;
    private final UserService userService;

    public String getObjectNameByPath(String path) {
        return metaInfoResourceRepository.findByOwnerIdAndCurrentName(userService.getCurrentUserId(), path)
                .orElseThrow()
                .getObjectName();
    }

    public String correctPath(String path) {
        return String.format(USER_RESOURCE_TEMPLATE, userService.getCurrentUserId(), path);
    }
}


