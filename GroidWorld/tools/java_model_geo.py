#!/usr/bin/env python3
"""Turns a mod's Java entity model (a vanilla LayerDefinition built in createBodyLayer) into Bedrock geometry, so models that
ship no .geo.json (Legendary Monsters' Possessed Paladin) can be opened in Blockbench and transplanted by gen_armor.py.

  python tools/java_model_geo.py <jar> <model class> <out.geo.json>
  e.g. python tools/java_model_geo.py libs/legendarymonsters-2.2.3.jar \\
         net.miauczel.legendary_monsters.entity.client.Model.NewPossessedPaladinModel tools/.cache/paladin.geo.json

Reads createBodyLayer's bytecode (javap from the JDK) and runs its builder calls on a small stack machine: addOrReplaceChild,
CubeListBuilder.create/texOffs/addBox/mirror, PartPose.offset/offsetAndRotation, CubeDeformation, LayerDefinition.create.
Converted the way Blockbench converts a Java model: y flipped about 24, x mirrored, pivots made absolute, x/y rotations negated.
"""
import glob
import json
import math
import os
import re
import subprocess
import sys


MOJ = {('MeshDefinition', 'getRoot', False): 'm_171576_', ('PartDefinition', 'getChild', False): 'm_171597_',
       ('CubeDeformation', 'extend', False): 'm_171469_', ('CubeListBuilder', 'create', False): 'm_171558_',
       ('CubeListBuilder', 'texOffs', False): 'm_171514_', ('CubeListBuilder', 'mirror', True): 'm_171555_',
       ('CubeListBuilder', 'mirror', False): 'm_171480_', ('CubeListBuilder', 'addBox', False): 'm_171488_',
       ('PartPose', 'offset', False): 'm_171419_', ('PartPose', 'offsetAndRotation', False): 'm_171423_',
       ('PartDefinition', 'addOrReplaceChild', False): 'm_171599_', ('LayerDefinition', 'create', False): 'm_171565_'}


def javap():
    for p in sorted(glob.glob(r'C:\Program Files\*\jdk-17*\bin\javap.exe')) + ['javap']:
        if p == 'javap' or os.path.exists(p):
            return p


def bytecode(jar, cls):
    out = subprocess.run([javap(), '-c', '-p', '-constants', '-cp', jar, cls], capture_output=True, text=True, check=True).stdout
    m = re.search(r'(createBodyLayer|createArmorLayer)\([^)]*\);', out)  # an armor model's layer takes the armor's CubeDeformation
    if m is None:                                                         # other names (Twilight Forest's create(), MCreator's): the first static LayerDefinition maker
        m = re.search(r'static net\.minecraft\.client\.model\.geom\.builders\.LayerDefinition \w+\([^)]*\);', out)
    body = out[m.start():]
    return body.split('\n\n', 1)[0]  # the layer method may be the class's last


# HumanoidModel.createMesh: each part's offset and its armor box (box, uv, mirrored); the hat layer is left out (armor hides it)
BIPED = {'head': ((0, 0, 0), [((-4, -8, -4, 8, 8, 8), (0, 0), False)]),
         'body': ((0, 0, 0), [((-4, 0, -2, 8, 12, 4), (16, 16), False)]),
         'right_arm': ((-5, 2, 0), [((-3, -2, -2, 4, 12, 4), (40, 16), False)]),
         'left_arm': ((5, 2, 0), [((-1, -2, -2, 4, 12, 4), (40, 16), True)]),
         'right_leg': ((-1.9, 12, 0), [((-2, 0, -2, 4, 12, 4), (0, 16), False)]),
         'left_leg': ((1.9, 12, 0), [((-2, 0, -2, 4, 12, 4), (0, 16), True)])}
OPERAND = re.compile(r'^\s*\d+: (\w+)\s*(.*)$')


