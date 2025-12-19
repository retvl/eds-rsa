package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import crypto.KeyManager;

public class Server {
    private static final int PORT = 8080;
    private ServerSocket serverSocket;
    private KeyManager keyManager;
    private boolean running;
    
    public Server() {
        this.keyManager = new KeyManager();
        this.running = true;
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("=== SERVER EDS-RSA ===");
            System.out.println("Server started on port " + PORT);
            System.out.println("Public key ready");
            System.out.println("======================");
            System.out.println("Waiting for connections...");
            
            while (running) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
    
    private class ClientHandler extends Thread {
        private Socket socket;
        
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }
        
        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {
                
                String request = in.readLine();
                if (request != null) {
                    System.out.println("Received: " + request.substring(0, Math.min(100, request.length())));
                    String response = processRequest(request);
                    out.println(response);
                }
            } catch (Exception e) {
                System.err.println("Processing error: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException e) {}
            }
        }
        
        private String processRequest(String request) {
            try {
                if (request.contains("GET_PUBLIC_KEY")) {
                    return "{\"status\":\"SUCCESS\",\"publicKey\":\"" + keyManager.getPublicKeyAsString() + "\"}";
                }
                else if (request.contains("VERIFY_SIGNATURE")) {
                    String message = extractValue(request, "message");
                    String signature = extractValue(request, "signature");
                    String publicKey = extractValue(request, "publicKey");
                    
                    PublicKey clientPublicKey = keyManager.getPublicKeyFromString(publicKey);
                    boolean isValid = keyManager.verifySignature(message, signature, clientPublicKey);
                    
                    return String.format("{\"status\":\"SUCCESS\",\"verified\":%s,\"message\":\"%s\"}",
                        isValid, isValid ? "Signature valid" : "Signature invalid");
                }
                else if (request.contains("GENERATE_RANDOM_MESSAGE")) {
                    String randomMessage = "RANDOM_" + System.currentTimeMillis() + "_" + 
                                         UUID.randomUUID().toString().substring(0, 8);
                    String signature = keyManager.signMessage(randomMessage);
                    
                    return String.format("{\"status\":\"SUCCESS\",\"message\":\"%s\",\"signature\":\"%s\",\"publicKey\":\"%s\"}",
                        randomMessage, signature, keyManager.getPublicKeyAsString());
                }
                else {
                    return "{\"status\":\"ERROR\",\"message\":\"Unknown command\"}";
                }
            } catch (Exception e) {
                return "{\"status\":\"ERROR\",\"message\":\"" + e.getMessage().replace("\"", "'") + "\"}";
            }
        }
        
        private String extractValue(String json, String key) {
            String search = "\"" + key + "\":\"";
            int start = json.indexOf(search);
            if (start == -1) return "";
            start += search.length();
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        }
    }
    
    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            System.err.println("Stop error: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        // Установка кодировки
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
        } catch (Exception e) {}
        
        Server server = new Server();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nStopping server...");
            server.stopServer();
        }));
        server.start();
    }
}