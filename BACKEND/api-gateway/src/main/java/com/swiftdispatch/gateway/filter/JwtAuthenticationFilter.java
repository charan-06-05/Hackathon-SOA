package com.swiftdispatch.gateway.filter;

import com.swiftdispatch.gateway.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Centralized JWT Authentication Filter in API Gateway.
 *
 * Intercepts incoming requests:
 * 1. Permits public authentication endpoints without a token.
 * 2. Validates Bearer JWT for all protected microservice routes.
 * 3. Enriches downstream requests with user identity headers (X-User-Id, X-User-Email, X-User-Role).
 * 4. Rejects invalid or expired tokens with HTTP 401 Unauthorized.
 */
@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    // Public endpoints that bypass JWT validation
    private static final List<String> PUBLIC_ENDPOINTS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/send-otp",
            "/api/auth/verify-otp",
            "/api/auth/resend-otp",
            "/api/auth/health"
    );

    public JwtAuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            // Options preflight requests pass through immediately
            if ("OPTIONS".equalsIgnoreCase(request.getMethod().name())) {
                return chain.filter(exchange);
            }

            // Allow public authentication endpoints
            if (isPublicEndpoint(path)) {
                return chain.filter(exchange);
            }

            // Check Authorization Header
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                log.warn("Missing Authorization header for protected path: {}", path);
                return onError(exchange, "Missing Authorization header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Invalid Authorization header format for path: {}", path);
                return onError(exchange, "Authorization header must be Bearer token", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            // Validate token signature and expiration
            if (!jwtUtil.validateToken(token)) {
                log.warn("Invalid or expired JWT token for path: {}", path);
                return onError(exchange, "Invalid or expired authentication token", HttpStatus.UNAUTHORIZED);
            }

            // Extract claims and enrich downstream request
            try {
                String email = jwtUtil.extractEmail(token);
                String role = jwtUtil.extractRole(token);
                String userId = jwtUtil.extractUserId(token);

                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-User-Email", email)
                        .header("X-User-Role", role)
                        .header("X-User-Id", userId)
                        .build();

                log.debug("Authenticated request: email={}, role={}, path={}", email, role, path);
                return chain.filter(exchange.mutate().request(mutatedRequest).build());

            } catch (Exception e) {
                log.error("Error processing JWT claims: {}", e.getMessage());
                return onError(exchange, "Error processing authentication credentials", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private boolean isPublicEndpoint(String path) {
        if (path == null) return false;
        String normalized = (path.endsWith("/") && path.length() > 1)
                ? path.substring(0, path.length() - 1)
                : path;

        if (PUBLIC_ENDPOINTS.stream().anyMatch(normalized::equalsIgnoreCase)) return true;
        if (normalized.startsWith("/api/tracking/") || normalized.startsWith("/api/shipments/track/")) return true;
        if (normalized.endsWith("/health") || normalized.contains("/actuator")) return true;
        return false;
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String json = String.format("{\"success\":false,\"error\":\"%s\",\"status\":%d}", err, status.value());
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);

        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}
