package galois;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class PolynomialFactorizer {

    public List<BigInteger> factorize(BigInteger polynomial) {
        if (polynomial.signum() <= 0) {
            throw new IllegalArgumentException("Polynomial must be non-zero");
        }
        List<BigInteger> factors = new ArrayList<>();
        BigInteger remaining = polynomial;
        BigInteger candidate = BigInteger.valueOf(2);

        while (degree(candidate) * 2 <= degree(remaining)) {
            BigInteger[] result = divide(remaining, candidate);
            if (result[1].signum() == 0) {
                factors.add(candidate);
                remaining = result[0];
            } else {
                candidate = candidate.add(BigInteger.ONE);
            }
        }
        if (degree(remaining) >= 1) {
            factors.add(remaining);
        }
        return factors;
    }

    private int degree(BigInteger polynomial) {
        return polynomial.bitLength() - 1;
    }

    private BigInteger[] divide(BigInteger dividend, BigInteger divisor) {
        BigInteger quotient = BigInteger.ZERO;
        BigInteger remainder = dividend;
        int divisorDegree = degree(divisor);

        while (remainder.signum() != 0 && degree(remainder) >= divisorDegree) {
            int shift = degree(remainder) - divisorDegree;
            remainder = remainder.xor(divisor.shiftLeft(shift));
            quotient = quotient.setBit(shift);
        }
        return new BigInteger[]{quotient, remainder};
    }
}
