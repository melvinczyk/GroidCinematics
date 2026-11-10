#!/usr/bin/env python3
"""Copies Antarchy's Beast picks (antarchy-forge-1.20.1-2.4.0.jar, by CraisinLord, with permission) into com.groid.cinematics.added.antarchy: Basilisk,
Hercules Beetle, King, Queen, Kraken, Manticore, Mantis, Nightmare, Spit Bug, Springbug, Stratoshark, Emperor Scorpion, with their own AI, projectiles,
summons, renderers and models; and the pieces of its library Anthology (same author) they stand on: multipart hitboxes, beams, camera shake.

  java -jar forgeflower.jar classes.jar <out>   (classes.jar: the com/ trees of the Antarchy and Anthology jars together)
  python tools/port_antarchy.py <out> [--clean]            (from GroidWorld/; <out> holds com/craisinlord/...)
  python tools/port_antarchy.py <unzipped antarchy jar> --assets    geo, animations, textures under antarchy/, sounds antarchy_<event>, lang

Package: com.craisinlord.antarchy.content -> added.antarchy, com.craisinlord.antarchy.config -> added.antarchy.config, com.craisinlord.anthology -> added.antarchy.lib.
Ids: entities, sounds, damage types, tags move to groidcinematics:antarchy_<name>; geo/animations/textures to <kind>/antarchy/.
Not copied, ours instead (in added/antarchy, kept by --clean): the registries (AntarchyObjects, AntarchySoundEvents, effect/AntarchyEffects), the network, the stand-ins
for what is cut (GlimmerEchoes: no glimmer variants; GravityApi: always down; ThoraxisUndersideManager; the time dilation: AntarchyTime, a slowing field).
Then fixed by hand where it does not compile (marked GROID).
"""
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

NEWPKG = 'com.groid.cinematics.added.antarchy'
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *NEWPKG.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')

PKGS = [('com.craisinlord.antarchy.content', NEWPKG), ('com.craisinlord.antarchy.config', NEWPKG + '.config'),
        ('com.craisinlord.antarchy.compat.geckolib', NEWPKG + '.compat'), ('com.craisinlord.anthology.forge.multipart', NEWPKG + '.lib.multipart'), ('com.craisinlord.anthology', NEWPKG + '.lib')]

SEEDS = ['MultipartPartEntity', 'AntarchyTags', 'BasiliskEntity', 'HerculesBeetleEntity', 'KingEntity', 'QueenEntity', 'KrakenEntity', 'ManticoreEntity', 'MantisEntity', 'NightmareEntity',
         'SpitBugEntity', 'SpringbugEntity', 'StratosharkEntity', 'EmperorScorpionEntity']
# what the seeds may pull in (anything else they name is ours or cut)
ALLOW = re.compile(r'antarchy\.content\.entity\.(royal|kraken|nightmare|stratoshark|basilisk)\.|antarchy\.content\.entity\.(Hercules|Manticore|Mantis|SpitBug|'
                   r'Springbug|EmperorScorpion|Scorpion|OctopusBomb|MissileSquid|NearestFirstTargetGoal|BlockSuction|CavarynBurrowing|ConfiguredMobSpawnUtil)|'
                   r'antarchy\.content\.entity\.portal\.DimensionalTear|antarchy\.content\.(boss|damage)\.|antarchy\.content\.effect\.RoyalEffect|'
                   r'antarchy\.config\.AntarchySettings|antarchy\.content\.AntarchyTags$|antarchy\.compat\.geckolib\.AutoPlaying|'
                   r'client\.(model|renderer)\.(Basilisk|Hercules|King|Queen|Kraken|Manticore|Mantis|Nightmare|SpitBug|Springbug|Stratoshark|EmperorScorpion|'
                   r'Royal|Tentacle|OctopusBomb|MissileSquid|Scorpion|DimensionalTear)|'
                   r'anthology\.(multipart|beam|shake)\.|anthology\.forge\.multipart\.MultipartPartEntity|anthology\.gravity\.(GravityDirection|GravityRotationUtil|GravityTransition)')
