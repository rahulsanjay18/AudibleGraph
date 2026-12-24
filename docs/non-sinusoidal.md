# Report: non-sinusoidal tone generators (ticket #4)

Question from the ticket: "I have a guess that this impacts the amplitude but I have no idea."

## Short answer
The tone shape (waveform) does not change the pitch, and it does not have to change the peak amplitude. It changes the **timbre** (which harmonics are present) and, at the same peak, the **loudness** (RMS). Pitch is still set by the repetition rate, so the graph (frequency over time) is still heard the same way.

## Measured here
Computed by `Tests.harmonic` on one exact period (100 samples, 441 Hz at 44100 Hz); all waveforms have peak 1. Numbers are amplitudes of harmonics 1 to 7.

| waveform | RMS | h1 | h2 | h3 | h4 | h5 | h6 | h7 |
|---|---|---|---|---|---|---|---|---|
| sine | 0.707 | 1.000 | 0 | 0 | 0 | 0 | 0 | 0 |
| square | 1.000 | 1.273 | 0 | 0.425 | 0 | 0.256 | 0 | 0.183 |
| triangle | 0.577 | 0.810 | 0 | 0.090 | 0 | 0.032 | 0 | 0.016 |
| sawtooth | 0.577 | 0.637 | 0.319 | 0.213 | 0.160 | 0.128 | 0.107 | 0.092 |

These match the textbook series (square 4/(pi k) for odd k; triangle 8/(pi^2 k^2) for odd k; sawtooth 2/(pi k)), which the tests check.

## What this means for AudibleGraph (reasoning, NOT listened to)
- At equal peak a square wave is about 1.4x louder than a sine (RMS 1.0 vs 0.707, about +3 dB); triangle and sawtooth are quieter (about -1.8 dB). If you swap waveforms, normalise by RMS or the loudness will jump and could be mistaken for part of the graph.
- Sawtooth and square have strong upper harmonics, so they sound brighter/buzzier; the triangle is close to a sine. For telling graphs apart by ear, a plain sine is the cleanest pitch cue; richer shapes might make slow pitch changes easier to follow (a guess).
- ALIASING CAVEAT: these shapes are computed naively (not band-limited). When the fundamental is high (the polynomial notes can reach 20 kHz), harmonics above 22.05 kHz fold back down as inaudible-looking-but-audible wrong tones. For square/sawtooth keep frequencies low or add band-limiting before trusting them.

## What was built
`Waveform` (SINE, SQUARE, TRIANGLE, SAWTOOTH), `MusicSheet.setWaveform`, and `java -cp out Main "440,2,1" out.wav square`. Default is still SINE, byte-for-byte the old behaviour of the sheet.

## Not done
No listening test, no band-limited synthesis, no RMS normalisation option.
