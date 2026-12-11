package rijndael;

import galois.GaloisFieldService;

public class RijndaelTables {
    private GaloisFieldService service;
    private byte modulus;
    private volatile byte[] sBox;
    private volatile byte[] invSBox;
    private volatile byte[][] mulTables;

    public RijndaelTables(GaloisFieldService service, byte modulus) {
        this.service = service;
        this.modulus = modulus;
    }

    public GaloisFieldService getService() {
        return service;
    }

    public byte getModulus() {
        return modulus;
    }

    public byte[] getSBox() {
        if (sBox == null) {
            synchronized (this) {
                if (sBox == null) {
                    sBox = buildSBox();
                }
            }
        }
        return sBox;
    }

    public byte[] getInvSBox() {
        if (invSBox == null) {
            synchronized (this) {
                if (invSBox == null) {
                    invSBox = buildInvSBox();
                }
            }
        }
        return invSBox;
    }

    public byte[][] getMulTables() {
        if (mulTables == null) {
            synchronized (this) {
                if (mulTables == null) {
                    mulTables = buildMulTables();
                }
            }
        }
        return mulTables;
    }

    private byte[] buildSBox() {
        byte[] box = new byte[256];
        for (int x = 0; x < 256; x++) {
            int inverse = 0;
            if (x != 0) {
                inverse = service.inverse((byte) x, modulus) & 0xFF;
            }
            box[x] = (byte) affine(inverse);
        }
        return box;
    }

    private byte[] buildInvSBox() {
        byte[] box = new byte[256];
        for (int y = 0; y < 256; y++) {
            int x = inverseAffine(y);
            int inverse = 0;
            if (x != 0) {
                inverse = service.inverse((byte) x, modulus) & 0xFF;
            }
            box[y] = (byte) inverse;
        }
        return box;
    }

    private byte[][] buildMulTables() {
        int[] coefficients = {2, 3, 9, 11, 13, 14};
        byte[][] tables = new byte[15][];
        for (int coefficient : coefficients) {
            byte[] table = new byte[256];
            for (int x = 0; x < 256; x++) {
                table[x] = service.multiply((byte) coefficient, (byte) x, modulus);
            }
            tables[coefficient] = table;
        }
        return tables;
    }

    private int affine(int b) {
        int result = b ^ rotateLeft(b, 1) ^ rotateLeft(b, 2) ^ rotateLeft(b, 3) ^ rotateLeft(b, 4) ^ 0x63;
        return result & 0xFF;
    }

    private int inverseAffine(int y) {
        int result = rotateLeft(y, 1) ^ rotateLeft(y, 3) ^ rotateLeft(y, 6) ^ 0x05;
        return result & 0xFF;
    }

    private int rotateLeft(int value, int shift) {
        return ((value << shift) | (value >> (8 - shift))) & 0xFF;
    }
}
