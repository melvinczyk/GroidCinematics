#!/usr/bin/env python3
"""Copies the Unnamed Monster monsters (unnamed_monster-1.1.3-forge-1.20.1.jar, modid unnamed_monster, MCreator, CC BY-NC 3.0) into
com.groid.cinematics.added.unnamed, 1:1: the seven Beast picks (Anjanath, Barroth, Great Girros, Great Jagras, Jyuratodus, Rathalos, Zinogre) and the two
variants on their models (Jade Barroth, Stygian Zinogre), their AI procedures, what they spawn (the Girros the Great Girros calls, the spit and the
snowball), the nine effects their hits give and the six particles they draw. Package renamed, SRG names remapped to Mojang's (tools/srg_to_moj.py),
registry, sound and asset ids moved to ours (groidcinematics:um_*).

  java -jar forgeflower.jar unnamed_monster-1.1.3-forge-1.20.1.jar <out>;  unzip <out>/unnamed_monster-1.1.3-forge-1.20.1.jar -d <out>
  python tools/port_unnamed.py <out> [--clean]           (from GroidWorld/)
  python tools/port_unnamed.py <unzipped jar> --assets    geo/, animations/, textures/ under um/, particles um_*, sounds um_<event>, names

Then fixed by hand where it does not compile (marked GROID). The registries (UmEntities, UmMobEffects, UmParticles, UmSounds), UmBoot and UmAnimationSync
(the original's EntityAnimationFactory: without it no procedure animation plays) are ours, not copied. Not ported: natural spawning, items and the bugs
two roars drop, the paralysis-protection enchantment, villagers, structures.
"""
import json
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from port_m3h import declare, centers   # the decompiler fixes the M3H port already needed

SRC = 'net/bitzero/unnamed_monster'
OLDPKG, NEWPKG = 'net.bitzero.unnamed_monster', 'com.groid.cinematics.added.unnamed'
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *NEWPKG.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')

MOBS = ['Anjanath', 'Barroth', 'GreatGirros', 'GreatJagras', 'Jyuratodus', 'Rathalos', 'Zinogre', 'JadeBarroth', 'StygianZinogre', 'Girros']
EXTRA = ['entity/GreatGirrosSpitEntity.java', 'entity/JadeBarrothSnowballEntity.java']
EFFECTS = ['Dragonblight', 'Fireblight', 'Iceblight', 'Muddy', 'Paralysis', 'Snowman', 'TemperState', 'Thunderblight', 'Waterblight']
PARTICLES = ['CircleHit', 'DragonFlame', 'MudParticle', 'ParalysisHit', 'SpikeHit', 'TemperedSmoke']
REGISTRIES = ('UnnamedMonsterMod', 'UnnamedMonsterModEntities', 'UnnamedMonsterModItems', 'UnnamedMonsterModMobEffects', 'UnnamedMonsterModSounds',
              'UnnamedMonsterModParticleTypes', 'UnnamedMonsterModVariables', 'UnnamedMonsterModBlocks', 'UnnamedMonsterModEnchantments')
OURS = ('UmBoot.java', 'UmCombat.java', 'UmAnimationSync.java', 'UmEntities.java', 'UmMobEffects.java', 'UmParticles.java', 'UmSounds.java')


def files(root):
    """The seeds and every class of the mod they name, transitively, short of its registries."""
    cls = {}
    for d, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                cls[f[:-5]] = os.path.relpath(os.path.join(d, f), root)
    seeds = [m + s for m in MOBS for s in ('Entity', 'Model', 'Renderer')] + [os.path.basename(e)[:-5] for e in EXTRA]
    seeds += [e + 'MobEffect' for e in EFFECTS] + [p + 'Particle' for p in PARTICLES]
    todo, seen = list(seeds), set()
    while todo:
        c = todo.pop()
        if c in seen or c not in cls or c in REGISTRIES:
            continue
        seen.add(c)
        for n in set(re.findall(r'\b([A-Z]\w+)\b', open(os.path.join(root, cls[c]), encoding='utf8').read())):
            if n in cls and n not in seen:
                todo.append(n)
    return sorted(cls[c] for c in seen)


