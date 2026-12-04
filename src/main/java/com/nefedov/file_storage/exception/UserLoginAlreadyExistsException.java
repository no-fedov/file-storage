package com.nefedov.file_storage.exception;

public class UserLoginAlreadyExistsException extends AlreadyExistsException {

    private static final String USER_LOGIN_ALREADY_EXISTS_TEMPLATE = "Login '%s' is taken, choose another one";

    public UserLoginAlreadyExistsException(String login) {
        super(USER_LOGIN_ALREADY_EXISTS_TEMPLATE.formatted(login));
    }
}
