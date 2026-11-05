#!/usr/bin/env python3
"""Serves the built picker (tools/.cache/beast_picker) on http://localhost:8765 and keeps the owner's answers in picks.json.
  python tools/beast_picker/serve.py
"""
import http.server
import json
import os

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '.cache', 'beast_picker')
PICKS = os.path.join(ROOT, 'picks.json')


class H(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *a, **k):
        super().__init__(*a, directory=ROOT, **k)

    def do_POST(self):
        if self.path != '/save':
            self.send_error(404)
            return
        body = self.rfile.read(int(self.headers.get('Content-Length', 0)))
        json.loads(body)  # refuse junk
        with open(PICKS, 'wb') as f:
            f.write(body)
        self.send_response(204)
        self.end_headers()

    def end_headers(self):
        self.send_header('Cache-Control', 'no-store')
        super().end_headers()

    def log_message(self, *a):
        pass


if __name__ == '__main__':
    print('http://localhost:8765')
    http.server.ThreadingHTTPServer(('127.0.0.1', 8765), H).serve_forever()
