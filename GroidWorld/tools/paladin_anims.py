#!/usr/bin/env python3
"""The Possessed Paladin's own animation clips (Java AnimationDefinitions in Legendary Monsters), decompiled with ForgeFlower and parsed
the way bb_hadean.py does, so gen_armor.py can copy the boss's cape and wing motion.

  python tools/paladin_anims.py                  lists the clips and which bones each moves
  python tools/paladin_anims.py <class> <field>  the keyframes of one clip, as JSON
"""
import glob
import json
import os
import re
import subprocess
import sys
import zipfile

import bb_hadean as H

ROOT = H.ROOT
CACHE = os.path.join(ROOT, 'tools', '.cache', 'paladin_anim')
JAR = glob.glob(os.path.join(ROOT, '..', 'libs', 'legendarymonsters-*.jar'))[-1]
PKG = 'net/miauczel/legendary_monsters/entity/'
CLASSES = {'New': PKG + 'AnimatedMonster/Animations/PossessedArmor/PossessedPaladin/NewPosessedPaladinAnimations',
           'Old': PKG + 'animations/PosessedPaladinAnimations'}
for i in range(1, 6):
    CLASSES[str(i)] = PKG + f'AnimatedMonster/Animations/PossessedArmor/PossessedPaladin/PossessedPaladinAnimations{i}'


def decompile():
    dec = os.path.join(CACHE, 'dec')
    if os.path.exists(dec) and os.listdir(dec):
        return dec
    src = os.path.join(CACHE, 'classes')
    os.makedirs(dec, exist_ok=True)
    with zipfile.ZipFile(JAR) as z:
        for p in CLASSES.values():
            z.extract(p + '.class', src)
    ff = [f for f in glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar')) if f.endswith('.jar')]
    java = os.environ.get('JAVA_HOME', '') + '/bin/java' if os.environ.get('JAVA_HOME') else 'java'
    for p in {os.path.dirname(p) for p in CLASSES.values()}:
        subprocess.run([java, '-jar', ff[0], '-dgs=1', os.path.join(src, p), dec], check=True, capture_output=True)
    return dec


def source(key):
    return os.path.join(decompile(), os.path.basename(CLASSES[key]) + '.java')


def clips():
    out = {}
    for k in CLASSES:
        if os.path.exists(source(k)):
            for m in re.finditer(r'AnimationDefinition (\w+) =', open(source(k)).read()):
                out[f'{k}.{m.group(1)}'] = (k, m.group(1))
    return out


def parse(key, field):
    H.decompile = lambda: decompile()
    s = open(source(key)).read()
    i = s.index('AnimationDefinition ' + field + ' =')
    body = s[i:s.index(';\n', i)]
    length = float(re.search(r'm_232275_\(([-\d.E]+)F\)', body).group(1))
    loop = 'm_232274_()' in body
    bones = {}
    for bone, target, kfs in H.CH.findall(body):
        chan = {'f_232250_': 'position', 'f_232251_': 'rotation', 'f_232252_': 'scale'}[target]
        pts = [(float(t), [float(x), float(y), float(z)], 'catmullrom' if it == 'f_232230_' else 'linear') for t, _, x, y, z, it in H.KF.findall(kfs)]
        bones.setdefault(bone, {})[chan] = pts
    return length, loop, bones


if __name__ == '__main__':
    if len(sys.argv) == 3:
        print(json.dumps(parse(sys.argv[1], sys.argv[2])))
    else:
        for name, (k, f) in clips().items():
            try:
                ln, lp, b = parse(k, f)
            except Exception as e:
                print(name, 'ERR', e); continue
            print(name, ln, 'loop' if lp else '', [x for x in b if any(w in x.lower() for w in ('wing', 'cape', 'lower'))])
