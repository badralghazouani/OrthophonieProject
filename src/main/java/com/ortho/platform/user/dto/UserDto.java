package com.ortho.platform.user.dto;

import java.util.Set;
import java.util.UUID;

/** Public representation of a user. Internal numeric id and password hash are never exposed. */
public record UserDto(
        UUID id, String email, String firstName, String lastName, Set<String> roles) {}
