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

def save(d, out, name, views, cut=None, scale=15):
    strip_hoard(d)
    if d.real:
        p = d.S.save(f'{out}/{name}.nbt'); print('wrote', p, 'resident at', getattr(d, 'resident', None), 'size', d.S.size); return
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

if __name__ == '__main__':
    out = sys.argv[1]; real = '--nbt' in sys.argv
    which = [a for a in sys.argv[2:] if not a.startswith('--')] or ['eyrie', 'kinghog', 'nostarion', 'honey_hollow', 'mud_wallow', 'fang_cave', 'ore_gnawings', 'under_roost']
    for w in which: globals()[w](out, real)
    print('ok')
