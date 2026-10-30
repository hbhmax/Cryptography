package numbertheory;

import java.math.BigInteger;

public class EuclidGcdCalculator implements GcdCalculator {

    public BigInteger gcd(BigInteger a, BigInteger b) {
        BigInteger x = a.abs();
        BigInteger y = b.abs();
        while (!y.equals(BigInteger.ZERO)) {
            BigInteger remainder = x.mod(y);
            x = y;
            y = remainder;
        }
        return x;
    }
}
