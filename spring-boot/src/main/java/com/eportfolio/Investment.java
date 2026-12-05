package com.eportfolio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Investment {
    @Id
    private String symbol;
    private String name;
    @Enumerated(EnumType.STRING)
    private InvestmentType type;
    private int quantity;
    private BigDecimal price;
    private BigDecimal bookValue = BigDecimal.ZERO;

    protected Investment() {}

    public Investment(String symbol, String name, InvestmentType type) {
        this.symbol = symbol;
        this.name = name;
        this.type = type;
    }

    public void buy(int units, BigDecimal unitPrice) {
        quantity = Math.addExact(quantity, units);
        price = unitPrice;
        bookValue = bookValue.add(Fees.purchaseCost(type, units, unitPrice));
    }

    /** Returns the gain (or loss) made on this sale. */
    public BigDecimal sell(int units, BigDecimal unitPrice) {
        BigDecimal cost = Fees.costOfSold(bookValue, quantity, units);
        quantity -= units;
        price = unitPrice;
        bookValue = bookValue.subtract(cost);
        return Fees.saleProceeds(type, units, unitPrice).subtract(cost);
    }

    public BigDecimal unrealizedGain() {
        return Fees.unrealizedGain(type, quantity, price, bookValue);
    }

    public void setPrice(BigDecimal price) { this.price = price; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public InvestmentType getType() { return type; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getBookValue() { return bookValue; }
}
