package com.strikepulse.domain.market;

import java.util.Objects;

/** OHLC values for a candle interval share a single price unit and valid range. */
public record Ohlc(Price open, Price high, Price low, Price close) {

    public Ohlc {
        Objects.requireNonNull(open, "open");
        Objects.requireNonNull(high, "high").requireUnit(open.unit());
        Objects.requireNonNull(low, "low").requireUnit(open.unit());
        Objects.requireNonNull(close, "close").requireUnit(open.unit());
        if (low.amount().compareTo(high.amount()) > 0
                || open.amount().compareTo(low.amount()) < 0 || open.amount().compareTo(high.amount()) > 0
                || close.amount().compareTo(low.amount()) < 0 || close.amount().compareTo(high.amount()) > 0) {
            throw new IllegalArgumentException("OHLC open and close must be within the low/high range");
        }
    }

    void requireUnit(Price.Unit expected) {
        open.requireUnit(expected);
    }
}
