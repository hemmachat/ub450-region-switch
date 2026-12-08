#!/usr/bin/env python3
"""Tests for make-usb.py (the guided USB builder).

Runs the builder non-interactively against temporary directories and checks
exactly what lands on the stick for each method, including rejection of unsafe
values. No player and no firmware build is needed: Method 3 is exercised with
a prebuilt jar passed via --jar.

The 15 matrix cases are generated from tests/setup_usb.pict (PICT,
pairwise); the method-to-stick layouts follow the README:
  Method 1 = automatic helper (BDJ-auto.jar + auto_scan.txt/auto_enable.txt)
  Method 2 = per-disc value (BDJ-auto.jar + psr20_value.txt, no auto flags)
  Method 3 = region switcher (a built BDJ.jar + --bd/--dvd)

Run: python3 tests/test_setup_usb.py
"""
import hashlib
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
TOOL = os.path.join(REPO, "make-usb.py")
USB = os.path.join(REPO, "usb-files")

PASS = 0
FAIL = 0


def check(name, fn):
    global PASS, FAIL
    try:
        fn()
        PASS += 1
        print("PASS " + name)
    except AssertionError as e:
        FAIL += 1
        print("FAIL " + name + ": " + str(e))


def run(args):
    return subprocess.run([sys.executable, TOOL] + args, capture_output=True, text=True)


def sha(path):
    return hashlib.sha256(open(path, "rb").read()).hexdigest()


def first_line(path):
    with open(path) as f:
        return f.readline().strip()


def fresh_dir(prefix):
    return tempfile.mkdtemp(prefix=prefix)


def assert_method1_layout(d, psr20):
    assert sha(os.path.join(d, "BDJ.jar")) == sha(os.path.join(USB, "BDJ-auto.jar")), \
        "Method 1 BDJ.jar must be BDJ-auto.jar"
    assert sha(os.path.join(d, "run.sh")) == sha(os.path.join(USB, "run.sh")), "run.sh mismatch"
    assert os.path.getsize(os.path.join(d, "BDJ_DEBUG")) == 0, "BDJ_DEBUG must be empty"
    assert os.path.getsize(os.path.join(d, "auto_scan.txt")) == 0, "auto_scan.txt missing/not empty"
    assert os.path.getsize(os.path.join(d, "auto_enable.txt")) == 0, "auto_enable.txt missing/not empty"
    assert first_line(os.path.join(d, "bd_region.txt")) == "3", "bd_region must be 3"
    assert first_line(os.path.join(d, "psr20_value.txt")) == str(psr20), "psr20 value not written"
    assert os.path.getsize(os.path.join(d, "dvd_region.txt")) == 0, "dvd_region must be empty"


def assert_method2_layout(d, psr20):
    assert sha(os.path.join(d, "BDJ.jar")) == sha(os.path.join(USB, "BDJ-auto.jar")), \
        "Method 2 BDJ.jar must be BDJ-auto.jar"
    assert sha(os.path.join(d, "run.sh")) == sha(os.path.join(USB, "run.sh")), "run.sh mismatch"
    assert os.path.getsize(os.path.join(d, "BDJ_DEBUG")) == 0, "BDJ_DEBUG must be empty"
    assert not os.path.exists(os.path.join(d, "auto_scan.txt")), "Method 2 must not start the scan"
    assert not os.path.exists(os.path.join(d, "auto_enable.txt")), "Method 2 must not enable auto"
    assert first_line(os.path.join(d, "bd_region.txt")) == "3", "bd_region must be 3"
    assert first_line(os.path.join(d, "psr20_value.txt")) == str(psr20), "psr20 value not written"
    assert os.path.getsize(os.path.join(d, "dvd_region.txt")) == 0, "dvd_region must be empty"


def assert_method3_layout(d, jar_path, bd, dvd):
    assert sha(os.path.join(d, "BDJ.jar")) == sha(jar_path), "BDJ.jar must be the given jar"
    assert os.path.exists(os.path.join(d, "run.sh")), "run.sh missing"
    assert os.path.exists(os.path.join(d, "diag.sh")), "diag.sh missing"
    assert os.path.exists(os.path.join(d, "USB-README.txt")), "USB-README.txt missing"
    assert first_line(os.path.join(d, "bd_region.txt")) == str(bd), "bd value not written"
    if dvd == "skip":
        assert os.path.getsize(os.path.join(d, "dvd_region.txt")) == 0, "dvd skip must be an empty file"
    else:
        assert first_line(os.path.join(d, "dvd_region.txt")) == str(dvd), "dvd value not written"


