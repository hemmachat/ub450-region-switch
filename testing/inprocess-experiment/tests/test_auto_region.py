#!/usr/bin/env python3
"""Tests for the auto region helper: the disc scanner and the jar.

The scanner reads a disc's BD-J JARs and returns the region bits its own
check uses (1=A, 2=B, 4=C). Samples: the Chernobyl (A+B) and Jigsaw
(Lionsgate, locked A) JARs copied from the player.

Run: python3 testing/inprocess-experiment/tests/test_auto_region.py
"""
import os
import re
import shutil
import struct
import subprocess
import tempfile
import unittest
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
EXP = os.path.dirname(HERE)
REPO = os.path.dirname(os.path.dirname(EXP))
SRC = os.path.join(EXP, "AutoRegionPatch.java")
BDJ = os.path.join(REPO, "analysis", ".bdj-root", "classes")
SAMPLES = {
    "chernobyl": (os.path.join(REPO, "analysis", "chernobyl-disc"), {1, 2}),
    "jigsaw": (os.path.join(REPO, "analysis", "jigsaw-disc"), {1, 2, 4}),
}


def jars(d):
    return sorted(os.path.join(d, n) for n in os.listdir(d) if n.endswith(".jar"))


def detect(jar_paths):
    tmp = tempfile.mkdtemp(prefix="autoreg_")
    try:
        subprocess.run(["javac", "--release", "8", "-cp", BDJ, "-d", tmp, SRC], check=True)
        p = subprocess.run(["java", "-cp", tmp + os.pathsep + BDJ,
                            "com.mtk.utils.AutoRegionPatch"] + jar_paths,
                           capture_output=True, text=True)
        if p.returncode != 0:
            raise AssertionError(p.stderr or p.stdout)
        m = re.search(r"REGIONS=([0-9,]*)", p.stdout)
        if not m:
            raise AssertionError("no REGIONS line: %r" % p.stdout)
        got = {int(x) for x in m.group(1).split(",") if x}
        print("SCANNER OUTPUT:\n" + p.stdout)
        return got
    finally:
        shutil.rmtree(tmp, ignore_errors=True)


class ScannerTest(unittest.TestCase):
    def test_samples(self):
        for name, (d, want) in SAMPLES.items():
            with self.subTest(name):
                self.assertEqual(detect(jars(d)), want)


JAR = os.path.join(EXP, "BDJ-auto.jar")
CLASS = "com/mtk/utils/AutoRegionPatch.class"


def jar_bytes():
    with zipfile.ZipFile(JAR) as z:
        return z.read(CLASS)


def javap_jar(names):
    tmp = tempfile.mkdtemp(prefix="auto_jar_")
    try:
        with zipfile.ZipFile(JAR) as z:
            for n in names:
                with open(os.path.join(tmp, os.path.basename(n)), "wb") as f:
                    f.write(z.read(n))
        return [subprocess.run(["javap", "-c", "-p", os.path.join(tmp, os.path.basename(n))],
                               capture_output=True, text=True, check=True).stdout
                for n in names]
    finally:
        shutil.rmtree(tmp, ignore_errors=True)


class JarTest(unittest.TestCase):
    def test_class_loadable(self):
        d = jar_bytes()
        self.assertEqual(struct.unpack(">H", d[6:8])[0], 48, "class is not version 48")
        self.assertNotIn(b"StringBuilder", d, "class references StringBuilder")
        self.assertNotIn(b"java/io/File\x00", d, "class references java.io.File")

    def test_strings(self):
        d = jar_bytes()
        for s in (b"/mnt/sda1/auto_enable.txt", b"/mnt/sda1/auto_region.txt",
                  b"/mnt/sda1/auto_scan.txt", b"/mnt/sda1/psr20_value.txt",
                  b"/mnt/disc_00_0/BDMV/JAR", b"FALLBACK=",
                  b"MODE=load-only", b"MODE=dryrun", b"MODE=enabled"):
            self.assertIn(s, d, "missing %r" % s)

    def test_injection(self):
        auto, opt = javap_jar([CLASS, "com/mtk/utils/BDJCompilerOption.class"])
        self.assertIn("public static void go()", auto)
        start = opt.find("static {};")
        self.assertGreaterEqual(start, 0)
        body = opt[start:]
        calls = re.findall(r"invokestatic\s+#\d+\s+//\s+Method ([\w/\.\$]+)\.go:\(\)V", body)
        self.assertTrue(calls and calls[-1].endswith("AutoRegionPatch"), "go() not injected")
        self.assertLess(body.find("Runtime.exec"), body.find("AutoRegionPatch.go"))

    def test_restore(self):
        auto = javap_jar([CLASS])[0]
        self.assertIn("setPSR", auto)
        self.assertIn("copyToNative", auto)
        self.assertIn("RESTORED", auto)


class SelectTest(unittest.TestCase):
    """The adapter-restore tie-break (Wall-E run: passing=2 left the fake in)."""

    def sel(self, passing, exact):
        tmp = tempfile.mkdtemp(prefix="autosel_")
        try:
            subprocess.run(["javac", "--release", "8", "-cp", BDJ, "-d", tmp, SRC], check=True)
            p = subprocess.run(["java", "-cp", tmp + os.pathsep + BDJ,
                                "com.mtk.utils.AutoRegionPatch", "--sel",
                                str(passing), str(exact)], capture_output=True, text=True)
            if p.returncode != 0:
                raise AssertionError(p.stderr or p.stdout)
            m = re.search(r"SEL=([0-9a-f]+)", p.stdout)
            if not m:
                raise AssertionError("no SEL line: %r" % p.stdout)
            return int(m.group(1), 16)
        finally:
            shutil.rmtree(tmp, ignore_errors=True)

    def test_pict_cases(self):
        want = {
            (0, 0): 0,
            (1, 0): 0x1111, (1, 1): 0x1111,
            (2, 0): 0, (2, 1): 0x2222, (2, 2): 0x2222,
            (3, 0): 0, (3, 1): 0x2222, (3, 2): 0x2222,
        }
        for (passing, exact), exp in want.items():
            with self.subTest(passing=passing, exact=exact):
                self.assertEqual(self.sel(passing, exact), exp)


if __name__ == "__main__":
    unittest.main(verbosity=2)
