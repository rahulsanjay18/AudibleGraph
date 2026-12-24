/**
 * Tone shapes for ticket #4. Each maps a phase (radians, any value) to a sample in [-1, 1].
 * All of them have the same peak, so they are comparable; see docs/non-sinusoidal.md for
 * the measured harmonic content and what it means for how a graph sounds.
 */
public enum Waveform {
    SINE,
    SQUARE,
    TRIANGLE,
    SAWTOOTH;

    public double sample(double phase) {
        // position inside one cycle, in [0, 1)
        double x = phase / (2 * Math.PI);
        x -= Math.floor(x);
        switch (this) {
            case SQUARE:
                return x < 0.5 ? 1.0 : -1.0;
            case TRIANGLE:
                return x < 0.25 ? 4 * x : (x < 0.75 ? 2 - 4 * x : 4 * x - 4);
            case SAWTOOTH:
                return 2 * x - 1;
            case SINE:
            default:
                return Math.sin(phase);
        }
    }

    /** Parses a name such as "square" (case-insensitive); throws IllegalArgumentException if unknown. */
    public static Waveform parse(String name) {
        return valueOf(name.trim().toUpperCase());
    }
}