def run(code):
    stack, local, parts, tex = [], {'0': {'grow': float(os.environ.get('GROW', 1.0))}}, [], None
    for line in code.splitlines():
        m = OPERAND.match(line)
        if not m:
            continue
        op, rest = m.groups()
        comment = rest.split('//', 1)[1].strip() if '//' in rest else ''
        if op in ('ldc', 'ldc_w', 'ldc2_w'):
            kind, val = comment.split(' ', 1)
            stack.append(val if kind == 'String' else float(val.rstrip('fdFD')))
        elif op.startswith('fconst_') or op.startswith('iconst_'):
            stack.append(-1.0 if op == 'iconst_m1' else float(op[-1]))
        elif op in ('bipush', 'sipush'):
            stack.append(float(rest.split()[0]))
        elif op == 'fneg':
            stack.append(-stack.pop())
        elif op.startswith('aload'):
            stack.append(local[op.split('_')[1] if '_' in op else rest.split()[0]])
        elif op.startswith('astore'):
            local[op.split('_')[1] if '_' in op else rest.split()[0]] = stack.pop()
        elif op == 'new':
            stack.append({'new': comment})
        elif op == 'dup':
            stack.append(stack[-1])
        elif op == 'pop':
            stack.pop()
        elif op == 'getstatic':
            stack.append({'pose': (0, 0, 0, 0, 0, 0)} if 'PartPose' in comment else None)
        elif op.startswith('invoke'):
            sig = comment.split(' ', 1)[1]
            name, args = sig.split(':', 1)[0], sig.split('(', 1)[1].split(')', 1)[0]
            name = MOJ.get((name.rsplit('.', 1)[0].rsplit('/', 1)[-1], name.rsplit('.', 1)[-1], args == 'Z'), None) and name.rsplit('.', 1)[0] + '.' + MOJ[(name.rsplit('.', 1)[0].rsplit('/', 1)[-1], name.rsplit('.', 1)[-1], args == 'Z')] or name  # a dev (Mojang-named) build
            if name.endswith('MeshDefinition."<init>"'):
                stack.pop(); stack.pop()
                stack.append({'part': None})
            elif name.endswith('MeshDefinition.m_171576_'):  # getRoot
                stack.pop()
                stack.append({'part': None})
            elif name.endswith('HumanoidModel.m_170681_'):  # createMesh(deformation, yOffset): the biped parts, uncubed here
                stack.pop(); stack.pop()
                for nm, (o, cubes) in BIPED.items():
                    parts.append({'name': nm, 'parent': None, 'pose': o + (0, 0, 0),
                                  'cubes': [{'box': c[0], 'grow': local['0']['grow'], 'uv': c[1], 'mirror': c[2]} for c in cubes]})
                stack.append({'mesh': True})
            elif name.endswith('PartDefinition.m_171597_'):  # getChild
                nm = stack.pop(); stack.pop()
                stack.append({'part': nm})
            elif name.endswith('CubeDeformation.m_171469_'):  # extend
                g = stack.pop(); stack.append({'grow': stack.pop()['grow'] + g})
            elif name.endswith('CubeDeformation."<init>"'):
                g = stack.pop(); stack.pop(); stack.pop()
                stack.append({'grow': g})
            elif name.endswith('CubeListBuilder.m_171558_'):  # create
                stack.append({'cubes': [], 'u': 0, 'v': 0, 'mirror': False})
            elif name.endswith('CubeListBuilder.m_171514_'):  # texOffs
                v, u = stack.pop(), stack.pop()
                b = stack[-1]; b['u'], b['v'] = u, v
            elif name.endswith('CubeListBuilder.m_171555_'):  # mirror(bool)
                f = stack.pop(); stack[-1]['mirror'] = bool(f)
            elif name.endswith('CubeListBuilder.m_171480_'):  # mirror()
                stack[-1]['mirror'] = True
            elif name.endswith('CubeListBuilder.m_171488_') and args.startswith('FFFFFFL'):
                g = stack.pop()['grow']
                d, h, w, z, y, x = (stack.pop() for _ in range(6))
                b = stack[-1]
                b['cubes'].append({'box': (x, y, z, w, h, d), 'grow': g, 'uv': (b['u'], b['v']), 'mirror': b['mirror']})
            elif name.endswith('CubeListBuilder.m_171481_') and args == 'FFFFFF':  # addBox(x, y, z, w, h, d), no deformation
                d, h, w, z, y, x = (stack.pop() for _ in range(6))
                b = stack[-1]
                b['cubes'].append({'box': (x, y, z, w, h, d), 'grow': 0.0, 'uv': (b['u'], b['v']), 'mirror': b['mirror']})
            elif name.endswith('PartPose.m_171419_'):
                z, y, x = stack.pop(), stack.pop(), stack.pop()
                stack.append({'pose': (x, y, z, 0, 0, 0)})
            elif name.endswith('PartPose.m_171423_'):
                rz, ry, rx, z, y, x = (stack.pop() for _ in range(6))
                stack.append({'pose': (x, y, z, rx, ry, rz)})
            elif name.endswith('PartDefinition.m_171599_'):
                pose, b, nm, parent = stack.pop()['pose'], stack.pop(), stack.pop(), stack.pop()['part']
                parts[:] = [q for q in parts if q['name'] != nm]  # addOrReplaceChild: a biped part redefined
                parts.append({'name': nm, 'parent': parent, 'pose': pose, 'cubes': b['cubes']})
                stack.append({'part': nm})
            elif name.endswith('LayerDefinition.m_171565_'):
                th, tw = stack.pop(), stack.pop()
                stack.pop()
                tex = (int(tw), int(th))
                stack.append(None)
            else:
                raise SystemExit('unhandled call ' + sig)
        elif op in ('areturn', 'return'):
            break
        else:
            raise SystemExit('unhandled op ' + line.strip())
    return parts, tex


