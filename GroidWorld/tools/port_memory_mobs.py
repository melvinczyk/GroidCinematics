#!/usr/bin/env python3
"""Copies memory-boss mobs from two MCreator mods into com.groid.cinematics.added.<pkg>, the way tools/port_unnamed.py does for the Unnamed Monster:

  ember       Ember and Icicle 0.2.4 (modid ember_and_icicle, All Rights Reserved): the Ice Sentinel and the Fire Gargoyle with their projectiles, the
              Cryo and Eternal Flame effects, their particles. Its encounter scope (vault rewards, resets) and boss music are cut (HAND stubs).
  morebosses  Lu's More Bosses and Mobs 1.3.0 (modid morebosses, All Rights Reserved): the Copper Monstrosity, its Wind Burst and the Oil Engineer it calls.
  cftd        Call From The Depth 1.22.1 (modid callfromthedepth_, AFL-3.0): the Agony Soul, the Marble Guardian (Injured Marble Guard, with its shields),
              the Deep Darkest Spawn (both phases) and what they spawn.

  java -jar forgeflower.jar <jar> <out>; unzip <out>/<jar> -d <out>/src; unzip <jar> 'assets/*' -d <out>/res
  python tools/port_memory_mobs.py <morebosses|cftd> <out>/src [--clean]     (from GroidWorld/)
  python tools/port_memory_mobs.py <morebosses|cftd> <out>/res --assets     geo/, animations/, textures/ under <pfx>/, sounds <pfx>_<event>, names

FernFlower could not decompile seven cftd procedures (the jump and dash moves: `new Vec3; ... .<init>(...)`): decompile them with CFR
(net.fabricmc:cfr 0.1.1 from the Gradle cache, `--jarfilter` on the class names) and copy them over their source before running this. The morebosses
WaveEffect and Wind Burst procedures are rewritten by hand (HAND below: never overwritten).
The registries (<Pfx>Entities, <Pfx>Boot, <Pfx>AnimationSync, ...) are ours, not copied. Fixed by hand where it does not compile (marked GROID).
"""
import json
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from port_m3h import declare, centers, pattern_temps   # the decompiler fixes the M3H port already needed
from port_unnamed import int_bools, copy, dump, TYPES

