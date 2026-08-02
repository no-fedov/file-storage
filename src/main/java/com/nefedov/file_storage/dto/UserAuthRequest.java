package com.nefedov.file_storage.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserAuthRequest(@NotEmpty(message = "Name must be filled in")
                              @Pattern(regexp = "^[a-zA-Z0-9]$")
                              @Size(min = 6, max = 255)
                              String username,
                              @NotEmpty(message = "Password must be filled in")
                              @Size(min = 10, max = 255)
                              String password) {
}
