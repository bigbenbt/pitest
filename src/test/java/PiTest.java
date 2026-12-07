import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Pi}, run by Maven Surefire during `mvn test` / `mvn install`.
 *
 * Each case compares Pi.pi(n) to the known truncated value of pi at n decimal
 * places. We truncate, not round (see {@link Pi#pi(int)}), so the expected
 * values are pi with digits simply dropped past the requested count:
 *
 *   3  -> 3.141
 *   5  -> 3.14159
 *   10 -> 3.1415926535
 *   20 -> 3.14159265358979323846
 *
 * A single mismatch makes assertEquals throw, which Surefire reports as a failed
 * test and fails the whole build -- so a green `mvn install` means every case
 * passed.
 */
public class PiTest {

    // {n, expected-truncated-pi}
    private static final String[][] CASES = {
        {"3",  "3.141"},
        {"5",  "3.14159"},
        {"10", "3.1415926535"},
        {"20", "3.14159265358979323846"},
    };

    @Test
    void piIsTruncatedToTheRequestedPlaces() {
        for (String[] c : CASES) {
            int n = Integer.parseInt(c[0]);
            String expected = c[1];
            String actual = Pi.pi(n);
            System.out.printf("%-4s  pi(%-3d)  expected %s%n",
                    expected.equals(actual) ? "PASS" : "FAIL", n, expected);
            if (!expected.equals(actual)) {
                System.out.printf("       actual   %s%n", actual);
            }
            assertEquals(expected, actual, "pi(" + n + ") truncated to " + n + " places");
        }
    }
}
