#!/usr/bin/env python3
"""Brings the six Legendary Bosses (0.12.0-beta, modid legendarybosses, All Rights Reserved; on the owner's instruction for the private pack, docs/THIRD_PARTY.md)
into com.groid.cinematics.added.legend as memory bosses: Herobrine, Notch, Null, Entity 303, Naeus, BlackBone.

The bosses' own moves, their casts and summons, their effects (Bound, Grounded, Erased, Deep Wound, Scorch, Soul Burn), their particles, FX and renderers, and
the Monument's Domains (each boss's arena, docs/delve/MEMORY_HALL.md) come over from the decompile. The mod's framework does NOT (the owner's call,
2026-11-13): AbstractLegendBoss, its config, scaling, showcase/director tools, rituals and offerings, the monument trial, the custom boss bars, the defeat
and BlackBone cutscenes, ActionController. In their place are ours, written by hand (HAND below, never overwritten): entity/boss/LegendBoss (the base:
boss bar, ranged guard, ability clock, turn and lunge), LegendRules (the few switches the moves read, fixed), the Lb* registries and LbBoot, LbNet (the
flight lock's one message), legend/arena/LegendArena (the Monument built for one fight on a memory plot, the trial's awakening, leash and seal, the Domain).

  java -jar forgeflower.jar legendarybosses-0.12.0-beta.jar <out>; unzip <out>/<jar> -d <out>/src
  python tools/port_legendary.py <out>/src [--clean]          (from GroidWorld/)
  python tools/port_legendary.py <unzipped jar> --assets        geo/, animations/, textures/ under lb/, items, block, particles, lang
"""
import json
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from port_m3h import declare, pattern_temps
from port_unnamed import int_bools, copy, dump

OLD, NEW, MID = 'com.doorlegends.legendarybosses', 'com.groid.cinematics.added.legend', 'legendarybosses'
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *NEW.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')

SEEDS = ['HerobrineEntity', 'NotchEntity', 'NullEntity', 'Entity303Entity', 'NaeusEntity', 'BlackBoneEntity',
         'HerobrineGeoRenderer', 'NotchGeoRenderer', 'NullGeoRenderer', 'Entity303GeoRenderer', 'NaeusGeoRenderer', 'BlackBoneGeoRenderer',
         'LegendBossRenderer', 'DreadSkeletonRenderer', 'NaeusGraspRenderer', 'BedrockSkullRenderer', 'MonumentStatueRenderer', 'ThrownScytheRenderer',
         'Entity303MinionRenderer',
         'HerobrineFxParticles', 'HerobrineGhosts', 'NaeusFxParticles', 'CorruptedSkyRenderer', 'NullVoidClient', 'ScorchClient', 'SoulBurnClient',
         'DeepWoundClient', 'EqualityClient', 'DreadBladeHandPose',
         'BoundMobEffect', 'DeepWoundMobEffect', 'ErasedMobEffect', 'GroundedMobEffect', 'ScorchMobEffect', 'SoulBurnMobEffect',
         'DeepWound', 'FlightLockHandler', 'FlightLockPacket', 'LegendHitRules', 'LegendArmorCap', 'ForcedDeath',
         'StormShrineDomain', 'CorruptedServerDomain', 'DeletionDomain', 'GraveyardDomain', 'CreationDomain', 'CrucibleDomain']
