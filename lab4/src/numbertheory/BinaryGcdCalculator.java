package numbertheory;

import java.math.BigInteger;

public class BinaryGcdCalculator implements GcdCalculator {

    public BigInteger gcd(BigInteger a, BigInteger b) {
        BigInteger x = a.abs();
        BigInteger y = b.abs();

        if (x.equals(BigInteger.ZERO)) {
            return y;
        }
        if (y.equals(BigInteger.ZERO)) {
            return x;
        }

        int shift = 0;
        while (isEven(x) && isEven(y)) {
            x = x.shiftRight(1);
            y = y.shiftRight(1);
            shift++;
        }
        while (isEven(x)) {
            x = x.shiftRight(1);
        }
        while (!y.equals(BigInteger.ZERO)) {
            while (isEven(y)) {
                y = y.shiftRight(1);
            }
            if (x.compareTo(y) > 0) {
                BigInteger temp = x;
                x = y;
                y = temp;
            }
            y = y.subtract(x);
        }
        return x.shiftLeft(shift);
    }

    private boolean isEven(BigInteger value) {
        return !value.testBit(0);
    }
}
