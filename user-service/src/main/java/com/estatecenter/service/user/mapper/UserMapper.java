package com.estatecenter.service.user.mapper;

import com.estatecenter.service.user.dto.UserCreationDto;
import com.estatecenter.service.user.dto.UserDto;
import com.estatecenter.service.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "user.id", target = "id")
    @Mapping(source = "user.login", target = "login")
    @Mapping(source = "token", target = "token")
    UserDto toUserDto(User user, String token);

    @Mapping(source = "encodedPassword", target = "password")
    User toUser(UserCreationDto userDto, String encodedPassword);
}
