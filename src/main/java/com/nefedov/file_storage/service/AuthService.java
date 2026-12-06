package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final AuthenticationManager authenticationManager;

    public Authentication authenticate(UserAuthRequest authRequest) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(authRequest.username(),
                authRequest.password());
        return authenticationManager.authenticate(authToken);
    }
}
