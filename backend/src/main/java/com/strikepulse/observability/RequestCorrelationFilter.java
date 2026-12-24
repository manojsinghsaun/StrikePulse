package com.strikepulse.observability;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {

    public static final String TRACE_HEADER = "X-Trace-Id";
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestCorrelationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        UUID traceId = UUID.randomUUID();
        response.setHeader(TRACE_HEADER, traceId.toString());

        try (var ignored = TraceContext.open(traceId)) {
            try {
                chain.doFilter(request, response);
                LOGGER.atInfo()
                        .addKeyValue("event", "http.request.completed")
                        .addKeyValue("httpStatus", response.getStatus())
                        .log("HTTP request completed");
            } catch (IOException failure) {
                logFailure(failure);
                throw new IOException("HTTP request failed");
            } catch (ServletException | RuntimeException failure) {
                logFailure(failure);
                throw new ServletException("HTTP request failed");
            }
        }
    }

    private void logFailure(Exception failure) {
        LOGGER.atWarn()
                .addKeyValue("event", "http.request.failed")
                .addKeyValue("errorType", failure.getClass().getSimpleName())
                .log("HTTP request failed");
    }
}
