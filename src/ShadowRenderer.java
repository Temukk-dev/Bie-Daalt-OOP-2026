import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Shared soft shadow painter for cards, buttons, and floating navigation.
public final class ShadowRenderer {
    private ShadowRenderer() {
    }

    public static void applyQuality(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static void paintSoftShadow(Graphics2D g2, int x, int y, int width, int height,
                                       int radius, int offsetY, int alpha) {
        int layers = 5;

        for (int i = layers; i >= 1; i--) {
            int grow = i * 2;
            int layerAlpha = Math.max(1, alpha / (i + 2));
            g2.setColor(new Color(0, 0, 0, layerAlpha));
            g2.fillRoundRect(x - grow / 2, y + offsetY - grow / 2,
                    width + grow, height + grow, radius + grow, radius + grow);
        }
    }
}
