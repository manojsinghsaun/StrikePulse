# TRD-007 – Request correlation and structured logging

The backend emits local JSON console logs using Spring Boot's Logstash format. Each HTTP request gets a new server-generated UUID in the `X-Trace-Id` response header and in its logging context (`traceId`). A caller-supplied header is ignored.

`MarketEventLogger` provides three entry points for the later ingestion and signal workers:

| Event | Correlation fields |
| --- | --- |
| `market.tick.ingested` | `traceId`, `eventId`, `instrumentToken`, `ingestSequence`, `source` |
| `market.signal.assessed` | `traceId`, `eventId`, `instrumentToken`, `action`, `inputEventIds` |
| `market.processing.failed` | `traceId`, optional `eventId`, `stage`, `errorType` |

Generate a trace UUID when processing begins and pass it explicitly to the logger across thread or worker boundaries. `TraceContext` sets thread-local logging context only for the current processing scope and restores the previous value on close. A signal can reference tick event IDs from multiple traces. Search those IDs in the ingestion logs to reconstruct the signal's input chain.

Failure logging accepts a throwable only to derive its exception type. Do not pass exception objects, exception messages, raw broker responses, API tokens, authorization headers, callback query strings or free-text signal reasons into logs. The request filter sanitizes exceptions escaping the request chain and logs only their type. The integration tests verify that input event IDs appear in JSON and dummy API tokens do not. Use the same allowlisted logging approach for the upcoming Kite adapter and signal engine.

Reference: [Spring Boot structured logging](https://docs.spring.io/spring-boot/3.5/reference/features/logging.html).
