# >>> token-skill (auto-generated; do not edit) >>>
## Project map (token skill — graphify)
`graphify-out/graph.json` in this project is a code map. Goal: don't re-scan the project, spend fewer tokens.
- For code/architecture questions (where is it, what calls it, how does the flow go), BEFORE the first grep/read: `bash ~/.claude/skills/token/scripts/token.sh query "<question>" .` (it updates a stale map first, so answers never point at old names or lines). For a relationship use `graphify path "A" "B"`, for a single concept `graphify explain "X"`. Open raw files only for the lines the query points to. Pass this rule to every sub-agent that explores code.
- NEVER read/cat `graphify-out/graph.json` as a whole (hundreds of thousands of tokens). Use `GRAPH_REPORT.md` only for a high-level architecture overview.
- After changing code: `bash ~/.claude/skills/token/scripts/token.sh update .` (AST, no LLM, seconds). If the map is missing or "STALE", run `update` first.
- If the map looks wrong/incomplete, tell the user; don't silently fall back to raw scanning.
# <<< token-skill <<<

# >>> testing rule (project; mirrors the root CLAUDE.md) >>>
**New code or a bug fix:** use the `superpowers:test-driven-development` skill — write the failing test first, run it and watch it fail for the right reason, make the smallest change to pass, then rerun the whole suite.

**Test case design with more than one input:** use the `pict-test-designer` skill to build a pairwise PICT model before writing the tests, and keep the model file in the repo next to the tests.

**Before trusting a green suite:** break the code once with a known historical bug and confirm the suite goes red; then restore.

**Before telling the user to do the next action** (plug the USB into the player, insert a disc, power-cycle, run a command on the player), verify what they will run: it parses in the shell it will actually run under (`bash -n` / `sh -n`; the harness may use a different shell), the relevant suite is green (whole suite for a script change), and the file on the medium matches the verified source (size and SHA-256). State the expected log line or readback byte and the fallback, so a silent failure is distinguishable from success. If a check cannot run before the action, say so and name the risk. **Never ask for a hardware run on unverified experiment code** (30 Oct 2026, after two blank screens): anything that writes memory, installs ARM code or hands the player a pointer must ship with the dangerous step off by default (a `dryrun` file on the stick), and hand-written ARM stubs must be assembled, disassembled and emulated locally against a synthetic memory image before the stick moves — "it compiles" is not verification. **Eject the USB yourself** after the last copy and SHA-256 check with `diskutil eject "<volume>"`, and hand over an already-ejected stick — never leave ejection to the user (a stick pulled while mounted corrupted its FAT on 30 Oct 2026).

**Always give the full steps:** any instruction that involves touching hardware (USB into Mac or player, disc in/out, power-cycle, flash) is the complete numbered procedure from the current state — preconditions, every step, waits, what they will see, what to do if it fails, and what to report back. Never send only the next delta.

Probe tooling: `testing/inprocess-experiment/tests/` (`test_probe.py`, `probe_model.pict`, `run.sh`, `README.md`). Run `tests/run.sh`; copy a new probe jar to the USB only after it is green.
# <<< testing rule <<<
