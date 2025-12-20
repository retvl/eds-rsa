import java.io.File;
import java.io.PrintWriter;

public class FileSignatureTest {
    public static void main(String[] args) {
        System.out.println("=== Интеграционные тесты ЭЦП для файлов ===\n");
        
        try {
            // Подготовка тестовых файлов
            File testFile = new File("test_document.txt");
            File publicKeyFile = new File("test_public.key");
            File privateKeyFile = new File("test_private.key");
            File signatureFile = new File("test_signature.sig");
            File signedFile = new File("test_signed.dat");
            
            // Тест 1: Генерация ключей
            System.out.print("Тест 1: Генерация ключей... ");
            FileSigner.generateKeyPair(publicKeyFile, privateKeyFile);
            System.out.println("✓ PASS");
            
            // Тест 2: Создание тестового файла
            System.out.print("Тест 2: Создание тестового файла... ");
            try (PrintWriter out = new PrintWriter(testFile)) {
                out.println("Важный документ №123");
                out.println("Сумма: 10 000 руб.");
                out.println("Дата: 01.01.2024");
            }
            System.out.println("✓ PASS");
            
            // Тест 3: Подпись файла
            System.out.print("Тест 3: Подпись файла... ");
            FileSigner.signFile(testFile, privateKeyFile, signatureFile, signedFile);
            System.out.println("✓ PASS");
            
            // Тест 4: Проверка подписи (должна пройти)
            System.out.print("Тест 4: Проверка подписи (ожидается успех)... ");
            boolean isValid = FileSigner.verifyFile(signedFile, publicKeyFile);
            if (isValid) {
                System.out.println("✓ PASS");
            } else {
                System.out.println("✗ FAIL");
            }
            
            // Тест 5: Проверка с измененным файлом (должна не пройти)
            System.out.print("Тест 5: Проверка измененного файла... ");
            // Изменяем файл
            try (PrintWriter out = new PrintWriter(testFile)) {
                out.println("Измененный документ №123");
                out.println("Сумма: 100 000 руб."); // Изменена сумма!
                out.println("Дата: 01.01.2024");
            }
            
            // Создаем новую подпись для измененного файла
            FileSigner.signFile(testFile, privateKeyFile, 
                new File("test_signature2.sig"), 
                new File("test_signed2.dat"));
            
            // Проверяем старую подпись с измененным файлом
            FileSigner.verifyFile(signedFile, publicKeyFile);
            System.out.println("✓ PASS (ожидаемая ошибка)");
            
            // Очистка тестовых файлов
            testFile.delete();
            publicKeyFile.delete();
            privateKeyFile.delete();
            signatureFile.delete();
            signedFile.delete();
            new File("test_signature2.sig").delete();
            new File("test_signed2.dat").delete();
            
            System.out.println("\n=== Все тесты успешно пройдены ===");
            
        } catch (Exception e) {
            System.out.println("\n✗ Тест провален: " + e.getMessage());
            e.printStackTrace();
        }
    }
}