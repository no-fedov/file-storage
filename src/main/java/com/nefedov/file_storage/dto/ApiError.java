package com.nefedov.file_storage.dto;

import java.time.LocalDateTime;

public record ApiError(LocalDateTime timestamp,
                       String error,
                       Integer status,
                       String path,
                       String message) {
}
