import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * ePortfolio: tracks stock and mutual fund investments.
 * One window: totals on top, an action form, and a table of holdings.
 *
 * @author Arshia Sandhu
 */
public class EPortfolio {
    private final PortfolioManager portfolio = new PortfolioManager();
    private final NumberFormat money = NumberFormat.getCurrencyInstance(Locale.CANADA);

    private final JLabel bookTotal = Theme.label("", Font.BOLD, 22, Theme.TEXT);
    private final JLabel unrealized = Theme.label("", Font.BOLD, 22, Theme.TEXT);
    private final JLabel realized = Theme.label("", Font.BOLD, 22, Theme.TEXT);
    private final JLabel status = Theme.label("Buy your first investment to get started.", Font.PLAIN, 13, Theme.MUTED);
    private final JLabel tableTitle = Theme.label("Holdings", Font.BOLD, 15, Theme.TEXT);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Symbol", "Name", "Type", "Quantity", "Price", "Book value", "Unrealized gain"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EPortfolio().build().setVisible(true));
    }

    JFrame build() {
        JPanel root = Theme.panel(new BorderLayout(0, 16), Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 24, 18, 24));

        JPanel totals = Theme.panel(new GridLayout(1, 3, 12, 0), Theme.BACKGROUND);
        totals.add(card("Book value", bookTotal));
        totals.add(card("Unrealized gain (after fees)", unrealized));
        totals.add(card("Realized gain", realized));

        JPanel top = Theme.panel(new BorderLayout(0, 16), Theme.BACKGROUND);
        top.add(Theme.label("ePortfolio", Font.BOLD, 26, Theme.ACCENT), BorderLayout.NORTH);
        top.add(totals, BorderLayout.CENTER);
        top.add(actions(), BorderLayout.SOUTH);

        JPanel center = Theme.panel(new BorderLayout(0, 8), Theme.BACKGROUND);
        center.add(tableTitle, BorderLayout.NORTH);
        center.add(Theme.table(table), BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);

        JFrame frame = new JFrame("ePortfolio");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        frame.setSize(980, 700);
        frame.setMinimumSize(new Dimension(860, 600));
        frame.setLocationRelativeTo(null);
        show(portfolio.getInvestments(), "Holdings");
        return frame;
    }

    private JPanel card(String title, JLabel value) {
        JPanel p = Theme.panel(new GridLayout(2, 1, 0, 4), Theme.SURFACE);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        p.add(Theme.label(title, Font.PLAIN, 12, Theme.MUTED));
        p.add(value);
        return p;
    }

    private JPanel actions() {
        String[] names = {"Buy", "Sell", "Update price", "Search"};
        CardLayout cards = new CardLayout();
        JPanel forms = Theme.panel(cards, Theme.SURFACE);
        forms.add(buyForm(), names[0]);
        forms.add(sellForm(), names[1]);
        forms.add(priceForm(), names[2]);
        forms.add(searchForm(), names[3]);

        JPanel tabs = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0), Theme.BACKGROUND);
        JButton[] buttons = new JButton[names.length];
        for (int n = 0; n < names.length; n++) {
            final int index = n;
            buttons[n] = Theme.button(names[n], n == 0);
            buttons[n].addActionListener(e -> {
                cards.show(forms, names[index]);
                for (int k = 0; k < buttons.length; k++) {
                    buttons[k].setBackground(k == index ? Theme.ACCENT : Theme.FIELD);
                    buttons[k].setForeground(k == index ? Theme.BACKGROUND : Theme.TEXT);
                    Theme.ring(buttons[k], buttons[k].isFocusOwner());
                }
                show(portfolio.getInvestments(), "Holdings");
            });
            tabs.add(buttons[n]);
            tabs.add(Box.createHorizontalStrut(6));
        }

        JPanel p = Theme.panel(new BorderLayout(0, 8), Theme.BACKGROUND);
        p.add(tabs, BorderLayout.NORTH);
        p.add(forms, BorderLayout.CENTER);
        return p;
    }

    private JPanel buyForm() {
        JComboBox<String> type = new JComboBox<>(new String[] {"Stock", "Mutual Fund"});
        JTextField symbol = Theme.field(), name = Theme.field(), qty = Theme.field(), price = Theme.field();
        return form("Buy", () -> {
            Investment i = portfolio.buy(type.getSelectedIndex() == 0, symbol.getText(), name.getText(),
                    quantity(qty), amount(price));
            clear(symbol, name, qty, price);
            show(portfolio.getInvestments(), "Holdings");
            return "Bought. You now hold " + i.getQuantity() + " of " + i.getSymbol() + ".";
        }, new String[] {"Type", "Symbol", "Name (new only)", "Quantity", "Price per unit"},
                type, symbol, name, qty, price);
    }

    private JPanel sellForm() {
        JTextField symbol = Theme.field(), qty = Theme.field(), price = Theme.field();
        fillFromSelection(symbol, null);
        return form("Sell", () -> {
            BigDecimal gain = portfolio.sell(symbol.getText(), quantity(qty), amount(price));
            clear(symbol, qty, price);
            show(portfolio.getInvestments(), "Holdings");
            return "Sold. Gain on this sale: " + money.format(gain) + ".";
        }, new String[] {"Symbol", "Quantity", "Price per unit"}, symbol, qty, price);
    }

    private JPanel priceForm() {
        JTextField symbol = Theme.field(), price = Theme.field();
        fillFromSelection(symbol, price);
        return form("Save price", () -> {
            portfolio.updatePrice(symbol.getText(), amount(price));
            clear(symbol, price);
            show(portfolio.getInvestments(), "Holdings");
            return "Price updated.";
        }, new String[] {"Symbol (or click a row)", "New price"}, symbol, price);
    }

    private JPanel searchForm() {
        JTextField symbol = Theme.field(), words = Theme.field(), min = Theme.field(), max = Theme.field();
        return form("Search", () -> {
            BigDecimal low = min.getText().isBlank() ? null : amount(min);
            BigDecimal high = max.getText().isBlank() ? null : amount(max);
            List<Investment> found = portfolio.search(symbol.getText(), words.getText(), low, high);
            show(found, "Search results");
            return found.size() + " found.";
        }, new String[] {"Symbol", "Name keywords", "Lowest price", "Highest price"}, symbol, words, min, max);
    }

    private interface Action { String run(); }

    private JPanel form(String verb, Action action, String[] labels, JComponent... inputs) {
        JPanel p = Theme.panel(new GridBagLayout(), Theme.SURFACE);
        p.setBorder(new EmptyBorder(12, 10, 14, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 6, 2, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        JButton submit = Theme.button(verb, true);
        Runnable go = () -> {
            try {
                say(action.run(), Theme.GOOD);
            } catch (IllegalArgumentException | ArithmeticException e) {
                say(e instanceof ArithmeticException ? "That quantity is too large." : e.getMessage(), Theme.BAD);
            }
        };
        submit.addActionListener(e -> go.run());
        for (int n = 0; n < inputs.length; n++) {
            c.gridx = n;
            c.gridy = 0;
            JLabel l = Theme.label(labels[n], Font.PLAIN, 12, Theme.MUTED);
            l.setLabelFor(inputs[n]);
            p.add(l, c);
            c.gridy = 1;
            p.add(inputs[n], c);
            if (inputs[n] instanceof JTextField f) f.addActionListener(e -> go.run());
        }
        c.gridx = inputs.length;
        c.weightx = 0;
        p.add(submit, c);
        return p;
    }

    private void fillFromSelection(JTextField symbol, JTextField price) {
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            Investment i = portfolio.find((String) model.getValueAt(row, 0));
            if (i == null) return;
            symbol.setText(i.getSymbol());
            if (price != null) price.setText(i.getPrice().toPlainString());
        });
    }

    private void show(List<Investment> list, String title) {
        model.setRowCount(0);
        for (Investment i : list) {
            model.addRow(new Object[] {i.getSymbol(), i.getName(), i.getType(), i.getQuantity(),
                    money.format(i.getPrice()), money.format(i.getBookValue()), money.format(i.unrealizedGain())});
        }
        tableTitle.setText(title + " (" + list.size() + ")");
        bookTotal.setText(money.format(portfolio.getInvestments().stream()
                .map(Investment::getBookValue).reduce(BigDecimal.ZERO, BigDecimal::add)));
        gain(unrealized, portfolio.getUnrealizedGain());
        gain(realized, portfolio.getRealizedGain());
    }

    private void gain(JLabel label, BigDecimal value) {
        label.setText(money.format(value));
        label.setForeground(value.signum() > 0 ? Theme.GOOD : value.signum() < 0 ? Theme.BAD : Theme.TEXT);
    }

    private void say(String text, Color color) {
        status.setText(text);
        status.setForeground(color);
    }

    private static void clear(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    private static int quantity(JTextField f) {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number.");
        }
    }

    private static BigDecimal amount(JTextField f) {
        String text = f.getText().trim();
        if (!text.matches("\\d{1,12}(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("Enter prices as numbers, such as 12.50.");
        }
        return new BigDecimal(text);
    }
}
