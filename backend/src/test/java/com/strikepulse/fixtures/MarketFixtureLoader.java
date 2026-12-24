package com.strikepulse.fixtures;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.strikepulse.domain.market.Candle;
import com.strikepulse.domain.market.Instrument;
import com.strikepulse.domain.market.OISnapshot;
import com.strikepulse.domain.market.Ohlc;
import com.strikepulse.domain.market.Price;
import com.strikepulse.domain.market.Tick;

/** Validates fixture JSON before resolving catalog references into production domain records. */
public final class MarketFixtureLoader {

    private static final String RESOURCE_ROOT = "/market-fixtures/";
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION);
    private final JsonSchema schema;

    public MarketFixtureLoader() throws IOException {
        try (InputStream input = resource("market-fixture.schema.json")) {
            schema = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7).getSchema(mapper.readTree(input));
        }
    }

    public MarketFixture load(String name) throws IOException {
        try (InputStream input = resource(name)) {
            return load(input);
        }
    }

    public MarketFixture load(InputStream input) throws IOException {
        JsonNode document = mapper.readTree(input);
        var errors = schema.validate(document);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Fixture schema validation failed: "
                    + errors.stream().map(Object::toString).sorted().toList());
        }

        FixtureDocument fixture = mapper.treeToValue(document, FixtureDocument.class);
        Map<Long, Instrument> catalog = new LinkedHashMap<>();
        for (InstrumentRow row : fixture.instruments()) {
            Instrument instrument = row.toDomain();
            if (catalog.putIfAbsent(instrument.instrumentToken(), instrument) != null) {
                throw new IllegalArgumentException("Duplicate instrument token: " + instrument.instrumentToken());
            }
        }

        Set<UUID> eventIds = new HashSet<>();
        List<Tick> ticks = new ArrayList<>();
        long previousSequence = -1;
        for (TickRow row : fixture.ticks()) {
            requireUniqueEvent(eventIds, row.eventId());
            if (row.ingestSequence() <= previousSequence) {
                throw new IllegalArgumentException("Tick ingest sequence must increase");
            }
            previousSequence = row.ingestSequence();
            ticks.add(row.toDomain(instrument(catalog, row.instrumentToken())));
        }

        List<Candle> candles = new ArrayList<>();
        for (CandleRow row : fixture.candles()) {
            requireUniqueEvent(eventIds, row.eventId());
            candles.add(row.toDomain(instrument(catalog, row.instrumentToken())));
        }

        List<OISnapshot> snapshots = new ArrayList<>();
        for (SnapshotRow row : fixture.oiSnapshots()) {
            requireUniqueEvent(eventIds, row.eventId());
            if (!(instrument(catalog, row.instrumentToken()) instanceof Instrument.Option option)) {
                throw new IllegalArgumentException("OI snapshot requires an option instrument");
            }
            snapshots.add(row.toDomain(option));
        }
        return new MarketFixture(fixture.name(), fixture.scenario(), fixture.referenceLevel(), fixture.previousClose(),
                List.copyOf(catalog.values()), ticks, candles, snapshots);
    }

    private static InputStream resource(String name) {
        return Objects.requireNonNull(MarketFixtureLoader.class.getResourceAsStream(RESOURCE_ROOT + name),
                "Fixture resource not found: " + name);
    }

    private static Instrument instrument(Map<Long, Instrument> catalog, long token) {
        Instrument instrument = catalog.get(token);
        if (instrument == null) {
            throw new IllegalArgumentException("Unknown instrument token: " + token);
        }
        return instrument;
    }

    private static void requireUniqueEvent(Set<UUID> eventIds, UUID eventId) {
        if (!eventIds.add(eventId)) {
            throw new IllegalArgumentException("Duplicate fixture event ID: " + eventId);
        }
    }

    private static Price price(BigDecimal amount, Instrument instrument) {
        return amount == null ? null : new Price(amount, instrument.priceUnit());
    }

    private record FixtureDocument(String name, MarketFixture.Scenario scenario, BigDecimal referenceLevel,
                                   BigDecimal previousClose, List<InstrumentRow> instruments, List<TickRow> ticks,
                                   List<CandleRow> candles, List<SnapshotRow> oiSnapshots) { }

    private record InstrumentRow(String kind, long instrumentToken, String exchangeToken, String tradingSymbol,
                                 Instrument.Underlying underlying, LocalDate expiry, BigDecimal strike,
                                 Instrument.OptionType optionType, Integer lotSize, BigDecimal tickSize) {
        Instrument toDomain() {
            if ("INDEX".equals(kind)) {
                return new Instrument.Index(instrumentToken, exchangeToken, tradingSymbol, underlying);
            }
            return new Instrument.Option(instrumentToken, exchangeToken, tradingSymbol, underlying, expiry,
                    new Price(strike, Price.Unit.INDEX_POINTS), optionType, lotSize, new Price(tickSize, Price.Unit.INR));
        }
    }

    private record TickRow(UUID eventId, long ingestSequence, long instrumentToken, Tick.QuoteMode quoteMode,
                           Instant exchangeTimestamp, Instant lastTradeTimestamp, Instant receivedAt, BigDecimal lastPrice,
                           Long lastTradedQuantityUnits, Long dayVolumeUnits, Long openInterestUnits) {
        Tick toDomain(Instrument instrument) {
            return new Tick(eventId, ingestSequence, instrument, Tick.Source.KITE_WEBSOCKET, quoteMode,
                    exchangeTimestamp, lastTradeTimestamp, receivedAt, price(lastPrice, instrument), null,
                    lastTradedQuantityUnits, dayVolumeUnits, openInterestUnits);
        }
    }

    private record CandleRow(UUID eventId, long instrumentToken, Candle.Interval interval, Instant startTime,
                             Instant endTime, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close,
                             Long volumeUnits, boolean closed) {
        Candle toDomain(Instrument instrument) {
            var ohlc = new Ohlc(price(open, instrument), price(high, instrument), price(low, instrument), price(close, instrument));
            return new Candle(eventId, instrument, interval, startTime, endTime, ohlc, volumeUnits, closed);
        }
    }

    private record SnapshotRow(UUID eventId, long instrumentToken, Instant sampledAt, Instant exchangeTimestamp,
                               Instant receivedAt, BigDecimal lastPrice, Long dayVolumeUnits, Long openInterestUnits,
                               OISnapshot.DataQuality dataQuality) {
        OISnapshot toDomain(Instrument.Option option) {
            return new OISnapshot(eventId, option, sampledAt, exchangeTimestamp, receivedAt,
                    price(lastPrice, option), dayVolumeUnits, openInterestUnits, dataQuality);
        }
    }
}
