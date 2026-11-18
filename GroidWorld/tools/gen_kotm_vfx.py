#!/usr/bin/env python3
"""The KOTM beasts' effect files (docs/VFX.md, docs/beasts/KOTM.md "Effects"): assets/groidcinematics/vfx/kotm/<beast>/<effect>.json.

Each beast has its own visual language, built from the layer blocks below (Photon's idea of reusable emitters, kept small): what its blows throw
off (sparks off iron, a sonic pulse, a splash, petals, rock chips...), how its power gathers and goes off, how it dies. No beast's effect is another's
recoloured: they differ in sprites, motion and structure, not only tint. Edit an effect here (or in tools/vfx_editor, then copy it back here) and run:

    python3 tools/gen_kotm_vfx.py          # from GroidWorld/; rewrites every kotm effect file

Every file has `hit`, `blast` (authored for a radius of 4: the game scales it), `death` and `enrage`; the rest are a beast's own moves.
"""
import json
import os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'vfx', 'kotm')
FADE = [[0, 0], [0.1, 1], [1, 0]]


def _m(d, k):
    """A block with the caller's overrides (any key; None removes one)."""
    for key, v in k.items():
        if v is None:
            d.pop(key, None)
        else:
            d[key] = v
    return d
POP = [[0, 1], [1, 0]]


# ---- blocks ------------------------------------------------------------------------------------------------------------------------

def flash(size=3, tex='flare', life=5, up=1.0, color=None, **k):
    return _m(dict(tex=tex, emit=dict(burst=1), offset=[0, up, 0], life=life, size=size, rot=0, color=color or [[0, 'white'], [1, 'tint']],
                alpha=POP, sizeLife=[[0, 0.5], [0.3, 1, 'out'], [1, 0.8]]), k)


def sparks(n=16, speed=(0.35, 0.9), spread=75, mode='dir', color=None, life=(6, 13), size=(0.12, 0.26), stretch=3.0, gravity=0.05, up=0.0, **k):
    return _m(dict(tex='streak', emit=dict(burst=n), life=list(life), size=list(size), stretch=stretch, offset=[0, up, 0],
                vel=dict(mode=mode, speed=list(speed), spread=spread), gravity=gravity, drag=0.9,
                color=color or [[0, 'white'], [0.25, 'tint:0.6'], [1, 'tint*0.5']], alpha=[[0, 1], [0.7, 1], [1, 0]]), k)


def smoke(n=6, color='#8c8a82', life=(16, 26), size=(1.0, 1.6), speed=(0.03, 0.08), mode='out', up=0.0, r=0.5, alpha=0.55, grow=1.8, blend='alpha',
          tex='smoke', spread=40, **k):
    return _m(dict(tex=tex, blend=blend, emit=dict(burst=n), offset=[0, up, 0], shape=dict(type='sphere', r=r), vel=dict(mode=mode, speed=list(speed), spread=spread),
                life=list(life), size=list(size), sizeLife=[[0, 0.5], [1, grow, 'out']], drag=0.93, spin=[-3, 3], color=color,
                alpha=[[0, 0], [0.12, alpha], [1, 0]]), k)


def ring(tex='shock', r=(0.3, 5), w=(1.2, 0.2), dur=9, color='tint:0.6', up=0.12, ease='out3', h=None, axis=False, **k):
    d = dict(type='ring', tex=tex, dur=dur, offset=[0, up, 0], radius=[[0, r[0]], [1, r[1], ease]], width=[[0, w[0]], [1, w[1]]], color=color,
             alpha=[[0, 1], [1, 0]])
    _m(d, k)
    if h:
        d['height'] = [[0, h[0]], [1, h[1]]]
    if axis:
        d['axisDir'] = True
    return d


def debris(n=14, color='#7d7770', speed=(0.35, 0.75), spread=55, life=(24, 40), size=(0.3, 0.6), r=1.4, tex='rock', blend='alpha', **k):
    return _m(dict(tex=tex, blend=blend, anim='random', emit=dict(burst=n), offset=[0, 0.4, 0], shape=dict(type='disc', r=r),
                vel=dict(mode='up', speed=list(speed), spread=spread), gravity=0.06, collide=True, bounce=0.25, life=list(life), size=list(size),
                spin=[-25, 25], color=color, alpha=[[0, 1], [0.85, 1], [1, 0]]), k)


def decal(tex='scorch', size=5, life=140, blend='alpha', color='white', alpha=0.9, **k):
    return _m(dict(tex=tex, blend=blend, orient='flat', emit=dict(burst=1), offset=[0, 0.06, 0], life=life, size=size, color=color,
                alpha=[[0, 0], [0.03, alpha], [0.75, alpha * 0.95], [1, 0]]), k)


def motes(rate=2.0, dur=40, tex='ember', r=2.0, speed=(0.02, 0.06), mode='up', life=(20, 34), size=(0.12, 0.25), color=None, up=0.0, shape='sphere',
          **k):
    return _m(dict(tex=tex, emit=dict(rate=rate), dur=dur, offset=[0, up, 0], shape=dict(type=shape, r=r), vel=dict(mode=mode, speed=list(speed), spread=30),
                life=list(life), size=list(size), color=color or [[0, 'white'], [0.3, 'tint'], [1, 'tint*0.4']], alpha=FADE), k)


def gather(rate=4.0, dur=24, r=3.0, tex='ember', pull=0.06, life=(10, 16), size=(0.15, 0.3), up=1.0, color=None, **k):
    """Power drawn in: motes born round a shell that fall to its middle (a charge)."""
    return _m(dict(tex=tex, emit=dict(rate=rate), dur=dur, offset=[0, up, 0], shape=dict(type='sphere', r=r, surface=True), pull=pull, drag=0.9,
                life=list(life), size=list(size), stretch=1.5, color=color or [[0, 'tint*0.5'], [0.6, 'tint'], [1, 'white']],
                alpha=[[0, 0], [0.3, 1], [1, 0.6]], local=True), k)


def glow(size=3, dur=24, up=1.0, tex='glow', color='tint', grow=(0.2, 1), **k):
    """A light that swells over a charge (one sprite living the layer's whole time)."""
    return _m(dict(tex=tex, emit=dict(burst=1), dur=1, offset=[0, up, 0], life=dur, size=size, rot=0, sizeLife=[[0, grow[0]], [0.85, grow[1], 'in'], [1, grow[1] * 1.3]],
                color=color, alpha=[[0, 0], [0.2, 0.8], [0.9, 1], [1, 0]], local=True), k)


def beam(tex='energy', length=12, width=(1.2, 1.2), dur=20, color=None, scroll=0.4, jitter=0, branches=0, grow=None, segments=12, at=None, **k):
    d = dict(type='beam', tex=tex, len=length, dur=dur, width=width if isinstance(width, list) and isinstance(width[0], list) else [[0, width[0]], [0.15, width[1]], [0.85, width[1]], [1, 0]],
             color=color or 'tint:0.7', scroll=scroll, repeat=3, segments=segments, alpha=[[0, 1], [0.85, 1], [1, 0]])
    _m(d, k)
    if at:
        d['at'] = at
    if jitter:
        d.update(jitter=jitter, rejitter=2)
    if branches:
        d['branches'] = branches
    if grow:
        d['grow'] = grow
    return d


def arc(span=150, r=3.5, w=1.4, dur=7, tilt=0, color=None, tex='arc', up=1.5, tail=110, **k):
    return _m(dict(type='arc', tex=tex, span=span, radius=r, width=w, dur=dur, tilt=tilt, tail=tail, offset=[0, up, 0], color=color or [[0, 'white'], [0.5, 'tint:0.7'], [1, 'tint']],
                alpha=[[0, 1], [0.6, 1], [1, 0]]), k)


def column(tex='windlines', r=(1, 1.4), h=(0, 6), dur=20, color='tint:0.6', scroll=0.08, twist=0, top=None, **k):
    d = dict(type='column', tex=tex, dur=dur, radius=[[0, r[0]], [1, r[1]]], height=[[0, h[0]], [0.25, h[1], 'out'], [1, h[1]]], color=color, scroll=scroll,
             repeat=2, alpha=[[0, 0], [0.15, 0.55], [0.8, 0.45], [1, 0]])
    _m(d, k)
    if twist:
        d['twist'] = twist
    if top:
        d['radiusTop'] = [[0, top[0]], [1, top[1]]]
    return d


def sphere(tex='band', r=(0.5, 4), dur=10, color='tint:0.6', **k):
    return _m(dict(type='sphere', tex=tex, dur=dur, radius=[[0, r[0]], [1, r[1], 'out']], color=color, alpha=[[0, 0.9], [1, 0]]), k)


def sprite(tex, n=1, **k):
    d = dict(tex=tex, emit=dict(burst=n))
    d.update(k)
    return d


def fx(*layers, life=None):
    d = dict(layers=list(layers))
    if life:
        d['life'] = life
    return d


EFFECTS = {}


def beast(name, **effects):
    EFFECTS[name] = effects


# ---- the beasts ----------------------------------------------------------------------------------------------------------------------
# tint / tint2 per beast are in each Entity's vfxTint / vfxTint2.

IRON = '#8c8a82'

