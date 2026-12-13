package osfinals;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.DefaultCellEditor;
import javax.swing.JLabel;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.Scrollable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

final class UiSupport {
    static final Color INK = new Color(23, 47, 70);
    static final Color BLUE = new Color(36, 95, 145);
    static final Color BASE = new Color(243, 246, 250);
    static final Color MUTED = new Color(88, 112, 135);
    static final Color LINE = new Color(214, 224, 232);
    static final Color ERROR = new Color(155, 30, 30);

    private UiSupport() {
    }

    static void configureTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception exception) {
            // Keep the installed Swing look and feel if the standard one is unavailable.
        }
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(Font.DIALOG, Font.PLAIN, 13));
            }
        }
        UIManager.put("Panel.background", BASE);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Button.background", Color.WHITE);
        UIManager.put("Button.foreground", INK);
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.select", new Color(220, 233, 246));
        UIManager.put("Button.focus", BLUE);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.selectionBackground", new Color(216, 233, 249));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("TableHeader.background", new Color(234, 240, 246));
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("TabbedPane.background", BASE);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.focus", BLUE);
        UIManager.put("TabbedPane.tabInsets", new Insets(5, 10, 5, 10));
        UIManager.put("ScrollBar.width", 12);
    }

    static JLabel heading(String title) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        label.setForeground(INK);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return label;
    }

    static void alignLeft(JPanel panel) {
        for (java.awt.Component component : panel.getComponents()) {
            if (component instanceof JComponent) {
                ((JComponent) component).setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                if (component instanceof JLabel) {
                    component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
                }
            }
        }
    }

    static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.setMargin(new Insets(5, 12, 5, 12));
        button.setFocusPainted(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        if ("Run".equals(label)) {
            button.setBackground(BLUE);
            button.setForeground(Color.WHITE);
            button.setFont(button.getFont().deriveFont(Font.BOLD));
        }
        button.addActionListener(event -> action.run());
        return button;
    }

    static javax.swing.border.Border sectionBorder() {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14));
    }

    static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(12f));
        label.setForeground(MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return label;
    }

    static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return label;
    }

    static JScrollPane chartScroll(TracePanel chart) {
        JScrollPane scroll = new JScrollPane(chart);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    static JTextArea displayText(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(new JLabel().getFont());
        area.setForeground(INK);
        area.setBorder(BorderFactory.createEmptyBorder(5, 3, 5, 3));
        return area;
    }

    static void watch(JTextComponent field, final Runnable changed) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { changed.run(); }
            public void removeUpdate(DocumentEvent event) { changed.run(); }
            public void changedUpdate(DocumentEvent event) { changed.run(); }
        });
    }

    static DefaultTableModel resultModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static JScrollPane tableScroll(JTable table, int height) {
        table.setRowHeight(24);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setPreferredSize(new Dimension(100, 26));
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public java.awt.Component getTableCellRendererComponent(JTable owner, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(owner, value, selected, focused, row, column);
                boolean numeric = value instanceof Number || (value != null
                        && value.toString().matches("P[0-9]+|Idle|—|[0-9]+"));
                setHorizontalAlignment(numeric ? SwingConstants.CENTER : SwingConstants.LEFT);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(246, 249, 252));
                    setForeground(INK);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        JTextField editor = new JTextField();
        editor.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultEditor(Object.class, new DefaultCellEditor(editor));
        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(800, height));
        return scroll;
    }

    static String decimal(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    static String throughput(double value) {
        // Scientific notation keeps a small positive throughput from displaying as zero.
        return value < 0.005 ? String.format(Locale.US, "%.4e", value) : decimal(value);
    }

    static String stepReason(DiskResult.StepType type) {
        if (type == DiskResult.StepType.ENDPOINT) {
            return "Endpoint travel";
        }
        if (type == DiskResult.StepType.WRAP) {
            return "Wrap (full distance)";
        }
        return "Request service";
    }

    static abstract class TracePanel extends JPanel implements Scrollable {
        TracePanel() {
            setBackground(Color.WHITE);
        }

        public Dimension getPreferredScrollableViewportSize() { return new Dimension(850, 220); }
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 40; }
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) { return 400; }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() >= getPreferredSize().height;
        }
        public boolean getScrollableTracksViewportWidth() {
            return getParent() != null && getParent().getWidth() >= getPreferredSize().width;
        }
    }
}
