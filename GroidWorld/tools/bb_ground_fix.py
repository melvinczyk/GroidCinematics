#!/usr/bin/env python3
"""Keeps a beast's action clips out of the ground, measured in Blockbench (MCP on :3000): docs/beasts/BEAST_PLAYBOOK.md, Phase 4.

    python tools/bb_ground_fix.py <fam>/<model> [--check] [--passes 3] [clip ...]

Every frame of every action clip (the stepping loops are left to their generator's IK check) is posed in Blockbench and the lowest point of
each part read. Where a part goes under the rest pose's lowest point (the feet) by more than TOL px:
  the head (neck, head, jaw)     the neck is lifted (its pitch, by the angle that raises the jaw by the deficit)
  the tail (tail*, spikes*)      the tail base is lifted
  anything else (legs, body)     the whole body is lifted (the root's y)
The corrections are smoothed (held over the neighbouring frames, eased in and out) and added to the clip's own keys. Passes repeat until
nothing is under (a big correction can lift one part and drop another). Run it after the generator, every time the generator is run.

Why (Nargacuga, 2026-11-14): its head hangs low and its tail tip is long, so a nod of 20 degrees or a rear-up of 40 put the jaw or the tail
tip a block or more into the floor in 70 of its clips, the previous ones included.
"""
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import bb_beast  # noqa: E402,F401  (bb_kotm.paths for um/ and m3h/)
import bb_kotm  # noqa: E402
import beastrig as br  # noqa: E402

TOL = 2.0
STEPPING = ('walk', 'run', 'g_trot', 'g_gallop', 'g_prowl', 'g_back', 'g_wade')
STEPPING_PRE = ('g_limp', 'g_strafe', 'g_turn', 'g_circle')   # stepping loops: their generator's IK check owns them
LYING = ('g_down_struggle', 'g_knockdown', 'g_get_up', 'g_rest_down', 'g_wake', 'g_sleep', 'g_death', 'g_stagger', 'g_break_reel')   # --float: a body lying or falling rests ON the ground
PLANTED = ('idle', 'g_bleed_idle', 'g_exhausted')            # standing on planted feet: only the head and tail are corrected
PLANTED_PRE = ('g_idle_',)
SKIP_BONES = ('specialfx',)

PARTS = """Animator.preview(); scene.updateMatrixWorld(true); var r = {}; Cube.all.forEach(c => { if (!c.mesh) return; var n = c.parent ? c.parent.name : '?';
 var b = new THREE.Box3().setFromObject(c.mesh); if (!(n in r) || b.min.y < r[n]) r[n] = b.min.y; }); JSON.stringify(r)"""


TAIL_BONES = set()   # every bone carried by the tail (its decorations: Zinogre's club blades), filled by main()


def group(bone, head_bones):
    if bone.startswith(SKIP_BONES):
        return None
    if bone in head_bones:
        return 'head'
    if bone.startswith('tail') or bone.startswith('spikes') or bone in TAIL_BONES:
        return 'tail'
    return 'body'


def sample(keys, t):
    return br._sample_channel(keys, t)


def add_track(clip, bone, ch, axis, corr, times):
    """Adds corr[i] (at times[i]) to one axis of a bone's channel, keying every sampled time."""
    chs = clip['bones'].setdefault(bone, {})
    old = chs.get(ch)
    base = []
    for t in times:
        if old is None:
            base.append([0.0, 0.0, 0.0])
        else:
            v = sample(old, t)
            base.append([float(x) for x in v])
    keys = {}
    for t, b, c in zip(times, base, corr):
        b = list(b)
        b[axis] = round(b[axis] + c, 3)
        keys['%.4f' % t] = b
    if isinstance(old, dict):   # keep the original keys between the samples (their exact values: the samples are on top)
        for k, v in old.items():
            if br._isnum(k) and '%.4f' % float(k) not in keys:
                vv = v if isinstance(v, list) else (v.get('post') or v.get('vector'))
                if isinstance(vv, list):
                    t = float(k)
                    i = min(range(len(times)), key=lambda j: abs(times[j] - t))
                    vv = list(vv)
                    vv[axis] = round(float(vv[axis]) + corr[i], 3)
                    keys['%.4f' % t] = vv
    chs[ch] = dict(sorted(keys.items(), key=lambda kv: float(kv[0])))


def smooth(c, hold=2):
    n = len(c)
    held = [max(c[max(0, i - hold):min(n, i + hold + 1)]) for i in range(n)]
    out = []
    for i in range(n):
        w = held[max(0, i - 1):min(n, i + 2)]
        out.append(sum(w) / len(w))
    return out


