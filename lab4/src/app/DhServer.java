package app;

import dh.CipherChoice;
import dh.DhParameterGenerator;
import dh.DhParameters;
import dh.DiffieHellmanParty;
import dh.KeyDerivation;
import dh.SecureMessage;

import core.Util;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.math.BigInteger;
import java.net.ServerSocket;
import java.net.Socket;

public class DhServer {

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(args[0]);
        CipherChoice choice = CipherChoice.parse(args[1]);
        int primeBits = Integer.parseInt(args[2]);
        if (primeBits < choice.getKeyBytes() * 8) {
            System.out.println("[Alice] Error: prime must have at least " + (choice.getKeyBytes() * 8) + " bits for this algorithm");
            return;
        }

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("[Alice] Listening on port " + port);

        System.out.println("[Alice] Generating a safe prime p = 2q + 1 of " + primeBits + " bits and a primitive root g ...");
        long start = System.currentTimeMillis();
        DhParameters parameters = new DhParameterGenerator().generate(primeBits);
        System.out.println("[Alice] Done in " + (System.currentTimeMillis() - start) + " ms");
        System.out.println("[Alice] p = " + parameters.p.toString(16));
        System.out.println("[Alice] g = " + parameters.g);

        DiffieHellmanParty alice = new DiffieHellmanParty(parameters);
        System.out.println("[Alice] Public value A = g^a mod p = " + alice.getPublicKey().toString(16));

        Socket socket = serverSocket.accept();
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        out.writeUTF("PARAMS;" + choice.getName() + ";" + parameters.p.toString(16) + ";" + parameters.g.toString(16) + ";" + alice.getPublicKey().toString(16));
        out.flush();
        System.out.println("[Alice] Sent p, g, A and algorithm " + choice.getName());

        String reply = in.readUTF();
        BigInteger bobPublic = new BigInteger(reply.split(";")[1], 16);
        System.out.println("[Alice] Received B = " + bobPublic.toString(16));

        BigInteger secret = alice.computeSharedSecret(bobPublic);
        byte[] key = KeyDerivation.deriveKey(secret, choice.getKeyBytes());
        System.out.println("[Alice] Shared secret K = B^a mod p computed");
        System.out.println("[Alice] Shared key (hex): " + Util.toHex(key));

        String text = "Hello Bob! This message is encrypted with " + choice.getName() + " using the key from Diffie-Hellman.";
        out.writeUTF("DATA;" + SecureMessage.encrypt(choice, key, text));
        out.flush();
        System.out.println("[Alice] Sent encrypted message: " + text);

        String data = in.readUTF();
        String answer = SecureMessage.decrypt(choice, key, data.substring("DATA;".length()));
        System.out.println("[Alice] Decrypted message from Bob: " + answer);

        socket.close();
        serverSocket.close();
    }
}
