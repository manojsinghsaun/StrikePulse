# StrikePulse

## Product scope (Version 1)

StrikePulse is a real-time trading intelligence and decision-support application for NIFTY 50 and BANK NIFTY. Its purpose is to help the owner evaluate option trading opportunities consistently using auditable market evidence and disciplined risk controls.

## Included workflows

- Connect to Zerodha Kite Connect for live index and option market data, with dynamic instrument, expiry and strike selection.
- Build 5-minute and 15-minute candles, calculate EMA 5 and analyze swings, support, resistance, breakouts, breakdowns and retests.
- Monitor CE and PE prices, volume and open interest for ATM plus four listed strikes on each side. Store five-minute OI snapshots and calculate changes and selected-strike PCR.
- Generate explainable aggressive, balanced and conservative CE/PE entry assessments, hold, exit and no-trade signals based on completed candles, market context and fresh data.
- Apply deterministic risk checks for technical stops, premium exposure, position size, reward/risk and daily trade/loss limits. Monitor stop conditions independently of OI sampling.
- Support human-approved paper entries and exits, simulated trading costs, alerts, a trade journal and historical replay. The user makes all trading decisions manually.
- Store timestamped market evidence, strategy versions, decisions and outcomes. Handle stale data, reconnects and expiry rollover.
- Use the OpenAI API to explain validated findings and uncertainty. Java calculates indicators, signals and risk decisions.

## Excluded workflows and no-order policy

Version 1 is paper trading only. StrikePulse must never submit, modify or cancel real broker orders, including entries, exits and stop-loss orders. Any proposal for automated real-money order placement is out of scope and must be rejected. The owner makes real trading decisions independently.

AI overrides of risk checks, fabricated market observations, guaranteed profitability claims and reconstruction of unavailable expired-option OI are excluded. Distributed infrastructure such as Kafka, Redis and multiple microservices is outside the initial scope.

## Technology

The planned architecture is a modular monolith using Java 21+, Spring Boot, MySQL Community Server and Zerodha Kite Connect APIs/WebSocket. React may be used for the dashboard if needed. The OpenAI API provides advisory explanations. JUnit, Mockito and integration tests will support verification.

StrikePulse runs locally on the owner's Windows computer using the native MySQL Windows service. See [database setup](infra/README.md) and [backend startup](backend/README.md) for local configuration and launch instructions.

## Development

Work takes place on `develop`. Verified changes are promoted to `master` when directed by the owner. See [AGENTS.md](AGENTS.md) for current context, the [requirements summary](NIFTY_BankNifty_Trading_Intelligence_Project_Summary.md) for the detailed baseline, and the [100-story backlog](Trading_100_User_Stories.md) for implementation criteria.

### Repository layout

| Directory | Purpose |
| --- | --- |
| `backend/` | Java 21+ Spring Boot application |
| `frontend/` | Optional React interface |
| `docs/` | Technical and operational documentation |
| `infra/` | Local environment and deployment configuration |

Use story IDs in commit messages, for example `feat(TRD-002): initialize git repository`. Keep credentials in external configuration and generated build outputs outside tracked files. Never force-add secrets or generated artifacts.
