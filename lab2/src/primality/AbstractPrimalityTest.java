package primality;

import java.math.BigInteger;
import java.security.SecureRandom;

public abstract class AbstractPrimalityTest implements PrimalityTest {
    private SecureRandom random = new SecureRandom();

    public boolean isProbablyPrime(BigInteger value, double minProbability) {
        if (minProbability < 0.5 || minProbability >= 1.0) {
            throw new IllegalArgumentException("minProbability must be in [0.5, 1)");
        }
        if (value.compareTo(BigInteger.valueOf(4)) < 0) {
            return value.equals(BigInteger.valueOf(2)) || value.equals(BigInteger.valueOf(3));
        }
        if (!value.testBit(0)) {
            return false;
        }

        int rounds = roundsNeeded(minProbability);
        for (int i = 0; i < rounds; i++) {
            BigInteger witness = randomWitness(value);
            if (!testOnce(value, witness)) {
                return false;
            }
        }
        return true;
    }

    private int roundsNeeded(double minProbability) {
        double errorAllowed = 1.0 - minProbability;
        double errorPerRound = getErrorProbabilityPerRound();
        double rounds = Math.log(errorAllowed) / Math.log(errorPerRound);
        int result = (int) Math.ceil(rounds);
        if (result < 1) {
            result = 1;
        }
        return result;
    }

    private BigInteger randomWitness(BigInteger value) {
        BigInteger upperBound = value.subtract(BigInteger.valueOf(3));
        BigInteger candidate;
        do {
            candidate = new BigInteger(value.bitLength(), random).mod(upperBound).add(BigInteger.valueOf(2));
        } while (candidate.compareTo(BigInteger.valueOf(2)) < 0 || candidate.compareTo(value.subtract(BigInteger.ONE)) >= 0);
        return candidate;
    }

    protected abstract boolean testOnce(BigInteger value, BigInteger witness);

    protected abstract double getErrorProbabilityPerRound();
}
