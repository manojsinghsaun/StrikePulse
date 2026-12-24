# NIFTY & BANK NIFTY Trading Intelligence System

**Project Requirements Summary — Version 1.0**  
**Prepared:** 24 December 2026  
**Status:** Requirements baseline; implementation not yet started  
**Delivery plan:** 100 user stories across 10 sprints

## 1. Project objective

Build a **Java-based, real-time trading decision-support application** that monitors NIFTY 50 and BANK NIFTY through Zerodha Kite Connect, processes price action and option Open Interest (OI), and produces explainable **CE entry, PE entry, hold, exit, and no-trade assessments**. The application is intended to reduce delayed discretionary decisions, improve consistency, and enforce a defined trading-discipline process.

**Initial scope:** data ingestion, market intelligence, alerts, and **paper trading only**. All real-money trading decisions remain with the user; the application will not place real orders automatically.

## 2. Functional scope

| Area | Requirement |
|---|---|
| Live data | Connect to Zerodha Kite Connect to stream NIFTY, BANK NIFTY, and relevant option contracts. |
| Chart timeframes | Construct and store 5-minute and 15-minute candles. |
| Indicators | Calculate EMA 5 initially; permit additional configurable indicators later. |
| Option data | Monitor CE and PE OI, price, volume, and relevant quote fields for the selected expiry. |
| Strike coverage | At minimum, four strikes either side of ATM (plus ATM), for both CE and PE; use actual listed strike intervals. |
| OI snapshots | Persist timestamped OI snapshots every 5 minutes and calculate changes between snapshots. |
| Market structure | Identify swing highs/lows, support, resistance, consolidations, breakouts, breakdowns, and retests. |
| Signals | Classify opportunities as aggressive, balanced, conservative, exit warning, hold, or no-trade. |
| Risk | Check technical stop-loss, option-premium exposure, quantity, potential reward/risk, and session limits. |
| AI explanations | Send validated structured inputs to an OpenAI API integration for concise explanations and uncertainty flags. |
| User experience | Dashboard, actionable notifications, paper-trade journal, and historical signal review. |
| Auditability | Store underlying snapshots, rule versions, generated signal, explanation, and subsequent outcome. |

### 2.1 Data collection details

- Capture live index prices and relevant option quotes via Zerodha's supported APIs.
- Build a consistent 5-minute time series; derive 15-minute candles from aligned intervals or validated broker historical data.
- For each 5-minute option snapshot, record the timestamp, instrument identifier, underlying, expiry, strike, option type, last price, volume, OI, and data-quality status.
- Calculate **OI change = latest OI − previous snapshot OI**, and percentage change where the previous value is nonzero.
- Construct a **selected-strike PCR = sum of selected put OI / sum of selected call OI**; label it as a partial-chain measure, not a market-wide PCR.
- Preserve raw ticks or enough normalized observations to reproduce calculated candles and signals.
- Refresh instrument mappings for expiries and ensure rolling ATM selection does not accidentally mix incompatible contracts.

**Interpretation caution:** Increasing or decreasing OI alone cannot prove who initiated a trade or that positions were written or covered. Compare OI with option price, index price, volume, and context.

## 3. Trading decision logic

### 3.1 Indicators and confirmations

The signal engine evaluates:

1. Market direction and momentum using **EMA 5** and recent candles.
2. Relevant support/resistance areas and price structure.
3. Confirmed candle close versus a level (avoid treating every intrabar crossing as a breakout).
4. Breakout/breakdown strength and optional retest confirmation.
5. CE/PE OI changes, OI concentration, volume, option price behaviour, and local PCR.
6. Nearest opposing support/resistance and realistic room to target.
7. Risk-engine approval and fresh market data.

### 3.2 Entry modes

| Mode | Typical evidence | Trade-off |
|---|---|---|
| **Aggressive** | Strong completed 5-minute breakout/breakdown with corroborating price/OI evidence | Earlier, but more false signals. |
| **Balanced** | Completed 15-minute close beyond a key level | More confirmation, potentially later entry. |
| **Conservative** | Confirmed breakout/breakdown followed by a successful retest | Stronger structure, may miss moves without retests. |

