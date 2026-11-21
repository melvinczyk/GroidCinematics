#!/usr/bin/env python3
"""The limb-jerk gate (0.265): the largest rotation step of any LIMB bone between two consecutive keys of a clip, in degrees.

    python tools/beast_jerk_audit.py <fam>/<model> [clip ...] [--max 60] [--all]          e.g. m3h/blangongaremaster walk run
    python tools/beast_jerk_audit.py --gen <generator module> [clip ...]                  audits the generator's clips in memory (before anything is written)

Why: an IK solve per key can flip its branch (a knee through -169 degrees and back inside 0.06 s) while the planted feet still pass `--check`: the limbs "spaz" (owner,
2026-11-15, Blangonga). A real limb swings at most ~40 degrees in a key of 0.05 s; a source clip's fastest snap is under 80. Keys are 0.04-0.07 s apart in our clips.
FAIL: any limb bone steps more than --max (default 70) degrees between dense keys. Nothing ships with a FAIL in a movement or attack clip.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import beastrig as br  # noqa: E402

LIMB = ('arm', 'leg', 'hand', 'foot', 'toe', 'wing', 'finger', 'claw')


def limb(name):
    n = name.lower()
    return any(k in n for k in LIMB) and 'specialfx' not in n


def steps_of_dict(clip):
    out = {}
    for bone, chs in clip.get('bones', {}).items():
        rot = chs.get('rotation')
        if not isinstance(rot, dict) or not limb(bone):
            continue
        ts = sorted((t for t in rot if br._isnum(t)), key=float)
        if len(ts) < 3 or any(float(b) - float(a) >= 0.12 for a, b in zip(ts, ts[1:])):
            continue
        v = [br._sample_channel(rot, float(t)) for t in ts]
        out[bone] = max(max(abs(v[i][a] - v[i - 1][a]) for a in range(3)) for i in range(1, len(v)))
    return out


def steps_of_clip(c):
    c.unwrap()   # the writer unwraps and limits the limbs' rate: judge what would be written
    c.limit_limbs()
    return steps_of_dict(c.json())


def report(clips, mx, show_all):
    bad = 0
    for name, st in clips.items():
        if not st:
            continue
        worst = max(st.items(), key=lambda kv: kv[1])
        fail = worst[1] > mx
        bad += fail
        if fail or show_all:
            print('%-26s worst %-14s %5.0f deg  %s' % (name, worst[0], worst[1], 'FAIL' if fail else 'ok'))
    print('%d of %d clips fail (limb step over %d degrees between keys)' % (bad, len(clips), mx))
    return bad


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    mx = int(sys.argv[sys.argv.index('--max') + 1]) if '--max' in sys.argv else 70
    args = [a for a in args if a != str(mx)]
    if '--gen' in sys.argv:
        mod = __import__(args[0])
        only = args[1:]
        clips = {k: steps_of_clip(v) for k, v in mod.build().items() if isinstance(v, br.Clip) and (not only or k in only)}
    else:
        model = args[0]
        fam, name = model.rsplit('/', 1)
        anim = os.path.join(br.RES, 'animations', fam, name + '.animation.json')
        A = json.load(open(anim))['animations']
        only = args[1:]
        clips = {k: steps_of_dict(v) for k, v in A.items() if not k.endswith('_src') and (not only or k in only)}
    sys.exit(1 if report(clips, mx, '--all' in sys.argv) else 0)
