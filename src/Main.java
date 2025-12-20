import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Запускаем графический интерфейс
        SwingUtilities.invokeLater(() -> {
            try {
                FileSignatureGUI app = new FileSignatureGUI();
                app.setVisible(true);
            } catch (Exception e) {
                System.err.println("Ошибка при запуске приложения: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}