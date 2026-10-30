package numbertheory;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Factorizer {

    public List<BigInteger[]> factorize(BigInteger n) {
        List<BigInteger[]> factors = new ArrayList<>();
        BigInteger value = n;
        BigInteger divisor = BigInteger.valueOf(2);

        while (divisor.multiply(divisor).compareTo(value) <= 0) {
            int power = 0;
            while (value.mod(divisor).equals(BigInteger.ZERO)) {
                value = value.divide(divisor);
                power++;
            }
            if (power > 0) {
                factors.add(new BigInteger[]{divisor, BigInteger.valueOf(power)});
            }
            divisor = divisor.add(BigInteger.ONE);
        }
        if (value.compareTo(BigInteger.ONE) > 0) {
            factors.add(new BigInteger[]{value, BigInteger.ONE});
        }
        return factors;
    }
}
