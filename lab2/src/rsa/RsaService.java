package rsa;

import numbertheory.NumberTheoryService;
import numbertheory.BezoutResult;
import primality.PrimalityTest;
import primality.FermatPrimalityTest;
import primality.SolovayStrassenPrimalityTest;
import primality.MillerRabinPrimalityTest;

import java.math.BigInteger;
import java.security.SecureRandom;

public class RsaService {

    public enum PrimalityTestType {
        FERMAT,
        SOLOVAY_STRASSEN,
        MILLER_RABIN
    }

    public static class PublicKey {
        public BigInteger e;
        public BigInteger n;

        public PublicKey(BigInteger e, BigInteger n) {
            this.e = e;
            this.n = n;
        }
    }

    public static class PrivateKey {
        public BigInteger d;
        public BigInteger n;

        public PrivateKey(BigInteger d, BigInteger n) {
            this.d = d;
            this.n = n;
        }
    }

    public static class KeyPair {
        public PublicKey publicKey;
        public PrivateKey privateKey;

        public KeyPair(PublicKey publicKey, PrivateKey privateKey) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }
    }

    public class KeyGenerator {
        private PrimalityTest primalityTest;
        private double minProbability;
        private int bitLength;
        private SecureRandom random = new SecureRandom();

        public KeyGenerator(PrimalityTestType testType, double minProbability, int bitLength) {
            this.primalityTest = createTest(testType);
            this.minProbability = minProbability;
            this.bitLength = bitLength;
        }

        private PrimalityTest createTest(PrimalityTestType testType) {
            if (testType == PrimalityTestType.FERMAT) {
                return new FermatPrimalityTest(numberTheoryService.getGcdCalculator(), numberTheoryService.getModularExponentiation());
            } else if (testType == PrimalityTestType.SOLOVAY_STRASSEN) {
                return new SolovayStrassenPrimalityTest(numberTheoryService.getJacobiSymbolCalculator(), numberTheoryService.getModularExponentiation());
            } else {
                return new MillerRabinPrimalityTest(numberTheoryService.getModularExponentiation());
            }
        }

        public KeyPair generate() {
            BigInteger p = generatePrime();
            BigInteger q;
            BigInteger minDistance = BigInteger.ONE.shiftLeft(Math.max(bitLength / 2 - 6, 1));
            while (true) {
                q = generatePrime();
                if (!q.equals(p) && p.subtract(q).abs().compareTo(minDistance) >= 0) {
                    break;
                }
            }

            BigInteger n = p.multiply(q);
            BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

            BigInteger e = BigInteger.valueOf(65537);
            while (!numberTheoryService.gcdEuclid(e, phi).equals(BigInteger.ONE)) {
                e = e.add(BigInteger.valueOf(2));
            }

            BigInteger d = modularInverse(e, phi);
            BigInteger minD = BigInteger.ONE.shiftLeft(bitLength / 2 + 10);
            while (d.compareTo(minD) < 0) {
                e = e.add(BigInteger.valueOf(2));
                while (!numberTheoryService.gcdEuclid(e, phi).equals(BigInteger.ONE)) {
                    e = e.add(BigInteger.valueOf(2));
                }
                d = modularInverse(e, phi);
            }

            return new KeyPair(new PublicKey(e, n), new PrivateKey(d, n));
        }

        private BigInteger generatePrime() {
            while (true) {
                BigInteger candidate = new BigInteger(bitLength, random);
                candidate = candidate.setBit(bitLength - 1);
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

    private NumberTheoryService numberTheoryService;
    private KeyGenerator keyGenerator;
    private KeyPair currentKeys;

    public RsaService(PrimalityTestType testType, double minProbability, int bitLength) {
        numberTheoryService = new NumberTheoryService();
        keyGenerator = new KeyGenerator(testType, minProbability, bitLength);
        currentKeys = keyGenerator.generate();
    }

    public KeyPair generateNewKeys() {
        currentKeys = keyGenerator.generate();
        return currentKeys;
    }

    public KeyPair getCurrentKeys() {
        return currentKeys;
    }

    public byte[] encrypt(byte[] data, PublicKey key) {
        int plainBlockSize = (key.n.bitLength() - 1) / 8;
        int cipherBlockSize = (key.n.bitLength() + 7) / 8;

        byte[] lengthPrefix = new byte[4];
        lengthPrefix[0] = (byte) (data.length >> 24);
        lengthPrefix[1] = (byte) (data.length >> 16);
        lengthPrefix[2] = (byte) (data.length >> 8);
        lengthPrefix[3] = (byte) data.length;

        byte[] full = new byte[4 + data.length];
        System.arraycopy(lengthPrefix, 0, full, 0, 4);
        System.arraycopy(data, 0, full, 4, data.length);

        int blockCount = (full.length + plainBlockSize - 1) / plainBlockSize;
        byte[] result = new byte[blockCount * cipherBlockSize];

        for (int i = 0; i < blockCount; i++) {
            int start = i * plainBlockSize;
            int end = Math.min(start + plainBlockSize, full.length);
            byte[] chunk = new byte[plainBlockSize];
            System.arraycopy(full, start, chunk, 0, end - start);

            BigInteger plainValue = new BigInteger(1, chunk);
            BigInteger cipherValue = numberTheoryService.modPow(plainValue, key.e, key.n);
            byte[] cipherBytes = toFixedSize(cipherValue, cipherBlockSize);
            System.arraycopy(cipherBytes, 0, result, i * cipherBlockSize, cipherBlockSize);
        }
        return result;
    }

    public byte[] decrypt(byte[] data, PrivateKey key) {
        int cipherBlockSize = (key.n.bitLength() + 7) / 8;
        int plainBlockSize = (key.n.bitLength() - 1) / 8;
        int blockCount = data.length / cipherBlockSize;

        byte[] full = new byte[blockCount * plainBlockSize];
        for (int i = 0; i < blockCount; i++) {
            byte[] cipherChunk = new byte[cipherBlockSize];
            System.arraycopy(data, i * cipherBlockSize, cipherChunk, 0, cipherBlockSize);
            BigInteger cipherValue = new BigInteger(1, cipherChunk);
            BigInteger plainValue = numberTheoryService.modPow(cipherValue, key.d, key.n);
            byte[] plainBytes = toFixedSize(plainValue, plainBlockSize);
            System.arraycopy(plainBytes, 0, full, i * plainBlockSize, plainBlockSize);
        }

        int length = ((full[0] & 0xFF) << 24) | ((full[1] & 0xFF) << 16) | ((full[2] & 0xFF) << 8) | (full[3] & 0xFF);
        byte[] result = new byte[length];
        System.arraycopy(full, 4, result, 0, length);
        return result;
    }

    private byte[] toFixedSize(BigInteger value, int size) {
        byte[] raw = value.toByteArray();
        byte[] result = new byte[size];
        int count = Math.min(raw.length, size);
        for (int i = 0; i < count; i++) {
            result[size - 1 - i] = raw[raw.length - 1 - i];
        }
        return result;
    }
}
