# Tests

Run from the repo root. The player is not needed: the harnesses build fake
config and USB trees.

- `test_run.sh` — offset detection and read/write helpers (32 assertions).
- `test_pairwise.sh` — 27-case PICT pairwise suite for the fake config writer (154 assertions).
- `test_eeprom_pairwise.sh` — end-to-end tests for the v5.10 EEPROM guard: opt-in
  file, no-op skip, single match, ambiguous matches, invalid/mismatched values,
  IR byte, backup, write and RESTORE (54 assertions). It runs the real `run.sh`
  against fake device files through the `EEPROM_CANDIDATES` hook and needs `zsh`.
- `test_targets_pict.sh` — 66-case PICT pairwise suite plus 24 seeded cases for
  `bd_region.txt` / `dvd_region.txt` parsing, validation, writes and RESTORE
  (651 assertions). It runs the real `run.sh` end-to-end and needs `zsh`
  (macOS dash has no `printf '\x..'`); `sync` is stubbed because the test checks
  bytes and result files, not durability. The PICT model is in the file header.
- `test_us_portability.sh` — simulates the US player's stripped busybox (no
  `strings`, `od` prints nothing, no `timeout`) and checks `run.sh` still finds
  the region keys and writes the Blu-ray byte (5 assertions).
- `test_tmo.sh` — extracts the `tmo` helper from `run.sh` and checks piped
  stdin, kill-on-timeout and exit-code passthrough (4 assertions).
- `test_setup_usb.py` — `make-usb.py`: the PICT pairwise matrix in
  `setup_usb.pict` (methods 1/2/3, fallback values, jar presence), all three
  stick layouts with the helper jar copied byte-for-byte, the defaults,
  missing target and a clean no-input message (6 checks).
- `test_build_py.py`, `test_diag_sh.py` — `build/build.py` and `diag.sh`
  (5 + 2 checks).
- `persistence-test-run.sh`, `watch-region.sh`, `au-validation-run.sh` — one-off
  player-side diagnostics, not part of the local suite.

Run everything:

```sh
for t in tests/test_*.sh; do sh "$t" || exit 1; done
for t in tests/test_*.py; do python3 -I "$t" || exit 1; done
```
