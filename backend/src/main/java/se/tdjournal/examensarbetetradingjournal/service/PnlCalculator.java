package se.tdjournal.examensarbetetradingjournal.service;

import org.springframework.stereotype.Component;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates result points, risk points, risk in dollars, gross PnL,
 * net PnL and R multiple for a trade.
 *
 * contractMultiplier is the point value in USD per index point,
 * for example ES = 50, MES = 5, NQ = 20 and MNQ = 2.
 * Fees are optional; a missing fee value is treated as zero.
 * R is always calculated against the initial stop price.
 */
@Component
public class PnlCalculator {

    public PnlResult calculate(Trade trade) {

        // Result in index points:
        // Long: Exit - Entry
        // Short: Entry - Exit
        BigDecimal resultPoints = calculateResultPoints(trade);

        // Risk in points, always measured from the initial stop price:
        // ABS(Entry - Stop)
        BigDecimal riskPoints = calculateRiskPoints(trade);

        BigDecimal contractMultiplier = trade.getContractMultiplier();
        BigDecimal contracts = trade.getContracts() == null
                ? null
                : BigDecimal.valueOf(trade.getContracts());

        // Total risk in dollars = risk points * point value * contracts.
        BigDecimal riskDollars = null;
        if (riskPoints != null && contractMultiplier != null && contracts != null) {
            riskDollars = riskPoints
                    .multiply(contractMultiplier)
                    .multiply(contracts);
        }

        // An open trade has no exit price, so PnL and R cannot be calculated yet.
        // Missing structural data is handled the same way.
        if (resultPoints == null || contractMultiplier == null || contracts == null) {
            return new PnlResult(resultPoints, riskPoints, riskDollars, null, null, null);
        }

        // Gross PnL = result points * point value * contracts.
        BigDecimal grossPnl = resultPoints
                .multiply(contractMultiplier)
                .multiply(contracts);

        // Fees are optional; missing fees count as zero.
        BigDecimal fees = trade.getFees() == null
                ? BigDecimal.ZERO
                : trade.getFees();

        // Net PnL = gross PnL - fees.
        BigDecimal netPnl = grossPnl.subtract(fees);

        // R multiple = result points / risk points.
        // If risk is zero we return null instead of dividing by zero.
        BigDecimal rMultiple = null;
        if (riskPoints != null && riskPoints.signum() != 0) {
            rMultiple = resultPoints.divide(riskPoints, 4, RoundingMode.HALF_UP);
        }

        return new PnlResult(resultPoints, riskPoints, riskDollars, grossPnl, netPnl, rMultiple);
    }

    private BigDecimal calculateResultPoints(Trade trade) {
        if (trade.getExitPrice() == null) {
            return null;
        }

        // Long trades profit when exit is above entry.
        if (trade.getDirection() == Trade.Direction.LONG) {
            return trade.getExitPrice().subtract(trade.getEntryPrice());
        }

        // Short trades profit when exit is below entry.
        return trade.getEntryPrice().subtract(trade.getExitPrice());
    }

    private BigDecimal calculateRiskPoints(Trade trade) {
        if (trade.getStopPrice() == null) {
            return null;
        }

        // Absolute distance keeps risk positive for both long and short trades.
        return trade.getEntryPrice().subtract(trade.getStopPrice()).abs();
    }

    /**
     * Calculated values returned for one trade.
     */
    public record PnlResult(
            BigDecimal resultPoints,
            BigDecimal riskPoints,
            BigDecimal riskDollars,
            BigDecimal grossPnl,
            BigDecimal netPnl,
            BigDecimal rMultiple
    ) {
    }
}