def main():
    model = sys.argv[1]
    args = sys.argv[2:]
    check = '--check' in args
    passes = int(args[args.index('--passes') + 1]) if '--passes' in args else 3
    floating = '--float' in args
    only = [a for a in args if not a.startswith('--') and not a.isdigit()]
    geo, anim, _ = bb_kotm.paths(model)
    g = json.load(open(geo))['minecraft:geometry'][0]
    bones = {b['name']: b for b in g['bones']}
    root = [b['name'] for b in g['bones'] if not b.get('parent') and not b['name'].startswith(SKIP_BONES)][0]
    neck = sorted([n for n in bones if 'neck' in n.lower()], key=lambda n: len(n))[0]
    tails = [n for n in bones if n.startswith('tail')]
    tail0 = tails[0] if tails else None   # a tailless beast (Arzuros): no tail to lift

    def under(n, top):   # n is top or carried by it
        while n is not None:
            if n == top:
                return True
            n = bones[n].get('parent')
        return False
    # the head: named so, or carried by the neck (Zinogre's teeth, ears, horns); the tail: carried by its first bone
    head_bones = {n for n in bones if 'neck' in n.lower() or 'head' in n.lower() or 'jaw' in n.lower() or under(n, neck)}
    TAIL_BONES.update(n for n in bones if tail0 and under(n, tail0))

    def lever(top, tips):   # px from a bone's pivot to the farthest cube corner of its chain's tip bones
        p = bones[top]['pivot']
        far = 1.0
        for n in tips:
            for c in bones[n].get('cubes', []):
                o, s = c['origin'], c['size']
                for dy in (0, s[1]):
                    for dz in (0, s[2]):
                        far = max(far, math.hypot(o[1] + dy - p[1], o[2] + dz - p[2]))
        return far

    head_lever = lever(neck, [n for n in head_bones if n != neck])
    tail_lever = (lever(tail0, [n for n in bones if n.startswith('tail') or n.startswith('spikes')]) * 0.8) if tail0 else 1.0
    for it in range(1 if check else passes):
        data = json.load(open(anim))
        A = data['animations']
        short = lambda n: n.rsplit('.', 1)[-1]   # the Unnamed beasts' clips are named animation.<beast>.<clip>
        names = only or [n for n in A if not n.endswith('_src') and short(n) not in STEPPING and not short(n).startswith(STEPPING_PRE)
                         and short(n) not in ('sprint', 'charge_run')]
        bb_kotm.open_model(model)
        bb_kotm.pose('__rest__', 0)
        rest = json.loads(json.loads(bb_kotm.ev(PARTS)))
        ground = min(v for k, v in rest.items() if group(k, head_bones))
        changed = 0
        for name in names:
            clip = A[name]
            L = float(clip.get('animation_length', 1.0))
            n = max(2, int(round(L * 20)))
            times = [L * i / n for i in range(n + 1)]
            dh, dt, db = [], [], []
            lows = []
            worst = (0.0, '')
            for t in times:
                bb_kotm.pose(name, t)
                low = json.loads(json.loads(bb_kotm.ev(PARTS)))
                d = {'head': 0.0, 'tail': 0.0, 'body': 0.0}
                lows.append(min((y for b, y in low.items() if group(b, head_bones)), default=ground))
                for b, y in low.items():
                    gname = group(b, head_bones)
                    if gname and y < ground - TOL:
                        d[gname] = max(d[gname], ground - y)
                        if ground - y > worst[0]:
                            worst = (ground - y, '%s@%.2f' % (b, t))
                dh.append(d['head'])
                dt.append(d['tail'])
                db.append(d['body'])
            if floating:   # GROID 0.265 (owner: g_down_struggle hangs in the sky): the lowest part of a lying or falling body is on the ground, not above it
                if short(name) not in LYING:
                    continue
                fl = [max(0.0, y - ground - 1.0) for y in lows]
                if max(fl) <= 3.0:
                    continue
                print('%s%-24s %6.1f px in the air (lowest part %.1f over the feet)' % ('' if check else 'float  ', name, max(fl), max(lows) - ground), flush=True)
                if check:
                    continue
                avg = [sum(fl[max(0, i - 1):i + 2]) / len(fl[max(0, i - 1):i + 2]) for i in range(len(fl))]
                add_track(clip, root, 'position', 1, [-x for x in avg], times)
                changed += 1
                continue
            if worst[0] <= 0:
                continue
            print('%s%-24s %6.1f px under (%s)' % ('' if check else 'pass %d  ' % (it + 1), name, worst[0], worst[1]), flush=True)
            if check:
                continue
            changed += 1
            if short(name) in PLANTED or short(name).startswith(PLANTED_PRE):
                db = [0.0] * len(db)
            if any(db):   # the body first: lifting it lifts the head and tail with it
                lift = smooth(db)
                add_track(clip, root, 'position', 1, lift, times)
                dh = [max(0.0, h - l) for h, l in zip(dh, lift)]
                dt = [max(0.0, x - l) for x, l in zip(dt, lift)]
            if any(dh):
                add_track(clip, neck, 'rotation', 0, [-math.degrees(math.asin(min(0.95, x / head_lever))) * 1.15 for x in smooth(dh)], times)
            if any(dt) and tail0:
                add_track(clip, tail0, 'rotation', 0, [math.degrees(math.asin(min(0.95, x / tail_lever))) * 1.15 for x in smooth(dt)], times)
        if not check:
            json.dump(data, open(anim, 'w'), separators=(',', ':'))
            print('pass %d: %d clips corrected' % (it + 1, changed), flush=True)
            if not changed:
                break


if __name__ == '__main__':
    main()
