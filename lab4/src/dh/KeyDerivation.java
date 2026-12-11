package dh;

import java.math.BigInteger;

public class KeyDerivation {

    public static byte[] deriveKey(BigInteger sharedSecret, int keyBytes) {
        byte[] raw = sharedSecret.toByteArray();
        byte[] key = new byte[keyBytes];
        for (int i = 0; i < keyBytes; i++) {
            int index = raw.length - 1 - i;
            if (index >= 0) {
                key[keyBytes - 1 - i] = raw[index];
            }
        }
        return key;
    }
}
