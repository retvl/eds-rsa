package tests;

import crypto.KeyManager;

public class SimpleCryptoTest {
    
    public static void main(String[] args) {
        System.out.println("=== Тестирование криптографии RSA + SHA256 ===");
        System.out.println();
        
        int passed = 0;
        int failed = 0;
        
        try {
            System.out.println("Тест 1: Генерация ключей...");
            testKeyGeneration();
            System.out.println("✅ Тест 1 пройден");
            passed++;
        } catch (Exception e) {
            System.out.println("❌ Тест 1 не пройден: " + e.getMessage());
            failed++;
        }
        
        try {
            System.out.println("\nТест 2: Создание и проверка подписи...");
            testSignatureAndVerification();
            System.out.println("✅ Тест 2 пройден");
            passed++;
        } catch (Exception e) {
            System.out.println("❌ Тест 2 не пройден: " + e.getMessage());
            failed++;
        }
        
        try {
            System.out.println("\nТест 3: Сериализация ключей...");
            testKeySerialization();
            System.out.println("✅ Тест 3 пройден");
            passed++;
        } catch (Exception e) {
            System.out.println("❌ Тест 3 не пройден: " + e.getMessage());
            failed++;
        }
        
        try {
            System.out.println("\nТест 4: Проверка разных ключей...");
            testDifferentKeys();
            System.out.println("✅ Тест 4 пройден");
            passed++;
        } catch (Exception e) {
            System.out.println("❌ Тест 4 не пройден: " + e.getMessage());
            failed++;
        }
        
        System.out.println("\n==================================");
        System.out.println("ИТОГО:");
        System.out.println("✅ Пройдено: " + passed);
        System.out.println("❌ Не пройдено: " + failed);
        System.out.println("Всего тестов: " + (passed + failed));
        
        if (failed == 0) {
            System.out.println("\n🎉 ВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");
        } else {
            System.out.println("\n⚠️  ЕСТЬ НЕПРОЙДЕННЫЕ ТЕСТЫ!");
        }
    }
    
    private static void testKeyGeneration() throws Exception {
        KeyManager km = new KeyManager();
        
        if (km.getPublicKey() == null) {
            throw new Exception("Публичный ключ равен null");
        }
        if (km.getPrivateKey() == null) {
            throw new Exception("Приватный ключ равен null");
        }
        if (km.getPublicKeyAsString() == null || km.getPublicKeyAsString().isEmpty()) {
            throw new Exception("Публичный ключ (строка) равен null или пуст");
        }
        if (km.getPrivateKeyAsString() == null || km.getPrivateKeyAsString().isEmpty()) {
            throw new Exception("Приватный ключ (строка) равен null или пуст");
        }
    }
    
    private static void testSignatureAndVerification() throws Exception {
        KeyManager km = new KeyManager();
        String message = "Тестовое сообщение для подписи";
        
        // Создаем подпись
        String signature = km.signMessage(message);
        if (signature == null || signature.isEmpty()) {
            throw new Exception("Подпись равна null или пуста");
        }
        
        // Проверяем подпись
        boolean isValid = km.verifySignature(message, signature, km.getPublicKey());
        if (!isValid) {
            throw new Exception("Подпись не прошла проверку");
        }
        
        // Проверяем с неправильным сообщением
        boolean isInvalid = km.verifySignature("Неправильное сообщение", signature, km.getPublicKey());
        if (isInvalid) {
            throw new Exception("Подпись прошла проверку с неправильным сообщением");
        }
    }
    
    private static void testKeySerialization() throws Exception {
        KeyManager km1 = new KeyManager();
        String publicKeyStr = km1.getPublicKeyAsString();
        String privateKeyStr = km1.getPrivateKeyAsString();
        
        // Загружаем ключи из строк
        var loadedPublicKey = km1.getPublicKeyFromString(publicKeyStr);
        var loadedPrivateKey = km1.getPrivateKeyFromString(privateKeyStr);
        
        // Проверяем, что загруженный публичный ключ работает
        String message = "Тестовое сообщение";
        String signature = km1.signMessage(message);
        boolean isValid = km1.verifySignature(message, signature, loadedPublicKey);
        
        if (!isValid) {
            throw new Exception("Загруженный публичный ключ не прошел проверку");
        }
    }
    
    private static void testDifferentKeys() throws Exception {
        KeyManager km1 = new KeyManager();
        KeyManager km2 = new KeyManager();
        
        String message = "Одно и то же сообщение";
        
        String signature1 = km1.signMessage(message);
        String signature2 = km2.signMessage(message);
        
        // Подписи должны быть разными, потому что ключи разные
        if (signature1.equals(signature2)) {
            throw new Exception("Подписи от разных ключей совпадают");
        }
        
        // Каждая подпись должна проверяться своим ключом
        if (!km1.verifySignature(message, signature1, km1.getPublicKey())) {
            throw new Exception("Подпись 1 не проходит проверку своим ключом");
        }
        if (!km2.verifySignature(message, signature2, km2.getPublicKey())) {
            throw new Exception("Подпись 2 не проходит проверку своим ключом");
        }
        
        // Подписи не должны проверяться чужими ключами
        if (km1.verifySignature(message, signature1, km2.getPublicKey())) {
            throw new Exception("Подпись 1 проходит проверку чужим ключом");
        }
        if (km2.verifySignature(message, signature2, km1.getPublicKey())) {
            throw new Exception("Подпись 2 проходит проверку чужим ключом");
        }
    }
}