package numbertheory;

import java.math.BigInteger;

public class JacobiSymbolCalculator {

    public int jacobiSymbol(BigInteger a, BigInteger n) {
        if (n.signum() <= 0 || !n.testBit(0)) {
            throw new IllegalArgumentException("n must be a positive odd number");
        }
        BigInteger value = a.mod(n);
        BigInteger modulus = n;
        int result = 1;

        while (!value.equals(BigInteger.ZERO)) {
            while (!value.testBit(0)) {
                value = value.shiftRight(1);
                BigInteger mod8 = modulus.mod(BigInteger.valueOf(8));
                if (mod8.equals(BigInteger.valueOf(3)) || mod8.equals(BigInteger.valueOf(5))) {
                    result = -result;
                }
            }
            BigInteger temp = value;
            value = modulus;
            modulus = temp;

            if (value.mod(BigInteger.valueOf(4)).equals(BigInteger.valueOf(3))
                    && modulus.mod(BigInteger.valueOf(4)).equals(BigInteger.valueOf(3))) {
                result = -result;
            }
            value = value.mod(modulus);
        }
        if (modulus.equals(BigInteger.ONE)) {
            return result;
        }
        return 0;
    }
}
