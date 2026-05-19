import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

// Painted transaction row to keep spacing and text overflow under control.
public class TransactionCard extends JPanel {
    private Transaction transaction;

    public TransactionCard(Transaction transaction) {
        this.transaction = transaction;
        setOpaque(false);
        setPreferredSize(new Dimension(360, 64));
        setMinimumSize(new Dimension(360, 64));
        setMaximumSize(new Dimension(360, 64));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        int width = getWidth() - 1;
        int height = getHeight() - 7;

        ShadowRenderer.paintSoftShadow(g2, 1, 1, width - 7, height, AppTheme.RADIUS_MD,
                5, AppTheme.SHADOW_SMALL_ALPHA);

        g2.setColor(BankTheme.SURFACE);
        g2.fillRoundRect(0, 0, width - 7, height, AppTheme.RADIUS_MD, AppTheme.RADIUS_MD);

        boolean income = isIncome();
        Color amountColor = income ? BankTheme.POSITIVE : BankTheme.ACCENT_RED;
        Color iconColor = income ? BankTheme.ACCENT_RED : BankTheme.BLACK_CARD;

        g2.setColor(iconColor);
        g2.fillRoundRect(12, 13, 36, 36, AppTheme.RADIUS_XS, AppTheme.RADIUS_XS);

        g2.setColor(Color.WHITE);
        g2.setFont(BankTheme.BODY_BOLD_FONT);
        g2.drawString(income ? "+" : "-", 26, 37);

        String title = ellipsize(g2, title(), BankTheme.BODY_BOLD_FONT, 172);
        g2.setFont(BankTheme.BODY_BOLD_FONT);
        g2.setColor(BankTheme.TEXT);
        g2.drawString(title, 60, 26);

        g2.setFont(BankTheme.SMALL_FONT);
        g2.setColor(BankTheme.MUTED);
        g2.drawString(String.valueOf(transaction.getDate()), 60, 45);

        String amount = (income ? "+" : "-") + BankTheme.formatMoney(Math.abs(transaction.getAmount()));
        g2.setFont(BankTheme.BODY_BOLD_FONT);
        FontMetrics amountMetrics = g2.getFontMetrics();
        g2.setColor(amountColor);
        g2.drawString(amount, width - amountMetrics.stringWidth(amount) - 20, 34);

        g2.dispose();
    }

    private boolean isIncome() {
        return transaction.getType() != null && transaction.getType().contains("ОРЛОГО");
    }

    private String title() {
        if (transaction.getDescription() != null && !transaction.getDescription().trim().equals("")) {
            return transaction.getDescription();
        }

        return transaction.getType();
    }

    private String ellipsize(Graphics2D g2, String text, java.awt.Font font, int maxWidth) {
        g2.setFont(font);

        if (g2.getFontMetrics().stringWidth(text) <= maxWidth) {
            return text;
        }

        String suffix = "...";
        int suffixWidth = g2.getFontMetrics().stringWidth(suffix);

        while (text.length() > 0 && g2.getFontMetrics().stringWidth(text) + suffixWidth > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }

        return text + suffix;
    }
}