# Generated from tests/setup_usb.pict: (Method, Psr20, Bd, Dvd, Jar, expect_ok)
CASES = [
    ("M3", "7", "1", "7", "present", False),
    ("M3", "7", "1", "skip", "missing", False),
    ("M3", "7", "4", "0", "present", True),
    ("M3", "7", "1", "0", "missing", False),
    ("M1", "8", "1", "skip", "present", False),
    ("M2", "1", "1", "skip", "present", True),
    ("M3", "7", "7", "skip", "missing", False),
    ("M2", "8", "1", "skip", "present", False),
    ("M3", "7", "4", "skip", "missing", False),
    ("M3", "7", "4", "7", "missing", False),
    ("M1", "1", "1", "skip", "present", True),
    ("M3", "7", "7", "0", "present", False),
    ("M1", "7", "1", "skip", "present", True),
    ("M2", "7", "1", "skip", "present", True),
    ("M3", "7", "7", "7", "present", False),
]


def test_pict_matrix():
    for method, psr20, bd, dvd, jar, expect_ok in CASES:
        d = fresh_dir("usb_case_")
        jar_path = os.path.join(d, "built.jar")
        open(jar_path, "wb").write(b"FAKEJAR")
        tail = ["--method", method[-1], "--usb", d, "--yes"]
        if method == "M3":
            tail += ["--bd", bd, "--dvd", dvd,
                     "--jar", jar_path if jar == "present" else os.path.join(d, "missing.jar")]
        else:
            tail += ["--psr20", psr20]
        p = run(tail)
        label = " ".join([method, psr20, bd, dvd, jar])
        if not expect_ok:
            assert p.returncode != 0, label + " must be refused: " + p.stdout[-300:]
            continue
        assert p.returncode == 0, label + " failed: " + p.stderr[-400:]
        if method == "M1":
            assert_method1_layout(d, psr20)
        elif method == "M2":
            assert_method2_layout(d, psr20)
        else:
            assert_method3_layout(d, jar_path, bd, dvd)


def test_refusal_messages():
    d = fresh_dir("usb_msg_")
    p = run(["--method", "1", "--usb", d, "--yes", "--psr20", "255"])
    assert p.returncode != 0, "255 must be refused"
    assert "7" in (p.stdout + p.stderr), "the refusal must mention the 7 limit"
    d2 = fresh_dir("usb_msg2_")
    p2 = run(["--method", "3", "--usb", d2, "--yes", "--bd", "1", "--dvd", "skip",
              "--jar", os.path.join(d2, "does-not-exist.jar")])
    assert p2.returncode != 0, "a missing jar must fail"
    assert "BDJ.jar" in (p2.stdout + p2.stderr), "the error must say how to get BDJ.jar"


def test_defaults():
    # No --method: the recommended Method 1 (automatic) stick.
    d = fresh_dir("usb_default_")
    p = run(["--usb", d, "--yes"])
    assert p.returncode == 0, p.stderr[-300:]
    assert_method1_layout(d, 1)
    # Method 3 defaults: region 1, DVD skipped, the repository's BDJ.jar.
    d2 = fresh_dir("usb_m3_default_")
    p2 = run(["--method", "3", "--usb", d2, "--yes"])
    assert p2.returncode == 0, p2.stderr[-300:]
    assert sha(os.path.join(d2, "BDJ.jar")) == sha(os.path.join(USB, "BDJ.jar")), \
        "Method 3 default must use usb-files/BDJ.jar"
    assert first_line(os.path.join(d2, "bd_region.txt")) == "1", "Method 3 default BD must be 1"
    assert os.path.getsize(os.path.join(d2, "dvd_region.txt")) == 0, "Method 3 default DVD must be skipped"


def test_rebuild_over_method1_clears_auto_flags():
    d = fresh_dir("usb_rebuild_")
    p = run(["--method", "1", "--usb", d, "--yes"])
    assert p.returncode == 0, p.stderr[-300:]
    p = run(["--method", "2", "--usb", d, "--yes"])
    assert p.returncode == 0, p.stderr[-300:]
    assert_method2_layout(d, 1)


def test_refuses_missing_target():
    p = run(["--method", "1", "--usb", "/nonexistent/usb/path", "--yes"])
    assert p.returncode != 0, "a missing target must fail"


def test_no_input_gives_a_clean_message():
    # Running without a terminal must not dump a Python traceback.
    p = subprocess.run([sys.executable, TOOL], capture_output=True, text=True, input="")
    assert p.returncode != 0, "a no-input run must fail"
    assert "Traceback" not in p.stderr, "no traceback for the user to see"
    assert "make-usb" in (p.stdout + p.stderr).lower() or "--method" in (p.stdout + p.stderr), \
        "the message must say how to run it non-interactively"


def main():
    check("PICT matrix: methods, values, jar presence", test_pict_matrix)
    check("refusal messages mention the limit", test_refusal_messages)
    check("defaults pick Method 1 and Method 3's safe values", test_defaults)
    check("Method 2 over a Method 1 stick clears the auto flags",
          test_rebuild_over_method1_clears_auto_flags)
    check("builder refuses a missing target", test_refuses_missing_target)
    check("no-input run fails cleanly", test_no_input_gives_a_clean_message)
    print("\n%d/%d passed" % (PASS, PASS + FAIL))
    return 0 if FAIL == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
