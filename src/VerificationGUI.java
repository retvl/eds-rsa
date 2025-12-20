import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class VerificationGUI extends JPanel {
    private JTextArea textArea;
    private JTextArea pubKeyArea;
    private JTextArea sigArea;
    private JLabel resultLabel;
    
    public VerificationGUI() {
        initUI();
    }
    
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Панель ввода
        JPanel inputPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        
        textArea = new JTextArea(4, 50);
        textArea.setLineWrap(true);
        JScrollPane textScroll = new JScrollPane(textArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("Исходный текст"));
        
        pubKeyArea = new JTextArea(4, 50);
        pubKeyArea.setLineWrap(true);
        JScrollPane keyScroll = new JScrollPane(pubKeyArea);
        keyScroll.setBorder(BorderFactory.createTitledBorder("Публичный ключ (PEM формат)"));
        
        sigArea = new JTextArea(3, 50);
        JScrollPane sigScroll = new JScrollPane(sigArea);
        sigScroll.setBorder(BorderFactory.createTitledBorder("Подпись (Base64)"));
        
        inputPanel.add(textScroll);
        inputPanel.add(keyScroll);
        inputPanel.add(sigScroll);
        
        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton verifyBtn = new JButton("Проверить подпись");
        verifyBtn.addActionListener(e -> verifySignature());
        
        buttonPanel.add(verifyBtn);
        
        // Результат
        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 16));
        resultLabel.setOpaque(true);
        
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);
    }
    
    private void verifySignature() {
        try {
            String text = textArea.getText().trim();
            String pubKeyPEM = pubKeyArea.getText().trim();
            String signature = sigArea.getText().trim();
            
            if (text.isEmpty() || pubKeyPEM.isEmpty() || signature.isEmpty()) {
                resultLabel.setText("Заполните все поля!");
                resultLabel.setBackground(Color.YELLOW);
                return;
            }
            
            // Извлекаем ключ из PEM
            String cleanKey = pubKeyPEM
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
            
            byte[] keyBytes = Base64.getDecoder().decode(cleanKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(spec);
            
            // Проверяем подпись
            byte[] sigBytes = Base64.getDecoder().decode(signature);
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(publicKey);
            sig.update(text.getBytes("UTF-8"));
            
            boolean isValid = sig.verify(sigBytes);
            
            if (isValid) {
                resultLabel.setText("✓ Подпись верна");
                resultLabel.setBackground(new Color(200, 255, 200));
            } else {
                resultLabel.setText("✗ Подпись неверна");
                resultLabel.setBackground(new Color(255, 200, 200));
            }
            
        } catch (Exception ex) {
            resultLabel.setText("Ошибка: " + ex.getMessage());
            resultLabel.setBackground(Color.YELLOW);
        }
    }
}