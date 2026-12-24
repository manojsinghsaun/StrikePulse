package com.strikepulse.domain.market;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Explainable paper-trading assessment with immutable references to input events. */
public record Signal(UUID eventId, Instrument instrument, Instant observedAt, Instant generatedAt,
                     Action action, EntryMode entryMode, List<UUID> evidenceIds, List<String> reasons) {

    public enum Action { CE_ENTRY, PE_ENTRY, HOLD, EXIT, NO_TRADE }
    public enum EntryMode { AGGRESSIVE, BALANCED, CONSERVATIVE }

    public Signal {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(instrument, "instrument");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(generatedAt, "generatedAt");
        Objects.requireNonNull(action, "action");
        evidenceIds = List.copyOf(evidenceIds);
        reasons = List.copyOf(reasons);

        if (action == Action.CE_ENTRY || action == Action.PE_ENTRY) {
            Objects.requireNonNull(entryMode, "entryMode");
            Instrument.OptionType expected = action == Action.CE_ENTRY
                    ? Instrument.OptionType.CE : Instrument.OptionType.PE;
            if (!(instrument instanceof Instrument.Option option) || option.optionType() != expected) {
                throw new IllegalArgumentException("Entry signal requires a matching option contract");
            }
        }
    }
}