def rewrite(s):
    s = s.replace(OLDPKG, NEWPKG)
    for a, b in (('Entities', 'UmEntities'), ('MobEffects', 'UmMobEffects'), ('ParticleTypes', 'UmParticles')):
        s = re.sub(r'\bUnnamedMonsterMod%s\b' % a, b, s)
        s = s.replace(NEWPKG + '.init.' + b, NEWPKG + '.' + b)
    s = re.sub(r'\bUnnamedMonsterMod\.queueServerWork\b', 'UmBoot.queueServerWork', s)
    s = s.replace('import ' + NEWPKG + '.UnnamedMonsterMod;', 'import ' + NEWPKG + '.UmBoot;')
    # the bugs two roars drop are items: not ported
    s = re.sub(r'if \(world instanceof ServerLevel\) \{\s*ServerLevel _level = \(ServerLevel\)world;\s*ItemEntity entityToSpawn = new ItemEntity\([^;]*'
               r'UnnamedMonsterModItems\.\w+\.get\(\)\)\);\s*entityToSpawn\.\w+\(10\);\s*_level\.\w+\(entityToSpawn\);\s*\}',
               '// GROID: the original dropped one of its bug items here (items are not ported)', s)
    s = re.sub(r'import [\w.]+\.UnnamedMonsterModItems;\n', '', s)
    # the paralysis-protection enchantment is not ported: nobody has it
    s = s.replace('(Enchantment)UnnamedMonsterModEnchantments.PARALYSIS_PROTECTION.get()', 'null /* GROID: the paralysis-protection enchantment is not ported */')
    s = re.sub(r'EnchantmentHelper\.m_44843_\(var\d+, var\d+\) == 0', 'true', s)
    s = re.sub(r'import [\w.]+\.UnnamedMonsterModEnchantments;\n', '', s)
    # ids: textures, geo and animations under um/, sounds and the rest um_
    s = re.sub(r'new ResourceLocation\("unnamed_monster", "textures/entities/', 'new ResourceLocation("groidcinematics", "textures/um/entities/', s)
    s = re.sub(r'new ResourceLocation\("unnamed_monster", "(geo|animations)/', r'new ResourceLocation("groidcinematics", "\1/um/', s)
    s = re.sub(r'"unnamed_monster:textures/entities/', '"groidcinematics:textures/um/entities/', s)
    s = re.sub(r'"unnamed_monster:(geo|animations)/', r'"groidcinematics:\1/um/', s)
    s = re.sub(r'"unnamed_monster:([\w.]+)"', r'"groidcinematics:um_\1"', s)
    return s


TYPES = {'BOOLEAN': 'Boolean', 'INT': 'Integer', 'STRING': 'String', 'FLOAT': 'Float'}


def post(s):
    """After the remap: what the decompiler could not write back as source."""
    s = s.replace('((<undefinedtype>)(new Object() {', '((new Object() {')
    s = re.sub(r'public static final EntityDataAccessor (\w+) = SynchedEntityData\.defineId\((\w+)\.class, EntityDataSerializers\.(\w+)\)',
               lambda m: 'public static final EntityDataAccessor<%s> %s = SynchedEntityData.defineId(%s.class, EntityDataSerializers.%s)' % (TYPES[m.group(3)], m.group(1), m.group(2), m.group(3)), s)
    s = declare(s)
    s = int_bools(s)
    if 'import net.minecraft.world.entity.ai.control.MoveControl.Operation;' in s:
        s = s.replace('import net.minecraft.world.entity.ai.control.MoveControl.Operation;\n', '')
        s = re.sub(r'(?<![\w.])Operation\.', 'MoveControl.Operation.', s)
        if 'import net.minecraft.world.entity.ai.control.MoveControl;' not in s:
            s = s.replace('\nimport ', '\nimport net.minecraft.world.entity.ai.control.MoveControl;\nimport ', 1)
    s = s.replace('.m_129892_()', '.getCommands()')
    s = re.sub(r'\n(\s+)_center = new Vec3', r'\n\1Vec3 _center = new Vec3', s)   # a reassigned hit box: each its own, for centers()
    s = centers(s)
    s = re.sub(r'public class (\w+)Model extends GeoModel \{', r'public class \1Model extends GeoModel<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends GeoEntityRenderer \{', r'public class \1Renderer extends GeoEntityRenderer<\1Entity> {', s)
    s = s.replace('implements ParticleProvider {', 'implements ParticleProvider<SimpleParticleType> {')
    return tune(s)


