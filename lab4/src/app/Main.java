package app;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PrimitiveRootDemo demo = new PrimitiveRootDemo();
        boolean work = true;

        while (work) {
            System.out.println();
            System.out.println("1 - primitive roots for all n = 2..N (small table, all roots are printed)");
            System.out.println("2 - primitive roots for one n");
            System.out.println("3 - all primitive roots for all n up to 100000 (summary in console, details in file)");
            System.out.println("4 - check the result against the definition (brute force)");
            System.out.println("5 - Diffie-Hellman between two processes (key for DES / Rijndael)");
            System.out.println("0 - exit");
            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    System.out.print("N (for example 30): ");
                    demo.printTable(Long.parseLong(scanner.nextLine().trim()));
                } else if (choice.equals("2")) {
                    System.out.print("n: ");
                    demo.printForOne(Long.parseLong(scanner.nextLine().trim()));
                } else if (choice.equals("3")) {
                    System.out.print("Full lists of roots in the file for n up to (default 1000, 100000 gives about 1 GB): ");
                    String text = scanner.nextLine().trim();
                    long fullListLimit = 1000;
                    if (!text.isEmpty()) {
                        fullListLimit = Long.parseLong(text);
                    }
                    demo.runRange(100000, fullListLimit, "primitive_roots.txt");
                } else if (choice.equals("4")) {
                    demo.selfCheck(2000);
                } else if (choice.equals("5")) {
                    demoDiffieHellman(scanner);
                } else if (choice.equals("0")) {
                    work = false;
                } else {
                    System.out.println("Unknown choice");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e);
            }
        }
    }

    private static void demoDiffieHellman(Scanner scanner) throws Exception {
        String[] algorithms = {"DES", "RIJNDAEL-128-128", "RIJNDAEL-192-128", "RIJNDAEL-256-128", "RIJNDAEL-256-256"};
        System.out.println("Algorithm:");
        for (int i = 0; i < algorithms.length; i++) {
            System.out.println((i + 1) + " - " + algorithms[i]);
        }
        int number = Integer.parseInt(scanner.nextLine().trim());
        String algorithm = algorithms[number - 1];

        System.out.print("Prime size in bits (256 by default, at least the key size): ");
        String text = scanner.nextLine().trim();
        int primeBits = 256;
        if (!text.isEmpty()) {
            primeBits = Integer.parseInt(text);
        }
        DhLauncher.run(algorithm, primeBits);
    }
}
