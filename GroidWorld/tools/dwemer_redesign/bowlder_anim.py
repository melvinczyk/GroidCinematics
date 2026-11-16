"""Brass Bowlder clips: idle, walk, run, attack, attack_double, attack_spin."""
from acore import *
import math

SIDES = (("r", 1), ("l", -1))


def stacks(b, n, amp=4, cyc=3):
    for s, k in SIDES:
        b["stack_" + s] = bone(rot=vec(sin(n, cyc, amp, 0.1), 0, sin(n, cyc, amp * 0.8 * k, 0.3)), scale=lambda t: (1, 1 + 0.06 * math.sin(TAU * cyc * t / n), 1))


def plates(b, n, amp=3, cyc=2):
    for i in range(4):
        b["plate_%d" % i] = bone(rot=vec(sin(n, cyc, amp, 0.12 * i), 0, 0))


def idle():
    n = 3.96; b = {}
    b["torso"] = bone(pos=vec(0, sin(n, 2, 0.4), 0), rot=vec(sin(n, 2, 1.6, 0.1), sin(n, 1, 2), sin(n, 1, 1.2, 0.25)))
    b["head"] = bone(rot=vec(sin(n, 2, 2, 0.35), K([(0, 0), (1.2, 0), (1.6, 20), (2.4, 20), (2.9, -14), (3.4, -14), (3.96, 0)]), 0))
    b["belly"] = bone(scale=lambda t: (1, 1 + 0.12 * math.sin(TAU * 2 * t / n), 1))
    stacks(b, n); plates(b, n)
    for s, k in SIDES:
        b["arm_" + s] = bone(rot=vec(sin(n, 2, 3, 0.2 + (0 if s == "r" else 0.5)), 0, 4 * k + sin(n, 2, 1.5 * k)))
        b["fore_" + s] = bone(rot=vec(sin(n, 2, 4, 0.45 + (0 if s == "r" else 0.5)), 0, 0))
        b["gear_" + s] = bone(rot=vec(lambda t, k=k: k * 360 * t / n * 0 + 0, 0, 0))
        b["leg_" + s] = bone(rot=vec(sin(n, 2, 1.2, 0.5 + (0 if s == "r" else 0.5)), 0, 0))
    return clip(n, True, b)


def _gait(n, swing, bob, lean, armsw, plate=4):
    b = {}
    ph = {"r": 0.0, "l": 0.5}
    b["root"] = bone(pos=vec(0, pulse(n, 2, bob, 0.0, -bob * 0.5, 1), 0))
    b["torso"] = bone(rot=vec(lean, sin(n, 1, 5), sin(n, 1, 3.5, 0.25)), pos=vec(sin(n, 1, 0.5), 0, 0))
    b["head"] = bone(rot=vec(sin(n, 2, 3, 0.2), sin(n, 1, -4), sin(n, 1, -2)))
    for s, k in SIDES:
        p = ph[s]
        b["leg_" + s] = bone(rot=vec(lambda t, p=p: swing * math.cos(TAU * (t / n + p)), 0, 0), pos=vec(0, lambda t, p=p: 1.6 * max(0, math.sin(TAU * (t / n + p))), 0))
        b["arm_" + s] = bone(rot=vec(lambda t, p=p: -armsw * math.cos(TAU * (t / n + p)), 0, 5 * k))
        b["fore_" + s] = bone(rot=vec(lambda t, p=p: -10 - 0.5 * armsw * max(0, -math.cos(TAU * (t / n + p))), 0, 0))
    stacks(b, n, 5, 4); plates(b, n, plate, 2)
    for i in range(4): b["plate_%d" % i] = bone(rot=vec(sin(n, 2, plate, 0.12 * i + 0.25), 0, 0))
    return b


def walk():
    n = 3.96
    return clip(n, True, _gait(n, 16, 0.8, 8, 14))


def run():
    n = 2.92
    return clip(n, True, _gait(n, 26, 1.6, 17, 30, 6))


def attack():
    n = 0.32; b = {}
    st = K([(0, 0), (0.1, 28), (0.2, -88), (0.32, 0)], ease=[smooth, in_quad, smooth])
    b["arm_r"] = bone(rot=vec(st, 0, 0)); b["fore_r"] = bone(rot=vec(K([(0, 0), (0.1, 30), (0.2, -34), (0.32, 0)]), 0, 0))
    b["torso"] = bone(rot=vec(K([(0, 0), (0.1, -6), (0.2, 16), (0.32, 0)]), K([(0, 0), (0.1, 12), (0.2, -16), (0.32, 0)]), 0), pos=vec(0, 0, K([(0, 0), (0.1, -1), (0.2, 3), (0.32, 0)])))
    b["head"] = bone(rot=vec(K([(0, 0), (0.2, 10), (0.32, 0)]), 0, 0))
    b["arm_l"] = bone(rot=vec(K([(0, 0), (0.1, -12), (0.2, 14), (0.32, 0)]), 0, 0))
    return clip(n, None, b)


