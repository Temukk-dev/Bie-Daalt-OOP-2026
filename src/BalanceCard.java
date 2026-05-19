import javax.swing.JPanel;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

// Premium black balance card. Text is painted directly to avoid JLabel ellipsis overflow.
public class BalanceCard extends JPanel {
    private Account account;

    public BalanceCard(Account account) {
        this.account = account;
        setOpaque(false);
        setPreferredSize(new Dimension(360, 176));
        setMinimumSize(new Dimension(360, 176));
        setMaximumSize(new Dimension(360, 176));
    }

    public void setAccount(Account account) {
        this.account = account;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        int width = getWidth() - 1;
        int height = getHeight() - 9;

        ShadowRenderer.paintSoftShadow(g2, 2, 2, width - 8, height - 2,
                AppTheme.RADIUS_LG, 8, AppTheme.SHADOW_LARGE_ALPHA);

        g2.setColor(BankTheme.BLACK_CARD);
        g2.fillRoundRect(0, 0, width - 8, height, AppTheme.RADIUS_LG, AppTheme.RADIUS_LG);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.13f));
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(1, 1, width - 10, 46, AppTheme.RADIUS_LG, AppTheme.RADIUS_LG);
        g2.setComposite(AlphaComposite.SrcOver);

        paintDecoration(g2, width - 8, height);

        String balance = account == null ? "0₮" : BankTheme.formatMoney(account.getBalance());
        String masked = account == null ? "****0000" : BankTheme.maskAccountId(account.getAccountId());
        String type = account == null ? "Данс" : account.getAccountType();

        g2.setColor(new Color(205, 205, 205));
        g2.setFont(BankTheme.SMALL_FONT);
        g2.drawString("Нийт үлдэгдэл", 22, 32);
        g2.drawString(masked, 22, height - 24);

        g2.setColor(Color.WHITE);
        g2.setFont(fitFont(g2, balance, BankTheme.BALANCE_FONT, width - 44));
        FontMetrics balanceMetrics = g2.getFontMetrics();
        g2.drawString(balance, 22, 86);

        g2.setFont(BankTheme.SMALL_FONT);
        g2.setColor(new Color(210, 210, 210));
        g2.drawString(type + " данс", 22, 108);

        String label = "Мобайл банкны карт";
        FontMetrics labelMetrics = g2.getFontMetrics();
        g2.drawString(label, width - labelMetrics.stringWidth(label) - 30, height - 24);

        g2.dispose();
    }

    private Font fitFont(Graphics2D g2, String text, Font baseFont, int maxWidth) {
        int size = baseFont.getSize();

        while (size > 24) {
            Font font = new Font(BankTheme.FONT_FAMILY, Font.BOLD, size);
            FontMetrics metrics = g2.getFontMetrics(font);

            if (metrics.stringWidth(text) <= maxWidth) {
                return font;
            }

            size = size - 1;
        }

        return new Font(BankTheme.FONT_FAMILY, Font.BOLD, size);
    }

    private void paintDecoration(Graphics2D g2, int width, int height) {
        g2.setColor(BankTheme.ACCENT_RED);
        int x = width - 138;
        int y = 24;
        g2.fillRoundRect(x, y, 28, 74, 22, 22);
        g2.fillRoundRect(x + 38, y + 18, 28, 56, 22, 22);
        g2.fillRoundRect(x + 76, y - 4, 28, 84, 22, 22);
        g2.fillOval(x + 112, y + 28, 34, 34);
    }
}
