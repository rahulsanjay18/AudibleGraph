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

## #3 popping (stacked PR)
Cause (by reading + a numeric test, NOT by ear): each note restarted its sine at phase 0, so the waveform jumped at every boundary whenever the previous note ended mid-cycle (biggest jump measured 1.0 vs 0.14 legal). Fix: `MusicSheet.getArray()` carries the phase across notes. The old `graph_samples/*.wav` were not regenerated (binary files; Rahul to decide).

## #4 non-sinusoidal (stacked PR)
`Waveform` + `MusicSheet.setWaveform`; the written report is `docs/non-sinusoidal.md` (measured harmonics, loudness, aliasing caveat). Nothing here was judged by ear.
