package com.nefedov.file_storage.exception;

import lombok.experimental.StandardException;

@StandardException
public class BadCredentialException extends RuntimeException {

    private final static String MESSAGE = "Uncorrected username or password";

    public BadCredentialException() {
        this(MESSAGE);
    }
}
