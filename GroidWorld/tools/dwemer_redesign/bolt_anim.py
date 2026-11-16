"""Bolt-Thrower clips: a crossbow on piston legs. Anchored clips (aim, fire, reload, scatter, sweep, vent) share one planted base pose."""
from acore import *
import math

LEGS = ("fr", "fl", "br", "bl")
PH = {"br": 0.0, "fr": 0.25, "bl": 0.5, "fl": 0.75}
SX = {"fr": 1, "fl": -1, "br": 1, "bl": -1}


def legs(b, fn):
    for n in LEGS:
        r, s = fn(n)
        b["leg_" + n] = r; b["shin_" + n] = s


def stand(n, t=None):
    pass


def idle():
    n = 3.0; b = {}
    b["body"] = bone(pos=vec(0, sin(n, 2, 0.35), 0), rot=vec(sin(n, 1, 0.8), 0, sin(n, 1, 0.6, 0.25)))
    b["swivel"] = bone(rot=vec(0, K([(0, 0), (0.7, 0), (1.0, 14), (1.9, 14), (2.2, -10), (2.8, -10), (3.0, 0)]), 0))
    b["ballista"] = bone(rot=vec(K([(0, 0), (0.9, 0), (1.2, -3), (1.9, -3), (2.2, 2), (3.0, 0)]), 0, 0))
    b["sight"] = bone(rot=vec(sin(n, 2, 4), 0, 0), scale=lambda t: 1 + 0.08 * math.sin(TAU * 2 * t / n))
    b["prod_r"] = bone(rot=vec(0, sin(n, 2, 1.5), 0)); b["prod_l"] = bone(rot=vec(0, sin(n, 2, -1.5), 0))
    b["gear_r"] = bone(rot=vec(K([(0, 0), (1.2, 0), (1.5, 45), (3.0, 45)], loop=None), 0, 0)); b["gear_l"] = bone(rot=vec(K([(0, 0), (1.2, 0), (1.5, -45), (3.0, -45)]), 0, 0))
    b["crank"] = bone(rot=vec(K([(0, 0), (1.2, 0), (1.5, 90), (3.0, 90)]), 0, 0))
    b["bolt"] = bone(pos=vec(0, 0, sin(n, 2, 0.25)))
    b["shield"] = bone(rot=vec(sin(n, 2, 2, 0.25), 0, 0))
    legs(b, lambda l: (bone(rot=vec(sin(n, 2, 1.5, PH[l]), 0, 0)), bone(rot=vec(sin(n, 2, 2.5, PH[l] + 0.2), 0, 0))))
    return clip(n, True, b)


def walk():
    n = 0.6667; b = {}
    b["body"] = bone(pos=vec(0, pulse(n, 2, 0.9, 0.12, -0.4, 1), 0), rot=vec(sin(n, 2, 1.5), 0, sin(n, 1, 3)))
    b["swivel"] = bone(rot=vec(0, sin(n, 1, 6), 0))
    b["ballista"] = bone(rot=vec(sin(n, 2, 1.8, 0.25), 0, sin(n, 1, 1.5, 0.25)))
    b["prod_r"] = bone(rot=vec(0, sin(n, 2, 3, 0.1), 0)); b["prod_l"] = bone(rot=vec(0, sin(n, 2, -3, 0.1), 0))
    b["sight"] = bone(rot=vec(sin(n, 2, 5, 0.25), 0, 0))
    b["bolt"] = bone(pos=vec(0, 0, sin(n, 2, 0.35, 0.3)))
    b["gear_r"] = bone(rot=vec(lambda t: 360 * t / n, 0, 0)); b["gear_l"] = bone(rot=vec(lambda t: -360 * t / n, 0, 0))
    legs(b, lambda l: (bone(rot=vec(lambda t, l=l: 22 * math.cos(TAU * (t / n + PH[l])), 0, 0), pos=vec(0, lambda t, l=l: 0, 0)),
                       bone(rot=vec(lambda t, l=l: 34 * max(0, math.sin(TAU * (t / n + PH[l]))) ** 0.7, 0, 0))))
    return clip(n, True, b)


def anchored(b, k=1.0, t=None):
    """The planted base pose, k from 0 (standing) to 1 (planted): body sinks, legs splay wide and brace, turret lifts."""
    b["body"] = bone(pos=vec(0, -4.2 * k, 0))
    for l in LEGS:
        s = SX[l]
        b["leg_" + l] = bone(rot=vec(0, 0, s * 9 * k)); b["shin_" + l] = bone(rot=vec(0, 0, s * 12 * k))


def _mix(base, extra):
    for k, v in extra.items():
        if k in base:
            a, c = base[k], v
            m = {}
            for ch in set(a) | set(c):
                if ch in a and ch in c:
                    if ch == "scale":
                        m[ch] = (lambda fa, fc: (lambda t: tuple(x * y for x, y in zip(_t3(fa(t)), _t3(fc(t))))))(a[ch], c[ch])
                    else:
                        m[ch] = plus(a[ch], c[ch])
                else:
                    m[ch] = a.get(ch) or c.get(ch)
            base[k] = m
        else:
            base[k] = v
    return base


