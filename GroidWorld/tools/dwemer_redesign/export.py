"""3dixel parts -> Bedrock geo + box-UV atlas + glowmask, and a forward-kinematics preview for animations.

Core frame (3dixel): y up, front +z. Bedrock/GeckoLib frame: front -z, so a mob is turned 180 degrees about y: (x,y,z) -> (-x,y,-z).
Every part carries a group name `g`; BONES maps group -> (parent, pivot in core coords)."""
import json, math, os
import numpy as np
from PIL import Image
import sys
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from render import rot_matrix
from dw import euler

PM = np.diag([-1.0, 1.0, -1.0])
FACE_OF = {"north": "front", "south": "back", "east": "right", "west": "left", "up": "top", "down": "bottom"}   # file frame: x as core, z mirrored
FLIP = {"north", "south", "east", "west"}


def composite(tr):
    """A list of (pivot, euler) rotations (innermost first) as one rotation R about a fixed point c: x -> R(x-c)+c."""
    R = np.eye(3); t = np.zeros(3)
    for pv, rot in tr:
        pv = np.asarray(pv, float); Ri = rot_matrix(*rot)
        t = Ri @ (t - pv) + pv; R = Ri @ R
    if np.allclose(R, np.eye(3), atol=1e-9):
        return np.eye(3), None
    c = np.linalg.lstsq(np.eye(3) - R, t, rcond=None)[0]
    return R, c


def rz(a): return rot_matrix(0, 0, a)
def ry(a): return rot_matrix(0, a, 0)
def rx(a): return rot_matrix(a, 0, 0)


def euler_zyx(R):
    """R = Rz(c) Ry(b) Rx(a) (the order GeckoLib and Blockbench apply: x first, then y, then z) -> (a, b, c) in degrees."""
    s = -R[2, 0]
    b = math.asin(max(-1.0, min(1.0, s)))
    if abs(s) > 0.99999:
        a = 0.0; c = math.atan2(-R[0, 1], R[1, 1])
    else:
        a = math.atan2(R[2, 1], R[2, 2]); c = math.atan2(R[1, 0], R[0, 0])
    return math.degrees(a), math.degrees(b), math.degrees(c)


def to_bedrock_euler(Rcore):
    """Editor angles (a,b,c) with R_bedrock = Rz(c) Ry(b) Rx(a); the file stores (-a,-b,c)."""
    a, b, c = euler_zyx(PM @ Rcore @ PM)
    return a, b, c


def to_bedrock_euler_checked(Rcore):
    a, b, c = to_bedrock_euler(Rcore)
    assert np.allclose(rz(c) @ ry(b) @ rx(a), PM @ Rcore @ PM, atol=1e-5)
    return [round(-a, 4), round(-b, 4), round(c, 4)]


def export(parts, bones, ident, out_geo, out_tex, atlas_w=256, vis=(4, 4, 1.5)):
    # place every cube's box-UV region on a shelf-packed atlas
    cubes = []
    for p in parts:
        f, t = np.asarray(p["from"], float), np.asarray(p["to"], float)
        sx, sy, sz = (t - f)
        dx, dy, dz = int(round(sx)), int(round(sy)), int(round(sz))
        assert abs(sx - dx) < 1e-6 and abs(sy - dy) < 1e-6 and abs(sz - dz) < 1e-6, ("non-whole", p.get("g"), sx, sy, sz)
        cubes.append((p, f, t, dx, dy, dz, 2 * dz + 2 * dx, dz + dy))
    order = sorted(range(len(cubes)), key=lambda i: -cubes[i][7])
    x = y = rowh = 0; pos = {}
    for i in order:
        w, h = cubes[i][6], cubes[i][7]
        if x + w > atlas_w: x = 0; y += rowh; rowh = 0
        pos[i] = (x, y); x += w; rowh = max(rowh, h)
    atlas_h = y + rowh
    atlas_h = int(math.ceil(atlas_h / 16.0) * 16)
    img = np.zeros((atlas_h, atlas_w, 4)); glow = np.zeros((atlas_h, atlas_w, 4))

    def blit(face, u0, v0, w, h):
        a = face
        if a is None: return
        a = np.asarray(a, float)
        if a.ndim == 2: a = np.concatenate([a, np.ones(a.shape + (1,))], -1)
        if a.shape[2] == 3: a = np.concatenate([a, np.ones(a.shape[:2] + (1,))], -1)
        hh, ww = min(h, a.shape[0]), min(w, a.shape[1])
        for j in range(hh):
            for i in range(ww):
                r, g, b, al = a[j, i]
                if al <= 0.02: continue
                img[v0 + j, u0 + i] = (r, g, b, 1.0)
                if al > 1.5: glow[v0 + j, u0 + i] = (r, g, b, 1.0)

    bone_cubes = {b: [] for b in bones}
    for i, (p, f, t, dx, dy, dz, w, h) in enumerate(cubes):
        u, v = pos[i]; tex = p["tex"]
        faces = {"north": (u + dz, v + dz, dx, dy), "south": (u + 2 * dz + dx, v + dz, dx, dy), "east": (u, v + dz, dz, dy),
                 "west": (u + dz + dx, v + dz, dz, dy), "up": (u + dz, v, dx, dz), "down": (u + dz + dx, v, dx, dz)}
        for fb, (fu, fv, fw, fh) in faces.items():
            if fw > 0 and fh > 0:
                im = tex.get(FACE_OF[fb])
                if im is not None and fb in FLIP: im = np.asarray(im)[:, ::-1]
                blit(im, fu, fv, fw, fh)
        R, c = composite(p["tr"])
        cube = {"origin": [round(f[0], 4), round(f[1], 4), round(-t[2], 4)], "size": [dx, dy, dz], "uv": [u, v]}
        if c is not None:
            cube["pivot"] = [round(c[0], 4), round(c[1], 4), round(-c[2], 4)]
            cube["rotation"] = to_bedrock_euler_checked(R)
        bone_cubes[p["g"]].append(cube)
    geo_bones = []
    for name, spec in bones.items():
        parent, pv = spec[:2]
        b = {"name": name, "pivot": [pv[0], pv[1], -pv[2]]}
        if parent: b["parent"] = parent
        if len(spec) > 2 and spec[2]: b["rotation"] = list(spec[2])          # a rest rotation, file angles (parts are built unrotated)
        if bone_cubes[name]: b["cubes"] = bone_cubes[name]
        geo_bones.append(b)
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + ident, "texture_width": atlas_w, "texture_height": atlas_h,
           "visible_bounds_width": vis[0], "visible_bounds_height": vis[1], "visible_bounds_offset": [0, vis[2], 0]}, "bones": geo_bones}]}
    json.dump(geo, open(out_geo, "w"), indent=1)
    Image.fromarray((np.clip(img, 0, 1) * 255).astype("uint8"), "RGBA").save(out_tex)
    gm = os.path.splitext(out_tex)[0] + "_glowmask.png"
    Image.fromarray((np.clip(glow, 0, 1) * 255).astype("uint8"), "RGBA").save(gm)
    return geo


