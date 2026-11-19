"""Cave dressing for the Toxic rooms (owner, 2026-11-19: the grounds were stale and bland, the set is meant to be a cave).
Every list below is hand-placed for ONE room: broad patches of a close tone (never per-block mixes), low rock humps that heave the floor, rock bumps out of the
walls, stalactite clusters under the roof, gravel and tuff spilled where rock has fallen. Cells that hold props, spawn markers, doors or catwalks are left alone."""
import math, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from toxic_kit import *
os.environ["GROID_REGEN_HAND"] = "1"
ACIDR_ = A + "acidic_radrock"; TUFF = "tuff"; GRAV = "gravel"; COB = "cobbled_deepslate"; SLB = A + "radrock_slab"

def dress(path, patches=(), mounds=(), bumps=(), drips=(), shelves=(), floor=("radrock",), rock=None, slab=None):
    E = Ed(path); R_ = E.R.b
    doors = [p for p in E.jigsaws()]
    marks = [p for p, v in R_.items() if v[0].endswith("_concrete")]
    def clear(x, z, r=1):
        if any(abs(x - d[0]) <= 4 and abs(z - d[2]) <= 4 for d in doors): return False
        return not any(abs(x - m[0]) <= r and abs(z - m[2]) <= r for m in marks)
    def floor_ok(x, z, y=1):
        return (x, y, z) in R_ and R_[(x, y, z)][0].endswith(floor) and E.g(x, y + 1, z) == "air" and (x, y + 1, z) in R_
    for (cx, cz, rx, rz, blk) in patches:        # broad flat patches of a close tone on the floor
        for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
            for z in range(int(cz - rz) - 1, int(cz + rz) + 2):
                if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and floor_ok(x, z): E.s(x, 1, z, blk)
    for (cx, cz, r, h, blk) in mounds:           # a hump of rock: full blocks, a slab on the shoulder
        for x in range(int(cx - r) - 1, int(cx + r) + 2):
            for z in range(int(cz - r) - 1, int(cz + r) + 2):
                d = math.hypot(x - cx, z - cz) / r
                if d <= 1 and clear(x, z, 2) and floor_ok(x, z):
                    hh = h * (1 - d)
                    for y in range(2, 2 + int(hh)): E.s(x, y, z, blk)
                    if hh - int(hh) >= 0.4 or int(hh) == 0: E.s(x, 2 + int(hh), z, (slab or SLB) + "[type=bottom]")
    for (x, y, z, h) in bumps:                   # rock bumps out of a wall: a vertical run of h cells
        for k in range(h):
            if E.g(x, y + k, z) == "air" and (x, y + k, z) in R_ and clear(x, z, 0): E.s(x, y + k, z, (rock or R) if k % 2 == 0 or h < 3 else TUFF)
    for d_ in drips:
        x, z = d_[0], d_[1]; n = d_[2] if len(d_) > 2 else 2                      # stalactites: find the roof, hang n cells of rock and a point
        c = None
        for y in range(2, 40):
            if (x, y, z) in R_ and E.g(x, y, z) != "air": c = y; break
        if c is None or c < 5: continue
        for k in range(1, n + 1):
            if E.g(x, c - k, z) == "air" and (x, c - k, z) in R_: E.s(x, c - k, z, (rock or R) if k < n else DRIP)
    E.save(path)
    return path

def hump_corner(path, **k): return dress(path, **k)
