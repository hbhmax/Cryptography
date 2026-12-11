package numbertheory;

import java.math.BigInteger;

public class NumberTheoryService {
    private GcdCalculator euclidGcdCalculator;
    private GcdCalculator binaryGcdCalculator;
    private ExtendedGcdCalculator extendedGcdCalculator;
    private ModularExponentiation modularExponentiation;
    private LegendreSymbolCalculator legendreSymbolCalculator;
    private JacobiSymbolCalculator jacobiSymbolCalculator;
    private Factorizer factorizer;
    private EulerTotientCalculator eulerTotientByDefinitionCalculator;
    private EulerTotientCalculator eulerTotientByFactorizationCalculator;
    private EulerTotientCalculator eulerTotientByFourierCalculator;
    private CarmichaelFunctionCalculator carmichaelFunctionCalculator;

    public NumberTheoryService() {
        euclidGcdCalculator = new EuclidGcdCalculator();
        binaryGcdCalculator = new BinaryGcdCalculator();
        extendedGcdCalculator = new ExtendedEuclidGcdCalculator();
        modularExponentiation = new BinaryModularExponentiation();
        legendreSymbolCalculator = new LegendreSymbolCalculator(modularExponentiation);
        jacobiSymbolCalculator = new JacobiSymbolCalculator();
        factorizer = new Factorizer();
        eulerTotientByDefinitionCalculator = new EulerTotientByDefinitionCalculator(euclidGcdCalculator);
        eulerTotientByFactorizationCalculator = new EulerTotientByFactorizationCalculator(factorizer);
        eulerTotientByFourierCalculator = new EulerTotientByFourierCalculator(euclidGcdCalculator);
        carmichaelFunctionCalculator = new CarmichaelFunctionCalculator(factorizer, euclidGcdCalculator);
    }

    public BigInteger gcdEuclid(BigInteger a, BigInteger b) {
        return euclidGcdCalculator.gcd(a, b);
    }

    public BigInteger gcdBinary(BigInteger a, BigInteger b) {
        return binaryGcdCalculator.gcd(a, b);
    }

    public BezoutResult gcdExtended(BigInteger a, BigInteger b) {
        return extendedGcdCalculator.extendedGcd(a, b);
    }

    public BigInteger modPow(BigInteger base, BigInteger exponent, BigInteger modulus) {
        return modularExponentiation.modPow(base, exponent, modulus);
    }

    public int legendreSymbol(BigInteger a, BigInteger p) {
        return legendreSymbolCalculator.legendreSymbol(a, p);
    }

    public int jacobiSymbol(BigInteger a, BigInteger n) {
        return jacobiSymbolCalculator.jacobiSymbol(a, n);
    }

    public BigInteger eulerTotientByDefinition(BigInteger n) {
        return eulerTotientByDefinitionCalculator.calculate(n);
    }

    public BigInteger eulerTotientByFactorization(BigInteger n) {
        return eulerTotientByFactorizationCalculator.calculate(n);
    }

    public BigInteger eulerTotientByFourier(BigInteger n) {
        return eulerTotientByFourierCalculator.calculate(n);
    }

    public BigInteger carmichaelFunction(BigInteger n) {
        return carmichaelFunctionCalculator.calculate(n);
    }

    public GcdCalculator getGcdCalculator() {
        return euclidGcdCalculator;
    }

    public ExtendedGcdCalculator getExtendedGcdCalculator() {
        return extendedGcdCalculator;
    }

    public ModularExponentiation getModularExponentiation() {
        return modularExponentiation;
    }

    public JacobiSymbolCalculator getJacobiSymbolCalculator() {
        return jacobiSymbolCalculator;
    }
}
