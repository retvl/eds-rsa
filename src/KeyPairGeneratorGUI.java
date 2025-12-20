import javax.swing.*;
import java.awt.*;
import java.security.KeyPair;
import java.util.Base64;

public class KeyPairGeneratorGUI extends JPanel {
    private JTextArea publicKeyArea;
    private JTextArea privateKeyArea;
    private CryptoService cryptoService;
    
    public KeyPairGeneratorGUI() {
        cryptoService = CryptoService.getInstance();
        initUI();
    }
    
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton generateBtn = new JButton("Генерировать ключи");
        generateBtn.addActionListener(e -> generateKeys());
        
        buttonPanel.add(generateBtn);
        
        // Панель ключей
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        
        publicKeyArea = new JTextArea(8, 50);
        publicKeyArea.setEditable(false);
        publicKeyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane publicScroll = new JScrollPane(publicKeyArea);
        publicScroll.setBorder(BorderFactory.createTitledBorder("Публичный ключ"));
        
        privateKeyArea = new JTextArea(8, 50);
        privateKeyArea.setEditable(false);
        privateKeyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane privateScroll = new JScrollPane(privateKeyArea);
        privateScroll.setBorder(BorderFactory.createTitledBorder("Приватный ключ"));
        
        splitPane.setTopComponent(publicScroll);
        splitPane.setBottomComponent(privateScroll);
        splitPane.setResizeWeight(0.5);
        
        add(buttonPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private void generateKeys() {
        try {
            KeyPair keyPair = cryptoService.generateKeyPair();
            
            // Форматируем ключи в PEM
            String publicKey = formatPEM(keyPair.getPublic().getEncoded(), "PUBLIC");
            String privateKey = formatPEM(keyPair.getPrivate().getEncoded(), "PRIVATE");
            
            publicKeyArea.setText(publicKey);
            privateKeyArea.setText(privateKey);
            
            JOptionPane.showMessageDialog(this, 
                "Ключи успешно сгенерированы!",
                "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Ошибка: " + ex.getMessage(),
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String formatPEM(byte[] keyBytes, String type) {
        String base64 = Base64.getEncoder().encodeToString(keyBytes);
        StringBuilder pem = new StringBuilder();
        pem.append("-----BEGIN ").append(type).append(" KEY-----\n");
        
        for (int i = 0; i < base64.length(); i += 64) {
            pem.append(base64.substring(i, Math.min(i + 64, base64.length())));
            pem.append("\n");
        }
        
        pem.append("-----END ").append(type).append(" KEY-----\n");
        return pem.toString();
    }
}