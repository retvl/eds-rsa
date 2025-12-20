import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class CryptoService {
    private static CryptoService instance;
    private KeyPair currentKeyPair;
    
    private CryptoService() {}
    
    public static CryptoService getInstance() {
        if (instance == null) {
            instance = new CryptoService();
        }
        return instance;
    }
    
    public KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        currentKeyPair = keyGen.generateKeyPair();
        return currentKeyPair;
    }
    
    public byte[] sign(String data) throws Exception {
        if (currentKeyPair == null) {
            throw new IllegalStateException("Сначала сгенерируйте ключи");
        }
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(currentKeyPair.getPrivate());
        signature.update(data.getBytes("UTF-8"));
        return signature.sign();
    }
    
    public boolean verify(String data, byte[] signature, PublicKey publicKey) throws Exception {
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(publicKey);
        sig.update(data.getBytes("UTF-8"));
        return sig.verify(signature);
    }
    
    public PublicKey getPublicKey() {
        return currentKeyPair != null ? currentKeyPair.getPublic() : null;
    }
    
    public PrivateKey getPrivateKey() {
        return currentKeyPair != null ? currentKeyPair.getPrivate() : null;
    }
    
    public KeyPair getKeyPair() {
        return currentKeyPair;
    }
}