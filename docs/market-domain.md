# TRD-006 – Market domain model

The records in `com.strikepulse.domain.market` are the shared input and output contracts for the market data, indicator, signal and risk engines. They do not depend on the broker SDK.

| Model | Fields and units |
| --- | --- |
| Price | Decimal `BigDecimal` amount with `INDEX_POINTS` or `INR` (option premium per unit) |
| Instrument.Index | Broker instrument token, exchange token, trading symbol, underlying index |
| Instrument.Option | Index identity plus expiry date, strike in index points, CE/PE, lot size in units, tick size in INR |
| Tick | Event ID, ingest sequence, source, quote mode, instrument, exchange/last-trade/receipt timestamps, last price, optional daily quote, last quantity, cumulative day volume, OI |
| Candle | Instrument, 1m/5m/15m interval, start/end instants, OHLC, interval volume, forming/closed status |
| OISnapshot | Option identity, sampling/exchange/receipt instants, price, day volume, OI and quality |
| Signal | Assessment ID, selected instrument, observation and generation times, action, entry mode, evidence IDs and reasons |

## Zerodha mapping

- Catalog identity maps from Kite `instrument_token`, `exchange_token`, `tradingsymbol`, exchange, expiry, strike, CE/PE, `lot_size` and `tick_size`. Use dynamically discovered tokens. Exchange and symbol form a quote lookup key, while expiry and strike remain part of option identity for replay and rollover.
- Kite WebSocket and REST quote fields map to the same `Tick` type. Index packets omit derivative quantities, trade time and OI. LTP or incomplete quotes can omit exchange time, OI and volume. Represent an unavailable value with `null`; preserve observed zero.
- Kite binary equity/derivative price values are normalized by the adapter to decimal rupees or index points before constructing `Price`. Quantities are nonnegative counts supplied by the provider's normalized quantity fields, stored as `long`; lot sizing is a separate calculation. Day volume is cumulative; candle volume is the incremental interval total.
- Kite's daily `ohlc.close` refers to the previous trading day's close. `Tick.DayQuote` retains it separately from interval candle OHLC, so a gap does not invalidate the quote.
- All timestamps use `Instant` for UTC storage and lossless ordering. Receipt and exchange timestamps are not substituted for each other. An absent exchange timestamp remains unknown; quality and clock-skew rules belong to later stories. The UI can display times in `Asia/Kolkata`.
- Signals are assessments of paper-trading opportunities. They contain immutable evidence IDs for later correlation and replay. Strategy parameters, risk gates, and broker adapters will be implemented in their respective stories.

References: [Kite instrument and quote fields](https://kite.trade/docs/connect/v3/market-data-and-instruments/), [Kite WebSocket packet structure](https://kite.trade/docs/connect/v3/websocket/), and [Kite historical candle format](https://kite.trade/docs/connect/v3/historical/).