# not ported: the framework (replaced by ours, HAND) and what only the mod's progression, showcase, network or cutscenes used
STOP = {'AbstractLegendBoss', 'LBConfig', 'ShowcaseMove', 'CinematicBoss', 'ModNetwork', 'ModItems', 'ModEntityTypes', 'ModEffects', 'ModParticles',
        'ModBlocks', 'ModStructures', 'ModCreativeTabs', 'ShowcaseCommands', 'ShowcaseKit', 'MonumentTrial', 'MonumentTrials', 'MonumentOfferings',
        'MonumentProgress', 'MonumentGuard', 'MonumentStructure', 'MonumentPiece', 'LegendBossBars', 'BossScaling', 'LegendTier', 'BlackBoneCutsceneClient',
        'BossScreenFx', 'DefeatSceneClient', 'MonumentClient', 'BlackBoneCutscenePacket', 'BlackBoneCutsceneSkipPacket', 'MonumentProgressPacket',
        'DefeatScenePacket', 'BossBarLinkPacket', 'BlackBoneCutsceneGuard', 'ActionController', 'AvaritiaCompat', 'CreatorKit', 'LegendVictory',
        'LegacyNames', 'AvaritiaCounterHandler', 'SummoningRitual', 'BlackBoneRitual', 'Entity303Ritual', 'NaeusRitual', 'NotchRitual', 'NullRitual',
        'ShowcaseClient', 'ShowcaseGuideScreen', 'ShowcaseWandScreen', 'DiscordPrompt', 'DiscordPromptScreen', 'LegendSlotClient', 'VoidHaloClient',
        'LegendBossesMod', 'LegendaryBosses', 'ClientSetup', 'MonumentOfferings',
        'HoodCloakLayer', 'VoidHaloLayer', 'LegendSlot', 'LBClientConfig'}
HAND = ('entity/boss/LegendBoss.java', 'entity/boss/ActionController.java', 'config/LegendTier.java', 'LegendRules.java', 'util/AvaritiaCompat.java', 'util/CreatorKit.java',
        'monument/MonumentTrial.java')
OURS = ('LbBoot.java', 'LbEntities.java', 'LbEffects.java', 'LbParticles.java', 'LbBlocks.java', 'LbItems.java', 'LbNet.java', 'LbAnimationSync.java')
REG = {'ModEntityTypes': 'LbEntities', 'ModEffects': 'LbEffects', 'ModParticles': 'LbParticles', 'ModBlocks': 'LbBlocks', 'ModItems': 'LbItems',
       'ModNetwork': 'LbNet', 'LBConfig': 'LegendRules', 'LBClientConfig': 'LegendRules'}


def files(root):
    cls = {}
    for d, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java') and '$' not in f:
                cls[f[:-5]] = os.path.relpath(os.path.join(d, f), root)
    todo, seen = list(SEEDS), set()
    while todo:
        c = todo.pop()
        if c in seen or c not in cls or c in STOP:
            continue
        seen.add(c)
        for n in set(re.findall(r'\b([A-Z]\w+)\b', open(os.path.join(root, cls[c]), encoding='utf8').read())):
            if n in cls and n not in seen:
                todo.append(n)
    return sorted(cls[c] for c in seen)


def rewrite(s):
    s = s.replace(OLD, NEW).replace('modid = "%s"' % MID, 'modid = "groidcinematics"')   # its event subscribers are ours now
    s = re.sub(r'\bAbstractLegendBoss\b', 'LegendBoss', s)
    for a, b in REG.items():
        s = re.sub(r'import %s\.(registry|config|network)\.%s;' % (re.escape(NEW), a), 'import %s.%s;' % (NEW, b), s)
        s = re.sub(r'\b%s\b' % a, b, s)
    s = re.sub(r'new ResourceLocation\("%s", "(textures|geo|animations)/' % MID, r'new ResourceLocation("groidcinematics", "\1/lb/', s)
    s = re.sub(r'new ResourceLocation\("%s", "([\w.]+)"\)' % MID, r'new ResourceLocation("groidcinematics", "lb_\1")', s)
    s = re.sub(r'new ResourceLocation\("%s", (\w+)\)' % MID, r'new ResourceLocation("groidcinematics", "lb_" + \1)', s)
    s = re.sub(r'"%s:(textures|geo|animations)/' % MID, r'"groidcinematics:\1/lb/', s)
    s = re.sub(r'"%s:([\w.]+)"' % MID, r'"groidcinematics:lb_\1"', s)
    return s


