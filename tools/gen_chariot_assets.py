#!/usr/bin/env python3
"""The caravan's wagon (the cult's procession cart): our own model, built from boxes.

  python tools/gen_chariot_assets.py    # writes assets/groidcinematics/{geo,animations,textures}/entity/hand/chariot*

Front is -z (the yoke), as in every geo here. Texture: an 8x8 grid of 8px swatches (MAT), every face of a box points at one swatch.
Never hand-edit the outputs.
"""
import json
import math
import os
import random

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "GroidWorld/src/main/resources/assets/groidcinematics")

# swatch (col,row) and base colour
MAT = {
    "stone": ((0, 0), (34, 31, 38)),
    "polish": ((1, 0), (52, 48, 58)),
    "gold": ((2, 0), (214, 168, 58)),
    "crimson": ((3, 0), (132, 20, 28)),
    "iron": ((4, 0), (28, 28, 32)),
    "wood": ((5, 0), (58, 36, 30)),
    "blood": ((6, 0), (84, 10, 18)),
    "bright": ((7, 0), (246, 214, 112)),
    "bone": ((0, 1), (196, 182, 160)),
}


def swatch_png(path):
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    rnd = random.Random(7)
    for name, ((cx, cy), (r, g, b)) in MAT.items():
        for x in range(8):
            for y in range(8):
                n = rnd.randint(-9, 9) if name not in ("bright",) else rnd.randint(-5, 5)
                edge = -14 if x in (0, 7) or y in (0, 7) else 0
                img.putpixel((cx * 8 + x, cy * 8 + y), (max(0, min(255, r + n + edge)), max(0, min(255, g + n + edge)), max(0, min(255, b + n + edge)), 255))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def box(mat, origin, size, pivot=None, rot=None):
    (cx, cy), _ = MAT[mat]
    face = {"uv": [cx * 8 + 1, cy * 8 + 1], "uv_size": [6, 6]}
    c = {"origin": origin, "size": size, "uv": {k: dict(face) for k in ("north", "east", "south", "west", "up", "down")}}
    if rot:
        c["pivot"] = pivot
        c["rotation"] = rot
    return c


def bone(name, parent, pivot, cubes):
    b = {"name": name, "pivot": pivot, "cubes": cubes}
    if parent:
        b["parent"] = parent
    return b


def wheel(side):
    x = -19 if side == "l" else 19
    cy, cz, R = 12, 8, 12
    cubes = [box("iron", [x - 2.5, cy - 2.5, cz - 2.5], [5, 5, 5])]                      # the hub
    for k in range(4):                                                                  # eight spokes: four bars through the hub
        cubes.append(box("wood", [x - 1.5, cy - 1, cz - R + 1], [3, 2, 2 * R - 2], [x, cy, cz], [k * 45, 0, 0]))
    for k in range(8):                                                                  # the rim: eight blocks about it
        cubes.append(box("gold" if k % 2 == 0 else "polish", [x - 2, cy + R - 3, cz - 3.2], [4, 4, 6.4], [x, cy, cz], [k * 45, 0, 0]))
    return bone("wheel_" + side, "cart", [x, cy, cz], cubes)


