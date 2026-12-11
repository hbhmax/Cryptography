package app;

import primitive.PrimitiveRootBruteForce;
import primitive.PrimitiveRootService;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Arrays;

public class PrimitiveRootDemo {
    private PrimitiveRootService service = new PrimitiveRootService();

    public void printTable(long maxN) {
        for (long n = 2; n <= maxN; n++) {
            long[] roots = service.findAll(n);
            if (roots.length == 0) {
                System.out.println("n = " + n + ": no primitive roots");
            } else {
                System.out.println("n = " + n + ", phi(n) = " + service.eulerPhi(n) + ", roots: " + roots.length + " -> " + rootsToText(roots));
            }
        }
    }

    public void printForOne(long n) throws Exception {
        if (!service.hasPrimitiveRoots(n)) {
            System.out.println("n = " + n + " has no primitive roots (n must be 2, 4, p^k or 2p^k, p odd prime)");
            return;
        }
        long phi = service.eulerPhi(n);
        long expected = service.eulerPhi(phi);
        long[] roots = service.findAll(n);
        System.out.println("n = " + n);
        System.out.println("phi(n) = " + phi);
        System.out.println("expected number of primitive roots phi(phi(n)) = " + expected);
        System.out.println("found: " + roots.length);
        System.out.println("smallest: " + roots[0]);
        if (roots.length <= 100) {
            System.out.println("roots: " + rootsToText(roots));
        } else {
            String fileName = "roots_" + n + ".txt";
            PrintWriter writer = new PrintWriter(new FileWriter(fileName));
            writer.println(rootsToText(roots));
            writer.close();
            long[] first = Arrays.copyOf(roots, 100);
            System.out.println("first 100 roots: " + rootsToText(first));
            System.out.println("all roots are written to file " + new File(fileName).getAbsolutePath());
        }
    }

    public void runRange(long limit, long fullListLimit, String fileName) throws Exception {
        PrintWriter writer = new PrintWriter(new FileWriter(fileName));
        long start = System.currentTimeMillis();
        long withRoots = 0;
        long withoutRoots = 0;
        long totalRoots = 0;
        long mismatches = 0;
        long criterionFailures = 0;
        long biggestCount = 0;
        long biggestCountN = 0;

        for (long n = 2; n <= limit; n++) {
            long[] roots = service.findAll(n);
            boolean has = service.hasPrimitiveRoots(n);
            long phi = service.eulerPhi(n);
            long expected = 0;
            if (has) {
                expected = service.eulerPhi(phi);
            }
            if (roots.length != expected) {
                mismatches++;
            }

            if (roots.length == 0) {
                withoutRoots++;
                writer.println("n = " + n + ": no primitive roots");
            } else {
                withRoots++;
                totalRoots += roots.length;
                if (roots.length > biggestCount) {
                    biggestCount = roots.length;
                    biggestCountN = n;
                }
                if (!service.isPrimitiveRoot(roots[0], n) || !service.isPrimitiveRoot(roots[roots.length - 1], n)
                        || !service.isPrimitiveRoot(roots[roots.length / 2], n)) {
                    criterionFailures++;
                }
                if (n <= fullListLimit) {
                    writer.println("n = " + n + ", phi(n) = " + phi + ", roots: " + roots.length + " -> " + rootsToText(roots));
                } else {
                    writer.println("n = " + n + ", phi(n) = " + phi + ", roots: " + roots.length + ", smallest = " + roots[0]);
                }
            }
            if (n % 20000 == 0) {
                System.out.println("processed n up to " + n + " ...");
            }
        }
        writer.close();

        System.out.println("n = 2 .. " + limit);
        System.out.println("n with primitive roots: " + withRoots);
        System.out.println("n without primitive roots: " + withoutRoots);
        System.out.println("total number of primitive roots found: " + totalRoots);
        System.out.println("largest number of roots: " + biggestCount + " (n = " + biggestCountN + ")");
        System.out.println("count differs from phi(phi(n)): " + mismatches + " times");
        System.out.println("criterion check failed: " + criterionFailures + " times");
        System.out.println("time: " + (System.currentTimeMillis() - start) + " ms");
        System.out.println("result file: " + new File(fileName).getAbsolutePath() + " (full lists for n <= " + fullListLimit + ")");
    }

    public void selfCheck(long limit) {
        PrimitiveRootBruteForce bruteForce = new PrimitiveRootBruteForce();
        long mismatches = 0;
        for (long n = 2; n <= limit; n++) {
            long[] fast = service.findAll(n);
            long[] slow = bruteForce.findAllByDefinition(n);
            if (!Arrays.equals(fast, slow)) {
                mismatches++;
                System.out.println("Mismatch for n = " + n);
            }
        }
        System.out.println("Compared with the definition (order of every element) for n = 2 .. " + limit + ": mismatches = " + mismatches);
    }

    private String rootsToText(long[] roots) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < roots.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(roots[i]);
        }
        return sb.toString();
    }
}
