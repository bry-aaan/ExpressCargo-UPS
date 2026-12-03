package ec.edu.ups.expresscargo.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Identidad visual corporativa (logística y transporte) y utilidades Swing de ExpressCargo.
 */
public final class UITheme {

    public static final Color NAVY_DARK = new Color(15, 41, 66);
    public static final Color NAVY_MEDIUM = new Color(24, 58, 92);
    public static final Color NAVY_HOVER = new Color(33, 76, 118);
    public static final Color PRIMARY_BLUE = new Color(29, 78, 137);
    public static final Color PRIMARY_BLUE_HOVER = new Color(21, 59, 104);
    public static final Color ACCENT_AMBER = new Color(217, 119, 6);
    public static final Color ACCENT_AMBER_HOVER = new Color(180, 83, 9);
    public static final Color ACCENT_GOLD = new Color(245, 158, 11);

    public static final Color SUCCESS_GREEN = new Color(5, 150, 105);
    public static final Color SUCCESS_GREEN_HOVER = new Color(4, 120, 87);
    public static final Color DANGER_RED = new Color(220, 38, 38);
    public static final Color DANGER_RED_HOVER = new Color(185, 28, 28);
    public static final Color NEUTRAL_SLATE = new Color(71, 85, 105);
    public static final Color NEUTRAL_SLATE_HOVER = new Color(51, 65, 85);

    public static final Color BG_APP = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(203, 213, 225);
    public static final Color BORDER_SOFT = new Color(226, 232, 240);
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color ROW_SELECTED = new Color(219, 234, 254);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color INFO_BG = new Color(239, 246, 255);
    public static final Color INFO_BORDER = new Color(147, 197, 253);
    public static final Color INFO_TEXT = new Color(30, 64, 175);
    public static final Color WARN_BG = new Color(255, 251, 235);
    public static final Color WARN_BORDER = new Color(252, 211, 77);
    public static final Color WARN_TEXT = new Color(146, 64, 14);

    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_BRAND = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_REGULAR = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_KPI_VALUE = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font FONT_MONO = new Font("Consolas", Font.BOLD, 13);

    private UITheme() {
    }

    public static void applyGlobalDefaults() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantiene el Look & Feel predeterminado si falla la inicialización.
        }
        UIManager.put("Panel.background", BG_APP);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_REGULAR);
        UIManager.put("OptionPane.buttonFont", FONT_BOLD);
        UIManager.put("Label.font", FONT_REGULAR);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.font", FONT_REGULAR);
        UIManager.put("PasswordField.font", FONT_REGULAR);
        UIManager.put("ComboBox.font", FONT_REGULAR);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("Table.font", FONT_REGULAR);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("CheckBox.font", FONT_REGULAR);
        UIManager.put("CheckBox.background", CARD_BG);
    }

    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(createInputBorder());
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 34));
        return field;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(createInputBorder());
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 34));
        return field;
    }

    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setFont(FONT_REGULAR);
        area.setForeground(TEXT_PRIMARY);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return area;
    }

    public static <T> JComboBox<T> createComboBox() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(FONT_REGULAR);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(200, 34));
        return combo;
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static JPanel createPageHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(NAVY_DARK);

        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(FONT_SUBTITLE);
        lblSubtitle.setForeground(TEXT_MUTED);

        header.add(lblTitle, BorderLayout.NORTH);
        header.add(lblSubtitle, BorderLayout.SOUTH);
        return header;
    }

    public static JPanel createInfoBanner(String message, boolean warning) {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(warning ? WARN_BG : INFO_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warning ? WARN_BORDER : INFO_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        JLabel lbl = new JLabel("<html>" + message + "</html>");
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(warning ? WARN_TEXT : INFO_TEXT);
        banner.add(lbl, BorderLayout.CENTER);
        return banner;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SOFT);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(NAVY_DARK);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer alternatingRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(ROW_SELECTED);
                    c.setForeground(NAVY_DARK);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, alternatingRenderer);
    }

    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String message) {
        int option = JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return option == JOptionPane.YES_OPTION;
    }
}
