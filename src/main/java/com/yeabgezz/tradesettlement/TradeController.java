package com.yeabgezz.tradesettlement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** v0: trades kept in memory. A database comes in a later slice. */
@RestController
@RequestMapping("/trades")
public class TradeController {

    private final List<Trade> trades = new CopyOnWriteArrayList<>();

    public record CreateTradeRequest(String symbol, String side,
                                     BigDecimal quantity, BigDecimal price,
                                     LocalDate tradeDate) {
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateTradeRequest request) {
        if (request.symbol() == null || request.symbol().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Symbol is required."));
        }
        if (request.quantity() == null || request.quantity().signum() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Quantity must be more than zero."));
        }
        Trade trade = Trade.pending(request.symbol().trim().toUpperCase(),
                request.side() != null ? request.side().toUpperCase() : "BUY",
                request.quantity(), request.price(), request.tradeDate());
        trades.add(trade);
        return ResponseEntity.status(HttpStatus.CREATED).body(trade);
    }

    @GetMapping
    public List<Trade> list() {
        return List.copyOf(trades);
    }
}
