import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Pi to an arbitrary number of decimal places, computed with the Chudnovsky
 * algorithm in arbitrary-precision decimal (java.math.BigDecimal).
 *
 * Chudnovsky (verified numerically):
 *
 *   1/pi = 12 / sqrt(640320^3) * sum_{k>=0} (-1)^k (6k)! (545140134k + 13591409)
 *                                             / ((3k)! (k!)^3 640320^(3k/2))
 *
 * We isolate the single square root by letting R = sqrt(640320^3) = 640320^(3/2),
 * so 640320^(3k/2) = R^k, which gives:
 *
 *   S  = sum_{k>=0} (-1)^k * a_k * (545140134k + 13591409) / R^k,   a_k = (6k)! / ((3k)! (k!)^3)
 *   pi = R / (12 * S)
 *
 * All arithmetic is BigDecimal at precision (places + GUARD); the final result is
 * truncated to `places` digits. Standard library only -- no external dependencies.
 */
public class Pi {

    private static final BigInteger C = BigInteger.valueOf(640320L);
    private static final BigDecimal A = BigDecimal.valueOf(545140134L);
    private static final BigDecimal B = BigDecimal.valueOf(13591409L);
    private static final BigDecimal TWELVE = BigDecimal.valueOf(12L);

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

        // R = sqrt(640320^3) -- the single square root in the formula.
        BigDecimal r = C.pow(3).toBigDecimal().sqrt(mc);

        // Chudnovsky yields ~14 digits per term on average, but the early terms
        // converge slower; ~5 digits/term is a safe conservative bound for the count.
        int terms = (places + GUARD) / 5 + 5;

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal a = BigDecimal.ONE;      // a_k = (6k)! / ((3k)! (k!)^3)
        BigDecimal rPow = BigDecimal.ONE;    // R^k
        for (int k = 0; k < terms; k++) {
            BigDecimal b = A.multiply(BigDecimal.valueOf(k)).add(B);   // 545140134k + 13591409
            BigDecimal term = a.multiply(b).divide(rPow, mc);         // a_k * b_k / R^k
            sum = (k % 2 == 0) ? sum.add(term, mc) : sum.subtract(term, mc);

            int k1 = k + 1;
            // a_{k+1} = a_k * 8(6k+5)(6k+3)(6k+1) / (k+1)^3   (an exact integer ratio)
            a = a.multiply(BigDecimal.valueOf(8L))
                 .multiply(BigDecimal.valueOf(6L * k1 - 1))
                 .multiply(BigDecimal.valueOf(6L * k1 - 3))
                 .multiply(BigDecimal.valueOf(6L * k1 - 5))
                 .divide(BigDecimal.valueOf(k1).pow(3), mc);
            rPow = rPow.multiply(r, mc);
        }

        // pi = R / (12 * S), truncated to `places` digits.
        BigDecimal pi = r.divide(TWELVE.multiply(sum, mc), mc);
        return pi.setScale(places, RoundingMode.DOWN).toString();
    }

    public static void main(String[] args) {
        int places = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        System.out.println(Pi.pi(places));
    }
}
