package com.eportfolio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/** Kept after a holding is sold out, so realized gains are not lost. */
@Entity
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String symbol;
    private int quantity;
    private BigDecimal gain;

    protected Sale() {}

    public Sale(String symbol, int quantity, BigDecimal gain) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.gain = gain;
    }

    public Long getId() { return id; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public BigDecimal getGain() { return gain; }
}
