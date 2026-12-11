package numbertheory;

import java.math.BigInteger;

public class EulerTotientByDefinitionCalculator implements EulerTotientCalculator {
    private GcdCalculator gcdCalculator;

    public EulerTotientByDefinitionCalculator(GcdCalculator gcdCalculator) {
        this.gcdCalculator = gcdCalculator;
    }

    public BigInteger calculate(BigInteger n) {
        BigInteger count = BigInteger.ZERO;
        for (BigInteger k = BigInteger.ONE; k.compareTo(n) <= 0; k = k.add(BigInteger.ONE)) {
            if (gcdCalculator.gcd(k, n).equals(BigInteger.ONE)) {
                count = count.add(BigInteger.ONE);
            }
        }
        return count;
    }
}