MODS = {
    'morebosses': dict(
        src='net/mcreator/morebosses', old='net.mcreator.morebosses', new='com.groid.cinematics.added.morebosses', mid='morebosses', pfx='mb', Pfx='Mb',
        main='MorebossesMod', mobs=['CopperMonstrosity', 'OilEngineer'], extra=['entity/WindBurstEntity.java', 'client/renderer/WindBurstRenderer.java'],
        regs=('MorebossesMod', 'MorebossesModEntities', 'MorebossesModItems', 'MorebossesModBlocks', 'MorebossesModMobEffects', 'MorebossesModSounds',
              'MorebossesModVariables', 'MorebossesModParticleTypes', 'MorebossesModMenus', 'MorebossesModTabs', 'MorebossesModBlockEntities',
              'MorebossesModAttributes', 'MorebossesModEnchantments', 'MorebossesModPotions'),
        effects=[], particles=[], blocks=[]),
    'cftd': dict(
        src='net/mcreator/callfromthedepth', old='net.mcreator.callfromthedepth', new='com.groid.cinematics.added.cftd', mid='callfromthedepth_', pfx='cf', Pfx='Cf',
        main='CallfromthedepthMod', mobs=['Agonysoul', 'Injuredmarbleguard', 'Marbleguardshield', 'Marbleguardshieldrepair', 'Deepdarkestspawn',
                                          'Deepdarkestspwansecondphase', 'Jaws', 'Shelterdespair', 'Sheltervenom'],
        extra=['block/EnergyflameBlock.java', 'block/WitherflameBlock.java', 'block/VenomfireBlock.java', 'block/DespairfireBlock.java'] +
              ['client/particle/%sParticle.java' % n for n in ('Energysword', 'SoulFlameLow', 'Screaming', 'Venomshield', 'Venomdrops', 'Soulframe', 'Despairshield', 'Despairdrops')],
        regs=('CallfromthedepthMod', 'CallfromthedepthModEntities', 'CallfromthedepthModItems', 'CallfromthedepthModBlocks', 'CallfromthedepthModMobEffects',
              'CallfromthedepthModSounds', 'CallfromthedepthModVariables', 'CallfromthedepthModParticleTypes', 'CallfromthedepthModMenus',
              'CallfromthedepthModTabs', 'CallfromthedepthModBlockEntities', 'CallfromthedepthModFluids', 'CallfromthedepthModPaintings',
              'CallfromthedepthModEnchantments', 'CallfromthedepthModFluidTypes'),
        effects=['Abyss', 'Venom', 'Despair', 'Alientation'],
        particles=['soulframe', 'soul_flame_low', 'venomdrops', 'despairdrops', 'energysword', 'screaming', 'venomshield', 'despairshield'],
        blocks=['energyflame', 'witherflame', 'venomfire', 'despairfire']),
    'ember': dict(
        src='net/mcreator/emberandicicle', old='net.mcreator.emberandicicle', new='com.groid.cinematics.added.ember', mid='ember_and_icicle', pfx='ei', Pfx='Ei',
        main='EmberAndIcicleMod', mobs=['IceSentinel', 'FireGargoyle', 'ISHighspikeatk', 'ISIceBeamATK', 'ISIceSpike', 'ISMissileProjectile', 'ISSpikeBombProjectile',
                                        'MagmaGargoyleBall', 'FGAMagmaBeam', 'FireTornadoFGA', 'AncientFlameCircle', 'AFGmeteor'],
        extra=['client/renderer/IceSentinelShieldLayer.java', 'client/screens/CryoEffectOverlayOverlay.java'] +
              ['block/AncientMagmaBlockBlock.java', 'block/CryoPipelineBlock.java', 'block/AncientIceCoreBlockBlock.java', 'block/AncientIceRune1Block.java', 'block/AncientIceRune2Block.java', 'block/AncientIceRune3Block.java', 'block/AncientIceRune4Block.java', 'block/AncientIceRune5Block.java', 'block/CryoCrystalClusterBlockBlock.java', 'block/IronGridBlockBlock.java', 'block/MourniteBlockBlock.java', 'block/CryoiciclebaseBlock.java', 'block/CryoiciclefrustBlock.java', 'block/CryoiciclemidBlock.java', 'block/CryoicicletipBlock.java', 'block/CryoiciclemergetipBlock.java', 'block/CryoIceBlockBlock.java', 'block/MourniteTileBlock.java', 'block/MourniteCryoLampBlock.java'] +   # the two boss arenas' blocks (tools/port_ember_arenas.py)
              ['client/particle/%sParticle.java' % n for n in ('AgroFireParticle', 'AncientFlameParticlesp', 'CryoParticle', 'Emberparticle', 'Explosiondiferentparticle',
                                                               'ShieldimpactFG', 'ShieldFGA', 'WhooshFGParticle', 'AgroIceParticle', 'CryoEnergyParticle',
                                                               'Iceexplomparticlebig', 'Iceexplomparticlesmall', 'SteamParticle')],
        stop=['CryosCombatScope', 'BossMusicManager', 'CryosVaultSpatialData', 'CryosVaultSpatialService', 'CryoAerialWatcherPatrolHelper', 'SummonEmberStatueItem',
              'ElementalReactionsHandler', 'FireGargoyleGuardianEntity', 'EmberAttributeRegistration', 'EmberAttributeLimits'],
        regs=('EmberAndIcicleMod', 'EmberAndIcicleModEntities', 'EmberAndIcicleModItems', 'EmberAndIcicleModBlocks', 'EmberAndIcicleModMobEffects', 'EmberAndIcicleModSounds',
              'EmberAndIcicleModVariables', 'EmberAndIcicleModParticleTypes', 'EmberAndIcicleModParticles', 'EmberAndIcicleModMenus', 'EmberAndIcicleModTabs',
              'EmberAndIcicleModBlockEntities', 'EmberAndIcicleModAttributes', 'EmberAndIcicleModEnchantments', 'EmberAndIcicleModPotions', 'EmberAndIcicleModFluids',
              'EmberAndIcicleModFluidTypes', 'EmberAndIcicleModEntityRenderers', 'EmberAndIcicleModPaintings', 'EmberAndIcicleModKeyMappings', 'EntityAnimationFactory'),
        effects=['CryoEffect', 'EternalFlame', 'BlizzardBlindnessPotionEffect'],
        gut=['queuePendingRewardsOnDefeat', 'deliverRewardsForThisBossNow'],   # the Fire Gargoyle's item rewards (its items are not ported; loot is Groid's)
        particles=['agro_fire_particle', 'ancient_flame_particlesp', 'cryo_particle', 'emberparticle', 'explosiondiferentparticle', 'shieldimpact_fg', 'shield_fga',
                   'whoosh_fg_particle', 'agro_ice_particle', 'cryo_energy_particle', 'iceexplomparticlebig', 'iceexplomparticlesmall', 'steam_particle'],
        blocks=['ancient_magma_block', 'cryo_pipeline', 'ancient_ice_core_block', 'ancient_ice_rune_1', 'ancient_ice_rune_2', 'ancient_ice_rune_3', 'ancient_ice_rune_4', 'ancient_ice_rune_5', 'cryo_crystal_cluster_block', 'iron_grid_block', 'mournite_block', 'cryoiciclebase', 'cryoiciclefrust', 'cryoiciclemid', 'cryoicicletip', 'cryoiciclemergetip', 'cryo_ice_block', 'mournite_tile', 'mournite_cryo_lamp', 'istp_block']),
    'creaking': dict(   # The Creaking Forest 1.1.0 by Citron (GPLv3): the Cruncher's fight (creaking_bossfight), what it calls, its boss room's blocks
        src='net/citron/creakingforest', old='net.citron.creakingforest', new='com.groid.cinematics.added.creaking', mid='the_creaking_forest', pfx='ck', Pfx='Ck',
        main='TheCreakingForestMod', mobs=['CreakingBossfight', 'TheCruncher', 'Creakingboss', 'Creaking', 'CreakingHold', 'CreakingTall', 'BossHitentity',
                                            'Locatorentity', 'EmberFly', 'Amberentity', 'LookEntity'],
        extra=['block/%sBlock.java' % b for b in ('CreakingNerves', 'PaleStone', 'Hangingflovers', 'BlockofAmber', 'Paleglowmushroomwall', 'Hangingpalefloversdown',
                                                   'PaleOakStrippedwood', 'RottenPaleLog', 'Paleglowmushroom', 'PaleLeaves', 'Palelog', 'PaleSmoothStone', 'Pale_OakWood',
                                                   'PaleVines', 'PaleVinesDown')] +
              ['client/particle/%sParticle.java' % n for n in ('Creakinglocate', 'CreakingHeartLocate', 'CrekingBreak', 'CreakingHeartBreak', 'Eye', 'PaleLeave', 'Blockofkeepingparticles')],
        stop=['TheCreakingForestModVariables', 'AmberInWoodBlock', 'CreakingHeartBlock'],   # the heart and the amber log are plain blocks here (CkBlocks): no block entity, no GUI
        regs=('TheCreakingForestMod', 'TheCreakingForestModEntities', 'TheCreakingForestModItems', 'TheCreakingForestModBlocks', 'TheCreakingForestModMobEffects',
              'TheCreakingForestModSounds', 'TheCreakingForestModParticleTypes', 'TheCreakingForestModParticles', 'TheCreakingForestModMenus', 'TheCreakingForestModTabs',
              'TheCreakingForestModBlockEntities', 'TheCreakingForestModBiomes', 'TheCreakingForestModCompostableItems', 'TheCreakingForestModEntityRenderers',
              'TheCreakingForestModScreens', 'EntityAnimationFactory', 'ArmorAnimationFactory'),
        effects=['Halucination', 'Contamination'],
        particles=['creakinglocate', 'creaking_heart_locate', 'creking_break', 'creaking_heart_break', 'eye', 'pale_leave', 'blockofkeepingparticles'],
        blocks=['creaking_nerves', 'pale_stone', 'hangingflovers', 'blockof_amber', 'paleglowmushroomwall', 'hangingpalefloversdown', 'pale_oak_strippedwood',
                'rotten_pale_log', 'paleglowmushroom', 'pale_leaves', 'palelog', 'pale_smooth_stone', 'pale_oak_wood', 'amber_in_wood', 'creaking_heart', 'pale_vines', 'pale_vines_down'],
        plain=['amber_in_wood', 'creaking_heart'],
        patch={   # GROID, 2026-11-14 (the owner: it stood still at the start and was not hard at all)
            'procedures/BossFighLookingConditionsProcedure.java': [
                # its melee goal sets the mob aggressive, and this gate then stopped every goal: it stuttered in place. The gate no longer looks at it.
                (r'if \(_mob\.isAggressive\(\)\) \{', 'if (false /* GROID: was _mob.isAggressive(), which its own melee goal sets */) {')],
            'entity/CreakingBossfightEntity.java': [
                (r'new MeleeAttackGoal\(this, 0\.9D, false\)', 'new MeleeAttackGoal(this, 1.25D, false)'),     # it closes in
                (r'Attributes\.MOVEMENT_SPEED, 0\.2D\)', 'Attributes.MOVEMENT_SPEED, 0.27D)'),
                (r'Attributes\.FOLLOW_RANGE, 16\.0D\)', 'Attributes.FOLLOW_RANGE, 48.0D)')],
            'procedures/CreakingBossfightOnEntityTickUpdateProcedure.java': [
                (r'var10000 < 80 &&', 'var10000 < 50 &&'), (r'var10000 == 80 &&', 'var10000 == 50 &&'),   # 2.5 s between its moves, not 4
                (r'AABB\.ofSize\(new Vec3\(x, y \+ 2\.0D, z\), 8\.0D, 8\.0D, 8\.0D\)', 'AABB.ofSize(new Vec3(x, y + 2.0D, z), 11.0D, 8.0D, 11.0D)'),   # its blows reach further
                (r'Math\.random\(\) < 0\.2D', 'Math.random() < 0.45D')]}),   # from afar it acts more often (nerves, ceiling, its Creakings)   # plain logs here (CkBlocks): only the axis
}
C = MODS[sys.argv[1]]
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *C['new'].split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
HAND = {'ember': ('utils/CryosCombatScope.java', 'utils/BossMusicManager.java', 'block/ISTPBlockBlock.java'), 'morebosses': ('WaveEffect.java', 'procedures/CabutoProcedure.java', 'procedures/CargaDeVentoProcedure.java', 'procedures/OilDropProjectileHitsLivingEntityProcedure.java'), 'cftd': (), 'creaking': ('network/TheCreakingForestModVariables.java', 'procedures/CreakingbossOnEntityTickUpdate2Procedure.java', 'procedures/ContaminationOnEffectActiveTickProcedure.java')}[sys.argv[1]]   # rewritten by hand (a decompiled loop that did not compile): never overwritten
OURS = tuple(C['Pfx'] + n + '.java' for n in ('Boot', 'AnimationSync', 'Entities', 'MobEffects', 'Particles', 'Sounds', 'Blocks', 'Attributes'))


