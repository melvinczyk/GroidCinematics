#!/usr/bin/env python3
"""Turns a decompiled Citadel model (AdvancedEntityModel built from AdvancedModelBox parts, as Alex's Caves, Alex's Mobs and Cataclysm write
them) into Bedrock geometry, the way tools/java_model_geo.py does for LayerDefinition models (its geo() writes the file).

  python tools/citadel_model_geo.py <Model.java> <out.geo.json>

Reads the constructor: texWidth/texHeight, `new AdvancedModelBox(this...)`, setRotationPoint/setPos, setTextureOffset(...).addBox(...),
addChild, setRotateAngle. Anything else in the file (animation) is ignored.
"""
import json, os, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from java_model_geo import geo

F = r'(-?[\d.]+(?:E-?\d+)?)[FfDd]?'


def parse(src):
    tw = re.search(r'texWidth\s*=\s*(\d+)', src)
    th = re.search(r'texHeight\s*=\s*(\d+)', src)
    tex = (int(tw.group(1)) if tw else 64, int(th.group(1)) if th else 64)
    parts, order = {}, []

    def part(n):
        if n not in parts:
            parts[n] = {'name': n, 'parent': None, 'pose': [0.0] * 6, 'cubes': []}
            order.append(n)
        return parts[n]

    for m in re.finditer(r'this\.(\w+)\s*=\s*new (?:AdvancedModelBox|BasicModelPart|ModelRenderer|ModelPart)\(this', src):
        part(m.group(1))
    for m in re.finditer(r'this\.(\w+)\.(?:setRotationPoint|setPos)\(%s,\s*%s,\s*%s\)' % (F, F, F), src):
        part(m.group(1))['pose'][:3] = [float(m.group(i)) for i in (2, 3, 4)]
    for m in re.finditer(r'this\.(\w+)\.addChild\(this\.(\w+)\)', src):
        part(m.group(2))['parent'] = m.group(1)
    for m in re.finditer(r'this\.setRotateAngle\(this\.(\w+),\s*%s,\s*%s,\s*%s\)' % (F, F, F), src):
        part(m.group(1))['pose'][3:] = [float(m.group(i)) for i in (2, 3, 4)]
    for m in re.finditer(r'this\.(\w+)((?:\.setTextureOffset\(\d+,\s*\d+\)\.addBox\([^;]*?\))+);', src):
        p = part(m.group(1))
        for b in re.finditer(r'setTextureOffset\((\d+),\s*(\d+)\)\.addBox\(([^)]*)\)', m.group(2)):
            a = [x.strip() for x in b.group(3).split(',')]
            nums = [float(re.sub(r'[FfDd]$', '', x)) for x in a if re.match(r'^-?[\d.]+(?:E-?\d+)?[FfDd]?$', x)]
            if len(nums) < 6:
                continue
            p['cubes'].append({'box': nums[:6], 'uv': [int(b.group(1)), int(b.group(2))], 'grow': nums[6] if len(nums) > 6 else 0,
                               'mirror': a[-1] == 'true'})
    out = []
    seen = set()

    def emit(n):                                   # parents before children, as geo() and Bedrock expect
        if n in seen: return
        p = parts[n]
        if p['parent'] in parts: emit(p['parent'])
        elif p['parent']: p['parent'] = None
        seen.add(n); out.append(p)
    for n in order: emit(n)
    return out, tex


if __name__ == '__main__':
    src = open(sys.argv[1], encoding='utf8', errors='ignore').read()
    parts, tex = parse(src)
    if not any(p['cubes'] for p in parts):
        raise SystemExit('no boxes in ' + sys.argv[1])
    os.makedirs(os.path.dirname(os.path.abspath(sys.argv[2])), exist_ok=True)
    json.dump(geo(parts, tex, 'geometry.' + os.path.basename(sys.argv[1])[:-5]), open(sys.argv[2], 'w'), indent=1)
    print(f'{sys.argv[2]}: {len(parts)} parts, {sum(len(p["cubes"]) for p in parts)} cubes, texture {tex}')
