package primitive;

import numbertheory.ModularExponentiation;

import java.math.BigInteger;
import java.util.List;

public class BigPrimitiveRoot {
    private ModularExponentiation modularExponentiation;

    public BigPrimitiveRoot(ModularExponentiation modularExponentiation) {
        this.modularExponentiation = modularExponentiation;
    }

    public boolean isPrimitiveRootOfPrime(BigInteger g, BigInteger p, List<BigInteger> primeDivisorsOfPMinusOne) {
        BigInteger value = g.mod(p);
        if (value.signum() == 0) {
            return false;
        }
        BigInteger phi = p.subtract(BigInteger.ONE);
        for (BigInteger prime : primeDivisorsOfPMinusOne) {
            BigInteger exponent = phi.divide(prime);
            if (modularExponentiation.modPow(value, exponent, p).equals(BigInteger.ONE)) {
                return false;
            }
        }
        return true;
    }
}
