#!/usr/bin/env python3
"""Builds the gem-fed beast picker's data: pulls every mob model and texture out of the monster-mod jars, converts the Java-model mods
with tools/java_model_geo.py, and writes a manifest the viewer (viewer.html) reads. Output: tools/.cache/beast_picker/ (gitignored: the
art is third-party). Then `python tools/beast_picker/serve.py` and open http://localhost:8765.

  python tools/beast_picker/build.py [mods dir]      (default: the Test modpack instance's mods)

Pure thinking tool: nothing here ends up in the mod. Seeds (the 2026-11-05 picks of docs/proposals/BEAST_CANDIDATES.md) are written into
the manifest; the owner's live answers are kept in picks.json by serve.py and win over the seeds.
"""
import json
import os
import re
import shutil
import subprocess
import sys
import urllib.request
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', '.cache', 'beast_picker')
MODS = sys.argv[1] if len(sys.argv) > 1 else r'C:\Users\Nick\curseforge\minecraft\Instances\Test modpack\mods'

# key, jar, label, modid, 'geo' (GeckoLib files) or {Java model class suffix -> display name}
SOURCES = [
    ('m3h', 'M3H-1.5.3-1.20.1.jar', 'M3H', 'mhheavenandhell', None),
    ('unnamed', 'unnamed_monster-1.1.3-forge-1.20.1.jar', 'Unnamed Monster', 'unnamed_monster', None),
    ('kaiju', 'kaiju_calamity-1.0.0.jar', 'Kaiju Calamity', 'kc', None),
    ('grug', 'kotm_grugantuar-2.0.0-forge-1.20.1.jar', 'Grugantuar', 'kotm_grugantuar', None),
    ('sharp', 'kotmsharpsweet-1.1.0-forge-1.20.1.jar', 'Sharp Sweet', 'kotmsharpsweet', None),
    ('earth', 'kotm_earth_and_water-1.1.0-forge-1.20.1.jar', 'Earth and Water', 'kotm_earth_and_water', None),
    ('antarchy', 'antarchy-forge-1.20.1-2.3.1.jar', 'Antarchy', 'antarchy', None),
    ('monex', 'monsterexpansion-1.20.1-v0.7.6.jar', 'Monster Expansion', 'monsterexpansion',
     {'net.saksolm.monsterexpansion.entity.client.%sModel': ['Arborix', 'Ignathos', 'Kobeko', 'Leivekilth', 'Rakoth', 'Rhyza', 'Skrythe']}),
    ('infinity', 'infinity-2.7.3+1.20.1-forge.jar', 'Infinity', 'infinity',
     {'net.codexarchonic.infinity.entity.client.%sModel': ['Ant', 'Bishop']}),
    ('gumborah', 'king_gumborah-1.5.24.jar', 'King Gumborah', 'king_gumborah', 'texonly'),
]

# geo basename -> texture basename (without .png) where the name does not match
TEX_MAP = {
    ('kaiju', 'gumpzilla'): ['grumpzilla'], ('kaiju', 'oxuwar'): ['jet_jag'], ('kaiju', 'lucimus'): ['lucitex_fixed'],
    ('kaiju', 'nostarioncompletecherry'): ['nostarion'], ('kaiju', 'fish_nectra'): ['nectra_queen'],
    ('kaiju', 'anguirus_fish'): ['des_one', 'guirus_armor'], ('kaiju', 'vissiyah'): ['des_one'], ('kaiju', 'vissiyah_one'): ['des_one'],
    ('kaiju', 'vissiyah_two'): ['des_twotex'], ('kaiju', 'vissiyah_three'): ['des_three'], ('kaiju', 'babyg'): ['baby'],
    ('kaiju', 'fallingstar'): ['star'], ('kaiju', 'holy_gate'): ['holy_gate'],
    ('sharp', 'thedragan'): ['dragan', 'dragan_better_75', 'dragan_better_50', 'dragan_better_25'], ('sharp', 'dragan_arms'): ['dragam_arm'],
    ('earth', 'thedragan'): ['dragan'], ('earth', 'anglopine'): ['the_anglopine', 'the_anglopine_75', 'the_anglopine_50', 'the_anglopine_25'],
    ('earth', 'titanosalmon'): ['titansalmon', 'titansalmon_75', 'titansalmon_50', 'titansalmon_25'],
    ('grug', 'grugantuar'): ['grugantuar', 'grugantuar75', 'grugantuar50', 'grugantuar25', 'grugantuar_anglopine'],
    ('unnamed', 'great_jagras'): ['great_jagras', 'kaiju_great_jagras'], ('unnamed', 'bitterbug'): ['bitterbug_entity'],
    ('m3h', 'poporemaster'): ['popotexture'], ('m3h', 'bulldrome'): ['bulldromeremastertexture'],
    ('m3h', 'hermitaurremaster'): ['hermitaur'], ('m3h', 'nargacugaremaster'): ['nargacugatextureremaster', 'nargacugaragetextureremaster', 'nightkingnargafinaltexture'],
    ('antarchy', 'king'): ['king'], ('antarchy', 'alpha_jerry'): ['alpha_jerry'],
}
NAMES = {  # display names the file name does not give
    'gumpzilla': 'Grumpzilla', 'oxuwar': 'Jet Oxuwar', 'nostarioncompletecherry': 'Nostarion', 'fish_nectra': 'Nectra (fish)',
    'anguirus_fish': 'Anguirus (fish)', 'babyg': 'Baby G', 'fallingstar': 'Falling Star', 'thedragan': 'Dragan', 'poporemaster': 'Popo',
    'vissiyah': 'Vissiyah (base)', 'vissiyah_one': 'Vissiyah (phase 1)', 'vissiyah_two': 'Vissiyah (phase 2)',
    'vissiyah_three': 'Vissiyah (phase 3)', 'anglopine': 'Anglopine', 'titanosalmon': 'Titano Salmon', 'nectra': 'Nectra',
    'kutkuremaster': 'Kut-Ku', 'rhenokaikaremaster': 'Rhenokaika', 'khezushockshield': 'Khezu Shock Shield',
}
NOT_MOB = re.compile(r'(ball|bolt|gun|staff|sword|launcher|cannon|ray$|bomb|crown|frying_pan|hoverboard|seashell|portal|bite|tear|'
                     r'black_hole|impact|beam|battle_axe|vortex|grasp|missile|squidzooka|water_|tornado|guildflag|statue|shield|plate|'
                     r'holy_gate|tentacle|ice_spike|rpo|anvil|growth|shrink|fallingstar|worm_(medium|small)|^ant$|^king$)')
