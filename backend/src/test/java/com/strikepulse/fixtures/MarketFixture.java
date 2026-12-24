package com.strikepulse.fixtures;

import java.math.BigDecimal;
import java.util.List;

import com.strikepulse.domain.market.Candle;
import com.strikepulse.domain.market.Instrument;
import com.strikepulse.domain.market.OISnapshot;
import com.strikepulse.domain.market.Tick;

/** A fixed, synthetic market session and its expected normalized observations. */
public record MarketFixture(String name, Scenario scenario, BigDecimal referenceLevel, BigDecimal previousClose,
                            List<Instrument> instruments, List<Tick> ticks, List<Candle> candles,
                            List<OISnapshot> oiSnapshots) {

    public enum Scenario { NORMAL_TRADING, BREAKOUT, OPENING_GAP }

    public MarketFixture {
        instruments = List.copyOf(instruments);
        ticks = List.copyOf(ticks);
        candles = List.copyOf(candles);
        oiSnapshots = List.copyOf(oiSnapshots);
    }
}
