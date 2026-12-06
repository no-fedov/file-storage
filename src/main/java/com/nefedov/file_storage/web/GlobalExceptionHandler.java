package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ApiError;
import com.nefedov.file_storage.exception.AlreadyExistsException;
import com.nefedov.file_storage.exception.NotFoundException;
import com.nefedov.file_storage.exception.BadCredentialException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String QUERY_SEPARATOR = "?";

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NotFoundException.class)
    public ApiError handleNotFoundException(NotFoundException ex, HttpServletRequest rq) {
        return errorMessage(HttpStatus.NOT_FOUND, ex, rq);
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(AlreadyExistsException.class)
    public ApiError handleAlreadyExistsException(AlreadyExistsException ex, HttpServletRequest rq) {
        return errorMessage(HttpStatus.CONFLICT, ex, rq);
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(BadCredentialException.class)
    public ApiError handleUnauthorizedException(BadCredentialException ex, HttpServletRequest rq){
        return errorMessage(HttpStatus.UNAUTHORIZED, ex, rq);
    }

    private ApiError errorMessage(HttpStatus httpStatus, Exception ex, HttpServletRequest rq) {
        String message = ex.getMessage() == null ? ex.getClass().getName() : ex.getMessage();
        String query = rq.getQueryString();
        String requestURL = (Objects.isNull(query) || query.isBlank())
                ? rq.getRequestURI()
                : rq.getRequestURI().concat(QUERY_SEPARATOR).concat(rq.getQueryString());
        return new ApiError(LocalDateTime.now(), httpStatus.name(), httpStatus.value(),
                requestURL, message);
    }
}
