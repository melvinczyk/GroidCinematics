#!/usr/bin/env python3
"""Copies a curated set of Special Mobs (specialmobs-1.20.1-4.1.25.jar, by FatherToast, GPLv3; the owner approved the port) into
com.groid.cinematics.added.specialmobs: the species the Delve uses, what they spawn or shoot, their family base classes, AI goals, renderers and layers.

  java -jar forgeflower.jar classes.jar <out>        (classes.jar: the fathertoast/ tree of the jar)
  python tools/port_specialmobs.py <out> --list      what would be copied, and what the copied classes name that is not
  python tools/port_specialmobs.py <out> [--clean]   copy, rename, remap SRG names (from GroidWorld/)
  python tools/port_specialmobs.py <unzipped jar> --assets    the textures and sounds the ported species use, under assets/specialmobs/

Package: fathertoast.specialmobs.common -> added.specialmobs, fathertoast.specialmobs.client -> added.specialmobs.client.
Ids: entities groidcinematics:sm_<species> (sm_ninjaskeleton), projectiles sm_<name>; textures and sounds keep the specialmobs namespace.
No Crust: the config is a few classes of hard-coded defaults (added/specialmobs/config, ours), Crust's helpers are in added/specialmobs/lib (ours).
Not copied (cut): natural spawning and the vanilla-mob replacer, biome modifiers, advancements, datagen, compat (Jade, Tinkers, Ryoamic), items, blocks,
the boat and fishing mobs, the network, every mixin; and every species not in KEEP. Nothing here spawns in the world: the Delve spawns them by id.
Then fixed by hand where it does not compile or where a cut piece was named (marked GROID).
"""
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

NEWPKG = 'com.groid.cinematics.added.specialmobs'
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *NEWPKG.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
OLD = 'fathertoast.specialmobs'

# family package -> the variants kept (picked, plus what a picked one spawns: babies, cinders, minis, the snow creeper's strays)
KEEP = {
    'zombie': ['MadScientist', 'Plague', 'Hungry', 'Frozen', 'Fire', 'Brute'],
    'creeper': ['Splitting', 'Mini', 'Lightning', 'Imploding', 'Snow', 'Sand', 'Gravel', 'Dark'],
    'skeleton': ['Ninja', 'Gatling', 'Sniper', 'Knight', 'Spitfire', 'Fire', 'Weathered', 'Stray'],
    'witherskeleton': ['Knight', 'Gatling', 'Ninja', 'Spitfire'],
    'spider': ['Mother', 'Web', 'Flying', 'Desert', 'Pale', 'Poison', 'Baby'],
    'cavespider': ['Mother', 'Web', 'Desert', 'Baby'],
    'silverfish': ['Desiccated', 'Tough', 'Blinding', 'Fire'],
    'enderman': ['Lightning', 'Icy', 'Runic', 'Blinding', 'Mirage'],
    'blaze': ['Jolt', 'Inferno', 'Armored', 'Hellfire', 'Wildfire', 'Conflagration', 'Cinder'],
    'magmacube': ['Sticky', 'Volatile', 'Hardened'],
    'slime': ['Potion', 'Frozen'],
    'witch': ['Ice', 'Undead', 'Shadows'],
    'ghast': ['Baby'],
}
FAMILY_SUFFIX = {'zombie': 'Zombie', 'creeper': 'Creeper', 'skeleton': 'Skeleton', 'witherskeleton': 'WitherSkeleton', 'spider': 'Spider',
                 'cavespider': 'CaveSpider', 'silverfish': 'Silverfish', 'enderman': 'Enderman', 'blaze': 'Blaze', 'magmacube': 'MagmaCube',
                 'slime': 'Slime', 'witch': 'Witch', 'ghast': 'Ghast'}