def tune(s):
    """Our tuning (0.194.0; the Java side is UmCombat): the skill animations at UmCombat.TEMPO, and the freezes (slowness 10 and up) that hold a monster
    still through one shortened with them. Idempotent."""
    s = re.sub(r'new AnimationController\(this, "procedure", (\d+), this::procedurePredicate\)(?!\.setAnimationSpeed)',
               r'new AnimationController(this, "procedure", \1, this::procedurePredicate).setAnimationSpeed(UmCombat.TEMPO)', s)
    s = re.sub(r'MobEffects\.MOVEMENT_SLOWDOWN, (\d+), (\d\d+),', r'MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(\1), \2,', s)
    if 'UmCombat.' in s and 'import %s.UmCombat;' % NEWPKG not in s:
        s = re.sub(r'\n(import )', r'\nimport %s.UmCombat;\n\1' % NEWPKG, s, count=1)
    return s


def int_bools(s):
    """The decompiler gives one {@code int varNN} to a JVM slot the original used both as an int and as a boolean (0/1): where it is read as a boolean,
    it is compared with 0. (One declared boolean but set to 0 and 1 and read as an int is the same slot: it becomes an int first.)"""
    for v in set(re.findall(r'\bboolean (var\d+);', s)):
        if re.search(r'\b%s = [01];' % v, s):
            s = s.replace('boolean %s;' % v, 'int %s;' % v)
    for v in sorted(set(re.findall(r'\bint (var\d+);', s))):
        s = re.sub(r'if \(%s\)' % v, 'if (%s != 0)' % v, s)
        s = re.sub(r'!%s\b(?! =)' % v, '(%s == 0)' % v, s)
        s = re.sub(r'(&&|\|\|) %s\b(?! [=!<>+\-*/])' % v, r'\1 (%s != 0)' % v, s)
        s = re.sub(r'(?<![\w.])%s (&&|\|\|)' % v, r'(%s != 0) \1' % v, s)
    return s


def copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


