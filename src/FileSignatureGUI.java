import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class FileSignatureGUI extends JFrame {
    
    public FileSignatureGUI() {
        initUI();
        setTitle("ЭЦП для файлов (RSA + SHA256)");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Генерация ключей", createKeyGenerationPanel());
        tabbedPane.addTab("Подпись файла", createSigningPanel());
        tabbedPane.addTab("Проверка подписи", createVerificationPanel());
        
        add(tabbedPane);
    }
    
    private JPanel createKeyGenerationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        JLabel publicKeyLabel = new JLabel("Файл для публичного ключа:");
        JTextField publicKeyField = new JTextField(30);
        JButton publicKeyButton = new JButton("Обзор...");
        
        JLabel privateKeyLabel = new JLabel("Файл для приватного ключа:");
        JTextField privateKeyField = new JTextField(30);
        JButton privateKeyButton = new JButton("Обзор...");
        
        JButton generateButton = new JButton("Сгенерировать ключи");
        
        publicKeyButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("public_key.dat"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                publicKeyField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        
        privateKeyButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("private_key.dat"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                privateKeyField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        
        generateButton.addActionListener(e -> {
            try {
                File publicKeyFile = new File(publicKeyField.getText());
                File privateKeyFile = new File(privateKeyField.getText());
                
                FileSigner.generateKeyPair(publicKeyFile, privateKeyFile);
                JOptionPane.showMessageDialog(this, "Ключи успешно сгенерированы!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        // Добавление компонентов на панель
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(publicKeyLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(publicKeyField, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 0;
        panel.add(publicKeyButton, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(privateKeyLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(privateKeyField, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 1;
        panel.add(privateKeyButton, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(generateButton, gbc);
        
        return panel;
    }
    
    private JPanel createSigningPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Компоненты для выбора файлов
        JLabel[] labels = {
            new JLabel("Исходный файл:"),
            new JLabel("Приватный ключ:"),
            new JLabel("Файл для подписи:"),
            new JLabel("Подписанный файл:")
        };
        
        JTextField[] fields = new JTextField[4];
        JButton[] buttons = new JButton[4];
        
        for (int i = 0; i < 4; i++) {
            fields[i] = new JTextField(30);
            buttons[i] = new JButton("Обзор...");
            
            final int index = i;
            buttons[i].addActionListener(e -> {
                JFileChooser chooser = new JFileChooser();
                if (index == 2 || index == 3) {
                    chooser.setSelectedFile(new File(
                        index == 2 ? "signature.sig" : "signed_file.dat"
                    ));
                    int result = chooser.showSaveDialog(this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        fields[index].setText(chooser.getSelectedFile().getAbsolutePath());
                    }
                } else {
                    int result = chooser.showOpenDialog(this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        fields[index].setText(chooser.getSelectedFile().getAbsolutePath());
                    }
                }
            });
            
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.insets = new Insets(5, 5, 5, 5);
            panel.add(labels[i], gbc);
            
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
            
            gbc.gridx = 2;
            panel.add(buttons[i], gbc);
        }
        
        // Кнопка подписи
        JButton signButton = new JButton("Подписать файл");
        signButton.addActionListener(e -> {
            try {
                File inputFile = new File(fields[0].getText());
                File privateKeyFile = new File(fields[1].getText());
                File signatureFile = new File(fields[2].getText());
                File outputFile = new File(fields[3].getText());
                
                // Проверка, что файлы существуют
                if (!inputFile.exists()) {
                    JOptionPane.showMessageDialog(this, "Исходный файл не найден!");
                    return;
                }
                if (!privateKeyFile.exists()) {
                    JOptionPane.showMessageDialog(this, "Файл приватного ключа не найден!");
                    return;
                }
                
                FileSigner.signFile(inputFile, privateKeyFile, signatureFile, outputFile);
                JOptionPane.showMessageDialog(this, 
                    "Файл успешно подписан!\n" +
                    "Подпись: " + signatureFile.getName() + "\n" +
                    "Подписанный файл: " + outputFile.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(signButton, gbc);
        
        return panel;
    }
    
    private JPanel createVerificationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        JLabel signedFileLabel = new JLabel("Подписанный файл:");
        JTextField signedFileField = new JTextField(30);
        JButton signedFileButton = new JButton("Обзор...");
        
        JLabel publicKeyLabel = new JLabel("Публичный ключ:");
        JTextField publicKeyField = new JTextField(30);
        JButton publicKeyButton = new JButton("Обзор...");
        
        JTextArea resultArea = new JTextArea(5, 40);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        
        signedFileButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                signedFileField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        
        publicKeyButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                publicKeyField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        
        JButton verifyButton = new JButton("Проверить подпись");
        verifyButton.addActionListener(e -> {
            try {
                File signedFile = new File(signedFileField.getText());
                File publicKeyFile = new File(publicKeyField.getText());
                
                if (!signedFile.exists()) {
                    JOptionPane.showMessageDialog(this, "Подписанный файл не найден!");
                    return;
                }
                if (!publicKeyFile.exists()) {
                    JOptionPane.showMessageDialog(this, "Файл публичного ключа не найден!");
                    return;
                }
                
                boolean isValid = FileSigner.verifyFile(signedFile, publicKeyFile);
                
                if (isValid) {
                    resultArea.setText("✓ Подпись ВЕРНА\n\n" +
                        "Документ не был изменен.\n" +
                        "Аутентичность подтверждена.\n" +
                        "Исходный файл восстановлен в той же папке.");
                    resultArea.setForeground(new Color(0, 128, 0));
                } else {
                    resultArea.setText("✗ Подпись НЕВЕРНА\n\n" +
                        "Возможные причины:\n" +
                        "1. Файл был изменен после подписания\n" +
                        "2. Использован неправильный публичный ключ\n" +
                        "3. Подпись повреждена или изменена\n" +
                        "4. Файл подделан");
                    resultArea.setForeground(Color.RED);
                }
            } catch (Exception ex) {
                resultArea.setText("Ошибка при проверке: " + ex.getMessage());
                resultArea.setForeground(Color.RED);
                ex.printStackTrace();
            }
        });
        
        // Добавление компонентов
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(signedFileLabel, gbc);
        
        gbc.gridx = 1;
        panel.add(signedFileField, gbc);
        
        gbc.gridx = 2;
        panel.add(signedFileButton, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(publicKeyLabel, gbc);
        
        gbc.gridx = 1;
        panel.add(publicKeyField, gbc);
        
        gbc.gridx = 2;
        panel.add(publicKeyButton, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(verifyButton, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JScrollPane(resultArea), gbc);
        
        return panel;
    }
}