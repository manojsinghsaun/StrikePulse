# Trading Intelligence – 100 Agile User Stories

**Scope:** Java 17 + Spring Boot, Zerodha Kite Connect, NIFTY/BANKNIFTY, 5m/15m candles, EMA 5, OI snapshots, rule engine, AI explanations and human-approved PAPER trades only.

**Definition of Done:** implementation committed; acceptance test green; negative/failure test green; input freshness and audit evidence captured; documentation updated; no change weakening risk limits; linked bugs closed with regression tests.

**Recommended workflow:** branch `feature/TRD-001-short-slug` → commit `feat(TRD-001): summary` → PR with test evidence → close user story after review. Each story is independently reviewable; dependencies still apply.

**AI contract:** Java computes numbers and risk gates; model only explains validated evidence. ChatGPT conversation itself cannot consume your stream continuously; a backend OpenAI API integration is required.

**Data policy:** collect and store option ticks/OI before expiry, because expired option history cannot be relied upon. Keep NIFTY/BANKNIFTY instrument master dynamic, not hardcoded. Respect provider market-data terms and API limits.

## Release gates

- **Sprint S01: Foundation, governance & repository.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S02: Kite authentication & instrument catalog.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S03: Streaming, timestamps & data quality.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S04: Candles, EMA & indicators.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S05: Option universe, OI & expiry snapshots.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S06: Price structure & support/resistance.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S07: Rule-based CE/PE candidate engine.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S08: Risk rules & paper-trade execution.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S09: AI explanation, dashboard & notifications.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.
- **Sprint S10: Quality, fault injection & release gates.** Gate: all 10 stories pass acceptance and negative tests; P0 incidents resolved.

---

## Sprint S01 – E01 Foundation, governance & repository

### TRD-001 — Define product scope

**Story:** As the trading-system owner, I want to write a one-page scope covering NIFTY, BANK NIFTY, manual decisions, no automatic orders. so that market analysis and decisions are reliable and auditable.

**Implementation:** Write a one-page scope covering NIFTY, BANK NIFTY, manual decisions, no automatic orders.

**Acceptance:** README lists included/excluded workflows and explicit no-order policy.

**Negative test:** Reject a proposed automated trade placement feature as out of scope.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** None  |  **Status:** Done

**Evidence:** README.md scope review passed acceptance and negative checks. Commit `51c58a2`.

**Commit template:** `feat(TRD-001): define product scope`

---

### TRD-002 — Initialize Git repository

**Story:** As the trading-system owner, I want to create standard Java monorepo structure with backend, frontend, docs and infra. so that market analysis and decisions are reliable and auditable.

**Implementation:** Create standard Java monorepo structure with backend, frontend, docs and infra.

**Acceptance:** Clean clone has tracked directories, .gitignore and branching conventions.

**Negative test:** Ensure secrets and generated build files cannot be committed.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-001  |  **Status:** Done

**Evidence:** Clean clone and Git ignore tests passed (12 ignored, 6 trackable). Commit `7a55a86`.

**Commit template:** `feat(TRD-002): initialize git repository`

---

### TRD-003 — Bootstrap Spring Boot API

**Story:** As the trading-system owner, I want to start Java 17 Spring Boot service with actuator health endpoint. so that market analysis and decisions are reliable and auditable.

**Implementation:** Start Java 17 Spring Boot service with actuator health endpoint.

**Acceptance:** Service starts via one command and /actuator/health returns UP.

**Negative test:** Startup fails visibly when required config is invalid.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-002  |  **Status:** Done

**Evidence:** Implemented with Java 21 per owner decision. `mvn clean verify`: 2 tests passed. Packaged JAR returned health UP and rejected an invalid port with exit code 1. Commit `a7da052`.

**Commit template:** `feat(TRD-003): bootstrap spring boot api`

---

### TRD-004 — Separate configurations and secrets

**Story:** As the trading-system owner, I want to define dev/test/paper profiles, env variables and secret masking. so that market analysis and decisions are reliable and auditable.

**Implementation:** Define dev/test/paper profiles, env variables and secret masking.

**Acceptance:** Credentials load only from env/secret manager and never appear in logs.

**Negative test:** Missing credentials produce a clear error without leaking values.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-003  |  **Status:** Done

**Evidence:** Seven automated tests passed. Packaged paper profile health UP with dummy credentials, missing secret exit 1, and no dummy secrets in logs. Commit `93f2014`.

**Commit template:** `feat(TRD-004): separate configurations and secrets`

---

### TRD-005 — Set up native MySQL

**Story:** As the trading-system owner, I want to connect the application to native local MySQL and a versioned migration runner so that market analysis and decisions are reliable and auditable.

**Implementation:** Use the Windows MySQL service, provision a dedicated schema and account, and configure Spring Boot JDBC and Flyway.

**Acceptance:** The native MySQL service is reachable, the project schema authenticates, Flyway migrations apply, and the database-enabled backend starts.

**Negative test:** Migration rollback/restart preserves stored rows.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-003  |  **Status:** Done

**Evidence:** Isolated native MySQL 8.0.33 verification passed Flyway migration, transaction rollback, server restart persistence and repeat migration. Actual local service provisioned and migration V1 validated. All profiles require MySQL and explicitly reported DB UP; startup rejects missing database credentials. Commits `c418f4a` and `41aebac`.

**Commit template:** `feat(TRD-005): set up native mysql`

---

### TRD-006 — Establish market domain model

**Story:** As the trading-system owner, I want to create Price, Instrument, Tick, Candle, OISnapshot and Signal DTOs with units. so that market analysis and decisions are reliable and auditable.

**Implementation:** Create Price, Instrument, Tick, Candle, OISnapshot and Signal DTOs with units.

**Acceptance:** Contracts distinguish exchange timestamp, receipt timestamp, and index from option.

**Negative test:** Reject negative prices or nonsensical quantities.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-003  |  **Status:** Done

**Evidence:** Fifteen automated tests passed (eight new market-domain tests). Kite index and option field mapping documented, with separate timestamps, missing-field semantics and validation. Commit `31f2d0c`.

**Commit template:** `feat(TRD-006): establish market domain model`

---

### TRD-007 — Introduce request correlation

**Story:** As the trading-system owner, I want to add structured logs and trace IDs through ingestion and signals. so that market analysis and decisions are reliable and auditable.

**Implementation:** Add structured logs and trace IDs through ingestion and signals.

**Acceptance:** One signal can be traced to its input event IDs in log output.

**Negative test:** No API token is logged even on exceptions.

**Priority:** P1  |  **Estimate:** S  |  **Depends on:** TRD-004, TRD-006  |  **Status:** Done

**Evidence:** Eighteen automated tests passed. JSON logs connected simulated signals to input tick IDs. HTTP trace IDs, context cleanup and token-safe failure logs were verified. Commit `92dd3f3`.

**Commit template:** `feat(TRD-007): introduce request correlation`

---

### TRD-008 — Build developer test fixtures

**Story:** As the trading-system owner, I want to create fixed market fixtures including normal trading, breakout and gaps. so that market analysis and decisions are reliable and auditable.

**Implementation:** Create fixed market fixtures including normal trading, breakout and gaps.

**Acceptance:** Test fixtures reproducibly load without Kite credentials.

**Negative test:** Faulty fixtures fail schema validation.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-006  |  **Status:** Done

