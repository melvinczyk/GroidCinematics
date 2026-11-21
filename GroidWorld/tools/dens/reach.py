"""Can each den's beast get out of its den and back in? Walks the beast's real body (its hitbox, from its entity registration) through the
den template from the resident spot to the template's edge (the open land round it).

  python tools/dens/reach.py [den ...]

A body fits a spot when no solid block is inside its box; it stands on a solid block (or water, for a swimmer) under its footprint; flyers
need no floor. Steps: one block sideways, up 1, down 3. Blocks a beast walks through without breaking: plants, carpets, snow layers, vines,
lichen, skulls, water (swimmers). A den passes when the edge is reached from the resident's spot (then the way home is the same path back).
"""
import json, math, os, sys
from collections import deque
import numpy as np
from mcstructure_mcp.structure import Structure

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'src', 'main', 'resources', 'data', 'groidcinematics')
# body width, height (entity registrations); swim / fly
BODY = {'m3h_plesioth': (13.3, 10.5, 'swim'), 'm3h_nargacuga': (8.0, 8.8, ''), 'm3h_zamtrios': (8.8, 8.8, 'swim'), 'm3h_rhenokaika': (8.8, 7.9, ''),
        'm3h_basarios': (9.8, 5.2, ''), 'm3h_tetsucabra': (9.5, 5.2, ''), 'mhef_anjanath': (3.3, 7.0, ''), 'um_jyuratodus': (3.5, 5.2, 'swim'),
        'um_great_jagras': (3.3, 4.0, ''), 'um_zinogre': (3.7, 4.4, ''), 'um_great_girros': (2.8, 3.9, ''), 'leivekilth': (5.5, 7.0, ''),
        'skrythe': (3.5, 5.0, 'fly'), 'm3h_barioth': (8.4, 5.2, ''), 'm3h_arzuros': (4.9, 4.4, ''), 'mhef_rathalos': (4.0, 4.9, 'fly'),
        'um_barroth': (3.3, 5.1, ''), 'm3h_uragaan': (10.5, 10.5, ''), 'antarchy_nightmare': (3.2, 3.8, 'fly'), 'kinghog': (5.0, 7.5, ''), 'kotm_kinghog': (5.0, 7.5, ''), 'kotm_nostarion': (4.0, 5.0, 'fly'),
        'nostarion': (4.0, 5.0, 'fly'),
        'm3h_blangonga': (8.75, 4.4, ''), 'm3h_khezu': (8.75, 6.1, ''), 'm3h_deep_sea_somnacanth': (10.5, 7.9, 'swim'), 'm3h_bulldrome': (3.5, 3.5, ''),
        'm3h_popo': (5.25, 5.25, ''), 'um_jade_barroth': (3.3, 5.1, ''), 'um_stygian_zinogre': (3.7, 4.4, ''),
        'antarchy_hercules_beetle': (3.0, 4.0, ''), 'antarchy_mantis': (3.125, 2.5, ''), 'antarchy_basilisk': (3.0, 3.5, ''), 'antarchy_spit_bug': (2.5, 3.0, ''),
        'antarchy_stratoshark': (2.4, 0.9, 'fly'), 'antarchy_emperor_scorpion': (6.0, 3.0, ''), 'rakoth': (3.5, 4.0, ''), 'antarchy_springbug': (3.0, 6.0, ''),
        'rhyza': (2.0, 3.0, ''), 'antarchy_manticore': (1.95, 2.75, '')}
SOFT = ('air', 'grass', 'fern', 'dead_bush', 'carpet', 'snow[', 'vine', 'lichen', 'skull', 'flower', 'roots', 'bush', 'daisy', 'dandelion',
        'mushroom', 'lily_pad', 'kelp', 'seagrass', 'pickle', 'chorus_flower', 'end_rod', 'cave_vines', 'hanging_roots', 'amethyst_bud',
        'amethyst_cluster', 'fungus', 'weeping_vines', 'pointed_dripstone', 'light')


