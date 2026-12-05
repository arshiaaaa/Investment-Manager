import java.math.BigDecimal;

/** No purchase fee, $45 redemption fee on every sale. */
public class MutualFund extends Investment {
    private static final BigDecimal REDEMPTION = new BigDecimal("45.00");

    public MutualFund(String symbol, String name) { super(symbol, name); }

    @Override public String getType() { return "Mutual Fund"; }
    @Override protected BigDecimal buyFee() { return BigDecimal.ZERO; }
    @Override protected BigDecimal sellFee() { return REDEMPTION; }
}
