package com.ortho.platform.auth.dto;

import com.ortho.platform.user.dto.UserDto;

public record AuthResponse(String accessToken, String tokenType, long expiresInMinutes, UserDto user) {}
