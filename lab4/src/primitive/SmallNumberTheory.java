package primitive;

import java.util.ArrayList;
import java.util.List;

public class SmallNumberTheory {

    public static long gcd(long a, long b) {
        while (b != 0) {
            long remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    public static long powMod(long base, long exponent, long modulus) {
        long result = 1 % modulus;
        long b = base % modulus;
        long e = exponent;
        while (e > 0) {
            if ((e & 1) == 1) {
                result = result * b % modulus;
            }
            b = b * b % modulus;
            e >>= 1;
        }
        return result;
    }

    public static List<long[]> factorize(long n) {
        List<long[]> factors = new ArrayList<>();
        long value = n;
        for (long d = 2; d * d <= value; d++) {
            if (value % d == 0) {
                long power = 0;
                while (value % d == 0) {
                    value /= d;
                    power++;
                }
                factors.add(new long[]{d, power});
            }
        }
        if (value > 1) {
            factors.add(new long[]{value, 1});
        }
        return factors;
    }

    public static List<Long> primeDivisors(long n) {
        List<Long> primes = new ArrayList<>();
        for (long[] factor : factorize(n)) {
            primes.add(factor[0]);
        }
        return primes;
    }

    public static long eulerPhi(long n) {
        long result = n;
        for (long[] factor : factorize(n)) {
            result = result / factor[0] * (factor[0] - 1);
        }
        return result;
    }
}
