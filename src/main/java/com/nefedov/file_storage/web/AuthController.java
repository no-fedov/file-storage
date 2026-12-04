package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.service.AuthService;
import com.nefedov.file_storage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final LoginSession loginSession;

    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto registration(@RequestBody UserAuthRequest userRegistration,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        UserDto registered = userService.register(userRegistration);
        log.trace("A new user with the login '{}' has been registered.", userRegistration.username());
        return registered;
    }

    @PostMapping("/sign-in")
    public UserDto authorization(@RequestBody UserAuthRequest authRequest,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        var authentication = authService.authenticate(authRequest);
        loginSession.start(authentication, request, response);
        log.trace("User '{}' successfully logged in.", authRequest.username());
        return new UserDto(authRequest.username());
    }

    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        loginSession.end(request, response);
    }
}
