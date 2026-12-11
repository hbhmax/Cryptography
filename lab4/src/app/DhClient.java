package app;

import dh.CipherChoice;
import dh.DhParameterValidator;
import dh.DhParameters;
import dh.DiffieHellmanParty;
import dh.KeyDerivation;
import dh.SecureMessage;

import core.Util;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.math.BigInteger;
import java.net.Socket;

public class DhClient {

    public static void main(String[] args) throws Exception {
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        Socket socket = connect(host, port);
        System.out.println("[Bob] Connected to " + host + ":" + port);
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        String message = in.readUTF();
        String[] parts = message.split(";");
        CipherChoice choice = CipherChoice.parse(parts[1]);
        BigInteger p = new BigInteger(parts[2], 16);
        BigInteger g = new BigInteger(parts[3], 16);
        BigInteger alicePublic = new BigInteger(parts[4], 16);
        System.out.println("[Bob] Received p (" + p.bitLength() + " bits), g = " + g + ", A, algorithm " + choice.getName());

        DhParameters parameters = new DhParameters(p, p.subtract(BigInteger.ONE).shiftRight(1), g);
        boolean valid = new DhParameterValidator().isValid(parameters);
        System.out.println("[Bob] Parameters check (p and (p-1)/2 are prime, g is a primitive root): " + valid);
        if (!valid) {
            System.out.println("[Bob] Parameters are not acceptable, stopping");
            socket.close();
            return;
        }

        DiffieHellmanParty bob = new DiffieHellmanParty(parameters);
        out.writeUTF("PUBLIC;" + bob.getPublicKey().toString(16));
        out.flush();
        System.out.println("[Bob] Sent B = g^b mod p = " + bob.getPublicKey().toString(16));

        BigInteger secret = bob.computeSharedSecret(alicePublic);
        byte[] key = KeyDerivation.deriveKey(secret, choice.getKeyBytes());
        System.out.println("[Bob] Shared secret K = A^b mod p computed");
        System.out.println("[Bob] Shared key (hex): " + Util.toHex(key));

        String data = in.readUTF();
        String text = SecureMessage.decrypt(choice, key, data.substring("DATA;".length()));
        System.out.println("[Bob] Decrypted message from Alice: " + text);

        String answer = "Hello Alice! I got your message, the keys are equal.";
        out.writeUTF("DATA;" + SecureMessage.encrypt(choice, key, answer));
        out.flush();
        System.out.println("[Bob] Sent encrypted message: " + answer);

        socket.close();
    }

    private static Socket connect(String host, int port) throws Exception {
        for (int attempt = 0; attempt < 300; attempt++) {
            try {
                return new Socket(host, port);
            } catch (Exception e) {
                Thread.sleep(100);
            }
        }
        throw new Exception("Cannot connect to " + host + ":" + port);
    }
}