def files(root):
    cls = {}
    for d, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                cls[f[:-5]] = os.path.relpath(os.path.join(d, f), root)
    seeds = [m + s for m in C['mobs'] for s in ('Entity', 'Model', 'Renderer')] + [os.path.basename(e)[:-5] for e in C['extra']]
    seeds += [e + 'MobEffect' for e in C['effects']]
    todo, seen = list(seeds), set()
    while todo:
        c = todo.pop()
        if c in seen or c not in cls or c in C['regs'] or c in C.get('stop', ()):
            continue
        seen.add(c)
        for n in set(re.findall(r'\b([A-Z]\w+)\b', open(os.path.join(root, cls[c]), encoding='utf8').read())):
            if n in cls and n not in seen:
                todo.append(n)
    return sorted(cls[c] for c in seen)


def rewrite(s):
    p, P, m = C['pfx'], C['Pfx'], C['main']
    s = s.replace(C['old'], C['new'])
    # the boss drops are items: not ported (loot is Groid's)
    s = re.sub(r'if \(world instanceof ServerLevel(?: _level)?\) \{\s*(?:ServerLevel _level = \(ServerLevel\)world;\s*)?ItemEntity entityToSpawn = new ItemEntity\([^;]*'
               r'%sModItems\.\w+\.get\(\)\)\);(?:\s*entityToSpawn\.\w+\([^)]*\);)*\s*_level\.\w+\(entityToSpawn\);\s*\}' % m[:-3],
               '// GROID: the original dropped one of its items here (items are not ported)', s)
    s = re.sub(r'import [\w.]+\.%sModItems;\n' % m[:-3], '', s)
    for a, b in (('Entities', P + 'Entities'), ('MobEffects', P + 'MobEffects'), ('Blocks', P + 'Blocks'), ('ParticleTypes', P + 'Particles'), ('Attributes', P + 'Attributes'), ('Sounds', P + 'Sounds')):
        s = re.sub(r'\b%s%s\b' % (m, a if m.endswith('Mod') else 'Mod' + a), b, s) if False else re.sub(r'\b%sMod%s\b' % (m[:-3] if m.endswith('Mod') else m, a), b, s)
        s = s.replace(C['new'] + '.init.' + b, C['new'] + '.' + b)
    s = re.sub(r'\b%s\.queueServerWork\b' % m, P + 'Boot.queueServerWork', s)
    s = s.replace('import ' + C['new'] + '.' + m + ';', 'import ' + C['new'] + '.' + P + 'Boot;')
    mid = C['mid']
    s = re.sub(r'new ResourceLocation\("%s", "textures/entities/' % mid, 'new ResourceLocation("groidcinematics", "textures/%s/entities/' % p, s)
    s = re.sub(r'new ResourceLocation\("%s", "(geo|animations)/' % mid, r'new ResourceLocation("groidcinematics", "\1/%s/' % p, s)
    s = re.sub(r'"%s:textures/entities/' % mid, '"groidcinematics:textures/%s/entities/' % p, s)
    s = re.sub(r'"%s:(geo|animations)/' % mid, r'"groidcinematics:\1/%s/' % p, s)
    s = re.sub(r'new ResourceLocation\("%s", "([\w./]+)"\)' % mid, r'new ResourceLocation("groidcinematics", "%s_\1")' % p, s)
    s = re.sub(r'"%s:([\w.]+)"' % mid, r'"groidcinematics:%s_\1"' % p, s)
    s = re.sub(r'(?<=[ =!])%s:([a-z0-9_]+)' % mid, r'groidcinematics:%s_\1' % p, s)   # inside a command string
    s = re.sub(r'new ResourceLocation\("%s", (\w+)\)' % mid, r'new ResourceLocation("groidcinematics", "%s_" + \1)' % p, s)   # a name in a variable (playModSound)
    return s


