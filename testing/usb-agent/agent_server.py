#!/usr/bin/env python3
"""Command server for the player agent.

Run on the Mac:  python3 agent_server.py        (PORT=8000 by default)
Then:            ./send.sh 'id; ls /acfg'
The agent on the player polls GET /cmd.sh, runs what it gets with sh,
and POSTs the output to /out, which this prints and appends to out.log.

GET  /ping     -> 200 "ok"           reachability check
GET  /cmd.sh   -> 200 command body   handed out once, then cleared
POST /out      -> 200                body appended to out.log
"""
import os
import time
from http.server import BaseHTTPRequestHandler, HTTPServer

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = os.environ.get("AGENT_DIR", HERE)
CMD = os.path.join(WORK, "cmd.sh")
OUT = os.path.join(WORK, "out.log")


class Handler(BaseHTTPRequestHandler):
    def _send(self, code, body=b""):
        self.send_response(code)
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        if body:
            self.wfile.write(body)

    def do_GET(self):
        if self.path.startswith("/ping"):
            self._send(200, b"ok\n")
        elif self.path.startswith("/cmd.sh"):
            try:
                data = open(CMD, "rb").read()
            except OSError:
                data = b""
            if data.strip():
                open(CMD, "wb").write(b"")  # one shot
                print("[served] %d bytes" % len(data))
                self._send(200, data)
            else:
                self._send(204)
        else:
            self._send(404)

    def do_POST(self):
        if self.path.startswith("/out"):
            n = int(self.headers.get("Content-Length", "0"))
            body = self.rfile.read(n)
            peer = self.client_address[0]
            with open(OUT, "ab") as f:
                f.write(b"\n--- %s from %s\n" % (time.ctime().encode(), peer.encode()))
                f.write(body)
            text = body.decode("utf-8", "replace")
            print("=" * 60)
            print("[from %s]" % peer)
            print(text.rstrip())
            self._send(200)
        else:
            self._send(404)

    def log_message(self, *args):
        pass


if __name__ == "__main__":
    port = int(os.environ.get("PORT", "8000"))
    print("listening on 0.0.0.0:%d" % port)
    print("queue a command with: ./send.sh 'id; ls /acfg'")
    print("commands: %s   results: %s" % (CMD, OUT))
    HTTPServer(("0.0.0.0", port), Handler).serve_forever()
