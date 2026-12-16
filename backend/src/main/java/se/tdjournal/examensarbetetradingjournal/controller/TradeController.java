package se.tdjournal.examensarbetetradingjournal.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.tdjournal.examensarbetetradingjournal.dto.CreateTradeRequest;
import se.tdjournal.examensarbetetradingjournal.dto.TradeResponse;
import se.tdjournal.examensarbetetradingjournal.service.TradeService;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping
    public ResponseEntity<TradeResponse> createTrade(@Valid @RequestBody CreateTradeRequest request) {
        TradeResponse createdTrade = tradeService.createTrade(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTrade);
    }

    @GetMapping
    public List<TradeResponse> getAllTrades() {
        return tradeService.getAllTrades();
    }
}
