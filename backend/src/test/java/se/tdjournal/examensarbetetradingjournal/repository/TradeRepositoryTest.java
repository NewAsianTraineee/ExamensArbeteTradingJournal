package se.tdjournal.examensarbetetradingjournal.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TradeRepositoryTest {

    @Autowired
    private TradeRepository tradeRepository;

    @Test
    void shouldSaveAndRetrieveTradeWithAllFields() {
        Trade trade = createTrade("ES", Trade.Direction.LONG);
        trade.setExitPrice(new BigDecimal("5002.5000"));
        trade.setFees(new BigDecimal("8.00"));
        trade.setNotes("Följde planen hela vägen ut.");

        Trade saved = tradeRepository.saveAndFlush(trade);
        Optional<Trade> result = tradeRepository.findById(saved.getId());

        assertTrue(result.isPresent());
        Trade found = result.get();
        assertNotNull(found.getId());
        assertEquals("ES", found.getInstrument());
        assertEquals(Trade.Direction.LONG, found.getDirection());
        assertEquals(0, new BigDecimal("5000.2500").compareTo(found.getEntryPrice()));
        assertEquals(0, new BigDecimal("5002.5000").compareTo(found.getExitPrice()));
        assertEquals(2, found.getContracts());
        assertEquals(0, new BigDecimal("50.0000").compareTo(found.getContractMultiplier()));
        assertEquals(0, new BigDecimal("8.00").compareTo(found.getFees()));
        assertEquals(LocalDate.of(2026, 12, 16), found.getTradeDate());
        assertEquals("Följde planen hela vägen ut.", found.getNotes());
    }

    @Test
    void shouldSaveTradeWithoutExitPriceAndFees() {
        Trade trade = createTrade("NQ", Trade.Direction.SHORT);

        Trade saved = tradeRepository.saveAndFlush(trade);
        Trade found = tradeRepository.findById(saved.getId()).orElseThrow();

        assertEquals(Trade.Direction.SHORT, found.getDirection());
        assertNull(found.getExitPrice());
        assertNull(found.getFees());
    }

    @Test
    void shouldFindSavedTradeInFindAll() {
        Trade saved = tradeRepository.saveAndFlush(createTrade("YM", Trade.Direction.LONG));

        assertTrue(tradeRepository.findAll().stream()
                .anyMatch(trade -> saved.getId().equals(trade.getId())));
    }

    private Trade createTrade(String instrument, Trade.Direction direction) {
        Trade trade = new Trade();
        trade.setInstrument(instrument);
        trade.setDirection(direction);
        trade.setEntryPrice(new BigDecimal("5000.2500"));
        trade.setContracts(2);
        trade.setContractMultiplier(new BigDecimal("50.0000"));
        trade.setTradeDate(LocalDate.of(2026, 12, 16));
        return trade;
    }
}
