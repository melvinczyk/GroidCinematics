"""The Draugr Barrow wave's animations (docs/proposals/DUNGEON_ROSTER_EXPANSION.md; models: tools/variant_models.py), keyed in Blockbench
editor values (docs/MOB_ART.md pitfall 1) and built by tools/bb_variants.py.

The rig is Mebahel's: Hip > Torso > (RightArm, LeftArm, Body > Head), legs under Hip; one bone per arm, no forearms. Front is -z. Editor
signs: an arm or leg forward/up +x (overhead about +160), the left arm (at +x) out +z and the right out -z, the torso leans forward -x, the
head looks up +x, the torso turns its left shoulder forward at +y. Hip position z negative is a step forward.

Every attack keys the whole body (pitfall 4): wind-up against the strike, a twist and lean, the other arm counter-swinging, a step, the
head on target, a settle. Loops end where they start; one-shots end at rest; death and held stances hold their last frame."""
from dwemer_anims import A, LIN, blockbench, hold, pose, wave  # noqa: F401  (blockbench: bb_variants builds the keys with it)

Z = [0, 0, 0]
ARM = {'L': 'LeftArm', 'R': 'RightArm'}
LEG = {'L': 'LeftLeg', 'R': 'RightLeg'}
OUT = {'L': 1, 'R': -1}                     # an arm lifts outward at +z (left) / -z (right)
TW = {'L': -1, 'R': 1}                      # torso turn that draws this side's shoulder back (the wind-up of a blow from that side)
OTHER = {'L': 'R', 'R': 'L'}


def merge(*parts):
    out = {}
    for p in parts:
        for b, ch in p.items():
            out.setdefault(b, {}).update(ch)
    return out


def rest(*bones, L=1.0):
    """Holds bones at rest for the whole clip (pitfall 3: a bone the clip does not key is blended back; keying it keeps clips clean)."""
    return {b: {'rotation': hold(Z, L)} for b in bones}


def stride(L, amp=30, arm=18, cycles=1, lift=1.0, lean=0.0, arms=True, bob=-0.8):
    """A biped's gait over L seconds: legs and arms in opposition, the hips dipping on each footfall, a lean."""
    out = {'LeftLeg': {'rotation': wave([amp, 0, 0], L, cycles)},
           'RightLeg': {'rotation': wave([-amp, 0, 0], L, cycles)},
           'Hip': {'position': wave([0, bob * lift, 0], L, cycles * 2, phase=1.57)},
           'Torso': {'rotation': wave([2, 4, 0], L, cycles, base=(lean, 0, 0))}}
    if arms:
        out['LeftArm'] = {'rotation': wave([-arm, 0, 0], L, cycles, base=(0, 0, 3))}
        out['RightArm'] = {'rotation': wave([arm, 0, 0], L, cycles, base=(0, 0, -3))}
    return out


def flinch(L=0.5, side=1):
    """A blow taken: the torso snaps back and turns, the head whips, the arms fly out, a half step back."""
    return {'Torso': {'rotation': pose((0, Z), (0.08, [14, 10 * side, 4 * side]), (0.25, [6, 4 * side, 2 * side]), (L, Z))},
            'Head': {'rotation': pose((0, Z), (0.08, [18, -12 * side, 0]), (0.3, [4, -4 * side, 0]), (L, Z))},
            'LeftArm': {'rotation': pose((0, Z), (0.08, [-20, 0, 18]), (0.3, [-6, 0, 6]), (L, Z))},
            'RightArm': {'rotation': pose((0, Z), (0.08, [-20, 0, -18]), (0.3, [-6, 0, -6]), (L, Z))},
            'Hip': {'position': pose((0, Z), (0.1, [0, 0, 1.2]), (0.3, [0, 0, 0.8]), (L, Z))},
            'LeftLeg': {'rotation': pose((0, Z), (0.1, [-14, 0, 0]), (L, Z))},
            'RightLeg': {'rotation': pose((0, Z), (0.1, [10, 0, 0]), (L, Z))}}


def reeling(L=2.0, base_lean=-18):
    """Staggered (held by code): bent over, swaying, arms hanging, one knee buckled."""
    return {'Torso': {'rotation': wave([3, 5, 4], L, base=(base_lean, 0, 0))},
            'Head': {'rotation': wave([5, 10, 6], L, phase=1.0, base=(-20, 0, 0))},
            'LeftArm': {'rotation': wave([6, 0, 3], L, base=(14, 0, 6))},
            'RightArm': {'rotation': wave([6, 0, 3], L, phase=2.0, base=(14, 0, -6))},
            'LeftLeg': {'rotation': hold([22, 0, 4], L)}, 'RightLeg': {'rotation': hold([-8, 0, -3], L)},
            'Hip': {'position': wave([0, 0.4, 0], L, base=(0, -2.5, 0))}}


def fall(L=2.0, back=True, side=1):
    """Death: buckles at the knees, then topples (back or forward) and lies still (held on the last frame)."""
    s = 1 if back else -1
    return {'Hip': {'position': pose((0, Z), (0.35, [0, -1, 0]), (0.9, [0, -6, 0]), (1.4, [0, -10, 4 * s]), (L, [0, -10, 4 * s]))},
            'Torso': {'rotation': pose((0, Z), (0.35, [-14, 0, 0]), (0.9, [10 * s, 6 * side, 4 * side]), (1.4, [78 * s, 6 * side, 6 * side]),
                                       (L, [80 * s, 6 * side, 6 * side]))},
            'Head': {'rotation': pose((0, Z), (0.35, [-20, 0, 0]), (1.2, [16 * s, 14 * side, 0]), (L, [20 * s, 24 * side, 8 * side]))},
            'LeftArm': {'rotation': pose((0, Z), (0.35, [24, 0, 10]), (1.2, [-30 * s, 0, 30]), (L, [-40 * s, 0, 36]))},
            'RightArm': {'rotation': pose((0, Z), (0.35, [24, 0, -10]), (1.2, [-30 * s, 0, -30]), (L, [-40 * s, 0, -36]))},
            'LeftLeg': {'rotation': pose((0, Z), (0.9, [70, 0, 6]), (1.4, [84, 0, 8]), (L, [86, 0, 8]))},
            'RightLeg': {'rotation': pose((0, Z), (0.9, [64, 0, -6]), (1.4, [80, 0, -8]), (L, [82, 0, -8]))}}


def chop(side, L=1.0, hit=0.5, big=1.0):
    """An overhead chop from one side: the arm high and back, the torso drawing that shoulder back and leaning away, the other arm thrown
    forward for balance, then down hard with a step and the torso folding over the blow; a settle."""
    a, o, tw = ARM[side], ARM[OTHER[side]], TW[side]
    w = hit * 0.7
    return {a: {'rotation': pose((0, Z), (w, [165 * big, 0, 12 * OUT[side]]), (hit - 0.04, [150, 0, 8 * OUT[side]]), (hit, [40, 0, 4 * OUT[side]]),
                                 (hit + 0.12, [20, 0, 2 * OUT[side]]), (L - 0.15, [10, 0, 0]), (L, Z))},
            o: {'rotation': pose((0, Z), (w, [40, 0, 10 * OUT[OTHER[side]]]), (hit, [-30, 0, 16 * OUT[OTHER[side]]]), (L - 0.15, [-8, 0, 4 * OUT[OTHER[side]]]),
                                 (L, Z))},
            'Torso': {'rotation': pose((0, Z), (w, [10, 22 * tw, 0]), (hit, [-20, -14 * tw, 0]), (hit + 0.15, [-22, -12 * tw, 0]), (L, Z))},
            'Head': {'rotation': pose((0, Z), (w, [6, -16 * tw, 0]), (hit, [-6, 10 * tw, 0]), (L, Z))},
            LEG[side]: {'rotation': pose((0, Z), (w, [-6, 0, 0]), (hit, [26, 0, 0]), (L - 0.15, [20, 0, 0]), (L, Z))},
            LEG[OTHER[side]]: {'rotation': pose((0, Z), (w, [4, 0, 0]), (hit, [-18, 0, 0]), (L - 0.15, [-14, 0, 0]), (L, Z))},
            'Hip': {'position': pose((0, Z), (w, [0, 0.4, 1.2]), (hit, [0, -1.8, -3]), (L - 0.15, [0, -1.4, -2.6]), (L, Z))}}