def typed_bools(s):
    """FernFlower's '(boolean)1': true where the variable is a boolean, 1 where it is an int (the nearest declaration above says which)."""
    out, last = [], 0
    for m in re.finditer(r'(\w+) = \(boolean\)([01]);', s):
        decl = re.findall(r'\b(boolean|int|byte) %s;' % m.group(1), s[:m.start()])
        v = m.group(2)
        val = v if decl and decl[-1] != 'boolean' else ('true' if v == '1' else 'false')
        out.append(s[last:m.start()] + '%s = %s;' % (m.group(1), val))
        last = m.end()
    return ''.join(out) + s[last:]


def split_init(s):
    """FernFlower's split constructor ('Vec3 v = new Vec3; ... v.<init>(a, b, c);'): declare it, then construct it where <init> was."""
    for t, v in set(re.findall(r'(\w+) (\w+) = new \1;', s)):
        s = s.replace('%s %s = new %s;' % (t, v, t), '%s %s;' % (t, v))
        s = s.replace('%s.<init>(' % v, '%s = new %s(' % (v, t))
    return s


def setvals(s):
    """MCreator reuses one '_setval' for each capability write, and each lambda captures it: give every assignment its own final variable."""
    ms = list(re.finditer(r'(?:(double|boolean|String) )?_setval = ', s))
    if not ms or all(m.group(1) for m in ms):
        return s
    out, types = [s[:ms[0].start()]], []
    for k, m in enumerate(ms):
        t = m.group(1) or next((x for x in reversed(types) if x), 'double')
        types.append(t)
        end = ms[k + 1].start() if k + 1 < len(ms) else len(s)
        out.append('%s _setval%d = ' % (t, k) + re.sub(r'\b_setval\b', '_setval%d' % k, s[m.end():end]))
    return ''.join(out)


