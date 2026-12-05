import java.math.BigDecimal;

/** $9.99 commission on every purchase and sale. */
public class Stock extends Investment {
    private static final BigDecimal COMMISSION = new BigDecimal("9.99");

    public Stock(String symbol, String name) { super(symbol, name); }

    @Override public String getType() { return "Stock"; }
    @Override protected BigDecimal buyFee() { return COMMISSION; }
    @Override protected BigDecimal sellFee() { return COMMISSION; }
}
