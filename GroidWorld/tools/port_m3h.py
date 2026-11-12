#!/usr/bin/env python3
"""Copies the M3H monsters (Monster Hunter: Heaven and Hell, M3H-1.5.3-1.20.1.jar, modid mhheavenandhell, MCreator) into com.groid.cinematics.added.m3h, 1:1: the
eleven Beast picks' entities, their AI (timer, attack, roar, leap, wild-assault, spawn procedures), wild-assault hitboxes, projectiles, the tornado, the mod's six
effects, renderers and models. Package renamed, SRG names remapped to Mojang's (tools/srg_to_moj.py), registry, sound and damage-type ids moved to ours.

  java -jar forgeflower.jar M3H-1.5.3-1.20.1.jar <out>;  unzip <out>/M3H-1.5.3-1.20.1.jar -d <out>;  python tools/port_m3h.py <out> [--clean]    (from GroidWorld/)
  python tools/port_m3h.py <unzipped jar> --assets     the resources the Java names: geo/, animations/, textures/ under m3h/, sounds m3h_<event>
                                                        (the boss themes left out), damage types and entity tags m3h_<name>

Then fixed by hand where it does not compile (marked GROID). The registries (M3hEntities, M3hMobEffects, M3hSounds) and M3hBoot are ours, not copied.
"""
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import srg_to_moj

SRC = 'net/mcreator/mhheavenandhell'
OLDPKG, NEWPKG = 'net.mcreator.mhheavenandhell', 'com.groid.cinematics.added.m3h'
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *NEWPKG.split('.'))

MOBS = {'Arzuros': 'Arzu', 'Barioth': 'Bari', 'Basarios': 'Basar', 'Nargacuga': 'Narga', 'Plesioth': 'Ples', 'Rhenokaika': 'Rheno',
        'Tetsucabra': 'Tetsu', 'Uragaan': 'Urag', 'Zamtrios': 'Zam'}
# per mob: the procedure names the originals use (full or short prefix)
# (SpawnAnim and AntiOverspawn only turn the natural-spawn placeholder entities into the mob: natural spawns are not ported)
PROCS = ['Timer', 'Attacks', 'ROAR', 'RoarReset', 'WildAssault', 'Fireball', 'WAHitboxOnInitialEntitySpawn']
SHARED = ['SlowRotMoveControl.java',
          'procedures/AggroProcedureProcedure.java', 'procedures/BulldromeAttackProcedure.java',
          'entity/BulldromeEntity.java', 'entity/PopoEntity.java', 'entity/model/BulldromeModel.java', 'entity/model/PopoModel.java',
          'client/renderer/BulldromeRenderer.java', 'client/renderer/PopoRenderer.java',
          'entity/BullfangoEntity.java', 'entity/model/BullfangoModel.java', 'client/renderer/BullfangoRenderer.java',   # Bulldrome's summons
          'entity/NargacugaBulletEntity.java', 'procedures/NargacugaBulletWhileProjectileFlyingTickProcedure.java',
          'procedures/BasicBulletProjectileHitsBlockProcedure.java', 'procedures/BleedBulletProjectileHitsBlockProcedure.java',
          'entity/StrongFireballEntity.java', 'procedures/StrongFireballProjectileHitsBlockProcedure.java', 'procedures/StrongFireballWhileProjectileFlyingTickProcedure.java',
          'entity/WindBallEntity.java', 'procedures/WindBallHitsBlockProcedure.java', 'procedures/WindBallWhileFlyingTickProcedure.java',
          'entity/TornadoEntity.java', 'entity/model/TornadoModel.java', 'entity/layer/TornadoLayer.java', 'client/renderer/TornadoRenderer.java',
          'procedures/TornadoOnEntityTickUpdateProcedure.java', 'procedures/TornadoOnInitialEntitySpawnProcedure.java', 'procedures/TornadoPlayerCollidesWithThisEntityProcedure.java',
          'potion/BleedingMobEffect.java', 'potion/StunMobEffect.java', 'potion/GuardCrushMobEffect.java', 'potion/TerrifiedMobEffect.java',
          'potion/InfuriatedMobEffect.java', 'potion/ThemelessMobEffect.java',
          'procedures/BleedingActiveTickConditionProcedure.java', 'procedures/BleedingOnEffectActiveTickProcedure.java', 'procedures/GuardCrushOnEffectActiveTickProcedure.java',
          'procedures/StunEffectExpiresProcedure.java', 'procedures/StunEffectStartedappliedProcedure.java', 'procedures/StunOnEffectActiveTickProcedure.java',
          'procedures/TerrifiedOnEffectActiveTickProcedure.java', 'client/particle/StunParticleParticle.java']


