"""Brass Roller clips. Lengths and loop types match the entity's moves (ticks / 20)."""
from acore import *

L = {"idle": 3.0, "roll": 0.6, "bounce": 0.8, "ram": 0.8, "wall_form": 1.0, "wall_hold": 2.0, "wall_shove": 0.8, "wall_break": 0.8, "spin": 1.2, "split": 0.8}
LEGS = ("leg_fr", "leg_fl", "leg_br", "leg_bl")
WALL_R = dict(rot=(0, 90, 0), pos=(-2, 0, 12))   # shield pose: the wheel swung to face forward in front of the ball
WALL_L = dict(rot=(0, -90, 0), pos=(2, 0, 12.5))


def idle():
    n = L["idle"]; b = {}
    b["body"] = bone(rot=vec(sin(n, 1, 1.6), sin(n, 1, 1.2, 0.25), sin(n, 2, 0.8)), pos=vec(sin(n, 2, 0.25), pulse(n, 2, 0.5, 0, 0, 1) if False else sin(n, 2, 0.4), 0))
    b["core"] = bone(pos=vec(sin(n, 1, 0.7), sin(n, 2, 0.4, 0.25), 0), scale=lambda t: 1 + 0.07 * (0.5 + 0.5 * math.sin(TAU * 2 * t / n)))
    b["wall_r"] = bone(rot=vec(K([(0, 0), (0.55, 0), (0.62, 12), (0.7, 12), (0.78, 0)], loop=n), 0, sin(n, 2, 1.0)), pos=vec(sin(n, 2, 0.25, 0.1), 0, 0))
    b["wall_l"] = bone(rot=vec(K([(0, 0), (1.9, 0), (1.97, -12), (2.05, -12), (2.12, 0)], loop=n), 0, sin(n, 2, -1.0)), pos=vec(sin(n, 2, -0.25, 0.1), 0, 0))
    b["wall_top"] = bone(rot=vec(sin(n, 2, 3, 0.3), 0, sin(n, 1, 2)), scale=lambda t: (1, 1 + 0.05 * math.sin(TAU * 2 * t / n), 1))
    b["shell_top"] = bone(rot=vec(sin(n, 2, 3, 0.1), 0, sin(n, 1, 4, 0.2)))
    for i, l in enumerate(LEGS):
        b[l] = bone(pos=vec(0, sin(n, 2, 0.35, i * 0.25), 0), rot=vec(sin(n, 2, 1.2, i * 0.25), 0, 0))
    return clip(n, True, b)


def roll():
    n = L["roll"]; b = {}
    b["root"] = bone(rot=vec(5, 0, 0), pos=vec(0, pulse(n, 2, 0.8, 0, 0, 1), 0))
    b["body"] = bone(pos=vec(0, sin(n, 2, 0.4, 0.25), 0))
    b["wall_r"] = bone(rot=vec(0, 0, sin(n, 2, 2.5)), pos=vec(sin(n, 2, 0.35, 0.25), 0, 0))
    b["wall_l"] = bone(rot=vec(0, 0, sin(n, 2, -2.5)), pos=vec(sin(n, 2, -0.35, 0.25), 0, 0))
    b["wall_top"] = bone(scale=lambda t: 0.01)
    b["shell_top"] = bone(scale=lambda t: 0.01)
    b["core"] = bone(scale=lambda t: 1 + 0.1 * math.sin(TAU * 2 * t / n))
    for l in LEGS: b[l] = bone(pos=vec(0, 3.2, 0), scale=lambda t: 1)
    return clip(n, True, b)


