import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;

// Stable card switch panel with a short fade overlay to soften screen changes.
public class ScreenTransitionPanel extends JPanel {
    private CardLayout cardLayout;
    private float fadeAlpha;
    private javax.swing.Timer timer;

    public ScreenTransitionPanel() {
        cardLayout = new CardLayout();
        setLayout(cardLayout);
        setOpaque(false);
    }

    public void showScreen(String key) {
        cardLayout.show(this, key);
        fadeAlpha = 0.16f;

        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        timer = new javax.swing.Timer(18, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                fadeAlpha = fadeAlpha - 0.025f;

                if (fadeAlpha <= 0f) {
                    fadeAlpha = 0f;
                    timer.stop();
                }

                repaint();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (fadeAlpha > 0f) {
            Graphics2D g2 = (Graphics2D) g.create();
            ShadowRenderer.applyQuality(g2);
            g2.setColor(new java.awt.Color(244, 242, 237, Math.min(50, (int) (fadeAlpha * 255))));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