def sweep(side, L=1.0, hit=0.45):
    """A flat sweep from one side across the front: arm out and back, then round at waist height, the torso turning through it."""
    a, o, tw = ARM[side], ARM[OTHER[side]], TW[side]
    w = hit * 0.7
    return {a: {'rotation': pose((0, Z), (w, [70, 0, 70 * OUT[side]]), (hit, [85, 0, 0]), (hit + 0.15, [80, 0, -40 * OUT[side]]), (L - 0.12, [20, 0, -10 * OUT[side]]),
                                 (L, Z))},
            o: {'rotation': pose((0, Z), (w, [20, 0, 20 * OUT[OTHER[side]]]), (hit, [-20, 0, 30 * OUT[OTHER[side]]]), (L, Z))},
            'Torso': {'rotation': pose((0, Z), (w, [-6, 34 * tw, 0]), (hit, [-10, -6 * tw, 0]), (hit + 0.15, [-10, -30 * tw, 0]), (L, Z))},
            'Head': {'rotation': pose((0, Z), (w, [0, -26 * tw, 0]), (hit + 0.15, [0, 20 * tw, 0]), (L, Z))},
            LEG[side]: {'rotation': pose((0, Z), (w, [-10, 0, 0]), (hit, [22, 0, 0]), (L, Z))},
            LEG[OTHER[side]]: {'rotation': pose((0, Z), (hit, [-14, 0, 0]), (L, Z))},
            'Hip': {'position': pose((0, Z), (w, [0, -0.6, 0.8]), (hit, [0, -1.4, -2]), (L, Z))}}


def roar(L=2.0, arms=(150, 30), lean_back=16):
    """The threat: gathers (crouch, arms in), then rears up with the arms raised and out, head thrown back, shaking with it."""
    up, out = arms
    return {'Torso': {'rotation': pose((0, Z), (0.35, [-18, 0, 0]), (0.6, [lean_back, 0, 0]), (L - 0.5, [lean_back - 2, 0, 0]), (L, Z))},
            'Head': {'rotation': pose((0, Z), (0.35, [-16, 0, 0]), (0.6, [30, 0, 0]), (0.9, [26, 6, 0]), (1.2, [28, -6, 0]), (L - 0.5, [24, 0, 0]), (L, Z))},
            'LeftArm': {'rotation': pose((0, Z), (0.35, [30, 0, 4]), (0.6, [up, 0, out]), (L - 0.5, [up - 10, 0, out]), (L, Z))},
            'RightArm': {'rotation': pose((0, Z), (0.35, [30, 0, -4]), (0.6, [up, 0, -out]), (L - 0.5, [up - 10, 0, -out]), (L, Z))},
            'Hip': {'position': pose((0, Z), (0.35, [0, -1.6, 0]), (0.6, [0, 0.4, 0.6]), (L - 0.5, [0, 0.2, 0.4]), (L, Z))},
            'LeftLeg': {'rotation': pose((0, Z), (0.35, [14, 0, 6]), (0.6, [-6, 0, 8]), (L, Z))},
            'RightLeg': {'rotation': pose((0, Z), (0.35, [-10, 0, -6]), (0.6, [6, 0, -8]), (L, Z))}}


# ================================================================ Draugr Jarl ================================================================

def draugr_jarl():
    """A barrow-king: heavy and deliberate. Both axes, the war horn, the shieldwall command."""
    idle = merge(rest('LeftLeg', 'RightLeg', L=3.0), {
        'Torso': {'rotation': wave([2, 0, 0], 3.0, base=(-2, 0, 0))},
        'Head': {'rotation': wave([-2, 0, 0], 3.0, phase=0.6, base=(-4, 0, 0))},
        'LeftArm': {'rotation': wave([3, 0, 1.5], 3.0, base=(8, 0, 8))},
        'RightArm': {'rotation': wave([3, 0, 1.5], 3.0, phase=0.4, base=(8, 0, -8))},
        'Hip': {'position': wave([0, -0.25, 0], 3.0)}})
    survey = merge(rest('LeftLeg', 'RightLeg', L=4.0), {
        'Head': {'rotation': pose((0, [-4, 0, 0]), (0.8, [-2, 40, 0]), (1.6, [-2, 40, 0]), (2.4, [-2, -40, 0]), (3.2, [-2, -40, 0]), (4.0, [-4, 0, 0]))},
        'Torso': {'rotation': pose((0, [-2, 0, 0]), (0.8, [-2, 10, 0]), (2.4, [-2, -10, 0]), (3.2, [-2, -10, 0]), (4.0, [-2, 0, 0]))},
        'LeftArm': {'rotation': pose((0, [8, 0, 8]), (1.2, [4, 0, 14]), (2.8, [12, 0, 6]), (4.0, [8, 0, 8]))},
        'RightArm': {'rotation': pose((0, [8, 0, -8]), (1.2, [12, 0, -6]), (2.8, [4, 0, -14]), (4.0, [8, 0, -8]))},
        'Hip': {'position': hold(Z, 4.0)}})
    cross = {'LeftArm': {'rotation': pose((0, Z), (0.45, [150, 0, 40]), (0.62, [60, 0, -30]), (0.8, [40, 0, -34]), (1.25, Z))},
             'RightArm': {'rotation': pose((0, Z), (0.45, [150, 0, -40]), (0.62, [60, 0, 30]), (0.8, [40, 0, 34]), (1.25, Z))},
             'Torso': {'rotation': pose((0, Z), (0.45, [16, 0, 0]), (0.62, [-24, 0, 0]), (0.85, [-26, 0, 0]), (1.25, Z))},
             'Head': {'rotation': pose((0, Z), (0.45, [16, 0, 0]), (0.62, [-4, 0, 0]), (1.25, Z))},
             'LeftLeg': {'rotation': pose((0, Z), (0.45, [-8, 0, 4]), (0.62, [26, 0, 4]), (1.1, [20, 0, 0]), (1.25, Z))},
             'RightLeg': {'rotation': pose((0, Z), (0.62, [-16, 0, -4]), (1.1, [-12, 0, 0]), (1.25, Z))},
             'Hip': {'position': pose((0, Z), (0.45, [0, 0.6, 1.4]), (0.62, [0, -2, -3.4]), (1.1, [0, -1.5, -3]), (1.25, Z))}}
    hook = {'LeftArm': {'rotation': pose((0, Z), (0.3, [40, 0, 30]), (0.45, [100, 0, 4]), (0.6, [96, 0, 2]), (0.8, [20, 0, 20]), (1.0, [-20, 0, 16]), (1.3, Z))},
            'RightArm': {'rotation': pose((0, Z), (0.3, [20, 0, -14]), (0.6, [30, 0, -18]), (1.0, [60, 0, -10]), (1.3, Z))},
            'Torso': {'rotation': pose((0, Z), (0.3, [0, -20, 0]), (0.45, [-14, 14, 0]), (0.6, [-14, 14, 0]), (1.0, [8, -18, 0]), (1.3, Z))},
            'Head': {'rotation': pose((0, Z), (0.45, [-6, -10, 0]), (1.0, [6, 12, 0]), (1.3, Z))},
            'LeftLeg': {'rotation': pose((0, Z), (0.45, [24, 0, 0]), (1.0, [-6, 0, 0]), (1.3, Z))},
            'RightLeg': {'rotation': pose((0, Z), (0.45, [-14, 0, 0]), (1.0, [10, 0, 0]), (1.3, Z))},
            'Hip': {'position': pose((0, Z), (0.45, [0, -1.4, -2.4]), (0.6, [0, -1.4, -2.4]), (1.0, [0, -0.6, 1.4]), (1.3, Z))}}
    # the horn hangs from its mouthpiece like an arm (forward/up is +x): lifted to the mouth, bell forward and up
    horn = {'jarl_horn': {'position': pose((0, Z), (0.4, [0, 6, -1]), (0.7, [0, 14, -1.5]), (1.9, [0, 14, -1.5]), (2.3, [0, 6, -1]), (2.6, Z)),
                          'rotation': pose((0, Z), (0.7, [105, 0, 0]), (1.9, [112, 0, 0]), (2.6, Z))},
            'RightArm': {'rotation': pose((0, Z), (0.4, [60, 0, 10]), (0.7, [135, 0, 26]), (1.9, [140, 0, 26]), (2.3, [60, 0, 10]), (2.6, Z))},
            'LeftArm': {'rotation': pose((0, Z), (0.7, [30, 0, 40]), (1.9, [36, 0, 46]), (2.6, Z))},
            'Torso': {'rotation': pose((0, Z), (0.7, [14, 0, 0]), (1.3, [18, 0, 0]), (1.9, [16, 0, 0]), (2.6, Z))},
            'Head': {'rotation': pose((0, Z), (0.7, [26, 0, 0]), (1.9, [30, 0, 0]), (2.6, Z))},
            'Hip': {'position': pose((0, Z), (0.7, [0, 0.4, 0.6]), (1.9, [0, 0.4, 0.6]), (2.6, Z))},
            'LeftLeg': {'rotation': hold(Z, 2.6)}, 'RightLeg': {'rotation': hold(Z, 2.6)}}
    command = {'RightArm': {'rotation': pose((0, Z), (0.35, [150, 0, -10]), (0.6, [80, 0, -6]), (1.2, [84, 0, -6]), (1.5, Z))},
               'LeftArm': {'rotation': pose((0, Z), (0.35, [-10, 0, 20]), (0.6, [-20, 0, 26]), (1.5, Z))},
               'Torso': {'rotation': pose((0, Z), (0.35, [12, 12, 0]), (0.6, [-14, -8, 0]), (1.2, [-12, -6, 0]), (1.5, Z))},
               'Head': {'rotation': pose((0, Z), (0.35, [10, -8, 0]), (0.6, [6, 6, 0]), (1.5, Z))},
               'RightLeg': {'rotation': pose((0, Z), (0.6, [20, 0, 0]), (1.2, [18, 0, 0]), (1.5, Z))},
               'LeftLeg': {'rotation': pose((0, Z), (0.6, [-10, 0, 0]), (1.5, Z))},
               'Hip': {'position': pose((0, Z), (0.6, [0, -1, -2]), (1.2, [0, -1, -2]), (1.5, Z))}}
    return [
        A('idle', 3.0, True, idle),
        A('idle_survey', 4.0, True, survey),
        A('walk', 1.2, True, stride(1.2, amp=26, arm=14, lean=-2)),
        A('run', 0.7, True, stride(0.7, amp=40, arm=34, lean=-14, bob=-1.2)),
        A('chop_r', 1.0, False, chop('R')),
        A('chop_l', 1.0, False, chop('L')),
        A('cross_cleave', 1.25, False, cross),
        A('axe_hook', 1.3, False, hook),
        A('horn_call', 2.6, False, horn),
        A('shieldwall', 1.5, False, command),
        A('intro', 2.4, False, merge(roar(2.4, arms=(160, 34)), {'jarl_horn': {'rotation': hold(Z, 2.4)}})),
        A('hurt', 0.5, False, flinch()),
        A('stagger', 2.0, True, reeling()),
        A('death', 2.2, 'hold', fall(2.2, back=True)),
    ]


