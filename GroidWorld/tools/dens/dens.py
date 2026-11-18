"""Beast dens: massing studies for the far lands (docs/proposals/BEAST_ECOLOGY.md).

  python tools/dens/dens.py <out dir> [eyrie|kinghog|nostarion ...] [--nbt]

Renders each den from three corners plus a cutaway (minecraft-structure-mcp as a library; needs its env: MC_CLIENT_JAR,
MCSTRUCT_EXTRA_ASSETS). The renderer has no lava texture, so renders use orange concrete for lava; --nbt also writes the
den with real lava and without the red two-block player marker that the renders carry for scale.
"""
import math, random, sys
from mcstructure_mcp.structure import Structure

def sm(a, b, x):
    t = max(0.0, min(1.0, (x - a) / (b - a))); return t * t * (3 - 2 * t)
def nz(x, z, s):   # low-frequency 2D wobble, -1..1
    return (math.sin(x * .8 + s) + math.sin(z * 1.1 + s * 2) + math.sin((x + z) * .45 + s * 3) + math.sin((x - z) * .6 + s * .5)) / 4
def nz3(x, y, z, s):
    return (math.sin(x * .55 + s) + math.sin(y * .7 + s * 1.7) + math.sin(z * .6 + s * 2.3) + math.sin((x + y - z) * .4 + s * .9)) / 4
def hsh(a, b, s):
    return (math.sin(a * 127.1 + b * 311.7 + s * 74.7) * 43758.5453) % 1

class Den:
    def __init__(self, n, h, real):
        self.N, self.H, self.real = n, h, real
        self.S = Structure((n, h, n)); self.hm = {}
    def put(self, x, y, z, st):
        if 0 <= x < self.N and 0 <= y < self.H and 0 <= z < self.N: self.S.set(int(x), int(y), int(z), st)
    def get(self, x, y, z):
        return self.S.get(x, y, z) if 0 <= x < self.N and 0 <= y < self.H and 0 <= z < self.N else None
    def air(self, x, y, z):
        v = self.get(x, y, z); return v is None or v.endswith('air')
    def lava(self, falling=False):
        return ('lava[level=8]' if falling else 'lava') if self.real else 'orange_concrete'
    def ball(self, x, y, z, r, st, yk=1.0, only_air=True):
        for a in range(int(x - r - 1), int(x + r + 2)):
            for b in range(int(y - r - 1), int(y + r + 2)):
                for e in range(int(z - r - 1), int(z + r + 2)):
                    if (a - x) ** 2 + ((b - y) * yk) ** 2 + (e - z) ** 2 <= r * r and (not only_air or self.air(a, b, e)):
                        self.put(a, b, e, st() if callable(st) else st)
    def player(self, x, z):
        """Red two-block marker for scale in renders (a player is 1.8 blocks)."""
        if self.real: return
        y = self.hm.get((x, z), 0) + 1
        self.put(x, y, z, 'red_concrete'); self.put(x, y + 1, z, 'red_concrete')

def vines(d, rng, centre, rmax, chance, ymin, length=(4, 11)):
    """Vine curtains down every rock face near the den: start at a face's top edge and hang as far as the face goes."""
    DIRS = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}
    for (x, z), h in list(d.hm.items()):
        if math.hypot(x - centre[0], z - centre[1]) > rmax: continue
        for name, (a, b) in DIRS.items():
            vx, vz = x - a, z - b       # the air column beside this rock column, the vine faces back toward the rock
            nh = d.hm.get((vx, vz), 0)
            if h - nh < 3 or rng.random() > chance: continue
            top = h - rng.randint(0, 2)
            for k in range(rng.randint(*length)):
                y = top - k
                if y <= max(nh, ymin) or not d.air(vx, y, vz) or d.air(x, y, z): break
                d.put(vx, y, vz, f'vine[{name}=true]')

# A den is where its beast lives and is fought, not a treasure room (owner, 2026-11-14): no chests, no ore or metal blocks to take. What the
# first studies had as a hoard is what a predator leaves: bones, skulls, remains. Its egg is a sniffer egg (a big egg, not a dragon's).
NO_HOARD = {'chest': 'bone_block', 'barrel': 'bone_block', 'gold_block': 'bone_block', 'raw_gold_block': 'skeleton_skull[rotation=3]',
            'netherite_block': 'blackstone', 'ancient_debris': 'bone_block', 'dragon_egg': 'sniffer_egg', 'purple_shulker_box': 'amethyst_block',
            'dragon_head': 'skeleton_skull', 'diamond_block': 'bone_block'}

def strip_hoard(d):
    for pos, st in list(d.S.blocks.items()):
        kind = st.split('[')[0].split(':')[-1]
        if kind in NO_HOARD: d.S.set(*pos, NO_HOARD[kind])

# The beast's way (owner, 2026-11-14: beasts were trapped in their dens, or did not fit at their spot). Each den beast's real hitbox (entity
# registration; tools/dens/reach.py checks it) must get from its home spot out to open land and back. Where the design does not leave that room
# on its own, a way its body's size is swept along a path: its own trail, a block wider than its body each side and two over its head, the
# roof rounded off; walls are cut, a floor laid where the ground falls away, water left as it is. name: (body width, height, floor block,
# path from the home spot (its feet) out past the den's edge, new home spot or None).
def spiral_ledge(c, cz, G, TOP, n=200):
    pts = []
    for i in range(0, n + 1, 4):
        a = math.radians(200 + i * 1.6); rr = 10.2 - i * .022
        pts.append((c + (rr - 1.5) * math.cos(a), G + 1 + i * (TOP - G - 2) / n, cz + (rr - 1.5) * .86 * math.sin(a)))
    return pts

WAYS = {
    'tide_grotto': (13.3, 10.5, 'sand', [(22, 6, 18), (22, 6, 46)], (22, 6, 20)),
    'shadow_hollow': (8, 8.8, 'podzol', [(24, 4, 30), (-2, 4, 30)], (24, 4, 30)),
    'boulder_field': (9.8, 5.2, 'gravel', [(21, 4, 24), (21, 4, 44)], (21, 4, 26)),
    'fang_cave': (8.4, 5.2, 'packed_ice', [(22, 4, 22), (22, 4, 46)], None),
    'ore_gnawings': (10.5, 10.5, 'smooth_basalt', [(23, 4, 23), (25, 4, 48)], None),
    'storm_crag': (3.7, 4.4, 'stone', None, None),          # its spiral ledge, filled in below
    'swallow_grove': (3.3, 4.0, 'coarse_dirt', [(23, 4, 21), (38, 4, 12)], (23, 4, 21)),
    'trample_clearing': (3.3, 7.0, 'coarse_dirt', [(22, 5, 26), (46, 5, 26)], None),
    'girros_warren': (2.8, 3.9, 'tuff', [(19, 3, 21), (32, 3, 21), (32, 10, 9), (32, 10, 6), (29, 10, 6), (8, 21, 6), (6, 21, 6), (6, 21, 9), (6, 28, 22), (-2, 28, 22)], None),
    'thunderhead_spire': (3.5, 5.0, 'coarse_dirt', [(19, 49, 19), (19, 49, 19)], (19, 49, 19)),
    'blind_drip': (8.75, 6.1, 'mud', [(22, 4, 20), (22, 4, 47)], None),
    'soul_crag': (3.7, 4.4, 'blackstone', None, None),       # its spiral ledge, as Storm Crag
}
SPIRALS = {'storm_crag': 26, 'soul_crag': 18}             # crag dens whose way is the ledge round them: the summit's height over the ground

def beast_way(d, name):
    if name not in WAYS or getattr(d, 'way_done', False): return
    d.way_done = True
    w, h, floor, pts, home = WAYS[name]
    if name in SPIRALS:
        c = d.N // 2; G = 4; TOP = G + SPIRALS[name]
        pts = [(c - 14, G + 1, c + 9)] + spiral_ledge(c, c - 2, G, TOP) + [(c, TOP + 1, c - 2)]
    hw = math.ceil(w) / 2 + (2 if w < 6 else 1); top = math.ceil(h) + 2
    for (a, b) in zip(pts, pts[1:]):
        n = max(1, int(math.dist(a, b) * 2))
        for t in range(n + 1):
            px, py, pz = (a[k] + (b[k] - a[k]) * t / n for k in range(3))
            fy = int(round(py))
            for x in range(int(px - hw - 1), int(px + hw + 2)):
                for z in range(int(pz - hw - 1), int(pz + hw + 2)):
                    dx = max(abs(x + .5 - px), abs(z + .5 - pz))
                    if dx > hw: continue
                    roof = top + (0 if dx < hw - 1 else -1)                # the roof's edges rounded off
                    for y in range(fy, fy + roof):
                        v = d.get(x, y, z)
                        if v is not None and not v.startswith('water') and 'stained_glass' not in v: d.put(x, y, z, 'air')
                    below = d.get(x, fy - 1, z)
                    if below is not None and (below.endswith('air') or below in ('kelp_plant',)) and fy - 1 >= 0 and not real_water_below(d, x, fy - 1, z):
                        d.put(x, fy - 1, z, floor)
    if home: d.resident = home

def real_water_below(d, x, y, z):
    v = d.get(x, y, z) or ''
    return v.startswith('water') or 'stained_glass' in v

def save(d, out, name, views, cut=None, scale=15):
    beast_way(d, name)
    strip_hoard(d)
    if d.real:
        p = d.S.save(f'{out}/{name}.nbt'); print('wrote', p, 'resident at', getattr(d, 'resident', None), 'size', d.S.size)
        import json, os                                   # the worldgen file's resident spot follows the template (never by hand)
        js = os.path.join(out, '..', '..', 'worldgen', 'structure', 'den', f'{name}.json')
        if getattr(d, 'resident', None) and os.path.exists(js):
            j = json.load(open(js)); j['resident_pos'] = list(d.resident); json.dump(j, open(js, 'w'), indent=2)
        return
    from mcstructure_mcp.assets import Assets
    from mcstructure_mcp.render import Renderer
    R = Renderer(Assets())
    for v in views:
        R.iso(d.S, scale=scale, yaw={'se': 0, 'sw': 90, 'nw': 180, 'ne': 270}[v]).save(f'{out}/{name}_{v}.png')
    if cut:
        y, v = cut
        R.iso(d.S, scale=scale, cut_y=y, yaw={'se': 0, 'sw': 90, 'nw': 180, 'ne': 270}[v]).save(f'{out}/{name}_cut.png')

