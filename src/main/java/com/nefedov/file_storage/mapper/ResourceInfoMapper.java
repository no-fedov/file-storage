package com.nefedov.file_storage.mapper;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.entity.MetaInfoResource;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.nefedov.file_storage.dto.ResourceInfo.ResourceType.FILE;
import static com.nefedov.file_storage.dto.ResourceInfo.ResourceType.DIRECTORY;

@Component
public class ResourceInfoMapper {

    private static final String REGEX = "/";
    private static final int START_POSITION = 0;
    private static final int SHIFT_POSITION = 1;

    public ResourceInfo toDto(MetaInfoResource metaInfoResource) {
        String resourceName = metaInfoResource.getCurrentName();
        String[] splitName = resourceName.split(REGEX);
        String name;
        String path;
        Long size;
        ResourceInfo.ResourceType type;
        boolean isFolder = resourceName.endsWith(REGEX);
        if (isFolder) {
            name = splitName[splitName.length - SHIFT_POSITION];
            path = resourceName.substring(START_POSITION, resourceName.length() - splitName[splitName.length - SHIFT_POSITION].length() - SHIFT_POSITION);
        } else {
            name = resourceName.substring(resourceName.length() - splitName[splitName.length - SHIFT_POSITION].length());
            path = resourceName.substring(START_POSITION, resourceName.length() - splitName[splitName.length - SHIFT_POSITION].length());
        }
        size = isFolder ? null : metaInfoResource.getSize();
        type = isFolder ? DIRECTORY : FILE;
        return new ResourceInfo(path, name, size, type);
    }

    public List<ResourceInfo> toDto(List<MetaInfoResource> metaInfoResources) {
        return metaInfoResources.stream()
                .map(this::toDto)
                .toList();
    }
}
