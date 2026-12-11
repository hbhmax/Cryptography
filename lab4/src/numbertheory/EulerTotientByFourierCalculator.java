package numbertheory;

import java.math.BigInteger;

public class EulerTotientByFourierCalculator implements EulerTotientCalculator {
    private GcdCalculator gcdCalculator;

    public EulerTotientByFourierCalculator(GcdCalculator gcdCalculator) {
        this.gcdCalculator = gcdCalculator;
    }

    public BigInteger calculate(BigInteger n) {
        double nValue = n.doubleValue();
        double sum = 0.0;
        for (BigInteger k = BigInteger.ONE; k.compareTo(n) <= 0; k = k.add(BigInteger.ONE)) {
            double gcdValue = gcdCalculator.gcd(k, n).doubleValue();
            double angle = 2.0 * Math.PI * k.doubleValue() / nValue;
            sum = sum + gcdValue * Math.cos(angle);
        }
        long rounded = Math.round(sum);
        return BigInteger.valueOf(rounded);
    }
}
