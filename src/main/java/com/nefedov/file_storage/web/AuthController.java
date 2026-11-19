package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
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
    public ResponseEntity<UserDto> authorization(
            @RequestBody UserAuthRequest authRequest,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        authRequest.username(),
                        authRequest.password()
                );

        Authentication authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        HttpSessionSecurityContextRepository repo = new HttpSessionSecurityContextRepository();
        repo.saveContext(SecurityContextHolder.getContext(), request, response);

        log.info("User '{}' successfully logged in.", authRequest.username());
        return ResponseEntity.ok(new UserDto(authRequest.username()));
    }

//    @PostMapping("/sign-in")
//    public UserDto authorization(@RequestBody UserAuthRequest authRequest,
//                                 HttpServletRequest request,
//                                 HttpServletResponse response) {
//        UsernamePasswordAuthenticationToken authToken =
//                new UsernamePasswordAuthenticationToken(
//                        authRequest.username(),
//                        authRequest.password()
//                );
//        Authentication authentication = authenticationManager.authenticate(authToken);
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        request.getSession(true);
//        log.info("User '{}' successfully logged in.", authRequest.username());
//        return new UserDto(authRequest.username());
//    }

    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        // TODO: delete session
    }
}
