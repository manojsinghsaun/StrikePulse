# StrikePulse — project context

Read this file when starting work in StrikePulse. Keep it current as project decisions, implementation progress, and open issues change.

## Product objective

StrikePulse is a real-time Java trading decision-support system for NIFTY 50 and BANK NIFTY, using Zerodha Kite Connect market data. It analyzes market structure, candles, indicators, and nearby option-chain data to generate explainable CE/PE entry, hold, exit, and no-trade assessments. Version 1 supports human-reviewed paper trading only. Automatic real-money order placement is outside scope.

## Requirements and decisions

- Java 21+ is the owner-approved backend version and takes precedence over Java 17 references in the imported requirements.
- Spring Boot, MySQL Community Server, and a modular monolith are the backend architecture. The owner selected MySQL instead of PostgreSQL referenced in the imported baseline. React may be used if needed for the dashboard. OpenAI API integration is planned for explanations.
- The owner requires the application, database, and any future dashboard to run locally on the Windows development machine. Use native MySQL as a Windows service, without Docker or cloud hosting. GitHub remains the source-control remote; outbound Zerodha and OpenAI API integrations remain in scope.
- Stream index and option quotes through Kite Connect. Resolve instrument tokens, expiry, and actual strike intervals dynamically.
- Build aligned 5-minute and 15-minute candles, distinguish forming from closed candles, and calculate EMA 5 initially. Later indicators include EMA 20 and EMA 200.
- Track ATM plus four strikes on either side, both CE and PE. Persist OI snapshots every five minutes, calculate OI and premium changes, and label selected-strike PCR accurately.
- Detect support/resistance, swings, breakouts, breakdowns, retests, fake breaks, and consolidation. Evaluate aggressive (5-minute close), balanced (15-minute close), and conservative (retest) entry setups.
- Java owns all numeric calculations, signal rules, data-quality gates, and risk enforcement. AI explains validated evidence and flags uncertainty. It cannot override risk gates or invent market data.
- Baseline configurable risk settings from the requirements: INR 500,000 reference capital, INR 150,000 maximum deployed premium, INR 2,500–5,000 planned loss per trade, preferred reward/risk of at least 2:1, preferred one trade daily and maximum two. Initial policy prohibits averaging into losing trades. Monitor stops independently of five-minute OI sampling.
- Preserve audit evidence, timestamps, signal/rule versions, historical snapshots, and reproducible replay. Handle stale/missing data, reconnects, session calendars, rollover, duplicates, costs, spread, and slippage. Store secrets outside source control.

## Reference files

- `NIFTY_BankNifty_Trading_Intelligence_Project_Summary.md` — full requirements and architecture baseline.
- `Trading_100_User_Stories.md` — detailed stories, dependencies, acceptance criteria, negative tests, and proposed commit messages.
- `Trading_100_User_Stories_Tracker.xlsx` — story, test, bug, and commit tracker.
- `Trading_100_User_Stories.csv` — portable backlog.
- `README.md` — project introduction.
- `SUMMARY.md` — concise project summary.

Use the latest explicit owner decisions when they differ from imported documentation. Treat the imported documents as requirements references, and implement stories when the owner directs development.

## Delivery roadmap

| Sprint | Stories | Scope |
| --- | --- | --- |
| S01 | TRD-001–010 | Foundation, configuration, repository, CI |
| S02 | TRD-011–020 | Kite authentication and instrument catalog |
| S03 | TRD-021–030 | Streaming, timestamps, reconnects, data quality |
| S04 | TRD-031–040 | Candles and indicators |
| S05 | TRD-041–050 | Option strike selection and OI snapshots |
| S06 | TRD-051–060 | Market structure and support/resistance |
| S07 | TRD-061–070 | CE/PE signal and no-trade rules |
| S08 | TRD-071–080 | Risk rules and paper trading |
| S09 | TRD-081–090 | AI explanations, dashboard, alerts |
| S10 | TRD-091–100 | Reliability, replay, evaluation, release |

For each story, read its criteria and dependencies, implement and verify acceptance and failure cases, record test evidence and any bugs, and update the tracker when its status changes. Record actual commit references when commits exist. Do not mark work complete without verification.

## Current state — 2026-12-24

