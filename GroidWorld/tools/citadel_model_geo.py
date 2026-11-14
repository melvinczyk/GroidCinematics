#!/usr/bin/env python3
"""Turns a Citadel model (AdvancedEntityModel built from AdvancedModelBox in its constructor: Alex's Mobs, Alex's Caves, Cataclysm) into
Bedrock geometry, so it can be opened in Blockbench and kit-bashed (tools/kin_models.py). The sibling of tools/java_model_geo.py, which reads
vanilla LayerDefinition models.

  python3 tools/citadel_model_geo.py <jar> <model class> <out.geo.json>

Reads the constructor's bytecode (javap) on a small stack machine: new AdvancedModelBox, putfield/getfield, setRotationPoint, addChild,
setTextureOffset, addBox(x, y, z, w, h, d, inflate, mirror), setRotateAngle / rotateAngleX..Z. Converted as Blockbench converts a Java
model: pivots made absolute, y flipped about 24, x mirrored, x and y rotations negated.
"""
import json
import math
import re
import sys

from java_model_geo import javap

import subprocess

OP = re.compile(r'^\s*\d+: (\w+)\s*(.*)$')


def constructor(jar, cls):
    out = subprocess.run([javap(), '-c', '-p', '-constants', '-cp', jar, cls], capture_output=True, text=True, check=True).stdout
    m = re.search(r'\n  public [\w.$]+\([^)]*\);\n', out)
    return out[m.end():].split('\n\n', 1)[0]


def run(code):
    stack, fields, boxes, tex = [], {}, [], [64, 64]
    pending_int = []
    for line in code.splitlines():
        m = OP.match(line)
        if not m:
            continue
        op, rest = m.groups()
        cm = rest.split('//', 1)[1].strip() if '//' in rest else ''
        if op.startswith('fconst_'):
            stack.append(float(op[-1]))
        elif op.startswith('iconst_'):
            stack.append(-1 if op.endswith('m1') else int(op[-1]))
        elif op in ('bipush', 'sipush'):
            stack.append(int(rest.split()[0]))
        elif op in ('ldc', 'ldc_w'):
            mm = re.search(r'(float|int) (-?[\d.]+(?:E-?\d+)?)f?', cm)
            stack.append(float(mm.group(2)) if mm else 0.0)
        elif op.startswith('aload'):
            stack.append('this')
        elif op == 'new':
            stack.append({'new': cm})
        elif op == 'dup':
            stack.append(stack[-1])
        elif op == 'invokespecial':
            if 'AdvancedModelBox."<init>"' in cm:
                # args: model (+ optional name String) ; the box is the dup'd 'new'
                nargs = cm.count(';') - 1 if '(' in cm else 0
                while stack and not isinstance(stack[-1], dict):
                    stack.pop()
                b = stack.pop()
                if stack and stack[-1] is b:
                    stack.pop()
                box = {'name': None, 'rp': [0.0, 0.0, 0.0], 'rot': [0.0, 0.0, 0.0], 'cubes': [], 'parent': None, 'uv': [0, 0]}
                boxes.append(box)
                stack.append(box)
            else:
                stack.clear()
        elif op == 'putfield':
            name = cm.split('Field ')[1].split(':')[0]
            v = stack.pop()
            if name in ('texWidth', 'textureWidth'):
                tex[0] = int(v)
            elif name in ('texHeight', 'textureHeight'):
                tex[1] = int(v)
            elif name in ('rotateAngleX', 'rotateAngleY', 'rotateAngleZ') and stack and isinstance(stack[-1], dict):
                stack.pop()['rot']['XYZ'.index(name[-1])] = v
            elif isinstance(v, dict):
                fields[name] = v
                v['name'] = v['name'] or name
            if stack and stack[-1] == 'this':
                stack.pop()
        elif op == 'getfield':
            name = cm.split('Field ')[1].split(':')[0]
            if stack and stack[-1] == 'this':
                stack.pop()
            stack.append(fields.get(name, {'name': name, 'rp': [0, 0, 0], 'rot': [0, 0, 0], 'cubes': [], 'parent': None, 'uv': [0, 0]}))
        elif op == 'invokevirtual':
            meth = cm.split('.')[-1].split(':')[0]
            if meth == 'setRotationPoint':
                z, y, x = stack.pop(), stack.pop(), stack.pop()
                stack.pop()['rp'] = [x, y, z]
            elif meth == 'setRotateAngle' or meth == 'setRotationAngle':
                z, y, x = stack.pop(), stack.pop(), stack.pop()
                b = stack.pop()
                if isinstance(b, dict):
                    b['rot'] = [x, y, z]
            elif meth == 'addChild':
                c = stack.pop()
                p = stack.pop()
                c['parent'] = p
            elif meth == 'setTextureOffset':
                v, u = stack.pop(), stack.pop()
                b = stack[-1]                                   # returns the box
                b['uv'] = [u, v]
            elif meth == 'addBox':
                sig = cm.split('(')[1].split(')')[0]
                n = sig.count('F') + sig.count('Z') + sig.count('I')
                args = [stack.pop() for _ in range(n)][::-1]
                b = stack[-1] if 'AdvancedModelBox;' in cm.split(')')[-1] else stack.pop()
                x, y, z, w, h, d = args[:6]
                infl = args[6] if len(args) > 6 and sig[6] == 'F' else 0.0
                mirror = bool(args[-1]) if sig.endswith('Z') else False
                b['cubes'].append({'o': [x, y, z], 's': [w, h, d], 'uv': list(b['uv']), 'inflate': infl, 'mirror': mirror})
            elif meth == 'updateDefaultPose':
                stack.clear()
            else:
                stack.clear()
        elif op == 'pop':
            if stack:
                stack.pop()
    return boxes, tex


