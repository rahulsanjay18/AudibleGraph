# AudibleGraph status

## Pick up here
Dec 2026 legacy pass (Claude Sonnet), stacked PRs in this order:
1. general polynomials (#2): `NoteGenerator.polynomial`, `Main` takes coefficients.
2. popping between notes (#3): phase-continuous notes.
3. non-sinusoidal tone generators (#4): waveforms plus a short written report.

## Verified
`make check` passes on Java 21 (no audio hardware needed).

## Not verified
Listening tests. The pop fix and waveform differences are checked by numbers (sample jumps, harmonic content), not by ear.
