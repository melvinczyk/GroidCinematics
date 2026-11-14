#!/usr/bin/env python3
"""Ports Warden Reborn's Abyssal Warden (wardenreborn 2.0.1 by jastkub, MIT, Forge 1.20.1, GeckoLib) into com.groid.cinematics.added.warden: the boss,
its Sculk Spawn and Shrieker Totems, its spikes, waves, hands, souls and leap marks, the Sculk Daze, its screen shake and its boss bar.

  java -jar forgeflower.jar wardenreborn-2.0.1.jar <out>; unzip it into <out>/src; python tools/srg_to_moj.py --apply <out>/src
  python tools/port_warden.py <out>/src [--clean]          code
  python tools/port_warden.py <unzipped jar> --assets      geo, animations, textures (entity/wr/...), sounds wr.<event>, particle, loot

Ids: entities, effect, particle groidcinematics:wr_<name>; sounds groidcinematics:wr.<event>; resources one folder deeper (geo/entity/wr/x.geo.json, so
DefaultedEntityGeoModel("groidcinematics", "wr/x") finds them).
Not copied: the mod class, its item (the Abyssal Talon: loot is the boss's echo shards and the Hall's table), the Forge config (WRConfig is ours: fixed
values), the Ancient City replacement of the vanilla Warden and its cooldowns (a memory boss is never in the world), Yazz's Dungeons compat, the boss music.
Cut in the copied code (GROID): the three action-bar lines (no text tells the player what to do: the Echo's pulse and the grip read by themselves).
"""
import json, os, re, shutil, sys

HERE = os.path.dirname(os.path.abspath(__file__))
OLD, NEW = 'com.jastkub.wardenreborn', 'com.groid.cinematics.added.warden'
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', *NEW.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
G = 'groidcinematics'
SKIP = {'WardenReborn.java', 'WRConfig.java', 'registry/WRItems.java', 'item/AbyssalTalonItem.java', 'event/CommonEvents.java', 'event/AncientCityData.java',
        'compat/YazzCompat.java', 'client/BossMusicInstance.java'}
