package com.strikepulse.domain.market;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** A scheduled option observation. Missing values are nullable; zero is a valid observed quantity. */
public record OISnapshot(UUID eventId, Instrument.Option instrument, Instant sampledAt,
                         Instant exchangeTimestamp, Instant receivedAt, Price lastPrice,
                         Long dayVolumeUnits, Long openInterestUnits, DataQuality dataQuality) {

    public enum DataQuality { VALID, STALE, MISSING }

    public OISnapshot {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(instrument, "instrument");
        Objects.requireNonNull(sampledAt, "sampledAt");
        Objects.requireNonNull(dataQuality, "dataQuality");
        if (lastPrice != null) {
            lastPrice.requireUnit(instrument.priceUnit());
        }
        if ((dayVolumeUnits != null && dayVolumeUnits < 0) || (openInterestUnits != null && openInterestUnits < 0)) {
            throw new IllegalArgumentException("Snapshot quantities cannot be negative");
        }
        if (dataQuality == DataQuality.VALID && (exchangeTimestamp == null || receivedAt == null
                || lastPrice == null || dayVolumeUnits == null || openInterestUnits == null)) {
            throw new IllegalArgumentException("Valid snapshots require timestamps, price, volume and OI");
        }
    }
}
