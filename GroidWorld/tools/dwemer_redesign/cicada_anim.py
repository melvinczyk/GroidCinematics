"""Bronze Cicada clips: spawn, idle, attack, sing, death. A hovering song-engine: wings buzz, drums beat, pipes ripple, the cog turns."""
from acore import *
import math

SIDES = (("r", 1), ("l", -1))


def base_hover(b, n, buzz=14, cyc=8, bob=0.9, wag=6):
    b["body"] = bone(pos=vec(0, sin(n, 2, bob), sin(n, 1, 0.5, 0.25)), rot=vec(sin(n, 2, 2.2, 0.25), sin(n, 1, 3), sin(n, 2, 2.5)))
    for s, k in SIDES:
        b["wing_" + s] = bone(rot=vec(sin(n, cyc // 2, 5, 0.25), sin(n, cyc, 7, 0.1) * k, sin(n, cyc, buzz) * k + 4 * k))
        b["ant_" + s] = bone(rot=vec(sin(n, 3, wag), 0, sin(n, 2, wag * 0.8, 0.3 * (1 if s == "r" else 2)) * k))
        b["eye_" + s] = bone(scale=lambda t: 1 + 0.06 * math.sin(TAU * 2 * t / n))
    b["cog"] = bone(rot=vec(0, lambda t: 180 * t / n, 0))
    return b


def idle():
    n = 2.0; b = base_hover(n=n, b={}, buzz=13, cyc=10)
    b["tail"] = bone(rot=vec(sin(n, 1, 4, 0.2), sin(n, 1, 3, 0.45), 0))
    b["horn"] = bone(rot=vec(sin(n, 2, 3, 0.4), 0, 0))
    for s, k in SIDES:
        b["drum_" + s] = bone(scale=lambda t: (1, 1 + 0.07 * math.sin(TAU * 2 * t / n), 1 + 0.07 * math.sin(TAU * 2 * t / n)))
        b["pipes_" + s] = bone(rot=vec(0, 0, sin(n, 2, 3 * k, 0.15)), pos=vec(0, sin(n, 2, 0.3, 0.2 if s == "r" else 0.7), 0))
        b["arm_" + s] = bone(rot=vec(K([(0, 0), (0.4, 0), (0.55, -22), (0.7, 0), (1.0, 0), (1.15, -22), (1.3, 0), (2.0, 0)]) if s == "r" else sin(n, 1, 3, 0.3), 0, 0))
        b["fore_" + s] = bone(rot=vec(sin(n, 2, 6, 0.2 if s == "r" else 0.6), 0, 0))
    b["head"] = bone(rot=vec(K([(0, 0), (0.8, 0), (1.0, 14), (1.5, 14), (1.7, 0), (2.0, 0)]), K([(0, 0), (0.8, 0), (1.0, -16), (1.5, -16), (1.7, 0), (2.0, 0)]), 0))
    b["jaw"] = bone(rot=vec(K([(0, 0), (1.1, 0), (1.15, 18), (1.25, 0), (1.35, 16), (1.45, 0), (2.0, 0)]), 0, 0))
    return clip(n, True, b)


def attack():
    n = 1.0; b = base_hover(n=n, b={}, buzz=24, cyc=14, bob=0.4)
    lunge = K([(0, 0), (0.25, -3), (0.42, 5.5), (0.6, 4), (1.0, 0)], ease=[smooth, in_quad, smooth, smooth])
    b["body"] = bone(pos=vec(0, sin(n, 2, 0.5), lunge), rot=vec(K([(0, 0), (0.25, -14), (0.42, 22), (0.6, 12), (1.0, 0)]), 0, sin(n, 2, 2)))
    for s, k in SIDES:
        b["arm_" + s] = bone(rot=vec(K([(0, 0), (0.25, 38), (0.42, -80), (0.6, -55), (1.0, 0)]), 0, 0))
        b["fore_" + s] = bone(rot=vec(K([(0, 0), (0.25, 30), (0.42, -40), (0.6, -20), (1.0, 0)]), 0, 0))
    b["jaw"] = bone(rot=vec(K([(0, 0), (0.25, 30), (0.42, -6), (0.6, 24), (1.0, 0)]), 0, 0))
    b["tail"] = bone(rot=vec(K([(0, 0), (0.25, 18), (0.42, -22), (1.0, 0)]), 0, 0))
    b["head"] = bone(rot=vec(K([(0, 0), (0.25, -12), (0.42, 18), (1.0, 0)]), 0, 0))
    return clip(n, True, b)


def sing():
    n = 1.6; b = base_hover(n=n, b={}, buzz=26, cyc=16, bob=1.2, wag=10)
    beat = lambda t: 0.5 + 0.5 * math.sin(TAU * 5 * t / n)
    b["body"] = bone(pos=vec(0, sin(n, 2, 1.4), 0), rot=vec(sin(n, 2, 3, 0.25), 0, sin(n, 1, 4)))
    b["head"] = bone(rot=vec(-12 + 0 * sin(n, 1), sin(n, 2, 8), 0))
    b["tail"] = bone(rot=vec(sin(n, 5, 2.5), 0, 0), scale=lambda t: 1 + 0.09 * beat(t))
    b["horn"] = bone(scale=lambda t: (1 + 0.35 * beat(t), 1 + 0.35 * beat(t), 1 + 0.2 * beat(t)), pos=vec(0, 0, lambda t: -1.2 * beat(t)))
    for s, k in SIDES:
        b["drum_" + s] = bone(scale=lambda t: (1 + 0.4 * beat(t), 1 + 0.3 * beat(t), 1 + 0.3 * beat(t)))
        b["pipes_" + s] = bone(pos=vec(0, lambda t, s=s: 1.8 * (0.5 + 0.5 * math.sin(TAU * (4 * t / n + (0 if s == "r" else 0.5)))), 0), rot=vec(0, 0, sin(n, 4, 5 * k)))
        b["arm_" + s] = bone(rot=vec(-35, 0, 22 * k + sin(n, 5, 4 * k)))
        b["fore_" + s] = bone(rot=vec(sin(n, 5, 14), 0, 0))
        b["eye_" + s] = bone(scale=lambda t: 1.15 + 0.25 * beat(t))
        b["ant_" + s] = bone(rot=vec(sin(n, 5, 10), 0, sin(n, 5, 14 * k)))
    b["jaw"] = bone(rot=vec(lambda t: 16 * beat(t), 0, 0))
    b["cog"] = bone(rot=vec(0, lambda t: 540 * t / n, 0))
    return clip(n, True, b)


def spawn():
    n = 0.75; b = base_hover(n=n, b={}, buzz=0, cyc=2, bob=0)
    u = lambda t: smooth(t / 0.55)
    b["root"] = bone(scale=lambda t: 0.25 + 0.75 * out_back(t / 0.6, 1.9), pos=vec(0, lambda t: -3 * (1 - u(t)), 0))
    for s, k in SIDES:
        b["wing_" + s] = bone(rot=vec(0, lambda t, k=k: 20 * (1 - u(t)) * k, lambda t, k=k: k * (80 * (1 - u(t)) + 22 * math.sin(TAU * 7 * t) * u(t))))
        b["arm_" + s] = bone(rot=vec(lambda t: 60 * (1 - u(t)), 0, 0))
        b["fore_" + s] = bone(rot=vec(lambda t: 70 * (1 - u(t)), 0, 0))
        b["eye_" + s] = bone(scale=lambda t: 0.2 + 1.2 * out_back(t / 0.5, 2.0))
    b["cog"] = bone(rot=vec(0, lambda t: 540 * smooth(t / 0.7), 0))
    b["tail"] = bone(rot=vec(lambda t: -30 * (1 - u(t)), 0, 0))
    b["body"] = bone(rot=vec(lambda t: -15 * (1 - u(t)), 0, 0))
    return clip(n, None, b)


def death():
    n = 1.3; b = {}
    d = lambda t: smooth(t / 1.0)
    b["root"] = bone(pos=vec(lambda t: 1.5 * d(t), lambda t: -4.5 * in_quad(t / 1.05), 0), rot=vec(lambda t: 25 * d(t), lambda t: 200 * d(t), lambda t: 70 * out_quad(t / 1.0)))
    for s, k in SIDES:
        b["wing_" + s] = bone(rot=vec(0, 0, lambda t, k=k: k * (40 * math.sin(TAU * 8 * t) * (1 - d(t)) + 62 * d(t))))
        b["arm_" + s] = bone(rot=vec(lambda t: 40 * d(t), 0, lambda t, k=k: 30 * k * d(t)))
        b["fore_" + s] = bone(rot=vec(lambda t: 60 * d(t), 0, 0))
        b["eye_" + s] = bone(scale=lambda t: 1 - 0.95 * smooth((t - 0.5) / 0.5))
        b["ant_" + s] = bone(rot=vec(lambda t: 40 * d(t), 0, 0))
        b["pipes_" + s] = bone(rot=vec(0, 0, lambda t, k=k: 14 * k * d(t)))
    b["tail"] = bone(rot=vec(lambda t: -34 * d(t), 0, 0)); b["head"] = bone(rot=vec(lambda t: 28 * d(t), 0, 0))
    b["cog"] = bone(rot=vec(0, lambda t: 400 * (1 - (1 - d(t)) ** 2), 0))
    b["jaw"] = bone(rot=vec(lambda t: 30 * d(t), 0, 0))
    return clip(n, "hold_on_last_frame", b)


def clips():
    return {"spawn": spawn(), "idle": idle(), "attack": attack(), "sing": sing(), "death": death()}
