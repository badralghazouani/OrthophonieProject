package com.ortho.platform.security;

import com.ortho.platform.auth.token.TokenRevocationService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Validates the {@code Authorization: Bearer <jwt>} header and populates the SecurityContext.
 *
 * <p>A token is only accepted when its signature and expiry are valid, it has not been revoked
 * by a logout, its user still exists and is enabled, and its token version matches the user's
 * current one (a password reset bumps the version, invalidating every older token).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final AppUserDetailsService userDetailsService;
    private final TokenRevocationService tokenRevocationService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            AppUserDetailsService userDetailsService,
            TokenRevocationService tokenRevocationService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.tokenRevocationService = tokenRevocationService;
    }

    /** Extracts the raw bearer token from the request, if any. */
    public static Optional<String> bearerToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (header == null || !header.startsWith(PREFIX)) {
            return Optional.empty();
        }
        return Optional.of(header.substring(PREFIX.length()));
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            bearerToken(request)
                    .flatMap(jwtService::parseClaims)
                    .filter(claims -> !tokenRevocationService.isRevoked(claims.getId()))
                    .flatMap(this::loadPrincipal)
                    .ifPresent(
                            principal -> {
                                UsernamePasswordAuthenticationToken authentication =
                                        new UsernamePasswordAuthenticationToken(
                                                principal, null, principal.getAuthorities());
                                authentication.setDetails(
                                        new WebAuthenticationDetailsSource().buildDetails(request));
                                SecurityContextHolder.getContext().setAuthentication(authentication);
                            });
        }

        filterChain.doFilter(request, response);
    }

    private Optional<AppUserPrincipal> loadPrincipal(Claims claims) {
        try {
            AppUserPrincipal principal =
                    (AppUserPrincipal) userDetailsService.loadUserByUsername(claims.getSubject());
            if (!principal.isEnabled()
                    || principal.getTokenVersion() != JwtService.tokenVersion(claims)) {
                return Optional.empty();
            }
            return Optional.of(principal);
        } catch (UsernameNotFoundException ex) {
            return Optional.empty();
        }
    }
}
