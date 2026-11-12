#!/usr/bin/env python3
"""The effect editor (docs/VFX.md "Editor"): http://localhost:8766. Plays the effect files of assets/groidcinematics/vfx/ with the game's own rules
(vfx.client), lets you edit one and save it back to the file.
  python3 tools/vfx_editor/serve.py          # from GroidWorld/
"""
import http.server
import json
import os
import urllib.parse

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.normpath(os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'groidcinematics'))
VFX = os.path.join(RES, 'vfx')
TEX = os.path.join(RES, 'textures', 'vfx')


def effects():
    out = []
    for root, _, files in os.walk(VFX):
        for f in files:
            if f.endswith('.json') and not f.startswith('_'):
                out.append(os.path.relpath(os.path.join(root, f), VFX)[:-5].replace(os.sep, '/'))
    return sorted(out)


def safe(base, rel):
    p = os.path.normpath(os.path.join(base, rel))
    if not p.startswith(base + os.sep):
        raise ValueError(rel)
    return p


class H(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *a, **k):
        super().__init__(*a, directory=HERE, **k)

    def _json(self, obj, code=200):
        b = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header('Content-Type', 'application/json')
        self.send_header('Content-Length', str(len(b)))
        self.end_headers()
        self.wfile.write(b)

    def do_GET(self):
        u = urllib.parse.urlparse(self.path)
        q = urllib.parse.parse_qs(u.query)
        if u.path == '/api/list':
            return self._json(effects())
        if u.path == '/api/sprites':
            with open(os.path.join(VFX, '_sprites.json')) as f:
                return self._json(json.load(f))
        if u.path == '/api/effect':
            with open(safe(VFX, q['id'][0] + '.json')) as f:
                b = f.read().encode()
            self.send_response(200)
            self.send_header('Content-Type', 'application/json')
            self.end_headers()
            self.wfile.write(b)
            return
        if u.path.startswith('/tex/'):
            p = safe(TEX, u.path[5:])
            with open(p, 'rb') as f:
                b = f.read()
            self.send_response(200)
            self.send_header('Content-Type', 'image/png')
            self.end_headers()
            self.wfile.write(b)
            return
        return super().do_GET()

    def do_POST(self):
        u = urllib.parse.urlparse(self.path)
        q = urllib.parse.parse_qs(u.query)
        if u.path == '/api/shot':                       # a filmstrip from the page, to tools/.cache/vfx_shots/<name>.png
            import base64
            body = self.rfile.read(int(self.headers.get('Content-Length', 0)))
            out = os.path.join(HERE, '..', '.cache', 'vfx_shots')
            os.makedirs(out, exist_ok=True)
            with open(safe(os.path.normpath(out), q['name'][0].replace('/', '_') + '.png'), 'wb') as f:
                f.write(base64.b64decode(body.split(b',', 1)[1]))
            self.send_response(204)
            self.end_headers()
            return
        if u.path != '/api/effect':
            return self.send_error(404)
        body = self.rfile.read(int(self.headers.get('Content-Length', 0)))
        json.loads(body)  # refuse junk
        p = safe(VFX, q['id'][0] + '.json')
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'wb') as f:
            f.write(body)
        self.send_response(204)
        self.end_headers()

    def end_headers(self):
        self.send_header('Cache-Control', 'no-store')
        super().end_headers()

    def log_message(self, *a):
        pass


if __name__ == '__main__':
    print('http://localhost:8766')
    http.server.ThreadingHTTPServer(('127.0.0.1', 8766), H).serve_forever()
