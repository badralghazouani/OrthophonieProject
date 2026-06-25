package com.ortho.platform.user;

import com.ortho.platform.user.dto.UserDto;
import java.util.Set;
import java.util.stream.Collectors;

public final class UserMapper {

    private UserMapper() {}

    public static UserDto toDto(User user) {
        Set<String> roles =
                user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet());
        return new UserDto(
                user.getPublicId(), user.getEmail(), user.getFirstName(), user.getLastName(), roles);
    }
}