KEEP = {('antarchy', 'ant'), ('antarchy', 'king')}  # NOT_MOB's ^ant$ / ^king$ would hide them: they are mobs
CRIME = ('armor', 'screens', 'boat', 'villager', 'painting', 'icon', 'gui', 'cosmetic', 'saddle', 'effect', 'beam', 'projectile', 'glimmer')

# the 2026-11-05 picks (docs/proposals/BEAST_CANDIDATES.md): (source key, geo/class basename) -> state
SEED = {}
def seed(key, state, *names):
    for n in names:
        SEED[(key, n)] = state
seed('m3h', 'beast', 'bulldrome', 'nargacugaremaster', 'plesiothremaster', 'poporemaster', 'zamtriosremaster')
seed('unnamed', 'beast', 'rathalos', 'anjanath', 'barroth', 'jyuratodus', 'plesioth')
seed('kaiju', 'beast', 'gumpzilla', 'lucimus', 'oxuwar', 'vissiyah', 'vissiyah_one', 'vissiyah_two', 'vissiyah_three',
     'nostarioncompletecherry', 'kinghog', 'anguirus_fish', 'fish_nectra')
seed('grug', 'beast', 'grugantuar')
seed('sharp', 'beast', 'thedragan')
seed('monex', 'beast', 'Skrythe', 'Rakoth', 'Leivekilth')
seed('m3h', 'maybe', 'arzurosremaster', 'bariothremaster', 'blangongaremaster', 'rhenokaikaremaster', 'tetsucabraremaster', 'uragaanremaster')
seed('unnamed', 'maybe', 'zinogre')
seed('sharp', 'maybe', 'nectra')
seed('monex', 'maybe', 'Arborix', 'Ignathos', 'Rhyza')
seed('m3h', 'not', 'antekaremaster', 'apcerosremaster', 'aptonothremaster', 'basariosremaster', 'bullfangoremaster', 'gendromeremaster',
     'genpreyremaster', 'giadromeremaster', 'giapreyremaster', 'hermitaurremaster', 'iodromeremaster', 'iopreyremaster', 'khezuremaster',
     'kutkuremaster', 'malfestioremaster', 'palicoremaster', 'somnacanthremaster', 'velocidromeremaster', 'velocipreyremaster', 'vespoidremaster')
seed('unnamed', 'not', 'baby_seikret', 'bitterbug', 'felyne', 'gastodon', 'gekko', 'genprey', 'giaprey', 'great_girros', 'great_jagras',
     'jagras', 'porkeplume', 'seikret', 'velociprey')
seed('kaiju', 'not', 'babyg', 'fallingstar')
seed('sharp', 'not', 'dragan_arms')
seed('monex', 'not', 'Kobeko')
MEMORY = {('kaiju', n) for n in ('gumpzilla', 'lucimus', 'oxuwar', 'vissiyah', 'vissiyah_one', 'vissiyah_two', 'vissiyah_three')} | {('grug', 'grugantuar')}
DUPES = {('m3h', 'plesiothremaster'): 'also picked from Unnamed Monster: choose one', ('unnamed', 'plesioth'): 'also picked from M3H: choose one',
         ('sharp', 'thedragan'): 'same Dragan as Earth and Water', ('earth', 'thedragan'): 'same Dragan as Sharp Sweet',
         ('sharp', 'nectra'): 'also Nectra (fish) in Kaiju Calamity', ('earth', 'nectra'): 'also in Sharp Sweet'}


