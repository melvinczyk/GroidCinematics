"""Z-fight check: every face of every part (rotated ones and cards included) posed at rest, then each pair of faces that lie in the same plane,
face the same way (or either is double-sided) and overlap with real area. Those flicker in game. Usage (from tools/copper_redesign):
python zfight.py <mob> [...]; exits 1 when any pair is found. Parts of different bones count too (they share the rest pose)."""
import sys, os, importlib
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cu  # noqa: F401  (registers painters)
from export import composite

CORNERS = {"front": [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)], "back": [(0, 0, 0), (1, 0, 0), (1, 1, 0), (0, 1, 0)],
           "right": [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)], "left": [(0, 0, 0), (0, 1, 0), (0, 1, 1), (0, 0, 1)],
           "top": [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)], "bottom": [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]}
TOL = 0.15                                                          # planes closer than this flicker at game distance too
NORMAL = {"front": (0, 0, 1), "back": (0, 0, -1), "right": (1, 0, 0), "left": (-1, 0, 0), "top": (0, 1, 0), "bottom": (0, -1, 0)}


def faces(p):
    f, t = np.array(p["from"], float), np.array(p["to"], float)
    R, c = composite(p["tr"])
    out = []
    for k in CORNERS:
        if k not in p["tex"] and not p.get("double"): continue
        if p.get("double") and k not in p["tex"]: continue
        pts = np.array([f + (t - f) * np.array(q) for q in CORNERS[k]])
        if np.ptp(pts, 0).tolist().count(0.0) > 1: continue           # degenerate face of a card
        if c is not None: pts = (R @ (pts - c).T).T + c
        n = R @ np.array(NORMAL[k], float) if c is not None else np.array(NORMAL[k], float)
        out.append((pts, n, bool(p.get("double")), k))
    return out


def sat_overlap(a, b, n):
    """Two convex quads in one plane overlap with area (separating axis test in the plane)."""
    for poly in (a, b):
        for i in range(4):
            e = poly[(i + 1) % 4] - poly[i]; ax = np.cross(n, e)
            if np.linalg.norm(ax) < 1e-9: continue
            pa, pb = a @ ax, b @ ax
            if pa.max() <= pb.min() + 1e-4 or pb.max() <= pa.min() + 1e-4: return False
    return True


def check(mod):
    m = importlib.import_module(mod); P = m.build_parts()
    if getattr(m, "REST", False):
        import mg; P = mg.rest(P, m.BONES)
    F = [(i, *fc) for i, p in enumerate(P) for fc in faces(p)]
    bad = []
    for x in range(len(F)):
        i, A, na, da, ka = F[x]
        for y in range(x + 1, len(F)):
            j, Bq, nb, db, kb = F[y]
            if i == j: continue
            same = np.allclose(na, nb, atol=1e-4); opp = np.allclose(na, -nb, atol=1e-4)
            if not (same or ((da or db) and opp)): continue
            if abs((Bq[0] - A[0]) @ na) > TOL: continue
            if sat_overlap(A, Bq, na): bad.append((P[i]["g"], i, ka, P[j]["g"], j, kb))
    for b in bad: print("  ", b)
    print(mod, len(bad), "z-fighting face pairs")
    return len(bad)


if __name__ == "__main__":
    sys.exit(1 if sum(check(a) for a in sys.argv[1:]) else 0)
