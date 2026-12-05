package com.eportfolio;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public final class Requests {
    private Requests() {}

    public record Buy(@NotBlank String symbol, @NotBlank String name, @NotNull InvestmentType type,
                      @Positive int quantity, @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal price) {}

    public record Sell(@Positive int quantity,
                       @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal price) {}

    public record Price(@NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal price) {}
}
