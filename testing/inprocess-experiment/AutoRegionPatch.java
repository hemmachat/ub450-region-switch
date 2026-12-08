package com.mtk.utils;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.Inflater;

import com.philips.bluray.media.util.NativeCopier;
import com.philips.bluray.system.RegisterAccess;

// Auto region helper: read the playing disc's own BD-J classes, find the
// region bits its own check uses (1=A, 2=B, 4=C), set PSR 20 to one of
// them, then put the player's real misc interface back (the v5.17 fix).
// /mnt/sda1/auto_enable.txt absent = dry run: log the detected region and
// set nothing.
public class AutoRegionPatch extends Thread {
    private static final String S_SETPSR =
        "800051e30400002a14309fe5003093e5012183e70000a0e31eff2fe10100a0e31eff2fe17cc20f01";
    private static final String S_GETPSR =
        "800051e30500002a18309fe5003093e5013193e7003082e50000a0e31eff2fe10100a0e31eff2fe17cc20f01";
    private static final String S_SETGPR =
        "010a51e30a0000aa0f0c51e30a00000a01cf00e30c0051e13300000af0309fe5003093e5013943e2012183e70000a0e31eff2fe10100a0e31eff2fe1f0472de9d0409fe5005094e5046094e50c0094e5006026e008a094e5b4309fe5003093e5013943e20020a0e3107084e20080a0e3ffffffea050058e1170000aa889187e0041099e5009099e5010059e1100000aa000099e5060050e10100000a049089e2f8ffffea0a0059e10700009a0920a0e10c0099e5f0ce02e30c0083e7100099e5f4ce02e30c0083e7030000ea049089e2ecffffea018088e2e5ffffeaec0e02e3002083e70000a0e3f087bde820309fe5003093e5013943e208cf02e30c2093e7002092e50ccf02e30c2083e70000a0e31eff2fe17cc20f0111111111";
    private static final String S_GETGPR =
        "010a51e30600002a1c309fe5003093e5013943e2013193e7003082e50000a0e31eff2fe10100a0e31eff2fe17cc20f01";
    private static final String S_NOOP = "0000a0e31eff2fe1";

    private static void w(String path, String s) {
        try {
            FileOutputStream f = new FileOutputStream(path);
            f.write(s.getBytes());
            f.close();
        } catch (Throwable t) {
        }
    }

    private static String rd(String path, int max) {
        StringBuffer sb = new StringBuffer();
        try {
            FileInputStream f = new FileInputStream(path);
            byte[] b = new byte[4096];
            int n;
            int total = 0;
            while ((n = f.read(b)) > 0 && total < max) {
                sb.append(new String(b, 0, n));
                total += n;
            }
            f.close();
        } catch (Throwable t) {
            sb.append("ERR ").append(t.toString());
        }
        return sb.toString();
    }

