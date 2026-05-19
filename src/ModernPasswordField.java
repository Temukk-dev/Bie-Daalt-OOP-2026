import javax.swing.JPasswordField;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Rounded mobile-style password input with placeholder and focus glow.
public class ModernPasswordField extends JPasswordField {
    private String placeholder;
    private boolean errorState;

    public ModernPasswordField(String placeholder) {
        this.placeholder = placeholder;
        setFont(BankTheme.BODY_FONT);
        setForeground(BankTheme.TEXT);
        setCaretColor(BankTheme.TEXT);
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 14));
        setMargin(new Insets(0, 0, 0, 0));

        addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                repaint();
            }

            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    public void setErrorState(boolean errorState) {
        this.errorState = errorState;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ShadowRenderer.applyQuality(g2);

        int radius = AppTheme.RADIUS_XS;
        if (hasFocus()) {
            g2.setColor(new Color(BankTheme.ACCENT_RED.getRed(), BankTheme.ACCENT_RED.getGreen(),
                    BankTheme.ACCENT_RED.getBlue(), 24));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius + 4, radius + 4);
        }

        g2.setColor(BankTheme.SURFACE);
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, radius, radius);
        g2.setColor(errorState ? BankTheme.ACCENT_RED : (hasFocus() ? BankTheme.ACCENT_RED : BankTheme.BORDER));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radius, radius);
        g2.dispose();

        super.paintComponent(g);

        if (getPassword().length == 0 && placeholder != null && placeholder.length() > 0) {
            Graphics2D placeholderGraphics = (Graphics2D) g.create();
            ShadowRenderer.applyQuality(placeholderGraphics);
            placeholderGraphics.setFont(getFont());
            placeholderGraphics.setColor(new Color(160, 160, 160));
            placeholderGraphics.drawString(placeholder, 14, getHeight() / 2 + 5);
            placeholderGraphics.dispose();
        }
    }
}
