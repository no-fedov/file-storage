package com.nefedov.file_storage.mapper;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.entity.MetaInfoResource;
import com.nefedov.file_storage.service.PathResource;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.nefedov.file_storage.dto.ResourceInfo.ResourceType.DIRECTORY;
import static com.nefedov.file_storage.dto.ResourceInfo.ResourceType.FILE;

@Component
public class ResourceInfoMapper {

    public ResourceInfo toDto(MetaInfoResource metaInfoResource) {
        PathResource path = new PathResource(metaInfoResource.getCurrentName());
        String parent = path.parent().getValue();
        return path.isDirectory()
                ? new ResourceInfo(parent, path.name(), null, DIRECTORY)
                : new ResourceInfo(parent, path.name(), metaInfoResource.getSize(), FILE);
    }

    public List<ResourceInfo> toDto(List<MetaInfoResource> metaInfoResources) {
        return metaInfoResources.stream()
                .map(this::toDto)
                .toList();
    }
}
