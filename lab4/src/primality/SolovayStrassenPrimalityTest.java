package primality;

import numbertheory.JacobiSymbolCalculator;
import numbertheory.ModularExponentiation;

import java.math.BigInteger;

public class SolovayStrassenPrimalityTest extends AbstractPrimalityTest {
    private JacobiSymbolCalculator jacobiSymbolCalculator;
    private ModularExponentiation modularExponentiation;

    public SolovayStrassenPrimalityTest(JacobiSymbolCalculator jacobiSymbolCalculator, ModularExponentiation modularExponentiation) {
        this.jacobiSymbolCalculator = jacobiSymbolCalculator;
        this.modularExponentiation = modularExponentiation;
    }

    protected boolean testOnce(BigInteger value, BigInteger witness) {
        int jacobi = jacobiSymbolCalculator.jacobiSymbol(witness, value);
        if (jacobi == 0) {
            return false;
        }
        BigInteger exponent = value.subtract(BigInteger.ONE).divide(BigInteger.valueOf(2));
        BigInteger result = modularExponentiation.modPow(witness, exponent, value);

        BigInteger expected;
        if (jacobi == 1) {
            expected = BigInteger.ONE;
        } else {
            expected = value.subtract(BigInteger.ONE);
        }
        return result.equals(expected);
    }

    protected double getErrorProbabilityPerRound() {
        return 0.5;
    }
}