def _t3(v):
    return (v, v, v) if not isinstance(v, tuple) else v


def aim():
    n = 1.0; b = {}
    anchored(b)
    _mix(b, {"swivel": bone(rot=vec(0, sin(n, 1, 2.5), 0)), "ballista": bone(rot=vec(sin(n, 2, 0.9), 0, 0), pos=vec(0, 0, sin(n, 2, 0.2))),
             "prod_r": bone(rot=vec(0, 11 + sin(n, 2, 0.8), 0)), "prod_l": bone(rot=vec(0, -11 - sin(n, 2, 0.8), 0)),
             "sight": bone(rot=vec(sin(n, 1, 3), 0, 0), scale=lambda t: 1.12 + 0.1 * math.sin(TAU * 3 * t / n)), "shield": bone(rot=vec(-6, 0, 0))})
    return clip(n, True, b)


def fire():
    n = 0.6; b = {}
    anchored(b)
    rec = K([(0, 0), (0.06, 2), (0.14, -4.5), (0.3, 1.2), (0.6, 0)], ease=[in_quad, out_quad, smooth, smooth])
    snap = K([(0, 11), (0.05, -12), (0.12, 7), (0.2, -3), (0.32, 1), (0.6, 0)])
    _mix(b, {"ballista": bone(pos=vec(0, 0, rec), rot=vec(K([(0, 0), (0.06, 1), (0.14, 5), (0.35, -1), (0.6, 0)]), 0, 0)),
             "prod_r": bone(rot=vec(0, snap, 0)), "prod_l": bone(rot=vec(0, lambda t: -snap(t), 0)),
             "bolt": bone(pos=vec(0, 0, K([(0, 0), (0.05, 0), (0.22, 46)], ease=in_quad)), scale=lambda t: 1 if t < 0.2 else 0.01),
             "body": bone(pos=vec(0, K([(0, 0), (0.06, 0.4), (0.14, -1.0), (0.4, 0)]), K([(0, 0), (0.14, -1.2), (0.6, 0)]))),
             "sight": bone(scale=lambda t: 1 + 0.5 * (1 - smooth(t / 0.4)))})
    return clip(n, "hold_on_last_frame", b)


def reload():
    n = 1.2; b = {}
    anchored(b)
    draw = K([(0, 0), (0.15, 0), (0.85, 11), (0.95, 12), (1.05, 8), (1.2, 11)], ease=[smooth, smooth, smooth, smooth, smooth])
    _mix(b, {"gear_r": bone(rot=vec(lambda t: -540 * smooth((t - 0.1) / 0.85), 0, 0)), "gear_l": bone(rot=vec(lambda t: 540 * smooth((t - 0.1) / 0.85), 0, 0)),
             "crank": bone(rot=vec(lambda t: -720 * smooth((t - 0.1) / 0.85), 0, 0)),
             "prod_r": bone(rot=vec(0, draw)), "prod_l": bone(rot=vec(0, lambda t: -draw(t))),
             "bolt": bone(pos=vec(0, 0, K([(0, -26), (0.3, -26), (0.8, 0), (0.92, -1.2), (1.2, 0)])), scale=lambda t: 0.01 if t < 0.28 else 1),
             "ballista": bone(rot=vec(K([(0, 0), (0.3, -2), (0.8, 1.5), (1.2, 0)]), 0, 0)),
             "body": bone(pos=vec(0, K([(0, 0), (0.1, -0.3), (0.9, 0.3), (1.2, 0)]), 0)),
             "sight": bone(scale=lambda t: 0.9 + 0.3 * smooth((t - 0.8) / 0.3))})
    return clip(n, None, b)


def anchor_down():
    n = 0.8; b = {}
    k = lambda t: out_back(t / 0.6, 1.6)
    b["body"] = bone(pos=vec(0, lambda t: -4.2 * k(t) - 1.2 * math.sin(math.pi * min(1, t / 0.4)), 0))
    for l in LEGS:
        s = SX[l]
        b["leg_" + l] = bone(rot=vec(lambda t: -10 * math.sin(math.pi * min(1, t / 0.5)), 0, lambda t, s=s: s * 9 * k(t)))
        b["shin_" + l] = bone(rot=vec(0, 0, lambda t, s=s: s * 12 * k(t)))
    b["ballista"] = bone(rot=vec(K([(0, 0), (0.3, -3), (0.8, 0)]), 0, 0)); b["prod_r"] = bone(rot=vec(0, K([(0, 0), (0.5, 12), (0.8, 11)])))
    b["prod_l"] = bone(rot=vec(0, K([(0, 0), (0.5, -12), (0.8, -11)])))
    b["sight"] = bone(scale=lambda t: 1 + 0.4 * math.sin(math.pi * min(1, t / 0.6)))
    return clip(n, None, b)


