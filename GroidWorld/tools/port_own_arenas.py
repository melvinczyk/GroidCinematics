#!/usr/bin/env python3
"""The memory bosses' own mod arenas that use their mod's blocks (docs/delve/MEMORY_HALL.md, the owner's call 2026-11-13: each boss in its mod's arena):
  Call From The Depth 1.22.1   marble_forge (Marble Guardian), deep_darkest_altar (Deepest Spawn), ancient_sacrificial_bastion (Agony Soul)
  More Bosses 1.3.0            workshop6 (Copper Monstrosity: its copper workshop and the trap-floored hall)
Each arena is copied block for block into data/groidcinematics/structures/memory/own/<name>.nbt; the mods' blocks it uses become ours
(groidcinematics:cf_<id>, mb_<id>: memory/ArenaBlocks, generated here) with their blockstates, models and textures (under cf/ and mb/). What the original
does with a block is kept: light, collision, stairs, trapdoors, the workshop's trap floors (memory/ArenaBlocks.Trap). Two stand-ins: CFTD's arena names
souldepthstonebricks, a block the shipped mod no longer has (renamed depthstonebricks: the intended one), and More Bosses' raw magma (a fluid) is lava.
Mobs, spawners' contents and loot tables are left out.
  python tools/port_own_arenas.py <callfromthedepth jar> <morebosses jar>      (from GroidWorld/; needs nbtlib: uv run --with nbtlib)
"""
import os, re, sys, json, zipfile
import nbtlib
from nbtlib import Compound, Int, List, String
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import fastnbt
from port_ember_arenas import _tag
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'groidcinematics')
OUT = os.path.join(RES, 'data', 'groidcinematics', 'structures', 'memory', 'own')
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'groid', 'cinematics', 'memory', 'ArenaBlocks.java')

MODS = {  # namespace: (our prefix, arenas)
    'callfromthedepth_': ('cf', ['marble_forge', 'deep_darkest_altar', 'ancient_sacrificial_bastion']),
    'morebosses': ('mb', ['workshop6']),
}
RENAME = {'callfromthedepth_:souldepthstonebricks': 'callfromthedepth_:depthstonebricks'}
VANILLA = {'morebosses:raw_magma_block': 'minecraft:lava'}
# each block: (kind, strength, light, extra): kinds block|plant|stairs|trapdoor|leaves|glow (no collision, see-through)|trap_boom|trap_fall|trap_lava
KINDS = {
    'cf_bluecrystall': ('block', 3.0, 15), 'cf_carved_marble_block': ('block', 1.5, 0), 'cf_chiseleddepthstonebricks': ('block', 2.0, 0),
    'cf_corruptedstone': ('block', 1.5, 0), 'cf_darkstone': ('block', 1.5, 0), 'cf_deepgrass': ('block', 1.0, 0), 'cf_deepflower': ('plant', 0.0, 12),
    'cf_depthsforestgrass': ('plant', 0.0, 0), 'cf_deep_energylight_stone': ('block', 1.0, 15), 'cf_silent_tree': ('block', 2.0, 0),
    'cf_depthcone': ('block', 1.0, 15), 'cf_depthsstonetiles': ('block', 2.0, 0), 'cf_depthstonebricks': ('block', 2.0, 0),
    'cf_immemorialmarbleblock': ('block', 4.0, 12), 'cf_lostsoulssand': ('block', 0.7, 10), 'cf_lushsilentvines': ('plant', 0.0, 12),
    'cf_marble_block': ('block', 1.5, 0), 'cf_marble_bricks': ('block', 1.5, 0), 'cf_marble_stairs': ('stairs', 1.5, 0), 'cf_silentleaves': ('leaves', 0.3, 4),
    'cf_silenttreetrapdoor': ('trapdoor', 1.15, 0), 'cf_soultree': ('glow', 1.0, 15), 'cf_stone_of_sacrificial': ('block', 1.5, 10),
    'cf_marbleextruder': ('block', 2.0, 0), 'cf_agonykey': ('block', 1.0, 0), 'cf_citadelguardian': ('block', 2.0, 0),
    'mb_copper_booom': ('trap_boom', 1.0, 0), 'mb_copper_fall': ('trap_fall', 1.0, 0), 'mb_copper_lava': ('trap_lava', 1.0, 0),
    'mb_copper_grates': ('glow', 1.0, 0), 'mb_copper_pressure_plate': ('plate', 1.0, 0), 'mb_copper_structure_detect': ('block', 1.0, 0),
    'mb_indestructible_block': ('block', -1.0, 0),
}


