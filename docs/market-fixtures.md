# TRD-008 – Developer test fixtures

The fixed JSON fixtures live in `backend/src/test/resources/market-fixtures/`. All prices, quantities, timestamps, contract symbols, expiry dates and instrument tokens are synthetic test data. No live broker connection or credentials are needed to load them.

| File | Scenario | Expected behavior |
| --- | --- | --- |
| `normal-trading.json` | NIFTY 50 range trading | Six closed 5-minute and two closed 15-minute index candles; valid CE and PE OI snapshots |
| `breakout.json` | BANK NIFTY breakout | Completed 5-minute close crosses the synthetic reference level; corresponding option quotes and OI |
| `opening-gap.json` | NIFTY 50 opening gap and missing data | Opening price above previous close; missing 5-minute interval and corresponding OI; LTP with unknown exchange timestamp |
| `invalid-negative-price.json` | Invalid fixture | JSON schema validation rejects negative price |

`MarketFixtureLoader` validates each document against `market-fixture.schema.json` before constructing the shared domain records. It also checks instrument references, unique event IDs and increasing ingestion sequence. Domain constructors validate price units, OHLC ranges, timestamps, quantities and snapshot quality. Fixtures have fixed UUIDs and UTC timestamps and can be loaded repeatedly with identical results.

The expected 5-minute and 15-minute candle values match the fixed index ticks; valid option OI snapshots match their corresponding full-mode quote. The gap fixture keeps unavailable values as JSON `null` and omits the missing candle rather than creating synthetic market data for the gap.

Run only the credential-free fixture tests from the project root with Java 21 selected:

```powershell
mvn -f backend/pom.xml '-Dtest=MarketFixtureTest' test
```

To run the full integration suite, load the existing native MySQL credentials first (`& .\infra\Use-LocalDatabase.ps1`), then run `mvn -f backend/pom.xml verify`.

The JSON Schema validator is a test-scoped dependency. These fixtures and the loader are test resources and are excluded from the packaged application.
