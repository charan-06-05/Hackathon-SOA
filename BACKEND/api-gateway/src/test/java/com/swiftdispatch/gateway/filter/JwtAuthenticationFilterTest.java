package com.swiftdispatch.gateway.filter;

import com.swiftdispatch.gateway.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("API Gateway JwtAuthenticationFilter Unit Tests")
class JwtAuthenticationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private GatewayFilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        when(filterChain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    @DisplayName("Public login endpoint bypasses JWT validation")
    void testPublicLoginEndpointBypass() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/auth/login").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        verify(filterChain).filter(exchange);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    @DisplayName("Public register endpoint bypasses JWT validation")
    void testPublicRegisterEndpointBypass() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/auth/register").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        verify(filterChain).filter(exchange);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    @DisplayName("Public guest tracking endpoint bypasses JWT validation")
    void testPublicGuestTrackingEndpointBypass() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/shipments/track/SWD-8942-IN").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        verify(filterChain).filter(exchange);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    @DisplayName("OPTIONS preflight requests bypass JWT validation")
    void testOptionsPreflightBypass() {
        MockServerHttpRequest request = MockServerHttpRequest.options("/api/shipments").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        verify(filterChain).filter(exchange);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    @DisplayName("Protected path with missing Authorization header returns 401")
    void testMissingAuthorizationHeader_Returns401() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/shipments").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(filterChain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    @DisplayName("Protected path with non-Bearer Authorization header returns 401")
    void testNonBearerAuthorizationHeader_Returns401() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/shipments")
                .header(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(filterChain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    @DisplayName("Protected path with invalid token returns 401")
    void testInvalidToken_Returns401() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/shipments")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token-string")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.validateToken("invalid-token-string")).thenReturn(false);

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(filterChain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    @DisplayName("Protected path with valid token mutates request with identity headers and proceeds")
    void testValidToken_EnrichesHeadersAndProceeds() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/shipments")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid-jwt-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.validateToken("valid-jwt-token")).thenReturn(true);
        when(jwtUtil.extractEmail("valid-jwt-token")).thenReturn("rajesh@example.com");
        when(jwtUtil.extractRole("valid-jwt-token")).thenReturn("ROLE_CUSTOMER");
        when(jwtUtil.extractUserId("valid-jwt-token")).thenReturn("CUST-1001");

        StepVerifier.create(filter.apply(new JwtAuthenticationFilter.Config()).filter(exchange, filterChain))
                .verifyComplete();

        verify(filterChain).filter(argThat(mutatedExchange -> {
            HttpHeaders headers = mutatedExchange.getRequest().getHeaders();
            return "rajesh@example.com".equals(headers.getFirst("X-User-Email")) &&
                   "ROLE_CUSTOMER".equals(headers.getFirst("X-User-Role")) &&
                   "CUST-1001".equals(headers.getFirst("X-User-Id"));
        }));
    }
}
