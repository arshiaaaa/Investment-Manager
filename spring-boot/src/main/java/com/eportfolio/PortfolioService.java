package com.eportfolio;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PortfolioService {
    public record Gain(BigDecimal realized, BigDecimal unrealized, BigDecimal total,
                       Map<String, BigDecimal> unrealizedBySymbol) {}

    private final InvestmentRepository investments;
    private final SaleRepository sales;

    public PortfolioService(InvestmentRepository investments, SaleRepository sales) {
        this.investments = investments;
        this.sales = sales;
    }

    private static String key(String symbol) {
        return symbol.trim().toUpperCase(Locale.ROOT);
    }

    private Investment find(String symbol) {
        return investments.findById(key(symbol)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No investment with symbol " + symbol));
    }

    public Investment buy(Requests.Buy r) {
        Investment i = investments.findById(key(r.symbol()))
                .orElseGet(() -> new Investment(key(r.symbol()), r.name().trim(), r.type()));
        if (i.getType() != r.type()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, r.symbol() + " is already held as " + i.getType());
        }
        i.buy(r.quantity(), r.price());
        return investments.save(i);
    }

    public Sale sell(String symbol, Requests.Sell r) {
        Investment i = find(symbol);
        if (r.quantity() > i.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only " + i.getQuantity() + " units held");
        }
        BigDecimal gain = i.sell(r.quantity(), r.price());
        if (i.getQuantity() == 0) {
            investments.delete(i);
        }
        return sales.save(new Sale(i.getSymbol(), r.quantity(), gain));
    }

    public Investment updatePrice(String symbol, Requests.Price r) {
        Investment i = find(symbol);
        i.setPrice(r.price());
        return i;
    }

    @Transactional(readOnly = true)
    public Gain gain() {
        BigDecimal realized = sales.findAll().stream().map(Sale::getGain).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> each = investments.findAll().stream()
                .collect(Collectors.toMap(Investment::getSymbol, Investment::unrealizedGain));
        BigDecimal unrealized = each.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Gain(realized, unrealized, realized.add(unrealized), each);
    }

    /** Every filter that is supplied must match. Keywords ignore case. */
    @Transactional(readOnly = true)
    public List<Investment> search(String symbol, String keywords, BigDecimal min, BigDecimal max) {
        return investments.findAll().stream()
                .filter(i -> symbol == null || symbol.isBlank() || i.getSymbol().equals(key(symbol)))
                .filter(i -> keywords == null || keywords.isBlank() || Arrays.stream(keywords.trim().split("\\s+"))
                        .allMatch(w -> i.getName().toLowerCase(Locale.ROOT).contains(w.toLowerCase(Locale.ROOT))))
                .filter(i -> min == null || i.getPrice().compareTo(min) >= 0)
                .filter(i -> max == null || i.getPrice().compareTo(max) <= 0)
                .toList();
    }
}
