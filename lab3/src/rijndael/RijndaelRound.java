package rijndael;

import interfaces.EncryptionTransformation;
import core.Util;

public class RijndaelRound implements EncryptionTransformation {
    private RijndaelTables tables;
    private boolean inverse;
    private boolean withMixColumns;

    public RijndaelRound(RijndaelTables tables, boolean inverse, boolean withMixColumns) {
        this.tables = tables;
        this.inverse = inverse;
        this.withMixColumns = withMixColumns;
    }

    public byte[] transform(byte[] block, byte[] roundKey) {
        byte[] state = block.clone();
        if (!inverse) {
            state = substitute(state, tables.getSBox());
            state = shiftRows(state, false);
            if (withMixColumns) {
                state = mixColumns(state, false);
            }
            state = Util.xor(state, roundKey);
        } else {
            state = shiftRows(state, true);
            state = substitute(state, tables.getInvSBox());
            state = Util.xor(state, roundKey);
            if (withMixColumns) {
                state = mixColumns(state, true);
            }
        }
        return state;
    }

    private byte[] substitute(byte[] state, byte[] box) {
        byte[] result = new byte[state.length];
        for (int i = 0; i < state.length; i++) {
            result[i] = box[state[i] & 0xFF];
        }
        return result;
    }

    private byte[] shiftRows(byte[] state, boolean backwards) {
        int columns = state.length / 4;
        int[] shifts = {0, 1, 2, 3};
        if (columns == 8) {
            shifts = new int[]{0, 1, 3, 4};
        }
        byte[] result = new byte[state.length];
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < columns; column++) {
                int other = (column + shifts[row]) % columns;
                if (!backwards) {
                    result[row + 4 * column] = state[row + 4 * other];
                } else {
                    result[row + 4 * other] = state[row + 4 * column];
                }
            }
        }
        return result;
    }

    private byte[] mixColumns(byte[] state, boolean backwards) {
        byte[][] mul = tables.getMulTables();
        byte[] result = new byte[state.length];
        int columns = state.length / 4;
        for (int c = 0; c < columns; c++) {
            int a0 = state[4 * c] & 0xFF;
            int a1 = state[4 * c + 1] & 0xFF;
            int a2 = state[4 * c + 2] & 0xFF;
            int a3 = state[4 * c + 3] & 0xFF;
            if (!backwards) {
                result[4 * c] = (byte) (mul[2][a0] ^ mul[3][a1] ^ a2 ^ a3);
                result[4 * c + 1] = (byte) (a0 ^ mul[2][a1] ^ mul[3][a2] ^ a3);
                result[4 * c + 2] = (byte) (a0 ^ a1 ^ mul[2][a2] ^ mul[3][a3]);
                result[4 * c + 3] = (byte) (mul[3][a0] ^ a1 ^ a2 ^ mul[2][a3]);
            } else {
                result[4 * c] = (byte) (mul[14][a0] ^ mul[11][a1] ^ mul[13][a2] ^ mul[9][a3]);
                result[4 * c + 1] = (byte) (mul[9][a0] ^ mul[14][a1] ^ mul[11][a2] ^ mul[13][a3]);
                result[4 * c + 2] = (byte) (mul[13][a0] ^ mul[9][a1] ^ mul[14][a2] ^ mul[11][a3]);
                result[4 * c + 3] = (byte) (mul[11][a0] ^ mul[13][a1] ^ mul[9][a2] ^ mul[14][a3]);
            }
        }
        return result;
    }
}
