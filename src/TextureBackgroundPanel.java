import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;

// Warm premium background: base color, soft top highlight, and almost invisible dot texture.
public class TextureBackgroundPanel extends JPanel {
    public TextureBackgroundPanel() {
        setOpaque(true);
        setBackground(BankTheme.BACKGROUND);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        g2.setColor(BankTheme.BACKGROUND);
        g2.fillRect(0, 0, getWidth(), getHeight());

        float radius = Math.max(getWidth(), getHeight()) * 0.72f;
        g2.setPaint(new RadialGradientPaint(
                getWidth() / 2f, 0f, radius,
                new float[]{0f, 0.72f, 1f},
                new Color[]{
                        new Color(255, 255, 255, 42),
                        new Color(255, 255, 255, 8),
                        new Color(255, 255, 255, 0)
                }));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(0, 0, 0, 4));
        for (int y = 12; y < getHeight(); y += 18) {
            for (int x = 10; x < getWidth(); x += 18) {
                g2.fillOval(x, y, 1, 1);
            }
        }

        g2.dispose();
    }
}