OURS = {'WRConfig.java', 'WardenBoot.java', 'WardenCommands.java'}   # by hand, kept by --clean
NOTEXT = (r'\n\s*p\.displayClientMessage\(Component\.translatable\("message\.wardenreborn\.\w+"\), true\);', '')
SUBSCRIBER = (r'(?s)@EventBusSubscriber\(.*?\)\n', '')   # registered by WardenBoot instead, so nothing of it loads without GeckoLib
PATCH = {   # (regex, replacement) per copied file; every one must hit
    'registry/WREntities.java': [(r'register\("(\w+)"', r'register("wr_\1"'), (r'\.build\("(\w+)"\)', r'.build("wr_\1")'), (r'\.build\(name\)', '.build("wr_" + name)'),
                                 (r'ENTITY_TYPES\.register\(name,', 'ENTITY_TYPES.register("wr_" + name,')],
    'registry/WREffects.java': [(r'register\("(\w+)"', r'register("wr_\1"')],
    'registry/WRParticles.java': [(r'register\("(\w+)"', r'register("wr_\1"')],
    'registry/WRSounds.java': [(r'SOUND_EVENTS\.register\(name, \(\) -> SoundEvent\.createVariableRangeEvent\(new ResourceLocation\("wardenreborn", name\)\)\)',
                                'SOUND_EVENTS.register("wr." + name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("%s", "wr." + name)))' % G),
                               (r'\n\s*public static final RegistryObject<SoundEvent> BOSS_MUSIC = register\("music\.abyssal_warden"\);', '')],
    'client/render/FxRenderer.java': [(r'new ResourceLocation\("wardenreborn", name\)', 'new ResourceLocation("%s", "wr/" + name)' % G)],
    'entity/AbyssalWarden.java': [NOTEXT,   # the three action-bar lines
                                  (r'import [\w.]+\.(?:compat\.YazzCompat|event\.AncientCityData);\n', ''),
                                  (r'(?s)\n\s*Level proxy = this\.level\(\);\n\s*if \(proxy instanceof ServerLevel server\) \{\n\s*AncientCityData data.*?\n      \}\n', '\n')],
    'client/ClientFightEffects.java': [(r'\n\s*private static BossMusicInstance music;', ''), (r'\n\s*music = null;', ''),
                                       (r'(?s)\n\s*if \(nearbyBoss != null && WRConfig\.enableBossMusic\.get\(\)\) \{.*?\n      \}\n', '\n'), SUBSCRIBER,
                                       (r'\.orElse\(\(Object\)null\)', '.orElse(null)')],
    # FernFlower's clashing names (a pattern variable named like a later local), fixed here so a re-port compiles
    'entity/AbyssalWarden.java#2': [(r'Level ground = this\.level\(\);\n(\s*)if \(ground instanceof', r'Level lvl = this.level();\n\1if (lvl instanceof'),
                                    (r'Level want = this\.level\(\);\n(\s*)if \(want instanceof ServerLevel\) \{\n(\s*)ServerLevel server = \(ServerLevel\)want;',
                                     r'Level lvl = this.level();\n\1if (lvl instanceof ServerLevel) {\n\2ServerLevel server = (ServerLevel)lvl;'),
                                    (r'Level proxy = this\.level\(\);\n(\s*)if \(proxy instanceof ServerLevel\) \{\n(\s*)ServerLevel server = \(ServerLevel\)proxy;',
                                     r'Level lvl = this.level();\n\1if (lvl instanceof ServerLevel) {\n\2ServerLevel server = (ServerLevel)lvl;'),
                                    (r'\.m_278653_\(\)', '.getLootData()')],
    'entity/SoulOrb.java': [(r'Iterator block = (.*)\n(\s*)if \(block\.hasNext\(\)\) \{\n(\s*)LivingEntity e = \(LivingEntity\)block\.next\(\);',
                             r'Iterator hits = \1\n\2if (hits.hasNext()) {\n\3LivingEntity e = (LivingEntity)hits.next();')],
    'registry/WREntities.java#2': [(r'Builder\.of\(SculkSpike::new', 'Builder.<SculkSpike>of(SculkSpike::new')],
    'client/AbyssalBossBar.java': [SUBSCRIBER, (r'ComponentContents mc = (.*)\n(\s*)if \(mc instanceof', r'ComponentContents contents = \1\n\2if (contents instanceof')],
    'client/ClientSetup.java': [SUBSCRIBER],
}


def loc(path):
    """Their resource path -> ours: textures/entity/x.png -> textures/entity/wr/x.png; a bare model name x -> wr/x."""
    parts = path.split('/')
    if len(parts) >= 3:
        return '/'.join(parts[:2] + ['wr'] + parts[2:])
    return 'wr/' + path if len(parts) == 2 else 'wr_' + path


