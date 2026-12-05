import java.math.BigDecimal;
import java.math.RoundingMode;

/** One holding, including the money rules for buying and selling it. */
public abstract class Investment {
    private final String symbol;
    private final String name;
    private int quantity;
    private BigDecimal price = BigDecimal.ZERO;
    private BigDecimal bookValue = BigDecimal.ZERO;

    protected Investment(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }

    public abstract String getType();
    protected abstract BigDecimal buyFee();
    protected abstract BigDecimal sellFee();

    private static BigDecimal value(int units, BigDecimal unitPrice) {
        return unitPrice.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
    }

    public void buy(int units, BigDecimal unitPrice) {
        quantity = Math.addExact(quantity, units);
        price = unitPrice;
        bookValue = bookValue.add(value(units, unitPrice)).add(buyFee());
    }

    /** Returns the gain or loss made on this sale. */
    public BigDecimal sell(int units, BigDecimal unitPrice) {
        if (units <= 0 || units > quantity) {
            throw new IllegalArgumentException("You can sell between 1 and " + quantity + " units.");
        }
        BigDecimal cost = bookValue.multiply(BigDecimal.valueOf(units))
                .divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
        quantity -= units;
        price = unitPrice;
        bookValue = bookValue.subtract(cost);
        return value(units, unitPrice).subtract(sellFee()).subtract(cost);
    }

    /** Gain if the whole holding were sold at the current price. */
    public BigDecimal unrealizedGain() {
        return value(quantity, price).subtract(sellFee()).subtract(bookValue);
    }

    public void setPrice(BigDecimal price) { this.price = price; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getBookValue() { return bookValue; }
}
