import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

// Rounded card component: modern mobile dashboard-ийн card surface.
public class RoundedPanel extends JPanel {
    private Color fillColor;
    private int radius;
    private boolean shadowVisible;

    public RoundedPanel(Color fillColor, int radius) {
        this(fillColor, radius, false);
    }

    public RoundedPanel(Color fillColor, int radius, boolean shadowVisible) {
        this.fillColor = fillColor;
        this.radius = radius;
        this.shadowVisible = shadowVisible;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        int shadowOffset = shadowVisible ? 8 : 0;
        int width = getWidth() - shadowOffset - 1;
        int height = getHeight() - shadowOffset - 1;

        if (shadowVisible) {
            ShadowRenderer.paintSoftShadow(g2, 1, 1, width, height, radius, 7, AppTheme.SHADOW_MEDIUM_ALPHA);
        }

        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, width, height, radius, radius);
        g2.dispose();
    }
}
