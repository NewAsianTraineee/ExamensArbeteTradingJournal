package se.tdjournal.examensarbetetradingjournal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.tdjournal.examensarbetetradingjournal.entity.Trade;

public interface TradeRepository extends JpaRepository<Trade, Long> {
}