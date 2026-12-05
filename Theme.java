import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.*;

/** Colours, fonts and styled components, kept in one place. */
final class Theme {
    static final Color BACKGROUND = new Color(0x17181C);
    static final Color SURFACE = new Color(0x212329);
    static final Color FIELD = new Color(0x2B2E36);
    static final Color LINE = new Color(0x383C46);
    static final Color TEXT = new Color(0xF2F3F5);
    static final Color MUTED = new Color(0xA3A8B4);
    static final Color ACCENT = new Color(0xFF6A33);
    static final Color GOOD = new Color(0x4CCB8A);
    static final Color BAD = new Color(0xFF7B7B);

    private Theme() {}

    static Font font(int style, int size) { return new Font(Font.SANS_SERIF, style, size); }

    static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    static JPanel panel(LayoutManager layout, Color background) {
        JPanel p = new JPanel(layout);
        p.setBackground(background);
        return p;
    }

    static JTextField field() {
        JTextField f = new JTextField(8);
        f.setFont(font(Font.PLAIN, 14));
        f.setBackground(FIELD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        Border idle = new CompoundBorder(new LineBorder(LINE), new EmptyBorder(8, 10, 8, 10));
        Border focus = new CompoundBorder(new LineBorder(ACCENT), new EmptyBorder(8, 10, 8, 10));
        f.setBorder(idle);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { f.setBorder(focus); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { f.setBorder(idle); }
        });
        return f;
    }

    /** BasicButtonUI so colours also show on macOS. */
    static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setFont(font(Font.BOLD, 13));
        b.setOpaque(true);
        b.setBackground(primary ? ACCENT : FIELD);
        b.setForeground(primary ? BACKGROUND : TEXT);
        ring(b, false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { ring(b, true); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { ring(b, false); }
        });
        return b;
    }

    /** White outline when focused, otherwise matches the button's current colour. */
    static void ring(JButton b, boolean focused) {
        b.setBorder(new CompoundBorder(new LineBorder(focused ? TEXT : b.getBackground(), 2),
                new EmptyBorder(8, 18, 8, 18)));
    }

    static JScrollPane table(JTable t) {
        t.setFont(font(Font.PLAIN, 13));
        t.setRowHeight(34);
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setSelectionBackground(FIELD);
        t.setSelectionForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setGridColor(LINE);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, v, sel, false, row, col);
                setHorizontalAlignment(col >= 3 ? RIGHT : LEFT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                String s = String.valueOf(v);
                setForeground(col == 6 ? (s.startsWith("-") ? BAD : GOOD) : TEXT);
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, cell);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer((table, v, sel, focus, row, col) -> {
            JLabel l = label(String.valueOf(v), Font.BOLD, 12, MUTED);
            l.setOpaque(true);
            l.setBackground(SURFACE);
            l.setHorizontalAlignment(col >= 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(9, 10, 9, 10)));
            return l;
        });
        t.getColumnModel().getColumn(1).setPreferredWidth(200);
        JScrollPane s = new JScrollPane(t);
        s.setBorder(new LineBorder(LINE));
        s.getViewport().setBackground(SURFACE);
        return s;
    }
}