# what may be copied: the kept species, their family bases, the bestiary core, AI, the projectiles and helpers they use, the client pieces
ALLOW = re.compile(r'specialmobs\.common\.(bestiary\.(MobFamily|BestiaryInfo|SpecialMob)$|entity\.(ISpecialMob|MobHelper|SpecialMobData)$|'
                   r'entity\.ai\.|entity\.projectile\.BugSpit|util\.(References|ExplosionHelper|AnnotationHelper)$|core\.register\.(SMSounds|SMTags|SMDamageTypes)$|'
                   r'block\.MeltingIceBlock$|item\.SyringeItem$|event\.PlayerVelocityWatcher$)|'
                   r'specialmobs\.client\.(SMModelLayers|misc\.SMRenderTypes|renderer\.entity\.(family|layers|projectile\.BugSpit|'
                   r'species\.(ArmoredBlaze|ImplodingCreeper|NinjaSkeleton|PotionSlime|RunicEnderman|SpecialZombieVillager)))')
# never: boats, fishing, amphibious and drowned/piglin pieces, the config (ours), datagen, compat
DENY = re.compile(r'Boat|Fishing|Angler|Amphibious|Drowned|Piglin|Trident|\.config\.|datagen|compat|package-info')


def species_classes():
    out = []
    for fam, vs in KEEP.items():
        out.append('%s.common.entity.%s._Special%sEntity' % (OLD, fam, FAMILY_SUFFIX[fam]))
        out += ['%s.common.entity.%s.%s%sEntity' % (OLD, fam, v, FAMILY_SUFFIX[fam]) for v in vs]
    return out


def index(root):
    files = {}
    for d, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                p = os.path.join(d, f)
                files[os.path.relpath(p, root)[:-5].replace(os.sep, '.')] = p
    return files


def refs(files, fq):
    src = open(files[fq], encoding='utf8').read()
    pkg = fq.rsplit('.', 1)[0]
    out = set()
    for m in re.finditer(r'import (fathertoast\.specialmobs\.[\w.]+);', src):
        n = m.group(1)
        while n not in files and '.' in n:
            n = n.rsplit('.', 1)[0]
        if n in files:
            out.add(n)
    for w in set(re.findall(r'\b([A-Z]\w+)\b', src)):
        if pkg + '.' + w in files:
            out.add(pkg + '.' + w)
    return out


def allowed(fq):
    if DENY.search(fq):
        return False
    if '.common.entity.' in fq and fq.split('.')[-2] in KEEP:
        return fq in set(species_classes())
    return bool(ALLOW.search(fq))


def closure(files):
    renderers = [fq for fq in files if '.client.' in fq and allowed(fq)]
    todo = [fq for fq in species_classes() if fq in files] + renderers + [OLD + '.common.item.SyringeItem']   # the syringe: named only through SMItems (ours)
    seen, cut = set(), {}
    while todo:
        c = todo.pop()
        if c in seen:
            continue
        seen.add(c)
        for r in refs(files, c):
            if allowed(r):
                todo.append(r)
            else:
                cut.setdefault(r, set()).add(c.rsplit('.', 1)[1])
    return sorted(seen), cut


def newname(fq):
    if fq.startswith(OLD + '.common.'):
        return NEWPKG + fq[len(OLD + '.common'):]
    if fq.startswith(OLD + '.client.'):
        return NEWPKG + '.client' + fq[len(OLD + '.client'):]
    raise SystemExit('no package mapping for ' + fq)


def rewrite(s):
    s = re.sub(r'fathertoast\.specialmobs\.common\.core\.SpecialMobs\b', NEWPKG + '.SpecialMobs', s)
    s = re.sub(r'fathertoast\.specialmobs\.common(?=[.;])', NEWPKG, s)
    s = re.sub(r'fathertoast\.specialmobs\.client(?=[.;])', NEWPKG + '.client', s)
    # Crust's helpers and config: ours (lib/, config/)
    s = re.sub(r'import fathertoast\.crust\.api\.lib\.(\w+);', r'import %s.lib.\1;' % NEWPKG, s)
    s = re.sub(r'import fathertoast\.crust\.api\.config\.common\.field\.(\w+)(\.\w+)?;', r'import %s.lib.Cfg.\1\2;' % NEWPKG, s)
    s = re.sub(r'import fathertoast\.crust\.api\.config\.common\.ConfigManager;', r'import %s.lib.Cfg.ConfigManager;' % NEWPKG, s)
    return s


