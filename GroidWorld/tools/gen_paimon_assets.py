#!/usr/bin/env python3
"""Builds Paimon's art from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT; NOTICE-paimon.txt): his model and texture as they are, and his animations rebuilt.

  python tools/gen_paimon_assets.py ours   # only our clips (ash_form, hover), into the ported animation file
  python tools/gen_paimon_assets.py gem    # only his second shape's texture (paimon_gem*.png), from his own
  python tools/gen_paimon_assets.py        # writes assets/groidcinematics/{geo,animations,textures}/entity/hand/paimon*
  PAIMON_JAR=/path/wrathofpaimon-*.jar python tools/gen_paimon_assets.py

What it makes
  * paimon.geo.json / paimon.png: his own (11 bones: Head, Body, CAPE, wing1, wing2, halo, arms, legs).
  * paimon_glowmask.png: the warm, bright pixels of his texture (eyes, the runes on his chest, the halo, the gold edge of his wings), lit by GeckoLib's glow layer.
  * paimon_gem.png / paimon_gem_glowmask.png: his second shape, the gem dust incarnate (the owner, 2026-10-25): his own texture's pixels, the stone laid on
    gem dust's own colours (Apotheosis's items/gem_dust.png: indigo, periwinkle, blush), every edge and highlight of it the dust's pale pink sparkle.
    The glowmask is the cracks, the runes and the halo (drawn lit, GeckoLib's eyes render type).
  * paimon.animation.json: every clip we use, named animation.paimon.<clip>. His own clips are resampled at 20 fps and
      - sped up (TEMPO: the mod's are slow; ours strike sooner and recover faster),
      - pushed further (attacks' big rotations x PUSH),
      - given the life the mod's lack: the wings and cape drag behind the body's turns and settle after (a lagged copy of the body's motion),
        the halo always turns and bobs, the head counters the body so his eyes stay on you, and the chest breathes.
    New clips: idle (a full-body breath, wings half-open and shifting, cape in the wind), walk (a fast stalking glide), ash (his death: he breaks to his knees, wings fall,
    the halo drops), ash_rise (the ash stands up into him again), kneel (the command: wings thrown wide, a hand pressed down).

Never hand-edit the outputs.
"""
import glob
import io
import json
import math
import os
import zipfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
OUT = os.path.join(ROOT, "src/main/resources/assets/groidcinematics")
JAR = os.environ.get("PAIMON_JAR") or next(iter(glob.glob(os.path.expanduser("~/Documents/curseforge/minecraft/Instances/Groid Pack OG/mods/wrathofpaimon-*.jar"))
                                       + glob.glob(os.path.expanduser("~/curseforge/minecraft/Instances/Groid Pack OG/mods/wrathofpaimon-*.jar"))), None)
SRC = "assets/wrathofpaimon/"
FPS = 20
BONES = ["bone", "Body", "Head", "wing1", "wing2", "halo", "RightArm", "LeftArm", "RightLeg", "LeftLeg"]

# Axes on this rig (checked in Blockbench, tools/bb_hand.py): Body -x leans forward, +z rolls; arms -x raise forward, RightArm +z / LeftArm -z out to the side;
# legs +x trail back; wing1 (his left) -z lifts the tip, wing2 +z lifts it; "bone" (the root) carries the whole body up and down.


def jar(path):
    with zipfile.ZipFile(JAR) as z:
        return z.read(SRC + path)


# ------------------------------------------------------------------ the rig

def rig(geo):
    """His model, re-rigged so nothing comes loose: the torso turns about the hips, the head and arms hang from the torso (not the root), the legs from the hips."""
    g = geo["minecraft:geometry"][0]
    b = {x["name"]: x for x in g["bones"]}
    b["Body"]["pivot"] = [0, 12, 0]
    for n in ("Head", "RightArm", "LeftArm", "RightLeg", "LeftLeg"):
        b[n]["parent"] = "Body"
    b["RightArm"]["pivot"] = [-5, 22, 0]
    b["LeftArm"]["pivot"] = [5, 22, 0]
    b["RightLeg"]["pivot"][1] = 12
    b["LeftLeg"]["pivot"][1] = 12
    return geo


# ------------------------------------------------------------------ keyed clips

def ease(kind, k):
    k = max(0.0, min(1.0, k))
    if kind == "lin": return k
    if kind == "out": return 1 - (1 - k) ** 3                          # snaps there, settles (a strike)
    if kind == "in": return k ** 3                                     # gathers, then goes (a wind-up into a strike)
    if kind == "back": return 1 + 2.4 * (k - 1) ** 3 + 1.4 * (k - 1) ** 2   # overshoots and comes back
    return k * k * (3 - 2 * k)


def P(**kw):
    """A pose: Body=[x,y,z] rotations; Body_p=[x,y,z] positions; anything left out is at rest."""
    out = {}
    for k, v in kw.items():
        bone, ch = (k[:-2], "position") if k.endswith("_p") else (k, "rotation")
        out.setdefault(bone, {})[ch] = [float(c) for c in v]
    return out


def clip(length, keys, loop=False, beat=None, halo=1.0):
    """Keys: [(t, pose, ease into this key)]. Every bone is interpolated between the keys that name it (rest where none does), then the living layer is added:
    the halo turns and bobs, and {@code beat} (period, amplitude) beats the wings over whatever the keys do."""
    n = int(round(length * FPS)) + 1
    frames = {b: {"rotation": [[0.0] * 3 for _ in range(n)], "position": [[0.0] * 3 for _ in range(n)]} for b in BONES}
    for bone in BONES:
        for ch in ("rotation", "position"):
            pts = [(t, p.get(bone, {}).get(ch, [0.0, 0.0, 0.0]), e) for t, p, e in keys]
            for i in range(n):
                t = i / FPS
                if t <= pts[0][0]: v = pts[0][1]
                elif t >= pts[-1][0]: v = pts[-1][1]
                else:
                    for (t0, a, _), (t1, b, e) in zip(pts, pts[1:]):
                        if t0 <= t <= t1:
                            k = ease(e, (t - t0) / max(1e-6, t1 - t0))
                            v = [a[j] + (b[j] - a[j]) * k for j in range(3)]
                            break
                frames[bone][ch][i] = list(v)
    for i in range(n):
        t = i / FPS
        frames["halo"]["rotation"][i][2] += 360.0 * halo * (i / (n - 1) if loop else t / 2.5)
        frames["halo"]["position"][i][1] += math.sin(2 * math.pi * t / 1.7) * 0.4
        if beat:
            period, amp = beat
            ph = 2 * math.pi * (i / (n - 1) * round(length / period) if loop else t / period)
            down = math.sin(ph)
            stroke = (down if down > 0 else down * 0.6) * amp            # a hard downstroke, a softer recovery
            frames["wing1"]["rotation"][i][2] += stroke
            frames["wing2"]["rotation"][i][2] -= stroke
            frames["wing1"]["rotation"][i][1] += math.cos(ph) * amp * 0.35
            frames["wing2"]["rotation"][i][1] -= math.cos(ph) * amp * 0.35
            frames["bone"]["position"][i][1] -= down * amp * 0.03       # each downstroke lifts him a little
    return frames, n