def code(root, clean):
    if clean and os.path.isdir(JAVA):
        for dp, _, fs in os.walk(JAVA):
            for f in fs:
                if os.path.relpath(os.path.join(dp, f), JAVA) not in OURS:
                    os.remove(os.path.join(dp, f))
    src = os.path.join(root, *OLD.split('.'))
    n = 0
    for dp, _, fs in os.walk(src):
        for f in fs:
            rel = os.path.relpath(os.path.join(dp, f), src)
            if not f.endswith('.java') or rel in SKIP:
                continue
            s = open(os.path.join(dp, f), encoding='utf-8').read().replace(OLD, NEW)
            # models: DefaultedEntityGeoModel(new ResourceLocation("wardenreborn", "x")) -> "wr/x"
            s = re.sub(r'new ResourceLocation\("wardenreborn", "([^"]+)"\)',
                       lambda m: 'new ResourceLocation("%s", "%s")' % (G, ('wr/' + m.group(1)) if '/' not in m.group(1) and 'GeoModel' in s[max(0, m.start() - 60):m.start()] else loc(m.group(1))), s)
            s = s.replace('DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "wardenreborn")', 'DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "%s")' % G)
            s = re.sub(r'DeferredRegister\.create\((ForgeRegistries\.\w+), "wardenreborn"\)', r'DeferredRegister.create(\1, "%s")' % G, s)
            s = re.sub(r'modid = "wardenreborn"', 'modid = "%s"' % G, s)
            s = s.replace('"entity.wardenreborn.', '"entity.%s.wr_' % G)
            key = rel.replace(os.sep, '/')
            for a, b in PATCH.get(key, []) + PATCH.get(key + '#2', []):
                s2 = re.sub(a, b, s)
                if s2 == s:
                    print('patch missed:', rel, a)
                s = s2
            out = os.path.join(JAVA, rel)
            os.makedirs(os.path.dirname(out), exist_ok=True)
            open(out, 'w', encoding='utf-8').write(s)
            n += 1
    print(n, 'classes ->', os.path.normpath(JAVA))


def assets(root):
    a = os.path.join(root, 'assets', 'wardenreborn')
    n = 0
    for kind in ('geo', 'animations', 'textures'):
        for dp, _, fs in os.walk(os.path.join(a, kind)):
            for f in fs:
                rel = os.path.relpath(os.path.join(dp, f), a).replace(os.sep, '/')
                if '/item/' in rel:
                    continue
                if rel.startswith('textures/particle/'):
                    out = rel.replace('textures/particle/', 'textures/particle/wr_')
                elif rel.startswith('textures/mob_effect/'):
                    out = rel.replace('textures/mob_effect/', 'textures/mob_effect/wr_')
                else:
                    out = loc(rel)
                dst = os.path.join(RES, 'assets', G, out)
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copyfile(os.path.join(dp, f), dst)
                n += 1
    for dp, _, fs in os.walk(os.path.join(a, 'sounds')):
        for f in fs:
            if '/music' in dp:
                continue
            rel = os.path.relpath(os.path.join(dp, f), os.path.join(a, 'sounds'))
            dst = os.path.join(RES, 'assets', G, 'sounds', 'wr', rel)
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            shutil.copyfile(os.path.join(dp, f), dst)
            n += 1
    sj = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf-8'))
    sp = os.path.join(RES, 'assets', G, 'sounds.json')
    snd = json.load(open(sp, encoding='utf-8'))
    for k, v in sj.items():
        if k.startswith('music'):
            continue
        for x in v['sounds']:
            x['name'] = x['name'].replace('wardenreborn:', G + ':wr/')
        v.pop('subtitle', None)
        snd['wr.' + k] = v
    json.dump(snd, open(sp, 'w', encoding='utf-8'), indent=2)
    pj = {'textures': [G + ':wr_soul_wisp_%d' % i for i in range(4)]}
    json.dump(pj, open(os.path.join(RES, 'assets', G, 'particles', 'wr_soul_wisp.json'), 'w'), indent=2)
    lt = json.load(open(os.path.join(root, 'data', 'wardenreborn', 'loot_tables', 'entities', 'abyssal_warden.json'), encoding='utf-8'))
    lt['pools'] = [p for p in lt['pools'] if not any('wardenreborn:' in e.get('name', '') for e in p['entries'])]
    d = os.path.join(RES, 'data', G, 'loot_tables', 'entities')
    os.makedirs(d, exist_ok=True)
    json.dump(lt, open(os.path.join(d, 'wr_abyssal_warden.json'), 'w'), indent=2)
    print(n, 'asset files')


if __name__ == '__main__':
    if '--assets' in sys.argv:
        assets(sys.argv[1])
    else:
        code(sys.argv[1], '--clean' in sys.argv)
