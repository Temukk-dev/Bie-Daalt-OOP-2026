import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;

// Энэ class нь хэрэглэгчийн mobile banking app-like Swing UI-г хариуцна.
public class UserFrame extends JFrame {
    private static final String VIEW_HOME = "home";
    private static final String VIEW_CARDS = "cards";
    private static final String VIEW_TRANSACTIONS = "transactions";
    private static final String VIEW_PROFILE = "profile";

    private BankService bankService;
    private Account currentAccount;
    private LoginFrame loginFrame;
    private ScreenTransitionPanel contentPanel;
    private BottomNavigation bottomNavigation;
    private String currentView;

    public UserFrame(BankService bankService, Account currentAccount, LoginFrame loginFrame) {
        this.bankService = bankService;
        this.currentAccount = currentAccount;
        this.loginFrame = loginFrame;
        this.currentView = VIEW_HOME;

        setTitle("Оюутны банк");
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeUi();
        refreshInfo();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initializeUi() {
        BankTheme.applyFrame(this);

        JPanel root = new TextureBackgroundPanel();
        root.setLayout(new BorderLayout());
        root.setBackground(BankTheme.BACKGROUND);
        root.setPreferredSize(new Dimension(400, 860));
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setContentPane(root);

        contentPanel = new ScreenTransitionPanel();

        bottomNavigation = new BottomNavigation(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                switchView(e.getActionCommand());
            }
        });

