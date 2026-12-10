#!/usr/bin/env python3
"""Downgrade a class file to version 48 and strip StackMapTable attributes.

Usage: python3 downgrade_class.py <class-file>
"""
import struct
import sys


def u2(d, p):
    return struct.unpack(">H", d[p:p + 2])[0], p + 2


def u4(d, p):
    return struct.unpack(">I", d[p:p + 4])[0], p + 4


def parse_cp(d):
    cp_count, p = u2(d, 8)
    names = {}
    i = 1
    while i < cp_count:
        start = p
        tag = d[p]
        p += 1
        if tag == 1:
            ln, p = u2(d, p)
            names[i] = d[p:p + ln].decode("utf-8", "replace")
            p += ln
        elif tag in (7, 8, 16):
            p += 2
        elif tag in (9, 10, 11, 12, 18):
            p += 4
        elif tag in (3, 4):
            p += 4
        elif tag in (5, 6):
            p += 8
            i += 1
        elif tag == 15:
            p += 3
        else:
            raise ValueError(f"unknown cp tag {tag}")
        i += 1
    return cp_count, p, names


def filter_code(d, p, smt_idx):
    # Code body: max_stack, max_locals, code_length, code, exception_table, attrs
    body = bytearray()
    body += d[p:p + 4]  # max_stack, max_locals
    code_len, q = u4(d, p + 4)
    body += d[p + 4:p + 8 + code_len]
    q = p + 8 + code_len
    exc_count, q = u2(d, q)
    body += struct.pack(">H", exc_count)
    body += d[q:q + 8 * exc_count]
    q += 8 * exc_count
    attr_count, q = u2(d, q)
    kept = []
    for _ in range(attr_count):
        an, q = u2(d, q)
        al, q = u4(d, q)
        ab = d[q:q + al]
        q += al
        if an == smt_idx:
            continue
        kept.append((an, ab))
    body += struct.pack(">H", len(kept))
    for an, ab in kept:
        body += struct.pack(">H", an) + struct.pack(">I", len(ab)) + ab
    return bytes(body), q


def filter_attrs(d, p, count, code_idx, smt_idx):
    attrs = []
    q = p
    for _ in range(count):
        an, q = u2(d, q)
        al, q = u4(d, q)
        ab = d[q:q + al]
        q += al
        if an == smt_idx:
            continue
        if an == code_idx:
            ab, _ = filter_code(ab, 0, smt_idx)
        attrs.append((an, ab))
    out = bytearray(struct.pack(">H", len(attrs)))
    for an, ab in attrs:
        out += struct.pack(">H", an) + struct.pack(">I", len(ab)) + ab
    return bytes(out), q


def main():
    path = sys.argv[1]
    d = bytearray(open(path, "rb").read())
    cp_count, p, names = parse_cp(d)
    code_idx = smt_idx = None
    for idx, name in names.items():
        if name == "Code":
            code_idx = idx
        if name == "StackMapTable":
            smt_idx = idx

    out = bytearray(d[:8])
    # Copy constant pool bytes unchanged
    out += d[8:p]
    q = p
    out += d[q:q + 6]  # access, this, super
    q += 6
    iface_count, q = u2(d, q)
    out += struct.pack(">H", iface_count) + d[q:q + 2 * iface_count]
    q += 2 * iface_count

    field_count, q = u2(d, q)
    out += struct.pack(">H", field_count)
    for _ in range(field_count):
        out += d[q:q + 6]
        q += 6
        ac, q = u2(d, q)
        attrs, q = filter_attrs(d, q, ac, code_idx, smt_idx)
        out += attrs

    method_count, q = u2(d, q)
    out += struct.pack(">H", method_count)
    for _ in range(method_count):
        out += d[q:q + 6]
        q += 6
        ac, q = u2(d, q)
        attrs, q = filter_attrs(d, q, ac, code_idx, smt_idx)
        out += attrs

    ac, q = u2(d, q)
    attrs, q = filter_attrs(d, q, ac, code_idx, smt_idx)
    out += attrs

    out[4:8] = struct.pack(">HH", 0, 48)
    open(path, "wb").write(out)
    print(f"downgraded {path}: major=48, removed StackMapTable={smt_idx is not None}, bytes={len(out)}")


if __name__ == "__main__":
    main()
