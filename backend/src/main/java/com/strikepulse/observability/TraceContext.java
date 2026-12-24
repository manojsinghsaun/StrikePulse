package com.strikepulse.observability;

import java.util.Objects;
import java.util.UUID;

import org.slf4j.MDC;

/** Scope a trace to the current thread and restore its previous value when processing finishes. */
public final class TraceContext implements AutoCloseable {

    public static final String TRACE_ID = "traceId";

    private final String previousTraceId;

    private TraceContext(UUID traceId) {
        previousTraceId = MDC.get(TRACE_ID);
        MDC.put(TRACE_ID, Objects.requireNonNull(traceId, "traceId").toString());
    }

    public static TraceContext open(UUID traceId) {
        return new TraceContext(traceId);
    }

    @Override
    public void close() {
        if (previousTraceId == null) {
            MDC.remove(TRACE_ID);
        } else {
            MDC.put(TRACE_ID, previousTraceId);
        }
    }
}
