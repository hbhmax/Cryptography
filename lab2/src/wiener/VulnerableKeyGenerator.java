package wiener;

import numbertheory.BezoutResult;
import numbertheory.NumberTheoryService;
import primality.MillerRabinPrimalityTest;
import primality.PrimalityTest;
import rsa.RsaService;

import java.math.BigInteger;
import java.security.SecureRandom;

public class VulnerableKeyGenerator {
    private NumberTheoryService numberTheoryService = new NumberTheoryService();
    private PrimalityTest primalityTest = new MillerRabinPrimalityTest(numberTheoryService.getModularExponentiation());
    private SecureRandom random = new SecureRandom();
    private int primeBitLength;
    private double minProbability;
    private RsaService.PrivateKey lastPrivateKey;

    public VulnerableKeyGenerator(int primeBitLength, double minProbability) {
        this.primeBitLength = primeBitLength;
        this.minProbability = minProbability;
    }

    public RsaService.PublicKey generate() {
        BigInteger p = generatePrime();
        BigInteger q;
        do {
            q = generatePrime();
        } while (q.equals(p));

        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

        int smallBitLength = Math.max(primeBitLength / 4, 8);
        BigInteger d;
        while (true) {
            d = new BigInteger(smallBitLength, random).setBit(0);
            if (numberTheoryService.gcdEuclid(d, phi).equals(BigInteger.ONE)) {
                break;
            }
        }

        BigInteger e = modularInverse(d, phi);
        lastPrivateKey = new RsaService.PrivateKey(d, n);
        return new RsaService.PublicKey(e, n);
    }

    public RsaService.PrivateKey getLastPrivateKey() {
        return lastPrivateKey;
    }

    private BigInteger generatePrime() {
        while (true) {
            BigInteger candidate = new BigInteger(primeBitLength, random);
            candidate = candidate.setBit(primeBitLength - 1);
            candidate = candidate.setBit(0);
            if (primalityTest.isProbablyPrime(candidate, minProbability)) {
                return candidate;
            }
        }
    }

    private BigInteger modularInverse(BigInteger value, BigInteger modulus) {
        BezoutResult result = numberTheoryService.gcdExtended(value, modulus);
        BigInteger x = result.x.mod(modulus);
        if (x.signum() < 0) {
            x = x.add(modulus);
        }
        return x;
    }
}