A candidate signal must include the instrument and expiry, direction, observation timestamp, evidence, entry zone, technical invalidation point, option-premium risk estimate, potential targets, calculated reward/risk, and reasons for abstaining where applicable.

### 3.3 Exit logic

- Monitor the actual option position/premium and relevant underlying price continuously enough to detect breached limits; **five-minute OI sampling must not delay stop-loss checks**.
- Alert on technical invalidation, stop-loss, target, failed breakout/retest, reversal, and reduced momentum.
- Log the exit rationale and distinguish proposed exits from actual broker executions.
- Do not automatically raise stop-loss distance, add to losing positions, or re-enter to recover prior losses.

## 4. Risk management and discipline

**Initial discipline rules** (configurable; intended as safeguards rather than guaranteed loss caps):

| Control | Baseline |
|---|---:|
| Reference trading capital | ₹5,00,000 |
| Maximum premium deployed in options at once | ₹1,50,000 |
| Planned loss budget per trade | ₹2,500–₹5,000 |
| Preferred planned reward/risk | At least 2:1 where the setup allows |
| Preferred trades per day | 1 |
| Hard maximum trades per day | 2 |
| Averaging into a losing trade | Block unless independently planned and still inside limits; initial preference: prohibit |
| Post-large-profit impulse entry | Flag / block under discipline rules |

Position size is calculated **after** entry, technically valid stop, and rupee-risk budget are known. A stop-loss order is not a guaranteed maximum loss during market gaps, volatility, or execution problems.

For the initial paper-only stage, the risk engine should block or flag any candidate that fails data freshness, capital allocation, per-trade risk, daily trade-count or daily-loss checks. Risk enforcement must be deterministic and independent of AI text.

## 5. Technical architecture

```text
Zerodha Kite Connect (WebSocket / supported APIs)
                      |
                      v
      Java 17 + Spring Boot ingestion
                      |
                      v
      Normalized market events / quality checks
                      |
               +------+------+
               |             |
               v             v
         Candle engine   Option/OI snapshot engine
          5m and 15m      strikes + expiry + 5m change
               |             |
               +------+------+
                      v
      Indicators / support-resistance engine
                      |
                      v
       Deterministic signal + risk engine
                      |
               +------+------+
               |             |
               v             v
       PostgreSQL       OpenAI API interpretation
       audit/replay       (structured inputs only)
               |             |
               +------+------+
                      v
        React dashboard / notifications
                      |
                      v
         Human-reviewed paper trades
```

| Layer | Proposed implementation |
|---|---|
| Backend | Java 17, Spring Boot |
| Broker/data access | Zerodha Kite Connect Java client, API and WebSocket |
| Data persistence | PostgreSQL |
| Indicator/calculation engine | Deterministic Java services |
| AI interpretation | OpenAI API with structured inputs and validated outputs |
| Frontend | React |
| Notifications | In-app alerts; Telegram optional |
| Testing | JUnit, Mockito, integration and end-to-end tests |
| Delivery | Git, CI checks, automated tests and issue tracking |

**Design choice:** Start with a modular monolith. Kafka, Redis, multiple microservices, and live brokerage order automation are **out of scope for Version 1** unless scale or verified needs justify them.

## 6. AI integration boundaries

The app will **call the OpenAI API** with timestamped, validated market snapshots and deterministic signal findings. The AI can summarize evidence, compare scenarios, identify contradictory signals, and communicate uncertainty. It must **not** fabricate prices, indicator values, market events, execution confirmations, or override any risk rule.

This ChatGPT conversation is **not** a continuously connected live runtime for the user's Java program. Continuous analysis, alerts, and scheduling must be implemented within the user's application or an explicitly connected supported service.

## 7. Reliability, observability and safety

