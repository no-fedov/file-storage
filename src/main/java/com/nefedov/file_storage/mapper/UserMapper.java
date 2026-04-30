package com.nefedov.file_storage.mapper;

import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.dto.UserRegistrationRequest;
import com.nefedov.file_storage.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "login", source = "username")
    @Mapping(target = "id", ignore = true)
    User toEntity(UserRegistrationRequest registrationRequest);

    @Mapping(target = "username", source = "login")
    UserDto toDto(User user);
}
