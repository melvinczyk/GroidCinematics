"""The memory bosses' authored arenas (docs/proposals/MEMORY_ARENAS.md): one function per boss, each its own place, built block by block.
Shared here: only the canvas (put/box/line) and the render/save. No layout, footprint or palette is shared between arenas.

  python tools/memory_hall/authored.py <out dir> [proving_ground ...] [--nbt]

Renders from three corners plus a cutaway (minecraft-structure-mcp as a library; needs MC_CLIENT_JAR and MCSTRUCT_EXTRA_ASSETS, as the MCP server
has). Renders carry a red two-block marker where the player starts and a magenta one where the boss stands; --nbt writes the arena without them
(to data/groidcinematics/structures/memory/arena/<name>.nbt) and prints the player and boss spots for hall.json.
"""
import math, random, sys
from mcstructure_mcp.structure import Structure


def hsh(a, b, s):
    return (math.sin(a * 127.1 + b * 311.7 + s * 74.7) * 43758.5453) % 1


class Canvas:
    def __init__(self, sx, sy, sz, real):
        self.X, self.Y, self.Z, self.real = sx, sy, sz, real
        self.S = Structure((sx, sy, sz))
        self.player_at = self.boss_at = None

    def put(self, x, y, z, st):
        if 0 <= x < self.X and 0 <= y < self.Y and 0 <= z < self.Z:
            self.S.set(int(x), int(y), int(z), st() if callable(st) else st)

    def get(self, x, y, z):
        return self.S.get(x, y, z) if 0 <= x < self.X and 0 <= y < self.Y and 0 <= z < self.Z else None

    def box(self, x1, y1, z1, x2, y2, z2, st):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    self.put(x, y, z, st)

    def mark(self, x, y, z, who):
        """Where the player starts / the boss stands (a coloured post in renders, recorded for hall.json)."""
        if who == 'player': self.player_at = (x, y, z)
        else: self.boss_at = (x, y, z)
        if not self.real:
            c = 'red_concrete' if who == 'player' else 'magenta_concrete'
            self.put(x, y, z, c); self.put(x, y + 1, z, c)


def save(c, out, name, views=('se', 'sw', 'ne'), cut=None, scale=12):
    if c.real:
        p = c.S.save(f'{out}/{name}.nbt')
        print('wrote', p, 'size', c.S.size, 'player', c.player_at, 'boss', c.boss_at); return
    from mcstructure_mcp.assets import Assets
    from mcstructure_mcp.render import Renderer
    R = Renderer(Assets())
    yaw = {'se': 0, 'sw': 90, 'nw': 180, 'ne': 270}
    for v in views:
        R.iso(c.S, scale=scale, yaw=yaw[v]).save(f'{out}/{name}_{v}.png')
    if cut:
        y, v = cut
        R.iso(c.S, scale=scale, cut_y=y, yaw=yaw[v]).save(f'{out}/{name}_cut.png')
    print('rendered', name)