def ours(ns, prefix, name):
    return 'groidcinematics:%s_%s' % (prefix, name)


def ref(ns, prefix, r):
    """A model or texture reference of the mod's, as ours: callfromthedepth_:block/x -> groidcinematics:cf/block/x."""
    n, _, path = r.partition(':')
    return 'groidcinematics:%s/%s' % (prefix, path) if n == ns else r


def copy_assets(jar, ns, prefix, block, done):
    z = zipfile.ZipFile(jar)
    names = set(z.namelist())
    bs = 'assets/%s/blockstates/%s.json' % (ns, block)
    if bs not in names:
        print('  ! no blockstate', ns, block)
        return
    text = z.read(bs).decode()
    models = set(re.findall(r'"model"\s*:\s*"([^"]+)"', text))
    text = re.sub(r'"model"\s*:\s*"([^"]+)"', lambda m: '"model": "%s"' % ref(ns, prefix, m.group(1)), text)
    os.makedirs(os.path.join(ASSETS, 'blockstates'), exist_ok=True)
    open(os.path.join(ASSETS, 'blockstates', '%s_%s.json' % (prefix, block)), 'w').write(text)
    todo = list(models)
    while todo:
        m = todo.pop()
        n, _, path = m.partition(':')
        if n != ns or m in done: continue
        done.add(m)
        src = 'assets/%s/models/%s.json' % (ns, path)
        if src not in names:
            print('  ! no model', src)
            continue
        d = json.loads(z.read(src))
        if 'parent' in d:
            todo.append(d['parent'])
            d['parent'] = ref(ns, prefix, d['parent'])
        for k, t in list(d.get('textures', {}).items()):
            if not t.startswith('#'):
                tn, _, tp = t.partition(':')
                if tn == ns:
                    png = 'assets/%s/textures/%s.png' % (ns, tp)
                    dst = os.path.join(ASSETS, 'textures', prefix, tp + '.png')
                    if png in names:
                        os.makedirs(os.path.dirname(dst), exist_ok=True)
                        open(dst, 'wb').write(z.read(png))
                        if png + '.mcmeta' in names: open(dst + '.mcmeta', 'wb').write(z.read(png + '.mcmeta'))
                d['textures'][k] = ref(ns, prefix, t)
        dst = os.path.join(ASSETS, 'models', prefix, path + '.json')
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        json.dump(d, open(dst, 'w'), indent=2)


def convert(jar, ns, prefix, arena, used):
    z = zipfile.ZipFile(jar)
    tmp = os.path.join('/tmp' if not os.environ.get('TMPDIR') else os.environ['TMPDIR'], 'own_%s.nbt' % arena)
    open(tmp, 'wb').write(z.read('data/%s/structures/%s.nbt' % (ns, arena)))
    size, pal, blocks, _ = fastnbt.structure(tmp, typed_nbt=False)
    states, index, out = [], {}, []
    for (x, y, z_, s, nbt) in blocks:
        name, props = pal[s]
        if name == 'minecraft:structure_void': continue
        name = VANILLA.get(RENAME.get(name, name), RENAME.get(name, name))
        if name == 'minecraft:jigsaw': name, props, nbt = 'minecraft:air', {}, None
        if name == 'minecraft:lava': props = {'level': '0'}
        if name.split(':')[0] == ns:
            used.add(name.split(':')[1])
            name = ours(ns, prefix, name.split(':')[1])
        elif not name.startswith('minecraft:'):
            print('  ! a block of another mod, left out:', name)
            continue
        if name == 'minecraft:air': continue
        key = (name, tuple(sorted(props.items())))
        if key not in index:
            index[key] = len(states)
            st = Compound({'Name': String(name)})
            if props: st['Properties'] = Compound({k: String(v) for k, v in props.items()})
            states.append(st)
        b = Compound({'pos': List[Int]([Int(x), Int(y), Int(z_)]), 'state': Int(index[key])})
        if nbt is not None and isinstance(nbt, dict):
            n = dict(nbt)
            for k in ('LootTable', 'LootTableSeed', 'SpawnData', 'SpawnPotentials'): n.pop(k, None)
            b['nbt'] = _tag(n)
        out.append(b)
    root = Compound({'DataVersion': Int(3465), 'size': List[Int]([Int(v) for v in size]), 'palette': List[Compound](states),
                     'blocks': List[Compound](out), 'entities': List[Compound]([])})
    os.makedirs(OUT, exist_ok=True)
    nbtlib.File(root).save(os.path.join(OUT, arena + '.nbt'), gzipped=True)
    print(arena, size, len(out), 'blocks')


