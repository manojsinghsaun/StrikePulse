package com.strikepulse.domain.market;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MarketDomainTest {

    private final Instant exchange = Instant.parse("2026-12-24T04:30:00Z");
    private final Instant received = exchange.plusMillis(125);
    private final Instrument.Index nifty = new Instrument.Index(1, "101", "NIFTY 50", Instrument.Underlying.NIFTY_50);
    private final Instrument.Option call = option(2, LocalDate.of(2026, 12, 29), Instrument.OptionType.CE);

    @Test
    void instrumentsDistinguishIndexAndOptionContracts() {
        assertThat(nifty.exchange()).isEqualTo(Instrument.Exchange.NSE);
        assertThat(nifty.quoteKey()).isEqualTo("NSE:NIFTY 50");
        assertThat(nifty.priceUnit()).isEqualTo(Price.Unit.INDEX_POINTS);
        assertThat(call.exchange()).isEqualTo(Instrument.Exchange.NFO);
        assertThat(call.priceUnit()).isEqualTo(Price.Unit.INR);
        assertThat(call.strike()).isEqualTo(points("26000"));
        assertThat(call.lotSize()).isEqualTo(50);
        assertThat(call).isNotEqualTo(option(2, LocalDate.of(2027, 1, 5), Instrument.OptionType.CE));
        assertThat(new Instrument.Index(3, "102", "NIFTY BANK", Instrument.Underlying.BANK_NIFTY).underlying())
                .isEqualTo(Instrument.Underlying.BANK_NIFTY);
    }

    @Test
    void rejectsNegativePricesAndInvalidContractQuantities() {
        assertThatThrownBy(() -> rupees("-0.05")).isInstanceOf(IllegalArgumentException.class);
        assertThat(rupees("0.05").amount()).isEqualByComparingTo(new BigDecimal("0.05"));
        assertThatThrownBy(() -> new Instrument.Option(2, "202", "TESTCE", Instrument.Underlying.NIFTY_50,
                call.expiry(), points("26000"), Instrument.OptionType.CE, 0, rupees("0.05")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Instrument.Index(0, "101", "NIFTY 50", Instrument.Underlying.NIFTY_50))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kiteIndexAndOptionPacketsPreserveDifferentFieldsAndTimes() {
        var day = new Tick.DayQuote(points("26000"), points("26050"), points("25950"), points("25800"));
        var index = new Tick(UUID.randomUUID(), 1, nifty, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.FULL,
                exchange, null, received, points("26010"), day, null, null, null);
        var option = new Tick(UUID.randomUUID(), 2, call, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.FULL,
                exchange, exchange.minusSeconds(2), received, rupees("123.45"), null, 50L, 5000L, 250000L);

        assertThat(index.exchangeTimestamp()).isEqualTo(exchange);
        assertThat(index.receivedAt()).isEqualTo(received);
        assertThat(index.openInterestUnits()).isNull();
        assertThat(index.dayVolumeUnits()).isNull();
        assertThat(index.dayQuote().previousClose()).isEqualTo(points("25800"));
        assertThat(option.lastTradeTimestamp()).isNotEqualTo(option.exchangeTimestamp());
        assertThat(option.openInterestUnits()).isEqualTo(250000L);
        assertThat(option.dayVolumeUnits()).isEqualTo(5000L);
    }

    @Test
    void missingKiteFieldsStayUnknownAndZeroRemainsAnObservation() {
        var ltp = new Tick(UUID.randomUUID(), 3, call, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.LTP,
                null, null, received, rupees("100"), null, null, null, null);
        var full = new Tick(UUID.randomUUID(), 4, call, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.FULL,
                exchange, null, received, rupees("100"), null, 0L, 0L, 0L);
        assertThat(ltp.exchangeTimestamp()).isNull();
        assertThat(ltp.openInterestUnits()).isNull();
        assertThat(full.openInterestUnits()).isZero();
    }

    @Test
    void invalidTickFieldsAreRejected() {
        assertThatThrownBy(() -> new Tick(UUID.randomUUID(), 1, nifty, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.FULL,
                exchange, null, received, points("26000"), null, null, null, 0L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Tick(UUID.randomUUID(), 1, call, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.FULL,
                exchange, null, received, rupees("100"), null, null, -1L, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Tick(UUID.randomUUID(), 1, nifty, Tick.Source.KITE_WEBSOCKET, Tick.QuoteMode.LTP,
                null, null, received, rupees("26000"), null, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void candleChecksIntervalOhlcAndQuantity() {
        var ohlc = new Ohlc(points("26000"), points("26000"), points("26000"), points("26000"));
        var candle = new Candle(UUID.randomUUID(), nifty, Candle.Interval.FIVE_MINUTES, exchange,
                exchange.plusSeconds(300), ohlc, null, true);
        assertThat(candle.closed()).isTrue();
        assertThat(candle.ohlc().high()).isEqualTo(candle.ohlc().low());
        assertThatThrownBy(() -> new Candle(UUID.randomUUID(), nifty, Candle.Interval.FIVE_MINUTES,
                exchange, exchange.plusSeconds(60), ohlc, null, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Ohlc(points("26010"), points("26000"), points("25990"), points("26000")))
                .isInstanceOf(IllegalArgumentException.class);
        var premium = new Ohlc(rupees("100"), rupees("110"), rupees("95"), rupees("105"));
        assertThatThrownBy(() -> new Candle(UUID.randomUUID(), call, Candle.Interval.FIVE_MINUTES,
                exchange, exchange.plusSeconds(300), premium, -1L, false)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void oiSnapshotsDistinguishMissingAndZero() {
        var missing = new OISnapshot(UUID.randomUUID(), call, received, null, null, null,
                null, null, OISnapshot.DataQuality.MISSING);
        var valid = new OISnapshot(UUID.randomUUID(), call, received, exchange, received, rupees("100"),
                0L, 0L, OISnapshot.DataQuality.VALID);
        assertThat(missing.openInterestUnits()).isNull();
        assertThat(valid.openInterestUnits()).isZero();
        assertThatThrownBy(() -> new OISnapshot(UUID.randomUUID(), call, received, exchange, received,
                rupees("100"), 0L, null, OISnapshot.DataQuality.VALID)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new OISnapshot(UUID.randomUUID(), call, received, exchange, received,
                rupees("100"), 0L, -1L, OISnapshot.DataQuality.VALID)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void signalEvidenceIsImmutableAndEntryDirectionMustMatchContract() {
        UUID input = UUID.randomUUID();
        var evidence = new ArrayList<>(List.of(input));
        var signal = new Signal(UUID.randomUUID(), call, exchange, received, Signal.Action.CE_ENTRY,
                Signal.EntryMode.BALANCED, evidence, List.of("Test evidence"));
        evidence.clear();
        assertThat(signal.evidenceIds()).containsExactly(input);
        assertThatThrownBy(() -> signal.evidenceIds().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> new Signal(UUID.randomUUID(), call, exchange, received, Signal.Action.PE_ENTRY,
                Signal.EntryMode.BALANCED, List.of(input), List.of("Mismatched contract")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new Signal(UUID.randomUUID(), nifty, exchange, received, Signal.Action.NO_TRADE,
                null, List.of(), List.of("Insufficient data")).action()).isEqualTo(Signal.Action.NO_TRADE);
    }

    private static Instrument.Option option(long token, LocalDate expiry, Instrument.OptionType type) {
        return new Instrument.Option(token, "202", "TEST" + type, Instrument.Underlying.NIFTY_50,
                expiry, points("26000"), type, 50, rupees("0.05"));
    }

    private static Price points(String price) {
        return new Price(new BigDecimal(price), Price.Unit.INDEX_POINTS);
    }

    private static Price rupees(String price) {
        return new Price(new BigDecimal(price), Price.Unit.INR);
    }
}
