package numbertheory;

import java.math.BigInteger;

public interface ModularExponentiation {
    BigInteger modPow(BigInteger base, BigInteger exponent, BigInteger modulus);
}