# ================================================================ Wraith Lord ================================================================

def wraith_lord():
    """Floats a hand above the ground (the code keeps it there): no steps, the robe trailing, the claws doing the work. Sinks into the
    barrow's walls and rises out of them."""
    float_bob = {'Hip': {'position': wave([0, 0.8, 0], 3.0, base=(0, 1.2, 0))}}
    trail = {'LeftLeg': {'rotation': wave([4, 0, 2], 3.0, base=(-12, 0, 2))}, 'RightLeg': {'rotation': wave([4, 0, 2], 3.0, phase=1.2, base=(-8, 0, -2))}}
    idle = merge(float_bob, trail, {
        'Torso': {'rotation': wave([3, 0, 2], 3.0, phase=0.5, base=(-4, 0, 0))},
        'Head': {'rotation': wave([3, 6, 0], 3.0, phase=1.0, base=(-6, 0, 0))},
        'LeftArm': {'rotation': wave([5, 0, 3], 3.0, base=(14, 0, 14))},
        'RightArm': {'rotation': wave([5, 0, 3], 3.0, phase=0.8, base=(14, 0, -14))}})
    beckon = merge({'Hip': {'position': wave([0, 0.8, 0], 3.0, base=(0, 1.2, 0))}}, trail, {
        'Head': {'rotation': pose((0, [-6, 0, 0]), (0.6, [-8, 0, 22]), (1.6, [-8, 0, 22]), (2.2, [-6, 0, -10]), (3.0, [-6, 0, 0]))},
        'RightArm': {'rotation': pose((0, [14, 0, -14]), (0.8, [70, 0, -10]), (1.2, [60, 0, -4]), (1.6, [72, 0, -10]), (2.0, [60, 0, -4]),
                                      (3.0, [14, 0, -14]))},
        'LeftArm': {'rotation': wave([4, 0, 3], 3.0, base=(14, 0, 14))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.8, [-8, 8, 0]), (2.0, [-8, 8, 0]), (3.0, [-4, 0, 0]))}})
    glide = {'Hip': {'position': wave([0, 0.5, 0], 1.6, cycles=2, base=(0, 1.2, 0))},
             'Torso': {'rotation': wave([2, 3, 0], 1.6, base=(-16, 0, 0))},
             'Head': {'rotation': wave([2, 0, 0], 1.6, base=(10, 0, 0))},
             'LeftLeg': {'rotation': wave([6, 0, 0], 1.6, base=(-28, 0, 3))}, 'RightLeg': {'rotation': wave([6, 0, 0], 1.6, phase=1.5, base=(-24, 0, -3))},
             'LeftArm': {'rotation': wave([6, 0, 4], 1.6, base=(-24, 0, 18))}, 'RightArm': {'rotation': wave([6, 0, 4], 1.6, phase=1.5, base=(-24, 0, -18))}}
    dash = {'Hip': {'position': wave([0, 0.3, 0], 0.8, cycles=2, base=(0, 1.5, 0))},
            'Torso': {'rotation': hold([-34, 0, 0], 0.8)}, 'Head': {'rotation': hold([26, 0, 0], 0.8)},
            'LeftLeg': {'rotation': wave([4, 0, 0], 0.8, base=(-50, 0, 4))}, 'RightLeg': {'rotation': wave([4, 0, 0], 0.8, phase=1.5, base=(-46, 0, -4))},
            'LeftArm': {'rotation': wave([4, 0, 2], 0.8, base=(-50, 0, 24))}, 'RightArm': {'rotation': wave([4, 0, 2], 0.8, phase=1.5, base=(-50, 0, -24))}}
    rake = {'LeftArm': {'rotation': pose((0, [14, 0, 14]), (0.4, [120, 0, 60]), (0.55, [70, 0, -20]), (0.7, [40, 0, -30]), (1.1, [14, 0, 14]))},
            'RightArm': {'rotation': pose((0, [14, 0, -14]), (0.4, [120, 0, -60]), (0.55, [70, 0, 20]), (0.7, [40, 0, 30]), (1.1, [14, 0, -14]))},
            'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.4, [14, 0, 0]), (0.55, [-28, 0, 0]), (0.75, [-30, 0, 0]), (1.1, [-4, 0, 0]))},
            'Head': {'rotation': pose((0, [-6, 0, 0]), (0.4, [20, 0, 0]), (0.55, [6, 0, 0]), (1.1, [-6, 0, 0]))},
            'Hip': {'position': pose((0, [0, 1.2, 0]), (0.4, [0, 2.6, 1.6]), (0.55, [0, 0.6, -4]), (0.8, [0, 0.8, -3.6]), (1.1, [0, 1.2, 0]))},
            'LeftLeg': {'rotation': pose((0, [-12, 0, 2]), (0.55, [-40, 0, 2]), (1.1, [-12, 0, 2]))},
            'RightLeg': {'rotation': pose((0, [-8, 0, -2]), (0.55, [-36, 0, -2]), (1.1, [-8, 0, -2]))}}
    lunge = {'RightArm': {'rotation': pose((0, [14, 0, -14]), (0.35, [40, 0, -40]), (0.5, [96, 0, 4]), (0.7, [92, 0, 2]), (1.0, [14, 0, -14]))},
             'LeftArm': {'rotation': pose((0, [14, 0, 14]), (0.35, [60, 0, 20]), (0.5, [-20, 0, 30]), (1.0, [14, 0, 14]))},
             'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.35, [6, 24, 0]), (0.5, [-26, -14, 0]), (0.7, [-26, -14, 0]), (1.0, [-4, 0, 0]))},
             'Head': {'rotation': pose((0, [-6, 0, 0]), (0.35, [4, -16, 0]), (0.5, [16, 10, 0]), (1.0, [-6, 0, 0]))},
             'Hip': {'position': pose((0, [0, 1.2, 0]), (0.35, [0, 1.8, 2]), (0.5, [0, 0.8, -7]), (0.7, [0, 0.8, -7]), (1.0, [0, 1.2, 0]))},
             'LeftLeg': {'rotation': pose((0, [-12, 0, 2]), (0.5, [-48, 0, 2]), (1.0, [-12, 0, 2]))},
             'RightLeg': {'rotation': pose((0, [-8, 0, -2]), (0.5, [-44, 0, -2]), (1.0, [-8, 0, -2]))}}
    # into the wall: it turns its shoulder, folds the arms in and sinks back and down into the stone (code moves it and hides it)
    sink = {'Hip': {'position': pose((0, [0, 1.2, 0]), (0.3, [0, 2, 0]), (1.0, [0, -14, 6]), (1.2, [0, -22, 8]))},
            'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.3, [10, 0, 0]), (1.0, [24, 0, 0]), (1.2, [30, 0, 0]))},
            'Head': {'rotation': pose((0, [-6, 0, 0]), (0.3, [-14, 0, 0]), (1.2, [-30, 0, 0]))},
            'LeftArm': {'rotation': pose((0, [14, 0, 14]), (0.3, [40, 0, 50]), (1.0, [160, 0, 14]), (1.2, [170, 0, 6]))},
            'RightArm': {'rotation': pose((0, [14, 0, -14]), (0.3, [40, 0, -50]), (1.0, [160, 0, -14]), (1.2, [170, 0, -6]))},
            'LeftLeg': {'rotation': pose((0, [-12, 0, 2]), (1.2, [-30, 0, 2]))}, 'RightLeg': {'rotation': pose((0, [-8, 0, -2]), (1.2, [-26, 0, -2]))}}
    emerge = {k: {ch: [(round(1.2 - t, 4), v) for t, v in reversed(keys)] for ch, keys in chans.items()} for k, chans in sink.items()}
    emerge = merge(emerge, {'Head': {'rotation': pose((0, [-30, 0, 0]), (0.7, [24, 0, 0]), (1.2, [-6, 0, 0]))}})
    chill = {'LeftArm': {'rotation': pose((0, [14, 0, 14]), (0.5, [70, 0, 80]), (1.6, [74, 0, 84]), (2.0, [14, 0, 14]))},
             'RightArm': {'rotation': pose((0, [14, 0, -14]), (0.5, [70, 0, -80]), (1.6, [74, 0, -84]), (2.0, [14, 0, -14]))},
             'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.5, [16, 0, 0]), (1.6, [18, 0, 0]), (2.0, [-4, 0, 0]))},
             'Head': {'rotation': pose((0, [-6, 0, 0]), (0.5, [34, 0, 0]), (1.0, [36, 8, 0]), (1.3, [36, -8, 0]), (1.6, [34, 0, 0]), (2.0, [-6, 0, 0]))},
             'Hip': {'position': pose((0, [0, 1.2, 0]), (0.5, [0, 3.2, 0]), (1.6, [0, 3.6, 0]), (2.0, [0, 1.2, 0]))},
             'LeftLeg': {'rotation': pose((0, [-12, 0, 2]), (0.5, [-4, 0, 10]), (1.6, [-4, 0, 10]), (2.0, [-12, 0, 2]))},
             'RightLeg': {'rotation': pose((0, [-8, 0, -2]), (0.5, [-4, 0, -10]), (1.6, [-4, 0, -10]), (2.0, [-8, 0, -2]))},
             'wraith_crown': {'rotation': hold(Z, 2.0), 'scale': pose((0, [1, 1, 1]), (0.5, [1.08, 1.08, 1.08]), (1.6, [1.08, 1.08, 1.08]), (2.0, [1, 1, 1]))}}
    death = merge(fall(2.4, back=False), {
        'wraith_crown': {'position': pose((0, Z), (1.0, Z), (1.6, [0, 3, -3]), (2.4, [0, -12, -10])),
                         'rotation': pose((0, Z), (1.6, [-30, 0, 20]), (2.4, [-90, 0, 40]))}})
    return [
        A('idle', 3.0, True, idle),
        A('idle_beckon', 3.0, True, beckon),
        A('walk', 1.6, True, glide),
        A('run', 0.8, True, dash),
        A('claw_rake', 1.1, False, rake),
        A('claw_lunge', 1.0, False, lunge),
        A('wall_sink', 1.2, 'hold', sink),
        A('wall_emerge', 1.2, False, emerge),
        A('grave_chill', 2.0, False, chill),
        A('intro', 2.4, False, merge(roar(2.4, arms=(100, 80), lean_back=20), {'Hip': {'position': pose((0, [0, 1.2, 0]), (0.35, [0, -0.4, 0]),
                                                                                                          (0.6, [0, 3, 0]), (1.9, [0, 3, 0]),
                                                                                                          (2.4, [0, 1.2, 0]))}})),
        A('hurt', 0.5, False, merge(flinch(), {'Hip': {'position': pose((0, [0, 1.2, 0]), (0.1, [0, 1.6, 1.8]), (0.5, [0, 1.2, 0]))}})),
        A('stagger', 2.0, True, reeling(base_lean=-24)),
        A('death', 2.4, 'hold', death),
    ]


