"""Brass Roller clips. Lengths and loop types match the entity's moves (ticks / 20)."""
from acore import *

L = {"idle": 3.0, "roll": 0.6, "bounce": 0.8, "ram": 0.8, "wall_form": 1.0, "wall_hold": 2.0, "wall_shove": 0.8, "wall_break": 0.8, "spin": 1.2, "split": 0.8}
LEGS = ("leg_fr", "leg_fl", "leg_br", "leg_bl")


def idle():
    n = L["idle"]; b = {}
    b["body"] = bone(rot=vec(sin(n, 1, 1.6), sin(n, 1, 1.2, 0.25), sin(n, 2, 0.8)), pos=vec(sin(n, 2, 0.25), pulse(n, 2, 0.5, 0, 0, 1) if False else sin(n, 2, 0.4), 0))
    b["core"] = bone(pos=vec(sin(n, 1, 0.7), sin(n, 2, 0.4, 0.25), 0), scale=lambda t: 1 + 0.07 * (0.5 + 0.5 * math.sin(TAU * 2 * t / n)))
    b["wall_r"] = bone(rot=vec(K([(0, 0), (0.55, 0), (0.62, 12), (0.7, 12), (0.78, 0)], loop=n), 0, sin(n, 2, 1.0)), pos=vec(sin(n, 2, 0.25, 0.1), 0, 0))
    b["wall_l"] = bone(rot=vec(K([(0, 0), (1.9, 0), (1.97, -12), (2.05, -12), (2.12, 0)], loop=n), 0, sin(n, 2, -1.0)), pos=vec(sin(n, 2, -0.25, 0.1), 0, 0))
    for i, l in enumerate(LEGS):
        b[l] = bone(pos=vec(0, sin(n, 2, 0.35, i * 0.25), 0), rot=vec(sin(n, 2, 1.2, i * 0.25), 0, 0))
    return clip(n, True, b)


def roll():
    n = L["roll"]; b = {}
    b["root"] = bone(rot=vec(5, 0, 0), pos=vec(0, pulse(n, 2, 0.8, 0, 0, 1), 0))
    b["body"] = bone(pos=vec(0, sin(n, 2, 0.4, 0.25), 0))
    b["wall_r"] = bone(rot=vec(lambda t: 360 * t / n, 0, sin(n, 2, 2.5)), pos=vec(sin(n, 2, 0.35, 0.25), 0, 0))
    b["wall_l"] = bone(rot=vec(lambda t: 360 * t / n, 0, sin(n, 2, -2.5)), pos=vec(sin(n, 2, -0.35, 0.25), 0, 0))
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
    return clip(n, True, b)


def ram():
    n = L["ram"]; b = {}
    z = K([(0, 0), (0.3, -5), (0.4, 11), (0.55, 9), (0.8, 0)], ease=[smooth, in_quad, smooth, smooth])
    rx = K([(0, 0), (0.3, -10), (0.4, 14), (0.55, 8), (0.8, 0)])
    b["root"] = bone(pos=vec(0, 0, z), rot=vec(rx, 0, 0))
    b["body"] = bone(scale=lambda t: (1, K([(0, 1), (0.3, 0.86), (0.4, 1.08), (0.55, 1), (0.8, 1)])(t), K([(0, 1), (0.3, 1.06), (0.4, 0.92), (0.55, 1), (0.8, 1)])(t)))
    b["wall_r"] = bone(rot=vec(0, K([(0, 0), (0.3, -20), (0.4, 28), (0.8, 0)]), 0), pos=vec(K([(0, 0), (0.3, 2), (0.4, -1), (0.8, 0)]), 0, 0))
    b["wall_l"] = bone(rot=vec(0, K([(0, 0), (0.3, 20), (0.4, -28), (0.8, 0)]), 0), pos=vec(K([(0, 0), (0.3, -2), (0.4, 1), (0.8, 0)]), 0, 0))
    b["core"] = bone(scale=lambda t: K([(0, 1), (0.3, 1.25), (0.5, 1.35), (0.8, 1)])(t))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.28, -0.8), (0.4, 2.0), (0.6, 0.6), (0.8, 0)]), 0))
    return clip(n, None, b)