    private static boolean exists(String p) {
        try {
            FileInputStream f = new FileInputStream(p);
            f.close();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // Method 1 fallback: the manual value file (1/2/4), default 1
    private static int parseValue(int c0, int c1, int c2) {
        int v = 0;
        int n = 0;
        if (c0 >= '0' && c0 <= '9') {
            v = c0 - '0';
            n = 1;
        }
        if (n == 1 && c1 >= '0' && c1 <= '9') {
            v = v * 10 + (c1 - '0');
            n = 2;
        }
        if (n == 2 && c2 >= '0' && c2 <= '9') {
            v = v * 10 + (c2 - '0');
            n = 3;
        }
        if (n == 0 || v > 255) {
            return -1;
        }
        return v;
    }

    private static int regionValue() {
        int v = -1;
        try {
            FileInputStream f = new FileInputStream("/mnt/sda1/psr20_value.txt");
            int c0 = f.read();
            int c1 = f.read();
            int c2 = f.read();
            f.close();
            v = parseValue(c0, c1, c2);
        } catch (Throwable t) {
        }
        return v >= 0 ? v : 1;
    }

    private static byte[] bytes(String h) {
        int n = h.length() / 2;
        byte[] b = new byte[n];
        for (int i = 0; i < n; i++) {
            b[i] = (byte) Integer.parseInt(h.substring(i * 2, i * 2 + 2), 16);
        }
        return b;
    }

    private static void put32(byte[] b, int off, long v) {
        b[off] = (byte) (v & 0xff);
        b[off + 1] = (byte) ((v >> 8) & 0xff);
        b[off + 2] = (byte) ((v >> 16) & 0xff);
        b[off + 3] = (byte) ((v >> 24) & 0xff);
    }

    private static void copy(byte[] dst, int off, byte[] src) {
        for (int i = 0; i < src.length; i++) {
            dst[off + i] = src[i];
        }
    }

    private static boolean isExec(String maps, long addr) {
        int p = 0;
        while (p < maps.length()) {
            int e = maps.indexOf('\n', p);
            if (e < 0) {
                e = maps.length();
            }
            String line = maps.substring(p, e);
            p = e + 1;
            int dash = line.indexOf('-');
            int sp = line.indexOf(' ');
            if (dash > 0 && sp > dash && line.length() >= sp + 5) {
                try {
                    long s = Long.parseLong(line.substring(0, dash), 16);
                    long en = Long.parseLong(line.substring(dash + 1, sp), 16);
                    if (addr >= s && addr < en) {
                        return line.charAt(sp + 3) == 'x';
                    }
                } catch (Throwable t) {
                }
            }
        }
        return false;
    }

    private static boolean inRegion(String maps, long v, char flag) {
        int p = 0;
        while (p < maps.length()) {
            int e = maps.indexOf('\n', p);
            if (e < 0) {
                e = maps.length();
            }
            String line = maps.substring(p, e);
            p = e + 1;
            int dash = line.indexOf('-');
            int sp = line.indexOf(' ');
            if (dash > 0 && sp > dash && line.length() > sp + 4) {
                if (line.substring(sp + 1, sp + 4).indexOf(flag) >= 0) {
                    try {
                        long s = Long.parseLong(line.substring(0, dash), 16);
                        long en = Long.parseLong(line.substring(dash + 1, sp), 16);
                        if (v >= s && v < en) {
                            return true;
                        }
                    } catch (Throwable t) {
                    }
                }
            }
        }
        return false;
    }

    private static long readWord(long addr) {
        try {
            RegisterAccess ra = RegisterAccess.getInstance();
            ra.setGPR(3010, (int) addr);
            ra.setGPR(0xF01, 0);
            return ra.getGPR(3011) & 0xFFFFFFFFL;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static boolean candidateOk(String maps, long obj, long m2, long vptr) {
        return (obj & 3L) == 0
                && m2 != 0 && (m2 & 3L) == 0 && inRegion(maps, m2, 'w')
                && vptr != 0 && (vptr & 1L) == 0 && inRegion(maps, vptr, 'x');
    }

    // the v5.17 fail-safe left the fake in on Wall-E (passing=2, 8 Dec 2026):
    // refuse only when no candidate has the real backend vt 0xc99a30
    static long chooseAdapter(int passing, int exact, long found, long exactPtr) {
        if (passing == 1) {
            return found;
        }
        if (exact >= 1) {
            return exactPtr;
        }
        return 0;
    }

    private static long findAdapter(String maps, long buf, StringBuffer log) {
        long[] starts = new long[200];
        long[] ends = new long[200];
        int n = 0;
        int p = 0;
        while (p < maps.length() && n < 200) {
            int e = maps.indexOf('\n', p);
            if (e < 0) {
                e = maps.length();
            }
            String line = maps.substring(p, e);
            p = e + 1;
            int dash = line.indexOf('-');
            int sp = line.indexOf(' ');
            if (dash > 0 && sp > dash && line.length() > sp + 4) {
                if (line.substring(sp + 1, sp + 4).indexOf('w') >= 0) {
                    try {
                        long s = Long.parseLong(line.substring(0, dash), 16);
                        long en = Long.parseLong(line.substring(dash + 1, sp), 16);
                        if (en > s
                                && line.indexOf("/dev/bdkmem") < 0
                                && line.indexOf("/dev/osai") < 0
                                && line.indexOf("[stack") < 0) {
                            starts[n] = s;
                            ends[n] = en;
                            n++;
                        }
                    } catch (Throwable t) {
                    }
                }
            }
        }
        if (n == 0) {
            return 0;
        }
        byte[] sc = new byte[0x10 + n * 8];
        long skip = 0;
        long found = 0;
        long foundExact = 0;
        int passing = 0;
        int exactCount = 0;
        long mask = 0x5A5A5A5AL;
        for (int attempt = 0; attempt < 24; attempt++) {
            put32(sc, 0, n);
            put32(sc, 4, 0xC92B20L ^ mask);
            put32(sc, 8, skip);
            put32(sc, 0xC, mask);
            for (int i = 0; i < n; i++) {
                put32(sc, 0x10 + i * 8, starts[i]);
                put32(sc, 0x10 + i * 8 + 4, ends[i]);
            }
            NativeCopier.copyToNative(sc, 0, 0x10 + n * 8, buf + 0x800);
            long obj = 0;
            long m2 = 0;
            try {
                RegisterAccess ra = RegisterAccess.getInstance();
                ra.setGPR(0xF00, 0);
                obj = ra.getGPR(3003) & 0xFFFFFFFFL;
                m2 = ra.getGPR(3005) & 0xFFFFFFFFL;
            } catch (Throwable t) {
                break;
            }
            if (obj == 0) {
                break;
            }
            long vptr = 0;
            if ((obj & 3L) == 0 && m2 != 0 && (m2 & 3L) == 0 && inRegion(maps, m2, 'w')) {
                vptr = readWord(m2);
            }
            if (candidateOk(maps, obj, m2, vptr)) {
                passing++;
                found = obj;
                if (vptr == 0xC99A30L) {
                    foundExact = obj;
                    exactCount++;
                }
            }
            skip = obj + 4;
        }
        log.append("passing=").append(passing).append(" exact=").append(exactCount).append("\n");
        return chooseAdapter(passing, exactCount, found, foundExact);
    }

    // ---- disc scanner: the disc's own region bits from its BD-J classes ----
    private static int u2(byte[] b, int o) {
        return (b[o] & 0xff) | ((b[o + 1] & 0xff) << 8);
    }

    private static int u4(byte[] b, int o) {
        return (b[o] & 0xff) | ((b[o + 1] & 0xff) << 8)
                | ((b[o + 2] & 0xff) << 16) | ((b[o + 3] & 0xff) << 24);
    }

    // class files are big-endian (the ZIP fields above are little-endian)
    private static int c2(byte[] b, int o) {
        return ((b[o] & 0xff) << 8) | (b[o + 1] & 0xff);
    }

    private static int c4(byte[] b, int o) {
        return ((b[o] & 0xff) << 24) | ((b[o + 1] & 0xff) << 16)
                | ((b[o + 2] & 0xff) << 8) | (b[o + 3] & 0xff);
    }

    private static byte[] readAll(String path) {
        try {
            FileInputStream f = new FileInputStream(path);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = f.read(b)) > 0) {
                o.write(b, 0, n);
            }
            f.close();
            return o.toByteArray();
        } catch (Throwable t) {
            return null;
        }
    }

    private static byte[] inflate(byte[] z, int off, int csize, int usize, int method) {
        if (method == 0) {
            if (off + u2(z, off) > z.length) {
                return null;
            }
            byte[] out = new byte[csize];
            for (int i = 0; i < csize && off + i < z.length; i++) {
                out[i] = z[off + i];
            }
            return out;
        }
        if (method != 8) {
            return null;
        }
        try {
            Inflater inf = new Inflater(true);
            inf.setInput(z, off, csize);
            byte[] out = new byte[usize > 0 ? usize : 65536];
            int got = inf.inflate(out);
            inf.end();
            if (got == out.length) {
                return out;
            }
            byte[] cut = new byte[got];
            for (int i = 0; i < got; i++) {
                cut[i] = out[i];
            }
            return cut;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String name(byte[] z, int p, int nl, int el, int cl) {
        try {
            return new String(z, p + 46, nl);
        } catch (Throwable t) {
            return "";
        }
    }

    // scan one class: return the region bits found, or 0. primary=1 means a
    // getPSR(20)/x.a comparison was found (strings are only a fallback).
    private static int scanClass(byte[] c, boolean[] primary) {
        if (c == null || c.length < 10 || (c[0] & 0xff) != 0xCA || (c[1] & 0xff) != 0xFE) {
            return 0;
        }
        int cp = c2(c,8);
        int[] off = new int[cp];
        String[] utf = new String[cp];
        int[] mrefClass = new int[cp];
        int[] mrefName = new int[cp];
        int[] mrefDesc = new int[cp];
        int[] clsName = new int[cp];
        String[] mrefNameStr = new String[cp];
        String[] mrefDescStr = new String[cp];
        String[] mrefClassStr = new String[cp];
        int p = 10;
        int i = 1;
        try {
            while (i < cp) {
                off[i] = p;
                int tag = c[p] & 0xff;
                p++;
                if (tag == 1) {
                    int len = c2(c,p);
                    utf[i] = new String(c, p + 2, len);
                    p += 2 + len;
                } else if (tag == 7) {
                    clsName[i] = c2(c,p);
                    p += 2;
                } else if (tag == 8) {
                    p += 2;
                } else if (tag == 9 || tag == 10 || tag == 11 || tag == 12) {
                    if (tag == 10 || tag == 11) {
                        mrefClass[i] = c2(c,p);
                        mrefName[i] = c2(c,p + 2);
                        mrefDesc[i] = c2(c,p + 2);
                    }
                    p += 4;
                } else if (tag == 3 || tag == 4) {
                    p += 4;
                } else if (tag == 5 || tag == 6) {
                    p += 8;
                    i++;
                } else if (tag == 15) {
                    p += 3;
                } else if (tag == 16) {
                    p += 2;
                } else if (tag == 18) {
                    p += 4;
                } else {
                    return 0;
                }
                i++;
            }
        } catch (Throwable t) {
            return 0;
        }
        // the methodref name/desc indices point at NameAndType entries; resolve them
        int[] mrefNT = new int[cp];
        p = 10;
        i = 1;
        try {
            while (i < cp) {
                int tag = c[p] & 0xff;
                p++;
                if (tag == 1) {
                    p += 2 + c2(c,p);
                } else if (tag == 7 || tag == 8 || tag == 16) {
                    p += 2;
                } else if (tag == 9) {
                    p += 4;
                } else if (tag == 10 || tag == 11) {
                    int classIdx = c2(c, p);
                    int nt = c2(c, p + 2);
                    mrefNT[i] = nt;
                    if (classIdx > 0 && classIdx < cp && clsName[classIdx] > 0
                            && clsName[classIdx] < cp) {
                        mrefClassStr[i] = utf[clsName[classIdx]];
                    }
                    if (nt > 0 && nt < cp) {
                        int nOff = off[nt];
                        int nameIdx = c2(c, nOff + 1);
                        int descIdx = c2(c, nOff + 3);
                        if (nameIdx > 0 && nameIdx < cp) {
                            mrefNameStr[i] = utf[nameIdx];
                        }
                        if (descIdx > 0 && descIdx < cp) {
                            mrefDescStr[i] = utf[descIdx];
                        }
                    }
                    p += 4;
                } else if (tag == 12) {
                    p += 4;
                } else if (tag == 3 || tag == 4) {
                    p += 4;
                } else if (tag == 5 || tag == 6) {
                    p += 8;
                    i++;
                } else if (tag == 15) {
                    p += 3;
                } else if (tag == 18) {
                    p += 4;
                } else {
                    break;
                }
                i++;
            }
        } catch (Throwable t) {
        }
        int bits = 0;
        // the fallback strings: a single REGION_x is the disc's own label;
        // classes carrying all three are UI label tables
        int strCnt = 0;
        int strBits = 0;
        for (i = 1; i < cp; i++) {
            if (utf[i] != null && utf[i].startsWith("REGION_")) {
                if (utf[i].indexOf("REGION_A") >= 0) {
                    strBits |= 1;
                }
                if (utf[i].indexOf("REGION_B") >= 0) {
                    strBits |= 2;
                }
                if (utf[i].indexOf("REGION_C") >= 0) {
                    strBits |= 4;
                }
                strCnt++;
            }
        }
        if (strCnt == 1) {
            bits = strBits;
        }
        // the code: getPSR(20) or x.a(bit)
        int codeBits = 0;
        p = 10;
        i = 1;
        try {
            while (i < cp) {
                int tag = c[p] & 0xff;
                p++;
                if (tag == 1) {
                    p += 2 + c2(c,p);
                } else if (tag == 7 || tag == 8 || tag == 16) {
                    p += 2;
                } else if (tag == 9 || tag == 10 || tag == 11 || tag == 12) {
                    p += 4;
                } else if (tag == 3 || tag == 4) {
                    p += 4;
                } else if (tag == 5 || tag == 6) {
                    p += 8;
                    i++;
                } else if (tag == 15) {
                    p += 3;
                } else if (tag == 18) {
                    p += 4;
                } else {
                    break;
                }
                i++;
            }
            // skip access, this, super
            p += 6;
            int ifc = c2(c,p);
            p += 2 + 2 * ifc;
            int fc = c2(c,p);
            p += 2;
            for (i = 0; i < fc; i++) {
                p += 6;
                int ac = c2(c,p);
                p += 2;
                for (int j = 0; j < ac; j++) {
                    p += 2;
                    int al = c4(c,p);
                    p += 4 + al;
                }
            }
            int mc = c2(c,p);
            p += 2;
            for (i = 0; i < mc; i++) {
                p += 6;
                int ac = c2(c,p);
                p += 2;
                for (int j = 0; j < ac; j++) {
                    int an = c2(c,p);
                    p += 2;
                    int al = c4(c,p);
                    p += 4;
                    if (utf[an] != null && utf[an].equals("Code")) {
                        int clen = c4(c,p + 4);
                        int cs = p + 8;
                        codeBits |= scanCode(c, cs, clen, utf, mrefClass, mrefNT,
                                mrefNameStr, mrefDescStr, mrefClassStr);
                    }
                    p += al;
                }
            }
        } catch (Throwable t) {
        }
        if (codeBits != 0) {
            primary[0] = true;
            return codeBits;
        }
        return bits;
    }

    private static int scanCode(byte[] c, int s, int len, String[] utf, int[] mrefClass,
            int[] mrefNT, String[] mrefNameStr, String[] mrefDescStr, String[] mrefClassStr) {
        int bits = 0;
        for (int i = s; i < s + len - 2; i++) {
            int op = c[i] & 0xff;
            int arg = -1;
            int at = -1;
            if (op == 0x10) { // bipush
                arg = c[i + 1] & 0xff;
                at = i;
            } else if (op == 0x11) { // sipush
                arg = c2(c,i + 1);
                at = i;
            }
            if (arg == 20 && at >= 0) {
                boolean getPsr = false;
                int end = Math.min(s + len, i + 20);
                for (int k = i + 2; k + 2 < end; k++) {
                    int o2 = c[k] & 0xff;
                    if (o2 == 0xB6 || o2 == 0xB7 || o2 == 0xB8 || o2 == 0xB9) {
                        int idx = c2(c,k + 1);
                        if (idx > 0 && idx < utf.length && "getPSR".equals(mrefNameStr[idx])) {
                            getPsr = true;
                            break;
                        }
                    }
                }
                if (getPsr) {
                    // the check compares the value right after the call:
                    // getPSR; iconst_x; if_icmp...
                    for (int k = i + 2; k < Math.min(s + len, i + 12); k++) {
                        int o2 = c[k] & 0xff;
                        int v = -1;
                        if (o2 == 0x04) {
                            v = 1;
                        } else if (o2 == 0x05) {
                            v = 2;
                        } else if (o2 == 0x06) {
                            v = 4;
                        } else if (o2 == 0x10) {
                            v = c[k + 1] & 0xff;
                        } else if (o2 == 0x11) {
                            v = c2(c,k + 1);
                        }
                        if (v == 1 || v == 2 || v == 4) {
                            int next = k + 1;
                            if ((o2 == 0x10 || o2 == 0x11)) {
                                next = k + 2;
                            }
                            if (next < s + len) {
                                int n2 = c[next] & 0xff;
                                if (n2 >= 0x9F && n2 <= 0xA4) {
                                    bits |= v;
                                }
                            }
                        }
                    }
                }
            }
        }
        // x.a(int) bit calls: look for an invoke of a methodref whose name
        // is "a" (the wrapper) and a nearby 1/2/4 constant
        for (int i = s; i < s + len - 3; i++) {
            int op = c[i] & 0xff;
            if (op != 0xB8) {
                continue;
            }
            int idx = c2(c,i + 1);
            if (idx <= 0 || idx >= utf.length) {
                continue;
            }
            if (!"(I)Z".equals(mrefDescStr[idx])) {
                continue;
            }
            if (!"x".equals(mrefClassStr[idx]) || !"a".equals(mrefNameStr[idx])) {
                continue;
            }
            int v = -1;
            int prev = i - 1;
            if (prev >= s) {
                int o2 = c[prev] & 0xff;
                if (o2 == 0x04) {
                    v = 1;
                } else if (o2 == 0x05) {
                    v = 2;
                } else if (o2 == 0x06) {
                    v = 4;
                } else if (o2 == 0x10) {
                    v = c[prev + 1] & 0xff;
                } else if (o2 == 0x11) {
                    v = c2(c,prev + 1);
                }
            }
            if (v == 1 || v == 2 || v == 4) {
                bits |= v;
            }
        }
        return bits;
    }

    private static String[] listJars() {
        StringBuffer sb = new StringBuffer();
        try {
            Process pr = Runtime.getRuntime().exec(
                    new String[] { "/bin/sh", "-c", "ls /mnt/disc_00_0/BDMV/JAR/*.jar" });
            java.io.InputStream in = pr.getInputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) {
                sb.append(new String(b, 0, n));
            }
            in.close();
            pr.waitFor();
        } catch (Throwable t) {
            return new String[0];
        }
        String s = sb.toString();
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '\n') {
                count++;
            }
        }
        String[] out = new String[count];
        int p = 0;
        int k = 0;
        while (p < s.length() && k < count) {
            int e = s.indexOf('\n', p);
            if (e < 0) {
                break;
            }
            String line = s.substring(p, e).trim();
            p = e + 1;
            if (line.length() > 0) {
                out[k] = line;
                k++;
            }
        }
        if (k == count) {
            return out;
        }
        String[] cut = new String[k];
        for (int i = 0; i < k; i++) {
            cut[i] = out[i];
        }
        return cut;
    }

    public static int[] detect(String[] jars) {
        int codeAll = 0;
        int strAll = 0;
        for (int j = 0; j < jars.length; j++) {
            byte[] z = readAll(jars[j]);
            if (z == null || z.length < 22) {
                continue;
            }
            int eocd = -1;
            for (int i = z.length - 22; i >= 0 && i > z.length - 65558; i--) {
                if ((z[i] & 0xff) == 0x50 && (z[i + 1] & 0xff) == 0x4b
                        && (z[i + 2] & 0xff) == 0x05 && (z[i + 3] & 0xff) == 0x06) {
                    eocd = i;
                    break;
                }
            }
            if (eocd < 0) {
                continue;
            }
            int n = u2(z, eocd + 10);
            int p = u4(z, eocd + 16);
            for (int i = 0; i < n && p + 46 <= z.length; i++) {
                if (u4(z, p) != 0x02014b50) {
                    break;
                }
                int method = u2(z, p + 10);
                int csize = u4(z, p + 20);
                int usize = u4(z, p + 24);
                int nl = u2(z, p + 28);
                int el = u2(z, p + 30);
                int cl = u2(z, p + 32);
                int lho = u4(z, p + 42);
                String nm = name(z, p, nl, el, cl);
                p += 46 + nl + el + cl;
                if (!nm.endsWith(".class")) {
                    continue;
                }
                if (lho <= 0 || lho + 30 > z.length) {
                    continue;
                }
                int dataOff = lho + 30 + u2(z, lho + 26) + u2(z, lho + 28);
                byte[] cls = inflate(z, dataOff, csize, usize, method);
                boolean[] pr = new boolean[1];
                int got = scanClass(cls, pr);
                if (got != 0) {
                    if (pr[0]) {
                        codeAll |= got;
                    } else {
                        strAll |= got;
                    }
                }
            }
        }
        int bits = codeAll != 0 ? codeAll : strAll;
        int count = 0;
        for (int i = 0; i < 3; i++) {
            int v = 1 << i;
            if ((bits & v) != 0) {
                count++;
            }
        }
        int[] out = new int[count];
        int k = 0;
        for (int i = 0; i < 3; i++) {
            int v = 1 << i;
            if ((bits & v) != 0) {
                out[k] = v;
                k++;
            }
        }
        return out;
    }

    public static void main(String[] a) {
        if (a.length >= 3 && "--sel".equals(a[0])) {
            long sel = chooseAdapter(Integer.parseInt(a[1]), Integer.parseInt(a[2]),
                    0x1111L, 0x2222L);
            StringBuffer sb2 = new StringBuffer("SEL=");
            sb2.append(Long.toString(sel, 16));
            System.out.println(sb2.toString());
            return;
        }
        int[] r = detect(a);
        StringBuffer sb = new StringBuffer("REGIONS=");
        for (int i = 0; i < r.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(r[i]);
        }
        System.out.println(sb.toString());
    }

    public static void go() {
        // nothing in here may escape: an exception aborts the BD-J <clinit>
        // and blanks the screen. Scan is opt-in via auto_scan.txt; the
        // default run only proves the class loads and writes its marker.
        try {
            w("/mnt/sda1/auto_started.txt", "started\n");
            new AutoRegionPatch().start();
        } catch (Throwable t) {
            w("/mnt/sda1/auto_error.txt", t.toString());
        }
    }

    public void run() {
        try {
            Thread.sleep(10000);
        } catch (Throwable t) {
        }
        StringBuffer log = new StringBuffer();
        try {
            // the stick is reliably readable by now; at the <clinit> it is not
            int[] r = new int[0];
            int want = -1;
            boolean manual = false;
            if (exists("/mnt/sda1/auto_scan.txt")) {
                String[] jars = listJars();
                log.append("JARS=").append(jars.length).append("\n");
                r = detect(jars);
                log.append("REGIONS=");
                for (int i = 0; i < r.length; i++) {
                    if (i > 0) {
                        log.append(',');
                    }
                    log.append(r[i]);
                }
                log.append("\n");
                if (r.length > 0) {
                    want = r[0];
                }
            }
            if (want < 0 && exists("/mnt/sda1/psr20_value.txt")) {
                want = regionValue();
                manual = true;
                log.append("FALLBACK=").append(want).append("\n");
            }
            int now = -1;
            try {
                now = RegisterAccess.getPSR(20);
            } catch (Throwable t) {
                log.append("get20 err ").append(t.toString()).append("\n");
            }
            log.append("NOW=").append(now).append(" WANT=").append(want).append("\n");
            boolean enabled = exists("/mnt/sda1/auto_enable.txt") || manual;
            if (want < 0) {
                log.append("MODE=load-only\n");
            } else if (!enabled) {
                log.append("MODE=dryrun\n");
            } else {
                log.append("MODE=enabled\n");
                if (now == want) {
                    log.append("already set, patch skipped\n");
                } else {
                    installAndSet(want, log);
                }
            }
        } catch (Throwable t) {
            log.append("FATAL ").append(t.toString()).append("\n");
        }
        w("/mnt/sda1/auto_region.txt", log.toString());
    }

    private void installAndSet(int want, StringBuffer log) {
        long buf = NativeCopier.allocate(0, 4096);
        if (buf == 0) {
            buf = NativeCopier.allocate(1, 4096);
        }
        String maps = rd("/proc/self/maps", 400000);
        if (buf == 0 || (buf & 3L) != 0) {
            log.append("bad alloc\n");
            return;
        }
        if (!isExec(maps, buf)) {
            log.append("buf not executable\n");
            return;
        }
        byte[] b = new byte[4096];
        int noop = 0x90;
        int setpsr = 0xC0;
        int getpsr = 0xF0;
        int setgpr = 0x200;
        int getgpr = 0x150;
        put32(b, 0, buf + 0x10);
        for (int i = 0; i < 32; i++) {
            put32(b, 0x10 + i * 4, buf + noop);
        }
        put32(b, 0x10 + 2 * 4, buf + getgpr);
        put32(b, 0x10 + 3 * 4, buf + setgpr);
        put32(b, 0x10 + 4 * 4, buf + getpsr);
        put32(b, 0x10 + 5 * 4, buf + setpsr);
        copy(b, noop, bytes(S_NOOP));
        copy(b, setpsr, bytes(S_SETPSR));
        copy(b, getpsr, bytes(S_GETPSR));
        copy(b, setgpr, bytes(S_SETGPR));
        copy(b, getgpr, bytes(S_GETGPR));
        put32(b, setgpr + 0x118, buf + 0x800);
        NativeCopier.copyToNative(b, 0, 4096, buf);
        byte[] thrash = new byte[2097152];
        for (int i = 0; i < thrash.length; i++) {
            thrash[i] = (byte) i;
        }
        byte[] p = new byte[4];
        put32(p, 0, buf);
        NativeCopier.copyToNative(p, 0, 4, 0x010fec00L);
        try {
            RegisterAccess.setPSR(20, want);
        } catch (Throwable t) {
            log.append("setPSR err ").append(t.toString()).append("\n");
        }
        int v2 = -1;
        try {
            v2 = RegisterAccess.getPSR(20);
        } catch (Throwable t) {
        }
        log.append("SET=").append(v2).append("\n");
        long obj = findAdapter(maps, buf, log);
        if (obj != 0) {
            put32(p, 0, obj);
            NativeCopier.copyToNative(p, 0, 4, 0x010fec00L);
            log.append("RESTORED=").append(Long.toString(obj, 16)).append("\n");
        } else {
            log.append("no single candidate, interface left replaced\n");
        }
    }
}
