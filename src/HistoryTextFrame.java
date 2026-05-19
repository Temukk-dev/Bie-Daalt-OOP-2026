import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;

// TXT history файлыг modern тусдаа цонхоор харуулна.
public class HistoryTextFrame extends JFrame {
    public HistoryTextFrame(String title, String subtitle, String historyText, String filePath) {
        setTitle(title);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new TextureBackgroundPanel();
        root.setLayout(new BorderLayout());
        root.setPreferredSize(new Dimension(400, 700));
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(root);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(BankTheme.label(title, BankTheme.TITLE_FONT, BankTheme.TEXT));
        header.add(Box.createVerticalStrut(4));
        header.add(BankTheme.label(subtitle, BankTheme.SMALL_FONT, BankTheme.MUTED));

        RoundedPanel card = new RoundedPanel(BankTheme.SURFACE, AppTheme.RADIUS_MD, true);
        card.setLayout(new BorderLayout());
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JTextArea historyArea = new JTextArea(historyText);
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        BankTheme.styleTextArea(historyArea);

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        card.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.add(BankTheme.label("Файлын байршил:", BankTheme.SMALL_FONT, BankTheme.MUTED));
        footer.add(BankTheme.label(filePath, BankTheme.SMALL_FONT, BankTheme.TEXT));

        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
