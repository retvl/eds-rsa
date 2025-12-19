package tests;

import crypto.KeyManager;

public class EnglishCryptoTest {
    
    public static void main(String[] args) {
        System.out.println("=== RSA + SHA256 CRYPTOGRAPHY TEST ===");
        System.out.println();
        
        int passed = 0;
        int failed = 0;
        
        try {
            System.out.println("Test 1: Key generation...");
            testKeyGeneration();
            System.out.println("PASS Test 1");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL Test 1: " + e.getMessage());
            failed++;
        }
        
        try {
            System.out.println("\nTest 2: Signature creation and verification...");
            testSignatureAndVerification();
            System.out.println("PASS Test 2");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL Test 2: " + e.getMessage());
            failed++;
        }
        
        try {
            System.out.println("\nTest 3: Key serialization...");
            testKeySerialization();
            System.out.println("PASS Test 3");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL Test 3: " + e.getMessage());
            failed++;
        }
        
        try {
            System.out.println("\nTest 4: Different keys test...");
            testDifferentKeys();
            System.out.println("PASS Test 4");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL Test 4: " + e.getMessage());
            failed++;
        }
        
        System.out.println("\n==================================");
        System.out.println("RESULTS:");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("TOTAL: " + (passed + failed));
        
        if (failed == 0) {
            System.out.println("\nALL TESTS PASSED SUCCESSFULLY!");
        } else {
            System.out.println("\nSOME TESTS FAILED!");
        }
    }
    
    private static void testKeyGeneration() throws Exception {
        KeyManager km = new KeyManager();
        
        if (km.getPublicKey() == null) {
            throw new Exception("Public key is null");
        }
        if (km.getPrivateKey() == null) {
            throw new Exception("Private key is null");
        }
        if (km.getPublicKeyAsString() == null || km.getPublicKeyAsString().isEmpty()) {
            throw new Exception("Public key (string) is null or empty");
        }
        if (km.getPrivateKeyAsString() == null || km.getPrivateKeyAsString().isEmpty()) {
            throw new Exception("Private key (string) is null or empty");
        }
    }
    
    private static void testSignatureAndVerification() throws Exception {
        KeyManager km = new KeyManager();
        String message = "Test message for signature";
        
        // Create signature
        String signature = km.signMessage(message);
        if (signature == null || signature.isEmpty()) {
            throw new Exception("Signature is null or empty");
        }
        
        // Verify signature
        boolean isValid = km.verifySignature(message, signature, km.getPublicKey());
        if (!isValid) {
            throw new Exception("Signature verification failed");
        }
        
        // Check with wrong message
        boolean isInvalid = km.verifySignature("Wrong message", signature, km.getPublicKey());
        if (isInvalid) {
            throw new Exception("Signature passed with wrong message");
        }
    }
    
    private static void testKeySerialization() throws Exception {
        KeyManager km1 = new KeyManager();
        String publicKeyStr = km1.getPublicKeyAsString();
        String privateKeyStr = km1.getPrivateKeyAsString();
        
        // Load keys from strings
        var loadedPublicKey = km1.getPublicKeyFromString(publicKeyStr);
        var loadedPrivateKey = km1.getPrivateKeyFromString(privateKeyStr);
        
        // Test loaded public key
        String message = "Test message";
        String signature = km1.signMessage(message);
        boolean isValid = km1.verifySignature(message, signature, loadedPublicKey);
        
        if (!isValid) {
            throw new Exception("Loaded public key verification failed");
        }
    }
    
    private static void testDifferentKeys() throws Exception {
        KeyManager km1 = new KeyManager();
        KeyManager km2 = new KeyManager();
        
        String message = "Same message";
        
        String signature1 = km1.signMessage(message);
        String signature2 = km2.signMessage(message);
        
        // Signatures should be different
        if (signature1.equals(signature2)) {
            throw new Exception("Signatures from different keys are identical");
        }
        
        // Each signature should verify with its own key
        if (!km1.verifySignature(message, signature1, km1.getPublicKey())) {
            throw new Exception("Signature 1 failed with its own key");
        }
        if (!km2.verifySignature(message, signature2, km2.getPublicKey())) {
            throw new Exception("Signature 2 failed with its own key");
        }
        
        // Signatures should not verify with wrong keys
        if (km1.verifySignature(message, signature1, km2.getPublicKey())) {
            throw new Exception("Signature 1 verified with wrong key");
        }
        if (km2.verifySignature(message, signature2, km1.getPublicKey())) {
            throw new Exception("Signature 2 verified with wrong key");
        }
    }
}