package numbertheory;

import java.math.BigInteger;

public class BinaryModularExponentiation implements ModularExponentiation {

    public BigInteger modPow(BigInteger base, BigInteger exponent, BigInteger modulus) {
        if (modulus.equals(BigInteger.ONE)) {
            return BigInteger.ZERO;
        }
        BigInteger result = BigInteger.ONE;
        BigInteger b = base.mod(modulus);
        BigInteger e = exponent;

        while (e.compareTo(BigInteger.ZERO) > 0) {
            if (e.testBit(0)) {
                result = result.multiply(b).mod(modulus);
            }
            b = b.multiply(b).mod(modulus);
            e = e.shiftRight(1);
        }
        return result;
    }
}
