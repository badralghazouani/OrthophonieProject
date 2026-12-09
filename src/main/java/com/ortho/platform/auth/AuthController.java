package com.ortho.platform.auth;

import com.ortho.platform.auth.dto.AuthResponse;
import com.ortho.platform.auth.dto.ForgotPasswordRequest;
import com.ortho.platform.auth.dto.LoginRequest;
import com.ortho.platform.auth.dto.RegisterRequest;
import com.ortho.platform.auth.dto.ResetPasswordRequest;
import com.ortho.platform.auth.reset.PasswordResetService;
import com.ortho.platform.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /**
     * Revokes the bearer token sent with the request. Always answers 204, even without a token or
     * with an already expired one, so the client can clear its session unconditionally.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        JwtAuthenticationFilter.bearerToken(request).ifPresent(authService::logout);
        return ResponseEntity.noContent().build();
    }

    /** Always 202: the response never reveals whether the e-mail is registered. */
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
}
