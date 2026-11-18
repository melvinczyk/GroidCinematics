#!/usr/bin/env python3
"""New KOTM clips composed from the beast's OWN clips (docs/beasts/KOTM_OVERHAUL.md): the geometry is right by construction, because every key is one the
mod's author wrote for that rig. A new clip is a list of segments of originals: slices at a speed and amplitude, mirrored or not, held at the contact, with
the follow-through (overshoot + ring-down) added after each blow. The originals are never edited; new clips are `g_<name>`.

    python tools/kotm_blend.py info <beast>      # clips, lengths, strike times (the frame of fastest motion)
    python tools/kotm_blend.py build <beast>     # compose the beast's clips (tools/kotm_clips.py) into its animation file

seg(clip, t0, t1, amp=1, speed=1, mirror=False, bones=None, hold=0, hit=False): one slice. `bones` limits it to some bones (a set of names); `hold` freezes the
last frame (a contact held a moment); `hit` marks the end of the slice as a contact (its time goes to the hit list, and the ring-down follows it).
"""
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import beastrig  # noqa: E402

ROOT = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics/animations/kotm')
FPS = 40


def path(beast):
    for d in os.listdir(ROOT):
        p = os.path.join(ROOT, d, beast + '.animation.json')
        if os.path.exists(p):
            return p
    raise SystemExit('no animation file for ' + beast)


class Src:
    """A beast's animation file with Molang baked, sampled per bone channel."""

    def __init__(self, beast):
        self.path = path(beast)
        self.raw = json.load(open(self.path))
        self.clips = beastrig.bake_animation_file(self.raw)['animations']
        self.cache = {}

    def chans(self, clip):
        if clip in self.cache:
            return self.cache[clip]
        out = {}
        for b, chs in self.clips[clip].get('bones', {}).items():
            for ch, kf in chs.items():
                if ch == 'scale':
                    continue
                if isinstance(kf, list):
                    kf = {'0': kf}
                pts = []
                for t, v in kf.items():
                    if t in ('vector', 'lerp_mode'):
                        pts = [(0.0, kf['vector'])]
                        break
                    if isinstance(v, dict):
                        v = v.get('post', v.get('pre', v.get('vector')))
                    pts.append((float(t), [float(x) for x in v]))
                out[(b, ch)] = sorted(pts)
        self.cache[clip] = out
        return out

    def length(self, clip):
        return float(self.clips[clip].get('animation_length') or 1.0)

    def at(self, clip, bone, ch, t):
        pts = self.chans(clip).get((bone, ch))
        if not pts:
            return [0.0, 0.0, 0.0]
        if t <= pts[0][0]:
            return list(pts[0][1])
        for (t0, a), (t1, b) in zip(pts, pts[1:]):
            if t0 <= t <= t1:
                u = 0 if t1 <= t0 else (t - t0) / (t1 - t0)
                return [a[i] + (b[i] - a[i]) * u for i in range(3)]
        return list(pts[-1][1])


def mirror_name(n):
    for a, b in (('left', 'right'), ('Left', 'Right'), ('l_', 'r_'), ('L', 'R'), ('lhand', 'rhand')):
        pass
    if 'left' in n:
        return n.replace('left', 'right')
    if 'right' in n:
        return n.replace('right', 'left')
    if n.startswith('l_'):
        return 'r_' + n[2:]
    if n.startswith('r_'):
        return 'l_' + n[2:]
    if n.startswith('l') and len(n) > 1 and n[1:2].isupper():
        return 'r' + n[1:]
    return n


def seg(clip, t0=0.0, t1=None, amp=1.0, speed=1.0, mirror=False, bones=None, hold=0.0, hit=False, strike=None):
    return dict(clip=clip, t0=t0, t1=t1, amp=amp, speed=speed, mirror=mirror, bones=bones, hold=hold, hit=hit, strike=strike)


