package app;

import dh.CipherChoice;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

public class DhLauncher {

    private static class OutputReader extends Thread {
        private Process process;
        private List<String> lines = new ArrayList<>();

        OutputReader(Process process) {
            this.process = process;
        }

        public void run() {
            try {
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line = reader.readLine();
                while (line != null) {
                    System.out.println(line);
                    lines.add(line);
                    line = reader.readLine();
                }
            } catch (Exception e) {
                System.out.println("Reading output failed: " + e);
            }
        }

        String findKey() {
            for (String line : lines) {
                int index = line.indexOf("Shared key (hex): ");
                if (index >= 0) {
                    return line.substring(index + "Shared key (hex): ".length()).trim();
                }
            }
            return null;
        }
    }

    public static boolean run(String algorithm, int primeBits) throws Exception {
        CipherChoice choice = CipherChoice.parse(algorithm);
        if (primeBits < choice.getKeyBytes() * 8) {
            throw new IllegalArgumentException("Prime must have at least " + (choice.getKeyBytes() * 8) + " bits for " + choice.getName());
        }
        int port;
        ServerSocket probe = new ServerSocket(0);
        port = probe.getLocalPort();
        probe.close();

        String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        String classPath = System.getProperty("java.class.path");

        Process server = new ProcessBuilder(java, "-cp", classPath, "app.DhServer", String.valueOf(port), algorithm, String.valueOf(primeBits))
                .redirectErrorStream(true).start();
        Process client = new ProcessBuilder(java, "-cp", classPath, "app.DhClient", "localhost", String.valueOf(port))
                .redirectErrorStream(true).start();

        OutputReader serverReader = new OutputReader(server);
        OutputReader clientReader = new OutputReader(client);
        serverReader.start();
        clientReader.start();

        server.waitFor();
        client.waitFor();
        serverReader.join();
        clientReader.join();

        String serverKey = serverReader.findKey();
        String clientKey = clientReader.findKey();
        boolean same = serverKey != null && serverKey.equals(clientKey);
        System.out.println("Keys of the two processes are equal: " + same);
        return same;
    }
}