**Evidence:** Nine isolated fixture tests passed without Kite or database credentials; full verification passed 27 tests. JSON schema rejected invalid data; expected candles, OI and gap semantics verified. Fixtures excluded from application JAR. Commit `9789e3e`.

**Commit template:** `feat(TRD-008): build developer test fixtures`

---

### TRD-009 — Create CI quality checks

**Story:** As the trading-system owner, I want to run unit tests, format, static analysis and secret scan on pull requests. so that market analysis and decisions are reliable and auditable.

**Implementation:** Run unit tests, format, static analysis and secret scan on pull requests.

**Acceptance:** PR fails if tests fail or a credential is committed.

**Negative test:** Intentional failing test blocks merge.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-003, TRD-008  |  **Status:** Not Started

**Commit template:** `feat(TRD-009): create ci quality checks`

---

### TRD-010 — Publish Definition of Done

**Story:** As the trading-system owner, I want to set checklist for code, tests, data provenance, doc and commit hash. so that market analysis and decisions are reliable and auditable.

**Implementation:** Set checklist for code, tests, data provenance, doc and commit hash.

**Acceptance:** Story cannot be marked Done without acceptance evidence and passing tests.

**Negative test:** Blocked stories require linked bug ID.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-009  |  **Status:** Not Started

**Commit template:** `feat(TRD-010): publish definition of done`

---

## Sprint S02 – E02 Kite authentication & instrument catalog

### TRD-011 — Configure Kite app integration

**Story:** As the trading-system owner, I want to provide dedicated Kite API client config for paper-only market access. so that market analysis and decisions are reliable and auditable.

**Implementation:** Provide dedicated Kite API client config for paper-only market access.

**Acceptance:** Configured keys remain server side; test stub works offline.

**Negative test:** No credentials exposed in browser payloads.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-004  |  **Status:** Not Started

**Commit template:** `feat(TRD-011): configure kite app integration`

---

### TRD-012 — Implement user login callback

**Story:** As the trading-system owner, I want to handle Kite's request-token exchange in a secure server callback. so that market analysis and decisions are reliable and auditable.

**Implementation:** Handle Kite's request-token exchange in a secure server callback.

**Acceptance:** Valid callback creates authenticated session using official flow.

**Negative test:** Invalid/replayed token results in non-sensitive error.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-011  |  **Status:** Not Started

**Commit template:** `feat(TRD-012): implement user login callback`

---

### TRD-013 — Manage Kite access-token lifecycle

**Story:** As the trading-system owner, I want to store access token securely with explicit expiry and logout. so that market analysis and decisions are reliable and auditable.

**Implementation:** Store access token securely with explicit expiry and logout.

**Acceptance:** Expired token marks data feed unavailable and requests re-login.

**Negative test:** 403 response never leads to silent reuse of stale session.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-012  |  **Status:** Not Started

**Commit template:** `feat(TRD-013): manage kite access-token lifecycle`

---

### TRD-014 — Add pre-market session validation

**Story:** As the trading-system owner, I want to run login and entitlement check before subscribing to markets. so that market analysis and decisions are reliable and auditable.

**Implementation:** Run login and entitlement check before subscribing to markets.

**Acceptance:** Dashboard clearly shows authenticated/needs-login.

**Negative test:** No live signal if authentication is missing.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-013  |  **Status:** Not Started

**Commit template:** `feat(TRD-014): add pre-market session validation`

---

### TRD-015 — Download instrument master

**Story:** As the trading-system owner, I want to fetch and persist the daily gzipped instrument CSV from Kite. so that market analysis and decisions are reliable and auditable.

**Implementation:** Fetch and persist the daily gzipped instrument CSV from Kite.

**Acceptance:** Rows retain exchange, tradingsymbol, token, strike, type, expiry and lot size.

**Negative test:** Partial master download does not replace last good catalog.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-011, TRD-005  |  **Status:** Not Started

**Commit template:** `feat(TRD-015): download instrument master`

---

### TRD-016 — Resolve NIFTY and BANKNIFTY tokens

**Story:** As the trading-system owner, I want to map index spot and eligible option contracts using master data. so that market analysis and decisions are reliable and auditable.

**Implementation:** Map index spot and eligible option contracts using master data.

**Acceptance:** Symbols resolve without fixed instrument tokens or hard-coded lot sizes.

**Negative test:** Unknown instrument disables that market safely.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-015  |  **Status:** Not Started

**Commit template:** `feat(TRD-016): resolve nifty and banknifty tokens`

---

### TRD-017 — Build expiry selection

**Story:** As the trading-system owner, I want to choose nearest valid tradable expiry from current instrument master. so that market analysis and decisions are reliable and auditable.

**Implementation:** Choose nearest valid tradable expiry from current instrument master.

**Acceptance:** Displayed expiry matches actual available contracts from catalog.

**Negative test:** No assumptions about weekly expiry weekday.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-016  |  **Status:** Not Started

**Commit template:** `feat(TRD-017): build expiry selection`

---

### TRD-018 — Detect strike increments dynamically

**Story:** As the trading-system owner, I want to discover available strike spacing from listed contracts. so that market analysis and decisions are reliable and auditable.

**Implementation:** Discover available strike spacing from listed contracts.

**Acceptance:** Strike selection works despite changed increments or sparse chains.

**Negative test:** Skip nonexistent strike rather than fabricate it.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-016  |  **Status:** Not Started

**Commit template:** `feat(TRD-018): detect strike increments dynamically`

---

### TRD-019 — Manage stream subscription set

**Story:** As the trading-system owner, I want to generate a unique set of index and option tokens for active markets. so that market analysis and decisions are reliable and auditable.

**Implementation:** Generate a unique set of index and option tokens for active markets.

**Acceptance:** Subscriptions update when selected expiry/ATM changes.

**Negative test:** No duplicate subscribe storms after reconnection.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-016, TRD-017, TRD-018  |  **Status:** Not Started

**Commit template:** `feat(TRD-019): manage stream subscription set`

---

### TRD-020 — Build REST historical fetcher

**Story:** As the trading-system owner, I want to fetch available historical candles within documented API limits. so that market analysis and decisions are reliable and auditable.

**Implementation:** Fetch available historical candles within documented API limits.

**Acceptance:** Support controlled backfill and retry respecting rate limit.

**Negative test:** HTTP 429 backs off rather than hammering API.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-013, TRD-015  |  **Status:** Not Started

**Commit template:** `feat(TRD-020): build rest historical fetcher`

---

## Sprint S03 – E03 Streaming, timestamps & data quality

### TRD-021 — Connect to Kite WebSocket

**Story:** As the trading-system owner, I want to connect to index and option quote stream with session credentials. so that market analysis and decisions are reliable and auditable.

**Implementation:** Connect to index and option quote stream with session credentials.

**Acceptance:** Connection status and subscriptions visible in diagnostics.

**Negative test:** Disconnected feed emits no live-trade-ready signal.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-013, TRD-019  |  **Status:** Not Started

**Commit template:** `feat(TRD-021): connect to kite websocket`

---

### TRD-022 — Decode mixed instrument quote packets

**Story:** As the trading-system owner, I want to parse binary index quotes and derivative full-mode packets. so that market analysis and decisions are reliable and auditable.

**Implementation:** Parse binary index quotes and derivative full-mode packets.

**Acceptance:** Parser extracts price, OI where offered, token and exchange time.

**Negative test:** Index packet does not falsely contain derivative OI.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-021  |  **Status:** Not Started

**Commit template:** `feat(TRD-022): decode mixed instrument quote packets`

