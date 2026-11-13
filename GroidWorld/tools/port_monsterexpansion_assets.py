#!/usr/bin/env python3
"""Resources for the ported Monster Expansion mobs (Saksolm, All Rights Reserved, ported with the author's permission; docs/notices/NOTICE-monsterexpansion.txt).

  python tools/port_monsterexpansion_assets.py <unzipped mod jar> [--clean]      (from GroidWorld/)

Only what Skrythe, Rhyza, Rakoth, Leivekilth, their tails and attack effects use: entity textures, the shockwave effect texture, the effect icons, the sounds
their events name (the fight themes are left out), the particles, the distortion shaders. Goes through tools/port_mod_assets.py (textures and sounds land under a
`monsterexpansion` sub folder, which MonsterExpansion.id knows); particles and shaders are placed by hand here, because the particle atlas and the shader loader
read fixed paths:

  particles/monsterexpansion_<name>.json  textures/particle/monsterexpansion/<sprite>.png      sprite "groidcinematics:monsterexpansion/<sprite>"
  shaders/{core,post,program}/<name>      with "monsterexpansion:" in their json turned into "groidcinematics:"
"""
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, '..', 'src', 'main')
JAVA = os.path.join(SRC, 'java', 'com', 'groid', 'cinematics', 'added', 'monsterexpansion')
RES = os.path.join(SRC, 'resources', 'assets', 'groidcinematics')
KEEP_TEX = re.compile(r'^(skrythe|rhyza|rakoth|leivekilth|ice_spike|tar_slug|distortion_orb|sound_sphere|supercooled_orb)')
SHADERS = {'core': ['particle_refraction', 'rendertype_distortion_entity', 'rendertype_distortion_particle', 'rendertype_entity_refraction'],
           'post': ['distortion_field', 'tunnel_blur'], 'program': ['distortion_field', 'tunnel']}


def registered(file, pat):
    return re.findall(pat, open(os.path.join(JAVA, file), encoding='utf8').read())


def main():
    jar = os.path.abspath(sys.argv[1])
    a = os.path.join(jar, 'assets', 'monsterexpansion')
    sounds = registered('sounds/ModSounds.java', r'SOUND_EVENTS\.register\("([a-z_0-9]+)"')
    entities = registered('entity/ModEntities.java', r'ENTITIES\.register\("([a-z_0-9]+)"')
    effects = registered('effect/ModEffects.java', r'MOB_EFFECTS\.register\("([a-z_0-9]+)"')
    particles = registered('particles/ModParticles.java', r'PARTICLES\.register\("([a-z_0-9]+)"')
    tmp = tempfile.mkdtemp(prefix='me_filtered_')
    t = os.path.join(tmp, 'assets', 'monsterexpansion')
    os.makedirs(os.path.join(t, 'textures', 'entity'))
    for f in os.listdir(os.path.join(a, 'textures', 'entity')):
        if f.endswith('.png') and KEEP_TEX.match(f):
            shutil.copy(os.path.join(a, 'textures', 'entity', f), os.path.join(t, 'textures', 'entity', f))
    for d in ('effect', 'mob_effect'):
        shutil.copytree(os.path.join(a, 'textures', d), os.path.join(t, 'textures', d))
    # sounds: the events of ModSounds, and the files they name
    sj = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))
    keep = {k: v for k, v in sj.items() if k in sounds}
    os.makedirs(os.path.join(t, 'sounds'))
    for ev in keep.values():
        for s in ev['sounds']:
            name = s if isinstance(s, str) else s['name']
            p = name.split(':', 1)[1]
            src = os.path.join(a, 'sounds', p + '.ogg')
            if os.path.exists(src):
                os.makedirs(os.path.dirname(os.path.join(t, 'sounds', p)), exist_ok=True)
                shutil.copy(src, os.path.join(t, 'sounds', p + '.ogg'))
            else:
                print('missing sound file', p)
    json.dump(keep, open(os.path.join(t, 'sounds.json'), 'w', encoding='utf8'), indent=2)
    # lang: entity and effect names and the subtitles
    lang = json.load(open(os.path.join(a, 'lang', 'en_us.json'), encoding='utf8'))
    os.makedirs(os.path.join(t, 'lang'))
    json.dump({k: v for k, v in lang.items() if re.match(r'(entity|subtitle)\.monsterexpansion\.', k) or re.match(r'effect\.monsterexpansion\.[a-z_]+$', k)},
              open(os.path.join(t, 'lang', 'en_us.json'), 'w', encoding='utf8'), indent=2)
    names = ','.join(entities + effects + particles)
    r = subprocess.run([sys.executable, os.path.join(HERE, 'port_mod_assets.py'), tmp, 'monsterexpansion', 'monsterexpansion', '--names', names], capture_output=True, text=True)
    print(r.stdout[-1500:], r.stderr[-800:])
    # particles
    os.makedirs(os.path.join(RES, 'particles'), exist_ok=True)
    os.makedirs(os.path.join(RES, 'textures', 'particle', 'monsterexpansion'), exist_ok=True)
    for f in os.listdir(os.path.join(a, 'particles')):
        pj = json.load(open(os.path.join(a, 'particles', f), encoding='utf8'))
        pj['textures'] = [x.replace('monsterexpansion:', 'groidcinematics:monsterexpansion/') for x in pj['textures']]
        for x in pj['textures']:
            for ext in ('.png', '.png.mcmeta'):
                src = os.path.join(a, 'textures', 'particle', x.split('/', 1)[1] + ext)
                if os.path.exists(src):
                    shutil.copy(src, os.path.join(RES, 'textures', 'particle', 'monsterexpansion', os.path.basename(src)))
        json.dump(pj, open(os.path.join(RES, 'particles', f), 'w', encoding='utf8'), indent=2)
    # shaders
    for kind, files in SHADERS.items():
        os.makedirs(os.path.join(RES, 'shaders', kind), exist_ok=True)
        for n in files:
            for f in os.listdir(os.path.join(a, 'shaders', kind)):
                if f.rsplit('.', 1)[0] == n:
                    raw = open(os.path.join(a, 'shaders', kind, f), 'rb').read()
                    if f.endswith('.json'):
                        raw = raw.replace(b'monsterexpansion:', b'groidcinematics:')
                    open(os.path.join(RES, 'shaders', kind, f), 'wb').write(raw)
    shutil.rmtree(tmp)


if __name__ == '__main__':
    main()
