package com.yeabgezz.tradesettlement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * One made-up example trade. This is a learning project — no real trades,
 * no employer code or data, ever.
 */
public record Trade(
        UUID id,
        String symbol,
        String side,
        BigDecimal quantity,
        BigDecimal price,
        LocalDate tradeDate,
        String status) {

    public static Trade pending(String symbol, String side, BigDecimal quantity,
                                BigDecimal price, LocalDate tradeDate) {
        return new Trade(UUID.randomUUID(), symbol, side, quantity, price,
                tradeDate != null ? tradeDate : LocalDate.now(), "PENDING");
    }
}
