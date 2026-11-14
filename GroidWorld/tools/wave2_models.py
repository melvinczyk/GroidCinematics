"""The Delve's second miniboss wave (docs/delve/WAVE2.md): twenty pack mobs no delve used before, each transformed for one dungeon. Each is its
host's own GeckoLib model and painting (read from its mod's jar: tools/jar_hosts.py), re-shaded bone by bone onto its set's materials, with parts
kit-bashed on from the host's own faces (tools/variant_kit.py; docs/MOB_ART.md). The host's own animations ride along (the bones keep their names).

    python3 tools/bb_variants.py sheet <id> out.png        (MODELS below are registered with bb_variants)
"""
from variant_kit import Variant


import math



def _rot(rx, ry, rz):
    """A Bedrock rotation (degrees, file values) as a matrix in the file's own frame. Blockbench (and GeckoLib) draw a Bedrock model mirrored in x,
    with the angles (-x, -y, z) in Euler order ZYX; in file coordinates that is F (Rz Ry Rx) F, F the x mirror (checked against Blockbench's own
    world bounds of rotated bones and cubes: within 0.1 block)."""
    x, y, z = math.radians(-rx), math.radians(-ry), math.radians(rz)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    Rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]
    Ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]
    Rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    mul = lambda A, B: [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    R = mul(Rz, mul(Ry, Rx))
    F = [[-1, 0, 0], [0, 1, 0], [0, 0, 1]]
    return mul(F, mul(R, F))


def _apply(R, p, pivot):
    d = [p[k] - pivot[k] for k in range(3)]
    return [sum(R[i][k] * d[k] for k in range(3)) + pivot[i] for i in range(3)]


def _chain(v, bone):
    """The bone and its ancestors, innermost first, with their rest rotations."""
    B = v.bones()
    n = v.B(bone)['name']
    out = []
    while n:
        b = B[n]
        if b.get('rotation') and any(b['rotation']):
            out.append((_rot(*b['rotation']), b['pivot']))
        n = b.get('parent')
    return out


def world(v, bone, p):
    """A point given in a bone's own frame, where it is drawn at rest."""
    for R, pv in _chain(v, bone):
        p = _apply(R, p, pv)
    return p


def local(v, bone, p):
    """A world point in a bone's own frame (the inverse of world)."""
    for R, pv in reversed(_chain(v, bone)):
        Rt = [[R[j][i] for j in range(3)] for i in range(3)]
        p = _apply(Rt, p, pv)
    return p


def wbox(v, bone):
    """Where a host bone's own cubes are drawn at rest (world bounds, every cube and bone rotation applied)."""
    added = {id(a) for a in v.added}
    pts = []
    for c in v.B(bone).get('cubes', []):
        if id(c) in added:
            continue
        o, s = c['origin'], c['size']
        R = _rot(*c['rotation']) if c.get('rotation') else None
        for dx in (0, s[0]):
            for dy in (0, s[1]):
                for dz in (0, s[2]):
                    p = [o[0] + dx, o[1] + dy, o[2] + dz]
                    if R:
                        p = _apply(R, p, c['pivot'])
                    pts.append(world(v, bone, p))
    return [min(p[k] for p in pts) for k in range(3)], [max(p[k] for p in pts) for k in range(3)]


def at(v, bone, origin, size, spec, **kw):
    """A cube placed by where it should be drawn (world origin, at rest) on a bone that may be rotated: its centre is taken into the bone's frame,
    so it rides the bone (and turns with it). A mirrored twin when pair=True."""
    pair = kw.pop('pair', False)
    c = [origin[k] + size[k] / 2 for k in range(3)]
    lc = local(v, bone, c)
    o = [round(lc[k] - size[k] / 2, 3) for k in range(3)]
    if not pair:
        return v.cube(bone, o, size, spec, **kw)
    mc = local(v, bone, [-c[0], c[1], c[2]])
    a = v.cube(bone, o, size, spec, **kw)
    m = {'origin': [round(mc[k] - size[k] / 2, 3) for k in range(3)], 'size': list(size), 'uv': list(a['uv']), 'mirror': True}
    return a, v._add(bone, m)


def at2(v, bone_l, bone_r, origin, size, spec, **kw):
    """A cube placed by world origin on bone_l and its mirror (across x = 0) on bone_r, one painted slot shared."""
    a = at(v, bone_l, origin, size, spec, **kw)
    c = [-(origin[0] + size[0] / 2), origin[1] + size[1] / 2, origin[2] + size[2] / 2]
    lc = local(v, bone_r, c)
    m = {'origin': [round(lc[k] - size[k] / 2, 3) for k in range(3)], 'size': list(size), 'uv': list(a['uv']), 'mirror': True}
    return a, v._add(bone_r, m)


def asymmetric_world(v):
    """Added cubes with no mirror twin where they are drawn (world centre mirrored across x = 0, same size), centred ones excepted."""
    owner = {}
    for b in v.g['bones']:
        for c in b.get('cubes', []):
            owner[id(c)] = b['name']
    cen = []
    for c in v.added:
        if id(c) in getattr(v, 'cloned', ()):
            continue
        p = world(v, owner[id(c)], [c['origin'][k] + c['size'][k] / 2 for k in range(3)])
        cen.append((p, tuple(round(x, 2) for x in c['size']), c))
    bad = []
    for p, sz, c in cen:
        if abs(p[0]) < 0.05:
            continue
        if not any(sz == sz2 and abs(p[0] + q[0]) < 0.05 and abs(p[1] - q[1]) < 0.05 and abs(p[2] - q[2]) < 0.05 for q, sz2, _ in cen):
            bad.append(([round(x, 1) for x in p], sz))
    return bad


def top(v, bone, x, z, reach=4.0):
    """The highest point a bone's own cubes are drawn at near (x, z): where a part should stand on it."""
    added = {id(a) for a in v.added}
    best = None
    for c in v.B(bone).get('cubes', []):
        if id(c) in added:
            continue
        o, sz = c['origin'], c['size']
        R = _rot(*c['rotation']) if c.get('rotation') else None
        n = 4
        for i in range(n + 1):
            for k in range(n + 1):
                for j in (0, 1):
                    p = [o[0] + sz[0] * i / n, o[1] + sz[1] * j, o[2] + sz[2] * k / n]
                    if R:
                        p = _apply(R, p, c['pivot'])
                    p = world(v, bone, p)
                    if abs(p[0] - x) <= reach and abs(p[2] - z) <= reach and (best is None or p[1] > best):
                        best = p[1]
    return best


def seams(v, bones, mat, grow):
    """Moss (or rust, soot...) where it would form: the darkest step of `mat` on these bones' host faces becomes `grow`'s middle steps, so it
    sits in the crevices the host artist painted (MOB_ART rule 25), never as a patch."""
    from variant_kit import RAMPS, cube_faces
    B = v.bones()
    dark, light = RAMPS[mat][1], RAMPS[mat][2]
    W, H = v.p.base_size
    for n in bones:
        for c in B[n].get('cubes', []):
            for x, y, w, h, _ in cube_faces(c):
                for yy in range(y, min(H, y + h)):
                    for xx in range(x, min(W, x + w)):
                        q = v.p.px[xx, yy]
                        if q[3] and q[:3] == dark:
                            v.p.px[xx, yy] = RAMPS[grow][2] + (q[3],)
                        elif q[3] and q[:3] == light and (xx + yy) % 3 == 0 and any(
                                v.p.px[xx + dx, yy + dy][:3] == dark for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
                                if 0 <= xx + dx < W and 0 <= yy + dy < H):
                            v.p.px[xx, yy] = RAMPS[grow][3] + (q[3],)


def box(v, bone):
    """The bounds of a host bone's own cubes (unrotated): (lo, hi)."""
    cs = [c for c in v.B(bone).get('cubes', []) if id(c) not in {id(a) for a in v.added}]
    lo = [min(c['origin'][k] for c in cs) for k in range(3)]
    hi = [max(c['origin'][k] + c['size'][k] for c in cs) for k in range(3)]
    return lo, hi


# ================================================================ Cursed Tomb ================================================================

def sarcophagus_crab():
    """Sarcophagus Crab (Giant Crab): a dune crab that took a pharaoh's coffin lid for its shell. The spikes are gone; a gilded lid with a
    death mask, lapis bands and a carved border rides its back, its claws are wrapped in grave linen, a canopic jar hangs at each side and its
    carapace keeps its own paint. One lit point: the mask's eyes."""
    v = Variant('giant_crab', rows=120, width=512)
    # a real repaint (owner 2026-11-13: re-hues washed out, the crab's own blue lazy): its shading kept, the carapace on a hue-shifted desert
    # shell ramp (violet shadows, warm sandstone lights), legs a step darker and cooler, the claws bound in grave linen, the eyes as painted
    v.recolor([('eye', lambda c: True, None), ('stalk', lambda c: True, 'shell_shade'), ('chela', lambda c: True, 'grave_linen'),
               ('dactylus', lambda c: True, 'grave_linen'), ('claw', lambda c: True, 'grave_linen'), ('leg', lambda c: True, 'shell_shade'),
               (None, lambda c: True, 'sand_shell')], keep=0.25, span=(1, 5))   # its broad shell faces read bleached in daylight at full span
    v.grime('leg', 3, 'shell_shade', 0.5)                                          # sand caked at the leg tips
    v.hide('spikes')
    lid = v.bone('sarc_lid', 'shell', [0, 27, -2])
    v.cube(lid, [-24, 27, -15], [48, 3, 28], 'blk/gold')                 # the lid: three crossing slabs, rounded at the corners
    v.cube(lid, [-26, 27, -12], [52, 3, 22], 'blk/gold')
    v.cube(lid, [-20, 27, -17], [40, 3, 32], 'blk/gold')
    v.cube(lid, [-18, 30, -13], [36, 2, 24], 'blk/lapis')             # the lapis field inside the border
    for z in (-9, -3, 3):
        v.cube(lid, [-18.5, 30.2, z], [37, 2, 2], 'blk/gold')            # bands across it
    # the figure in relief along the lid, head to the front: the mask in its headdress, the chest, crossed arms with crook and flail, the feet
    v.cube(lid, [-7, 30, -17], [14, 7, 9], 'blk/lapis')               # the headdress, striped
    v.cube(lid, [-7.5, 31, -15], [15, 1, 6], 'blk/gold')
    v.cube(lid, [-7.5, 33.5, -15], [15, 1, 6], 'blk/gold')
    v.cube(lid, [-5, 30.5, -18], [10, 7, 2], 'blk/gold')                 # the face
    v.cube(lid, [-1, 31, -19], [2, 3, 1], 'blk/gold')                    # the nose and the false beard
    v.cube(lid, [-1.5, 27.5, -19], [3, 3, 1.2], 'blk/gold')
    v.pair(lid, lid, [1.5, 34, -18.4], [2.5, 1, 0.6], 'molten/lens')          # the mask's eyes
    v.pair(lid, lid, [7, 28, -16], [3, 7, 6], 'blk/lapis')           # the lappets down each side of the face
    v.cube(lid, [-9, 30, -8], [18, 4, 9], 'blk/gold')                    # the chest
    v.pair(lid, lid, [0, 34, -7], [8, 2, 2.5], 'blk/gold', rotation=[0, 30, 0])   # the crossed arms
    v.pair(lid, lid, [7, 34, -9.5], [1.5, 5, 1.5], 'blk/lapis')     # crook and flail in the fists
    v.cube(lid, [-7, 30, 1], [14, 3, 8], 'blk/gold')                     # the legs, narrowing to the feet
    v.cube(lid, [-5, 30, 9], [10, 4, 4], 'blk/gold')
    v.pair('body', 'body', [22, 14, 2], [5, 7, 5], 'blk/cut_sandstone')          # canopic jars at the sides, a jackal lid on each
    v.pair('body', 'body', [22.5, 21, 2.5], [4, 2, 4], 'blk/gold')
    v.pair('body', 'body', [23, 23, 3], [3, 2, 3], 'blk/lapis')
    v.pair('body', 'body', [21.5, 17, 1.5], [6, 1, 6], 'blk/linen')    # the cord it hangs from
    return v



def mummy_revenant():
    """Mummy Revenant (Graveyard Revenant): a temple guard dried in its wrappings. A striped nemes over its skull with lappets, a broad gold
    collar and a scarab on its chest, linen bound round ribs, arms and legs, a gold belt and linen kilt, gold cuffs and a bronze blade bound to
    each forearm, torn strips hanging from its arms. Lit: the scarab."""
    v = Variant('revenant', rows=128, width=128)
    v.neutral('head')                                                                 # the host rests its skull tilted: the nemes sat crooked (review 2026-11-13)
    v.skin([('head', 'bone', (2, 6)), ('jaw', 'bone', (2, 6)), ('torso', 'linen'), ('arm', 'linen'), ('leg', 'linen')])
    at(v, 'head', [-5.5, 31, -13.5], [11, 2, 9], 'lapis/soft@head')               # the nemes: a striped cloth over the skull
    at(v, 'head', [-5.7, 32, -12.5], [11.4, 0.6, 8], 'gold/soft@head')
    at(v, 'head', [-5.7, 31.2, -10], [11.4, 0.6, 2], 'gold/soft@head')
    at(v, 'head', [-0.5, 33, -14.5], [1, 2, 2], 'gold/soft@head')                    # the cobra at its brow
    at(v, 'head', [4.6, 24, -10], [1, 7, 4], 'lapis/soft@head', pair=True)       # lappets down each side
    at(v, 'head', [4.5, 26, -10.2], [1.2, 0.6, 4.4], 'gold/soft@head', pair=True)
    at(v, 'upper_torso', [-5, 26, -7], [10, 2, 9], 'gold/soft@head')                 # the broad collar
    at(v, 'upper_torso', [-4.5, 24.5, -7.2], [9, 1.5, 1], 'lapis/soft@head')
    at(v, 'upper_torso', [-1.5, 21.5, -6.8], [3, 2.5, 1], 'molten/lens')            # the scarab
    at(v, 'upper_torso', [-2.5, 22, -6.6], [5, 1, 0.6], 'gold/soft@head')
    for y in (18.5, 20.5):
        at(v, 'upper_torso', [-4.4, y, -6.4], [8.8, 1, 8.6], 'linen/cloth@torso')   # wrappings round the ribs
    at(v, 'lower_torso', [-3.6, 16, -1.6], [7.2, 1.5, 5.2], 'gold/soft@head')        # belt and kilt
    at(v, 'lower_torso', [-3.2, 9, -1.8], [6.4, 7, 1], 'linen/cloth@torso')
    at2(v, 'left_arm', 'right_arm', [3.7, 12, -7.3], [2.6, 2.5, 4.6], 'gold/soft@head')        # cuffs
    at2(v, 'left_arm', 'right_arm', [3.7, 18, -7.3], [2.6, 1, 4.6], 'linen/cloth@torso')
    at2(v, 'left_arm', 'right_arm', [6.2, 6, -6], [0.6, 9, 2], 'bronze/soft@head')            # blades bound to the forearms, hooked at the end
    at2(v, 'left_arm', 'right_arm', [6.2, 4, -7.5], [0.6, 2, 3], 'bronze/soft@head')
    at2(v, 'left_arm', 'right_arm', [4.4, 8, -3.2], [1.2, 4, 0.4], 'linen/cloth@torso')       # torn strips
    for y in (2, 6, 10):
        at2(v, 'left_leg', 'right_leg', [0.6, y, -0.4], [2.8, 1, 2.8], 'linen/cloth@torso')
    return v


# ================================================================ Toxic Caves ================================================================

def sump_crayfish():
    """Sump Crayfish (Not So Shrimple's Crayfish, the lobster): grown huge in the reactor sump. Its shell sickly green and rust, hazard-yellow
    plates bolted over the carapace, a pair of leaking waste drums strapped to its back with hoses to its claws, lead bands on its tail, its
    eyes lit acid green."""
    v = Variant('crayfish', rows=120, width=512)
    v.skin([('eye', 'acid'), ('claw', 'rust'), ('leg', 'rust', (1, 5)), ('mandible', 'rust'), ('antennae', 'rust', (1, 4)), ('tail', 'toxic', (1, 5)), ('swimmeret', 'rust'),
            ('fin', 'toxic', (1, 5)), ('head', 'toxic', (1, 5)), ('cephalothorax', 'toxic', (1, 5)), ('belts', 'iron'), ('reins', 'hazmat'), ('ring', 'iron')])
    d = v.bone('sump_drums', 'cephalothorax', [0, 40, -3])
    v.pair(d, d, [3, 40, -14], [9, 12, 9], 'hazmat/soft@cephalothorax')      # two drums on the back
    v.pair(d, d, [2.5, 42, -14.5], [10, 1, 10], 'iron@belts')                # their hoops
    v.pair(d, d, [2.5, 49, -14.5], [10, 1, 10], 'iron@belts')
    v.pair(d, d, [5, 52, -12], [5, 1, 5], 'acid/lens')                       # the open bung, glowing
    v.cube(d, [-12, 40, -4], [24, 2, 3], 'rubber@belts')                     # the strap round them
    v.pair(d, d, [11, 37, -20], [2, 2, 14], 'rubber@belts', rotation=[0, -25, 0], pivot=[12, 38, -13])   # hoses down to the claws
    v.cube('cephalothorax', [-10, 40, -25], [20, 1.5, 44], 'hazmat/soft@cephalothorax')   # the bolted plate over the carapace
    v.pair('cephalothorax', 'cephalothorax', [7, 41.5, -24], [1.5, 1, 1.5], 'iron@belts')
    v.pair('cephalothorax', 'cephalothorax', [7, 41.5, 16], [1.5, 1, 1.5], 'iron@belts')
    for z in (26, 40, 54):
        v.cube('tail', [-8.5, 18.5, z], [17, 1, 3], 'iron@belts')            # lead bands on the tail
    return v


def fallout_incarnation():
    """Fallout Incarnation (Metus Oblita's Incarnation): the thing grown in the spill. Lead plates riveted over its chest and belly with hazard
    stripes, two glowing fuel rods driven up through its shoulders, a respirator mask over each head with its canisters, a cracked containment
    vent on its back leaking light, its veins re-lit acid green."""
    v = Variant('incarnation', rows=96)
    v.skin([('sphere', 'acid')])                                                     # its core lit
    # repainted: its flesh charred black-green with ochre lights, its red veins re-lit as waste green (the veins carry the fallout)
    red = lambda c: c[0] > 160 and c[1] < 70 and c[2] < 90
    v.recolor([('sphere', lambda c: True, None), (None, red, 'vein_glow'), (None, lambda c: True, 'charred')], keep=0.15)
    at(v, 'body1', [-7.5, 34, -5.2], [15, 9, 1.5], 'blk/rusty_barrel')                     # lead plates
    at(v, 'body1', [-6.5, 22, -5.2], [13, 9, 1.5], 'blk/rusty_barrel')
    at(v, 'body1', [-7.6, 32.5, -5.4], [15.2, 1.2, 1.2], 'blk/hazard')             # hazard stripes between them
    at(v, 'body1', [-6.6, 31, -5.6], [1.2, 1.2, 0.6], 'blk/rusty_barrel', pair=True)       # rivets
    at(v, 'body1', [8, 44, 2], [2, 12, 2], 'blk/rusty_barrel', pair=True)                   # fuel rods up through the shoulders
    at(v, 'body1', [8.25, 56, 2.25], [1.5, 3, 1.5], 'blkg/uranium', pair=True)
    at2(v, 'head1', 'head2', [-8, 36, -19.5], [6, 5, 2], 'blk/metal_barrel')            # respirators, a canister on each
    at2(v, 'head1', 'head2', [-7, 34, -21], [4, 3, 2], 'blk/hazard')
    at(v, 'body1', [-4, 30, 19.5], [8, 10, 2], 'blk/rusty_barrel')                          # the vent on its back
    at(v, 'body1', [-2.5, 32, 21], [5, 6, 1], 'blk/radrock')                       # its grille (the core and rods are the lit points)
    return v


def sludge_purgeraux():
    """Sludge Purgeraux (Enemy Expansion's Purgeraux): the vomiting maw swollen on waste. A hazmat collar and a rubber apron, two cracked
    tanks on its back that feed its jaws, its spew lit acid green."""
    v = Variant('purgeraux', rows=64)
    v.skin([('body', 'toxic', (1, 5)), ('head', 'toxic', (1, 5)), ('jaw', 'rust'), ('arm', 'toxic', (1, 4)), ('leg', 'rubber')])
    v.cube('body', [-7.5, 26, -7.5], [15, 3, 15], 'hazmat/soft@body')            # the collar
    v.cube('body', [-7.5, 12, -7.6], [15, 12, 1], 'rubber@leg')                  # the apron
    v.pair('body', 'body', [1, 18, 7], [5, 12, 5], 'iron@body')                  # tanks on the back
    v.pair('body', 'body', [2, 30, 8], [3, 2, 3], 'acid/lens')
    v.pair('body', 'body', [1.5, 27, 4], [2, 2, 4], 'rubber@leg')                # hoses into the head
    v.pair('leftarm', 'rightarm', [5.5, 14, -5.5], [8, 3, 11], 'rubber@leg')     # rubber gloves
    return v


# ================================================================ Magnetic Caves ================================================================

def lodestone_maneater():
    """Lodestone Maneater (Not So Shrimple's Maneater): its shell grown over with magnetite. The cap iron-dark and bristling with tapering
    lodestone spikes in a ring, a copper-coiled crown with a capacitor lens on top, copper coils round the stalk, its skulls rusted iron and
    iron filings drawn into tufts along its legs."""
    v = Variant('maneater_shell', rows=160, width=512)
    v.skin([('cap', 'magnetite'), ('muscles', 'copper'), ('head', 'magnetite', (1, 5)), ('skull', 'rust'), ('stalk', 'copper'), ('lefts', 'iron'), ('rights', 'iron')])
    for x, z, h in ((14, -26, 12), (28, -8, 10), (26, 14, 9), (10, 22, 10)):
        y = (top(v, 'cap', x + 3.5, z + 3.5) or 50) - 3                             # lodestone spikes, three tiers each, rooted in the cap
        at(v, 'cap', [x, y, z], [7, h, 7], 'magnetite@cap', pair=True)
        at(v, 'cap', [x + 1.5, y + h, z + 1.5], [4, 6, 4], 'magnetite@cap', pair=True)
        at(v, 'cap', [x + 2.5, y + h + 6, z + 2.5], [2, 4, 2], 'iron@cap', pair=True)
    y0 = (top(v, 'cap', 0, -8) or 62) - 2                                           # the crown: a coil drum and its lens
    at(v, 'cap', [-6, y0, -14], [12, 8, 12], 'copper@stalk')
    for dy in (1.5, 4, 6.5):
        at(v, 'cap', [-7, y0 + dy, -15], [14, 1, 14], 'iron@cap')
    at(v, 'cap', [-3, y0 + 8, -11], [6, 4, 6], 'tesla/lens')
    for y in (29, 32, 35):
        at(v, 'stalk', [-6, y, -6], [12, 1, 12], 'copper@stalk')                     # coils round the stalk
    at(v, 'lefts2', [-15, 31, 9], [4, 3, 4], 'magnetite@cap', pair=True)              # filings drawn into tufts on the legs
    return v


def ferrous_queen():
    """Ferrous Queen (Enemy Expansion's Silver Queen): her silvery coils turned to iron. A horseshoe magnet crown with lit poles, an iron
    stomacher, copper coils round her limbs, shards of iron hanging drawn to her sides."""
    v = Variant('silverqueen', rows=96)
    v.skin([('body', 'iron'), ('head', 'magnetite', (1, 5)), ('neck', 'iron'), ('bodyback', 'magnetite', (1, 5)), ('bone', 'magnetite'), ('bodytail', 'iron'), ('arm', 'iron'), ('leg', 'iron')])
    at(v, 'head2', [-4.5, 26, -4], [9, 1.5, 2], 'magnetite@head')                     # the horseshoe crown, crimson and lit at its poles
    at(v, 'head2', [3, 27.5, -4], [1.5, 4, 2], 'crimson@neck', pair=True)
    at(v, 'head2', [3, 31.5, -4], [1.5, 1.5, 2], 'tesla/lens', pair=True)
    at(v, 'body', [-3.5, 13, -2.8], [7, 6, 1], 'iron@body')                           # the stomacher
    at(v, 'body', [-1, 15, -3.2], [2, 2, 0.6], 'tesla/lens')
    for y, x in ((22, 6), (24, 8), (18, 7)):
        at(v, 'body', [x, y, -4], [1, 3, 1], 'magnetite@head', pair=True)             # shards drawn to her sides
    at(v, 'rightleg', [-5.4, 5, -1.4], [3.8, 1, 3.8], 'copper@neck', pair=True)
    at(v, 'rightarm', [-8.4, 15, -1.4], [4.8, 1, 3.8], 'copper@neck', pair=True)
    return v


# ================================================================ Frozen Prison ================================================================

def gaol_carnager():
    """Gaol Carnager (Skarrier's Carnager): the prison's breaker, chained. A great iron collar on its neck with a broken chain, shackles on its
    limbs, a ring of gaol keys at its hip, a lantern hung from its back, the ice on it gone deep blue."""
    v = Variant('carnager', rows=96, width=256)
    v.skin([('weapon', 'frost', (2, 6)), ('spawner', 'iron'), ('head', 'hide', (2, 6)), ('jaw', 'hide', (2, 6)), ('neck', 'iron'), ('body', 'hide', (1, 6)), ('arm', 'hide', (2, 6)), ('leg', 'hide', (1, 6))])
    v.cube('body1', [-6, 56, -7], [12, 4, 8], 'iron@spawner')                    # the collar at the top of its back
    for k in range(4):
        v.cube('body1', [-1, 52 - 4 * k, -8 - k], [2, 3, 2], 'iron@spawner')      # its broken chain
    v.pair('legleft1', 'legright1', [3.5, 4, -5.5], [13, 3, 16], 'iron@spawner') # shackles
    v.cube('body2', [-10.5, 16, -12.5], [21, 2, 22], 'iron@spawner')             # the gaoler's belt
    v.pair('body2', 'body2', [7, 10, -13], [3, 5, 1], 'gold/soft@spawner')       # keys at the hips
    v.cube('body1', [-3, 62, 14], [6, 8, 6], 'iron@spawner')                     # the lantern on its back
    v.cube('body1', [-2, 63, 13.5], [4, 6, 7], 'soulfire/lens')       # the prison's light is soul-cold
    return v


def rime_brutehound():
    """Rime Brutehound (Metus Oblita's Brutehound): a prison hound gone feral in the cold. A ridge of ice shards down its spine, a spiked iron
    collar with a snapped chain, icicles under its jaw, ice crusted on its paws and tail, frost-blue hide, its breath lit pale blue."""
    v = Variant('brutehound', rows=96)
    v.skin([('body', 'frost', (1, 5)), ('neck', 'frost', (1, 5)), ('head', 'frost'), ('jaw', 'ice'), ('ear', 'frost'), ('arm', 'frost', (1, 5)), ('leg', 'frost', (1, 5)), ('tail', 'ice')])
    at(v, 'neck1', [-6.5, 18, -16], [13, 4, 7], 'iron@body')                         # the collar and its spikes
    at(v, 'neck1', [6, 19, -14], [2, 1.5, 1.5], 'iron@body', pair=True)
    at(v, 'neck1', [-1, 21.5, -14], [2, 2, 1.5], 'iron@body')
    for k in range(3):
        at(v, 'neck1', [-1, 14 - 3 * k, -17 - k], [2, 3, 2], 'iron@body')            # the snapped chain
    for z, h in ((-12, 6), (-7, 8), (-2, 6)):
        at(v, 'body2', [-1.5, 25, z], [3, h, 3], 'ice@tail')                         # the ridge of ice down its back
    for z, h in ((2, 5), (6, 4)):
        at(v, 'body1', [-1.5, 19, z], [3, h, 3], 'ice@tail')
    at(v, 'jaw1', [-3, 9, -28], [1, 2, 1], 'ice@tail', pair=True)                    # icicles under the jaw
    at(v, 'armleft1', [2.5, 0, -14.5], [6, 3, 6], 'ice@tail')                        # ice on the paws
    at(v, 'armright1', [-8.5, 0, -14.5], [6, 3, 6], 'ice@tail')
    at(v, 'head1', [-3, 14, -30.6], [6, 2, 0.6], 'rune/lens')                        # the cold on its breath
    return v


# ================================================================ Copper Works ================================================================

def foundry_warden():
    """Foundry Warden (Realm RPG's Imp Guard): the works' doorkeeper. Copper plate riveted over its mail, a boiler-cap helm with a vent stack,
    gauge on its chest, its blade a long copper saw, its horns sheathed in brass."""
    v = Variant('imp_guard', rows=64)
    v.skin([('sword', 'copper'), ('body', 'iron'), ('head', 'copper', (1, 5)), ('ear', 'brass'), ('arm', 'iron'), ('leg', 'rust'), ('tail', 'rust')])
    v.cube('body', [-5.5, 12, -2.5], [11, 6, 1], 'copper@head')                  # the breastplate and its gauge
    v.cube('body', [-1.5, 13.5, -3], [3, 3, 0.6], 'molten/lens')
    v.pair('body', 'body', [4, 17, -2.6], [1, 1, 1], 'brass@ear')
    v.cube('head', [-2, 31, -1], [4, 4, 4], 'copper@head')                       # the vent stack on the helm
    v.cube('head', [-2.5, 35, -1.5], [5, 1, 5], 'brass@ear')
    v.pair('arm_left', 'arm_right', [4.5, 15, -2.5], [5, 4, 5], 'copper@head')   # pauldrons
    return v


def rivet_huntsman():
    """Rivet Huntsman (Enemy Expansion's Huntsman): the works' marksman. Copper bracers and a leather apron, a riveted brass skullcap with a
    goggle lens, a rivet magazine on its back, its bow strung with wire."""
    v = Variant('huntsman', rows=64)
    v.skin([('bow', 'brass'), ('cape', 'leather'), ('head', 'bone', (2, 6)), ('chest', 'leather'), ('body', 'bone', (2, 6)), ('Arm', 'bone', (2, 6)), ('Leg', 'bone', (2, 6))])
    v.cube('head', [-4.5, 36, -4.5], [9, 3, 9], 'brass@bow')                     # the skullcap
    v.cube('head', [-1.5, 34, -4.8], [3, 2, 1], 'molten/lens')                   # its goggle
    v.pair('leftArm', 'rightArm', [3.6, 17, -3.4], [3.8, 5, 4.8], 'copper@bow')  # bracers
    v.cube('body', [-3, 20, 2.5], [6, 9, 3], 'brass@bow')                        # the rivet magazine
    v.cube('body', [-4.4, 16, -2.6], [8.8, 10, 1], 'leather@cape')               # the apron
    return v


# ================================================================ Stone Labyrinth ================================================================

def labyrinth_arataurus():
    """Labyrinth Arataurus (Metus Oblita's Arataurus): the maze's ox-thing gone to stone. Stone horns, a rune slab bound to its brow with the
    maze's light in it, a stone yoke across its shoulders hung with chains, granite plates on its flanks, moss in its beard."""
    v = Variant('arataurus', rows=96)
    v.skin([('jaw', 'moss'), ('head', 'granite', (2, 6)), ('arm', 'granite', (1, 6)), ('leg', 'granite', (1, 6)), ('body', 'granite', (1, 6))])
    at(v, 'head1', [4, 30, -18], [3, 3, 3], 'bone@body', pair=True)                  # horns, curving up: pale horn, the light against the stone
    at(v, 'head1', [5, 33, -18], [2, 4, 2], 'bone@body', pair=True)
    at(v, 'head1', [5.5, 37, -19], [1, 3, 1], 'iron@body', pair=True)
    at(v, 'head1', [-4, 22, -28], [8, 7, 1.5], 'stone@head')                         # the rune slab on its brow
    at(v, 'head1', [-1.5, 24, -28.6], [3, 3, 0.6], 'amber/lens')
    at(v, 'body1', [-13, 30, -6], [26, 3, 7], 'stone@body')                          # the yoke and its chains
    at(v, 'body1', [11, 22, -3], [2, 8, 2], 'iron@body', pair=True)
    at(v, 'body1', [11.5, 10, -6], [1.5, 14, 14], 'stone@body', pair=True)            # flank plates
    at(v, 'jaw1', [-3, 4, -20], [6, 3, 4], 'moss@jaw')                               # the moss beard
    seams(v, ('body1', 'head1', 'armleft1', 'armright1', 'legleft1', 'legright1'), 'granite', 'moss')
    return v


def wall_colossus():
    """Wall Colossus (Metus Oblita's Servus Colossus): a maze wall that stood up. Fitted stone over its flesh, an arch of stones over its
    shoulders with a keystone, crenellations along its crown, iron cramps holding the courses, moss in the seams, a lit rune crack down its chest."""
    v = Variant('servus_colossus', rows=128, width=256)
    v.skin([('body', 'stone'), ('neck', 'stone', (1, 5)), ('head', 'stone'), ('jaw', 'moss'), ('tongue', 'moss'), ('slabber', 'moss'), ('eyeball', 'rune'),
            ('arm', 'stone', (1, 5)), ('leg', 'stone', (1, 5))])
    at(v, 'body1', [-20, 57, -10], [40, 5, 10], 'stone@body')                        # the arch: lintel, posts, keystone
    at(v, 'body1', [16, 40, -10], [5, 17, 10], 'stone@body', pair=True)
    at(v, 'body1', [-3, 62, -11], [6, 6, 12], 'stone@head')
    at(v, 'body1', [12, 58, -10.6], [4, 1.5, 1], 'iron@body', pair=True)            # cramps
    at(v, 'body1', [16, 48, -10.6], [5, 1.5, 1], 'iron@body', pair=True)
    for x in (4, 12):
        at(v, 'head1', [x, 91, -18], [4, 4, 20], 'stone@head', pair=True)            # crenellations along the crown
    at(v, 'body1', [-1, 26, -9], [2, 28, 1.2], 'rune/lens')                          # the crack down its chest
    at(v, 'body1', [8, 30, -9], [4, 3, 1], 'moss@jaw', pair=True)
    return v


# ================================================================ Ancient Keep ================================================================

def hush_dragger():
    """Hush Dragger (Skarrier's Dragger): the keep's silent hauler. A sculk-grown deepslate hood, a cracked sculk bell on a yoke across its
    shoulders that it rings to deafen, sculk veins down its arms, its mouth lit sculk teal."""
    v = Variant('dragger', rows=64)
    v.skin([('jaw', 'soul'), ('head', 'cairn', (2, 6)), ('arm', 'deepslate', (1, 6)), ('leg', 'deepslate', (1, 6)), ('body', 'deepslate', (1, 6))])
    v.cube('body1', [-9, 25, -1], [18, 2, 3], 'wood@body')                       # the yoke
    # the bell on its back, the signature (it fills with your noise): its focal part (MOB_ART rule 22), flared crown to lip, verdigris bronze,
    # its crack lit sculk teal
    v.cube('body1', [-2, 33, 4.5], [4, 1, 4], 'verdigris@jaw')
    v.cube('body1', [-3, 30, 3.5], [6, 3, 6], 'verdigris@jaw')
    v.cube('body1', [-4, 25, 2.5], [8, 5, 8], 'verdigris@jaw')
    v.cube('body1', [-5, 23.5, 1.5], [10, 1.5, 10], 'verdigris@jaw')
    v.cube('body1', [-1, 25.5, 10.4], [2, 4, 0.6], 'soulfire/lens')
    v.cube('head1', [-3.5, 29, -6.5], [7, 3, 9], 'slate@body')                   # the hood, dark over its pale polished face
    v.pair('armleft1', 'armright1', [5.5, 10, -3.5], [3, 8, 1], 'soul@jaw')      # sculk veins
    return v


# ================================================================ Labyrinth of Asterion ================================================================

def bronze_gorespawn():
    """Bronze Gorespawn (Metus Oblita's Gorespawn Knight): a hoplite of the maze. A crested bronze helm, a round aegis on its left arm and its
    twin on the right, bronze greaves and a crimson kilt, its claws sheathed in bronze."""
    v = Variant('gorespawn_knight', rows=64)
    v.skin([('Body', 'bronze', (1, 6)), ('Head', 'bronze', (2, 6)), ('Arm', 'mazesteel', (1, 6)), ('Claw', 'bronze', (2, 6)), ('Leg', 'mazesteel', (1, 6))])
    v.cube('Head_1', [-0.5, 32, -9], [1, 4, 13], 'brick@Leg')                    # the crest
    v.cube('Head_1', [-0.5, 31, -8.5], [1, 1, 12], 'bronze@Head')
    v.pair('Arm_Left_1', 'Arm_Right_1', [10, 12, -4], [1, 9, 8], 'bronze@Body')  # the aegis pair
    v.pair('Arm_Left_1', 'Arm_Right_1', [11, 15, -1.5], [0.6, 3, 3], 'molten/lens')
    v.cube('Body_1', [-4.5, 10, -3.5], [9, 3, 7], 'brick@Leg')                   # the kilt
    v.pair('Leg_Left_1', 'Leg_Right_1', [-0.5, 1, -4.5], [5, 6, 1], 'bronze@Body')   # greaves
    return v


# ================================================================ Soul Sanctum ================================================================

def candle_curatrix():
    """Candle Curatrix (Metus Oblita's Curatrix): keeper of the Sanctum's candles. Bone-white wax drips over its body, candles crowned along its
    launcher with soul flames, a censer at its belt, its eyes lit soul cyan."""
    v = Variant('curatrix', rows=64)
    v.skin([('launcher', 'bone'), ('body', 'shroud'), ('neck', 'bone', (2, 6)), ('head', 'bone', (2, 6)), ('jaw', 'soul'), ('arm', 'shroud'), ('leg', 'shroud')])
    for x in (2, 4):
        v.pair('launcher2', 'launcher2', [x, 66, -2], [1.5, 4, 1.5], 'linen@launcher')   # candles on the crown
        v.pair('launcher2', 'launcher2', [x + 0.25, 70, -1.75], [1, 1.5, 1], 'soulfire/lens')
    v.cube('body1', [-2, 13, -9], [4, 5, 3], 'iron@launcher')                    # the censer
    v.cube('body1', [-1, 14, -9.5], [2, 3, 1], 'soulfire/lens')
    v.cube('body2', [-10.5, 38, -9.5], [21, 2, 19], 'linen@launcher')            # the wax dripping over its shoulders
    v.pair('body2', 'body2', [6, 34, -9.5], [2, 4, 1], 'linen@launcher')
    return v


def soul_lich():
    """Soul Lich (Graveyard Lich): the Sanctum's dead priest. Its bones darkened, an iron soul crown on its skull with a cyan gem and five
    spikes, candles on both shoulders burning with soul flame, soul fire caged in its ribs, cyan rings on its spine."""
    v = Variant('lich', rows=128, width=256)
    v.skin([('rib', 'soul', (1, 5)), ('spine', 'soul', (1, 5)), ('only_head', 'bone', (1, 5)), ('hood', 'shroud'), ('head', 'shroud'), ('teeth', 'bone'), ('jaw', 'bone', (1, 5)), ('hood', 'shroud'),
            ('upper', 'shroud'), ('lower', 'bone', (1, 5)), ('staff', 'iron'), ('middle', 'iron'), ('torso', 'shroud')])
    at(v, 'only_head', [-7, 66, -15], [14, 2, 12], 'iron@staff')                     # the soul crown
    at(v, 'only_head', [-1, 68, -15.5], [2, 5, 2], 'iron@staff')
    at(v, 'only_head', [4, 68, -14.5], [1.5, 3, 1.5], 'iron@staff', pair=True)
    at(v, 'only_head', [6, 68, -10], [1, 2, 1], 'iron@staff', pair=True)
    at(v, 'only_head', [-1.5, 66.5, -16.4], [3, 2, 0.6], 'soulfire/lens')
    at2(v, 'upper2', 'upper', [12, 53, -1], [2.5, 6, 2.5], 'linen@hood')            # candles on the shoulders, soul-lit
    at2(v, 'upper2', 'upper', [12.5, 59, -0.5], [1.5, 2, 1.5], 'soulfire/lens')
    at(v, 'rib_cage', [-4, 34, 0], [8, 8, 7], 'soulfire/lens')                       # soul fire in the ribs
    for y in (30, 40, 50):
        at(v, 'spine', [-3.5, y, 2], [7, 1, 7], 'soul@rib')
    return v


# ================================================================ Draugr Barrow ================================================================

def barrow_reaper():
    """Barrow Reaper (Graveyard Reaper): the barrow's harvester. Rime on its shroud, an iron circlet with three points and a frost gem, bone
    charms strung on its sleeves, an iron torc, ragged tatters of its shroud hanging below, its eyes lit frost-white."""
    v = Variant('reaper', rows=96)
    v.skin([('head', 'rime', (1, 5)), ('torso', 'rime', (1, 5)), ('arm', 'rime', (1, 5))])
    at(v, 'head', [-4.5, 21, -6.5], [9, 1.5, 9], 'iron@torso')                       # the circlet and its points
    at(v, 'head', [-0.75, 22.5, -6.7], [1.5, 3, 1], 'iron@torso')
    at(v, 'head', [2.5, 22.5, -6.7], [1, 2, 1], 'iron@torso', pair=True)
    at(v, 'head', [-1, 21.25, -7.1], [2, 1.5, 0.6], 'rune/lens')
    at(v, 'torso', [-4.5, 15, -3.5], [9, 1.5, 4], 'iron@torso')                      # the torc
    at2(v, 'left_arm', 'right_arm', [6, 12, -3], [1.5, 1.5, 1.5], 'bone@head')     # bone charms
    at2(v, 'left_arm', 'right_arm', [5, 11, -2], [1, 2, 1], 'bone@head')
    for x, h in ((1, 4), (3, 3)):
        at(v, 'torso', [x, 1, -2.5], [1.5, h, 2], 'rime@torso', pair=True)           # tatters below
    return v


def cairn_troll():
    """Cairn Troll (Enemy Expansion's Troll): a barrow troll half turned to cairn stone. A cairn of stacked stones grown out of its back,
    stone pauldrons, a fur mantle, bone tusks, iron bands on its arms, rime on its brow."""
    v = Variant('petrifiedtroll', rows=96)
    v.skin([('body', 'cairn', (1, 5)), ('head', 'cairn'), ('jaw', 'cairn'), ('arm', 'cairn', (1, 5)), ('leg', 'cairn', (1, 5))])
    at(v, 'body', [-5, 16, 3], [10, 6, 5], 'cairn@body')                             # the cairn on its back, stacked
    at(v, 'body', [-4, 22, 3.5], [8, 5, 4], 'cairn@body')
    at(v, 'body', [-2.5, 27, 4], [5, 4, 3], 'cairn@body')
    at(v, 'body', [-1.5, 31, 4.5], [3, 3, 2], 'cairn@body')
    at(v, 'body', [-8, 22, -4], [16, 3, 8], 'fur@body')                              # the fur mantle
    at2(v, 'leftarm', 'rightarm', [6, 21, -3.5], [7, 4, 7], 'cairn@body')          # stone pauldrons
    at2(v, 'leftarm', 'rightarm', [5.5, 13, -3.5], [8, 2, 7], 'iron@body')         # iron bands
    at(v, 'jaw', [4, 22, -11], [1.5, 4, 1.5], 'bone@head', pair=True)                # tusks
    at(v, 'head', [-8.5, 34, -12], [17, 2, 12], 'frost@head')                        # rime on the brow
    return v


# ================================================================ Dwemer Ruin ================================================================

def brass_bowlder():
    """Brass Bowlder (Skarrier's Bowlder): a boulder the dwarves cased in brass. Brass bands and plates over its stone, a steam vent on top, its
    rods capped in brass, one aether lens in its face."""
    v = Variant('bowlder', rows=64)
    v.skin([('head', 'stone', (1, 5)), ('rod_Big', 'brass'), ('rod_Small', 'brass')])
    v.cube('head_1', [-10.5, 30, -10.5], [21, 2, 20], 'brass@rod_Big')           # the band round it
    v.cube('head_1', [-2, 41, -2], [4, 3, 4], 'brass@rod_Big')                   # the vent
    v.cube('head_1', [-2, 34, -11], [4, 4, 1], 'molten/lens')                    # the lens
    v.pair('rod_Big_1', 'rod_Big_2', [13.5, 30, -10.5], [9, 2, 9], 'brass@rod_Big')
    return v


MODELS = {
    'sarcophagus_crab': sarcophagus_crab, 'mummy_revenant': mummy_revenant,
    'sump_crayfish': sump_crayfish, 'fallout_incarnation': fallout_incarnation, 'sludge_purgeraux': sludge_purgeraux,
    'lodestone_maneater': lodestone_maneater, 'ferrous_queen': ferrous_queen,
    'gaol_carnager': gaol_carnager, 'rime_brutehound': rime_brutehound,
    'foundry_warden': foundry_warden, 'rivet_huntsman': rivet_huntsman,
    'labyrinth_arataurus': labyrinth_arataurus, 'wall_colossus': wall_colossus,
    'hush_dragger': hush_dragger, 'bronze_gorespawn': bronze_gorespawn,
    'candle_curatrix': candle_curatrix, 'soul_lich': soul_lich,
    'barrow_reaper': barrow_reaper, 'cairn_troll': cairn_troll, 'brass_bowlder': brass_bowlder,
}

# each variant's host (tools/jar_hosts.py)
HOST = {'sarcophagus_crab': 'giant_crab', 'mummy_revenant': 'revenant', 'sump_crayfish': 'crayfish', 'fallout_incarnation': 'incarnation',
        'sludge_purgeraux': 'purgeraux', 'lodestone_maneater': 'maneater_shell', 'ferrous_queen': 'silverqueen', 'gaol_carnager': 'carnager',
        'rime_brutehound': 'brutehound', 'foundry_warden': 'imp_guard', 'rivet_huntsman': 'huntsman', 'labyrinth_arataurus': 'arataurus',
        'wall_colossus': 'servus_colossus', 'hush_dragger': 'dragger', 'bronze_gorespawn': 'gorespawn_knight', 'candle_curatrix': 'curatrix',
        'soul_lich': 'lich', 'barrow_reaper': 'reaper', 'cairn_troll': 'petrifiedtroll', 'brass_bowlder': 'bowlder'}


def extra_anims(vid):
    """Clips of ours added to the host's file (none yet)."""
    return {}
