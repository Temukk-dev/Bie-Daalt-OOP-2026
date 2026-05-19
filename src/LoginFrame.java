import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Modern mobile login screen for admin and user authentication.
public class LoginFrame extends JFrame {
    private BankService bankService;
    private ModernTextField idField;
    private ModernPasswordField passwordField;
    private JLabel messageLabel;

    public LoginFrame() {
        this(new BankService());
    }

    public LoginFrame(BankService bankService) {
        this.bankService = bankService;

        setTitle("Мобайл банк - Нэвтрэх");
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        OperationResult loadResult = this.bankService.loadData();
        initializeUi();

        if (!loadResult.isSuccess()) {
            showInlineError(loadResult.getMessage());
        }

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initializeUi() {
        BankTheme.applyFrame(this);

        JPanel root = new TextureBackgroundPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BankTheme.BACKGROUND);
        root.setPreferredSize(new Dimension(400, 860));
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 20, 24, 20));
        setContentPane(root);

        root.add(createHero());
        root.add(Box.createVerticalStrut(26));

        JLabel title = BankTheme.label("Мобайл банк", new java.awt.Font(BankTheme.FONT_FAMILY, java.awt.Font.BOLD, 30),
                BankTheme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(4));

        JLabel subtitle = BankTheme.label("Оюутны банкны систем", BankTheme.BODY_FONT, BankTheme.MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        root.add(subtitle);
        root.add(Box.createVerticalStrut(24));

        RoundedPanel card = new RoundedPanel(BankTheme.SURFACE, AppTheme.RADIUS_LG, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setPreferredSize(new Dimension(360, 280));
        card.setMinimumSize(new Dimension(360, 280));
        card.setMaximumSize(new Dimension(360, 280));

        JLabel cardTitle = BankTheme.label("Нэвтрэх", BankTheme.SECTION_FONT, BankTheme.TEXT);
        cardTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(cardTitle);
        card.add(Box.createVerticalStrut(6));

        JLabel hint = BankTheme.label("Админ нэр эсвэл дансны ID", BankTheme.SMALL_FONT, BankTheme.MUTED);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        card.add(hint);
        card.add(Box.createVerticalStrut(12));

        idField = new ModernTextField("admin17 эсвэл ACC1002");
        idField.setMaximumSize(new Dimension(324, 48));
        idField.setPreferredSize(new Dimension(324, 48));
        card.add(idField);
        card.add(Box.createVerticalStrut(12));

        passwordField = new ModernPasswordField("Нууц үг");
        passwordField.setMaximumSize(new Dimension(324, 48));
        passwordField.setPreferredSize(new Dimension(324, 48));
        passwordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleLogin();
            }
        });
        card.add(passwordField);
        card.add(Box.createVerticalStrut(12));

        messageLabel = BankTheme.label("Админ: admin17 / OOP1  •  Хэрэглэгч: ACC1002 / nomin123",
                BankTheme.SMALL_FONT, BankTheme.MUTED);
        messageLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(16));

        RoundedButton loginButton = new RoundedButton("Нэвтрэх", BankTheme.ACCENT_RED,
                BankTheme.ACCENT_RED_DARK, Color.WHITE, AppTheme.RADIUS_SM);
        loginButton.setFixedSize(324, 52);
        loginButton.setShadowVisible(true);
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        loginButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleLogin();
            }
        });
        card.add(loginButton);

        root.add(card);
        root.add(Box.createVerticalGlue());

        JLabel footer = BankTheme.label("Объект хандлагат банкны хамгаалалттай туршилтын систем", BankTheme.SMALL_FONT, BankTheme.MUTED);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        root.add(footer);
    }

    private JPanel createHero() {
        JPanel hero = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BankTheme.BLACK_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
                g2.setColor(BankTheme.ACCENT_RED);
                g2.fillRoundRect(210, 24, 34, 82, 24, 24);
                g2.fillRoundRect(254, 44, 34, 62, 24, 24);
                g2.fillRoundRect(298, 18, 34, 88, 24, 24);
                g2.setColor(Color.WHITE);
                g2.setFont(new java.awt.Font(BankTheme.FONT_FAMILY, java.awt.Font.BOLD, 22));
                g2.drawString("Мобайл", 20, 46);
                g2.drawString("Банк", 20, 75);
                g2.setColor(new Color(205, 205, 205));
                g2.setFont(BankTheme.SMALL_FONT);
                g2.drawString("Данс руугаа аюулгүй нэвтрэх", 20, 104);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setAlignmentX(LEFT_ALIGNMENT);
        hero.setPreferredSize(new Dimension(360, 130));
        hero.setMinimumSize(new Dimension(360, 130));
        hero.setMaximumSize(new Dimension(360, 130));
        return hero;
    }

    private void handleLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        idField.setErrorState(false);
        passwordField.setErrorState(false);

        if (id.equals("") || password.trim().equals("")) {
            idField.setErrorState(id.equals(""));
            passwordField.setErrorState(password.trim().equals(""));
            showInlineError("Нэвтрэх нэр болон нууц үгээ оруулна уу.");
            return;
        }

        OperationResult adminResult = bankService.adminLogin(id, password);

        if (adminResult.isSuccess()) {
            new AdminFrame(bankService, this);
            setVisible(false);
            passwordField.setText("");
            return;
        }

        OperationResult userResult = bankService.userLogin(id, password);

        if (userResult.isSuccess()) {
            new UserFrame(bankService, userResult.getAccount(), this);
            setVisible(false);
            passwordField.setText("");
            return;
        }

        passwordField.setText("");
        idField.setErrorState(true);
        passwordField.setErrorState(true);
        showInlineError("Нэвтрэх мэдээлэл буруу байна.");
        JOptionPane.showMessageDialog(this, userResult.getMessage(), "Алдаа", JOptionPane.ERROR_MESSAGE);
    }

    private void showInlineError(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
            messageLabel.setForeground(BankTheme.ACCENT_RED);
        }
    }
}
