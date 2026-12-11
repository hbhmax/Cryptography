package dh;

import numbertheory.NumberTheoryService;
import primality.MillerRabinPrimalityTest;
import primality.PrimalityTest;
import primitive.BigPrimitiveRoot;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class DhParameterValidator {
    private static final double MIN_PROBABILITY = 0.999999;
    private NumberTheoryService numberTheoryService = new NumberTheoryService();
    private PrimalityTest primalityTest = new MillerRabinPrimalityTest(numberTheoryService.getModularExponentiation());
    private BigPrimitiveRoot primitiveRoot = new BigPrimitiveRoot(numberTheoryService.getModularExponentiation());

    public boolean isValid(DhParameters parameters) {
        BigInteger p = parameters.p;
        if (p.bitLength() < 16 || !p.testBit(0)) {
            return false;
        }
        BigInteger q = p.subtract(BigInteger.ONE).shiftRight(1);
        if (!q.equals(parameters.q)) {
            return false;
        }
        if (!primalityTest.isProbablyPrime(p, MIN_PROBABILITY)) {
            return false;
        }
        if (!primalityTest.isProbablyPrime(q, MIN_PROBABILITY)) {
            return false;
        }
        BigInteger g = parameters.g;
        if (g.compareTo(BigInteger.valueOf(2)) < 0 || g.compareTo(p.subtract(BigInteger.valueOf(2))) > 0) {
            return false;
        }
        List<BigInteger> divisors = new ArrayList<>();
        divisors.add(BigInteger.valueOf(2));
        divisors.add(q);
        return primitiveRoot.isPrimitiveRootOfPrime(g, p, divisors);
    }
}