def bounce():
    n = L["bounce"]; b = {}
    hop = lambda t: 7 * math.sin(math.pi * min(1, max(0, (t - 0.18) / 0.44))) if 0.18 < t < 0.62 else 0
    squash = lambda t: K([(0, 1), (0.14, 0.78), (0.2, 1.1), (0.62, 1.1), (0.7, 0.8), (0.8, 1)])(t)
    b["root"] = bone(pos=vec(0, hop, 0))
    b["body"] = bone(scale=lambda t: (1 + (1 - squash(t)) * 0.5, squash(t), 1 + (1 - squash(t)) * 0.5), rot=vec(K([(0, 0), (0.18, 8), (0.4, -10), (0.62, 6), (0.8, 0)]), 0, 0))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.14, -0.8), (0.22, 2.5), (0.6, 2.5), (0.66, 0), (0.7, -0.6), (0.8, 0)]), 0))
    b["wall_r"] = bone(rot=vec(0, 0, K([(0, 0), (0.18, 20), (0.4, 28), (0.64, 10), (0.7, -8), (0.8, 0)])))
    b["wall_l"] = bone(rot=vec(0, 0, K([(0, 0), (0.18, -20), (0.4, -28), (0.64, -10), (0.7, 8), (0.8, 0)])))
    b["wall_top"] = bone(rot=vec(K([(0, 0), (0.2, -12), (0.4, 14), (0.7, -6), (0.8, 0)]), 0, 0))
    return clip(n, True, b)


def ram():
    n = L["ram"]; b = {}
    z = K([(0, 0), (0.3, -5), (0.4, 11), (0.55, 9), (0.8, 0)], ease=[smooth, in_quad, smooth, smooth])
    rx = K([(0, 0), (0.3, -10), (0.4, 14), (0.55, 8), (0.8, 0)])
    b["root"] = bone(pos=vec(0, 0, z), rot=vec(rx, 0, 0))
    b["body"] = bone(scale=lambda t: (1, K([(0, 1), (0.3, 0.86), (0.4, 1.08), (0.55, 1), (0.8, 1)])(t), K([(0, 1), (0.3, 1.06), (0.4, 0.92), (0.55, 1), (0.8, 1)])(t)))
    b["wall_r"] = bone(rot=vec(0, K([(0, 0), (0.3, -20), (0.4, 28), (0.8, 0)]), 0), pos=vec(K([(0, 0), (0.3, 2), (0.4, -1), (0.8, 0)]), 0, 0))
    b["wall_l"] = bone(rot=vec(0, K([(0, 0), (0.3, 20), (0.4, -28), (0.8, 0)]), 0), pos=vec(K([(0, 0), (0.3, -2), (0.4, 1), (0.8, 0)]), 0, 0))
    b["wall_top"] = bone(rot=vec(K([(0, 0), (0.3, 18), (0.4, -22), (0.8, 0)]), 0, 0))
    b["core"] = bone(scale=lambda t: K([(0, 1), (0.3, 1.25), (0.5, 1.35), (0.8, 1)])(t))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.28, -0.8), (0.4, 2.0), (0.6, 0.6), (0.8, 0)]), 0))
    return clip(n, None, b)


def _wall_pose(b, k, tremble=0, t=0):
    pass


def wall_form():
    n = L["wall_form"]; b = {}
    e = lambda t: out_back(t / 0.55, 1.9)
    b["wall_r"] = bone(rot=vec(0, lambda t: 90 * e(t), 0), pos=vec(lambda t: -2 * e(t), 0, lambda t: 12 * e(t)))
    b["wall_l"] = bone(rot=vec(0, lambda t: -90 * e(t), 0), pos=vec(lambda t: 2 * e(t), 0, lambda t: 12.5 * e(t)))
    b["wall_top"] = bone(rot=vec(K([(0, 0), (0.3, -14), (0.7, 8), (1, 0)]), 0, 0), scale=lambda t: (1 + 0.3 * smooth(t / 0.5), 1 + 0.65 * out_back((t - 0.2) / 0.5, 2.2), 1 + 0.3 * smooth(t / 0.5)))
    b["root"] = bone(pos=vec(0, K([(0, 0), (0.15, -1.2), (0.45, 0.8), (0.7, 0)]), 0))
    b["body"] = bone(scale=lambda t: (1, K([(0, 1), (0.15, 0.9), (0.45, 1.05), (0.7, 1)])(t), 1))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.15, -0.5), (0.5, 0.3), (0.7, 0)]), 0))
    b["core"] = bone(scale=lambda t: 1 + 0.35 * math.sin(math.pi * min(1, t / 0.8)))
    b["shell_top"] = bone(rot=vec(K([(0, 0), (0.4, -10), (1, 0)]), 0, 0))
    return clip(n, None, b)


