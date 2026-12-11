package rijndael;

import galois.GaloisFieldService;
import galois.PolynomialFormatter;
import galois.ReduciblePolynomialException;
import interfaces.SymmetricCipher;
import core.Util;

public class Rijndael implements SymmetricCipher {
    private int blockSize;
    private RijndaelKeyExpander keyExpander;
    private RijndaelRound round;
    private RijndaelRound lastRound;
    private RijndaelRound inverseRound;
    private RijndaelRound inverseLastRound;
    private byte[][] roundKeys;

    public Rijndael(int blockSizeBits) {
        this(blockSizeBits, (byte) 0x1B);
    }

    public Rijndael(int blockSizeBits, byte modulus) {
        if (blockSizeBits != 128 && blockSizeBits != 192 && blockSizeBits != 256) {
            throw new IllegalArgumentException("Block size must be 128, 192 or 256 bits");
        }
        GaloisFieldService service = new GaloisFieldService();
        if (!service.isIrreducible(modulus)) {
            throw new ReduciblePolynomialException("Polynomial " + PolynomialFormatter.modulusToText(modulus) + " is reducible over GF(2)");
        }
        blockSize = blockSizeBits / 8;
        RijndaelTables tables = new RijndaelTables(service, modulus);
        keyExpander = new RijndaelKeyExpander(tables, blockSize / 4);
        round = new RijndaelRound(tables, false, true);
        lastRound = new RijndaelRound(tables, false, false);
        inverseRound = new RijndaelRound(tables, true, true);
        inverseLastRound = new RijndaelRound(tables, true, false);
    }

    public void setKey(byte[] key) {
        roundKeys = keyExpander.generateRoundKeys(key);
    }

    public int getBlockSize() {
        return blockSize;
    }

    public byte[] encrypt(byte[] block) {
        checkReady(block);
        int rounds = roundKeys.length - 1;
        byte[] state = Util.xor(block, roundKeys[0]);
        for (int r = 1; r < rounds; r++) {
            state = round.transform(state, roundKeys[r]);
        }
        return lastRound.transform(state, roundKeys[rounds]);
    }

    public byte[] decrypt(byte[] block) {
        checkReady(block);
        int rounds = roundKeys.length - 1;
        byte[] state = Util.xor(block, roundKeys[rounds]);
        for (int r = rounds - 1; r >= 1; r--) {
            state = inverseRound.transform(state, roundKeys[r]);
        }
        return inverseLastRound.transform(state, roundKeys[0]);
    }

    private void checkReady(byte[] block) {
        if (roundKeys == null) {
            throw new IllegalStateException("Key is not set");
        }
        if (block.length != blockSize) {
            throw new IllegalArgumentException("Wrong block size: " + block.length);
        }
    }
}