def grids(s):
    X, Y, Z = s.size
    solid = np.zeros((X, Y, Z), np.int32); water = np.zeros((X, Y, Z), bool)
    for (x, y, z), st in s.blocks.items():
        k = st.split(':')[-1]
        if k.startswith('water') or k.startswith('kelp') or k.startswith('seagrass') or 'stained_glass' in k and 'blue' in k: water[x, y, z] = True; continue
        if k.startswith('lava') or k.startswith('orange_concrete'): solid[x, y, z] = 1; continue       # never walks in lava
        if not any(k.startswith(p) or p in k for p in SOFT): solid[x, y, z] = 1
    return solid, water


def check(name):
    js = json.load(open(f'{ROOT}/worldgen/structure/den/{name}.json'))
    res = js['resident'].split(':')[1]
    w, h, mode = BODY[res]
    W, Hh = max(1, math.ceil(w)), max(1, math.ceil(h))
    s = Structure.load(f'{ROOT}/structures/den/{name}.nbt')
    X, Y, Z = s.size
    solid, water = grids(s)
    # 3D prefix sum: any solid in a box in O(1)
    P = np.zeros((X + 1, Y + 1, Z + 1), np.int64); P[1:, 1:, 1:] = solid.cumsum(0).cumsum(1).cumsum(2)
    def box(x0, y0, z0, x1, y1, z1):      # inclusive-exclusive, clipped (outside the template counts as open air above ground)
        x0, y0, z0 = max(0, x0), max(0, y0), max(0, z0); x1, y1, z1 = min(X, x1), min(Y, y1), min(Z, z1)
        if x0 >= x1 or y0 >= y1 or z0 >= z1: return 0
        return int(P[x1, y1, z1] - P[x0, y1, z1] - P[x1, y0, z1] - P[x1, y1, z0] + P[x0, y0, z1] + P[x0, y1, z0] + P[x1, y0, z0] - P[x0, y0, z0])
    def fits(x, y, z):        # x, z: the box's low corner; y: feet
        if y < 1: return False
        if box(x, y, z, x + W, y + Hh, z + W): return False
        if mode == 'fly': return True
        if box(x, y - 1, z, x + W, y, z + W): return True
        if mode == 'swim':
            xs, zs = slice(max(0, x), min(X, x + W)), slice(max(0, z), min(Z, z + W))
            return bool(water[xs, y - 1, zs].any() or water[xs, y, zs].any())
        return False
    rx, ry, rz = js['resident_pos']
    sx, sz = rx - W // 2, rz - W // 2
    start = None
    for dy in range(0, 4):            # the resident is placed at its spot; let it settle a block or so
        for y in (ry + dy, ry - dy):
            if fits(sx, y, sz): start = (sx, y, sz); break
        if start: break
    if not start:
        return f'{name:18s} {res:18s} body {w}x{h}: does NOT fit at its spot {tuple(js["resident_pos"])}'
    seen = {start}; q = deque([start]); out = None
    while q:
        x, y, z = q.popleft()
        if x <= -W // 2 or z <= -W // 2 or x + W >= X + W // 2 or z + W >= Z + W // 2: out = (x, y, z); break
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in ((1, 0, -1, -2, -3) if mode != 'fly' else (1, 0, -1, 2, -2)):
                n = (x + dx, y + dy, z + dz)
                if n in seen or n[1] >= Y + 2: continue
                if fits(*n): seen.add(n); q.append(n); break
    if not out and os.environ.get('REACH_DEBUG'): print('  highest reached:', sorted(seen, key=lambda p: -p[1])[:4], 'start', start)
    return f'{name:18s} {res:18s} body {w}x{h}{" " + mode if mode else ""}: ' + (f'OUT at {out} ({len(seen)} spots)' if out else f'TRAPPED ({len(seen)} spots reachable)')


if __name__ == '__main__':
    names = sys.argv[1:] or sorted(f[:-5] for f in os.listdir(f'{ROOT}/worldgen/structure/den'))
    for n in names: print(check(n))
