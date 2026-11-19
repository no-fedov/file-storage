package com.nefedov.file_storage.service;

import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.entity.User;
import com.nefedov.file_storage.mapper.UserMapper;
import com.nefedov.file_storage.repository.UserRepository;
import com.nefedov.file_storage.security.UserDetailsAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDto register(UserAuthRequest userRegistration) {
        User user = new User(userRegistration.username(), userRegistration.password());
        userRepository.save(user);
        return userMapper.toDto(user);
    }

    public Optional<UserDto> findById(Long userId) {
       return userRepository.findById(userId)
               .map(userMapper::toDto);
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsAdapter currentUser = (UserDetailsAdapter) Optional.ofNullable(authentication.getPrincipal())
                .orElseThrow(RuntimeException::new);
        return currentUser.getId();
    }
}
