package com.swiftdispatch.shipment.config;

import com.swiftdispatch.shipment.filter.JwtTokenFilter;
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
            .cors(AbstractHttpConfigurer::disable) // Handled at API Gateway
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public tracking endpoints (e.g., guest tracking lookup by tracking number)
                .requestMatchers(HttpMethod.GET, "/api/shipments/track/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/shipments/*/status", "/api/shipments/*/eta").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/shipments/*/status", "/api/shipments/*/eta").permitAll()
                .requestMatchers("/api/shipments/health", "/api/shipments/health/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()

                // Admin-only operations (delete shipment, reassign, etc.)
                .requestMatchers(HttpMethod.DELETE, "/api/shipments/**").hasRole("ADMIN")

                // Authenticated users (Customer, Courier, Admin)
                .requestMatchers("/api/shipments/**").authenticated()

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