def attack_double():
    n = 3.04; b = {}
    up = K([(0, 0), (0.5, 20), (1.2, -168), (1.5, -176), (1.7, -34), (1.85, -30), (2.8, 0), (3.04, 0)], ease=[smooth, smooth, smooth, in_quad, smooth, smooth, smooth])
    for s, k in SIDES:
        b["arm_" + s] = bone(rot=vec(up, 0, lambda t, k=k: k * (6 + 12 * smooth(t / 0.6) - 12 * smooth((t - 1.7) / 0.4))))
        b["fore_" + s] = bone(rot=vec(K([(0, 0), (0.5, 40), (1.2, -20), (1.7, -50), (1.9, -10), (2.8, 0)]), 0, 0))
        b["gear_" + s] = bone(rot=vec(0, 0, 0))
    b["torso"] = bone(rot=vec(K([(0, 0), (0.5, -10), (1.2, -22), (1.5, -24), (1.7, 32), (1.85, 28), (2.8, 0)]), 0, 0), pos=vec(0, K([(0, 0), (0.5, -1.5), (1.4, 1), (1.7, -2), (2.8, 0)]), K([(0, 0), (1.5, -1.5), (1.7, 4), (2.8, 0)])))
    b["head"] = bone(rot=vec(K([(0, 0), (0.5, 12), (1.5, -20), (1.7, 22), (2.8, 0)]), 0, 0))
    for i in range(4): b["plate_%d" % i] = bone(rot=vec(K([(0, 0), (0.5, 6), (1.5, -14 - 2 * i), (1.7, 16), (2.2, -3), (2.8, 0)]), 0, 0))
    puff = K([(0, 1), (1.6, 1), (1.72, 1.55), (2.1, 1.2), (2.8, 1)])
    for s, k in SIDES: b["stack_" + s] = bone(scale=lambda t: (puff(t), puff(t) * 1.2, puff(t)), rot=vec(sin(n, 6, 4), 0, 0))
    b["belly"] = bone(scale=lambda t: (1, 1 + 0.5 * math.sin(math.pi * min(1, max(0, (t - 1.5) / 0.8))), 1))
    for s, k in SIDES: b["leg_" + s] = bone(rot=vec(K([(0, 0), (0.5, 8), (1.7, -12), (2.8, 0)]), 0, 0))
    b["root"] = bone(pos=vec(0, K([(0, 0), (1.72, 0), (1.78, -0.8), (1.95, 0.4), (2.2, 0)]), 0))
    return clip(n, None, b)


def attack_spin():
    n = 2.04; b = {}
    yaw = K([(0, 0), (0.45, -28), (0.6, -28), (1.5, 700), (1.8, 720), (2.04, 720)], ease=[smooth, smooth, smooth, smooth, smooth])
    b["root"] = bone(rot=vec(0, lambda t: yaw(t) % 360 if False else yaw(t), 0), pos=vec(0, K([(0, 0), (0.45, -1.4), (0.7, 0.8), (1.45, 0.8), (2.04, 0)]), 0))
    flare = K([(0, 0), (0.45, 10), (0.7, 80), (1.45, 80), (1.8, 6), (2.04, 0)])
    for s, k in SIDES:
        b["arm_" + s] = bone(rot=vec(K([(0, 0), (0.45, 20), (0.7, -8), (1.45, -8), (2.04, 0)]), 0, lambda t, k=k: k * flare(t)))
        b["fore_" + s] = bone(rot=vec(K([(0, 0), (0.45, 30), (0.7, -30), (1.45, -30), (2.04, 0)]), 0, 0))
        b["leg_" + s] = bone(rot=vec(sin(n, 7, 8, 0.1 * (1 if s == "r" else 2)), 0, 0))
    b["torso"] = bone(rot=vec(K([(0, 0), (0.45, 14), (0.7, 10), (1.45, 10), (2.04, 0)]), 0, K([(0, 0), (1.5, 0), (1.7, 6), (1.9, -5), (2.04, 0)])))
    b["head"] = bone(rot=vec(K([(0, 0), (0.45, 18), (0.7, 0), (1.5, 0), (1.8, 14), (2.04, 0)]), 0, 0))
    puff = K([(0, 1), (0.6, 1), (0.8, 1.5), (1.45, 1.5), (1.9, 1.1), (2.04, 1)])
    for s, k in SIDES: b["stack_" + s] = bone(scale=lambda t: (puff(t), puff(t) * 1.25, puff(t)), rot=vec(0, 0, lambda t, k=k: k * 12 * math.sin(TAU * 8 * t / n)))
    for i in range(4): b["plate_%d" % i] = bone(rot=vec(K([(0, 0), (0.7, -16 - 3 * i), (1.45, -16 - 3 * i), (2.04, 0)]), 0, 0))
    b["belly"] = bone(scale=lambda t: (1, 1 + 0.6 * math.sin(math.pi * min(1, max(0, (t - 0.5) / 1.1))), 1))
    return clip(n, None, b)


def clips():
    return {"idle": idle(), "walk": walk(), "run": run(), "attack": attack(), "attack_double": attack_double(), "attack_spin": attack_spin()}
