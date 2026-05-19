import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;

// Modern mobile admin shell. It keeps admin features separate from the user shell.
public class AdminFrame extends JFrame {
    private static final String VIEW_DASHBOARD = "dashboard";
    private static final String VIEW_USERS = "users";
    private static final String VIEW_TRANSACTIONS = "transactions";
    private static final String VIEW_SETTINGS = "settings";

    private BankService bankService;
    private LoginFrame loginFrame;
    private ScreenTransitionPanel contentPanel;
    private BottomNavigation navigation;
    private String currentView;
    private String userFilter;

    public AdminFrame(BankService bankService, LoginFrame loginFrame) {
        this.bankService = bankService;
        this.loginFrame = loginFrame;
        this.currentView = VIEW_DASHBOARD;
        this.userFilter = "";

        setTitle("Админы мобайл банк");
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeUi();
        rebuildViews();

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
        setContentPane(root);

        contentPanel = new ScreenTransitionPanel();

        navigation = new BottomNavigation(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                switchView(e.getActionCommand());
            }
        }, new String[]{"Самбар", "Данс", "Гүйлгээ", "Тохиргоо"},
                new String[]{VIEW_DASHBOARD, VIEW_USERS, VIEW_TRANSACTIONS, VIEW_SETTINGS});

        JPanel bottomArea = new JPanel(new BorderLayout());
        bottomArea.setOpaque(false);
        bottomArea.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 20, 16, 20));
        bottomArea.add(navigation, BorderLayout.CENTER);

        root.add(contentPanel, BorderLayout.CENTER);
        root.add(bottomArea, BorderLayout.SOUTH);
    }

    private void rebuildViews() {
        contentPanel.removeAll();
        contentPanel.add(wrapScrollable(createDashboardView()), VIEW_DASHBOARD);
        contentPanel.add(wrapScrollable(createUsersView()), VIEW_USERS);
        contentPanel.add(wrapScrollable(createTransactionsView()), VIEW_TRANSACTIONS);
        contentPanel.add(wrapScrollable(createSettingsView()), VIEW_SETTINGS);
        contentPanel.showScreen(currentView);
        navigation.setActiveKey(currentView);
        contentPanel.revalidate();
        contentPanel.repaint();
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

    private JPanel createDashboardView() {
        JPanel view = baseViewPanel();
        view.add(header("Админы самбар", "Системийн тойм"));
        view.add(Box.createVerticalStrut(18));

        RoundedPanel summary = new RoundedPanel(BankTheme.BLACK_CARD, AppTheme.RADIUS_LG, true);
        summary.setLayout(new GridLayout(3, 1, 0, 10));
        summary.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        summary.setAlignmentX(LEFT_ALIGNMENT);
        summary.setPreferredSize(new Dimension(360, 190));
        summary.setMaximumSize(new Dimension(360, 190));
        summary.add(darkMetric("Нийт данс", String.valueOf(bankService.getBank().getAccounts().size())));
        summary.add(darkMetric("Нийт үлдэгдэл", BankTheme.formatMoney(bankService.getBank().getTotalBalance())));
        summary.add(darkMetric("Нийт гүйлгээ", String.valueOf(bankService.getBank().getAllTransactions().size())));
        view.add(summary);
        view.add(Box.createVerticalStrut(18));

        view.add(sectionLabel("Сүүлийн идэвх"));
        view.add(Box.createVerticalStrut(10));
        view.add(transactionList(bankService.getBank().getAllTransactions(), 5));
        return view;
    }

    private JPanel createUsersView() {
        JPanel view = baseViewPanel();
        view.add(header("Данснууд", "Дансны удирдлага"));
        view.add(Box.createVerticalStrut(14));

        JPanel actionRow = new JPanel(new GridLayout(1, 3, 8, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(LEFT_ALIGNMENT);
        actionRow.setMaximumSize(new Dimension(360, 50));
        actionRow.add(actionButton("Нэмэх", BankTheme.ACCENT_RED, BankTheme.ACCENT_RED_DARK, Color.WHITE, new Runnable() {
            public void run() {
                showAddDialog();
            }
        }));
        actionRow.add(actionButton("Хайх", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showSearchDialog();
            }
        }));
        actionRow.add(actionButton("Эрэмбэ", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showSortDialog();
            }
        }));
        view.add(actionRow);
        view.add(Box.createVerticalStrut(14));

        ArrayList<Account> accounts = getFilteredAccounts();

        if (!userFilter.equals("")) {
            view.add(BankTheme.label("Шүүлт: " + userFilter, BankTheme.SMALL_FONT, BankTheme.MUTED));
            view.add(Box.createVerticalStrut(8));
        }

        for (int i = 0; i < accounts.size(); i++) {
            view.add(accountCard(accounts.get(i)));

            if (i < accounts.size() - 1) {
                view.add(Box.createVerticalStrut(8));
            }
        }

        if (accounts.size() == 0) {
            RoundedPanel empty = cardPanel(72);
            empty.setLayout(new BorderLayout());
            empty.add(BankTheme.label("Хайлтад тохирох данс олдсонгүй.", BankTheme.BODY_FONT, BankTheme.MUTED),
                    BorderLayout.CENTER);
            view.add(empty);
        }

        return view;
    }

    private JPanel createTransactionsView() {
        JPanel view = baseViewPanel();
        view.add(header("Гүйлгээ", "Системийн идэвх"));
        view.add(Box.createVerticalStrut(14));
        view.add(transactionList(bankService.getBank().getAllTransactions(), bankService.getBank().getAllTransactions().size()));
        view.add(Box.createVerticalStrut(14));
        view.add(fullButton("TXT түүх харах", BankTheme.BLACK_CARD, new Color(42, 42, 42), Color.WHITE, new Runnable() {
            public void run() {
                new HistoryTextFrame("Бүх TXT гүйлгээний түүх",
                        "transaction_history.txt файлаас уншив",
                        bankService.getTextHistory(),
                        bankService.getTextHistoryFilePath());
            }
        }));
        return view;
    }

    private JPanel createSettingsView() {
        JPanel view = baseViewPanel();
        view.add(header("Тохиргоо", "Админы мэдээлэл"));
        view.add(Box.createVerticalStrut(18));

        RoundedPanel profile = cardPanel(160);
        profile.setLayout(new GridLayout(3, 1, 0, 8));
        profile.add(infoLine("Эрх", "Админ"));
        profile.add(infoLine("Банк", bankService.getBank().getBankName()));
        profile.add(infoLine("Дансны тоо", String.valueOf(bankService.getBank().getAccounts().size())));
        view.add(profile);
        view.add(Box.createVerticalStrut(18));

        view.add(fullButton("Мэдээлэл хадгалах", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showMessage(bankService.saveData().getMessage());
            }
        }));
        view.add(Box.createVerticalStrut(10));
        view.add(fullButton("Мэдээлэл дахин унших", BankTheme.SURFACE, BankTheme.SOFT_CARD, BankTheme.TEXT, new Runnable() {
            public void run() {
                showMessage(bankService.loadData().getMessage());
                rebuildViews();
            }
        }));
        view.add(Box.createVerticalStrut(10));
        view.add(fullButton("Гарах", BankTheme.BLACK_CARD, new Color(42, 42, 42), Color.WHITE, new Runnable() {
            public void run() {
                logout();
            }
        }));
        return view;
    }

    private JPanel darkMetric(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(BankTheme.label(title, BankTheme.SMALL_FONT, new Color(205, 205, 205)), BorderLayout.WEST);
        JLabel valueLabel = BankTheme.label(value, BankTheme.SECTION_FONT, Color.WHITE);
        valueLabel.setHorizontalAlignment(JLabel.RIGHT);
        panel.add(valueLabel, BorderLayout.EAST);
        return panel;
    }

    private JPanel accountCard(final Account account) {
        RoundedPanel card = cardPanel(104);
        card.setLayout(new BorderLayout(10, 0));

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);
        details.add(BankTheme.label(account.getName(), BankTheme.BODY_BOLD_FONT, BankTheme.TEXT));
        details.add(Box.createVerticalStrut(4));
        details.add(BankTheme.label(account.getAccountId() + " • " + account.getAccountType(), BankTheme.SMALL_FONT, BankTheme.MUTED));
        details.add(Box.createVerticalStrut(4));
        details.add(BankTheme.label(BankTheme.formatMoney(account.getBalance()), BankTheme.BODY_BOLD_FONT, BankTheme.TEXT));

        RoundedButton delete = new RoundedButton("Устгах", BankTheme.ACCENT_RED,
                BankTheme.ACCENT_RED_DARK, Color.WHITE, AppTheme.RADIUS_SM);
        delete.setFixedSize(82, 42);
        delete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteAccount(account.getAccountId());
            }
        });

        card.add(details, BorderLayout.CENTER);
        card.add(delete, BorderLayout.EAST);
        return card;
    }

    private JPanel transactionList(ArrayList<Transaction> transactions, int maxRows) {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(LEFT_ALIGNMENT);

        if (transactions.size() == 0) {
            RoundedPanel empty = cardPanel(72);
            empty.setLayout(new BorderLayout());
            empty.add(BankTheme.label("Одоогоор гүйлгээ байхгүй байна.", BankTheme.BODY_FONT, BankTheme.MUTED),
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

    private ArrayList<Account> getFilteredAccounts() {
        if (userFilter == null || userFilter.trim().equals("")) {
            return bankService.getBank().getAccounts();
        }

        return bankService.searchAccounts(userFilter);
    }

    private RoundedButton actionButton(String text, Color bg, Color hover, Color fg, final Runnable action) {
        RoundedButton button = new RoundedButton(text, bg, hover, fg, AppTheme.RADIUS_SM);
        button.setFont(BankTheme.CAPTION_FONT);
        button.setShadowVisible(!bg.equals(BankTheme.SURFACE));
        button.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
        return button;
    }

    private RoundedButton fullButton(String text, Color bg, Color hover, Color fg, final Runnable action) {
        RoundedButton button = new RoundedButton(text, bg, hover, fg, AppTheme.RADIUS_SM);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setFixedSize(360, 52);
        button.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
        return button;
    }

    private JPanel header(String title, String subtitle) {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.add(BankTheme.label(subtitle, BankTheme.SMALL_FONT, BankTheme.MUTED));
        header.add(Box.createVerticalStrut(2));
        header.add(BankTheme.label(title, BankTheme.TITLE_FONT, BankTheme.TEXT));
        return header;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = BankTheme.label(text, BankTheme.SECTION_FONT, BankTheme.TEXT);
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
        rebuildViews();
    }

    private void showAddDialog() {
        JPanel panel = dialogPanel();
        ModernTextField idField = new ModernTextField("ACC2001");
        ModernTextField nameField = new ModernTextField("Нэр");
        ModernTextField passwordField = new ModernTextField("Нууц үг");
        ModernTextField phoneField = new ModernTextField("Утас");
        ModernTextField balanceField = new ModernTextField("0");
        JComboBox<String> typeBox = new JComboBox<String>(new String[]{"Хадгаламж", "Харилцах"});
        BankTheme.styleComboBox(typeBox);

        panel.add(BankTheme.label("Дансны ID", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(idField);
        panel.add(BankTheme.label("Нэр", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(nameField);
        panel.add(BankTheme.label("Нууц үг", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(passwordField);
        panel.add(BankTheme.label("Утас", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(phoneField);
        panel.add(BankTheme.label("Төрөл", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(typeBox);
        panel.add(BankTheme.label("Эхний үлдэгдэл", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(balanceField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Данс нэмэх",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            try {
                double balance = Double.parseDouble(balanceField.getText().trim());
                OperationResult result = bankService.createAccount(
                        String.valueOf(typeBox.getSelectedItem()),
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        passwordField.getText(),
                        phoneField.getText().trim(),
                        balance);
                showMessage(result.getMessage());

                if (result.isSuccess()) {
                    userFilter = "";
                    rebuildViews();
                }
            } catch (Exception e) {
                showMessage("Эхний үлдэгдэл буруу байна.");
            }
        }
    }

    private void deleteAccount(String accountId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                accountId + " дансыг устгах уу?", "Баталгаажуулалт", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            OperationResult result = bankService.deleteAccount(accountId);
            showMessage(result.getMessage());

            if (result.isSuccess()) {
                rebuildViews();
            }
        }
    }

    private void showSearchDialog() {
        ModernTextField keywordField = new ModernTextField("ID эсвэл нэр");
        keywordField.setPreferredSize(new Dimension(320, 48));

        JPanel panel = dialogPanel();
        panel.add(BankTheme.label("Хайх утга", BankTheme.SMALL_FONT, BankTheme.MUTED));
        panel.add(keywordField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Данс хайх",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            userFilter = keywordField.getText().trim();
            rebuildViews();
        }
    }

    private void showSortDialog() {
        String sortType = (String) JOptionPane.showInputDialog(this,
                "Эрэмбэлэх төрлийг сонгоно уу:", "Эрэмбэлэх",
                JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"ID-аар", "Нэрээр", "Үлдэгдлээр"}, "ID-аар");

        if (sortType != null) {
            bankService.sortAccounts(sortType);
            rebuildViews();
        }
    }

    private JPanel dialogPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 8));
        panel.setBackground(BankTheme.BACKGROUND);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return panel;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void logout() {
        dispose();
        loginFrame.setVisible(true);
    }
}