# cut: the mounts and the Prince/Princess (not picked), the royal egg, the Assailant's black hole (an item's), the Alpha Mantis (not picked)
# and the items' pieces: Kraken's Grasp (a trident), the Manticore wings (a chestplate layer)
DENY = re.compile(r'RoyalIndicator|RoyalMount|PrinceEntity|PrincessEntity|RoyalAssailant|AlphaMantis|RoyalLootDropGlow|KrakensGrasp|ManticoreWings')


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
    for m in re.finditer(r'import (com\.craisinlord\.[\w.]+);', src):
        n = m.group(1)
        while n not in files and '.' in n:
            n = n.rsplit('.', 1)[0]
        if n in files:
            out.add(n)
    for w in set(re.findall(r'\b([A-Z]\w+)\b', src)):
        if pkg + '.' + w in files:
            out.add(pkg + '.' + w)
    return out


def closure(files):
    renderers = [fq for fq in files if re.search(r'client\.(model|renderer|game)\.\w+$', fq) and ALLOW.search(fq) and not DENY.search(fq)]
    todo = [fq for fq in files if fq.rsplit('.', 1)[1] in SEEDS] + renderers
    seen, cut = set(), {}
    while todo:
        c = todo.pop()
        if c in seen:
            continue
        seen.add(c)
        for r in refs(files, c):
            if ALLOW.search(r) and not DENY.search(r):
                todo.append(r)
            else:
                cut.setdefault(r, set()).add(c.rsplit('.', 1)[1])
    return sorted(seen), cut


def newname(fq):
    for old, new in PKGS:
        if fq.startswith(old + '.'):
            return new + fq[len(old):]
    raise SystemExit('no package mapping for ' + fq)


def rewrite(s):
    s = s.replace('com.craisinlord.antarchy.content.AntarchyObjects', NEWPKG + '.AntarchyObjects')
    for old, new in PKGS:
        s = re.sub(re.escape(old) + r'(?=[.;])', new, s)
    s = s.replace('com.craisinlord.antarchy.Antarchy;', NEWPKG + '.AntarchyPort;')
    # assets under <kind>/antarchy/, every other id antarchy_<name>
    s = re.sub(r'new ResourceLocation\("antarchy", "(geo|animations|textures|shaders)/', r'new ResourceLocation("groidcinematics", "\1/antarchy/', s)
    s = s.replace('new ResourceLocation("antarchy", ', 'AntarchyPort.id(')
    s = re.sub(r'"antarchy:(geo|animations|textures)/', r'"groidcinematics:\1/antarchy/', s)
    s = re.sub(r'"antarchy:([a-z0-9_./]+)"', r'"groidcinematics:antarchy_\1"', s)
    if 'AntarchyPort.' in s and 'import %s.AntarchyPort;' % NEWPKG not in s and not s.startswith('package %s;' % NEWPKG):
        s = re.sub(r'\n(import )', r'\nimport %s.AntarchyPort;\n\1' % NEWPKG, s, count=1)
    return s


def post(s):
    """After the remap: what the decompiler wrote that javac will not take back. Idempotent."""
    # "if (x instanceof T v) {" followed by a bare "T v;" (the pattern variable declared twice)
    s = re.sub(r'(instanceof ([\w.<>]+) (\w+)\) \{\n)\s*\2 \3;\n', r'\1', s)
    s = s.replace('.orElse((Object)null)', '.orElse(null)')
    # raw lists of a typed search
    s = re.sub(r'\bList (\w+) = ([\w.()]+)\.getEntitiesOfClass\((\w+)\.class', r'List<\3> \1 = \2.getEntitiesOfClass(\3.class', s)
    s = re.sub(r'new NearestAttackableTargetGoal\(this, (\w+)\.class', r'new NearestAttackableTargetGoal<>(this, \1.class', s)
    # MoveControl.Operation is protected: a subclass may name it, but not import it
    if 'import net.minecraft.world.entity.ai.control.MoveControl.Operation;' in s:
        s = s.replace('import net.minecraft.world.entity.ai.control.MoveControl.Operation;\n', '')
        s = re.sub(r'(?<![\w.])Operation\.', 'MoveControl.Operation.', s)
        if 'import net.minecraft.world.entity.ai.control.MoveControl;' not in s:
            s = s.replace('\nimport ', '\nimport net.minecraft.world.entity.ai.control.MoveControl;\nimport ', 1)
    return s


