#!/usr/bin/env python3
"""Tests for the player command agent (run.sh + agent_server.py).

Run: python3 testing/usb-agent/test_agent.py

Covers the parts that do not need the player:
  - the server hands out a queued command exactly once
  - the server appends POSTed results
  - the agent polls, runs the command, posts the output, writes its log
"""
import http.client
import os
import re
import socket
import subprocess
import sys
import tempfile
import time

HERE = os.path.dirname(os.path.abspath(__file__))
AGENT = os.path.join(HERE, "run.sh")
SERVER = os.path.join(HERE, "agent_server.py")

RESULTS = []


def check(name, fn):
    try:
        fn()
        RESULTS.append((True, name, ""))
    except AssertionError as e:
        RESULTS.append((False, name, str(e)))
    except Exception as e:  # noqa: BLE001
        RESULTS.append((False, name, "%s: %s" % (type(e).__name__, e)))


def free_port():
    s = socket.socket()
    s.bind(("127.0.0.1", 0))
    p = s.getsockname()[1]
    s.close()
    return p


def start_server(workdir, port):
    env = dict(os.environ, PORT=str(port), AGENT_DIR=workdir)
    proc = subprocess.Popen([sys.executable, SERVER], env=env,
                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    for _ in range(50):
        try:
            c = http.client.HTTPConnection("127.0.0.1", port, timeout=1)
            c.request("GET", "/cmd.sh")
            c.getresponse().read()
            c.close()
            return proc
        except OSError:
            time.sleep(0.1)
    proc.kill()
    raise AssertionError("server did not start")


def get(port, path):
    c = http.client.HTTPConnection("127.0.0.1", port, timeout=3)
    c.request("GET", path)
    r = c.getresponse()
    body = r.read()
    c.close()
    return r.status, body


def post(port, path, data):
    c = http.client.HTTPConnection("127.0.0.1", port, timeout=3)
    c.request("POST", path, body=data)
    r = c.getresponse()
    r.read()
    c.close()
    return r.status


def test_server_one_shot():
    work = tempfile.mkdtemp(prefix="agent_srv_")
    port = free_port()
    proc = start_server(work, port)
    try:
        assert get(port, "/cmd.sh")[0] == 204, "empty queue should answer 204"
        open(os.path.join(work, "cmd.sh"), "w").write("echo hello\n")
        status, body = get(port, "/cmd.sh")
        assert status == 200 and body == b"echo hello\n", "command not served"
        assert get(port, "/cmd.sh")[0] == 204, "command served twice"
    finally:
        proc.kill()


def test_server_collects_results():
    work = tempfile.mkdtemp(prefix="agent_srv_")
    port = free_port()
    proc = start_server(work, port)
    try:
        assert post(port, "/out", b"player output\n") == 200, "post rejected"
        time.sleep(0.2)
        log = open(os.path.join(work, "out.log"), "rb").read()
        assert b"player output" in log, "result not stored"
        assert b"127.0.0.1" in log, "client address missing from the log header"
    finally:
        proc.kill()


def test_agent_round_trip():
    work = tempfile.mkdtemp(prefix="agent_srv_")
    usb = tempfile.mkdtemp(prefix="agent_usb_")
    port = free_port()
    proc = start_server(work, port)
    try:
        open(os.path.join(work, "cmd.sh"), "w").write(
            'echo agent-ok > "$USB/agent_marker"\necho command-finished\n')
        env = dict(os.environ, USB=usb, SERVER="127.0.0.1:%d" % port,
                   LOOP="8", SLEEP="0.2")
        subprocess.run(["sh", AGENT], env=env, timeout=30)
        assert os.path.exists(os.path.join(usb, "agent_marker")), \
            "agent did not run the command"
        assert os.path.exists(os.path.join(usb, "agent_log.txt")), "agent log missing"
        time.sleep(0.3)
        log = open(os.path.join(work, "out.log"), "rb").read()
        assert b"command-finished" in log, "agent did not post the output"
        assert b"agent start" in open(os.path.join(usb, "agent_log.txt"), "rb").read()
    finally:
        proc.kill()


def test_send_queues_command():
    work = tempfile.mkdtemp(prefix="agent_send_")
    env = dict(os.environ, AGENT_DIR=work)
    subprocess.run(["sh", os.path.join(HERE, "send.sh"), "id; ls /acfg"],
                   env=env, timeout=10, check=True)
    body = open(os.path.join(work, "cmd.sh")).read()
    assert body.strip() == "id; ls /acfg", "queued command differs: %r" % body


def test_region_switch_queues_write():
    work = tempfile.mkdtemp(prefix="agent_region_")
    env = dict(os.environ, AGENT_DIR=work)
    subprocess.run(["sh", os.path.join(HERE, "region.sh"), "2"], env=env,
                   timeout=10, check=True)
    body = open(os.path.join(work, "cmd.sh")).read()
    assert "seek=237" in body, "BD offset missing: %r" % body
    assert "\\x02" in body, "region byte missing: %r" % body
    assert "sync" in body, "sync missing: %r" % body


def test_region_switch_accepts_combination():
    work = tempfile.mkdtemp(prefix="agent_region_")
    env = dict(os.environ, AGENT_DIR=work)
    subprocess.run(["sh", os.path.join(HERE, "region.sh"), "3"], env=env,
                   timeout=10, check=True)
    body = open(os.path.join(work, "cmd.sh")).read()
    assert "seek=237" in body, "BD offset missing: %r" % body
    assert "\\x03" in body, "region byte missing: %r" % body


def test_region_switch_rejects_bad_value():
    work = tempfile.mkdtemp(prefix="agent_region_")
    env = dict(os.environ, AGENT_DIR=work)
    p = subprocess.run(["sh", os.path.join(HERE, "region.sh"), "7"], env=env,
                       timeout=10)
    assert p.returncode != 0, "invalid region accepted"
    assert not os.path.exists(os.path.join(work, "cmd.sh")), "command was queued anyway"


def test_agent_poll_window_is_long():
    """Default LOOP x SLEEP must cover at least a day of polling."""
    text = open(AGENT).read()
    loop = re.search(r"^LOOP=\$\{LOOP:-(\d+)\}", text, re.M)
    sleep = re.search(r"^SLEEP=\$\{SLEEP:-(\d+)\}", text, re.M)
    assert loop and sleep, "LOOP/SLEEP defaults not found in run.sh"
    window = int(loop.group(1)) * int(sleep.group(1))
    assert window >= 86400, "default poll window is %d s, want >= 86400" % window


def main():
    for name, fn in [
        ("server serves a command once", test_server_one_shot),
        ("server stores posted output", test_server_collects_results),
        ("agent round trip", test_agent_round_trip),
        ("agent polls for at least a day", test_agent_poll_window_is_long),
        ("send.sh queues a command", test_send_queues_command),
        ("region.sh queues the BD write", test_region_switch_queues_write),
        ("region.sh accepts a combination", test_region_switch_accepts_combination),
        ("region.sh rejects a bad region", test_region_switch_rejects_bad_value),
    ]:
        check(name, fn)
    failed = [r for r in RESULTS if not r[0]]
    for ok, name, detail in RESULTS:
        print(("PASS " if ok else "FAIL ") + name + (": " + detail if detail else ""))
    print("\n%d/%d passed" % (len(RESULTS) - len(failed), len(RESULTS)))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
