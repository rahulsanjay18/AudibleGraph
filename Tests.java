/**
 * Dependency-free tests: run with `make check` (or javac *.java && java -ea Tests).
 * Exits with status 1 if any check fails. Does not touch the sound card.
 */
public class Tests {
    static int checks = 0;
    static int failures = 0;

    static void check(boolean ok, String what) {
        checks++;
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + what);
        }
    }

    static void near(double actual, double expected, double tol, String what) {
        check(Math.abs(actual - expected) <= tol, what + " (got " + actual + ", expected " + expected + ")");
    }

    static void throwsIllegalArgument(Runnable r, String what) {
        checks++;
        try {
            r.run();
            failures++;
            System.out.println("FAIL: " + what + " did not throw");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    public static void main(String[] args) {
        polynomialTests();
        System.out.println(checks + " checks, " + failures + " failed");
        System.exit(failures == 0 ? 0 : 1);
    }

    // ---- ticket #2: polynomial notes ----
    static void polynomialTests() {
        // The existing Bernoulli-based getPolynomialNote(p, n) equals n^p for the supported degrees.
        for (int p = 1; p <= 7; p++) {
            for (int n = 1; n <= 12; n++) {
                near(NoteGenerator.getPolynomialNote(p, n), Math.pow(n, p), 1e-6 * Math.pow(n, p) + 1e-9,
                        "legacy getPolynomialNote(" + p + "," + n + ")");
            }
        }

        near(NoteGenerator.getPolynomialNote(0, 5), 0, 1e-12, "legacy p=0 contributes nothing (pinned)");

        // General polynomial: coefficients lowest degree first: 3 + 2t + t^2 at t = 4 is 27
        near(NoteGenerator.polynomial(new double[]{3, 2, 1}, 4), 27, 1e-12, "polynomial 3+2t+t^2 at 4");
        near(NoteGenerator.polynomial(new double[]{5}, 100), 5, 1e-12, "constant polynomial");
        near(NoteGenerator.polynomial(new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 1}, 2), 512, 1e-9, "t^9 (degree above the old limit)");
        near(NoteGenerator.polynomial(new double[]{1, -1}, 3), -2, 1e-12, "negative slope");
        throwsIllegalArgument(() -> NoteGenerator.polynomial(new double[]{}, 1), "empty coefficients");
        throwsIllegalArgument(() -> NoteGenerator.polynomial(null, 1), "null coefficients");

        // Parsing "c0,c1,c2" text used by Main
        double[] c = NoteGenerator.parseCoefficients("440, 2,0.5");
        check(c.length == 3 && c[0] == 440 && c[1] == 2 && c[2] == 0.5, "parseCoefficients");
        throwsIllegalArgument(() -> NoteGenerator.parseCoefficients("1,x"), "bad coefficient text");

        // A frequency curve for the sheet: stays within [lo, hi] and has the requested number of notes
        double[] f = NoteGenerator.frequencies(new double[]{440, 0, 1}, 20, 20, 5000);
        check(f.length > 0 && f.length <= 20, "frequencies: note count within request");
        for (double v : f) check(v >= 20 && v <= 5000, "frequencies stay in audible window");
    }
}