def anchor_up():
    n = 0.6; b = {}
    k = lambda t: 1 - smooth(t / 0.45)
    b["body"] = bone(pos=vec(0, lambda t: -4.2 * k(t) + 0.8 * math.sin(math.pi * min(1, t / 0.5)), 0))
    for l in LEGS:
        s = SX[l]
        b["leg_" + l] = bone(rot=vec(0, 0, lambda t, s=s: s * 9 * k(t))); b["shin_" + l] = bone(rot=vec(0, 0, lambda t, s=s: s * 12 * k(t)))
    b["prod_r"] = bone(rot=vec(0, lambda t: 11 * k(t))); b["prod_l"] = bone(rot=vec(0, lambda t: -11 * k(t)))
    return clip(n, None, b)


def scatter():
    n = 0.9; b = {}
    anchored(b)
    _mix(b, {"swivel": bone(rot=vec(0, K([(0, 0), (0.15, -30), (0.5, 30), (0.9, 0)]), 0)), "ballista": bone(rot=vec(K([(0, 0), (0.2, -8), (0.3, 6), (0.9, 0)]), 0, 0), pos=vec(0, 0, sin(n, 4, 0.9))),
             "prod_r": bone(rot=vec(0, sin(n, 4, 9, 0.1, 5))), "prod_l": bone(rot=vec(0, sin(n, 4, -9, 0.1, -5))),
             "body": bone(pos=vec(0, sin(n, 4, 0.5), 0)), "sight": bone(scale=lambda t: 1.3)})
    return clip(n, None, b)


def sweep():
    n = 1.6; b = {}
    anchored(b)
    _mix(b, {"swivel": bone(rot=vec(0, K([(0, 0), (0.25, -55), (1.35, 55), (1.6, 0)]), 0)), "ballista": bone(rot=vec(K([(0, 0), (0.25, -4), (1.4, -4), (1.6, 0)]), 0, 0)),
             "prod_r": bone(rot=vec(0, 11)), "prod_l": bone(rot=vec(0, -11)), "sight": bone(scale=lambda t: 1.35 + 0.2 * math.sin(TAU * 6 * t / n)),
             "body": bone(rot=vec(0, 0, sin(n, 1, 1.2)))})
    return clip(n, None, b)


def vent():
    n = 1.5; b = {}
    anchored(b)
    shake = lambda t: math.sin(TAU * 11 * t) * (math.sin(math.pi * t / n) ** 0.7)
    _mix(b, {"body": bone(pos=vec(lambda t: 0.5 * shake(t), 0, 0), rot=vec(0, 0, lambda t: 2.5 * shake(t))), "ballista": bone(rot=vec(lambda t: -5 * math.sin(math.pi * t / n), 0, 0)),
             "prod_r": bone(rot=vec(0, lambda t: 11 + 8 * math.sin(math.pi * t / n))), "prod_l": bone(rot=vec(0, lambda t: -11 - 8 * math.sin(math.pi * t / n))),
             "shield": bone(rot=vec(lambda t: -30 * math.sin(math.pi * min(1, t / 0.5)), 0, 0)), "sight": bone(scale=lambda t: 1 + 0.6 * math.sin(math.pi * t / n))})
    return clip(n, None, b)


def death():
    n = 1.6; b = {}
    d = lambda t: smooth(t / 1.1)
    b["body"] = bone(pos=vec(0, lambda t: -5.5 * d(t), 0), rot=vec(lambda t: 8 * out_back(t / 0.9, 1.4), 0, lambda t: 9 * d(t)))
    for l in LEGS:
        s = SX[l]
        b["leg_" + l] = bone(rot=vec(lambda t, l=l: (14 if l[0] == "f" else -14) * d(t), 0, lambda t, s=s: s * 24 * d(t)))
        b["shin_" + l] = bone(rot=vec(lambda t: -20 * d(t), 0, lambda t, s=s: s * 22 * d(t)))
    b["swivel"] = bone(rot=vec(0, lambda t: 40 * d(t), 0)); b["ballista"] = bone(rot=vec(lambda t: 26 * out_back(t / 0.8, 1.6), 0, lambda t: -14 * d(t)))
    b["prod_r"] = bone(rot=vec(0, lambda t: -22 * d(t))); b["prod_l"] = bone(rot=vec(0, lambda t: 40 * d(t)))
    b["bolt"] = bone(pos=vec(0, lambda t: 0, lambda t: -10 * d(t)))
    b["sight"] = bone(scale=lambda t: 1 - 0.95 * smooth((t - 0.5) / 0.6))
    return clip(n, "hold_on_last_frame", b)


def clips():
    return {"idle": idle(), "walk": walk(), "aim": aim(), "fire": fire(), "reload": reload(), "anchor_down": anchor_down(), "anchor_up": anchor_up(),
            "scatter": scatter(), "sweep": sweep(), "vent": vent(), "death": death()}
