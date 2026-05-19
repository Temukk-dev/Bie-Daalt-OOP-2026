import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Гүйлгээ амжилттай хийгдэх үед нэмэлт TXT history файлд бичих туслах class.
public class TransactionHistoryManager {
    private File historyFile;
    private DateTimeFormatter formatter;

    public TransactionHistoryManager(String historyPath) {
        historyFile = new File(historyPath);
        formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    }

    public boolean appendHistory(String type, Account account, double amount, String description, String targetAccountId) {
        try {
            boolean newFile = !historyFile.exists();
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(historyFile, true), StandardCharsets.UTF_8)
            );

            if (newFile) {
                writer.write("Огноо | Төрөл | Данс | Нэр | Дүн | Утга | Холбогдох данс");
                writer.newLine();
            }

            writer.write(formatter.format(LocalDateTime.now()));
            writer.write(" | ");
            writer.write(clean(type));
            writer.write(" | ");
            writer.write(account == null ? "" : clean(account.getAccountId()));
            writer.write(" | ");
            writer.write(account == null ? "" : clean(account.getName()));
            writer.write(" | ");
            writer.write(BankTheme.formatMoney(amount));
            writer.write(" | ");
            writer.write(clean(description));
            writer.write(" | ");
            writer.write(clean(targetAccountId));
            writer.newLine();
            writer.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String readAllHistory() {
        if (!historyFile.exists()) {
            return "TXT гүйлгээний түүх одоогоор үүсээгүй байна.";
        }

        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(historyFile), StandardCharsets.UTF_8)
            );
            StringBuilder builder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line).append("\n");
            }

            reader.close();

            if (builder.length() == 0) {
                return "TXT гүйлгээний түүх хоосон байна.";
            }

            return builder.toString();
        } catch (Exception e) {
            return "TXT гүйлгээний түүх уншихад алдаа гарлаа.";
        }
    }

    public String readAccountHistory(String accountId) {
        if (!historyFile.exists()) {
            return "TXT гүйлгээний түүх одоогоор үүсээгүй байна.";
        }

        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(historyFile), StandardCharsets.UTF_8)
            );
            StringBuilder builder = new StringBuilder();
            String header = reader.readLine();
            String line;

            if (header != null) {
                builder.append(header).append("\n");
            }

            while ((line = reader.readLine()) != null) {
                if (line.contains(" | " + accountId + " | ") || line.endsWith(" | " + accountId)) {
                    builder.append(line).append("\n");
                }
            }

            reader.close();

            if (builder.toString().trim().equals(header == null ? "" : header.trim())) {
                return "Энэ дансны TXT гүйлгээний түүх хоосон байна.";
            }

            return builder.toString();
        } catch (Exception e) {
            return "TXT гүйлгээний түүх уншихад алдаа гарлаа.";
        }
    }

    public String getHistoryFilePath() {
        return historyFile.getAbsolutePath();
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\n", " ").replace("\r", " ").replace("|", "/").trim();
    }
}
