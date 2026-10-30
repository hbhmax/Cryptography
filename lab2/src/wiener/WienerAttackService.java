package wiener;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class WienerAttackService {

    public WienerAttackResult attack(BigInteger e, BigInteger n) {
        List<BigInteger> quotients = continuedFractionQuotients(e, n);
        List<Convergent> convergents = convergentsFrom(quotients);

        for (Convergent convergent : convergents) {
            BigInteger k = convergent.numerator;
            BigInteger d = convergent.denominator;

            if (k.equals(BigInteger.ZERO)) {
                continue;
            }

            BigInteger numerator = e.multiply(d).subtract(BigInteger.ONE);
            if (!numerator.mod(k).equals(BigInteger.ZERO)) {
                continue;
            }
            BigInteger phi = numerator.divide(k);

            BigInteger sumPQ = n.subtract(phi).add(BigInteger.ONE);
            BigInteger discriminant = sumPQ.multiply(sumPQ).subtract(n.shiftLeft(2));
            if (discriminant.signum() < 0) {
                continue;
            }
            BigInteger root = integerSquareRoot(discriminant);
            if (!root.multiply(root).equals(discriminant)) {
                continue;
            }

            BigInteger p = sumPQ.add(root).shiftRight(1);
            BigInteger q = sumPQ.subtract(root).shiftRight(1);
            if (p.multiply(q).equals(n) && p.signum() > 0 && q.signum() > 0) {
                return new WienerAttackResult(true, d, phi, convergents);
            }
        }
        return new WienerAttackResult(false, null, null, convergents);
    }

    private List<BigInteger> continuedFractionQuotients(BigInteger numerator, BigInteger denominator) {
        List<BigInteger> quotients = new ArrayList<>();
        BigInteger a = numerator;
        BigInteger b = denominator;
        while (!b.equals(BigInteger.ZERO)) {
            BigInteger quotient = a.divide(b);
            quotients.add(quotient);
            BigInteger remainder = a.mod(b);
            a = b;
            b = remainder;
        }
        return quotients;
    }

    private List<Convergent> convergentsFrom(List<BigInteger> quotients) {
        List<Convergent> result = new ArrayList<>();
        BigInteger hPrevPrev = BigInteger.ZERO;
        BigInteger hPrev = BigInteger.ONE;
        BigInteger kPrevPrev = BigInteger.ONE;
        BigInteger kPrev = BigInteger.ZERO;

        for (BigInteger a : quotients) {
            BigInteger h = a.multiply(hPrev).add(hPrevPrev);
            BigInteger k = a.multiply(kPrev).add(kPrevPrev);
            result.add(new Convergent(h, k));

            hPrevPrev = hPrev;
            hPrev = h;
            kPrevPrev = kPrev;
            kPrev = k;
        }
        return result;
    }

    private BigInteger integerSquareRoot(BigInteger value) {
        if (value.signum() == 0) {
            return BigInteger.ZERO;
        }
        BigInteger x = BigInteger.ONE.shiftLeft((value.bitLength() + 1) / 2);
        while (true) {
            BigInteger y = x.add(value.divide(x)).shiftRight(1);
            if (y.compareTo(x) >= 0) {
                return x;
            }
            x = y;
        }
    }
}
