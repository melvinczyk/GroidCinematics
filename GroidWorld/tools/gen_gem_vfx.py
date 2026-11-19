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


def orbit(tex, n=2.0, r=1.0, size=(0.18, 0.32), color=None, life=(24, 34), up=1.0, swirl=0.35, **k):
    """A body's aura: motes born on a ring round the wearer that circle it as they rise."""
    return K._m(dict(tex=tex, emit=dict(rate=n), dur=32, offset=[0, up, 0], shape=dict(type='ring', r=r), vel=dict(mode='up', speed=[0.01, 0.04], spread=15), swirl=swirl,
                     life=list(life), size=list(size), color=color or HI, alpha=FADE, local=True), k)


def trail(tex='streak', n=1.2, size=(0.25, 0.5), color=None, life=(10, 16), **k):
    return K._m(dict(tex=tex, emit=dict(rate=n), dur=32, offset=[0, 0.9, 0], shape=dict(type='sphere', r=0.35), vel=dict(mode='out', speed=[0.0, 0.02]), life=list(life), size=list(size),
                     color=color or HI, alpha=FADE, trail=dict(len=6, width=0.12)), k)


def floorglow(tex='glow', size=2.6, color='tint*0.7', alpha=0.55):
    return dict(tex=tex, emit=dict(rate=0.5), dur=32, orient='flat', offset=[0, 0.05, 0], life=34, size=size, color=color, alpha=[[0, 0], [0.2, alpha], [0.85, alpha], [1, 0]], local=True)


# ---- lightning: crackling arcs about the body, a spark trail --------------------------------------------------------------------------
E['lightning'] = dict(
    aura=fx(orbit('cf_lightning', 0.7, 0.9, (0.5, 0.9), color='tint:0.6', life=(5, 8)), orbit('star4', 1.6, 0.8, (0.12, 0.26), color=[[0, 'white'], [1, 'tint2']], life=(10, 18)),
            trail('streak', 1.6, (0.2, 0.45), color=[[0, 'white'], [1, 'tint']], life=(6, 10)), floorglow('glow', 2.4, 'tint*0.6', 0.4)),
    bolt=fx(beam('energy', 16, (0.9, 0.9), 8, color=[[0, 'white'], [1, 'tint2']], scroll=1.2, jitter=0.7, branches=3, segments=16, at='origin'), flash(5, 'flare', 6, 0.5, 'tint2')),
    chain=fx(beam('energy', 7, (0.45, 0.45), 6, color='tint2:0.7', scroll=1.5, jitter=0.5, branches=2, segments=10)),
    cast=fx(flash(4, 'cf_burst', 7, 0.5, [[0, 'white'], [1, 'tint']]), ring('shock', (0.2, 3.4), (1.0, 0.1), 7, 'tint2:0.7'), sparks(22, (0.5, 1.2), 80, mode='rand', color=[[0, 'white'], [1, 'tint']]),
            sprite('star4', 8, life=[8, 14], size=[0.3, 0.7], shape=dict(type='sphere', r=1.0), vel=dict(mode='out', speed=[0.1, 0.3]), color=[[0, 'white'], [1, 'tint2']], alpha=FADE)))