def to_geo(boxes, tex, ident):
    def absrp(b):
        p = [0.0, 0.0, 0.0]
        while b:
            p = [p[k] + b['rp'][k] for k in range(3)]
            b = b['parent']
        return p
    names, bones = {}, []
    for i, b in enumerate(boxes):
        n = b['name'] or 'box%d' % i
        while n in names.values():
            n += '_'
        names[id(b)] = n
    for b in boxes:
        P = absrp(b)
        bone = {'name': names[id(b)], 'pivot': [round(-P[0], 4), round(24 - P[1], 4), round(P[2], 4)]}
        if b['parent'] is not None and id(b['parent']) in names:
            bone['parent'] = names[id(b['parent'])]
        r = b['rot']
        if any(abs(a) > 1e-6 for a in r):
            bone['rotation'] = [round(-math.degrees(r[0]), 4), round(-math.degrees(r[1]), 4), round(math.degrees(r[2]), 4)]
        cubes = []
        for c in b['cubes']:
            x, y, z = c['o']
            w, h, d = c['s']
            cube = {'origin': [round(-(P[0] + x + w), 4), round(24 - (P[1] + y + h), 4), round(P[2] + z, 4)], 'size': [w, h, d], 'uv': c['uv']}
            if c['inflate']:
                cube['inflate'] = c['inflate']
            if c['mirror']:
                cube['mirror'] = True
            cubes.append(cube)
        if cubes:
            bone['cubes'] = cubes
        bones.append(bone)
    return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.' + ident, 'texture_width': tex[0],
                                                                                 'texture_height': tex[1]}, 'bones': bones}]}


def main():
    jar, cls, out = sys.argv[1:4]
    boxes, tex = run(constructor(jar, cls))
    geo = to_geo(boxes, tex, cls.rsplit('.', 1)[-1])
    json.dump(geo, open(out, 'w'), indent=1)
    print(out, len(boxes), 'boxes', sum(len(b['cubes']) for b in boxes), 'cubes, texture', tex)


if __name__ == '__main__':
    main()
