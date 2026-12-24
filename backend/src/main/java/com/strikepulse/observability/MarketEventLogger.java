package com.strikepulse.observability;

import java.util.Objects;
import java.util.UUID;

import com.strikepulse.domain.market.Signal;
import com.strikepulse.domain.market.Tick;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Records an allowlist of correlation fields without logging raw broker messages or exceptions. */
@Component
public class MarketEventLogger {

    public enum FailureStage { INGESTION, SIGNAL }

    private static final Logger LOGGER = LoggerFactory.getLogger(MarketEventLogger.class);

    public void recordIngested(UUID traceId, Tick tick) {
        Objects.requireNonNull(tick, "tick");
        try (var ignored = TraceContext.open(traceId)) {
            LOGGER.atInfo()
                    .addKeyValue("event", "market.tick.ingested")
                    .addKeyValue("eventId", tick.eventId().toString())
                    .addKeyValue("instrumentToken", tick.instrument().instrumentToken())
                    .addKeyValue("ingestSequence", tick.ingestSequence())
                    .addKeyValue("source", tick.source().name())
                    .log("Market tick ingested");
        }
    }

    public void recordSignal(UUID traceId, Signal signal) {
        Objects.requireNonNull(signal, "signal");
        try (var ignored = TraceContext.open(traceId)) {
            LOGGER.atInfo()
                    .addKeyValue("event", "market.signal.assessed")
                    .addKeyValue("eventId", signal.eventId().toString())
                    .addKeyValue("instrumentToken", signal.instrument().instrumentToken())
                    .addKeyValue("action", signal.action().name())
                    .addKeyValue("inputEventIds", signal.evidenceIds().stream().map(UUID::toString).toList())
                    .log("Market signal assessed");
        }
    }

    public void recordFailure(UUID traceId, UUID eventId, FailureStage stage, Throwable failure) {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(failure, "failure");
        try (var ignored = TraceContext.open(traceId)) {
            LOGGER.atWarn()
                    .addKeyValue("event", "market.processing.failed")
                    .addKeyValue("eventId", eventId == null ? null : eventId.toString())
                    .addKeyValue("stage", stage.name())
                    .addKeyValue("errorType", failure.getClass().getSimpleName())
                    .log("Market event processing failed");
        }
    }
}
