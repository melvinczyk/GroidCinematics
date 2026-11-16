"""Z-fight finder for 3dixel parts: two faces that point the same way, lie in one plane, overlap, and are not buried inside another box
(so the viewer would see both at the same depth). Usage: python zcheck.py <mob> [clip t]   (mob module in this folder; with a clip, the pose at t)."""
import sys, os, importlib
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import export


def boxes(parts):
    out = []
    for p in parts:
        f, t = np.array(p["from"], float), np.array(p["to"], float)
        R, c = export.composite(p["tr"])
        m = (f + t) / 2; h = (t - f) / 2
        ctr = m if c is None else R @ (m - c) + c
        out.append((ctr, h, R, p.get("g", "")))
    return out


def inside(B, pt, eps=-1e-3):
    ctr, h, R, _ = B
    d = R.T @ (pt - ctr)
    return np.all(np.abs(d) < h + eps)


def zfights(parts, n=9, plane_tol=0.02):
    bx = boxes(parts); hits = {}
    for i in range(len(bx)):
        for j in range(i + 1, len(bx)):
            ci, hi, Ri, gi = bx[i]; cj, hj, Rj, gj = bx[j]
            if np.linalg.norm(ci - cj) > np.linalg.norm(hi) + np.linalg.norm(hj): continue
            for ai in range(3):
                for si in (1, -1):
                    na = si * Ri[:, ai]; pa = ci + na * hi[ai]
                    for aj in range(3):
                        for sj in (1, -1):
                            nb = sj * Rj[:, aj]
                            if na @ nb < 0.999: continue
                            pb = cj + nb * hj[aj]
                            if abs((pa - pb) @ na) > plane_tol: continue
                            u = [k for k in range(3) if k != ai]; cnt = 0
                            for a in np.linspace(-1, 1, n):
                                for b in np.linspace(-1, 1, n):
                                    pt = pa + Ri[:, u[0]] * hi[u[0]] * a * 0.98 + Ri[:, u[1]] * hi[u[1]] * b * 0.98
                                    d = Rj.T @ (pt - cj)
                                    k2 = [k for k in range(3) if k != aj]
                                    if abs(d[k2[0]]) < hj[k2[0]] - 1e-3 and abs(d[k2[1]]) < hj[k2[1]] - 1e-3:
                                        q = pt + na * 0.03
                                        if not any(inside(bx[k], q) for k in range(len(bx))): cnt += 1
                            if cnt: hits[(i, j, gi, gj)] = hits.get((i, j, gi, gj), 0) + cnt
    return hits


if __name__ == "__main__":
    key = sys.argv[1]; m = importlib.import_module(key); parts = m.build_parts()
    if len(sys.argv) > 2:
        a = importlib.import_module({"roller": "roller_anim"}.get(key, key + "_anim"))
        parts = export.pose_parts(parts, m.BONES, a.clips()[sys.argv[2]], float(sys.argv[3]))
    h = zfights(parts)
    for k, v in sorted(h.items(), key=lambda kv: -kv[1]): print("z-fight", k, v, "samples")
    print(len(parts), "parts,", len(h), "fighting pairs")