# ================================================================ Frost Völva ================================================================

def frost_volva():
    """A seeress: keeps her distance, works with the staves. Rune circles are carved with the stave tips and woken with both at once."""
    staves = ('volva_stave_l', 'volva_stave_r')

    def planted(L, x=26, z=6, only=staves):
        """The staves held upright while the arms are forward: each turned back by its arm's own angle."""
        return {b: {'rotation': hold([-x, 0, -z if b.endswith('_l') else z], L)} for b in only}
    idle = merge(planted(3.2), {
        'LeftArm': {'rotation': wave([2, 0, 1], 3.2, base=(26, 0, 6))}, 'RightArm': {'rotation': wave([2, 0, 1], 3.2, phase=0.7, base=(26, 0, -6))},
        'Torso': {'rotation': wave([2, 2, 0], 3.2, base=(-4, 0, 0))}, 'Head': {'rotation': wave([2, 5, 2], 3.2, phase=1.1, base=(-6, 0, 0))},
        'Hip': {'position': wave([0, -0.2, 0], 3.2)}, 'LeftLeg': {'rotation': hold(Z, 3.2)}, 'RightLeg': {'rotation': hold(Z, 3.2)}})
    gaze = merge(rest('volva_stave_r', 'LeftLeg', 'RightLeg', L=4.0), planted(4.0, only=('volva_stave_l',)), {
        'RightArm': {'rotation': pose((0, [26, 0, -6]), (0.8, [70, 0, 14]), (2.8, [72, 0, 16]), (3.6, [26, 0, -6]), (4.0, [26, 0, -6]))},
        'LeftArm': {'rotation': wave([2, 0, 1], 4.0, base=(26, 0, 6))},
        'Head': {'rotation': pose((0, [-6, 0, 0]), (0.8, [4, -14, 6]), (2.0, [6, -10, -6]), (2.8, [4, -14, 6]), (3.6, [-6, 0, 0]), (4.0, [-6, 0, 0]))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.8, [-2, -8, 0]), (2.8, [-2, -8, 0]), (4.0, [-4, 0, 0]))},
        'Hip': {'position': hold(Z, 4.0)}})
    walk = merge(stride(1.4, amp=22, arms=False, lean=-4), planted(1.4, x=30), {
        'LeftArm': {'rotation': wave([16, 0, 0], 1.4, base=(30, 0, 6))}, 'RightArm': {'rotation': wave([-16, 0, 0], 1.4, base=(30, 0, -6))},
        'Head': {'rotation': hold([-4, 0, 0], 1.4)}})
    run = merge(stride(0.8, amp=34, arms=False, lean=-12, bob=-1.0), rest(*staves, L=0.8), {
        'LeftArm': {'rotation': wave([10, 0, 0], 0.8, base=(-20, 0, 10))}, 'RightArm': {'rotation': wave([-10, 0, 0], 0.8, base=(-20, 0, -10))},
        'Head': {'rotation': hold([10, 0, 0], 0.8)}})
    carve = merge(rest(*staves, L=1.6), {
        'RightArm': {'rotation': pose((0, [26, 0, -6]), (0.3, [80, 0, -10]), (0.5, [44, 0, -14]), (0.8, [50, 0, 6]), (1.1, [44, 0, -20]),
                                      (1.3, [40, 0, -10]), (1.6, [26, 0, -6]))},
        'LeftArm': {'rotation': pose((0, [26, 0, 6]), (0.5, [10, 0, 20]), (1.3, [10, 0, 20]), (1.6, [26, 0, 6]))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.5, [-26, 6, 0]), (0.8, [-28, -6, 0]), (1.1, [-28, 8, 0]), (1.3, [-24, 0, 0]), (1.6, [-4, 0, 0]))},
        'Head': {'rotation': pose((0, [-6, 0, 0]), (0.5, [-20, 0, 0]), (1.3, [-20, 0, 0]), (1.6, [-6, 0, 0]))},
        'LeftLeg': {'rotation': pose((0, Z), (0.5, [-14, 0, 0]), (1.3, [-14, 0, 0]), (1.6, Z))},
        'RightLeg': {'rotation': pose((0, Z), (0.5, [18, 0, 0]), (1.3, [18, 0, 0]), (1.6, Z))},
        'Hip': {'position': pose((0, Z), (0.5, [0, -1.6, -1]), (1.3, [0, -1.6, -1]), (1.6, Z))}})
    wake = merge(rest(*staves, L=1.8), {
        'LeftArm': {'rotation': pose((0, [26, 0, 6]), (0.6, [168, 0, 10]), (0.85, [168, 0, 12]), (1.0, [40, 0, 8]), (1.4, [36, 0, 8]), (1.8, [26, 0, 6]))},
        'RightArm': {'rotation': pose((0, [26, 0, -6]), (0.6, [168, 0, -10]), (0.85, [168, 0, -12]), (1.0, [40, 0, -8]), (1.4, [36, 0, -8]),
                                      (1.8, [26, 0, -6]))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.6, [16, 0, 0]), (0.85, [18, 0, 0]), (1.0, [-24, 0, 0]), (1.4, [-22, 0, 0]), (1.8, [-4, 0, 0]))},
        'Head': {'rotation': pose((0, [-6, 0, 0]), (0.6, [30, 0, 0]), (1.0, [-10, 0, 0]), (1.8, [-6, 0, 0]))},
        'Hip': {'position': pose((0, Z), (0.6, [0, 1.2, 0]), (0.85, [0, 1.4, 0]), (1.0, [0, -2.4, 0]), (1.4, [0, -2, 0]), (1.8, Z))},
        'LeftLeg': {'rotation': pose((0, Z), (1.0, [16, 0, 10]), (1.4, [14, 0, 8]), (1.8, Z))},
        'RightLeg': {'rotation': pose((0, Z), (1.0, [-10, 0, -10]), (1.4, [-8, 0, -8]), (1.8, Z))}})
    bind = merge(rest(*staves, 'LeftLeg', 'RightLeg', L=2.0), {        # held by code while the bond lasts: staves crossed before her, pointing
        'LeftArm': {'rotation': wave([3, 2, 2], 2.0, base=(88, 0, -20))}, 'RightArm': {'rotation': wave([3, 2, 2], 2.0, phase=1.6, base=(88, 0, 20))},
        'Torso': {'rotation': wave([1.5, 0, 1], 2.0, base=(-8, 0, 0))}, 'Head': {'rotation': wave([2, 3, 0], 2.0, base=(-2, 0, 0))},
        'Hip': {'position': wave([0, 0.3, 0], 2.0, base=(0, -0.6, 0))}})
    bolt = merge(rest(*staves, L=1.0), {
        'RightArm': {'rotation': pose((0, [26, 0, -6]), (0.35, [130, 0, -24]), (0.5, [96, 0, 0]), (0.65, [92, 0, 0]), (1.0, [26, 0, -6]))},
        'LeftArm': {'rotation': pose((0, [26, 0, 6]), (0.35, [10, 0, 24]), (0.5, [-14, 0, 30]), (1.0, [26, 0, 6]))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.35, [8, 18, 0]), (0.5, [-12, -14, 0]), (1.0, [-4, 0, 0]))},
        'Head': {'rotation': pose((0, [-6, 0, 0]), (0.35, [4, -12, 0]), (0.5, [0, 10, 0]), (1.0, [-6, 0, 0]))},
        'RightLeg': {'rotation': pose((0, Z), (0.5, [20, 0, 0]), (1.0, Z))}, 'LeftLeg': {'rotation': pose((0, Z), (0.5, [-12, 0, 0]), (1.0, Z))},
        'Hip': {'position': pose((0, Z), (0.35, [0, 0.4, 1]), (0.5, [0, -1, -2]), (1.0, Z))}})
    sweep_s = merge(sweep('R', L=1.0, hit=0.45), rest(*staves, L=1.0))
    hop = merge(rest(*staves, L=0.9), {
        'Hip': {'position': pose((0, Z), (0.15, [0, -2, 0]), (0.4, [0, 4, 6]), (0.65, [0, -1.5, 8]), (0.9, [0, 0, 8]))},
        'LeftLeg': {'rotation': pose((0, Z), (0.15, [20, 0, 0]), (0.4, [-20, 0, 4]), (0.65, [16, 0, 0]), (0.9, Z))},
        'RightLeg': {'rotation': pose((0, Z), (0.15, [20, 0, 0]), (0.4, [-14, 0, -4]), (0.65, [12, 0, 0]), (0.9, Z))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.15, [-20, 0, 0]), (0.4, [12, 0, 0]), (0.65, [-14, 0, 0]), (0.9, [-4, 0, 0]))},
        'LeftArm': {'rotation': pose((0, [26, 0, 6]), (0.4, [60, 0, 34]), (0.9, [26, 0, 6]))},
        'RightArm': {'rotation': pose((0, [26, 0, -6]), (0.4, [60, 0, -34]), (0.9, [26, 0, -6]))},
        'Head': {'rotation': pose((0, [-6, 0, 0]), (0.4, [-10, 0, 0]), (0.9, [-6, 0, 0]))}})
    chant = merge(rest(*staves, L=2.6), roar(2.6, arms=(150, 26), lean_back=10), {
        'Head': {'rotation': pose((0, Z), (0.6, [30, 0, 0]), (1.0, [30, 0, 8]), (1.4, [30, 0, -8]), (1.8, [30, 0, 8]), (2.2, [24, 0, 0]), (2.6, Z))}})
    return [
        A('idle', 3.2, True, idle),
        A('idle_gaze', 4.0, True, gaze),
        A('walk', 1.4, True, walk),
        A('run', 0.8, True, run),
        A('rune_carve', 1.6, False, carve),
        A('rune_wake', 1.8, False, wake),
        A('seidr_bind', 2.0, True, bind),
        A('frost_bolt', 1.0, False, bolt),
        A('stave_sweep', 1.0, False, sweep_s),
        A('hop_back', 0.9, False, hop),
        A('intro', 2.6, False, chant),
        A('hurt', 0.5, False, merge(flinch(), rest(*staves, L=0.5))),
        A('stagger', 2.0, True, merge(reeling(), planted(2.0, x=14))),
        A('death', 2.2, 'hold', merge(fall(2.2, back=True, side=-1), rest(*staves, L=2.2))),
    ]