def files(root):
    out = list(SHARED)
    have = set()
    for d, _, fs in os.walk(root):
        for f in fs:
            have.add(os.path.relpath(os.path.join(d, f), root))
    for full, short in MOBS.items():
        out += ['entity/%sEntity.java' % full, 'entity/model/%sModel.java' % full, 'client/renderer/%sRenderer.java' % full,
                'entity/%sWAHitboxEntity.java' % short, 'client/renderer/%sWAHitboxRenderer.java' % short]
        for p in PROCS:
            for pre in (full, short):
                out.append('procedures/%s%sProcedure.java' % (pre, p))
    return sorted(f for f in set(out) if f in have)


def rewrite(s):
    s = s.replace(OLDPKG, NEWPKG)
    s = re.sub(r'\bMhheavenandhellModEntities\b', 'M3hEntities', s)
    s = re.sub(r'\bMhheavenandhellModMobEffects\b', 'M3hMobEffects', s)
    s = re.sub(r'\bMhheavenandhellModParticleTypes\b', 'M3hParticles', s)
    s = re.sub(r'\bMhheavenandhellMod\.queueServerWork\b', 'M3hBoot.queueServerWork', s)
    for c in ('M3hEntities', 'M3hMobEffects', 'M3hParticles'):
        s = s.replace(NEWPKG + '.init.' + c, NEWPKG + '.' + c)
    s = s.replace('import ' + NEWPKG + '.MhheavenandhellMod;', 'import ' + NEWPKG + '.M3hBoot;')
    # ids: sounds, damage types, textures, geo and animations move under ours
    s = re.sub(r'"mhheavenandhell:textures/entities/', '"groidcinematics:textures/m3h/entities/', s)
    s = re.sub(r'"mhheavenandhell:(geo|animations)/', r'"groidcinematics:\1/m3h/', s)
    s = re.sub(r'new ResourceLocation\("mhheavenandhell", "(geo|animations)/', r'new ResourceLocation("groidcinematics", "\1/m3h/', s)
    s = re.sub(r'new ResourceLocation\("mhheavenandhell", "textures/entities/', 'new ResourceLocation("groidcinematics", "textures/m3h/entities/', s)
    s = re.sub(r'"mhheavenandhell:(\w+)"', r'"groidcinematics:m3h_\1"', s)
    return s


RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
THEMES = ('tundrastorm', 'heathaze', 'blackonslaught', 'vibrantviolence', 'speedstrikeshadow', 'noplaceforhumans', 'kaijuenbu')


