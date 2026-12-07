# Pi -- a small learning project

Compute pi to an arbitrary number of decimal places using the **Chudnovsky
algorithm**, evaluated in arbitrary-precision decimal (`java.math.BigDecimal`).

## Why BigDecimal and not `Math.sqrt` / `double`

`double` holds only ~15-16 significant decimal digits, so it can never produce
100 digits of pi -- and worse, it would silently pass the 3/5/10-place checks
then fail at 20 (past its precision). `BigDecimal.sqrt(MathContext)` computes
the root to as many digits as you ask for. The single square root in the formula
is `R = sqrt(640320^3)`.

## Algorithm

```
1/pi = 12 / sqrt(640320^3) * sum_{k>=0} (-1)^k (6k)! (545140134k + 13591409)
                                     / ((3k)! (k!)^3 640320^(3k/2))
```

With `R = sqrt(640320^3)` this becomes the clean, square-root-free-in-the-loop
form: `S = sum (-1)^k a_k (545140134k + 13591409) / R^k` and `pi = R / (12 S)`.
Results are **truncated** (not rounded) to the requested number of places.

## Build, run, test

```sh
cd ~/gwen/pi
javac Pi.java PiTest.java
java Pi 100            # print pi to 100 places
java PiTest            # run the 3/5/10/20-place checks; exits non-zero on failure
```

## Layout

| File       | Purpose                                        |
|------------|------------------------------------------------|
| `Pi.java`  | `pi(int places)` -- the Chudnovsky computation  |
| `PiTest.java` | Hand-rolled tests, no build tool needed      |
| `README.md` | This file                                       |
