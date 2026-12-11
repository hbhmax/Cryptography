package primitive;

public class PrimitiveRootBruteForce {

    public long order(long g, long n) {
        long current = g % n;
        long k = 1;
        while (current != 1 % n) {
            current = current * g % n;
            k++;
            if (k > n) {
                return -1;
            }
        }
        return k;
    }

    public long[] findAllByDefinition(long n) {
        long phi = 0;
        for (long k = 1; k <= n; k++) {
            if (SmallNumberTheory.gcd(k, n) == 1) {
                phi++;
            }
        }
        long[] buffer = new long[(int) n];
        int count = 0;
        for (long g = 1; g < n; g++) {
            if (SmallNumberTheory.gcd(g, n) == 1 && order(g, n) == phi) {
                buffer[count] = g;
                count++;
            }
        }
        long[] roots = new long[count];
        System.arraycopy(buffer, 0, roots, 0, count);
        return roots;
    }
}
