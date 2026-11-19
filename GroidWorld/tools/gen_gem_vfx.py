#!/usr/bin/env python3
"""The element gems' effect files (docs/proposals/ENDGAME_REWARDS.md section 12): assets/groidcinematics/vfx/gem/<element>/<effect>.json.

Built from gen_kotm_vfx's layer blocks. Every element has `aura` (the look worn on the wielder: attached, 32 ticks, resent while the gem is worn) and
the effects its ability plays (names in gear/gem/ElementGems.java). Tints are sent by the game (GemElement.tint, tint2). From GroidWorld/:

    python3 tools/gen_gem_vfx.py
"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_kotm_vfx as K
from gen_kotm_vfx import fx, flash, sparks, smoke, ring, debris, decal, motes, gather, glow, beam, arc, column, sphere, sprite, FADE, POP

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'vfx', 'gem')
HI = [[0, 'white'], [0.25, 'tint2'], [1, 'tint']]
E = {}


def body(tex='gem_aura', size=1.9, alpha=0.30, color='tint', up=1.1, fps=12, rot=0):
    """The aura itself: one big soft silhouette on the wearer (Cursed Fate's cursed energy, recoloured), still, looping its frames. No motion round the body."""
    return dict(tex=tex, emit=dict(burst=1), dur=1, life=34, offset=[0, up, 0], size=size, rot=rot, anim='loop:%d' % fps, color=color,
                alpha=[[0, 0], [0.15, alpha], [0.85, alpha], [1, 0]], local=True)


def fleck(tex, rate=1.0, size=(0.5, 0.9), life=(14, 22), up=0.02, color='tint2', alpha=0.55, anim='life', box=(0.7, 1.5, 0.7), centre=0.95, blend=None, gravity=None, rot=(0, 360)):
    """A few real sprites born inside the body's volume that rise (or fall) a little and fade: the aura's life, not a swirl."""
    d = dict(tex=tex, emit=dict(rate=rate), dur=32, offset=[0, centre, 0], shape=dict(type='box', box=list(box)), vel=dict(mode='up', speed=[up * 0.5, up], spread=10),
             life=list(life), size=list(size), anim=anim, rot=list(rot), color=color, alpha=[[0, 0], [0.2, alpha], [0.7, alpha], [1, 0]], local=True)
    if blend:
        d['blend'] = blend
    if gravity is not None:
        d['gravity'] = gravity
    return d


# ---- lightning: crackling arcs about the body, a spark trail --------------------------------------------------------------------------
E['lightning'] = dict(
    bolt=fx(beam('energy', 16, (0.9, 0.9), 8, color=[[0, 'white'], [1, 'tint2']], scroll=1.2, jitter=0.7, branches=3, segments=16, at='origin'), flash(5, 'flare', 6, 0.5, 'tint2')),
    chain=fx(beam('energy', 7, (0.45, 0.45), 6, color='tint2:0.7', scroll=1.5, jitter=0.5, branches=2, segments=10)),
    cast=fx(flash(4, 'cf_burst', 7, 0.5, [[0, 'white'], [1, 'tint']]), ring('shock', (0.2, 3.4), (1.0, 0.1), 7, 'tint2:0.7'), sparks(22, (0.5, 1.2), 80, mode='rand', color=[[0, 'white'], [1, 'tint']]),
            sprite('star4', 8, life=[8, 14], size=[0.3, 0.7], shape=dict(type='sphere', r=1.0), vel=dict(mode='out', speed=[0.1, 0.3]), color=[[0, 'white'], [1, 'tint2']], alpha=FADE)))
# ---- fire: embers and heat, pillars rising under foes -------------------------------------------------------------------------------
E['fire'] = dict(
    mark=fx(ring('shock', (1.9, 1.9), (0.3, 0.3), 14, 'tint2', 0.1), decal('rune', 4.4, 16, 'add', 'tint2', 0.9), sprite('ember', 4, life=[10, 14], size=[0.2, 0.4], shape=dict(type='disc', r=1.6), vel=dict(mode='up', speed=[0.04, 0.1]), color=[[0, 'white'], [1, 'tint']], alpha=FADE)),
    pillar=fx(column('fire_scroll', (1.3, 1.9), (0, 9), 14, color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint']], scroll=0.45, twist=120, top=(1.8, 0.4)), flash(6, 'flare', 6, 0.8, 'tint2'),
              ring('shock', (0.4, 4.6), (1.4, 0.2), 9, 'tint2:0.7'), sprite('ember', 24, life=[16, 30], size=[0.2, 0.45], shape=dict(type='disc', r=1.2), vel=dict(mode='up', speed=[0.3, 0.7], spread=25), gravity=0.02, color=HI, alpha=FADE),
              K.smoke(6, '#403830', (22, 34), (1.2, 2.0), (0.06, 0.14), 'up', 0.4, 2.0, 0.5, 2.0), debris(8, '#3a2a20', speed=(0.3, 0.6), r=1.2)))
# ---- ice: a halo of frost, spikes breaking up out of the ground ------------------------------------------------------------------------
E['ice'] = dict(
    spike=fx(column('windlines', (0.9, 0.2), (0, 3.6), 10, color=[[0, 'white'], [1, 'tint']], scroll=0.0, top=(0.9, 0.0)), sprite('shard', 12, life=[14, 24], size=[0.3, 0.7], shape=dict(type='disc', r=0.9),
             vel=dict(mode='up', speed=[0.25, 0.55], spread=35), gravity=0.05, color=[[0, 'white'], [1, 'tint']], alpha=[[0, 1], [0.8, 1], [1, 0]]), ring('shock', (0.2, 2.4), (0.8, 0.1), 7, 'tint2:0.6'),
            flash(2.6, 'flare', 5, 0.5, 'tint2'), K.smoke(3, '#dff4ff', (14, 22), (0.8, 1.4), (0.04, 0.1), 'up', 0.3, 1.8, 0.4, 2.0)))
# ---- water: a ring of tide about the body, one great wave -------------------------------------------------------------------------------
E['water'] = dict(
    crest=fx(column('windlines', (2.6, 3.0), (0, 5.2), 14, color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint']], scroll=0.3, top=(2.6, 1.2)), sprite('droplet', 26, life=[14, 26], size=[0.3, 0.6], shape=dict(type='box', box=[3, 1, 1]),
             vel=dict(mode='up', speed=[0.25, 0.6], spread=30), gravity=0.05, color=[[0, 'white'], [1, 'tint']], alpha=FADE), ring('ripple', (0.5, 5), (2, 0.3), 12, 'tint2', 0.15),
             K.smoke(6, '#cfe8f4', (16, 26), (1.6, 2.6), (0.06, 0.14), 'up', 0.4, 2.0, 0.55, 2.0)))
# ---- stone: shards circling, the ground ringed and thrown up -------------------------------------------------------------------------------
E['stone'] = dict(
    quake=fx(ring('shock', (0.5, 7.4), (2.2, 0.3), 11, 'tint2:0.6', 0.1), ring('crack', (0.5, 6.4), (1.2, 0.2), 14, 'white', 0.08, axis=False), debris(30, '#7a7468', speed=(0.45, 1.0), spread=40, r=6.0, size=(0.4, 0.9)),
             K.smoke(14, '#8a8070', (22, 36), (1.6, 2.8), (0.08, 0.2), 'out', 0.3, 5.0, 0.6, 2.0), decal('crack', 12, 90, 'alpha', 'white', 0.8)))
# ---- swamp: a spore haze, a plague that settles on a foe -----------------------------------------------------------------------------------
E['swamp'] = dict(
    plague=fx(sprite('spore', 1, dur=26, emit=dict(rate=3.0), shape=dict(type='sphere', r=0.7), vel=dict(mode='up', speed=[0.01, 0.05]), life=[16, 26], size=[0.3, 0.6], color=[[0, 'tint2'], [1, 'tint*0.4']], alpha=FADE, offset=[0, 1.0, 0], local=True),
              K.smoke(1, '#2e3a1e', (22, 30), (0.9, 1.4), (0.01, 0.03), 'up', 0.8, 0.4, 0.35, 1.6, emit=dict(rate=0.9), dur=26, local=True)))
# ---- nature: petals about the body; roots erupting, a bloom that mends ----------------------------------------------------------------------
E['nature'] = dict(
    roots=fx(column('windlines', (0.7, 0.9), (0, 3.2), 18, color=[[0, 'tint2'], [1, 'tint*0.5']], scroll=0.06, twist=260), sprite('leaf', 14, life=[16, 28], size=[0.3, 0.6], shape=dict(type='disc', r=1.1),
             vel=dict(mode='up', speed=[0.15, 0.4], spread=30), gravity=0.03, color=[[0, 'white'], [1, 'tint']], alpha=FADE), ring('shock', (0.2, 2.2), (0.8, 0.1), 8, 'tint2:0.6'), decal('rune', 3.2, 24, 'add', 'tint2', 0.8)),
    bloom=fx(ring('shock', (0.5, 6), (1.8, 0.2), 14, 'tint2:0.6', 0.1), sprite('petal', 26, life=[24, 40], size=[0.25, 0.5], shape=dict(type='sphere', r=1.4), vel=dict(mode='out', speed=[0.12, 0.3], up=[0.1, 0.2]),
              gravity=-0.003, color=[[0, 'white'], [1, 'tint']], alpha=FADE), sprite('flare', 8, life=[14, 22], size=[0.3, 0.6], offset=[0, 1.0, 0], shape=dict(type='sphere', r=1.0), vel=dict(mode='up', speed=[0.05, 0.15]), color='tint2', alpha=FADE)))
# ---- blood: motes and a crimson streak; the drain beam ------------------------------------------------------------------------------------
E['blood'] = dict(
    drain=fx(beam('energy', 10, (0.5, 0.5), 10, color=[[0, 'tint2'], [1, 'tint']], scroll=-0.9, jitter=0.25, segments=14), sprite('droplet', 10, life=[10, 16], size=[0.2, 0.38], shape=dict(type='sphere', r=0.6),
             vel=dict(mode='out', speed=[0.05, 0.15]), color=[[0, 'tint2'], [1, 'tint*0.5']], alpha=FADE)))
# ---- wind: gust ribbons, a speed streak, a cyclone ----------------------------------------------------------------------------------------
E['wind'] = dict(
    cyclone=fx(column('windlines', (1.2, 3.6), (0, 9), 60, color=[[0, 'white'], [1, 'tint']], scroll=0.9, twist=420, top=(1.6, 4.2)), sprite('cf_wind', 1, dur=56, emit=dict(rate=1.0), shape=dict(type='ring', r=2.4), vel=dict(mode='up', speed=[0.1, 0.25]), swirl=0.9,
               life=[16, 26], size=[1.0, 1.8], color='tint2:0.6', alpha=FADE), sprite('feather', 1, dur=56, emit=dict(rate=1.2), shape=dict(type='ring', r=2.0), vel=dict(mode='up', speed=[0.12, 0.3]), swirl=0.8,
               life=[20, 34], size=[0.3, 0.6], color='white', alpha=FADE), sprite('dust', 1, dur=56, emit=dict(rate=2.0), shape=dict(type='disc', r=2.4), vel=dict(mode='up', speed=[0.1, 0.3]), swirl=0.7, life=[16, 26], size=[0.4, 0.8],
               blend='alpha', color='#a89e8a', alpha=FADE), ring('shock', (0.5, 5), (1.6, 0.2), 10, 'tint2:0.6', 0.1)))
# ---- shadow: a dark smoke and afterimages; slashes out of nowhere ------------------------------------------------------------------------
E['shadow'] = dict(
    slash=fx(sprite('cfx_slash', 1, life=7, size=5, rot=[-40, 40], offset=[0, 1.1, 0], color=[[0, 'white'], [1, 'tint2']], alpha=POP), sprite('cf_smoke', 6, life=[10, 18], size=[1.0, 1.8], blend='alpha', color='#120d1c',
             shape=dict(type='sphere', r=0.6), vel=dict(mode='out', speed=[0.05, 0.14]), alpha=[[0, 0], [0.15, 0.7], [1, 0]], offset=[0, 1.0, 0]), sparks(10, (0.3, 0.8), 70, mode='rand', color=[[0, 'white'], [1, 'tint']], up=1.0)),
    vanish=fx(sprite('cf_smoke', 14, life=[16, 28], size=[1.4, 2.4], blend='alpha', color='#120d1c', shape=dict(type='sphere', r=0.9), vel=dict(mode='out', speed=[0.05, 0.18]), alpha=[[0, 0], [0.15, 0.8], [1, 0]], offset=[0, 1.0, 0]),
              ring('shock', (0.4, 3.2), (1.2, 0.1), 9, 'tint:0.6')))
# ---- ender: rift motes and a distortion; portals that drag foes in ----------------------------------------------------------------------
E['ender'] = dict(
    rift=fx(sprite('glow', 1, dur=1, life=34, emit=dict(burst=1), offset=[0, 1.2, 0], size=[[0, 0.5], [0.3, 3.2, 'out'], [1, 3.8]], color='tint*0.5', alpha=[[0, 0], [0.2, 0.9], [0.9, 0.9], [1, 0]]),
            gather(5.0, 30, 3.8, 'star4', 0.09, up=1.2, color=[[0, 'tint*0.5'], [0.6, 'tint'], [1, 'white']]), sphere('band', (0.3, 2.4), 30, 'tint2:0.5', offset=[0, 1.2, 0]), decal('rune', 5.5, 34, 'add', 'tint2', 0.9)),
    implode=fx(flash(7, 'flare', 6, 1.2, 'tint2'), ring('shock', (4.5, 0.2), (1.8, 0.4), 8, 'tint2', 0.15), sparks(28, (0.5, 1.2), 85, mode='out', color=[[0, 'white'], [1, 'tint']], up=1.2), sphere('band', (3.4, 0.2), 9, 'tint:0.6', offset=[0, 1.2, 0])))


# ---- the auras: a quiet silhouette and one or two kinds of real sprite, on the body ---------------------------------------------------------
AURA = dict(
    lightning=fx(body(alpha=0.20), fleck('gem_lightning', 1.3, (1.0, 1.7), (7, 11), 0.0, 'tint2:0.7', 0.8, centre=1.0, box=(0.9, 1.6, 0.9))),
    fire=fx(body(alpha=0.30, color=[[0, 'tint2'], [1, 'tint']]), fleck('gem_flame', 1.5, (0.55, 0.95), (16, 24), 0.045, [[0, 'white'], [0.3, 'tint2'], [1, 'tint*0.5']], 0.7, centre=0.7, box=(0.6, 1.0, 0.6)),
            fleck('gem_fire_spec', 1.0, (0.4, 0.7), (12, 18), 0.05, 'tint2', 0.6, centre=1.2, box=(0.6, 0.8, 0.6))),
    ice=fx(body(alpha=0.26), fleck('gem_ice', 0.3, (0.5, 0.8), (12, 14), 0.0, 'tint2:0.8', 0.5, centre=1.0, box=(0.7, 1.4, 0.7)), fleck('cf_star4', 1.0, (0.3, 0.5), (16, 26), 0.012, 'tint2', 0.8, centre=1.0)),
    water=fx(body(alpha=0.24), fleck('gem_bubbles', 0.9, (0.6, 0.95), (12, 14), 0.02, 'tint2:0.8', 0.7, centre=1.0, box=(0.8, 1.4, 0.8)), fleck('gem_splash', 0.4, (0.3, 0.5), (10, 14), 0.03, 'tint2', 0.6, centre=1.3, box=(0.6, 0.6, 0.6))),
    stone=fx(body(alpha=0.40, color='tint*0.9'), fleck('gem_dust', 1.3, (0.4, 0.7), (18, 28), 0.012, 'tint2*0.8', 0.5, blend='alpha', centre=0.6, box=(0.7, 1.0, 0.7))),
    swamp=fx(body(alpha=0.26), fleck('gem_poison', 0.9, (0.7, 1.0), (16, 22), 0.022, 'white', 0.7, centre=0.9, box=(0.7, 1.3, 0.7)),
             fleck('gem_poison_cloud', 0.25, (1.3, 1.9), (24, 32), 0.01, 'white', 0.22, blend='alpha', centre=0.7, box=(0.7, 0.8, 0.7))),
    nature=fx(body(alpha=0.26), fleck('gem_petal', 0.6, (0.16, 0.26), (30, 44), 0.0, 'tint2', 0.9, blend='alpha', centre=1.7, box=(0.8, 0.6, 0.8), gravity=0.004), fleck('cf_star4', 0.9, (0.3, 0.5), (16, 26), 0.015, 'tint2', 0.8, centre=1.0)),
    blood=fx(body(alpha=0.30), fleck('gem_blood_mist', 0.9, (0.45, 0.75), (14, 20), 0.015, 'white', 0.5, centre=1.0, box=(0.8, 1.4, 0.8))),
    wind=fx(body(alpha=0.17, color='tint2'), fleck('gem_gust', 0.9, (1.4, 2.0), (8, 12), 0.0, 'tint2', 0.5, centre=1.0, box=(0.9, 1.5, 0.9)), fleck('gem_leaf', 0.5, (0.18, 0.28), (24, 36), 0.02, 'tint2', 0.9, blend='alpha', centre=0.8, box=(0.9, 1.0, 0.9))),
    shadow=fx(body(alpha=0.55, color='tint*0.8'), fleck('gem_smoke', 1.0, (0.9, 1.4), (18, 26), 0.015, '#2a1d4a', 0.7, blend='alpha', centre=0.9, box=(0.7, 1.3, 0.7)), fleck('cf_star4', 0.5, (0.3, 0.45), (16, 24), 0.012, 'tint2', 0.8)),
    ender=fx(body(alpha=0.34), fleck('gem_lightning', 0.7, (0.9, 1.5), (7, 11), 0.0, 'tint2', 0.7, centre=1.0, box=(0.9, 1.6, 0.9)), fleck('cf_star4', 1.6, (0.25, 0.4), (14, 24), 0.014, 'tint2', 0.9, centre=1.0))
)
for _k, _v in AURA.items():
    E[_k]['aura'] = _v

# every effect's sprites are real art: our own generated stand-ins are swapped for the ported ones
ALIAS = {'ember': 'gem_fire_spec', 'droplet': 'gem_bubbles', 'leaf': 'gem_leaf', 'petal': 'gem_petal', 'shard': 'gem_ice', 'spore': 'gem_poison_cloud', 'dust': 'gem_dust',
         'smoke': 'cf_smoke', 'soft': 'cf_puff', 'star4': 'cf_star4', 'feather': 'gem_leaf'}
OWN_COLOURS = {'gem_poison_cloud', 'gem_poison', 'gem_cosmic', 'gem_blood_mist', 'gem_blood_drop'}
for _effects in E.values():
    for _name, _e in _effects.items():
        for _l in _e['layers']:
            if _l.get('type', 'sprite') == 'sprite' and _l.get('tex') in ALIAS:
                _l['tex'] = ALIAS[_l['tex']]
                if _l['tex'] in OWN_COLOURS:
                    _l['color'] = 'white'

if __name__ == '__main__':
    n = 0
    for el, effects in E.items():
        d = os.path.join(OUT, el)
        os.makedirs(d, exist_ok=True)
        for name, e in effects.items():
            json.dump(e, open(os.path.join(d, name + '.json'), 'w'), indent=1)
            n += 1
    print(n, 'effects for', len(E), 'elements')
