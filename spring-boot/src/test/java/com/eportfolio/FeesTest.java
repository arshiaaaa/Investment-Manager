package com.eportfolio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FeesTest {
    private static BigDecimal d(String s) { return new BigDecimal(s); }

    @Test
    void partialStockSaleKeepsRemainingBookValue() {
        Investment i = new Investment("AAA", "Alpha", InvestmentType.STOCK);
        i.buy(100, d("10"));
        assertEquals(d("1009.99"), i.getBookValue());
        assertEquals(d("237.51"), i.sell(25, d("20")));
        assertEquals(d("757.49"), i.getBookValue());
        assertEquals(75, i.getQuantity());
    }

    @Test
    void mutualFundHasRedemptionFeeOnly() {
        Investment i = new Investment("MF", "Fund", InvestmentType.MUTUAL_FUND);
        i.buy(10, d("50"));
        assertEquals(d("500.00"), i.getBookValue());
        assertEquals(d("5.00"), i.sell(5, d("60")));
        assertEquals(d("250.00"), i.getBookValue());
    }

    @Test
    void sellingEverythingClearsBookValue() {
        Investment i = new Investment("AAA", "Alpha", InvestmentType.STOCK);
        i.buy(3, d("10"));
        i.sell(3, d("10"));
        assertEquals(0, i.getBookValue().signum());
    }

    @Test
    void cannotOversell() {
        Investment i = new Investment("AAA", "Alpha", InvestmentType.STOCK);
        i.buy(1, d("10"));
        assertThrows(IllegalArgumentException.class, () -> i.sell(2, d("10")));
    }
}