def post(s):
    """After the remap: what the decompiler wrote that javac will not take back. Idempotent."""
    s = re.sub(r'(instanceof ([\w.<>]+) (\w+)\) \{\n)\s*\2 \3;\n', r'\1', s)
    s = s.replace('.orElse((Object)null)', '.orElse(null)')
    s = re.sub(r'\bList (\w+) = ([\w.()]+)\.getEntitiesOfClass\((\w+)\.class', r'List<\3> \1 = \2.getEntitiesOfClass(\3.class', s)
    s = re.sub(r'new NearestAttackableTargetGoal\(this, (\w+)\.class', r'new NearestAttackableTargetGoal<>(this, \1.class', s)
    # the datagen hooks: loot tables and lang (the lang is in our en_us, loot tables are not shipped: Delve mobs drop the Delve's loot)
    s = re.sub(r'\n   @SpecialMob\.LootTableProvider\n   public static void \w+\(LootTableBuilder loot\) \{\n(?:.*?\n)??   \}\n', '\n', s, flags=re.S)
    s = re.sub(r'\n   @SpecialMob\.LanguageProvider\n   public static String\[\] \w+\(String langKey\) \{\n(?:.*?\n)??   \}\n', '\n', s, flags=re.S)
    s = re.sub(r'\n   protected static void addBaseLoot\(LootTableBuilder loot\) \{\n(?:.*?\n)??   \}\n', '\n', s, flags=re.S)
    s = re.sub(r'import [\w.]+\.(LootTableBuilder|LootEntryItemBuilder|LootHelper|LootPoolBuilder);\n', '', s)
    # natural spawning is cut: the spawn placement hooks and spawn rules; the entity tag hooks (datagen)
    s = re.sub(r'\n   @SpecialMob\.(SpawnPlacementRegistrar|EntityTagProvider)\n   public static [^\n]*\{\n(?:.*?\n)??   \}\n', '\n', s, flags=re.S)
    s = re.sub(r'\n   public static boolean check(Family|Species)SpawnRules\([^\n]*\{\n(?:.*?\n)??   \}\n', '\n', s, flags=re.S)
    s = re.sub(r'import [\w.]+\.NaturalSpawnManager;\n', '', s)
    # zombies: no drowned family, so no conversion types (GROID: they never convert, see _SpecialZombieEntity)
    s = re.sub(r'\n   protected EntityType<\? extends Zombie> getVariantConversionType\(\) \{\n      return \(EntityType\)\w+DrownedEntity\.SPECIES\.entityType\.get\(\);\n   \}\n', '\n', s)
    s = re.sub(r'import [\w.]+\.drowned\.\w+;\n', '', s)
    # Crust's Vulnerability effect: ours
    if 'CrustObjects.Effects;' in s:
        s = s.replace('import fathertoast.crust.api.lib.CrustObjects.Effects;', 'import %s.core.register.SMEffects;' % NEWPKG)
        s = re.sub(r'(?<![\w.])Effects\.VULNERABILITY\b', 'SMEffects.VULNERABILITY', s)
    s = s.replace('import fathertoast.crust.api.config.common.value.RegistryEntryList;', 'import %s.lib.Cfg.RegistryEntryList;' % NEWPKG)
    s = s.replace('@EventBusSubscriber(\n   modid = "specialmobs"\n)', '@EventBusSubscriber(\n   modid = "groidcinematics"\n)')
    # MoveControl.Operation is protected: a subclass may name it, but not import it
    if 'import net.minecraft.world.entity.ai.control.MoveControl.Operation;' in s:
        s = s.replace('import net.minecraft.world.entity.ai.control.MoveControl.Operation;\n', '')
        s = re.sub(r'(?<![\w.])Operation\.', 'MoveControl.Operation.', s)
        if 'import net.minecraft.world.entity.ai.control.MoveControl;' not in s:
            s = s.replace('\nimport ', '\nimport net.minecraft.world.entity.ai.control.MoveControl;\nimport ', 1)
    return s


# ours, or copied once and then reworked by hand (MobFamily, BestiaryInfo, AnnotationHelper): never overwritten
OURS = ('SpecialMobs.java', 'SpecialMobsBoot.java', 'SpecialMobsClient.java', 'SMEntities.java', 'SMItems.java', 'SMBlocks.java', 'SMSounds.java',
        'SMEffects.java', 'MobFamily.java', 'BestiaryInfo.java', 'AnnotationHelper.java')
