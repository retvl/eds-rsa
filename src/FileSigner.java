import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class FileSigner {
    
    // Хеш-функция SHA-256
    public static byte[] calculateSHA256(File file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        
        try (InputStream fis = Files.newInputStream(file.toPath())) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        return digest.digest();
    }
    
    // Преобразование байтов в BigInteger
    public static BigInteger bytesToBigInteger(byte[] bytes) {
        return new BigInteger(1, bytes);
    }
    
    // Преобразование BigInteger в байты
    public static byte[] bigIntegerToBytes(BigInteger value) {
        byte[] bytes = value.toByteArray();
        if (bytes[0] == 0) {
            return Arrays.copyOfRange(bytes, 1, bytes.length);
        }
        return bytes;
    }
    
    // Метод для загрузки закрытого ключа (добавлен)
    private static RSAImplementation.RSAPrivateKey loadPrivateKey(File file) throws Exception {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            byte[] nBytes = (byte[]) ois.readObject();
            byte[] dBytes = (byte[]) ois.readObject();
            
            BigInteger n = new BigInteger(1, nBytes);
            BigInteger d = new BigInteger(1, dBytes);
            
            return new RSAImplementation.RSAPrivateKey(n, d);
        }
    }
    
    // Метод для загрузки открытого ключа (добавлен)
    private static RSAImplementation.RSAPublicKey loadPublicKey(File file) throws Exception {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            byte[] nBytes = (byte[]) ois.readObject();
            byte[] eBytes = (byte[]) ois.readObject();
            
            BigInteger n = new BigInteger(1, nBytes);
            BigInteger e = new BigInteger(1, eBytes);
            
            return new RSAImplementation.RSAPublicKey(n, e);
        }
    }
    
    // Метод для сохранения подписи (добавлен)
    private static void saveSignature(BigInteger signature, File file) throws Exception {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(bigIntegerToBytes(signature));
        }
    }
    
    // Метод для загрузки подписи (добавлен)
    private static BigInteger loadSignature(File file) throws Exception {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            byte[] signatureBytes = (byte[]) ois.readObject();
            return new BigInteger(1, signatureBytes);
        }
    }
    
    // Создание подписанного файла (формат: [размер_файла][файл][подпись])
    private static void createSignedFile(File originalFile, BigInteger signature, 
                                         File signedFile) throws Exception {
        byte[] fileBytes = Files.readAllBytes(originalFile.toPath());
        byte[] signatureBytes = bigIntegerToBytes(signature);
        
        try (DataOutputStream dos = new DataOutputStream(
             new FileOutputStream(signedFile))) {
            // Записываем размер файла (8 байт)
            dos.writeLong(fileBytes.length);
            // Записываем сам файл
            dos.write(fileBytes);
            // Записываем размер подписи (4 байта)
            dos.writeInt(signatureBytes.length);
            // Записываем подпись
            dos.write(signatureBytes);
        }
    }
    
    // Извлечение из подписанного файла
    private static File[] extractFromSignedFile(File signedFile) throws Exception {
        try (DataInputStream dis = new DataInputStream(
             new FileInputStream(signedFile))) {
            // Читаем размер файла
            long fileSize = dis.readLong();
            
            // Читаем файл
            byte[] fileBytes = new byte[(int) fileSize];
            dis.readFully(fileBytes);
            
            // Читаем размер подписи
            int signatureSize = dis.readInt();
            
            // Читаем подпись
            byte[] signatureBytes = new byte[signatureSize];
            dis.readFully(signatureBytes);
            
            // Сохраняем исходный файл
            File originalFile = new File(signedFile.getParent(), 
                "original_" + System.currentTimeMillis() + ".dat");
            Files.write(originalFile.toPath(), fileBytes);
            
            // Сохраняем подпись
            File signatureFile = new File(signedFile.getParent(),
                "signature_" + System.currentTimeMillis() + ".sig");
            try (ObjectOutputStream oos = new ObjectOutputStream(
                 new FileOutputStream(signatureFile))) {
                oos.writeObject(signatureBytes);
            }
            
            return new File[]{originalFile, signatureFile};
        }
    }
    
    // Режим 1: Подпись файла (исправлен)
    public static void signFile(File inputFile, File privateKeyFile, 
                                File signatureFile, File outputFile) throws Exception {
        
        // 1. Загружаем закрытый ключ
        RSAImplementation.RSAPrivateKey privateKey = loadPrivateKey(privateKeyFile);
        
        // 2. Вычисляем хеш файла
        byte[] hash = calculateSHA256(inputFile);
        BigInteger hashInt = bytesToBigInteger(hash);
        
        // 3. Создаем подпись
        BigInteger signature = hashInt.modPow(privateKey.d, privateKey.n);
        
        // 4. Сохраняем подпись в файл
        saveSignature(signature, signatureFile);
        
        // 5. Создаем подписанный файл (исходный + подпись)
        createSignedFile(inputFile, signature, outputFile);
        
        System.out.println("Файл успешно подписан:");
        System.out.println("- Подпись сохранена в: " + signatureFile.getAbsolutePath());
        System.out.println("- Подписанный файл: " + outputFile.getAbsolutePath());
    }
    
    // Режим 2: Проверка подписи (исправлен)
    public static boolean verifyFile(File signedFile, File publicKeyFile) throws Exception {
        
        // 1. Загружаем открытый ключ
        RSAImplementation.RSAPublicKey publicKey = loadPublicKey(publicKeyFile);
        
        // 2. Извлекаем исходный файл и подпись
        File[] parts = extractFromSignedFile(signedFile);
        File originalFile = parts[0];
        File signatureFile = parts[1];
        
        // 3. Загружаем подпись
        BigInteger signature = loadSignature(signatureFile);
        
        // 4. Вычисляем хеш исходного файла
        byte[] hash = calculateSHA256(originalFile);
        BigInteger hashInt = bytesToBigInteger(hash);
        
        // 5. Проверяем подпись
        BigInteger recovered = signature.modPow(publicKey.e, publicKey.n);
        
        boolean isValid = hashInt.equals(recovered);
        
        if (isValid) {
            System.out.println("✓ Подпись верна");
            System.out.println("Исходный файл восстановлен: " + originalFile.getAbsolutePath());
        } else {
            System.out.println("✗ Подпись недействительна");
            System.out.println("Файл мог быть изменен!");
        }
        
        return isValid;
    }
    
    // Режим 3: Генерация ключей (исправлен)
    public static void generateKeyPair(File publicKeyFile, File privateKeyFile) throws Exception {
        RSAImplementation rsa = new RSAImplementation();
        rsa.generateKeys();
        
        RSAImplementation.RSAKeyPair keyPair = rsa.getKeyPair();
        
        // Сохраняем открытый ключ
        try (ObjectOutputStream oos = new ObjectOutputStream(
             new FileOutputStream(publicKeyFile))) {
            oos.writeObject(keyPair.publicKey.n.toByteArray());
            oos.writeObject(keyPair.publicKey.e.toByteArray());
        }
        
        // Сохраняем закрытый ключ
        try (ObjectOutputStream oos = new ObjectOutputStream(
             new FileOutputStream(privateKeyFile))) {
            oos.writeObject(keyPair.privateKey.n.toByteArray());
            oos.writeObject(keyPair.privateKey.d.toByteArray());
        }
        
        System.out.println("Ключи успешно сгенерированы:");
        System.out.println("- Публичный ключ: " + publicKeyFile.getAbsolutePath());
        System.out.println("- Приватный ключ: " + privateKeyFile.getAbsolutePath());
    }
}