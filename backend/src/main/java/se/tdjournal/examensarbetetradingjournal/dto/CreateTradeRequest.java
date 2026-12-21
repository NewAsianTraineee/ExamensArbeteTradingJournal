package se.tdjournal.examensarbetetradingjournal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;

import java.math.BigDecimal;
import java.time.LocalDate;


public record CreateTradeRequest(
        @NotBlank(message = "Instrument is required")
String instrument,

@NotNull(message = "Direction is required")
Trade.Direction direction,

@NotNull(message = "Entry price is required")
@DecimalMin(value = "0.0", inclusive = false, message = "Entry price must be greater than 0")
BigDecimal entryPrice,

@NotNull(message = "Stop price is required")
@DecimalMin(value = "0.0", inclusive = false, message = "Stop price must be greater than 0")
BigDecimal stopPrice,

@DecimalMin(value = "0.0", inclusive = false, message = "Exit price must be greater than 0")
BigDecimal exitPrice,

@NotNull(message = "Contracts is required")
@Positive(message = "Contracts must be greater than 0")
Integer contracts,

@NotNull(message = "Contract multiplier is required")
@DecimalMin(value = "0.0", inclusive = false, message = "Contract multiplier must be greater than 0")
BigDecimal contractMultiplier,

@DecimalMin(value = "0.0", message = "Fees cannot be negative")
BigDecimal fees,

@NotNull(message = "Trade date is required")
@PastOrPresent(message = "Trade date cannot be in the future")
LocalDate tradeDate,

@Size(max = 4000, message = "Notes can contain at most 4000 characters")
String notes
){

}
