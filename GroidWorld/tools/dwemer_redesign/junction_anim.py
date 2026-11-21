"""Pressure Junction clips: idle, build (pressure rises), blow (jets), stall (spent), death."""
from acore import *
import math

SIDES = (("r", 1), ("l", -1))


def idle():
    n = 4.0; b = {}
    b["boiler"] = bone(pos=vec(sin(n, 7, 0.05), sin(n, 2, 0.25), sin(n, 5, 0.05)), scale=lambda t: (1, 1 + 0.012 * math.sin(TAU * 2 * t / n), 1))
    b["stack"] = bone(scale=lambda t: (1, 1 + 0.05 * math.sin(TAU * 2 * t / n), 1), rot=vec(sin(n, 2, 1.5, 0.2), 0, sin(n, 1, 1.5)))
    b["fire"] = bone(scale=lambda t: (1, 1 + 0.18 * math.sin(TAU * 5 * t / n) + 0.08 * math.sin(TAU * 13 * t / n), 1))
    b["needle"] = bone(rot=vec(0, 0, K([(0, -18), (1.0, -10), (2.1, -24), (3.0, -6), (4.0, -18)])))
    for s, k in SIDES:
        b["main_" + s] = bone(rot=vec(0, 0, sin(n, 2, 1.2 * k, 0.3)), pos=vec(sin(n, 2, 0.15 * k), 0, 0))
        b["wheel_" + s] = bone(rot=vec(K([(0, 0), (1.5, 0), (1.9, 90 * k), (4.0, 90 * k)]), 0, 0))
    return clip(n, True, b)


def build():
    n = 1.0; b = {}
    u = lambda t: smooth(t / 0.9)
    shake = lambda f, a: Cv(lambda t: a * math.sin(TAU * f * t / n))
    b["boiler"] = bone(pos=vec(lambda t: (0.12 + 0.4 * u(t)) * math.sin(TAU * 9 * t / n), shake(2, 0.2), lambda t: (0.1 + 0.3 * u(t)) * math.sin(TAU * 11 * t / n + 1)),
                       scale=lambda t: (1 + 0.012 * u(t), 1 + 0.03 * u(t) + 0.012 * math.sin(TAU * 6 * t / n), 1 + 0.012 * u(t)))
    b["stack"] = bone(scale=lambda t: (1 + 0.1 * u(t), 1 + 0.25 * u(t), 1 + 0.1 * u(t)), rot=vec(shake(7, 2), 0, shake(5, 2)))
    b["fire"] = bone(scale=lambda t: (1, 1.1 + 0.6 * u(t) + 0.15 * math.sin(TAU * 8 * t / n), 1))
    b["needle"] = bone(rot=vec(0, 0, lambda t: -25 + 85 * u(t) + 4 * math.sin(TAU * 12 * t / n) * u(t)))
    for s, k in SIDES:
        b["main_" + s] = bone(rot=vec(0, 0, lambda t, k=k: k * (-2 + 5 * math.sin(TAU * 9 * t / n) * u(t))), pos=vec(lambda t, k=k: k * 0.3 * u(t), 0, 0))
        b["wheel_" + s] = bone(rot=vec(lambda t, k=k: k * 360 * t / n, 0, 0))
    return clip(n, True, b)


def blow():
    n = 0.5; b = {}
    b["boiler"] = bone(pos=vec(sin(n, 12, 0.5), sin(n, 9, 0.35), sin(n, 14, 0.4, 0.2)), scale=lambda t: (1 + 0.012 * math.sin(TAU * 8 * t / n), 1.035, 1 + 0.012 * math.sin(TAU * 8 * t / n)))
    b["stack"] = bone(scale=lambda t: (1.15, 1.4, 1.15), rot=vec(sin(n, 10, 4), 0, sin(n, 8, 5)))
    b["fire"] = bone(scale=lambda t: (1, 1.9 + 0.3 * math.sin(TAU * 12 * t / n), 1))
    b["needle"] = bone(rot=vec(0, 0, lambda t: 62 + 5 * math.sin(TAU * 20 * t / n)))
    for s, k in SIDES:
        b["main_" + s] = bone(rot=vec(0, 0, lambda t, k=k: k * (3 + 8 * math.sin(TAU * 12 * t / n))), pos=vec(lambda t, k=k: k * (0.5 + 0.5 * math.sin(TAU * 16 * t / n)), 0, 0), scale=lambda t: (1.12, 1.12, 1.12))
        b["wheel_" + s] = bone(rot=vec(lambda t, k=k: k * 1440 * t / n, 0, 0))
    return clip(n, True, b)


def stall():
    n = 2.0; b = {}
    b["boiler"] = bone(pos=vec(0, -0.9 + 0 * sin(n, 1), 0), rot=vec(sin(n, 1, 0.8, 0.25), 0, sin(n, 1, 1.6)))
    b["stack"] = bone(scale=lambda t: (1, 1 + 0.35 * max(0, math.sin(TAU * 2 * t / n)) ** 3, 1), rot=vec(0, 0, 6 + sin(n, 2, 2)))
    b["fire"] = bone(scale=lambda t: (1, 0.35 + 0.12 * math.sin(TAU * 3 * t / n), 1))
    b["needle"] = bone(rot=vec(0, 0, lambda t: -52 + 3 * math.sin(TAU * 2 * t / n)))
    for s, k in SIDES:
        b["main_" + s] = bone(rot=vec(0, 0, -7 * k + 0), pos=vec(0, -0.6, 0))
        b["wheel_" + s] = bone(rot=vec(lambda t, k=k: k * (-40 + 3 * math.sin(TAU * 2 * t / n)), 0, 0))
    return clip(n, True, b)


def death():
    n = 1.4; b = {}
    d = lambda t: smooth(t / 1.0)
    b["boiler"] = bone(pos=vec(lambda t: 0.5 * math.sin(TAU * 14 * t) * (1 - d(t)), lambda t: -2.2 * d(t) + 1.4 * math.sin(math.pi * min(1, t / 0.3)), 0), rot=vec(0, 0, lambda t: 12 * out_back(t / 0.9, 1.5)),
                       scale=lambda t: (1 + 0.1 * math.sin(math.pi * min(1, t / 0.3)), 1 - 0.08 * d(t), 1 + 0.1 * math.sin(math.pi * min(1, t / 0.3))))
    b["stack"] = bone(rot=vec(lambda t: 14 * d(t), 0, lambda t: -34 * out_back(t / 0.8, 1.7)), pos=vec(0, lambda t: -2.5 * d(t), 0))
    b["fire"] = bone(scale=lambda t: (1, max(0.01, 1.6 - 1.6 * smooth(t / 0.6)), 1))
    b["needle"] = bone(rot=vec(0, 0, lambda t: 62 - 130 * out_back(t / 0.5, 1.4)))
    for s, k in SIDES:
        b["main_" + s] = bone(rot=vec(0, 0, lambda t, k=k: -18 * k * d(t)), pos=vec(lambda t, k=k: 2.5 * k * d(t), lambda t: -3 * in_quad(t / 1.0), 0))
        b["wheel_" + s] = bone(rot=vec(lambda t, k=k: k * 180 * (1 - (1 - d(t)) ** 2), 0, 0))
    return clip(n, "hold_on_last_frame", b)


def clips():
    return {"idle": idle(), "build": build(), "blow": blow(), "stall": stall(), "death": death()}
