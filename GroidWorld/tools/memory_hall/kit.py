"""Shared toolkit for the handcrafted arenas: solid-minus-interior builds, stairs, and a ceiling smoother that turns stepped vault ceilings into slopes."""
import math, os
from canvas import Canvas

OUT = os.path.join(os.path.dirname(__file__), '../../src/main/resources/data/groidcinematics/structures/memory/arena')
cos, sin, hyp, pi, sqrt = math.cos, math.sin, math.hypot, math.pi, math.sqrt
DIRS = {'east': (1, 0), 'west': (-1, 0), 'south': (0, 1), 'north': (0, -1)}


def stair(mat, facing, half='bottom'):
    return f'{mat}_stairs[facing={facing},half={half}]'


def slab(mat, t='bottom'):
    return f'{mat}_slab[type={t}]'


def build(c, mat, inside):
    """Solid everywhere in mat(x,y,z), the interior cut out; returns the set of interior cells."""
    cells = set()
    for x in range(c.X):
        for y in range(c.Y):
            for z in range(c.Z):
                if inside(x, y, z):
                    cells.add((x, y, z)); c.put(x, y, z, None)
                else:
                    c.put(x, y, z, mat(x, y, z))
    return cells


def solid(c, x, y, z):
    s = c.get(x, y, z)
    return s is not None and s != 'air' and 'stairs' not in s and 'slab' not in s


def smooth(c, cells, mat, y_min):
    """Where the ceiling steps up one block, put an upside-down stair in the step so the underside runs at 45 degrees."""
    for (x, y, z) in sorted(cells):
        if y < y_min or c.get(x, y, z) is not None or not solid(c, x, y + 1, z): continue
        for f, (dx, dz) in DIRS.items():
            lo = (x - dx, y, z - dz)                              # the lower ceiling lies behind the step, the higher one ahead
            hi = (x + dx, y, z + dz)
            if solid(c, *lo) and (x + dx, y, z + dz) in cells and c.get(*hi) is None and not solid(c, *hi):
                c.put(x, y, z, stair(mat, {'east': 'west', 'west': 'east', 'south': 'north', 'north': 'south'}[f], 'top'))
                break


def finish(name, c, player, boss, F, clear=3):
    for (x, z) in (player, boss):                                  # nothing stands on the two spots
        for dx in range(-clear, clear + 1):
            for dz in range(-clear, clear + 1):
                if dx * dx + dz * dz <= clear * clear + 1:
                    for y in range(F, F + 8):
                        if c.get(x + dx, y, z + dz) is not None: c.put(x + dx, y, z + dz, None)
    c.save(os.path.join(OUT, name + '.nbt'))
    print('  %s: size %s player %s boss %s' % (name, [c.X, c.Y, c.Z], list(player), list(boss)))


def ring_pts(cx, cz, r, n, off=0.0):
    return [(cx + r * cos(off + 2 * pi * i / n), cz + r * sin(off + 2 * pi * i / n)) for i in range(n)]


def out_facing(dx, dz):
    return ('east' if dx > 0 else 'west') if abs(dx) >= abs(dz) else ('south' if dz > 0 else 'north')


def pillar(c, x, z, r, y0, y1, st):
    c.cyl(x, y0, z, r, y1, st)
