/**
 * Hand-rolled tests for {@link Pi} -- no JUnit, no build tool, just `java PiTest`.
 *
 * Each case compares Pi.pi(n) to the known truncated value of pi at n decimal
 * places (we truncate, not round). The process exits non-zero if any test fails,
 * so it can gate a build or a shell check.
 */
public class PiTest {

    // {n, expected-truncated-pi}
    private static final String[][] CASES = {
        {"3",  "3.141"},
        {"5",  "3.14159"},
        {"10", "3.1415926535"},
        {"20", "3.14159265358979323846"},
    };

    public static void main(String[] args) {
        int failures = 0;
        for (String[] c : CASES) {
            int n = Integer.parseInt(c[0]);
            String expected = c[1];
            String actual = Pi.pi(n);
            boolean ok = expected.equals(actual);
            System.out.printf("%-4s  pi(%-3d)  expected %s%n",
                    ok ? "PASS" : "FAIL", n, expected);
            if (!ok) {
                System.out.printf("       actual   %s%n", actual);
                failures++;
            }
        }
        System.out.println();
        if (failures == 0) {
            System.out.println("All " + CASES.length + " tests passed.");
        } else {
            System.out.println(failures + " of " + CASES.length + " tests FAILED.");
            System.exit(1);
        }
    }
}
