package dh;

import core.Result;
import core.Util;
import interfaces.SymmetricCipher;
import modes.CipherContext;
import modes.CipherMode;
import modes.PaddingMode;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class SecureMessage {

    public static String encrypt(CipherChoice choice, byte[] key, String text) {
        SymmetricCipher cipher = choice.createCipher();
        byte[] iv = new byte[cipher.getBlockSize()];
        new SecureRandom().nextBytes(iv);
        CipherContext context = new CipherContext(cipher, key, CipherMode.CBC, PaddingMode.PKCS7, iv);
        Result result = new Result();
        context.encrypt(text.getBytes(StandardCharsets.UTF_8), result).join();
        return Util.toHex(iv) + ";" + Util.toHex(result.data);
    }

    public static String decrypt(CipherChoice choice, byte[] key, String ivAndCipher) {
        String[] parts = ivAndCipher.split(";");
        byte[] iv = Util.fromHex(parts[0]);
        byte[] data = Util.fromHex(parts[1]);
        CipherContext context = new CipherContext(choice.createCipher(), key, CipherMode.CBC, PaddingMode.PKCS7, iv);
        Result result = new Result();
        context.decrypt(data, result).join();
        return new String(result.data, StandardCharsets.UTF_8);
    }
}
