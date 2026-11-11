#!/usr/bin/env python3
"""Ports Mebahel's Creatures (Dwarven Automatons 1.4.0, Draugr Invasion 2.2.1, and the parts of Mebahel's API 1.1.5 and Elder Scrolls Core 1.4.0 they use;
all CC0, by Mebahel) from Fabric to Forge, into com.groid.cinematics.added.mebahel: the mobs, their AI, projectiles, particles and sounds, and the blocks
their dungeons are built of (docs/delve/MEBAHEL.md). Groid World needs none of the four mods.

  java -jar forgeflower.jar <jar> <out>; unzip the result into <out>/src          (each of the four jars)
  python tools/intermediary_to_moj.py <inter2moj.tsv> <out>/src                    (Fabric intermediary names -> Mojang's)
  python tools/port_mebahel.py <decompiled root> [--clean]                         (from GroidWorld/: the code)
  python tools/port_mebahel.py <unzipped jars root> --assets                       (geo, animations, textures, sounds, particles, blockstates)

<decompiled root> holds one folder per jar (dwarven/, draugr/, api/, core/), each with src/. Left out (EXCLUDE): items, staffs, armour and bows, the Draugr
raid, world spawns, config screens and their server sync, Connector/jigsaw mixins, datagen. Fabric's registries, events and networking were rewritten for
Forge by hand after the copy (marked GROID); bugs fixed on the way are marked GROID FIX.
"""
import os
import re
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'groid', 'cinematics', 'added', 'mebahel')
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')

# folder in the decompiled root, its source package, our package
MODS = [
    ('dwarven', 'mebahelcreaturesdwarven', 'com.groid.cinematics.added.mebahel.dwarven'),
    ('draugr', 'net.mebahelcreaturesdraugr', 'com.groid.cinematics.added.mebahel.draugr'),
    ('api', 'net.mebahelsapi', 'com.groid.cinematics.added.mebahel.api'),
    ('core', 'net.mebahelelderscrollscore', 'com.groid.cinematics.added.mebahel.core'),
]
EXCLUDE = {
    'dwarven': ['DwemerConfigScreen', 'MebahelCreaturesDwarven', 'ModConfigRuntime', 'config/DwemerConfigHandler', 'config/DwemerConfigSnapshot',
                'item/', 'mixin/', 'util/ClientSoundBridge'],
    'draugr': ['DraugrConfigScreen', 'MebahelCreaturesDraugr', 'ModConfigRuntime', 'config/DraugrConfigHandler', 'config/DraugrConfigSnapshot',
               'config/ModConfigReadmeGenerator', 'config/ModDraugrRaidConfig', 'config/ModSpawnRateConfig', 'item/', 'mixin/', 'raid/', 'screen/',
               'world/', 'predicate/', 'event/', 'network/', 'custom/', 'util/AddItemToLootTableUtil'],
    # only what the mobs and dungeon blocks use
    'api': None,
    'core': None,
}
KEEP = {
    'api': ['util/MovementUtil', 'util/LargeEntityPathNodeMaker', 'block/block/custom/base/BaseChestBlock', 'block/entity/base/BaseChestBlockEntity',
            'config/ValidationResult'],
    'core': ['block/block/'],
}
# asset ids in code stay in the original namespaces (the assets ship under assets/<that namespace>/); registry ids are ours, groidcinematics:mb_<name>


def _wanted(mod, rel):
    rel = rel.replace(os.sep, '/')[:-5]
    if KEEP.get(mod) is not None:
        return any(rel.startswith(k) for k in KEEP[mod])
    return not any(rel == e or rel.startswith(e) for e in EXCLUDE[mod] or [])


def code(root, clean):
    if clean and os.path.isdir(JAVA):
        shutil.rmtree(JAVA)
    n = 0
    for folder, oldpkg, newpkg in MODS:
        src = os.path.join(root, folder, 'src', *oldpkg.split('.'))
        dst = os.path.join(JAVA, *newpkg.split('.')[-1:])
        for dp, _, fs in os.walk(src):
            for fn in fs:
                if not fn.endswith('.java'):
                    continue
                rel = os.path.relpath(os.path.join(dp, fn), src)
                if not _wanted(folder, rel):
                    continue
                s = open(os.path.join(dp, fn), encoding='utf-8').read()
                for _, op, np in MODS:
                    s = re.sub(r'(?<!["\w])' + re.escape(op) + r'(?=[.;])', np, s)    # packages only: "mebahelcreaturesdwarven" the namespace stays
                s = s.replace('@Environment(EnvType.CLIENT)', '@OnlyIn(Dist.CLIENT)')
                s = s.replace('import net.fabricmc.api.Environment;', 'import net.minecraftforge.api.distmarker.OnlyIn;')
                s = s.replace('import net.fabricmc.api.EnvType;', 'import net.minecraftforge.api.distmarker.Dist;')
                out = os.path.join(dst, rel)
                os.makedirs(os.path.dirname(out), exist_ok=True)
                if os.path.exists(out) and not clean:
                    continue          # hand-fixed already: never overwrite
                open(out, 'w', encoding='utf-8').write(s)
                n += 1
    print(f'{n} files -> {JAVA}')