def java(ids):
    lines = []
    for bid in sorted(ids):
        kind, strength, light = KINDS.get(bid, ('block', 1.5, 0))
        const = bid.upper()
        p = 'props(%sF, %d)' % (strength, light)
        ctor = {'block': 'new Block(%s)' % p, 'leaves': 'new Block(%s.noOcclusion())' % p, 'glow': 'new Block(%s.noOcclusion().noCollission())' % p,
                'plant': 'new Block(%s.noOcclusion().noCollission().instabreak())' % p, 'stairs': 'new StairBlock(Blocks.STONE::defaultBlockState, %s)' % p,
                'trapdoor': 'new TrapDoorBlock(%s.noOcclusion(), BlockSetType.OAK)' % p, 'plate': 'new PressurePlateBlock(PressurePlateBlock.Sensitivity.MOBS, %s.noCollission(), BlockSetType.IRON)' % p,
                'trap_boom': 'new Trap(%s, Trap.BOOM)' % p, 'trap_fall': 'new Trap(%s, Trap.FALL)' % p, 'trap_lava': 'new Trap(%s, Trap.LAVA)' % p}[kind]
        lines.append('    public static final RegistryObject<Block> %s = REGISTRY.register("%s", () -> %s);' % (const, bid, ctor))
    src = '''package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GENERATED by tools/port_own_arenas.py: the mod blocks the memory bosses' own arenas are built of (Call From The Depth's as cf_, More Bosses' as mb_),
 * as their mods made them (strength, light, collision, stairs, trapdoors, the workshop's trap floors). No items: only the arenas place them.
 */
public final class ArenaBlocks {
    private static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
%s

    private ArenaBlocks() {}

    static void init(IEventBus bus) {
        REGISTRY.register(bus);
    }

    private static BlockBehaviour.Properties props(float strength, int light) {
        var p = BlockBehaviour.Properties.of().strength(strength, strength < 0 ? 3600000F : 10F);
        return light > 0 ? p.lightLevel(s -> light) : p;
    }

    /** More Bosses' workshop floors: under anything that is not one of the Copper Monstrosity's engineers, a plate blows, drops away or turns to lava. */
    public static final class Trap extends Block {
        static final int BOOM = 0, FALL = 1, LAVA = 2;
        private final int what;

        Trap(BlockBehaviour.Properties p, int what) {
            super(p);
            this.what = what;
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
            super.stepOn(level, pos, state, e);
            if (level.isClientSide || e.getType().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, new net.minecraft.resources.ResourceLocation("morebosses", "engineer")))
                    || e instanceof com.groid.cinematics.added.morebosses.entity.CopperMonstrosityEntity) return;
            if (what == BOOM) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                level.explode(null, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 2F, Level.ExplosionInteraction.NONE);
            } else if (what == FALL) {
                level.destroyBlock(pos, false);
            } else level.setBlock(pos, Blocks.LAVA.defaultBlockState(), 3);
        }
    }
}
''' % '\n'.join(lines)
    open(JAVA, 'w').write(src)
    print('wrote', os.path.relpath(JAVA), len(lines), 'blocks')


if __name__ == '__main__':
    jars = {'callfromthedepth_': sys.argv[1], 'morebosses': sys.argv[2]}
    ids, done = set(), set()
    for ns, (prefix, arenas) in MODS.items():
        used = set()
        for a in arenas: convert(jars[ns], ns, prefix, a, used)
        for b in sorted(used):
            copy_assets(jars[ns], ns, prefix, b, done)
            ids.add('%s_%s' % (prefix, b))
    java(ids)
