package com.ortho.platform.security;

import com.ortho.platform.common.exception.NotFoundException;
import com.ortho.platform.user.User;
import com.ortho.platform.user.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Resolves the {@link User} entity behind the current security context. */
@Component
public class CurrentUserProvider {

    private final UserRepository userRepository;

    public CurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUserPrincipal currentPrincipal() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof AppUserPrincipal appUserPrincipal) {
            return appUserPrincipal;
        }
        throw new NotFoundException("No authenticated user");
    }

    public User currentUser() {
        return userRepository
                .findByPublicId(currentPrincipal().getPublicId())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }
}
