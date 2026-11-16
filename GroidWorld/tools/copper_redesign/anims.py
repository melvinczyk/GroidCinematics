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


def degausser():
    prop = {"propeller": {"spin": spin(1, 6, 2.0)}}
    return {
        "idle": clip(2.0, {**prop, "body": {"position": {0: [0, 0, 0], 0.5: [0, 1.5, 0], 1.0: [0, 0, 0], 1.5: [0, 1.2, 0], 2.0: [0, 0, 0]},
                                            "rotation": {0: [0, 0, 0], 0.5: [5, 0, -6], 1.0: [0, 0, 0], 1.5: [-5, 0, 6], 2.0: [0, 0, 0]}},
                           "larm": {"rotation": {0: [0, 0, 0], 0.5: [20, 0, 0], 1.0: [0, 0, 0], 1.5: [-10, 0, 0], 2.0: [0, 0, 0]}},
                           "rarm": {"rotation": {0: [0, 0, 0], 0.5: [-10, 0, 0], 1.0: [0, 0, 0], 1.5: [20, 0, 0], 2.0: [0, 0, 0]}}}),
        "field": clip(1.0, {"propeller": {"spin": spin(1, 5, 1.0)},
                            "body": {"rotation": {0: [0, 0, 0], 0.25: [-14, 0, 0], 0.5: [-10, 0, 4], 0.75: [-14, 0, -4], 1.0: [0, 0, 0]},
                                     "position": {0: [0, 0, 0], 0.5: [0, 2, 0], 1.0: [0, 0, 0]}},
                            "larm": {"rotation": {0: [0, 0, 0], 0.3: [-45, 0, -20], 0.7: [-45, 0, -20], 1.0: [0, 0, 0]}},
                            "rarm": {"rotation": {0: [0, 0, 0], 0.3: [-45, 0, 20], 0.7: [-45, 0, 20], 1.0: [0, 0, 0]}}}),
        "death": clip(1.2, {"propeller": {"spin": spin(1, 1, 1.2)},
                            "body": {"rotation": {0: [0, 0, 0], 0.5: [25, 90, 40], 1.2: [60, 200, 90]}, "position": {0: [0, 0, 0], 0.4: [0, 2, 0], 1.2: [0, -8, 0]}}},
                      loop="hold_on_last_frame"),
    }


