import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Random;

public class RSAImplementation {
    private BigInteger n;      // модуль
    private BigInteger e;      // открытая экспонента
    private BigInteger d;      // закрытая экспонента
    private int bitLength = 2048;
    
    // Генерация ключей
    public void generateKeys() {
        // Генерация двух больших простых чисел
        PrimeGenerator primeGen = new PrimeGenerator();
        BigInteger p = primeGen.generatePrime(bitLength / 2);
        BigInteger q = primeGen.generatePrime(bitLength / 2);
        
        // Вычисление модуля
        n = p.multiply(q);
        
        // Вычисление функции Эйлера
        BigInteger phi = p.subtract(BigInteger.ONE)
                         .multiply(q.subtract(BigInteger.ONE));
        
        // Выбор открытой экспоненты (обычно 65537)
        e = new BigInteger("65537");
        
        // Проверка, что e взаимно просто с phi
        while (!phi.gcd(e).equals(BigInteger.ONE)) {
            e = e.add(BigInteger.ONE);
        }
        
        // Вычисление секретной экспоненты
        d = e.modInverse(phi);
    }
    
    // Быстрое возведение в степень по модулю
    public BigInteger modPow(BigInteger base, BigInteger exponent, BigInteger modulus) {
        return base.modPow(exponent, modulus);
    }
    
    // Шифрование
    public BigInteger encrypt(BigInteger message) {
        return modPow(message, e, n);
    }
    
    // Дешифрование
    public BigInteger decrypt(BigInteger ciphertext) {
        return modPow(ciphertext, d, n);
    }
    
    // Подпись (шифрование хеша секретным ключом)
    public BigInteger sign(BigInteger hash) {
        return modPow(hash, d, n);
    }
    
    // Проверка подписи (дешифрование открытым ключом)
    public boolean verify(BigInteger hash, BigInteger signature) {
        BigInteger recovered = modPow(signature, e, n);
        return hash.equals(recovered);
    }
    
    // Геттеры для ключей
    public RSAKeyPair getKeyPair() {
        return new RSAKeyPair(
            new RSAPublicKey(n, e),
            new RSAPrivateKey(n, d)
        );
    }
    
    // Классы для хранения ключей
    public static class RSAPublicKey {
        public final BigInteger n;
        public final BigInteger e;
        
        public RSAPublicKey(BigInteger n, BigInteger e) {
            this.n = n;
            this.e = e;
        }
    }
    
    public static class RSAPrivateKey {
        public final BigInteger n;
        public final BigInteger d;
        
        public RSAPrivateKey(BigInteger n, BigInteger d) {
            this.n = n;
            this.d = d;
        }
    }
    
    public static class RSAKeyPair {
        public final RSAPublicKey publicKey;
        public final RSAPrivateKey privateKey;
        
        public RSAKeyPair(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }
    }
}