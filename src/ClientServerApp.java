import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigInteger;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.security.MessageDigest;

public class ClientServerApp {
    
    // Серверная часть
    public static class SignatureServer {
        private int port;
        
        public SignatureServer(int port) {
            this.port = port;
        }
        
        public void start() throws IOException {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("Сервер запущен на порту " + port);
                
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    new Thread(() -> handleClient(clientSocket)).start();
                }
            }
        }
        
        private void handleClient(Socket clientSocket) {
            try (ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());
                 ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {
                
                // Получаем данные от клиента
                String fileName = (String) ois.readObject();
                byte[] fileData = (byte[]) ois.readObject();
                byte[] signature = (byte[]) ois.readObject();
                byte[] publicKeyData = (byte[]) ois.readObject();
                
                // Проверяем подпись
                boolean isValid = verifySignature(fileData, signature, publicKeyData);
                
                // Отправляем результат
                oos.writeObject(isValid);
                
                System.out.println("Проверка подписи для файла: " + fileName);
                System.out.println("Результат: " + (isValid ? "✓ ВАЛИДНА" : "✗ НЕВАЛИДНА"));
                
            } catch (Exception e) {
                System.err.println("Ошибка при обработке клиента: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        private boolean verifySignature(byte[] fileData, byte[] signature, 
                                        byte[] publicKeyData) throws Exception {
            try (ObjectInputStream ois = new ObjectInputStream(
                     new ByteArrayInputStream(publicKeyData))) {
                
                // Десериализуем открытый ключ (n и e)
                byte[] nBytes = (byte[]) ois.readObject();
                byte[] eBytes = (byte[]) ois.readObject();
                
                BigInteger n = new BigInteger(1, nBytes);
                BigInteger e = new BigInteger(1, eBytes);
                
                // Вычисляем хеш файла (SHA-256)
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hash = digest.digest(fileData);
                BigInteger hashInt = new BigInteger(1, hash);
                
                // Преобразуем подпись в BigInteger
                BigInteger signatureInt = new BigInteger(1, signature);
                
                // Проверяем подпись: signature^e mod n должно равняться хешу
                BigInteger recovered = signatureInt.modPow(e, n);
                
                return hashInt.equals(recovered);
            }
        }
    }
    
    // Клиентская часть
    public static class SignatureClient {
        private String host;
        private int port;
        
        public SignatureClient(String host, int port) {
            this.host = host;
            this.port = port;
        }
        
        public boolean sendForVerification(File file, File signatureFile, 
                                          File publicKeyFile) throws Exception {
            
            try (Socket socket = new Socket(host, port);
                 ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
                
                // Читаем файлы
                byte[] fileData = Files.readAllBytes(file.toPath());
                byte[] signature = Files.readAllBytes(signatureFile.toPath());
                byte[] publicKeyData = Files.readAllBytes(publicKeyFile.toPath());
                
                // Отправляем данные
                oos.writeObject(file.getName());
                oos.writeObject(fileData);
                oos.writeObject(signature);
                oos.writeObject(publicKeyData);
                oos.flush();
                
                // Получаем результат
                return (boolean) ois.readObject();
                
            }
        }
        
        // Альтернативный метод для проверки с использованием подписанного файла
        public boolean sendSignedFileForVerification(File signedFile, File publicKeyFile) 
                throws Exception {
            
            try (Socket socket = new Socket(host, port);
                 ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
                
                // Читаем подписанный файл и публичный ключ
                byte[] signedFileData = Files.readAllBytes(signedFile.toPath());
                byte[] publicKeyData = Files.readAllBytes(publicKeyFile.toPath());
                
                // Отправляем данные
                oos.writeObject(signedFile.getName());
                oos.writeObject(signedFileData);
                oos.writeObject(new byte[0]); // Пустая подпись (не используется)
                oos.writeObject(publicKeyData);
                oos.flush();
                
                // Получаем результат
                return (boolean) ois.readObject();
                
            }
        }
    }
    
    // Утилита для запуска сервера
    public static void startServer(int port) throws IOException {
        SignatureServer server = new SignatureServer(port);
        server.start();
    }
    
    // Утилита для запуска клиента
    public static boolean sendVerificationRequest(String host, int port, 
                                                 File file, File signatureFile, 
                                                 File publicKeyFile) throws Exception {
        SignatureClient client = new SignatureClient(host, port);
        return client.sendForVerification(file, signatureFile, publicKeyFile);
    }
    
    // Тестовый метод для проверки работы
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Использование:");
            System.out.println("  Сервер: java ClientServerApp server <порт>");
            System.out.println("  Клиент: java ClientServerApp client <хост> <порт> <файл> <подпись> <ключ>");
            return;
        }
        
        try {
            if ("server".equals(args[0])) {
                int port = args.length > 1 ? Integer.parseInt(args[1]) : 8888;
                startServer(port);
            } else if ("client".equals(args[1])) {
                String host = args[2];
                int port = Integer.parseInt(args[3]);
                File file = new File(args[4]);
                File signatureFile = new File(args[5]);
                File publicKeyFile = new File(args[6]);
                
                boolean result = sendVerificationRequest(host, port, file, signatureFile, publicKeyFile);
                System.out.println("Результат проверки: " + (result ? "✓ ПОДПИСЬ ВЕРНА" : "✗ ПОДПИСЬ НЕВЕРНА"));
            }
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}