- Project directory: `F:\fno\project\StrikePulse`.
- Requirements imported and exact duplicate downloads excluded from the project. Four distinct source artifacts retained.
- Java 21+ selected by the owner; React optional.
- Repository structure includes tracked `backend/`, `frontend/`, `docs/` and `infra/` directories and `.gitignore`. Backend bootstrapped with Java 21, Spring Boot 3.5.16 and Maven. Native MySQL and Flyway are configured; broker integration is pending.
- Local JDK: Temurin 21.0.13.1 under `%LOCALAPPDATA%\StrikePulse\jdk\jdk-21.0.13.1+2`. Existing default Java remains 17; select Java 21 in the terminal as documented in `backend/README.md` before running Maven.
- Existing MySQL Community Server 8.0.33 and MySQL Workbench are installed. `MySQL80` runs with automatic startup on `127.0.0.1:3306`. The `strikepulse` schema and `strikepulse_app` account are provisioned. JDBC URL: `jdbc:mysql://127.0.0.1:3306/strikepulse?sslMode=REQUIRED`. Load the application credentials with `& .\infra\Use-LocalDatabase.ps1` from the project root. The password is stored in a current-user encrypted credential file outside Git at `%LOCALAPPDATA%\StrikePulse\mysql\native-app.credential.xml`. The root password was used only for one-time provisioning and is not saved in project files. Flyway V1 is applied and validated.
- Run the backend from `backend/` with `mvn spring-boot:run` after loading credentials (`& ..\infra\Use-LocalDatabase.ps1`). Default health URL: `http://localhost:8080/actuator/health`. All profiles require native MySQL, run Flyway on startup, and expose `components.db.status` with sensitive connection details hidden. `mvn verify` also requires database credentials for integration tests.
- Profiles: `dev` is default; `test` uses an ephemeral HTTP port, and `paper` additionally requires environment variables `KITE_API_KEY` and `KITE_API_SECRET`. `OPENAI_API_KEY` is optional until AI integration. Credentials are redacted in string representations and sensitive Actuator endpoints are disabled. Profile instructions are in `backend/README.md`.
- Market domain types in `com.strikepulse.domain.market` use immutable records, explicit INR/index-point prices, separate exchange and receipt times, instrument identity derived from the Kite catalog, nullable unavailable fields, and event IDs for traceability. See `docs/market-domain.md` for the official Kite field mapping.
- Structured JSON console logging uses `TraceContext` and `MarketEventLogger` in `com.strikepulse.observability`. HTTP requests receive server-generated `X-Trace-Id` headers. Future ingestion and signal workers must propagate trace UUIDs explicitly and log input evidence IDs through the allowlisted methods. Never log raw exceptions, token-bearing callback URLs, credentials or raw broker responses. See `docs/request-correlation.md`.
- Synthetic, fixed normal-trading, BANK NIFTY breakout, NIFTY opening-gap and invalid-price fixtures are in `backend/src/test/resources/market-fixtures/`. `MarketFixtureLoader` validates JSON Schema and maps into real domain records without broker credentials. Reuse these fixtures in later candle, OI, replay and strategy tests. See `docs/market-fixtures.md`. Fixture-only tests run without MySQL or Kite; full integration tests still require native MySQL.
- Current sprint: S01.
- Completed stories: 8/100.
  - TRD-001 — Define product scope (commit `51c58a2`). README scope review, acceptance and negative checks passed.
  - TRD-002 — Initialize Git repository (commit `7a55a86`). Clean clone verified, and 12 ignored and 6 trackable path checks passed.
  - TRD-003 — Bootstrap Spring Boot API (commit `a7da052`). `mvn clean verify`: 2 tests passed. Executable JAR returned health UP and rejected invalid port with exit code 1.
  - TRD-004 — Separate configurations and secrets (commit `93f2014`). Seven automated tests passed. Packaged paper profile health UP with dummy credentials; missing credential exited 1 with no dummy values in logs.
  - TRD-005 — Set up native MySQL and Flyway (commit `c418f4a`). Seven automated tests passed. Isolated native MySQL migration, transaction rollback, shutdown/restart persistence and repeat migration passed. Actual native service schema/account provisioned, Flyway V1 validated and database-enabled backend health UP. No credential leaked in startup logs.
    - Owner-directed follow-up (commit `41aebac`): require MySQL in every profile. `dev`, `test` and `paper` health each explicitly reported DB UP; missing DB credentials were rejected.
  - TRD-006 — Establish market domain model (commit `31f2d0c`). Fifteen automated tests passed (eight new domain tests). Kite index and option structures, missing fields, separate times, price units, negative quantities and immutable signal evidence verified.
  - TRD-007 — Introduce request correlation (commit `92dd3f3`). Eighteen automated tests passed. JSON signal-to-tick evidence correlation, HTTP trace IDs and token-safe error logging verified. Logging entry points are ready for future ingestion and signal workers.
  - TRD-008 — Build developer test fixtures (commit `9789e3e`). Nine fixture-only tests ran with no Kite or database credentials; 27 full tests passed. Schema rejection, deterministic data, OHLC and OI checks passed. Fixtures and validator excluded from production JAR.
- Next planned story: TRD-009 — Create CI quality checks.
- Blockers: none recorded.

## Git workflow

- Remote: `https://github.com/manojsinghsaun/StrikePulse.git`.
- `master` is the stable branch for verified, successful code.
- `develop` is the working branch for ongoing development. Keep normal implementation work on `develop` and promote verified changes to `master` when directed by the owner.

## Context maintenance

At the end of a meaningful project change, refresh the current state, decisions, completed/in-progress story IDs, verification results, blockers, and next planned task in this file. Keep durable details in their relevant requirements, code, or tracker files and link to them here. Never store credentials, access tokens, or API keys in this context file.