ASSET_NS = ['mebahelcreaturesdwarven', 'mebahelcreaturesdraugr', 'mebahelelderscrollscore']
SHORT = {'mebahelcreaturesdwarven': 'dwarven', 'mebahelcreaturesdraugr': 'draugr', 'mebahelelderscrollscore': 'core'}
# the blocks Groid World registers (mobs and structures only: no chests, altars, traps, standing stones)
BLOCKS = {'dwemer_metal_block', 'dwemer_metal_pipe', 'dwemer_metal_pipe_gear', 'nirnroot', 'crimson_nirnroot', 'deathbell', 'hanging_moss',
          'hanging_moss_plant', 'glowing_wall_mushroom'}


def assets(root):
    """geo, animations, textures, sounds, particles' textures and block models keep their namespace (code names them so); what is keyed by a registry id
    (blockstates, particle definitions, sounds.json entries) moves to groidcinematics:mb_<name>; damage types keep their namespace. No loot tables: the delve pays."""
    import json
    n = 0
    sounds = {}
    for jar in os.listdir(root):
        a = os.path.join(root, jar, 'assets')
        if not os.path.isdir(a):
            continue
        for ns in ASSET_NS:
            base = os.path.join(a, ns)
            if not os.path.isdir(base):
                continue
            for sub in (('models/block', 'textures/block') if ns == 'mebahelelderscrollscore' else ('geo', 'animations', 'textures', 'sounds', 'models/block')):
                s = os.path.join(base, sub)
                if not os.path.isdir(s):
                    continue
                for dp, _, fs in os.walk(s):
                    for fn in fs:
                        if 'textures' in sub and ('/item' in dp.replace(os.sep, '/') or 'gui' in dp):
                            if 'spawn_egg' not in fn:
                                continue
                        out = os.path.join(RES, 'assets', ns, os.path.relpath(os.path.join(dp, fn), base))
                        os.makedirs(os.path.dirname(out), exist_ok=True)
                        shutil.copyfile(os.path.join(dp, fn), out)
                        n += 1
            sj = os.path.join(base, 'sounds.json')
            if os.path.exists(sj) and ns != 'mebahelelderscrollscore':     # Core's sounds are its lockpicks and ambience: not ported
                for k, v in json.load(open(sj, encoding='utf-8')).items():
                    for e in v.get('sounds', []):
                        if isinstance(e, dict):
                            e['name'] = e['name'] if ':' in e['name'] else ns + ':' + e['name']
                    v['sounds'] = [s if isinstance(s, dict) or ':' in s else ns + ':' + s for s in v.get('sounds', [])]
                    sounds['mb/' + SHORT[ns] + '/' + k] = v
            bs = os.path.join(base, 'blockstates')
            if os.path.isdir(bs):
                for fn in os.listdir(bs):
                    if fn[:-5] not in BLOCKS:
                        continue
                    t = open(os.path.join(bs, fn), encoding='utf-8').read()
                    t = re.sub(r'"model"\s*:\s*"(?!\w+:)', '"model": "' + ns + ':', t)
                    out = os.path.join(RES, 'assets', 'groidcinematics', 'blockstates', 'mb_' + fn)
                    open(out, 'w', encoding='utf-8').write(t)
                    n += 1
            pt = os.path.join(base, 'particles')
            if os.path.isdir(pt):
                for fn in os.listdir(pt):
                    d = json.load(open(os.path.join(pt, fn), encoding='utf-8'))
                    d['textures'] = [x if ':' in x else ns + ':' + x for x in d.get('textures', [])]
                    out = os.path.join(RES, 'assets', 'groidcinematics', 'particles', 'mb_' + fn)
                    os.makedirs(os.path.dirname(out), exist_ok=True)
                    json.dump(d, open(out, 'w', encoding='utf-8'), indent=2)
                    n += 1
        d = os.path.join(root, jar, 'data')
        for ns in ASSET_NS:
            s = os.path.join(d, ns, 'damage_type')          # the code names these in the original namespace: they ship there
            if os.path.isdir(s):
                out = os.path.join(RES, 'data', ns, 'damage_type')
                os.makedirs(out, exist_ok=True)
                for fn in os.listdir(s):
                    shutil.copyfile(os.path.join(s, fn), os.path.join(out, fn))
                    n += 1
    out = os.path.join(RES, 'assets', 'groidcinematics', 'sounds_mebahel.json')
    json.dump(sounds, open(out, 'w', encoding='utf-8'), indent=2)
    print(f'{n} asset files; {len(sounds)} sound events -> {out} (merge into sounds.json)')


if __name__ == '__main__':
    if '--assets' in sys.argv:
        assets(sys.argv[1])
    else:
        code(sys.argv[1], '--clean' in sys.argv)
