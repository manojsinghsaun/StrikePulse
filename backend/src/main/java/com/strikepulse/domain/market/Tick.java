package com.strikepulse.domain.market;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Normalized Kite quote. Nullable fields represent values unavailable from the source packet. */
public record Tick(UUID eventId, long ingestSequence, Instrument instrument, Source source, QuoteMode quoteMode,
                   Instant exchangeTimestamp, Instant lastTradeTimestamp, Instant receivedAt,
                   Price lastPrice, DayQuote dayQuote, Long lastTradedQuantityUnits,
                   Long dayVolumeUnits, Long openInterestUnits) {

    public enum Source { KITE_WEBSOCKET, KITE_REST }
    public enum QuoteMode { LTP, QUOTE, FULL }

    /** Kite's daily close represents the previous trading day's close. */
    public record DayQuote(Price open, Price high, Price low, Price previousClose) {
        void requireUnit(Price.Unit expected) {
            for (Price price : new Price[]{open, high, low, previousClose}) {
                if (price != null) {
                    price.requireUnit(expected);
                }
            }
        }
    }

    public Tick {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(instrument, "instrument");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(quoteMode, "quoteMode");
        Objects.requireNonNull(receivedAt, "receivedAt");
        Objects.requireNonNull(lastPrice, "lastPrice").requireUnit(instrument.priceUnit());
        if (dayQuote != null) {
            dayQuote.requireUnit(instrument.priceUnit());
        }
        if (ingestSequence < 0 || negative(lastTradedQuantityUnits) || negative(dayVolumeUnits)
                || negative(openInterestUnits)) {
            throw new IllegalArgumentException("Tick sequence and quantities cannot be negative");
        }
        if (instrument instanceof Instrument.Index && (lastTradeTimestamp != null
                || lastTradedQuantityUnits != null || dayVolumeUnits != null || openInterestUnits != null)) {
            throw new IllegalArgumentException("Index quotes cannot contain derivative trade quantities or open interest");
        }
    }

    private static boolean negative(Long quantity) {
        return quantity != null && quantity < 0;
    }
}
