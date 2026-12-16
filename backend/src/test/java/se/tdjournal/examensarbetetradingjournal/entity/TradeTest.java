package se.tdjournal.examensarbetetradingjournal.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TradeTest {

    @Test
    void shouldStoreAllTradeFields() {
        Trade trade = new Trade();
        trade.setId(7L);
        trade.setInstrument("ES");
        trade.setDirection(Trade.Direction.LONG);
        trade.setEntryPrice(new BigDecimal("5000.2500"));
        trade.setExitPrice(new BigDecimal("5002.5000"));
        trade.setContracts(2);
        trade.setContractMultiplier(new BigDecimal("50.0000"));
        trade.setFees(new BigDecimal("8.00"));
        trade.setTradeDate(LocalDate.of(2026, 12, 16));
        trade.setNotes("Följde planen hela vägen ut.");

        assertEquals(7L, trade.getId());
        assertEquals("ES", trade.getInstrument());
        assertEquals(Trade.Direction.LONG, trade.getDirection());
        assertEquals(new BigDecimal("5000.2500"), trade.getEntryPrice());
        assertEquals(new BigDecimal("5002.5000"), trade.getExitPrice());
        assertEquals(2, trade.getContracts());
        assertEquals(new BigDecimal("50.0000"), trade.getContractMultiplier());
        assertEquals(new BigDecimal("8.00"), trade.getFees());
        assertEquals(LocalDate.of(2026, 12, 16), trade.getTradeDate());
        assertEquals("Följde planen hela vägen ut.", trade.getNotes());
    }

    @Test
    void shouldOnlyAllowLongAndShortDirections() {
        assertArrayEquals(
                new Trade.Direction[]{Trade.Direction.LONG, Trade.Direction.SHORT},
                Trade.Direction.values()
        );
    }
}
