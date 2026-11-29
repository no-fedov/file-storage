package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.security.UserDetailsAdapter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public UserDto currentUser(@AuthenticationPrincipal UserDetailsAdapter userDetailsAdapter) {
        return new UserDto(userDetailsAdapter.getUsername());
    }
}
