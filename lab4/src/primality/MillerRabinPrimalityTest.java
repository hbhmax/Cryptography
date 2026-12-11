package primality;

import numbertheory.ModularExponentiation;

import java.math.BigInteger;

public class MillerRabinPrimalityTest extends AbstractPrimalityTest {
    private ModularExponentiation modularExponentiation;

    public MillerRabinPrimalityTest(ModularExponentiation modularExponentiation) {
        this.modularExponentiation = modularExponentiation;
    }

    protected boolean testOnce(BigInteger value, BigInteger witness) {
        BigInteger valueMinusOne = value.subtract(BigInteger.ONE);
        int s = 0;
        BigInteger d = valueMinusOne;
        while (!d.testBit(0)) {
            d = d.shiftRight(1);
            s++;
        }

        BigInteger x = modularExponentiation.modPow(witness, d, value);
        if (x.equals(BigInteger.ONE) || x.equals(valueMinusOne)) {
            return true;
        }

        for (int i = 0; i < s - 1; i++) {
            x = x.multiply(x).mod(value);
            if (x.equals(valueMinusOne)) {
                return true;
            }
        }
        return false;
    }

    protected double getErrorProbabilityPerRound() {
        return 0.25;
    }
}