def renames(errors):
    """javac's "variable v is already defined" at a line: the decompiler named a temporary (the level an instanceof tests, mostly) like a later local.
    The earlier declaration of v, up to that line, becomes v$t."""
    import collections
    by = collections.defaultdict(list)
    for line in open(errors, encoding='utf8'):
        m = re.match(r'(.+\.java):(\d+): error: variable (\w+) is already defined', line.strip())
        if m:
            by[m.group(1)].append((int(m.group(2)), m.group(3)))
    for path, hits in by.items():
        lines = open(path, encoding='utf8').read().split('\n')
        for ln, v in sorted(hits, reverse=True):
            i = ln - 1
            decl = re.compile(r'(^\s*(final )?[\w.<>\[\]?, ]+ %s( = |;)|instanceof [\w.<>]+ %s\))' % (v, v))
            j = next((k for k in range(i - 1, max(-1, i - 400), -1) if decl.search(lines[k])), None)
            if j is None:
                print('no earlier declaration', path, ln, v)
                continue
            for k in range(j, i):
                lines[k] = re.sub(r'(?<![\w.$])%s(?![\w$])' % v, v + '$t', lines[k])
        with open(path, 'w', encoding='utf8', newline='\n') as f:
            f.write('\n'.join(lines))
        print(len(hits), 'renamed in', os.path.basename(path))


OURS = ('AntarchyPort.java', 'AntarchyObjects.java', 'AntarchySoundEvents.java',
        'AntarchyBoot.java', 'AntarchyClient.java', 'GlimmerEchoes.java', 'GlimmerEcho.java', 'GlimmerSite.java', 'GravityApi.java',
        'ThoraxisUndersideManager.java', 'GlimmerEchoRendering.java', 'GravityHooks.java', 'TimeDilationApi.java', 'TimeDilationAnchor.java',
        'TimeDilationEntityAccess.java', 'TimeDilationFieldEntity.java', 'AntarchyEffects.java', 'GoopedEffectHooks.java', 'RoyalEffectHooks.java',
        'RoyalEffectEligibility.java', 'DreadMobEffect.java', 'GoopedMobEffect.java', 'ParalyzedMobEffect.java', 'RoyalVitalityPenaltyEffect.java',
        'AntarchyNetwork.java', 'KingJudgmentFlashPayload.java', 'HerculesBeetleImpactShakePayload.java', 'AntarchyClientState.java')


def main():
    if '--assets' in sys.argv:
        assets(sys.argv[1])
        return
    if '--renames' in sys.argv:          # <javac errors file>: the decompiler's clashing locals
        renames(sys.argv[1])
        return
    if '--post' in sys.argv:             # post() over the ported files as they are
        for d, _, fs in os.walk(DEST):
            for f in fs:
                if f.endswith('.java') and f not in OURS:
                    p = os.path.join(d, f)
                    s = open(p, encoding='utf8').read()
                    t = post(s)
                    if t != s:
                        with open(p, 'w', encoding='utf8', newline='\n') as o:
                            o.write(t)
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
            for f in fs:
                if f not in OURS and '/ours/' not in os.path.join(d, f).replace(os.sep, '/'):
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
        print('  cut', c.replace('com.craisinlord.', ''), '<-', ' '.join(sorted(by))[:140])


def copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


# assets the code names at run time (RoyalBossModel: geo/animations/textures by geoName(); RoyalElementalProjectileModel: fire or ice ball)
RUNTIME = {'geo': {'king.geo.json', 'queen.geo.json', 'fire_ball.geo.json', 'ice_ball.geo.json'},
           'animations': {'king.animation.json', 'queen.animation.json', 'fire_ball.animation.json', 'ice_ball.animation.json'},
           'textures': {'entity/king', 'entity/queen'}}


