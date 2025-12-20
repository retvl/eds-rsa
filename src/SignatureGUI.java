import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;
import java.util.Base64;

public class SignatureGUI extends JPanel {
    private JTextArea inputArea;
    private JTextArea signatureArea;
    private JTextArea hashArea;
    private CryptoService cryptoService;
    
    public SignatureGUI() {
        cryptoService = CryptoService.getInstance();
        initUI();
    }
    
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Ввод текста
        inputArea = new JTextArea(6, 50);
        inputArea.setLineWrap(true);
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createTitledBorder("Введите текст для подписи"));
        
        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton signBtn = new JButton("Создать подпись");
        JButton clearBtn = new JButton("Очистить");
        
        signBtn.addActionListener(e -> createSignature());
        clearBtn.addActionListener(e -> {
            inputArea.setText("");
            signatureArea.setText("");
            hashArea.setText("");
        });
        
        buttonPanel.add(signBtn);
        buttonPanel.add(clearBtn);
        
        // Результаты
        hashArea = new JTextArea(3, 50);
        hashArea.setEditable(false);
        hashArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane hashScroll = new JScrollPane(hashArea);
        hashScroll.setBorder(BorderFactory.createTitledBorder("Хеш SHA-256"));
        
        signatureArea = new JTextArea(4, 50);
        signatureArea.setEditable(false);
        signatureArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane sigScroll = new JScrollPane(signatureArea);
        sigScroll.setBorder(BorderFactory.createTitledBorder("Цифровая подпись"));
        
        // Панель результатов
        JPanel resultPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        resultPanel.add(hashScroll);
        resultPanel.add(sigScroll);
        
        add(inputScroll, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(resultPanel, BorderLayout.SOUTH);
    }
    
    private void createSignature() {
        try {
            String text = inputArea.getText().trim();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите текст");
                return;
            }
            
            if (cryptoService.getPrivateKey() == null) {
                JOptionPane.showMessageDialog(this, 
                    "Сначала сгенерируйте ключи на вкладке 'Ключи'");
                return;
            }
            
            // Вычисляем хеш
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes("UTF-8"));
            hashArea.setText(bytesToHex(hash));
            
            // Создаем подпись
            byte[] signature = cryptoService.sign(text);
            signatureArea.setText(Base64.getEncoder().encodeToString(signature));
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}