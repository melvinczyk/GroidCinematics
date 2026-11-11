#!/usr/bin/env python3
"""Packs the extracted candidates (build.py) into one self-contained HTML picker: python tools/memboss_picker/pack.py <out.html>.
Three.js turntable per model (rest pose, no Blockbench needed). Picks are kept in the viewer's browser and copied out as text."""
import base64, json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from mobs import JARS
OUT = os.path.join(HERE, '..', '.cache', 'memboss_picker')


def tight(o):
    if isinstance(o, float):
        return round(o, 3)
    if isinstance(o, list):
        return [tight(x) for x in o]
    if isinstance(o, dict):
        return {k: tight(v) for k, v in o.items() if k not in ('locators', 'poly_mesh')}
    return o


data = []
for m in json.load(open(os.path.join(OUT, 'manifest.json'))):
    d = os.path.join(OUT, m['id'])
    geo = tight(json.load(open(os.path.join(d, 'model.geo.json'))))
    tex = [{'name': t, 'uri': 'data:image/png;base64,' + base64.b64encode(open(os.path.join(d, t + '.png'), 'rb').read()).decode()} for t in m['tex']]
    data.append({'id': m['id'], 'name': m['label'], 'mod': JARS[m['jar']][1], 'geo': geo, 'tex': tex})
html = open(os.path.join(HERE, 'template.html'), encoding='utf-8').read()
html = html.replace('__COUNT__', str(len(data))).replace('__DATA__', json.dumps(data, separators=(',', ':')))
open(sys.argv[1], 'w', encoding='utf-8').write(html)
print(len(data), 'mobs', round(len(html) / 1e6, 2), 'MB')
