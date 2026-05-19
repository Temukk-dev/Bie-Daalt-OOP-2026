import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Fixed mobile bottom navigation with active beige pill state.
public class BottomNavigation extends RoundedPanel {
    private RoundedButton homeButton;
    private RoundedButton cardsButton;
    private RoundedButton transactionsButton;
    private RoundedButton profileButton;
    private String firstKey;
    private String secondKey;
    private String thirdKey;
    private String fourthKey;
    private ActionListener listener;
    private String activeKey;

    public BottomNavigation(ActionListener listener) {
        this(listener,
                new String[]{"Нүүр", "Карт", "Гүйлгээ", "Профайл"},
                new String[]{"home", "cards", "transactions", "profile"});
    }

    public BottomNavigation(ActionListener listener, String[] labels, String[] keys) {
        super(BankTheme.SURFACE, AppTheme.RADIUS_XL - 2, true);
        this.listener = listener;
        firstKey = keys[0];
        secondKey = keys[1];
        thirdKey = keys[2];
        fourthKey = keys[3];
        this.activeKey = firstKey;

        setLayout(new GridLayout(1, 4, 6, 0));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setPreferredSize(new Dimension(360, 64));
        setMinimumSize(new Dimension(360, 64));
        setMaximumSize(new Dimension(360, 64));

        homeButton = createTab(labels[0], keys[0]);
        cardsButton = createTab(labels[1], keys[1]);
        transactionsButton = createTab(labels[2], keys[2]);
        profileButton = createTab(labels[3], keys[3]);

        add(homeButton);
        add(cardsButton);
        add(transactionsButton);
        add(profileButton);
        updateActiveState();
    }

    public void setActiveKey(String activeKey) {
        this.activeKey = activeKey;
        updateActiveState();
    }

    private RoundedButton createTab(String text, final String key) {
        RoundedButton button = new RoundedButton(text, BankTheme.SURFACE, BankTheme.SOFT_CARD,
                BankTheme.MUTED, AppTheme.RADIUS_SM);
        button.setFont(BankTheme.CAPTION_FONT);
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                activeKey = key;
                updateActiveState();

                if (listener != null) {
                    listener.actionPerformed(new ActionEvent(BottomNavigation.this, ActionEvent.ACTION_PERFORMED, key));
                }
            }
        });
        return button;
    }

    private void updateActiveState() {
        styleTab(homeButton, firstKey);
        styleTab(cardsButton, secondKey);
        styleTab(transactionsButton, thirdKey);
        styleTab(profileButton, fourthKey);
    }

    private void styleTab(RoundedButton button, String key) {
        boolean active = key.equals(activeKey);
        button.setButtonColors(active ? BankTheme.SOFT_CARD : Color.WHITE,
                active ? new Color(226, 222, 214) : BankTheme.SOFT_CARD,
                active ? BankTheme.TEXT : BankTheme.MUTED);
        button.setShadowVisible(false);
    }
}