---

### TRD-023 — Normalize market ticks

**Story:** As the trading-system owner, I want to map packets to single typed market event with instrument identity. so that market analysis and decisions are reliable and auditable.

**Implementation:** Map packets to single typed market event with instrument identity.

**Acceptance:** All downstream consumers use one validated tick DTO.

**Negative test:** Missing fields represented as unknown not zero.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-022, TRD-006  |  **Status:** Not Started

**Commit template:** `feat(TRD-023): normalize market ticks`

---

### TRD-024 — Use exchange and receipt timestamps

**Story:** As the trading-system owner, I want to persist exchange timestamp plus receive time and ingest sequence. so that market analysis and decisions are reliable and auditable.

**Implementation:** Persist exchange timestamp plus receive time and ingest sequence.

**Acceptance:** Every event identifies age and ordering reliably.

**Negative test:** Bad clock skew triggers warning; never silently rewrites market time.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-023  |  **Status:** Not Started

**Commit template:** `feat(TRD-024): use exchange and receipt timestamps`

---

### TRD-025 — Implement reconnect with backoff

**Story:** As the trading-system owner, I want to reconnect stream on transient failure and restore subscriptions. so that market analysis and decisions are reliable and auditable.

**Implementation:** Reconnect stream on transient failure and restore subscriptions.

**Acceptance:** Feed resumes with bounded exponential backoff and no duplicates.

**Negative test:** Auth error transitions to needs-login, not infinite retry.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-021, TRD-019  |  **Status:** Not Started

**Commit template:** `feat(TRD-025): implement reconnect with backoff`

---

### TRD-026 — Detect missing heartbeat

**Story:** As the trading-system owner, I want to monitor WebSocket health and quote inactivity per instrument. so that market analysis and decisions are reliable and auditable.

**Implementation:** Monitor WebSocket health and quote inactivity per instrument.

**Acceptance:** Feed status becomes stale after configurable freshness threshold.

**Negative test:** Quiet market/unchanged quote is not misrepresented as an active trade.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-021, TRD-024  |  **Status:** Not Started

**Commit template:** `feat(TRD-026): detect missing heartbeat`

---

### TRD-027 — Block stale input decisions

**Story:** As the trading-system owner, I want to track freshness for each index, strike, OI and candle independently. so that market analysis and decisions are reliable and auditable.

**Implementation:** Track freshness for each index, strike, OI and candle independently.

**Acceptance:** Signals are gated if needed data is too old or incomplete.

**Negative test:** Replay stale OI with fresh price -> no-trade alert.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-024, TRD-026  |  **Status:** Not Started

**Commit template:** `feat(TRD-027): block stale input decisions`

---

### TRD-028 — Deduplicate and order updates

**Story:** As the trading-system owner, I want to handle duplicate, delayed and out-of-order ticks by instrument. so that market analysis and decisions are reliable and auditable.

**Implementation:** Handle duplicate, delayed and out-of-order ticks by instrument.

**Acceptance:** Store deterministic latest state without corrupting OHLC candles.

**Negative test:** Late older quote cannot overwrite latest price.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-023, TRD-024  |  **Status:** Not Started

**Commit template:** `feat(TRD-028): deduplicate and order updates`

---

### TRD-029 — Archive raw feed safely

**Story:** As the trading-system owner, I want to record normalized tick stream and source metadata for later replay. so that market analysis and decisions are reliable and auditable.

**Implementation:** Record normalized tick stream and source metadata for later replay.

**Acceptance:** Events have immutable IDs, UTC/IST display conversion and retention policy.

**Negative test:** Storage outage creates visible health failure.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-005, TRD-023  |  **Status:** Not Started

**Commit template:** `feat(TRD-029): archive raw feed safely`

---

### TRD-030 — Replay market data deterministically

**Story:** As the trading-system owner, I want to provide offline replay that re-emits stored events in recorded order. so that market analysis and decisions are reliable and auditable.

**Implementation:** Provide offline replay that re-emits stored events in recorded order.

**Acceptance:** Same input plus strategy version yields same computed output.

**Negative test:** Missing event segments flagged as gaps.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-029, TRD-008  |  **Status:** Not Started

**Commit template:** `feat(TRD-030): replay market data deterministically`

---

## Sprint S04 – E04 Candles, EMA & indicators

### TRD-031 — Define exchange-session time grid

**Story:** As the trading-system owner, I want to bucket ticks by Asia/Kolkata exchange session and trading calendar. so that market analysis and decisions are reliable and auditable.

**Implementation:** Bucket ticks by Asia/Kolkata exchange session and trading calendar.

**Acceptance:** 5m and 15m boundaries align to 9:15 AM start, not service startup.

**Negative test:** Non-trading days and off-hours do not emit candles.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-023, TRD-024  |  **Status:** Not Started

**Commit template:** `feat(TRD-031): define exchange-session time grid`

---

### TRD-032 — Aggregate 1-minute spot candles

**Story:** As the trading-system owner, I want to build OHLC from spot ticks with open/close traceability. so that market analysis and decisions are reliable and auditable.

**Implementation:** Build OHLC from spot ticks with open/close traceability.

**Acceptance:** Candles have first/last tick IDs and complete status.

**Negative test:** Missing minute triggers explicit incomplete candle.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-031, TRD-028  |  **Status:** Not Started

**Commit template:** `feat(TRD-032): aggregate 1-minute spot candles`

---

### TRD-033 — Aggregate 5-minute candles

**Story:** As the trading-system owner, I want to build canonical five-minute OHLCV when volume exists. so that market analysis and decisions are reliable and auditable.

**Implementation:** Build canonical five-minute OHLCV when volume exists.

**Acceptance:** 09:15–09:20 candle closes exactly at its boundary.

**Negative test:** Partial candle never passed as completed signal.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-032  |  **Status:** Not Started

**Commit template:** `feat(TRD-033): aggregate 5-minute candles`

---

### TRD-034 — Aggregate 15-minute candles

**Story:** As the trading-system owner, I want to build 15m candles from canonical minute or 5m data. so that market analysis and decisions are reliable and auditable.

**Implementation:** Build 15m candles from canonical minute or 5m data.

**Acceptance:** 15m OHLC equals reconstruction from source stream.

**Negative test:** Gap-containing 15m candle is marked incomplete.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-033  |  **Status:** Not Started

**Commit template:** `feat(TRD-034): aggregate 15-minute candles`

---

### TRD-035 — Separate forming and closed candles

**Story:** As the trading-system owner, I want to expose explicit candle state and closed-candle event. so that market analysis and decisions are reliable and auditable.

**Implementation:** Expose explicit candle state and closed-candle event.

**Acceptance:** Strategy receives only closed candles where confirmation required.

**Negative test:** Tick at 10:29:59 cannot masquerade as 10:30 close.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-033, TRD-034  |  **Status:** Not Started

**Commit template:** `feat(TRD-035): separate forming and closed candles`

---

### TRD-036 — Calculate EMA 5

**Story:** As the trading-system owner, I want to compute EMA(5) on closed candle close prices per timeframe. so that market analysis and decisions are reliable and auditable.

**Implementation:** Compute EMA(5) on closed candle close prices per timeframe.

**Acceptance:** EMA matches independently calculated reference series within tolerance.

**Negative test:** Warm-up period marked unavailable, never fabricated.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-034, TRD-035  |  **Status:** Not Started