OURS_DIRS = ('lib', 'config')


def main():
    if '--assets' in sys.argv:
        assets(sys.argv[1])
        return
    files = index(sys.argv[1])
    todo, cut = closure(files)
    if '--list' in sys.argv:
        for c in todo:
            print('  ', c)
        for c, by in sorted(cut.items()):
            print('cut', c, '<-', ' '.join(sorted(by))[:160])
        return
    if '--clean' in sys.argv and os.path.isdir(DEST):
        for d, _, fs in os.walk(DEST):
            rel = os.path.relpath(d, DEST).replace(os.sep, '/').split('/')[0]
            if rel in OURS_DIRS:
                continue
            for f in fs:
                if f not in OURS:
                    os.remove(os.path.join(d, f))
    written = []
    for fq in todo:
        dst = os.path.join(HERE, '..', 'src', 'main', 'java', *newname(fq).split('.')) + '.java'
        if os.path.basename(dst) in OURS:
            continue
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(files[fq], encoding='utf8') as f:
            s = rewrite(f.read())
        with open(dst, 'w', encoding='utf8', newline='\n') as f:
            f.write(s)
        written.append(dst)
    subprocess.run([sys.executable, os.path.join(HERE, 'srg_to_moj.py'), '--apply', DEST], check=True)
    for p in written:
        s = open(p, encoding='utf8').read()
        with open(p, 'w', encoding='utf8', newline='\n') as f:
            f.write(post(s))
    print(len(written), 'files;', len(cut), 'classes named but not copied:')
    for c, by in sorted(cut.items()):
        print('  cut', c.replace('fathertoast.', ''), '<-', ' '.join(sorted(by))[:140])


NL = chr(10)


def under(name):
    return re.sub(r'(?<!^)(?=[A-Z])', '_', name).lower()


