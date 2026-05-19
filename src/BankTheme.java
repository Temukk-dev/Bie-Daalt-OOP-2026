import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.text.DecimalFormat;

// UI helper class: бүх Swing дэлгэцийн өнгө, font, зайг нэг газраас удирдана.
public final class BankTheme {
    public static final Color BACKGROUND = new Color(244, 242, 237);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SOFT_CARD = new Color(235, 232, 224);
    public static final Color TEXT = new Color(17, 17, 17);
    public static final Color MUTED = new Color(138, 138, 138);
    public static final Color BORDER = new Color(226, 222, 214);
    public static final Color ACCENT_RED = new Color(243, 39, 53);
    public static final Color ACCENT_RED_DARK = new Color(205, 28, 40);
    public static final Color BLACK_CARD = new Color(16, 16, 16);
    public static final Color POSITIVE = new Color(19, 143, 91);
    public static final Color WARNING = new Color(232, 154, 48);

    public static final Color PRIMARY = ACCENT_RED;
    public static final Color PRIMARY_DARK = ACCENT_RED_DARK;
    public static final Color ACCENT = TEXT;
    public static final Color DANGER = new Color(211, 47, 47);

    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font BALANCE_FONT = new Font(FONT_FAMILY, Font.BOLD, 34);
    public static final Font SECTION_FONT = new Font(FONT_FAMILY, Font.BOLD, 17);
    public static final Font BODY_FONT = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font BODY_BOLD_FONT = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font CAPTION_FONT = new Font(FONT_FAMILY, Font.BOLD, 11);
    public static final Font BUTTON_FONT = new Font(FONT_FAMILY, Font.BOLD, 13);

    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,##0");
    private static final DecimalFormat MONEY_DECIMAL_FORMAT = new DecimalFormat("#,##0.00");

    private BankTheme() {
    }

    public static void install() {
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("OptionPane.buttonFont", BUTTON_FONT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BUTTON_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("PasswordField.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("TextArea.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
    }

    public static void applyFrame(JFrame frame) {
        install();
        frame.getContentPane().setBackground(BACKGROUND);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static String formatMoney(double amount) {
        return MONEY_FORMAT.format(amount) + "₮";
    }

    public static String formatMoneyWithDecimal(double amount) {
        return MONEY_DECIMAL_FORMAT.format(amount) + "₮";
    }

    public static String maskAccountId(String accountId) {
        if (accountId == null || accountId.length() == 0) {
            return "****0000";
        }

        int visibleCount = Math.min(4, accountId.length());
        return "****" + accountId.substring(accountId.length() - visibleCount);
    }

    public static void styleTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        label.setBorder(BorderFactory.createEmptyBorder(18, 16, 12, 16));
    }

    public static void stylePanel(JPanel panel) {
        panel.setBackground(BACKGROUND);
        panel.setOpaque(true);
    }

    public static void styleSurface(JPanel panel) {
        panel.setBackground(SURFACE);
        panel.setBorder(paddedBorder());
        panel.setOpaque(true);
    }

    public static void styleButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setForeground(TEXT);
        button.setBackground(SURFACE);
        button.setFocusPainted(false);
        button.setBorder(compoundBorder());
    }

    public static void stylePrimaryButton(JButton button) {
        styleButton(button);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
    }

    public static void styleAccentButton(JButton button) {
        styleButton(button);
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
    }

    public static void styleDangerButton(JButton button) {
        styleButton(button);
        button.setForeground(Color.WHITE);
        button.setBackground(DANGER);
    }

    public static void styleButtons(JButton... buttons) {
        for (int i = 0; i < buttons.length; i++) {
            styleButton(buttons[i]);
        }
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(TEXT);
        field.setBorder(compoundBorder());
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BODY_FONT);
        comboBox.setForeground(TEXT);
        comboBox.setBackground(SURFACE);
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(BODY_FONT);
        area.setForeground(TEXT);
        area.setBackground(SURFACE);
        area.setCaretColor(PRIMARY);
        area.setMargin(new Insets(12, 12, 12, 12));
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setGridColor(BORDER);
        table.setRowHeight(32);
        table.setSelectionBackground(new Color(255, 230, 230));
        table.setSelectionForeground(TEXT);

        JTableHeader header = table.getTableHeader();
        header.setFont(BUTTON_FONT);
        header.setForeground(Color.WHITE);
        header.setBackground(TEXT);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(SURFACE);
    }

    public static void styleLabels(Component... components) {
        for (int i = 0; i < components.length; i++) {
            components[i].setFont(BODY_FONT);
            components[i].setForeground(MUTED);
        }
    }

    private static Border paddedBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        );
    }

    private static Border compoundBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );
    }
}