**Commit template:** `feat(TRD-036): calculate ema 5`

---

### TRD-037 — Add EMA 20 and EMA 200

**Story:** As the trading-system owner, I want to provide optional EMAs for context and chart overlays. so that market analysis and decisions are reliable and auditable.

**Implementation:** Provide optional EMAs for context and chart overlays.

**Acceptance:** Different periods/timeframes remain isolated.

**Negative test:** Insufficient history disables EMA instead of using wrong default.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-034, TRD-035  |  **Status:** Not Started

**Commit template:** `feat(TRD-037): add ema 20 and ema 200`

---

### TRD-038 — Compute EMA slope and price distance

**Story:** As the trading-system owner, I want to compute normalized EMA slope and distance from EMA. so that market analysis and decisions are reliable and auditable.

**Implementation:** Compute normalized EMA slope and distance from EMA.

**Acceptance:** Downward and upward slopes correctly signed in test fixtures.

**Negative test:** Flat/noisy segment does not become strong trend by rounding.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-036, TRD-037  |  **Status:** Not Started

**Commit template:** `feat(TRD-038): compute ema slope and price distance`

---

### TRD-039 — Detect candle body, wick and range

**Story:** As the trading-system owner, I want to calculate body ratio, upper/lower wick and ATR-like volatility context. so that market analysis and decisions are reliable and auditable.

**Implementation:** Calculate body ratio, upper/lower wick and ATR-like volatility context.

**Acceptance:** Patterns have numeric features, not subjective labels alone.

**Negative test:** Zero-range candle is handled without divide-by-zero.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-033, TRD-034  |  **Status:** Not Started

**Commit template:** `feat(TRD-039): detect candle body, wick and range`

---

### TRD-040 — Validate candle calculations end to end

**Story:** As the trading-system owner, I want to compare 5m/15m output on replay with independently generated fixture. so that market analysis and decisions are reliable and auditable.

**Implementation:** Compare 5m/15m output on replay with independently generated fixture.

**Acceptance:** All candles reproducible; gap policy documented.

**Negative test:** Late data correction never silently changes issued signal.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-030, TRD-033, TRD-034, TRD-039  |  **Status:** Not Started

**Commit template:** `feat(TRD-040): validate candle calculations end to end`

---

## Sprint S05 – E05 Option universe, OI & expiry snapshots

### TRD-041 — Choose dynamic ATM strike window

**Story:** As the trading-system owner, I want to resolve ATM plus four listed strikes either side, per index and expiry. so that market analysis and decisions are reliable and auditable.

**Implementation:** Resolve ATM plus four listed strikes either side, per index and expiry.

**Acceptance:** Both indices have independently correct nearby strike windows.

**Negative test:** ATM rollover retains previous window for audit.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-017, TRD-018  |  **Status:** Not Started

**Commit template:** `feat(TRD-041): choose dynamic atm strike window`

---

### TRD-042 — Subscribe to CE and PE contracts

**Story:** As the trading-system owner, I want to use full quote mode for all selected CE/PE contracts. so that market analysis and decisions are reliable and auditable.

**Implementation:** Use full quote mode for all selected CE/PE contracts.

**Acceptance:** Each selected strike has correct CE and PE instrument identity.

**Negative test:** Missing CE/PE leg displayed incomplete; no invented zero OI.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-041, TRD-019, TRD-022  |  **Status:** Not Started

**Commit template:** `feat(TRD-042): subscribe to ce and pe contracts`

---

### TRD-043 — Persist five-minute OI snapshot

**Story:** As the trading-system owner, I want to sample latest valid OI at session-aligned 5m boundaries. so that market analysis and decisions are reliable and auditable.

**Implementation:** Sample latest valid OI at session-aligned 5m boundaries.

**Acceptance:** One immutable snapshot per instrument, expiry and time slot.

**Negative test:** Missing data gives missing snapshot status rather than copy-forward silently.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-042, TRD-031, TRD-027  |  **Status:** Not Started

**Commit template:** `feat(TRD-043): persist five-minute oi snapshot`

---

### TRD-044 — Calculate delta OI and delta premium

**Story:** As the trading-system owner, I want to compute current minus prior snapshot for same contract. so that market analysis and decisions are reliable and auditable.

**Implementation:** Compute current minus prior snapshot for same contract.

**Acceptance:** Delta references same token/symbol/expiry and compares synchronized times.

**Negative test:** Newly subscribed contract does not compare with unrelated historical OI.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-043  |  **Status:** Not Started

**Commit template:** `feat(TRD-044): calculate delta oi and delta premium`

---

### TRD-045 — Flag stale and missing OI

**Story:** As the trading-system owner, I want to compute quote timestamp, age and OI change freshness. so that market analysis and decisions are reliable and auditable.

**Implementation:** Compute quote timestamp, age and OI change freshness.

**Acceptance:** Signal can distinguish unchanged valid OI from stale OI.

**Negative test:** One delayed option leg blocks misleading combined OI conclusion.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-043, TRD-027  |  **Status:** Not Started

**Commit template:** `feat(TRD-045): flag stale and missing oi`

---

### TRD-046 — Calculate selected-strike PCR

**Story:** As the trading-system owner, I want to compute sum put OI / sum call OI over documented strike window. so that market analysis and decisions are reliable and auditable.

**Implementation:** Compute sum put OI / sum call OI over documented strike window.

**Acceptance:** UI labels PCR as local-window and notes sample scope.

**Negative test:** No division by zero; unavailable PCR displayed N/A.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-043, TRD-045  |  **Status:** Not Started

**Commit template:** `feat(TRD-046): calculate selected-strike pcr`

---

### TRD-047 — Rank OI concentrations

**Story:** As the trading-system owner, I want to show highest put and call OI levels for selected universe. so that market analysis and decisions are reliable and auditable.

**Implementation:** Show highest put and call OI levels for selected universe.

**Acceptance:** Ranking includes strike, timestamp, expiry and measured OI.

**Negative test:** Concentration isn't mislabeled as guaranteed resistance/support.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-043, TRD-046  |  **Status:** Not Started

**Commit template:** `feat(TRD-047): rank oi concentrations`

---

### TRD-048 — Classify price-OI patterns cautiously

**Story:** As the trading-system owner, I want to tag price up/down and OI up/down combinations with caveats. so that market analysis and decisions are reliable and auditable.

**Implementation:** Tag price up/down and OI up/down combinations with caveats.

**Acceptance:** Explainer says inferred positioning, not certain call/put writing.

**Negative test:** Contradictory or stale data -> unknown classification.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-044, TRD-045  |  **Status:** Not Started

**Commit template:** `feat(TRD-048): classify price-oi patterns cautiously`

---

### TRD-049 — Recenter strikes without losing history

**Story:** As the trading-system owner, I want to when ATM moves, subscribe to new strikes and preserve old snapshots. so that market analysis and decisions are reliable and auditable.

**Implementation:** When ATM moves, subscribe to new strikes and preserve old snapshots.

**Acceptance:** Snapshot history stays queryable by instrument and expiry.

**Negative test:** Subscription gaps marked rather than presented as continuous OI.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-041, TRD-042, TRD-043  |  **Status:** Not Started

**Commit template:** `feat(TRD-049): recenter strikes without losing history`

---

### TRD-050 — Archive expiry and handle rollover

**Story:** As the trading-system owner, I want to freeze expired contract data and select next valid expiry for new alerts. so that market analysis and decisions are reliable and auditable.