# ================================================================ Skull Herald ================================================================

def skull_herald():
    """Dual blades. 'decapitate' throws the head off (code hides the Head bone after and the head fights as its own mob); the headless
    clips swing wide and search, because the body is blind."""
    idle = merge(rest('LeftLeg', 'RightLeg', 'Head', L=3.0), {
        'LeftArm': {'rotation': wave([3, 0, 2], 3.0, base=(16, 0, 10))}, 'RightArm': {'rotation': wave([3, 0, 2], 3.0, phase=0.6, base=(16, 0, -10))},
        'Torso': {'rotation': wave([2, 0, 0], 3.0, base=(-4, 0, 0))}, 'Hip': {'position': wave([0, -0.25, 0], 3.0)}})
    tap = merge(rest('LeftLeg', 'RightLeg', L=2.4), {
        'LeftArm': {'rotation': pose((0, [16, 0, 10]), (0.5, [60, 0, -20]), (0.7, [64, 0, -24]), (0.9, [58, 0, -18]), (1.1, [64, 0, -24]), (1.8, [16, 0, 10]),
                                     (2.4, [16, 0, 10]))},
        'RightArm': {'rotation': pose((0, [16, 0, -10]), (0.5, [60, 0, 20]), (0.7, [64, 0, 24]), (0.9, [58, 0, 18]), (1.1, [64, 0, 24]), (1.8, [16, 0, -10]),
                                      (2.4, [16, 0, -10]))},
        'Head': {'rotation': pose((0, Z), (0.5, [-14, 0, 0]), (1.1, [-14, 0, 0]), (1.8, [4, 0, 0]), (2.4, Z))},
        'Torso': {'rotation': pose((0, [-4, 0, 0]), (0.7, [-8, 0, 0]), (1.8, [-4, 0, 0]), (2.4, [-4, 0, 0]))}, 'Hip': {'position': hold(Z, 2.4)}})
    twin = {'RightArm': {'rotation': pose((0, Z), (0.25, [70, 0, -70]), (0.4, [85, 0, 10]), (0.55, [80, 0, 30]), (0.75, [60, 0, -10]),
                                          (0.95, [90, 0, -60]), (1.15, [80, 0, 30]), (1.6, Z))},
            'LeftArm': {'rotation': pose((0, Z), (0.25, [40, 0, 30]), (0.55, [80, 0, 70]), (0.75, [90, 0, -10]), (0.95, [80, 0, -30]),
                                         (1.15, [60, 0, 20]), (1.6, Z))},
            'Torso': {'rotation': pose((0, Z), (0.25, [-6, 30, 0]), (0.4, [-10, -10, 0]), (0.55, [-8, -30, 0]), (0.75, [-10, 26, 0]),
                                       (0.95, [-12, 30, 0]), (1.15, [-12, -24, 0]), (1.6, Z))},
            'Head': {'rotation': pose((0, Z), (0.25, [0, -20, 0]), (0.55, [0, 20, 0]), (0.95, [0, -20, 0]), (1.15, [0, 16, 0]), (1.6, Z))},
            'LeftLeg': {'rotation': pose((0, Z), (0.4, [-14, 0, 0]), (0.75, [20, 0, 0]), (1.15, [-10, 0, 0]), (1.6, Z))},
            'RightLeg': {'rotation': pose((0, Z), (0.4, [20, 0, 0]), (0.75, [-12, 0, 0]), (1.15, [22, 0, 0]), (1.6, Z))},
            'Hip': {'position': pose((0, Z), (0.4, [0, -1, -1.6]), (0.75, [0, -1, -3.2]), (1.15, [0, -1.2, -4.6]), (1.6, Z))}}
    spin_cleave = {'Torso': {'rotation': {'keys': [(0, Z), (0.3, [-8, 40, 0]), (1.0, [-12, -360, 0]), (1.2, [-12, -360, 0]), (1.45, [0, -360, 0])],
                                          'interp': LIN}},
                   'LeftArm': {'rotation': pose((0, Z), (0.3, [20, 0, 40]), (0.45, [10, 0, 86]), (1.0, [10, 0, 86]), (1.2, [20, 0, 40]), (1.45, Z))},
                   'RightArm': {'rotation': pose((0, Z), (0.3, [20, 0, -40]), (0.45, [10, 0, -86]), (1.0, [10, 0, -86]), (1.2, [20, 0, -40]), (1.45, Z))},
                   'Head': {'rotation': pose((0, Z), (0.3, [0, -30, 0]), (1.0, [0, 20, 0]), (1.45, Z))},
                   'Hip': {'position': pose((0, Z), (0.3, [0, -1.8, 0]), (0.45, [0, -1, 0]), (1.0, [0, -1, 0]), (1.45, Z))},
                   'LeftLeg': {'rotation': pose((0, Z), (0.3, [-14, 0, 8]), (1.2, [-10, 0, 6]), (1.45, Z))},
                   'RightLeg': {'rotation': pose((0, Z), (0.3, [16, 0, -8]), (1.2, [10, 0, -6]), (1.45, Z))}}
    decap = {'Head': {'position': pose((0, Z), (0.25, [0, 1, 0]), (0.5, [0, 10, 2]), (0.8, [0, 14, 4]), (1.0, [0, 14, 4])),
                      'rotation': pose((0, Z), (0.25, [-20, 0, 0]), (0.5, [60, 40, 20]), (0.8, [140, 90, 40]), (1.0, [150, 100, 40])),
                      'scale': pose((0, [1, 1, 1]), (0.8, [1, 1, 1]), (1.0, [0.01, 0.01, 0.01]))},
             'Torso': {'rotation': pose((0, Z), (0.25, [-24, 0, 0]), (0.5, [16, 0, 0]), (0.8, [8, 0, 6]), (1.6, Z))},
             'LeftArm': {'rotation': pose((0, Z), (0.25, [40, 0, 10]), (0.5, [-20, 0, 40]), (1.0, [10, 0, 26]), (1.6, [16, 0, 10]))},
             'RightArm': {'rotation': pose((0, Z), (0.25, [40, 0, -10]), (0.5, [-20, 0, -40]), (1.0, [10, 0, -26]), (1.6, [16, 0, -10]))},
             'Hip': {'position': pose((0, Z), (0.25, [0, -1.4, 0]), (0.5, [0, 0, 1.4]), (1.6, Z))},
             'LeftLeg': {'rotation': pose((0, Z), (0.5, [-12, 0, 4]), (1.6, Z))}, 'RightLeg': {'rotation': pose((0, Z), (0.5, [14, 0, -4]), (1.6, Z))}}
    hide = {'Head': {'scale': hold([0.01, 0.01, 0.01], 1.0)}}               # every headless clip keeps the head gone
    blind_swing = merge({'Head': {'scale': hold([0.01, 0.01, 0.01], 1.2)}}, {
        'RightArm': {'rotation': pose((0, [16, 0, -10]), (0.3, [120, 0, -50]), (0.5, [70, 0, 50]), (0.65, [60, 0, 60]), (1.2, [16, 0, -10]))},
        'LeftArm': {'rotation': pose((0, [16, 0, 10]), (0.3, [120, 0, 50]), (0.5, [70, 0, -50]), (0.65, [60, 0, -60]), (1.2, [16, 0, 10]))},
        'Torso': {'rotation': pose((0, Z), (0.3, [10, 0, 0]), (0.5, [-26, 14, 0]), (0.7, [-26, -10, 0]), (1.2, Z))},
        'Hip': {'position': pose((0, Z), (0.3, [0, 0.4, 1]), (0.5, [0, -1.8, -3]), (1.2, Z))},
        'LeftLeg': {'rotation': pose((0, Z), (0.5, [-16, 0, 0]), (1.2, Z))}, 'RightLeg': {'rotation': pose((0, Z), (0.5, [24, 0, 0]), (1.2, Z))}})
    listen = merge({'Head': {'scale': hold([0.01, 0.01, 0.01], 3.0)}}, rest('LeftLeg', 'RightLeg', L=3.0), {
        'Torso': {'rotation': pose((0, [-6, 0, 0]), (0.7, [-10, 30, 4]), (1.4, [-10, 30, 4]), (2.1, [-10, -30, -4]), (2.6, [-10, -30, -4]),
                                   (3.0, [-6, 0, 0]))},
        'LeftArm': {'rotation': pose((0, [30, 0, 30]), (1.4, [34, 0, 40]), (3.0, [30, 0, 30]))},
        'RightArm': {'rotation': pose((0, [30, 0, -30]), (1.4, [26, 0, -24]), (3.0, [30, 0, -30]))},
        'Hip': {'position': wave([0, -0.3, 0], 3.0, base=(0, -0.8, 0))}})
    berserk = merge({'Head': {'scale': hold([0.01, 0.01, 0.01], 0.6)}}, stride(0.6, amp=40, arm=0, lean=-20, bob=-1.2, arms=False), {
        'LeftArm': {'rotation': wave([60, 0, 30], 0.6, cycles=2, base=(90, 0, 10))},
        'RightArm': {'rotation': wave([60, 0, 30], 0.6, cycles=2, phase=3.14, base=(90, 0, -10))}})
    walk_headless = merge({'Head': {'scale': hold([0.01, 0.01, 0.01], 1.4)}}, stride(1.4, amp=22, arm=10, lean=-6), {
        'LeftArm': {'rotation': wave([10, 0, 4], 1.4, base=(40, 0, 24))}, 'RightArm': {'rotation': wave([-10, 0, 4], 1.4, base=(40, 0, -24))}})
    return [
        A('idle', 3.0, True, idle),
        A('idle_tap', 2.4, True, tap),
        A('walk', 1.1, True, stride(1.1, amp=28, arm=22, lean=-4)),
        A('run', 0.65, True, stride(0.65, amp=42, arm=36, lean=-16, bob=-1.2)),
        A('slash_r', 0.9, False, sweep('R', L=0.9, hit=0.4)),
        A('slash_l', 0.9, False, sweep('L', L=0.9, hit=0.4)),
        A('twin_cross', 1.6, False, twin),
        A('spin_cleave', 1.45, False, spin_cleave),
        A('decapitate', 1.6, 'hold', decap),
        A('headless_walk', 1.4, True, walk_headless),
        A('blind_swing', 1.2, False, blind_swing),
        A('blind_listen', 3.0, True, listen),
        A('berserk', 0.6, True, berserk),
        A('intro', 2.4, False, roar(2.4, arms=(150, 40))),
        A('hurt', 0.5, False, flinch()),
        A('hurt_headless', 0.5, False, merge(flinch(), hide)),
        A('stagger', 2.0, True, reeling()),
        A('death', 2.2, 'hold', fall(2.2, back=True)),
        A('death_headless', 2.2, 'hold', merge(fall(2.2, back=False), {'Head': {'scale': hold([0.01, 0.01, 0.01], 2.2)}})),
    ]


