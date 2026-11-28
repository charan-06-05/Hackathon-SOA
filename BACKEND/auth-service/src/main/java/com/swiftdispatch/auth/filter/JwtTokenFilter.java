
package com.swiftdispatch.auth.filter;

import com.swiftdispatch.auth.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getServletPath();
        String normalized = (path != null && path.endsWith("/") && path.length() > 1)
                ? path.substring(0, path.length() - 1)
                : (path != null ? path : "");

        return normalized.equals("/api/auth/login")
                || normalized.equals("/api/auth/register")
                || normalized.equals("/api/auth/send-otp")
                || normalized.equals("/api/auth/verify-otp")
                || normalized.equals("/api/auth/resend-otp")
                || normalized.equals("/api/auth/health")
                || normalized.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String gatewayRole = request.getHeader("X-User-Role");
        String gatewayEmail = request.getHeader("X-User-Email");

        if (gatewayEmail != null && gatewayRole != null) {
            String roleWithPrefix = gatewayRole.startsWith("ROLE_")
                    ? gatewayRole
                    : "ROLE_" + gatewayRole;

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            gatewayEmail,
                            null,
                            Collections.singletonList(
                                    new SimpleGrantedAuthority(roleWithPrefix)
                            )
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            filterChain.doFilter(request, response);
            return;
        }

        String authHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {
                if (jwtService.isTokenValid(token)) {

                    String email = jwtService.extractEmail(token);
                    String role = jwtService.extractRole(token);

                    String roleWithPrefix = role.startsWith("ROLE_")
                            ? role
                            : "ROLE_" + role;

                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    Collections.singletonList(
                                            new SimpleGrantedAuthority(roleWithPrefix)
                                    )
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            } catch (RuntimeException ex) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
