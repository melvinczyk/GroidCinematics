#!/usr/bin/env python3
"""Repairs angle wraps in generated beast clips without regenerating them (beastrig.Clip.unwrap does it for new ones).

    python tools/unwrap_anims.py [--check] [file ...]        default: the beast files under assets/groidcinematics/animations/{m3h,mhef} and um/zinogre

A DENSE rotation channel (keys under 0.1 s apart: ours, or a retargeted original sampled at 40 a second) whose step between two keys exceeds 180 degrees is an
IK / Euler wrap (-155 then 169): the limb spun 324 degrees between frames. Shifted by whole turns so it is continuous. Sparse source keys (a deliberate 378 degree
roll over half a second) are never touched. Then every LIMB bone's dense channel is rate-limited to 1,400 degrees a second (a flip becomes a quick swing).
"""
import glob
import json
import os
import sys

LIMB = ('arm', 'leg', 'hand', 'foot', 'toe', 'wing', 'finger', 'claw')
RATE = 1400.0
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/groidcinematics/animations')


def isnum(s):
    try:
        float(s)
        return True
    except ValueError:
        return False


def branch(data, dense):
    """BeastPose blends clips by weighting their angles linearly, so two clips holding the same pose on different turns (-191 and 169) blend to nonsense.
    Every dense channel of one bone and axis is shifted by whole turns to sit within 180 degrees of that bone's circular mean over all the file's clips."""
    import math
    acc = {}
    for (name, bone), vecs in dense.items():
        for a in range(3):
            vals = [v[a] for v in vecs.values()]
            acc.setdefault((bone, a), []).extend(vals)
    center = {}
    for k, vals in acc.items():
        sx = sum(math.cos(math.radians(v)) for v in vals)
        sy = sum(math.sin(math.radians(v)) for v in vals)
        center[k] = math.degrees(math.atan2(sy, sx)) if abs(sx) + abs(sy) > 1e-6 else 0.0
    moved = 0
    for (name, bone), vecs in dense.items():
        for a in range(3):
            mean = sum(v[a] for v in vecs.values()) / len(vecs)
            c = center[(bone, a)]
            shift = -360.0 * round((mean - c) / 360.0)
            if shift:
                for v in vecs.values():
                    v[a] = round(v[a] + shift, 3)
                moved += 1
    return moved


def fix(path, check):
    data = json.load(open(path))
    fixed = 0
    dense = {}
    for name, clip in data['animations'].items():
        if name in ('idle', 'walk', 'run', 'sprint') and 'm3h' in path:   # GROID 0.269: the mod's own, restored (tools/restore_base_clips.py): never touched
            continue
        for bone, chs in clip.get('bones', {}).items():
            rot = chs.get('rotation')
            if not isinstance(rot, dict):
                continue
            ts = sorted((t for t in rot if isnum(t)), key=float)
            if len(ts) < 3:
                continue
            vecs = {}
            for t in ts:
                v = rot[t]
                v = v.get('vector') if isinstance(v, dict) and 'vector' in v else v
                if not isinstance(v, list) or len(v) != 3 or not all(isinstance(x, (int, float)) for x in v):
                    vecs = None
                    break
                vecs[t] = v
            if not vecs or any(float(b) - float(a) >= 0.1 for a, b in zip(ts, ts[1:])):
                continue
            changed = False
            for a in range(3):
                off, prev = 0.0, None
                for t in ts:
                    v = vecs[t][a] + off
                    if prev is not None and abs(v - prev) > 180:
                        shift = -360.0 * round((v - prev) / 360.0)
                        v += shift
                        off += shift
                        changed = True
                    vecs[t][a] = round(v, 3)
                    prev = v
            dense[(name, bone)] = vecs
            if changed:
                fixed += 1
            if any(k in bone.lower() for k in LIMB) and 'specialfx' not in bone:   # a limb never turns faster than RATE degrees a second between keys (beastrig.Clip.limit_limbs)
                for a in range(3):
                    for i in range(1, len(ts)):
                        lim = RATE * max(1e-3, float(ts[i]) - float(ts[i - 1]))
                        d = (vecs[ts[i]][a] - vecs[ts[i - 1]][a] + 180.0) % 360.0 - 180.0   # 0.269: the shortest way round (beastrig.Clip.limit_limbs)
                        if abs(d) > lim or abs(vecs[ts[i - 1]][a] + d - vecs[ts[i]][a]) > 1e-3:
                            vecs[ts[i]][a] = round(vecs[ts[i - 1]][a] + max(-lim, min(lim, d)), 3)
                            fixed += 1
        if fixed and not check:
            pass
    moved = branch(data, dense)
    if (fixed or moved) and not check:
        json.dump(data, open(path, 'w'), separators=(',', ':'))
    return fixed + moved


if __name__ == '__main__':
    files = [a for a in sys.argv[1:] if not a.startswith('--')] or sorted(f for d in ('m3h', 'mhef', 'um') for f in glob.glob(os.path.join(ROOT, d, '*.animation.json')) if d != 'um' or 'zinogre' in f)   # the beasts only: other mobs' wings flap faster than the limit
    total = 0
    for f in files:
        n = fix(f, '--check' in sys.argv)
        total += n
        if n:
            print('%-60s %d channels %s' % (os.path.basename(f), n, 'to fix' if '--check' in sys.argv else 'fixed'))
    print('total', total)
