# Pi -- a small learning project

Compute pi to an arbitrary number of decimal places using the **Chudnovsky
algorithm**, evaluated in arbitrary-precision decimal (`java.math.BigDecimal`).
Built as a standard **Maven** project: one command, `mvn install`, compiles the
code, runs the JUnit tests, and (only if they pass) packages the jar.

## Why BigDecimal and not `Math.sqrt` / `double`

`double` holds only ~15-16 significant decimal digits, so it can never produce
100 digits of pi -- and worse, it would silently pass the 3/5/10-place checks
then fail at 20 (past its precision). `BigDecimal.sqrt(MathContext)` computes
the root to as many digits as you ask for. The formula needs just one square
root, `sqrt(10005)`, which we compute with `BigDecimal.sqrt`.

## Algorithm

Chudnovsky's "1/pi" form (converges ~14 digits of pi per term):

```
1/pi = sqrt(10005) / 4270934400 * sum_{k>=0}
            (-1)^k (6k)! (545140134k + 13591409)
                 / ((3k)! (k!)^3 640320^(3k))
```

so `pi = 4270934400 / (sqrt(10005) * S)`, where
`S = sum (-1)^k a_k (545140134k + 13591409) / 640320^(3k)` and
`a_k = (6k)! / ((3k)! (k!)^3)`.

The factorial ratio `a_k`, the term numerator, and the denominator
`640320^(3k)` are all exact integers, so the code keeps them in `BigInteger`
and only switches to `BigDecimal` for `sqrt(10005)` and the divisions. `a_k`
is advanced by its exact integer ratio
`a_{k+1} = a_k * 8(6k+5)(6k+3)(6k+1) / (k+1)^3`. Results are **truncated**
(not rounded) to the requested number of places.

## Layout

| File                         | Purpose                                            |
|------------------------------|----------------------------------------------------|
| `pom.xml`                    | Maven build: Java 25 target, JUnit 5, Surefire     |
| `src/main/java/Pi.java`      | `pi(int places)` -- the Chudnovsky computation      |
| `src/test/java/PiTest.java`  | JUnit 5 tests, run automatically by Surefire        |
| `README.md`                  | This file                                           |

## Build, run, test

```sh
cd ~/gwen/pi

mvn install          # compile main + test, run the JUnit tests, package the jar
mvn test             # just the test phase (same checks)
java -cp target/classes Pi 100    # optional: print pi to 100 places (needs a build + java on PATH)
```

A green `mvn install` (BUILD SUCCESS) means all four tests -- pi at 3, 5, 10 and
20 decimal places -- passed.

## Notes on the environment

`mvn` is on your PATH, but the bare `java`/`javac` commands are the macOS stubs
(no runtime behind them yet), because Homebrew's `openjdk` is *keg-only*. If you
want `java`/`javac` available directly, add this to `~/.zshrc` and reload the
shell:

```sh
export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

`mvn` does not need this -- it locates the JDK on its own -- but `java Pi 100`
style commands do.
