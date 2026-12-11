package dh;

import numbertheory.NumberTheoryService;
import primality.MillerRabinPrimalityTest;
import primality.PrimalityTest;
import primitive.BigPrimitiveRoot;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class DhParameterGenerator {
    private static final double MIN_PROBABILITY = 0.999999;
    private NumberTheoryService numberTheoryService = new NumberTheoryService();
    private PrimalityTest primalityTest = new MillerRabinPrimalityTest(numberTheoryService.getModularExponentiation());
    private BigPrimitiveRoot primitiveRoot = new BigPrimitiveRoot(numberTheoryService.getModularExponentiation());
    private SecureRandom random = new SecureRandom();
    private List<BigInteger> smallPrimes = makeSmallPrimes(2000);

    public DhParameters generate(int bits) {
        if (bits < 16) {
            throw new IllegalArgumentException("Prime must have at least 16 bits");
        }
        while (true) {
            BigInteger q = new BigInteger(bits - 1, random).setBit(bits - 2).setBit(0);
            BigInteger p = q.shiftLeft(1).add(BigInteger.ONE);
            if (hasSmallFactor(q) || hasSmallFactor(p)) {
                continue;
            }
            if (!primalityTest.isProbablyPrime(q, MIN_PROBABILITY)) {
                continue;
            }
            if (!primalityTest.isProbablyPrime(p, MIN_PROBABILITY)) {
                continue;
            }
            return new DhParameters(p, q, findPrimitiveRoot(p, q));
        }
    }

    private BigInteger findPrimitiveRoot(BigInteger p, BigInteger q) {
        List<BigInteger> divisors = new ArrayList<>();
        divisors.add(BigInteger.valueOf(2));
        divisors.add(q);
        long g = 2;
        while (true) {
            if (primitiveRoot.isPrimitiveRootOfPrime(BigInteger.valueOf(g), p, divisors)) {
                return BigInteger.valueOf(g);
            }
            g++;
        }
    }

    private boolean hasSmallFactor(BigInteger value) {
        for (BigInteger prime : smallPrimes) {
            if (value.mod(prime).signum() == 0) {
                return true;
            }
        }
        return false;
    }

    private List<BigInteger> makeSmallPrimes(int limit) {
        boolean[] composite = new boolean[limit + 1];
        List<BigInteger> primes = new ArrayList<>();
        for (int i = 3; i <= limit; i += 2) {
            if (!composite[i]) {
                primes.add(BigInteger.valueOf(i));
                for (int j = i * i; j <= limit; j += 2 * i) {
                    composite[j] = true;
                }
            }
        }
        return primes;
    }
}
