package com.swiftdispatch.tracking.config;

import com.swiftdispatch.tracking.filter.JwtTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtTokenFilter jwtTokenFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public tracking endpoints (guest lookups)
                .requestMatchers(HttpMethod.GET, "/api/tracking/{trackingId}").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/tracking/{trackingId}/history").permitAll()
                .requestMatchers("/api/tracking/health", "/api/tracking/health/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()

                // Checkpoint creation & location telemetry (Couriers / Admins / Inter-service)
                .requestMatchers(HttpMethod.POST, "/api/tracking/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/tracking/**").permitAll()

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
