import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;

// Real-looking compact activity chart with rounded bars and month labels.
public class MiniChartPanel extends JPanel {
    private ArrayList<Transaction> transactions;

    public MiniChartPanel() {
        transactions = new ArrayList<Transaction>();
        setOpaque(false);
        setPreferredSize(new Dimension(360, 146));
        setMinimumSize(new Dimension(360, 146));
        setMaximumSize(new Dimension(360, 146));
    }

    public void setTransactions(ArrayList<Transaction> transactions) {
        this.transactions = transactions;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        int width = getWidth() - 1;
        int height = getHeight() - 8;

        ShadowRenderer.paintSoftShadow(g2, 1, 1, width - 8, height, AppTheme.RADIUS_MD,
                6, AppTheme.SHADOW_MEDIUM_ALPHA);

        g2.setColor(BankTheme.SURFACE);
        g2.fillRoundRect(0, 0, width - 8, height, AppTheme.RADIUS_MD, AppTheme.RADIUS_MD);

        g2.setColor(BankTheme.TEXT);
        g2.setFont(BankTheme.SECTION_FONT);
        g2.drawString("Идэвх", 16, 28);

        g2.setColor(BankTheme.MUTED);
        g2.setFont(BankTheme.SMALL_FONT);
        String subtitle = "Сүүлийн 6 гүйлгээ";
        FontMetrics subMetrics = g2.getFontMetrics();
        g2.drawString(subtitle, width - subMetrics.stringWidth(subtitle) - 24, 27);

        double[] values = buildValues();
        double max = 1;

        for (int i = 0; i < values.length; i++) {
            if (values[i] > max) {
                max = values[i];
            }
        }

        String[] labels = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
        int chartLeft = 24;
        int chartTop = 45;
        int chartHeight = 70;
        int gap = 18;
        int barWidth = 24;

        for (int i = 0; i < 6; i++) {
            double value = values[i];
            int barHeight = (int) Math.max(18, (value / max) * chartHeight);
            int x = chartLeft + i * (barWidth + gap);
            int y = chartTop + chartHeight - barHeight;

            int backgroundHeight = Math.max(22, chartHeight - (i % 3) * 12);
            g2.setColor(new Color(225, 222, 214));
            g2.fillRoundRect(x, chartTop + chartHeight - backgroundHeight, barWidth, backgroundHeight, 14, 14);

            g2.setColor(isPositive(i) ? BankTheme.ACCENT_RED : BankTheme.TEXT);
            g2.fillRoundRect(x, y, barWidth, barHeight, 14, 14);

            g2.setColor(BankTheme.MUTED);
            g2.setFont(BankTheme.CAPTION_FONT);
            g2.drawString(labels[i], x + 1, chartTop + chartHeight + 18);
        }

        g2.dispose();
    }

    private double[] buildValues() {
        double[] values = new double[]{90000, 50000, 130000, 75000, 110000, 65000};

        if (transactions == null || transactions.size() == 0) {
            return values;
        }

        int count = Math.min(6, transactions.size());
        int start = transactions.size() - count;

        for (int i = 0; i < count; i++) {
            values[i] = Math.abs(transactions.get(start + i).getAmount());
        }

        return values;
    }

    private boolean isPositive(int index) {
        if (transactions == null || transactions.size() == 0) {
            return index % 2 == 0;
        }

        int count = Math.min(6, transactions.size());

        if (index >= count) {
            return false;
        }

        int start = transactions.size() - count;
        String type = transactions.get(start + index).getType();
        return type != null && type.contains("ОРЛОГО");
    }
}