# ---------------------------------------------------------------- animation: sampling and forward kinematics ----------------------------------------------------------------
def sample(clip, dt=0.05):
    """clip = {'length', 'loop', 'bones': {bone: {'rot': f(t)->(rx,ry,rz), 'pos': f(t)->(x,y,z)}}} -> bedrock animation dict."""
    L = clip["length"]; n = int(round(L / dt))
    bones = {}
    for b, ch in clip["bones"].items():
        out = {}
        for kind, fn in ch.items():
            if kind == "rot":
                out["rotation"] = {f"{k * dt:.2f}": {"vector": [round(v, 3) for v in rot_to_anim(fn(k * dt))]} for k in range(n + 1)}
            elif kind == "pos":
                out["position"] = {f"{k * dt:.2f}": {"vector": [round(v, 3) for v in pos_to_anim(fn(k * dt))]} for k in range(n + 1)}
            elif kind == "scale":
                out["scale"] = {f"{k * dt:.2f}": {"vector": [round(float(v), 3) for v in (lambda s: (s, s, s) if np.isscalar(s) else s)(fn(k * dt))]} for k in range(n + 1)}
        bones[b] = out
    d = {"animation_length": L, "bones": bones}
    if clip.get("loop") is True: d["loop"] = True
    elif clip.get("loop"): d["loop"] = clip["loop"]
    return d


ROT_SIGN = (1, -1, -1)      # core -> bedrock animation rotation, per axis (tuned against the game)
POS_SIGN = (-1, 1, -1)


def rot_to_anim(r):
    return [r[0] * ROT_SIGN[0], r[1] * ROT_SIGN[1], r[2] * ROT_SIGN[2]]


def pos_to_anim(p):
    return [p[0] * POS_SIGN[0], p[1] * POS_SIGN[1], p[2] * POS_SIGN[2]]


def pose_parts(parts, bones, clip, t):
    """Parts of the model posed by `clip` at time t (core frame), for contact sheets."""
    pose = {}
    for b, ch in clip["bones"].items():
        pose[b] = (np.array(ch["rot"](t)) if "rot" in ch else np.zeros(3), np.array(ch["pos"](t)) if "pos" in ch else np.zeros(3),
                   ch["scale"](t) if "scale" in ch else 1.0)
    out = []
    for p in parts:
        q = dict(p); q["tr"] = list(p["tr"]); f = np.array(p["from"], float); to = np.array(p["to"], float)
        b = p["g"]; hidden = False
        while b:
            parent, pv = bones[b]
            rot, pos, sc = pose.get(b, (np.zeros(3), np.zeros(3), 1.0))
            if np.isscalar(sc) and sc < 0.05: hidden = True
            k = float(np.mean(sc)) if not np.isscalar(sc) and np.ptp(sc) < 1e-6 else (float(sc) if np.isscalar(sc) else 1.0)
            if abs(k - 1) > 1e-6:                      # uniform bone scale about the bone pivot (preview only; non-uniform scale is skipped)
                P0 = np.array(pv, float); f = P0 + k * (f - P0); to = P0 + k * (to - P0)
                q["tr"] = [(tuple(P0 + k * (np.array(a) - P0)), r) for a, r in q["tr"]]
                q["sc"] = q.get("sc", 1.0) * k
            if np.any(rot): q["tr"].append((tuple(pv), tuple(rot)))
            if np.any(pos):
                f = f + pos; to = to + pos
                q["tr"] = [((a[0] + pos[0], a[1] + pos[1], a[2] + pos[2]), r) for a, r in q["tr"]]
                # later (parent) bones rotate about their own, unmoved pivots: keep this shift as geometry only
            b = parent
        if hidden: continue
        q["from"], q["to"] = tuple(f), tuple(to)
        out.append(q)
    return out