# =====================================================================================================================
# Rathalos Eyrie (Overworld): a C of banded cliff open to the south, the nest on a mound, a carcass on the approach.
# =====================================================================================================================
def eyrie(out, real):
    rng = random.Random(7); N, H, c = 49, 32, 24
    d = Den(N, H, real)
    BANDS = ['deepslate', 'deepslate', 'tuff', 'tuff', 'andesite', 'stone', 'stone']
    def rock(x, y, z):
        # strata follow a slow wobble; a stratum swaps with its neighbour in 3x2x3 clumps (no per-block speckle)
        i = int(max(0, min(len(BANDS) - 1, (y + nz(x * .5, z * .5, 3) * 2.5) / 3.4)))
        if hsh(x // 3 * 7 + z // 3, y // 2, 4) < .12: i = max(0, min(len(BANDS) - 1, i + (1 if hsh(x // 3, z // 3, 5) < .5 else -1)))
        return BANDS[i]
    OPEN = math.pi / 2
    for x in range(N):
        for z in range(N):
            dx, dz = x - c, z - c; r = math.hypot(dx, dz); th = math.atan2(dz, dx)
            dth = abs((th - OPEN + math.pi) % (2 * math.pi) - math.pi)
            gate = sm(.5, 1.15, dth)
            n = nz(x, z, 1.7) * 2.2
            wall = 0
            if r > 10: wall = (r - 10) * 2.7 * gate
            wall = min(wall, 20 + n * 1.4 * gate)
            if r > 21: wall -= (r - 21) * 2.4
            floor = 2.0 + (sm(5, 0, r) * 2.0)
            if gate < .3 and r > 10: floor = max(floor, 2 + sm(10, 24, r) * 3.0)
            h = int(max(floor, wall + n * .5))
            if r > 27: h = max(0, 2 - int((r - 27) // 2))
            d.hm[(x, z)] = h
    for (x, z), h in d.hm.items():
        for y in range(h + 1): d.put(x, y, z, rock(x, y, z))
    # the pale rim: every wall top is calcite, and so is the block under it wherever the face drops away
    # the pale rim: a crisp calcite lip where the wall top breaks over the bowl (the inner neighbour drops away)
    for (x, z), h in d.hm.items():
        if h < 9: continue
        r = math.hypot(x - c, z - c)
        ix, iz = x - round((x - c) / max(r, 1)), z - round((z - c) / max(r, 1))
        drop = h - d.hm.get((ix, iz), h)
        crest = h >= max(d.hm.get((x + a, z + b), 0) for a in (-1, 0, 1) for b in (-1, 0, 1))
        if drop >= 2 and crest:
            d.put(x, h, z, 'calcite'); d.put(x, h - 1, z, 'calcite')
            if drop >= 6: d.put(x, h - 2, z, 'calcite')
        elif h >= 15: d.put(x, h, z, 'stone' if hsh(x, z, 9) < .6 else 'andesite')
    # ledges below the rim: moss in broad patches
    for (x, z), h in d.hm.items():
        if 4 < h < 11 and nz(x * 1.7, z * 1.7, 6) > .1: d.put(x, h, z, 'moss_block')
    # scorched bowl
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, z - c)
        if r < 11 and h <= 6:
            k = hsh(x, z, 2)
            d.put(x, h, z, 'blackstone' if k < .35 else 'coarse_dirt' if k < .6 else 'gravel' if k < .8 else 'coal_block' if r < 7 else 'tuff')
        elif h <= 6 and r < 30:
            d.put(x, h, z, 'moss_block' if nz(x * 1.3, z * 1.3, 8) > .25 else rng.choice(['coarse_dirt', 'gravel', 'rooted_dirt', 'dirt']))
    # the nest: a ring of snapped trunks, hay and planks inside, the egg and the hoard
    nc = (c, c - 2)
    for (x, z), h in d.hm.items():
        r = math.hypot(x - nc[0], z - nc[1])
        if r <= 5.8:
            d.put(x, h, z, rng.choice(['hay_block', 'hay_block', 'hay_block', 'spruce_planks', 'dark_oak_planks']))
            if r > 4.0:
                d.put(x, h + 1, z, rng.choice(['dark_oak_log', 'stripped_dark_oak_log', 'spruce_log', 'dark_oak_log[axis=x]', 'spruce_log[axis=z]']))
                if hsh(x, z, 3) < .55: d.put(x, h + 2, z, rng.choice(['dark_oak_log[axis=x]', 'spruce_log[axis=z]', 'hay_block']))
    cx, cz = nc; cy = d.hm[nc] + 1
    d.put(cx, cy, cz, 'dragon_egg')
    for (x, z, st) in [(cx + 1, cz, 'gold_block'), (cx - 1, cz + 1, 'gold_block'), (cx, cz - 1, 'raw_gold_block'), (cx + 2, cz - 1, 'gold_block'),
                       (cx - 2, cz, 'chest[facing=east]'), (cx + 1, cz + 2, 'chest[facing=north]'), (cx - 1, cz - 2, 'bone_block')]:
        d.put(x, cy, z, st)
    d.put(cx, cy + 1, cz - 1, 'gold_block'); d.put(cx - 1, cy + 1, cz + 1, 'candle[candles=3,lit=true]')
    # the carcass on the approach: a prey beast many times a player's size, 2x2 spine and ribs, a skull at the gate
    def bone_line(pts, thick=2, tip=0, flat=False):
        for i, (x, y, z) in enumerate(pts):
            t = 1 if i >= len(pts) - tip else thick
            for a in range(t):
                for b in range(t):
                    if flat: d.put(x + a, y + b, z, 'bone_block')     # a rib: a blade two thick in its own plane
                    else: d.put(x + a, y, z + b, 'bone_block')
    spine_y = 4
    spine = [(c - 1, spine_y + int(1.5 * math.sin(i / 5)), z) for i, z in enumerate(range(c + 11, c + 27))]
    bone_line(spine)
    for k, z0 in enumerate(range(c + 12, c + 26, 4)):
        span = 9 - k * 1.1; height = 15 - k * 2.2
        for side in (-1, 1):
            pts = []
            for t in range(0, 41):
                a = t / 40 * math.pi * .8       # each rib climbs, then curls back in over the spine (a cage, open on top)
                x = c + side * (1 + span * math.sin(a)); y = spine_y + height * (1 - math.cos(a * 1.1)) / 2
                pts.append((int(round(x)) - (1 if side < 0 else 0), int(round(y)), z0))
            bone_line(pts, tip=6, flat=True)
    # skull: a box of bone with eye sockets and a jaw, at the spine's head
    sx, sy, sz = c - 3, 3, c + 27
    for x in range(sx, sx + 7):
        for y in range(sy, sy + 5):
            for z in range(sz, sz + 7):
                if (y == sy + 4 and z > sz + 4) or (z == sz + 6 and y < sy + 2): continue
                d.put(x, y, z, 'bone_block')
    for x in (sx + 1, sx + 5): d.put(x, sy + 3, sz + 6, 'air'); d.put(x, sy + 3, sz + 5, 'air')
    for x in range(sx + 1, sx + 6): d.put(x, sy + 1, sz + 6, 'air')
    for x in (sx, sx + 6): d.put(x, sy + 5, sz + 1, 'bone_block'); d.put(x, sy + 6, sz, 'calcite')
    # a stepped perch on the east wall (where it lands), stone-brick steps a player can climb too
    for (x, z), h in list(d.hm.items()):
        r = math.hypot(x - c, z - c); th = math.atan2(z - c, x - c)
        if 10 < r < 13.5 and -.9 < th < .25:
            ph = int(4 + (th + .9) / 1.15 * 10)
            if ph > h:
                for y in range(h + 1, ph + 1): d.put(x, y, z, rock(x, y, z))
                d.hm[(x, z)] = ph
            d.put(x, d.hm[(x, z)], z, rng.choice(['stone_bricks', 'mossy_stone_bricks', 'cracked_stone_bricks']))
    # a hidden crevice behind the nest: a slot in the north wall, its own small hoard
    for z in range(2, 12):
        for y in range(3, 7): d.put(c - 5, y, z, 'air')
    for y in range(3, 7): d.put(c - 5, y, 1, rock(c - 5, y, 1))
    d.put(c - 5, 3, 3, 'chest[facing=south]'); d.put(c - 5, 6, 5, 'lantern[hanging=true]'); d.put(c - 5, 3, 6, 'bone_block')
    # overgrowth: vine curtains on every face, azalea draped over the rim
    vines(d, rng, (c, c), 23, .5, 3)
    for (x, z), h in d.hm.items():
        if h >= 12 and nz(x * 2.1, z * 2.1, 11) > .45:
            d.put(x, h + 1, z, rng.choice(['azalea_leaves[persistent=true]', 'flowering_azalea_leaves[persistent=true]', 'moss_carpet']))
    for _ in range(50):
        x = rng.randint(c - 9, c + 9); z = rng.randint(c - 9, c + 9); h = d.hm[(x, z)]
        if math.hypot(x - nc[0], z - nc[1]) > 6.5 and d.air(x, h + 1, z) and h <= 6:
            d.put(x, h + 1, z, rng.choice(['dead_bush', 'moss_carpet', 'fern', 'bone_block']))
    d.player(c + 2, c + 14)
    d.resident = (c, d.hm[(c, c + 6)] + 1, c + 6)
    save(d, out, 'eyrie3', ('se', 'sw', 'ne'), cut=(9, 'se'))

# =====================================================================================================================
# Kinghog Caldera (Nether): basalt columns round a lava pool, tusks at the gate, the hoard dais at the back.
# =====================================================================================================================
def kinghog(out, real):
    rng = random.Random(3); N, H, c = 51, 34, 25
    d = Den(N, H, real)
    BANDS = ['blackstone', 'blackstone', 'basalt', 'basalt', 'smooth_basalt', 'polished_blackstone', 'smooth_basalt']
    OPEN = math.pi / 2; FL = 3
    for x in range(N):
        for z in range(N):
            dx, dz = x - c, z - c; r = math.hypot(dx, dz); th = math.atan2(dz, dx)
            gate = sm(.45, 1.0, abs((th - OPEN + math.pi) % (2 * math.pi) - math.pi))
            col = hsh(x // 2, z // 2, 1)
            w = 0
            if r > 11: w = sm(11, 15, r) * (14 + col * 7 + nz(x, z, 2) * 2)
            if r > 20: w *= max(0, 1 - (r - 20) / 8)
            w *= gate
            f = FL
            if r > 11 and gate < .6: f = max(FL, FL + int(sm(11, 27, r) * 2))
            h = int(max(f, w))
            if r > 31: h = max(0, 2 - int((r - 31) // 2))
            d.hm[(x, z)] = h
    for (x, z), h in d.hm.items():
        for y in range(h + 1):
            i = int(min(len(BANDS) - 1, max(0, (y + nz(x * .5, z * .5, 5) * 2.5) / 3.3)))
            st = BANDS[i]
            if 3 < y < h - 1 and hsh(x // 2 * 3 + y // 3, z // 2, 7) < .05: st = 'magma_block'
            if y <= 2: st = 'netherrack' if hsh(x, z, y) < .6 else 'blackstone'
            d.put(x, y, z, st)
    for (x, z), h in d.hm.items():
        if h > 12: d.put(x, h, z, 'polished_basalt' if hsh(x // 2, z // 2, 6) < .6 else 'smooth_basalt')
    for (x, z), h in d.hm.items():
        if h <= FL + 1 and math.hypot(x - c, z - c) < 27:
            k = hsh(x, z, 8)
            d.put(x, h, z, 'blackstone' if k < .5 else 'netherrack' if k < .7 else 'basalt' if k < .82 else 'magma_block')
    # lava pool, a gilded lip
    pc = (c, c - 1)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - pc[0], z - pc[1])
            if r <= 5.8 + nz(x, z, 9) * .8:
                d.put(x, FL, z, d.lava()); d.put(x, FL - 1, z, 'magma_block'); d.put(x, FL - 2, z, 'magma_block')
            elif r <= 7: d.put(x, FL, z, 'magma_block' if hsh(x, z, 3) < .5 else 'gilded_blackstone' if hsh(x, z, 4) < .3 else 'blackstone')
    # lava fall: a ribbon from a spring in the east rim's crest, stepping down the inner slope into the pool, basalt banks
    fz = c - 3; xs = [x for x in range(pc[0] + 5, N) if d.hm[(x, fz)] >= 12]
    if xs:
        crest = max(range(xs[0], min(N, xs[0] + 6)), key=lambda x: d.hm[(x, fz)])
        for x in range(pc[0] + 5, crest + 1):
            h = d.hm[(x, fz)]
            d.put(x, h, fz, d.lava()); d.put(x, h - 1, fz, 'magma_block')
            for z in (fz - 1, fz + 1):
                d.put(x, max(h, d.hm[(x, z)]), z, 'polished_basalt' if h > FL + 1 else 'magma_block')
                if d.hm[(x, z)] < h: d.put(x, h, z, 'polished_basalt')
            d.put(x, h + 1, fz, 'air')
    # the road from the gate, a ring round the pool
    for z in range(c + 7, N):
        for x in range(c - 2, c + 3):
            d.put(x, d.hm[(x, z)], z, rng.choice(['polished_blackstone_bricks', 'cracked_polished_blackstone_bricks', 'blackstone']))
    for a in range(0, 360, 3):
        x = int(round(pc[0] + 8.3 * math.cos(math.radians(a)))); z = int(round(pc[1] + 8.3 * math.sin(math.radians(a))))
        if d.hm.get((x, z), 99) <= FL + 1 and d.get(x, FL, z) != d.lava():
            d.put(x, FL, z, rng.choice(['polished_blackstone_bricks', 'cracked_polished_blackstone_bricks']))
    # the hoard dais at the back: a four-step ziggurat of gilded blackstone, the pile on top, between two lit spires
    dc = (c, c - 13)
    for x in range(c - 7, c + 8):
        for z in range(dc[1] - 5, dc[1] + 6):
            m = max(abs(x - dc[0]), abs(z - dc[1]))
            if m <= 6:
                top = FL + 1 + (6 - m) // 1 if m >= 3 else FL + 5
                top = min(top, FL + 5)
                for y in range(FL, top + 1):
                    d.put(x, y, z, ('gilded_blackstone' if hsh(x, z, y) < .35 else 'polished_blackstone_bricks') if y == top else 'blackstone')
    ty = FL + 6
    for (x, z) in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)]:
        d.put(dc[0] + x, ty, dc[1] + z, 'gold_block' if (x + z) % 2 == 0 else 'raw_gold_block')
    d.put(dc[0], ty + 1, dc[1], 'gold_block'); d.put(dc[0] + 1, ty + 1, dc[1], 'raw_gold_block'); d.put(dc[0], ty + 1, dc[1] - 1, 'gold_block')
    d.put(dc[0], ty + 2, dc[1], 'gold_block')
    d.put(dc[0] - 2, ty, dc[1] + 2, 'chest[facing=south]'); d.put(dc[0] + 2, ty, dc[1] + 2, 'chest[facing=south]')
    d.put(dc[0] - 2, ty, dc[1] - 1, 'ancient_debris'); d.put(dc[0] + 2, ty, dc[1] - 1, 'netherite_block'); d.put(dc[0] - 2, ty, dc[1] - 2, 'ancient_debris')
    for sx in (-7, 7):
        for y in range(FL + 1, FL + 14):
            for a, b in ((0, 0), (0, 1), (1, 0), (1, 1)):
                if y < FL + 12 or (a, b) == (0, 0): d.put(dc[0] + sx + a - (1 if sx < 0 else 0), y, dc[1] - 1 + b, rng.choice(['basalt', 'smooth_basalt', 'blackstone']))
        d.put(dc[0] + sx - (1 if sx < 0 else 0), FL + 14, dc[1] - 1, 'shroomlight')
        d.put(dc[0] + sx - (1 if sx < 0 else 0), FL + 12, dc[1], 'shroomlight')
    # tusks: two great hog tusks over the gate, round in section, thick at the root, curving out then in, calcite tips
    def tusk(side):
        steps = 70
        for i in range(steps + 1):
            t = i / steps
            x = c + side * (7 + 5 * math.sin(t * math.pi * .9) - 3 * t)
            y = FL + 1 + 21 * math.sin(t * math.pi / 2) ** 1.1
            z = c + 13 - 4 * t
            r = 2.7 - 2.0 * t
            st = 'calcite' if t > .86 else 'bone_block'
            d.ball(x, y, z, max(.5, r), st, only_air=False)
    tusk(-1); tusk(1)
    # boulder piles: what he throws
    for (x, z, r) in [(c - 12, c + 3, 2.6), (c - 9, c + 7, 1.8), (c + 12, c + 4, 2.3), (c + 10, c + 9, 1.6), (c - 13, c - 7, 2.0)]:
        d.ball(x, FL + 1, z, r, lambda: rng.choice(['blackstone', 'blackstone', 'polished_blackstone', 'cobbled_deepslate', 'basalt']), yk=1.15)
    for (x, z) in [(c - 6, c + 4), (c + 6, c + 6)]:
        for a in range(0, 360, 20):
            d.put(x + int(round(2.5 * math.cos(math.radians(a)))), FL, z + int(round(2.5 * math.sin(math.radians(a)))), 'magma_block')
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, z - c)
        if 13 < r < 22 and h > 9 and hsh(x // 3, z // 3, 12) < .07: d.put(x, h, z, 'nether_wart_block')
    for _ in range(50):
        x = rng.randint(c - 10, c + 10); z = rng.randint(c - 10, c + 10); h = d.hm[(x, z)]
        if d.air(x, h + 1, z) and math.hypot(x - pc[0], z - pc[1]) > 7.4 and h <= FL + 1:
            d.put(x, h + 1, z, rng.choice(['crimson_roots', 'crimson_fungus', 'nether_sprouts']))
    d.player(c + 3, c + 9)
    d.resident = (c, FL + 1, c + 9)
    save(d, out, 'kinghog3', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Nostarion's Great Cherry (End): an end-stone island, one great cherry, a lit hollow at its foot, a black-hole pit and a gate.
# =====================================================================================================================
def nostarion(out, real):
    rng = random.Random(8); N, H, c = 51, 62, 25; TOP = 18
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c); Rr = 18 + nz(x, z, 4) * 2.4
            if r > Rr: continue
            bottom = int(TOP - (Rr - r) * 1.05 - 2 + nz(x, z, 6) * 1.6)
            for y in range(max(2, bottom), TOP + 1):
                d.put(x, y, z, 'end_stone_bricks' if y < TOP - 2 and hsh(x // 2, y, z // 2) < .15 else 'end_stone')
            if r > Rr - 2.2: d.put(x, TOP, z, 'purpur_block' if hsh(x, z, 2) < .35 else 'end_stone_bricks')
            d.hm[(x, z)] = TOP
    for (x, y, z, r) in [(4, 10, 8, 2.2), (45, 12, 10, 1.8), (43, 6, 42, 2.4), (6, 8, 41, 1.6)]:
        d.ball(x, y, z, r, 'end_stone', yk=1.3)
        d.put(x, int(y + r), z, 'pink_petals[facing=north,flower_amount=4]')
    tx, tz = c, c - 3
    # trunk: tall and clean, a slow lean north-east; five roots only, low and short
    def trunk_r(k): return 4.3 - k * .1
    for k in range(0, 24):
        y = TOP + 1 + k; ox = k * .04; oz = -k * .03; r = trunk_r(k)
        for x in range(int(tx - r - 2), int(tx + r + 3)):
            for z in range(int(tz - r - 2), int(tz + r + 3)):
                if math.hypot(x - tx - ox, z - tz - oz) <= r + nz(x, z, y * .3) * .35:
                    d.put(x, y, z, 'cherry_wood' if hsh(x, y, z) < .12 else 'cherry_log')
    for i, a in enumerate((25, 95, 160, 235, 305)):
        L = 5 + i % 2
        for t in range(3, 3 + L):
            x = int(round(tx + t * math.cos(math.radians(a)))); z = int(round(tz + t * math.sin(math.radians(a))))
            for y in range(TOP + 1, TOP + 1 + max(1, 3 - (t - 3) // 2)): d.put(x, y, z, 'cherry_wood')
    # the hollow: a 5-high arched door facing south, a lit room inside with the hoard against the back wall
    for y in range(TOP + 1, TOP + 8):
        for x in range(tx - 3, tx + 4):
            for z in range(tz - 3, tz + 4):
                if math.hypot(x - tx, z - tz) <= 2.0: d.put(x, y, z, 'air')
    for y in range(TOP + 1, TOP + 6):
        for x in (tx - 1, tx, tx + 1):
            if y == TOP + 5 and x != tx: continue
            for z in range(tz, tz + 6): d.put(x, y, z, 'air')
    for x in range(tx - 1, tx + 2): d.put(x, TOP, tz + 4, 'purpur_block'); d.put(x, TOP, tz + 5, 'purpur_block')
    for x in range(tx - 2, tx + 3):
        for z in range(tz - 2, tz + 3):
            if math.hypot(x - tx, z - tz) <= 2.2: d.put(x, TOP, z, 'purpur_block' if (x + z) % 2 else 'end_stone_bricks')
    d.put(tx, TOP + 1, tz - 2, 'chest[facing=south]'); d.put(tx - 1, TOP + 1, tz - 2, 'purple_shulker_box[facing=up]')
    d.put(tx + 1, TOP + 1, tz - 2, 'amethyst_block'); d.put(tx + 1, TOP + 2, tz - 2, 'amethyst_cluster[facing=up]')
    d.put(tx - 2, TOP + 1, tz - 1, 'amethyst_cluster[facing=up]'); d.put(tx + 2, TOP + 1, tz - 1, 'amethyst_cluster[facing=up]')
    d.put(tx, TOP + 1, tz - 1, 'dragon_head[rotation=8]')
    for (x, z) in [(tx - 2, tz + 1), (tx + 2, tz + 1)]: d.put(x, TOP + 1, z, 'end_rod[facing=up]')
    d.put(tx, TOP + 7, tz, 'end_rod[facing=down]'); d.put(tx, TOP + 6, tz - 1, 'pearlescent_froglight')
    # branches: four main, starting high so the trunk reads, rising and thinning
    tips = []
    for i, a in enumerate((20, 110, 200, 290)):
        a = math.radians(a + nz(i, i, 2) * 15); y0 = TOP + 14 + i % 3; L = 9 + i % 2 * 2
        for s in range(L + 1):
            t = s / L; x = tx + (2 + s) * math.cos(a); z = tz + (2 + s) * math.sin(a); y = y0 + 6 * t ** 1.3
            th = 1 if t > .6 else 2
            for p in range(th):
                for q in range(th):
                    d.put(int(round(x)) + p, int(round(y)), int(round(z)) + q, 'cherry_log')
        tips.append((tx + (2 + L) * math.cos(a), y0 + 6, tz + (2 + L) * math.sin(a)))
    # canopy: a dome of overlapping lumpy lobes, its outline and underside broken by 3D noise, never a slab
    def lobe(x0, y0, z0, rx, ry):
        for x in range(int(x0 - rx - 2), int(x0 + rx + 3)):
            for y in range(int(y0 - ry - 2), int(y0 + ry + 3)):
                for z in range(int(z0 - rx - 2), int(z0 + rx + 3)):
                    q = ((x - x0) / rx) ** 2 + ((y - y0) / ry) ** 2 + ((z - z0) / rx) ** 2
                    q += nz3(x, y, z, 1.3) * .5
                    if q <= 1 and d.air(x, y, z): d.put(x, y, z, 'cherry_leaves[persistent=true]')
    for (x, y, z) in tips: lobe(x, y + 2, z, 5.5, 3.6)
    top = TOP + 24
    lobe(tx, top + 3, tz, 8.5, 6.5)
    for i, a in enumerate(range(45, 360, 90)):
        lobe(tx + 6 * math.cos(math.radians(a)), top - 1 + (i % 2) * 2, tz + 6 * math.sin(math.radians(a)), 5.0, 3.6)
    leaves = [p for p, v in d.S.blocks.items() if v and 'cherry_leaves' in v]
    under = [(x, y, z) for (x, y, z) in leaves if d.air(x, y - 1, z)]
    for (x, y, z) in rng.sample(under, min(140, len(under))):
        for k in range(1, rng.randint(2, 7)):
            if d.air(x, y - k, z) and y - k > TOP + 2: d.put(x, y - k, z, 'cherry_leaves[persistent=true]')
            else: break
    # black-hole pit off the path
    px, pz = c + 5, c + 10
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - px, z - pz)
            if r <= 3.4:
                for y in range(TOP - 4, TOP + 1): d.put(x, y, z, 'air')
                d.put(x, TOP - 5, z, 'purple_concrete' if r < 1.5 else 'black_concrete')
            elif r <= 4.6: d.put(x, TOP, z, rng.choice(['crying_obsidian', 'crying_obsidian', 'obsidian']))
    # the gate: a round arch on the south rim, obsidian legs, a crying-obsidian ring, purple glass filling it like a portal
    gx, gz = c - 3, c + 15; R_ = 4.5
    for a in range(0, 181, 3):
        for rr in (R_, R_ + 1):
            x = int(round(gx + rr * math.cos(math.radians(a)))); y = int(round(TOP + 6 + rr * math.sin(math.radians(a))))
            d.put(x, y, gz, 'crying_obsidian' if 60 < a < 120 else 'obsidian')
    for y in range(TOP + 1, TOP + 7):
        for x in (gx - 5, gx - 4, gx + 4, gx + 5): d.put(x, y, gz, 'obsidian')
    for x in (gx - 5, gx + 5): d.put(x, TOP + 1, gz, 'purpur_pillar'); d.put(x, TOP + 1, gz + 1, 'end_rod[facing=up]')
    for x in range(gx - 3, gx + 4):
        for y in range(TOP + 1, TOP + 11):
            if math.hypot(x - gx, max(0, y - TOP - 6)) < R_ - .3: d.put(x, y, gz, 'purple_stained_glass')
    # purpur path: gate to door
    for i in range(0, 15):
        t = i / 14; x = int(round(gx + (tx - gx) * t)); z = int(round(gz - 1 - (gz - 1 - (tz + 6)) * t))
        for w in (0, 1): d.put(x + w, TOP, z, 'purpur_block' if hsh(x, z, w) < .6 else 'end_stone_bricks')
    for _ in range(260):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3)
        if d.get(x, TOP, z) not in (None, 'air') and d.air(x, TOP + 1, z) and math.hypot(x - tx, z - tz) > 4.5 and math.hypot(x - px, z - pz) > 5:
            d.put(x, TOP + 1, z, f'pink_petals[facing=north,flower_amount={rng.randint(1, 4)}]')
    for _ in range(12):
        x = rng.randint(4, N - 5); z = rng.randint(4, N - 5)
        if d.get(x, TOP, z) not in (None, 'air') and d.air(x, TOP + 1, z) and math.hypot(x - tx, z - tz) > 9 and math.hypot(x - px, z - pz) > 6 and abs(z - gz) > 2:
            for y in range(TOP + 1, TOP + 1 + rng.randint(2, 4)): d.put(x, y, z, 'chorus_plant')
    for _ in range(30):
        x = rng.randint(4, N - 5); z = rng.randint(4, N - 5)
        ys = [y for y in range(2, TOP + 1) if not d.air(x, y, z)]
        if ys:
            y = min(ys) - 1
            for k in range(rng.randint(1, 3)): d.put(x, y - k, z, 'amethyst_cluster[facing=down]' if k else 'amethyst_block')
    d.player(tx + 3, tz + 6)
    d.resident = (c + 9, TOP + 1, c - 2)
    save(d, out, 'nostarion3', ('se', 'sw', 'ne'), cut=(TOP + 4, 'se'))
    if not real:   # close-up of the hollow: the trunk cut open at chest height
        from mcstructure_mcp.assets import Assets
        from mcstructure_mcp.render import Renderer
        Renderer(Assets()).iso(d.S.crop(((tx - 7, TOP - 1, tz - 6), (tx + 7, TOP + 4, tz + 9))), scale=40).save(f'{out}/nostarion3_hollow.png')

# =====================================================================================================================
# Arzuros: Honey Hollow (forest). A great hollow oak in a trampled clearing; hives in its crown, honey down claw-scored bark, a bed inside.
# =====================================================================================================================
def honey_hollow(out, real):
    rng = random.Random(21); N, H, c = 37, 34, 18
    d = Den(N, H, real)
    G = 3
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c)
            h = G if r < 15 else G - (1 if r > 16 else 0)
            for y in range(h + 1): d.put(x, y, z, 'dirt' if y < h else 'grass_block')
            d.hm[(x, z)] = h
            if r < 12 and hsh(x, z, 1) < .55 + (12 - r) / 30:      # trampled: the more, the nearer the tree
                d.put(x, h, z, 'coarse_dirt' if hsh(x, z, 2) < .5 else 'rooted_dirt' if hsh(x, z, 3) < .5 else 'dirt_path')
    tx, tz = c, c - 2
    def tr(k): return 4.6 - k * .14
    for k in range(0, 20):
        y = G + 1 + k; r = tr(k)
        for x in range(int(tx - r - 2), int(tx + r + 3)):
            for z in range(int(tz - r - 2), int(tz + r + 3)):
                dd = math.hypot(x - tx, z - tz)
                if dd <= r + nz(x, z, y * .3) * .4:
                    d.put(x, y, z, 'oak_wood' if hsh(x, y, z) < .15 else 'oak_log')
    # roots
    for a in (20, 95, 170, 250, 320):
        for t in range(4, 9):
            x = int(round(tx + t * math.cos(math.radians(a)))); z = int(round(tz + t * math.sin(math.radians(a))))
            for y in range(G + 1, G + 1 + max(1, 4 - (t - 4))): d.put(x, y, z, 'oak_wood')
    # the hollow: a room inside the trunk, its mouth on the south side, a bed of leaves and moss, honey pooled on the floor
    for y in range(G + 1, G + 9):
        for x in range(tx - 3, tx + 4):
            for z in range(tz - 3, tz + 4):
                if math.hypot(x - tx, z - tz) <= 2.8 - max(0, y - G - 6) * .5: d.put(x, y, z, 'air')
    for y in range(G + 1, G + 6):
        for x in (tx - 1, tx, tx + 1):
            if y == G + 5 and x != tx: continue
            for z in range(tz + 2, tz + 6): d.put(x, y, z, 'air')
    for x in range(tx - 2, tx + 3):
        for z in range(tz - 2, tz + 3):
            if math.hypot(x - tx, z - tz) <= 2.6:
                d.put(x, G, z, 'moss_block'); d.put(x, G + 1, z, 'moss_carpet' if hsh(x, z, 4) < .6 else 'oak_leaves[persistent=true]')
    d.put(tx - 1, G + 1, tz - 2, 'honey_block'); d.put(tx + 1, G + 1, tz - 1, 'bone_block'); d.put(tx + 2, G + 1, tz, 'skeleton_skull[rotation=6]')
    # claw scores: stripped bark in long vertical runs on the outside, all round
    for a in range(0, 360, 26):
        rx = math.cos(math.radians(a)); rz = math.sin(math.radians(a))
        for y in range(G + 2, G + 2 + 4 + int(hsh(a, 1, 2) * 4)):
            r = tr(y - G - 1)
            x = int(round(tx + rx * r)); z = int(round(tz + rz * r))
            if not d.air(x, y, z): d.put(x, y, z, 'stripped_oak_log')
    # crown: lumpy oak lobes, hives hanging under it, honey streaks down the trunk under each hive
    top = G + 20
    lobes = [(tx, top + 3, tz, 9, 5)] + [(tx + 7 * math.cos(math.radians(a)), top + (i % 2) * 2, tz + 7 * math.sin(math.radians(a)), 5.5, 3.5) for i, a in enumerate(range(30, 360, 72))]
    for (x0, y0, z0, rx, ry) in lobes:
        for x in range(int(x0 - rx - 2), int(x0 + rx + 3)):
            for y in range(int(y0 - ry - 2), int(y0 + ry + 3)):
                for z in range(int(z0 - rx - 2), int(z0 + rx + 3)):
                    q = ((x - x0) / rx) ** 2 + ((y - y0) / ry) ** 2 + ((z - z0) / rx) ** 2 + nz3(x, y, z, 2.1) * .45
                    if q <= 1 and d.air(x, y, z): d.put(x, y, z, 'oak_leaves[persistent=true]')
    for i, a in enumerate((40, 140, 220, 310)):
        L = 7
        for s in range(L + 1):
            x = int(round(tx + (2 + s) * math.cos(math.radians(a)))); z = int(round(tz + (2 + s) * math.sin(math.radians(a)))); y = top - 3 + s // 2
            d.put(x, y, z, 'oak_log[axis=x]' if abs(math.cos(math.radians(a))) > .7 else 'oak_log[axis=z]')
        hx = int(round(tx + 6 * math.cos(math.radians(a)))); hz = int(round(tz + 6 * math.sin(math.radians(a))))
        hy = top - 4
        while hy > G and not d.air(hx, hy, hz): hy -= 1
        d.put(hx, hy, hz, 'bee_nest[facing=south,honey_level=5]')
        if i % 2 == 0: d.put(hx, hy - 1, hz, 'bee_nest[facing=east,honey_level=5]')
    for a in (200, 250, 290):    # honey run down the south bark
        rx = math.cos(math.radians(a)); rz = -math.sin(math.radians(a))
        for y in range(G + 7, G + 15):
            r = tr(y - G - 1) + 1
            x = int(round(tx + rx * r)); z = int(round(tz - rz * r))
            if d.air(x, y, z) and hsh(x, y, 5) < .8: d.put(x, y, z, 'honeycomb_block' if hsh(x, y, z) < .4 else 'honey_block')
    # the clearing: a fallen trunk it pushed over, berry bushes it feeds on, a broken hive in the grass
    for k in range(13):
        d.put(c - 12 + k, G + 1, c + 10 - k // 4, 'oak_log[axis=x]')
    for _ in range(26):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3)
        if math.hypot(x - tx, z - tz) > 7 and d.air(x, G + 1, z):
            d.put(x, G + 1, z, rng.choice(['sweet_berry_bush[age=3]', 'sweet_berry_bush[age=2]', 'fern', 'oxeye_daisy', 'dandelion', 'bone_block']))
    d.put(c + 8, G + 1, c + 7, 'bee_nest[facing=up,honey_level=0]')
    d.player(c + 4, c + 8)
    d.resident = (c, G + 1, c + 9)
    save(d, out, 'honey_hollow', ('se', 'sw', 'ne'), cut=(G + 5, 'se'))

# =====================================================================================================================
# Barroth: Mud Wallow (badlands). A shallow terraced bowl of banded terracotta round a mud wallow; a wall it split with its head; a sunk carcass.
# =====================================================================================================================
def mud_wallow(out, real):
    rng = random.Random(31); N, H, c = 45, 20, 22
    d = Den(N, H, real)
    BANDS = ['terracotta', 'orange_terracotta', 'orange_terracotta', 'white_terracotta', 'red_terracotta', 'terracotta', 'yellow_terracotta', 'orange_terracotta']
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, (z - c) * 1.15); n = nz(x, z, 3.3)
            if r < 9: h = 3
            elif r < 20: h = 3 + int((r - 9) / 2.6 + n * 1.2)            # terraces stepping up
            else: h = max(0, int(7 + n * 1.5 - (r - 20) * 1.4))
            for y in range(h + 1): d.put(x, y, z, BANDS[(y + int(n * 1.5)) % len(BANDS)])
            d.hm[(x, z)] = h
            if 9 <= r < 20:
                k = nz(x * .9, z * .9, 4.4)
                d.put(x, h, z, 'packed_mud' if k > .15 else 'red_sand' if k < -.3 else 'coarse_dirt')
    # the wallow: mud, puddles of water in the hollows of it
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, (z - c) * 1.15)
            if r < 9 + nz(x, z, 7):
                d.put(x, 3, z, 'mud'); d.put(x, 2, z, 'mud')
                if nz(x * 1.7, z * 1.7, 9) > .35 and r < 7: d.put(x, 3, z, 'water'); d.put(x, 2, z, 'mud')
    # the split wall: a terracotta outcrop on the north rim, a V notch knocked through it, rubble fanned out below
    wx, wz = c, c - 14
    for x in range(wx - 7, wx + 8):
        for z in range(wz - 2, wz + 3):
            top = 15 - abs(x - wx) // 3
            for y in range(d.hm.get((x, z), 0), top): d.put(x, y, z, BANDS[(y + x // 4) % len(BANDS)])
            d.hm[(x, z)] = max(d.hm.get((x, z), 0), top - 1)
    for x in range(wx - 2, wx + 3):
        for y in range(15 - 6 + abs(x - wx) * 2, 16):
            for z in range(wz - 2, wz + 3): d.put(x, y, z, 'air')
    for _ in range(30):
        x = wx + rng.randint(-4, 4); z = wz + rng.randint(3, 8); h = d.hm.get((x, z), 3)
        d.put(x, h + 1, z, rng.choice(['terracotta', 'orange_terracotta', 'red_terracotta', 'packed_mud']))
    # a carcass sunk to the ribs in the mud: what it crushed and dragged in
    for k, z0 in enumerate(range(c - 3, c + 6, 3)):
        span = 4 - k * .4; hgt = 6 - k
        for side in (-1, 1):
            for t in range(0, 21):
                a = t / 20 * math.pi * .8
                x = int(round(c + 4 + side * span * math.sin(a))); y = int(round(3 + hgt * (1 - math.cos(a * 1.1)) / 2))
                d.put(x, y, z0, 'bone_block'); d.put(x, y + 1, z0, 'bone_block') if t < 12 else None
    for z in range(c - 4, c + 8): d.put(c + 4, 3, z, 'bone_block')
    d.put(c + 4, 4, c + 8, 'skeleton_skull[rotation=0]')
    # cracked mud and dead brush on the terraces, its tracks pressed into the packed mud
    for _ in range(40):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3); h = d.hm[(x, z)]
        r = math.hypot(x - c, (z - c) * 1.15)
        if 10 < r < 22 and d.air(x, h + 1, z): d.put(x, h + 1, z, rng.choice(['dead_bush', 'dead_bush', 'bone_block']) if hsh(x, z, 8) < .5 else 'air')
    for i in range(10):
        x = c - 3 + i % 2 * 3; z = c + 10 + i * 2
        if (x, z) in d.hm: d.put(x, d.hm[(x, z)], z, 'mud')
    d.player(c - 6, c + 12)
    d.resident = (c - 4, 4, c + 2)
    save(d, out, 'mud_wallow', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Barioth: Fang Ice Cave (frozen peaks). A snowbound knoll with a mouth to the south, a domed cave floored with slick ice, ice fangs hanging from
# the roof, light through blue-ice windows, a Popo frozen into the wall behind clear ice.
# =====================================================================================================================
def fang_cave(out, real):
    rng = random.Random(41); N, H, c = 45, 30, 22
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c); n = nz(x, z, 5.1)
            h = int(26 - r * .95 + n * 2.5) if r < 22 else 2
            h = max(2, h)
            for y in range(h + 1):
                d.put(x, y, z, 'stone' if y < h - 4 else 'packed_ice' if hsh(x // 2, y, z // 2) < .3 else 'snow_block' if y >= h - 1 else 'stone')
            d.put(x, h, z, 'snow_block'); d.hm[(x, z)] = h
            if h > 3 and hsh(x, z, 2) < .3: d.put(x, h + 1, z, f'snow[layers={1 + int(hsh(x, z, 3) * 3)}]')
    for (x, z), h in list(d.hm.items()):
        steep = h - min(d.hm.get((x + a, z + b), h) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if steep >= 2 and h > 4:
            for y in range(h - steep, h + 1): d.put(x, y, z, 'stone' if hsh(x, y, z) < .6 else 'andesite')
            d.put(x, h + 1, z, 'air')
    # the dome
    FL = 3
    for x in range(N):
        for y in range(FL + 1, H):
            for z in range(N):
                q = ((x - c) / 13) ** 2 + ((y - FL) / 13) ** 2 + ((z - c) / 12) ** 2 + nz3(x, y, z, 1.9) * .25
                if q <= 1: d.put(x, y, z, 'air')
    # the mouth: south, wide enough for it
    for x in range(c - 6, c + 7):
        for z in range(c + 9, N):
            top = FL + 9 - abs(x - c) // 2
            for y in range(FL + 1, top): d.put(x, y, z, 'air')
    # the fangs: great ice teeth hanging over the mouth, its name from the jaws they make
    for i, x in enumerate(range(c - 6, c + 7, 2)):
        L = 3 + (4 - abs(x - c) // 2) + (i % 2)
        z = c + 13
        ys = [y for y in range(FL + 2, H) if d.air(x, y, z) and not d.air(x, y + 1, z)]
        if not ys: continue
        y = ys[0]
        for k in range(L):
            d.put(x, y - k, z, 'packed_ice' if k < L - 2 else 'ice')
            if k < L // 2: d.put(x + 1, y - k, z, 'packed_ice')
    for x in range(N):
        for z in range(N):
            if d.air(x, FL + 1, z) and math.hypot(x - c, z - c) < 15:
                d.put(x, FL, z, 'packed_ice' if hsh(x, z, 4) < .7 else 'blue_ice')          # slick: it slides on it, so will you
    # fangs: ice teeth hanging from the roof
    for _ in range(46):
        x = rng.randint(c - 11, c + 11); z = rng.randint(c - 10, c + 10)
        ys = [y for y in range(FL + 2, H) if d.air(x, y, z) and not d.air(x, y + 1, z)]
        if ys:
            y = ys[0]; L = rng.randint(1, 5)
            for k in range(L): d.put(x, y - k, z, 'packed_ice' if k < L - 1 else 'ice')
    # windows of blue ice in the roof (light)
    for (x, z) in [(c - 4, c - 3), (c + 5, c + 1), (c, c + 4)]:
        ys = [y for y in range(FL + 2, H) if d.air(x, y, z) and not d.air(x, y + 1, z)]
        if ys:
            for y in range(ys[0] + 1, d.hm[(x, z)] + 1):
                for a, b in ((0, 0), (1, 0), (0, 1), (1, 1)): d.put(x + a, y, z + b, 'blue_ice')
    # the frozen Popo in the north wall: a brown woolly hulk behind a pane of clear ice, tusks out
    px, pz = c, c - 12
    for x in range(px - 3, px + 4):
        for y in range(FL + 1, FL + 6):
            for z in range(pz - 4, pz + 1):
                if ((x - px) / 3.3) ** 2 + ((y - FL - 3) / 2.6) ** 2 + ((z - pz + 2) / 2.6) ** 2 <= 1: d.put(x, y, z, 'brown_wool' if y > FL + 1 else 'brown_terracotta')
    for x in range(px - 4, px + 5):
        for y in range(FL + 1, FL + 7): d.put(x, y, pz + 1, 'ice')
    d.put(px - 2, FL + 2, pz + 2, 'bone_block'); d.put(px + 2, FL + 2, pz + 2, 'bone_block')
    # bones and torn hide on the floor
    for _ in range(10):
        x = rng.randint(c - 9, c + 9); z = rng.randint(c - 8, c + 6)
        if d.air(x, FL + 1, z): d.put(x, FL + 1, z, rng.choice(['bone_block', 'skeleton_skull[rotation=2]', 'brown_carpet', 'white_carpet']))
    d.player(c + 3, c + 16)
    d.resident = (c, FL + 1, c + 1)
    save(d, out, 'fang_cave', ('se', 'sw', 'ne'), cut=(FL + 8, 'se'))

# =====================================================================================================================
# Uragaan: Ore Gnawings (Nether). A basalt massif bored with round tunnels its own width that it rolled; ore veins bitten out of the walls; a chamber.
# =====================================================================================================================
def ore_gnawings(out, real):
    rng = random.Random(51); N, H, c = 47, 28, 23
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c); n = nz(x, z, 6.3)
            h = int(24 + n * 3 - max(0, r - 14) * 1.3) if r < 26 else 1
            h = max(1, h)
            for y in range(h + 1):
                st = 'basalt' if hsh(x // 2, y // 3, z // 2) < .55 else 'blackstone'
                if y >= h - 1: st = 'smooth_basalt' if hsh(x, z, 1) < .5 else 'basalt'
                if 2 < y < h - 2 and hsh(x // 2 * 5 + y, z // 2, 3) < .025: st = 'magma_block'
                d.put(x, y, z, st)
            d.hm[(x, z)] = h
    for _ in range(9):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 12, c + 12)
        h = d.hm[(x, z)]
        for y in range(h + 1, h + rng.randint(3, 8)):
            for p_, q_ in ((0, 0), (1, 0), (0, 1), (1, 1)): d.put(x + p_, y, z + q_, 'basalt')
    FL = 3
    def bore(pts, r):
        for (x0, y0, z0) in pts:
            for x in range(int(x0 - r - 1), int(x0 + r + 2)):
                for y in range(int(y0 - r - 1), int(y0 + r + 2)):
                    for z in range(int(z0 - r - 1), int(z0 + r + 2)):
                        if (x - x0) ** 2 + (y - y0) ** 2 + (z - z0) ** 2 <= r * r and y > FL: d.put(x, y, z, 'air')
    # the chamber, round, polished by its rolling
    bore([(c, FL + 6, c)], 9.5)
    # tunnels: south mouth, a west loop, an east climb to a high exit
    def line(a, b, n=40):
        return [(a[0] + (b[0] - a[0]) * t / n, a[1] + (b[1] - a[1]) * t / n + math.sin(t / n * math.pi) * 1.5, a[2] + (b[2] - a[2]) * t / n) for t in range(n + 1)]
    bore(line((c, FL + 3.5, c + 8), (c + 2, FL + 3.5, N)), 3.6)
    bore(line((c - 8, FL + 3.5, c - 2), (c - 16, FL + 4, c - 8)) + line((c - 16, FL + 4, c - 8), (c - 10, FL + 4, c + 12)) + line((c - 10, FL + 4, c + 12), (c - 3, FL + 3.5, c + 10)), 3.4)
    bore(line((c + 8, FL + 4, c - 3), (c + 18, FL + 11, c - 12)) + line((c + 18, FL + 11, c - 12), (N, FL + 15, c - 14)), 3.4)
    # the walls it gnawed: ore left in veins round the tunnels, bites taken out of them, a polished floor
    for (x, y, z), st in list(d.S.blocks.items()):
        if st.endswith('air') or y <= FL: continue
        if any(d.air(x + a, y + b, z + e) and y + b < d.hm.get((x + a, z + e), 0) - 1 for a, b, e in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))):
            k = hsh(x // 2, y // 2, z // 2)
            if k < .07: d.put(x, y, z, 'nether_gold_ore')
            elif k < .13: d.put(x, y, z, 'nether_quartz_ore')
            elif k < .16: d.put(x, y, z, 'gilded_blackstone')
            if hsh(x, y, z) < .04: d.put(x, y, z, 'air')                       # a bite
    for (x, z), h in d.hm.items():
        if d.air(x, FL + 1, z): d.put(x, FL, z, 'smooth_basalt' if hsh(x, z, 9) < .7 else 'polished_basalt')
    for _ in range(14):
        x = rng.randint(c - 7, c + 7); z = rng.randint(c - 7, c + 7)
        if d.air(x, FL + 1, z): d.put(x, FL + 1, z, rng.choice(['nether_gold_ore', 'basalt', 'bone_block', 'blackstone']))   # chewed chunks spat out
    for (x, z) in [(c - 6, c - 6), (c + 6, c - 5), (c, c + 7)]: d.put(x, FL + 1, z, 'shroomlight')
    d.player(c + 2, c + 17)
    d.resident = (c, FL + 1, c)
    save(d, out, 'ore_gnawings', ('se', 'sw', 'ne'), cut=(FL + 7, 'se'))

# =====================================================================================================================
# Nightmare: Under-Roost (End). An outer island with a black nest cup hung beneath it on stalks of obsidian; a shaft through the island drops into it.
# =====================================================================================================================
def under_roost(out, real):
    rng = random.Random(61); N, H, c = 45, 46, 22; TOP = 38
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c); R = 17 + nz(x, z, 2.4) * 2
            if r > R: continue
            bottom = int(TOP - (R - r) * .55 - 2 + nz(x, z, 3) * 1.2)
            t = TOP + max(0, int(nz(x * .7, z * .7, 8) * 3))
            for y in range(max(TOP - 9, bottom), t + 1): d.put(x, y, z, 'end_stone')
            d.hm[(x, z)] = t
    # the cup under the island: a bowl of obsidian and crying obsidian, open on top to the island's underside, hung on four stalks
    CY = TOP - 22
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c)
            if r <= 11:
                depth = 5 * (1 - (r / 11) ** 2)
                yb = int(CY + 6 - depth)
                d.put(x, yb, z, 'obsidian' if hsh(x, z, 1) < .7 else 'crying_obsidian')
                if r > 9.6:
                    for y in range(yb, CY + 8): d.put(x, y, z, 'obsidian' if hsh(x, y, z) < .8 else 'crying_obsidian')
                elif hsh(x, z, 2) < .35: d.put(x, yb + 1, z, rng.choice(['chorus_plant', 'bone_block', 'black_carpet']))
    for a in (45, 135, 225, 315):
        for y in range(CY + 6, TOP - 6):
            x = int(round(c + 10 * math.cos(math.radians(a)))); z = int(round(c + 10 * math.sin(math.radians(a))))
            for p, q in ((0, 0), (1, 0), (0, 1)): d.put(x + p, y, z + q, 'obsidian' if hsh(x, y, a) < .85 else 'crying_obsidian')
    # chorus hanging from the island's belly into the cup
    for _ in range(40):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 12, c + 12)
        ys = [y for y in range(CY + 8, TOP) if not d.air(x, y, z)]
        if ys:
            y = min(ys) - 1
            for k in range(rng.randint(1, 4)): d.put(x, y - k, z, 'chorus_plant')
    # the shaft: from the island's top straight down into the cup
    for y in range(TOP - 12, TOP + 1):
        for x in range(c + 4, c + 8):
            for z in range(c - 2, c + 2):
                if math.hypot(x - c - 5.5, z - c + .5) <= 2.1: d.put(x, y, z, 'air')
    for a in range(0, 360, 20):
        x = int(round(c + 5.5 + 2.9 * math.cos(math.radians(a)))); z = int(round(c - .5 + 2.9 * math.sin(math.radians(a))))
        d.put(x, TOP, z, 'obsidian')
    # the top of the island: only claw marks and torn chorus tell anything is below
    for _ in range(18):
        x = rng.randint(c - 13, c + 13); z = rng.randint(c - 13, c + 13)
        if (x, z) in d.hm and d.air(x, TOP + 1, z) and math.hypot(x - c - 5.5, z - c) > 4:
            d.put(x, TOP + 1, z, rng.choice(['chorus_plant', 'chorus_flower', 'end_rod[facing=up]']))
    d.hm[(c, c)] = CY + 3
    d.player(c + 3, c + 3)
    d.resident = (c, CY + 3, c)
    save(d, out, 'under_roost', ('se', 'sw', 'ne'), cut=(CY + 9, 'se'))

# =====================================================================================================================
# Wave 3 (0.236.0): the other thirteen dens. Shared helpers first.
# =====================================================================================================================
def fill_ground(d, G, top='grass_block', sub='dirt', deep='stone', edge=None):
    """Flat ground over the whole square at height G (the den's own floor), dropping a block or two at the rim so it meets the land."""
    N = d.N; c = N // 2
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c)
            h = G - (1 if r > c - 2 + nz(x, z, 5) else 0)
            for y in range(h + 1): d.put(x, y, z, deep if y < h - 3 else sub if y < h else top)
            d.hm[(x, z)] = h

def stamp_top(d, x, z, st):
    if (x, z) in d.hm: d.put(x, d.hm[(x, z)], z, st)

def bones(d, rng, x0, z0, r, n, y=None, extra=()):
    """A scatter of remains on the floor: bone blocks, skulls, the odd extra."""
    for _ in range(n):
        x = x0 + rng.randint(-r, r); z = z0 + rng.randint(-r, r)
        yy = (d.hm.get((x, z), 0) + 1) if y is None else y
        if d.air(x, yy, z) and not d.air(x, yy - 1, z):
            d.put(x, yy, z, rng.choice(['bone_block', 'bone_block', f'skeleton_skull[rotation={rng.randint(0, 15)}]', 'bone_block[axis=x]'] + list(extra)))

def ribcage(d, x0, y0, z0, n, span, hgt, axis='z', st='bone_block'):
    """A big carcass: a spine and n pairs of arched ribs (scale prop)."""
    for k in range(n):
        p = k * 3
        s = span * (1 - abs(k - n / 2) / (n * .9)); hh = hgt * (1 - abs(k - n / 2) / (n * 1.1))
        for side in (-1, 1):
            for t in range(0, 22):
                a = t / 21 * math.pi * .85
                q = int(round(side * s * math.sin(a))); y = int(round(y0 + hh * (1 - math.cos(a)) / 2 + hh * .15 * math.sin(a)))
                if axis == 'z': d.put(x0 + q, y, z0 + p, st)
                else: d.put(x0 + p, y, z0 + q, st)
    for p in range(-2, n * 3 + 1):
        if axis == 'z': d.put(x0, y0, z0 + p, st)
        else: d.put(x0 + p, y0, z0, st)

def clump(x, y, z, pal, s=3, seed=4):
    """Material in clumps (no per-block speckle): one pick per 3x2x3 cell."""
    return pal[int(hsh(x // s * 7 + z // s, y // 2, seed) * len(pal))]

# =====================================================================================================================
# Plesioth: Tide Grotto (beaches, warm coasts). A sea cliff with a high arched mouth, half flooded inside; a kelp-and-driftwood nest on a raised
# shelf at the back, shed scales (prismarine) round it; a short swim west through a drowned passage comes up in an air pocket with a wreck's ribs.
# =====================================================================================================================
def tide_grotto(out, real):
    rng = random.Random(71); N, H, c = 45, 30, 22; G = 6; W = 5          # W: the water line inside
    d = Den(N, H, real)
    ROCK = ['stone', 'andesite', 'diorite', 'stone', 'tuff']
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, (z - c - 3) * 1.1)
            h = int(G + 15 * sm(20, 9, r) + nz(x, z, 4.1) * 2.2) if z < c + 12 else G - 1
            if z >= c + 12: h = max(2, int(G - (z - c - 12) * .5))      # the beach running out south, down to the sea
            for y in range(h + 1): d.put(x, y, z, 'sand' if (z >= c + 8 and y >= h - 2 and h <= G + 1) else clump(x, y, z, ROCK))
            d.hm[(x, z)] = h
    # the cliff's crown: pale calcite rim, grass and sea grass tufts on top
    for (x, z), h in d.hm.items():
        if h > G + 10:
            d.put(x, h, z, 'grass_block' if nz(x * 1.3, z * 1.3, 2) > -.2 else 'calcite')
            if d.hm.get((x, z + 1), 0) < h - 2: d.put(x, h, z, 'calcite'); d.put(x, h - 1, z, 'calcite')
    # the grotto: a domed hall carved out of the cliff, mouth to the south; flooded to W
    for x in range(N):
        for y in range(1, H):
            for z in range(N):
                q = ((x - c) / 10.5) ** 2 + ((y - 3) / 11) ** 2 + ((z - c + 1) / 10) ** 2 + nz3(x, y, z, 1.3) * .2
                mouth = abs(x - c) < 5.5 - max(0, y - 9) * .5 and z > c + 4 and 1 <= y < 13
                if q < 1:
                    d.put(x, y, z, ('water' if real else 'light_blue_stained_glass') if y <= W and y >= 2 else 'air')
                elif mouth and y > W: d.put(x, y, z, 'air')      # the mouth: a rock sill at the water line keeps the sea in the hall
    for x in range(N):        # the hall's floor under the water is sand and gravel
        for z in range(N):
            if d.get(x, 2, z) in ('water', 'light_blue_stained_glass'): d.put(x, 1, z, 'sand' if hsh(x, z, 2) < .6 else 'gravel')
    # the shelf: a raised dry ledge at the back of the hall, the nest on it
    for x in range(c - 7, c + 8):
        for z in range(c - 9, c - 3):
            if math.hypot((x - c) * .8, z - c + 6) < 5.5:
                for y in range(1, W + 2): d.put(x, y, z, clump(x, y, z, ROCK))
                d.put(x, W + 2, z, 'air'); d.put(x, W + 3, z, 'air')
    for x in range(c - 4, c + 5):
        for z in range(c - 8, c - 3):
            r = math.hypot((x - c) * .9, z - c + 5.5)
            if r < 3.8: d.put(x, W + 1, z, 'dried_kelp_block' if r < 2.4 else 'stripped_oak_log[axis=x]' if hsh(x, z, 1) < .5 else 'stripped_spruce_log[axis=z]')
            if 2.6 < r < 3.8 and hsh(x, z, 3) < .7: d.put(x, W + 2, z, 'stripped_oak_log[axis=z]' if hsh(x, z, 4) < .5 else 'dried_kelp_block')
    for (x, z) in ((c - 5, c - 4), (c + 5, c - 5), (c + 3, c - 3), (c - 2, c - 9)): d.put(x, W + 2, z, 'prismarine')      # shed scales
    d.put(c + 1, W + 2, c - 6, 'sniffer_egg')
    # inside: kelp and sea pickles under the water, drips of glow lichen on the roof (the only light), driftwood washed against the walls
    for _ in range(60):
        x = rng.randint(c - 10, c + 10); z = rng.randint(c - 9, c + 9)
        if d.get(x, 2, z) == 'water':
            k = rng.randint(1, W - 2)
            for t in range(k): d.put(x, 2 + t, z, 'kelp_plant' if t < k - 1 else 'kelp[age=25]')
        elif d.get(x, 2, z) == 'light_blue_stained_glass': d.put(x, 2, z, 'green_stained_glass')
    for _ in range(40):
        x = rng.randint(c - 10, c + 10); z = rng.randint(c - 10, c + 6)
        for y in range(H - 1, W, -1):
            if d.air(x, y, z) and not d.air(x, y + 1, z): d.put(x, y, z, 'glow_lichen[up=true]'); break
    for (x, z) in ((c - 9, c + 1), (c + 8, c - 1), (c + 6, c + 6)):
        for k in range(4): d.put(x + (k if x < c else -k), W + 1, z, 'stripped_spruce_log[axis=x]') if d.air(x + (k if x < c else -k), W + 1, z) else None
    # the drowned passage west and the air pocket at its end: a wreck's ribs and a skull where it dragged them
    for t in range(14):
        x = c - 10 - t; z = c - 2 + int(math.sin(t * .4) * 2)
        for a in (-1, 0, 1):
            for b in (2, 3):
                if real or True: d.put(x, b, z + a, 'water' if real else 'light_blue_stained_glass')
    px, pz = c - 19, c - 4
    for x in range(px - 4, px + 4):
        for y in range(2, 9):
            for z in range(pz - 4, pz + 5):
                q = ((x - px) / 4) ** 2 + ((y - 4) / 4.5) ** 2 + ((z - pz) / 4.5) ** 2
                if q < 1: d.put(x, y, z, ('water' if real else 'light_blue_stained_glass') if y <= 3 else 'air')
    for k in range(3):
        for y in range(4, 8 - k): d.put(px - 2 + k * 2, y, pz - 2, 'stripped_dark_oak_log')
    d.put(px - 1, 4, pz + 1, 'dark_oak_planks'); d.put(px, 4, pz + 1, 'dark_oak_slab'); d.put(px + 1, 4, pz, 'skeleton_skull[rotation=4]')
    d.put(px - 2, 4, pz + 2, 'bone_block')
    vines(d, rng, (c, c), 24, .5, G)
    d.hm[(c, c + 10)] = W
    d.player(c + 2, c + 15)
    d.resident = (c, W + 1, c + 2)
    save(d, out, 'tide_grotto', ('se', 'sw', 'ne'), cut=(W + 4, 'se'))

# =====================================================================================================================
# Nargacuga: Shadow Hollow (jungle, dark forest). A giant dark-oak trunk fallen across a dip, the dark under it its lair; claw slashes (three
# parallel stripped runs) down every standing trunk round it; tail spikes driven into the bark; its kill cache up in a crotch of the tallest
# trunk, reached by climbing the scored, vine-hung bark.
# =====================================================================================================================
def shadow_hollow(out, real):
    rng = random.Random(81); N, H, c = 43, 36, 21; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'podzol', 'dirt')
    for (x, z), h in list(d.hm.items()):
        r = math.hypot((x - c) * .7, z - c)
        if r < 8: h2 = G - int(sm(8, 2, r) * 3); [d.put(x, y, z, 'air') for y in range(h2 + 1, h + 1)]; d.hm[(x, z)] = h2; h = h2
        d.put(x, h, z, 'moss_block' if nz(x * 1.4, z * 1.4, 2) > .2 else 'podzol' if hsh(x, z, 1) < .6 else 'coarse_dirt')
    # the fallen giant: a trunk of radius 4 lying east-west over the dip, roots torn up at the west end, its crown smashed at the east
    TY = G + 4
    for x in range(3, N - 6):
        rr = 3.8 - max(0, x - 30) * .1
        for y in range(TY - 5, TY + 6):
            for z in range(c - 6, c + 7):
                q = math.hypot(y - TY, z - c)
                if q <= rr: d.put(x, y, z, 'dark_oak_log[axis=x]' if q > rr - 1.2 else 'stripped_dark_oak_log[axis=x]' if x in (3, 4) else 'dark_oak_log[axis=x]')
    for x in range(8, 30):           # hollow underneath: carve the dip out under the log so the lair is the dark below it
        for y in range(G - 3, TY - 2):
            for z in range(c - 5, c + 6):
                if math.hypot((x - 19) / 11, (z - c) / 5) < 1 and y > d.hm.get((x, z), 0): d.put(x, y, z, 'air')
    for a in range(0, 360, 30):      # the torn root plate at the west end
        for t in range(2, 9):
            y = int(round(TY + t * math.sin(math.radians(a)))); z = int(round(c + t * math.cos(math.radians(a))))
            if y > 0: d.put(2, y, z, 'rooted_dirt' if t < 5 else 'dark_oak_wood'); d.put(1, y, z, 'mangrove_roots') if t > 5 and hsh(a, t, 1) < .5 else None
    for x in range(33, N - 1):       # its smashed crown
        for y in range(G + 1, G + 9):
            for z in range(c - 7, c + 8):
                if hsh(x, y, z) < .5 and math.hypot(x - 37, y - G - 3, (z - c) * .8) < 6: d.put(x, y, z, 'dark_oak_leaves[persistent=true]')
    # standing trunks round it: tall dark oaks 2x2, each slashed by three parallel scores, tail spikes in some
    TRUNKS = [(6, 6), (35, 7), (8, 35), (33, 34), (20, 37)]
    for i, (tx, tz) in enumerate(TRUNKS):
        top = H - 6 if i == 0 else H - 10 - i
        for y in range(G, top):
            for a in (0, 1):
                for b in (0, 1): d.put(tx + a, y, tz + b, 'dark_oak_log')
        for y0 in range(top - 2, top + 4):
            for a in range(-4, 6):
                for b in range(-4, 6):
                    if hsh(tx + a, y0, tz + b) < .8 and math.hypot(a - .5, b - .5, (y0 - top) * 1.5) < 5: d.put(tx + a, y0, tz + b, 'dark_oak_leaves[persistent=true]')
        face = (tx + (2 if tx < c else -1), tz) if True else None
        sx = tx + 2 if tx < c else tx - 1
        for s in range(3):
            for y in range(G + 3 + s, G + 11 + s): d.put(sx, y, tz + (s % 2) * 0, 'stripped_dark_oak_log') if s == 0 else None
        for y in range(G + 2, G + 10): d.put(tx + (1 if tx < c else 0), y, tz + (2 if tz < c else -1), 'stripped_dark_oak_log')
        for y in range(G + 4, G + 12): d.put(tx + (0 if tx < c else 1), y, tz + (2 if tz < c else -1), 'stripped_dark_oak_log')
        if i % 2 == 0:
            for y in (G + 6, G + 9): d.put(tx + (2 if tx < c else -1), y, tz + 1, 'pointed_dripstone[vertical_direction=down,thickness=tip]')
    # a canopy over the whole hollow: dark at noon
    for x in range(N):
        for z in range(N):
            if hsh(x, z, 7) < .78 and nz(x * .6, z * .6, 11) > -.35:
                y = H - 9 + int(nz(x, z, 12) * 2)
                if d.air(x, y, z): d.put(x, y, z, 'dark_oak_leaves[persistent=true]')
    # the cache in the first trunk's crotch: a platform of branches up top with what it carried up
    tx, tz = TRUNKS[0]; cy = H - 8
    for a in range(-3, 5):
        for b in range(-3, 5):
            if math.hypot(a - .5, b - .5) < 3.6: d.put(tx + a, cy, tz + b, 'dark_oak_log[axis=x]' if (a + b) % 2 else 'dark_oak_log[axis=z]')
    for (a, b) in ((2, 0), (-1, 2), (1, -2)): d.put(tx + a, cy + 1, tz + b, 'bone_block')
    d.put(tx, cy + 1, tz + 3, 'skeleton_skull[rotation=8]')
    for y in range(G + 1, cy):
        for (a, b, f) in ((-1, 0, 'east'), (0, -1, 'south')): d.put(tx + a, y, tz + b, f'vine[{f}=true]') if hsh(y, a, b) < .85 else None
    # under the log: its bed of torn leaves, remains, no light
    bones(d, rng, 19, c, 6, 16)
    for x in range(12, 27):
        for z in range(c - 3, c + 4):
            h = d.hm.get((x, z), 0)
            if d.air(x, h + 1, z) and hsh(x, z, 9) < .4: d.put(x, h + 1, z, 'dark_oak_leaves[persistent=true]')
    for _ in range(30):
        x = rng.randint(1, N - 2); z = rng.randint(1, N - 2); h = d.hm[(x, z)]
        if d.air(x, h + 1, z) and abs(z - c) > 7: d.put(x, h + 1, z, rng.choice(['fern', 'large_fern[half=lower]', 'brown_mushroom', 'moss_carpet']))
    d.player(c + 2, c + 12)
    d.resident = (19, d.hm[(19, c)] + 1, c)
    save(d, out, 'shadow_hollow', ('se', 'sw', 'ne'), cut=(TY - 1, 'se'))

# =====================================================================================================================
# Zamtrios: Floe Hole (snowy beach, frozen shores). A shelf of sea ice heaved into pressure ridges; a round breathing hole of black water in it;
# under the ice a drowned cave, and off it a dry shelf (air under the ice) where it hauls out: its nest of bones and frozen fish.
# =====================================================================================================================
def floe_hole(out, real):
    rng = random.Random(91); N, H, c = 41, 22, 20; G = 12
    d = Den(N, H, real)
    WAT = 'water' if real else 'blue_stained_glass'
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c)
            for y in range(G - 2): d.put(x, y, z, 'stone' if y < 3 else 'gravel' if y < 4 else WAT)
            d.put(x, G - 2, z, 'packed_ice'); d.put(x, G - 1, z, 'packed_ice' if hsh(x, z, 1) < .5 else 'ice')
            d.put(x, G, z, 'snow_block'); d.hm[(x, z)] = G
            if r > c - 1: [d.put(x, y, z, 'stone') for y in range(3, G - 2)]     # the walls of the den's own water
    # pressure ridges: broken plates of ice heaved up in lines across the floe
    for (ax, az, L, ang) in ((8, 8, 18, 20), (26, 30, 14, -35), (30, 6, 12, 80)):
        for t in range(L):
            x = int(ax + t * math.cos(math.radians(ang))); z = int(az + t * math.sin(math.radians(ang)))
            hgt = 1 + int(2.5 * math.sin(t / L * math.pi) + hsh(x, z, 3) * 1.5)
            for y in range(G + 1, G + 1 + hgt):
                d.put(x, y, z, 'packed_ice' if hsh(x, y, z) < .6 else 'blue_ice'); d.hm[(x, z)] = y
            d.put(x, G + 1 + hgt, z, 'snow[layers=3]')
    # the breathing hole: round, ringed with blue ice where it heaves itself out, its rim scored
    hx, hz = c, c + 4
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - hx, z - hz)
            if r < 3.2: [d.put(x, y, z, WAT) for y in range(G - 2, G)]; d.put(x, G, z, 'air'); d.hm[(x, z)] = G - 1
            elif r < 4.6: d.put(x, G, z, 'blue_ice' if hsh(x, z, 5) < .7 else 'packed_ice')
    # the haul-out: a dry pocket under the ice off the north side of the water, reached by swimming down and along
    sx, sz = c - 1, c - 8
    for x in range(sx - 6, sx + 7):
        for y in range(4, G - 2):
            for z in range(sz - 4, sz + 5):
                q = ((x - sx) / 6) ** 2 + ((z - sz) / 4.5) ** 2
                if q < 1:
                    if y == 4 or y == 5: d.put(x, y, z, 'packed_ice' if y == 4 else 'snow_block')
                    else: d.put(x, y, z, 'air')
    for z in range(sz + 4, hz - 2):           # the ramp out of the water up onto it
        for x in range(sx - 1, sx + 2):
            for y in range(4, G - 2): d.put(x, y, z, WAT if y <= 6 else 'air')
            d.put(x, 6 if z < sz + 7 else 5, z, 'packed_ice')
    for (a, b) in ((-3, -1), (2, -2), (4, 1), (-1, 2)): d.put(sx + a, 6, sz + b, 'bone_block')
    d.put(sx, 6, sz - 1, 'sniffer_egg'); d.put(sx - 2, 6, sz + 1, 'skeleton_skull[rotation=2]')
    for (a, b) in ((-4, 0), (3, -3), (5, 2)): d.put(sx + a, 6, sz + b, 'ice')                # frozen fish: ice blocks with a skull in them, not
    for _ in range(18):                                                                     # fake fish entities
        x = sx + rng.randint(-5, 5); z = sz + rng.randint(-3, 3)
        if d.air(x, G - 3, z): d.put(x, G - 3, z, 'pointed_dripstone[vertical_direction=down,thickness=tip]') if hsh(x, z, 8) < .3 else d.put(x, G - 3, z, 'blue_ice') if hsh(x, z, 9) < .3 else None
    # seal carcasses on the ice round the hole: what it hunts
    ribcage(d, c + 7, G + 1, c + 1, 3, 2.2, 3, axis='z')
    bones(d, rng, hx, hz, 6, 10)
    for _ in range(40):
        x = rng.randint(1, N - 2); z = rng.randint(1, N - 2)
        if d.get(x, G, z) == 'snow_block' and d.air(x, G + 1, z): d.put(x, G + 1, z, f'snow[layers={rng.randint(1, 3)}]')
    d.player(c + 7, c + 12)
    d.resident = (hx, G - 1, hz - 1)
    save(d, out, 'floe_hole', ('se', 'sw', 'ne'), cut=(G - 3, 'se'))

# =====================================================================================================================
# Rhenokaika: Rubbing Rock (savanna). Subtle: a lone granite outcrop, worn glassy on its south face and gouged with horn grooves; the grass trampled
# flat in a ring round it; an acacia snapped by a charge, its crown on the ground; the bleached skull of a rival at the foot.
# =====================================================================================================================
def rubbing_rock(out, real):
    rng = random.Random(101); N, H, c = 33, 22, 16; G = 3
    d = Den(N, H, real)
    fill_ground(d, G)
    ROCK = ['granite', 'granite', 'stone', 'granite', 'andesite']
    for x in range(N):
        for z in range(N):
            q = math.hypot((x - c) / 6.5, (z - c + 2) / 4.8)
            if q < 1:
                top = G + int(12 * (1 - q * q) ** .6 + nz(x, z, 2) * 1.5)
                for y in range(G, top + 1): d.put(x, y, z, clump(x, y, z, ROCK, 2, 9))
                d.hm[(x, z)] = top
    # the worn face: the south skin of the rock polished smooth where it rubs, horn gouges cut sideways through it
    for x in range(c - 7, c + 8):
        for y in range(G + 1, H):
            for z in range(c - 6, c + 6):
                if not d.air(x, y, z) and d.air(x, y, z + 1):
                    d.put(x, y, z, 'polished_granite' if y < G + 8 else 'smooth_red_sandstone' if hsh(x, y, 2) < .2 else d.get(x, y, z))
    for (y0, x0, L) in ((G + 3, c - 4, 7), (G + 5, c - 2, 6), (G + 4, c + 1, 5)):
        for k in range(L):
            for z in range(c - 6, c + 7):
                if not d.air(x0 + k, y0, z) and d.air(x0 + k, y0, z + 1): d.put(x0 + k, y0, z, 'air'); break
    # trampled ring
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, z - c + 1)
        if 7 < r < 12 + nz(x, z, 4) and h == G: d.put(x, G, z, 'dirt_path' if hsh(x, z, 5) < .5 else 'coarse_dirt')
        elif r >= 12 and h == G and hsh(x, z, 6) < .4: d.put(x, G + 1, z, 'grass' if hsh(x, z, 7) < .8 else 'dead_bush')
    # the snapped acacia: a stump with a splintered top, its trunk and crown thrown down to the north-east
    sx, sz = c + 10, c + 9
    for y in range(G + 1, G + 4): d.put(sx, y, sz, 'acacia_log')
    d.put(sx, G + 4, sz, 'stripped_acacia_log')
    for k in range(1, 9): d.put(sx - k, G + 1 if k < 6 else G + 2, sz - k // 2, 'acacia_log[axis=x]')
    for a in range(-3, 4):
        for b in range(-2, 3):
            for y in (G + 2, G + 3):
                if hsh(a, b, y) < .7: d.put(sx - 10 + a, y, sz - 5 + b, 'acacia_leaves[persistent=true]')
    d.put(c - 2, G + 1, c + 6, 'skeleton_skull[rotation=7]'); d.put(c - 3, G + 1, c + 6, 'bone_block[axis=x]'); d.put(c + 4, G + 1, c + 7, 'bone_block')
    d.player(c - 5, c + 10)
    d.resident = (c, G + 1, c + 8)
    save(d, out, 'rubbing_rock', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Basarios: Boulder Field (stony peaks, stony shore, gravelly hills). A slope of boulders; one at the top is the sleeping beast (the resident sits
# in its place); stone bitten in round bites; ore veins in the boulders gnawed half away; under the biggest boulder a hollow where it gnaws.
# =====================================================================================================================
def boulder_field(out, real):
    rng = random.Random(111); N, H, c = 43, 28, 21; G = 3
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            h = G + int(max(0, (c - z) * .45) + nz(x, z, 1) * 1.5)          # the slope rising north
            for y in range(h + 1): d.put(x, y, z, clump(x, y, z, ['stone', 'andesite', 'gravel', 'stone', 'tuff']) if y < h - 1 else 'dirt' if y < h else
                                         'grass_block' if nz(x * 1.3, z * 1.3, 2) > -.25 else 'gravel' if hsh(x, z, 2) < .5 else 'coarse_dirt')
            d.hm[(x, z)] = h
    PAL = [['stone', 'cobblestone', 'andesite'], ['tuff', 'andesite', 'stone'], ['stone', 'mossy_cobblestone', 'cobblestone']]
    bould = []
    for _ in range(26):
        x = rng.randint(4, N - 5); z = rng.randint(4, N - 5); r = rng.uniform(1.6, 3.6)
        if any(math.hypot(x - a, z - b) < r + q - .5 for a, b, q in bould): continue
        bould.append((x, z, r))
    bould.append((c, c - 6, 6.2))     # the big one, its hollow underneath
    for i, (x0, z0, r) in enumerate(bould):
        pal = PAL[i % 3]; y0 = d.hm[(x0, z0)] + r * .55
        d.ball(x0, y0, z0, r, lambda x0=x0, pal=pal: rng.choice(pal), yk=1.15, only_air=False)
        for _ in range(int(r)):        # a vein in it, bitten
            vx, vy, vz = x0 + rng.randint(-1, 1), int(y0 + rng.uniform(-r * .3, r * .5)), z0 + rng.randint(-1, 1)
            d.put(vx, vy, vz, rng.choice(['coal_ore', 'iron_ore', 'copper_ore']))
        a = rng.uniform(0, math.pi * 2)       # a round bite out of its side
        d.ball(x0 + math.cos(a) * r, y0 + .5, z0 + math.sin(a) * r, max(1.2, r * .45), 'air', only_air=False)
        for (x, z) in [(x, z) for x in range(int(x0 - r), int(x0 + r + 1)) for z in range(int(z0 - r), int(z0 + r + 1))]:
            for y in range(H - 1, 0, -1):
                if not d.air(x, y, z): d.hm[(x, z)] = max(d.hm.get((x, z), 0), y); break
    for (x0, z0, r) in bould:         # moss on the boulders' crowns, their undersides darker: each reads as one stone
        for x in range(int(x0 - r - 1), int(x0 + r + 2)):
            for z in range(int(z0 - r - 1), int(z0 + r + 2)):
                if math.hypot(x - x0, z - z0) < r * .75 and nz(x * 1.5, z * 1.5, x0) > -.1:
                    for y in range(H - 1, 0, -1):
                        if not d.air(x, y, z): d.put(x, y, z, 'moss_block') if not d.get(x, y, z).endswith('ore') else None; break
    # the hollow under the big boulder: open to the south, gnawed walls, its bed of gravel and spat-out stone chips
    bx, bz = c, c - 6; by = d.hm[(bx, bz + 6)]
    for x in range(bx - 4, bx + 5):
        for y in range(by - 1, by + 4):
            for z in range(bz - 3, bz + 8):
                if ((x - bx) / 4) ** 2 + ((y - by - 1) / 3) ** 2 + ((z - bz) / 4) ** 2 < 1 or (abs(x - bx) < 2 and z > bz and y < by + 3 and y >= by): d.put(x, y, z, 'air')
    for x in range(bx - 3, bx + 4):
        for z in range(bz - 3, bz + 3): d.put(x, by - 2, z, 'gravel' if hsh(x, z, 5) < .6 else 'cobblestone')
    bones(d, rng, bx, bz, 2, 6, y=by - 1)
    d.put(bx + 2, by - 1, bz - 1, 'raw_iron_block'); d.put(bx - 2, by - 1, bz, 'coal_block')    # bitten-down lumps it's gnawing
    vines(d, rng, (c, c), 22, .15, G)
    d.player(c + 6, c + 12)
    d.resident = (c - 9, d.hm[(c - 9, c - 2)] + 1, c - 2)
    save(d, out, 'boulder_field', ('se', 'sw', 'ne'), cut=(by + 1, 'se'))

# =====================================================================================================================
# Tetsucabra: Boulder Pond (crimson forest, nether wastes). A lava pond in a fungus-ringed hollow; trenches its tusks dragged through the nylium
# radiating from it; the boulders it dug up stacked in a pile ready to throw; shroomlights in the huge fungi the only warm light.
# =====================================================================================================================
def boulder_pond(out, real):
    rng = random.Random(121); N, H, c = 43, 30, 21; G = 4
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c)
            h = G + int(sm(9, 18, r) * 3 + nz(x, z, 2) * 1.2)
            for y in range(h + 1): d.put(x, y, z, 'netherrack' if y < h else 'crimson_nylium' if nz(x * 1.2, z * 1.2, 3) > -.3 else 'netherrack')
            d.hm[(x, z)] = h
            if r < 7 + nz(x, z, 4):
                d.put(x, G, z, d.lava()); d.put(x, G - 1, z, d.lava()); d.put(x, G - 2, z, 'blackstone'); d.hm[(x, z)] = G - 1
                for y in range(G + 1, h + 1): d.put(x, y, z, 'air')
            elif r < 9: d.put(x, d.hm[(x, z)], z, 'soul_soil' if hsh(x, z, 5) < .6 else 'blackstone')
    # tusk trenches: five furrows from the pond's edge outward, rubble thrown up along them
    for a in (15, 85, 160, 230, 300):
        for t in range(9, 20):
            x = int(round(c + t * math.cos(math.radians(a)))); z = int(round(c + t * math.sin(math.radians(a))))
            for o in (0, 1):
                xx, zz = x + (o if abs(math.sin(math.radians(a))) > .7 else 0), z + (o if abs(math.sin(math.radians(a))) <= .7 else 0)
                if (xx, zz) in d.hm: h = d.hm[(xx, zz)]; d.put(xx, h, zz, 'air'); d.put(xx, h - 1, zz, 'soul_soil'); d.hm[(xx, zz)] = h - 1
            if hsh(t, a, 1) < .5: stamp_top(d, x + 2, z - 1, 'netherrack')
    # the boulder pile: dug-up spheres of netherrack and blackstone stacked against the east rim
    for (x, z, y, r) in ((c + 12, c - 3, 0, 2.6), (c + 14, c + 1, 0, 2.3), (c + 12, c + 4, 0, 2.2), (c + 13, c + 1, 3.4, 2.1), (c + 11, c - 1, 2.6, 1.8)):
        yy = d.hm[(x, z)] + r * .6 + y
        d.ball(x, yy, z, r, lambda: rng.choice(['netherrack', 'blackstone', 'netherrack', 'gilded_blackstone' if False else 'blackstone', 'magma_block']), yk=1.1)
    # huge crimson fungi round the hollow (stem, wart cap, shroomlight under it), weeping vines down
    for (fx, fz, hgt) in ((5, 7, 13), (34, 33, 11), (6, 34, 9), (36, 8, 12)):
        y0 = d.hm[(fx, fz)]
        for y in range(y0 + 1, y0 + hgt):
            for a in (0, 1):
                for b in (0, 1): d.put(fx + a, y, fz + b, 'crimson_stem')
        for a in range(-4, 6):
            for b in range(-4, 6):
                q = math.hypot(a - .5, b - .5)
                for y in range(y0 + hgt - 2, y0 + hgt + 2):
                    if q < 4.6 - (y - y0 - hgt + 2) * .9 and (q > 3 or y >= y0 + hgt): d.put(fx + a, y, fz + b, 'shroomlight' if hsh(a, b, y) < .08 else 'nether_wart_block')
                if 3.4 < q < 4.6 and hsh(a, b, 2) < .4:
                    for k in range(rng.randint(1, 5)): d.put(fx + a, y0 + hgt - 3 - k, fz + b, 'weeping_vines_plant' if k < 4 else 'weeping_vines')
    for _ in range(40):
        x = rng.randint(1, N - 2); z = rng.randint(1, N - 2); h = d.hm[(x, z)]
        if d.get(x, h, z) == 'crimson_nylium' and d.air(x, h + 1, z): d.put(x, h + 1, z, rng.choice(['crimson_roots', 'crimson_fungus', 'crimson_roots']))
    bones(d, rng, c - 10, c + 4, 4, 10)
    ribcage(d, c - 11, G + 2, c - 4, 3, 2.5, 4, axis='x', st='bone_block')
    d.player(c - 4, c + 13)
    d.resident = (c, G + 1, c + 10)
    save(d, out, 'boulder_pond', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Anjanath: Trample Clearing (jungle, old-growth taiga). Trunks snapped off at house height round a stamped clearing; the tops lying where they
# fell; scorch rings from its breath; a bone pit where it caches kills; its nest under a mossy rock overhang at the north.
# =====================================================================================================================
def trample_clearing(out, real):
    rng = random.Random(131); N, H, c = 45, 34, 22; G = 4
    d = Den(N, H, real)
    fill_ground(d, G)
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, z - c)
        if r < 15 + nz(x, z, 2) * 2: d.put(x, h, z, 'coarse_dirt' if hsh(x, z, 1) < .45 else 'rooted_dirt' if hsh(x, z, 2) < .3 else 'grass_block')
        elif hsh(x, z, 3) < .5: d.put(x, h + 1, z, rng.choice(['fern', 'grass', 'large_fern[half=lower]']))
    # the overhang: a mossy rock shelf on the north edge with a nest of torn branches under it
    for x in range(c - 10, c + 11):
        for z in range(1, 12):
            q = abs(x - c) / 10
            top = G + int(13 - q * 6 + nz(x, z, 4))
            back = 3 + int(q * 4)
            if z < back + 5:
                for y in range(G, top + 1):
                    hollow = z >= back and y < G + 6 - q * 3 and abs(x - c) < 7
                    if not hollow: d.put(x, y, z, clump(x, y, z, ['stone', 'mossy_cobblestone', 'andesite', 'stone']))
                d.put(x, top, z, 'moss_block'); d.hm[(x, z)] = top
    for x in range(c - 4, c + 5):
        for z in range(6, 11):
            if math.hypot(x - c, (z - 8) * 1.4) < 4: d.put(x, G + 1, z, 'jungle_log[axis=x]' if hsh(x, z, 6) < .4 else 'hay_block' if hsh(x, z, 7) < .5 else 'jungle_leaves[persistent=true]')
    d.put(c, G + 2, 8, 'sniffer_egg')
    vines(d, rng, (c, 6), 14, .6, G)
    # snapped trunks: jungle 2x2 stumps with jagged tops, their upper halves thrown down beside them
    for (sx, sz, hgt, ang) in ((5, 22, 9, 30), (38, 16, 11, 200), (9, 38, 7, 310), (36, 38, 10, 150), (22, 41, 6, 260)):
        for y in range(G + 1, G + hgt + 1):
            for a in (0, 1):
                for b in (0, 1):
                    if y < G + hgt - 1 or hsh(a, b, y + sx) < .5: d.put(sx + a, y, sz + b, 'jungle_log' if y < G + hgt - 1 else 'stripped_jungle_log')
        ca, sa = math.cos(math.radians(ang)), math.sin(math.radians(ang))
        for k in range(2, 13):
            x = int(round(sx + k * ca)); z = int(round(sz + k * sa))
            ax = 'x' if abs(ca) > abs(sa) else 'z'
            d.put(x, G + 1, z, f'jungle_log[axis={ax}]'); d.put(x + (0 if ax == 'x' else 1), G + 1, z + (1 if ax == 'x' else 0), f'jungle_log[axis={ax}]')
        ex, ez = int(sx + 14 * ca), int(sz + 14 * sa)
        d.ball(ex, G + 2, ez, 2.8, 'jungle_leaves[persistent=true]')
    # scorch rings from its breath: three burnt rings on the clearing floor, a charred stump in one
    for (rx, rz, rr) in ((c - 6, c + 4, 3.4), (c + 7, c + 6, 2.8), (c + 2, c - 3, 2.4)):
        for (x, z), h in d.hm.items():
            q = math.hypot(x - rx, z - rz)
            if q < rr: d.put(x, h, z, 'blackstone' if q > rr - 1.3 else 'coarse_dirt' if hsh(x, z, 9) < .5 else 'basalt')
            if q < rr and d.air(x, h + 1, z) and hsh(x, z, 10) < .2: d.put(x, h + 1, z, 'dead_bush')
    # the bone pit: a dug hollow on the east side heaped with what it brought back
    px, pz = c + 9, c - 6
    for (x, z), h in list(d.hm.items()):
        q = math.hypot(x - px, z - pz)
        if q < 4:
            dep = int(3 * (1 - q / 4)) + 1
            for y in range(h - dep + 1, h + 1): d.put(x, y, z, 'air')
            d.put(x, h - dep, z, 'coarse_dirt'); d.hm[(x, z)] = h - dep
    bones(d, rng, px, pz, 3, 22)
    ribcage(d, c - 14, G + 1, c - 4, 4, 3.6, 6, axis='z')
    d.player(c + 2, c + 14)
    d.resident = (c, G + 1, c + 4)
    save(d, out, 'trample_clearing', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Jyuratodus: Mud Mire (swamps). A mud lake of soft mud with mud mounds where it surfaces, open puddles of brown water, mangrove roots round its
# shore; a boat half sunk in the mud; under the mud, a sealed hollow (dig down from the mounds) where it drags what it drowns.
# =====================================================================================================================
def mud_mire(out, real):
    rng = random.Random(141); N, H, c = 43, 22, 21; G = 6
    d = Den(N, H, real)
    WAT = 'water' if real else 'brown_stained_glass'
    fill_ground(d, G, 'grass_block', 'mud')
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, (z - c) * 1.2)
        if r < 15 + nz(x, z, 3) * 2:
            for y in range(G - 3, G + 1): d.put(x, y, z, 'mud')
            if nz(x * 1.6, z * 1.6, 4) > .3 and r < 12: d.put(x, G, z, WAT); d.put(x, G - 1, z, 'mud')
            elif hsh(x, z, 5) < .15 and r < 13: d.put(x, G + 1, z, 'mud')
        elif r < 19:
            d.put(x, G, z, 'mud' if hsh(x, z, 6) < .5 else 'muddy_mangrove_roots')
            if hsh(x, z, 7) < .2: d.put(x, G + 1, z, 'mangrove_roots'); d.put(x, G + 2, z, 'mangrove_roots') if hsh(x, z, 8) < .5 else None
    # mounds where it heaves up: low domes of mud with packed mud crusts
    for (mx, mz, r) in ((c - 5, c - 3, 2.6), (c + 6, c + 2, 2.2), (c - 1, c + 6, 1.8)):
        d.ball(mx, G, mz, r, lambda: 'mud' if rng.random() < .6 else 'packed_mud', yk=1.8)
    # half-sunk boat: an oak hull tilted into the mud, its stern up
    bx, bz = c + 4, c - 8
    for k in range(9):
        y = G + (1 if k > 4 else 0) + (1 if k > 7 else 0)
        for a in (-1, 0, 1):
            st = 'oak_planks' if a == 0 else f'oak_stairs[facing={"east" if a < 0 else "west"}]'
            if not (k < 3 and a == 0): d.put(bx + a, y, bz + k, st)
        if k in (2, 5): d.put(bx, y + 1, bz + k, 'oak_slab')
    d.put(bx, G + 3, bz + 8, 'oak_fence')
    # the sealed hollow beneath: a pocket in the mud under the mounds, its walls packed mud, remains inside, no way in but down
    hx, hz = c - 4, c - 2
    for x in range(hx - 4, hx + 5):
        for y in range(1, G - 2):
            for z in range(hz - 3, hz + 4):
                if ((x - hx) / 4) ** 2 + ((y - 2.5) / 2.2) ** 2 + ((z - hz) / 3) ** 2 < 1: d.put(x, y, z, 'air')
                elif d.get(x, y, z) not in (None,) and ((x - hx) / 5) ** 2 + ((y - 2.5) / 3) ** 2 + ((z - hz) / 4) ** 2 < 1: d.put(x, y, z, 'packed_mud')
    bones(d, rng, hx, hz, 3, 10, y=2)
    d.put(hx + 1, 2, hz, 'sniffer_egg')
    for _ in range(36):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3)
        if d.get(x, G, z) == WAT and d.air(x, G + 1, z) and hsh(x, z, 9) < .4: d.put(x, G + 1, z, 'lily_pad')
    ribcage(d, c + 9, G, c + 5, 3, 2.4, 3, axis='z')
    d.player(c - 2, c + 15)
    d.resident = (c, G + 1, c)
    save(d, out, 'mud_mire', ('se', 'sw', 'ne'), cut=(G - 1, 'se'))

# =====================================================================================================================
# Great Jagras: Swallow Grove (jungle, forest). A scavenger's feeding ground: a thicket pressed flat into a ring of broken bushes, bone piles where
# it brings up what it swallowed, a carcass half gone; little more.
# =====================================================================================================================
def swallow_grove(out, real):
    rng = random.Random(151); N, H, c = 37, 20, 18; G = 3
    d = Den(N, H, real)
    fill_ground(d, G)
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, z - c)
        R = 10 + nz(x, z, 2) * 1.5
        if r < R: d.put(x, h, z, 'rooted_dirt' if hsh(x, z, 1) < .3 else 'coarse_dirt' if hsh(x, z, 2) < .5 else 'grass_block')
        elif r < R + 5:
            hh = 2 + int(hsh(x, z, 3) * 2)
            for y in range(G + 1, G + 1 + hh): d.put(x, y, z, 'jungle_leaves[persistent=true]' if hsh(x, y, z) < .5 else 'azalea_leaves[persistent=true]' if hsh(x, y, 6) < .5 else 'oak_leaves[persistent=true]')
        elif hsh(x, z, 4) < .5: d.put(x, G + 1, z, rng.choice(['fern', 'grass']))
    # pushed-flat bushes inside the ring (leaf carpets of crushed brush) and the paths it pushed through on two sides
    for (x, z), h in d.hm.items():
        r = math.hypot(x - c, z - c)
        if 6 < r < 10 and hsh(x, z, 5) < .35 and d.air(x, h + 1, z): d.put(x, h + 1, z, 'moss_carpet')
    for a in (100, 330):
        for t in range(8, 17):
            for o in (-1, 0, 1):
                x = int(round(c + t * math.cos(math.radians(a)) + o * math.sin(math.radians(a)))); z = int(round(c + t * math.sin(math.radians(a)) - o * math.cos(math.radians(a))))
                for y in range(G + 1, G + 4): d.put(x, y, z, 'air')
                stamp_top(d, x, z, 'coarse_dirt')
    # the carcass half gone: a big ribcage with flesh left on one end (nether wart blocks), bone piles of brought-up meals
    ribcage(d, c - 2, G + 1, c - 4, 4, 3.4, 5.5, axis='z')
    for (x, y, z) in ((c - 2, G + 1, c + 6), (c - 1, G + 1, c + 6), (c - 3, G + 1, c + 7), (c - 2, G + 2, c + 7), (c - 2, G + 1, c + 8)): d.put(x, y, z, 'nether_wart_block')
    for (px, pz) in ((c + 5, c - 5), (c + 6, c + 4), (c - 7, c + 2)):
        d.ball(px, G + .6, pz, 1.7, lambda: rng.choice(['bone_block', 'bone_block', 'bone_block[axis=x]', 'bone_block[axis=z]']), yk=1.4)
        bones(d, rng, px, pz, 2, 4)
    d.player(c + 6, c + 9)
    d.resident = (c + 2, G + 1, c + 1)
    save(d, out, 'swallow_grove', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Zinogre: Storm Crag (grove, windswept forest, taiga). A high crag off the forest floor; a ledge path winds up its south and east faces; on top a
# spruce split by lightning, scorched rock, copper weathered green and a lightning rod that draws the storms it feeds on; at night motes of
# thunderbug light (froglights tucked in the rock) show the crag from far off.
# =====================================================================================================================
def storm_crag(out, real):
    rng = random.Random(161); N, H, c = 41, 44, 20; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'podzol', 'dirt')
    BANDS = ['stone', 'andesite', 'stone', 'tuff', 'stone', 'deepslate']
    TOP = G + 26
    for x in range(N):
        for z in range(N):
            q = math.hypot((x - c) / 11, (z - c + 2) / 9.5)
            if q < 1:
                t = int(G + (TOP - G) * sm(1, .45, q) + nz(x, z, 3) * 2)
                for y in range(G, t + 1): d.put(x, y, z, BANDS[int((y + nz(x * .4, z * .4, 1) * 2) / 4) % len(BANDS)])
                d.hm[(x, z)] = t
    # the ledge path: a shelf cut round the crag rising from the south-west foot to the summit, two blocks wide
    for i in range(200):
        a = math.radians(200 + i * 1.6)
        y = G + 1 + int(i * (TOP - G - 2) / 200)
        rr = 10.2 - i * .022
        for w in (0, 1):
            x = int(round(c + (rr - w) * math.cos(a))); z = int(round(c - 2 + (rr - w) * .86 * math.sin(a)))
            d.put(x, y, z, 'coarse_dirt' if w == 0 or hsh(x, y, 1) < .5 else 'gravel')
            for k in range(1, 4): d.put(x, y + k, z, 'air')
    beast_way(d, 'storm_crag')          # its way up first: the summit is dressed on what the cut leaves
    for (x, z) in list(d.hm):
        d.hm[(x, z)] = max([y for y in range(H) if not d.air(x, y, z)] + [0])
    # the summit: scorched rock, weathered copper seams, the split spruce, a lightning rod
    for (x, z), h in d.hm.items():
        if h >= TOP - 2:
            r = math.hypot(x - c, z - c + 2)
            d.put(x, h, z, 'blackstone' if r < 3 + nz(x, z, 5) else 'calcite' if r > 6 else 'stone')
            if hsh(x, z, 6) < .12: d.put(x, h - 1, z, 'oxidized_copper'); d.put(x, h, z, 'weathered_copper')
    sx, sz = c + 2, c - 3; sy = d.hm[(sx, sz)]
    for y in range(sy + 1, sy + 9):
        sp = max(0, y - sy - 3) // 2
        d.put(sx - sp, y, sz, 'stripped_spruce_log' if y > sy + 3 else 'spruce_log'); d.put(sx + 1 + sp, y, sz, 'stripped_spruce_log' if y > sy + 3 else 'spruce_log')
    for y in range(sy + 1, sy + 4): d.put(sx, y, sz + 1, 'basalt'); d.put(sx + 1, y, sz + 1, 'spruce_log')
    for (a, b, y) in ((-3, 0, 8), (4, 0, 8), (-4, 1, 9), (5, -1, 9)):
        d.put(sx + a, sy + y, sz + b, 'spruce_leaves[persistent=true]'); d.put(sx + a, sy + y + 1, sz + b, 'spruce_leaves[persistent=true]')
    d.put(c - 2, d.hm[(c - 2, c - 2)] + 1, c - 2, 'lightning_rod[facing=up]')
    bones(d, rng, c - 5, c - 5, 2, 6, extra=('skeleton_skull[rotation=4]',))      # off to the summit's edge: its resting spot stays clear
    # thunderbugs: froglights tucked into the crag's faces and the forest round it (they glow at night, so the crag shows from far)
    for _ in range(26):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3)
        for y in range(H - 1, G, -1):
            if not d.air(x, y, z):
                if d.air(x, y + 1, z) and hsh(x, z, 7) < .5: d.put(x, y + 1, z, 'glow_lichen[down=true]')
                elif y > G + 3: d.put(x, y, z, 'verdant_froglight')
                break
    # the forest at its foot: spruce trunks, some scorched black
    for (tx, tz) in ((3, 4), (36, 5), (4, 35), (36, 34), (20, 38)):
        h = d.hm[(tx, tz)]
        for y in range(h + 1, h + 13): d.put(tx, y, tz, 'spruce_log' if (tx + tz) % 3 else 'basalt')
        for y in range(h + 6, h + 15):
            rr = (h + 15 - y) * .35
            for a in range(-3, 4):
                for b in range(-3, 4):
                    if math.hypot(a, b) <= rr and (a or b): d.put(tx + a, y, tz + b, 'spruce_leaves[persistent=true]')
    vines(d, rng, (c, c), 18, .25, G + 4)
    d.player(c - 8, c + 9)
    d.resident = (c - 1, d.hm[(c - 1, c)] + 1, c)
    save(d, out, 'storm_crag', ('se', 'sw', 'ne'))

# =====================================================================================================================
# Great Girros: Girros Warren (caves, placed under the surface). A dripstone chamber riddled with the pack's burrows; prey left paralysed and half
# eaten; the shiny things they hoard (amethyst, glow berries' light, quartz). Its one way in from above is a sinkhole of loose gravel and roots.
# =====================================================================================================================
def girros_warren(out, real):
    rng = random.Random(171); N, H, c = 39, 34, 19; SURF = 27
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            for y in range(SURF + 1): d.put(x, y, z, 'grass_block' if y == SURF else 'dirt' if y > SURF - 3 else clump(x, y, z, ['stone', 'tuff', 'stone', 'andesite', 'dripstone_block']))
            d.hm[(x, z)] = SURF
    # the chamber
    CY = 8
    for x in range(N):
        for y in range(1, SURF - 3):
            for z in range(N):
                q = ((x - c) / 14) ** 2 + ((y - CY) / 7.5) ** 2 + ((z - c) / 13) ** 2 + nz3(x, y, z, 3.3) * .25
                if q < 1: d.put(x, y, z, 'air')
    for x in range(N):
        for z in range(N):
            for y in range(1, SURF):
                if d.air(x, y, z) and not d.air(x, y - 1, z): d.put(x, y - 1, z, 'dripstone_block' if hsh(x, z, 1) < .3 else 'tuff' if hsh(x, z, 2) < .4 else 'stone'); break
    # dripstone teeth from the roof and up from the floor
    for _ in range(50):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 11, c + 11)
        for y in range(SURF - 3, 1, -1):
            if d.air(x, y, z) and not d.air(x, y + 1, z):
                L = rng.randint(1, 4)
                for k in range(L): d.put(x, y - k, z, 'pointed_dripstone[vertical_direction=down,thickness=' + ('tip' if k == L - 1 else 'frustum' if k < L - 2 else 'middle') + ']') if d.air(x, y - k, z) else None
                break
    # burrows: round tunnels 2 high bored into the walls on every side, a few running on into the rock
    for i in range(14):
        a = i / 14 * math.pi * 2 + rng.uniform(-.2, .2); y0 = rng.randint(3, 10)
        for t in range(9, 20):
            x = c + t * math.cos(a) * 1.05; z = c + t * math.sin(a)
            d.ball(x, y0 + (t - 9) * .15, z, 1.2, 'air', only_air=False)
    # the sinkhole: a shaft of loose gravel and roots from the surface into the roof, stepping down
    for y in range(CY + 3, SURF + 1):
        r = 2.6 + (y - CY) * .06
        for x in range(c + 3, c + 13):
            for z in range(c - 5, c + 5):
                if math.hypot(x - (c + 7 - (SURF - y) * .2), z - c) < r: d.put(x, y, z, 'air')
    for (x, z) in [(x, z) for x in range(c + 2, c + 14) for z in range(c - 6, c + 6)]:
        for y in range(CY, SURF + 1):
            if d.air(x, y, z) and not d.air(x + 1, y, z) and hsh(x, y, z) < .3: d.put(x, y, z, 'hanging_roots'); break
    for k in range(0, SURF - CY, 2):       # a stair of stone shelves down the shaft
        x = int(c + 7 - (k * .2)) + (1 if k % 4 else -1); z = c + (2 if k % 4 else -2)
        d.put(x, SURF - k - 1, z, 'cobblestone'); d.put(x + 1, SURF - k - 1, z, 'cobblestone')
    # what they hoard and what they eat: amethyst clusters and quartz on the floor, glow berries down the walls, paralysed prey's bones
    for _ in range(18):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 11, c + 11)
        for y in range(1, SURF - 3):
            if d.air(x, y, z) and not d.air(x, y - 1, z):
                d.put(x, y, z, rng.choice(['amethyst_cluster[facing=up]', 'large_amethyst_bud[facing=up]', 'bone_block', 'skeleton_skull[rotation=3]', 'quartz_block' if False else 'calcite']))
                break
    for _ in range(14):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 11, c + 11)
        for y in range(SURF - 4, 1, -1):
            if d.air(x, y, z) and not d.air(x, y + 1, z):
                for k in range(rng.randint(2, 5)): d.put(x, y - k, z, 'cave_vines_plant[berries=true]' if k < 4 else 'cave_vines[berries=true]') if d.air(x, y - k, z) else None
                break
    ribcage(d, c - 6, 2, c - 3, 3, 2.6, 4, axis='z')
    d.hm[(c, c)] = 2
    d.player(c - 4, c + 4) if False else None
    d.resident = (c, 3, c + 2)
    save(d, out, 'girros_warren', ('se', 'sw', 'ne'), cut=(CY + 5, 'se'))

