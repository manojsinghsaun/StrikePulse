package com.strikepulse.fixtures;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.strikepulse.domain.market.Candle;
import com.strikepulse.domain.market.Instrument;
import com.strikepulse.domain.market.OISnapshot;
import com.strikepulse.domain.market.Tick;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MarketFixtureTest {

    private final MarketFixtureLoader loader = new MarketFixtureLoader();
    private final ObjectMapper mapper = new ObjectMapper();

    MarketFixtureTest() throws IOException { }

    @ParameterizedTest
    @ValueSource(strings = {"normal-trading.json", "breakout.json", "opening-gap.json"})
    void fixturesAreReproducibleAndExpectedCandlesMatchTicks(String resource) throws IOException {
        MarketFixture fixture = loader.load(resource);
        assertThat(fixture).isEqualTo(loader.load(resource));
        assertThat(fixture.instruments()).hasSize(3);
        assertThat(fixture.ticks()).isNotEmpty();

        for (Candle candle : fixture.candles()) {
            List<Tick> inputs = fixture.ticks().stream()
                    .filter(tick -> tick.instrument().equals(candle.instrument()) && tick.exchangeTimestamp() != null)
                    .filter(tick -> !tick.exchangeTimestamp().isBefore(candle.startTime())
                            && tick.exchangeTimestamp().isBefore(candle.endTime()))
                    .sorted(Comparator.comparing(Tick::exchangeTimestamp))
                    .toList();
            assertThat(inputs).isNotEmpty();
            List<BigDecimal> prices = inputs.stream().map(tick -> tick.lastPrice().amount()).toList();
            assertThat(candle.ohlc().open().amount()).isEqualByComparingTo(prices.getFirst());
            assertThat(candle.ohlc().high().amount()).isEqualByComparingTo(prices.stream().max(BigDecimal::compareTo).orElseThrow());
            assertThat(candle.ohlc().low().amount()).isEqualByComparingTo(prices.stream().min(BigDecimal::compareTo).orElseThrow());
            assertThat(candle.ohlc().close().amount()).isEqualByComparingTo(prices.getLast());
        }

        for (OISnapshot snapshot : fixture.oiSnapshots()) {
            if (snapshot.dataQuality() == OISnapshot.DataQuality.VALID) {
                assertThat(fixture.ticks()).anySatisfy(tick -> {
                    assertThat(tick.instrument()).isEqualTo(snapshot.instrument());
                    assertThat(tick.exchangeTimestamp()).isEqualTo(snapshot.exchangeTimestamp());
                    assertThat(tick.receivedAt()).isEqualTo(snapshot.receivedAt());
                    assertThat(tick.lastPrice()).isEqualTo(snapshot.lastPrice());
                    assertThat(tick.dayVolumeUnits()).isEqualTo(snapshot.dayVolumeUnits());
                    assertThat(tick.openInterestUnits()).isEqualTo(snapshot.openInterestUnits());
                });
            }
        }
    }

    @Test
    void normalTradingIncludesSixFiveMinuteCandlesAndBothOptionSides() throws IOException {
        MarketFixture fixture = loader.load("normal-trading.json");
        assertThat(fixture.scenario()).isEqualTo(MarketFixture.Scenario.NORMAL_TRADING);
        assertThat(fiveMinuteCandles(fixture)).hasSize(6);
        assertThat(fixture.candles()).filteredOn(candle -> candle.interval() == Candle.Interval.FIFTEEN_MINUTES).hasSize(2);
        assertThat(fixture.oiSnapshots()).hasSize(12).allMatch(snapshot -> snapshot.dataQuality() == OISnapshot.DataQuality.VALID);
        assertThat(fixture.oiSnapshots()).extracting(snapshot -> snapshot.instrument().optionType())
                .contains(Instrument.OptionType.CE, Instrument.OptionType.PE);
        assertThat(fixture.ticks()).filteredOn(tick -> tick.instrument() instanceof Instrument.Index)
                .allMatch(tick -> tick.openInterestUnits() == null);
    }

    @Test
    void bankNiftyBreakoutHasCompletedCloseAboveReferenceLevel() throws IOException {
        MarketFixture fixture = loader.load("breakout.json");
        List<Candle> candles = fiveMinuteCandles(fixture);
        assertThat(fixture.scenario()).isEqualTo(MarketFixture.Scenario.BREAKOUT);
        assertThat(candles).allMatch(candle -> candle.instrument().underlying() == Instrument.Underlying.BANK_NIFTY);
        assertThat(candles.get(2).ohlc().close().amount()).isLessThan(fixture.referenceLevel());
        assertThat(candles.get(3).ohlc().close().amount()).isGreaterThan(fixture.referenceLevel());
        assertThat(candles.get(3).closed()).isTrue();
    }

    @Test
    void openingGapPreservesMissingIntervalAndUnknownMarketFields() throws IOException {
        MarketFixture fixture = loader.load("opening-gap.json");
        List<Candle> candles = fiveMinuteCandles(fixture);
        assertThat(fixture.scenario()).isEqualTo(MarketFixture.Scenario.OPENING_GAP);
        assertThat(candles.getFirst().ohlc().open().amount()).isGreaterThan(fixture.previousClose());
        assertThat(candles).hasSize(5).noneMatch(candle -> candle.startTime().equals(Instant.parse("2026-12-23T03:55:00Z")));
        assertThat(fixture.candles()).filteredOn(candle -> candle.interval() == Candle.Interval.FIFTEEN_MINUTES).hasSize(1);
        assertThat(fixture.oiSnapshots()).filteredOn(snapshot -> snapshot.dataQuality() == OISnapshot.DataQuality.MISSING)
                .hasSize(2).allMatch(snapshot -> snapshot.openInterestUnits() == null && snapshot.lastPrice() == null);
        assertThat(fixture.ticks()).filteredOn(tick -> tick.quoteMode() == Tick.QuoteMode.LTP)
                .hasSize(1).allMatch(tick -> tick.exchangeTimestamp() == null);
    }

    @Test
    void negativePriceIsRejectedByJsonSchemaBeforeDomainMapping() {
        assertThatThrownBy(() -> loader.load("invalid-negative-price.json"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Fixture schema validation failed")
                .hasMessageContaining("lastPrice");
    }

    @Test
    void missingAndUnknownFieldsAreRejectedByJsonSchema() throws IOException {
        ObjectNode incomplete = normalFixtureJson();
        ((ObjectNode) incomplete.path("ticks").get(0)).remove("receivedAt");
        assertThatThrownBy(() -> load(incomplete)).hasMessageContaining("Fixture schema validation failed")
                .hasMessageContaining("receivedAt");
        ObjectNode extra = normalFixtureJson();
        ((ObjectNode) extra.path("ticks").get(0)).put("unexpectedField", 1);
        assertThatThrownBy(() -> load(extra)).hasMessageContaining("Fixture schema validation failed")
                .hasMessageContaining("unexpectedField");
    }

    @Test
    void unknownReferencesDuplicateIdsAndInvalidOhlcAreRejected() throws IOException {
        ObjectNode unknown = normalFixtureJson();
        ((ObjectNode) unknown.path("ticks").get(0)).put("instrumentToken", 987654);
        assertThatThrownBy(() -> load(unknown)).hasMessageContaining("Unknown instrument token");
        ObjectNode duplicate = normalFixtureJson();
        ((ObjectNode) duplicate.path("ticks").get(1)).put("eventId", duplicate.path("ticks").get(0).path("eventId").asText());
        assertThatThrownBy(() -> load(duplicate)).hasMessageContaining("Duplicate fixture event ID");
        ObjectNode invalidCandle = normalFixtureJson();
        ((ObjectNode) invalidCandle.path("candles").get(0)).put("high", 1);
        assertThatThrownBy(() -> load(invalidCandle)).hasMessageContaining("OHLC");
    }

    private static List<Candle> fiveMinuteCandles(MarketFixture fixture) {
        return fixture.candles().stream().filter(candle -> candle.interval() == Candle.Interval.FIVE_MINUTES).toList();
    }

    private ObjectNode normalFixtureJson() throws IOException {
        try (var input = getClass().getResourceAsStream("/market-fixtures/normal-trading.json")) {
            return (ObjectNode) mapper.readTree(input);
        }
    }

    private MarketFixture load(ObjectNode document) throws IOException {
        try (var input = new ByteArrayInputStream(mapper.writeValueAsBytes(document))) {
            return loader.load(input);
        }
    }
}