def assets(jar):
    """The textures the ported species use (each variant's own, the families' base textures and layers), the imploding creeper's sound, the melting
    ice's blockstate, the syringe's model, the Vulnerability icon, and the English names. Textures and sound files keep the specialmobs namespace;
    what is keyed by one of our ids (the blockstate, the item model, the effect icon, the sound event, the names) is under groidcinematics."""
    import json
    a = os.path.join(jar, 'assets', 'specialmobs')
    sm = os.path.join(RES, 'assets', 'specialmobs')
    gc = os.path.join(RES, 'assets', 'groidcinematics')
    n = 0
    # each kept variant's own textures: textures/entity/<family>/<variant>[_eyes|_overlay|_anim...].png (References.getEntityTexture)
    for fam, vs in KEEP.items():
        folder = under(FAMILY_SUFFIX[fam])
        src = os.path.join(a, 'textures', 'entity', folder)
        names = [under(v) for v in vs]
        for f in sorted(os.listdir(src)):
            stem = f[:-4]
            if f.endswith('.png') and not stem.endswith('_old') and any(stem == nm or stem.startswith(nm + '_') for nm in names):
                copy(os.path.join(src, f), os.path.join(sm, 'textures', 'entity', folder, f))
                n += 1
    # textures the code names by path: the families' base textures, layers (the armored blaze's overlay)
    java = ''
    for d, _, fs in os.walk(DEST):
        for f in fs:
            if f.endswith('.java'):
                java += open(os.path.join(d, f), encoding='utf8').read()
    for p in sorted(set(re.findall(r'(?:modBaseTexture|modEyesTexture|modOverlayTexture|modAnimationTexture|SpecialMobs\.rl)\("(textures/[a-z0-9_/]+\.png)"', java))):
        if os.path.exists(os.path.join(a, p)):
            copy(os.path.join(a, p), os.path.join(sm, p))
            n += 1
        else:
            print('missing texture', p)
    copy(os.path.join(jar, 'LICENSE.txt'), os.path.join(sm, 'LICENSE.txt'))     # GPLv3: the licence ships with the code
    copy(os.path.join(a, 'textures', 'item', 'syringe.png'), os.path.join(sm, 'textures', 'item', 'syringe.png'))
    copy(os.path.join(a, 'textures', 'mob_effect', 'vulnerability.png'), os.path.join(gc, 'textures', 'mob_effect', 'sm_vulnerability.png'))
    print(n + 2, 'textures')
    # the syringe's item model, the melting ice's blockstate (vanilla's frosted ice models)
    os.makedirs(os.path.join(gc, 'models', 'item'), exist_ok=True)
    with open(os.path.join(gc, 'models', 'item', 'sm_syringe.json'), 'w', encoding='utf8', newline=NL) as f:
        json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'specialmobs:item/syringe'}}, f, indent=2)
        f.write(NL)
    # GROID FIX: the original pointed straight at vanilla's frosted ice models, which carry no render type (vanilla makes frosted ice translucent
    # by block), so its melting ice drew opaque. Ours: the same models, translucent.
    os.makedirs(os.path.join(gc, 'models', 'block'), exist_ok=True)
    os.makedirs(os.path.join(gc, 'blockstates'), exist_ok=True)
    variants = {}
    for age in range(4):
        with open(os.path.join(gc, 'models', 'block', 'sm_melting_ice_%d.json' % age), 'w', encoding='utf8', newline=NL) as f:
            json.dump({'parent': 'minecraft:block/frosted_ice_%d' % age, 'render_type': 'minecraft:translucent'}, f, indent=2)
            f.write(NL)
        variants['age=%d' % age] = {'model': 'groidcinematics:block/sm_melting_ice_%d' % age}
    with open(os.path.join(gc, 'blockstates', 'sm_melting_ice.json'), 'w', encoding='utf8', newline=NL) as f:
        json.dump({'variants': variants}, f, indent=2)
        f.write(NL)
    # the sound event: ours, its file theirs
    theirs = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))
    ev = theirs['entity.imploding_creeper.implode']
    for e in ev['sounds']:
        p = (e['name'] if isinstance(e, dict) else e).split(':', 1)[-1]
        copy(os.path.join(a, 'sounds', p + '.ogg'), os.path.join(sm, 'sounds', p + '.ogg'))
    snd_path = os.path.join(gc, 'sounds.json')
    snd = json.load(open(snd_path, encoding='utf8'))
    snd['sm_imploding_creeper_implode'] = {'subtitle': 'subtitles.groidcinematics.sm_imploding_creeper_implode', 'sounds': ev['sounds']}
    with open(snd_path, 'w', encoding='utf8', newline=NL) as f:
        json.dump(snd, f, indent=2, ensure_ascii=False)
        f.write(NL)
    # names: entity.specialmobs.<species> -> entity.groidcinematics.sm_<species>
    lang_theirs = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    lang_path = os.path.join(gc, 'lang', 'en_us.json')
    lang = json.load(open(lang_path, encoding='utf8'))
    for k in [k for k in lang if '.groidcinematics.sm_' in k]:   # ours from an earlier run
        del lang[k]
    for fam, vs in KEEP.items():
        for v in vs:
            sid = (v + FAMILY_SUFFIX[fam]).lower()
            if 'entity.specialmobs.' + sid in lang_theirs:
                lang['entity.groidcinematics.sm_' + sid] = lang_theirs['entity.specialmobs.' + sid]
            else:
                print('no name for', sid)
    for k in ('bug_spit',):
        lang['entity.groidcinematics.sm_' + k] = lang_theirs['entity.specialmobs.' + k]
    lang['item.groidcinematics.sm_syringe'] = lang_theirs['item.specialmobs.syringe']
    lang['block.groidcinematics.sm_melting_ice'] = lang_theirs['block.specialmobs.melting_ice']
    lang['effect.groidcinematics.sm_vulnerability'] = 'Vulnerability'
    # the grab's death messages (the original shipped none: the raw key showed)
    lang['death.attack.groidcinematics.sm_grab'] = '%1$s was grabbed by %2$s'
    lang['death.attack.groidcinematics.sm_grab.player'] = '%1$s was grabbed by %2$s while fighting %3$s'
    lang['subtitles.groidcinematics.sm_imploding_creeper_implode'] = lang_theirs[ev['subtitle']]
    with open(lang_path, 'w', encoding='utf8', newline=NL) as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write(NL)


def copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


if __name__ == '__main__':
    main()
