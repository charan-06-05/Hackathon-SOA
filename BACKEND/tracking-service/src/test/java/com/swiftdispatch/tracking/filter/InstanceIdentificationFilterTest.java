package com.swiftdispatch.tracking.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("InstanceIdentificationFilter Tests")
class InstanceIdentificationFilterTest {

    @Test
    @DisplayName("Filter attaches X-Served-By and X-Instance-Port headers to response")
    void testFilterAttachesHeaders() throws ServletException, IOException {
        InstanceIdentificationFilter filter = new InstanceIdentificationFilter();
        ReflectionTestUtils.setField(filter, "configuredPort", "8083");
        ReflectionTestUtils.setField(filter, "applicationName", "tracking-service");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/tracking/SWD-8942-IN");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        assertThat(response.getHeader("X-Served-By")).isEqualTo("tracking-service:8083");
        assertThat(response.getHeader("X-Instance-Port")).isEqualTo("8083");
        verify(chain).doFilter(request, response);
    }

    @Test
    @DisplayName("Filter correctly reports Instance 2 port 8093")
    void testFilterReportsInstance2Port() throws ServletException, IOException {
        InstanceIdentificationFilter filter = new InstanceIdentificationFilter();
        ReflectionTestUtils.setField(filter, "configuredPort", "8093");
        ReflectionTestUtils.setField(filter, "applicationName", "tracking-service");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/tracking/SWD-8942-IN");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        assertThat(response.getHeader("X-Served-By")).isEqualTo("tracking-service:8093");
        assertThat(response.getHeader("X-Instance-Port")).isEqualTo("8093");
        verify(chain).doFilter(request, response);
    }
}