def assets(jar):
    import json
    a = os.path.join(jar, 'assets', 'mhheavenandhell')
    ours = os.path.join(RES, 'assets', 'groidcinematics')
    java = ''
    for d, _, fs in os.walk(DEST):
        for f in fs:
            java += open(os.path.join(d, f), encoding='utf8').read()
    for kind, ext in (('geo', '.geo.json'), ('animations', '.animation.json')):
        for n in sorted(set(re.findall(r'"%s/m3h/([a-z0-9_]+)%s' % (kind, re.escape(ext)), java))):
            copy(os.path.join(a, kind, n + ext), os.path.join(ours, kind, 'm3h', n + ext))
    tex = set(re.findall(r'(?:setTexture\(|TEXTURE, )"([a-z0-9_]+)"', java)) | set(re.findall(r'textures/m3h/entities/([a-z0-9_]+)\.png', java))
    for n in sorted(tex):
        copy(os.path.join(a, 'textures', 'entities', n + '.png'), os.path.join(ours, 'textures', 'm3h', 'entities', n + '.png'))
    import gen_m3h_brutal     # the brutal moves' animations go back into the files just copied (and root motion is rebuilt with them)
    gen_m3h_brutal.main()
    # the stun's particle
    copy(os.path.join(a, 'textures', 'particle', 'stun_particle.png'), os.path.join(ours, 'textures', 'particle', 'm3h', 'stun_particle.png'))
    os.makedirs(os.path.join(ours, 'particles'), exist_ok=True)
    json.dump({'textures': ['groidcinematics:m3h/stun_particle']}, open(os.path.join(ours, 'particles', 'm3h_stun_particle.json'), 'w'), indent=2)
    ids = sorted(set(re.findall(r'"groidcinematics:m3h_([a-z0-9_]+)"', java)))
    theirs = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))
    path = os.path.join(ours, 'sounds.json')
    snd = json.load(open(path, encoding='utf8'))
    for k in [k for k in snd if k.startswith('m3h_')]:
        del snd[k]
    events = []
    for i in ids:
        if i in theirs and i not in THEMES:
            out = []
            for e in theirs[i]['sounds']:
                e = dict(e) if isinstance(e, dict) else {'name': e}
                p = e['name'].split(':', 1)[-1]
                copy(os.path.join(a, 'sounds', p + '.ogg'), os.path.join(ours, 'sounds', 'm3h', p + '.ogg'))
                e['name'] = 'groidcinematics:m3h/' + p
                out.append(e)
            snd['m3h_' + i] = dict(theirs[i], sounds=out)
            events.append(i)
    with open(path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(snd, f, indent=2, ensure_ascii=False)
        f.write('\n')
    data = os.path.join(jar, 'data', 'mhheavenandhell')
    for i in ids:
        dt = os.path.join(data, 'damage_type', i + '.json')
        if os.path.exists(dt):
            d = json.load(open(dt, encoding='utf8'))
            d['message_id'] = 'groidcinematics.m3h_' + i
            os.makedirs(os.path.join(RES, 'data', 'groidcinematics', 'damage_type'), exist_ok=True)
            json.dump(d, open(os.path.join(RES, 'data', 'groidcinematics', 'damage_type', 'm3h_' + i + '.json'), 'w'), indent=2)
        tag = os.path.join(data, 'tags', 'entity_types', i + '.json')
        if os.path.exists(tag):
            d = json.load(open(tag, encoding='utf8'))
            d['values'] = [{'id': 'groidcinematics:m3h_' + v.split(':')[1], 'required': False} for v in d['values']]
            os.makedirs(os.path.join(RES, 'data', 'groidcinematics', 'tags', 'entity_types'), exist_ok=True)
            json.dump(d, open(os.path.join(RES, 'data', 'groidcinematics', 'tags', 'entity_types', 'm3h_' + i + '.json'), 'w'), indent=2)
    # names: entities, effects, death messages, subtitles
    theirs = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    ents = re.findall(r'register\("([a-z_]+)"', open(os.path.join(DEST, 'M3hEntities.java'), encoding='utf8').read())
    effs = re.findall(r'register\("m3h_([a-z_]+)"', open(os.path.join(DEST, 'M3hMobEffects.java'), encoding='utf8').read())
    lang_path = os.path.join(ours, 'lang', 'en_us.json')
    lang = json.load(open(lang_path, encoding='utf8'))
    for k in [k for k in lang if '.m3h_' in k or k.startswith('subtitles.m3h_')]:
        del lang[k]
    for e in ents:
        if 'entity.mhheavenandhell.' + e in theirs:
            lang['entity.groidcinematics.m3h_' + e] = theirs['entity.mhheavenandhell.' + e]
    for e in effs:
        lang['effect.groidcinematics.m3h_' + e] = theirs['effect.mhheavenandhell.' + e]
    for i in ids:
        for suf in ('', '.item', '.player'):
            if 'death.attack.' + i + suf in theirs:
                lang['death.attack.groidcinematics.m3h_' + i + suf] = theirs['death.attack.' + i + suf]
    for e in events:
        if 'subtitles.' + e in theirs:
            lang['subtitles.m3h_' + e] = theirs['subtitles.' + e]
            snd['m3h_' + e]['subtitle'] = 'subtitles.m3h_' + e
    with open(lang_path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')
    with open(path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(snd, f, indent=2, ensure_ascii=False)
        f.write('\n')
    print(len(events), 'sound events (M3hSounds.EVENTS must list them):', ' '.join(events))


def _num(v):
    try:
        return float(v)
    except (TypeError, ValueError):
        return 0.0      # a molang expression: no motion taken from it


def _sample(track, length):
    """A bone channel (GeckoLib JSON: a fixed vector, or time -> vector / {vector|pre|post}) sampled at 20 Hz, linear between keys, as [x, z] pixels."""
    if isinstance(track, list):
        return [[_num(track[0]), _num(track[2])]] * (int(length * 20) + 1)
    keys = []
    for t, v in track.items():
        if isinstance(v, dict):
            v = v.get('post', v.get('vector', v.get('pre')))
            if isinstance(v, dict):
                v = v.get('vector')
        if isinstance(v, list):
            keys.append((float(t), _num(v[0]), _num(v[2])))
    keys.sort()
    if not keys:
        return []
    out = []
    for i in range(int(length * 20) + 1):
        t = i / 20
        if t <= keys[0][0]:
            out.append([keys[0][1], keys[0][2]])
        elif t >= keys[-1][0]:
            out.append([keys[-1][1], keys[-1][2]])
        else:
            for a, b in zip(keys, keys[1:]):
                if a[0] <= t <= b[0]:
                    f = (t - a[0]) / (b[0] - a[0]) if b[0] > a[0] else 0
                    out.append([a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f])
                    break
    return [[round(x, 2), round(z, 2)] for x, z in out]


def root_motion(ours):
    """GROID: m3h/root_motion.json, read by M3hRootMotion. Many attacks move the whole model through its root bone (Nargacuga's lunge 14 blocks, its wild
    assault 24) while the entity, and its box, stayed put. Per entity class: the root bone, the effect bones beside it (parentless bones, which move with the
    model), and each one-shot's root x/z track at 20 Hz of the animation's own clock."""
    import json
    out = {}
    for d, _, fs in os.walk(os.path.join(DEST, 'entity', 'model')):
        for f in fs:
            src = open(os.path.join(d, f), encoding='utf8').read()
            ent = re.search(r'extends GeoModel<(\w+)>', src).group(1)
            geo = re.search(r'"geo/m3h/([a-z0-9_]+)\.geo\.json"', src).group(1)
            anim = re.search(r'"animations/m3h/([a-z0-9_]+)\.animation\.json"', src).group(1)
            g = json.load(open(os.path.join(ours, 'geo', 'm3h', geo + '.geo.json'), encoding='utf8'))['minecraft:geometry'][0]
            roots = [b['name'] for b in g['bones'] if 'parent' not in b]
            main = next((r for r in roots if not r.startswith('specialfx')), roots[0])
            clips = {}
            for name, a in json.load(open(os.path.join(ours, 'animations', 'm3h', anim + '.animation.json'), encoding='utf8'))['animations'].items():
                pos = a.get('bones', {}).get(main, {}).get('position')
                if pos is None or name in ('idle', 'walk', 'run', 'swim', 'fly', 'death', 'sleep'):
                    continue
                track = _sample(pos, float(a.get('animation_length', 0)))
                if any(abs(x) > 0.5 or abs(z) > 0.5 for x, z in track):
                    clips[name] = track
            out[ent] = {'root': main, 'fx': [r for r in roots if r != main], 'clips': clips}
    os.makedirs(os.path.join(ours, 'm3h'), exist_ok=True)
    with open(os.path.join(ours, 'm3h', 'root_motion.json'), 'w', encoding='utf8') as f:
        json.dump(out, f, separators=(',', ':'))
    print(sum(len(v['clips']) for v in out.values()), 'animations with root motion')


def copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


TYPES = {'BOOLEAN': 'Boolean', 'INT': 'Integer', 'STRING': 'String', 'FLOAT': 'Float'}


def post(s):
    """After the remap: what the decompiler could not write back as source."""
    s = s.replace('((<undefinedtype>)(new Object() {', '((new Object() {')     # an anonymous class called in place
    s = re.sub(r'public static final EntityDataAccessor (\w+) = SynchedEntityData\.defineId\((\w+)\.class, EntityDataSerializers\.(\w+)\)',
               lambda m: 'public static final EntityDataAccessor<%s> %s = SynchedEntityData.defineId(%s.class, EntityDataSerializers.%s)' % (TYPES[m.group(3)], m.group(1), m.group(2), m.group(3)), s)
    s = declare(s)
    # MoveControl.Operation is protected: a subclass may name it, but not import it
    if 'import net.minecraft.world.entity.ai.control.MoveControl.Operation;' in s:
        s = s.replace('import net.minecraft.world.entity.ai.control.MoveControl.Operation;\n', '')
        s = re.sub(r'(?<![\w.])Operation\.', 'MoveControl.Operation.', s)
        if 'import net.minecraft.world.entity.ai.control.MoveControl;' not in s:
            s = s.replace('\nimport ', '\nimport net.minecraft.world.entity.ai.control.MoveControl;\nimport ', 1)
    # the mob's high-grade ammo (an item, not ported) drew the Nargacuga's spike: a vanilla stand-in
    s = s.replace('new ItemStack((ItemLike)MhheavenandhellModItems.HIGH_GRADE_AMMO.get())', 'new ItemStack(Items.FLINT)   /* GROID: the mod\'s high-grade ammo item is not ported */')
    s = re.sub(r'import [\w.]+\.MhheavenandhellModItems;\n', 'import net.minecraft.world.item.Items;\n' if 'import net.minecraft.world.item.Items;' not in s else '', s)
    # the shared screen-shake counter of the original's world data
    s = re.sub(r'MhheavenandhellModVariables\.MapVariables\.get\(world\)\.screenshake', 'M3hVars.screenshake', s)
    s = re.sub(r'\n\s*MhheavenandhellModVariables\.MapVariables\.get\(world\)\.syncData\(world\);', '', s)
    s = s.replace('import ' + NEWPKG + '.network.MhheavenandhellModVariables;', 'import ' + NEWPKG + '.M3hVars;') if 'M3hVars' in s else s
    # the stun's end resets every M3H monster's animation: only the ported ones are left
    s = re.sub(r'\n\s*if \(entity instanceof (Blangonga|DeepSeaSomnacanth|Khezu|Malfestio|YianKutKu)Entity\) \{\n[^\n]*\n\s*\}', '', s)
    s = re.sub(r'import [\w.]+\.entity\.(Blangonga|DeepSeaSomnacanth|Khezu|Malfestio|YianKutKu)Entity;\n', '', s)
    s = s.replace('.m_129892_()', '.getCommands()')     # srg_to_moj misses MinecraftServer.getCommands
    # the boss themes are not ported: their plays and stops go (the statements around them stay, now empty)
    themes = '|'.join(THEMES)
    s = re.sub(r'\n[^\n]*(?:playSound|playLocalSound)\([^\n]*"groidcinematics:m3h_(?:%s)"[^\n]*' % themes, '\n   // GROID: boss theme not ported', s)
    s = re.sub(r'\n[^\n]*performPrefixedCommand\([^\n]*stopsound[^\n]*', '\n   // GROID: boss theme not ported', s)
    s = centers(s)
    s = tune(s)
    # generics the decompiler erased
    s = re.sub(r'public class (\w+)Model extends GeoModel \{', r'public class \1Model extends GeoModel<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends GeoEntityRenderer \{', r'public class \1Renderer extends GeoEntityRenderer<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Layer extends GeoRenderLayer \{', r'public class \1Layer extends GeoRenderLayer<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends HumanoidMobRenderer \{', r'public class \1Renderer extends HumanoidMobRenderer<\1Entity, HumanoidModel<\1Entity>> {', s)
    s = s.replace('implements ParticleProvider {', 'implements ParticleProvider<SimpleParticleType> {')
    return roar_reset(s)


# GROID tuning (owner's call, 2026-11-08): the originals' boxes and shadows did not fit their models, and every attack held the monster still at Slowness X
# for its whole 3-7 s animation. Shadows follow M3hEntities' fitted boxes; movement, animations, the attacks' queued blows and their slowness run at
# M3hBoot.SPEED, so each blow still lands on its frame of the animation.
BUMP = "\n\n   /** GROID: the body bump stays the original's 0 (the attack-damage attribute is the blows' multiplier now, M3hBoot.power), and lands not at all in a move. */\n   public boolean doHurtTarget(Entity target) {\n      if (M3hBoot.busy(this)) return false;   // GROID: one move at a time\n      boolean hit = target.hurt(this.damageSources().mobAttack(this), 0.0F);\n      if (hit) this.setLastHurtMob(target);\n      return hit;\n   }\n\n   public static void init() {"
CULL = '\n\n   /** GROID: drawn while any of its moves can be on screen (M3hBoot.cullBox). */\n   public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {\n      return M3hBoot.cullBox(this);\n   }\n\n   public static void init() {'
SPEED = 2.0   # M3hBoot.SPEED: the clocks are written in at port time
AGGRO = 1.6   # GROID (owner's call, 2026-11-09, "bigger and more aggressive"): the waits between attacks shrink by this on top of SPEED
SHADOW = {'Arzuros': 1.75, 'Barioth': 2.5, 'Basarios': 3.0, 'Bulldrome': 1.25, 'Bullfango': 0.75, 'Nargacuga': 2.5, 'Plesioth': 4.0, 'Popo': 1.5,
          'Rhenokaika': 2.5, 'Tetsucabra': 3.0, 'Uragaan': 3.0, 'Zamtrios': 2.5}


def tune(s):
    m = re.search(r'public class (\w+)Renderer extends GeoEntityRenderer', s)
    if m and m.group(1) in SHADOW:
        s = re.sub(r'this\.shadowRadius = [\d.]+F;', 'this.shadowRadius = %sF * M3hBoot.SCALE;   // GROID: half the fitted box (M3hEntities)' % SHADOW[m.group(1)], s)
    s = re.sub(r'new AnimationController\((this, "\w+", \d+, this::\w+)\)', r'new AnimationController(\1).setAnimationSpeed(M3hBoot.SPEED)', s)
    s = re.sub(r'add\(Attributes\.MOVEMENT_SPEED, ([\d.]+)D\)', r'add(Attributes.MOVEMENT_SPEED, \1D * M3hBoot.SPEED)', s)
    # the attack clocks (the wait between attacks, wild assaults, leaps) run at SPEED too: they count down by one a tick to exactly 0, so their starts shrink
    # an attack or a leap (Uragaan's) set the wild-assault clock back up, so with attacks coming quickly the wild assault never came: they may only bring it nearer
    if 'TimerProcedure' not in s:
        s = re.sub(r'(\w+)\.getPersistentData\(\)\.putDouble\("(\w+WATimer)", ([\d.]+)D\)',
                   lambda m: '%s.getPersistentData().putDouble("%s", Math.max(1.0D, Math.min(%s.getPersistentData().getDouble("%s"), %sD)))' % (m.group(1), m.group(2), m.group(1), m.group(2), m.group(3)), s)
    # (the wild assault, their ultimate, keeps the original's place in the cycle: only SPEED. With AGGRO too it came every 4 s, and each one disarms the attacks)
    s = re.sub(r'putDouble\("(\w+Timer)", ([\d.]+)D\)', lambda m: 'putDouble("%s", %d.0D)' % (m.group(1), max(1, round(float(m.group(2)) / SPEED / (1 if m.group(1).endswith('WATimer') else AGGRO)))), s)
    # each attack's Slowness X freeze lasts its animation: at SPEED the animation is shorter, so the freeze is too (left at the original's length it held them
    # still twice as long as the move, standing doing nothing)
    s = re.sub(r'MobEffects\.MOVEMENT_SLOWDOWN, (\d+), 10,', r'MobEffects.MOVEMENT_SLOWDOWN, Math.round(\1 / M3hBoot.SPEED), 10,', s)
    # every blow scales with the monster's attack-damage attribute (M3hBoot.power): the originals wrote their damage into each attack and left the attribute
    # at 0, so a pack's damage scaling (or /attribute) moved only the body bump. The attribute's base is 1 now and the bump stays 0, as it was.
    s = re.sub(r'entityiterator\.hurt\(var10001, \(float\)\(([^()]+)\)\);', r'entityiterator.hurt(var10001, (float)((\1) * M3hBoot.power(sourceentity)));', s)
    if 'WAHitboxOnInitialEntitySpawnProcedure' in s:     # the wild assault's hitbox: the nearest monster is its owner
        s = re.sub(r'(entityiterator\.hurt\(new DamageSource\(.*?\)\)\)\)), ([\d.]+F)\);', r'\1, \2 * M3hBoot.powerNear(world, x, y, z));', s)
    s = s.replace('entityToSpawn.setBaseDamage((double)damage);', 'entityToSpawn.setBaseDamage((double)damage * M3hBoot.power(sourceentity));')
    if re.search(r'public class \w+Entity extends Monster implements GeoEntity', s) and 'add(Attributes.ATTACK_DAMAGE, 0.0D)' in s:
        s = s.replace('add(Attributes.ATTACK_DAMAGE, 0.0D)', "add(Attributes.ATTACK_DAMAGE, 1.0D)   /* GROID: the blows' multiplier (M3hBoot.power) */")
        s = s.replace('\n   public static void init() {', BUMP, 1)
    # bigger (M3hBoot.SCALE): the models drawn larger, every blow's reach round its target with them (M3hEntities scales the boxes)
    s = re.sub(r'(\n\s*)float scale = 1\.0F;', r'\1float scale = M3hBoot.SCALE;   // GROID: bigger', s)
    if 'Procedure' in s:
        s = re.sub(r'\.inflate\(([\d.]+)D\)', r'.inflate(\1D * M3hBoot.SCALE)', s)
    # more aggressive: they hunt from further and chase faster; Popo, a herd beast that only fought back, hunts players too
    s = re.sub(r'add\(Attributes\.FOLLOW_RANGE, ([\d.]+)D\)', lambda m: 'add(Attributes.FOLLOW_RANGE, %s.0D)   /* GROID: was %s */' % (max(64, int(float(m.group(1)))), m.group(1)), s)
    s = re.sub(r'new MeleeAttackGoal\(this, ([\d.]+)D,', r'new MeleeAttackGoal(this, \1D * 1.25D,', s)
    # the leap: a shove toward a point 10 blocks along its view (velocity half the distance: 5 blocks a tick when nothing was hit), from where it stood 15 ticks
    # before; it flew 40 blocks past its target. Aimed at the target and sized to land on it, the original's jump height kept (M3hBoot.leap)
    s = re.sub(r'sourceentity\.push\(\(\(double\)sourceentity\.level\(\)\.clip\(.*?\.getZ\(\) - z\) / 2\.0D\);', 'M3hBoot.leap(sourceentity);   // GROID: aimed at the target', s)
    # melee reach: the originals' width^2 + target width (centre to centre) left a 5-wide body swinging at air 3 blocks short; now its edge comes within a block
    s = s.replace('return (double)(this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth());',
                  'return M3hBoot.reachSqr(this.mob, entity);   // GROID: edge to edge (M3hBoot.reachSqr)')
    # root motion (M3hRootMotion): the model takes the root track back out while the entity walks it
    s = re.sub(r'(public void setCustomAnimations\((\w+Entity) animatable, long instanceId, AnimationState animationState\) \{)',
               r'\1\n      M3hRootMotion.cancel(this, animatable, animatable.animationprocedure);   // GROID: the entity walks the root track (M3hRootMotion)', s)
    if 'M3hRootMotion.' in s and 'import ' + NEWPKG + '.M3hRootMotion;' not in s:
        s = s.replace('\nimport ', '\nimport ' + NEWPKG + '.M3hRootMotion;\nimport ', 1)
    # the walk and run: their stride is SCALE longer now, so the cycle runs at SPEED / SCALE (at SPEED the feet skated: the ground went by slower than the steps)
    s = re.sub(r'("movement", \d+, this::movementPredicate\))\.setAnimationSpeed\(M3hBoot\.SPEED\)', r'\1.setAnimationSpeed(M3hBoot.SPEED / M3hBoot.SCALE)', s)
    m2 = re.search(r'public class (\w+)Entity extends (?:Monster|Animal) implements GeoEntity', s)
    if m2 and m2.group(1) in SHADOW:
        # culling: the moves throw the drawn model far outside the box (a wild assault's leap), and the game stopped drawing it when the box left the screen
        s = s.replace('\n   public static void init() {', CULL, 1)
    # one move at a time: a change of target does not start a roar, leap or wild assault in the middle of a move (the director runs them when it is free)
    s = s.replace('   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {\n      execute(',
                  '   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {\n      if (M3hBoot.busy(event.getEntity())) return;   // GROID: one move at a time\n      execute(')
    # Plesioth: a water monster in the original (water-only paths, 5% speed on land), so on dry ground it never closed in and, never aggressive, its clocks
    # reset each tick: it only roared. Amphibious here: it paths on land and in water and walks at full speed (the far lands are mostly dry)
    if 'public class PlesiothEntity' in s:
        s = s.replace('return new WaterBoundPathNavigation(this, world);', 'return new net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation(this, world);   // GROID: amphibious')
        s = s.replace('PlesiothEntity.this.setSpeed(f1 * 0.05F);', 'PlesiothEntity.this.setSpeed(f1);   // GROID: full speed on land (was 5%)')
    # always hostile to players (owner's call, 2026-11-09): Popo, Rhenokaika and Uragaan only fought back, Bulldrome and Bullfango only hunted players they could see
    m = re.search(r'public class (\w+)Entity extends (?:Monster|Animal) implements GeoEntity', s)
    if m and m.group(1) in SHADOW:
        s = s.replace('Player.class, true, true)', 'Player.class, true, false)')
        if 'NearestAttackableTargetGoal(this, Player.class' not in s:
            s = re.sub(r'(\n(\s*)this\.targetSelector\.addGoal\()(\d+)(, )', r'\n\2this.targetSelector.addGoal(0, new NearestAttackableTargetGoal(this, Player.class, true, false));   // GROID: always hostile\1\3\4', s, count=1)
            for imp in ('net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal', 'net.minecraft.world.entity.player.Player'):
                if 'import %s;' % imp not in s:
                    s = s.replace('\nimport ', '\nimport %s;\nimport ' % imp, 1)
    if 'M3hBoot.' in s and 'import ' + NEWPKG + '.M3hBoot;' not in s:
        s = s.replace('\nimport ', '\nimport ' + NEWPKG + '.M3hBoot;\nimport ', 1)
    return s


def centers(s):
    """A lambda may not redeclare a local of its method: each {@code Vec3 _center} (the box an attack hits) gets its own name."""
    parts = re.split(r'(Vec3 _center = )', s)
    if len(parts) < 4:
        return s
    out = parts[0]
    for k in range(1, len(parts), 2):
        out += 'Vec3 _center%d = ' % (k // 2) + re.sub(r'\b_center\b', '_center%d' % (k // 2), parts[k + 1])
    return out


def roar_reset(s):
    """<Mob>RoarResetProcedure, run on death: it stopped the boss theme, set the world's spawn flag and the killer's quest counters. Themes, spawns and
    quests are not ported: what is left is the animation reset."""
    m = re.search(r'public class (\w+RoarResetProcedure) \{', s)
    if not m:
        return s
    mob = re.search(r'if \(entity instanceof (\w+Entity)\) \{\s*\(\(\1\)entity\)\.setAnimation\("empty"\);', s).group(1)
    return ('package %s.procedures;\n\nimport %s.entity.%s;\nimport net.minecraft.world.entity.Entity;\nimport net.minecraft.world.level.LevelAccessor;\n\n'
            '/** GROID: cut to the animation reset (the theme, the spawn flag and the quest counters are not ported). */\n'
            'public class %s {\n   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {\n'
            '      if (entity != null && sourceentity != null) {\n         if (entity instanceof %s) {\n            ((%s)entity).setAnimation("empty");\n         }\n      }\n   }\n}\n'
            % (NEWPKG, NEWPKG, mob, m.group(1), mob, mob))


def declare(s):
    """The decompiler drops some locals' declarations (varNN used, never declared): declared at the top of the method that uses them."""
    used = set(re.findall(r'\b(var\d+)\b', s))
    declared = set(re.findall(r'\b\w+(?:<[^>]*>)? (var\d+)\s*[;=]', s))
    missing = sorted(used - declared)
    if not missing:
        return s
    lines = s.split('\n')
    for v in missing:
        first = next(i for i, l in enumerate(lines) if re.search(r'\b%s\b' % v, l))
        rhs = next((m.group(1) for l in lines for m in [re.search(r'\b%s = (.+);' % v, l)] if m), '')
        t = 'SynchedEntityData' if 'getEntityData()' in rhs else 'boolean' if rhs in ('true', 'false') or rhs.startswith('!') or ' instanceof ' in rhs else 'double'
        # the nearest method above
        m = next(i for i in range(first, -1, -1) if re.match(r'\s+(public|private|protected)? ?(static )?\w[\w<>, ]* \w+\(.*\) \{$', lines[i]))
        lines.insert(m + 1, '      %s %s;   // GROID: the decompiler left out its declaration' % (t, v))
    s = '\n'.join(lines)
    if 'SynchedEntityData var' in s and 'import net.minecraft.network.syncher.SynchedEntityData;' not in s:
        s = s.replace('\nimport ', '\nimport net.minecraft.network.syncher.SynchedEntityData;\nimport ', 1)
    return s


def main():
    if '--assets' in sys.argv:
        assets(sys.argv[1])
        return
    root = os.path.join(sys.argv[1], SRC)
    if '--clean' in sys.argv and os.path.isdir(DEST):
        for d, _, fs in os.walk(DEST):
            if os.sep + 'brutal' in d:      # ours (the brutal moves), not ported
                continue
            for f in fs:
                if f not in ('M3hBoot.java', 'M3hEntities.java', 'M3hMobEffects.java', 'M3hSounds.java', 'M3hVars.java', 'M3hParticles.java', 'M3hAnimations.java', 'M3hRootMotion.java', 'M3hDirector.java'):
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