# =====================================================================================================================
# Leivekilth: Glacier Slide (frozen peaks, ice spikes). A long trench ground smooth down a glacier's face by the beast's belly, packed and blue ice;
# along it things its breath caught frozen standing in clear ice; at the bottom an ice-ribbed cavern where it rests.
# =====================================================================================================================
def glacier_slide(out, real):
    rng = random.Random(181); N, H, c = 49, 38, 24; G = 3
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            h = int(G + max(0, (c + 14 - z)) * .78 + nz(x, z, 2) * 1.6)        # the glacier rising north
            for y in range(h + 1): d.put(x, y, z, 'stone' if y < G else 'packed_ice' if hsh(x // 2, y // 2, z // 2) < .7 else 'blue_ice' if y < h - 1 else 'snow_block')
            d.put(x, h, z, 'snow_block'); d.hm[(x, z)] = h
    # the trench: a U groove 5 wide down the middle, its floor blue ice (it slides), walls of packed ice with snow cornices
    for z in range(2, c + 12):
        x0 = c + int(math.sin(z * .16) * 3)
        h = d.hm[(x0, z)]
        for x in range(x0 - 4, x0 + 5):
            dep = 3 - (abs(x - x0) - 2.5) * 1.2 if abs(x - x0) > 2 else 3
            base = h - int(dep)
            for y in range(base + 1, h + 2): d.put(x, y, z, 'air')
            d.put(x, base, z, 'blue_ice' if abs(x - x0) <= 2 else 'packed_ice'); d.hm[(x, z)] = base
        for s in (-5, 5): d.put(x0 + s, d.hm.get((x0 + s, z), h) + 1, z, 'snow[layers=4]')
    # frozen along it: clear ice blocks with a skull or bones sealed inside, set into the trench walls
    for i, z in enumerate(range(6, c + 8, 5)):
        x0 = c + int(math.sin(z * .16) * 3) + (5 if i % 2 else -5); h = d.hm[(x0, z)]
        for y in range(h + 1, h + 4):
            for a in (0, 1): d.put(x0 + a, y, z, 'ice')
        d.put(x0, h + 2, z, 'skeleton_skull[rotation=8]' if i % 2 else 'bone_block')
    # the cavern at the bottom: a dome under the glacier's toe, ribbed with blue ice arches, open to the trench's end
    vx, vz, vy = c, c + 15, G + 1
    for x in range(vx - 11, vx + 12):
        for y in range(vy, vy + 10):
            for z in range(vz - 8, vz + 9):
                if ((x - vx) / 10.5) ** 2 + ((y - vy) / 9) ** 2 + ((z - vz) / 8) ** 2 < 1: d.put(x, y, z, 'air')
    for x in range(vx - 12, vx + 13):
        for y in range(vy, vy + 11):
            for z in range(vz - 9, vz + 10):
                q = ((x - vx) / 11.5) ** 2 + ((y - vy) / 10) ** 2 + ((z - vz) / 9) ** 2
                if q < 1.08 and not d.air(x, y, z): d.put(x, y, z, 'blue_ice' if (x - vx) % 4 == 0 else 'packed_ice')
    for x in range(vx - 10, vx + 11):
        for z in range(vz - 7, vz + 8):
            if ((x - vx) / 10.5) ** 2 + ((z - vz) / 8) ** 2 < 1: d.put(x, vy - 1, z, 'packed_ice' if hsh(x, z, 3) < .7 else 'blue_ice')
    for z in range(vz + 8, N):       # its front opens south onto the snowfield
        for x in range(vx - 4, vx + 5):
            for y in range(vy, vy + 6 - abs(x - vx) // 2): d.put(x, y, z, 'air')
    for _ in range(26):
        x = vx + rng.randint(-9, 9); z = vz + rng.randint(-6, 6)
        for y in range(vy + 10, vy, -1):
            if d.air(x, y, z) and not d.air(x, y + 1, z):
                L = rng.randint(1, 3)
                for k in range(L): d.put(x, y - k, z, 'ice') if d.air(x, y - k, z) else None
                break
    bones(d, rng, vx, vz, 6, 12, y=vy)
    for _ in range(30):
        x = rng.randint(1, N - 2); z = rng.randint(1, N - 2); h = d.hm[(x, z)]
        if d.get(x, h, z) == 'snow_block' and d.air(x, h + 1, z) and hsh(x, z, 9) < .4: d.put(x, h + 1, z, f'snow[layers={rng.randint(1, 3)}]')
    d.hm[(vx, vz + 6)] = vy - 1
    d.player(vx + 6, vz + 10)
    d.resident = (vx, vy, vz)
    save(d, out, 'glacier_slide', ('se', 'sw', 'ne'), cut=(vy + 5, 'se'))

# =====================================================================================================================
# Skrythe: Thunderhead Spire (jagged and stony peaks, windswept hills). A lone needle of rock; seismic fissures split the ground round its foot; a
# spiral ledge to the wind-scoured nest on top, a bowl of bones and dead brush with nothing else that high.
# =====================================================================================================================
def thunderhead_spire(out, real):
    rng = random.Random(191); N, H, c = 39, 56, 19; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'stone', 'stone')
    for (x, z), h in d.hm.items():
        d.put(x, h, z, 'gravel' if nz(x, z, 1) > .3 else 'stone' if hsh(x, z, 2) < .7 else 'andesite')
    BANDS = ['deepslate', 'tuff', 'deepslate', 'stone', 'tuff', 'calcite', 'stone', 'tuff']
    TOP = H - 6
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c)
            for y in range(G, TOP + 1):
                t = (y - G) / (TOP - G)
                R = 9.5 - t * 4.8 + (2.4 if y > TOP - 4 else 0) + nz3(x, y, z, 2) * 1.0
                if r < R: d.put(x, y, z, BANDS[int((y + nz(x * .3, z * .3, 4) * 3) / 5) % len(BANDS)])
            d.hm[(x, z)] = max([y for y in range(H) if not d.air(x, y, z)] + [G])
    # seismic fissures: jagged cracks radiating from the foot, deep and dark
    for a in (30, 150, 260):
        for t in range(9, 19):
            x = int(round(c + t * math.cos(math.radians(a)) + math.sin(t * 1.3))); z = int(round(c + t * math.sin(math.radians(a))))
            for y in range(G - 3, G + 1): d.put(x, y, z, 'air')
            d.put(x, G - 4, z, 'magma_block' if hsh(t, a, 1) < .3 else 'deepslate')
            if hsh(t, a, 2) < .5: stamp_top(d, x + 1, z + 1, 'cobbled_deepslate')
    # the spiral ledge
    for i in range(300):
        a = math.radians(i * 3.2)
        y = G + 1 + int(i * (TOP - G - 2) / 300)
        t = (y - G) / (TOP - G); R = 9.5 - t * 4.8
        for w in (0, 1):
            x = int(round(c + (R + w) * math.cos(a))); z = int(round(c + (R + w) * math.sin(a)))
            d.put(x, y, z, 'cobbled_deepslate' if w else 'tuff')
            for k in range(1, 4):
                if math.hypot(x - c, z - c) > R - .5: d.put(x, y + k, z, 'air')
    # the nest: a bowl in the summit, rimmed with calcite, bones and dead brush in it
    for x in range(c - 5, c + 6):
        for z in range(c - 5, c + 6):
            r = math.hypot(x - c, z - c)
            if r < 4.6:
                for y in range(TOP - 1, TOP + 1): d.put(x, y, z, 'air')
                d.put(x, TOP - 2, z, 'packed_mud' if r < 2 else 'coarse_dirt')
                if hsh(x, z, 3) < .4: d.put(x, TOP - 1, z, rng.choice(['dead_bush', 'bone_block', 'hay_block']))
            elif r < 6.5 and not d.air(x, TOP, z): d.put(x, TOP, z, 'calcite')
    d.put(c, TOP - 1, c, 'sniffer_egg'); d.put(c + 2, TOP - 1, c - 1, 'skeleton_skull[rotation=5]')
    d.hm[(c, c)] = TOP - 2
    d.player(c + 12, c + 4)
    d.resident = (c, G + 1, c + 12)
    save(d, out, 'thunderhead_spire', ('se', 'sw', 'ne'))

WAVE3 = ['tide_grotto', 'shadow_hollow', 'floe_hole', 'rubbing_rock', 'boulder_field', 'boulder_pond', 'trample_clearing', 'mud_mire',
         'swallow_grove', 'storm_crag', 'girros_warren', 'glacier_slide', 'thunderhead_spire']


# =====================================================================================================================
# Wave 4: the M3H and Unnamed Monster beasts that had no den (Blangonga, Khezu, Deep Sea Somnacanth, Bulldrome, Popo, Jade Barroth, Stygian
# Zinogre). Same rules: remains, not loot; the beast's body walks (swims) from its spot out to the land (reach.py).
# =====================================================================================================================

# Blangonga: Troop Hollow (snowy slopes, grove). A wide overhang in a snowbound hillside, its mouth to the south: the troop's nests of spruce
# boughs along the walls, the big one at the back; Popo it brought home torn on the floor; ice boulders it throws heaped by the mouth.
def troop_hollow(out, real):
    rng = random.Random(201); N, H, c = 45, 28, 22; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'snow_block', 'dirt')
    ROCK = ['stone', 'andesite', 'stone', 'stone', 'tuff']
    for x in range(N):
        for z in range(N):
            q = math.hypot((x - c) / 20, (z - c + 7) / 15.5)
            if q < 1:
                top = G + int(18 * sm(1, .3, q) + nz(x, z, 2.2) * 2)
                for y in range(G, top + 1): d.put(x, y, z, clump(x, y, z, ROCK))
                d.hm[(x, z)] = top
    for (x, z), h in list(d.hm.items()):           # snow on the flats, bare rock on the steep faces
        steep = h - min(d.hm.get((x + a, z + b), h) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if h > G and steep < 2: d.put(x, h, z, 'snow_block')
    FL = G
    for x in range(N):                              # the hollow: a low wide vault, open south
        for y in range(FL + 1, H):
            for z in range(N):
                q = ((x - c) / 13) ** 2 + ((y - FL) / 10) ** 2 + ((z - c + 3) / 11.5) ** 2 + nz3(x, y, z, 3.1) * .22
                mouth = z > c + 2 and abs(x - c) < 11 - max(0, y - FL - 5) * 1.2 and y < FL + 10
                if q < 1 or mouth: d.put(x, y, z, 'air')
    for x in range(N):
        for z in range(N):
            if d.air(x, FL + 1, z) and math.hypot(x - c, z - c + 3) < 13:
                roofed = any(not d.air(x, y, z) for y in range(FL + 2, H))
                d.put(x, FL, z, 'packed_ice' if roofed and nz(x * 1.4, z * 1.4, 6) < -.25 else 'snow_block')
                d.hm[(x, z)] = FL
    # icicles off the lip of the overhang
    for x in range(c - 10, c + 11):
        for z in range(c + 3, c + 12):
            ys = [y for y in range(FL + 3, H - 1) if d.air(x, y, z) and not d.air(x, y + 1, z)]
            if ys and d.air(x, ys[0], z + 1) and hsh(x, z, 4) < .45:
                for k in range(1 + int(hsh(x, z, 5) * 3)): d.put(x, ys[0] - k, z, 'ice' if k else 'packed_ice')
    # the troop's nests: rings of spruce boughs against the walls, the big one at the back (the lane down the middle stays clear)
    def nest(x0, z0, r, fur):
        for x in range(int(x0 - r - 1), int(x0 + r + 2)):
            for z in range(int(z0 - r - 1), int(z0 + r + 2)):
                q = math.hypot(x - x0, z - z0)
                if q < r and d.air(x, FL + 1, z) and not d.air(x, FL, z):
                    d.put(x, FL + 1, z, fur if q < r - 1.3 else 'spruce_leaves[persistent=true]')
                    if q > r - 1 and hsh(x, z, 9) < .5 and d.air(x, FL + 2, z): d.put(x, FL + 2, z, 'spruce_leaves[persistent=true]')
    nest(c, c - 11, 3.6, 'white_carpet')
    for (x0, z0) in ((c - 10, c - 6), (c + 10, c - 5), (c - 11, c + 1), (c + 10, c + 2)): nest(x0, z0, 2.2, 'light_gray_carpet')
    # a Popo dragged home and torn open; brown fur, bones
    ribcage(d, c - 6, FL + 1, c - 9, 3, 2.0, 3)
    for _ in range(9):
        x = c + rng.randint(-9, 9); z = c + rng.randint(-10, 4)
        if abs(x - c) > 5 and d.air(x, FL + 1, z) and not d.air(x, FL, z): d.put(x, FL + 1, z, rng.choice(['brown_carpet', 'brown_carpet', 'bone_block', 'skeleton_skull[rotation=6]']))
    # its throwing stock: boulders of packed ice heaped outside the mouth, a few already thrown down the slope
    for (x0, z0, r) in ((c - 9, c + 13, 1.6), (c - 11, c + 15, 1.3), (c + 12, c + 14, 1.7), (c + 6, c + 19, 1.2), (c - 3, c + 20, 1.4)):
        y0 = d.hm.get((x0, z0), G) + 1
        d.ball(x0, y0, z0, r, lambda: 'packed_ice' if rng.random() < .75 else 'snow_block')
    # spruce on the hill, snow over everything outside
    for (tx, tz) in ((c - 13, c - 14), (c + 9, c - 17), (c + 15, c - 9), (4, 30), (39, 34)):
        h = d.hm[(tx, tz)]
        for y in range(h + 1, h + 9): d.put(tx, y, tz, 'spruce_log')
        for y in range(h + 4, h + 11):
            rr = (h + 11 - y) * .38
            for a in range(-3, 4):
                for b in range(-3, 4):
                    if math.hypot(a, b) <= rr and (a or b): d.put(tx + a, y, tz + b, 'spruce_leaves[persistent=true]')
        d.put(tx, h + 11, tz, 'snow[layers=2]')
    for (x, z), h in d.hm.items():
        if h >= G and d.air(x, h + 1, z) and d.get(x, h, z) == 'snow_block' and hsh(x, z, 11) < .35 and not (math.hypot(x - c, z - c + 3) < 13 and h == FL):
            d.put(x, h + 1, z, f'snow[layers={1 + int(hsh(x, z, 12) * 2)}]')
    for (x, z) in ((c - 15, c + 9), (c + 16, c + 8), (c - 4, c + 17)):
        if (x, z) in d.hm: d.put(x, d.hm[(x, z)] + 1, z, 'sweet_berry_bush[age=3]')
    d.player(c + 5, c + 15)
    d.resident = (c, FL + 1, c - 3)
    save(d, out, 'troop_hollow', ('se', 'sw', 'ne'), cut=(FL + 7, 'se'))

# Khezu: Blind Drip (snowy slopes and plains, a cave). A big snowy knoll; a low mouth into a damp, lightless cavern of dripstone and pale calcite;
# clutches of pale eggs on the back walls; scorch where its charge has struck the rock; a Popo drained and left.
def blind_drip(out, real):
    rng = random.Random(211); N, H, c = 45, 30, 22; G = 3; FL = 3
    d = Den(N, H, real)
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, z - c + 2)
            h = G + int(18 * sm(21, 7, r) + nz(x, z, 1.7) * 1.6) - (1 if r > 21 else 0)
            for y in range(h + 1): d.put(x, y, z, 'deepslate' if y < 2 else 'stone' if y < h - 2 else 'dirt' if y < h else 'snow_block')
            d.hm[(x, z)] = h
            if hsh(x, z, 1) < .3: d.put(x, h + 1, z, f'snow[layers={1 + int(hsh(x, z, 2) * 2)}]')
    PALE = ['dripstone_block', 'calcite', 'tuff', 'dripstone_block', 'diorite']
    for x in range(N):
        for y in range(FL + 1, H):
            for z in range(N):
                q = ((x - c) / 13.5) ** 2 + ((y - FL) / 10) ** 2 + ((z - c + 3) / 12) ** 2 + nz3(x, y, z, 4.2) * .25
                if q < 1: d.put(x, y, z, 'air')
    for x in range(N):                              # pale damp walls: every rock face of the cavern
        for y in range(FL, H):
            for z in range(N):
                if not d.air(x, y, z) and math.hypot(x - c, z - c + 3) < 17 and y < FL + 12 and any(d.air(x + a, y + b, z + e) for a, b, e in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))):
                    d.put(x, y, z, clump(x, y, z, PALE, 2, 5))
    for x in range(N):
        for z in range(N):
            if d.air(x, FL + 1, z): d.put(x, FL, z, 'mud' if nz(x * 1.3, z * 1.3, 8) > .2 else 'clay' if hsh(x, z, 6) < .2 else 'dripstone_block')
    beast_way(d, 'blind_drip')                      # the ramp: its way down from the snow, its own width
    # dripstone: stalactites from the roof everywhere, stalagmites only off the lane
    for _ in range(80):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 13, c + 8)
        ys = [y for y in range(FL + 3, H - 1) if d.air(x, y, z) and not d.air(x, y + 1, z)]
        if not ys: continue
        y = ys[0]; L = rng.randint(1, 4)
        if any(not d.air(x, y - k, z) for k in range(L + 1)): continue
        if abs(x - c) < 7 and y - L < FL + 8: continue          # over its lane they hang no lower than its back
        d.put(x, y + 1, z, 'dripstone_block')
        for k in range(L):
            th = 'tip' if k == L - 1 else 'frustum' if k else ('base' if L > 2 else 'middle')
            d.put(x, y - k, z, f'pointed_dripstone[vertical_direction=down,thickness={th}]')
    for _ in range(30):
        x = rng.randint(c - 12, c + 12); z = rng.randint(c - 13, c + 6)
        if abs(x - c) < 7 or not d.air(x, FL + 1, z) or d.air(x, FL, z): continue
        L = rng.randint(1, 3)
        for k in range(L): d.put(x, FL + 1 + k, z, f'pointed_dripstone[vertical_direction=up,thickness={"tip" if k == L - 1 else "frustum"}]')
    # puddles in the low corners
    for x in range(N):
        for z in range(N):
            if d.get(x, FL, z) == 'mud' and abs(x - c) > 7 and nz(x * 2, z * 2, 3) > .45: d.put(x, FL, z, 'water')
    # the clutches: pale eggs along the back wall, the scorch of its charge on the rock
    for (x0, z0) in ((c - 8, c - 12), (c + 7, c - 12), (c, c - 14), (c + 11, c - 6)):
        for a in range(-1, 2):
            for b in range(-1, 2):
                x, z = x0 + a, z0 + b
                if d.air(x, FL + 1, z) and not d.air(x, FL, z) and hsh(x, z, 7) < .7: d.put(x, FL + 1, z, f'turtle_egg[eggs={1 + int(hsh(x, z, 8) * 4)}]')
    for _ in range(14):
        x = rng.randint(c - 13, c + 13); z = rng.randint(c - 14, c + 6); y = rng.randint(FL + 1, FL + 6)
        for k in range(3):
            if not d.air(x, y + k, z) and d.get(x, y + k, z) in PALE: d.put(x, y + k, z, 'blackstone' if k != 1 else 'basalt')
    ribcage(d, c - 9, FL + 1, c - 5, 3, 2.0, 2)
    bones(d, rng, c + 8, c, 3, 6, y=FL + 1, extra=('brown_carpet',))
    for _ in range(10):                             # a little light at the mouth only: further in it is black
        x = rng.randint(c - 6, c + 6); z = rng.randint(c + 8, c + 14)
        for y in range(H - 1, FL, -1):
            if d.air(x, y, z) and not d.air(x, y + 1, z): d.put(x, y, z, 'glow_lichen[up=true]'); break
    for (tx, tz) in ((5, 5), (38, 8), (6, 38), (37, 36)):
        h = d.hm[(tx, tz)]
        for y in range(h + 1, h + 8): d.put(tx, y, tz, 'spruce_log')
        for y in range(h + 4, h + 10):
            rr = (h + 10 - y) * .38
            for a in range(-3, 4):
                for b in range(-3, 4):
                    if math.hypot(a, b) <= rr and (a or b): d.put(tx + a, y, tz + b, 'spruce_leaves[persistent=true]')
    d.player(c + 5, c + 19)
    d.resident = (c, FL + 1, c - 3)
    save(d, out, 'blind_drip', ('se', 'sw', 'ne'), cut=(FL + 8, 'se'))