FIX = [   # what the cut framework left behind in the moves
    (r'\(!CreatorKit\.ENABLED \|\| !stack\.is\(\(Item\)LbItems\.SHOWCASE_AMULET\.get\(\)\)\)', 'true'),   # the showcase amulet is not ported
    # a statue takes no offerings (a memory is chosen at its shrine in the Memory Hall); it wakes while our arena's fight runs
    (r'\n\s*if \(player instanceof ServerPlayer\) \{\n\s*ServerPlayer serverPlayer = \(ServerPlayer\)player;\n\s*MonumentOfferings\.offer\(this, serverPlayer, player\.getItemInHand\(hand\)\);\n\s*\}\n', '\n'),
    (r'MonumentTrials\.isRunning\(this\)', 'com.groid.cinematics.added.legend.arena.LegendArena.running(this)'),
    (r' && MonumentTrials\.at\(level, center\) == null', ''),                                     # BlackBone's pit: dug when our arena builds the Monument
    (r'\n   @SubscribeEvent\n   public static void onRightClickBlock\(PlayerInteractEvent\.RightClickBlock event\) \{.*?\n   \}\n(?=\n   private BlackBonePit)', '', re.S),
    (r'import [\w.]+\.Monument(Offerings|Trials);\n', ''),
    # the bosses' showcase lists (the mod's creator tools)
    (r'\n   private static final List<ShowcaseMove> SHOWCASE_MOVES = [^;]*;', ''),
    (r'\n   public List<ShowcaseMove> showcaseMoves\(\) \{\n[^}]*\}\n', '\n'),
    (r'import [\w.]+\.ShowcaseMove;\n', ''),
    # BlackBone's surfacing cutscene (LegendRules.BLACKBONE_CUTSCENE is off: introLead stays 0)
    (r'\n\s*LbNet\.sendTo\(player, new BlackBoneCutscenePacket\([^;]*;', ''),
    (r'\n\s*BlackBoneCutsceneGuard\.(watch|release)\([^;]*;', ''),
    (r'import [\w.]+\.BlackBoneCutscene(Packet|Guard);\n', ''),
    (r', CinematicBoss \{', ' {'), (r'import [\w.]+\.CinematicBoss;\n', ''),                                 # the mod's cutscene camera hook
    (r'\n\s*BossScaling\.applyDamage\([^;]*;', ''), (r'import [\w.]+\.(BossScaling);\n', ''),         # minions: the config's scaling
    (r'ShowcaseKit\.isProtected\(player\)', 'false'), (r'import [\w.]+\.ShowcaseKit;\n', ''),
    (r'MonumentClient\.isRestored\(legend\)', 'false'), (r'import [\w.]+\.MonumentClient;\n', ''),    # statues stay stone (no restoration progress)
    (r'for\(([\w.]+) (\w+) : new ArrayList\((this\.\w+)\)\)', r'for(\1 \2 : new ArrayList<\1>(\3))'),
    (r'(?<=\n)(\s+)launcher = step\.equals', r'\1boolean launcher = step.equals'),                        # Notch: a declaration the decompiler dropped
    (r'private static void restore\(ServerPlayer', 'public static void restore(ServerPlayer'),          # NullStash: our arena gives the stash back when a fight ends
    (r'\.m_129783_\(\)', '.overworld()'), (r'\.m_129921_\(\)', '.getTickCount()'),
    (r'catch \(LinkageError \| ReflectiveOperationException var5\)', 'catch (LinkageError | ReflectiveOperationException e5)'),
    (r'catch \(RuntimeException \| ReflectiveOperationException var4\)', 'catch (RuntimeException | ReflectiveOperationException e4)'),
    (r'new Entity303GeoRenderer\(context', 'new Entity303GeoRenderer<>(context'),
    (r'for\(([\w.]+) (\w+) : new ArrayList\(', r'for(\1 \2 : new ArrayList<\1>('),
    # Herobrine's shard: two switch cases share one scope in the decompile and both declare `previous`
    (r'(case 1:\n\s*)Vec3 previous = this\.pos;(.*?HerobrineFx\.streak\(level, )previous(, this\.pos, this\.owner\.getPhase\(\)\.ordinal\(\), 0\.22F, 10\);)',
     lambda m: m.group(1) + 'Vec3 previous1 = this.pos;' + re.sub(r'\bprevious\b', 'previous1', m.group(2)) + 'previous1' + m.group(3), re.S),
    # BlackBone's crater: the decompile reassigns a parameter a lambda reads
    (r'(\n\s*)floor = settle\(level, floor\);(.*?)(?=\n   public static)',
     lambda m: m.group(1) + 'BlockPos settled = settle(level, floor);' + re.sub(r'(?<![.\w])floor\b', 'settled', m.group(2)), re.S),
]


