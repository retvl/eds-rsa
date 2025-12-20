public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("=== Простой тест ЭЦП ===\n");
        
        try {
            test1();
            test2();
            test3();
            
            System.out.println("\n=== Все тесты пройдены ===");
        } catch (Exception e) {
            System.out.println("\n=== Тест провален: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    static void test1() throws Exception {
        System.out.print("Тест 1: Генерация ключей... ");
        CryptoService service = CryptoService.getInstance();
        service.generateKeyPair();
        System.out.println("OK");
    }
    
    static void test2() throws Exception {
        System.out.print("Тест 2: Создание подписи... ");
        CryptoService service = CryptoService.getInstance();
        
        String text = "Тестовое сообщение";
        byte[] signature = service.sign(text);
        
        if (signature.length == 0) {
            throw new Exception("Подпись пустая");
        }
        System.out.println("OK");
    }
    
    static void test3() throws Exception {
        System.out.print("Тест 3: Проверка подписи... ");
        CryptoService service = CryptoService.getInstance();
        
        String text = "Тестовое сообщение";
        byte[] signature = service.sign(text);
        
        boolean valid = service.verify(text, signature, service.getPublicKey());
        
        if (!valid) {
            throw new Exception("Подпись не прошла проверку");
        }
        
        // Проверка с неправильным текстом
        boolean invalid = service.verify("Другое сообщение", signature, service.getPublicKey());
        
        if (invalid) {
            throw new Exception("Неверная подпись прошла проверку");
        }
        
        System.out.println("OK");
    }
}