def final_iterators(s):
    """A split for-each ('Entity entityiterator;' ... '= (Entity)it.next()') is not effectively final: copy it before each queued lambda that reads it."""
    if not re.search(r'\n\s*Entity entityiterator;', s):
        return s
    out, i = [], 0
    for m in re.finditer(r'\n(\s*)(\w+Boot\.queueServerWork\([^\n]*?\(\) -> \{)', s):
        if m.start() < i:
            continue
        depth, j = 1, m.end()
        while depth and j < len(s):
            depth += {'{': 1, '}': -1}.get(s[j], 0)
            j += 1
        body = s[m.end():j]
        if 'entityiterator' not in body:
            continue
        out.append(s[i:m.start()] + '\n%sfinal Entity _ei = entityiterator;\n%s%s%s' % (m.group(1), m.group(1), m.group(2), re.sub(r'\bentityiterator\b', '_ei', body)))
        i = j
    return ''.join(out) + s[i:]


def post(s):
    s = pattern_temps(s)
    s = s.replace('((<undefinedtype>)(new Object() {', '((new Object() {')
    s = re.sub(r'public static final EntityDataAccessor (\w+) = SynchedEntityData\.defineId\((\w+)\.class, EntityDataSerializers\.(\w+)\)',
               lambda m: 'public static final EntityDataAccessor<%s> %s = SynchedEntityData.defineId(%s.class, EntityDataSerializers.%s)' % (TYPES[m.group(3)], m.group(1), m.group(2), m.group(3)), s)
    s = declare(s)
    # the declare() fix wrongly types a catch parameter: drop the declaration
    for v in set(re.findall(r'catch \(\w+ (var\d+)\)', s)):
        s = re.sub(r'\n\s*\w+ %s;   // GROID[^\n]*' % v, '', s)
    s = int_bools(s)
    if 'import net.minecraft.world.entity.ai.control.MoveControl.Operation;' in s:
        s = s.replace('import net.minecraft.world.entity.ai.control.MoveControl.Operation;\n', '')
        s = re.sub(r'(?<![\w.])Operation\.', 'MoveControl.Operation.', s)
        if 'import net.minecraft.world.entity.ai.control.MoveControl;' not in s:
            s = s.replace('\nimport ', '\nimport net.minecraft.world.entity.ai.control.MoveControl;\nimport ', 1)
    s = s.replace('.m_129892_()', '.getCommands()').replace('.m_129785_()', '.getAllLevels()')
    s = s.replace('.orElse((Object)null)', '.orElse(null)')
    s = re.sub(r'\b\w+\.getItem\(\) == \w+ModItems\.\w+\.get\(\)', 'false /* GROID: its items are not ported */', s)
    s = typed_bools(s)
    s = split_init(s)
    s = setvals(s)
    s = final_iterators(s)
    s = re.sub(r'Property _level = (.*);\n(\s*)if \(_level instanceof IntegerProperty\) \{\n(\s*)IntegerProperty (\w+) = \(IntegerProperty\)_level;',
               r'Property _prop = \1;\n\2if (_prop instanceof IntegerProperty) {\n\3IntegerProperty \4 = (IntegerProperty)_prop;', s)   # a block property named like the level
    s = re.sub(r'UnmodifiableIterator _property = (.*?);\n(\s*)while\(_property\.hasNext\(\)\) \{\n(.*?)_property\.next\(\)',
               r'UnmodifiableIterator _props = \1;\n\2while(_props.hasNext()) {\n\3_props.next()', s)   # a block state copy loop that reuses the name
    s = re.sub(r'new NearestAttackableTargetGoal\(this, (\w+)\.class, (\d+), (true|false), (true|false), this::', r'new NearestAttackableTargetGoal<>(this, \1.class, \2, \3, \4, this::', s)
    s = re.sub(r'for\(([\w.]+) (\w+) : new ArrayList\(', r'for(\1 \2 : new ArrayList<\1>(', s)
    for g in C.get('gut', ()):   # a void method the port does not want: returns at once
        s = re.sub(r'(\n([ \t]+)(?:private |public |protected )?(?:static )?void %s\([^)]*\) \{)' % g, r'\1\n\2   if (true) return;   // GROID: cut (see tools/port_memory_mobs.py)', s)
    for gone in [g for g in C.get('stop', ()) if not any(h.endswith('/%s.java' % g) for h in HAND)]:   # a cut class named in an instanceof chain (EmberCCManager's list of its own casts)
        s = re.sub(r'import [\w.]+\.%s;\n' % gone, '', s)
        s = re.sub(r' && !\(\w+ instanceof %s\)' % gone, '', s)
    s = re.sub(r'(?<![\w)])_level\.sendParticles\(', '((net.minecraft.server.level.ServerLevel)_level).sendParticles(', s)   # CFR reuses one Level variable
    s = re.sub(r'for\(Entity (\w+) : new ArrayList\((\w+)\.(players|m_6907_)\(\)\)\)', r'for(Entity \1 : new ArrayList<Entity>(\2.players()))', s)   # the decompiler's raw list
    s = re.sub(r'\n(\s+)_center = new Vec3', r'\n\1Vec3 _center = new Vec3', s)
    s = centers(s)
    s = re.sub(r'public class (\w+)Model extends GeoModel \{', r'public class \1Model extends GeoModel<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends GeoEntityRenderer \{', r'public class \1Renderer extends GeoEntityRenderer<\1Entity> {', s)
    s = re.sub(r'public class (\w+)Renderer extends EntityRenderer \{', r'public class \1Renderer extends EntityRenderer<\1Entity> {', s)
    s = s.replace('implements ParticleProvider {', 'implements ParticleProvider<SimpleParticleType> {')
    return s