# =====================================================================================================================
# Mech Monstrosity: the Proving Ground. A weapons range in daylight where the machine was tested: a concrete apron ruled in
# yellow, the hangar it walked out of (its empty assembly cradle, crane rail, lit control windows) to the north, blast walls in
# hazard bands round the rest, pillboxes and target frames for cover against its guns and missiles, a control tower with a radar
# mast and a floodlight mast for the silhouette, missile scars in the concrete. Flat, rectilinear, sky open.
# =====================================================================================================================
def proving_ground(out, real):
    rng = random.Random(11)
    X, Y, Z, F = 80, 30, 64, 3          # F: the floor's height
    c = Canvas(X, Y, Z, real)
    # ground: three courses of footing under a concrete apron, weathered
    c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'stone')
    # the apron: poured in 8x8 slabs, each its own shade of pale concrete, thin smooth-stone joints between them
    for x in range(X):
        for z in range(Z):
            px, pz = (x - 4) // 8, (z - 16) // 8
            tone = hsh(px, pz, 1)
            st = 'light_gray_concrete' if tone < .65 else 'smooth_stone'
            if (x - 4) % 8 == 0 or (z - 16) % 8 == 0: st = 'stone'
            c.put(x, F, z, st)
    # painted lane lines down the range, a hatched danger box in front of the hangar
    for z in range(17, Z - 5):
        for lx in (22, 57):
            if z % 4 != 0: c.put(lx, F, z, 'yellow_concrete')
    for x in range(26, 54):
        for z in range(16, 22):
            if x in (26, 53) or z in (16, 21): c.put(x, F, z, 'yellow_concrete')
            elif (x + z) % 4 == 0: c.put(x, F, z, 'yellow_terracotta')
    # the walkway it came down: dark plate with yellow edges from the cradle to the danger box
    for z in range(4, 22):
        for x in range(36, 44):
            c.put(x, F, z, 'yellow_concrete' if x in (36, 43) else 'polished_deepslate' if (z % 3) else 'deepslate_tiles')

    # ---- the hangar (north): a Quonset arch x 18..61, z 0..15, 20 high at the crown, its mouth open to the south
    HX1, HX2, HZ2 = 18, 61, 15
    HM, HR, HTOP = (HX1 + HX2) / 2, (HX2 - HX1) / 2, 20
    HH = F + HTOP

    def arch(x):                                     # the arch's height over the floor at x
        u = (x - HM) / HR
        return HTOP * math.sqrt(max(0.0, 1 - u * u)) if abs(u) <= 1 else -1
    for x in range(HX1, HX2 + 1):
        top = arch(x)
        for z in range(0, HZ2 + 1):
            rib = z % 4 == 3
            for y in range(F + 1, F + 1 + int(top) + 1):
                outer = y > F + top - 1.6 or (x in (HX1, HX2))
                if z == 0 and not outer:                                         # the back wall
                    c.put(x, y, z, 'white_concrete' if (x - HX1) % 6 else 'polished_andesite'); continue
                if not outer: continue
                if rib: st = 'iron_block'
                elif y < F + 3: st = 'gray_concrete'
                else: st = 'light_gray_concrete'
                c.put(x, y, z, st)
    # the mouth: a heavy arched frame in hazard bands, the door raised into the crown
    for x in range(HX1, HX2 + 1):
        top = arch(x)
        for y in range(F + 1, F + 1 + int(top) + 1):
            if y > F + top - 3.2 or x in (HX1, HX1 + 1, HX2 - 1, HX2):
                c.put(x, y, HZ2, ('yellow_concrete' if ((x + y) // 2) % 2 else 'black_concrete') if y > F + top - 1.6 or x in (HX1, HX2) else 'iron_block')
    # the control room in the back corner: a raised box with a band of blue windows looking down on the cradle (its screens' blue)
    for x in range(HX1 + 2, HX1 + 11):
        for z in range(1, 8):
            for y in range(F + 6, F + 11):
                edge = x in (HX1 + 2, HX1 + 10) or z in (1, 7) or y in (F + 6, F + 10)
                if not edge: c.put(x, y, z, 'air'); continue
                c.put(x, y, z, 'light_blue_stained_glass' if (y in (F + 8, F + 9) and (x == HX1 + 10 or z == 7)) else 'white_concrete')
        c.put(x, F + 7, 2, 'sea_lantern' if x % 3 == 0 else 'white_concrete')
    for x, z in ((HX1 + 2, 7), (HX1 + 10, 7), (HX1 + 10, 1)):
        for y in range(F + 1, F + 6): c.put(x, y, z, 'iron_block')
    for k in range(5): c.put(HX1 + 16 - k, F + 1 + k, 5, 'polished_andesite_stairs[facing=west,half=bottom]')
    c.box(HX1 + 11, F + 5, 4, HX1 + 11, F + 5, 6, 'polished_andesite')               # the landing, and a door into the room
    c.put(HX1 + 10, F + 7, 5, 'air'); c.put(HX1 + 10, F + 8, 5, 'air')
    # the empty assembly cradle: two iron towers with arms reaching in, chains hanging where the machine hung, a crane rail above
    for cx in (33, 46):
        c.box(cx, F + 1, 2, cx + 1, F + 14, 3, 'iron_block')
        for y in (F + 5, F + 10):
            for k in range(1, 4):
                c.put(cx + (k if cx < 40 else -k + 1), y, 3, 'iron_bars[east=true,west=true]')
        c.put(cx, F + 14, 4, 'iron_block'); c.put(cx + 1, F + 14, 4, 'iron_block')
    for x in range(HX1 + 1, HX2):
        if arch(x) > 17: c.put(x, F + 17, 7, 'polished_basalt[axis=x]')
    for x in (37, 39, 41, 43):
        L = 6 + (x % 3)
        for y in range(F + 16 - L, F + 17): c.put(x, y, 7, 'chain[axis=y]')
    for x in (39, 40): c.put(x, F + 16, 7, 'iron_block')   # the trolley
    c.put(39, F + 15, 7, 'anvil[facing=north]')
    # workbenches and racks along the back wall: smithing/blast furnaces, a spare gun barrel on stands
    for x in range(HX1 + 2, 30, 3):
        c.put(x, F + 1, 1, 'blast_furnace[facing=south]'); c.put(x + 1, F + 1, 1, 'smithing_table')
        c.put(x, F + 2, 1, 'iron_trapdoor[half=bottom,facing=south]')
    for x in range(50, HX2 - 1, 3):
        c.put(x, F + 1, 1, 'barrel[facing=up]'); c.put(x + 1, F + 1, 1, 'anvil[facing=east]')
    for x in range(48, 57):                                                       # a barrel off the guns, on two stands
        c.put(x, F + 2, 11, 'polished_basalt[axis=x]' if x % 4 else 'iron_block')
    for x in (49, 55): c.put(x, F + 1, 11, 'iron_bars')
    for x in range(22, 30): c.put(x, F + 1, 10, 'lightning_rod[facing=east]' if x % 2 else 'iron_block')   # cable reels
    # floodlights in the roof
    for x in range(HX1 + 3, HX2, 6):
        for z in (4, 11): c.put(x, F + int(arch(x)) - 1, z, 'sea_lantern')

    # ---- the gantry crane spanning the range: A-frame legs on floor rails, a box girder in hazard yellow, a trolley and hook.
    # Its legs are cover; the girder is the range's skyline.
    GZ = 33
    for x in range(2, X - 2):
        for z in (GZ - 3, GZ + 3): c.put(x, F, z, 'polished_deepslate') if x < 8 or x > 71 else None
    for lx in (5, 74):
        for z in range(GZ - 6, GZ + 7): c.put(lx, F, z, 'polished_deepslate'); c.put(lx, F + 1, z, 'rail[shape=north_south]') if abs(z - GZ) > 3 else None
        for y in range(F + 1, F + 16):
            spread = int((F + 16 - y) * .28)
            for z in (GZ - spread, GZ + spread):
                for dx in (-1, 0, 1): c.put(lx + dx, y, z, 'yellow_concrete' if dx == 0 and y % 3 else 'iron_block')
            if y in (F + 5, F + 10):
                for z in range(GZ - spread, GZ + spread + 1): c.put(lx, y, z, 'iron_block')
        for z in range(GZ - 5, GZ + 6):
            for dx in (-1, 0, 1): c.put(lx + dx, F + 1, z, 'iron_block') if abs(z - GZ) in (4, 5) else None
    for x in range(3, X - 3):
        for y in (F + 16, F + 17, F + 18):
            for z in (GZ - 1, GZ, GZ + 1):
                side = z != GZ or y != F + 17
                c.put(x, y, z, ('yellow_concrete' if (x // 3) % 2 else 'black_concrete') if (y == F + 17 and z != GZ) else 'iron_block' if side else 'air')
    for x in (37, 38, 39, 40):                                                       # the trolley under the girder, its hook down
        c.put(x, F + 15, GZ, 'iron_block'); c.put(x, F + 15, GZ - 1, 'iron_trapdoor[half=top,facing=north,open=false]')
    for y in range(F + 8, F + 15): c.put(38, y, GZ, 'chain[axis=y]'); c.put(39, y, GZ, 'chain[axis=y]')
    c.put(38, F + 7, GZ, 'iron_block'); c.put(39, F + 7, GZ, 'iron_block'); c.put(38, F + 6, GZ, 'anvil[facing=east]')

    # ---- blast walls (east, west, south): 5 high, gray concrete, hazard band, iron caps on every buttress
    def blast(x, z, buttress):
        for y in range(F + 1, F + 6):
            st = 'gray_concrete'
            if y == F + 3: st = 'yellow_concrete' if ((x + z) // 2) % 2 else 'black_concrete'
            if buttress: st = 'polished_andesite' if y < F + 5 else 'iron_block'
            c.put(x, y, z, st)
        if not buttress: c.put(x, F + 6, z, 'smooth_stone_slab[type=bottom]')
    for z in range(HZ2 + 1, Z):
        blast(0, z, z % 7 == 0); blast(X - 1, z, z % 7 == 0)
        c.put(1, F + 1, z, 'gray_concrete' if z % 7 else 'polished_andesite')      # buttress foot
        c.put(X - 2, F + 1, z, 'gray_concrete' if z % 7 else 'polished_andesite')
    for x in range(0, X):
        blast(x, Z - 1, x % 7 == 0)
    for x in range(0, HX1):                         # the hangar's shoulders close the north corners
        for z in range(0, HZ2 + 1):
            if x == 0 or z == 0: blast(x, z, z % 7 == 0 or x % 7 == 0)
    for x in range(HX2 + 1, X):
        for z in range(0, HZ2 + 1):
            if x == X - 1 or z == 0: blast(x, z, z % 7 == 0 or x % 7 == 0)
    # fuel tanks and crates in the north corners (beside the hangar)
    for tx, tz in ((7, 6), (72, 6)):
        for y in range(F + 1, F + 8):
            for dx in range(-3, 4):
                for dz in range(-3, 4):
                    r = math.hypot(dx, dz)
                    if r <= 3.2 and (r > 2.2 or y in (F + 1, F + 7)): c.put(tx + dx, y, tz + dz, 'white_concrete' if y not in (F + 3, F + 6) else 'red_concrete')
    for x, z in ((4, 12), (5, 12), (4, 13), (75, 12), (74, 13), (75, 13)):
        c.put(x, F + 1, z, 'barrel[facing=up]')

    # ---- the control tower (south-east): 7x7, 15 high, a band of blue windows, the radar on top
    TX, TZ = 68, 52
    for y in range(F + 1, F + 16):
        for x in range(TX, TX + 7):
            for z in range(TZ, TZ + 7):
                edge = x in (TX, TX + 6) or z in (TZ, TZ + 6)
                if not edge: continue
                corner = x in (TX, TX + 6) and z in (TZ, TZ + 6)
                if corner: st = 'polished_andesite'
                elif F + 11 <= y <= F + 13: st = 'light_blue_stained_glass'
                elif y == F + 14: st = 'iron_block'
                else: st = 'white_concrete'
                c.put(x, y, z, st)
    c.box(TX, F + 15, TZ, TX + 6, F + 15, TZ + 6, 'smooth_stone_slab[type=bottom]')
    c.put(TX + 3, F + 10, TZ + 3, 'sea_lantern')
    for y in range(F + 16, F + 22): c.put(TX + 3, y, TZ + 3, 'iron_bars')       # radar mast
    for dx in range(-2, 3):
        for dy in (0, 1):
            c.put(TX + 3 + dx, F + 22 + dy, TZ + 3, 'iron_trapdoor[half=bottom,facing=north,open=true]' if abs(dx) == 2 else 'iron_block')
    c.put(TX + 3, F + 24, TZ + 3, 'lightning_rod')
    c.put(TX + 3, F + 1, TZ, 'iron_door[facing=north,half=lower]'); c.put(TX + 3, F + 2, TZ, 'iron_door[facing=north,half=upper]')
    # the floodlight mast (south-west)
    MX, MZ = 7, 56
    for y in range(F + 1, F + 20):
        for dx, dz in ((0, 0), (2, 0), (0, 2), (2, 2)):
            c.put(MX + dx, y, MZ + dz, 'iron_bars' if y % 4 else 'iron_block')
    c.box(MX - 1, F + 20, MZ - 1, MX + 3, F + 20, MZ + 3, 'iron_block')
    for dx in range(0, 3): c.put(MX + dx, F + 21, MZ - 1, 'sea_lantern'); c.put(MX + dx, F + 22, MZ - 1, 'iron_trapdoor[half=bottom,facing=north,open=true]')

    # ---- cover: three pillboxes, staggered (one west, one east, one centre-south)
    def pillbox(x0, z0, w, d, face):
        for x in range(x0, x0 + w):
            for z in range(z0, z0 + d):
                for y in range(F + 1, F + 4):
                    edge = x in (x0, x0 + w - 1) or z in (z0, z0 + d - 1)
                    slit = y == F + 2 and ((face == 'n' and z == z0) or (face == 's' and z == z0 + d - 1)) and x0 < x < x0 + w - 1
                    if y == F + 3: c.put(x, y, z, 'gray_concrete')
                    elif edge: c.put(x, y, z, 'iron_bars[east=true,west=true]' if slit else 'light_gray_concrete')
                    else: c.put(x, y, z, 'air')
                c.put(x, F + 4, z, 'smooth_stone_slab[type=bottom]')
        # an opening on the far side, so a player can duck in
        door = z0 + d - 1 if face == 'n' else z0
        c.put(x0 + w // 2, F + 1, door, 'air'); c.put(x0 + w // 2, F + 2, door, 'air')
    pillbox(12, 30, 7, 5, 'n'); pillbox(61, 34, 7, 5, 'n'); pillbox(36, 46, 8, 5, 'n')
    # sandbag lines (mud-brick slabs) in front of the targets
    for x in range(26, 34): c.put(x, F + 1, 40, 'mud_brick_slab[type=bottom]' if x % 3 else 'mud_bricks')
    for x in range(48, 56): c.put(x, F + 1, 28, 'mud_brick_slab[type=bottom]' if x % 3 else 'mud_bricks')
    # target frames down the south of the range, some shot through
    for i, tx in enumerate(range(10, 72, 9)):
        if 30 <= tx <= 46: continue
        tz = 58 - (i % 2) * 2
        c.put(tx, F + 1, tz, 'oak_fence'); c.put(tx + 2, F + 1, tz, 'oak_fence')
        for dx in range(0, 3):
            for dy in (2, 3):
                if not (i % 3 == 1 and dx == 1 and dy == 2): c.put(tx + dx, F + dy, tz, 'target' if (dx == 1 and dy == 3) else 'hay_block')
    # missile scars: shallow craters, rimmed with rubble, scorched at the heart
    for (sx, sz, r) in ((27, 33, 2.6), (52, 44, 3.1), (17, 46, 2.2), (60, 24, 2.4), (45, 56, 1.8)):
        for x in range(int(sx - r - 2), int(sx + r + 3)):
            for z in range(int(sz - r - 2), int(sz + r + 3)):
                d = math.hypot(x - sx, z - sz)
                if d < r * .55: c.put(x, F, z, 'coal_block' if hsh(x, z, 5) < .5 else 'blackstone'); c.put(x, F - 1, z, 'gravel')
                elif d < r: c.put(x, F, z, 'gravel' if hsh(x, z, 6) < .5 else 'gray_concrete_powder')
                elif d < r + 1.2 and hsh(x, z, 7) < .45: c.put(x, F + 1, z, 'cobblestone_slab[type=bottom]' if hsh(x, z, 8) < .6 else 'andesite_slab[type=bottom]')
    # spent shell casings in heaps where it stood its ground (lightning rods lying on the concrete, copper gone dull)
    for k in range(18):
        x, z = 30 + rng.randrange(20), 22 + rng.randrange(8)
        if c.get(x, F + 1, z) in (None, 'minecraft:air', 'air'): c.put(x, F + 1, z, rng.choice(['lightning_rod[facing=east]', 'lightning_rod[facing=south]']))

    c.mark(40, F + 1, 18, 'boss')
    c.mark(40, F + 1, 54, 'player')
    save(c, out, 'proving_ground', cut=(F + 8, 'se'))


# =====================================================================================================================
# Dead Horn: the Fossil Quarry. A dig abandoned in a badlands basin at dusk: a long oval floor of packed mud under terraced walls
# of banded terracotta with a seam of bone through them; what was dug up is its kin: three colossal ribcages arching over the
# floor (one sunk, one tilted), a horned skull bigger than a house at the north end to fight through, the diggers' scaffolds,
# grids and rope lines on the terraces, and a tar pit at the south end that its charge runs into. Long, so the charge has room.
# =====================================================================================================================
def fossil_quarry(out, real):
    rng = random.Random(23)
    X, Y, Z, F = 64, 34, 100, 4
    cx, cz, rx, rz = 31.5, 49.5, 26.0, 45.0
    c = Canvas(X, Y, Z, real)
    BANDS = ['terracotta', 'orange_terracotta', 'orange_terracotta', 'red_terracotta', 'white_terracotta', 'terracotta', 'brown_terracotta',
             'yellow_terracotta', 'red_terracotta', 'light_gray_terracotta', 'orange_terracotta', 'terracotta', 'white_terracotta']
    SEAM = F + 9

    def wob(x, z, s):
        return (math.sin(x * .31 + s) + math.sin(z * .23 + s * 1.7) + math.sin((x + z) * .17 + s * .6)) / 3

    def strata(x, y, z):
        if abs(y - SEAM) == 0 and hsh(x, z + y, 9) < .35: return 'bone_block[axis=x]' if hsh(x, z, 3) < .5 else 'bone_block[axis=z]'
        return BANDS[int(y + 1.4 * wob(x, z, 2)) % len(BANDS)]

    def ell(x, z):
        return math.hypot((x - cx) / rx, (z - cz) / rz) + .045 * wob(x, z, 5)

    # two ramps up the terraces (east side going north, west side going south): a sector where the ground rises one a block
    def ramp(x, z):
        a = math.degrees(math.atan2(z - cz, x - cx)) % 360
        return (330 <= a or a <= 6) or (150 <= a <= 186)

    heights = {}
    for x in range(X):
        for z in range(Z):
            e = ell(x, z)
            if e < .74: h = F
            elif ramp(x, z) and e < .98: h = F + int((e - .74) / .24 * 8)
            elif e < .84: h = F + 3
            elif e < .93: h = F + 7
            else: h = min(Y - 3, F + 7 + int((e - .93) * 140) + int(4 * wob(x, z, 8)))
            heights[(x, z)] = h
            for y in range(0, h + 1): c.put(x, y, z, strata(x, y, z))
            # the floor and the terrace tops are worked earth, not stone
            if h < Y - 8:
                blob = wob(x * 1.7, z * 1.7, 11)
                c.put(x, h, z, 'packed_mud' if blob < .15 else 'coarse_dirt' if blob < .5 else 'red_sand')
                if h == F and hsh(x, z, 12) < .04: c.put(x, h + 1, z, 'dead_bush')
            elif hsh(x, z, 13) < .08: c.put(x, h + 1, z, 'dead_bush')

    # ---- the tar pit at the south end: the floor sinks two, dark mud with a crust and black seep at its rim
    pcx, pcz = 32, 84
    for x in range(X):
        for z in range(Z):
            d = math.hypot((x - pcx) / 11.0, (z - pcz) / 7.5) + .08 * wob(x, z, 7)
            if d < 1 and heights[(x, z)] == F:
                c.put(x, F, z, 'air'); c.put(x, F - 1, z, 'mud' if d < .8 else 'soul_soil')
                if d < .55: c.put(x, F - 1, z, 'air'); c.put(x, F - 2, z, 'mud')
                if hsh(x, z, 14) < .07: c.put(x, F - (2 if d < .55 else 1), z, 'black_concrete_powder')
            elif d < 1.25 and heights[(x, z)] == F:
                c.put(x, F, z, 'black_concrete_powder' if hsh(x, z, 15) < .3 else 'mud')
    for bx, bz in ((28, 85), (35, 82), (31, 88)):                                    # what the tar kept: bones breaking its surface
        c.put(bx, F - 1, bz, 'bone_block[axis=y]'); c.put(bx, F, bz, 'bone_block[axis=y]')
    c.put(37, F - 1, 86, 'skeleton_skull[rotation=7]')

    # ---- ribcages: a spine high over the floor, ribs curving down both sides into the earth
    def ribcage(z0, n, span, hgt, sink, tilt):
        for i in range(n):
            z = z0 + i * 3
            sp = span * (1 - abs(i - n / 2) / (n * 1.1))
            for t in range(0, 41):
                a = math.pi * t / 40
                x = cx + math.cos(a) * sp
                y = F + hgt * math.sin(a) - sink + tilt * math.cos(a)
                st = 'bone_block[axis=y]' if math.sin(a) < .7 else 'bone_block[axis=x]'
                if y >= F - 1: c.put(round(x), round(y), z, st)
        for z in range(z0 - 3, z0 + n * 3 + 1):                                          # the spine, vertebrae every other block
            y = round(F + hgt - sink + .4)
            c.put(round(cx), y, z, 'bone_block[axis=z]')
            if z % 2 == 0: c.put(round(cx), y + 1, z, 'bone_block[axis=y]'); c.put(round(cx) - 1, y, z, 'bone_block[axis=x]'); c.put(round(cx) + 1, y, z, 'bone_block[axis=x]')
    ribcage(34, 5, 15, 14, 0, 0)          # whole, the biggest
    ribcage(55, 4, 14, 12, 4, 2.5)        # sunk and listing east
    ribcage(68, 3, 11, 9, 3, -2)          # half-buried, listing west
    # bone scatter on the floor
    for k in range(35):
        x, z = rng.randrange(10, 54), rng.randrange(14, 76)
        if heights[(x, z)] == F and c.get(x, F + 1, z) in (None, 'minecraft:air', 'air'):
            c.put(x, F + 1, z, rng.choice(['bone_block[axis=x]', 'bone_block[axis=z]', 'bone_block[axis=y]', 'calcite']) if k % 3 else 'skeleton_skull[rotation=%d]' % rng.randrange(16))

    # ---- the skull at the north end, facing south: a cranium the player can walk through, jaw open, two great horns
    sx, sy, sz = 31.5, F, 14
    for x in range(X):
        for y in range(F, F + 16):
            for z in range(2, 30):
                dx, dy, dz = (x - sx) / 9.0, (y - sy) / 9.5, (z - sz) / 12.0
                r = math.sqrt(dx * dx + dy * dy + dz * dz)
                if r < 1.0 and not (r < .82):                                  # a shell of bone
                    c.put(x, y, z, 'bone_block[axis=y]' if hsh(x, y + z, 2) < .8 else 'calcite')
                elif r < .82 and y > F:
                    c.put(x, y, z, 'air')
    for x in range(X):                                                         # the jaw's mouth: open to the south, tall enough to walk in
        for y in range(F + 1, F + 7):
            for z in range(18, 28):
                if abs(x - sx) < 6.5 - (y - F) * .35: c.put(x, y, z, 'air')
    for x in range(X):                                                         # teeth along the upper and lower jaw
        if abs(x - sx) < 6 and x % 2 == 0:
            c.put(x, F + 6, 25, 'pointed_dripstone[vertical_direction=down,thickness=tip]')
            c.put(x, F + 1, 25, 'pointed_dripstone[vertical_direction=up,thickness=tip]')
    for ex in (sx - 4.5, sx + 4.5):                                            # eye sockets
        for y in (F + 9, F + 10):
            for z in (21, 22):
                c.put(round(ex), y, z, 'air')
    for side in (-1, 1):                                                       # horns: sweeping out and forward, tapering
        for t in range(0, 60):
            u = t / 59
            x = sx + side * (7 + 13 * u)
            y = F + 12 + 9 * math.sin(u * math.pi * .8)
            z = sz + 2 + 10 * u * u
            w = 2.2 * (1 - u) + .4
            for a in range(int(x - w - 1), int(x + w + 2)):
                for b in range(int(y - w - 1), int(y + w + 2)):
                    if math.hypot(a - x, b - y) <= w: c.put(a, b, round(z), 'bone_block[axis=x]' if u < .8 else 'calcite')
    # the nasal horn
    for k in range(5): c.put(round(sx), F + 14 + k, 24 - k // 2, 'bone_block[axis=y]' if k < 4 else 'calcite')

    # ---- the diggers: scaffolds and ladders up the terraces, grids strung on the terraces, a camp, lanterns on posts
    def scaffold(x0, z0, h):
        for y in range(heights.get((x0, z0), F) + 1, h):
            for dx, dz in ((0, 0), (2, 0), (0, 2), (2, 2)): c.put(x0 + dx, y, z0 + dz, 'stripped_spruce_log[axis=y]' if (dx, dz) == (0, 0) else 'spruce_fence')
            if (y - F) % 3 == 0:
                for dx in range(3):
                    for dz in range(3): c.put(x0 + dx, y, z0 + dz, 'spruce_slab[type=top]')
        c.put(x0 + 1, h, z0 + 1, 'lantern[hanging=false]')
    scaffold(5, 42, F + 11); scaffold(56, 56, F + 11); scaffold(7, 66, F + 8)
    for gx, gz in ((6, 26), (52, 30), (50, 70)):
        h = heights.get((gx, gz), F)
        for i in range(0, 7):
            for j in range(0, 7):
                x, z = gx + i, gz + j
                if heights.get((x, z), -1) != h: continue
                if i % 3 == 0 and j % 3 == 0: c.put(x, h + 1, z, 'spruce_fence')
                elif i % 3 == 0 or j % 3 == 0: c.put(x, h + 1, z, 'tripwire[east=true,west=true]' if j % 3 == 0 else 'tripwire[north=true,south=true]')
                elif hsh(x, z, 16) < .35: c.put(x, h, z, 'suspicious_sand' if hsh(x, z, 17) < .5 else 'suspicious_gravel')
    for z in range(30, 66, 6):                                                 # rope lines along the west terrace
        for x in (4, 59):
            h = heights.get((x, z), F)
            c.put(x, h + 1, z, 'spruce_fence'); c.put(x, h + 2, z, 'lantern[hanging=false]' if z % 12 == 0 else 'spruce_fence')
    # the camp on the high terrace by the tar pit: a tent, crates, a cold fire
    tx, tz = 54, 78
    th = heights.get((tx, tz), F)
    for k in range(4):
        for dz in range(5):
            c.put(tx - k, th + 1 + k, tz + dz, 'white_wool' if k < 3 else 'spruce_planks')
            c.put(tx - 6 + k, th + 1 + k, tz + dz, 'white_wool' if k < 3 else 'spruce_planks')
    for x, z, st in ((tx + 1, tz, 'barrel[facing=up]'), (tx + 1, tz + 1, 'barrel[facing=up]'), (tx - 3, tz + 6, 'campfire[lit=false]'),
                     (tx - 1, tz + 6, 'chiseled_bookshelf')):
        c.put(x, th + 1, z, st)

    c.mark(32, F + 1, 46, 'boss')
    c.mark(32, F + 1, 74, 'player')
    save(c, out, 'fossil_quarry', cut=(F + 12, 'se'))


# =====================================================================================================================
# Abyssal Warden: the Echo Well. The sinkhole under an ancient city that the sculk grew out of: a deep round shaft, the fight on
# its sculk-grown floor, two ledges stepping up the wall by ramps, and at the centre the city's portal frame broken off its wall,
# the sculk radiating from the catalysts at its foot in veins across the floor. Soul fire is the only light. Round, tiered, dark.
# =====================================================================================================================
def echo_well(out, real):
    rng = random.Random(31)
    N, Y, F = 64, 50, 3
    m = (N - 1) / 2
    c = Canvas(N, Y, N, real)

    def wob(a, s):
        return (math.sin(a * 3 + s) + math.sin(a * 5 + s * 1.3) * .6 + math.sin(a * 9 + s * .7) * .3) / 1.9

    def ramp(a):                                         # two ramp sectors climbing the ledges, opposite each other
        return (40 <= a <= 82) or (220 <= a <= 262)
    heights = {}
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - m, z - m)
            a = math.degrees(math.atan2(z - m, x - m)) % 360
            rr = r - 1.2 * wob(math.radians(a), 1)
            if rr < 20: h = F
            elif ramp(a) and rr < 27.5:
                t = (a - (40 if a < 180 else 220)) / 42                       # along the ramp: rises with the angle, one block a step
                h = F + min(13, int(t * 14)) if rr >= 20 else F
                h = max(h, F + (6 if rr >= 23.5 and t > .45 else 0))
            elif rr < 23.5: h = F + 6
            elif rr < 27.5: h = F + 13
            else: h = Y - 2 - int(3 * (1 + wob(math.radians(a), 4)))
            heights[(x, z)] = h
            for y in range(0, h + 1):
                if y == h and h < Y - 8: st = 'deepslate_tiles' if hsh(x, z, 2) < .7 else 'cracked_deepslate_tiles'
                elif (y - F) % 9 == 8: st = 'reinforced_deepslate' if hsh(x, y, z) < .25 else 'polished_deepslate'
                elif (y // 3 + int(a // 12)) % 2: st = 'deepslate_bricks' if hsh(x * 3, y, z) < .8 else 'cracked_deepslate_bricks'
                else: st = 'deepslate_tiles' if hsh(x, y * 2, z) < .8 else 'cobbled_deepslate'
                c.put(x, y, z, st)
    # the wall's sculk: patches that thicken toward the floor
    for x in range(N):
        for z in range(N):
            h = heights[(x, z)]
            if h >= Y - 8:
                for y in range(F + 14, h + 1):
                    if hsh(x, y, z * 2) < .14 * (1 - (y - F) / (Y - F)) ** 2 * 2.2: c.put(x, y, z, 'sculk')
    # sculk veins on the floor: eight wandering lines from the centre out to the wall, widening as they go
    for k in range(8):
        a0 = k * math.pi / 4 + .2
        for step in range(0, 60):
            rr = 3 + step * .45
            a = a0 + .25 * math.sin(step * .21 + k)
            x, z = m + math.cos(a) * rr, m + math.sin(a) * rr
            w = .6 + step / 40
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    if math.hypot(dx, dz) <= w:
                        px, pz = round(x + dx), round(z + dz)
                        h = heights.get((px, pz))
                        if h is not None and h < Y - 8: c.put(px, h, pz, 'sculk')
    for x in range(N):                                    # and a bloom of sculk round the centre
        for z in range(N):
            r = math.hypot(x - m, z - m)
            if r < 9 and hsh(x, z, 6) < 1 - r / 9: c.put(x, F, z, 'sculk')
            elif heights[(x, z)] == F and hsh(x, z, 7) < .05: c.put(x, F + 1, z, 'sculk_vein[down=true]')

    # ---- the broken portal frame at the centre, facing along z: two legs and an arch of reinforced deepslate, its top-right gone
    px0, pz = round(m), round(m) + 2
    for x in range(px0 - 12, px0 + 13):                      # a stepped dais under it
        for z in range(pz - 4, pz + 6):
            if abs(x - px0) <= 12 - (1 if z in (pz - 4, pz + 5) else 0): c.put(x, F + 1, z, 'polished_deepslate' if abs(x - px0) < 11 else 'deepslate_tile_slab[type=bottom]')
    for x in range(px0 - 11, px0 + 12):
        for y in range(F + 2, F + 20):
            dx = abs(x - px0)
            inner = dx <= 6 and y <= F + 13 + (2 if dx <= 4 else 0) + (1 if dx <= 2 else 0)
            outer = dx <= 10 and y <= F + 15 + (2 if dx <= 7 else 0) + (2 if dx <= 4 else 0) + (1 if dx <= 1 else 0)
            if outer and not inner:
                broken = x > px0 + 3 and y > F + 11 + (x - px0 - 3) * 1.4
                if broken: continue
                ring = dx >= 9 or y >= F + 16 + (2 if dx <= 4 else 0) or dx == 7 and y < F + 16
                for zz in (pz, pz + 1, pz + 2):
                    if zz != pz + 1 and not ring: continue                 # the frame's faces in reinforced deepslate, its core in tiles
                    st = 'reinforced_deepslate' if (ring or zz != pz + 1) else 'deepslate_tiles'
                    if zz == pz + 1 and not ring: st = 'chiseled_deepslate' if (y - F) % 4 == 0 else 'deepslate_tiles'
                    c.put(x, y, zz, st)
    for x, y, z in ((px0 + 7, F + 2, pz + 4), (px0 + 8, F + 2, pz + 5), (px0 + 8, F + 3, pz + 4), (px0 + 10, F + 2, pz + 3), (px0 + 6, F + 1, pz + 7), (px0 + 9, F + 1, pz + 7)):
        c.put(x, y, z, 'reinforced_deepslate')                          # the fallen piece of its crown
    for x in (px0 - 3, px0 + 3, px0):                                   # catalysts at its foot
        c.put(x, F + 1, pz - 2, 'sculk_catalyst')
    c.put(px0 - 1, F + 2, pz - 1, 'sculk_shrieker[can_summon=false]'); c.put(px0 + 2, F + 2, pz - 1, 'sculk_sensor')

    # ---- the ledges: shriekers and sensors grown along them, soul fire braziers, candles, soot
    for x in range(N):
        for z in range(N):
            h = heights[(x, z)]
            if h in (F + 6, F + 13) and c.get(x, h + 1, z) in (None, 'minecraft:air', 'air'):
                hh = hsh(x, z, 9)
                if hh < .035: c.put(x, h + 1, z, 'sculk_shrieker[can_summon=false]')
                elif hh < .06: c.put(x, h + 1, z, 'sculk_sensor')
                elif hh < .075: c.put(x, h + 1, z, 'candle[candles=3,lit=true]')
                elif hh < .25: c.put(x, h, z, 'sculk')
    for k in range(10):
        a = k * 2 * math.pi / 10 + .3
        for rr, h in ((21.6, F + 6), (25.6, F + 13)):
            if k % 2 == (0 if h == F + 6 else 1):
                x, z = round(m + math.cos(a) * rr), round(m + math.sin(a) * rr)
                if heights.get((x, z)) != h: continue
                c.put(x, h + 1, z, 'polished_deepslate_wall'); c.put(x, h + 2, z, 'soul_soil'); c.put(x, h + 3, z, 'soul_fire')
    # soul lanterns hung on chains from the upper wall, over the floor's edge
    for k in range(8):
        a = k * math.pi / 4
        x, z = round(m + math.cos(a) * 27.5), round(m + math.sin(a) * 27.5)
        for y in range(F + 17, F + 24): c.put(x, y, z, 'chain[axis=y]')
        c.put(x, F + 16, z, 'soul_lantern[hanging=true]')
    # dripping points under the ledge lips
    for x in range(N):
        for z in range(N):
            if heights[(x, z)] == F + 6 and any(heights.get((x + dx, z + dz)) == F for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))) and hsh(x, z, 11) < .15:
                c.put(x, F + 6, z, 'sculk')

    c.mark(round(m), F + 1, round(m) - 8, 'boss')
    c.mark(round(m), F + 1, round(m) + 16, 'player')
    save(c, out, 'echo_well', views=('se', 'sw'), cut=(F + 16, 'se'))


# =====================================================================================================================
# Devourer of Gods: the Broken Observatory. The wreck of an astral observatory adrift in the void: an 81-wide deck of blackstone
# inlaid with a purpur star chart, its rim crumbled into a ring of drifting fragments, a great copper telescope still on its mount,
# and over it two enormous broken armillary rings, tilted, for the worm to coil through. Nothing walls it: the sky is the arena.
# =====================================================================================================================
def broken_observatory(out, real):
    rng = random.Random(41)
    N, Y, F = 127, 78, 22
    m = (N - 1) / 2
    c = Canvas(N, Y, N, real)
    R = 40
    # the deck and the rock it sits on: an inverted cone of end stone and obsidian, eroded at the rim
    for x in range(N):
        for z in range(N):
            r = math.hypot(x - m, z - m)
            a = math.atan2(z - m, x - m)
            edge = R - 2.5 * (1 + math.sin(a * 7) * .6 + math.sin(a * 13 + 1) * .4) - (3 * hsh(x, z, 3) if r > R - 6 else 0)
            if r > edge: continue
            depth = int((1 - r / R) ** .7 * 20) + 2
            for y in range(F - depth, F):
                c.put(x, y, z, 'obsidian' if hsh(x, y, z) < .25 else 'end_stone' if y < F - 3 else 'blackstone')
            # the star chart: concentric rings and twelve meridians of purpur in polished blackstone
            ring = any(abs(r - rr) < .55 for rr in (6, 14, 24, 34))
            meridian = r > 6 and min(abs(((math.degrees(a) % 30) + 30) % 30), 30 - ((math.degrees(a) % 30 + 30) % 30)) * math.pi / 180 * r < .6
            st = 'polished_blackstone' if hsh(x, z, 1) < .85 else 'polished_blackstone_bricks'
            if ring or meridian: st = 'purpur_block'
            if r > edge - 2: st = 'cracked_polished_blackstone_bricks' if hsh(x, z, 2) < .6 else 'end_stone_bricks'
            c.put(x, F, z, st)
    # constellations on the chart: amethyst stars joined in the floor, crying obsidian for the bright ones
    for k in range(70):
        a, r = rng.uniform(0, 2 * math.pi), rng.uniform(7, 33)
        x, z = round(m + math.cos(a) * r), round(m + math.sin(a) * r)
        if c.get(x, F, z): c.put(x, F, z, 'crying_obsidian' if k % 7 == 0 else 'amethyst_block')
    # the drifting fragments round the rim
    for k in range(26):
        a = k * 2 * math.pi / 26 + rng.uniform(-.1, .1)
        r = rng.uniform(R + 4, R + 18)
        fx, fz, fy = m + math.cos(a) * r, m + math.sin(a) * r, F + rng.randint(-6, 5)
        s = rng.uniform(1.6, 3.6)
        for x in range(int(fx - s - 1), int(fx + s + 2)):
            for z in range(int(fz - s - 1), int(fz + s + 2)):
                d = math.hypot(x - fx, z - fz)
                if d > s: continue
                dep = int((1 - d / s) * s * 1.6) + 1
                for y in range(fy - dep, fy + 1):
                    c.put(x, y, z, 'polished_blackstone_bricks' if y == fy and hsh(x, z, 4) < .6 else 'end_stone' if hsh(x, y, z) < .5 else 'obsidian')
        if k % 4 == 0: c.put(round(fx), fy + 1, round(fz), 'end_rod')

    # ---- two armillary rings, tilted, broken where a section fell
    def torus(cy, rad, tilt_x, tilt_z, gap, band):
        for i in range(int(rad * 2 * math.pi * 3)):
            t = i / (rad * 2 * math.pi * 3) * 2 * math.pi
            if gap[0] <= t <= gap[1]: continue
            px, py, pz = math.cos(t) * rad, 0.0, math.sin(t) * rad
            py, pz = py * math.cos(tilt_x) - pz * math.sin(tilt_x), py * math.sin(tilt_x) + pz * math.cos(tilt_x)
            px, py = px * math.cos(tilt_z) - py * math.sin(tilt_z), px * math.sin(tilt_z) + py * math.cos(tilt_z)
            st = band if (i // 7) % 4 == 0 else 'crying_obsidian' if (i // 7) % 4 == 2 else 'obsidian'
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    if dx and dy: continue
                    c.put(round(m + px) + dx, round(cy + py) + dy, round(m + pz), st)
                    c.put(round(m + px), round(cy + py) + dy, round(m + pz) + dx, st)
            if i % 40 == 0: c.put(round(m + px), round(cy + py) + 2, round(m + pz), 'end_rod')
    torus(F + 36, 30, math.radians(28), math.radians(8), (2.1, 2.6), 'amethyst_block')
    torus(F + 40, 50, math.radians(-12), math.radians(-24), (4.4, 5.0), 'purpur_block')
    # where the fallen ring sections landed: a broken arc of crying obsidian embedded in the deck
    for i in range(30):
        t = 2.15 + i * .015
        x, z = round(m + math.cos(t) * 26), round(m + math.sin(t) * 26)
        c.put(x, F + 1, z, 'crying_obsidian'); c.put(x, F + 2 if i % 3 else F + 1, z, 'crying_obsidian')

    # ---- the telescope on its mount (south-east of centre): a drum of blackstone, the tube of weathered copper pointing at the sky
    tx, tz = round(m + 18), round(m + 14)
    for x in range(tx - 5, tx + 6):
        for z in range(tz - 5, tz + 6):
            d = math.hypot(x - tx, z - tz)
            if d <= 5:
                for y in range(F + 1, F + 4): c.put(x, y, z, 'polished_blackstone_bricks' if d > 4 or y == F + 3 else 'blackstone')
                if d > 4.4: c.put(x, F + 4, z, 'polished_blackstone_slab[type=bottom]')
    el, az, L = math.radians(40), math.atan2(14, 18), 30
    for s in range(0, L * 3):
        u = s / 3 - 8
        ox, oy, oz = math.cos(el) * math.cos(az) * u, math.sin(el) * u, math.cos(el) * math.sin(az) * u
        rad = 2.6 if u < 14 else 2.0
        for a in range(0, 24):
            th = a / 24 * 2 * math.pi
            px = ox + math.cos(th) * rad * math.sin(az)
            pz = oz - math.cos(th) * rad * math.cos(az)
            py = oy + math.sin(th) * rad
            hh = abs(round(u) % 6)
            st = 'weathered_cut_copper' if hh else 'oxidized_copper'
            if u > L - 9.5: st = 'tinted_glass' if u > L - 9 + .5 else 'oxidized_cut_copper'
            c.put(round(tx + px), round(F + 6 + py), round(tz + pz), st)
    # the orrery at the centre: a ring of end rods round a small dais
    for x in range(round(m) - 2, round(m) + 3):
        for z in range(round(m) - 2, round(m) + 3):
            c.put(x, F + 1, z, 'polished_blackstone_slab[type=bottom]' if abs(x - m) == 2 or abs(z - m) == 2 else 'crying_obsidian')
    for dx, dz in ((-2, -2), (2, -2), (-2, 2), (2, 2)): c.put(round(m) + dx, F + 2, round(m) + dz, 'end_rod')

    c.mark(round(m), F + 1, round(m) - 20, 'boss')
    c.mark(round(m), F + 1, round(m) + 20, 'player')
    save(c, out, 'broken_observatory', views=('se', 'ne'), scale=7)


# =====================================================================================================================
# The Exo Mechs: Draedon's Assembly Deck. A hexagonal steel deck high in the sky that the mechs are built on: plated in polished
# deepslate and iron with red light in its seams, the empty cradles of the three builds round its corners (Ares's four-armed rig,
# the twins' paired pods, Thanatos's long coiling trough), catwalk towers at the other three corners with ramps up (height for a
# melee player to meet the twins), the relay pylon at its heart. Industrial, hexagonal, lit red.
# =====================================================================================================================
def assembly_deck(out, real):
    N, Y, F = 99, 44, 10
    m = (N - 1) / 2
    R = 46
    c = Canvas(N, Y, N, real)

    def hexd(x, z):                                   # hex 'radius' of a point (flat sides north and south)
        dx, dz = abs(x - m), abs(z - m)
        return max(dz / (math.sqrt(3) / 2), dx + dz / math.sqrt(3))
    corners = [(m + math.cos(math.radians(60 * k)) * (R - 6), m + math.sin(math.radians(60 * k)) * (R - 6)) for k in range(6)]
    for x in range(N):
        for z in range(N):
            h = hexd(x, z)
            if h > R: continue
            # underside: a shallow inverted step pyramid of plating and truss
            depth = 2 + int((1 - h / R) * 7)
            for y in range(F - depth, F):
                c.put(x, y, z, 'iron_block' if (y == F - depth or (x + z) % 6 == 0) else 'iron_bars' if y < F - 2 else 'polished_deepslate')
            # deck plates: 5x5 plates in two tones, seams of deepslate tiles, red light in the major seams
            seam = x % 6 == 0 or z % 6 == 0
            st = 'polished_deepslate' if ((x // 6) + (z // 6)) % 2 else 'smooth_basalt'
            if seam: st = 'deepslate_tiles'
            ring = abs(h - 30) < .6 or abs(h - 14) < .6
            if ring: st = 'redstone_lamp[lit=true]' if (x + z) % 3 == 0 else 'red_concrete'
            if h > R - 1.2: st = 'black_concrete'
            c.put(x, F, z, st)
            if h > R - 1.2:                            # the rim: a black lip and a rail of iron bars
                c.put(x, F + 1, z, 'iron_bars')
                c.put(x, F + 2, z, 'smooth_stone_slab[type=bottom]' if (x + z) % 2 else 'iron_bars')
    # spokes of red from the heart to each corner
    for k, (cx, cz) in enumerate(corners):
        for s in range(0, 80):
            u = s / 80
            x, z = round(m + (cx - m) * u), round(m + (cz - m) * u)
            if 5 < hexd(x, z) < R - 8 and c.get(x, F, z): c.put(x, F, z, 'red_concrete' if s % 4 else 'redstone_lamp[lit=true]')

    # ---- the relay pylon at the heart: a stepped dais, a mast, clamps, a crown of lightning rods (decorative; the real relay is not placed)
    cm = round(m)
    for x in range(cm - 4, cm + 5):
        for z in range(cm - 4, cm + 5):
            d = max(abs(x - cm), abs(z - cm))
            if d <= 4: c.put(x, F + 1, z, 'netherite_block' if d <= 1 else 'polished_blackstone_slab[type=bottom]' if d == 4 else 'black_concrete')
            if d <= 2: c.put(x, F + 2, z, 'netherite_block' if d <= 1 else 'iron_trapdoor[half=bottom,facing=north]')
    for y in range(F + 3, F + 14): c.put(cm, y, cm, 'iron_block' if y % 3 else 'redstone_lamp[lit=true]')
    c.put(cm, F + 14, cm, 'lodestone')
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): c.put(cm + dx, F + 14, cm + dz, 'lightning_rod[facing=%s]' % {(1, 0): 'east', (-1, 0): 'west', (0, 1): 'south', (0, -1): 'north'}[(dx, dz)])
    c.put(cm, F + 15, cm, 'end_rod')

    def toward(cx, cz):                              # unit vector from a corner toward the heart
        dx, dz = m - cx, m - cz; L = math.hypot(dx, dz); return dx / L, dz / L

    # ---- cradle 1 (corner 0, east): Ares, a wide rig with four arm mounts
    cx, cz = corners[0]; ux, uz = toward(cx, cz)
    x0, z0 = round(cx), round(cz)
    for dz in range(-7, 8):
        for y in range(F + 1, F + 16):
            x = x0 + 2
            if abs(dz) in (6, 7) or y == F + 15: c.put(x, y, z0 + dz, 'iron_block' if abs(dz) == 7 or y == F + 15 else 'netherite_block')
    for dz in (-5, 5):                                   # four arm mounts reaching in, two high and two low
        for y in (F + 6, F + 11):
            for k in range(0, 5): c.put(x0 + 1 - k, y, z0 + dz, 'black_concrete' if k < 4 else 'iron_trapdoor[half=top,facing=west,open=true]')
    c.box(x0 - 2, F + 1, z0 - 3, x0 + 1, F + 1, z0 + 3, 'netherite_block')
    for dz in range(-3, 4): c.put(x0 + 1, F + 2, z0 + dz, 'redstone_lamp[lit=true]')
    # ---- cradle 2 (corner 2, north-west): the twins, two slim pods side by side, open toward the heart
    cx, cz = corners[2]
    x0, z0 = round(cx), round(cz)
    for off in (-4, 4):
        px, pz = x0 + off, z0
        for y in range(F + 1, F + 14):
            for a in range(16):
                th = a / 16 * 2 * math.pi
                if math.sin(th) > .55: continue                          # the pod opens to the south-east (toward the heart)
                c.put(round(px + math.cos(th) * 2.6), y, round(pz + math.sin(th) * 2.6), 'iron_block' if y % 4 else 'red_stained_glass')
        c.put(px, F + 1, pz, 'netherite_block'); c.put(px, F + 14, pz, 'netherite_block')
        for y in range(F + 15, F + 18): c.put(px, y, pz, 'iron_bars')
    for x in range(x0 - 4, x0 + 5): c.put(x, F + 13, z0 - 2, 'black_concrete')   # the bridge over both pods
    # ---- cradle 3 (corner 4, south-west): Thanatos, a long trough coiling round half a circle, segment clamps along it
    cx, cz = corners[4]
    x0, z0 = round(cx), round(cz)
    for i in range(0, 90):
        t = math.radians(-30 + i * 2.2)
        x, z = round(x0 + math.cos(t) * 8), round(z0 + math.sin(t) * 8)
        if not c.get(x, F, z): continue
        for w in (-1, 0, 1):
            nx, nz = round(x0 + math.cos(t) * (8 + w * 1.5)), round(z0 + math.sin(t) * (8 + w * 1.5))
            c.put(nx, F, nz, 'black_concrete')
            if w != 0: c.put(nx, F + 1, nz, 'iron_block' if i % 6 else 'netherite_block')
        if i % 6 == 0:
            for y in (F + 2, F + 3): c.put(round(x0 + math.cos(t) * 9.5), y, round(z0 + math.sin(t) * 9.5), 'iron_block')
            c.put(round(x0 + math.cos(t) * 9.5), F + 4, round(z0 + math.sin(t) * 9.5), 'redstone_lamp[lit=true]')

    # ---- catwalk towers (corners 1, 3, 5): a 5x5 steel tower, 14 high, a ramp of stairs up its side, a railed platform on top
    for k in (1, 3, 5):
        cx, cz = corners[k]
        x0, z0 = round(cx), round(cz)
        TOP = F + 14
        for y in range(F + 1, TOP):
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    if abs(dx) == 2 and abs(dz) == 2: c.put(x0 + dx, y, z0 + dz, 'iron_block')
                    elif (abs(dx) == 2 or abs(dz) == 2) and y % 4 == 0: c.put(x0 + dx, y, z0 + dz, 'black_concrete')
                    elif abs(dx) == 2 or abs(dz) == 2: c.put(x0 + dx, y, z0 + dz, 'iron_bars')
        for dx in range(-3, 4):
            for dz in range(-3, 4):
                c.put(x0 + dx, TOP, z0 + dz, 'polished_deepslate' if max(abs(dx), abs(dz)) < 3 else 'black_concrete')
                if max(abs(dx), abs(dz)) == 3: c.put(x0 + dx, TOP + 1, z0 + dz, 'iron_bars')
        c.put(x0, TOP + 1, z0, 'redstone_lamp[lit=true]')
        # the ramp: a straight stair run toward the heart then a landing (stairs face the way you climb)
        ux, uz = toward(cx, cz)
        sx, sz = (1, 0) if abs(ux) > abs(uz) else (0, 1)
        sgn = 1 if (ux if sx else uz) > 0 else -1
        facing = {(1, 0, 1): 'west', (1, 0, -1): 'east', (0, 1, 1): 'north', (0, 1, -1): 'south'}[(sx, sz, sgn)]
        ox, oz = (0, 3) if sx else (3, 0)
        for s in range(13):
            x = x0 + sgn * sx * (16 - s) + ox
            z = z0 + sgn * sz * (16 - s) + oz
            for w in (0, 1):
                xx, zz = x + (0 if sx else w), z + (w if sx else 0)
                c.put(xx, F + 1 + s, zz, 'polished_deepslate_stairs[facing=%s,half=bottom]' % facing)
                for y in range(F + 1, F + 1 + s): c.put(xx, y, zz, 'iron_bars' if (s % 3) else 'iron_block')
        for w in (0, 1):                                                           # the landing into the platform
            for k2 in (2, 3):
                x = x0 + sgn * sx * k2 + ox + (0 if sx else w)
                z = z0 + sgn * sz * k2 + oz + (w if sx else 0)
                c.put(x, TOP, z, 'polished_deepslate'); c.put(x, TOP + 1, z, 'air')

    c.mark(round(m), F + 1, round(m) + 22, 'player')
    c.mark(round(m) + 16, F + 1, round(m), 'boss')
    save(c, out, 'assembly_deck', views=('se', 'nw'), scale=9)


if __name__ == '__main__':
    out = sys.argv[1]; real = '--nbt' in sys.argv
    which = [a for a in sys.argv[2:] if not a.startswith('--')] or ['proving_ground']
    for w in which: globals()[w](out, real)
