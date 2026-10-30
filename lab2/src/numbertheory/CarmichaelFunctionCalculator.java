package numbertheory;

import java.math.BigInteger;
import java.util.List;

public class CarmichaelFunctionCalculator {
    private Factorizer factorizer;
    private GcdCalculator gcdCalculator;

    public CarmichaelFunctionCalculator(Factorizer factorizer, GcdCalculator gcdCalculator) {
        this.factorizer = factorizer;
        this.gcdCalculator = gcdCalculator;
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
            BigInteger lambda = lambdaOfPrimePower(prime, power);
            result = lcm(result, lambda);
        }
        return result;
    }

    private BigInteger lambdaOfPrimePower(BigInteger prime, int power) {
        if (prime.equals(BigInteger.valueOf(2))) {
            if (power == 1) {
                return BigInteger.ONE;
            }
            if (power == 2) {
                return BigInteger.valueOf(2);
            }
            return BigInteger.valueOf(2).pow(power - 2);
        }
        BigInteger primePowerMinusOne = prime.pow(power - 1);
        return primePowerMinusOne.multiply(prime.subtract(BigInteger.ONE));
    }

    private BigInteger lcm(BigInteger a, BigInteger b) {
        BigInteger gcdValue = gcdCalculator.gcd(a, b);
        return a.divide(gcdValue).multiply(b);
    }
}
