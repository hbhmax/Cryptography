package numbertheory;

import java.math.BigInteger;

public class LegendreSymbolCalculator {
    private ModularExponentiation modularExponentiation;

    public LegendreSymbolCalculator(ModularExponentiation modularExponentiation) {
        this.modularExponentiation = modularExponentiation;
    }

    public int legendreSymbol(BigInteger a, BigInteger p) {
        BigInteger value = a.mod(p);
        if (value.equals(BigInteger.ZERO)) {
            return 0;
        }
        BigInteger exponent = p.subtract(BigInteger.ONE).divide(BigInteger.valueOf(2));
        BigInteger result = modularExponentiation.modPow(value, exponent, p);
        if (result.equals(BigInteger.ONE)) {
            return 1;
        }
        return -1;
    }
}
