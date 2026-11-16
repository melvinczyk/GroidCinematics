"""Animations as Blockbench keyframes. The clips (acore) are keyed in the 3dixel frame; here they become editor values of the Blockbench
frame (a proper 180 degree turn about y of the 3dixel frame): rotation = Z-Y-X Euler of P R P, position = (-x, y, -z), about the bone pivot.
Keys are sampled, unwrapped, thinned, and written as catmull-rom keyframes; Blockbench then exports them with the GeckoLib plugin."""
import importlib, json, math, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.path.insert(0, os.path.dirname(HERE))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from render import rot_matrix
from export import euler_zyx, PM
import bbtool, build as B


def rot_to_bb(rot):
    return np.array(euler_zyx(PM @ rot_matrix(*rot) @ PM))


def unwrap(prev, cur):
    """Pick the Euler triple equal to `cur` (mod 360, or the flipped solution) that is closest to `prev`."""
    a, b, c = cur
    cands = []
    for (x, y, z) in ((a, b, c), (a + 180, 180 - b, c + 180)):
        for i in (-360, 0, 360):
            for j in (-360, 0, 360):
                for k in (-360, 0, 360):
                    cands.append((x + i, y + j, z + k))
    cands = np.array(cands)
    return cands[np.argmin(np.abs(cands - prev).sum(1))]


def rdp(pts, tol):
    """Thin a list of (t, vector) keys, keeping those that deviate from the line between kept neighbours by more than tol."""
    keep = [0, len(pts) - 1]
    def rec(lo, hi):
        t0, v0 = pts[lo]; t1, v1 = pts[hi]; worst, wi = 0, None
        for i in range(lo + 1, hi):
            t, v = pts[i]; u = (t - t0) / (t1 - t0) if t1 > t0 else 0
            e = np.abs(np.asarray(v) - (np.asarray(v0) + u * (np.asarray(v1) - np.asarray(v0)))).max()
            if e > worst: worst, wi = e, i
        if wi is not None and worst > tol:
            keep.append(wi); rec(lo, wi); rec(wi, hi)
    rec(0, len(pts) - 1)
    return [pts[i] for i in sorted(set(keep))]


def clip_to_bb(clip, dt):
    L = clip["length"]; n = int(round(L / dt)); out = {}
    for b, ch in clip["bones"].items():
        d = {}
        if "rot" in ch:
            seq = []; prev = None
            for k in range(n + 1):
                v = rot_to_bb(ch["rot"](k * dt)); v = v if prev is None else unwrap(prev, v); prev = v; seq.append((round(k * dt, 4), v))
            if max(np.abs(np.asarray([v for _, v in seq]) - seq[0][1]).max(), 0) > 0.05: d["rotation"] = rdp(seq, 0.35)
        if "pos" in ch:
            seq = [(round(k * dt, 4), np.asarray(ch["pos"](k * dt)) * np.array([-1, 1, -1])) for k in range(n + 1)]
            if np.abs(np.asarray([v for _, v in seq]) - seq[0][1]).max() > 0.01: d["position"] = rdp(seq, 0.06)
        if "scale" in ch:
            seq = []
            for k in range(n + 1):
                s = ch["scale"](k * dt); s = (s, s, s) if np.isscalar(s) else tuple(s); seq.append((round(k * dt, 4), np.asarray(s, float)))
            if np.abs(np.asarray([v for _, v in seq]) - 1).max() > 0.004: d["scale"] = rdp(seq, 0.01)
        if d: out[b] = d
    return out


def loop_mode(c):
    l = c.get("loop")
    return "loop" if l is True else "hold" if l == "hold_on_last_frame" else "once"


def push(key, only=None, dt_long=0.1, dt_short=0.05):
    m = importlib.import_module(key); a = importlib.import_module(B.MOBS[key][1])
    clips = a.clips()
    for name, c in clips.items():
        if only and name not in only: continue
        dt = dt_short if c["length"] <= 1.05 else dt_long
        data = clip_to_bb(c, dt)
        for b in data: assert b in m.BONES, (name, b)
        doc = {"name": name, "length": c["length"], "loop": loop_mode(c),
               "bones": {b: {ch: [{"time": t, "x": float(v[0]), "y": float(v[1]), "z": float(v[2])} for t, v in keys] for ch, keys in chs.items()} for b, chs in data.items()}}
        p = os.path.join(bbtool.TMP, f"{key}_{name}.json"); json.dump(doc, open(p, "w"))
        bbtool.ev("""(function(){ var d = JSON.parse(require('fs').readFileSync(%s, 'utf8'));
          var old = Animation.all.find(a => a.name == d.name); if (old) old.remove(false);
          var a = new Animation({name: d.name, length: d.length, loop: d.loop, snapping: 20}).add();
          for (var b in d.bones) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g);
            for (var ch in d.bones[b]) d.bones[b][ch].forEach(k => an.addKeyframe({time: k.time, channel: ch, data_points: [{x: k.x, y: k.y, z: k.z}], interpolation: 'catmullrom'})); }
          return true; })()""" % json.dumps(p))
        print(key, name, sum(len(k) for chs in data.values() for k in chs.values()), "keys")


if __name__ == "__main__":
    bbtool.load(sys.argv[1]); push(sys.argv[1], sys.argv[2:] or None)
