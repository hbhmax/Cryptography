package galois;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class GaloisFieldService {
    private PolynomialFactorizer polynomialFactorizer = new PolynomialFactorizer();

    public byte add(byte a, byte b) {
        return (byte) (a ^ b);
    }

    public byte multiply(byte a, byte b, byte modulus) {
        checkModulus(modulus);
        return (byte) multiplyUnchecked(a & 0xFF, b & 0xFF, modulus & 0xFF);
    }

    public byte inverse(byte a, byte modulus) {
        checkModulus(modulus);
        if (a == 0) {
            throw new ArithmeticException("Zero has no inverse element");
        }
        int m = modulus & 0xFF;
        int result = 1;
        int base = a & 0xFF;
        int power = 254;
        while (power > 0) {
            if ((power & 1) != 0) {
                result = multiplyUnchecked(result, base, m);
            }
            base = multiplyUnchecked(base, base, m);
            power >>= 1;
        }
        return (byte) result;
    }

    public boolean isIrreducible(byte modulus) {
        int polynomial = 0x100 | (modulus & 0xFF);
        for (int divisor = 2; divisor < 32; divisor++) {
            if (remainder(polynomial, divisor) == 0) {
                return false;
            }
        }
        return true;
    }

    public List<Byte> findAllIrreducible() {
        List<Byte> result = new ArrayList<>();
        for (int low = 0; low < 256; low++) {
            if (isIrreducible((byte) low)) {
                result.add((byte) low);
            }
        }
        return result;
    }

    public List<BigInteger> factorize(BigInteger polynomial) {
        return polynomialFactorizer.factorize(polynomial);
    }

    private void checkModulus(byte modulus) {
        if (!isIrreducible(modulus)) {
            throw new ReduciblePolynomialException("Polynomial " + PolynomialFormatter.modulusToText(modulus) + " is reducible over GF(2)");
        }
    }

    private int multiplyUnchecked(int a, int b, int modulus) {
        int result = 0;
        int x = a;
        int y = b;
        while (y != 0) {
            if ((y & 1) != 0) {
                result ^= x;
            }
            y >>= 1;
            x <<= 1;
            if ((x & 0x100) != 0) {
                x ^= 0x100 | modulus;
            }
        }
        return result;
    }

    private int remainder(int dividend, int divisor) {
        int divisorDegree = 31 - Integer.numberOfLeadingZeros(divisor);
        int value = dividend;
        while (value != 0) {
            int valueDegree = 31 - Integer.numberOfLeadingZeros(value);
            if (valueDegree < divisorDegree) {
                break;
            }
            value ^= divisor << (valueDegree - divisorDegree);
        }
        return value;
    }
}
