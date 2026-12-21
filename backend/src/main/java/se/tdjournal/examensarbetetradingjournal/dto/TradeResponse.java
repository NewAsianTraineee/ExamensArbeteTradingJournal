package se.tdjournal.examensarbetetradingjournal.dto;

import se.tdjournal.examensarbetetradingjournal.entity.Trade;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TradeResponse(

        Long id,
        String instrument,
        Trade.Direction direction,
        BigDecimal entryPrice,
        BigDecimal stopPrice,
        BigDecimal exitPrice,
        Integer contracts,
        BigDecimal contractMultiplier,
        BigDecimal fees,
        BigDecimal resultPoints,
        BigDecimal riskPoints,
        BigDecimal riskDollars,
        BigDecimal grossPnl,
        BigDecimal netPnl,
        BigDecimal rMultiple,
        LocalDate tradeDate,
        String notes
){

}
