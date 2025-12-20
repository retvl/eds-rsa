import javax.swing.*;
import java.awt.*;

public class MainApplication extends JFrame {
    
    public MainApplication() {
        initUI();
        setTitle("ЭЦП (RSA + SHA256)");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Ключи", new KeyPairGeneratorGUI());
        tabbedPane.addTab("Подпись", new SignatureGUI());
        tabbedPane.addTab("Проверка", new VerificationGUI());
        tabbedPane.addTab("О программе", createInfoPanel());
        
        add(tabbedPane);
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setText(
            "Электронная цифровая подпись\n\n" +
            "Функции:\n" +
            "1. Генерация RSA ключей (2048 бит)\n" +
            "2. Создание подписи SHA256withRSA\n" +
            "3. Проверка подписи\n\n" +
            "Инструкция:\n" +
            "1. Сгенерируйте ключи на вкладке 'Ключи'\n" +
            "2. Подпишите текст на вкладке 'Подпись'\n" +
            "3. Проверьте подпись на вкладке 'Проверка'\n\n" +
            "Приватный ключ храните в секрете!"
        );
        panel.add(new JScrollPane(info), BorderLayout.CENTER);
        return panel;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainApplication app = new MainApplication();
            app.setVisible(true);
        });
    }
}