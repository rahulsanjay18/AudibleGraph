#!/bin/bash
# Local gate (no GitHub Actions): compile and run the sound-card-free tests.
set -e
cd "$(dirname "$0")/.."
nice -n 15 make check
