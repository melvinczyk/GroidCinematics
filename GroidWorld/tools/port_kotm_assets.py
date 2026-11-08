#!/usr/bin/env python3
"""Resources of the ported KOTM mobs (docs/THIRD_PARTY.md): only what the mobs in added/kotm use.

  python tools/port_kotm_assets.py <dir holding the unzipped jars: grug/ sharp/ earth/ kc/ gum/ m3h/, each the jar's root;
  a mod's folder left out keeps what it has>    (from GroidWorld/)

Models, animations and textures named in FILES go to geo/kotm/<modkey>/, animations/kotm/<modkey>/ and textures/kotm/<modkey>/entities/. Sounds: every
KotmRegistry.sound("<modkey>", "<event>") in the Java becomes the event kotm_<modkey>_<event> with its files in sounds/kotm/<modkey>/, merged into our sounds.json. Run it again after adding a sound.
"""
import glob
import json
import os
import re
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
MAIN = os.path.join(HERE, '..', 'src', 'main')
RES = os.path.join(MAIN, 'resources', 'assets', 'groidcinematics')
JAVA = os.path.join(MAIN, 'java', 'com', 'groid', 'cinematics', 'added', 'kotm')
NS = {'grug': 'kotm_grugantuar', 'sharp': 'kotmsharpsweet', 'earth': 'kotm_earth_and_water', 'kc': 'kc', 'gum': 'king_gumborah', 'm3h': 'mhheavenandhell'}
# modkey -> (geo and animation names, texture names without .png; a trailing * is a prefix)
FILES = {
    'grug': (['grugantuar'], ['grugantuar', 'grugantuar25', 'grugantuar50', 'grugantuar75', 'grugantuar_e']),
    'sharp': (['thedragan', 'dragan_arms', 'nectra'], ['dragan', 'dragan_better*', 'dragan_e', 'dragam_arm', 'dragan_arm_e', 'nectra*']),
    'earth': (['anglopine', 'titanosalmon'], ['the_anglopine*', 'titansalmon*']),
    'kc': (['anguirus_fish', 'fish_nectra', 'kinghog', 'nostarioncompletecherry', 'gumpzilla', 'lucimus', 'oxuwar', 'vissiyah', 'vissiyah_one', 'vissiyah_two', 'vissiyah_three', 'fallingstar'],
           ['snifferous*', 'nectra_queen*', 'kinghog*', 'nostarion*', 'grumpzilla*', 'lucitex*', 'jet_jag*', 'des_*', 'star']),
    'gum': ([], ['*']),
    'm3h': (['arzurosremaster', 'bariothremaster', 'basariosremaster', 'bulldrome', 'nargacugaremaster', 'plesiothremaster', 'poporemaster', 'rhenokaikaremaster',
             'tetsucabraremaster', 'uragaanremaster', 'zamtriosremaster'],
            ['arzurosremaster*', 'arzurosrage*', 'bariothremaster*', 'bariothrage*', 'basariosremaster*', 'basariosrage*', 'bulldromeremaster*', 'nargacugatextureremaster',
             'nargacugaragetextureremaster', 'plesiothremaster*', 'plesiothrage*', 'popotexture', 'rhenokaikaremaster*', 'rhenokaikarage*', 'tetsucabraremaster*',
             'tetsucabrarage*', 'uragaanremaster*', 'uragaanrage*', 'zamtriosremaster*', 'zamtriosrage*']),
}


def copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


def main():
    root = os.path.abspath(sys.argv[1])
    present = {k for k in FILES if os.path.isdir(os.path.join(root, k))}   # a mod left out keeps the files it has
    for key, (models, textures) in FILES.items():
        if key not in present:
            continue
        a = os.path.join(root, key, 'assets', NS[key])
        for m in models:
            copy(os.path.join(a, 'geo', m + '.geo.json'), os.path.join(RES, 'geo', 'kotm', key, m + '.geo.json'))
            copy(os.path.join(a, 'animations', m + '.animation.json'), os.path.join(RES, 'animations', 'kotm', key, m + '.animation.json'))
        for d in ('entities', 'entity'):
            for f in glob.glob(os.path.join(a, 'textures', d, '*.png')):
                n = os.path.basename(f)[:-4]
                if any(t == '*' or n == t or (t.endswith('*') and n.startswith(t[:-1])) for t in textures):
                    copy(f, os.path.join(RES, 'textures', 'kotm', key, 'entities', n + '.png'))

    # King Gumborah's baked model and particles (not GeckoLib; the particle atlas reads fixed paths)
    gum = os.path.join(root, 'gum')
    if 'gum' in present:
        copy(os.path.join(gum, 'king-gumborah-models', 'king_gumborah.json'), os.path.join(RES, 'kotm_gum_models', 'king_gumborah.json'))
        for f in glob.glob(os.path.join(gum, 'assets', 'king_gumborah', 'particles', '*.json')):
            d = json.load(open(f, encoding='utf8'))
            d['textures'] = ['groidcinematics:kotm/gum/' + n.split(':', 1)[1] for n in d['textures']]
            with open(os.path.join(RES, 'particles', 'kotm_gum_' + os.path.basename(f)), 'w', encoding='utf8', newline='\n') as o:
                json.dump(d, o)
        for f in glob.glob(os.path.join(gum, 'assets', 'king_gumborah', 'textures', 'particle', '*.png')):
            copy(f, os.path.join(RES, 'textures', 'particle', 'kotm', 'gum', os.path.basename(f)))

    used = set()
    for d, _, fs in os.walk(JAVA):
        for f in fs:
            if f.endswith('.java'):
                used.update(re.findall(r'KotmRegistry\.sound\("(\w+)",\s*"(\w+)"\)', open(os.path.join(d, f), encoding='utf8').read()))
    path = os.path.join(RES, 'sounds.json')
    ours = json.load(open(path, encoding='utf8'))
    for k in [k for k in ours if k.startswith('kotm_') and k.split('_')[1] in present]:
        del ours[k]
    for key, event in sorted(used):
        if key not in present:
            continue
        a = os.path.join(root, key, 'assets', NS[key])
        theirs = json.load(open(os.path.join(a, 'sounds.json'), encoding='utf8'))[event]
        sounds = []
        for s in theirs['sounds']:
            entry = dict(s) if isinstance(s, dict) else {'name': s}
            p = entry['name'].split(':', 1)[-1]
            copy(os.path.join(a, 'sounds', p + '.ogg'), os.path.join(RES, 'sounds', 'kotm', key, p + '.ogg'))
            entry['name'] = 'groidcinematics:kotm/' + key + '/' + p
            sounds.append(entry)
        ours['kotm_' + key + '_' + event] = {'sounds': sounds}
    with open(path, 'w', encoding='utf8', newline='\n') as f:
        json.dump(ours, f, indent=2, ensure_ascii=False)
        f.write('\n')
    print(len(used), 'sound events')


if __name__ == '__main__':
    main()
