package se.tdjournal.examensarbetetradingjournal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import se.tdjournal.examensarbetetradingjournal.dto.CreateTradeRequest;
import se.tdjournal.examensarbetetradingjournal.dto.TradeResponse;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;
import se.tdjournal.examensarbetetradingjournal.repository.TradeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TradeServiceTest {

    @Mock
    private TradeRepository tradeRepository;

    @Spy
    private PnlCalculator pnlCalculator = new PnlCalculator();

    @InjectMocks
    private TradeService tradeService;

    @Test
    void createTradeShouldSaveTradeAndReturnResponse() {
        CreateTradeRequest request = new CreateTradeRequest(
                "ES",
                Trade.Direction.LONG,
                new BigDecimal("5000.2500"),
                new BigDecimal("4995.2500"),
                new BigDecimal("5002.5000"),
                2,
                new BigDecimal("50.0000"),
                new BigDecimal("8.00"),
                LocalDate.of(2026, 12, 16),
                "Följde planen hela vägen ut."
        );

        when(tradeRepository.save(any(Trade.class))).thenAnswer(invocation -> {
            Trade trade = invocation.getArgument(0);
            trade.setId(1L);
            return trade;
        });

        TradeResponse response = tradeService.createTrade(request);

        assertEquals(1L, response.id());
        assertEquals("ES", response.instrument());
        assertEquals(Trade.Direction.LONG, response.direction());
        assertEquals(new BigDecimal("5000.2500"), response.entryPrice());
        assertEquals(new BigDecimal("4995.2500"), response.stopPrice());
        assertEquals(new BigDecimal("5002.5000"), response.exitPrice());
        assertEquals(2, response.contracts());
        assertEquals(new BigDecimal("50.0000"), response.contractMultiplier());
        assertEquals(new BigDecimal("8.00"), response.fees());
        assertDecimal("2.25", response.resultPoints());
        assertDecimal("5", response.riskPoints());
        assertDecimal("500", response.riskDollars());
        assertDecimal("225", response.grossPnl());
        assertDecimal("217", response.netPnl());
        assertDecimal("0.4500", response.rMultiple());
        assertEquals(LocalDate.of(2026, 12, 16), response.tradeDate());
        assertEquals("Följde planen hela vägen ut.", response.notes());

        ArgumentCaptor<Trade> captor = ArgumentCaptor.forClass(Trade.class);
        verify(tradeRepository).save(captor.capture());
        Trade savedTrade = captor.getValue();
        assertEquals("ES", savedTrade.getInstrument());
        assertEquals(Trade.Direction.LONG, savedTrade.getDirection());
        assertEquals(new BigDecimal("5000.2500"), savedTrade.getEntryPrice());
        assertEquals(new BigDecimal("4995.2500"), savedTrade.getStopPrice());
        assertEquals(new BigDecimal("5002.5000"), savedTrade.getExitPrice());
        assertEquals(2, savedTrade.getContracts());
        assertEquals(new BigDecimal("50.0000"), savedTrade.getContractMultiplier());
        assertEquals(new BigDecimal("8.00"), savedTrade.getFees());
        assertEquals(LocalDate.of(2026, 12, 16), savedTrade.getTradeDate());
        assertEquals("Följde planen hela vägen ut.", savedTrade.getNotes());
    }

    @Test
    void createTradeShouldDefaultMissingFeesToZeroAndReturnNoPnlForOpenTrade() {
        CreateTradeRequest request = new CreateTradeRequest(
                "NQ",
                Trade.Direction.SHORT,
                new BigDecimal("18000.0000"),
                new BigDecimal("18025.0000"),
                null,
                1,
                new BigDecimal("20.0000"),
                null,
                LocalDate.of(2026, 12, 16),
                null
        );

        when(tradeRepository.save(any(Trade.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TradeResponse response = tradeService.createTrade(request);

        assertEquals(BigDecimal.ZERO, response.fees());
        assertNull(response.resultPoints());
        assertDecimal("25", response.riskPoints());
        assertDecimal("500", response.riskDollars());
        assertNull(response.grossPnl());
        assertNull(response.netPnl());
        assertNull(response.rMultiple());

        ArgumentCaptor<Trade> captor = ArgumentCaptor.forClass(Trade.class);
        verify(tradeRepository).save(captor.capture());
        assertEquals(BigDecimal.ZERO, captor.getValue().getFees());
    }

    @Test
    void getAllTradesShouldMapEntitiesToResponsesWithPnl() {
        Trade first = createTrade(1L, "ES", Trade.Direction.LONG);
        Trade second = createTrade(2L, "NQ", Trade.Direction.SHORT);

        when(tradeRepository.findAll()).thenReturn(List.of(first, second));

        List<TradeResponse> responses = tradeService.getAllTrades();

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals("ES", responses.get(0).instrument());
        assertEquals(Trade.Direction.LONG, responses.get(0).direction());
        assertDecimal("100", responses.get(0).grossPnl());
        assertDecimal("96", responses.get(0).netPnl());
        assertDecimal("0.4000", responses.get(0).rMultiple());

        assertEquals(2L, responses.get(1).id());
        assertEquals("NQ", responses.get(1).instrument());
        assertEquals(Trade.Direction.SHORT, responses.get(1).direction());
        assertDecimal("-100", responses.get(1).grossPnl());
        assertDecimal("-104", responses.get(1).netPnl());
        assertDecimal("-0.4000", responses.get(1).rMultiple());
        assertTrue(responses.stream().anyMatch(response -> response.notes().equals("Testanteckning")));
        verify(tradeRepository).findAll();
    }

    private Trade createTrade(Long id, String instrument, Trade.Direction direction) {
        Trade trade = new Trade();
        trade.setId(id);
        trade.setInstrument(instrument);
        trade.setDirection(direction);
        trade.setEntryPrice(new BigDecimal("5000.0000"));
        trade.setStopPrice(new BigDecimal("4995.0000"));
        trade.setExitPrice(new BigDecimal("5002.0000"));
        trade.setContracts(1);
        trade.setContractMultiplier(new BigDecimal("50.0000"));
        trade.setFees(new BigDecimal("4.00"));
        trade.setTradeDate(LocalDate.of(2026, 12, 16));
        trade.setNotes("Testanteckning");
        return trade;
    }

    private void assertDecimal(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
