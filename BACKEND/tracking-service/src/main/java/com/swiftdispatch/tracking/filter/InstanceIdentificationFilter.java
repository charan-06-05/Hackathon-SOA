package com.swiftdispatch.tracking.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter that attaches instance identification headers and logs request routing.
 * Enables verification of Spring Cloud LoadBalancer round-robin distribution and failover.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InstanceIdentificationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(InstanceIdentificationFilter.class);

    @Value("${server.port:8083}")
    private String configuredPort;

    @Value("${spring.application.name:tracking-service}")
    private String applicationName;

    @Autowired(required = false)
    private ServletWebServerApplicationContext serverContext;

    public String getEffectivePort() {
        if (serverContext != null && serverContext.getWebServer() != null) {
            int port = serverContext.getWebServer().getPort();
            if (port > 0) {
                return String.valueOf(port);
            }
        }
        return configuredPort;
    }

    public String getInstanceId() {
        return applicationName + ":" + getEffectivePort();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String effectivePort = getEffectivePort();
        String instanceId = applicationName + ":" + effectivePort;

        response.setHeader("X-Served-By", instanceId);
        response.setHeader("X-Instance-Port", effectivePort);

        log.info("[LOAD-BALANCER-DISPATCH] Instance [{}] handled {} {}", instanceId, request.getMethod(), request.getRequestURI());

        filterChain.doFilter(request, response);
    }
}