**Implementation:** Freeze expired contract data and select next valid expiry for new alerts.

**Acceptance:** History for expired options remains available from self-stored snapshots.

**Negative test:** No accidental mixing of different expiries in PCR or signal.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-017, TRD-049  |  **Status:** Not Started

**Commit template:** `feat(TRD-050): archive expiry and handle rollover`

---

## Sprint S06 – E06 Price structure & support/resistance

### TRD-051 — Identify pivot highs

**Story:** As the trading-system owner, I want to detect confirmed pivot highs from 5m and 15m closed candles. so that market analysis and decisions are reliable and auditable.

**Implementation:** Detect confirmed pivot highs from 5m and 15m closed candles.

**Acceptance:** Pivot is labelled confirmed only after necessary future bars.

**Negative test:** No future bars leak into earlier timestamps in replay.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-034, TRD-035  |  **Status:** Not Started

**Commit template:** `feat(TRD-051): identify pivot highs`

---

### TRD-052 — Identify pivot lows

**Story:** As the trading-system owner, I want to detect confirmed pivot lows using same rules as highs. so that market analysis and decisions are reliable and auditable.

**Implementation:** Detect confirmed pivot lows using same rules as highs.

**Acceptance:** Pivot low time and price are reproducible from replay.

**Negative test:** Unconfirmed recent low is marked tentative.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-051  |  **Status:** Not Started

**Commit template:** `feat(TRD-052): identify pivot lows`

---

### TRD-053 — Import previous day price levels

**Story:** As the trading-system owner, I want to expose prior session high, low, close and current opening range. so that market analysis and decisions are reliable and auditable.

**Implementation:** Expose prior session high, low, close and current opening range.

**Acceptance:** Levels come from session-aware candles with provenance.

**Negative test:** Holiday/weekend picks last valid trading session.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-031, TRD-034  |  **Status:** Not Started

**Commit template:** `feat(TRD-053): import previous day price levels`

---

### TRD-054 — Cluster nearby support levels

**Story:** As the trading-system owner, I want to group repeated swing lows into support zones with tolerance config. so that market analysis and decisions are reliable and auditable.

**Implementation:** Group repeated swing lows into support zones with tolerance config.

**Acceptance:** Each zone includes touch count, freshness and width.

**Negative test:** Overlapping zones are merged predictably.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-052, TRD-053  |  **Status:** Not Started

**Commit template:** `feat(TRD-054): cluster nearby support levels`

---

### TRD-055 — Cluster nearby resistance levels

**Story:** As the trading-system owner, I want to group swing highs into resistance zones and rank evidence. so that market analysis and decisions are reliable and auditable.

**Implementation:** Group swing highs into resistance zones and rank evidence.

**Acceptance:** Resistance zone displays price band and supporting pivot IDs.

**Negative test:** A single touch isn't labelled strong by default.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-051, TRD-053  |  **Status:** Not Started

**Commit template:** `feat(TRD-055): cluster nearby resistance levels`

---

### TRD-056 — Detect 15m breakdown

**Story:** As the trading-system owner, I want to flag completed 15m close below support with configurable buffer. so that market analysis and decisions are reliable and auditable.

**Implementation:** Flag completed 15m close below support with configurable buffer.

**Acceptance:** Event records break distance, candle size and broken zone.

**Negative test:** Intracandle wick below support alone does not confirm.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-034, TRD-054  |  **Status:** Not Started

**Commit template:** `feat(TRD-056): detect 15m breakdown`

---

### TRD-057 — Detect 15m breakout

**Story:** As the trading-system owner, I want to flag completed 15m close above resistance with configurable buffer. so that market analysis and decisions are reliable and auditable.

**Implementation:** Flag completed 15m close above resistance with configurable buffer.

**Acceptance:** Event records level, close and break quality.

**Negative test:** Incomplete candle cannot issue confirmed breakout.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-034, TRD-055  |  **Status:** Not Started

**Commit template:** `feat(TRD-057): detect 15m breakout`

---

### TRD-058 — Detect five-minute retest outcome

**Story:** As the trading-system owner, I want to track hold/rejection/failure after a 15m break. so that market analysis and decisions are reliable and auditable.

**Implementation:** Track hold/rejection/failure after a 15m break.

**Acceptance:** Retest event cites the 5m candles and invalidation swing.

**Negative test:** No retest is recorded if price never returns near zone.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-056, TRD-057, TRD-033  |  **Status:** Not Started

**Commit template:** `feat(TRD-058): detect five-minute retest outcome`

---

### TRD-059 — Classify trend structure

**Story:** As the trading-system owner, I want to identify HH/HL or LH/LL structure by timeframe. so that market analysis and decisions are reliable and auditable.

**Implementation:** Identify HH/HL or LH/LL structure by timeframe.

**Acceptance:** Both short and higher timeframe trend statuses shown.

**Negative test:** Conflicting timeframes explicitly labelled mixed.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-051, TRD-052  |  **Status:** Not Started

**Commit template:** `feat(TRD-059): classify trend structure`

---

### TRD-060 — Detect fake breaks and wick reclaims

**Story:** As the trading-system owner, I want to flag long wick re-entry and failed continuation after initial break. so that market analysis and decisions are reliable and auditable.

**Implementation:** Flag long wick re-entry and failed continuation after initial break.

**Acceptance:** False-break warning retains original event as immutable history.

**Negative test:** Warning cannot be issued from forming candle alone.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-056, TRD-057, TRD-058, TRD-039  |  **Status:** Not Started

**Commit template:** `feat(TRD-060): detect fake breaks and wick reclaims`

---

## Sprint S07 – E07 Rule-based CE/PE candidate engine

### TRD-061 — Version strategy parameters

**Story:** As the trading-system owner, I want to store YAML or DB strategy config with immutable version ID. so that market analysis and decisions are reliable and auditable.

**Implementation:** Store YAML or DB strategy config with immutable version ID.

**Acceptance:** Every signal references its exact thresholds/config version.

**Negative test:** Bad config fails validation and cannot trigger alerts.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-010, TRD-060  |  **Status:** Not Started

**Commit template:** `feat(TRD-061): version strategy parameters`

---

### TRD-062 — Define 15m market bias

**Story:** As the trading-system owner, I want to combine 15m trend, EMA slope and price structure into bias status. so that market analysis and decisions are reliable and auditable.

**Implementation:** Combine 15m trend, EMA slope and price structure into bias status.

**Acceptance:** Output bullish/bearish/mixed with evidence, not certainty.

**Negative test:** No bias computed if inputs incomplete.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-038, TRD-059, TRD-061  |  **Status:** Not Started

**Commit template:** `feat(TRD-062): define 15m market bias`

---

### TRD-063 — Detect aggressive 5m CE setup

**Story:** As the trading-system owner, I want to allow early bullish candidate from closed 5m candle and strong support evidence. so that market analysis and decisions are reliable and auditable.

**Implementation:** Allow early bullish candidate from closed 5m candle and strong support evidence.

**Acceptance:** Signal includes candidate entry zone, invalidation and rationale.

**Negative test:** Countertrend mode visibly flagged higher risk.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-054, TRD-058, TRD-062  |  **Status:** Not Started

**Commit template:** `feat(TRD-063): detect aggressive 5m ce setup`

---

### TRD-064 — Detect aggressive 5m PE setup

**Story:** As the trading-system owner, I want to allow early bearish candidate after 5m breakdown/rejection with evidence. so that market analysis and decisions are reliable and auditable.

