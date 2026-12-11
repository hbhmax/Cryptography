package primitive;

import java.util.List;

public class PrimitiveRootService {
    public static final long MAX_MODULUS = 3000000000L;
    public static final long MAX_MODULUS_FOR_ALL_ROOTS = 10000000L;

    public boolean hasPrimitiveRoots(long n) {
        checkModulus(n);
        if (n == 2 || n == 4) {
            return true;
        }
        List<long[]> factors = SmallNumberTheory.factorize(n);
        if (factors.size() == 1) {
            return factors.get(0)[0] != 2;
        }
        if (factors.size() == 2) {
            long[] first = factors.get(0);
            return first[0] == 2 && first[1] == 1;
        }
        return false;
    }

    public long eulerPhi(long n) {
        if (n < 1 || n > MAX_MODULUS) {
            throw new IllegalArgumentException("n must be between 1 and " + MAX_MODULUS);
        }
        return SmallNumberTheory.eulerPhi(n);
    }

    public boolean isPrimitiveRoot(long g, long n) {
        if (!hasPrimitiveRoots(n)) {
            return false;
        }
        long phi = SmallNumberTheory.eulerPhi(n);
        List<Long> primes = SmallNumberTheory.primeDivisors(phi);
        return checkCriterion(g, n, phi, primes);
    }

    public long findSmallest(long n) {
        if (!hasPrimitiveRoots(n)) {
            return -1;
        }
        long phi = SmallNumberTheory.eulerPhi(n);
        List<Long> primes = SmallNumberTheory.primeDivisors(phi);
        for (long g = 1; g < n; g++) {
            if (checkCriterion(g, n, phi, primes)) {
                return g;
            }
        }
        return -1;
    }

    public long[] findAll(long n) {
        if (n > MAX_MODULUS_FOR_ALL_ROOTS) {
            throw new IllegalArgumentException("Listing all roots is supported for n up to " + MAX_MODULUS_FOR_ALL_ROOTS);
        }
        long g = findSmallest(n);
        if (g < 0) {
            return new long[0];
        }
        long phi = SmallNumberTheory.eulerPhi(n);
        List<Long> primes = SmallNumberTheory.primeDivisors(phi);

        boolean[] notCoprime = new boolean[(int) phi + 1];
        for (long prime : primes) {
            for (long i = prime; i <= phi; i += prime) {
                notCoprime[(int) i] = true;
            }
        }

        boolean[] isRoot = new boolean[(int) n];
        int count = 0;
        long current = 1;
        for (int i = 1; i <= phi; i++) {
            current = current * g % n;
            if (!notCoprime[i] && !isRoot[(int) current]) {
                isRoot[(int) current] = true;
                count++;
            }
        }

        long[] roots = new long[count];
        int index = 0;
        for (int x = 1; x < n; x++) {
            if (isRoot[x]) {
                roots[index] = x;
                index++;
            }
        }
        return roots;
    }

    private boolean checkCriterion(long g, long n, long phi, List<Long> primes) {
        long value = g % n;
        if (value < 0) {
            value += n;
        }
        if (SmallNumberTheory.gcd(value, n) != 1) {
            return false;
        }
        for (long prime : primes) {
            if (SmallNumberTheory.powMod(value, phi / prime, n) == 1) {
                return false;
            }
        }
        return true;
    }

    private void checkModulus(long n) {
        if (n < 2) {
            throw new IllegalArgumentException("n must be at least 2");
        }
        if (n > MAX_MODULUS) {
            throw new IllegalArgumentException("n must not exceed " + MAX_MODULUS);
        }
    }
}
