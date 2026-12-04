package com.nefedov.file_storage.exception;

public class ResourceAlreadyExistsException extends AlreadyExistsException {

    private final static String RESOURCE_ALREADY_EXISTS_TEMPLATE = "Resource with name '%s' already exists";

    public ResourceAlreadyExistsException(String resourcePath) {
        super(RESOURCE_ALREADY_EXISTS_TEMPLATE.formatted(resourcePath));
    }
}