**Implementation:** Allow early bearish candidate after 5m breakdown/rejection with evidence.

**Acceptance:** Signal includes entry zone, invalidation and trend context.

**Negative test:** No aggressive PE if next downside support gives poor reward.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-054, TRD-058, TRD-062  |  **Status:** Not Started

**Commit template:** `feat(TRD-064): detect aggressive 5m pe setup`

---

### TRD-065 — Detect confirmed CE breakout/retest

**Story:** As the trading-system owner, I want to trigger confirmed bullish candidate after valid 15m break and 5m hold. so that market analysis and decisions are reliable and auditable.

**Implementation:** Trigger confirmed bullish candidate after valid 15m break and 5m hold.

**Acceptance:** Requires evidence IDs for both breakout and retest.

**Negative test:** Failed retest invalidates candidate.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-057, TRD-058, TRD-061  |  **Status:** Not Started

**Commit template:** `feat(TRD-065): detect confirmed ce breakout/retest`

---

### TRD-066 — Detect confirmed PE breakdown/retest

**Story:** As the trading-system owner, I want to trigger confirmed bearish candidate after valid 15m break and 5m rejection. so that market analysis and decisions are reliable and auditable.

**Implementation:** Trigger confirmed bearish candidate after valid 15m break and 5m rejection.

**Acceptance:** Requires evidence IDs and explicit stop reference.

**Negative test:** Reclaim above broken support invalidates candidate.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-056, TRD-058, TRD-061  |  **Status:** Not Started

**Commit template:** `feat(TRD-066): detect confirmed pe breakdown/retest`

---

### TRD-067 — Add countertrend and chop filters

**Story:** As the trading-system owner, I want to mark or suppress entries against higher timeframe or inside tight range. so that market analysis and decisions are reliable and auditable.

**Implementation:** Mark or suppress entries against higher timeframe or inside tight range.

**Acceptance:** Countertrend warnings displayed in early and confirmed modes.

**Negative test:** Flat EMA and overlapping levels -> no-trade.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-062, TRD-059, TRD-061  |  **Status:** Not Started

**Commit template:** `feat(TRD-067): add countertrend and chop filters`

---

### TRD-068 — Use OI evidence as supporting factor

**Story:** As the trading-system owner, I want to enrich rule candidates with fresh local PCR and OI snapshots. so that market analysis and decisions are reliable and auditable.

**Implementation:** Enrich rule candidates with fresh local PCR and OI snapshots.

**Acceptance:** OI never overrides an explicit risk veto or unconfirmed price action.

**Negative test:** Contradictory OI reduces evidence strength, not deterministic side call.

**Priority:** P1  |  **Estimate:** L  |  **Depends on:** TRD-044, TRD-046, TRD-047, TRD-048, TRD-045, TRD-065, TRD-066  |  **Status:** Not Started

**Commit template:** `feat(TRD-068): use oi evidence as supporting factor`

---

### TRD-069 — Compute objective reward/risk zones

**Story:** As the trading-system owner, I want to project upside/downside levels from measured zones, account for costs. so that market analysis and decisions are reliable and auditable.

**Implementation:** Project upside/downside levels from measured zones, account for costs.

**Acceptance:** Candidates report gross and net assumptions plus realistic R:R.

**Negative test:** Nearby resistance invalidates otherwise attractive R:R.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-054, TRD-055, TRD-065, TRD-066  |  **Status:** Not Started

**Commit template:** `feat(TRD-069): compute objective reward/risk zones`

---

### TRD-070 — Explain no-trade result

**Story:** As the trading-system owner, I want to every evaluation returns explicit reason when no candidate qualifies. so that market analysis and decisions are reliable and auditable.

**Implementation:** Every evaluation returns explicit reason when no candidate qualifies.

**Acceptance:** UI distinguishes insufficient data, invalid setup, poor R:R and risk block.

**Negative test:** No recommendation occurs from missing key market inputs.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-067, TRD-068, TRD-069  |  **Status:** Not Started

**Commit template:** `feat(TRD-070): explain no-trade result`

---

## Sprint S08 – E08 Risk rules & paper-trade execution

### TRD-071 — Configure account risk budget

**Story:** As the trading-system owner, I want to set user-editable paper account size, max premium allocation and per-trade loss. so that market analysis and decisions are reliable and auditable.

**Implementation:** Set user-editable paper account size, max premium allocation and per-trade loss.

**Acceptance:** Defaults reflect 5 lakh account, 1.5 lakh deployment ceiling, 2.5k–5k risk.

**Negative test:** Risk limits cannot silently reset after restart.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-005, TRD-070  |  **Status:** Not Started

**Commit template:** `feat(TRD-071): configure account risk budget`

---

### TRD-072 — Enforce premium allocation ceiling

**Story:** As the trading-system owner, I want to deny candidate quantity above configured max invested premium. so that market analysis and decisions are reliable and auditable.

**Implementation:** Deny candidate quantity above configured max invested premium.

**Acceptance:** Recommended quantity never exceeds ceiling using current option ask.

**Negative test:** Price increase before fill forces recalculation.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-071  |  **Status:** Not Started

**Commit template:** `feat(TRD-072): enforce premium allocation ceiling`

---

### TRD-073 — Size position by premium stop

**Story:** As the trading-system owner, I want to calculate lots from per-unit premium risk and current lot size. so that market analysis and decisions are reliable and auditable.

**Implementation:** Calculate lots from per-unit premium risk and current lot size.

**Acceptance:** Quantity is whole lots and max loss <= configured budget pre-costs.

**Negative test:** Unavailable premium SL -> no-trade; no assumed delta conversion.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-071, TRD-072, TRD-016  |  **Status:** Not Started

**Commit template:** `feat(TRD-073): size position by premium stop`

---

### TRD-074 — Separate spot and option stop-loss

**Story:** As the trading-system owner, I want to track spot invalidation and actual traded premium SL separately. so that market analysis and decisions are reliable and auditable.

**Implementation:** Track spot invalidation and actual traded premium SL separately.

**Acceptance:** UI explicitly states what triggers exit and modeled slippage.

**Negative test:** Spot stop doesn't falsely promise exact premium loss.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-073  |  **Status:** Not Started

**Commit template:** `feat(TRD-074): separate spot and option stop-loss`

---

### TRD-075 — Model spread, fees and slippage

**Story:** As the trading-system owner, I want to simulate paper fills from bid/ask, charges and configurable slippage. so that market analysis and decisions are reliable and auditable.

**Implementation:** Simulate paper fills from bid/ask, charges and configurable slippage.

**Acceptance:** Backtest rejects profitability when only LTP fill is assumed.

**Negative test:** Missing bid/ask -> conservative estimate or no paper fill.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-042, TRD-074  |  **Status:** Not Started

**Commit template:** `feat(TRD-075): model spread, fees and slippage`

---

### TRD-076 — Enforce daily trade-count policy

**Story:** As the trading-system owner, I want to track recommended one and hard maximum two paper entries daily. so that market analysis and decisions are reliable and auditable.

**Implementation:** Track recommended one and hard maximum two paper entries daily.

**Acceptance:** Third entry automatically blocked, even after profit.

**Negative test:** New trading day reset uses exchange trading calendar.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-071  |  **Status:** Not Started

**Commit template:** `feat(TRD-076): enforce daily trade-count policy`

---

### TRD-077 — Implement high-urge cooldown

