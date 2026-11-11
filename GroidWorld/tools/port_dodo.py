#!/usr/bin/env python3
"""Ports Dodo's Mobs' Dead Horn (dodosmobs 1.0.1 beta, Forge 1.20.1) into com.groid.cinematics.added.dodo: the boss, its keyframe model and animations,
the Cataclysm-style machinery it stands on (internal animation monster, its goals, falling blocks, screen shake, wither breath, ring particle) and its
assets. The mod's other bosses (Bone Chimera, Lizardman Guardian, Mecha Dino), items, structures and world gen are left out.

  java -jar forgeflower.jar "Dodos Mobs 1.0.1 beta.jar" <out>; unzip into <out>/src; python tools/srg_to_moj.py --apply <out>/src
  python tools/port_dodo.py <out>/src [--clean]          code (registries are ours: DodoBoot, by hand)
  python tools/port_dodo.py <unzipped jar> --assets      textures, sounds (dodosmobs namespace kept), particles
"""
import json, os, re, shutil, sys

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'groid', 'cinematics', 'added', 'dodo')
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
OLD, NEW = 'com.github.dodo.dodosmobs', 'com.groid.cinematics.added.dodo'
CLASSES = '''client.animation.Dead_Horn_Animation client.animation.Dead_Horn_Animation2 client.model.entity.Dead_Horn_Model client.particle.RingParticle
client.render.entity.Cm_Falling_Block_Renderer client.render.entity.DeadRiderLayer client.render.entity.Dead_Horn_Renderer client.render.entity.RendererNull
client.tool.ControlledAnimation entity.AI.EntityAINearestTarget3D entity.AI.HurtByNearestTargetGoal entity.InternalAnimationMonster.AI.InternalAttackGoal
entity.InternalAnimationMonster.AI.InternalMoveGoal entity.InternalAnimationMonster.AI.InternalStateGoal entity.InternalAnimationMonster.IABossMonsters.Dead_Horn_Entity
entity.InternalAnimationMonster.IABossMonsters.IABoss_monster entity.InternalAnimationMonster.Internal_Animation_Monster entity.effect.Cm_Falling_Block_Entity
entity.effect.EntityWitherBreath entity.effect.ScreenShake_Entity entity.etc.Animation_Monsters entity.etc.IHoldEntity entity.etc.SmartBodyHelper2
entity.etc.path.CMPathFinder entity.etc.path.CMPathNavigateGround util.CMMathUtil'''.split()


def code(root, clean):
    if clean and os.path.isdir(JAVA):
        shutil.rmtree(JAVA)
    for c in CLASSES:
        src = os.path.join(root, *OLD.split('.'), *c.split('.')) + '.java'
        out = os.path.join(JAVA, *c.split('.')) + '.java'
        if os.path.exists(out) and not clean:
            continue
        os.makedirs(os.path.dirname(out), exist_ok=True)
        s = open(src, encoding='utf-8').read().replace(OLD, NEW)
        open(out, 'w', encoding='utf-8').write(s)
    print(len(CLASSES), 'classes ->', JAVA)


def assets(root):
    a = os.path.join(root, 'assets', 'dodosmobs')
    n = 0
    for sub, keep in (('textures/entity', ('dead_horn',)), ('textures/particle', ('',)), ('sounds', ('',))):
        s = os.path.join(a, sub)
        for dp, _, fs in os.walk(s):
            for fn in fs:
                if not any(k in fn for k in keep):
                    continue
                out = os.path.join(RES, 'assets', 'dodosmobs', os.path.relpath(os.path.join(dp, fn), a))
                os.makedirs(os.path.dirname(out), exist_ok=True)
                shutil.copyfile(os.path.join(dp, fn), out)
                n += 1
    sj = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf-8'))
    snd = json.load(open(os.path.join(RES, 'assets', 'groidcinematics', 'sounds.json'), encoding='utf-8'))
    for k, v in sj.items():
        v['sounds'] = [x if isinstance(x, dict) or ':' in x else 'dodosmobs:' + x for x in v['sounds']]
        for x in v['sounds']:
            if isinstance(x, dict) and ':' not in x['name']:
                x['name'] = 'dodosmobs:' + x['name']
        snd['dodo/' + k] = v
    json.dump(snd, open(os.path.join(RES, 'assets', 'groidcinematics', 'sounds.json'), 'w', encoding='utf-8'), indent=2)
    pf = os.path.join(a, 'particles', 'ring.json')
    if os.path.exists(pf):
        d = json.load(open(pf, encoding='utf-8'))
        d['textures'] = [t if ':' in t else 'dodosmobs:' + t for t in d['textures']]
        json.dump(d, open(os.path.join(RES, 'assets', 'groidcinematics', 'particles', 'dodo_ring.json'), 'w'), indent=2)
    print(n, 'asset files')


if __name__ == '__main__':
    if '--assets' in sys.argv:
        assets(sys.argv[1])
    else:
        code(sys.argv[1], '--clean' in sys.argv)
