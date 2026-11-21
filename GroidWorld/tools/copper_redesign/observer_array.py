"""Observer Array: three galena observer heads on a polarity ring. Sixteen ring blocks round a hub (scarlet half on the right, azure on the
left, a lit inner rim), three iron spokes from the hub to each eye's mount, each eye a hooded galena head with a big lens (the top one scarlet,
the side two azure) and a clamp onto the ring. Rig kept: eye_top, eye_l, eye_r, ring, hub (the eyes hide as they are blown out)."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"eye_top": (None, (0, 22, 0)), "eye_l": (None, (8.66, 7, 0)), "eye_r": (None, (-8.66, 7, 0)), "ring": (None, (0, 12, 0)),
         "hub": ("ring", (0, 12, 0))}


def eye(cx, cy, ramp, seed):
    P = []
    t = make((cx - 3, cy - 3, -3), (cx + 3, cy + 3, 3), "galena", seed, pitch=(6, 3))
    f = t["front"]; f[1:5, 1:5] = lensimg(4, 4, ramp); t["front"] = f
    P.append(dw._tag(part((cx - 3, cy - 3, -3), (cx + 3, cy + 3, 3), t)))
    P.append(B((cx - 3.5, cy + 2, -1), (cx + 3.5, cy + 4, 5), "galena", seed + 1, d=1, pitch=(7, 9)))   # the hood
    P.append(B((cx - 2, cy - 2, -4), (cx + 2, cy + 2, -3), "iron", seed + 2))                         # the clamp behind
    return P


def build_parts():
    P = []
    group("ring")
    for i in range(16):
        a = i * 22.5; s = math.sin(math.radians(a)); c = math.cos(math.radians(a))
        cx, cy = 10 * s, 12 + 10 * c
        dz = 1.5 if i % 2 == 0 else 2
        m = "galena" if i in (0, 8) else ("scarlet" if 0 < i < 8 else "azure")
        P.append(B((cx - 2, cy - 1, -dz), (cx + 2, cy + 1, dz), "galena", 30 + i, d=-1 if i % 2 else 0, pitch=(9, 9),
                   faces={"bottom": m} if m != "galena" else None, tr=[((cx, cy, 0), (0, 0, -a))]))
    group("hub")
    t = make((-2, 10, -2), (2, 14, 2), "iron", 50); t["front"] = lensimg(4, 4, AZURE)
    P.append(dw._tag(part((-2, 10, -2), (2, 14, 2), t)))
    P.append(B((-3, 11, -1), (3, 13, 1), "galena", 51, d=1))
    for a in (0, 120, 240):
        P.append(B((-0.5, 14, -0.5), (0.5, 21, 0.5), "iron", 52 + a, tr=[((0, 12, 0), (0, 0, -a))]))
    group("eye_top"); P += eye(0, 22, SCARLET, 60)
    group("eye_l"); P += eye(8.66, 7, AZURE, 70)
    group("eye_r"); P += eye(-8.66, 7, AZURE, 80)
    return P
