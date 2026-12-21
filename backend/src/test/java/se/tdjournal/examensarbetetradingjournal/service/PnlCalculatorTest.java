package se.tdjournal.examensarbetetradingjournal.service;

import org.junit.jupiter.api.Test;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PnlCalculatorTest {

    private final PnlCalculator calculator = new PnlCalculator();

    @Test
    void calculatesLongMnqExample() {
        Trade trade = trade(Trade.Direction.LONG, "25450", "25430", "25490", 2, "2", "2");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("40", result.resultPoints());
        assertDecimal("20", result.riskPoints());
        assertDecimal("80", result.riskDollars());
        assertDecimal("160", result.grossPnl());
        assertDecimal("158", result.netPnl());
        assertDecimal("2.0000", result.rMultiple());
    }

    @Test
    void calculatesLongEsExample() {
        Trade trade = trade(Trade.Direction.LONG, "6000", "5995", "6012.50", 1, "50", "4");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("12.5", result.resultPoints());
        assertDecimal("5", result.riskPoints());
        assertDecimal("250", result.riskDollars());
        assertDecimal("625", result.grossPnl());
        assertDecimal("621", result.netPnl());
        assertDecimal("2.5000", result.rMultiple());
    }

    @Test
    void calculatesLongMesExample() {
        Trade trade = trade(Trade.Direction.LONG, "6000", "5995", "6012.50", 1, "5", "1");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("12.5", result.resultPoints());
        assertDecimal("5", result.riskPoints());
        assertDecimal("25", result.riskDollars());
        assertDecimal("62.5", result.grossPnl());
        assertDecimal("61.5", result.netPnl());
        assertDecimal("2.5000", result.rMultiple());
    }

    @Test
    void calculatesShortNqExample() {
        Trade trade = trade(Trade.Direction.SHORT, "18000", "18025", "17990", 1, "20", "4");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("10", result.resultPoints());
        assertDecimal("25", result.riskPoints());
        assertDecimal("500", result.riskDollars());
        assertDecimal("200", result.grossPnl());
        assertDecimal("196", result.netPnl());
        assertDecimal("0.4000", result.rMultiple());
    }

    @Test
    void usesAbsoluteRiskForShortTrade() {
        Trade trade = trade(Trade.Direction.SHORT, "5000", "5005", "4995", 1, "50", "0");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("5", result.resultPoints());
        assertDecimal("5", result.riskPoints());
        assertDecimal("250", result.riskDollars());
        assertDecimal("1.0000", result.rMultiple());
    }

    @Test
    void returnsNoPnlForOpenTrade() {
        Trade trade = trade(Trade.Direction.LONG, "25450", "25430", null, 2, "2", "2");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertNull(result.resultPoints());
        assertDecimal("20", result.riskPoints());
        assertDecimal("80", result.riskDollars());
        assertNull(result.grossPnl());
        assertNull(result.netPnl());
        assertNull(result.rMultiple());
    }

    @Test
    void treatsMissingFeesAsZero() {
        Trade trade = trade(Trade.Direction.LONG, "6000", "5995", "6012.50", 1, "50", null);

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("625", result.grossPnl());
        assertDecimal("625", result.netPnl());
        assertDecimal("2.5000", result.rMultiple());
    }

    @Test
    void returnsOnlyGrossPnlWhenStopIsMissing() {
        Trade trade = trade(Trade.Direction.LONG, "6000", null, "6012.50", 1, "50", "4");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("12.5", result.resultPoints());
        assertNull(result.riskPoints());
        assertNull(result.riskDollars());
        assertDecimal("625", result.grossPnl());
        assertDecimal("621", result.netPnl());
        assertNull(result.rMultiple());
    }

    @Test
    void returnsNullRWhenRiskIsZero() {
        Trade trade = trade(Trade.Direction.LONG, "6000", "6000", "6002", 1, "50", "0");

        PnlCalculator.PnlResult result = calculator.calculate(trade);

        assertDecimal("2", result.resultPoints());
        assertDecimal("0", result.riskPoints());
        assertDecimal("0", result.riskDollars());
        assertDecimal("100", result.grossPnl());
        assertDecimal("100", result.netPnl());
        assertNull(result.rMultiple());
    }

    private Trade trade(
            Trade.Direction direction,
            String entry,
            String stop,
            String exit,
            int contracts,
            String multiplier,
            String fees
    ) {
        Trade trade = new Trade();
        trade.setInstrument("NQ");
        trade.setDirection(direction);
        trade.setEntryPrice(new BigDecimal(entry));
        trade.setStopPrice(stop == null ? null : new BigDecimal(stop));
        trade.setExitPrice(exit == null ? null : new BigDecimal(exit));
        trade.setContracts(contracts);
        trade.setContractMultiplier(new BigDecimal(multiplier));
        trade.setFees(fees == null ? null : new BigDecimal(fees));
        return trade;
    }

    private void assertDecimal(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