def dump(obj, path):
    with open(path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')


def assets(jar):
    a = os.path.join(jar, 'assets', 'unnamed_monster')
    ours = os.path.join(RES, 'assets', 'groidcinematics')
    java = ''
    for d, _, fs in os.walk(DEST):
        for f in fs:
            java += open(os.path.join(d, f), encoding='utf8').read()
    for kind, ext in (('geo', '.geo.json'), ('animations', '.animation.json')):
        for n in sorted(set(re.findall(r'"%s/um/([a-z0-9_]+)%s' % (kind, re.escape(ext)), java))):
            copy(os.path.join(a, kind, n + ext), os.path.join(ours, kind, 'um', n + ext))
    # every skin a mob starts with or a procedure gives it (albino, melanistic, festive, enraged, muddy, ...)
    tex = set(re.findall(r'setTexture\("([a-z0-9_]+)"\)', java)) | set(re.findall(r'define\(TEXTURE, "([a-z0-9_]+)"\)', java))
    for n in sorted(tex):
        copy(os.path.join(a, 'textures', 'entities', n + '.png'), os.path.join(ours, 'textures', 'um', 'entities', n + '.png'))
    # particles: the sprites under particle/um/, the definitions um_<name>
    parts = re.findall(r'register\("um_([a-z_]+)"', open(os.path.join(DEST, 'UmParticles.java'), encoding='utf8').read())
    for p in parts:
        d = json.load(open(os.path.join(a, 'particles', p + '.json'), encoding='utf8'))
        d['textures'] = ['groidcinematics:um/' + t.split(':', 1)[-1] for t in d['textures']]
        for t in d['textures']:
            n = t.split('/', 1)[1]
            copy(os.path.join(a, 'textures', 'particle', n + '.png'), os.path.join(ours, 'textures', 'particle', 'um', n + '.png'))
            if os.path.exists(os.path.join(a, 'textures', 'particle', n + '.png.mcmeta')):
                copy(os.path.join(a, 'textures', 'particle', n + '.png.mcmeta'), os.path.join(ours, 'textures', 'particle', 'um', n + '.png.mcmeta'))
        os.makedirs(os.path.join(ours, 'particles'), exist_ok=True)
        dump(d, os.path.join(ours, 'particles', 'um_' + p + '.json'))
    # sounds
    ids = sorted(set(re.findall(r'"groidcinematics:um_([a-z0-9_.]+)"', java)))
    theirs = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))
    path = os.path.join(ours, 'sounds.json')
    snd = json.load(open(path, encoding='utf8'))
    for k in [k for k in snd if k.startswith('um_')]:
        del snd[k]
    tl = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    events = []
    for i in ids:
        if i not in theirs:
            continue
        out = []
        for e in theirs[i]['sounds']:
            e = dict(e) if isinstance(e, dict) else {'name': e}
            p = e['name'].split(':', 1)[-1]
            copy(os.path.join(a, 'sounds', p + '.ogg'), os.path.join(ours, 'sounds', 'um', p + '.ogg'))
            e['name'] = 'groidcinematics:um/' + p
            out.append(e)
        ev = dict(theirs[i], sounds=out)
        sub = ev.get('subtitle')
        if sub and sub in tl:
            ev['subtitle'] = 'subtitles.um_' + i
        else:
            ev.pop('subtitle', None)
        snd['um_' + i] = ev
        events.append(i)
    dump(snd, path)
    # names: entities, effects, subtitles
    ents = re.findall(r'register\("([a-z_]+)"', open(os.path.join(DEST, 'UmEntities.java'), encoding='utf8').read())
    effs = re.findall(r'register\("um_([a-z_]+)"', open(os.path.join(DEST, 'UmMobEffects.java'), encoding='utf8').read())
    lang_path = os.path.join(ours, 'lang', 'en_us.json')
    lang = json.load(open(lang_path, encoding='utf8'))
    for k in [k for k in lang if '.um_' in k or k.startswith('subtitles.um_')]:
        del lang[k]
    for e in ents:
        if 'entity.unnamed_monster.' + e in tl:
            lang['entity.groidcinematics.um_' + e] = tl['entity.unnamed_monster.' + e]
    for e in effs:
        if 'effect.unnamed_monster.' + e in tl:
            lang['effect.groidcinematics.um_' + e] = tl['effect.unnamed_monster.' + e]
    for i in events:
        sub = theirs[i].get('subtitle')
        if sub and sub in tl:
            lang['subtitles.um_' + i] = tl[sub]
    dump(lang, lang_path)
    print(len(events), 'sound events (UmSounds.EVENTS must list them):', ' '.join('"%s"' % e for e in events))


def main():
    if '--assets' in sys.argv:
        assets(sys.argv[1])
        return
    root = os.path.join(sys.argv[1], SRC)
    if '--clean' in sys.argv and os.path.isdir(DEST):
        for d, _, fs in os.walk(DEST):
            for f in fs:
                if f not in OURS:
                    os.remove(os.path.join(d, f))
    todo = files(root)
    for rel in todo:
        dst = os.path.join(DEST, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(os.path.join(root, rel), encoding='utf8') as f:
            s = rewrite(f.read())
        with open(dst, 'w', encoding='utf8', newline='\n') as f:
            f.write(s)
    subprocess.run([sys.executable, os.path.join(HERE, 'srg_to_moj.py'), '--apply', DEST], check=True)
    for rel in todo:
        p = os.path.join(DEST, rel)
        s = open(p, encoding='utf8').read()
        with open(p, 'w', encoding='utf8', newline='\n') as f:
            f.write(post(s))
    print(len(todo), 'files')


if __name__ == '__main__':
    main()
