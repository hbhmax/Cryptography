package numbertheory;

import java.math.BigInteger;

public interface ExtendedGcdCalculator {
    BezoutResult extendedGcd(BigInteger a, BigInteger b);
}
