#!/usr/bin/env python3
"""Copies the M3H monsters (Monster Hunter: Heaven and Hell, M3H-1.5.3-1.20.1.jar, modid mhheavenandhell, MCreator) into com.groid.cinematics.added.m3h, 1:1: the
eleven Beast picks' entities, their AI (timer, attack, roar, leap, wild-assault, spawn procedures), wild-assault hitboxes, projectiles, the tornado, the mod's six
effects, renderers and models. Package renamed, SRG names remapped to Mojang's (tools/srg_to_moj.py), registry, sound and damage-type ids moved to ours.

  java -jar forgeflower.jar M3H-1.5.3-1.20.1.jar <out>;  unzip <out>/M3H-1.5.3-1.20.1.jar -d <out>;  python tools/port_m3h.py <out> [--clean]    (from GroidWorld/)
  python tools/port_m3h.py <out> --new                  only the files not ported yet (0.255: Blangonga, Khezu, Deep Sea Somnacanth)
  python tools/port_m3h.py x --tune                    our tuning alone (tune(): pace, tempo, leaps, knockback, ...), over the ported files as they are
  python tools/port_m3h.py <unzipped jar> --assets     the resources the Java names: geo/, animations/, textures/ under m3h/, sounds m3h_<event>
                                                        (the boss themes left out), damage types and entity tags m3h_<name>

Then fixed by hand where it does not compile (marked GROID). The registries (M3hEntities, M3hMobEffects, M3hSounds), M3hBoot and M3hAnimationSync (the
original's EntityAnimationFactory: without it no procedure animation ever plays) are ours, not copied.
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
DEST = os.environ.get('M3H_DEST') or os.path.join(HERE, '..', 'src', 'main', 'java', *NEWPKG.split('.'))   # M3H_DEST: a scratch copy, to diff a fresh port against the hand-fixed files

MOBS = {'Arzuros': 'Arzu', 'Barioth': 'Bari', 'Basarios': 'Basar', 'Nargacuga': 'Narga', 'Plesioth': 'Ples', 'Rhenokaika': 'Rheno',
        'Tetsucabra': 'Tetsu', 'Uragaan': 'Urag', 'Zamtrios': 'Zam',
        'Blangonga': 'Blango', 'Khezu': 'Khezu', 'DeepSeaSomnacanth': 'Somna'}     # 0.255: the second batch (Hermitaur has no AI in the mod: left out)
EXTRA_PREFIX = {'DeepSeaSomnacanth': ['DSSomna']}     # a prefix the mob's procedures use besides its full and short names
# per mob: the procedure names the originals use (full or short prefix)
# (SpawnAnim and AntiOverspawn only turn the natural-spawn placeholder entities into the mob: natural spawns are not ported)
PROCS = ['Timer', 'Attacks', 'ROAR', 'RoarReset', 'WildAssault', 'Fireball', 'Shockball', 'WAHitboxOnInitialEntitySpawn']
SHARED = ['SlowRotMoveControl.java',
          'procedures/AggroProcedureProcedure.java', 'procedures/BulldromeAttackProcedure.java',
          'entity/BulldromeEntity.java', 'entity/PopoEntity.java', 'entity/model/BulldromeModel.java', 'entity/model/PopoModel.java',
          'client/renderer/BulldromeRenderer.java', 'client/renderer/PopoRenderer.java',
          'entity/BullfangoEntity.java', 'entity/model/BullfangoModel.java', 'client/renderer/BullfangoRenderer.java',   # Bulldrome's summons
          'entity/NargacugaBulletEntity.java', 'procedures/NargacugaBulletWhileProjectileFlyingTickProcedure.java',
          'procedures/BasicBulletProjectileHitsBlockProcedure.java', 'procedures/BleedBulletProjectileHitsBlockProcedure.java',
          'entity/ShockShieldEntity.java', 'entity/model/ShockShieldModel.java', 'client/renderer/ShockShieldRenderer.java', 'entity/layer/ShockShieldLayer.java', 'potion/ParalyzedMobEffect.java',   # Khezu's shield and paralysis
          'procedures/ParalyzedOnEffectActiveTickProcedure.java', 'procedures/ShockShieldOnInitialEntitySpawnProcedure.java', 'procedures/ShockShieldPlayerCollidesWithThisEntityProcedure.java',
          'entity/WeakThunderboltEntity.java', 'procedures/WeakThunderboltProjectileHitsLivingEntityProcedure.java', 'procedures/WeakThunderboltWhileProjectileFlyingTickProcedure.java',   # Khezu's bolt
          'entity/StrongFireballEntity.java', 'procedures/StrongFireballProjectileHitsBlockProcedure.java', 'procedures/StrongFireballWhileProjectileFlyingTickProcedure.java',
          'entity/WindBallEntity.java', 'procedures/WindBallHitsBlockProcedure.java', 'procedures/WindBallWhileFlyingTickProcedure.java',
          'entity/TornadoEntity.java', 'entity/model/TornadoModel.java', 'entity/layer/TornadoLayer.java', 'client/renderer/TornadoRenderer.java',
          'procedures/TornadoOnEntityTickUpdateProcedure.java', 'procedures/TornadoOnInitialEntitySpawnProcedure.java', 'procedures/TornadoPlayerCollidesWithThisEntityProcedure.java',
          'potion/BleedingMobEffect.java', 'potion/StunMobEffect.java', 'potion/GuardCrushMobEffect.java', 'potion/TerrifiedMobEffect.java',
          'potion/InfuriatedMobEffect.java', 'potion/ThemelessMobEffect.java',
          'procedures/BleedingActiveTickConditionProcedure.java', 'procedures/BleedingOnEffectActiveTickProcedure.java', 'procedures/GuardCrushOnEffectActiveTickProcedure.java',
          'procedures/StunEffectExpiresProcedure.java', 'procedures/StunEffectStartedappliedProcedure.java', 'procedures/StunOnEffectActiveTickProcedure.java',
          'procedures/TerrifiedOnEffectActiveTickProcedure.java', 'client/particle/StunParticleParticle.java']


# 0.255: the second batch's pack tuning (what the first nine got by hand, from a fresh port of Zamtrios and Plesioth): health and attack on the pack scale,
# the beast's parts (hit zones), pose layers, size. mob -> (health, attack, swimmer, shadow radius at scale 1: its trunk's half width)
BEASTS = {'Blangonga': (900.0, 22.0, False, 1.5), 'Khezu': (650.0, 18.0, False, 1.3), 'DeepSeaSomnacanth': (950.0, 22.0, True, 2.0)}


def beast_wire(s, path):
    m = re.search(r'/(entity|client/renderer)/(\w+?)(Entity|Renderer)\.java$', path.replace(os.sep, '/'))
    if not m or m.group(2) not in BEASTS:
        return s
    hp, dmg, swim, rad = BEASTS[m.group(2)]
    if m.group(1) == 'client/renderer':
        s = s.replace('this.shadowRadius = 4.0F;', 'this.addRenderLayer(new com.groid.cinematics.added.beast.BeastPose.Layer<>(this));   // GROID 0.250: its pose (movement blend space, action, look), first\n'
                      '      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt\'s wounds, where it was hurt\n'
                      '      this.shadowRadius = %sF * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: its trunk\'s width (was the whole wingspan and tail)' % rad) if not swim else s
        if swim:
            s = re.sub(r'this\.shadowRadius = [\d.]+F;', 'this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt\'s wounds, where it was hurt\n'
                       '      this.shadowRadius = %sF * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: its trunk\'s width (was the whole wingspan and tail)' % rad, s)
        return s.replace('float scale = 1.0F;', 'float scale = 1.0F * com.groid.cinematics.added.beast.BeastScale.K;   // GROID: BeastScale')
    s = s.replace(' implements GeoEntity {', ' implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder {', 1)
    s = s.replace('return false;\n   }', 'return false;   // GROID: a giant: it pushes players out of its box, a player does not shove it (it slid)\n   }', 1)
    s = re.sub(r'   protected void doPush\(Entity entityIn\) \{\n   \}\n\n?', '', s)
    s = re.sub(r'   protected void pushEntities\(\) \{\n   \}\n\n?', '', s)
    s = re.sub(r'(MAX_HEALTH, )[\d.]+D\);', r'\g<1>%sD);   // GROID 0.199: on the pack scale beside the Unnamed beasts' % hp, s)
    s = re.sub(r'(ATTACK_DAMAGE, )[\d.]+D\);', r'\g<1>%sD);' % dmg, s)
    if swim:     # as the Plesioth: its own swim predicate, slower blends
        s = s.replace('new AnimationController(this, "movement", 0, this::movementPredicate)', 'new AnimationController(this, "movement", 5, this::movementPredicate)')
        s = s.replace('new AnimationController(this, "procedure", 0, this::procedurePredicate).setAnimationSpeed(M3hCombat.TEMPO)', 'new AnimationController(this, "procedure", 3, this::procedurePredicate).setAnimationSpeed(M3hCombat.TEMPO)')
    else:
        s = re.sub(r'(private PlayState movementPredicate\(AnimationState event\) \{\n).*?\n   \}\n', r'\1      return com.groid.cinematics.added.beast.BeastGait.movement(this, event);   // GROID: idle, walk or run by its real speed (BeastGait)\n   }\n', s, count=1, flags=re.S)
        s = re.sub(r'      data\.add\(new AnimationController\[\]\{new AnimationController\(this, "movement".*?\n      data\.add\(new AnimationController\[\]\{new AnimationController\(this, "procedure"[^\n]*\n',
                   '      data.add(new AnimationController[]{com.groid.cinematics.added.beast.BeastAnim.Body.of(this, null)});   // GROID 0.250: the action (BeastAnim); its movement is a blend space (BeastPose)\n', s, count=1, flags=re.S)
    parts = """
   // GROID: hit zones on the model's own bones, weak and armored (added/beast/BeastParts)
   private final com.groid.cinematics.added.beast.BeastParts groidParts = com.groid.cinematics.added.beast.BeastParts.of(this);

   public com.groid.cinematics.added.beast.BeastParts groid$parts() {
      return this.groidParts;
   }

   @Override
   public boolean isMultipartEntity() {
      return this.groidParts != null;
   }

   @Override
   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      return this.groidParts == null ? null : this.groidParts.parts();
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      if (this.groidParts != null) this.groidParts.setIds(id);
   }

   @Override
   public boolean isPickable() {
      return this.groidParts == null && super.isPickable();   // the zones take the hits
   }
}
"""
    s = s.rstrip()
    assert s.endswith('}')
    s = s[:-1].rstrip() + '\n' + parts
    if swim and 'import com.groid.cinematics.added.m3h.M3hCombat;' not in s:
        s = s.replace('\nimport ', '\nimport com.groid.cinematics.added.m3h.M3hCombat;\nimport ', 1)
    return s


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
            for pre in (full, short) + tuple(EXTRA_PREFIX.get(full, ())):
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
THEMES = ('khezutheme', 'tundrastorm', 'heathaze', 'blackonslaught', 'vibrantviolence', 'speedstrikeshadow', 'noplaceforhumans', 'kaijuenbu')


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


def copy(src, dst):
    if os.path.exists(dst) and '--force' not in sys.argv:     # 0.255: never overwrite what is there (the shrunk sounds and textures, the re-authored clips)
        return
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


TYPES = {'BOOLEAN': 'Boolean', 'INT': 'Integer', 'STRING': 'String', 'FLOAT': 'Float'}


def post(s, path=None):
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
    if 'StunEffectExpires' in (path or 'StunEffectExpires'):     # 0.255: only there (the ported three's own RoarReset names them)
      s = re.sub(r'\n\s*if \(entity instanceof (Blangonga|DeepSeaSomnacanth|Khezu|Malfestio|YianKutKu)Entity\) \{\n[^\n]*\n\s*\}', '', s)
      s = re.sub(r'import [\w.]+\.entity\.(Blangonga|DeepSeaSomnacanth|Khezu|Malfestio|YianKutKu)Entity;\n', '', s)
    # the melee goal stops at body contact instead of walking onto the target (M3hMeleeGoal); not the tornado's, which should pass through
    if 'public class TornadoEntity ' not in s and 'new MeleeAttackGoal(this' in s:
        s = s.replace('new MeleeAttackGoal(this', 'new M3hMeleeGoal(this')
        s = s.replace('import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;', 'import %s.M3hMeleeGoal;   // GROID: the original\'s MeleeAttackGoal, stopping at body contact' % NEWPKG)
    # Bulldrome, Bullfango and Popo stroll at priority 1, above their melee goal, so they broke off every fight to wander: the stroll goes last
    s = s.replace('this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1.0D));', 'this.goalSelector.addGoal(9, new RandomStrollGoal(this, 1.0D));   // GROID: 1 in the original, above the melee goal: it broke off every fight to wander')
    # the Zamtrios' timer, alone of them, never re-arms its leap's ATK flag while calm, so its first leap always overwrote its roar
    s = s.replace('               entity.getPersistentData().putDouble("ZamtriosLeapTimer", 60.0D);\n               entity.getPersistentData().putDouble("ZamtriosWATimer", 220.0D);', '               entity.getPersistentData().putDouble("ZamtriosLeapTimer", 60.0D);\n               entity.getPersistentData().putDouble("ZamtriosLeapTimerATK", 1.0D);   // GROID: missing in the original (its siblings all reset it): its first leap overwrote its roar\n               entity.getPersistentData().putDouble("ZamtriosWATimer", 220.0D);')
    # the Popo's swing names an animation its file does not have ("attack"; the file's is "popoattack")
    if 'public class PopoEntity ' in s:
        s = s.replace('thenPlay("attack")', 'thenPlay("popoattack")   /* GROID: the original names "attack", which its animation file does not have */')
    s = s.replace('.m_129892_()', '.getCommands()')     # srg_to_moj misses MinecraftServer.getCommands
    # the boss themes are not ported: their plays and stops go (the statements around them stay, now empty)
    themes = '|'.join(THEMES)
    s = re.sub(r'\n[^\n]*(?:playSound|playLocalSound)\([^\n]*"groidcinematics:m3h_(?:%s)"[^\n]*' % themes, '\n   // GROID: boss theme not ported', s)
    s = re.sub(r'\n[^\n]*performPrefixedCommand\([^\n]*stopsound[^\n]*', '\n   // GROID: boss theme not ported', s)
    s = centers(s)
    # generics the decompiler erased
    s = re.sub(r'public class (\w+)Model extends GeoModel \{', r'public class \1Model extends GeoModel<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends GeoEntityRenderer \{', r'public class \1Renderer extends GeoEntityRenderer<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Layer extends GeoRenderLayer \{', r'public class \1Layer extends GeoRenderLayer<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends HumanoidMobRenderer \{', r'public class \1Renderer extends HumanoidMobRenderer<\1Entity, HumanoidModel<\1Entity>> {', s)
    s = s.replace('implements ParticleProvider {', 'implements ParticleProvider<SimpleParticleType> {')
    s = roar_reset(s)
    return tune(s, '/procedures/' in path.replace(os.sep, '/')) if path else s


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


def pattern_temps(s):
    """FernFlower spells `if (x() instanceof T t)` as `U name = x(); if (name instanceof ...)`, borrowing a name the method declares again later
    ("variable agro is already defined"), or with an undeclared `varN`. The temp gets a name of its own up to the real declaration."""
    lines = s.split('\n')
    head = re.compile(r'\s+(public|private|protected)? ?(static )?(final )?\w[\w<>, .?\[\]]* \w+\(.*\) (throws [\w., ]+ )?\{$')
    n = 0
    for i, l in enumerate(lines):
        m = re.match(r'(\s*)(Level|Entity|LivingEntity|Object|Player|LevelAccessor) (\w+) = ', l) or re.match(r'(\s*)()(var\d+) = ', l)
        if not m:
            continue
        name = m.group(3)
        j = i + 1
        while j < len(lines) and not head.match(lines[j]) and not re.search(r'(^|[\s(])(?!(?:return|else|new|case|throw|instanceof|yield)\b)[A-Za-z_][\w<>.,?\[\]]* %s\s*(=(?!=)|;|:)' % name, lines[j]):
            j += 1
        undeclared = not m.group(2)
        if j >= len(lines) or head.match(lines[j]):
            if not undeclared or not re.search(r'\b%s instanceof ' % name, lines[i + 1] if i + 1 < len(lines) else ''):
                continue
            j = i + 2                                   # varN = x(); if (varN instanceof T t): those two lines only
        n += 1
        t = '_pm%d' % n
        lines[i] = re.sub(r'\b%s\b' % name, t, lines[i], count=1)
        if undeclared:
            lines[i] = lines[i].replace(t + ' = ', 'Object ' + t + ' = ', 1)
        for k in range(i + 1, j):
            lines[k] = re.sub(r'(?<![.\w])%s\b' % name, t, lines[k])
        if j < len(lines) and '=' in lines[j] and not head.match(lines[j]):    # the real declaration's own right side still reads the temp
            a, b = lines[j].split('=', 1)
            lines[j] = a + '=' + re.sub(r'(?<![.\w])%s\b' % name, t, b)
    # FernFlower also reuses a slot by its old name: `name = this.level(); if (name instanceof ServerLevel) { ServerLevel s = (ServerLevel)name;` where
    # `name` is now another type (or out of scope). Used on those lines only, it becomes a temp of its own.
    for i, l in enumerate(lines):
        m = re.match(r'(\s*)([a-z]\w*) = ([^;=]+);$', l)
        if not m or i + 1 >= len(lines) or not re.search(r'\b%s instanceof ' % m.group(2), lines[i + 1]):
            continue
        name = m.group(2)
        k = i + 2
        if k < len(lines) and re.match(r'\s*\w[\w.<>]* \w+ = \([\w.<>]+\)%s;$' % name, lines[k]):
            k += 1
        end = k
        while end < len(lines) and not head.match(lines[end]):
            if re.search(r'(?<![.\w])%s\b' % name, lines[end]):
                break
            end += 1
        if end < len(lines) and not head.match(lines[end]):
            continue                                    # used again further on: a real variable, left alone
        n += 1
        t = '_pm%d' % n
        lines[i] = '%sObject %s = %s;' % (m.group(1), t, m.group(3))
        for q in range(i + 1, k):
            lines[q] = re.sub(r'(?<![.\w])%s\b' % name, t, lines[q])
    return '\n'.join(lines)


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


# ---- our tuning (0.186.0): faster, tighter fights; the Java side is M3hCombat ----------------------------------------------------------------------------

PACE = {'AttackTimer': 0.45, 'WATimer': 1.0, 'ProjectileTimer': 1.0, 'LeapTimer': 0.45}   # each clock between attacks, scaled
CLIP = (r'\(\(double\)sourceentity\.level\(\)\.clip\(new ClipContext\(sourceentity\.getEyePosition\(1\.0F\), sourceentity\.getEyePosition\(1\.0F\)\.add\('
        r'sourceentity\.getViewVector\(1\.0F\)\.scale\(10\.0D\)\), Block\.OUTLINE, Fluid\.NONE, sourceentity\)\)\.getBlockPos\(\)\.get%s\(\) - %s\)')


def tune(s, procedure):
    """Faster clocks, animations and hits at M3hCombat.TEMPO, knockback away from the monster, leaps that land beside the target. Idempotent."""
    if procedure:
        # the clocks between attacks: "<Mob><Clock>" set to a literal
        def pace(m):
            was = m.group(3) or m.group(2)       # a second pass re-scales from the original
            for k, f in PACE.items():
                if m.group(1).endswith(k) and float(was) >= 2:
                    v = max(1, round(float(was) * f))
                    return 'putDouble("%s", %d.0D /* GROID: was %s */)' % (m.group(1), v, was) if v != float(was) else 'putDouble("%s", %sD)' % (m.group(1), was)
            return m.group(0)
        s = re.sub(r'putDouble\("(\w+)", ([0-9.]+)D(?: /\* GROID: was ([0-9.]+) \*/)?\)', pace, s)
        # leaps and attacks put the wild assault's (and the projectile's) clock back; at our pace they come often enough that it never ran out: it runs on its own
        if 'TimerProcedure' not in s:
            s = re.sub(r'\w+\.getPersistentData\(\)\.putDouble\("(\w+(?:WA|Projectile)Timer)", [0-9.]+D[^;]*\);', r'/* GROID: \1 is no longer put back here */', s)
        # a target change (every other tick in a fight) runs the roar, the wild assault, the leap and Barioth's flying moves: not while one is playing,
        # which they cut off mid-animation (their hits still landed)
        if 'ROARProcedure {' in s and 'M3hCombat.busy(' not in s:
            s = s.replace('   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {\n'
                          '      if (entity != null && sourceentity != null) {\n',
                          '   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {\n'
                          '      if (entity != null && sourceentity != null) {\n'
                          '         if (M3hCombat.busy(sourceentity)) return;   // GROID: not over a move still playing\n', 1)
        # the freeze (slowness 10) and wild-assault guard (resistance 10) that hold a monster through an animation, at its tempo
        s = re.sub(r'MobEffects\.(MOVEMENT_SLOWDOWN|DAMAGE_RESISTANCE), (\d+), 10,', r'MobEffects.\1, M3hCombat.beat(\2), 10,', s)
        # knockback away from the monster, not along world X by the sign of the victim's X
        s = re.sub(r'if \(entityiterator\.getX\(\) > 0\.0D\) \{\s*entityiterator\.setDeltaMovement\(new Vec3\(-([0-9.]+)D, ([0-9.]+)D, 0\.0D\)\);\s*\} else \{\s*'
                   r'entityiterator\.setDeltaMovement\(new Vec3\(\1D, \2D, 0\.0D\)\);\s*\}', r'M3hCombat.knock(entityiterator, sourceentity, \1, \2);', s)
        # (one of the Zamtrios' throws the first victim, once for each entity in reach, instead of each one hit)
        s = re.sub(r'if \(entity\.getX\(\) > 0\.0D\) \{\s*entity\.setDeltaMovement\(new Vec3\(-([0-9.]+)D, ([0-9.]+)D, 0\.0D\)\);\s*\} else \{\s*'
                   r'entity\.setDeltaMovement\(new Vec3\(\1D, \2D, 0\.0D\)\);\s*\}', r'M3hCombat.knock(entityiterator, sourceentity, \1, \2);', s)
        # the wild assault's pounce lands just inside the monster's front, not with the target dead in its middle (it stood on them after)
        s = s.replace('sourceentity.teleportTo(entity.getX(), entity.getY(), entity.getZ());', 'M3hCombat.pounce(sourceentity, entity);')
        # the Plesioth's wild assault waited for its target to be under water: one on land never was, and the armed assault blocked every other attack
        if 'class PlesiothROARProcedure' in s:
            s = s.replace('if (var10000 && entity.isUnderWater()) {', 'if (var10000) {   // GROID: the original waited for the target to be under water')
        # leaps at the target, not at a point 10 blocks along the view
        s = re.sub(r'sourceentity\.push\(%s / 2\.0D, ([0-9.]+)D, %s / 2\.0D\);' % (CLIP % ('X', 'x'), CLIP % ('Z', 'z')), r'M3hCombat.leap(sourceentity, \1);', s)
    elif 'class SlowRotMoveControl' in s:
        # it turned 5-10 degrees a tick while walking: they circled their targets
        s = s.replace('f9, 5.0F + this.additionalRot * 5.0F));', 'f9, 12.0F + this.additionalRot * 12.0F));   // GROID: 5 + 5 in the original: they circled their targets')
    if 'public class PlesiothEntity ' in s:
        # amphibious: it could only swim along a water path (a target out of water was out of reach for good) and crawled at 5% on land
        s = s.replace('if (this.operation == MoveControl.Operation.MOVE_TO && !PlesiothEntity.this.getNavigation().isDone()) {',
                      'if (this.operation == MoveControl.Operation.MOVE_TO && PlesiothEntity.this.distanceToSqr(this.wantedX, this.wantedY, this.wantedZ) > 0.25D) {   // GROID: any wanted point, not only along a path')
        s = s.replace('PlesiothEntity.this.setSpeed(f1 * 0.05F);', 'PlesiothEntity.this.setSpeed(f1 * 0.5F);   // GROID: 0.05 in the original')
        if 'landNavigation' not in s:
          s = s.replace('''   protected PathNavigation createNavigation(Level world) {
      return new WaterBoundPathNavigation(this, world);
   }''', '''   protected PathNavigation createNavigation(Level world) {
      return new WaterBoundPathNavigation(this, world);
   }

   // GROID: a ground path out of water, the water path in it
   private final PathNavigation landNavigation = new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, this.level());
   private PathNavigation waterNavigation;

   public void aiStep() {
      if (this.waterNavigation == null) this.waterNavigation = this.navigation;
      PathNavigation want = this.isInWater() ? this.waterNavigation : this.landNavigation;
      if (this.navigation != want) {
         this.navigation.stop();
         this.navigation = want;
      }
      super.aiStep();
   }''')
    else:
        # the attack, roar, leap and wild-assault animations at the tempo
        s = re.sub(r'new AnimationController\(this, "procedure", (\d+), this::procedurePredicate\)(?!\.setAnimationSpeed)',
                   r'new AnimationController(this, "procedure", \1, this::procedurePredicate).setAnimationSpeed(M3hCombat.TEMPO)', s)
    if 'M3hCombat.' in s and 'import %s.M3hCombat;' % NEWPKG not in s:
        s = re.sub(r'\n(import )', r'\nimport %s.M3hCombat;\n\1' % NEWPKG, s, count=1)
    return s


def main():
    if '--tune' in sys.argv:          # the tuning alone, over the ported files as they are
        for d, _, fs in os.walk(DEST):
            for f in fs:
                p = os.path.join(d, f)
                if f.startswith('M3h') or not f.endswith('.java'):
                    continue
                s = open(p, encoding='utf8').read()
                t = tune(s, '/procedures/' in p.replace(os.sep, '/'))
                if t != s:
                    with open(p, 'w', encoding='utf8', newline='\n') as o:
                        o.write(t)
                    print('tuned', f)
        return
    if '--assets' in sys.argv:
        assets(sys.argv[1])
        return
    root = os.path.join(sys.argv[1], SRC)
    if '--clean' in sys.argv and os.path.isdir(DEST):
        for d, _, fs in os.walk(DEST):
            for f in fs:
                if f not in ('M3hBoot.java', 'M3hAnimationSync.java', 'M3hMeleeGoal.java', 'M3hCombat.java', 'M3hEntities.java', 'M3hMobEffects.java', 'M3hSounds.java', 'M3hVars.java', 'M3hParticles.java'):
                    os.remove(os.path.join(d, f))
    todo = files(root)
    if '--new' in sys.argv:       # only the files not ported yet: the earlier ones were hand-fixed since (marked GROID), a re-port would overwrite them
        todo = [f for f in todo if not os.path.exists(os.path.join(DEST, f))]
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
            f.write(beast_wire(post(s, p), p) if '--new' in sys.argv else post(s, p))
    print(len(todo), 'files')


if __name__ == '__main__':
    main()