WS = 1.5                      # the wheels grow by half when they become a wall
WX, WY, WZ = 0.6, 1.3, 14.0   # wall: wheel centres +-10.6 (two 22.5 wide shields side by side), bottom on the floor, 14 ahead of the drum
DZ = 0.5                      # the left shield sits half a unit further out, so the two never share a plane where they meet


def _w(b, e, rx=0, rz=0, dx=0, dy=0, dz=0, sx=1.0):
    """Both wheels as a wall at blend e (0 = wheels on the drum, 1 = shields), with extra rotation/offset callables."""
    f = lambda v, t: v(t) if callable(v) else v
    for side, g, yaw in (("wall_r", 1, 90), ("wall_l", -1, -90)):
        b[side] = bone(rot=vec(lambda t, g=g: f(rx, t) * g, lambda t, yaw=yaw: yaw * e(t) + (f(rz, t) if False else 0), lambda t, g=g: f(rz, t) * g),
                       pos=vec(lambda t, g=g: g * WX * e(t) + f(dx, t) * g, lambda t, g=g: (WY + (0.5 if g < 0 else 0)) * e(t) + f(dy, t),
                               lambda t, g=g: (WZ + (DZ if g < 0 else 0)) * e(t) + f(dz, t)),
                       scale=lambda t: 1 + (WS - 1) * e(t))


def wall_form():
    n = L["wall_form"]; b = {}
    e = lambda t: out_back(t / 0.55, 1.9) if t < 0.55 else 1.0
    _w(b, e)
    b["root"] = bone(pos=vec(0, K([(0, 0), (0.15, -1.2), (0.45, 0.8), (0.7, 0)]), 0))
    b["body"] = bone(scale=lambda t: (1, K([(0, 1), (0.15, 0.9), (0.45, 1.05), (0.7, 1)])(t), 1))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.15, -0.5), (0.5, 0.3), (0.7, 0)]), 0))
    b["core"] = bone(scale=lambda t: 1 + 0.35 * math.sin(math.pi * min(1, t / 0.8)))
    return clip(n, None, b)


def wall_hold():
    n = L["wall_hold"]; b = {}
    _w(b, lambda t: 1.0, rx=sin(n, 4, 1.0), dx=sin(n, 4, 0.15), dy=sin(n, 3, 0.18, 0.2), dz=sin(n, 4, 0.22, 0.1))
    b["root"] = bone(pos=vec(0, sin(n, 4, 0.18), 0))
    b["core"] = bone(scale=lambda t: 1.18 + 0.15 * math.sin(TAU * 4 * t / n))
    return clip(n, True, b)


def wall_shove():
    n = L["wall_shove"]; b = {}
    thrust = K([(0, 0), (0.22, -2.5), (0.34, 7), (0.5, 5), (0.8, 0)], ease=[smooth, in_quad, smooth, smooth])
    _w(b, lambda t: 1.0, dy=K([(0, 0), (0.22, -0.6), (0.34, 0.4), (0.8, 0)]), dz=thrust)
    b["root"] = bone(pos=vec(0, 0, lambda t: thrust(t) * 0.6), rot=vec(K([(0, 0), (0.22, -8), (0.34, 10), (0.8, 0)]), 0, 0))
    b["core"] = bone(scale=lambda t: 1.2 + 0.5 * math.sin(math.pi * min(1, t / 0.5)))
    for l in LEGS: b[l] = bone(pos=vec(0, K([(0, 0), (0.22, -0.7), (0.34, 0.2), (0.8, 0)]), 0))
    return clip(n, None, b)


def wall_break():
    n = L["wall_break"]; b = {}
    u = lambda t: smooth(t / 0.6)
    _w(b, lambda t: 1 - u(t), rz=lambda t: 25 * math.sin(math.pi * u(t)), dx=lambda t: 3 * math.sin(math.pi * u(t)), dz=lambda t: 3 * math.sin(math.pi * u(t)))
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
    b["core"] = bone(scale=lambda t: K([(0, 1), (0.4, 1.6), (0.5, 0.4), (0.8, 0.6)])(t))
    return clip(n, "hold_on_last_frame", b)


def clips():
    return {"idle": idle(), "roll": roll(), "bounce": bounce(), "ram": ram(), "wall_form": wall_form(), "wall_hold": wall_hold(),
            "wall_shove": wall_shove(), "wall_break": wall_break(), "spin": spin(), "split": split()}