def assets(jar):
    """Every geo, animation and texture the ported Java names, the sound events AntarchySoundEvents registers, names and subtitles."""
    import json
    a = os.path.join(jar, 'assets', 'antarchy')
    ours = os.path.join(RES, 'assets', 'groidcinematics')
    java = ''
    for d, _, fs in os.walk(DEST):
        for f in fs:
            if f.endswith('.java'):
                java += open(os.path.join(d, f), encoding='utf8').read()
    n = 0
    keyed = set()
    for kind in ('geo', 'animations', 'textures'):
        names = set(re.findall(r'"%s/antarchy/([a-z0-9_/.]+)"' % kind, java)) | set(re.findall(r'"groidcinematics:%s/antarchy/([a-z0-9_/.]+)"' % kind, java))
        names |= RUNTIME.get(kind, set())     # names the code builds at run time
        for nm in sorted(names):
            src = os.path.join(a, kind, nm)
            if os.path.isdir(src) and nm not in RUNTIME.get(kind, ()):
                continue                         # a folder named as a prefix ("textures/antarchy/entity/" + name): only the RUNTIME ones
            if os.path.isdir(src):
                for d, _, fs in os.walk(src):
                    for f in fs:
                        rel = os.path.relpath(os.path.join(d, f), os.path.join(a, kind))
                        copy(os.path.join(d, f), os.path.join(ours, kind, 'antarchy', rel))
                        n += 1
            elif os.path.exists(src):
                copy(src, os.path.join(ours, kind, 'antarchy', nm))
                if kind == 'animations':        # sound keyframes name antarchy:<event>
                    dst = os.path.join(ours, kind, 'antarchy', nm)
                    t = open(dst, encoding='utf8').read()
                    keyed.update(re.findall(r'"antarchy:([a-z0-9_.]+)\|', t))
                    with open(dst, 'w', encoding='utf8', newline='\n') as f:
                        f.write(re.sub(r'"antarchy:([a-z0-9_.]+)', r'"groidcinematics:antarchy_\1', t))
                n += 1
            else:
                print('missing', kind, nm)
    print(n, 'model, animation and texture files')
    # sounds: the events AntarchySoundEvents lists (ours: only the ported mobs')
    reg = open(os.path.join(DEST, 'AntarchySoundEvents.java'), encoding='utf8').read()
    ids = re.findall(r'register\("([a-z0-9_.]+)"\)', reg)
    theirs = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))
    path = os.path.join(ours, 'sounds.json')
    snd = json.load(open(path, encoding='utf8'))
    for k in [k for k in snd if k.startswith('antarchy_')]:
        del snd[k]
    lang_theirs = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    lang_path = os.path.join(ours, 'lang', 'en_us.json')
    lang = json.load(open(lang_path, encoding='utf8'))
    for k in [k for k in lang if '.antarchy_' in k or k.startswith('antarchy.')]:
        del lang[k]
    for i in sorted(keyed - set(ids)):
        print('sound keyframe event not registered in AntarchySoundEvents:', i)
    for i in ids:
        if i not in theirs:
            print('no sound event', i)
            continue
        out = []
        for e in theirs[i]['sounds']:
            e = dict(e) if isinstance(e, dict) else {'name': e}
            if e.get('type') == 'event':
                continue
            if ':' not in e['name'] or e['name'].startswith('minecraft:'):
                out.append(e)            # a vanilla sound
                continue
            p = e['name'].split(':', 1)[-1]
            copy(os.path.join(a, 'sounds', p + '.ogg'), os.path.join(ours, 'sounds', 'antarchy', p + '.ogg'))
            e['name'] = 'groidcinematics:antarchy/' + p
            out.append(e)
        ev = dict(theirs[i], sounds=out)
        if 'subtitle' in ev:
            key = ev['subtitle'].replace('subtitles.antarchy.', 'subtitles.groidcinematics.antarchy_')
            if ev['subtitle'] in lang_theirs:
                lang[key] = lang_theirs[ev['subtitle']]
            ev['subtitle'] = key
        snd['antarchy_' + i] = ev
    with open(path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(snd, f, indent=2, ensure_ascii=False)
        f.write('\n')
    ents = re.findall(r'(?:mob|misc|royal)\("([a-z0-9_]+)"', open(os.path.join(DEST, 'AntarchyObjects.java'), encoding='utf8').read())
    for e in ents:
        if 'entity.antarchy.' + e in lang_theirs:
            lang['entity.groidcinematics.antarchy_' + e] = lang_theirs['entity.antarchy.' + e]
    for k, v in lang_theirs.items():
        if k.startswith(('decree.antarchy.', 'boss.antarchy.')) or k.startswith('death.attack.antarchy.'):
            lang[k.replace('.antarchy.', '.groidcinematics.antarchy_') if k.startswith('death.') else k.replace('.antarchy.', '.groidcinematics.antarchy.')] = v
    # damage types the ported code names, and death messages
    data = os.path.join(jar, 'data', 'antarchy')
    out = os.path.join(RES, 'data', 'groidcinematics')
    for i in sorted(set(re.findall(r'AntarchyPort\.id\("([a-z0-9_]+)"\)', java))):
        dt = os.path.join(data, 'damage_type', i + '.json')
        if os.path.exists(dt):
            d = json.load(open(dt, encoding='utf8'))
            mid = d['message_id']
            d['message_id'] = 'groidcinematics.antarchy_' + i
            os.makedirs(os.path.join(out, 'damage_type'), exist_ok=True)
            json.dump(d, open(os.path.join(out, 'damage_type', 'antarchy_' + i + '.json'), 'w'), indent=2)
            for suf in ('', '.item', '.player'):
                if 'death.attack.' + mid + suf in lang_theirs:
                    lang['death.attack.groidcinematics.antarchy_' + i + suf] = lang_theirs['death.attack.' + mid + suf]
    # tags: those AntarchyTags names that the ported code uses; values to ours, unported ids dropped
    tags = open(os.path.join(DEST, 'AntarchyTags.java'), encoding='utf8').read()
    reg = {'Biomes': 'worldgen/biome', 'Blocks': 'blocks', 'Items': 'items', 'Entities': 'entity_types', 'DamageType': 'damage_type'}
    have = set(re.findall(r'register\("antarchy_([a-z0-9_]+)"', open(os.path.join(DEST, 'AntarchyObjects.java'), encoding='utf8').read()))
    for cls, folder in reg.items():
        m = re.search(r'class %s \{(.*?)\n   \}' % cls, tags, re.S)
        if not m:
            continue
        for field, tag in re.findall(r'TagKey<[^>]*>+ (\w+) = TagKey\.create\([\w.]+, AntarchyTags\.id\("([a-z0-9_/]+)"\)\)', m.group(1)):
            if not re.search(r'AntarchyTags\.%s\.%s\b' % (cls, field), java):
                continue
            src = os.path.join(data, 'tags', folder, tag + '.json')
            if not os.path.exists(src):
                print('no tag file', folder, tag)
                continue
            d = json.load(open(src, encoding='utf8'))
            vals = []
            for v in d['values']:
                vid = v['id'] if isinstance(v, dict) else v
                if vid.startswith('#antarchy:'):
                    vids = '#groidcinematics:antarchy_' + vid[10:]
                elif vid.startswith('antarchy:'):
                    if folder == 'entity_types' and vid[9:] in have:
                        vids = 'groidcinematics:antarchy_' + vid[9:]
                    else:
                        continue
                else:
                    vids = vid
                vals.append({'id': vids, 'required': False} if not vids.startswith('#') or True else vids)
            os.makedirs(os.path.join(out, 'tags', folder), exist_ok=True)
            json.dump({'replace': False, 'values': vals}, open(os.path.join(out, 'tags', folder, 'antarchy_' + tag + '.json'), 'w'), indent=2)
            n += 1
    with open(lang_path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')
    print(len(ids), 'sound events')


if __name__ == '__main__':
    main()
