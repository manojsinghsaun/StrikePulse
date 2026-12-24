package com.strikepulse.domain.market;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** An interval candle uses an inclusive start, exclusive end and interval volume in units. */
public record Candle(UUID eventId, Instrument instrument, Interval interval, Instant startTime,
                     Instant endTime, Ohlc ohlc, Long volumeUnits, boolean closed) {

    public enum Interval {
        ONE_MINUTE(1), FIVE_MINUTES(5), FIFTEEN_MINUTES(15);

        private final Duration duration;

        Interval(long minutes) {
            duration = Duration.ofMinutes(minutes);
        }

        public Duration duration() {
            return duration;
        }
    }

    public Candle {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(instrument, "instrument");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(startTime, "startTime");
        Objects.requireNonNull(endTime, "endTime");
        Objects.requireNonNull(ohlc, "ohlc").requireUnit(instrument.priceUnit());
        if (!Duration.between(startTime, endTime).equals(interval.duration())) {
            throw new IllegalArgumentException("Candle timestamps must match the interval duration");
        }
        if (volumeUnits != null && volumeUnits < 0) {
            throw new IllegalArgumentException("Candle volume cannot be negative");
        }
        if (instrument instanceof Instrument.Index && volumeUnits != null) {
            throw new IllegalArgumentException("Index candle volume is unavailable");
        }
    }
}