**Story:** As the trading-system owner, I want to allow manual urge score, block new signals when score >=7 or cooldown active. so that market analysis and decisions are reliable and auditable.

**Implementation:** Allow manual urge score, block new signals when score >=7 or cooldown active.

**Acceptance:** App displays reason and remaining session block after user sets high urge.

**Negative test:** Alert cannot override block with AI suggestion.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-071, TRD-076  |  **Status:** Not Started

**Commit template:** `feat(TRD-077): implement high-urge cooldown`

---

### TRD-078 — Simulate manual paper entries

**Story:** As the trading-system owner, I want to user can record accepted/skipped paper suggestion and simulated fills. so that market analysis and decisions are reliable and auditable.

**Implementation:** User can record accepted/skipped paper suggestion and simulated fills.

**Acceptance:** Every paper position links to signal, price, amount and entry timestamp.

**Negative test:** Duplicate click doesn't produce duplicate trade.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-073, TRD-075, TRD-076  |  **Status:** Not Started

**Commit template:** `feat(TRD-078): simulate manual paper entries`

---

### TRD-079 — Track exit and realized P&L

**Story:** As the trading-system owner, I want to record paper premium SL, target, manual exit, and marked-to-market P&L. so that market analysis and decisions are reliable and auditable.

**Implementation:** Record paper premium SL, target, manual exit, and marked-to-market P&L.

**Acceptance:** Full ledger reconciles fills, fees and trade result.

**Negative test:** Stale price cannot trigger false live exit confirmation.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-078, TRD-074  |  **Status:** Not Started

**Commit template:** `feat(TRD-079): track exit and realized p&l`

---

### TRD-080 — Build immutable kill switch

**Story:** As the trading-system owner, I want to keep real order placement disabled in MVP; global halt of all alerts/trading actions. so that market analysis and decisions are reliable and auditable.

**Implementation:** Keep real order placement disabled in MVP; global halt of all alerts/trading actions.

**Acceptance:** No broker place-order code path exists in production build.

**Negative test:** Test prove UI/AI cannot bypass halt or place live orders.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-071, TRD-077, TRD-078  |  **Status:** Not Started

**Commit template:** `feat(TRD-080): build immutable kill switch`

---

## Sprint S09 – E09 AI explanation, dashboard & notifications

### TRD-081 — Create bounded AI market summary

**Story:** As the trading-system owner, I want to construct versioned input JSON from verified candles, OI, signals and risk state. so that market analysis and decisions are reliable and auditable.

**Implementation:** Construct versioned input JSON from verified candles, OI, signals and risk state.

**Acceptance:** Payload contains instrument, expiry, sample age, prices, model schema version.

**Negative test:** No missing value serialized as invented zero or inferred live quote.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-027, TRD-043, TRD-069, TRD-070  |  **Status:** Not Started

**Commit template:** `feat(TRD-081): create bounded ai market summary`

---

### TRD-082 — Integrate OpenAI API securely

**Story:** As the trading-system owner, I want to call API from backend with timeout, token budget, audit metadata and secrets masking. so that market analysis and decisions are reliable and auditable.

**Implementation:** Call API from backend with timeout, token budget, audit metadata and secrets masking.

**Acceptance:** AI disabled gracefully when unavailable; no signals depend on API uptime.

**Negative test:** Secrets never sent to frontend or saved in chat logs.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-081, TRD-004  |  **Status:** Not Started

**Commit template:** `feat(TRD-082): integrate openai api securely`

---

### TRD-083 — Validate structured AI output

**Story:** As the trading-system owner, I want to require strict schema: assessment, evidence IDs, uncertainties, explanation. so that market analysis and decisions are reliable and auditable.

**Implementation:** Require strict schema: assessment, evidence IDs, uncertainties, explanation.

**Acceptance:** Malformed/missing output rejected and fallback uses Java rule decision.

**Negative test:** No free-text generated numeric target accepted without Java-derived source.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-081, TRD-082  |  **Status:** Not Started

**Commit template:** `feat(TRD-083): validate structured ai output`

---

### TRD-084 — Keep AI advisory only

**Story:** As the trading-system owner, I want to render AI narrative beside deterministic candidate, never as order authority. so that market analysis and decisions are reliable and auditable.

**Implementation:** Render AI narrative beside deterministic candidate, never as order authority.

**Acceptance:** Risk veto cannot be reversed by model text.

**Negative test:** Prompt injection from any external text cannot execute tool/order call.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-080, TRD-083  |  **Status:** Not Started

**Commit template:** `feat(TRD-084): keep ai advisory only`

---

### TRD-085 — Build live status dashboard

**Story:** As the trading-system owner, I want to show two index tiles, market session, last quote age and integration health. so that market analysis and decisions are reliable and auditable.

**Implementation:** Show two index tiles, market session, last quote age and integration health.

**Acceptance:** Data freshness visibly green/amber/red with timestamp.

**Negative test:** Stale market never appears as current live price.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-021, TRD-027  |  **Status:** Not Started

**Commit template:** `feat(TRD-085): build live status dashboard`

---

### TRD-086 — Build multi-timeframe candle view

**Story:** As the trading-system owner, I want to display 5m/15m candles, EMA 5 and detected zones. so that market analysis and decisions are reliable and auditable.

**Implementation:** Display 5m/15m candles, EMA 5 and detected zones.

**Acceptance:** Viewer distinguishes forming candles from confirmed ones.

**Negative test:** Changing timeframe doesn't mix EMA cache.

**Priority:** P1  |  **Estimate:** L  |  **Depends on:** TRD-033, TRD-034, TRD-036, TRD-054, TRD-055  |  **Status:** Not Started

**Commit template:** `feat(TRD-086): build multi-timeframe candle view`

---

### TRD-087 — Build OI strike heatmap

**Story:** As the trading-system owner, I want to show current OI, 5m ΔOI and price Δ for selected contracts. so that market analysis and decisions are reliable and auditable.

**Implementation:** Show current OI, 5m ΔOI and price Δ for selected contracts.

**Acceptance:** Each row labelled expiry, strike, CE/PE and latest timestamp.

**Negative test:** Missing strikes/old OI visually marked; no fake numbers.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-041, TRD-044, TRD-045, TRD-047  |  **Status:** Not Started

**Commit template:** `feat(TRD-087): build oi strike heatmap`

---

### TRD-088 — Publish explanation-first alerts

**Story:** As the trading-system owner, I want to notify user of confirmed candidate, invalidation or data fault with evidence. so that market analysis and decisions are reliable and auditable.

**Implementation:** Notify user of confirmed candidate, invalidation or data fault with evidence.

**Acceptance:** Alerts identify whether aggressive or confirmed and note uncertainty.

**Negative test:** Repeated same event deduplicated and rate limited.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-070, TRD-083, TRD-084  |  **Status:** Not Started

**Commit template:** `feat(TRD-088): publish explanation-first alerts`

---

### TRD-089 — Record human trade journal

**Story:** As the trading-system owner, I want to user records decision, entry/exit, urge, reason and planned vs actual outcome. so that market analysis and decisions are reliable and auditable.

**Implementation:** User records decision, entry/exit, urge, reason and planned vs actual outcome.

**Acceptance:** Journal stores skipped signals and blocked trade reasons.

**Negative test:** Sensitive trading notes inaccessible without authentication.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-078, TRD-088  |  **Status:** Not Started

**Commit template:** `feat(TRD-089): record human trade journal`

---

