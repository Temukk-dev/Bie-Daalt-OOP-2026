import java.awt.Color;

// Small extension point for cards that may need a premium hover lift later.
public class AnimatedCardPanel extends RoundedPanel {
    public AnimatedCardPanel(Color fillColor, int radius, boolean shadowVisible) {
        super(fillColor, radius, shadowVisible);
    }
}