HOVER = dict(Body=[-8, 0, 0], Head=[14, 0, 0], RightArm=[-12, 0, 12], LeftArm=[-12, 0, -12], RightLeg=[22, 0, 3], LeftLeg=[16, 0, -3],
             wing1=[0, 0, -6], wing2=[0, 0, 6])


def H(**over):
    """The hover pose with some bones changed."""
    d = {k: list(v) for k, v in HOVER.items()}
    for k, v in over.items(): d[k] = v
    return P(**d)


def clips():
    c = {}
    # hovering: a slow heavy beat, head lowered at you, legs hanging back, a slow rise and fall
    c["idle"] = (*clip(2.4, [(0, H(bone_p=[0, 0, 0]), "smooth"), (1.2, H(bone_p=[0, 1.2, 0], Head=[10, 6, 0], Body=[-6, 3, 0]), "smooth"),
                              (2.4, H(bone_p=[0, 0, 0]), "smooth")], loop=True, beat=(1.2, 16)), True)
    # flight: leaning hard into it, legs streaming back, deep fast strokes
    fly = dict(Body=[-42, 0, 0], Head=[30, 0, 0], RightArm=[30, 0, 18], LeftArm=[30, 0, -18], RightLeg=[48, 0, 4], LeftLeg=[40, 0, -4])
    c["fly"] = (*clip(0.8, [(0, P(**fly), "lin"), (0.8, P(**fly), "lin")], loop=True, beat=(0.4, 34)), True)
    # rising out of the ground / out of ash
    c["rise"] = (*clip(1.2, [(0, H(bone_p=[0, -18, 0], Body=[-50, 0, 0], Head=[40, 0, 0], wing1=[0, 0, 70], wing2=[0, 0, -70]), "lin"),
                             (0.7, H(bone_p=[0, -2, 0], Body=[-15, 0, 0], wing1=[0, 0, -40], wing2=[0, 0, 40]), "out"),
                             (1.2, H(), "smooth")]), False)
    # the cuts: a coil (blade back, body turned away), a strike that is almost instant, an overshoot, and back
    def cut(side):
        s = 1 if side == "right" else -1
        arm, other = ("RightArm", "LeftArm") if side == "right" else ("LeftArm", "RightArm")
        return clip(0.5, [(0, H(), "smooth"),
                          (0.14, H(Body=[-4, 45 * s, 8 * s], **{arm: [-150, 0, 40 * s], other: [-20, 0, -20 * s]}, wing1=[0, 0, -30], wing2=[0, 0, 30]), "out"),
                          (0.2, H(Body=[-22, -50 * s, -10 * s], Head=[18, 30 * s, 0], **{arm: [-70, -30 * s, -45 * s], other: [10, 0, -25 * s]}, wing1=[0, 0, 22], wing2=[0, 0, -22], bone_p=[0, -1, -3]), "in"),
                          (0.28, H(Body=[-26, -62 * s, -12 * s], Head=[18, 35 * s, 0], **{arm: [-50, -40 * s, -55 * s]}, wing1=[0, 0, 26], wing2=[0, 0, -26], bone_p=[0, -1, -3]), "out"),
                          (0.5, H(), "smooth")])
    c["slash_right"] = (*cut("right"), False)
    c["slash_left"] = (*cut("left"), False)
    c["spin_slash"] = (*clip(0.55, [(0, H(), "smooth"), (0.12, H(Body=[-10, 40, 0], RightArm=[-90, 0, 80]), "out"),
                                    (0.36, H(Body=[-10, -320, 0], RightArm=[-90, 0, 80], LeftArm=[-90, 0, -80], wing1=[0, 0, 30], wing2=[0, 0, -30]), "in"),
                                    (0.55, H(Body=[-8, -360, 0]), "out")]), False)
    # the Royal chain: a rising cut, a falling cut, and the finisher (up, both hands high, down with everything)
    c["royal_a"] = (*clip(0.5, [(0, H(), "smooth"), (0.12, H(Body=[10, -30, 0], RightArm=[20, 0, 50], wing1=[0, 0, 20], wing2=[0, 0, -20]), "out"),
                                (0.2, H(Body=[-30, 35, -10], RightArm=[-170, 20, -10], Head=[0, -20, 0], wing1=[0, 0, -40], wing2=[0, 0, 40], bone_p=[0, 2, -2]), "in"),
                                (0.5, H(), "smooth")]), False)
    c["royal_b"] = (*clip(0.5, [(0, H(Body=[-30, 35, -10], RightArm=[-170, 20, -10]), "smooth"),
                                (0.1, H(Body=[-5, 40, 0], RightArm=[-175, 0, 30], LeftArm=[-160, 0, -30]), "out"),
                                (0.18, H(Body=[-45, -20, 0], RightArm=[-40, 0, 10], LeftArm=[-40, 0, -10], Head=[25, 0, 0], wing1=[0, 0, 30], wing2=[0, 0, -30], bone_p=[0, -2, -3]), "in"),
                                (0.5, H(), "smooth")]), False)
    c["royal_finisher"] = (*clip(0.8, [(0, H(), "smooth"),
                                       (0.28, H(bone_p=[0, 5, 2], Body=[18, 0, 0], Head=[-20, 0, 0], RightArm=[-178, 0, 15], LeftArm=[-178, 0, -15], wing1=[0, 0, -55], wing2=[0, 0, 55]), "out"),
                                       (0.36, H(bone_p=[0, -3, -4], Body=[-55, 0, 0], Head=[30, 0, 0], RightArm=[-30, 0, 10], LeftArm=[-30, 0, -10], wing1=[0, 0, 45], wing2=[0, 0, -45]), "in"),
                                       (0.5, H(bone_p=[0, -3, -4], Body=[-58, 0, 0], Head=[32, 0, 0], RightArm=[-25, 0, 10], LeftArm=[-25, 0, -10], wing1=[0, 0, 40], wing2=[0, 0, -40]), "out"),
                                       (0.8, H(), "smooth")]), False)
    # the Horizon: a long coil (turned away, both arms back, wings drawn in), then one wide sweep
    c["horizon"] = (*clip(1.0, [(0, H(), "smooth"),
                                (0.6, H(Body=[-5, 80, 10], Head=[10, -40, 0], RightArm=[-40, 0, 100], LeftArm=[-20, 0, -40], wing1=[0, 0, 40], wing2=[0, 0, -40], bone_p=[0, -2, 0]), "smooth"),
                                (0.7, H(Body=[-15, -95, -10], Head=[10, 40, 0], RightArm=[-90, 0, -60], LeftArm=[-60, 0, -90], wing1=[0, 0, -45], wing2=[0, 0, 45], bone_p=[0, -1, 0]), "in"),
                                (0.78, H(Body=[-18, -105, -12], Head=[10, 45, 0], RightArm=[-95, 0, -70], LeftArm=[-60, 0, -95], wing1=[0, 0, -50], wing2=[0, 0, 50]), "out"),
                                (1.0, H(), "smooth")]), False)
    # the rush: crouched and gathered, wings raised high; then the run itself, flat out, wings swept back, blade forward
    c["rush_charge"] = (*clip(0.6, [(0, H(), "smooth"), (0.5, H(Body=[-30, 0, 0], Head=[30, 0, 0], RightArm=[40, 0, 20], LeftArm=[40, 0, -20], wing1=[0, 0, -60], wing2=[0, 0, 60], bone_p=[0, -2, 2]), "smooth"),
                                    (0.6, H(Body=[-32, 0, 0], Head=[32, 0, 0], RightArm=[42, 0, 20], LeftArm=[42, 0, -20], wing1=[0, 0, -64], wing2=[0, 0, 64], bone_p=[0, -2, 2]), "lin")]), False)
    run = dict(Body=[-75, 0, 0], Head=[60, 0, 0], RightArm=[-160, 0, 5], LeftArm=[40, 0, -25], RightLeg=[60, 0, 0], LeftLeg=[55, 0, 0], wing1=[0, 40, 30], wing2=[0, -40, -30])
    c["rush"] = (*clip(0.4, [(0, P(**run), "lin"), (0.4, P(**run), "lin")], loop=True), True)
    # gone and back: wings wrap round him, then burst open
    c["teleport_out"] = (*clip(0.3, [(0, H(), "smooth"), (0.3, H(Body=[-20, 0, 0], Head=[30, 0, 0], RightArm=[-60, 0, -40], LeftArm=[-60, 0, 40], wing1=[0, -70, 20], wing2=[0, 70, -20], bone_p=[0, -3, 0]), "in")]), False)
    c["teleport_in"] = (*clip(0.35, [(0, H(Body=[-20, 0, 0], RightArm=[-60, 0, -40], LeftArm=[-60, 0, 40], wing1=[0, -70, 20], wing2=[0, 70, -20]), "lin"),
                                     (0.12, H(Body=[8, 0, 0], RightArm=[-20, 0, 70], LeftArm=[-20, 0, -70], wing1=[0, 10, -50], wing2=[0, -10, 50]), "out"), (0.35, H(), "smooth")]), False)
    # the comet: up out of reach (arched back, wings beating up), then the dive (head first, wings folded back, both blades forward)
    c["aerial_charge"] = (*clip(0.8, [(0, H(), "smooth"), (0.8, H(bone_p=[0, 8, 0], Body=[20, 0, 0], Head=[-25, 0, 0], RightArm=[-170, 0, 30], LeftArm=[-170, 0, -30], wing1=[0, 0, -70], wing2=[0, 0, 70]), "out")], beat=(0.4, 20)), False)
    c["dive"] = (*clip(0.6, [(0, H(Body=[20, 0, 0], RightArm=[-170, 0, 30], LeftArm=[-170, 0, -30], wing1=[0, 0, -70], wing2=[0, 0, 70]), "lin"),
                             (0.15, P(Body=[-110, 0, 0], Head=[50, 0, 0], RightArm=[-170, 0, 8], LeftArm=[-170, 0, -8], RightLeg=[10, 0, 0], LeftLeg=[10, 0, 0], wing1=[0, 70, 40], wing2=[0, -70, -40]), "in"),
                             (0.35, H(bone_p=[0, -4, 0], Body=[-40, 0, 0], Head=[25, 0, 0], RightArm=[-30, 0, 30], LeftArm=[-30, 0, -30], wing1=[0, 0, -60], wing2=[0, 0, 60]), "out"),
                             (0.6, H(), "smooth")]), False)
    # casts: the halo (both arms up, head back, wings high), the phantoms (arms thrown wide), the awakening (head down, then everything opens at once)
    c["halo_cast"] = (*clip(0.9, [(0, H(), "smooth"), (0.3, H(Body=[16, 0, 0], Head=[-30, 0, 0], RightArm=[-172, 0, 25], LeftArm=[-172, 0, -25], wing1=[0, 0, -45], wing2=[0, 0, 45], bone_p=[0, 2, 0], halo_p=[0, 8, 0]), "out"),
                                  (0.6, H(Body=[16, 0, 0], Head=[-30, 0, 0], RightArm=[-175, 0, 30], LeftArm=[-175, 0, -30], wing1=[0, 0, -48], wing2=[0, 0, 48], bone_p=[0, 2, 0], halo_p=[0, 10, 0]), "smooth"),
                                  (0.9, H(), "smooth")], halo=3), False)
    c["phantom_cast"] = (*clip(1.0, [(0, H(), "smooth"), (0.35, H(Body=[12, 0, 0], Head=[-15, 0, 0], RightArm=[-10, 0, 95], LeftArm=[-10, 0, -95], wing1=[0, 0, -50], wing2=[0, 0, 50]), "out"),
                                     (0.75, H(Body=[12, 0, 0], Head=[-15, 0, 0], RightArm=[-10, 0, 100], LeftArm=[-10, 0, -100], wing1=[0, 0, -52], wing2=[0, 0, 52]), "smooth"), (1.0, H(), "smooth")]), False)
    c["awaken"] = (*clip(1.6, [(0, H(), "smooth"), (0.8, H(Body=[-40, 0, 0], Head=[45, 0, 0], RightArm=[-10, 0, -25], LeftArm=[-10, 0, 25], wing1=[0, -60, 50], wing2=[0, 60, -50], bone_p=[0, -3, 0]), "smooth"),
                               (0.95, H(Body=[22, 0, 0], Head=[-35, 0, 0], RightArm=[-150, 0, 70], LeftArm=[-150, 0, -70], wing1=[0, 20, -70], wing2=[0, -20, 70], bone_p=[0, 3, 0]), "out"),
                               (1.6, H(), "smooth")], halo=2), False)
    # Kneel: rising up with both hands high, then the left hand driven down at the ground, the body following it, wings flung wide
    c["kneel"] = (*clip(1.2, [(0, H(), "smooth"), (0.35, H(bone_p=[0, 3, 0], Body=[12, 0, 0], Head=[-20, 0, 0], LeftArm=[-178, 0, -10], RightArm=[-60, 0, 50], wing1=[0, 0, -70], wing2=[0, 0, 70]), "out"),
                              (0.48, H(bone_p=[0, -5, -2], Body=[-50, -10, 0], Head=[35, 0, 0], LeftArm=[-55, 0, -5], RightArm=[20, 0, 60], wing1=[0, 0, -80], wing2=[0, 0, 80]), "in"),
                              (0.9, H(bone_p=[0, -5, -2], Body=[-52, -10, 0], Head=[38, 0, 0], LeftArm=[-52, 0, -5], RightArm=[20, 0, 62], wing1=[0, 0, -78], wing2=[0, 0, 78]), "smooth"),
                              (1.2, H(), "smooth")]), False)
    # struck: thrown back, then gathers himself
    c["stagger"] = (*clip(0.7, [(0, H(), "smooth"), (0.1, H(Body=[30, 0, 10], Head=[-25, 0, 0], RightArm=[20, 0, 50], LeftArm=[20, 0, -50], wing1=[0, 0, -40], wing2=[0, 0, 40], bone_p=[0, 1, 3]), "out"), (0.7, H(), "smooth")]), False)
    # the ash: he sinks, folds forward, the wings go slack and the arms hang; and stands up out of it again
    slump = P(bone_p=[0, -14, 0], Body=[-65, 0, 8], Head=[50, 0, 0], RightArm=[60, 0, 5], LeftArm=[55, 0, -5], RightLeg=[-30, 0, 0], LeftLeg=[-25, 0, 0], wing1=[0, -20, 75], wing2=[0, 20, -75], halo_p=[0, -10, 0])
    c["ash"] = (*clip(3.0, [(0, H(), "smooth"), (0.15, H(Body=[25, 0, 0], Head=[-30, 0, 0], wing1=[0, 0, -40], wing2=[0, 0, 40], bone_p=[0, 1, 2]), "out"), (1.4, slump, "in"), (3.0, slump, "lin")], halo=0.3), False)
    c["ash_rise"] = (*clip(2.0, [(0, slump, "lin"), (1.2, H(bone_p=[0, -3, 0], Body=[-20, 0, 0], Head=[30, 0, 0], wing1=[0, 0, 20], wing2=[0, 0, -20]), "smooth"),
                                 (1.45, H(bone_p=[0, 2, 0], Body=[18, 0, 0], Head=[-30, 0, 0], RightArm=[-120, 0, 70], LeftArm=[-120, 0, -70], wing1=[0, 0, -75], wing2=[0, 0, 75]), "out"),
                                 (2.0, H(), "smooth")], halo=2), False)
    return c


