#!/usr/bin/env python3
"""Signature attacks for the M3H beasts that keep the mod's own locomotion (0.269): Plesioth and Somnacanth (swimmers: their swim, walk and run are
the mod's) and Popo (one-bone pillar legs: no IK). Only ADDITIONS: every clip of the mod's stays (tools/restore_base_clips.py).

    python tools/m3h_extras_anims.py plesiothremaster | somnacanthremaster | poporemaster
    python tools/regen_beast.py m3h/<model> "m3h_extras_anims.py <model>"      # the chain + gate (regen_beast splits the generator's arguments)

The props and effects are Java (PlesiothMoves, SomnacanthMoves, PopoMoves); docs/beasts/M3H_0269.md.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B  # noqa: E402


def pp(L, *poses, tail=0.2):
    """Pose to pose: (t, {control: value}[, snap]) -> beats; a snapped pose holds the one before until 0.05 s before it."""
    ctl = {}
    for p in poses:
        for k, v in p[1].items():
            ctl.setdefault(k, []).append((p[0], v, len(p) > 2 and p[2]))
    out = {}
    for k, pts in ctl.items():
        beats = [(0, 0)]
        for t, v, sn in pts:
            if sn:
                beats.append((max(beats[-1][0] + 0.01, t - 0.05), beats[-1][1]))
            beats.append((t, v))
        if beats[-1][0] < L - tail:
            beats.append((L - tail, 0))
        beats.append((L, 0))
        out[k] = B(*sorted({t: v for t, v in beats}.items()))
    return out


def shake(t0, t1, amp, period=0.08):
    return [(t0 + k * period, amp if k % 2 else -amp) for k in range(int((t1 - t0) / period))] + [(t1, 0)]


# ------------------------------------------------------------------------------------------------------------------------ Plesioth

def plesioth():
    geo = os.path.join(br.RES, 'geo/m3h/plesiothremaster.geo.json')
    legs = [br.Leg('lh', ['leftleg', 'lowerleftleg', 'leftfoot'], 'l', 'hind', 'ik', 'rest'),
            br.Leg('rh', ['rightleg', 'lowerrightleg', 'rightfoot'], 'r', 'hind', 'ik', 'rest')]
    N = br.Beast(geo, 1.0, legs, 'body', None, ['neck'], 'head', 'jaw', ['tail', 'tail2'])
    a, hits = {}, {}

    def fins(beats, t_beats):   # both fins spread (+) or folded (-), degrees
        beats['b:leftfin:z'] = B(*[(t, v) for t, v in t_beats])
        beats['b:rightfin:z'] = B(*[(t, -v) for t, v in t_beats])
        return beats

    # Geyser Burst: it rears tall on its hind legs, fins flung wide and the neck thrown back (the tell, 1 s), then drops its whole weight onto
    # its belly; the ground bursts: water geysers erupt round its prey (PlesiothMoves.geysers at the hit)
    L, H = 3.2, 1.5
    # (not snapped: a 30-degree rear dropped in one 0.05 s key swept a planted foot 8 px through the floor between the two IK keys)
    beats = pp(L, (0.9, {'rear': 26, 'lean': -14, 'neck': -30, 'jaw': 50, 'crouch': 4}), (H - 0.15, {'rear': 30, 'lean': -16, 'neck': -34, 'jaw': 60}),
               (H, {'rear': 0, 'lean': 18, 'crouch': 14, 'neck': 24, 'jaw': 10}), (H + 0.6, {'crouch': 8, 'lean': 8, 'neck': 10}), (L - 0.2, {}))
    beats['tail'] = B((0, 0), (0.9, -20), (H, 24), (H + 0.5, -8), (L, 0))
    a['geyser_burst'] = br.act(N, L, fins(beats, [(0, 0), (0.9, 40), (H - 0.1, 46), (H, -10), (H + 0.5, 6), (L - 0.2, 0)]))
    hits['geyser_burst'] = H / L
    # Riptide Spin: it plants, coils, and whirls a full turn on its legs, the tail and fins flung out flat, a ring of water thrown off
    L, H = 2.4, 1.0
    beats = pp(L, (0.6, {'crouch': 8, 'bend': -20, 'neck': 10, 'yaw': -20}), (H, {'crouch': 6, 'bend': 18, 'yaw': 16}, True), (H + 0.5, {'crouch': 4}), (L - 0.2, {}))
    beats['rootyaw'] = B((0, 0), (0.6, -20), (H + 0.6, 360), (L, 360))
    beats['tail'] = B((0, 0), (0.6, 30), (H, -40), (H + 0.6, -30), (L, 0))
    a['riptide_spin'] = br.act(N, L, fins(beats, [(0, 0), (0.6, 20), (H, 60), (H + 0.6, 50), (L - 0.2, 0)]))
    hits['riptide_spin'] = H / L
    # Hip Surge: a heavy side-on hip check that throws a wave out of the ground beside it (PlesiothMoves.surge)
    L, H = 1.8, 0.7
    beats = pp(L, (0.45, {'crouch': 8, 'bend': 18, 'twist': 10, 'neck': 6}), (H, {'crouch': 4, 'bend': -24, 'twist': -14, 'rootx': 10}, True), (H + 0.4, {'bend': -10}), (L - 0.2, {}))
    beats['tail'] = B((0, 0), (0.45, -20), (H, 30), (L, 0))
    a['hip_surge'] = br.act(N, L, beats)
    hits['hip_surge'] = H / L
    return a, hits


# ------------------------------------------------------------------------------------------------------------------------ Somnacanth

def somnacanth():
    geo = os.path.join(br.RES, 'geo/m3h/somnacanthremaster.geo.json')
    legs = [br.Leg('lh', ['leftleg', 'lowerleftleg', 'leftfoot'], 'l', 'hind', 'ik', 'rest'),
            br.Leg('rh', ['rightleg', 'lowerrightleg', 'rightfoot'], 'r', 'hind', 'ik', 'rest')]
    N = br.Beast(geo, 1.0, legs, 'body', None, ['neck'], 'head', 'jaw', ['tail', 'tail2', 'tail3'])
    a, hits = {}, {}
    # Dream Bubbles: it rears onto its hind legs, arms spread, and blows a long stream of slow, drifting bubbles at its prey (SomnacanthMoves.bubbles:
    # glass-bubble props that drift and burst into a drowsy mist)
    L, H = 3.6, 1.2
    beats = pp(L, (0.7, {'rear': 14, 'lean': -8, 'neck': -14, 'jaw': 10}), (H, {'rear': 18, 'lean': -6, 'neck': 10, 'jaw': 60}, True),
               (H + 1.6, {'rear': 16, 'neck': 14, 'jaw': 56}), (L - 0.3, {}))
    beats['hroll'] = B((0, 0), *shake(H, H + 1.6, 4, 0.12), (L, 0))
    beats['b:leftarm:z'] = B((0, 0), (0.7, -30), (H + 1.6, -30), (L - 0.3, 0))
    beats['b:rightarm:z'] = B((0, 0), (0.7, 30), (H + 1.6, 30), (L - 0.3, 0))
    beats['tail'] = B((0, 0), *[(0.7 + k * 0.4, 14 if k % 2 else -14) for k in range(6)], (L, 0))
    a['dream_bubbles'] = br.act(N, L, beats)
    hits['dream_bubbles'] = H / L
    # Abyss Tail Slam: it turns side-on and brings the whole tail over in a high arc onto the ground: a ring of water (SomnacanthMoves.tailRing)
    L, H = 2.6, 1.1
    beats = pp(L, (0.7, {'crouch': 6, 'bend': 22, 'yaw': 20, 'neck': 8}), (H, {'crouch': 10, 'bend': -18, 'yaw': -14, 'lean': 6}, True), (H + 0.6, {'crouch': 4}), (L - 0.2, {}))
    beats['tailp'] = B((0, 0), (0.7, -40), (H - 0.05, -50), (H, 20), (H + 0.5, 6), (L, 0))
    beats['tail'] = B((0, 0), (0.7, -30), (H, 30), (L, 0))
    a['abyss_tail'] = br.act(N, L, beats)
    hits['abyss_tail'] = H / L
    return a, hits


# ------------------------------------------------------------------------------------------------------------------------ Popo

def popo():
    geo = os.path.join(br.RES, 'geo/m3h/poporemaster.geo.json')
    legs = [br.Leg('lh', ['leftleg'], 'l', 'hind', 'ik', 'rest'), br.Leg('rh', ['rightleg'], 'r', 'hind', 'ik', 'rest'),
            br.Leg('lf', ['leftarm'], 'l', 'fore', 'ik', 'rest'), br.Leg('rf', ['rightarm'], 'r', 'fore', 'ik', 'rest')]
    N = br.Beast(geo, 1.0, legs, 'body', None, ['neck'], 'head', 'jaw', [])
    a, hits = {}, {}
    # Tusk Sweep: the head swung low to one side, then sweeping across through its prey with the great tusks
    L, H = 1.6, 0.65
    beats = pp(L, (0.4, {'neck': 16, 'yaw': -30, 'bend': -8}), (H, {'neck': 10, 'yaw': 34, 'bend': 10}, True), (H + 0.4, {'yaw': 14}), (L - 0.2, {}))
    a['tusk_sweep'] = br.act(N, L, beats)
    hits['tusk_sweep'] = H / L
    # Snow Trample: it rears up on its hind legs, fore legs pawing the air (the tell), and stamps down: a ring of thrown snow (PopoMoves.trample)
    L, H = 2.4, 1.2
    beats = {'b:body:x': B((0, 0), (0.7, -22), (H - 0.1, -26), (H, 0), (L, 0)), 'b:lowerbody:x': B((0, 0), (0.7, 22), (H - 0.1, 26), (H, 0), (L, 0)),
             'p:popo:y': B((0, 0), (0.7, 8), (H - 0.1, 9), (H, 0), (L, 0)),
             'b:leftarm:x': B((0, 0), (0.5, 0), *[(0.6 + k * 0.15, 30 if k % 2 else 10) for k in range(4)], (H, 0), (L, 0)),
             'b:rightarm:x': B((0, 0), (0.5, 0), *[(0.6 + k * 0.15, 10 if k % 2 else 30) for k in range(4)], (H, 0), (L, 0)),
             'neck': B((0, 0), (0.7, -24), (H, 18), (H + 0.4, 6), (L, 0)), 'jaw': B((0, 0), (0.7, 30), (H, 10), (L, 0))}
    a['snow_trample'] = br.act(N, L, beats)
    hits['snow_trample'] = H / L
    return a, hits


if __name__ == '__main__':
    model = sys.argv[1]
    fn = {'plesiothremaster': plesioth, 'somnacanthremaster': somnacanth, 'poporemaster': popo}[model]
    clips, hits = fn()
    for k, v in sorted(hits.items()):
        print('%-16s hit=%.3f' % (k, v))
    n = br.write(os.path.join(br.RES, 'animations/m3h/%s.animation.json' % model), clips)
    print('wrote %d clips' % n)
