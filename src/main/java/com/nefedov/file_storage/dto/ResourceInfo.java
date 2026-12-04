package com.nefedov.file_storage.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public record ResourceInfo(String path,
                           String name,
                           @JsonInclude(JsonInclude.Include.NON_NULL) Long size,
                           ResourceType type) {

    public enum ResourceType {
        DIRECTORY, FILE
    }
}
