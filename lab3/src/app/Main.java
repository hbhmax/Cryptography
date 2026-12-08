package app;

import galois.GaloisFieldService;
import galois.PolynomialFormatter;
import galois.ReduciblePolynomialException;
import interfaces.SymmetricCipher;
import rijndael.Rijndael;
import modes.CipherMode;
import modes.PaddingMode;
import modes.CipherContext;
import core.Util;
import core.Result;

import java.io.File;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static GaloisFieldService service = new GaloisFieldService();
    private static int[] blockBits = {128, 192, 256};
    private static int[] keyBits = {128, 192, 256};

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean work = true;

        while (work) {
            System.out.println();
            System.out.println("1 - GF(2^8) service: add, multiply, inverse, irreducible polynomials, factorization");
            System.out.println("2 - Rijndael: known answer tests (FIPS-197)");
            System.out.println("3 - Rijndael: random bytes, all cipher modes and all paddings (block 128, key 128)");
            System.out.println("4 - Rijndael: random bytes, all block sizes and key sizes, all cipher modes");
            System.out.println("5 - Rijndael: random bytes, all 30 irreducible polynomials");
            System.out.println("6 - Rijndael: files from folder 'files'");
            System.out.println("7 - encrypt or decrypt one file");
            System.out.println("0 - exit");
            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    demoGaloisField();
                } else if (choice.equals("2")) {
                    demoKnownAnswers();
                } else if (choice.equals("3")) {
                    demoModesAndPaddings();
                } else if (choice.equals("4")) {
                    demoSizes();
                } else if (choice.equals("5")) {
                    demoModuli();
                } else if (choice.equals("6")) {
                    demoFiles();
                } else if (choice.equals("7")) {
                    processOneFile(scanner);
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

    private static String hex(byte value) {
        return String.format("%02X", value);
    }

    private static void demoGaloisField() {
        byte modulus = (byte) 0x1B;
        byte a = (byte) 0x57;
        byte b = (byte) 0x83;
        System.out.println("Modulus: " + PolynomialFormatter.modulusToText(modulus));
        System.out.println("add(57, 83) = " + hex(service.add(a, b)));
        System.out.println("multiply(57, 83) = " + hex(service.multiply(a, b, modulus)) + " (expected C1)");
        byte inverse = service.inverse((byte) 0x53, modulus);
        System.out.println("inverse(53) = " + hex(inverse) + " (expected CA)");
        System.out.println("check 53 * CA = " + hex(service.multiply((byte) 0x53, inverse, modulus)));

        System.out.println();
        System.out.println("x^8 + x^4 + x^3 + x + 1 irreducible: " + service.isIrreducible((byte) 0x1B));
        System.out.println("x^8 + 1 irreducible: " + service.isIrreducible((byte) 0x01));

        List<Byte> all = service.findAllIrreducible();
        System.out.println();
        System.out.println("All irreducible polynomials of degree 8: " + all.size());
        for (byte low : all) {
            System.out.println("  0x1" + hex(low) + "   " + PolynomialFormatter.modulusToText(low));
        }

        System.out.println();
        System.out.println("Reducible modulus x^8 + 1:");
        try {
            service.multiply(a, b, (byte) 0x01);
        } catch (ReduciblePolynomialException e) {
            System.out.println("  multiply: caught exception: " + e.getMessage());
        }
        try {
            service.inverse(a, (byte) 0x01);
        } catch (ReduciblePolynomialException e) {
            System.out.println("  inverse: caught exception: " + e.getMessage());
        }

        System.out.println();
        System.out.println("Factorization over GF(2):");
        printFactorization(new BigInteger("101", 16));
        printFactorization(new BigInteger("11B", 16));
        printFactorization(new BigInteger("8001", 16));
        printFactorization(new BigInteger("2A5C7", 16));
        printFactorization(new BigInteger("123456789ABCDEF", 16));
    }

    private static void printFactorization(BigInteger polynomial) {
        List<BigInteger> factors = service.factorize(polynomial);
        System.out.println("  " + PolynomialFormatter.toText(polynomial));
        StringBuilder sb = new StringBuilder("    = ");
        int i = 0;
        boolean first = true;
        while (i < factors.size()) {
            int power = 1;
            while (i + power < factors.size() && factors.get(i + power).equals(factors.get(i))) {
                power++;
            }
            if (!first) {
                sb.append(" * ");
            }
            first = false;
            sb.append("(").append(PolynomialFormatter.toText(factors.get(i))).append(")");
            if (power > 1) {
                sb.append("^").append(power);
            }
            i = i + power;
        }
        System.out.println(sb);
    }

    private static void demoKnownAnswers() {
        byte[] plain = Util.fromHex("00112233445566778899AABBCCDDEEFF");
        String[] keys = {
            "000102030405060708090A0B0C0D0E0F",
            "000102030405060708090A0B0C0D0E0F1011121314151617",
            "000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F"
        };
        String[] expected = {
            "69C4E0D86A7B0430D8CDB78070B4C55A",
            "DDA97CA4864CDFE06EAF70A0EC0D7191",
            "8EA2B7CA516745BFEAFC49904B496089"
        };
        for (int i = 0; i < keys.length; i++) {
            Rijndael rijndael = new Rijndael(128);
            rijndael.setKey(Util.fromHex(keys[i]));
            byte[] encrypted = rijndael.encrypt(plain);
            byte[] decrypted = rijndael.decrypt(encrypted);
            System.out.println("Key " + (keyBits[i]) + " bits, block 128 bits");
            System.out.println("  Encrypted: " + Util.toHex(encrypted));
            System.out.println("  Expected:  " + expected[i]);
            System.out.println("  Decrypted: " + Util.toHex(decrypted));
        }
    }

    private static boolean checkRandomData(SymmetricCipher cipher, byte[] key, CipherMode mode, PaddingMode padding, Random random) {
        byte[] iv = new byte[cipher.getBlockSize()];
        random.nextBytes(iv);
        byte[] data = new byte[1000 + random.nextInt(100)];
        random.nextBytes(data);
        data[data.length - 1] = 1;

        CipherContext context = new CipherContext(cipher, key, mode, padding, iv);
        Result encrypted = new Result();
        Result decrypted = new Result();
        context.encrypt(data, encrypted).join();
        context.decrypt(encrypted.data, decrypted).join();
        return Arrays.equals(data, decrypted.data);
    }

    private static String status(boolean ok) {
        if (ok) {
            return "OK";
        }
        return "FAIL";
    }

    private static void demoModesAndPaddings() {
        Random random = new Random();
        byte[] key = new byte[16];
        random.nextBytes(key);
        for (CipherMode mode : CipherMode.values()) {
            for (PaddingMode padding : PaddingMode.values()) {
                boolean ok = checkRandomData(new Rijndael(128), key, mode, padding, random);
                System.out.println("Rijndael 128/128 " + mode + " " + padding + ": " + status(ok));
            }
        }
    }

    private static void demoSizes() {
        Random random = new Random();
        for (int block : blockBits) {
            for (int keySize : keyBits) {
                byte[] key = new byte[keySize / 8];
                random.nextBytes(key);
                for (CipherMode mode : CipherMode.values()) {
                    boolean ok = checkRandomData(new Rijndael(block), key, mode, PaddingMode.PKCS7, random);
                    System.out.println("Rijndael block " + block + " key " + keySize + " " + mode + " PKCS7: " + status(ok));
                }
            }
        }
    }

    private static void demoModuli() {
        Random random = new Random();
        List<Byte> moduli = service.findAllIrreducible();
        CipherMode[] modes = CipherMode.values();
        PaddingMode[] paddings = PaddingMode.values();
        for (int i = 0; i < moduli.size(); i++) {
            byte modulus = moduli.get(i);
            int block = blockBits[i % 3];
            int keySize = keyBits[(i / 3) % 3];
            CipherMode mode = modes[i % modes.length];
            PaddingMode padding = paddings[i % paddings.length];
            byte[] key = new byte[keySize / 8];
            random.nextBytes(key);
            boolean ok = checkRandomData(new Rijndael(block, modulus), key, mode, padding, random);
            System.out.println("Modulus 0x1" + hex(modulus) + " block " + block + " key " + keySize + " " + mode + " " + padding + ": " + status(ok));
        }
    }

    private static void demoFiles() throws Exception {
        File folder = new File("files");
        if (!folder.exists()) {
            System.out.println("Folder 'files' not found");
            return;
        }
        new File("out_files").mkdirs();

        List<Byte> moduli = service.findAllIrreducible();
        CipherMode[] modes = CipherMode.values();
        PaddingMode[] paddings = PaddingMode.values();
        File[] list = folder.listFiles();

        for (File file : list) {
            if (file.isDirectory()) {
                continue;
            }
            for (int i = 0; i < modes.length; i++) {
                int block = blockBits[i % 3];
                int keySize = keyBits[(i + 1) % 3];
                byte modulus = moduli.get((i * 4) % moduli.size());
                PaddingMode padding = paddings[i % paddings.length];
                byte[] key = Util.fromText("secret key", keySize / 8);
                byte[] iv = Util.fromText("init vector", block / 8);
                CipherContext context = new CipherContext(new Rijndael(block, modulus), key, modes[i], padding, iv);

                String prefix = "out_files/" + file.getName() + ".R" + block + "-" + keySize + "-1" + hex(modulus) + "." + modes[i];
                long start = System.currentTimeMillis();
                context.encrypt(file.getPath(), prefix + ".enc").join();
                context.decrypt(prefix + ".enc", prefix + ".dec").join();
                long time = System.currentTimeMillis() - start;

                byte[] original = Files.readAllBytes(Paths.get(file.getPath()));
                byte[] result = Files.readAllBytes(Paths.get(prefix + ".dec"));
                boolean ok = Arrays.equals(original, result);
                if (padding == PaddingMode.ZEROS && !ok) {
                    ok = Arrays.equals(original, Arrays.copyOf(result, original.length));
                }
                System.out.println(file.getName() + " block " + block + " key " + keySize + " modulus 0x1" + hex(modulus) + " "
                        + modes[i] + " " + padding + ": " + status(ok) + " (" + time + " ms)");
            }
        }
        System.out.println("Results are in folder 'out_files'");
    }

    private static int chooseNumber(Scanner scanner, String title, Object[] values) {
        System.out.println(title);
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + " - " + values[i]);
        }
        int number = Integer.parseInt(scanner.nextLine().trim());
        return number - 1;
    }

    private static void processOneFile(Scanner scanner) {
        Integer[] blocks = {128, 192, 256};
        Integer[] keys = {128, 192, 256};
        int block = blocks[chooseNumber(scanner, "Block size (bits):", blocks)];
        int keySize = keys[chooseNumber(scanner, "Key size (bits):", keys)];
        CipherMode mode = CipherMode.values()[chooseNumber(scanner, "Mode:", CipherMode.values())];
        PaddingMode padding = PaddingMode.values()[chooseNumber(scanner, "Padding:", PaddingMode.values())];

        System.out.print("Modulus, hex of 9 bits, for example 11B (see menu item 1 for all 30): ");
        int modulusValue = Integer.parseInt(scanner.nextLine().trim(), 16);
        byte modulus = (byte) (modulusValue & 0xFF);

        System.out.print("Key (any text): ");
        String keyText = scanner.nextLine();
        System.out.print("Input file path: ");
        String inputPath = scanner.nextLine().trim();
        System.out.print("Output file path: ");
        String outputPath = scanner.nextLine().trim();

        String[] actions = {"encrypt", "decrypt"};
        int action = chooseNumber(scanner, "Action:", actions);

        byte[] key = Util.fromText(keyText, keySize / 8);
        byte[] iv = Util.fromText("iv" + keyText, block / 8);
        CipherContext context = new CipherContext(new Rijndael(block, modulus), key, mode, padding, iv);

        if (action == 0) {
            context.encrypt(inputPath, outputPath).join();
        } else {
            context.decrypt(inputPath, outputPath).join();
        }
        System.out.println("Done: " + outputPath);
    }
}