- Handle expired broker sessions and token renewal/authentication failures.
- Reconcile instrument tokens, changing expiries and strike listings.
- Detect missing ticks, stale quotes, delayed OI and WebSocket disconnect/reconnect events.
- Avoid duplicate candles, duplicate OI snapshots, and look-ahead bias.
- Use consistent exchange timezone and market calendar rules, including holidays and early closures.
- Log API errors and rate limits; retry safely without inventing missing observations.
- Store every signal's supporting data, model/rule version and timestamps for later investigation.
- Provide replay mode to reproduce bad signals and regression-test fixes.
- Include simulated costs, slippage, spread, partial fills and stop-order execution risk in performance evaluation.
- Keep API secrets out of source control; support secure configuration and credential rotation.

## 8. Development plan: 100 user stories / 10 sprints

| Sprint | Story IDs | Delivery theme |
|---|---|---|
| S01 | TRD-001 to TRD-010 | Project foundation, configuration and CI |
| S02 | TRD-011 to TRD-020 | Zerodha authentication, instruments and expiry mapping |
| S03 | TRD-021 to TRD-030 | WebSocket streaming, reconnects, quality checks |
| S04 | TRD-031 to TRD-040 | 5m/15m candles and EMA indicators |
| S05 | TRD-041 to TRD-050 | Option strike selection and 5-minute OI snapshots |
| S06 | TRD-051 to TRD-060 | Support, resistance, breakouts and retests |
| S07 | TRD-061 to TRD-070 | CE/PE candidate and no-trade signal rules |
| S08 | TRD-071 to TRD-080 | Risk engine, discipline enforcement, paper trading |
| S09 | TRD-081 to TRD-090 | OpenAI explanations, React dashboard and alerts |
| S10 | TRD-091 to TRD-100 | Testing, replay, backtesting and deployment readiness |

**Story delivery workflow:** Implement → automated acceptance and negative-case tests → fix issues → code review → commit → record commit hash and bug references → mark Done. Do not declare a story done because code was written but not tested.

## 9. First milestone and release criteria

### Milestone 1 — Reliable market-data foundation

A running Java service must authenticate with Zerodha, stream NIFTY and BANK NIFTY, capture and persist valid 5-minute candles, and save timestamped nearby-strike CE/PE OI snapshots. It must recover from known connectivity failures and clearly indicate data freshness. No trading alerts should be enabled until this is validated.

### Milestone 2 — Explainable paper signals

Calculate EMA 5, identify support/resistance, evaluate candidate entry and exit scenarios, enforce deterministic risk rules, and log paper trade results. AI explanations should match the underlying numeric evidence.

### Milestone 3 — Evaluation and stability

Replay stored sessions, compare aggressive/balanced/conservative setups, assess false breakouts, profit factor, win/loss distribution, drawdown, missed-data incidents, costs and risk-rule violations. No live auto-order placement in this release.

## 10. Success measures

Measure system quality separately from financial outcomes:

- Percentage of correctly built and complete 5-minute/15-minute candles.
- OI snapshot completeness and freshness by strike/expiry.
- Reconnect recovery and duplicate-event rate.
- Percentage of alerts with a complete audit trail and valid risk calculations.
- Signal outcomes across multiple market regimes after realistic costs.
- Rule adherence, number of paper trades, and documented reasons for no-trade decisions.
- Number, severity and resolution rate of defects caught before release.

**No market signal is guaranteed to be profitable.** The immediate goal is a reliable, testable, explainable system that helps enforce disciplined decision-making.

## 11. Explicitly out of scope for Version 1

- Automatic real-money trading or unattended order execution.
- Claims of guaranteed buy/sell success or AI-generated certainty scores presented as calibrated probabilities.
- Full historical reconstruction of expired-option OI when it was never recorded.
- Kafka or distributed infrastructure unless later justified by measurable load.

## 12. Related project artifacts

- `Trading_100_User_Stories.md` — detailed Agile backlog.
- `Trading_100_User_Stories_Tracker.xlsx` — story statuses, tests, bugs and commit tracking.
- `Trading_100_User_Stories.csv` — portable backlog for issue tools.

**Next implementation step:** Start with `TRD-001` and build the foundation incrementally, validating and committing each story independently.