def norm(s):
    s = os.path.basename(s).lower()
    s = re.sub(r'\.png$', '', s)
    s = re.sub(r'(remaster|texture|entity|master)', '', s)
    return re.sub(r'[^a-z0-9]', '', s)


def pretty(n):
    n = re.sub(r'remaster$', '', n)
    return NAMES.get(n) or ' '.join(w.capitalize() for w in re.split(r'[_ ]+', n) if w)


def textures_for(key, geo, pngs):
    """Texture files for a model, best first. pngs: {jar path: flat name}."""
    want = [norm(t) for t in TEX_MAP.get((key, geo), [])]
    g = norm(geo)
    out = []
    for w in want:  # explicit picks first, in order
        for p in pngs:
            if norm(p) == w and p not in out:
                out.append(p)
    scored = []
    for p in pngs:
        t = norm(p)
        if p in out or not t or any(c in p.lower() for c in CRIME) or re.search(r'(_e|glow|emissive)\.png$', p.lower()):
            continue
        if t == g:
            s = 0
        elif t.startswith(g) or (len(g) >= 4 and g in t):
            s = 1
        elif len(t) >= 5 and t in g:
            s = 2
        else:
            continue
        scored.append((s, len(t), p))
    out += [p for _, _, p in sorted(scored)]
    return out[:12]


def main():
    if os.path.isdir(OUT):
        shutil.rmtree(OUT)
    os.makedirs(os.path.join(OUT, 'data'))
    entries = []
    for key, jar, label, modid, mode in SOURCES:
        path = os.path.join(MODS, jar)
        if not os.path.exists(path):
            print('MISSING', jar)
            continue
        z = zipfile.ZipFile(path)
        names = z.namelist()
        pngs = [n for n in names if n.endswith('.png') and '/textures/' in n and not re.search(r'/textures/(block|item|particle|mob_effect|misc|models|environment)/', n)]
        d = os.path.join(OUT, 'data', key)
        os.makedirs(d)

        def take_tex(lst):
            urls = []
            for p in lst:
                flat = p.split('/textures/')[1].replace('/', '__')
                with open(os.path.join(d, flat), 'wb') as f:
                    f.write(z.read(p))
                urls.append('data/%s/%s' % (key, flat))
            return urls

        if mode is None:
            for g in sorted(n for n in names if n.endswith('.geo.json') and '/geo/' in n):
                base = os.path.basename(g)[:-len('.geo.json')]
                with open(os.path.join(d, base + '.geo.json'), 'wb') as f:
                    f.write(z.read(g))
                tex = textures_for(key, base, pngs)
                entries.append(dict(id='%s:%s' % (key, base), src=key, mod=label, key=base, name=pretty(base), geo='data/%s/%s.geo.json' % (key, base),
                                    textures=take_tex(tex), hidden=bool(NOT_MOB.search(base)) and (key, base) not in KEEP))
        elif mode == 'texonly':
            tex = [p for p in pngs if re.search(r'entity/king_gumborah', p) and 'glow' not in p]
            entries.append(dict(id='%s:king_gumborah' % key, src=key, mod=label, key='king_gumborah', name='King Gumborah', geo=None,
                                textures=take_tex(tex), hidden=False))
        else:
            (pat, mobs), = mode.items()
            for m in mobs:
                cls = pat % m
                geo = os.path.join(d, m + '.geo.json')
                r = subprocess.run([sys.executable, os.path.join(HERE, '..', 'java_model_geo.py'), path, cls, geo], capture_output=True, text=True)
                ok = r.returncode == 0 and os.path.exists(geo)
                if not ok:
                    print('java model failed', cls, r.stderr.strip()[-200:])
                tex = textures_for(key, m.lower(), pngs)
                entries.append(dict(id='%s:%s' % (key, m), src=key, mod=label, key=m, name=m, geo=('data/%s/%s.geo.json' % (key, m)) if ok else None,
                                    textures=take_tex(tex), hidden=False))
        print('%-18s %3d entries' % (label, sum(1 for e in entries if e['src'] == key)))

    for e in entries:
        k = (e['src'], e['key'])
        e['seed'] = SEED.get(k)
        e['note'] = '; '.join(x for x in ['maybe memory boss' if k in MEMORY else '', DUPES.get(k, '')] if x)
        e['seen'] = e['src'] in ('m3h', 'unnamed', 'kaiju', 'grug', 'sharp', 'monex')  # looked at on 2026-11-05; the rest are new
    json.dump(entries, open(os.path.join(OUT, 'manifest.json'), 'w'), indent=1)
    shutil.copy(os.path.join(HERE, 'viewer.html'), os.path.join(OUT, 'index.html'))
    three = os.path.join(OUT, 'three.min.js')
    urllib.request.urlretrieve('https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js', three)
    print('%d entries -> %s' % (len(entries), os.path.abspath(OUT)))


if __name__ == '__main__':
    main()