def wall_hold():
    n = L["wall_hold"]; b = {}
    b["wall_r"] = bone(rot=vec(sin(n, 4, 1.4), 90, sin(n, 6, 0.8)), pos=vec(sin(n, 4, 0.2, 0, -2), sin(n, 3, 0.18, 0.2), sin(n, 4, 0.22, 0.1, 12)))
    b["wall_l"] = bone(rot=vec(sin(n, 4, -1.4, 0.25), -90, sin(n, 6, -0.8)), pos=vec(sin(n, 4, -0.2, 0, 2), sin(n, 3, 0.18, 0.6), sin(n, 4, 0.22, 0.6, 12.5)))
    b["wall_top"] = bone(rot=vec(sin(n, 2, 3, 0.3), 0, sin(n, 3, 2.5)), scale=lambda t: (1.3, 1.65 + 0.06 * math.sin(TAU * 4 * t / n), 1.3))
    b["root"] = bone(pos=vec(0, sin(n, 4, 0.18), 0))
    b["core"] = bone(scale=lambda t: 1.18 + 0.15 * math.sin(TAU * 4 * t / n))
    b["shell_top"] = bone(rot=vec(sin(n, 3, 5), 0, sin(n, 2, 6, 0.2)))
    return clip(n, True, b)


def wall_shove():
    n = L["wall_shove"]; b = {}
    thrust = K([(0, 0), (0.22, -2.5), (0.34, 7), (0.5, 5), (0.8, 0)], ease=[smooth, in_quad, smooth, smooth])
    b["wall_r"] = bone(rot=vec(0, 90, 0), pos=vec(-2, K([(0, 0), (0.22, -0.6), (0.34, 0.4), (0.8, 0)]), lambda t: 12 + thrust(t)))
    b["wall_l"] = bone(rot=vec(0, -90, 0), pos=vec(2, K([(0, 0), (0.22, -0.6), (0.34, 0.4), (0.8, 0)]), lambda t: 12.5 + thrust(t)))
    b["wall_top"] = bone(rot=vec(K([(0, 0), (0.22, -14), (0.34, 22), (0.8, 0)]), 0, 0), scale=lambda t: (1.3, 1.65, 1.3))
    b["root"] = bone(pos=vec(0, 0, lambda t: thrust(t) * 0.6), rot=vec(K([(0, 0), (0.22, -8), (0.34, 10), (0.8, 0)]), 0, 0))
    b["core"] = bone(scale=lambda t: 1.2 + 0.5 * math.sin(math.pi * min(1, t / 0.5)))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.22, -0.7), (0.34, 0.2), (0.8, 0)]), 0))
    return clip(n, None, b)


def wall_break():
    n = L["wall_break"]; b = {}
    u = lambda t: smooth(t / 0.6)
    b["wall_r"] = bone(rot=vec(0, lambda t: 90 * (1 - u(t)) + 14 * math.sin(math.pi * u(t)), lambda t: 25 * math.sin(math.pi * u(t))), pos=vec(lambda t: -2 * (1 - u(t)) + 3 * math.sin(math.pi * u(t)), 0, lambda t: 12 * (1 - u(t)) + 3 * math.sin(math.pi * u(t))))
    b["wall_l"] = bone(rot=vec(0, lambda t: -90 * (1 - u(t)) - 14 * math.sin(math.pi * u(t)), lambda t: -25 * math.sin(math.pi * u(t))), pos=vec(lambda t: 2 * (1 - u(t)) - 3 * math.sin(math.pi * u(t)), 0, lambda t: 12.5 * (1 - u(t)) + 3 * math.sin(math.pi * u(t))))
    b["wall_top"] = bone(scale=lambda t: (1 + 0.3 * (1 - u(t)), 1 + 0.65 * (1 - u(t)), 1 + 0.3 * (1 - u(t))), rot=vec(K([(0, 0), (0.15, 16), (0.8, 0)]), 0, 0))
    b["root"] = bone(rot=vec(K([(0, 0), (0.12, -12), (0.4, 6), (0.8, 0)]), 0, 0), pos=vec(0, K([(0, 0), (0.12, 1.5), (0.4, -0.5), (0.8, 0)]), K([(0, 0), (0.12, -2), (0.8, 0)])))
    b["core"] = bone(scale=lambda t: K([(0, 1.2), (0.12, 0.5), (0.5, 1.2), (0.8, 1)])(t))
    return clip(n, None, b)


