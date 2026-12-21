package se.tdjournal.examensarbetetradingjournal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.tdjournal.examensarbetetradingjournal.dto.CreateTradeRequest;
import se.tdjournal.examensarbetetradingjournal.dto.TradeResponse;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;
import se.tdjournal.examensarbetetradingjournal.service.TradeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TradeController.class)
@AutoConfigureMockMvc(addFilters = false)
class TradeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TradeService tradeService;

    @Test
    void postTradeShouldReturnCreatedTrade() throws Exception {
        TradeResponse response = new TradeResponse(
                1L,
                "ES",
                Trade.Direction.LONG,
                new BigDecimal("6000.0000"),
                new BigDecimal("5995.0000"),
                new BigDecimal("6012.5000"),
                1,
                new BigDecimal("50.0000"),
                new BigDecimal("4.00"),
                new BigDecimal("12.5000"),
                new BigDecimal("5.0000"),
                new BigDecimal("250.0000"),
                new BigDecimal("625.0000"),
                new BigDecimal("621.0000"),
                new BigDecimal("2.5000"),
                LocalDate.of(2026, 12, 16),
                "Test trade"
        );
        when(tradeService.createTrade(any(CreateTradeRequest.class))).thenReturn(response);

        String requestJson = """
                {
                  "instrument": "ES",
                  "direction": "LONG",
                  "entryPrice": 6000.0000,
                  "stopPrice": 5995.0000,
                  "exitPrice": 6012.5000,
                  "contracts": 1,
                  "contractMultiplier": 50.0000,
                  "fees": 4.00,
                  "tradeDate": "2026-12-16",
                  "notes": "Test trade"
                }
                """;

        mockMvc.perform(post("/api/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.instrument").value("ES"))
                .andExpect(jsonPath("$.direction").value("LONG"))
                .andExpect(jsonPath("$.contracts").value(1))
                .andExpect(jsonPath("$.resultPoints").isNumber())
                .andExpect(jsonPath("$.riskPoints").isNumber())
                .andExpect(jsonPath("$.riskDollars").isNumber())
                .andExpect(jsonPath("$.grossPnl").isNumber())
                .andExpect(jsonPath("$.netPnl").isNumber())
                .andExpect(jsonPath("$.rMultiple").isNumber())
                .andExpect(jsonPath("$.notes").value("Test trade"));

        verify(tradeService).createTrade(any(CreateTradeRequest.class));
    }

    @Test
    void getAllTradesShouldReturnTradeList() throws Exception {
        TradeResponse response = new TradeResponse(
                2L,
                "NQ",
                Trade.Direction.SHORT,
                new BigDecimal("18000.0000"),
                new BigDecimal("18025.0000"),
                new BigDecimal("17990.0000"),
                1,
                new BigDecimal("20.0000"),
                new BigDecimal("4.00"),
                new BigDecimal("10.0000"),
                new BigDecimal("25.0000"),
                new BigDecimal("500.0000"),
                new BigDecimal("200.0000"),
                new BigDecimal("196.0000"),
                new BigDecimal("0.4000"),
                LocalDate.of(2026, 12, 16),
                "Short trade"
        );
        when(tradeService.getAllTrades()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/trades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].instrument").value("NQ"))
                .andExpect(jsonPath("$[0].direction").value("SHORT"))
                .andExpect(jsonPath("$[0].netPnl").isNumber())
                .andExpect(jsonPath("$[0].rMultiple").isNumber());

        verify(tradeService).getAllTrades();
    }

    @Test
    void postInvalidTradeShouldReturnBadRequest() throws Exception {
        String invalidRequestJson = """
                {
                  "instrument": "",
                  "direction": "LONG",
                  "entryPrice": 0,
                  "contracts": 0,
                  "contractMultiplier": 0,
                  "tradeDate": "2099-01-01"
                }
                """;

        mockMvc.perform(post("/api/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson))
                .andExpect(status().isBadRequest());
    }
}
