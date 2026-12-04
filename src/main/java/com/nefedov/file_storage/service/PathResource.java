package com.nefedov.file_storage.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PathResource {

    private static final String SEPARATOR = "/";

    @Getter
    private final String value;

    public boolean isRoot() {
        return value.isEmpty() || value.equals(SEPARATOR);
    }

    public boolean isDirectory() {
        return value.endsWith(SEPARATOR) || isRoot();
    }

    public String name() {
        return value.substring(nameStart(), nameEnd());
    }

    public PathResource parent() {
        return new PathResource(value.substring(0, nameStart()));
    }

    private int nameStart() {
        return value.lastIndexOf(SEPARATOR, nameEnd() - 1) + 1;
    }

    private int nameEnd() {
        return value.endsWith(SEPARATOR)
                ? value.length() - 1
                : value.length();
    }
}