### TRD-090 — Build daily performance report

**Story:** As the trading-system owner, I want to summarize signals, paper fills, max drawdown, rule breaches and missed trades. so that market analysis and decisions are reliable and auditable.

**Implementation:** Summarize signals, paper fills, max drawdown, rule breaches and missed trades.

**Acceptance:** Report separates gross/net returns, realized/unrealized and paper/live.

**Negative test:** No P&L from unexecuted alerts counted as realized.

**Priority:** P1  |  **Estimate:** M  |  **Depends on:** TRD-079, TRD-089  |  **Status:** Not Started

**Commit template:** `feat(TRD-090): build daily performance report`

---

## Sprint S10 – E10 Quality, fault injection & release gates

### TRD-091 — Contract test broker adapter

**Story:** As the trading-system owner, I want to build mock responses matching official endpoints and WebSocket packet variants. so that market analysis and decisions are reliable and auditable.

**Implementation:** Build mock responses matching official endpoints and WebSocket packet variants.

**Acceptance:** CI contract tests cover login, instruments, quote, OI and errors.

**Negative test:** API field changes fail loudly with action needed.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-020, TRD-022  |  **Status:** Not Started

**Commit template:** `test(TRD-091): contract test broker adapter`

---

### TRD-092 — Test network and reconnect failures

**Story:** As the trading-system owner, I want to inject socket drops, heartbeat gap, 403 and 429 responses. so that market analysis and decisions are reliable and auditable.

**Implementation:** Inject socket drops, heartbeat gap, 403 and 429 responses.

**Acceptance:** Engine halts signals on stale inputs and resumes cleanly.

**Negative test:** No duplicate snapshots on reconnect.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-025, TRD-026, TRD-027, TRD-043  |  **Status:** Not Started

**Commit template:** `test(TRD-092): test network and reconnect failures`

---

### TRD-093 — Test sessions and market calendar

**Story:** As the trading-system owner, I want to verify holidays, short sessions, open/close, timezone and expiring options. so that market analysis and decisions are reliable and auditable.

**Implementation:** Verify holidays, short sessions, open/close, timezone and expiring options.

**Acceptance:** Candles don't cross session boundaries and no off-hours 'live' alerts.

**Negative test:** Incorrect system clock cannot create false candle close.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-031, TRD-050  |  **Status:** Not Started

**Commit template:** `test(TRD-093): test sessions and market calendar`

---

### TRD-094 — Run deterministic historical replay

**Story:** As the trading-system owner, I want to replay stored periods to evaluate exact rule outcomes chronologically. so that market analysis and decisions are reliable and auditable.

**Implementation:** Replay stored periods to evaluate exact rule outcomes chronologically.

**Acceptance:** Every signal reproducible from stored ticks and strategy version.

**Negative test:** Missing historical contracts are marked data-limited.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-030, TRD-069, TRD-070, TRD-081  |  **Status:** Not Started

**Commit template:** `test(TRD-094): run deterministic historical replay`

---

### TRD-095 — Prevent lookahead bias

**Story:** As the trading-system owner, I want to audit that pivot confirmation and indicator warm-up use only data available at decision time. so that market analysis and decisions are reliable and auditable.

**Implementation:** Audit that pivot confirmation and indicator warm-up use only data available at decision time.

**Acceptance:** Replay assertion proves no future candles influence prior alerts.

**Negative test:** Change in future candle cannot change already-issued historical signal.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-040, TRD-051, TRD-052, TRD-094  |  **Status:** Not Started

**Commit template:** `test(TRD-095): prevent lookahead bias`

---

### TRD-096 — Measure realistic paper outcomes

**Story:** As the trading-system owner, I want to generate win/loss, expectancy, drawdown, R-multiple and cost-adjusted results. so that market analysis and decisions are reliable and auditable.

**Implementation:** Generate win/loss, expectancy, drawdown, R-multiple and cost-adjusted results.

**Acceptance:** Report includes slippage assumptions, sample size and false positives.

**Negative test:** No success claim based on a single trading day.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-075, TRD-079, TRD-094  |  **Status:** Not Started

**Commit template:** `test(TRD-096): measure realistic paper outcomes`

---

### TRD-097 — Observe production data pipeline

**Story:** As the trading-system owner, I want to add uptime, feed lag, OI freshness, failed AI calls and rejected alerts metrics. so that market analysis and decisions are reliable and auditable.

**Implementation:** Add uptime, feed lag, OI freshness, failed AI calls and rejected alerts metrics.

**Acceptance:** Health page identifies source and issue severity within one minute.

**Negative test:** Missing stream triggers explicit failure not silent 'healthy'.

**Priority:** P0  |  **Estimate:** M  |  **Depends on:** TRD-026, TRD-027, TRD-082, TRD-088  |  **Status:** Not Started

**Commit template:** `test(TRD-097): observe production data pipeline`

---

### TRD-098 — Standardize issue triage

**Story:** As the trading-system owner, I want to log bugs with story ID, reproduction, expected/actual, evidence and severity. so that market analysis and decisions are reliable and auditable.

**Implementation:** Log bugs with story ID, reproduction, expected/actual, evidence and severity.

**Acceptance:** Critical data/risk bugs block sprint gate and get regression test.

**Negative test:** No issue closed without linked fix commit and test.

**Priority:** P0  |  **Estimate:** S  |  **Depends on:** TRD-010, TRD-097  |  **Status:** Not Started

**Commit template:** `test(TRD-098): standardize issue triage`

---

### TRD-099 — Complete paper-only acceptance trial

**Story:** As the trading-system owner, I want to collect at least 30 distinct trading sessions of evidence with zero automatic orders. so that market analysis and decisions are reliable and auditable.

**Implementation:** Collect at least 30 distinct trading sessions of evidence with zero automatic orders.

**Acceptance:** Review sample size, no-trade behavior, position-risk breaches and data quality.

**Negative test:** Do not claim strategy profitable if sample insufficient/inconclusive.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-090, TRD-091, TRD-092, TRD-093, TRD-095, TRD-096, TRD-098  |  **Status:** Not Started

**Commit template:** `test(TRD-099): complete paper-only acceptance trial`

---

### TRD-100 — Create release and rollback runbook

**Story:** As the trading-system owner, I want to document deploy, daily login, failure handling, monitoring and clean rollback. so that market analysis and decisions are reliable and auditable.

**Implementation:** Document deploy, daily login, failure handling, monitoring and clean rollback.

**Acceptance:** Fresh machine can deploy paper-only app; forced failure rolls back safely.

**Negative test:** Real order placement remains disabled without separate scope/regulatory review.

**Priority:** P0  |  **Estimate:** L  |  **Depends on:** TRD-099, TRD-097, TRD-080  |  **Status:** Not Started

**Commit template:** `test(TRD-100): create release and rollback runbook`

---

## Bug template

```text
BUG-ID: BUG-000
Story ID: TRD-000
Severity: Critical / High / Medium / Low
Reproduction steps:
Expected:
Actual:
Market timestamp / instrument / expiry:
Evidence (logs / fixture / screenshot):
Root cause:
Fix commit:
Regression test:
```

## Authoritative provider references

- https://kite.trade/docs/connect/v3/websocket/
- https://kite.trade/docs/connect/v3/market-data-and-instruments/
- https://kite.trade/docs/connect/v3/historical/
- https://kite.trade/docs/connect/v3/exceptions/
- https://platform.openai.com/docs/guides/structured-outputs
