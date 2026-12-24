package com.strikepulse.domain.market;

import java.math.BigDecimal;
import java.util.Objects;

/** Normalized decimal price. Option premiums are INR per unit, index levels are points. */
public record Price(BigDecimal amount, Unit unit) {

    public enum Unit { INDEX_POINTS, INR }

    public Price {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(unit, "unit");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    void requireUnit(Unit expected) {
        if (unit != expected) {
            throw new IllegalArgumentException("Expected price unit " + expected);
        }
    }
}
