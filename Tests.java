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
        poppingTests();
        waveformTests();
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

    // ---- ticket #3: popping between notes ----
    // A pop is a jump between two neighbouring samples much bigger than the signal itself can make.
    static double maxJump(double[] s) {
        double m = 0;
        for (int i = 1; i < s.length; i++) m = Math.max(m, Math.abs(s[i] - s[i - 1]));
        return m;
    }

    static void poppingTests() {
        // frequencies chosen so each note ends mid-cycle (the old code restarted the phase at 0 every note)
        double[] freqs = {440, 523.25, 660, 987.7, 301.3};
        MusicSheet sheet = new MusicSheet();
        for (double f : freqs) sheet.addNote(f, 0.0625);
        double[] s = sheet.getArray();

        // the steepest legal step of a sine of amplitude 1 at the highest frequency
        double legal = 2 * Math.PI * 987.7 / StdAudioConstants.RATE;
        check(maxJump(s) <= legal * 1.05, "no pop: biggest sample jump " + maxJump(s) + " <= " + legal);

        // length is exactly the sum of note durations (no stray extra sample per note)
        int expected = 0;
        for (double f : freqs) expected += (int) Math.round(StdAudioConstants.RATE * 0.0625);
        check(s.length == expected, "length " + s.length + " == " + expected);

        // amplitude never exceeds 1
        double peak = 0;
        for (double v : s) peak = Math.max(peak, Math.abs(v));
        check(peak <= 1.0 + 1e-12, "peak amplitude <= 1");

        // a single-note sheet still starts at phase 0 (sample 0 is 0)
        MusicSheet one = new MusicSheet();
        one.addNote(440, 0.01);
        near(one.getArray()[0], 0.0, 1e-12, "first sample of a sheet is 0");

        // an empty sheet gives an empty array
        check(new MusicSheet().getArray().length == 0, "empty sheet");
    }

    // ---- ticket #4: non-sinusoidal tone generators ----
    // Amplitude of harmonic k of a signal that is exactly one period long (DFT bin k).
    static double harmonic(double[] period, int k) {
        double re = 0, im = 0;
        int n = period.length;
        for (int i = 0; i < n; i++) {
            re += period[i] * Math.cos(2 * Math.PI * k * i / n);
            im += period[i] * Math.sin(2 * Math.PI * k * i / n);
        }
        return 2 * Math.hypot(re, im) / n;
    }

    static double[] onePeriod(Waveform w) {
        int n = 100;   // 441 Hz at 44100 Hz sampling is exactly 100 samples
        double[] p = new double[n];
        for (int i = 0; i < n; i++) p[i] = w.sample(2 * Math.PI * (i + 0.5) / n);
        return p;
    }

    static void waveformTests() {
        for (Waveform w : Waveform.values()) {
            double peak = 0;
            for (int i = 0; i < 1000; i++) peak = Math.max(peak, Math.abs(w.sample(i * 0.0137 - 3)));
            check(peak <= 1.0 + 1e-12 && peak > 0.99, w + " peaks at 1");
            near(w.sample(0.7), w.sample(0.7 + 2 * Math.PI), 1e-9, w + " is periodic");
        }
        // theory: sine has only the fundamental
        double[] sine = onePeriod(Waveform.SINE);
        near(harmonic(sine, 1), 1.0, 1e-9, "sine fundamental");
        near(harmonic(sine, 2), 0.0, 1e-9, "sine 2nd harmonic");
        near(harmonic(sine, 3), 0.0, 1e-9, "sine 3rd harmonic");
        // square: odd harmonics 4/(pi k), no even ones
        double[] sq = onePeriod(Waveform.SQUARE);
        near(harmonic(sq, 1), 4 / Math.PI, 0.02, "square h1");
        near(harmonic(sq, 3), 4 / (3 * Math.PI), 0.02, "square h3");
        near(harmonic(sq, 2), 0.0, 1e-9, "square h2");
        // triangle: odd harmonics 8/(pi^2 k^2)
        double[] tri = onePeriod(Waveform.TRIANGLE);
        near(harmonic(tri, 1), 8 / (Math.PI * Math.PI), 0.01, "triangle h1");
        near(harmonic(tri, 3), 8 / (9 * Math.PI * Math.PI), 0.01, "triangle h3");
        near(harmonic(tri, 2), 0.0, 1e-9, "triangle h2");
        // sawtooth: all harmonics 2/(pi k)
        double[] saw = onePeriod(Waveform.SAWTOOTH);
        near(harmonic(saw, 1), 2 / Math.PI, 0.02, "saw h1");
        near(harmonic(saw, 2), 1 / Math.PI, 0.02, "saw h2");
        // parse
        check(Waveform.parse(" Square ") == Waveform.SQUARE, "parse");
        throwsIllegalArgument(() -> Waveform.parse("noise"), "unknown waveform");

        // a sheet in each waveform stays continuous in phase and bounded
        for (Waveform w : Waveform.values()) {
            MusicSheet s = new MusicSheet();
            s.setWaveform(w);
            s.addNote(440, 0.05);
            s.addNote(660, 0.05);
            double peak = 0;
            for (double v : s.getArray()) peak = Math.max(peak, Math.abs(v));
            check(peak <= 1.0 + 1e-12, w + " sheet bounded");
        }
        // default stays sine (old behaviour)
        MusicSheet d = new MusicSheet();
        d.addNote(440, 0.01);
        MusicSheet e = new MusicSheet();
        e.setWaveform(Waveform.SINE);
        e.addNote(440, 0.01);
        check(java.util.Arrays.equals(d.getArray(), e.getArray()), "default waveform is sine");
    }
}

class StdAudioConstants { static final double RATE = 44100; }