def bool_slots(s):
    """FernFlower types a boolean result slot as int (`int var10000; ... var10000 = this.tickSlashCombo(...); ... boolean done = var10000;`)."""
    lines = s.split('\n')
    for i, l in enumerate(lines):
        m = re.match(r'(\s*)int (var\d+);$', l)
        if not m:
            continue
        for j in range(i + 1, min(len(lines), i + 200)):
            if re.search(r'\b\w+ %s;$' % m.group(2), lines[j]):
                break
            if re.search(r'boolean \w+ = %s;' % m.group(2), lines[j]):
                lines[i] = '%sboolean %s;' % (m.group(1), m.group(2))
                break
    return '\n'.join(lines)


def post(s):
    for f in FIX:
        s = re.sub(f[0], f[1], s, flags=f[2] if len(f) > 2 else 0)
    s = pattern_temps(s)
    s = declare(s)
    s = re.sub(r'(record \w+\([^)]*\) \{)\n\s*\w+ var\d+;   // GROID[^\n]*', r'\1', s)   # declare() reached into a record's body
    for v in set(re.findall(r'catch \(\w+ (var\d+)\)', s)):
        s = re.sub(r'\n\s*\w+ %s;   // GROID[^\n]*' % v, '', s)
    s = int_bools(s)
    s = bool_slots(s)
    s = s.replace('.orElse((Object)null)', '.orElse(null)')
    s = s.replace('.m_129892_()', '.getCommands()').replace('.m_129785_()', '.getAllLevels()').replace('.m_129889_()', '.getAdvancements()')
    return s


