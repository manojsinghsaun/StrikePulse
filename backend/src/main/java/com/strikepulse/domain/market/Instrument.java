package com.strikepulse.domain.market;

import java.time.LocalDate;
import java.util.Objects;

/** Catalog identity obtained from the broker; token values are resolved dynamically. */
public sealed interface Instrument permits Instrument.Index, Instrument.Option {

    enum Underlying { NIFTY_50, BANK_NIFTY }
    enum Exchange { NSE, NFO }
    enum OptionType { CE, PE }

    long instrumentToken();
    String exchangeToken();
    String tradingSymbol();
    Underlying underlying();
    Exchange exchange();
    Price.Unit priceUnit();

    default String quoteKey() {
        return exchange() + ":" + tradingSymbol();
    }

    record Index(long instrumentToken, String exchangeToken, String tradingSymbol,
                 Underlying underlying) implements Instrument {
        public Index {
            validateIdentity(instrumentToken, exchangeToken, tradingSymbol, underlying);
        }

        @Override public Exchange exchange() { return Exchange.NSE; }
        @Override public Price.Unit priceUnit() { return Price.Unit.INDEX_POINTS; }
    }

    record Option(long instrumentToken, String exchangeToken, String tradingSymbol,
                  Underlying underlying, LocalDate expiry, Price strike, OptionType optionType,
                  int lotSize, Price tickSize) implements Instrument {
        public Option {
            validateIdentity(instrumentToken, exchangeToken, tradingSymbol, underlying);
            Objects.requireNonNull(expiry, "expiry");
            Objects.requireNonNull(optionType, "optionType");
            Objects.requireNonNull(strike, "strike").requireUnit(Price.Unit.INDEX_POINTS);
            Objects.requireNonNull(tickSize, "tickSize").requireUnit(Price.Unit.INR);
            if (strike.amount().signum() <= 0 || tickSize.amount().signum() <= 0 || lotSize <= 0) {
                throw new IllegalArgumentException("Option strike, tick size and lot size must be positive");
            }
        }

        @Override public Exchange exchange() { return Exchange.NFO; }
        @Override public Price.Unit priceUnit() { return Price.Unit.INR; }
    }

    private static void validateIdentity(long instrumentToken, String exchangeToken, String tradingSymbol,
                                         Underlying underlying) {
        Objects.requireNonNull(underlying, "underlying");
        if (instrumentToken <= 0 || exchangeToken == null || exchangeToken.isBlank()
                || tradingSymbol == null || tradingSymbol.isBlank()) {
            throw new IllegalArgumentException("Instrument token, exchange token and symbol must be valid");
        }
    }
}