def geo(parts, tex, ident):
    by = {p['name']: p for p in parts}

    def offset(p):  # absolute Java pivot: offsets summed up the chain (Bedrock pivots are in the unrotated model frame)
        o = [0.0, 0.0, 0.0]
        while p:
            o = [o[i] + p['pose'][i] for i in range(3)]
            p = by.get(p['parent'])
        return o

    bones = []
    for p in parts:
        px, py, pz = offset(p)
        rx, ry, rz = (math.degrees(a) for a in p['pose'][3:])
        bone = {'name': p['name'], 'pivot': [round(-px, 4), round(24 - py, 4), round(pz, 4)]}
        if p['parent']:
            bone['parent'] = p['parent']
        if any(abs(a) > 1e-6 for a in (rx, ry, rz)):
            bone['rotation'] = [round(-rx, 4), round(-ry, 4), round(rz, 4)]
        cubes = []
        for c in p['cubes']:
            x, y, z, w, h, d = c['box']
            cube = {'origin': [round(-(px + x + w), 4), round(24 - (py + y + h), 4), round(pz + z, 4)],
                    'size': [w, h, d], 'uv': [c['uv'][0], c['uv'][1]]}
            if c['grow']:
                cube['inflate'] = c['grow']
            if c['mirror']:
                cube['mirror'] = True
            cubes.append(cube)
        if cubes:
            bone['cubes'] = cubes
        bones.append(bone)
    return {'format_version': '1.12.0', 'minecraft:geometry': [{
        'description': {'identifier': ident, 'texture_width': tex[0], 'texture_height': tex[1]}, 'bones': bones}]}


if __name__ == '__main__':
    jar, cls, out = sys.argv[1:4]
    parts, tex = run(bytecode(jar, cls))
    os.makedirs(os.path.dirname(os.path.abspath(out)), exist_ok=True)
    json.dump(geo(parts, tex, 'geometry.' + cls.rsplit('.', 1)[1]), open(out, 'w'), indent=1)
    print(f'{out}: {len(parts)} parts, {sum(len(p["cubes"]) for p in parts)} cubes, texture {tex}')