# ---- fire: embers and heat, pillars rising under foes -------------------------------------------------------------------------------
E['fire'] = dict(
    aura=fx(orbit('ember', 3.0, 0.8, (0.14, 0.3), color=[[0, 'white'], [0.3, 'tint2'], [0.7, 'tint'], [1, '#3a0a04']], life=(22, 34), swirl=0.5),
            orbit('cf_flame', 0.7, 0.7, (0.5, 0.9), color=[[0, 'tint2'], [1, 'tint*0.3']], life=(12, 18), swirl=0.2), K.smoke(1, '#2a2420', (24, 34), (0.6, 1.1), (0.02, 0.05), 'up', 1.4, 0.4, 0.25, 1.5, emit=dict(rate=0.8), dur=32),
            floorglow('glow', 2.8, 'tint*0.8', 0.5)),
    mark=fx(ring('shock', (1.9, 1.9), (0.3, 0.3), 14, 'tint2', 0.1), decal('rune', 4.4, 16, 'add', 'tint2', 0.9), sprite('ember', 4, life=[10, 14], size=[0.2, 0.4], shape=dict(type='disc', r=1.6), vel=dict(mode='up', speed=[0.04, 0.1]), color=[[0, 'white'], [1, 'tint']], alpha=FADE)),
    pillar=fx(column('fire_scroll', (1.3, 1.9), (0, 9), 14, color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint']], scroll=0.45, twist=120, top=(1.8, 0.4)), flash(6, 'flare', 6, 0.8, 'tint2'),
              ring('shock', (0.4, 4.6), (1.4, 0.2), 9, 'tint2:0.7'), sprite('ember', 24, life=[16, 30], size=[0.2, 0.45], shape=dict(type='disc', r=1.2), vel=dict(mode='up', speed=[0.3, 0.7], spread=25), gravity=0.02, color=HI, alpha=FADE),
              K.smoke(6, '#403830', (22, 34), (1.2, 2.0), (0.06, 0.14), 'up', 0.4, 2.0, 0.5, 2.0), debris(8, '#3a2a20', speed=(0.3, 0.6), r=1.2)))
# ---- ice: a halo of frost, spikes breaking up out of the ground ------------------------------------------------------------------------
E['ice'] = dict(
    aura=fx(orbit('shard', 1.6, 0.95, (0.2, 0.36), color=[[0, 'white'], [1, 'tint']], life=(26, 36), swirl=0.55), orbit('cf_star4', 1.2, 0.7, (0.18, 0.34), color='tint2:0.8', life=(18, 26)),
            sprite('cf_cloud', 1, dur=32, emit=dict(rate=0.5), offset=[0, 0.1, 0], shape=dict(type='disc', r=1.1), vel=dict(mode='out', speed=[0.02, 0.05]), life=[20, 30], size=[1.0, 1.6], color='tint2:0.5', alpha=[[0, 0], [0.2, 0.4], [1, 0]], local=True),
            floorglow('glow', 2.8, 'tint2*0.7', 0.5)),
    spike=fx(column('windlines', (0.9, 0.2), (0, 3.6), 10, color=[[0, 'white'], [1, 'tint']], scroll=0.0, top=(0.9, 0.0)), sprite('shard', 12, life=[14, 24], size=[0.3, 0.7], shape=dict(type='disc', r=0.9),
             vel=dict(mode='up', speed=[0.25, 0.55], spread=35), gravity=0.05, color=[[0, 'white'], [1, 'tint']], alpha=[[0, 1], [0.8, 1], [1, 0]]), ring('shock', (0.2, 2.4), (0.8, 0.1), 7, 'tint2:0.6'),
            flash(2.6, 'flare', 5, 0.5, 'tint2'), K.smoke(3, '#dff4ff', (14, 22), (0.8, 1.4), (0.04, 0.1), 'up', 0.3, 1.8, 0.4, 2.0)))
# ---- water: a ring of tide about the body, one great wave -------------------------------------------------------------------------------
E['water'] = dict(
    aura=fx(orbit('bubble', 2.0, 0.9, (0.16, 0.34), color=[[0, 'white'], [1, 'tint']], life=(26, 38), swirl=0.45), orbit('droplet', 2.4, 0.7, (0.12, 0.22), color='tint2', life=(14, 22)),
            dict(type='ring', tex='ripple', dur=32, offset=[0, 0.1, 0], radius=[[0, 1.1], [1, 1.5]], width=[[0, 0.5], [1, 0.3]], color='tint2:0.6', alpha=[[0, 0.7], [1, 0.3]], local=True),
            floorglow('glow', 2.6, 'tint*0.7', 0.45)),
    crest=fx(column('windlines', (2.6, 3.0), (0, 5.2), 14, color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint']], scroll=0.3, top=(2.6, 1.2)), sprite('droplet', 26, life=[14, 26], size=[0.3, 0.6], shape=dict(type='box', box=[3, 1, 1]),
             vel=dict(mode='up', speed=[0.25, 0.6], spread=30), gravity=0.05, color=[[0, 'white'], [1, 'tint']], alpha=FADE), ring('ripple', (0.5, 5), (2, 0.3), 12, 'tint2', 0.15),
             K.smoke(6, '#cfe8f4', (16, 26), (1.6, 2.6), (0.06, 0.14), 'up', 0.4, 2.0, 0.55, 2.0)))
# ---- stone: shards circling, the ground ringed and thrown up -------------------------------------------------------------------------------
E['stone'] = dict(
    aura=fx(orbit('rock', 1.1, 1.1, (0.22, 0.4), color='#8a8478', life=(30, 40), swirl=0.4, blend='alpha', anim='random', spin=[-30, 30]), orbit('dust', 1.6, 0.8, (0.2, 0.4), color=[[0, 'tint2'], [1, 'tint*0.4']], life=(18, 26), blend='alpha'),
            floorglow('glow', 2.8, 'tint*0.6', 0.35)),
    quake=fx(ring('shock', (0.5, 7.4), (2.2, 0.3), 11, 'tint2:0.6', 0.1), ring('crack', (0.5, 6.4), (1.2, 0.2), 14, 'white', 0.08, axis=False), debris(30, '#7a7468', speed=(0.45, 1.0), spread=40, r=6.0, size=(0.4, 0.9)),
             K.smoke(14, '#8a8070', (22, 36), (1.6, 2.8), (0.08, 0.2), 'out', 0.3, 5.0, 0.6, 2.0), decal('crack', 12, 90, 'alpha', 'white', 0.8)))
# ---- swamp: a spore haze, a plague that settles on a foe -----------------------------------------------------------------------------------
E['swamp'] = dict(
    aura=fx(orbit('spore', 2.4, 1.0, (0.2, 0.4), color=[[0, 'tint2'], [1, 'tint*0.5']], life=(26, 38), swirl=0.2), K.smoke(1, '#3d4a2a', (30, 44), (1.0, 1.6), (0.01, 0.03), 'up', 0.6, 0.4, 0.3, 1.6, emit=dict(rate=1.0), dur=32, local=True),
            orbit('droplet', 0.8, 0.5, (0.12, 0.2), color='tint', life=(12, 18)), floorglow('glow', 3.0, 'tint*0.5', 0.4)),
    plague=fx(sprite('spore', 1, dur=26, emit=dict(rate=3.0), shape=dict(type='sphere', r=0.7), vel=dict(mode='up', speed=[0.01, 0.05]), life=[16, 26], size=[0.3, 0.6], color=[[0, 'tint2'], [1, 'tint*0.4']], alpha=FADE, offset=[0, 1.0, 0], local=True),
              K.smoke(1, '#2e3a1e', (22, 30), (0.9, 1.4), (0.01, 0.03), 'up', 0.8, 0.4, 0.35, 1.6, emit=dict(rate=0.9), dur=26, local=True)))
# ---- nature: petals about the body; roots erupting, a bloom that mends ----------------------------------------------------------------------
E['nature'] = dict(
    aura=fx(orbit('petal', 2.0, 0.95, (0.2, 0.36), color=[[0, 'white'], [1, 'tint']], life=(26, 38), swirl=0.5), orbit('leaf', 1.4, 0.7, (0.2, 0.34), color='tint2', life=(22, 32), swirl=0.3),
            orbit('flare', 1.0, 0.6, (0.1, 0.2), color=[[0, 'white'], [1, 'tint2']], life=(12, 20)), floorglow('glow', 2.6, 'tint*0.6', 0.4)),
    roots=fx(column('windlines', (0.7, 0.9), (0, 3.2), 18, color=[[0, 'tint2'], [1, 'tint*0.5']], scroll=0.06, twist=260), sprite('leaf', 14, life=[16, 28], size=[0.3, 0.6], shape=dict(type='disc', r=1.1),
             vel=dict(mode='up', speed=[0.15, 0.4], spread=30), gravity=0.03, color=[[0, 'white'], [1, 'tint']], alpha=FADE), ring('shock', (0.2, 2.2), (0.8, 0.1), 8, 'tint2:0.6'), decal('rune', 3.2, 24, 'add', 'tint2', 0.8)),
    bloom=fx(ring('shock', (0.5, 6), (1.8, 0.2), 14, 'tint2:0.6', 0.1), sprite('petal', 26, life=[24, 40], size=[0.25, 0.5], shape=dict(type='sphere', r=1.4), vel=dict(mode='out', speed=[0.12, 0.3], up=[0.1, 0.2]),
              gravity=-0.003, color=[[0, 'white'], [1, 'tint']], alpha=FADE), sprite('flare', 8, life=[14, 22], size=[0.3, 0.6], offset=[0, 1.0, 0], shape=dict(type='sphere', r=1.0), vel=dict(mode='up', speed=[0.05, 0.15]), color='tint2', alpha=FADE)))
# ---- blood: motes and a crimson streak; the drain beam ------------------------------------------------------------------------------------
E['blood'] = dict(
    aura=fx(orbit('droplet', 2.2, 0.85, (0.14, 0.28), color=[[0, 'tint2'], [1, 'tint*0.5']], life=(22, 32), swirl=0.4), orbit('glow', 0.8, 0.6, (0.5, 0.9), color='tint*0.6', life=(16, 24)),
            trail('streak', 1.8, (0.3, 0.6), color=[[0, 'tint2'], [1, 'tint*0.3']], life=(10, 16)), floorglow('glow', 2.6, 'tint*0.7', 0.5)),
    drain=fx(beam('energy', 10, (0.5, 0.5), 10, color=[[0, 'tint2'], [1, 'tint']], scroll=-0.9, jitter=0.25, segments=14), sprite('droplet', 10, life=[10, 16], size=[0.2, 0.38], shape=dict(type='sphere', r=0.6),
             vel=dict(mode='out', speed=[0.05, 0.15]), color=[[0, 'tint2'], [1, 'tint*0.5']], alpha=FADE)))
# ---- wind: gust ribbons, a speed streak, a cyclone ----------------------------------------------------------------------------------------
E['wind'] = dict(
    aura=fx(column('windlines', (0.9, 1.0), (0, 2.2), 32, color='tint2:0.5', scroll=0.5, twist=90, offset=[0, 0.0, 0], local=True), orbit('feather', 1.0, 0.9, (0.2, 0.36), color=[[0, 'white'], [1, 'tint']], life=(22, 32), swirl=0.7),
            trail('cf_wind', 1.4, (0.8, 1.4), color='tint2:0.6', life=(8, 12), orient='vel'), floorglow('glow', 2.4, 'tint2*0.5', 0.3)),
    cyclone=fx(column('windlines', (1.2, 3.6), (0, 9), 60, color=[[0, 'white'], [1, 'tint']], scroll=0.9, twist=420, top=(1.6, 4.2)), sprite('cf_wind', 1, dur=56, emit=dict(rate=1.0), shape=dict(type='ring', r=2.4), vel=dict(mode='up', speed=[0.1, 0.25]), swirl=0.9,
               life=[16, 26], size=[1.0, 1.8], color='tint2:0.6', alpha=FADE), sprite('feather', 1, dur=56, emit=dict(rate=1.2), shape=dict(type='ring', r=2.0), vel=dict(mode='up', speed=[0.12, 0.3]), swirl=0.8,
               life=[20, 34], size=[0.3, 0.6], color='white', alpha=FADE), sprite('dust', 1, dur=56, emit=dict(rate=2.0), shape=dict(type='disc', r=2.4), vel=dict(mode='up', speed=[0.1, 0.3]), swirl=0.7, life=[16, 26], size=[0.4, 0.8],
               blend='alpha', color='#a89e8a', alpha=FADE), ring('shock', (0.5, 5), (1.6, 0.2), 10, 'tint2:0.6', 0.1)))
# ---- shadow: a dark smoke and afterimages; slashes out of nowhere ------------------------------------------------------------------------
E['shadow'] = dict(
    aura=fx(orbit('smoke', 1.6, 0.8, (0.8, 1.4), color='#14101c', life=(20, 30), swirl=0.3, blend='alpha', alpha=[[0, 0], [0.2, 0.55], [1, 0]]), orbit('soft', 1.4, 0.8, (0.2, 0.4), color=[[0, 'tint2'], [1, 'tint*0.4']], life=(16, 24)),
            trail('smoke', 2.0, (0.9, 1.3), color='#1a1426', life=(14, 20), blend='alpha', alpha=[[0, 0], [0.15, 0.5], [1, 0]]), floorglow('glow', 2.6, 'tint*0.5', 0.4)),
    slash=fx(sprite('cfx_slash', 1, life=7, size=5, rot=[-40, 40], offset=[0, 1.1, 0], color=[[0, 'white'], [1, 'tint2']], alpha=POP), sprite('cf_smoke', 6, life=[10, 18], size=[1.0, 1.8], blend='alpha', color='#120d1c',
             shape=dict(type='sphere', r=0.6), vel=dict(mode='out', speed=[0.05, 0.14]), alpha=[[0, 0], [0.15, 0.7], [1, 0]], offset=[0, 1.0, 0]), sparks(10, (0.3, 0.8), 70, mode='rand', color=[[0, 'white'], [1, 'tint']], up=1.0)),
    vanish=fx(sprite('cf_smoke', 14, life=[16, 28], size=[1.4, 2.4], blend='alpha', color='#120d1c', shape=dict(type='sphere', r=0.9), vel=dict(mode='out', speed=[0.05, 0.18]), alpha=[[0, 0], [0.15, 0.8], [1, 0]], offset=[0, 1.0, 0]),
              ring('shock', (0.4, 3.2), (1.2, 0.1), 9, 'tint:0.6')))
# ---- ender: rift motes and a distortion; portals that drag foes in ----------------------------------------------------------------------
E['ender'] = dict(
    aura=fx(orbit('star4', 1.8, 0.9, (0.14, 0.3), color=[[0, 'white'], [1, 'tint']], life=(22, 34), swirl=0.45), orbit('hex', 0.7, 0.8, (0.3, 0.55), color='tint2:0.6', life=(14, 20)),
            orbit('glow', 0.6, 0.5, (0.5, 0.9), color='tint*0.6', life=(18, 26)), floorglow('glow', 2.6, 'tint*0.6', 0.45)),
    rift=fx(sprite('glow', 1, dur=1, life=34, emit=dict(burst=1), offset=[0, 1.2, 0], size=[[0, 0.5], [0.3, 3.2, 'out'], [1, 3.8]], color='tint*0.5', alpha=[[0, 0], [0.2, 0.9], [0.9, 0.9], [1, 0]]),
            gather(5.0, 30, 3.8, 'star4', 0.09, up=1.2, color=[[0, 'tint*0.5'], [0.6, 'tint'], [1, 'white']]), sphere('band', (0.3, 2.4), 30, 'tint2:0.5', offset=[0, 1.2, 0]), decal('rune', 5.5, 34, 'add', 'tint2', 0.9)),
    implode=fx(flash(7, 'flare', 6, 1.2, 'tint2'), ring('shock', (4.5, 0.2), (1.8, 0.4), 8, 'tint2', 0.15), sparks(28, (0.5, 1.2), 85, mode='out', color=[[0, 'white'], [1, 'tint']], up=1.2), sphere('band', (3.4, 0.2), 9, 'tint:0.6', offset=[0, 1.2, 0])))

if __name__ == '__main__':
    n = 0
    for el, effects in E.items():
        d = os.path.join(OUT, el)
        os.makedirs(d, exist_ok=True)
        for name, e in effects.items():
            json.dump(e, open(os.path.join(d, name + '.json'), 'w'), indent=1)
            n += 1
    print(n, 'effects for', len(E), 'elements')
