package com.yeabgezz.tradesettlement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
        if (request.price() == null || request.price().signum() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Price must be more than zero."));
        }
        String side = request.side() != null ? request.side().toUpperCase() : "BUY";
        if (!side.equals("BUY") && !side.equals("SELL")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Side must be BUY or SELL."));
        }
        Trade trade = Trade.pending(request.symbol().trim().toUpperCase(),
                side,
                request.quantity(), request.price(), request.tradeDate());
        trades.add(trade);
        return ResponseEntity.status(HttpStatus.CREATED).body(trade);
    }

    @GetMapping
    public List<Trade> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String symbol) {
        return trades.stream()
                .filter(t -> status == null
                        || t.status().equalsIgnoreCase(status))
                .filter(t -> symbol == null
                        || t.symbol().equalsIgnoreCase(symbol))
                .toList();
    }

    public record StatusRequest(String status, String failReason) {
    }

    /** Move a trade PENDING -> SETTLED or FAILED (with a reason). */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id,
                                          @RequestBody StatusRequest request) {
        String status = request.status() != null
                ? request.status().toUpperCase() : "";
        if (!status.equals("SETTLED") && !status.equals("FAILED")) {
            return ResponseEntity.badRequest().body(Map.of("error",
                    "Status must be SETTLED or FAILED."));
        }
        if (status.equals("FAILED")
                && (request.failReason() == null || request.failReason().isBlank())) {
            return ResponseEntity.badRequest().body(Map.of("error",
                    "A failed trade needs a reason."));
        }
        for (int i = 0; i < trades.size(); i++) {
            if (trades.get(i).id().equals(id)) {
                Trade updated = trades.get(i).withStatus(status, request.failReason());
                trades.set(i, updated);
                return ResponseEntity.ok(updated);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "That trade was not found."));
    }
}