def spin():
    n = L["spin"]; b = {}
    yaw = K([(0, 0), (0.22, -22), (0.3, -22), (1.02, 720), (1.2, 720)], ease=[smooth, smooth, smooth, smooth])
    b["root"] = bone(rot=vec(0, lambda t: yaw(t) % 360 if False else yaw(t), 0), pos=vec(0, K([(0, 0), (0.22, -1), (0.4, 1.5), (0.95, 1.5), (1.2, 0)]), 0))
    flare = K([(0, 0), (0.22, -2), (0.4, 5), (0.95, 5), (1.2, 0)])
    b["wall_r"] = bone(rot=vec(0, 0, K([(0, 0), (0.4, 30), (0.95, 30), (1.2, 0)])), pos=vec(flare, 0, 0))
    b["wall_l"] = bone(rot=vec(0, 0, K([(0, 0), (0.4, -30), (0.95, -30), (1.2, 0)])), pos=vec(lambda t: -flare(t), 0, 0))
    b["wall_top"] = bone(rot=vec(K([(0, 0), (0.4, -20), (0.95, -20), (1.2, 0)]), 0, 0))
    b["body"] = bone(scale=lambda t: (1, K([(0, 1), (0.22, 0.86), (0.4, 1.06), (1.0, 1.04), (1.2, 1)])(t), 1))
    b["core"] = bone(scale=lambda t: 1.1 + 0.35 * math.sin(TAU * 4 * t / n))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.22, -0.5), (0.4, 3.0), (0.95, 3.0), (1.2, 0)]), 0))
    return clip(n, None, b)


def split():
    n = L["split"]; b = {}
    jig = lambda t: math.sin(TAU * 7 * t) * (1 - smooth(t / 0.5)) * 14
    b["body"] = bone(scale=lambda t: (lambda s: (s, 1 / max(s, 0.01) ** 0.5 if False else s, s))(K([(0, 1), (0.28, 1.12), (0.4, 1.3), (0.5, 0.62), (0.62, 0.78), (0.8, 0.72)])(t)), rot=vec(0, 0, jig))
    b["root"] = bone(pos=vec(0, K([(0, 0), (0.4, 1), (0.5, -2), (0.8, -2.8)]), 0))
    b["wall_r"] = bone(rot=vec(0, 0, K([(0, 0), (0.4, 40), (0.5, -10), (0.8, 8)])), pos=vec(K([(0, 0), (0.4, 4), (0.5, 0), (0.8, -1)]), 0, 0))
    b["wall_l"] = bone(rot=vec(0, 0, K([(0, 0), (0.4, -40), (0.5, 10), (0.8, -8)])), pos=vec(K([(0, 0), (0.4, -4), (0.5, 0), (0.8, 1)]), 0, 0))
    b["wall_top"] = bone(rot=vec(K([(0, 0), (0.4, -30), (0.5, 20), (0.8, 10)]), 0, 0))
    b["core"] = bone(scale=lambda t: K([(0, 1), (0.4, 1.6), (0.5, 0.4), (0.8, 0.6)])(t))
    return clip(n, "hold_on_last_frame", b)


def clips():
    return {"idle": idle(), "roll": roll(), "bounce": bounce(), "ram": ram(), "wall_form": wall_form(), "wall_hold": wall_hold(),
            "wall_shove": wall_shove(), "wall_break": wall_break(), "spin": spin(), "split": split()}
