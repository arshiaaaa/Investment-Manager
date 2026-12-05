package com.eportfolio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** All money rules in one place, with no Spring dependency. */
public final class Fees {
    private static final BigDecimal STOCK_COMMISSION = new BigDecimal("9.99");
    private static final BigDecimal FUND_REDEMPTION = new BigDecimal("45.00");

    private Fees() {}

    private static BigDecimal value(int quantity, BigDecimal price) {
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Amount a purchase adds to book value. */
    public static BigDecimal purchaseCost(InvestmentType type, int quantity, BigDecimal price) {
        BigDecimal cost = value(quantity, price);
        return type == InvestmentType.STOCK ? cost.add(STOCK_COMMISSION) : cost;
    }

    /** Cash received from a sale, after the fee. */
    public static BigDecimal saleProceeds(InvestmentType type, int quantity, BigDecimal price) {
        BigDecimal fee = type == InvestmentType.STOCK ? STOCK_COMMISSION : FUND_REDEMPTION;
        return value(quantity, price).subtract(fee);
    }

    /** Share of book value belonging to the units being sold. */
    public static BigDecimal costOfSold(BigDecimal bookValue, int held, int sold) {
        if (sold <= 0 || sold > held) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + held);
        }
        return bookValue.multiply(BigDecimal.valueOf(sold))
                .divide(BigDecimal.valueOf(held), 2, RoundingMode.HALF_UP);
    }

    /** Gain if the whole holding were sold now. */
    public static BigDecimal unrealizedGain(InvestmentType type, int quantity, BigDecimal price, BigDecimal bookValue) {
        return saleProceeds(type, quantity, price).subtract(bookValue);
    }
}