def magpie_drone():
    rot = {"rotor_l": {"spin": spin(1, 4)}, "rotor_r": {"spin": spin(1, -4)}}
    return {
        "idle": clip(1.0, {**rot, "body": {"position": {0: [0, 0, 0], 0.5: [0, 1.5, 0], 1.0: [0, 0, 0]},
                                           "rotation": {0: [0, 0, -6], 0.5: [4, 0, 6], 1.0: [0, 0, -6]}},
                           "tail": {"rotation": {0: [0, 0, 0], 0.25: [-18, 0, 0], 0.5: [0, 0, 0], 0.75: [-18, 0, 0], 1.0: [0, 0, 0]}},
                           "claw": {"rotation": {0: [-12, 0, 0], 0.5: [14, 0, 0], 1.0: [-12, 0, 0]}}}),
        "carry": clip(0.5, {**{k: {"spin": spin(1, 3 if k == "rotor_l" else -3, 0.5)} for k in rot},
                            "body": {"rotation": {0: [-24, 0, -8], 0.25: [-28, 0, 8], 0.5: [-24, 0, -8]}, "position": {0: [0, 0, 0], 0.25: [0, 0.4, 0], 0.5: [0, 0, 0]}},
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


LEGA = ["l1", "r2", "l3"]; LEGB = ["r1", "l2", "r3"]


def maneater():
    def legs(T, swing, lift, phase_b=0.5):
        out = {}
        for grp, ph in ((LEGA, 0), (LEGB, phase_b)):
            for n in grp:
                s = 1 if n[0] == "r" else -1
                ks = {}; kk = {}
                for i in range(5):
                    t = i * T / 4; f = ((i / 4 + ph) % 1.0)
                    sw = swing if f < 0.5 else -swing
                    up = lift if 0.1 < f < 0.45 else 0
                    ks[t] = [0, sw * (1 if f < 0.5 else 1) * (1 - abs(f - 0.25) * 4 if f < 0.5 else 1 - abs(f - 0.75) * 4) * 2, -up * s]
                    kk[t] = [0, 0, up * s * 0.6]
                out["leg_" + n] = {"rotation": ks}; out["shin_" + n] = {"rotation": kk}
        return out
    jaws_idle = {"jaw_upper": {"rotation": {0: [0, 0, 0], 1.0: [6, 0, 0], 2.0: [0, 0, 0]}}, "jaw_lower": {"rotation": {0: [0, 0, 0], 1.0: [-5, 0, 0], 2.0: [0, 0, 0]}}}
    fold = {}
    for n in LEGA + LEGB:
        s = 1 if n[0] == "r" else -1
        fold["leg_" + n] = {"rotation": {0: [0, 0, 0], 0.8: [0, 0, -30 * s]}}
        fold["shin_" + n] = {"rotation": {0: [0, 0, 0], 0.8: [0, 0, 70 * s]}}
    return {
        "idle": clip(2.0, {**jaws_idle, "body": {"position": {0: [0, 0, 0], 1.0: [0, -0.8, 0], 2.0: [0, 0, 0]}}}),
        "walk": clip(0.9, {**legs(0.9, 12, 14), "body": {"position": {0: [0, 0, 0], 0.225: [0, 0.8, 0], 0.45: [0, 0, 0], 0.675: [0, 0.8, 0], 0.9: [0, 0, 0]},
                                                       "rotation": {0: [0, 0, -2], 0.45: [0, 0, 2], 0.9: [0, 0, -2]}}}),
        "ram": clip(0.5, {**legs(0.5, 16, 18), "body": {"rotation": {0: [8, 0, 0], 0.5: [8, 0, 0]}, "position": {0: [0, 0, 0], 0.25: [0, 1, 0], 0.5: [0, 0, 0]}},
                          "jaw_upper": {"rotation": {0: [8, 0, 0], 0.5: [8, 0, 0]}}}),
        "magnetize": clip(1.5, {"body": {"rotation": {0: [0, 0, 0], 0.3: [-10, 0, 0], 1.5: [-10, 0, 0]},
                                         "position": {0: [0, 0, 0], 0.3: [0, 1.5, 1.5], 0.6: [0, 1.8, 1.5], 0.9: [0, 1.4, 1.5], 1.2: [0, 1.8, 1.5], 1.5: [0, 1.5, 1.5]}},
                                "jaw_upper": {"rotation": {0: [0, 0, 0], 0.3: [-30, 0, 0], 0.6: [-34, 0, 2], 0.9: [-30, 0, -2], 1.2: [-34, 0, 2], 1.5: [-30, 0, 0]}},
                                "jaw_lower": {"rotation": {0: [0, 0, 0], 0.3: [22, 0, 0], 1.5: [22, 0, 0]}}}, loop=False),
        "bite": clip(0.7, {"body": {"position": {0: [0, 0, 0], 0.25: [0, 0.5, 1.5], 0.35: [0, -0.5, -3], 0.7: [0, 0, 0]},
                                    "rotation": {0: [0, 0, 0], 0.25: [-8, 0, 0], 0.35: [8, 0, 0], 0.7: [0, 0, 0]}},
                           "jaw_upper": {"rotation": {0: [0, 0, 0], 0.25: [-34, 0, 0], 0.35: [22, 0, 0], 0.5: [18, 0, 0], 0.7: [0, 0, 0]}},
                           "jaw_lower": {"rotation": {0: [0, 0, 0], 0.25: [24, 0, 0], 0.35: [-14, 0, 0], 0.7: [0, 0, 0]}}}, loop=False),
        "death": clip(1.4, {**fold, "body": {"position": {0: [0, 0, 0], 0.8: [0, -6, 0], 1.4: [0, -6, 0]}, "rotation": {0: [0, 0, 0], 1.4: [6, 0, 8]}},
                            "jaw_upper": {"rotation": {0: [0, 0, 0], 0.8: [-25, 0, 0], 1.4: [-20, 0, 0]}}}, loop="hold_on_last_frame"),
    }


def wallwright():
    walk_l = {0: [25, 0, 0], 0.5: [-25, 0, 0], 1.0: [25, 0, 0]}; walk_r = {0: [-25, 0, 0], 0.5: [25, 0, 0], 1.0: [-25, 0, 0]}
    return {
        "idle": clip(2.0, {"body": {"position": {0: [0, 0, 0], 1.0: [0, -0.4, 0], 2.0: [0, 0, 0]}},
                           "head": {"rotation": {0: [0, 0, 0], 0.7: [0, 12, 0], 1.4: [0, -8, 0], 2.0: [0, 0, 0]}},
                           "arm_r": {"rotation": {0: [0, 0, 0], 1.0: [-4, 0, -2], 2.0: [0, 0, 0]}},
                           "arm_l": {"rotation": {0: [0, 0, 0], 1.0: [-4, 0, 2], 2.0: [0, 0, 0]}},
                           "hod": {"rotation": {0: [0, 0, 0], 1.0: [2, 0, 0], 2.0: [0, 0, 0]}}}),
        "walk": clip(1.0, {"leg_l": {"rotation": walk_l}, "leg_r": {"rotation": walk_r},
                           "arm_r": {"rotation": {0: [15, 0, 0], 0.5: [-15, 0, 0], 1.0: [15, 0, 0]}},
                           "arm_l": {"rotation": {0: [-15, 0, 0], 0.5: [15, 0, 0], 1.0: [-15, 0, 0]}},
                           "body": {"rotation": {0: [0, 0, 3], 0.5: [0, 0, -3], 1.0: [0, 0, 3]},
                                    "position": {0: [0, 0, 0], 0.25: [0, 0.8, 0], 0.5: [0, 0, 0], 0.75: [0, 0.8, 0], 1.0: [0, 0, 0]}},
                           "hod": {"rotation": {0: [0, 0, -3], 0.5: [0, 0, 3], 1.0: [0, 0, -3]}}}),
        "swipe": clip(0.8, {"arm_r": {"rotation": {0: [0, 0, 0], 0.35: [-120, 0, -20], 0.5: [10, 0, 10], 0.8: [0, 0, 0]}},
                            "body": {"rotation": {0: [0, 0, 0], 0.35: [-6, -18, 0], 0.5: [10, 22, 0], 0.8: [0, 0, 0]}},
                            "head": {"rotation": {0: [0, 0, 0], 0.35: [-8, 10, 0], 0.5: [6, -10, 0], 0.8: [0, 0, 0]}}}, loop=False),
        "raise": clip(1.6, {"arm_r": {"rotation": {0: [0, 0, 0], 0.6: [-165, 0, -10], 0.75: [-30, 0, 0], 1.2: [-30, 0, 0], 1.6: [0, 0, 0]}},
                            "arm_l": {"rotation": {0: [0, 0, 0], 0.6: [-165, 0, 10], 0.75: [-30, 0, 0], 1.2: [-30, 0, 0], 1.6: [0, 0, 0]}},
                            "body": {"rotation": {0: [0, 0, 0], 0.6: [-12, 0, 0], 0.75: [24, 0, 0], 1.2: [20, 0, 0], 1.6: [0, 0, 0]},
                                     "position": {0: [0, 0, 0], 0.6: [0, 1.5, 0], 0.75: [0, -2, 0], 1.2: [0, -1.5, 0], 1.6: [0, 0, 0]}},
                            "head": {"rotation": {0: [0, 0, 0], 0.6: [-20, 0, 0], 0.75: [10, 0, 0], 1.6: [0, 0, 0]}},
                            "leg_r": {"rotation": {0.6: [0, 0, 0], 0.75: [-12, 0, 0], 1.6: [0, 0, 0]}},
                            "leg_l": {"rotation": {0.6: [0, 0, 0], 0.75: [8, 0, 0], 1.6: [0, 0, 0]}}}, loop=False),
        "throw": clip(0.9, {"arm_l": {"rotation": {0: [0, 0, 0], 0.4: [-160, 0, 15], 0.55: [-40, 0, 0], 0.9: [0, 0, 0]}},
                            "body": {"rotation": {0: [0, 0, 0], 0.4: [-8, 15, 0], 0.55: [8, -15, 0], 0.9: [0, 0, 0]}}}, loop=False),
        "death": clip(1.4, {"body": {"rotation": {0: [0, 0, 0], 0.5: [-10, 0, 0], 1.2: [80, 0, 6], 1.4: [78, 0, 6]}, "position": {0: [0, 0, 0], 1.2: [0, -6, 4], 1.4: [0, -6, 4]}},
                            "head": {"rotation": {0: [0, 0, 0], 1.2: [30, 0, 10]}}, "arm_r": {"rotation": {0: [0, 0, 0], 1.0: [-60, 0, -20]}},
                            "arm_l": {"rotation": {0: [0, 0, 0], 1.0: [-50, 0, 25]}}, "leg_l": {"rotation": {0: [0, 0, 0], 1.0: [-20, 0, 0]}}},
                      loop="hold_on_last_frame"),
    }


def rubble_mimic():
    tuck = {"arm_r": {"position": {0: [0, -1, 6], 1: [0, -1, 6]}}, "arm_l": {"position": {0: [0, -1, 6], 1: [0, -1, 6]}}}
    return {
        "dormant": clip(1.0, {**tuck, "lid": {"rotation": {0: [0, 0, 0], 1.0: [0, 0, 0]}}}),
        "wake": clip(0.8, {"lid": {"rotation": {0: [0, 0, 0], 0.15: [-8, 0, 3], 0.3: [-4, 0, -3], 0.6: [-38, 0, 0], 0.8: [-32, 0, 0]}},
                           "arm_r": {"position": {0: [0, -1, 6], 0.5: [0, -1, 6], 0.8: [0, 0, 0]}}, "arm_l": {"position": {0: [0, -1, 6], 0.45: [0, -1, 6], 0.75: [0, 0, 0]}},
                           "body": {"position": {0: [0, 0, 0], 0.6: [0, 1.5, 0], 0.8: [0, 1, 0]}}}, loop="hold_on_last_frame"),
        "idle": clip(1.6, {"lid": {"rotation": {0: [-30, 0, 0], 0.8: [-36, 0, 0], 1.6: [-30, 0, 0]}}, "body": {"position": {0: [0, 1, 0], 0.8: [0, 1.4, 0], 1.6: [0, 1, 0]}},
                           "arm_r": {"rotation": {0: [0, 0, 0], 0.8: [-6, 0, 0], 1.6: [0, 0, 0]}}, "arm_l": {"rotation": {0: [0, 0, 0], 0.8: [-6, 0, 0], 1.6: [0, 0, 0]}}}),
        "walk": clip(0.8, {"lid": {"rotation": {0: [-26, 0, 2], 0.4: [-26, 0, -2], 0.8: [-26, 0, 2]}},
                           "body": {"position": {0: [0, 1, 0], 0.2: [0, 2, 0], 0.4: [0, 1, 0], 0.6: [0, 2, 0], 0.8: [0, 1, 0]}, "rotation": {0: [0, 0, 4], 0.4: [0, 0, -4], 0.8: [0, 0, 4]}},
                           "arm_r": {"rotation": {0: [-30, 0, 0], 0.4: [25, 0, 0], 0.8: [-30, 0, 0]}}, "arm_l": {"rotation": {0: [25, 0, 0], 0.4: [-30, 0, 0], 0.8: [25, 0, 0]}}}),
        "grab": clip(1.0, {"arm_r": {"rotation": {0: [0, 0, 0], 0.3: [-20, -35, 0], 0.45: [-10, 40, 0], 1.0: [-10, 40, 0]}},
                           "arm_l": {"rotation": {0: [0, 0, 0], 0.3: [-20, 35, 0], 0.45: [-10, -40, 0], 1.0: [-10, -40, 0]}},
                           "lid": {"rotation": {0: [-30, 0, 0], 0.3: [-45, 0, 0], 1.0: [-40, 0, 0]}}, "body": {"position": {0: [0, 1, 0], 0.3: [0, 2, -1], 0.45: [0, 1, 1.5], 1.0: [0, 1, 1]}}}, loop=False),
        "chomp": clip(0.6, {"lid": {"rotation": {0: [-40, 0, 0], 0.2: [-55, 0, 0], 0.32: [2, 0, 0], 0.6: [-30, 0, 0]}},
                            "body": {"position": {0: [0, 1, 0], 0.2: [0, 2, -1], 0.32: [0, 0, 2], 0.6: [0, 1, 0]}},
                            "arm_r": {"rotation": {0: [-10, 40, 0], 0.6: [0, 0, 0]}}, "arm_l": {"rotation": {0: [-10, -40, 0], 0.6: [0, 0, 0]}}}, loop=False),
        "death": clip(1.2, {"lid": {"rotation": {0: [-30, 0, 0], 0.4: [-70, 0, 10], 1.0: [8, 0, 20], 1.2: [8, 0, 20]}},
                            "arm_r": {"rotation": {0: [0, 0, 0], 1.0: [10, 0, -30]}}, "arm_l": {"rotation": {0: [0, 0, 0], 1.0: [10, 0, 30]}},
                            "body": {"position": {0: [0, 1, 0], 1.0: [0, -1, 0]}}}, loop="hold_on_last_frame"),
    }


def pillar_sentinel():
    return {
        "idle": clip(3.0, {"pillar": {"position": {0: [0, 0, 0], 1.5: [0, 0.2, 0], 3.0: [0, 0, 0]}}}),
        "wind": clip(1.0, {"pillar": {"rotation": {0: [0, 0, 0], 0.1: [0, 0, 2], 0.2: [0, 0, -2], 0.3: [0, 0, 2], 0.4: [0, 0, -2], 0.5: [0, 0, 1.5],
                                                   0.6: [0, 0, -1.5], 0.7: [0, 0, 1], 0.8: [0, 0, -1], 1.0: [0, 0, 0]},
                                      "position": {0: [0, 0, 0], 0.5: [0, -0.5, 0], 1.0: [0, 0, 0]}}}, loop=False),
        "death": clip(1.6, {"pillar": {"rotation": {0: [0, 0, 0], 0.4: [0, 0, 4], 1.4: [0, 0, 82], 1.6: [0, 0, 80]},
                                       "position": {0: [0, 0, 0], 1.4: [0, -2, 0]}}}, loop="hold_on_last_frame"),
    }


MOBS = {"wallwright": wallwright, "rubble_mimic": rubble_mimic, "pillar_sentinel": pillar_sentinel, "lodestone_maneater": maneater, "degausser": degausser, "magpie_drone": magpie_drone, "ferro_spiker": ferro_spiker}

if __name__ == "__main__":
    for m in (sys.argv[1:] or list(MOBS)):
        json.dump({"format_version": "1.8.0", "animations": MOBS[m]()}, open(os.path.join(A, m + ".animation.json"), "w"), indent=1)
        print(m, list(MOBS[m]()))
