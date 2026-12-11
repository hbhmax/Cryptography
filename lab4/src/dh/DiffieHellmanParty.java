package dh;

import numbertheory.BinaryModularExponentiation;
import numbertheory.ModularExponentiation;

import java.math.BigInteger;
import java.security.SecureRandom;

public class DiffieHellmanParty {
    private DhParameters parameters;
    private ModularExponentiation modularExponentiation = new BinaryModularExponentiation();
    private BigInteger privateKey;
    private BigInteger publicKey;

    public DiffieHellmanParty(DhParameters parameters) {
        this.parameters = parameters;
        SecureRandom random = new SecureRandom();
        BigInteger range = parameters.p.subtract(BigInteger.valueOf(3));
        privateKey = new BigInteger(parameters.p.bitLength() + 64, random).mod(range).add(BigInteger.valueOf(2));
        publicKey = modularExponentiation.modPow(parameters.g, privateKey, parameters.p);
    }

    public BigInteger getPublicKey() {
        return publicKey;
    }

    public BigInteger computeSharedSecret(BigInteger otherPublicKey) {
        BigInteger p = parameters.p;
        if (otherPublicKey.compareTo(BigInteger.ONE) <= 0 || otherPublicKey.compareTo(p.subtract(BigInteger.ONE)) >= 0) {
            throw new IllegalArgumentException("Received public value is not in the range 2..p-2");
        }
        return modularExponentiation.modPow(otherPublicKey, privateKey, p);
    }
}
