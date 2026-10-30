package primality;

import java.math.BigInteger;

public interface PrimalityTest {
    boolean isProbablyPrime(BigInteger value, double minProbability);
}
