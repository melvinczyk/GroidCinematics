"""Calms the arenas' surfaces (the owner, 2026-11-20: "too much texturing, walls and ceilings look like noise"): variant blocks that only speckle a wall
(cracked, mossy, cobbled, tiles mixed with bricks) are folded into the wall's one block. Idempotent. python tools/memory_hall/calm.py [name ...]"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
from nbtio import Grid
D = os.path.join(os.path.dirname(__file__), '../../src/main/resources/data/groidcinematics/structures/memory/arena')
GLOBAL = {'cracked_stone_bricks': 'stone_bricks', 'mossy_stone_bricks': 'stone_bricks', 'cracked_deepslate_bricks': 'deepslate_bricks',
          'cracked_deepslate_tiles': 'deepslate_bricks', 'cobbled_deepslate': 'deepslate_bricks', 'deepslate': 'deepslate_bricks',
          'cracked_polished_blackstone_bricks': 'polished_blackstone_bricks', 'mossy_cobblestone': 'cobblestone', 'infested_stone_bricks': 'stone_bricks',
          'deepslate_tiles': 'deepslate_bricks', 'deepslate_tile_stairs': 'deepslate_brick_stairs', 'deepslate_tile_slab': 'deepslate_brick_slab', 'deepslate_tile_wall': 'deepslate_brick_wall'}
PER = {'echo_well': {'sculk': 'deepslate_bricks'}, 'agony_court': {'sculk': 'deepslate_bricks'},
       'foundry_caldera': {'blackstone': 'polished_blackstone_bricks', 'blackstone_bricks': 'polished_blackstone_bricks'},
       'sand_hypostyle': {'sandstone': 'cut_sandstone', 'smooth_sandstone': 'cut_sandstone'},
       'deepest_basin': {'cf_depthstonebricks': 'deepslate_bricks'},
       'proving_ground': {'smooth_stone': 'stone'}}
TOPS = {'fossil_quarry': (['red_terracotta', 'yellow_terracotta', 'brown_terracotta', 'light_gray_terracotta', 'terracotta', 'white_terracotta', 'packed_mud'], 'orange_terracotta')}
def calm(name):
    p = os.path.join(D, name + '.nbt'); g = Grid.load(p); m = dict(GLOBAL); m.update(PER.get(name, {}))
    n = 0
    for pos, st in list(g.S.items()):
        ns, _, rest = st.partition(':'); base, br, props = rest.partition('[')
        if ns == 'minecraft' and base in m and not (name in ('proving_ground', 'hollow_stump') and base == 'deepslate'):
            g.S[pos] = 'minecraft:' + m[base] + (br + props if br else ''); n += 1
        elif base in m and ns != 'minecraft' and base in PER.get(name, {}):
            g.S[pos] = 'minecraft:' + m[base] + (br + props if br else ''); n += 1
    if name in TOPS:                                              # open-sky and floor faces: one block (the cliffs keep their strata)
        kinds, to = TOPS[name]
        for (x, y, z), st in list(g.S.items()):
            if st.split(':')[1].split('[')[0] in kinds and (x, y + 1, z) not in g.S: g.S[(x, y, z)] = 'minecraft:' + to; n += 1
    print(name, 'calmed', n); g.save(p)
if __name__ == '__main__':
    names = sys.argv[1:] or [f[:-4] for f in sorted(os.listdir(D)) if f.endswith('.nbt') and f != 'assembly_deck.nbt']
    for n in names: calm(n)
