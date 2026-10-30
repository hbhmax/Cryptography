package primality;

import numbertheory.GcdCalculator;
import numbertheory.ModularExponentiation;

import java.math.BigInteger;

public class FermatPrimalityTest extends AbstractPrimalityTest {
    private GcdCalculator gcdCalculator;
    private ModularExponentiation modularExponentiation;

    public FermatPrimalityTest(GcdCalculator gcdCalculator, ModularExponentiation modularExponentiation) {
        this.gcdCalculator = gcdCalculator;
        this.modularExponentiation = modularExponentiation;
    }

    protected boolean testOnce(BigInteger value, BigInteger witness) {
        if (!gcdCalculator.gcd(witness, value).equals(BigInteger.ONE)) {
            return false;
        }
        BigInteger result = modularExponentiation.modPow(witness, value.subtract(BigInteger.ONE), value);
        return result.equals(BigInteger.ONE);
    }

    protected double getErrorProbabilityPerRound() {
        return 0.5;
    }
}