def assets(res):
    a = os.path.join(res, 'assets', C['mid'])
    ours = os.path.join(RES, 'assets', 'groidcinematics')
    p = C['pfx']
    java = ''
    for d, _, fs in os.walk(DEST):
        for f in fs:
            java += open(os.path.join(d, f), encoding='utf8').read()
    for kind, ext in (('geo', '.geo.json'), ('animations', '.animation.json')):
        for n in sorted(set(re.findall(r'"%s/%s/([a-z0-9_]+)%s' % (kind, p, re.escape(ext)), java))):
            copy(os.path.join(a, kind, n + ext), os.path.join(ours, kind, p, n + ext))
    tex = set(re.findall(r'setTexture\("([a-z0-9_]+)"\)', java)) | set(re.findall(r'define\(TEXTURE, "([a-z0-9_]+)"\)', java))
    tex |= set(re.findall(r'(?:Texture|texture)\w*\("([a-z0-9_]+)"\)', java))
    tex |= set(re.findall(r'textures/%s/entities/([a-z0-9_]+)\.png' % p, java))   # glow layers, shields: named by path
    for n in sorted(tex):
        for ext in ('.png', '.png.mcmeta'):
            src = os.path.join(a, 'textures', 'entities', n + ext)
            if os.path.exists(src):
                copy(src, os.path.join(ours, 'textures', p, 'entities', n + ext))
            elif ext == '.png':
                print('MISSING texture', n)
    mid = C['mid']
    for pn in C['particles']:   # definitions cf_<name>, sprites under textures/particle/<pfx>/
        d = json.load(open(os.path.join(a, 'particles', pn + '.json'), encoding='utf8'))
        d['textures'] = ['groidcinematics:%s/%s' % (p, t.split(':', 1)[-1]) for t in d['textures']]
        for t in d['textures']:
            n = t.split('/', 1)[1]
            for ext in ('.png', '.png.mcmeta'):
                if os.path.exists(os.path.join(a, 'textures', 'particle', n + ext)):
                    copy(os.path.join(a, 'textures', 'particle', n + ext), os.path.join(ours, 'textures', 'particle', p, n + ext))
        os.makedirs(os.path.join(ours, 'particles'), exist_ok=True)
        dump(d, os.path.join(ours, 'particles', '%s_%s.json' % (p, pn)))
    for bn in C['blocks']:   # blockstates and every model they name, as <pfx>_<name>; textures under textures/block/<pfx>/
        raw = open(os.path.join(a, 'blockstates', bn + '.json'), encoding='utf8').read()
        models = sorted(set(re.findall(r'"%s:(block|custom)/([a-z0-9_]+)"' % mid, raw)))   # custom/: the mod's hand-made block models
        raw = re.sub(r'"%s:block/([a-z0-9_]+)"' % mid, r'"groidcinematics:block/%s_\1"' % p, raw)
        raw = re.sub(r'"%s:custom/([a-z0-9_]+)"' % mid, r'"groidcinematics:block/%s_custom_\1"' % p, raw)
        bs = json.loads(raw)
        if bn in C.get('plain', ()):   # registered as a plain log here: keep the first 'blockstate' variant per axis
            bs['variants'] = {k.replace(',blockstate=0', ''): v for k, v in bs['variants'].items() if k.endswith(',blockstate=0')}
        dump(bs, os.path.join(ours, 'blockstates', '%s_%s.json' % (p, bn)))
        for kd, mn in models:
            md = json.load(open(os.path.join(a, 'models', kd, mn + '.json'), encoding='utf8'))
            if kd == 'custom':
                mn = 'custom_' + mn
            if md.get('parent', '').startswith(mid + ':block/'):
                md['parent'] = 'groidcinematics:block/%s_%s' % (p, md['parent'].split('/', 1)[1])
            elif md.get('parent', '').startswith(mid + ':custom/'):   # a hand-made model as parent: copy it too, its textures moved like ours
                cn = md['parent'].split('/', 1)[1]
                cm = json.load(open(os.path.join(a, 'models', 'custom', cn + '.json'), encoding='utf8'))
                for k, v in list(cm.get('textures', {}).items()):
                    if isinstance(v, str) and v.startswith(mid + ':'):
                        n = v.split('/', 1)[1]
                        cm['textures'][k] = 'groidcinematics:block/%s/%s' % (p, n)
                        for ext in ('.png', '.png.mcmeta'):
                            if os.path.exists(os.path.join(a, 'textures', 'block', n + ext)):
                                copy(os.path.join(a, 'textures', 'block', n + ext), os.path.join(ours, 'textures', 'block', p, n + ext))
                dump(cm, os.path.join(ours, 'models', 'block', '%s_custom_%s.json' % (p, cn)))
                md['parent'] = 'groidcinematics:block/%s_custom_%s' % (p, cn)
            for k, v in list(md.get('textures', {}).items()):
                if v.startswith(mid + ':'):
                    n = v.split('/', 1)[1]
                    md['textures'][k] = 'groidcinematics:block/%s/%s' % (p, n)
                    for ext in ('.png', '.png.mcmeta'):
                        if os.path.exists(os.path.join(a, 'textures', 'block', n + ext)):
                            copy(os.path.join(a, 'textures', 'block', n + ext), os.path.join(ours, 'textures', 'block', p, n + ext))
            dump(md, os.path.join(ours, 'models', 'block', '%s_%s.json' % (p, mn)))
    theirs = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))
    ids = set(re.findall(r'"groidcinematics:%s_([a-z0-9_.]+)"' % p, java)) | set(re.findall(r'ResourceLocation\("groidcinematics", "%s_([a-z0-9_.]+)"\)' % p, java))
    ids |= {n for n in re.findall(r'"([a-z0-9_.]+)"', java) if n in theirs and 'music' not in n}   # names passed to a helper (playModSound("isaction1", ...))
    for kind in ('animations',):                                                                 # GeckoLib sound keyframes
        for n in set(re.findall(r'"%s/%s/([a-z0-9_]+)\.animation\.json' % (kind, p), java)):
            f = os.path.join(a, kind, n + '.animation.json')
            if os.path.exists(f):
                ids |= {e.split(':')[-1] for e in re.findall(r'"effect"\s*:\s*"([^"]+)"', open(f, encoding='utf8').read()) if e.split(':')[-1] in theirs}
    ids = sorted(ids)
    path = os.path.join(ours, 'sounds.json')
    snd = json.load(open(path, encoding='utf8'))
    for k in [k for k in snd if k.startswith(p + '_')]:
        del snd[k]
    tl = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    events = []
    for i in ids:
        if i not in theirs:
            continue
        out = []
        for e in theirs[i]['sounds']:
            e = dict(e) if isinstance(e, dict) else {'name': e}
            q = e['name'].split(':', 1)[-1]
            copy(os.path.join(a, 'sounds', q + '.ogg'), os.path.join(ours, 'sounds', p, q + '.ogg'))
            e['name'] = 'groidcinematics:%s/%s' % (p, q)
            out.append(e)
        ev = dict(theirs[i], sounds=out)
        sub = ev.get('subtitle')
        if sub and sub in tl:
            ev['subtitle'] = 'subtitles.%s_%s' % (p, i)
        else:
            ev.pop('subtitle', None)
        snd['%s_%s' % (p, i)] = ev
        events.append(i)
    dump(snd, path)
    ents = re.findall(r'register\("([a-z_]+)"', open(os.path.join(DEST, C['Pfx'] + 'Entities.java'), encoding='utf8').read())
    lang_path = os.path.join(ours, 'lang', 'en_us.json')
    lang = json.load(open(lang_path, encoding='utf8'))
    for k in [k for k in lang if '.%s_' % p in k or k.startswith('subtitles.%s_' % p)]:
        del lang[k]
    for e in ents:
        if 'entity.%s.%s' % (C['mid'], e) in tl:
            lang['entity.groidcinematics.%s_%s' % (p, e)] = tl['entity.%s.%s' % (C['mid'], e)]
    for i in events:
        sub = theirs[i].get('subtitle')
        if sub and sub in tl:
            lang['subtitles.%s_%s' % (p, i)] = tl[sub]
    dump(lang, lang_path)
    print(len(events), 'sound events (%sSounds.EVENTS must list them):' % C['Pfx'], ' '.join('"%s"' % e for e in events))


def main():
    if '--assets' in sys.argv:
        assets(sys.argv[2])
        return
    root = os.path.join(sys.argv[2], C['src'])
    if '--clean' in sys.argv and os.path.isdir(DEST):
        for d, _, fs in os.walk(DEST):
            for f in fs:
                if f not in OURS and os.path.relpath(os.path.join(d, f), DEST) not in HAND:
                    os.remove(os.path.join(d, f))
    todo = files(root)
    todo = [r for r in todo if r not in HAND]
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
        s = post(s)
        for a, b in C.get('patch', {}).get(rel.replace(os.sep, '/'), ()):
            s2 = re.sub(a, b, s)
            if s2 == s: raise SystemExit('patch missed: %s %s' % (rel, a))
            s = s2
        with open(p, 'w', encoding='utf8', newline='\n') as f:
            f.write(s)
    print(len(todo), 'files')


if __name__ == '__main__':
    main()