def herald_head():
    """The flying head: bobs and turns on its own, rears back to cast, shakes as it calls, hurtles when it flees, drops and rolls dead."""
    def flame(L):
        return {'neck_flame': {'scale': wave([0.12, 0.25, 0.12], L, cycles=max(1, round(L / 0.4)), base=(1, 1, 1))}}
    return [
        A('idle', 2.4, True, merge(flame(2.4), {'Head': {'position': wave([0, 1.2, 0], 2.4), 'rotation': wave([6, 14, 6], 2.4, phase=0.8)}})),
        A('fly', 0.8, True, merge(flame(0.8), {'Head': {'position': wave([0, 0.5, 0], 0.8, cycles=2), 'rotation': hold([-24, 0, 0], 0.8)}})),
        A('cast', 1.0, False, merge(flame(1.0), {'Head': {'rotation': pose((0, Z), (0.4, [34, 0, 0]), (0.55, [-20, 0, 0]), (0.7, [-16, 0, 0]), (1.0, Z)),
                                                         'position': pose((0, Z), (0.4, [0, 1.5, 2]), (0.55, [0, -0.5, -3]), (1.0, Z))}})),
        A('call', 1.6, False, merge(flame(1.6), {'Head': {'rotation': pose((0, Z), (0.3, [30, 0, 0]), (0.5, [30, 12, 8]), (0.7, [30, -12, -8]),
                                                                          (0.9, [30, 12, 8]), (1.1, [30, -12, -8]), (1.6, Z)),
                                                         'position': pose((0, Z), (0.3, [0, 2, 0]), (1.1, [0, 2, 0]), (1.6, Z))}})),
        A('hurt', 0.4, False, merge(flame(0.4), {'Head': {'rotation': pose((0, Z), (0.08, [24, -20, 10]), (0.4, Z)),
                                                         'position': pose((0, Z), (0.08, [0, 0.5, 2]), (0.4, Z))}})),
        A('death', 1.4, 'hold', {'Head': {'position': pose((0, Z), (0.2, [0, 1, 0]), (0.7, [0, -12, 0]), (1.0, [0, -10.5, -2]), (1.4, [0, -12, -4])),
                                          'rotation': pose((0, Z), (0.7, [40, 20, 0]), (1.0, [80, 30, 10]), (1.4, [90, 30, 90]))},
                                 'neck_flame': {'scale': pose((0, [1, 1, 1]), (0.6, [0.6, 0.6, 0.6]), (0.9, [0.01, 0.01, 0.01]), (1.4, [0.01, 0.01, 0.01]))}}),
    ]


