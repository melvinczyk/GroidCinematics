"""Animation helpers: scalar curves as functions of time, composed into rot/pos/scale channels (core frame, degrees and model units)."""
import math


class Cv:
    """A scalar curve of time that supports + - * with numbers and other curves."""
    def __init__(self, f): self.f = f
    def __call__(self, t): return self.f(t)
    def _o(self, o): return o if callable(o) else (lambda t, o=o: o)
    def __add__(self, o): g = self._o(o); return Cv(lambda t: self.f(t) + g(t))
    __radd__ = __add__
    def __sub__(self, o): g = self._o(o); return Cv(lambda t: self.f(t) - g(t))
    def __rsub__(self, o): g = self._o(o); return Cv(lambda t: g(t) - self.f(t))
    def __mul__(self, o): g = self._o(o); return Cv(lambda t: self.f(t) * g(t))
    __rmul__ = __mul__
    def __neg__(self): return Cv(lambda t: -self.f(t))

TAU = 2 * math.pi


def smooth(u):
    u = max(0.0, min(1.0, u)); return u * u * (3 - 2 * u)


def out_back(u, k=1.7):
    u = max(0.0, min(1.0, u)); return 1 + (k + 1) * (u - 1) ** 3 + k * (u - 1) ** 2


def in_quad(u):
    u = max(0.0, min(1.0, u)); return u * u


def out_quad(u):
    u = max(0.0, min(1.0, u)); return 1 - (1 - u) ** 2


def K(keys, ease=smooth, loop=None):
    """Keyframed scalar curve through [(t, v)...]; each segment eased. `ease` may be a list per segment. loop=period wraps time."""
    def f(t):
        if loop: t = t % loop
        if t <= keys[0][0]: return keys[0][1]
        for i, ((t0, v0), (t1, v1)) in enumerate(zip(keys, keys[1:])):
            if t <= t1:
                e = ease[i] if isinstance(ease, (list, tuple)) else ease
                return v0 + (v1 - v0) * e((t - t0) / (t1 - t0) if t1 > t0 else 1.0)
        return keys[-1][1]
    return Cv(f)


def sin(L, cycles=1, amp=1.0, phase=0.0, off=0.0):
    return Cv(lambda t: off + amp * math.sin(TAU * (cycles * t / L + phase)))


def pulse(L, cycles=1, amp=1.0, phase=0.0, off=0.0, power=2):
    """|sin| style hop: 0 at the ends of each cycle, `amp` at the middle."""
    return Cv(lambda t: off + amp * abs(math.sin(math.pi * (cycles * t / L + phase))) ** power)


def C(v):
    return v if callable(v) else (lambda t, v=v: v)


def vec(x=0, y=0, z=0):
    fx, fy, fz = C(x), C(y), C(z)
    return lambda t: (fx(t), fy(t), fz(t))


def plus(*fs):
    return lambda t: tuple(sum(f(t)[i] for f in fs) for i in range(3))


def bone(rot=None, pos=None, scale=None):
    d = {}
    if rot is not None: d["rot"] = rot if callable(rot) else vec(*rot)
    if pos is not None: d["pos"] = pos if callable(pos) else vec(*pos)
    if scale is not None: d["scale"] = scale if callable(scale) else (lambda t, s=scale: s)
    return d


def clip(length, loop, bones):
    return {"length": length, "loop": loop, "bones": bones}
