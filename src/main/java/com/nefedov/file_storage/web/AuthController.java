package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.dto.UserRegistrationRequest;
import com.nefedov.file_storage.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto authentication(@RequestBody UserRegistrationRequest userRegistration) {
        UserDto registered = userService.register(userRegistration);
        log.info("A new user with the login \"{}\" has been registered.", userRegistration.username());
        return registered;
    }
}
