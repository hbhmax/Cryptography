package wiener;

import java.math.BigInteger;
import java.util.List;

public class WienerAttackResult {
    public boolean success;
    public BigInteger d;
    public BigInteger phi;
    public List<Convergent> convergents;

    public WienerAttackResult(boolean success, BigInteger d, BigInteger phi, List<Convergent> convergents) {
        this.success = success;
        this.d = d;
        this.phi = phi;
        this.convergents = convergents;
    }
}
