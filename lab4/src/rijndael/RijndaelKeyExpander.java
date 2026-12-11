package rijndael;

import interfaces.KeyExpander;
import core.Util;

public class RijndaelKeyExpander implements KeyExpander {
    private RijndaelTables tables;
    private int blockWords;

    public RijndaelKeyExpander(RijndaelTables tables, int blockWords) {
        this.tables = tables;
        this.blockWords = blockWords;
    }

    public byte[][] generateRoundKeys(byte[] key) {
        if (key.length != 16 && key.length != 24 && key.length != 32) {
            throw new IllegalArgumentException("Key must be 16, 24 or 32 bytes");
        }
        int keyWords = key.length / 4;
        int rounds = Math.max(keyWords, blockWords) + 6;
        int totalWords = blockWords * (rounds + 1);
        byte[] sBox = tables.getSBox();

        byte[][] words = new byte[totalWords][4];
        for (int i = 0; i < keyWords; i++) {
            for (int j = 0; j < 4; j++) {
                words[i][j] = key[4 * i + j];
            }
        }

        byte roundConstant = 1;
        for (int i = keyWords; i < totalWords; i++) {
            byte[] temp = words[i - 1].clone();
            if (i % keyWords == 0) {
                byte first = temp[0];
                temp[0] = sBox[temp[1] & 0xFF];
                temp[1] = sBox[temp[2] & 0xFF];
                temp[2] = sBox[temp[3] & 0xFF];
                temp[3] = sBox[first & 0xFF];
                temp[0] = (byte) (temp[0] ^ roundConstant);
                roundConstant = tables.getService().multiply((byte) 2, roundConstant, tables.getModulus());
            } else if (keyWords > 6 && i % keyWords == 4) {
                for (int j = 0; j < 4; j++) {
                    temp[j] = sBox[temp[j] & 0xFF];
                }
            }
            words[i] = Util.xor(words[i - keyWords], temp);
        }

        byte[][] roundKeys = new byte[rounds + 1][blockWords * 4];
        for (int r = 0; r <= rounds; r++) {
            for (int w = 0; w < blockWords; w++) {
                for (int j = 0; j < 4; j++) {
                    roundKeys[r][4 * w + j] = words[blockWords * r + w][j];
                }
            }
        }
        return roundKeys;
    }
}