# Deep Sea Somnacanth: Abyss Trench (beaches and stony shores by deep water). A rock shelf on the coast split by a deep flooded trench that runs
# out to the sea through a channel; under the cliff at its head a sea cave; kelp forest, vents (magma under the water), its dream bubbles held in
# glass; on a dry ledge at the back what it ate: fish bones and a drowned sailor's skull.
def abyss_trench(out, real):
    rng = random.Random(221); N, H, c = 47, 32, 23; G = 13; WL = G - 1
    d = Den(N, H, real)
    WAT = 'water' if real else 'blue_stained_glass'
    ROCK = ['deepslate', 'tuff', 'deepslate', 'stone', 'cobbled_deepslate']
    for x in range(N):
        for z in range(N):
            h = G + int(11 * sm(c - 1, c - 15, z) + nz(x, z, 3.7) * 1.8)
            if z > c + 11: h = max(G - 2, int(G - (z - c - 11) * .4))
            for y in range(h + 1): d.put(x, y, z, clump(x, y, z, ROCK) if y < h - 1 or h > G + 2 else 'sand' if z > c + 9 else 'stone')
            d.hm[(x, z)] = h
    for (x, z), h in d.hm.items():
        k = nz(x * 1.2, z * 1.2, 5)
        if h > G + 4: d.put(x, h, z, 'grass_block' if k > -.1 else 'stone')
        elif z <= c + 9: d.put(x, h, z, 'gravel' if k > .3 else 'andesite' if k < -.3 else 'stone' if hsh(x, z, 6) < .5 else 'cobbled_deepslate')
    # the trench: deep, its own water to the brim; the head of it runs under the cliff as a sea cave
    def inside(x, z, pad=0): return ((x - c) / (9.5 + pad)) ** 2 + ((z - c + 3) / (14 + pad)) ** 2 + nz(x, z, 9.1) * .12 < 1 or (abs(x - c) < 7 + pad and z > c + 4)
    for x in range(N):
        for z in range(N):
            if not inside(x, z): continue
            for y in range(1, H):
                if y <= WL: d.put(x, y, z, WAT)
                elif z > c - 8 or y <= WL + 6: d.put(x, y, z, 'air')      # open trench; under the cliff a sea cave six high
            d.put(x, 0, z, 'magma_block' if hsh(x // 2, z // 2, 3) < .12 else 'gravel' if hsh(x, z, 4) < .5 else 'sand')
            d.hm[(x, z)] = WL
    for x in range(N):        # the cliff left over the cave's head stays a roof; clear above the open trench
        for z in range(N):
            if inside(x, z) and z > c - 8:
                for y in range(WL + 1, H): d.put(x, y, z, 'air')
    for x in range(N):        # dark prismarine and sea lantern-less walls: the trench's rock skin
        for z in range(N):
            if inside(x, z, 1) and not inside(x, z):
                for y in range(1, WL + 1):
                    if not d.air(x, y, z) and not (d.get(x, y, z) or '').startswith(('water', 'blue_')): d.put(x, y, z, 'dark_prismarine' if hsh(x, y, z) < .35 else 'prismarine' if hsh(x, y, z) < .45 else d.get(x, y, z))
    # the kelp forest, sea grass, pickles for a faint light; the dream bubbles held in glass along the walls
    for _ in range(140):
        x = rng.randint(c - 9, c + 9); z = rng.randint(c - 16, N - 1)
        if not inside(x, z) or d.get(x, 0, z) == 'magma_block': continue
        if abs(x - c) < 5 and rng.random() < .6: continue
        if rng.random() < .55:
            k = rng.randint(3, WL - 2)
            for t in range(k): d.put(x, 1 + t, z, 'kelp_plant' if t < k - 1 else 'kelp[age=25]')
        else: d.put(x, 1, z, 'seagrass' if rng.random() < .7 else 'sea_pickle[pickles=3,waterlogged=true]')
    for (x0, y0, z0) in ((c - 8, 7, c - 6), (c + 8, 5, c - 1), (c - 7, 9, c + 4), (c + 7, 8, c - 12)):
        for a in range(-2, 3):
            for b in range(-2, 3):
                for e in range(-2, 3):
                    q = math.sqrt(a * a + b * b + e * e)
                    if 1.2 < q < 2.2: d.put(x0 + a, y0 + b, z0 + e, 'glass')
    # the ledge at the back of the sea cave: what it fed on
    for x in range(c - 6, c + 7):
        for z in range(c - 18, c - 13):
            if math.hypot((x - c) * .7, z - c + 15.5) < 4.2:
                for y in range(1, WL + 2): d.put(x, y, z, clump(x, y, z, ROCK))
                for y in range(WL + 2, WL + 6): d.put(x, y, z, 'air')
    bones(d, rng, c, c - 15, 3, 8, y=WL + 2, extra=('dried_kelp_block', 'prismarine'))
    d.put(c + 2, WL + 2, c - 16, 'skeleton_skull[rotation=3]')
    # wrack on the shore: driftwood, kelp washed up
    for (x, z) in ((c - 14, c + 12), (c + 13, c + 13), (c + 16, c + 9)):
        for k in range(3): d.put(x + k, d.hm[(x + k, z)] + 1, z, 'stripped_spruce_log[axis=x]')
    vines(d, rng, (c, c - 3), 20, .45, WL)
    d.player(c + 12, c + 15)
    d.resident = (c, 2, c - 2)
    save(d, out, 'abyss_trench', ('se', 'sw', 'ne'), cut=(WL, 'se'))

# Bulldrome: Rooting Grounds (taigas). A clearing in the spruce rooted up into furrows; spruce torn out by the roots and thrown down; the herd's
# beds of boughs, the big one in the middle; tusk scores stripped up every trunk round it; a boulder rubbed smooth.
def rooting_grounds(out, real):
    rng = random.Random(231); N, H, c = 41, 22, 20; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'podzol', 'dirt')
    for (x, z), h in d.hm.items():
        k = nz(x * .9, z * .9, 2.4)
        d.put(x, h, z, 'grass_block' if k > .3 else 'coarse_dirt' if k < -.3 else 'podzol')
    # furrows: curving runs dug a block deep, the turned earth heaped beside
    for i in range(8):
        a0 = i * 45 + rng.uniform(-15, 15); L = rng.randint(9, 15)
        for t in range(L):
            a = math.radians(a0 + t * 3 * (1 if i % 2 else -1))
            x = int(round(c + (5 + t) * math.cos(a))); z = int(round(c + (5 + t) * math.sin(a)))
            if (x, z) not in d.hm: continue
            d.put(x, G, z, 'air'); d.put(x, G - 1, z, 'rooted_dirt' if hsh(x, z, 1) < .5 else 'mud')
            d.hm[(x, z)] = G - 1
            sx, sz = x + int(round(math.sin(a))), z - int(round(math.cos(a)))
            if d.hm.get((sx, sz)) == G and hsh(sx, sz, 2) < .6: d.put(sx, G + 1, sz, 'coarse_dirt' if hsh(sx, sz, 3) < .6 else 'rooted_dirt')
    # the beds: a ring of boughs, gap to the south, the big one in the middle; three small ones for its Bullfango
    def bed(x0, z0, r, gap):
        for x in range(int(x0 - r - 1), int(x0 + r + 2)):
            for z in range(int(z0 - r - 1), int(z0 + r + 2)):
                q = math.hypot(x - x0, z - z0)
                if q > r or (x, z) not in d.hm: continue
                if q < r - 1.4: d.put(x, G, z, 'coarse_dirt'); d.hm[(x, z)] = G
                elif not (z > z0 and abs(x - x0) <= gap):
                    d.put(x, G + 1, z, 'spruce_leaves[persistent=true]')
                    if hsh(x, z, 5) < .35: d.put(x, G + 2, z, 'spruce_leaves[persistent=true]')
    bed(c, c, 5.6, 3)
    for (x0, z0) in ((c - 10, c - 6), (c + 9, c - 8), (c + 8, c + 9)): bed(x0, z0, 2.4, 1)
    for _ in range(14):
        x = c + rng.randint(-3, 3); z = c + rng.randint(-3, 3)
        if d.air(x, G + 1, z): d.put(x, G + 1, z, 'brown_carpet')
    # spruce torn out by the roots: a root plate stood on edge, a crater, the trunk lying
    for (x0, z0, ax) in ((c - 13, c + 4, 'z'), (c + 4, c - 14, 'x'), (c + 14, c + 2, 'z')):
        for a in range(-2, 3):
            for y in range(G + 1, G + 5):
                if math.hypot(a, y - G - 2.5) < 2.6:
                    p = (x0 + a, z0) if ax == 'z' else (x0, z0 + a)
                    d.put(p[0], y, p[1], 'rooted_dirt' if hsh(a, y, 6) < .7 else 'mud')
                    q = (p[0], p[1] - 1) if ax == 'z' else (p[0] - 1, p[1])
                    if hsh(a, y, 7) < .5 and d.air(q[0], y, q[1]): d.put(q[0], y, q[1], 'hanging_roots')
        for a in range(-1, 2):
            for b in range(1, 3):
                p = (x0 + a, z0 + b) if ax == 'z' else (x0 + b, z0 + a)
                d.put(p[0], G, p[1], 'air'); d.put(p[0], G - 1, p[1], 'rooted_dirt')
        for k in range(1, 10):
            p = (x0, z0 - k) if ax == 'z' else (x0 - k, z0)
            d.put(p[0], G + 2, p[1], f'spruce_log[axis={ax}]')
        tip = (x0, z0 - 10) if ax == 'z' else (x0 - 10, z0)
        for a in range(-2, 3):
            for b in range(-2, 3):
                for y in (G + 1, G + 2, G + 3):
                    if math.hypot(a, b) < 2.6 and hsh(a, b, y) < .7: d.put(tip[0] + a, y, tip[1] + b, 'spruce_leaves[persistent=true]')
    # the forest round it, every trunk tusk-scored: the bark stripped up to its shoulder on the side facing the clearing
    for i in range(10):
        a = math.radians(i * 36 + 10); r = 17 + hsh(i, 0, 1) * 2
        tx, tz = int(round(c + r * math.cos(a))), int(round(c + r * math.sin(a)))
        if (tx, tz) not in d.hm: continue
        h = d.hm[(tx, tz)]; th = 11 + i % 4
        for y in range(h + 1, h + th): d.put(tx, y, tz, 'stripped_spruce_log' if y <= h + 3 and i % 3 != 2 else 'spruce_log')
        for y in range(h + 5, h + th + 2):
            rr = (h + th + 2 - y) * .36
            for a2 in range(-3, 4):
                for b2 in range(-3, 4):
                    if math.hypot(a2, b2) <= rr and (a2 or b2): d.put(tx + a2, y, tz + b2, 'spruce_leaves[persistent=true]')
    d.ball(c + 10, G + 1, c - 1, 2.4, lambda: 'mossy_cobblestone' if rng.random() < .4 else 'cobblestone')
    for y in range(G + 1, G + 4): d.put(c + 8, y, c - 1, 'smooth_stone') if not d.air(c + 8, y, c - 1) else None
    for _ in range(18):
        x = rng.randint(3, N - 4); z = rng.randint(3, N - 4)
        if (x, z) in d.hm and d.air(x, d.hm[(x, z)] + 1, z) and math.hypot(x - c, z - c) > 7:
            d.put(x, d.hm[(x, z)] + 1, z, rng.choice(['brown_mushroom', 'sweet_berry_bush[age=1]', 'fern', 'grass', 'bone_block']))
    bones(d, rng, c - 6, c + 9, 2, 5)
    d.player(c - 4, c + 12)
    d.resident = (c, G + 1, c + 1)
    save(d, out, 'rooting_grounds', ('se', 'sw', 'ne'))

# Popo: Calving Ground (snowy plains, snowy taiga). A sheltered bowl in the snow ringed by drifts: patches grazed down to the moss under the
# snow, tusk scrapes across it; a frozen pond; shed fur where the herd beds down; the bones of one the hunters took.
def calving_ground(out, real):
    rng = random.Random(241); N, H, c = 41, 18, 20; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'snow_block', 'dirt')
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - c, (z - c) * 1.1)
            h = d.hm[(x, z)]
            if r < 12 + nz(x, z, 1) * 1.5: h = G - 1; d.put(x, G, z, 'air'); d.put(x, G - 1, z, 'snow_block')
            elif r < 18 and not (abs(math.atan2(z - c, x - c) - 2.4) < .35 or abs(math.atan2(z - c, x - c) + .3) < .3):
                top = G + int(3 * math.sin((r - 12) / 6 * math.pi) + nz(x, z, 2) * 1.2)
                for y in range(G, top + 1): d.put(x, y, z, 'snow_block')
                h = max(h, top)
            d.hm[(x, z)] = h
    # grazed patches: the snow pawed off down to the moss and grass, tusk scrapes through the snow
    for (x0, z0, r) in ((c - 5, c + 3, 3.2), (c + 4, c + 6, 2.6), (c - 2, c - 6, 2.4), (c + 8, c - 1, 2.0)):
        for x in range(int(x0 - r - 1), int(x0 + r + 2)):
            for z in range(int(z0 - r - 1), int(z0 + r + 2)):
                if math.hypot(x - x0, z - z0) < r + nz(x, z, 4) * .8 and d.hm.get((x, z)) == G - 1:
                    d.put(x, G - 1, z, 'moss_block' if hsh(x, z, 5) < .5 else 'grass_block')
                    if hsh(x, z, 6) < .3: d.put(x, G, z, 'grass' if hsh(x, z, 7) < .7 else 'fern')
    for i in range(6):
        x0 = c - 9 + rng.randint(0, 18); z0 = c - 8 + rng.randint(0, 16); a = rng.uniform(0, math.pi)
        for t in range(rng.randint(3, 6)):
            for s in (0, 2):
                x = int(round(x0 + t * math.cos(a) + s * math.sin(a))); z = int(round(z0 + t * math.sin(a) - s * math.cos(a)))
                if d.hm.get((x, z)) == G - 1 and d.get(x, G - 1, z) == 'snow_block': d.put(x, G - 1, z, 'dirt' if hsh(x, z, 8) < .5 else 'coarse_dirt')
    # the frozen pond
    for x in range(N):
        for z in range(N):
            if ((x - c - 7) / 4.5) ** 2 + ((z - c + 6) / 3.2) ** 2 < 1 and d.hm.get((x, z)) == G - 1:
                d.put(x, G - 1, z, 'ice'); d.put(x, G - 2, z, 'water' if real else 'blue_stained_glass'); d.put(x, G, z, 'air')
    # the herd's bed: trampled snow, shed fur
    for _ in range(22):
        x = c + rng.randint(-5, 3); z = c + rng.randint(-3, 5)
        if d.hm.get((x, z)) == G - 1 and d.air(x, G, z) and d.get(x, G - 1, z) == 'snow_block': d.put(x, G, z, 'brown_carpet' if rng.random() < .7 else 'white_carpet')
    # one the hunters took: a big skeleton, tusks curving up off the skull
    ribcage(d, c - 7, G, c - 7, 3, 2.2, 3, axis='x')
    for k in range(4):
        d.put(c - 9 - (k > 1), G + k // 2, c - 7 - 1 - k // 2, 'bone_block[axis=y]'); d.put(c - 9 - (k > 1), G + k // 2, c - 7 + 1 + k // 2, 'bone_block[axis=y]')
    d.put(c - 9, G, c - 7, 'skeleton_skull[rotation=4]')
    # lichen boulders it rubs its tusks on
    for (x0, z0) in ((c + 3, c - 9), (c - 10, c + 6)):
        d.ball(x0, G, z0, 2.0, lambda: 'mossy_cobblestone' if rng.random() < .5 else 'stone', only_air=False)
        for _ in range(4):
            a, b = rng.randint(-2, 2), rng.randint(-2, 2)
            if d.air(x0 + a, G + 3, z0 + b) and not d.air(x0 + a, G + 2, z0 + b): d.put(x0 + a, G + 3, z0 + b, 'snow[layers=1]')
    for (tx, tz) in ((4, 6), (35, 4), (36, 33), (5, 35), (20, 38)):
        h = d.hm[(tx, tz)]
        for y in range(h + 1, h + 9): d.put(tx, y, tz, 'spruce_log')
        for y in range(h + 4, h + 11):
            rr = (h + 11 - y) * .36
            for a in range(-3, 4):
                for b in range(-3, 4):
                    if math.hypot(a, b) <= rr and (a or b): d.put(tx + a, y, tz + b, 'spruce_leaves[persistent=true]')
    for (x, z), h in d.hm.items():
        if d.get(x, h, z) == 'snow_block' and d.air(x, h + 1, z) and hsh(x, z, 9) < .45: d.put(x, h + 1, z, f'snow[layers={1 + int(hsh(x, z, 10) * 3)}]')
    d.player(c + 4, c + 9)
    d.resident = (c, G, c)
    save(d, out, 'calving_ground', ('se', 'sw', 'ne'))

# Jade Barroth: Frost Wallow (snowy slopes, ice spikes, frozen peaks). Barroth's cold twin: a terraced bowl of snow and ice round a slush wallow
# skinned with ice; an ice wall on the east rim with a V knocked through it; heaps of packed snow it flings; a carcass frozen into the slush.
def frost_wallow(out, real):
    rng = random.Random(251); N, H, c = 45, 20, 22
    d = Den(N, H, real)
    WAT = 'water' if real else 'blue_stained_glass'
    BANDS = ['stone', 'packed_ice', 'snow_block', 'snow_block', 'stone', 'andesite', 'packed_ice', 'snow_block']
    for x in range(N):
        for z in range(N):
            r = math.hypot((x - c) * 1.12, z - c); n = nz(x, z, 5.3)
            if r < 9: h = 3
            elif r < 20: h = 3 + int((r - 9) / 2.6 + n * 1.2)
            else: h = max(0, int(7 + n * 1.5 - (r - 20) * 1.4))
            for y in range(h + 1): d.put(x, y, z, 'stone' if y < h - 2 else BANDS[(y + int(n * 1.5)) % len(BANDS)])
            d.put(x, h, z, 'snow_block' if nz(x * .6, z * .6, 2.6) > -.4 else 'packed_ice')       # broad patches, no speckle
            d.hm[(x, z)] = h
    # the wallow: slush (water skinned with ice, powder snow at the edges)
    for x in range(N):
        for z in range(N):
            r = math.hypot((x - c) * 1.12, z - c)
            if r < 9 + nz(x, z, 7):
                d.put(x, 2, z, 'packed_ice')
                k = nz(x * 1.6, z * 1.6, 9)
                d.put(x, 3, z, ('ice' if k > 0 else WAT) if r < 6.5 else 'powder_snow' if k > .25 and r > 7.5 else 'snow_block')
    # the split wall on the east rim: packed and blue ice, a V knocked through, ice rubble fanned below it
    wx, wz = c + 14, c
    for z in range(wz - 7, wz + 8):
        for x in range(wx - 2, wx + 3):
            top = 15 - abs(z - wz) // 3
            for y in range(d.hm.get((x, z), 0), top): d.put(x, y, z, 'blue_ice' if hsh(x // 2, y, z // 2) < .3 else 'packed_ice')
            d.hm[(x, z)] = max(d.hm.get((x, z), 0), top - 1)
    for z in range(wz - 2, wz + 3):
        for y in range(15 - 6 + abs(z - wz) * 2, 16):
            for x in range(wx - 2, wx + 3): d.put(x, y, z, 'air')
    for _ in range(30):
        x = wx - rng.randint(3, 8); z = wz + rng.randint(-4, 4); h = d.hm.get((x, z), 3)
        d.put(x, h + 1, z, rng.choice(['packed_ice', 'ice', 'snow_block', 'blue_ice']))
    # its snowballs: packed snow heaped on the terraces
    for (x0, z0) in ((c - 12, c - 6), (c - 10, c + 9), (c + 3, c - 13), (c + 1, c + 14)):
        y0 = d.hm.get((x0, z0), 4) + 1
        d.ball(x0, y0, z0, 1.6, 'snow_block')
        d.put(x0, y0 + 2, z0, 'snow[layers=2]')
    # a carcass frozen into the slush to its ribs
    for k, x0 in enumerate(range(c - 6, c + 3, 3)):
        span = 4 - k * .4; hgt = 6 - k
        for side in (-1, 1):
            for t in range(0, 21):
                a = t / 20 * math.pi * .8
                z = int(round(c - 3 + side * span * math.sin(a))); y = int(round(3 + hgt * (1 - math.cos(a * 1.1)) / 2))
                d.put(x0, y, z, 'bone_block')
                if t < 6: d.put(x0 + 1, y, z, 'ice')
    for x in range(c - 7, c + 5): d.put(x, 3, c - 3, 'bone_block[axis=x]')
    d.put(c - 8, 4, c - 3, 'skeleton_skull[rotation=12]')
    for _ in range(40):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3); h = d.hm[(x, z)]
        r = math.hypot((x - c) * 1.12, z - c)
        if 10 < r < 22 and d.air(x, h + 1, z): d.put(x, h + 1, z, f'snow[layers={1 + int(hsh(x, z, 3) * 3)}]' if hsh(x, z, 8) < .6 else 'air')
    for i in range(10):
        x = c - 10 - i * 2; z = c + 3 - i % 2 * 3
        if (x, z) in d.hm: d.put(x, d.hm[(x, z)], z, 'packed_ice')
    d.player(c - 12, c + 6)
    d.resident = (c - 2, 4, c + 4)
    save(d, out, 'frost_wallow', ('se', 'sw', 'ne'))

# Stygian Zinogre: Soul Crag (soul sand valley, Nether floor). Zinogre's crag gone to the Nether: a blackstone and basalt crag with a ledge path
# round it to a summit burnt with soul fire; crying obsidian seams where its dragon charge has struck; red "dragonbugs" (pearlescent froglight)
# in its faces; basalt columns and the great bones of the valley round its foot.
def soul_crag(out, real):
    rng = random.Random(261); N, H, c = 41, 30, 20; G = 4
    d = Den(N, H, real)
    fill_ground(d, G, 'soul_soil', 'soul_sand', 'blackstone')
    for (x, z), h in d.hm.items():
        k = nz(x * .7, z * .7, 3.3)
        d.put(x, h, z, 'soul_sand' if k > .3 else 'basalt' if k < -.45 else 'blackstone' if k < -.3 else 'soul_soil')
    BANDS = ['blackstone', 'basalt', 'blackstone', 'smooth_basalt', 'blackstone', 'basalt']
    TOP = G + SPIRALS['soul_crag']
    for x in range(N):
        for z in range(N):
            q = math.hypot((x - c) / 11, (z - c + 2) / 9.5)
            if q < 1:
                t = int(G + (TOP - G) * sm(1, .45, q) + nz(x, z, 6) * 2)
                for y in range(G, t + 1): d.put(x, y, z, BANDS[int((y + nz(x * .4, z * .4, 2) * 2) / 3) % len(BANDS)])
                d.hm[(x, z)] = t
    for i in range(200):
        a = math.radians(200 + i * 1.6)
        y = G + 1 + int(i * (TOP - G - 2) / 200)
        rr = 10.2 - i * .022
        for w in (0, 1):
            x = int(round(c + (rr - w) * math.cos(a))); z = int(round(c - 2 + (rr - w) * .86 * math.sin(a)))
            d.put(x, y, z, 'soul_soil' if w == 0 or hsh(x, y, 1) < .5 else 'blackstone')
            for k in range(1, 4): d.put(x, y + k, z, 'air')
    beast_way(d, 'soul_crag')
    for (x, z) in list(d.hm):
        d.hm[(x, z)] = max([y for y in range(H) if not d.air(x, y, z)] + [0])
    for (x, z), h in d.hm.items():                  # the summit: soul soil burnt black, soul fire, crying obsidian where it struck
        if h >= TOP - 2:
            r = math.hypot(x - c, z - c + 2)
            d.put(x, h, z, 'soul_soil' if r < 3.5 + nz(x, z, 5) else 'blackstone')
            if hsh(x, z, 6) < .12: d.put(x, h - 1, z, 'crying_obsidian'); d.put(x, h, z, 'crying_obsidian')
            elif r > 3 and hsh(x, z, 7) < .12 and d.get(x, h, z) == 'soul_soil': d.put(x, h + 1, z, 'soul_fire')
    sx, sz = c + 2, c - 3; sy = d.hm[(sx, sz)]          # a basalt spike split by its charge
    for y in range(sy + 1, sy + 7):
        sp = max(0, y - sy - 3) // 2
        d.put(sx - sp, y, sz, 'basalt'); d.put(sx + 1 + sp, y, sz, 'basalt')
    d.put(sx, sy + 1, sz + 1, 'crying_obsidian')
    bones(d, rng, c - 5, c - 5, 2, 6, extra=('wither_skeleton_skull[rotation=4]',))
    for _ in range(24):                             # dragonbugs in the faces
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3)
        for y in range(H - 1, G, -1):
            if not d.air(x, y, z):
                if y > G + 3: d.put(x, y, z, 'pearlescent_froglight')
                break
    # the valley at its foot: basalt columns, soul fire, the great bones
    for (tx, tz, th) in ((4, 5, 9), (36, 6, 12), (5, 34, 7), (35, 35, 10), (20, 38, 6)):
        h = d.hm[(tx, tz)]
        for y in range(h + 1, h + th):
            for a, b in ((0, 0), (1, 0), (0, 1)) if th > 8 else ((0, 0),): d.put(tx + a, y, tz + b, 'basalt')
    ribcage(d, c - 12, G + 1, c + 8, 4, 3.0, 5, axis='x')
    for _ in range(14):
        x = rng.randint(2, N - 3); z = rng.randint(2, N - 3)
        if (x, z) in d.hm and d.hm[(x, z)] == G and d.air(x, G + 1, z) and d.get(x, G, z) == 'soul_soil': d.put(x, G + 1, z, 'soul_fire')
    d.player(c - 8, c + 9)
    d.resident = (c - 1, d.hm[(c - 1, c)] + 1, c)
    save(d, out, 'soul_crag', ('se', 'sw', 'ne'))

WAVE4 = ['troop_hollow', 'blind_drip', 'abyss_trench', 'rooting_grounds', 'calving_ground', 'frost_wallow', 'soul_crag']


if __name__ == '__main__':
    out = sys.argv[1]; real = '--nbt' in sys.argv
    which = [a for a in sys.argv[2:] if not a.startswith('--')] or ['eyrie', 'kinghog', 'nostarion', 'honey_hollow', 'mud_wallow', 'fang_cave', 'ore_gnawings', 'under_roost'] + WAVE3 + WAVE4
    for w in which: globals()[w](out, real)
    print('ok')
