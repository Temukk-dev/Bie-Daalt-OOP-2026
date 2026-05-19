import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Нэгдсэн rounded button: normal, hover, pressed, disabled төлөвтэй.
public class RoundedButton extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private Color pressedColor;
    private Color disabledColor;
    private Color textColor;
    private int radius;
    private boolean pressed;
    private boolean shadowVisible;
    private float hoverProgress;
    private Timer hoverTimer;

    public RoundedButton(String text, Color normalColor, Color hoverColor, Color textColor, int radius) {
        super(text);
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.pressedColor = darken(hoverColor, 0.90f);
        this.disabledColor = new Color(220, 217, 210);
        this.textColor = textColor;
        this.radius = radius;
        this.shadowVisible = false;

        setFont(BankTheme.BUTTON_FONT);
        setForeground(textColor);
        setBorderPainted(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(0, 0, 0, 0));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    animateHover(true);
                }
            }

            public void mouseExited(MouseEvent e) {
                pressed = false;
                animateHover(false);
            }

            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }

            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setButtonColors(Color normalColor, Color hoverColor, Color textColor) {
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.pressedColor = darken(hoverColor, 0.90f);
        this.textColor = textColor;
        setForeground(textColor);
        repaint();
    }

    public void setShadowVisible(boolean shadowVisible) {
        this.shadowVisible = shadowVisible;
        repaint();
    }

    public void setFixedSize(int width, int height) {
        Dimension size = new Dimension(width, height);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        int pressOffset = pressed && isEnabled() ? 1 : 0;

        if (shadowVisible && isEnabled() && !pressed) {
            ShadowRenderer.paintSoftShadow(g2, 2, 1, getWidth() - 8, getHeight() - 8,
                    radius, hoverProgress > 0.2f ? 5 : 4, AppTheme.SHADOW_SMALL_ALPHA + 4);
        }

        g2.setColor(backgroundColor());
        g2.fillRoundRect(0, pressOffset, getWidth() - 1, getHeight() - 2, radius, radius);

        g2.setFont(getFont());
        g2.setColor(isEnabled() ? textColor : BankTheme.MUTED);
        FontMetrics metrics = g2.getFontMetrics();
        int x = (getWidth() - metrics.stringWidth(getText())) / 2;
        int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent() + pressOffset;
        g2.drawString(getText(), Math.max(4, x), y);
        g2.dispose();
    }

    private Color backgroundColor() {
        if (!isEnabled()) {
            return disabledColor;
        }

        if (pressed) {
            return pressedColor;
        }

        return blend(normalColor, hoverColor, hoverProgress);
    }

    private void animateHover(final boolean entering) {
        if (hoverTimer != null && hoverTimer.isRunning()) {
            hoverTimer.stop();
        }

        hoverTimer = new Timer(16, null);
        hoverTimer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                hoverProgress = hoverProgress + (entering ? 0.14f : -0.14f);

                if (hoverProgress >= 1f) {
                    hoverProgress = 1f;
                    hoverTimer.stop();
                } else if (hoverProgress <= 0f) {
                    hoverProgress = 0f;
                    hoverTimer.stop();
                }

                repaint();
            }
        });
        hoverTimer.start();
    }

    private Color blend(Color from, Color to, float amount) {
        float clamped = Math.max(0f, Math.min(1f, amount));
        int r = (int) (from.getRed() + (to.getRed() - from.getRed()) * clamped);
        int g = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * clamped);
        int b = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * clamped);
        return new Color(r, g, b);
    }

    private Color darken(Color color, float factor) {
        return new Color(
                Math.max(0, (int) (color.getRed() * factor)),
                Math.max(0, (int) (color.getGreen() * factor)),
                Math.max(0, (int) (color.getBlue() * factor))
        );
    }
}
