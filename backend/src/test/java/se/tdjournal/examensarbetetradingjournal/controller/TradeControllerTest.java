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
                new BigDecimal("5000.2500"),
                new BigDecimal("5002.5000"),
                2,
                new BigDecimal("50.0000"),
                new BigDecimal("8.00"),
                LocalDate.of(2026, 12, 16),
                "Test trade"
        );
        when(tradeService.createTrade(any(CreateTradeRequest.class))).thenReturn(response);

        String requestJson = """
                {
                  "instrument": "ES",
                  "direction": "LONG",
                  "entryPrice": 5000.2500,
                  "exitPrice": 5002.5000,
                  "contracts": 2,
                  "contractMultiplier": 50.0000,
                  "fees": 8.00,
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
                .andExpect(jsonPath("$.contracts").value(2))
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
                new BigDecimal("17990.0000"),
                1,
                new BigDecimal("20.0000"),
                new BigDecimal("4.00"),
                LocalDate.of(2026, 12, 16),
                "Short trade"
        );
        when(tradeService.getAllTrades()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/trades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].instrument").value("NQ"))
                .andExpect(jsonPath("$[0].direction").value("SHORT"));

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
