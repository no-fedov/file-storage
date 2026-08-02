package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UserDto;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public UserDto currentUser() {
        String username = (String) Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication())
                .getPrincipal();
        return new UserDto(username);
    }
}
