"""Classify each ported beast's attack animations by what moves most (tools/beast_moves.py, run from GroidWorld/).

Prints, per animation: the bone groups' motion (sum of rotation change, degrees; root travel, pixels) and the move type
the rule below picks. BeastDamage's MOVES table is this output, read over by hand (see docs/beasts/COMBAT.md).
"""
import json, glob, os, re

A = 'src/main/resources/assets/groidcinematics/animations/'
GROUPS = [('head', r'head|jaw|mouth|neck|nostril|teeth|ear|tusk'), ('arms', r'arm|hand|claw|blade|finger|front_.*leg|fin'),
          ('tail', r'tail|spike'), ('wings', r'wing|membrane'), ('legs', r'leg|foot')]
ROOTS = r'^(bone|bone2|body|controlbone|[a-z]+remaster|arzuros|barioth|basarios|nargacuga|plesioth|rhenokaika|tetsucabra|uragaan|zamtrios|anjanath|barroth|great_girros|great_jagras|jyuratodus|rathalos|zinogre)$'

def frames(ch):
    if isinstance(ch, list): return [ch]
    if isinstance(ch, dict):
        out = []
        for k in sorted(ch, key=lambda s: float(s) if re.match(r'^[0-9.]+$', s) else 0):
            v = ch[k]
            if isinstance(v, dict): v = v.get('vector', v.get('post', v.get('pre', [0, 0, 0])))
            if isinstance(v, list): out.append([x if isinstance(x, (int, float)) else 0 for x in v])
        return out
    return []

def motion(fr):
    return sum(sum(abs(a - b) for a, b in zip(p, q)) for p, q in zip(fr, fr[1:])) + (sum(abs(x) for x in fr[0]) if fr else 0) * 0.5

def classify(name, m):
    n = name.lower()
    if 'roar' in n: return 'ROAR'
    if 'projectile' in n: return 'SHOT'
    if 'wildassault' in n or n.endswith('leap') or n == 'leap': return 'POUNCE'
    if m['root'] > 150: return 'CHARGE'   # a run of 9+ blocks; shorter lunges are the claw or bite they end in
    best = max(('head', 'arms', 'tail'), key=lambda g: m[g] / (1.6 if g == 'head' else 1.0))
    if m['legs'] > 1.4 * max(m['head'], m['arms'], m['tail']): return 'SLAM'
    return {'head': 'BITE', 'arms': 'CLAW', 'tail': 'TAIL'}[best]

for f in sorted(glob.glob(A + 'um/*.json') + glob.glob(A + 'm3h/*remaster*.json')):
    for name, a in json.load(open(f))['animations'].items():
        if re.search(r'idle|walk|run|swim|death|sleep|fly|stun|hover|glide|eat|base|^attack$|on_mud', name, re.I): continue
        m = dict.fromkeys(['head', 'arms', 'tail', 'wings', 'legs', 'root'], 0.0)
        for bone, ch in a.get('bones', {}).items():
            if re.match(ROOTS, bone) and 'position' in ch:
                fr = frames(ch['position'])
                m['root'] = max(m['root'], max((abs(p[2]) + abs(p[1]) * 0.3 for p in fr), default=0))
            r = motion(frames(ch.get('rotation', [0, 0, 0])))
            for g, rx in GROUPS:
                if re.search(rx, bone):
                    m[g] += r
                    break
        if '--java' in __import__('sys').argv:
            if '/m3h/' in f.replace(os.sep, '/') and name != 'spawn': print(f'            "{name}", Move.{classify(name, m)},')
        else:
            print(f"{os.path.basename(f).split('.')[0]:22s} {name:34s} {classify(name, m):7s} " + ' '.join(f"{k}={int(v)}" for k, v in m.items()))
