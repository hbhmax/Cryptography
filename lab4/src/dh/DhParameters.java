package dh;

import java.math.BigInteger;

public class DhParameters {
    public BigInteger p;
    public BigInteger q;
    public BigInteger g;

    public DhParameters(BigInteger p, BigInteger q, BigInteger g) {
        this.p = p;
        this.q = q;
        this.g = g;
    }
}
