package app;

import numbertheory.NumberTheoryService;
import numbertheory.BezoutResult;
import primality.FermatPrimalityTest;
import primality.SolovayStrassenPrimalityTest;
import primality.MillerRabinPrimalityTest;
import primality.PrimalityTest;
import rsa.RsaService;
import wiener.WienerAttackService;
import wiener.WienerAttackResult;
import wiener.VulnerableKeyGenerator;
import wiener.Convergent;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    private static NumberTheoryService numberTheoryService = new NumberTheoryService();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean work = true;

        while (work) {
            System.out.println();
            System.out.println("1 - number theory service (task 1)");
            System.out.println("2 - primality tests (task 2)");
            System.out.println("3 - RSA encryption/decryption (task 3)");
            System.out.println("4 - Wiener's attack (task 4)");
            System.out.println("0 - exit");
            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    demoNumberTheory();
                } else if (choice.equals("2")) {
                    demoPrimalityTests();
                } else if (choice.equals("3")) {
                    demoRsa(scanner);
                } else if (choice.equals("4")) {
                    demoWienerAttack();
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

    private static void demoNumberTheory() {
        BigInteger a = BigInteger.valueOf(240);
        BigInteger b = BigInteger.valueOf(46);
        System.out.println("gcd(" + a + ", " + b + ") Euclid = " + numberTheoryService.gcdEuclid(a, b));
        System.out.println("gcd(" + a + ", " + b + ") binary Euclid = " + numberTheoryService.gcdBinary(a, b));

        BezoutResult bezout = numberTheoryService.gcdExtended(a, b);
        System.out.println("extended Euclid: gcd=" + bezout.gcd + ", x=" + bezout.x + ", y=" + bezout.y);
        System.out.println("check a*x + b*y = " + a.multiply(bezout.x).add(b.multiply(bezout.y)));

        BigInteger p = BigInteger.valueOf(17);
        System.out.println("Legendre(5, 17) = " + numberTheoryService.legendreSymbol(BigInteger.valueOf(5), p));
        System.out.println("Jacobi(5, 21) = " + numberTheoryService.jacobiSymbol(BigInteger.valueOf(5), BigInteger.valueOf(21)));

        BigInteger base = BigInteger.valueOf(7);
        BigInteger exponent = BigInteger.valueOf(128);
        BigInteger modulus = BigInteger.valueOf(13);
        System.out.println(base + "^" + exponent + " mod " + modulus + " = " + numberTheoryService.modPow(base, exponent, modulus));

        BigInteger n = BigInteger.valueOf(36);
        System.out.println("phi(" + n + ") by definition = " + numberTheoryService.eulerTotientByDefinition(n));
        System.out.println("phi(" + n + ") by factorization = " + numberTheoryService.eulerTotientByFactorization(n));
        System.out.println("phi(" + n + ") by Fourier sum = " + numberTheoryService.eulerTotientByFourier(n));
        System.out.println("Carmichael(" + n + ") = " + numberTheoryService.carmichaelFunction(n));
    }

    private static void demoPrimalityTests() {
        PrimalityTest fermat = new FermatPrimalityTest(numberTheoryService.getGcdCalculator(), numberTheoryService.getModularExponentiation());
        PrimalityTest solovayStrassen = new SolovayStrassenPrimalityTest(numberTheoryService.getJacobiSymbolCalculator(), numberTheoryService.getModularExponentiation());
        PrimalityTest millerRabin = new MillerRabinPrimalityTest(numberTheoryService.getModularExponentiation());

        BigInteger[] numbers = {
            BigInteger.valueOf(97),
            BigInteger.valueOf(561),
            BigInteger.valueOf(1009),
            BigInteger.valueOf(1105)
        };

        for (BigInteger number : numbers) {
            System.out.println("Number " + number + ":");
            System.out.println("  Fermat: " + fermat.isProbablyPrime(number, 0.99));
            System.out.println("  Solovay-Strassen: " + solovayStrassen.isProbablyPrime(number, 0.99));
            System.out.println("  Miller-Rabin: " + millerRabin.isProbablyPrime(number, 0.99));
        }
    }

    private static void demoRsa(Scanner scanner) {
        System.out.println("Choose primality test: 1 - Fermat, 2 - Solovay-Strassen, 3 - Miller-Rabin");
        String choice = scanner.nextLine().trim();
        RsaService.PrimalityTestType testType = RsaService.PrimalityTestType.MILLER_RABIN;
        if (choice.equals("1")) {
            testType = RsaService.PrimalityTestType.FERMAT;
        } else if (choice.equals("2")) {
            testType = RsaService.PrimalityTestType.SOLOVAY_STRASSEN;
        }

        RsaService rsaService = new RsaService(testType, 0.999, 128);
        RsaService.KeyPair keys = rsaService.getCurrentKeys();
        System.out.println("Public key: e=" + keys.publicKey.e);
        System.out.println("Public key: n=" + keys.publicKey.n);
        System.out.println("Private key: d=" + keys.privateKey.d);

        String text = "Hello, RSA!";
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = rsaService.encrypt(data, keys.publicKey);
        byte[] decrypted = rsaService.decrypt(encrypted, keys.privateKey);
        String decryptedText = new String(decrypted, StandardCharsets.UTF_8);

        System.out.println("Original text: " + text);
        System.out.println("Decrypted text: " + decryptedText);
        System.out.println("Match: " + text.equals(decryptedText));

        RsaService.KeyPair newKeys = rsaService.generateNewKeys();
        System.out.println("Generated a new key pair, new n=" + newKeys.publicKey.n);
    }

    private static void demoWienerAttack() {
        VulnerableKeyGenerator generator = new VulnerableKeyGenerator(128, 0.999);
        RsaService.PublicKey publicKey = generator.generate();
        RsaService.PrivateKey realPrivateKey = generator.getLastPrivateKey();

        System.out.println("Vulnerable public key: e=" + publicKey.e);
        System.out.println("Vulnerable public key: n=" + publicKey.n);
        System.out.println("Real private exponent d=" + realPrivateKey.d);

        WienerAttackService attackService = new WienerAttackService();
        WienerAttackResult result = attackService.attack(publicKey.e, publicKey.n);

        System.out.println("Attack success: " + result.success);
        if (result.success) {
            System.out.println("Found d=" + result.d);
            System.out.println("Found phi(n)=" + result.phi);
            System.out.println("Matches real d: " + result.d.equals(realPrivateKey.d));
        }
        System.out.println("Convergents checked: " + result.convergents.size());
        for (Convergent convergent : result.convergents) {
            System.out.println("  " + convergent.numerator + " / " + convergent.denominator);
        }
    }
}
