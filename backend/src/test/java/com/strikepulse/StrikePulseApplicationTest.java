package com.strikepulse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strikepulse.domain.market.Instrument;
import com.strikepulse.domain.market.Price;
import com.strikepulse.domain.market.Signal;
import com.strikepulse.domain.market.Tick;
import com.strikepulse.observability.MarketEventLogger;
import com.strikepulse.observability.RequestCorrelationFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "logging.level.com.strikepulse.observability=INFO")
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class StrikePulseApplicationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private MarketEventLogger marketEventLogger;

    @Test
    void healthEndpointReportsUp() {
        var response = restTemplate.getForEntity("/actuator/health", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().path("status").asText()).isEqualTo("UP");
        assertThat(response.getBody().path("components").path("db").path("status").asText()).isEqualTo("UP");
        assertThat(response.getBody().path("components").path("db").has("details")).isFalse();
        assertThat(UUID.fromString(response.getHeaders().getFirst(RequestCorrelationFilter.TRACE_HEADER))).isNotNull();
    }

    @Test
    void structuredLogsTraceSignalToInputAndExcludeSensitiveData(CapturedOutput output) throws Exception {
        UUID traceId = UUID.randomUUID();
        UUID tickId = UUID.randomUUID();
        UUID signalId = UUID.randomUUID();
        Instant observedAt = Instant.parse("2026-12-24T04:30:00Z");
        Instant receivedAt = observedAt.plusMillis(100);
        var instrument = new Instrument.Index(1, "101", "NIFTY 50", Instrument.Underlying.NIFTY_50);
        var tick = new Tick(tickId, 1, instrument, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.LTP,
                null, null, receivedAt, new Price(new BigDecimal("26000"), Price.Unit.INDEX_POINTS),
                null, null, null, null);
        String fakeToken = "fake-kite-token-never-log";
        var signal = new Signal(signalId, instrument, observedAt, receivedAt, Signal.Action.NO_TRADE,
                null, List.of(tickId), List.of("Untrusted reason " + fakeToken));

        marketEventLogger.recordIngested(traceId, tick);
        marketEventLogger.recordSignal(traceId, signal);
        marketEventLogger.recordFailure(traceId, tickId, MarketEventLogger.FailureStage.INGESTION,
                new IllegalStateException("request_token=" + fakeToken,
                        new RuntimeException("Authorization: token " + fakeToken)));

        ObjectMapper mapper = new ObjectMapper();
        JsonNode input = logEvent(output.getAll(), mapper, "market.tick.ingested", tickId);
        JsonNode assessment = logEvent(output.getAll(), mapper, "market.signal.assessed", signalId);
        JsonNode failure = logEvent(output.getAll(), mapper, "market.processing.failed", tickId);
        assertThat(input.path("traceId").asText()).isEqualTo(traceId.toString());
        assertThat(assessment.path("traceId").asText()).isEqualTo(traceId.toString());
        assertThat(assessment.path("inputEventIds").get(0).asText()).isEqualTo(input.path("eventId").asText());
        assertThat(failure.path("traceId").asText()).isEqualTo(traceId.toString());
        assertThat(failure.path("errorType").asText()).isEqualTo("IllegalStateException");
        assertThat(failure.has("stack_trace")).isFalse();
        assertThat(output.getAll()).doesNotContain(fakeToken);
    }

    private JsonNode logEvent(String logs, ObjectMapper mapper, String event, UUID eventId) throws Exception {
        for (String line : logs.split("\\R")) {
            if (line.startsWith("{")) {
                JsonNode entry = mapper.readTree(line);
                if (event.equals(entry.path("event").asText()) && eventId.toString().equals(entry.path("eventId").asText())) {
                    return entry;
                }
            }
        }
        throw new AssertionError("Structured event missing: " + event);
    }

    @Test
    void actuatorDoesNotExposeEnvironmentOrConfiguration() {
        assertThat(restTemplate.getForEntity("/actuator/env", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.getForEntity("/actuator/configprops", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void rejectsInvalidServerPort() {
        assertThatThrownBy(() -> {
            try (var context = SpringApplication.run(StrikePulseApplication.class,
                    "--spring.profiles.active=test", "--server.port=not-a-port")) {
                // Close the context if startup unexpectedly succeeds.
            }
        }).hasStackTraceContaining("Property server.port with value 'not-a-port' is invalid");
    }
}
