package galois;

import java.math.BigInteger;

public class PolynomialFormatter {

    public static String toText(BigInteger polynomial) {
        if (polynomial.signum() == 0) {
            return "0";
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (int i = polynomial.bitLength() - 1; i >= 0; i--) {
            if (!polynomial.testBit(i)) {
                continue;
            }
            if (!first) {
                sb.append(" + ");
            }
            first = false;
            if (i == 0) {
                sb.append("1");
            } else if (i == 1) {
                sb.append("x");
            } else {
                sb.append("x^").append(i);
            }
        }
        return sb.toString();
    }

    public static String modulusToText(byte modulus) {
        return toText(BigInteger.valueOf(0x100 | (modulus & 0xFF)));
    }
}
