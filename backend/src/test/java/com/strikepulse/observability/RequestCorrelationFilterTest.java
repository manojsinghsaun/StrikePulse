package com.strikepulse.observability;

import java.util.UUID;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestCorrelationFilterTest {

    private final RequestCorrelationFilter filter = new RequestCorrelationFilter();

    @Test
    void generatesTraceAndRestoresOuterContext() throws Exception {
        var request = new MockHttpServletRequest("GET", "/actuator/health");
        var response = new MockHttpServletResponse();
        request.addHeader(RequestCorrelationFilter.TRACE_HEADER, "untrusted-caller-value");
        UUID outerTrace = UUID.randomUUID();

        try (var ignored = TraceContext.open(outerTrace)) {
            filter.doFilter(request, response, (req, res) -> {
                String trace = MDC.get(TraceContext.TRACE_ID);
                assertThat(UUID.fromString(trace)).isNotEqualTo(outerTrace);
                assertThat(response.getHeader(RequestCorrelationFilter.TRACE_HEADER)).isEqualTo(trace);
                assertThat(trace).isNotEqualTo("untrusted-caller-value");
            });
            assertThat(MDC.get(TraceContext.TRACE_ID)).isEqualTo(outerTrace.toString());
        }
        assertThat(MDC.get(TraceContext.TRACE_ID)).isNull();
    }

    @Test
    void failedRequestCleansContextAndDoesNotPropagateRawException() {
        var request = new MockHttpServletRequest("GET", "/api/kite/callback");
        request.setQueryString("request_token=fake-sensitive-token");
        var response = new MockHttpServletResponse();

        assertThatThrownBy(() -> filter.doFilter(request, response, (req, res) -> {
            throw new IllegalStateException("fake-sensitive-token");
        })).isInstanceOf(ServletException.class)
                .hasMessage("HTTP request failed")
                .hasNoCause();

        assertThat(response.getHeader(RequestCorrelationFilter.TRACE_HEADER)).isNotBlank();
        assertThat(MDC.get(TraceContext.TRACE_ID)).isNull();
    }
}
