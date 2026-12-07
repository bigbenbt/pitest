import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Pi to an arbitrary number of decimal places, computed with the Chudnovsky
 * algorithm in arbitrary precision using only java.math (standard library).
 *
 * Chudnovsky ("1/pi" form, as written on Wikipedia):
 *
 *   1/pi = sqrt(10005) / 4270934400 * sum_{k>=0}
 *              (-1)^k (6k)! (545140134k + 13591409)
 *                   / ((3k)! (k!)^3 640320^(3k))
 *
 * so  pi = 4270934400 / (sqrt(10005) * S), where
 *   S   = sum_{k>=0} (-1)^k a_k (545140134k + 13591409) / 640320^(3k),
 *   a_k = (6k)! / ((3k)! (k!)^3).
 *
 * Design: the factorial ratio a_k, the term numerator a_k*b_k, and the
 * denominator 640320^(3k) are all EXACT integers, so we keep them in
 * BigInteger and only switch to BigDecimal for the one irrational square
 * root, sqrt(10005), and the final divisions. a_k is advanced by its exact
 * integer ratio
 *
 *   a_{k+1} = a_k * 8(6k+5)(6k+3)(6k+1) / (k+1)^3.
 *
 * The result is truncated (not rounded) to `places` digits.
 */
public class Pi {

    private static final BigInteger C  = BigInteger.valueOf(640320L);
    private static final BigInteger C3 = C.pow(3);                         // 640320^3, exact
    private static final BigInteger NUM = BigInteger.valueOf(4270934400L);  // prefactor numerator
    private static final BigInteger A  = BigInteger.valueOf(545140134L);
    private static final BigInteger B  = BigInteger.valueOf(13591409L);

    // Extra precision beyond the requested digits, so the final truncation is safe.
    private static final int GUARD = 10;

    /** Pi with exactly {@code places} digits after the decimal point, truncated. */
    public static String pi(int places) {
        if (places < 0) {
            throw new IllegalArgumentException("places must be >= 0");
        }
        if (places == 0) {
            return "3";
        }

        // Work at places + GUARD digits; truncate down to places at the very end.
        MathContext mc = new MathContext(places + GUARD, RoundingMode.HALF_EVEN);

        // The single square root in the formula.
        BigDecimal sqrt10005 = BigDecimal.valueOf(10005L).sqrt(mc);

        // Chudnovsky gains ~14 digits of pi per term, so ~5 terms per requested
        // digit is a safe (slightly conservative) count.
        int terms = (places + GUARD) / 5 + 5;

        BigDecimal sum = BigDecimal.ZERO;
        BigInteger a = BigInteger.ONE;      // a_k = (6k)! / ((3k)! (k!)^3), exact
        BigInteger denom = BigInteger.ONE;   // 640320^(3k), exact

        for (int k = 0; k < terms; k++) {
            BigInteger b = A.multiply(BigInteger.valueOf(k)).add(B);       // 545140134k + 13591409
            // term = a_k * b_k / 640320^(3k), as a BigDecimal division
            BigDecimal term = new BigDecimal(a.multiply(b))
                              .divide(new BigDecimal(denom), mc);
            sum = (k % 2 == 0) ? sum.add(term, mc) : sum.subtract(term, mc);

            int k1 = k + 1;
            // a_{k+1} = a_k * 8(6k+5)(6k+3)(6k+1) / (k+1)^3   (exact integer ratio)
            a = a.multiply(BigInteger.valueOf(8L))
                 .multiply(BigInteger.valueOf(6L * k1 - 1))
                 .multiply(BigInteger.valueOf(6L * k1 - 3))
                 .multiply(BigInteger.valueOf(6L * k1 - 5))
                 .divide(BigInteger.valueOf(k1).pow(3));
            denom = denom.multiply(C3);
        }

        // pi = 4270934400 / (sqrt(10005) * S), truncated to `places` digits.
        BigDecimal pi = new BigDecimal(NUM)
                           .divide(sqrt10005.multiply(sum, mc), mc);
        return pi.setScale(places, RoundingMode.DOWN).toString();
    }

    public static void main(String[] args) {
        int places = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        System.out.println(Pi.pi(places));
    }
}
