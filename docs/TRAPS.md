# AudibleGraph traps
- `StdAudio` opens the sound card in a static initialiser: touching `StdAudio.play`/`close` on a machine without audio can throw. Tests avoid it (`SAMPLE_RATE` is a compile-time constant so it does not trigger it).
- Legacy `NoteGenerator.getPolynomialNote(p, n)` is just n^p computed through Faulhaber/Bernoulli sums; it only supports p up to 7 (its table had a wrong entry for B7, fixed) and overflows int for large inputs. Use `polynomial()`.
- `Note` generates `n + 1` samples per note (one more than duration * rate): a possible contributor to the pop, see the #3 PR.