def compose(src, segs, fade=0.08):
    """{bone: {channel: {time: [x, y, z]}}} and the hit times."""
    names = set()
    for s in segs:
        for (b, ch) in src.chans(s['clip']):
            if s['bones'] is None or b in s['bones']:
                names.add((mirror_name(b) if s['mirror'] else b, ch))
    # timeline of segments
    t = 0.0
    tl = []
    hits = []
    for s in segs:
        t1 = s['t1'] if s['t1'] is not None else src.length(s['clip'])
        dur = max(0.0, (t1 - s['t0']) / s['speed']) + s['hold']
        tl.append((t, t + dur, s))
        t += dur
        if s['hit']:
            hits.append(round(tl[-1][0] + (s['strike'] - s['t0']) / s['speed'], 3) if s['strike'] is not None else round(t - s['hold'], 3))
    L = t
    n = max(2, int(round(L * FPS)))
    out = {}
    base = {}   # the value at the end of the last segment, for the ring-down

    def val(s, bone, ch, ts):
        sb = mirror_name(bone) if s['mirror'] else bone
        if s['bones'] is not None and sb not in s['bones'] and bone not in s['bones']:
            return None
        srcname = mirror_name(bone) if s['mirror'] else bone
        v = src.at(s['clip'], srcname, ch, ts)
        if s['mirror']:
            v = [-v[0], v[1], v[2]] if ch == 'position' else [v[0], -v[1], -v[2]]
        return [x * s['amp'] for x in v]

    def sample(tt):
        res = {}
        # which segment, and the previous one for the cross-fade
        for k, (a, b, s) in enumerate(tl):
            if a <= tt <= b or k == len(tl) - 1:
                local = min(max(s['t0'] + (tt - a) * s['speed'], s['t0']), s['t1'] if s['t1'] is not None else src.length(s['clip']))
                w = 1.0
                if k > 0 and tt - a < fade:
                    w = (tt - a) / fade
                    w = w * w * (3 - 2 * w)
                prev = tl[k - 1][2] if k > 0 else None
                pend = (prev['t1'] if prev and prev['t1'] is not None else (src.length(prev['clip']) if prev else 0)) if prev else 0
                for (bn, ch) in names:
                    cur = val(s, bn if not s['mirror'] else mirror_name(bn), ch, local)
                    if cur is None:
                        cur = [0.0, 0.0, 0.0]
                    if w < 1.0 and prev is not None:
                        pv = val(prev, bn if not prev['mirror'] else mirror_name(bn), ch, pend)
                        pv = pv or [0.0, 0.0, 0.0]
                        cur = [pv[i] + (cur[i] - pv[i]) * w for i in range(3)]
                    res[(bn, ch)] = cur
                return res
        return res

    frames = []
    for i in range(n + 1):
        frames.append((L * i / n, sample(L * i / n)))
    # ring-down after each contact: a damped swing of the last 0.12 s of motion
    for h in hits:
        for j, (ti, fr) in enumerate(frames):
            d = ti - h
            if 0 <= d <= 0.22:
                kb = min(len(frames) - 1, max(0, int(round((h - 0.12) * FPS))))
                ke = min(len(frames) - 1, int(round(h * FPS)))
                env = math.exp(-d / 0.07) * math.cos(d * 38) * 0.16
                for key, v in fr.items():
                    if key[1] != 'rotation':
                        continue
                    a, b = frames[kb][1].get(key), frames[ke][1].get(key)
                    if a and b:
                        fr[key] = [v[c] + (b[c] - a[c]) * env for c in range(3)]
    for ti, fr in frames:
        for (bn, ch), v in fr.items():
            out.setdefault(bn, {}).setdefault(ch, {})['%.4f' % ti] = {'vector': [round(x, 3) for x in v]}
    return {'animation_length': round(L, 4), 'bones': out}, hits


def build(beast, clips):
    src = Src(beast)
    data = json.load(open(src.path))
    for k in [k for k in data['animations'] if k in {'g_' + n for n in clips}]:
        del data['animations'][k]
    info = {}
    for name, segs in clips.items():
        c, hits = compose(src, segs)
        data['animations']['g_' + name] = c
        info['g_' + name] = (c['animation_length'], hits)
    json.dump(data, open(src.path, 'w'), separators=(',', ':'))
    return info


def strikes(src, clip):
    """(length, time of the fastest motion) of a clip."""
    ch = src.chans(clip)
    L = src.length(clip)
    best, bt = 0, 0
    n = int(L * 20)
    for i in range(1, n):
        t = L * i / n
        sp = 0
        for (b, c), pts in ch.items():
            if c != 'rotation' or len(pts) < 2:
                continue
            a, bb = src.at(clip, b, c, t - 0.05), src.at(clip, b, c, t + 0.05)
            sp += sum(abs(bb[k] - a[k]) for k in range(3))
        if sp > best:
            best, bt = sp, t
    return L, bt


if __name__ == '__main__':
    cmd, beast = sys.argv[1], sys.argv[2]
    if cmd == 'info':
        s = Src(beast)
        for k in s.clips:
            if k.startswith('g_') or not s.clips[k].get('bones'):
                continue
            L, t = strikes(s, k)
            print('%-22s %5.2fs  strike %.2fs  bones %d' % (k, L, t, len(s.clips[k]['bones'])))
    elif cmd == 'build':
        import kotm_clips
        for k, v in build(beast, kotm_clips.CLIPS[beast]).items():
            print(k, v[0], 'hits', v[1])
