package numbertheory;

import java.math.BigInteger;

public class ExtendedEuclidGcdCalculator implements ExtendedGcdCalculator {

    public BezoutResult extendedGcd(BigInteger a, BigInteger b) {
        BigInteger oldR = a;
        BigInteger r = b;
        BigInteger oldS = BigInteger.ONE;
        BigInteger s = BigInteger.ZERO;
        BigInteger oldT = BigInteger.ZERO;
        BigInteger t = BigInteger.ONE;

        while (!r.equals(BigInteger.ZERO)) {
            BigInteger quotient = oldR.divide(r);

            BigInteger tempR = oldR.subtract(quotient.multiply(r));
            oldR = r;
            r = tempR;

            BigInteger tempS = oldS.subtract(quotient.multiply(s));
            oldS = s;
            s = tempS;

            BigInteger tempT = oldT.subtract(quotient.multiply(t));
            oldT = t;
            t = tempT;
        }
        return new BezoutResult(oldR, oldS, oldT);
    }
}
