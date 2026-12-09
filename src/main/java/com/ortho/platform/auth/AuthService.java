package com.ortho.platform.auth;

import com.ortho.platform.auth.dto.AuthResponse;
import com.ortho.platform.auth.dto.LoginRequest;
import com.ortho.platform.auth.dto.RegisterRequest;
import com.ortho.platform.auth.token.TokenRevocationService;
import com.ortho.platform.common.enums.RoleName;
import com.ortho.platform.common.exception.ConflictException;
import com.ortho.platform.config.JwtProperties;
import com.ortho.platform.security.AppUserPrincipal;
import com.ortho.platform.security.JwtService;
import com.ortho.platform.user.Role;
import com.ortho.platform.user.RoleRepository;
import com.ortho.platform.user.User;
import com.ortho.platform.user.UserMapper;
import com.ortho.platform.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final TokenRevocationService tokenRevocationService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JwtProperties jwtProperties,
            TokenRevocationService tokenRevocationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.tokenRevocationService = tokenRevocationService;
    }

    /** Registers a new MEMBER and immediately issues a token. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email already registered");
        }
        Role memberRole =
                roleRepository
                        .findByName(RoleName.MEMBER)
                        .orElseThrow(() -> new IllegalStateException("MEMBER role is not seeded"));

        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEnabled(true);
        user.addRole(memberRole);
        userRepository.save(user);

        AppUserPrincipal principal = new AppUserPrincipal(user);
        return buildResponse(principal, user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email().toLowerCase(), request.password()));
        AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
        User user =
                userRepository
                        .findByEmailIgnoreCase(principal.getUsername())
                        .orElseThrow();
        return buildResponse(principal, user);
    }

    /** Revokes the given access token server-side; invalid or expired tokens are ignored. */
    public void logout(String token) {
        jwtService.parseClaims(token).ifPresent(tokenRevocationService::revoke);
    }

    private AuthResponse buildResponse(AppUserPrincipal principal, User user) {
        String token = jwtService.generateToken(principal);
        return new AuthResponse(
                token, "Bearer", jwtProperties.expirationMinutes(), UserMapper.toDto(user));
    }
}