def assets(jar):
    a = os.path.join(jar, 'assets', MID)
    ours = os.path.join(RES, 'assets', 'groidcinematics')
    for kind in ('geo', 'animations'):
        for f in os.listdir(os.path.join(a, kind)):
            copy(os.path.join(a, kind, f), os.path.join(ours, kind, 'lb', f))
    for sub in ('entity', 'fx', 'environment', 'models/armor', 'gui/bossbar'):
        src = os.path.join(a, 'textures', sub)
        if not os.path.isdir(src):
            continue
        for d, _, fs in os.walk(src):
            for f in fs:
                rel = os.path.relpath(os.path.join(d, f), os.path.join(a, 'textures'))
                copy(os.path.join(d, f), os.path.join(ours, 'textures', 'lb', rel))
    copy(os.path.join(a, 'textures', 'gui', 'deep_wound_heart.png'), os.path.join(ours, 'textures', 'lb', 'gui', 'deep_wound_heart.png'))
    for f in os.listdir(os.path.join(a, 'textures', 'mob_effect')):          # effect icons: <id>.png -> lb_<id>.png
        copy(os.path.join(a, 'textures', 'mob_effect', f), os.path.join(ours, 'textures', 'mob_effect', 'lb_' + f))
    # the weapons the bosses hold (display only: LbItems), their item models and textures
    items = [i[3:] for i in re.findall(r'register\("(lb_[a-z0-9_]+)"', open(os.path.join(DEST, 'LbItems.java'), encoding='utf8').read())]
    seen_tex = set()
    def model(name, out):
        md = json.load(open(os.path.join(a, 'models', name + '.json'), encoding='utf8'))
        raw = json.dumps(md)
        for t in set(re.findall(r'"%s:((?:item|block|entity)/[a-z0-9_/]+)"' % MID, raw)):
            if t.startswith(('item/', 'block/')) and os.path.exists(os.path.join(a, 'models', t + '.json')) and t not in seen_tex:
                seen_tex.add(t)
                model(t, t.split('/', 1)[0] + '/lb_' + t.split('/', 1)[1])
            for ext in ('.png', '.png.mcmeta'):
                p = os.path.join(a, 'textures', t + ext)
                if os.path.exists(p):
                    copy(p, os.path.join(ours, 'textures', t.split('/', 1)[0], 'lb', t.split('/', 1)[1] + ext))
        raw = re.sub(r'"%s:((?:item|block)/)([a-z0-9_/]+)"' % MID,
                     lambda m: '"groidcinematics:%s%s"' % (m.group(1), ('lb/' if os.path.exists(os.path.join(a, 'textures', m.group(1) + m.group(2) + '.png')) and not os.path.exists(os.path.join(a, 'models', m.group(1) + m.group(2) + '.json')) else 'lb_') + m.group(2)), raw)
        dump(json.loads(raw), os.path.join(ours, 'models', out + '.json'))
    for i in items:
        model('item/' + i, 'item/lb_' + i)
    # the molten floor block
    bs = open(os.path.join(a, 'blockstates', 'molten_floor.json'), encoding='utf8').read()
    for m in set(re.findall(r'"%s:block/([a-z0-9_]+)"' % MID, bs)):
        model('block/' + m, 'block/lb_' + m)
    dump(json.loads(re.sub(r'"%s:block/([a-z0-9_]+)"' % MID, r'"groidcinematics:block/lb_\1"', bs)), os.path.join(ours, 'blockstates', 'lb_molten_floor.json'))
    # particles: herobrine_fx, naeus_fx
    for pn in ('herobrine_fx', 'naeus_fx'):
        p = os.path.join(a, 'particles', pn + '.json')
        if os.path.exists(p):
            d = json.load(open(p, encoding='utf8'))
            d['textures'] = [t.replace(MID + ':', 'groidcinematics:lb/') for t in d.get('textures', [])]
            for t in d['textures']:
                n = t.split(':lb/', 1)[1]
                for ext in ('.png', '.png.mcmeta'):
                    q = os.path.join(a, 'textures', 'particle', n + ext)
                    if os.path.exists(q):
                        copy(q, os.path.join(ours, 'textures', 'particle', 'lb', n + ext))
            dump(d, os.path.join(ours, 'particles', 'lb_' + pn + '.json'))
    # lang: entity and effect names under our ids, every message key the moves and domains use as it is
    tl = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    lp = os.path.join(ours, 'lang', 'en_us.json')
    lang = json.load(open(lp, encoding='utf8'))
    java = ''
    for d, _, fs in os.walk(DEST):
        for f in fs:
            java += open(os.path.join(d, f), encoding='utf8').read()
    for k, v in tl.items():
        if k.startswith('entity.%s.' % MID):
            lang['entity.groidcinematics.lb_' + k.split('.', 2)[2]] = v
        elif k.startswith('effect.%s.' % MID):
            lang['effect.groidcinematics.lb_' + k.split('.', 2)[2]] = v
        elif k.startswith('item.%s.' % MID) and ('"%s"' % k.split('.', 2)[2]) in java:
            lang['item.groidcinematics.lb_' + k.split('.', 2)[2]] = v
        elif k.startswith('death.attack.'):
            lang[k.replace('death.attack.', 'death.attack.groidcinematics.lb_')] = v
        elif '.%s.' % MID in k or k.startswith(MID):
            lang[k] = v                                     # message.legendarybosses.* : the moves' own lines, keys unchanged
    dump(lang, lp)
    # damage types
    dt = os.path.join(jar, 'data', MID, 'damage_type')
    if os.path.isdir(dt):
        for f in os.listdir(dt):
            d = json.load(open(os.path.join(dt, f), encoding='utf8'))
            d['message_id'] = 'groidcinematics.lb_' + d['message_id']
            dump(d, os.path.join(RES, 'data', 'groidcinematics', 'damage_type', 'lb_' + f))
    print('assets copied')


def main():
    if '--assets' in sys.argv:
        assets(sys.argv[1])
        return
    root = os.path.join(sys.argv[1], *OLD.split('.'))
    if '--clean' in sys.argv and os.path.isdir(DEST):
        for d, _, fs in os.walk(DEST):
            for f in fs:
                rel = os.path.relpath(os.path.join(d, f), DEST)
                if rel not in HAND and f not in OURS and not rel.startswith('arena' + os.sep):
                    os.remove(os.path.join(d, f))
    todo = [r for r in files(root) if r not in HAND]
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
