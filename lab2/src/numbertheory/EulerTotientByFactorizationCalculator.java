package numbertheory;

import java.math.BigInteger;
import java.util.List;

public class EulerTotientByFactorizationCalculator implements EulerTotientCalculator {
    private Factorizer factorizer;

    public EulerTotientByFactorizationCalculator(Factorizer factorizer) {
        this.factorizer = factorizer;
    }

    public BigInteger calculate(BigInteger n) {
        if (n.equals(BigInteger.ONE)) {
            return BigInteger.ONE;
        }
        List<BigInteger[]> factors = factorizer.factorize(n);
        BigInteger result = BigInteger.ONE;
        for (BigInteger[] factor : factors) {
            BigInteger prime = factor[0];
            int power = factor[1].intValue();
            BigInteger primePowerMinusOne = prime.pow(power - 1);
            result = result.multiply(primePowerMinusOne).multiply(prime.subtract(BigInteger.ONE));
        }
        return result;
    }
}
