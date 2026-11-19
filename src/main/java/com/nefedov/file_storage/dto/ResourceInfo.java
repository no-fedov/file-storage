package com.nefedov.file_storage.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceInfo {

    private String path;
    private String name;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long size;
    private ResourceType type;

    public ResourceInfo(String path, String name, Long size, ResourceType type) {
        this.path = path;
        this.name = name;
        this.size = size;
        this.type = type;
    }

    public enum ResourceType {
        DIRECTORY, FILE
    }
}