def geo():
    bones = [bone("cart", None, [0, 0, 0], [
        # the deck and its undercarriage
        box("polish", [-16, 6, -22], [32, 4, 54]),
        box("stone", [-14, 3, -16], [28, 3, 40]),
        box("gold", [-17, 9, -23], [34, 2, 2]), box("gold", [-17, 9, 31], [34, 2, 2]),
        box("gold", [-17, 9, -23], [2, 2, 56]), box("gold", [15, 9, -23], [2, 2, 56]),
        # the axle
        box("iron", [-20, 10.5, 6.5], [40, 3, 3]),
        # a low rail along both sides and the back
        box("stone", [-16, 10, -4], [2, 6, 36]), box("stone", [14, 10, -4], [2, 6, 36]),
        box("stone", [-16, 10, 30], [32, 6, 2]),
        # the pole and the yoke the golems pull by
        box("wood", [-1.5, 7, -60], [3, 3, 38]),
        box("iron", [-16, 8, -62], [32, 3, 3]),
        box("gold", [-17, 7, -63], [3, 5, 5]), box("gold", [14, 7, -63], [3, 5, 5]),
        # the throne the Preacher stands before, and cargo behind
        box("stone", [-7, 10, 4], [14, 3, 12]), box("polish", [-7, 13, 13], [14, 14, 3]), box("gold", [-8, 26, 12], [16, 2, 5]),
        box("bone", [-12, 10, 18], [11, 9, 9]), box("gold", [-12, 18, 17], [11, 2, 11]),
        box("wood", [2, 10, 18], [10, 7, 9]), box("gold", [2, 17, 17], [10, 2, 11]),
        box("bright", [-5, 19, 20], [6, 4, 6]),
        # four posts and the roof of the canopy
        box("iron", [-15, 10, -21], [3, 34, 3]), box("iron", [12, 10, -21], [3, 34, 3]),
        box("iron", [-15, 10, 28], [3, 34, 3]), box("iron", [12, 10, 28], [3, 34, 3]),
        box("gold", [-16, 40, -22], [5, 4, 5]), box("gold", [11, 40, -22], [5, 4, 5]),
        box("gold", [-16, 40, 27], [5, 4, 5]), box("gold", [11, 40, 27], [5, 4, 5]),
        box("blood", [-20, 44, -26], [40, 3, 62]),
        box("crimson", [-16, 47, -22], [32, 3, 54]),
        box("blood", [-11, 50, -17], [22, 3, 44]),
        box("gold", [-3, 53, -12], [6, 3, 34]),
        box("bright", [-2, 56, -2], [4, 6, 4]),
        # the cult's sun-disc on the back of the canopy
        box("gold", [-9, 30, 33], [18, 18, 2], [0, 39, 34], [0, 0, 0]),
        box("bright", [-5, 34, 34.5], [10, 10, 2]),
        box("gold", [-12, 37, 33], [24, 4, 2], [0, 39, 34], [0, 0, 45]),
        box("gold", [-12, 37, 33], [24, 4, 2], [0, 39, 34], [0, 0, -45]),
    ]),
        wheel("l"), wheel("r"),
        bone("bell", "cart", [0, 43, -18], [
            box("iron", [-1, 40, -19], [2, 3, 2]),
            box("bright", [-4, 31, -22], [8, 9, 8]), box("gold", [-5, 29, -23], [10, 3, 10]), box("iron", [-1, 27, -19], [2, 3, 2]),
        ]),
    ]
    for i, (sx, sz) in enumerate([(-1, -1), (1, -1), (-1, 1), (1, 1)]):                  # a banner hung from each corner of the roof
        x, z = sx * 19, sz * 25
        bones.append(bone("banner_%d" % i, "cart", [x, 44, z], [
            box("crimson", [x - 2, 22, z - 0.5], [4, 22, 1]), box("gold", [x - 2, 20, z - 0.5], [4, 2, 1]), box("gold", [x - 2.5, 43, z - 1], [5, 2, 2]),
        ]))
    return {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.unknown", "texture_width": 64, "texture_height": 64, "visible_bounds_width": 6, "visible_bounds_height": 5, "visible_bounds_offset": [0, 1.5, 0]},
        "bones": bones}]}


def vec(*v):
    return {"vector": list(v)}


def anims():
    def sway(amp, length, off=0.0):
        t = [round(length * i / 4, 3) for i in range(5)]
        a = [0, amp, 0, -amp, 0]
        return {"rotation": {str(tt): vec(0, 0, aa) for tt, aa in zip(t, a)}}

    idle = {"loop": True, "animation_length": 4.0, "bones": {"bell": sway(2.5, 4.0)}}
    idle["bones"].update({"banner_%d" % i: {"rotation": {"0.0": vec(1.5, 0, 0), "2.0": vec(-1.5, 0, 0), "4.0": vec(1.5, 0, 0)}} for i in range(4)})
    roll = {"loop": True, "animation_length": 2.14, "bones": {
        "wheel_l": {"rotation": {"0.0": vec(0, 0, 0), "2.14": vec(360, 0, 0)}},   # forward roll: the cart travels toward the model's front
        "wheel_r": {"rotation": {"0.0": vec(0, 0, 0), "2.14": vec(360, 0, 0)}},   # forward roll: the cart travels toward the model's front
        "bell": sway(9, 1.07),
        "cart": {"rotation": {"0.0": vec(0, 0, 0), "0.535": vec(0.6, 0, 0.5), "1.07": vec(0, 0, 0), "1.605": vec(0.6, 0, -0.5), "2.14": vec(0, 0, 0)}},
    }}
    roll["bones"].update({"banner_%d" % i: {"rotation": {"0.0": vec(-7, 0, 0), "0.5": vec(-11, 0, 0), "1.0": vec(-7, 0, 0)}} for i in range(4)})
    return {"format_version": "1.8.0", "animations": {"idle": idle, "roll": roll}}


def main():
    swatch_png(os.path.join(OUT, "textures/entity/hand/chariot.png"))
    for rel, data in (("geo/entity/hand/chariot.geo.json", geo()), ("animations/entity/hand/chariot.animation.json", anims())):
        p = os.path.join(OUT, rel)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, "w") as f:
            json.dump(data, f, indent=1)
        print(rel)


if __name__ == "__main__":
    main()
