package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.security.PublicKey;
import java.util.Date;
import java.util.Scanner;

import crypto.KeyManager;

public class Client {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    private KeyManager clientKeyManager;
    
    public Client() {
        this.clientKeyManager = new KeyManager();
        System.out.println("Client initialized");
    }
    
    private String sendRequest(String request) throws IOException {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"))) {
            
            out.println(request);
            return in.readLine();
        }
    }
    
    private String extractValue(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) {
            search = "\"" + key + "\":";
            start = json.indexOf(search);
            if (start == -1) return "";
            start += search.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).trim();
        }
        start += search.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
    
    public void executeScenario1() {
        System.out.println("\n=== SCENARIO 1: Client signs message ===");
        
        try {
            // 1. Client signs message
            String message = "Important message from client " + new Date();
            System.out.println("1. Message: " + message);
            
            String signature = clientKeyManager.signMessage(message);
            System.out.println("2. Signature created");
            
            // 2. Send to server
            System.out.println("3. Sending to server for verification...");
            
            String request = String.format(
                "{\"action\":\"VERIFY_SIGNATURE\",\"message\":\"%s\",\"signature\":\"%s\",\"publicKey\":\"%s\"}",
                message, signature, clientKeyManager.getPublicKeyAsString()
            );
            
            String response = sendRequest(request);
            System.out.println("4. Server response: " + response);
            
            // 3. Check result
            String status = extractValue(response, "status");
            if ("SUCCESS".equals(status)) {
                String verified = extractValue(response, "verified");
                String msg = extractValue(response, "message");
                System.out.println("5. Result: " + ("true".equals(verified) ? "✓ SIGNATURE VALID" : "✗ SIGNATURE INVALID"));
                System.out.println("   Message: " + msg);
            } else {
                String error = extractValue(response, "message");
                System.out.println("✗ Server error: " + error);
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    public void executeScenario2() {
        System.out.println("\n=== SCENARIO 2: Verify server signature ===");
        
        try {
            // 1. Get server public key
            System.out.println("1. Requesting server public key...");
            String keyRequest = "{\"action\":\"GET_PUBLIC_KEY\"}";
            String keyResponse = sendRequest(keyRequest);
            String serverPublicKey = extractValue(keyResponse, "publicKey");
            System.out.println("2. Server key received");
            
            // 2. Request random signed message
            System.out.println("3. Requesting random signed message from server...");
            String randomRequest = "{\"action\":\"GENERATE_RANDOM_MESSAGE\"}";
            String randomResponse = sendRequest(randomRequest);
            
            String message = extractValue(randomResponse, "message");
            String signature = extractValue(randomResponse, "signature");
            
            System.out.println("4. Received message: " + message.substring(0, Math.min(40, message.length())) + "...");
            
            // 3. Verify signature
            System.out.println("5. Verifying server signature...");
            PublicKey pubKey = clientKeyManager.getPublicKeyFromString(serverPublicKey);
            boolean isValid = clientKeyManager.verifySignature(message, signature, pubKey);
            
            if (isValid) {
                System.out.println("✓ SERVER SIGNATURE VALID!");
                System.out.println("  Message is authentic and signed by server");
            } else {
                System.out.println("✗ SERVER SIGNATURE INVALID!");
                System.out.println("  Message may have been tampered with");
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void testConnection() {
        try {
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            socket.close();
            System.out.println("✓ Connection to server successful");
        } catch (IOException e) {
            System.out.println("✗ Cannot connect to server: " + e.getMessage());
            System.out.println("  Make sure server is running on " + SERVER_HOST + ":" + SERVER_PORT);
        }
    }
    
    public void start() {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        
        while (true) {
            System.out.println("\n=== CLIENT MENU ===");
            System.out.println("1 - Scenario 1 (sign and send)");
            System.out.println("2 - Scenario 2 (verify server signature)");
            System.out.println("3 - Test connection");
            System.out.println("0 - Exit");
            System.out.print("Choice: ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    executeScenario1();
                    break;
                case "2":
                    executeScenario2();
                    break;
                case "3":
                    testConnection();
                    break;
                case "0":
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }
    
    public static void main(String[] args) {
        // Установка кодировки
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
        } catch (Exception e) {}
        
        System.out.println("=== EDS-RSA CLIENT (RSA + SHA256) ===");
        Client client = new Client();
        client.testConnection();
        client.start();
    }
}