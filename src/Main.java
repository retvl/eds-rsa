import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Электронная цифровая подпись (RSA + SHA256) ===");
        System.out.println("Выберите режим запуска:");
        System.out.println("1 - Сервер");
        System.out.println("2 - Клиент");
        System.out.print("Ваш выбор: ");
        
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();
        
        try {
            if (choice.equals("1")) {
                server.Server.main(new String[]{});
            } else if (choice.equals("2")) {
                client.Client.main(new String[]{});
            } else {
                System.out.println("Неверный выбор. Запускаю клиент по умолчанию.");
                client.Client.main(new String[]{});
            }
        } catch (Exception e) {
            System.err.println("Ошибка запуска: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}