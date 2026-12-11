package dh;

import des.DES;
import interfaces.SymmetricCipher;
import rijndael.Rijndael;

public class CipherChoice {
    private String name;
    private int keyBytes;
    private int blockBits;
    private boolean des;

    private CipherChoice(String name, int keyBytes, int blockBits, boolean des) {
        this.name = name;
        this.keyBytes = keyBytes;
        this.blockBits = blockBits;
        this.des = des;
    }

    public static CipherChoice parse(String text) {
        String upper = text.trim().toUpperCase();
        if (upper.equals("DES")) {
            return new CipherChoice("DES", 8, 64, true);
        }
        if (upper.startsWith("RIJNDAEL-")) {
            String[] parts = upper.split("-");
            int keyBits = Integer.parseInt(parts[1]);
            int blockBits = 128;
            if (parts.length > 2) {
                blockBits = Integer.parseInt(parts[2]);
            }
            checkSize(keyBits);
            checkSize(blockBits);
            return new CipherChoice("RIJNDAEL-" + keyBits + "-" + blockBits, keyBits / 8, blockBits, false);
        }
        throw new IllegalArgumentException("Unknown algorithm: " + text + " (use DES or RIJNDAEL-<keyBits>-<blockBits>)");
    }

    private static void checkSize(int bits) {
        if (bits != 128 && bits != 192 && bits != 256) {
            throw new IllegalArgumentException("Size must be 128, 192 or 256 bits");
        }
    }

    public String getName() {
        return name;
    }

    public int getKeyBytes() {
        return keyBytes;
    }

    public SymmetricCipher createCipher() {
        if (des) {
            return new DES();
        }
        return new Rijndael(blockBits);
    }
}
