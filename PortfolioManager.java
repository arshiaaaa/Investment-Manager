import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The portfolio: holdings keyed by exact symbol, plus gains already realized. */
public class PortfolioManager {
    private final Map<String, Investment> holdings = new LinkedHashMap<>();
    private BigDecimal realizedGain = BigDecimal.ZERO;

    private static String key(String symbol) {
        return symbol.trim().toUpperCase(Locale.ROOT);
    }

    public Investment find(String symbol) {
        return holdings.get(key(symbol));
    }

    public Investment buy(boolean stock, String symbol, String name, int units, BigDecimal price) {
        requirePositive(units, price);
        String id = key(symbol);
        if (id.isEmpty()) throw new IllegalArgumentException("Enter a symbol.");
        Investment i = holdings.get(id);
        if (i == null) {
            if (name.isBlank()) throw new IllegalArgumentException("Enter a name for a new investment.");
            i = stock ? new Stock(id, name.trim()) : new MutualFund(id, name.trim());
            holdings.put(id, i);
        } else if (stock != (i instanceof Stock)) {
            throw new IllegalArgumentException(id + " is already held as a " + i.getType() + ".");
        }
        i.buy(units, price);
        return i;
    }

    public BigDecimal sell(String symbol, int units, BigDecimal price) {
        requirePositive(units, price);
        Investment i = require(symbol);
        BigDecimal gain = i.sell(units, price);
        if (i.getQuantity() == 0) holdings.remove(i.getSymbol());
        realizedGain = realizedGain.add(gain);
        return gain;
    }

    public void updatePrice(String symbol, BigDecimal price) {
        requirePositive(1, price);
        require(symbol).setPrice(price);
    }

    /** Every filter that is filled in must match. Keywords ignore case. */
    public List<Investment> search(String symbol, String keywords, BigDecimal min, BigDecimal max) {
        return holdings.values().stream()
                .filter(i -> symbol.isBlank() || i.getSymbol().equals(key(symbol)))
                .filter(i -> keywords.isBlank() || Arrays.stream(keywords.trim().split("\\s+"))
                        .allMatch(w -> i.getName().toLowerCase(Locale.ROOT).contains(w.toLowerCase(Locale.ROOT))))
                .filter(i -> min == null || i.getPrice().compareTo(min) >= 0)
                .filter(i -> max == null || i.getPrice().compareTo(max) <= 0)
                .toList();
    }

    public List<Investment> getInvestments() { return new ArrayList<>(holdings.values()); }
    public BigDecimal getRealizedGain() { return realizedGain; }

    public BigDecimal getUnrealizedGain() {
        return holdings.values().stream().map(Investment::unrealizedGain).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Investment require(String symbol) {
        Investment i = find(symbol);
        if (i == null) throw new IllegalArgumentException("No investment with that symbol.");
        return i;
    }

    private static void requirePositive(int units, BigDecimal price) {
        if (units <= 0) throw new IllegalArgumentException("Quantity must be more than zero.");
        if (price.signum() <= 0) throw new IllegalArgumentException("Price must be more than zero.");
    }
}