def to_json(frames, n, loop):
    bones = {}
    for bone, chans in frames.items():
        out = {}
        for ch, vals in chans.items():
            if all(abs(c) < 1e-3 for v in vals for c in v): continue
            out[ch] = {f"{i / FPS:.4g}": [round(c, 3) for c in vals[i]] for i in range(n)}
        if out: bones[bone] = out
    a = {"animation_length": round((n - 1) / FPS, 4), "bones": bones}
    if loop: a["loop"] = True
    return a


def glow(tex):
    """The warm and bright pixels (eyes, runes, the halo's gold, the wings' gold edge): what glows in the dark."""
    g = Image.new("RGBA", tex.size, (0, 0, 0, 0))
    px, gp = tex.load(), g.load()
    for y in range(tex.size[1]):
        for x in range(tex.size[0]):
            r, gr, b, a = px[x, y]
            if a < 10: continue
            mx, mn = max(r, gr, b), min(r, gr, b)
            sat = 0 if mx == 0 else (mx - mn) / mx
            if r > 150 and r >= gr and gr >= b and sat > 0.45 and mx > 170: gp[x, y] = (r, gr, b, 255)
    return g


# his sounds we keep (sounds/finish/<name>.ogg -> sounds/paimon/<name>.ogg, event groidcinematics:paimon.<name>), merged into our sounds.json
SOUNDS = ["affix", "beam", "beam_charge", "bind", "blade_draw", "cast", "comet", "dialogue", "edict", "fire_cast", "halo", "hit", "impact", "item_use", "mob_death",
          "mob_hurt", "mode", "phantom", "rebirth", "rush", "slam_charge", "slash", "soul", "spear", "storm", "summon", "teleport", "unsummon", "verdict"]


