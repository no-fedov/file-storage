package com.nefedov.file_storage.exception;

public class ResourceAlreadyExistsExceptionImpl extends AlreadyExistsException {

    private final static String RESOURCE_ALREADY_EXISTS_TEMPLATE = "Resource with name '%s' already exists";

    public ResourceAlreadyExistsExceptionImpl(String resourcePath) {
        super(RESOURCE_ALREADY_EXISTS_TEMPLATE.formatted(resourcePath));
    }
}
