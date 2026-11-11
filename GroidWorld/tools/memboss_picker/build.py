#!/usr/bin/env python3
"""Pulls the memory-boss candidates' GeckoLib models, animations and textures out of the 7 jars into tools/.cache/memboss_picker/<id>/
(gitignored: third-party art). Java-model mobs go through tools/java_model_geo.py. Then render.py renders them in Blockbench."""
import json, os, re, subprocess, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from mobs import JARS, M, JAVA
MODS = r'C:\Users\Nick\curseforge\minecraft\Instances\Test modpack\mods'
OUT = os.path.join(HERE, '..', '.cache', 'memboss_picker')
zs = {k: zipfile.ZipFile(os.path.join(MODS, v[0])) for k, v in JARS.items()}


def find(z, suffix):
    for n in z.namelist():
        if n.endswith(suffix):
            return n


def tex_path(z, base):
    for n in z.namelist():
        if n.endswith('/' + base + '.png') and re.search(r'/textures/entit', n):
            return n


manifest = []
for (mid, jar, label, geo, texs) in M:
    z = zs[jar]
    d = os.path.join(OUT, mid)
    os.makedirs(d, exist_ok=True)
    g = find(z, '/' + geo + '.geo.json')
    if not g:
        print('NO GEO', mid)
        continue
    open(os.path.join(d, 'model.geo.json'), 'wb').write(z.read(g))
    a = find(z, '/' + geo + '.animation.json') or find(z, '/' + re.sub(r'(_armed|_?\d+)$', '', geo) + '.animation.json')
    if a:
        open(os.path.join(d, 'model.animation.json'), 'wb').write(z.read(a))
    got = []
    for t in texs:
        p = tex_path(z, t)
        if p:
            open(os.path.join(d, t + '.png'), 'wb').write(z.read(p))
            got.append(t)
        else:
            print('NO TEX', mid, t)
    manifest.append({'id': mid, 'jar': jar, 'label': label, 'geo': geo, 'tex': got, 'anim': bool(a)})
for (mid, jar, label, cls, texs) in JAVA:
    z = zs[jar]
    d = os.path.join(OUT, mid)
    os.makedirs(d, exist_ok=True)
    r = subprocess.run([sys.executable, os.path.join(HERE, '..', 'java_model_geo.py'), os.path.join(MODS, JARS[jar][0]), cls,
                        os.path.join(d, 'model.geo.json')], capture_output=True, text=True)
    if r.returncode:
        print('JAVA FAIL', mid, (r.stderr or r.stdout)[-300:])
        continue
    got = []
    for t in texs:
        p = tex_path(z, t)
        if p:
            open(os.path.join(d, t + '.png'), 'wb').write(z.read(p))
            got.append(t)
    manifest.append({'id': mid, 'jar': jar, 'label': label, 'geo': cls.split('.')[-1], 'tex': got, 'anim': False})
json.dump(manifest, open(os.path.join(OUT, 'manifest.json'), 'w'), indent=1)
print(len(manifest), 'mobs ->', os.path.abspath(OUT))