def sounds():
    os.makedirs(os.path.join(OUT, "sounds/paimon"), exist_ok=True)
    for s in SOUNDS:
        with open(os.path.join(OUT, f"sounds/paimon/{s}.ogg"), "wb") as f:
            f.write(jar(f"sounds/finish/{s}.ogg"))
    path = os.path.join(OUT, "sounds.json")                        # one entry a line, sorted, as the file is kept
    with open(path) as f:
        table = json.load(f)
    for s in SOUNDS:
        table[f"paimon.{s}"] = {"sounds": [{"name": f"groidcinematics:paimon/{s}", "attenuation_distance": 48}]}
    with open(path, "w") as f:
        f.write("{\n" + ",\n".join(f"  {json.dumps(k)}: {json.dumps(v)}" for k, v in sorted(table.items())) + "\n}\n")


def fx_textures():
    """The effects' textures (client/PaimonFx), white or neutral so the renderer colours them; all small, so they cost nothing:
    fx_glow (a soft round falloff, for every glow), fx_beam (a soft band with streaks along it, for beams and slash crescents), fx_sigil (an engraved ring, its cells
    taken from his flow engraving's ridges), fx_obsidian (dark glass with crimson veins, from the same ridges, for blades and shards)."""
    d = os.path.join(OUT, "textures/entity/hand/paimon_fx")
    os.makedirs(d, exist_ok=True)
    flow = Image.open(io.BytesIO(jar("textures/paimon_vfx/flow_engraving.png"))).convert("RGBA").resize((128, 128))
    fp = flow.load()

    def ridge(x, y):                                                   # his engraving's ridges are the bright green lines between cells
        r, g, b, a = fp[x % 128, y % 128]
        return max(0.0, (g - r * 0.5) / 255.0)

    g = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32):
            r = math.hypot(x - 15.5, y - 15.5) / 15.5
            a = max(0.0, 1 - r) ** 2.2
            g.putpixel((x, y), (int(255 * a), int(255 * a), int(255 * a), int(255 * a)))     # premultiplied: drawn additively, alpha is ignored
    g.save(os.path.join(d, "fx_glow.png"))

    b = Image.new("RGBA", (16, 64))
    for y in range(64):
        for x in range(16):
            across = abs(x - 7.5) / 7.5
            core = max(0.0, 1 - across) ** 1.6
            streak = 0.75 + 0.25 * math.sin(y / 64 * math.pi * 6 + x * 0.9)
            v = int(255 * min(1, core * streak))
            b.putpixel((x, y), (v, v, v, v))
    b.save(os.path.join(d, "fx_beam.png"))

    sg = Image.new("RGBA", (128, 128))
    for y in range(128):
        for x in range(128):
            r = math.hypot(x - 63.5, y - 63.5) / 63.5
            band = max(0.0, 1 - abs(r - 0.9) / 0.06) + max(0.0, 1 - abs(r - 0.62) / 0.03) * 0.8
            cells = ridge(x, y) * (1 if 0.62 < r < 0.9 else 0) * 0.9
            spokes = max(0.0, 1 - abs(math.sin(math.atan2(y - 63.5, x - 63.5) * 6)) / 0.06) * (1 if 0.3 < r < 0.62 else 0) * 0.6
            a = min(1.0, band + cells + spokes) * (1 if r <= 1 else 0)
            sg.putpixel((x, y), (int(255 * a), int(255 * a), int(255 * a), int(255 * a)))     # premultiplied: drawn additively, alpha is ignored
    sg.save(os.path.join(d, "fx_sigil.png"))

    ob = Image.new("RGBA", (64, 64))
    for y in range(64):
        for x in range(64):
            v = ridge(x * 2, y * 2)
            base = 14 + int(18 * ((x * 7 + y * 13) % 17) / 17)
            ob.putpixel((x, y), (min(255, base + int(220 * v)), base // 3 + int(20 * v), base // 2 + int(30 * v), 255))
    ob.save(os.path.join(d, "fx_obsidian.png"))


# his assets as his own code (openhand/paimon/wop) reads them, under our namespace at the same paths; json that names his namespace is rewritten
PORTED = ["geo/paimon.geo.json", "animations/paimon.animation.json", "textures/entity/paimon.png", "textures/paimon_vfx/flow_engraving.png",
          "textures/paimon_vfx/basalt_surface.png"]
PORTED_DIRS = ["shaders/entropy/", "shaders/post/", "shaders/program/"]
HALVED = {"textures/paimon_vfx/basalt_surface.png"}


def ported():
    with zipfile.ZipFile(JAR) as z:
        names = [n[len(SRC):] for n in z.namelist() if n.startswith(SRC) and not n.endswith("/")]
    for rel in PORTED + [n for n in names for d in PORTED_DIRS if n.startswith(d)]:
        data = jar(rel)
        if rel.endswith(".json"): data = data.replace(b"wrathofpaimon:", b"groidcinematics:")
        if rel in HALVED:     # a noisy 1024 RGB texture (1.5 MB of the jar) that reads the same at 512
            im = Image.open(io.BytesIO(data))
            b = io.BytesIO()
            im.resize((im.width // 2, im.height // 2), Image.LANCZOS).save(b, "PNG", optimize=True)
            data = b.getvalue()
        out = os.path.join(OUT, rel)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        with open(out, "wb") as f:
            f.write(data)
        print("  " + rel)


# ------------------------------------------------------------------ our clips on his own rig (the ported one: Head, arms and legs hang from the root, the torso
# turns about the neck at y 24, so a lean of the torso carries the hips with it and the legs are moved to follow). Axes, checked in Blockbench (tools/bb_hand.py):
# Body +x leans forward; Head +x looks down; legs +x swing forward; wing1 +y swings it forward and out (past ~90 it wraps), -y folds it back; wing2 the mirror.

def lerp3(a, b, k):
    return [a[j] + (b[j] - a[j]) * k for j in range(3)]


def pose_at(keys, t):
    """keys: [(t, pose, ease)]; a pose is {bone: {channel: [x,y,z]}}; the channel's value at t."""
    out = {}
    for bone in set(b for _, p, _ in keys for b in p):
        for ch in set(c for _, p, _ in keys for c in p.get(bone, {})):
            rest = [1.0, 1.0, 1.0] if ch == "scale" else [0.0, 0.0, 0.0]
            pts = [(k, p.get(bone, {}).get(ch, rest), e) for k, p, e in keys]
            if t <= pts[0][0]: v = pts[0][1]
            elif t >= pts[-1][0]: v = pts[-1][1]
            else:
                for (t0, a, _), (t1, b, e) in zip(pts, pts[1:]):
                    if t0 <= t <= t1:
                        v = lerp3(a, b, ease(e, (t - t0) / max(1e-6, t1 - t0)))
                        break
            out.setdefault(bone, {})[ch] = list(v)
    return out


def Q(**kw):
    """A pose on his rig: Body=[x,y,z] rotations, Body_p positions, halo_s scale."""
    out = {}
    for k, v in kw.items():
        bone, ch = (k[:-2], {"_p": "position", "_s": "scale"}[k[-2:]]) if k[-2:] in ("_p", "_s") else (k, "rotation")
        out.setdefault(bone, {})[ch] = [float(c) for c in v]
    return out


def attach(f):
    """The legs follow the hips when the torso leans (it turns about the neck, 12 above the hips); the halo and cape ride with it."""
    lean = math.radians(f.get("Body", {}).get("rotation", [0, 0, 0])[0])
    dy, dz = 12 * (1 - math.cos(lean)), 12 * math.sin(lean)
    body = f.get("Body", {}).get("position", [0, 0, 0])
    for leg in ("RightLeg", "LeftLeg"):
        p = f.setdefault(leg, {}).setdefault("position", [0.0, 0.0, 0.0])
        f[leg]["position"] = [p[0] + body[0], p[1] + body[1] + dy, p[2] + body[2] + dz]
        f[leg].setdefault("rotation", [0.0, 0.0, 0.0])
    for b in ("Head", "RightArm", "LeftArm"):
        p = f.setdefault(b, {}).setdefault("position", [0.0, 0.0, 0.0])
        f[b]["position"] = [p[0] + body[0], p[1] + body[1], p[2] + body[2]]
    return f


def sampled(length, at, loop=False):
    """A clip from a function of time: at(t) -> {bone: {channel: [x,y,z]}}, sampled at FPS."""
    n = int(round(length * FPS)) + 1
    bones = {}
    for i in range(n):
        t = i / FPS
        for bone, chans in attach(at(t)).items():
            for ch, v in chans.items():
                bones.setdefault(bone, {}).setdefault(ch, {})[f"{t:.4g}"] = [round(c, 3) for c in v]
    a = {"animation_length": round((n - 1) / FPS, 4), "bones": bones}
    if loop: a["loop"] = True
    return a


# hovering on his wings: the pose the forming ends in and the hover loops about
HOV = dict(Body=[10, 0, 0], Head=[-6, 0, 0], RightArm=[-14, 0, 20], LeftArm=[-14, 0, -20], RightLeg=[-12, 0, 4], LeftLeg=[-6, 0, -4],
           wing1=[0, 20, 12], wing2=[0, -20, -12], CAPE=[-14, 0, 0])


def hover_at(t, period=2.0):
    ph = 2 * math.pi * t / period
    down = math.sin(ph)
    stroke = down if down > 0 else down * 0.6                                  # a hard downstroke, a softer recovery
    p = Q(**HOV)
    p["wing1"]["rotation"] = [-6 * stroke, 20 + 34 * stroke, 12 + 16 * stroke]
    p["wing2"]["rotation"] = [-6 * stroke, -20 - 34 * stroke, -12 - 16 * stroke]
    p["CAPE"]["rotation"] = [-14 - 9 * math.sin(ph - 1.2), 0, 2 * math.sin(ph * 0.5)]
    p["Body"]["rotation"] = [10 + 2.5 * math.sin(ph - 0.6), 0, 0]
    p["Head"]["rotation"] = [-6 - 2.5 * math.sin(ph - 0.6), 3 * math.sin(ph * 0.5), 0]
    p["RightLeg"]["rotation"] = [-12 + 6 * math.sin(ph - 1.6), 0, 4]
    p["LeftLeg"]["rotation"] = [-6 + 6 * math.sin(ph - 1.9), 0, -4]
    p["RightArm"]["rotation"] = [-14 + 4 * math.sin(ph - 1.0), 0, 20 + 5 * stroke]
    p["LeftArm"]["rotation"] = [-14 + 4 * math.sin(ph - 1.0), 0, -20 - 5 * stroke]
    p["bone"] = {"position": [0, 1.4 * math.sin(ph - 1.4), 0]}                 # each downstroke lifts him
    p["halo"] = {"rotation": [0, 0, 360 * t / period / 2], "position": [0, 0.5 * math.sin(ph * 0.5), 0]}
    return p


# curled in the ash, wrapped in his wings, head down, the halo not yet lit
CURL = Q(Body=[34, 0, 0], Head=[48, 0, 0], RightArm=[-72, -34, 0], LeftArm=[-72, 34, 0], RightLeg=[58, 0, 6], LeftLeg=[50, 0, -6],
         wing1=[10, 128, -6], wing2=[10, -128, 6], CAPE=[24, 0, 0], halo_s=[0.15, 0.15, 0.15])
# halfway: the head lifts first, the wings loosen, the arms part
WAKE = Q(Body=[22, 0, 0], Head=[8, 0, 0], RightArm=[-55, -10, 18], LeftArm=[-55, 10, -18], RightLeg=[34, 0, 6], LeftLeg=[26, 0, -6],
         wing1=[6, 95, 0], wing2=[6, -95, 0], CAPE=[10, 0, 0], halo_s=[0.5, 0.5, 0.5])
# the bloom: arched back, arms and wings flung wide, roaring up
OPEN = Q(Body=[-22, 0, 0], Head=[-36, 0, 0], RightArm=[-28, 0, 78], LeftArm=[-28, 0, -78], RightLeg=[-14, 0, 9], LeftLeg=[-8, 0, -9],
         wing1=[-12, 34, -30], wing2=[-12, -34, 30], CAPE=[-55, 0, 0], halo_s=[1.3, 1.3, 1.3])


def ash_form_at(t):
    """5 s: curled in the ash and trembling (0-2.2), the head lifts and he loosens (2.2-3.4), the bloom (3.4-3.75), settling into the hover (to 5)."""
    keys = [(0, CURL, "smooth"), (2.2, CURL, "smooth"), (3.4, WAKE, "in"), (3.75, OPEN, "out"), (4.35, OPEN, "smooth"), (5.0, Q(**HOV), "smooth")]
    p = pose_at(keys, t)
    shiver = max(0.0, 1 - abs(t - 2.6) / 1.4) * 3.2                             # the shape shudders as it holds together
    for b, w in (("Body", 1.0), ("Head", 1.4), ("RightArm", 1.8), ("LeftArm", 1.8), ("wing1", 2.2), ("wing2", 2.2)):
        r = p[b]["rotation"]
        p[b]["rotation"] = [r[0] + shiver * w * math.sin(t * 71 + w * 3), r[1] + shiver * w * 0.6 * math.sin(t * 53 + w), r[2]]
    if t > 4.35:                                                                # the wings take up their beat as he settles
        k = ease("smooth", (t - 4.35) / 0.65)
        hv = hover_at(t - 4.35)
        for b in ("wing1", "wing2", "CAPE"):
            p[b]["rotation"] = lerp3(p[b]["rotation"], hv[b]["rotation"], k)
    p["bone"] = {"position": [0, 1.2 * math.sin(t * 1.3) if t < 3.4 else 0, 0]}
    p.setdefault("halo", {})["rotation"] = [0, 0, 200 * t / 5]
    return p


# ---- his Apotheosis and his second shape (the owner, 2026-10-25: "he isn't very animated"), each pose checked in Blockbench (tools/bb_hand.py)

def wob(t, f, ph=0.0):
    return math.sin(2 * math.pi * f * t + ph)


# on his knees where he fell: slumped, head down, arms hanging, wings fallen open on the floor, the halo tipped and dim
KNEEL = Q(bone_p=[0, -10, 0], Body=[26, 0, 0], Head=[34, 0, 0], RightArm=[-8, 0, 10], LeftArm=[-14, 0, -8], RightLeg=[-84, 0, 6], LeftLeg=[-84, 0, -6],
          wing1=[12, -14, 84], wing2=[12, 14, -84], CAPE=[30, 0, 0], halo_p=[0, -2, 2], halo=[22, 0, 14], halo_s=[0.85, 0.85, 0.85])


def kneel_broken_at(t):
    """3 s loop: on his knees, breathing hard and ragged, a shudder through him now and then, the head jerking up and sinking back."""
    p = Q(**{k + ("" if ch == "rotation" else "_p" if ch == "position" else "_s"): v for k, chans in KNEEL.items() for ch, v in chans.items()})
    breath = wob(t, 2 / 3)
    shudder = max(0.0, wob(t, 1 / 3, 0.4)) ** 6                                # one hard shudder each loop
    tr = shudder * wob(t, 9)
    p["Body"]["rotation"] = [26 + 4 * breath + 4 * tr, 2 * tr, 1.5 * tr]
    p["Head"]["rotation"] = [34 - 6 * breath - 16 * shudder, 5 * tr, 0]
    p["RightArm"]["rotation"] = [-8 - 3 * breath + 6 * tr, 0, 10 + 2 * breath]
    p["LeftArm"]["rotation"] = [-14 - 3 * breath - 5 * tr, 0, -8 - 2 * breath]
    p["wing1"]["rotation"] = [12 + 3 * tr, -14 + 4 * breath, 84 - 8 * tr]    # fallen: wing1 +z ~100 hangs it straight down (checked in Blockbench)
    p["wing2"]["rotation"] = [12 + 3 * tr, 14 - 4 * breath, -84 + 8 * tr]
    p["bone"]["position"] = [0, -10 + 0.4 * breath, 0]
    p["halo"]["rotation"] = [22 + 3 * tr, 0, 14 + 20 * t / 3]
    return p


# gathering the dust: risen off his knees, back arched, head thrown back, arms out and palms up, wings opening as it comes in
RISE = Q(Body=[-14, 0, 0], Head=[-40, 0, 0], RightArm=[-30, 0, 64], LeftArm=[-30, 0, -64], RightLeg=[8, 0, 6], LeftLeg=[2, 0, -6],
         wing1=[-6, 40, -10], wing2=[-6, -40, 10], CAPE=[-26, 0, 0], halo_s=[1.1, 1.1, 1.1])


def dust_rise_at(t):
    """3 s loop: hanging in the dust with his arms out, jolted as it enters him (two hard jolts a loop), the wings drawing open and shut, the halo turning faster."""
    p = Q(**{k + ("" if ch == "rotation" else "_p" if ch == "position" else "_s"): v for k, chans in RISE.items() for ch, v in chans.items()})
    jolt = max(0.0, wob(t, 2 / 3, 1.0)) ** 8
    sway = wob(t, 1 / 3)
    p["Body"]["rotation"] = [-14 - 8 * jolt + 2 * sway, 4 * sway, 3 * wob(t, 1 / 3, 1)]
    p["Head"]["rotation"] = [-40 - 10 * jolt, 6 * sway, 0]
    p["RightArm"]["rotation"] = [-30 - 14 * jolt + 4 * sway, 6 * wob(t, 2 / 3), 64 + 10 * jolt]
    p["LeftArm"]["rotation"] = [-30 - 14 * jolt + 4 * sway, -6 * wob(t, 2 / 3), -64 - 10 * jolt]
    p["RightLeg"]["rotation"] = [8 + 5 * wob(t, 1 / 3, 2), 0, 6]
    p["LeftLeg"]["rotation"] = [2 + 5 * wob(t, 1 / 3, 2.6), 0, -6]
    open_ = 0.5 + 0.5 * wob(t, 1 / 3, -1.5)
    p["wing1"]["rotation"] = [-6, 40 - 24 * open_, -10 - 22 * open_ - 8 * jolt]
    p["wing2"]["rotation"] = [-6, -40 + 24 * open_, 10 + 22 * open_ + 8 * jolt]
    p["CAPE"]["rotation"] = [-26 - 10 * open_, 0, 4 * sway]
    p["bone"] = {"position": [0, 0.8 * sway, 0]}
    p["halo"] = {"rotation": [0, 0, 360 * t / 3 * 2], "scale": [1.1 + 0.08 * jolt] * 3}
    return p


# the reveal: upright and still, arms spread low and wide, wings thrown fully open, chin level, looking at you
REVEAL = Q(Body=[-4, 0, 0], Head=[2, 0, 0], RightArm=[-12, 0, 52], LeftArm=[-12, 0, -52], RightLeg=[-6, 0, 5], LeftLeg=[0, 0, -5],
           wing1=[-14, 30, -34], wing2=[-14, -30, 34], CAPE=[-16, 0, 0], halo_s=[1.35, 1.35, 1.35])


def apo_reveal_at(t):
    """4 s loop: his second shape, held in the air: slow, heavy wingbeats (one each 2 s), the arms opening a little on each, the head still, the halo
    turning slowly behind it."""
    p = Q(**{k + ("" if ch == "rotation" else "_p" if ch == "position" else "_s"): v for k, chans in REVEAL.items() for ch, v in chans.items()})
    beat = wob(t, 0.5)
    stroke = beat if beat > 0 else beat * 0.5
    p["wing1"]["rotation"] = [-14 - 6 * stroke, 30 + 22 * stroke, -34 + 18 * stroke]
    p["wing2"]["rotation"] = [-14 - 6 * stroke, -30 - 22 * stroke, 34 - 18 * stroke]
    p["RightArm"]["rotation"] = [-12 + 3 * stroke, 0, 52 + 6 * stroke]
    p["LeftArm"]["rotation"] = [-12 + 3 * stroke, 0, -52 - 6 * stroke]
    p["Body"]["rotation"] = [-4 + 2 * wob(t, 0.5, -0.8), 0, 0]
    p["Head"]["rotation"] = [2 - 2 * wob(t, 0.5, -0.8), 0, 0]
    p["CAPE"]["rotation"] = [-16 - 8 * wob(t, 0.5, -1.4), 0, 2 * wob(t, 0.25)]
    p["bone"] = {"position": [0, 1.6 * wob(t, 0.5, -1.2), 0]}
    p["halo"] = {"rotation": [0, 0, 90 * t], "scale": [1.35] * 3}
    return p


def gem_idle_at(t):
    """1.2 s loop: his second shape at rest in the fight is never at rest: quick hard wingbeats, coiled forward, arms ready, the halo spinning."""
    ph = 2 * math.pi * t / 1.2
    down = math.sin(ph)
    stroke = down if down > 0 else down * 0.55
    p = Q(Body=[16, 0, 0], Head=[-12, 0, 0], RightArm=[-30, 0, 26], LeftArm=[-30, 0, -26], RightLeg=[-18, 0, 5], LeftLeg=[-8, 0, -5],
          wing1=[0, 24, 6], wing2=[0, -24, -6], CAPE=[-20, 0, 0])
    p["wing1"]["rotation"] = [-8 * stroke, 24 + 40 * stroke, 6 + 22 * stroke]
    p["wing2"]["rotation"] = [-8 * stroke, -24 - 40 * stroke, -6 - 22 * stroke]
    p["Body"]["rotation"] = [16 + 3 * math.sin(ph - 0.6), 4 * math.sin(ph / 2), 0]
    p["Head"]["rotation"] = [-12 - 3 * math.sin(ph - 0.6), -4 * math.sin(ph / 2), 0]
    p["RightArm"]["rotation"] = [-30 + 6 * math.sin(ph - 1.0), 0, 26 + 6 * stroke]
    p["LeftArm"]["rotation"] = [-30 + 6 * math.sin(ph - 1.0), 0, -26 - 6 * stroke]
    p["RightLeg"]["rotation"] = [-18 + 8 * math.sin(ph - 1.6), 0, 5]
    p["LeftLeg"]["rotation"] = [-8 + 8 * math.sin(ph - 1.9), 0, -5]
    p["CAPE"]["rotation"] = [-20 - 12 * math.sin(ph - 1.2), 0, 3 * math.sin(ph / 2)]
    p["bone"] = {"position": [0, 1.8 * math.sin(ph - 1.4), 0]}
    p["halo"] = {"rotation": [0, 0, 300 * t / 1.2], "scale": [1.2] * 3}
    return p


def gem_fly_at(t):
    """0.8 s loop: driving after you, low and leaning hard, wings beating fast and swept back, arms trailing, the cape streaming."""
    ph = 2 * math.pi * t / 0.8
    down = math.sin(ph)
    stroke = down if down > 0 else down * 0.6
    p = Q(Body=[42, 0, 0], Head=[-34, 0, 0], RightArm=[30, 0, 18], LeftArm=[30, 0, -18], RightLeg=[-40, 0, 4], LeftLeg=[-32, 0, -4],
          wing1=[0, -6, 10], wing2=[0, 6, -10], CAPE=[-48, 0, 0])
    p["wing1"]["rotation"] = [-10 * stroke, -6 + 34 * stroke, 10 + 18 * stroke]
    p["wing2"]["rotation"] = [-10 * stroke, 6 - 34 * stroke, -10 - 18 * stroke]
    p["Body"]["rotation"] = [42 + 3 * math.sin(ph - 0.6), 0, 5 * math.sin(ph / 2)]
    p["RightArm"]["rotation"] = [30 + 6 * math.sin(ph - 1.0), 0, 18]
    p["LeftArm"]["rotation"] = [30 + 6 * math.sin(ph - 1.0), 0, -18]
    p["RightLeg"]["rotation"] = [-40 + 6 * math.sin(ph - 1.6), 0, 4]
    p["LeftLeg"]["rotation"] = [-32 + 6 * math.sin(ph - 1.9), 0, -4]
    p["CAPE"]["rotation"] = [-48 - 10 * math.sin(ph * 2), 0, 4 * math.sin(ph)]
    p["bone"] = {"position": [0, 1.0 * math.sin(ph - 1.4), 0]}
    p["halo"] = {"rotation": [0, 0, 360 * t / 0.8], "scale": [1.2] * 3}
    return p


def ours():
    """Our clips added to his: ash_form (his summoning, played and held), hover (looped); his Apotheosis's kneel_broken, dust_rise, apo_reveal; his
    second shape's gem_idle and gem_fly (all looped)."""
    path = os.path.join(OUT, "animations/paimon.animation.json")
    d = json.load(open(path))
    d["animations"]["ash_form"] = sampled(5.0, ash_form_at)
    d["animations"]["hover"] = sampled(2.0, hover_at, loop=True)
    d["animations"]["kneel_broken"] = sampled(3.0, kneel_broken_at, loop=True)
    d["animations"]["dust_rise"] = sampled(3.0, dust_rise_at, loop=True)
    d["animations"]["apo_reveal"] = sampled(4.0, apo_reveal_at, loop=True)
    d["animations"]["gem_idle"] = sampled(1.2, gem_idle_at, loop=True)
    d["animations"]["gem_fly"] = sampled(0.8, gem_fly_at, loop=True)
    with open(path, "w") as f:
        json.dump(d, f, indent=2)
    print("  ash_form, hover, kneel_broken, dust_rise, apo_reveal, gem_idle, gem_fly")


# gem dust as Apotheosis draws it (its items/gem_dust.png, the owner's reference, 2026-10-25): deep indigo in the shade, periwinkle, then blush pink in the light
GEM = [(18, 16, 90), (27, 25, 120), (36, 41, 163), (88, 86, 175), (137, 130, 194), (186, 162, 193), (212, 166, 164), (231, 198, 197), (255, 228, 236)]


def gem_at(k):
    """The dust's colour at lightness k (0 shade .. 1 light), along Apotheosis's ramp."""
    k = max(0.0, min(1.0, k)) * (len(GEM) - 1)
    i = min(len(GEM) - 2, int(k))
    return lerp3(GEM[i], GEM[i + 1], k - i)


def gem():
    """His second shape from his own texture, in the colours of gem dust: each pixel's lightness kept and laid on the dust's ramp (indigo, periwinkle,
    blush), shifted a little per 8-pixel facet so neighbouring faces differ; the pixels brighter than their neighbours (his texture's edges and
    highlights) and his warm ones (eyes, runes, halo, the wings' gold) become the dust's pale pink sparkle, and only those glow."""
    tex = Image.open(os.path.join(OUT, "textures/entity/paimon.png")).convert("RGBA")
    w, h = tex.size
    px = tex.load()
    warm = glow(tex).load()
    out, gm = Image.new("RGBA", tex.size, (0, 0, 0, 0)), Image.new("RGBA", tex.size, (0, 0, 0, 0))
    op, gp = out.load(), gm.load()
    lum = [[0.0] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            lum[y][x] = (0.3 * r + 0.59 * g + 0.11 * b) / 255 if a >= 10 else -1
    body = sorted(v for row in lum for v in row if v >= 0)
    lo, hi = body[len(body) // 20], body[len(body) * 19 // 20]          # his own range, stretched over the dust's (his stone is dark)
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 10: continue
            L = lum[y][x]
            S = max(0.0, min(1.0, (L - lo) / max(1e-3, hi - lo))) ** 0.8
            near = [lum[yy][xx] for xx, yy in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)) if 0 <= xx < w and 0 <= yy < h and lum[yy][xx] >= 0]
            edge = bool(near) and L - sum(near) / len(near) > 0.06
            facet = math.sin((x // 8) * 1.7 + (y // 8) * 0.9) * 0.07
            if warm[x, y][3] or edge or L > 0.62:                          # a sparkle: the dust's light end
                c = gem_at(0.86 + 0.14 * (1 if warm[x, y][3] else L))
                op[x, y] = tuple(int(v) for v in c) + (a,)
                gp[x, y] = tuple(int(v) for v in c) + (255,)
            else:                                                       # the dust's body: his lightness on its ramp, mostly indigo and periwinkle
                op[x, y] = tuple(int(v) for v in gem_at(0.08 + 0.8 * S + facet)) + (a,)
    d = os.path.join(OUT, "textures/entity")
    out.save(os.path.join(d, "paimon_gem.png"))
    gm.save(os.path.join(d, "paimon_gem_glowmask.png"))
    print("  paimon_gem.png, paimon_gem_glowmask.png")


def main():
    if "gem" in os.sys.argv:
        gem()
        return
    if "ours" not in os.sys.argv:
        sounds()
        ported()
    ours()


if __name__ == "__main__":
    main()