# Grugantuar: artillery that walks. Iron, ordnance, steam, a green reactor (tint) and hot metal (tint2). Everything is mechanical: sparks, shells, vents.
beast('grugantuar',
      hit=fx(flash(2.4, 'cf_star4', 4, 0, color=[[0, 'white'], [1, 'tint2']]), sparks(16, color=[[0, 'white'], [0.25, 'tint2:0.6'], [1, 'tint2*0.5']], collide=True, bounce=0.35),
             ring('shock', (0.2, 1.8), (0.8, 0.1), 6, 'tint2:0.5', 0, 'out', axis=True), smoke(4, IRON)),
      blast=fx(flash(8, up=1.2, color=[[0, 'white'], [1, 'tint2']]),
               dict(tex='smoke', emit=dict(burst=12), offset=[0, 1, 0], shape=dict(type='sphere', r=1.0), vel=dict(mode='out', speed=[0.12, 0.3], up=[0.05, 0.12]),
                    drag=0.86, life=[8, 13], size=[2.4, 3.6], sizeLife=[[0, 0.6], [1, 1.5, 'out']], spin=[-6, 6],
                    color=[[0, 'white'], [0.25, 'tint2:0.8'], [0.7, 'tint2*0.6'], [1, '#301008']], alpha=[[0, 1], [0.6, 0.8], [1, 0]], bright=1.1),
               smoke(14, [[0, '#2c2a28'], [1, '#6a6862']], (34, 60), (2.6, 4.0), (0.06, 0.2), 'up', 1.2, 1.4, 0.8, 2.2, delay=3),
               debris(18), sparks(26, (0.5, 1.1), mode='rand', up=1, color=[[0, 'white'], [0.3, 'tint2:0.7'], [1, 'tint2*0.4']]),
               ring('shock', (0.5, 6.5), (1.6, 0.2), 10, [[0, 'tint2:0.6'], [1, 'tint2*0.4']]),
               ring('band', (0.3, 3.6), (0.6, 1.8), 8, 'tint2:0.7', 0.1, 'out', h=(1.6, 0.2)), decal('scorch', 5.5)),
      death=fx(flash(10, 'flare', 8, 3), sphere('band', (1, 9), 12, 'tint:0.5'), sparks(60, (0.4, 1.4), mode='rand', up=3, life=(10, 26)),
               smoke(24, [[0, '#2a2a28'], [1, '#77756e']], (50, 90), (3, 5), (0.05, 0.18), 'up', 3, 3, 0.85, 2.4),
               motes(6, 60, 'ember', 3, (0.04, 0.1), up=2, color=[[0, 'white'], [0.4, 'tint'], [1, 'tint*0.3']]), debris(24, speed=(0.4, 1.0))),
      enrage=fx(ring('shock', (0.5, 10), (2, 0.3), 14, 'tint2:0.5'), smoke(10, '#d8d6d0', (20, 34), (2, 3), (0.2, 0.4), 'up', 4, 1.5, 0.5, 2.0, spread=25),
                motes(8, 30, 'streak', 2.5, (0.15, 0.3), stretch=2, color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint2*0.3']])),
      # a shell leaving a rail: a muzzle flash forward, a smoke ring, the barrel's heat
      muzzle=fx(flash(3.5, 'cf_starburst', 3, 0, color=[[0, 'white'], [1, 'tint']]), sparks(10, (0.4, 0.8), 25, color=[[0, 'white'], [1, 'tint']]),
                ring('band', (0.2, 1.6), (0.5, 0.2), 8, 'white', 0, 'out', axis=True), smoke(6, '#b9b7b0', (18, 30), (0.8, 1.3), (0.05, 0.12), 'dir', spread=20)),
      # the rails charging: green light runs in along the guns
      rail_charge=fx(gather(6, 26, 2.2, 'ember', 0.07, up=0), glow(2.6, 26, 0, color='tint'), sparks(3, (0.1, 0.25), 180, mode='rand', delay=10)),
      # vent: scalding steam out of its back, rising in a sheet
      vent=fx(dict(tex='smoke', blend='alpha', emit=dict(rate=5), dur=70, shape=dict(type='box', box=[3, 0.5, 1.5]), vel=dict(mode='up', speed=[0.25, 0.45], spread=18),
                   drag=0.95, life=[16, 28], size=[1.2, 2.2], sizeLife=[[0, 0.4], [1, 2.4, 'out']], spin=[-3, 3], color='#e8e6e0', alpha=[[0, 0], [0.1, 0.6], [1, 0]]),
              motes(3, 70, 'streak', 1.5, (0.2, 0.4), stretch=2, color=[[0, 'white'], [0.5, 'tint2'], [1, 'tint2*0.2']]),
              glow(4, 70, 0, color='tint2', grow=(0.6, 1.0))),
      # the piston fist driving out: a recoil burst at the elbow and a wake of pressure down the lane
      piston=fx(sprite('cf_streak', 6, life=[6, 9], size=[3, 5], orient='dir', rot=[0, 360], color='white', alpha=POP, shape=dict(type='line', len=12)),
                ring('shock', (0.3, 2.4), (0.8, 0.1), 7, 'tint2:0.5', 0, 'out', axis=True),
                smoke(8, IRON, (12, 20), (1, 1.6), (0.15, 0.35), 'dir', spread=15)),
      # the annihilator: the eye beam (the beam entity does the harm; this is how it looks)
      annihilator_charge=fx(gather(10, 30, 4, 'ember', 0.1, up=0), glow(5, 30, 0), ring('band', (5, 0.5), (0.4, 1.2), 30, 'tint', 0, 'in', axis=True)),
      annihilator=fx(beam('energy', 64, (4.5, 4.5), 30, [[0, 'white'], [1, 'tint:0.6']], 0.8), beam('beamcore', 64, (1.8, 1.8), 30, 'white', 0),
                     dict(tex='streak', emit=dict(rate=6), dur=30, shape=dict(type='path', r=2.5, len=64), vel=dict(mode='dir', speed=[0.6, 1.2], spread=10),
                          life=[5, 9], size=[0.3, 0.5], stretch=4, color='tint:0.5', alpha=POP),
                     motes(4, 30, 'cf_star4', 0.4, (0, 0.01), life=(3, 5), size=(2, 3.5), color='white', at='target')),
      flare=fx(motes(3, 200, 'ember', 0.3, (0.0, 0.02), 'rand', (10, 18), (0.2, 0.35), color=[[0, 'white'], [0.3, '#ff5a3a'], [1, '#601010']]),
               glow(2.5, 200, 0, color='#ff6a4a', grow=(0.9, 1.1))),
      smash=fx(ring('shock', (0.5, 9), (2.4, 0.3), 12, 'tint2:0.4'), debris(30, speed=(0.4, 0.9), r=3), smoke(16, '#8a7f70', (24, 40), (2.4, 3.6), (0.12, 0.3), 'out', 0.4, 3.0, 0.7, 2.0),
               decal('crack', 9, 120, 'alpha', '#202020', 0.8)),
      # Signature moves (docs/beasts/KOTM_OVERHAUL.md), all from the library: no models of their own.
      # Siege Stride: a foot coming down, a ring of heat running out of it and the iron dust it throws
      stamp=fx(flash(5, 'cf_starburst', 4, 0.3, color=[[0, 'white'], [1, 'tint2']]), ring('shock', (0.5, 8), (2.2, 0.3), 12, [[0, 'tint2:0.7'], [1, 'tint2*0.3']]),
               smoke(14, IRON, (22, 36), (2.2, 3.2), (0.12, 0.3), 'out', 0.3, 2.6, 0.7, 2.0), debris(20, speed=(0.4, 0.9), r=2.5), sparks(18, (0.4, 1.0), mode='rand', up=1.5, color=[[0, 'white'], [1, 'tint2*0.4']]),
               decal('crack', 8, 140, 'alpha', '#201814', 0.85)),
      # Slag Sweep: molten iron flung off the fist along its swing, then the slag lying where it fell
      slag_arc=fx(arc(150, 4.5, 2.2, 8, 0, [[0, 'white'], [1, 'tint2']], up=1.4), sparks(30, (0.4, 1.0), 80, mode='dir', color=[[0, 'white'], [0.3, 'tint2'], [1, 'tint2*0.3']], life=(10, 22), gravity=0.08),
                  smoke(6, IRON, (16, 26), (1, 1.6), (0.05, 0.12), 'dir', spread=40)),
      slag_pool=fx(decal('scorch', 3.5, 160, 'alpha', 'white', 0.95), glow(3, 90, 0.1, color='tint2', grow=(0.8, 1.0)),
                   motes(3, 80, 'ember', 1.4, (0.02, 0.06), 'up', (14, 24), (0.15, 0.3), color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint2*0.2']]),
                   smoke(0, IRON, (16, 26), (1, 1.6), (0.05, 0.1), 'up', 0.3, 1.5, 0.5, 2.0, emit=dict(rate=2), dur=80)),
      )

# Grumpzilla: it does not watch, it listens. Sound made visible (nested arcs, ripples running over the ground), sculk souls, and darkness.
SCULK = '#0b2f3a'
beast('grumpzilla',
      hit=fx(sprite('sonic', 1, life=7, size=3.2, orient='dir', rot=0, color='tint', alpha=POP, sizeLife=[[0, 0.4], [1, 1.4, 'out']]),
             sprite('sonic', 1, delay=2, life=7, size=3.0, orient='dir', rot=0, color='tint:0.5', alpha=POP, sizeLife=[[0, 0.4], [1, 1.6, 'out']]),
             motes(0, 1, 'spore', 0.5, (0.04, 0.1), 'out', (14, 24), (0.25, 0.4), emit=dict(burst=8), color=[[0, 'tint'], [1, SCULK]])),
      blast=fx(ring('ripple', (0.5, 6), (2.5, 2.5), 14, 'tint', 0.1), ring('ripple', (0.3, 4), (2, 2), 14, 'tint:0.5', 0.1, delay=4),
               ring('ripple', (0.2, 2.5), (1.5, 1.5), 14, 'tint*0.6', 0.1, delay=8),
               smoke(10, SCULK, (30, 50), (2, 3), (0.05, 0.12), 'up', 0.6, 1.5, 0.75, 2.0),
               motes(0, 1, 'spore', 2, (0.08, 0.2), 'up', (20, 40), (0.3, 0.5), emit=dict(burst=20), swirl=0.03, color=[[0, 'white'], [0.3, 'tint'], [1, SCULK]])),
      death=fx(*[ring('ripple', (0.5, 14), (3, 3), 30, 'tint', 0.1, delay=i * 8) for i in range(4)],
               motes(10, 80, 'spore', 4, (0.05, 0.15), 'up', (30, 50), (0.3, 0.6), up=2, swirl=0.02, color=[[0, 'white'], [0.3, 'tint'], [1, SCULK]]),
               smoke(30, SCULK, (60, 100), (3, 5), (0.03, 0.1), 'up', 2, 4, 0.8, 2.5)),
      enrage=fx(*[sprite('sonic', 1, delay=i * 3, life=10, size=8, orient='dir', rot=0, offset=[2, 0, 0], color='tint', alpha=POP, sizeLife=[[0, 0.3], [1, 1.6, 'out']]) for i in range(4)],
                ring('ripple', (1, 16), (3, 3), 20, 'tint', -0.8)),
      # the sonic boom to a sound: a beam of nested arcs flying down the line
      sonic=fx(beam('energy', 20, (1.0, 1.4), 10, [[0, 'white'], [1, 'tint']], 1.4, grow=[[0, 0], [0.3, 1, 'out']]),
               *[dict(tex='sonic', emit=dict(burst=1), delay=i * 2, at='origin', shape=dict(type='point'), vel=dict(mode='dir', speed=[1.6, 1.6]), life=12, size=3, orient='dir', rot=0,
                      color='tint', alpha=[[0, 1], [1, 0]], sizeLife=[[0, 0.5], [1, 1.5]]) for i in range(5)]),
      # the dorsal plates lighting front to back before the breath
      dorsal=fx(motes(8, 40, 'ember', 1.2, (0.02, 0.05), 'up', (8, 14), (0.3, 0.5), shape='line', color=[[0, 'white'], [1, 'tint']]),
                gather(8, 40, 3, 'spore', 0.08, up=0)),
      echo=fx(ring('ripple', (0.5, 12), (1.5, 1.5), 16, 'tint', 0.1), sprite('sonic', 1, life=10, size=5, orient='flat', rot=0, color='tint', alpha=POP, sizeLife=[[0, 0.4], [1, 2]])),
      blackout=fx(sphere('band', (2, 24), 16, SCULK), smoke(30, '#05080b', (60, 90), (4, 6), (0.2, 0.4), 'out', 1, 2, 0.85, 2.5)),
      tongue=fx(beam('energy', 10, (0.5, 0.5), 8, [[0, '#ffb0c0'], [1, 'tint']], 0.2, grow=[[0, 0], [0.4, 1, 'out'], [1, 0.2]]),
                motes(0, 1, 'droplet', 0.3, (0.05, 0.12), 'rand', (10, 18), (0.15, 0.25), emit=dict(burst=6), at='target', gravity=0.04, color='#d08aa0')),
      )

# Vissiyah: fire and a mother's fury. Licks of flame, gold embers rising, heat smoke, scorched ground.
EMBERS = [[0, 'white'], [0.25, 'tint2'], [0.7, 'tint'], [1, '#3a0a04']]
beast('vissiyah',
      hit=fx(sprite('cf_flame', 6, anim='life', life=[8, 12], size=[1.2, 1.8], shape=dict(type='sphere', r=0.4), vel=dict(mode='up', speed=[0.05, 0.12], spread=40), color='white', alpha=FADE),
             motes(0, 1, 'ember', 0.4, (0.1, 0.3), 'out', (12, 22), (0.1, 0.2), emit=dict(burst=12), gravity=-0.01, color=EMBERS),
             flash(2, 'glow', 4, 0, color='tint2')),
      blast=fx(flash(7, up=1, color=[[0, 'white'], [1, 'tint2']]),
               sprite('cf_flame', 18, anim='life', life=[12, 20], size=[2, 3.2], shape=dict(type='disc', r=2.5), offset=[0, 0.5, 0], vel=dict(mode='up', speed=[0.08, 0.2], spread=20), color='white', alpha=FADE),
               column('fire_scroll', (2.2, 1.0), (0, 6), 14, [[0, 'tint2:0.6'], [1, 'tint']], 0.15, top=(1.2, 0.2)),
               motes(0, 1, 'ember', 2, (0.1, 0.35), 'up', (20, 40), (0.12, 0.22), emit=dict(burst=30), color=EMBERS, noise=0.02),
               smoke(10, '#2a1a14', (40, 60), (2.5, 3.5), (0.08, 0.16), 'up', 3, 1.5, 0.6, 2.0, delay=4), decal('scorch', 6)),
      death=fx(column('fire_scroll', (4, 0.5), (0, 16), 40, [[0, 'tint2:0.5'], [1, 'tint']], 0.2, top=(2, 0.1)),
               motes(14, 80, 'ember', 4, (0.1, 0.3), 'up', (30, 60), (0.15, 0.3), color=EMBERS, noise=0.02),
               smoke(30, '#1c120e', (60, 100), (4, 6), (0.08, 0.2), 'up', 4, 4, 0.75, 2.5), decal('scorch', 12, 300)),
      enrage=fx(ring('shock', (1, 14), (3, 0.5), 14, 'tint2:0.5'), sprite('cf_flame', 30, anim='life', life=[14, 22], size=[2, 3], shape=dict(type='ring', r=4), vel=dict(mode='up', speed=[0.1, 0.25]), color='white', alpha=FADE),
                motes(0, 1, 'ember', 4, (0.2, 0.5), 'out', (20, 34), (0.15, 0.25), emit=dict(burst=40), color=EMBERS)),
      breath_charge=fx(gather(10, 30, 2.5, 'ember', 0.08, up=0, color=EMBERS), glow(3, 30, 0, color='tint2')),
      breath=fx(dict(tex='cf_flame', emit=dict(rate=10), dur=40, shape=dict(type='cone', angle=8, r=0.3), vel=dict(mode='out', speed=[0.9, 1.3]), drag=0.97,
                     life=[12, 18], size=[1.2, 2], sizeLife=[[0, 0.3], [1, 3.5, 'out']], color='white', alpha=FADE, collide=True),
                dict(tex='smoke', blend='alpha', emit=dict(rate=4), dur=40, shape=dict(type='cone', angle=12, r=0.3), vel=dict(mode='out', speed=[0.6, 1]), drag=0.95,
                     life=[20, 34], size=[2, 3], sizeLife=[[0, 0.3], [1, 3, 'out']], color='#2a1a14', alpha=[[0, 0], [0.4, 0.5], [1, 0]]),
                motes(6, 40, 'ember', 0.5, (0.6, 1.0), 'dir', (14, 24), (0.12, 0.2), color=EMBERS)),
      burn=fx(sprite('cf_flame', 10, anim='loop:14', life=[60, 100], size=[1, 1.8], shape=dict(type='line', len=8), offset=[0, 0.4, 0], color='white', alpha=[[0, 0], [0.1, 1], [0.8, 1], [1, 0]]),
              decal('scorch', 3, 160), motes(2, 80, 'ember', 1, (0.04, 0.1), shape='line', color=EMBERS)),
      mend=fx(sphere('band', (5, 4), 100, 'tint2:0.4'), motes(6, 100, 'ember', 5, (0.0, 0.02), pull=0.03, color=[[0, 'tint'], [1, 'white']], up=4)),
      buffet=fx(arc(170, 6, 3, 9, 0, [[0, 'white'], [1, 'tint2']], 'cf_brush', 3, 140), smoke(10, '#c8b8a8', (14, 22), (1.5, 2.5), (0.3, 0.6), 'dir', 1, 2, 0.4, 2, spread=35)),
      spine_trail=fx(motes(3, 100, 'ember', 0.2, (0, 0.02), 'rand', (6, 10), (0.2, 0.3), color=EMBERS)),
      )

# Jet Oxuwar: a copper mech with a pilot. Jet exhaust (white-blue core, copper heat), arcing electricity (tint2), sparks off plating.
JET = [[0, 'white'], [0.2, 'tint2:0.6'], [0.6, 'tint'], [1, '#201008']]
beast('jetoxuwar',
      hit=fx(sprite('cfx_spark', 1, life=6, size=2.6, rot=[0, 360], color='tint2', alpha=POP), sparks(12, color=[[0, 'white'], [1, 'tint']]),
             beam('energy', 2.5, (0.25, 0.25), 4, 'tint2:0.5', 0, jitter=0.6, branches=2, segments=8)),
      blast=fx(flash(6, up=1, color=[[0, 'white'], [1, 'tint2']]), sprite('cf_lightning', 5, anim='life', life=[5, 8], size=[3, 4.5], shape=dict(type='sphere', r=1.2), offset=[0, 1.5, 0], color='tint2:0.4', alpha=POP),
               sparks(30, (0.4, 1), mode='rand', up=1, color=[[0, 'white'], [0.3, 'tint'], [1, 'tint*0.3']]), ring('shock', (0.5, 5.5), (1.2, 0.2), 9, 'tint2:0.5'),
               smoke(8, '#5a5550', (24, 40), (2, 3), (0.08, 0.16), 'up', 1, 1.2, 0.6), decal('scorch', 4.5)),
      death=fx(flash(9, up=3), *[beam('energy', 8, (0.4, 0.4), 6, 'tint2:0.4', 0, jitter=2.5, branches=3, delay=i * 5) for i in range(6)],
               sparks(50, (0.3, 1.2), mode='rand', up=3, life=(10, 30)), smoke(20, '#3a3836', (50, 90), (3, 4.5), (0.05, 0.15), 'up', 3, 2.5, 0.8, 2.2)),
      enrage=fx(*[beam('energy', 10, (0.4, 0.4), 6, 'tint2:0.4', 0, jitter=2, branches=2, delay=i * 4, pitch=0) for i in range(4)],
                ring('shock', (0.5, 8), (1.5, 0.2), 10, 'tint2:0.5')),
      # a jet's burn: attached under a thruster, the core white-blue, the plume copper
      jet=fx(dict(tex='glow', emit=dict(rate=12), dur=20, local=False, shape=dict(type='point'), vel=dict(mode='dir', speed=[0.5, 0.8], spread=6), drag=0.85,
                  life=[4, 7], size=[0.8, 1.2], sizeLife=[[0, 1], [1, 0.3]], color=JET, alpha=POP),
             smoke(0, '#6a6460', (12, 20), (0.6, 1.0), (0.2, 0.35), 'dir', spread=10, emit=dict(rate=3), dur=20)),
      dash=fx(sprite('cf_streak', 4, life=[6, 9], size=[4, 6], orient='dir', rot=0, color='tint2:0.5', alpha=POP, shape=dict(type='box', box=[2, 2, 2])),
              ring('band', (0.5, 2.5), (0.6, 0.1), 6, 'tint2:0.5', 1, 'out', axis=True), sparks(10, (0.3, 0.6), 30, color=JET)),
      bolt=fx(beam('energy', 30, (0.9, 0.9), 8, [[0, 'white'], [1, 'tint2']], 0, jitter=1.6, branches=4, segments=20),
              beam('beamcore', 30, (0.3, 0.3), 8, 'white', 0, jitter=1.6, segments=20), flash(5, 'cf_star4', 5, 0, at='target', color='tint2')),
      charged=fx(dict(tex='cf_lightning', emit=dict(rate=1.5), dur=200, anim='life', shape=dict(type='sphere', r=1.5), offset=[0, 2.5, 0], local=True, life=[4, 6],
                      size=[2, 3], color='tint2:0.4', alpha=POP)),
      fist_trail=fx(motes(6, 60, 'glow', 0.1, (0.0, 0.01), 'rand', (4, 7), (0.6, 0.9), color=JET)),
      sentry=fx(ring('band', (2.5, 2.5), (0.3, 0.3), 120, 'tint2:0.4', 0.05), sprite('rune', 1, orient='flat', life=120, size=5.5, rot=0, spin=1.5, offset=[0, 0.08, 0], color='tint2:0.5', alpha=[[0, 0], [0.05, 0.7], [0.9, 0.7], [1, 0]])),
      )

# Kinghog: a fist fight that gets worse. Weight and dust: ground cracks, rings of dust low and wide, rage like heat haze, crimson spores.
DUST = '#8a7660'
beast('kinghog',
      hit=fx(sprite('cfx_impact', 1, life=6, size=3.2, rot=[0, 360], color=[[0, 'white'], [1, 'tint2']], alpha=POP), smoke(8, DUST, (12, 20), (1.2, 1.8), (0.08, 0.16), r=0.6),
             ring('shock', (0.2, 2.6), (1, 0.1), 6, 'white', 0, 'out', axis=True)),
      blast=fx(sprite('cfx_clash', 1, life=6, size=6, offset=[0, 1, 0], color=[[0, 'white'], [1, 'tint2']], alpha=POP),
               ring('shock', (0.5, 7), (2.4, 0.3), 12, 'white'), smoke(20, DUST, (26, 44), (2.5, 3.6), (0.15, 0.32), 'out', 0.3, 2.5, 0.75, 2.2, spread=12),
               debris(22, speed=(0.45, 0.9)), decal('crack', 7, 140, 'alpha', '#1a1410', 0.85)),
      death=fx(smoke(40, DUST, (60, 100), (3.5, 5), (0.1, 0.25), 'out', 0.5, 4, 0.8, 2.5), debris(30), motes(10, 60, 'spore', 4, (0.03, 0.08), color=[[0, 'tint'], [1, '#300808']]),
               ring('shock', (1, 14), (3, 0.4), 16, 'white')),
      enrage=fx(dict(tex='soft', emit=dict(rate=5), dur=40, shape=dict(type='sphere', r=3), offset=[0, 4, 0], vel=dict(mode='up', speed=[0.05, 0.12]),
                     life=[16, 26], size=[2, 3.5], color='tint', alpha=[[0, 0], [0.3, 0.35], [1, 0]]),
                motes(12, 40, 'spore', 4, (0.04, 0.1), color=[[0, 'tint'], [1, '#300808']]), ring('shock', (1, 12), (3, 0.3), 12, 'tint:0.5')),
      punch=fx(sprite('cfx_impact', 1, life=7, size=4, rot=[0, 360], color=[[0, 'white'], [1, 'tint2']], alpha=POP, offset=[0, 0, 0]),
               sprite('cf_streak', 5, life=[5, 8], size=[3, 5], orient='dir', rot=[0, 360], color='white', alpha=POP, shape=dict(type='sphere', r=0.8)),
               ring('shock', (0.3, 3.4), (1.2, 0.1), 7, 'white', 0, 'out', axis=True)),
      quake=fx(ring('shock', (0.5, 9), (3, 0.3), 14, 'white'), smoke(26, DUST, (30, 50), (3, 4.2), (0.2, 0.4), 'out', 0.3, 3, 0.75, 2.2, spread=10),
               debris(26, speed=(0.5, 1.0), r=3), decal('crack', 10, 160, 'alpha', '#1a1410', 0.9)),
      beat=fx(ring('ripple', (1, 7), (1, 1), 10, 'tint', 3, axis=True), smoke(6, DUST, (14, 22), (1.5, 2.5), (0.1, 0.2), 'out', 4, 1, 0.4)),
      rush_dust=fx(smoke(0, DUST, (14, 24), (2, 3), (0.05, 0.12), 'up', 0.3, 1.5, 0.6, 1.8, emit=dict(rate=4), dur=40)),
      stun=fx(dict(tex='cf_star4', emit=dict(burst=5), shape=dict(type='ring', r=2), offset=[0, 7, 0], local=True, swirl=0.25, life=[40, 60], size=[0.8, 1.2], spin=[-8, 8],
                   color='#fff2a0', alpha=[[0, 0], [0.1, 1], [0.9, 1], [1, 0]])),
      # Signature moves (docs/beasts/KOTM_OVERHAUL.md), all from the library: no models of their own.
      # Quake Drum / Nether Rend: a crack in the ground that glows, then lava bursts up out of it.
      fissure_crack=fx(decal('crack', 6.5, 50, 'alpha', '#120806', 0.95),
                       decal('crack', 6.5, 50, 'add', [[0, 'tint2'], [0.5, 'white'], [1, 'tint']], 0.9, offset=[0, 0.08, 0]),
                       motes(3, 40, 'ember', 1.6, (0.03, 0.09), life=(14, 26), size=(0.12, 0.26), up=0.2, color=[[0, 'white'], [0.4, 'tint2'], [1, 'tint*0.3']])),
      lava_burst=fx(flash(7, 'cf_starburst', 6, 1.2, color=[[0, 'white'], [1, 'tint2']]),
                    column('fire_scroll', (1.0, 1.7), (0, 8), 16, color=[[0, 'white'], [1, 'tint2']], scroll=0.6, top=(0.4, 0.9)),
                    column('windlines', (1.4, 2.4), (0, 6), 18, color='tint:0.5', scroll=0.3, twist=90),
                    sparks(30, (0.4, 1.0), 25, mode='up', color=[[0, 'white'], [0.3, 'tint2'], [1, 'tint*0.4']], gravity=0.06, life=(14, 26), size=(0.15, 0.3)),
                    smoke(14, '#2a2220', (28, 46), (1.8, 3.0), (0.1, 0.2), 'up', 0.3, 1.2, 0.7, 2.0, spread=15),
                    debris(10, '#3a302c', speed=(0.4, 0.85), r=1.2), ring('shock', (0.4, 4.2), (1.8, 0.2), 9, 'tint2:0.6')),
      # Nether Rend: a standing tear: a slit of white fire in a ragged halo, embers drawn in, black smoke trailing off it; lasts 4.5 s.
      rift=fx(column('energy', (0.3, 0.45), (0, 9), 90, color=[[0, 'white'], [0.5, 'tint2'], [1, 'tint']], scroll=0.5, alpha=[[0, 0], [0.1, 1], [0.85, 1], [1, 0]]),
              column('fire_scroll', (0.9, 1.3), (0, 8), 90, color='tint:0.6', scroll=0.25, twist=40, alpha=[[0, 0], [0.15, 0.55], [0.85, 0.45], [1, 0]]),
              dict(tex='glow', emit=dict(burst=1), dur=1, offset=[0, 4, 0], life=90, size=7, rot=0, color=[[0, 'tint2'], [1, 'tint']], alpha=[[0, 0], [0.1, 0.7], [0.85, 0.8], [1, 0]]),
              gather(5, 80, 4.5, 'ember', 0.07, up=4.0, color=[[0, 'tint*0.5'], [0.6, 'tint2'], [1, 'white']]),
              smoke(0, '#1a1214', (24, 40), (1.4, 2.4), (0.04, 0.1), 'up', 0.5, 1.0, 0.6, 2.0, emit=dict(rate=2.5), dur=90),
              ring('shock', (0.5, 6), (1.6, 0.2), 10, 'tint2:0.6'), decal('scorch', 8, 90, 'alpha', '#1a0c08', 0.9)),
      # Anvil Toss: the hurled blocks trail fire; where it lands the gilded shrapnel goes up in gold.
      anvil_trail=fx(motes(8, 70, 'ember', 0.7, (0.01, 0.04), 'rand', (10, 18), (0.3, 0.6), color=[[0, 'white'], [0.3, 'tint2'], [1, 'tint*0.3']]),
                     smoke(0, '#3a2a22', (14, 22), (0.9, 1.4), (0.02, 0.05), 'up', emit=dict(rate=2), dur=70)),
      anvil_burst=fx(flash(9, 'cf_starburst', 6, 1.2, color=[[0, 'white'], [1, 'tint2']]),
                     sparks(46, (0.5, 1.2), 70, mode='up', color=[[0, 'white'], [0.3, '#ffd24a'], [1, '#a06a10']], gravity=0.07, life=(18, 34), size=(0.14, 0.3), collide=True, bounce=0.3),
                     debris(18, '#d6a82c', speed=(0.5, 1.0), r=1.6), debris(12, '#2e2830', speed=(0.4, 0.9), r=1.6),
                     ring('shock', (0.5, 7), (2.4, 0.3), 12, 'white'), smoke(16, DUST, (26, 44), (2.4, 3.4), (0.15, 0.3), 'out', 0.3, 2.4, 0.7, 2.2, spread=12),
                     decal('crack', 8, 160, 'alpha', '#1a1410', 0.9), decal('scorch', 6, 160, 'alpha', '#2a1a10', 0.7)),
      )

# Dragan: four sabers; everything it does is a blade. Crescents swept in the air (arcs), X cuts, glints, afterimages, magenta and white steel.
beast('dragan',
      hit=fx(sprite('cfx_cross', 1, life=7, size=3, rot=[0, 360], color=[[0, 'white'], [1, 'tint']], alpha=POP), sprite('cf_star4', 2, life=[3, 5], size=[1.5, 2.2], rot=[0, 90], color='white', alpha=POP),
             sparks(8, (0.3, 0.6), 50, color=[[0, 'white'], [1, 'tint']], gravity=0.02)),
      blast=fx(*[arc(360, 3.8, 1.2, 8, t, tex='arc', up=1.2, tail=200, delay=d) for t, d in ((0, 0), (60, 2), (-60, 4))],
               sprite('cf_star4', 6, life=[4, 7], size=[2, 3.4], shape=dict(type='sphere', r=3), offset=[0, 1.2, 0], color='white', alpha=POP),
               ring('shock', (0.5, 5), (0.8, 0.1), 8, 'tint:0.6')),
      death=fx(*[arc(360, 2 + i, 1, 12, i * 40, up=2, delay=i * 3) for i in range(6)], sprite('cf_star4', 20, life=[6, 14], size=[1.5, 3], shape=dict(type='sphere', r=4), offset=[0, 3, 0], color='white', alpha=POP),
               motes(8, 50, 'feather', 3, (0.02, 0.06), 'rand', (30, 50), (0.4, 0.7), spin=[-5, 5], gravity=0.01, color='tint:0.5')),
      enrage=fx(*[arc(360, 5, 1.6, 10, t, up=2, delay=i * 2, tail=300) for i, t in enumerate((0, 45, 90, 135))], ring('shock', (1, 10), (1.2, 0.1), 12, 'tint:0.5')),
      # a saber's stroke: one crescent; the code turns it (tilt) and mirrors it (span sign) per stroke
      cut_l=fx(arc(160, 4.2, 1.5, 6, 20, up=2.5), arc(160, 3.6, 0.6, 6, 20, 'white', 'beamcore', 2.5, 60)),
      cut_r=fx(arc(-160, 4.2, 1.5, 6, -20, up=2.5), arc(-160, 3.6, 0.6, 6, -20, 'white', 'beamcore', 2.5, 60)),
      cut_low=fx(arc(170, 4.6, 1.6, 6, 8, up=1.0), arc(-170, 4.2, 1.2, 6, -8, up=1.6, delay=2)),
      impale=fx(sprite('cf_streak', 6, life=[5, 8], size=[5, 7], orient='dir', rot=[-8, 8], color=[[0, 'white'], [1, 'tint']], alpha=POP, offset=[3, 2, 0], shape=dict(type='sphere', r=0.6)),
                ring('shock', (0.3, 2.2), (0.8, 0.1), 6, 'tint:0.5', 2, 'out', axis=True, delay=2)),
      whirl=fx(*[arc(360, 4.5, 1.4, 8, 0, up=h, delay=i * 2, tail=260) for i, h in enumerate((1, 2.5, 4))]),
      blink=fx(sprite('cf_ringbreak', 1, life=8, size=5, offset=[0, 2, 0], rot=0, color='tint', alpha=POP),
               sprite('feather', 12, life=[14, 24], size=[0.4, 0.6], shape=dict(type='box', box=[2, 4, 2]), offset=[0, 2, 0], spin=[-8, 8], vel=dict(mode='rand', speed=[0.05, 0.12]), color='tint:0.5', alpha=FADE)),
      parry=fx(sprite('cf_starburst', 1, life=5, size=4, offset=[2, 3, 0], color='white', alpha=POP), sparks(14, (0.4, 0.8), 60, up=3, color=[[0, 'white'], [1, 'tint']])),
      saw_trail=fx(motes(6, 200, 'streak', 0.3, (0.05, 0.1), 'rand', (5, 8), (0.15, 0.25), stretch=2, color=[[0, 'white'], [1, 'tint']]),
                   smoke(0, '#9a8a80', (10, 16), (0.6, 1), (0.03, 0.06), 'up', emit=dict(rate=2), dur=200)),
      x_scar=fx(sprite('cfx_cross', 1, orient='flat', life=40, size=10, rot=45, offset=[0, 0.08, 0], color='tint', alpha=[[0, 0], [0.1, 1], [0.8, 1], [1, 0]]),
                sprite('crack', 1, blend='alpha', orient='flat', life=40, size=9, rot=0, offset=[0, 0.06, 0], color='#200818', alpha=[[0, 0], [0.1, 0.8], [1, 0]])),
      laser=fx(*[beam('beamcore', 24, (0.5, 0.5), 6, [[0, 'white'], [1, 'tint']], 0, yaw=0, delay=0)]),
      )

# Anglopine: an ambush in sand, and a light that lies. Sand plumes (blended, sand-coloured), quills, the lure's cold glow (tint2) with motes.
SAND = '#d8c08a'
beast('anglopine',
      hit=fx(smoke(8, SAND, (12, 20), (1.2, 1.8), (0.08, 0.18), 'out', r=0.6, tex='dust', anim='random'),
             sprite('shard', 6, life=[10, 16], size=[0.5, 0.8], vel=dict(mode='dir', speed=[0.3, 0.6], spread=50), gravity=0.04, spin=[-20, 20], color='#f2e6c8', alpha=FADE, blend='alpha')),
      blast=fx(smoke(26, SAND, (30, 50), (2.5, 3.8), (0.15, 0.4), 'up', 0.3, 2.5, 0.8, 2.4, spread=60, tex='dust', anim='random'),
               debris(20, '#c8b080', speed=(0.4, 0.8)), ring('ripple', (0.5, 6), (1.5, 1.5), 12, SAND, 0.08), decal('crack', 6, 120, 'alpha', '#3a3020', 0.6)),
      death=fx(smoke(40, SAND, (60, 100), (3, 5), (0.1, 0.3), 'up', 0.5, 4, 0.8, 2.6, spread=70, tex='dust', anim='random'),
               glow(4, 40, 4, color='tint2', grow=(1, 0.1))),
      enrage=fx(sprite('shard', 30, life=[16, 26], size=[0.6, 1], shape=dict(type='sphere', r=2), offset=[0, 2, 0], vel=dict(mode='out', speed=[0.4, 0.8]), gravity=0.03, spin=[-20, 20], color='#f2e6c8', alpha=FADE, blend='alpha'),
                ring('shock', (1, 10), (2, 0.3), 12, SAND)),
      lure=fx(glow(2.5, 100, 0, color='tint2', grow=(0.9, 1.1)), motes(3, 100, 'ember', 1.5, (0.0, 0.02), 'rand', (20, 40), (0.1, 0.2), pull=0.01, color=[[0, 'white'], [1, 'tint2']])),
      roll=fx(smoke(0, SAND, (14, 24), (1.5, 2.5), (0.06, 0.14), 'up', 0.2, 1.5, 0.6, 1.8, emit=dict(rate=6), dur=40, tex='dust', anim='random')),
      burrow=fx(smoke(20, SAND, (24, 40), (2, 3), (0.15, 0.3), 'up', 0.2, 2, 0.8, 2, spread=30, tex='dust', anim='random'), debris(14, '#c8b080'), ring('ripple', (0.5, 5), (1, 1), 14, SAND, 0.06)),
      emerge=fx(smoke(30, SAND, (30, 50), (2.5, 3.5), (0.3, 0.6), 'up', 0.2, 2.5, 0.85, 2.2, spread=25, tex='dust', anim='random'), debris(26, '#c8b080', speed=(0.6, 1.1)),
                ring('shock', (0.5, 6), (2, 0.3), 10, SAND)),
      quills=fx(sprite('shard', 16, life=[10, 16], size=[0.7, 1], vel=dict(mode='dir', speed=[0.8, 1.2], spread=40), stretch=1.5, color='#f2e6c8', alpha=FADE, blend='alpha', offset=[0, 2, 0])),
      bristle=fx(sprite('shard', 1, emit=dict(rate=2), dur=60, life=[6, 10], size=[0.6, 0.9], shape=dict(type='sphere', r=3, surface=True), offset=[0, 2, 0], local=True,
                        vel=dict(mode='out', speed=[0.05, 0.1]), color='#f2e6c8', alpha=FADE, blend='alpha')),
      )

# Titanosalmon: it brings the water. Droplets that fall and splash, crowns of spray, ripples, foam, bubbles; nothing burns, nothing glows hot.
WATER = [[0, 'white'], [0.3, 'tint2'], [1, 'tint']]
beast('titanosalmon',
      hit=fx(sprite('droplet', 14, life=[12, 22], size=[0.25, 0.4], vel=dict(mode='dir', speed=[0.25, 0.55], spread=70), gravity=0.06, collide=True, color=WATER, alpha=FADE,
                    sub=dict(hit='splash', count=1), stretch=0.8, blend='alpha'),
             dict(name='splash', spawned=True, tex='ripple', orient='flat', life=8, size=[0.6, 1.0], color='tint2', alpha=POP, sizeLife=[[0, 0.3], [1, 1.5, 'out']], max=20),
             smoke(5, '#e8f6ff', (8, 14), (1, 1.5), (0.05, 0.1), r=0.4, alpha=0.5)),
      blast=fx(column('band', (1.5, 3), (0, 5), 10, 'tint2:0.5', 0.2, top=(0.5, 2.5)),
               sprite('droplet', 40, life=[18, 30], size=[0.3, 0.5], shape=dict(type='disc', r=1.5), vel=dict(mode='up', speed=[0.4, 0.8], spread=35), gravity=0.06, collide=True,
                      color=WATER, alpha=FADE, sub=dict(hit='splash'), stretch=0.8, blend='alpha'),
               dict(name='splash', spawned=True, tex='ripple', orient='flat', life=10, size=[0.8, 1.4], color='tint2', alpha=POP, sizeLife=[[0, 0.3], [1, 1.5, 'out']], max=40),
               ring('ripple', (0.5, 6), (1.2, 1.2), 14, 'tint2', 0.08), ring('ripple', (0.3, 4), (1, 1), 14, 'tint2', 0.08, delay=5),
               smoke(10, '#eaf6ff', (16, 26), (2, 3), (0.1, 0.2), 'out', 0.5, 1.5, 0.5)),
      death=fx(*[ring('ripple', (0.5, 10), (1.5, 1.5), 20, 'tint2', 0.08, delay=i * 6) for i in range(4)],
               motes(10, 60, 'bubble', 3, (0.05, 0.12), 'up', (20, 40), (0.3, 0.6), up=1, color='tint2', noise=0.02)),
      enrage=fx(column('band', (2.5, 4), (0, 10), 16, 'tint2:0.5', 0.25, top=(1, 3)), ring('ripple', (1, 12), (2, 2), 16, 'tint2', 0.08),
                sprite('droplet', 50, life=[20, 34], size=[0.3, 0.5], shape=dict(type='ring', r=2), vel=dict(mode='up', speed=[0.5, 0.9], spread=30), gravity=0.06, collide=True, color=WATER, alpha=FADE, stretch=0.8, blend='alpha')),
      wave=fx(ring('band', (1, 10), (1.5, 0.5), 16, 'tint2:0.6', 0, 'out', h=(2.5, 0.5)),
              dict(tex='droplet', emit=dict(rate=10), dur=14, shape=dict(type='ring', r=4), vel=dict(mode='up', speed=[0.3, 0.5], spread=30), gravity=0.06, life=[14, 22],
                   size=[0.3, 0.45], color=WATER, alpha=FADE, stretch=0.8, blend='alpha')),
      geyser=fx(column('band', (1.2, 0.6), (0, 9), 24, [[0, 'white'], [1, 'tint2']], 0.35, top=(0.8, 1.6)),
                dict(tex='droplet', emit=dict(rate=12), dur=24, shape=dict(type='disc', r=0.8), vel=dict(mode='up', speed=[0.7, 1.1], spread=12), gravity=0.07, life=[18, 30],
                     size=[0.3, 0.5], color=WATER, alpha=FADE, stretch=0.8, blend='alpha', collide=True), ring('ripple', (0.5, 3), (1, 1), 24, 'tint2', 0.06)),
      breach=fx(sprite('droplet', 60, life=[20, 34], size=[0.3, 0.55], shape=dict(type='disc', r=2.5), vel=dict(mode='up', speed=[0.5, 1.0], spread=40), gravity=0.07, collide=True,
                       color=WATER, alpha=FADE, stretch=0.8, blend='alpha'), ring('ripple', (1, 9), (2, 2), 18, 'tint2', 0.08), smoke(16, '#eaf6ff', (20, 30), (2.5, 3.5), (0.2, 0.4), 'up', 0.5, 2, 0.6)),
      jet=fx(dict(tex='droplet', emit=dict(rate=16), dur=60, shape=dict(type='point'), vel=dict(mode='dir', speed=[0.9, 1.3], spread=5), gravity=0.02, life=[10, 16],
                  size=[0.35, 0.5], color=WATER, alpha=FADE, stretch=1.2, blend='alpha'), beam('band', 16, (1.2, 1.2), 60, 'tint2:0.5', 0.6)),
      bubbles=fx(motes(4, 100, 'bubble', 2, (0.04, 0.1), 'up', (16, 30), (0.25, 0.5), color='tint2', noise=0.03)),
      )

# Nostarion: it plants the fight. Petals and leaves drifting (not glowing), roots and soil, a soft green mana (tint2) for healing.
PETAL = [[0, '#ffe0f0'], [1, 'tint']]
beast('nostarion',
      hit=fx(sprite('petal', 12, life=[20, 34], size=[0.35, 0.55], vel=dict(mode='dir', speed=[0.15, 0.35], spread=80), gravity=0.008, drag=0.92, noise=0.02, spin=[-10, 10], color=PETAL, alpha=FADE, blend='alpha'),
             sprite('leaf', 4, life=[20, 30], size=[0.4, 0.6], vel=dict(mode='rand', speed=[0.1, 0.2]), gravity=0.01, drag=0.93, spin=[-8, 8], color='#5aa040', alpha=FADE, blend='alpha')),
      blast=fx(sprite('petal', 40, life=[30, 50], size=[0.4, 0.6], shape=dict(type='disc', r=1.5), offset=[0, 0.5, 0], vel=dict(mode='out', speed=[0.2, 0.45], up=[0.1, 0.3]), gravity=0.008, drag=0.94, noise=0.02, spin=[-10, 10], color=PETAL, alpha=FADE, blend='alpha'),
               debris(14, '#5a4030', tex='dust', speed=(0.2, 0.5)), ring('ripple', (0.5, 5), (1.2, 1.2), 12, 'tint2', 0.08)),
      death=fx(sprite('petal', 120, life=[50, 90], size=[0.4, 0.7], shape=dict(type='sphere', r=4), offset=[0, 3, 0], vel=dict(mode='rand', speed=[0.05, 0.15]), gravity=0.006, drag=0.96, noise=0.02, spin=[-8, 8], color=PETAL, alpha=FADE, blend='alpha', max=120),
               motes(4, 60, 'ember', 3, (0.03, 0.06), color=[[0, 'white'], [1, 'tint2']], up=2)),
      enrage=fx(sprite('petal', 60, life=[30, 50], size=[0.4, 0.6], shape=dict(type='ring', r=3), offset=[0, 1, 0], vel=dict(mode='up', speed=[0.1, 0.3]), swirl=0.08, drag=0.95, spin=[-10, 10], color=PETAL, alpha=FADE, blend='alpha', max=60),
                ring('ripple', (1, 10), (2, 2), 14, 'tint2', 0.08)),
      heal=fx(motes(6, 40, 'ember', 3, (0.03, 0.08), color=[[0, 'white'], [1, 'tint2']], up=1), sprite('leaf', 8, life=[20, 30], size=[0.4, 0.6], shape=dict(type='sphere', r=2), offset=[0, 2, 0], swirl=0.1, color='tint2', alpha=FADE)),
      roots=fx(debris(16, '#5a4030', tex='dust', speed=(0.15, 0.35)), sprite('crack', 1, blend='alpha', orient='flat', life=60, size=4, offset=[0, 0.06, 0], color='#2a1c10', alpha=[[0, 0], [0.1, 0.8], [1, 0]])),
      petals=fx(dict(tex='petal', blend='alpha', emit=dict(rate=10), dur=120, shape=dict(type='box', box=[12, 4, 3]), offset=[0, 2, 0], vel=dict(mode='dir', speed=[0.12, 0.2], spread=10),
                     noise=0.03, life=[40, 60], size=[0.5, 0.8], spin=[-8, 8], color=PETAL, alpha=FADE, max=200)),
      gore=fx(arc(120, 3.5, 1.4, 7, 75, [[0, '#ffe0f0'], [1, 'tint']], 'cf_brush', 2, 90), sprite('petal', 10, life=[16, 26], size=[0.3, 0.5], vel=dict(mode='dir', speed=[0.3, 0.5], spread=40), gravity=0.01, spin=[-10, 10], color=PETAL, alpha=FADE, blend='alpha', offset=[2, 2, 0])),
      )

# Anguirus: armour and earth. Rock chips and dust (blended, lit), amethyst shards that ring (tint2), the ground heaving.
EARTH = '#7a6048'
beast('anguirus',
      hit=fx(debris(8, '#8a7a68', speed=(0.2, 0.45), r=0.4, life=(14, 22), size=(0.2, 0.4)), smoke(5, '#8a7a68', (12, 18), (1, 1.4), (0.04, 0.1), r=0.4, tex='dust', anim='random'),
             sprite('cf_star4', 1, life=4, size=1.6, rot=45, color='tint2', alpha=POP)),
      blast=fx(debris(28, '#8a7a68', speed=(0.45, 0.9), r=2), smoke(18, EARTH, (28, 44), (2.4, 3.4), (0.12, 0.28), 'out', 0.3, 2.5, 0.75, 2.2, spread=20, tex='dust', anim='random'),
               sprite('shard', 12, life=[16, 26], size=[0.6, 1], shape=dict(type='disc', r=1), vel=dict(mode='up', speed=[0.4, 0.8], spread=40), gravity=0.05, spin=[-20, 20], color='tint2:0.7', alpha=FADE),
               ring('shock', (0.5, 6), (1.6, 0.3), 10, '#c8b8a0'), decal('crack', 7, 140, 'alpha', '#1c140c', 0.85)),
      death=fx(debris(40, '#8a7a68', speed=(0.3, 0.8), r=4), smoke(30, EARTH, (60, 90), (3, 5), (0.05, 0.15), 'up', 1, 4, 0.8, 2.4, tex='dust', anim='random'),
               sprite('shard', 20, life=[40, 60], size=[0.6, 1.2], shape=dict(type='sphere', r=3), offset=[0, 2, 0], gravity=0.03, collide=True, spin=[-10, 10], vel=dict(mode='out', speed=[0.1, 0.3]), color='tint2:0.7', alpha=FADE)),
      enrage=fx(sprite('shard', 24, life=[20, 30], size=[0.8, 1.3], shape=dict(type='ring', r=3), vel=dict(mode='up', speed=[0.3, 0.6], spread=20), gravity=0.03, spin=[-10, 10], color='tint2:0.7', alpha=FADE),
                ring('shock', (1, 10), (2.5, 0.3), 12, '#c8b8a0'), debris(20, '#8a7a68')),
      dig=fx(smoke(0, EARTH, (16, 26), (2, 3), (0.1, 0.25), 'up', 0.2, 2, 0.7, 2, emit=dict(rate=6), dur=30, tex='dust', anim='random'),
             debris(0, '#8a7a68', emit=dict(rate=4), dur=30, speed=(0.3, 0.6))),
      surface=fx(debris(30, '#8a7a68', speed=(0.5, 1.0), r=2.5), smoke(24, EARTH, (24, 40), (2.5, 3.5), (0.2, 0.45), 'up', 0.2, 2.5, 0.85, 2.2, spread=30, tex='dust', anim='random'),
                 ring('shock', (0.5, 7), (2, 0.3), 10, '#c8b8a0')),
      sniff=fx(smoke(4, '#c8b8a0', (10, 16), (0.6, 1), (0.08, 0.14), 'dir', spread=25, tex='dust', anim='random')),
      spines=fx(sprite('shard', 14, life=[10, 16], size=[0.8, 1.2], vel=dict(mode='dir', speed=[0.8, 1.2], spread=35), stretch=1.2, color='tint2:0.6', alpha=FADE, offset=[0, 2.5, 0])),
      pit=fx(sprite('crack', 1, blend='alpha', orient='flat', life=80, size=8, offset=[0, 0.06, 0], color='#1c140c', alpha=[[0, 0], [0.1, 0.9], [0.85, 0.9], [1, 0]]),
             smoke(14, EARTH, (24, 36), (2, 3), (0.08, 0.16), 'up', 0.2, 2.5, 0.7, tex='dust', anim='random'), debris(16, '#8a7a68', speed=(0.2, 0.5), r=3)),
      )

# Nectra: the hive. Honey that drips and sticks, comb hexes, pollen, a green poison (tint2) that hangs.
HONEY = [[0, '#fff0b0'], [1, 'tint']]
beast('nectra',
      hit=fx(sprite('honey', 8, life=[14, 24], size=[0.3, 0.5], vel=dict(mode='dir', speed=[0.2, 0.4], spread=60), gravity=0.05, collide=True, color=HONEY, alpha=FADE, blend='alpha', stretch=0.6),
             sprite('hex', 1, life=6, size=2, orient='dir', rot=0, color='tint', alpha=POP, sizeLife=[[0, 0.5], [1, 1.3]])),
      blast=fx(sprite('hex', 7, life=[10, 16], size=[1.4, 2], shape=dict(type='sphere', r=1.6), offset=[0, 1.2, 0], color='tint', alpha=POP, rot=0, sizeLife=[[0, 0.3], [1, 1.2, 'out']]),
               sprite('honey', 24, life=[20, 34], size=[0.35, 0.55], offset=[0, 1, 0], vel=dict(mode='rand', speed=[0.2, 0.45], up=[0.1, 0.2]), gravity=0.05, collide=True, color=HONEY, alpha=FADE, blend='alpha'),
               smoke(12, 'tint2', (30, 50), (2, 3), (0.06, 0.14), 'out', 0.5, 1.5, 0.45, 2, blend='alpha'), decal('ripple', 5, 80, 'alpha', 'tint', 0.6)),
      death=fx(sprite('honey', 40, life=[30, 50], size=[0.4, 0.6], offset=[0, 2, 0], shape=dict(type='sphere', r=2), vel=dict(mode='rand', speed=[0.1, 0.3]), gravity=0.04, collide=True, color=HONEY, alpha=FADE, blend='alpha'),
               smoke(24, 'tint2', (60, 100), (3, 4.5), (0.04, 0.1), 'out', 1, 3, 0.5, 2.5), motes(8, 60, 'spore', 3, (0.02, 0.06), 'rand', color='#fff0a0')),
      enrage=fx(sprite('hex', 18, life=[12, 20], size=[1.4, 2], shape=dict(type='ring', r=3), offset=[0, 1.5, 0], orient='dir', rot=0, color='tint', alpha=POP, vel=dict(mode='out', speed=[0.15, 0.3])),
                motes(10, 40, 'spore', 4, (0.03, 0.08), 'rand', color='#fff0a0')),
      poison=fx(smoke(0, 'tint2', (40, 60), (2.5, 3.5), (0.02, 0.05), 'out', 0.5, 3, 0.5, 2, emit=dict(rate=3), dur=100), motes(3, 100, 'spore', 3, (0.01, 0.03), 'rand', color='tint2')),
      cell=fx(sprite('hex', 6, life=[100, 120], size=[1.6, 1.8], shape=dict(type='sphere', r=1.2, surface=True), offset=[0, 1, 0], rot=0, color='tint', alpha=[[0, 0], [0.05, 0.85], [0.9, 0.85], [1, 0]])),
      sting=fx(sprite('streak', 1, life=6, size=1.2, stretch=6, vel=dict(mode='dir', speed=[1.2, 1.2]), color='white', alpha=POP), ring('shock', (0.2, 1.6), (0.6, 0.1), 6, 'tint2', 0, axis=True)),
      seep=fx(smoke(0, 'tint2', (24, 40), (1.2, 1.8), (0.02, 0.05), 'up', 0.3, 0.5, 0.5, 1.8, emit=dict(rate=2), dur=200), decal('ripple', 3, 200, 'alpha', 'tint2', 0.5)),
      drones=fx(motes(4, 60, 'spore', 1.5, (0.1, 0.2), 'rand', (10, 16), (0.2, 0.3), color='#ffe070', swirl=0.15)),
      )

# Fish Nectra: the hexer. Runes and sigils turning on the ground, mana streaming in thin lines, glints of the false queens.
MANA = [[0, 'white'], [0.4, 'tint2'], [1, 'tint']]
beast('fishnectra',
      hit=fx(sprite('rune', 1, life=8, size=2.4, orient='dir', rot=0, spin=12, color='tint', alpha=POP, sizeLife=[[0, 0.4], [1, 1.2, 'out']]),
             sprite('cf_star4', 3, life=[4, 6], size=[0.8, 1.4], shape=dict(type='sphere', r=0.6), color='tint2', alpha=POP)),
      blast=fx(sprite('rune', 1, orient='flat', life=14, size=8, rot=0, spin=6, offset=[0, 0.08, 0], color='tint', alpha=[[0, 0], [0.1, 1], [1, 0]]),
               column('band', (3, 3.5), (0, 4), 10, 'tint:0.5', 0.3), motes(0, 1, 'ember', 3, (0.05, 0.15), 'up', (14, 24), (0.15, 0.25), emit=dict(burst=30), color=MANA, shape='ring')),
      death=fx(*[sprite('rune', 1, orient='flat', delay=i * 6, life=24, size=6 + i * 4, rot=i * 20, spin=4 - i * 3, offset=[0, 0.08 + i * 0.01, 0], color='tint', alpha=FADE) for i in range(3)],
               motes(10, 60, 'ember', 4, (0.04, 0.1), color=MANA, up=2, swirl=0.05)),
      enrage=fx(sprite('rune', 1, orient='flat', life=30, size=12, rot=0, spin=5, offset=[0, 0.08, 0], color='tint', alpha=FADE),
                motes(10, 30, 'streak', 5, (0.2, 0.4), 'up', (10, 16), (0.2, 0.3), stretch=3, shape='ring', color=MANA)),
      sigil=fx(sprite('rune', 1, orient='flat', life=200, size=5, rot=0, spin=2, offset=[0, 0.08, 0], color='tint', alpha=[[0, 0], [0.05, 0.9], [0.9, 0.9], [1, 0]]),
               motes(2, 200, 'ember', 2, (0.02, 0.05), shape='ring', color=MANA)),
      ray=fx(beam('beamcore', 20, (0.35, 0.35), 8, [[0, 'white'], [1, 'tint2']], 0), beam('energy', 20, (0.9, 0.9), 8, 'tint:0.6', 0.8)),
      mirror=fx(sprite('cf_star4', 6, life=[8, 14], size=[1.5, 2.5], shape=dict(type='sphere', r=2), offset=[0, 2, 0], color='tint2', alpha=POP), sprite('cf_ringbreak', 1, life=8, size=5, offset=[0, 2, 0], color='tint', alpha=POP)),
      doom=fx(sprite('rune', 1, life=60, size=4, orient='flat', rot=0, spin=-8, color='tint', sizeLife=[[0, 2], [1, 0.4, 'in']], alpha=[[0, 0], [0.1, 1], [1, 1]]),
              gather(6, 60, 3, 'ember', 0.04, up=0, color=MANA)),
      hexed=fx(sprite('cf_ringbreak', 1, emit=dict(rate=0.5), dur=60, life=10, size=3, orient='flat', offset=[0, 0.1, 0], local=True, color='tint', alpha=POP)),
      )

# Lucimus: the constellation. Star glints (crisp four-point), lines of light between them, a cold nebula (tint2), falling-star streaks.
STAR = [[0, 'white'], [0.5, 'tint'], [1, 'tint2']]
beast('lucimus',
      hit=fx(sprite('star4', 3, life=[5, 8], size=[1.5, 2.5], rot=[0, 45], shape=dict(type='sphere', r=0.4), color=STAR, alpha=POP),
             motes(0, 1, 'ember', 0.5, (0.05, 0.15), 'rand', (10, 16), (0.08, 0.14), emit=dict(burst=10), color=STAR)),
      blast=fx(flash(6, 'star4', 6, 1, color='white'), sphere('band', (0.5, 4), 10, 'tint2:0.5'),
               sprite('star4', 14, life=[10, 18], size=[0.8, 1.6], shape=dict(type='sphere', r=0.5), offset=[0, 1, 0], vel=dict(mode='out', speed=[0.2, 0.45]), drag=0.9, color=STAR, alpha=POP, trail=dict(len=6, width=0.4)),
               ring('band', (0.3, 5), (0.8, 0.2), 10, 'tint:0.5')),
      death=fx(sprite('star4', 40, life=[40, 80], size=[0.6, 1.4], shape=dict(type='sphere', r=5), offset=[0, 3, 0], vel=dict(mode='up', speed=[0.02, 0.08]), color=STAR, alpha=FADE),
               smoke(20, 'tint2', (60, 100), (4, 6), (0.03, 0.08), 'up', 3, 4, 0.35, 2.5, blend='add')),
      enrage=fx(sprite('star4', 30, life=[20, 30], size=[1, 2], shape=dict(type='ring', r=6), offset=[0, 3, 0], swirl=0.1, color=STAR, alpha=FADE), sphere('band', (1, 10), 14, 'tint2:0.4')),
      star_fall=fx(sprite('star4', 1, life=40, size=2.5, rot=0, spin=6, color='white', alpha=[[0, 1], [1, 1]], trail=dict(len=10, width=0.6), local=True)),
      node=fx(sprite('star4', 1, life=300, size=1.8, rot=0, spin=1, color=STAR, alpha=[[0, 0], [0.03, 1], [0.95, 1], [1, 0]]), glow(2.5, 300, 0, color='tint2', grow=(1, 1))),
      line=fx(beam('beamcore', 10, (0.3, 0.3), 200, [[0, 'white'], [1, 'tint']], 0), beam('energy', 10, (0.8, 0.8), 200, 'tint2:0.5', 0.3)),
      gate=fx(sprite('cf_ringbreak', 1, life=12, size=6, orient='dir', rot=0, color='tint', alpha=POP), ring('band', (1, 3), (0.6, 0.6), 60, 'tint2', 0, 'out', axis=True)),
      eclipse=fx(sphere('band', (30, 26), 100, '#101030'), motes(6, 100, 'star4', 20, (0, 0.01), 'rand', (20, 40), (0.6, 1.2), color=STAR, up=8)),
      )

# Caligan: buzz saws and a mummy's lasers. Saw sparks thrown in a sheet, bandage dust (pale tint2), red laser bolts.
beast('caligan',
      hit=fx(sparks(18, (0.4, 0.9), 40, color=[[0, 'white'], [0.3, 'tint'], [1, 'tint*0.3']], stretch=4), smoke(4, '#d8ccb0', (12, 18), (1, 1.4), (0.04, 0.1), tex='dust', anim='random')),
      blast=fx(flash(6, up=1, color=[[0, 'white'], [1, 'tint']]), sparks(30, (0.5, 1.1), mode='rand', up=1, stretch=4), smoke(14, '#c8b890', (30, 50), (2.4, 3.4), (0.1, 0.25), 'up', 0.5, 2, 0.7, 2.2, tex='dust', anim='random'),
               ring('shock', (0.5, 5.5), (1.4, 0.2), 9, 'tint:0.5'), decal('scorch', 4.5)),
      death=fx(smoke(40, '#d8ccb0', (60, 100), (3, 5), (0.05, 0.15), 'up', 3, 3, 0.75, 2.4, tex='dust', anim='random'), sparks(40, (0.3, 1), mode='rand', up=3),
               sprite('cf_brush', 12, life=[30, 50], size=[2, 3], shape=dict(type='sphere', r=3), offset=[0, 4, 0], vel=dict(mode='rand', speed=[0.05, 0.1]), color='tint2', alpha=FADE, blend='alpha')),
      enrage=fx(ring('shock', (1, 10), (2, 0.3), 12, 'tint:0.5'), sparks(40, (0.4, 0.9), 180, mode='rand', up=3), sphere('band', (1, 6), 10, 'tint:0.4')),
      saw=fx(dict(tex='streak', emit=dict(rate=8), dur=60, shape=dict(type='ring', r=1.8), shapeOnDir=True, vel=dict(mode='out', speed=[0.3, 0.6]), gravity=0.04, life=[6, 10],
                  size=[0.12, 0.2], stretch=4, color=[[0, 'white'], [1, 'tint']], alpha=POP)),
      lazer=fx(beam('beamcore', 40, (0.5, 0.5), 6, [[0, 'white'], [1, 'tint']], 0), beam('energy', 40, (1.2, 1.2), 6, 'tint:0.6', 1.0), flash(3, 'cf_star4', 4, 0, at='target', color='tint')),
      twister=fx(column('windlines', (1.5, 3), (0, 7), 40, [[0, '#f2e8d0'], [1, 'tint2']], 0.2, twist=200, top=(2.5, 4)),
                 smoke(0, '#d8ccb0', (16, 24), (1.5, 2.5), (0.1, 0.2), 'up', emit=dict(rate=5), dur=40, swirl=0.3, tex='dust', anim='random')),
      )

# Skewdan: a wyvern that fights with its wings. Gusts (brush and wind rings), and fireballs of soot-black smoke round an orange core.
SOOT = '#1a1210'
beast('skewdan',
      hit=fx(sprite('cfx_slash', 1, life=7, size=3, rot=[0, 360], color=[[0, 'white'], [1, 'tint']], alpha=POP), smoke(4, '#c8c0b0', (10, 16), (1, 1.5), (0.06, 0.12), r=0.5)),
      blast=fx(sprite('smoke', 10, life=[10, 16], size=[2.4, 3.4], shape=dict(type='sphere', r=1), offset=[0, 1, 0], vel=dict(mode='out', speed=[0.1, 0.25]), drag=0.88, color=[[0, 'white'], [0.3, 'tint'], [1, 'tint*0.3']], alpha=[[0, 1], [1, 0]]),
               smoke(16, SOOT, (36, 60), (2.6, 3.8), (0.08, 0.2), 'up', 1.2, 1.5, 0.85, 2.3, delay=2), ring('shock', (0.5, 5), (1.4, 0.2), 9, 'tint:0.6'), decal('scorch', 5)),
      death=fx(smoke(30, SOOT, (60, 100), (3, 5), (0.05, 0.15), 'up', 3, 3, 0.8, 2.5), sprite('feather', 30, life=[40, 70], size=[0.5, 0.8], shape=dict(type='sphere', r=3), offset=[0, 3, 0], vel=dict(mode='rand', speed=[0.05, 0.15]), gravity=0.008, spin=[-6, 6], color='#e8d8c0', alpha=FADE, blend='alpha')),
      enrage=fx(sprite('cf_wind', 3, life=[10, 14], size=[8, 12], orient='flat', spin=[-12, 12], offset=[0, 1, 0], color='white', alpha=POP, sizeLife=[[0, 0.4], [1, 1.4, 'out']]),
                ring('shock', (1, 10), (2, 0.3), 12, 'tint:0.5')),
      gust=fx(arc(160, 5, 3, 8, 0, 'white', 'cf_brush', 2, 140), sprite('cf_wind', 1, life=10, size=8, orient='dir', spin=-15, offset=[3, 2, 0], color='white', alpha=POP),
              smoke(10, '#d8d0c0', (12, 20), (1.4, 2.2), (0.35, 0.6), 'dir', 0.5, 1.5, 0.45, 1.8, spread=35)),
      fireball=fx(dict(tex='smoke', emit=dict(rate=6), dur=200, shape=dict(type='sphere', r=0.6), life=[6, 10], size=[1.6, 2.2], color=[[0, 'white'], [0.4, 'tint'], [1, 'tint*0.3']], alpha=POP),
                  dict(tex='smoke', blend='alpha', emit=dict(rate=3), dur=200, shape=dict(type='sphere', r=0.4), life=[16, 24], size=[1.2, 1.8], sizeLife=[[0, 0.6], [1, 1.8]], color=SOOT, alpha=[[0, 0], [0.2, 0.7], [1, 0]])),
      )

# Titanoserpant: a sea serpent that hunts by sonar. Clean pings (thin concentric rings that keep their shape), bioluminescent motes, foam.
beast('titanoserpant',
      hit=fx(ring('ripple', (0.2, 2.2), (0.3, 0.3), 8, 'tint', 0, 'out', axis=True), sprite('bubble', 6, life=[10, 16], size=[0.3, 0.5], vel=dict(mode='dir', speed=[0.1, 0.25], spread=60), color='tint2', alpha=FADE)),
      blast=fx(ring('ripple', (0.5, 6), (0.6, 0.6), 12, 'tint', 0.1), ring('ripple', (0.3, 4), (0.5, 0.5), 12, 'tint:0.5', 0.1, delay=3),
               motes(0, 1, 'ember', 2, (0.05, 0.15), 'up', (20, 34), (0.15, 0.25), emit=dict(burst=24), color=[[0, 'white'], [1, 'tint']]), smoke(8, '#e0f4f0', (16, 24), (1.8, 2.6), (0.08, 0.16), 'out', 0.5, 1.5, 0.5)),
      death=fx(*[ring('ripple', (0.5, 12), (0.5, 0.5), 30, 'tint', 0.1, delay=i * 10) for i in range(4)], motes(8, 60, 'ember', 3, (0.03, 0.08), color=[[0, 'white'], [1, 'tint']], up=1.5)),
      enrage=fx(*[ring('ripple', (0.5, 14), (0.5, 0.5), 16, 'tint', 1.5, delay=i * 4, axis=True) for i in range(3)]),
      sonar=fx(*[ring('ripple', (0.5, 16), (0.4, 0.4), 18, 'tint', 0, 'out', axis=True, delay=i * 3) for i in range(3)],
               sprite('sonic', 1, life=12, size=5, orient='dir', rot=0, color='tint2', alpha=POP, sizeLife=[[0, 0.4], [1, 2.4, 'out']])),
      rush=fx(smoke(0, '#e0f4f0', (14, 22), (1.5, 2.2), (0.05, 0.12), 'up', 0.2, 1.2, 0.5, emit=dict(rate=5), dur=40), motes(4, 40, 'ember', 1.5, color=[[0, 'white'], [1, 'tint']])),
      )

# Vissiyah's young: smaller fire, and a mother's colours paled.
beast('vissiyahphase',
      hit=fx(sprite('cf_flame', 3, anim='life', life=[7, 10], size=[0.8, 1.2], shape=dict(type='sphere', r=0.3), vel=dict(mode='up', speed=[0.05, 0.1]), color='white', alpha=FADE),
             motes(0, 1, 'ember', 0.3, (0.08, 0.2), 'out', (10, 16), (0.08, 0.14), emit=dict(burst=6), color=EMBERS)),
      blast=fx(flash(4, up=0.6), sprite('cf_flame', 8, anim='life', life=[10, 14], size=[1.2, 2], shape=dict(type='disc', r=1.2), vel=dict(mode='up', speed=[0.06, 0.14]), color='white', alpha=FADE),
               smoke(6, '#2a1a14', (24, 36), (1.6, 2.4), (0.06, 0.12), 'up', 1, 1, 0.5), decal('scorch', 3)),
      death=fx(motes(6, 30, 'ember', 1.5, (0.06, 0.15), color=EMBERS), smoke(10, '#2a1a14', (30, 50), (1.5, 2.5), (0.05, 0.12), 'up', 1, 1, 0.6)),
      enrage=fx(ring('shock', (0.5, 5), (1, 0.2), 10, 'tint2:0.5')),
      )

# Falling stars (Lucimus's): a streak and a glint.
beast('fallingstar',
      hit=EFFECTS['lucimus']['hit'], blast=EFFECTS['lucimus']['blast'],
      death=fx(sprite('star4', 8, life=[8, 14], size=[0.6, 1.2], shape=dict(type='sphere', r=0.6), vel=dict(mode='out', speed=[0.1, 0.2]), color=STAR, alpha=POP)),
      enrage=fx(flash(2, 'star4', 4, 0)))


# ---- signature move effects, all the beasts (docs/beasts/KOTM_OVERHAUL.md): built from the blocks above, each its own structure ----------------------------
def erupt(col, smk, spr, up=7, w=(1.0, 1.7), twist=0, deb='#5a524a', spark=24, ringc='tint2:0.6', size=7):
    """A burst out of the ground: flash, a scrolling column, smoke, debris, sparks, a ring."""
    return fx(flash(size, spr, 6, 1.0, color=[[0, 'white'], [1, 'tint2']]),
              column(col, w, (0, up), 16, color=[[0, 'white'], [1, 'tint2']], scroll=0.6, top=(0.4, 0.9), twist=twist),
              smoke(10, smk, (24, 40), (1.6, 2.6), (0.08, 0.2), 'up', 0.3, 1.2, 0.65, 2.0, spread=15),
              debris(10, deb, speed=(0.35, 0.8), r=1.2), sparks(spark, (0.4, 1.0), 30, mode='up', color=[[0, 'white'], [0.3, 'tint2'], [1, 'tint*0.4']], gravity=0.06, life=(12, 24)),
              ring('shock', (0.4, 4.2), (1.6, 0.2), 9, ringc))


def marker(tex='rune', size=3.5, life=16, color='tint2'):
    """The warning on the ground before a burst."""
    return fx(decal(tex, size, life, 'add', color, 0.85), glow(size * 0.7, life, 0.05, color='tint', grow=(0.5, 1.0)))


def sig(name, **effects):
    EFFECTS[name].update(effects)


sig('grumpzilla',
    chorus_ring=fx(ring('ripple', (0.5, 8), (1.6, 0.2), 14, 'tint', 0.1, axis=True), ring('ripple', (0.3, 5), (1.2, 0.2), 14, 'tint:0.6', 0.1, 'out', axis=True, delay=3),
                   sprite('sonic', 1, life=8, size=5, orient='dir', rot=0, color='tint', alpha=POP, sizeLife=[[0, 0.4], [1, 1.6, 'out']]),
                   smoke(8, '#10343c', (14, 24), (1.4, 2.4), (0.1, 0.2), 'out', 0.3, 1.4, 0.5, 2.0), debris(8, '#3a4244', speed=(0.3, 0.6), r=1.5)),
    deafen_cone=fx(*[sprite('sonic', 1, delay=i * 3, life=9, size=3 + i * 1.6, orient='dir', rot=0, color=[[0, 'white'], [1, 'tint']], alpha=POP,
                            offset=[0, 0, i * 1.6]) for i in range(5)],
                   motes(0, 1, 'spore', 3, (0.2, 0.4), 'out', (14, 24), (0.25, 0.4), emit=dict(burst=24), color=[[0, 'tint'], [1, SCULK]])))
sig('vissiyah',
    pyre_burst=erupt('fire_scroll', '#2a1c18', 'cf_flame', 8, (1.1, 1.9), 40, '#3a2a22', 30, 'tint:0.6', 8),
    gale_burst=fx(column('windlines', (1.2, 3.2), (0, 6), 18, color='tint2:0.5', scroll=0.4, twist=200), sprite('feather', 8, life=[16, 26], size=[0.5, 0.9], shape=dict(type='sphere', r=1.2),
                  vel=dict(mode='out', speed=[0.15, 0.35], up=[0.05, 0.12]), color=[[0, 'white'], [1, 'tint']], alpha=FADE), ring('shock', (0.4, 6), (1.8, 0.2), 10, 'white'),
                  smoke(6, '#c8c0b8', (16, 26), (1.4, 2.2), (0.1, 0.25), 'out', 0.4, 1.4, 0.4, 2.0)),
    gale_cone=fx(sprite('cf_wind', 6, life=[8, 12], size=[3, 5], orient='dir', rot=[0, 360], color='white', alpha=POP, shape=dict(type='line', len=10)),
                 sprite('cf_streak', 10, life=[6, 10], size=[3, 6], orient='dir', rot=[0, 360], color=[[0, 'white'], [1, 'tint']], alpha=POP, shape=dict(type='line', len=12)),
                 sparks(20, (0.5, 1.0), 20, mode='dir', color=[[0, 'white'], [1, 'tint2']])))
sig('jetoxuwar',
    jet_blast=fx(flash(6, 'cf_starburst', 4, 0.8, color=[[0, 'white'], [1, 'tint']]), sprite('cf_streak', 10, life=[6, 9], size=[3, 6], orient='dir', rot=[0, 360], color='white', alpha=POP, shape=dict(type='sphere', r=0.8)),
                 ring('shock', (0.3, 5), (1.4, 0.1), 8, 'tint2:0.7', 0, 'out', axis=True), smoke(10, '#9a9a96', (14, 24), (1.2, 2.0), (0.1, 0.25), 'out', 0.3, 1.2, 0.6, 2.0), sparks(20, (0.5, 1.1), 40, mode='rand', color=[[0, 'white'], [1, 'tint*0.4']])),
    jet_flare=fx(glow(5, 24, 2, color='tint2'), sparks(20, (0.4, 0.9), 25, mode='up', color=[[0, 'white'], [1, 'tint*0.4']]), smoke(6, '#8a8a86', (14, 22), (1, 1.6), (0.08, 0.18), 'up', 1.5, 1, 0.5)),
    rocket_mark=marker('rune', 3.2, 14, 'tint'),
    rocket_burst=erupt('energy', '#3a3632', 'cfx_clash', 6, (0.8, 1.4), 0, '#6a6660', 30, 'tint2:0.6', 6))
sig('dragan',
    saber_arc=fx(arc(170, 5, 1.8, 8, 0, [[0, 'white'], [1, 'tint']], up=2.2), arc(170, 4, 1.0, 9, 12, [[0, 'tint2'], [1, 'tint']], up=2.0, delay=1),
                 sprite('cfx_slash', 1, life=7, size=7, orient='dir', rot=0, color=[[0, 'white'], [1, 'tint']], alpha=POP, offset=[0, 2, 1.5]), sparks(18, (0.5, 1.1), 70, mode='dir', color=[[0, 'white'], [1, 'tint']])),
    saber_cut=fx(decal('crack', 5, 40, 'add', [[0, 'white'], [1, 'tint']], 0.9), sprite('cf_streak', 6, life=[6, 9], size=[3, 5], orient='dir', rot=[0, 360], color='white', alpha=POP, shape=dict(type='sphere', r=0.6)),
                 sparks(14, (0.4, 0.9), 50, mode='rand', color=[[0, 'white'], [1, 'tint']])),
    guillotine_burst=fx(flash(8, 'cfx_cross', 6, 1.0, color=[[0, 'white'], [1, 'tint']]), column('energy', (0.3, 0.5), (0, 14), 12, color=[[0, 'white'], [1, 'tint']], scroll=0.9),
                        ring('shock', (0.5, 7), (2, 0.2), 10, 'tint:0.7'), debris(12, '#4a3a50', speed=(0.4, 0.9), r=1.5), sparks(26, (0.5, 1.2), 70, mode='rand', color=[[0, 'white'], [1, 'tint']])))
sig('anguirus',
    tremor=fx(decal('crack', 9, 140, 'alpha', '#1a1410', 0.9), ring('shock', (0.5, 9), (2.6, 0.3), 14, 'tint2:0.5'), debris(24, '#6a5a48', speed=(0.4, 0.95), r=3),
              smoke(16, '#8a7660', (26, 44), (2.4, 3.6), (0.12, 0.3), 'out', 0.3, 2.6, 0.7, 2.2), column('windlines', (1.5, 4), (0, 4), 14, color='tint2:0.3', scroll=0.3)),
    spine_burst=fx(sprite('shard', 9, life=[10, 18], size=[0.8, 1.6], orient='dir', shape=dict(type='sphere', r=0.9), vel=dict(mode='up', speed=[0.3, 0.6], spread=25), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.04),
                   smoke(6, '#8a7660', (14, 22), (1.2, 2), (0.1, 0.2), 'out', 0.3, 1.2, 0.5, 2.0), ring('shock', (0.3, 4), (1.2, 0.1), 8, 'tint:0.6')))
sig('titanosalmon',
    tidal_burst=fx(column('windlines', (1.4, 3.0), (0, 7), 18, color=[[0, 'white'], [1, 'tint']], scroll=0.5, top=(0.6, 1.4)), sprite('droplet', 16, life=[14, 24], size=[0.3, 0.6], shape=dict(type='sphere', r=1.2),
                   vel=dict(mode='up', speed=[0.25, 0.55], spread=35), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.05), ring('ripple', (0.4, 6), (1.8, 0.2), 12, 'white', 0.1, axis=True),
                   smoke(6, '#cfe8f0', (14, 22), (1.4, 2.2), (0.1, 0.25), 'up', 0.3, 1.4, 0.4, 2.0)),
    whirl_burst=fx(sphere('band', (0.5, 7), 14, 'tint:0.5'), column('windlines', (4, 1.2), (0, 6), 22, color='tint2:0.5', scroll=0.6, twist=360), sprite('bubble', 10, life=[16, 28], size=[0.4, 0.9],
                   shape=dict(type='sphere', r=2.5), vel=dict(mode='up', speed=[0.1, 0.25]), color='white', alpha=FADE), ring('ripple', (0.5, 8), (2, 0.2), 14, 'tint', 0.1, axis=True)))
sig('anglopine',
    quill_burst=fx(sprite('shard', 14, life=[8, 14], size=[0.7, 1.3], orient='dir', shape=dict(type='sphere', r=0.6), vel=dict(mode='out', speed=[0.35, 0.8], up=[0.1, 0.3]), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.04),
                   flash(4, 'cf_star4', 4, 0.6, color=[[0, 'white'], [1, 'tint2']]), ring('shock', (0.3, 3.4), (1, 0.1), 7, 'tint:0.7'), smoke(5, '#7a6a48', (12, 20), (1, 1.6), (0.08, 0.18), 'out', 0.3, 1.2, 0.5, 2.0)),
    quill_mark=marker('rune', 2.8, 12, 'tint'))
sig('nostarion',
    root_burst=fx(column('windlines', (0.8, 1.6), (0, 6), 18, color='tint:0.7', scroll=0.3, twist=120, top=(0.3, 1.0)), sprite('petal', 14, life=[18, 30], size=[0.4, 0.8], shape=dict(type='sphere', r=1.4),
                  vel=dict(mode='up', speed=[0.15, 0.4], spread=40), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.02, spin=[-6, 6]), sprite('leaf', 6, life=[14, 22], size=[0.5, 0.9], shape=dict(type='sphere', r=1),
                  vel=dict(mode='up', speed=[0.1, 0.3]), color='#5c8a3a', alpha=FADE, spin=[-8, 8]), ring('shock', (0.4, 4.4), (1.6, 0.2), 9, 'tint:0.6'), debris(8, '#4a3a2a', speed=(0.3, 0.7), r=1.2)))
sig('nectra',
    swarm_burst=fx(sprite('honey', 12, life=[12, 22], size=[0.4, 0.8], shape=dict(type='sphere', r=1.2), vel=dict(mode='out', speed=[0.2, 0.5], up=[0.1, 0.3]), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.04),
                   sprite('hex', 3, life=[8, 12], size=[2, 4], rot=[0, 360], color='tint2', alpha=POP, shape=dict(type='sphere', r=0.8)), ring('shock', (0.4, 4.4), (1.4, 0.2), 9, 'tint:0.6'),
                   smoke(5, '#6a5a2a', (12, 20), (1, 1.6), (0.08, 0.18), 'up', 0.3, 1.2, 0.5, 2.0)),
    drone_burst=fx(motes(10, 16, 'streak', 2.5, (0.2, 0.5), 'rand', (8, 14), (0.3, 0.5), stretch=3, color=[[0, 'white'], [1, 'tint']]), sprite('hex', 2, life=[10, 14], size=[3, 5], rot=[0, 360], color='tint', alpha=POP),
                   ring('band', (0.4, 5), (0.6, 1.6), 10, 'tint', 0.1, 'out', h=(1.4, 0.2))))
sig('fishnectra',
    sigil_burst=fx(decal('rune', 6, 40, 'add', [[0, 'white'], [1, 'tint']], 0.9), column('energy', (0.9, 1.2), (0, 9), 20, color=[[0, 'white'], [1, 'tint']], scroll=0.7), sprite('hex', 3, life=[8, 14], size=[2, 4], rot=[0, 360], color='tint2', alpha=POP),
                   ring('shock', (0.4, 5), (1.4, 0.2), 10, 'tint:0.6'), sparks(16, (0.3, 0.8), 40, mode='up', color=[[0, 'white'], [1, 'tint']])),
    sigil_mark=marker('rune', 4, 18, 'tint'),
    pin_burst=fx(sprite('shard', 10, life=[8, 14], size=[0.8, 1.4], orient='dir', shape=dict(type='sphere', r=0.8), vel=dict(mode='up', speed=[0.3, 0.6], spread=20), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.03),
                 flash(4, 'cf_star4', 4, 0.5, color=[[0, 'white'], [1, 'tint2']]), ring('shock', (0.3, 3.4), (1, 0.1), 7, 'tint:0.7')))
sig('lucimus',
    comet_burst=fx(flash(14, 'cf_star4', 8, 2, color=[[0, 'white'], [1, 'tint']]), sphere('band', (1, 8), 12, 'tint:0.5'), sprite('star4', 14, life=[10, 18], size=[0.6, 1.3], shape=dict(type='sphere', r=1.2),
                   vel=dict(mode='out', speed=[0.3, 0.8], up=[0.1, 0.4]), color=[[0, 'white'], [1, 'tint2']], alpha=FADE), ring('shock', (0.5, 9), (2.4, 0.3), 14, 'white'), decal('scorch', 8, 140, 'alpha', '#101018', 0.9),
                   debris(14, '#4a4a58', speed=(0.4, 0.9), r=2)),
    star_mark=marker('rune', 3.5, 16, 'tint2'),
    star_burst=fx(column('energy', (0.5, 0.9), (0, 12), 14, color=[[0, 'white'], [1, 'tint']], scroll=0.8), sprite('star4', 8, life=[8, 14], size=[0.5, 1.0], shape=dict(type='sphere', r=1), vel=dict(mode='out', speed=[0.2, 0.5]),
                  color=[[0, 'white'], [1, 'tint2']], alpha=FADE), ring('shock', (0.3, 4), (1.2, 0.1), 8, 'tint2:0.7'), glow(4, 12, 0.5, color='tint2')))
sig('caligan',
    saw_arc=fx(arc(160, 4.5, 1.6, 7, 0, [[0, 'white'], [1, 'tint']], up=1.8), sprite('cfx_slash', 1, life=6, size=7, orient='dir', rot=0, color=[[0, 'white'], [1, 'tint']], alpha=POP, offset=[0, 1.8, 1.5]),
               sparks(34, (0.5, 1.2), 70, mode='dir', color=[[0, 'white'], [0.3, 'tint'], [1, 'tint*0.3']], life=(8, 18), collide=True, bounce=0.3)),
    saw_burst=fx(sparks(40, (0.5, 1.2), 50, mode='up', color=[[0, 'white'], [0.3, 'tint'], [1, 'tint*0.3']], gravity=0.07, life=(10, 22)), decal('scorch', 5, 100, 'alpha', '#101010', 0.9),
                 ring('shock', (0.4, 4), (1.4, 0.2), 9, 'tint2:0.6'), smoke(8, '#4a4440', (16, 26), (1.4, 2.2), (0.1, 0.2), 'up', 0.3, 1.2, 0.6, 2.0), flash(4, 'cfx_spark', 4, 0.6)),
    scrap_burst=fx(debris(20, '#6a6a66', speed=(0.5, 1.0), r=1.4, tex='rock'), sparks(24, (0.5, 1.1), 60, mode='rand', color=[[0, 'white'], [1, 'tint*0.4']], gravity=0.07), ring('shock', (0.3, 3.6), (1.2, 0.1), 8, 'tint2:0.6')))
sig('skewdan',
    tail_burst=fx(ring('shock', (0.5, 7), (2, 0.2), 11, 'tint2:0.5'), sprite('cf_wind', 4, life=[8, 12], size=[3, 5], orient='dir', rot=[0, 360], color='white', alpha=POP, shape=dict(type='sphere', r=1.2)),
                  debris(14, '#5a4a3a', speed=(0.4, 0.9), r=2), smoke(10, '#8a8070', (20, 34), (1.8, 2.8), (0.1, 0.25), 'out', 0.3, 2.0, 0.65, 2.0)),
    wing_burst=fx(column('windlines', (1.2, 4), (0, 8), 20, color=[[0, 'white'], [1, 'tint2']], scroll=0.5, twist=150), sprite('feather', 10, life=[16, 28], size=[0.5, 1.0], shape=dict(type='sphere', r=1.6),
                  vel=dict(mode='out', speed=[0.2, 0.45], up=[0.1, 0.2]), color=[[0, 'white'], [1, 'tint']], alpha=FADE), ring('shock', (0.5, 8), (2, 0.2), 12, 'white'), smoke(8, '#b8aea0', (18, 30), (1.6, 2.6), (0.1, 0.25), 'out', 0.3, 1.6, 0.5, 2.0)))
sig('titanoserpant',
    coil_burst=fx(ring('ripple', (0.4, 6), (1.6, 0.2), 12, 'tint', 0.1, axis=True), column('windlines', (3, 1.0), (0, 5), 18, color='tint2:0.5', scroll=0.5, twist=300), sprite('droplet', 10, life=[12, 20], size=[0.3, 0.6],
                  shape=dict(type='sphere', r=1.5), vel=dict(mode='up', speed=[0.2, 0.5], spread=30), color=[[0, 'white'], [1, 'tint']], alpha=FADE, gravity=0.05), smoke(6, '#a8c0c8', (14, 22), (1.2, 2), (0.08, 0.2), 'out', 0.3, 1.2, 0.4, 2.0)))



if __name__ == '__main__':
    n = 0
    for b, effects in EFFECTS.items():
        d = os.path.join(OUT, b)
        os.makedirs(d, exist_ok=True)
        for f in os.listdir(d):
            if f.endswith('.json'):
                os.remove(os.path.join(d, f))
        for name, e in effects.items():
            with open(os.path.join(d, name + '.json'), 'w') as fh:
                json.dump(e, fh, indent=1)
            n += 1
    print(n, 'effects for', len(EFFECTS), 'beasts')
