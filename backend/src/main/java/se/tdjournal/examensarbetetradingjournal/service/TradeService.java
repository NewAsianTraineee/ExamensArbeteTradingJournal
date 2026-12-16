package se.tdjournal.examensarbetetradingjournal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.tdjournal.examensarbetetradingjournal.dto.CreateTradeRequest;
import se.tdjournal.examensarbetetradingjournal.dto.TradeResponse;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;
import se.tdjournal.examensarbetetradingjournal.repository.TradeRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TradeService {

    private final TradeRepository tradeRepository;

    public TradeService(TradeRepository tradeRepository) {
        this.tradeRepository = tradeRepository;
    }

    @Transactional
    public TradeResponse createTrade(CreateTradeRequest request) {

        Trade trade = new Trade();
        trade.setInstrument(request.instrument());
        trade.setDirection(request.direction());
        trade.setEntryPrice(request.entryPrice());
        trade.setExitPrice(request.exitPrice());
        trade.setContracts(request.contracts());
        trade.setContractMultiplier(request.contractMultiplier());
        trade.setFees(request.fees() == null ? BigDecimal.ZERO : request.fees());
        trade.setTradeDate(request.tradeDate());
        trade.setNotes(request.notes());

        Trade saved = tradeRepository.save(trade);

        return toResponse(saved);

    }

    @Transactional(readOnly = true)
    public List<TradeResponse> getAllTrades() {
        return tradeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TradeResponse toResponse(Trade trade) {
        return new TradeResponse(
                trade.getId(),
                trade.getInstrument(),
                trade.getDirection(),
                trade.getEntryPrice(),
                trade.getExitPrice(),
                trade.getContracts(),
                trade.getContractMultiplier(),
                trade.getFees(),
                trade.getTradeDate(),
                trade.getNotes()
        );
    }
}
