package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.entity.User;
import com.nefedov.file_storage.exception.UserLoginAlreadyExistsException;
import com.nefedov.file_storage.mapper.UserMapper;
import com.nefedov.file_storage.repository.UserRepository;
import com.nefedov.file_storage.security.UserDetailsAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDto register(UserAuthRequest userRegistration) {
        User user = new User(userRegistration.username(), userRegistration.password());
        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {
            log.warn("User login '{}' is taken", userRegistration.username());
            throw new UserLoginAlreadyExistsException(userRegistration.username());
        }
        return userMapper.toDto(user);
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsAdapter currentUser = (UserDetailsAdapter) Optional.ofNullable(authentication.getPrincipal())
                .orElseThrow();
        return currentUser.getId();
    }
}
