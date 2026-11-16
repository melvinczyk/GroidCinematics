"""Hand-keyed GeckoLib clips for the new Magnetic Caves mobs (the redesigned ones keep their hosts' files). Usage (from GroidWorld/):
python tools/copper_redesign/anims.py [mob ...]. Keys are {time: [x, y, z]}, rotations in file angles, catmull-rom between keys."""
import json, os, sys
A = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "src", "main", "resources", "assets", "groidcinematics",
                 "animations", "delve")


def ch(keys, smooth=True):
    out = {}
    for t, v in sorted(keys.items()):
        out["%g" % t] = {"post": {"vector": list(v)}, "lerp_mode": "catmullrom"} if smooth else {"vector": list(v)}
    return out


def clip(length, bones, loop=True):
    c = {"animation_length": length, "bones": {b: {k: ch(v, k != "spin") for k, v in ch_.items()} for b, ch_ in bones.items()}}
    for b in c["bones"].values():
        if "spin" in b: b["rotation"] = b.pop("spin")
    if loop is True: c["loop"] = True
    elif loop: c["loop"] = loop
    return c


def spin(axis=1, turns=1, length=1.0):
    return {i * length / 4: [(-90 * i * turns if a == axis else 0) for a in range(3)] for i in range(5)}


def magpie_drone():
    rot = {"rotor_l": {"spin": spin(1, 2)}, "rotor_r": {"spin": spin(1, -2)}}
    return {
        "idle": clip(1.0, {**rot, "body": {"position": {0: [0, 0, 0], 0.5: [0, 0.6, 0], 1.0: [0, 0, 0]}},
                           "tail": {"rotation": {0: [0, 0, 0], 0.5: [-10, 0, 0], 1.0: [0, 0, 0]}},
                           "claw": {"rotation": {0: [0, 0, 0], 0.5: [6, 0, 0], 1.0: [0, 0, 0]}}}),
        "carry": clip(0.5, {**{k: {"spin": spin(1, 2 if k == "rotor_l" else -2, 0.5)} for k in rot},
                            "body": {"rotation": {0: [-14, 0, 0], 0.25: [-16, 0, 3], 0.5: [-14, 0, 0]}, "position": {0: [0, 0, 0], 0.25: [0, 0.4, 0], 0.5: [0, 0, 0]}},
                            "claw": {"rotation": {0: [20, 0, 0], 0.5: [20, 0, 0]}}, "tail": {"rotation": {0: [12, 0, 0], 0.5: [12, 0, 0]}}}),
        "snatch": clip(0.6, {**rot, "body": {"rotation": {0: [0, 0, 0], 0.25: [28, 0, 0], 0.45: [-10, 0, 0], 0.6: [0, 0, 0]},
                                             "position": {0: [0, 0, 0], 0.25: [0, -3, 1.5], 0.6: [0, 0, 0]}},
                             "claw": {"rotation": {0: [0, 0, 0], 0.2: [-55, 0, 0], 0.35: [25, 0, 0], 0.6: [10, 0, 0]}}}, loop=False),
        "death": clip(1.2, {"body": {"rotation": {0: [0, 0, 0], 0.6: [30, 0, 80], 1.2: [40, 0, 90]}, "position": {0: [0, 0, 0], 1.2: [0, -7, 0]}},
                            "rotor_l": {"spin": spin(1, 1, 1.2)}}, loop="hold_on_last_frame"),
    }


def ferro_spiker():
    breathe = {"body": {"scale": {0: [1, 1, 1], 1.0: [1.06, 0.94, 1.06], 2.0: [1, 1, 1]}},
               "crown": {"position": {0: [0, 0, 0], 1.0: [0, 0.8, 0], 2.0: [0, 0, 0]}}, "core": {"scale": {0: [1, 1, 1], 1.0: [1.3, 1.3, 1.3], 2.0: [1, 1, 1]}}}
    return {
        "idle": clip(2.0, breathe),
        "walk": clip(0.8, {"body": {"scale": {0: [1, 1, 1], 0.4: [1.1, 0.9, 1.1], 0.8: [1, 1, 1]}, "rotation": {0: [0, 0, 0], 0.4: [0, 0, 4], 0.8: [0, 0, 0]}},
                           "crown": {"rotation": {0: [0, 0, -6], 0.4: [0, 0, 6], 0.8: [0, 0, -6]}}}),
        "dive": clip(0.6, {"body": {"position": {0: [0, 0, 0], 0.15: [0, 1, 0], 0.6: [0, -15, 0]}, "scale": {0: [1, 1, 1], 0.6: [1.4, 0.4, 1.4]}}},
                     loop="hold_on_last_frame"),
        "sunk": clip(1.0, {"body": {"position": {0: [0, -15, 0], 1.0: [0, -15, 0]}, "scale": {0: [1.4, 0.4, 1.4], 1.0: [1.4, 0.4, 1.4]}}}),
        "erupt": clip(1.25, {"body": {"position": {0: [0, -15, 0], 0.9: [0, -15, 0], 1.0: [0, 3, 0], 1.25: [0, 0, 0]},
                                      "scale": {0: [1.4, 0.4, 1.4], 0.9: [1.4, 0.4, 1.4], 1.0: [0.8, 1.4, 0.8], 1.25: [1, 1, 1]}},
                              "crown": {"position": {0.9: [0, 0, 0], 1.0: [0, 7, 0], 1.25: [0, 1, 0]}, "scale": {0.9: [1, 1, 1], 1.0: [1.3, 2.2, 1.3], 1.25: [1, 1, 1]}}},
                     loop=False),
        "lash": clip(0.6, {"crown": {"position": {0: [0, 0, 0], 0.25: [0, 5, 0], 0.6: [0, 0, 0]}, "scale": {0: [1, 1, 1], 0.25: [1.3, 1.9, 1.3], 0.6: [1, 1, 1]}},
                           "body": {"scale": {0: [1, 1, 1], 0.2: [1.15, 0.8, 1.15], 0.35: [0.9, 1.15, 0.9], 0.6: [1, 1, 1]}}}, loop=False),
        "death": clip(1.2, {"body": {"scale": {0: [1, 1, 1], 1.2: [1.5, 0.15, 1.5]}, "position": {0: [0, 0, 0], 1.2: [0, -1, 0]}},
                            "crown": {"scale": {0: [1, 1, 1], 0.6: [0.5, 0.3, 0.5], 1.2: [0.1, 0.1, 0.1]}}}, loop="hold_on_last_frame"),
    }


MOBS = {"magpie_drone": magpie_drone, "ferro_spiker": ferro_spiker}

if __name__ == "__main__":
    for m in (sys.argv[1:] or list(MOBS)):
        json.dump({"format_version": "1.8.0", "animations": MOBS[m]()}, open(os.path.join(A, m + ".animation.json"), "w"), indent=1)
        print(m, list(MOBS[m]()))
