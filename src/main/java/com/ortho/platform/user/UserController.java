package com.ortho.platform.user;

import com.ortho.platform.common.exception.NotFoundException;
import com.ortho.platform.security.AppUserPrincipal;
import com.ortho.platform.user.dto.UserDto;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal AppUserPrincipal principal) {
        User user =
                userRepository
                        .findByPublicId(principal.getPublicId())
                        .orElseThrow(() -> new NotFoundException("User not found"));
        return UserMapper.toDto(user);
    }
}
