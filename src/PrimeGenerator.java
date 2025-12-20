import java.math.BigInteger;
import java.security.SecureRandom;

public class PrimeGenerator {
    private SecureRandom random = new SecureRandom();
    
    // Генерация простого числа заданной битовой длины
    public BigInteger generatePrime(int bitLength) {
        while (true) {
            // Генерация случайного числа
            BigInteger candidate = new BigInteger(bitLength, random);
            
            // Убедимся, что число нечетное
            if (!candidate.testBit(0)) {
                candidate = candidate.setBit(0);
            }
            
            // Проверка на простоту (тест Миллера-Рабина)
            if (isProbablePrime(candidate, 100)) {
                return candidate;
            }
        }
    }
    
    // Тест Миллера-Рабина
    private boolean isProbablePrime(BigInteger n, int certainty) {
        if (n.compareTo(BigInteger.ONE) <= 0) {
            return false;
        }
        if (n.compareTo(BigInteger.valueOf(3)) <= 0) {
            return true;
        }
        if (!n.testBit(0)) { // четное число
            return false;
        }
        
        // Записываем n-1 = d * 2^s
        BigInteger d = n.subtract(BigInteger.ONE);
        int s = 0;
        while (!d.testBit(0)) {
            d = d.shiftRight(1);
            s++;
        }
        
        // Тестируем certainty раз
        for (int i = 0; i < certainty; i++) {
            // Выбираем случайное a от 2 до n-2
            BigInteger a;
            do {
                a = new BigInteger(n.bitLength(), random);
            } while (a.compareTo(BigInteger.ONE) <= 0 || 
                     a.compareTo(n.subtract(BigInteger.ONE)) >= 0);
            
            // Проверяем условие
            if (!millerRabinTest(n, a, d, s)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean millerRabinTest(BigInteger n, BigInteger a, 
                                    BigInteger d, int s) {
        // x = a^d mod n
        BigInteger x = a.modPow(d, n);
        
        if (x.equals(BigInteger.ONE) || x.equals(n.subtract(BigInteger.ONE))) {
            return true;
        }
        
        for (int i = 0; i < s - 1; i++) {
            x = x.modPow(BigInteger.valueOf(2), n);
            if (x.equals(BigInteger.ONE)) {
                return false;
            }
            if (x.equals(n.subtract(BigInteger.ONE))) {
                return true;
            }
        }
        
        return false;
    }
}