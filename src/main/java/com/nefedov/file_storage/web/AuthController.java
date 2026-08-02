package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto registration(@RequestBody UserAuthRequest userRegistration) {
        UserDto registered = userService.register(userRegistration);
        log.info("A new user with the login \"{}\" has been registered.", userRegistration.username());
        return registered;
    }

    @PostMapping("/sign-in")
    public UserDto authorization(@RequestBody UserAuthRequest authRequest) {
        return new UserDto(authRequest.username());
    }

    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        // TODO: delete session
    }

    private void authenticate(UserAuthRequest authRequest) {
        Authentication authenticate = UsernamePasswordAuthenticationToken.unauthenticated(
                authRequest.username(),
                authRequest.password()
        );
        authenticate = authenticationManager.authenticate(authenticate);
        if (authenticate.isAuthenticated()) {
            SecurityContextHolder.getContext().setAuthentication(authenticate);
        } else {
            throw new RuntimeException();
        }
    }
}
