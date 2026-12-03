package com.nefedov.file_storage.exception;

public class ResourceNotFoundException extends NotFoundException {

    private static final String NOT_FOUND_TEMPLATE = "Resource with path '%s' not found";

    public ResourceNotFoundException(String resourcePath) {
        super(NOT_FOUND_TEMPLATE.formatted(resourcePath));
    }
}