# ================================================================ Cairnbearer ================================================================

HUNCH = -24                                       # its torso's lean at rest: the chest rides on its back
DEATH_R, DEATH_P = 80, [10, -2, -6]
PACK_R, PACK_P = 10, [0, -14, 4]                  # where the chest sits on the floor behind it after set_cairn (pack bone, with the torso at -10)


def cairnbearer():
    """Hunched under its burial chest: slow, heavy blows with the cairn fists. It sets the chest down to raise the grave mist (code hides
    the pack after and the chest stands in the world) and shoulders it again."""
    up = 26                                       # the head looks up out of the hunch
    pack = ('cairn_pack', 'chest_bone', 'chest_bone2')
    base = {'Torso': [HUNCH, 0, 0], 'Head': [up, 0, 0], 'LeftArm': [24, 0, 10], 'RightArm': [24, 0, -10]}
    idle = merge(rest(*pack, 'LeftLeg', 'RightLeg', L=3.6), {
        'Torso': {'rotation': wave([2.5, 0, 0], 3.6, base=base['Torso'])}, 'Head': {'rotation': wave([-2, 4, 0], 3.6, phase=0.6, base=base['Head'])},
        'LeftArm': {'rotation': wave([4, 0, 2], 3.6, base=base['LeftArm'])}, 'RightArm': {'rotation': wave([4, 0, 2], 3.6, phase=0.5, base=base['RightArm'])},
        'Hip': {'position': wave([0, -0.35, 0], 3.6, base=(0, -0.6, 0))}})
    shrug = merge(rest('chest_bone', 'chest_bone2', 'LeftLeg', 'RightLeg', L=2.8), {
        'Torso': {'rotation': pose((0, base['Torso']), (0.6, [HUNCH - 10, 0, 0]), (0.85, [HUNCH + 6, 0, 0]), (1.1, [HUNCH - 4, 0, 0]), (2.0, base['Torso']),
                                   (2.8, base['Torso']))},
        'cairn_pack': {'position': pose((0, Z), (0.6, [0, -0.5, 0]), (0.85, [0, 1.6, 0]), (1.1, [0, -0.3, 0]), (1.4, Z), (2.8, Z))},
        'LeftArm': {'rotation': pose((0, base['LeftArm']), (0.6, [-20, 0, 6]), (0.85, [-34, 0, 4]), (1.4, [10, 0, 10]), (2.8, base['LeftArm']))},
        'RightArm': {'rotation': pose((0, base['RightArm']), (0.6, [-20, 0, -6]), (0.85, [-34, 0, -4]), (1.4, [10, 0, -10]), (2.8, base['RightArm']))},
        'Head': {'rotation': pose((0, base['Head']), (0.85, [up - 10, 0, 0]), (1.8, [up, 14, 0]), (2.8, base['Head']))},
        'Hip': {'position': pose((0, [0, -0.6, 0]), (0.6, [0, -1.6, 0]), (0.85, [0, 0.2, 0]), (1.4, [0, -0.6, 0]), (2.8, [0, -0.6, 0]))}})
    walk = merge(rest(*pack, L=1.6), stride(1.6, amp=22, arm=20, lean=HUNCH, bob=-1.0), {
        'Head': {'rotation': hold([up, 0, 0], 1.6)},
        'Torso': {'rotation': wave([2, 7, 4], 1.6, base=(HUNCH, 0, 0))},
        'cairn_pack': {'position': wave([0, 0.4, 0], 1.6, cycles=2, phase=2.4)}})
    run = merge(rest(*pack, L=0.9), stride(0.9, amp=34, arm=34, lean=HUNCH - 10, bob=-1.6), {
        'Head': {'rotation': hold([up + 10, 0, 0], 0.9)}, 'cairn_pack': {'position': wave([0, 0.8, 0], 0.9, cycles=2, phase=2.4)}})
    slam = merge(rest(*pack, L=1.6), {
        'LeftArm': {'rotation': pose((0, base['LeftArm']), (0.6, [176, 0, 14]), (0.8, [170, 0, 10]), (0.9, [30, 0, 4]), (1.3, [26, 0, 6]), (1.6, base['LeftArm']))},
        'RightArm': {'rotation': pose((0, base['RightArm']), (0.6, [176, 0, -14]), (0.8, [170, 0, -10]), (0.9, [30, 0, -4]), (1.3, [26, 0, -6]),
                                      (1.6, base['RightArm']))},
        'Torso': {'rotation': pose((0, base['Torso']), (0.6, [4, 0, 0]), (0.8, [6, 0, 0]), (0.9, [-46, 0, 0]), (1.3, [-44, 0, 0]), (1.6, base['Torso']))},
        'Head': {'rotation': pose((0, base['Head']), (0.6, [10, 0, 0]), (0.9, [44, 0, 0]), (1.6, base['Head']))},
        'Hip': {'position': pose((0, [0, -0.6, 0]), (0.6, [0, 0.8, 1]), (0.9, [0, -3.4, -1.4]), (1.3, [0, -3, -1.2]), (1.6, [0, -0.6, 0]))},
        'LeftLeg': {'rotation': pose((0, Z), (0.9, [30, 0, 10]), (1.3, [28, 0, 8]), (1.6, Z))},
        'RightLeg': {'rotation': pose((0, Z), (0.9, [-14, 0, -10]), (1.3, [-12, 0, -8]), (1.6, Z))}})

    def swipe(side):
        s = sweep(side, L=1.2, hit=0.55)
        s['Torso']['rotation'] = [(t, [v[0] + HUNCH, v[1], v[2]]) for t, v in s['Torso']['rotation']]
        s['Head']['rotation'] = [(t, [v[0] + up, v[1], v[2]]) for t, v in s['Head']['rotation']]
        return merge(rest(*pack, L=1.2), s)
    # set the chest down: unbuckles, leans deep and lets it slide off his back to the floor behind him, upright (code then stands the chest
    # in the room at that spot and plays 'unpacked'); 'lift_cairn' is the same in reverse
    set_down = merge(rest('chest_bone', L=2.2), {
        'LeftArm': {'rotation': pose((0, base['LeftArm']), (0.4, [40, 0, -24]), (0.7, [-30, 0, 30]), (1.4, [-40, 0, 26]), (2.2, base['LeftArm']))},
        'RightArm': {'rotation': pose((0, base['RightArm']), (0.4, [40, 0, 24]), (0.7, [-30, 0, -30]), (1.4, [-40, 0, -26]), (2.2, base['RightArm']))},
        'cairn_pack': {'rotation': pose((0, Z), (0.7, Z), (1.1, [12, 0, 0]), (1.6, [PACK_R, 0, 0]), (2.2, [PACK_R, 0, 0])),
                       'position': pose((0, Z), (0.7, [0, 0.5, 0]), (1.1, [0, -3, 3]), (1.6, PACK_P), (2.2, PACK_P))},
        'chest_bone2': {'rotation': pose((0, Z), (1.7, Z), (2.2, [-16, 0, 0]))},
        'Torso': {'rotation': pose((0, base['Torso']), (0.7, [-46, 0, 0]), (1.2, [-50, 0, 0]), (1.6, [-36, 0, 0]), (2.2, [-10, 0, 0]))},
        'Head': {'rotation': pose((0, base['Head']), (0.7, [40, 0, 0]), (1.6, [30, 0, 0]), (2.2, [8, 0, 0]))},
        'Hip': {'position': pose((0, [0, -0.6, 0]), (0.7, [0, -2, 0]), (1.2, [0, -2.4, 0]), (2.2, Z))},
        'LeftLeg': {'rotation': pose((0, Z), (0.7, [24, 0, 4]), (1.2, [26, 0, 4]), (2.2, Z))},
        'RightLeg': {'rotation': pose((0, Z), (0.7, [-6, 0, -4]), (1.2, [-8, 0, -4]), (2.2, Z))}})
    shoulder = {k: {ch: [(round(2.2 - t, 4), v) for t, v in reversed(keys)] for ch, keys in chans.items()} for k, chans in set_down.items()}
    unpacked = {'cairn_pack': {'scale': hold([0.01, 0.01, 0.01], 1.0)}}  # while the chest stands in the room
    roar_c = merge(rest(*pack, L=2.6), roar(2.6, arms=(120, 50), lean_back=-6), {
        'Head': {'rotation': pose((0, base['Head']), (0.35, [0, 0, 0]), (0.6, [up + 30, 0, 0]), (2.1, [up + 26, 0, 0]), (2.6, base['Head']))}})
    stagger_c = merge(rest(*pack, L=2.0), reeling(base_lean=HUNCH - 14))
    return [
        A('idle', 3.6, True, idle),
        A('idle_shrug', 2.8, True, shrug),
        A('walk', 1.6, True, walk),
        A('run', 0.9, True, run),
        A('fist_slam', 1.6, False, slam),
        A('swipe_r', 1.2, False, swipe('R')),
        A('swipe_l', 1.2, False, swipe('L')),
        A('set_cairn', 2.2, 'hold', set_down),
        A('lift_cairn', 2.2, False, shoulder),
        A('unpacked', 1.0, True, merge(unpacked, {'Torso': {'rotation': hold([-10, 0, 0], 1.0)}, 'Head': {'rotation': hold([8, 0, 0], 1.0)}})),
        A('intro', 2.6, False, roar_c),
        A('hurt', 0.5, False, merge(rest(*pack, L=0.5), flinch())),
        A('stagger', 2.0, True, stagger_c),
        A('death', 2.4, 'hold', merge(fall(2.4, back=False), {           # face down; the chest tumbles off its back and lies beside it
            'cairn_pack': {'rotation': pose((0, Z), (1.0, Z), (1.6, [60, 0, 20]), (2.4, [DEATH_R, 0, 24])),
                           'position': pose((0, Z), (1.0, Z), (1.6, [0, 2, 4]), (2.4, DEATH_P))}})),
    ]


ANIMS = {'draugr_jarl': draugr_jarl, 'wraith_lord': wraith_lord, 'frost_volva': frost_volva, 'skull_herald': skull_herald,
         'herald_head': herald_head, 'cairnbearer': cairnbearer}

if __name__ == '__main__':
    import json
    import variant_models as V
    for k, f in ANIMS.items():
        v = V.MODELS[k]()
        names = {b['name'] for b in v.g['bones']}
        clips = f()
        bad = sorted({b for _, _, _, bones in clips for b in bones if b not in names})
        print(k, len(clips), 'clips', 'MISSING BONES %s' % bad if bad else 'bones ok')