        JPanel bottomArea = new JPanel(new BorderLayout());
        bottomArea.setOpaque(false);
        bottomArea.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 20, 16, 20));
        bottomArea.add(bottomNavigation, BorderLayout.CENTER);

        root.add(contentPanel, BorderLayout.CENTER);
        root.add(bottomArea, BorderLayout.SOUTH);
    }

    private void rebuildViews() {
        contentPanel.removeAll();
        contentPanel.add(wrapScrollable(createHomeView()), VIEW_HOME);
        contentPanel.add(wrapScrollable(createCardsView()), VIEW_CARDS);
        contentPanel.add(wrapScrollable(createTransactionsView()), VIEW_TRANSACTIONS);
        contentPanel.add(wrapScrollable(createProfileView()), VIEW_PROFILE);
        contentPanel.showScreen(currentView);
        contentPanel.revalidate();
        contentPanel.repaint();
        bottomNavigation.setActiveKey(currentView);
    }

    private JScrollPane wrapScrollable(JComponent component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        return scrollPane;
    }

    private JPanel createHomeView() {
        JPanel view = baseViewPanel();

        view.add(createHeader());
        view.add(Box.createVerticalStrut(18));

        BalanceCard balanceCard = new BalanceCard(currentAccount);
        balanceCard.setAlignmentX(LEFT_ALIGNMENT);
        view.add(balanceCard);
        view.add(Box.createVerticalStrut(18));

        view.add(createQuickActions());
        view.add(Box.createVerticalStrut(18));

        MiniChartPanel chartPanel = new MiniChartPanel();
        chartPanel.setTransactions(currentAccount.getTransactions());
        chartPanel.setAlignmentX(LEFT_ALIGNMENT);
        view.add(chartPanel);
        view.add(Box.createVerticalStrut(18));

        view.add(sectionHeader("Сүүлийн гүйлгээ", "Бүгд", new Runnable() {
            public void run() {
                switchView(VIEW_TRANSACTIONS);
            }
        }));
        view.add(Box.createVerticalStrut(10));
        view.add(createTransactionList(3));
        view.add(Box.createVerticalStrut(12));

        return view;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(360, 62));

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(BankTheme.label("Оюутны банкны систем", BankTheme.SMALL_FONT, BankTheme.MUTED));
        text.add(Box.createVerticalStrut(2));
        text.add(BankTheme.label("Сайн байна уу, " + currentAccount.getName(), BankTheme.TITLE_FONT, BankTheme.TEXT));

        RoundedButton menu = new RoundedButton("⋯", BankTheme.SURFACE, BankTheme.SOFT_CARD,
                BankTheme.TEXT, AppTheme.RADIUS_XS);
        menu.setFont(new java.awt.Font(BankTheme.FONT_FAMILY, java.awt.Font.BOLD, 18));
        menu.setFixedSize(44, 44);
        menu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                switchView(VIEW_PROFILE);
            }
        });

        header.add(text, BorderLayout.CENTER);
        header.add(menu, BorderLayout.EAST);
        return header;
    }

    private JPanel createQuickActions() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(360, 86));

        panel.add(sectionLabel("Шуурхай үйлдэл"));
        panel.add(Box.createVerticalStrut(10));

        JPanel row = new JPanel(new GridLayout(1, 4, 8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(360, 56));
        row.add(actionButton("Шилжүүлэх", BankTheme.ACCENT_RED, BankTheme.ACCENT_RED_DARK, Color.WHITE, new Runnable() {
            public void run() {
                showTransferDialog();
            }
        }));
        row.add(actionButton("Орлого", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showDepositDialog();
            }
        }));
        row.add(actionButton("Зарлага", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showWithdrawDialog();
            }
        }));
        row.add(actionButton("Түүх", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                switchView(VIEW_TRANSACTIONS);
            }
        }));

        panel.add(row);
        return panel;
    }

    private RoundedButton actionButton(String text, Color background, Color hover, Color color, final Runnable action) {
        RoundedButton button = new RoundedButton(text, background, hover, color, AppTheme.RADIUS_SM);
        button.setFont(BankTheme.CAPTION_FONT);
        button.setShadowVisible(!background.equals(BankTheme.SURFACE));
        button.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
        return button;
    }

    private JPanel createCardsView() {
        JPanel view = baseViewPanel();
        view.add(pageTitle("Карт"));
        view.add(Box.createVerticalStrut(18));

        BalanceCard card = new BalanceCard(currentAccount);
        card.setAlignmentX(LEFT_ALIGNMENT);
        view.add(card);
        view.add(Box.createVerticalStrut(18));

        RoundedPanel details = cardPanel(170);
        details.setLayout(new GridLayout(4, 1, 0, 8));
        details.add(infoLine("Данс эзэмшигч", currentAccount.getName()));
        details.add(infoLine("Дансны дугаар", currentAccount.getAccountId()));
        details.add(infoLine("Нууцалсан дугаар", BankTheme.maskAccountId(currentAccount.getAccountId())));
        details.add(infoLine("Утас", currentAccount.getPhone()));
        view.add(details);
        view.add(Box.createVerticalStrut(12));

        RoundedPanel summary = cardPanel(96);
        summary.setLayout(new GridLayout(2, 1, 0, 8));
        summary.add(infoLine("Дансны төрөл", currentAccount.getAccountType()));
        summary.add(infoLine("Боломжит үлдэгдэл", BankTheme.formatMoney(currentAccount.getBalance())));
        view.add(summary);
        return view;
    }

    private JPanel createTransactionsView() {
        JPanel view = baseViewPanel();
        view.add(pageTitle("Гүйлгээ"));
        view.add(Box.createVerticalStrut(14));
        view.add(createTransactionList(currentAccount.getTransactions().size()));
        view.add(Box.createVerticalStrut(14));

        RoundedButton fullHistory = new RoundedButton("TXT түүх харах",
                BankTheme.BLACK_CARD, new Color(42, 42, 42), Color.WHITE, AppTheme.RADIUS_SM);
        fullHistory.setAlignmentX(LEFT_ALIGNMENT);
        fullHistory.setFixedSize(360, 52);
        fullHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showHistoryDialog();
            }
        });
        view.add(fullHistory);
        return view;
    }

    private JPanel createProfileView() {
        JPanel view = baseViewPanel();
        view.add(pageTitle("Профайл"));
        view.add(Box.createVerticalStrut(18));

        RoundedPanel profileCard = cardPanel(220);
        profileCard.setLayout(new GridLayout(5, 1, 0, 8));
        profileCard.add(infoLine("Нэр", currentAccount.getName()));
        profileCard.add(infoLine("Данс", currentAccount.getAccountId()));
        profileCard.add(infoLine("Төрөл", currentAccount.getAccountType()));
        profileCard.add(infoLine("Үлдэгдэл", BankTheme.formatMoney(currentAccount.getBalance())));
        profileCard.add(infoLine("Гүйлгээний тоо", String.valueOf(currentAccount.getTransactions().size())));
        view.add(profileCard);
        view.add(Box.createVerticalStrut(18));

        view.add(profileButton("Нууц үг солих", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showChangePasswordDialog();
            }
        }));
        view.add(Box.createVerticalStrut(10));
        view.add(profileButton("Данс устгах", BankTheme.ACCENT_RED, BankTheme.ACCENT_RED_DARK, Color.WHITE, new Runnable() {
            public void run() {
                showDeleteAccountDialog();
            }
        }));
        view.add(Box.createVerticalStrut(10));
        view.add(profileButton("Гарах", BankTheme.BLACK_CARD, new Color(42, 42, 42), Color.WHITE, new Runnable() {
            public void run() {
                logout();
            }
        }));
        return view;
    }

    private RoundedButton profileButton(String text, Color background, Color hover, Color color, final Runnable action) {
        RoundedButton button = new RoundedButton(text, background, hover, color, AppTheme.RADIUS_SM);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setFixedSize(360, 52);
        button.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
        return button;
    }

    private JPanel createTransactionList(int maxRows) {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(LEFT_ALIGNMENT);

        ArrayList<Transaction> transactions = currentAccount.getTransactions();

        if (transactions.size() == 0) {
            RoundedPanel empty = cardPanel(64);
            empty.setLayout(new BorderLayout());
            empty.add(BankTheme.label("Одоогоор гүйлгээ байхгүй байна", BankTheme.BODY_FONT, BankTheme.MUTED),
                    BorderLayout.CENTER);
            list.add(empty);
            return list;
        }

        int count = Math.min(maxRows, transactions.size());

        for (int i = 0; i < count; i++) {
            Transaction transaction = transactions.get(transactions.size() - 1 - i);
            TransactionCard card = new TransactionCard(transaction);
            card.setAlignmentX(LEFT_ALIGNMENT);
            list.add(card);

            if (i < count - 1) {
                list.add(Box.createVerticalStrut(8));
            }
        }

        return list;
    }

    private JPanel sectionHeader(String title, String actionText, final Runnable action) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(360, 26));
        header.add(sectionLabel(title), BorderLayout.WEST);

        RoundedButton actionButton = new RoundedButton(actionText, BankTheme.BACKGROUND,
                BankTheme.SOFT_CARD, BankTheme.MUTED, AppTheme.RADIUS_XS);
        actionButton.setFont(BankTheme.CAPTION_FONT);
        actionButton.setFixedSize(76, 26);
        actionButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
        header.add(actionButton, BorderLayout.EAST);
        return header;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = BankTheme.label(text, BankTheme.SECTION_FONT, BankTheme.TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JLabel pageTitle(String text) {
        JLabel label = BankTheme.label(text, BankTheme.TITLE_FONT, BankTheme.TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private RoundedPanel cardPanel(int height) {
        RoundedPanel panel = new RoundedPanel(BankTheme.SURFACE, AppTheme.RADIUS_MD, true);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        Dimension size = new Dimension(360, height);
        panel.setPreferredSize(size);
        panel.setMinimumSize(size);
        panel.setMaximumSize(size);
        return panel;
    }

    private JPanel infoLine(String title, String value) {
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        line.add(BankTheme.label(title, BankTheme.SMALL_FONT, BankTheme.MUTED), BorderLayout.WEST);

        JLabel valueLabel = BankTheme.label(value, BankTheme.BODY_BOLD_FONT, BankTheme.TEXT);
        valueLabel.setHorizontalAlignment(JLabel.RIGHT);
        line.add(valueLabel, BorderLayout.EAST);
        return line;
    }

    private JPanel baseViewPanel() {
        JPanel view = new JPanel();
        view.setLayout(new BoxLayout(view, BoxLayout.Y_AXIS));
        view.setOpaque(false);
        view.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 12, 20));
        return view;
    }

    private void switchView(String key) {
        currentView = key;
        refreshInfo();
    }

    private void refreshInfo() {
        if (currentAccount != null) {
            currentAccount = bankService.refreshAccount(currentAccount.getAccountId());
        }

        if (currentAccount == null) {
            JOptionPane.showMessageDialog(this, "Таны данс системээс устсан байна.");
            logout();
            return;
        }

        rebuildViews();
    }

    private void showDepositDialog() {
        String[] input = showAmountInput("Орлого", "Орлогын дүн оруулна уу");

        if (input == null) {
            return;
        }

        try {
            double amount = Double.parseDouble(input[0].trim());
            OperationResult result = bankService.depositToOwnAccount(currentAccount, amount, input[1]);
            showResult(result);
        } catch (Exception e) {
            showError("Дүн буруу байна.");
        }
    }

    private void showWithdrawDialog() {
        String[] input = showAmountInput("Зарлага", "Зарлагын дүн оруулна уу");

        if (input == null) {
            return;
        }

        try {
            double amount = Double.parseDouble(input[0].trim());
            OperationResult result = bankService.withdrawFromOwnAccount(currentAccount, amount, input[1]);
            showResult(result);
        } catch (Exception e) {
            showError("Дүн буруу байна.");
        }
    }

    private void showTransferDialog() {
        JPanel panel = dialogPanel();
        ModernTextField targetField = new ModernTextField("ACC1001");
        ModernTextField amountField = new ModernTextField("10000");
        ModernTextField descriptionField = new ModernTextField("Гүйлгээний утга");
        targetField.setPreferredSize(new Dimension(320, 48));
        amountField.setPreferredSize(new Dimension(320, 48));
        descriptionField.setPreferredSize(new Dimension(320, 48));

        panel.add(BankTheme.label("Илгээх данс", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(BankTheme.label(currentAccount.getAccountId() + " • " + currentAccount.getName(),
                BankTheme.BODY_BOLD_FONT, BankTheme.TEXT));
        panel.add(BankTheme.label("Хүлээн авах ID", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(targetField);
        panel.add(BankTheme.label("Шилжүүлэх дүн", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(amountField);
        panel.add(BankTheme.label("Гүйлгээний утга", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(descriptionField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Шилжүүлэг",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                OperationResult result = bankService.transferFromOwnAccount(
                        currentAccount, targetField.getText().trim(), amount, descriptionField.getText());
                showResult(result);
            } catch (Exception e) {
                showError("Дүн буруу байна.");
            }
        }
    }

    private String[] showAmountInput(String title, String labelText) {
        JPanel panel = dialogPanel();
        ModernTextField amountField = new ModernTextField("10000");
        ModernTextField descriptionField = new ModernTextField("Гүйлгээний утга");
        amountField.setPreferredSize(new Dimension(320, 48));
        descriptionField.setPreferredSize(new Dimension(320, 48));
        panel.add(BankTheme.label(labelText, BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(amountField);
        panel.add(BankTheme.label("Гүйлгээний утга", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(descriptionField);

        int option = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        return new String[]{amountField.getText(), descriptionField.getText()};
    }

    private void showHistoryDialog() {
        new HistoryTextFrame("TXT гүйлгээний түүх",
                "Таны дансны transaction_history.txt файлаас уншив",
                bankService.getOwnTextHistory(currentAccount),
                bankService.getTextHistoryFilePath());
    }

    private void showChangePasswordDialog() {
        JPanel panel = dialogPanel();
        ModernPasswordField oldPasswordField = new ModernPasswordField("Хуучин нууц үг");
        ModernPasswordField newPasswordField = new ModernPasswordField("Шинэ нууц үг");
        oldPasswordField.setPreferredSize(new Dimension(320, 48));
        newPasswordField.setPreferredSize(new Dimension(320, 48));

        panel.add(BankTheme.label("Хуучин нууц үг", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(oldPasswordField);
        panel.add(BankTheme.label("Шинэ нууц үг", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(newPasswordField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Нууц үг солих",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            OperationResult result = bankService.changePassword(
                    currentAccount,
                    new String(oldPasswordField.getPassword()),
                    new String(newPasswordField.getPassword()));
            showResult(result);
        }
    }

    private void showDeleteAccountDialog() {
        JPanel panel = dialogPanel();
        ModernPasswordField passwordField = new ModernPasswordField("Нууц үг");
        passwordField.setPreferredSize(new Dimension(320, 48));
        panel.add(BankTheme.label("Дансаа устгах бол нууц үгээ оруулна уу", BankTheme.BODY_FONT, BankTheme.MUTED));
        panel.add(passwordField);

        int passwordOption = JOptionPane.showConfirmDialog(this, panel, "Данс устгах",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

        if (passwordOption != JOptionPane.OK_OPTION) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Та өөрийн дансыг бүрмөсөн устгах уу?", "Баталгаажуулалт", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            OperationResult result = bankService.deleteOwnAccount(currentAccount, new String(passwordField.getPassword()));
            JOptionPane.showMessageDialog(this, result.getMessage());

            if (result.isSuccess()) {
                dispose();
                loginFrame.setVisible(true);
            }
        }
    }

    private JPanel dialogPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 8));
        panel.setBackground(BankTheme.BACKGROUND);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return panel;
    }

    private void showResult(OperationResult result) {
        JOptionPane.showMessageDialog(this, result.getMessage());

        if (result.isSuccess()) {
            refreshInfo();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Алдаа", JOptionPane.ERROR_MESSAGE);
    }

    private void logout() {
        dispose();
        loginFrame.setVisible(true);
    }
}
