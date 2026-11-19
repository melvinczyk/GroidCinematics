#!/usr/bin/env python3
"""Sprites of the element gems' effects (docs/proposals/ENDGAME_REWARDS.md section 12), ported from the mods that have the art (docs/THIRD_PARTY.md):
Saint's Dragons (frame sets), Cursed Fate (the cursed-energy aura), Devourer of Gods (the cosmic flame), MARRelics (blood), Living Wind (leaves), Eclipitc
Seasons (fireflies). Writes assets/groidcinematics/textures/vfx/gem_<name>.png (horizontal strips) and merges their frame counts into vfx/_sprites.json.
Our own effects never draw their own art: they use these, the ported cf_* strips and the beasts' cfx frames.

    python3 tools/port_gem_fx.py          # from GroidWorld/; reads the instances' mods folders, only PNGs out of the jars
"""
import io, json, os, re, sys, zipfile
sys.argv = sys.argv[:1]
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import gen_vfx_textures as G

INST = os.path.expanduser('~/Documents/curseforge/minecraft/Instances')
DIRS = [INST + '/test/mods', INST + '/Groid Pack OG/mods']


def jar(prefix):
    for d in DIRS:
        for f in sorted(os.listdir(d)):
            if f.startswith(prefix) and f.endswith('.jar'):
                return zipfile.ZipFile(os.path.join(d, f))
    raise FileNotFoundError(prefix)


def frames(z, folder, pat=None):
    """The PNGs of a folder, in frame order (the number at the end of the name)."""
    names = [n for n in z.namelist() if n.startswith(folder) and n.endswith('.png') and '/' not in n[len(folder):]]
    names.sort(key=lambda n: int((re.findall(r'(\d+)\.png$', n) or ['0'])[0]))
    return [Image.open(io.BytesIO(z.read(n))).convert('RGBA') for n in names]


def one(z, path):
    return Image.open(io.BytesIO(z.read(path))).convert('RGBA')


SD = 'assets/saintsdragons/textures/particle/'
SDz, CFz, DOGz = jar('saintsdragons'), jar('cursedfate-1'), jar('dog-1.2.0')
MARz, LWz = jar('MARRelics'), jar('LivingWind')
W, K = G.white, lambda im: im                       # W: made white (the effect tints it); K: its own colours kept

# name: (frames, make)
SPR = {
    # the body aura: Cursed Fate's cursed energy, nine frames of a wavering tall silhouette
    'gem_aura': ([G.cells(one(CFz, 'assets/cursedfate/textures/particle/cursedenergyaura.png'), 'h', 9)][0], W),
    'gem_wisp': (G.cells(one(CFz, 'assets/cursedfate/textures/particle/cursedeneryaura2.png'), 'v'), W),
    'gem_lightning': (frames(SDz, SD + 'shared/lightning/lightning_aura/'), W),
    'gem_zap': (frames(SDz, SD + 'shared/lightning/lightning_zap/'), W),
    'gem_burst': (frames(SDz, SD + 'shared/lightning/lightning_burst/'), W),
    'gem_flame': (frames(SDz, SD + 'shared/fire/fire/'), W),
    'gem_fire_spec': (frames(SDz, SD + 'shared/fire/fire_spec/'), W),
    'gem_ice': (frames(SDz, SD + 'shared/ice/ice_burst/'), W),
    'gem_stars': (frames(SDz, SD + 'shared/stars/'), W),
    'gem_bubbles': (frames(SDz, SD + 'shared/water/bubbles_pop/'), W),
    'gem_splash': (frames(SDz, SD + 'shared/water/watersplash/'), W),
    'gem_dust': (frames(SDz, SD + 'shared/ground/dust_particle/'), W),
    'gem_smoke': (frames(SDz, SD + 'shared/smoke/smoke/'), W),
    'gem_ring': (frames(SDz, SD + 'shared/rings/circle_thinning/'), W),
    'gem_poison': (frames(SDz, SD + 'volitans/poison/poison_flame/'), K),
    'gem_poison_cloud': (frames(SDz, SD + 'volitans/poison/poison_cloud/'), K),
    'gem_gust': (frames(SDz, SD + 'raevyx/beam/wind/'), W),
    'gem_cosmic': (G.cells(one(DOGz, 'assets/dog/textures/entity/cosmic_flame/aura_0.png'), 'v'), K),
    'gem_blood_mist': (frames(MARz, 'assets/marrelics/textures/particle/blood_mist_'.rsplit('/', 1)[0] + '/', None), K),
    'gem_leaf': (frames(LWz, 'assets/livingwind/textures/particle/', None), K),
}


def _pad(f, w, h):
    c = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    c.paste(f, ((w - f.width) // 2, (h - f.height) // 2))
    return c


def feather(f):
    """The cursed-energy frames are ragged rectangles: their alpha fades toward the edge on an ellipse, so the aura is an oval haze about a body and shows no box."""
    import numpy as np
    a = np.asarray(f).astype(np.float32)
    h, w = a.shape[:2]
    y, x = np.mgrid[0:h, 0:w]
    d = ((x - w / 2) / (w / 2)) ** 2 + ((y - h / 2) / (h / 2)) ** 2
    a[..., 3] *= np.clip(1.0 - d, 0, 1) ** 0.8
    return Image.fromarray(a.astype(np.uint8), 'RGBA')


def main():
    # folders that hold more than one set: only the names asked for
    SPR['gem_blood_mist'] = ([one(MARz, f'assets/marrelics/textures/particle/blood_mist_{i}.png') for i in range(5)], K)
    SPR['gem_blood_drop'] = ([one(MARz, f'assets/marrelics/textures/particle/blood_drop_{i}.png') for i in range(5)], K)
    SPR['gem_leaf'] = ([one(LWz, f'assets/livingwind/textures/particle/wind_leaf_{i}.png') for i in range(1, 5)], K)
    SPR['gem_petal'] = ([one(LWz, f'assets/livingwind/textures/particle/wind_petal_{i}.png') for i in range(1, 3)], K)
    for name, (fr, make) in SPR.items():
        fr = [f for f in fr if f.getchannel('A').getbbox()]
        if not fr:
            print('empty', name)
            continue
        w, h = max(f.width for f in fr), max(f.height for f in fr)          # the frames of one set differ in size (a burst grows): all on the biggest, centred
        fr = [make(f) for f in fr]
        if name == 'gem_aura':
            fr = [feather(f) for f in fr]
        fr = [_pad(f, w, h) for f in fr]
        G.save(name, fr)
        print(name, len(fr), 'frames', fr[0].size)
    p = os.path.join(G.RES, 'vfx', '_sprites.json')
    m = json.load(open(p))
    m.update(G.FRAMES)
    json.dump(m, open(p, 'w'), indent=1)
    print('manifest', len(G.FRAMES), 'added')


if __name__ == '__main__':
    main()
