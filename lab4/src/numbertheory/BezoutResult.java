package numbertheory;

import java.math.BigInteger;

public class BezoutResult {
    public BigInteger gcd;
    public BigInteger x;
    public BigInteger y;

    public BezoutResult(BigInteger gcd, BigInteger x, BigInteger y) {
        this.gcd = gcd;
        this.x = x;
        this.y = y;
    }
}
