#!/usr/bin/env python3
"""The shared beast rig library: what tools/anjanath_anims.py proved, made general for every beast (docs/beasts/BEAST_PLAYBOOK.md, Phase 3).

A beast's generator (tools/<beast>_anims.py) describes its body once (a Beast: its legs, hips, chest, neck, head, jaw, tail, the draw scale)
and then writes its own clips with:

  gait(beast, name, ...)        a stepping loop for any number of legs: IK foot paths, planted, at an exact ground speed
  idle(beast, length, fn)       an idle scene: fn(c, t, v) keys what it wants over stand() (both/all feet planted, breathing)
  act(beast, length, beats)     a move or reaction from eased control beats, lag down every chain (BEAST_PLAYBOOK 5.2, ANIMATION_STYLE 10.1)
  mirror(beats)                 the other side's version of a move
  write(beast, anim_path, clips, keep='_src')   into the animation file, the source's clips kept beside ours once
  check(beast, clips)           the planted-foot check (ground speed, lowest point)

Conventions (ANIMATION_STYLE 6): GeckoLib negates X and Y rotations on load; all leg math runs in GeckoLib's own angles (radians), keys are
written as file degrees by deg(). On a model facing -Z: + file X pitches a front down (lowers the head, leans the body forward) and lifts a
tail; + file Y turns to its right. Leg kinds: 'ik' (a leg in the side plane: hip, knee, [hock], [foot]) and 'lateral' (a sprawled fore leg:
the shoulder swings the paw forward and back, the elbow lifts it outward, the hand keeps it flat).
"""
import json
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')
FPS = 30          # loops: keys a second (12 until 0.265: a 0.8 s walk had 10 keys a cycle and the limbs stepped 90 degrees between them)
FPS_ACT = 20      # one-shots: keys a second (they play at the move tempo)


def smooth(t):
    t = max(0.0, min(1.0, t))
    return t * t * (3 - 2 * t)


def rot(v, a):
    y, z = v
    return (y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a))


def add(a, b):
    return (a[0] + b[0], a[1] + b[1])


def sub(a, b):
    return (a[0] - b[0], a[1] - b[1])


def ang(v):
    return math.atan2(v[1], v[0])


def length(v):
    return math.hypot(v[0], v[1])


def wrap(a):
    while a > math.pi:
        a -= 2 * math.pi
    while a < -math.pi:
        a += 2 * math.pi
    return a


def deg(a):
    """GeckoLib angle (radians) to a file X (or Y) rotation."""
    return -math.degrees(a)


def ease_keys(beats, t):
    """Value at t of beats [(time, value), ...], smoothstep between them, held before the first and after the last."""
    if not beats:
        return 0.0
    if t <= beats[0][0]:
        return beats[0][1]
    for (t0, v0), (t1, v1) in zip(beats, beats[1:]):
        if t <= t1:
            return v0 + (v1 - v0) * smooth((t - t0) / max(1e-6, t1 - t0))
    return beats[-1][1]


def B(*pts):
    return sorted(pts, key=lambda p: p[0])


def wave(p, amp, lag=0.0, k=1.0):
    return amp * math.sin(2 * math.pi * (p * k - lag))


# ------------------------------------------------------------------------------------------------------------------------ the body

class Leg:
    """bones: hip first, the paw's bone last (2-4 bones). side 'l'/'r'; end 'hind'/'fore'; kind 'ik' or 'lateral'; bend 'fwd'/'back': which
    way its middle joint points (a theropod's and a cat's hind knee: 'fwd'; a cat's elbow: 'back')."""

    def __init__(self, name, bones, side, end='hind', kind='ik', bend='fwd', toes=()):
        self.name, self.bones, self.side, self.end, self.kind, self.bend, self.toes = name, list(bones), side, end, kind, bend, list(toes)


class Beast:
    def __init__(self, geo, draw, legs, hips, chest=None, neck=(), head=None, jaw=None, tail=(), facing=-1, ground=None, pelvis=None):
        g = json.load(open(geo))['minecraft:geometry'][0]
        self.bones = {b['name']: b for b in g['bones']}
        self.pelvis = pelvis   # a third spine piece (the hind legs and tail ride it): the spine arches, curls and bends (act: arch, bend, curl)
        self.draw = draw
        self.legs = legs
        self.hips, self.chest, self.neck, self.head, self.jaw, self.tail = hips, chest, list(neck), head, jaw, list(tail)
        self.facing = facing
        for leg in legs:
            self._contact(leg)
        self.ground = ground if ground is not None else min(self.rest_contact(l)[0] for l in legs)
        # GROID 0.269 (BASE_CLIPS.md): no default crouch. 0.268's 15% of the leg sank EVERY pose of every beast 3-7 px ("so close to the ground"). The
        # straight-leg singularity is handled in ik() instead (a leg reaches at most 98.5% of its length). A generator may still set its own.
        self.base_crouch = 0.0
        self.max_drop = 2.5    # px: the most a standing loop (gait, stand) lowers the body, bob included (beast_fidelity LOW fails past 3)
        self.thigh_limit = math.radians(75)   # a knee solution turning the thigh further than this from rest is not a leg (the 392-degree walk; the mod keeps Uragaan within 22)

    # -- the side plane
    def bind(self, n):
        r = self.bones[n].get('rotation') or [0, 0, 0]
        return -math.radians(r[0])

    def piv(self, n):
        p = self.bones[n]['pivot']
        return (p[1], p[2])

    def chain(self, n):
        out = []
        while n is not None:
            out.insert(0, n)
            n = self.bones[n].get('parent')
        return out

    def fk(self, upto, deltas):
        """World (y, z) of each bone's pivot from the root to `upto`, and each bone's cumulative angle.
        deltas: {bone: (rot, pos_y, pos_z)} in GeckoLib angles / pixels."""
        pos, acc = {}, {}
        joint, base, a = None, None, 0.0
        for n in self.chain(upto):
            p = self.piv(n)
            r, py, pz = deltas.get(n, (0.0, 0.0, 0.0))
            if joint is None:
                joint = (p[0] + py, p[1] + pz)
            else:
                joint = add(add(joint, rot(sub(p, base), a)), rot((py, pz), a))
            base = p
            a += self.bind(n) + r
            pos[n], acc[n] = joint, a
        return pos, acc

    def _contact(self, leg):
        """The paw's ground point: the lowest corner of the last bone's cubes (rest pose), kept in that bone's frame."""
        last = leg.bones[-1]
        low = None
        if any(c.get('rotation') and any(c['rotation']) for c in self.bones[last].get('cubes', [])):
            # a paw drawn from rotated cubes (Barioth's flat foot pads): turn every corner about its cube's pivot (verified against Blockbench's
            # own bounds) and take the middle of the sole: the lowest corners' z range
            pts = []
            for c in self.bones[last].get('cubes', []):
                o, sz = c['origin'], c['size']
                r = c.get('rotation') or [0, 0, 0]
                pv = c.get('pivot') or [0, 0, 0]
                M = _mul(_mul(_rz(-math.radians(r[2])), _ry(math.radians(r[1]))), _rx(-math.radians(r[0])))
                for dx in (0, 1):
                    for dy in (0, 1):
                        for dz in (0, 1):
                            q = (o[0] + dx * sz[0] - pv[0], o[1] + dy * sz[1] - pv[1], o[2] + dz * sz[2] - pv[2])
                            w = _apply(M, q)
                            pts.append((pv[1] + w[1], pv[2] + w[2]))
            y0 = min(p[0] for p in pts)
            zs = [p[1] for p in pts if p[0] < y0 + 0.8]
            low = (y0, (min(zs) + max(zs)) / 2)
        for c in ([] if low else self.bones[last].get('cubes', [])):
            o, s = c['origin'], c['size']
            for y in (o[1],):
                for z in (o[2], o[2] + s[2]):
                    if low is None or y < low[0] - 1e-6 or (abs(y - low[0]) < 1e-6 and z < low[1]):
                        low = (y, z)
            mid = (o[1], o[2] + s[2] * 0.5)
            if low is not None and abs(mid[0] - low[0]) < 1e-6:
                low = mid
        pos, acc = self.fk(last, {})
        leg.contact_local = rot(sub(low, pos[last]) if low else (-2.0, 0.0), -acc[last])

    def rest_contact(self, leg):
        return self.contact(leg, {})

    def contact(self, leg, deltas):
        pos, acc = self.fk(leg.bones[-1], deltas)
        return add(pos[leg.bones[-1]], rot(leg.contact_local, acc[leg.bones[-1]]))

    def limb(self, leg, carrier):
        """Where a leg hangs from now (its hip or shoulder, side plane), how far it reaches, its paw's rest offset from that joint, and how far
        the body above it has turned from rest (for a paw that leaves the ground and hangs under the body)."""
        if not hasattr(leg, '_limb'):
            rp, ra = self.fk(leg.bones[-1], {})
            pts = [rp[b] for b in leg.bones] + [self.rest_contact(leg)]
            reach = sum(length(sub(pts[i + 1], pts[i])) for i in range(len(pts) - 1))
            if leg.kind == 'fore3':   # its segments lie across the body: measure them in 3D
                P = [self.bones[b]['pivot'] for b in leg.bones]
                reach = sum(math.dist(P[i], P[i + 1]) for i in range(len(P) - 1)) + abs(P[-1][1] - self.ground) * 0.6
            parent = self.bones[leg.bones[0]].get('parent')
            leg._limb = (reach, sub(pts[-1], pts[0]), ra.get(parent, 0.0))
        reach, off, rest_parent = leg._limb
        pos, acc = self.fk(leg.bones[0], carrier)
        parent = self.bones[leg.bones[0]].get('parent')
        return pos[leg.bones[0]], reach, off, acc.get(parent, 0.0) - rest_parent

    # -- the leg solve
    def ik(self, leg, target, carrier, meta=0.0, rot3=None):
        """GROID 0.269: the solve, kept inside the joint limits. Where no knee solution keeps the thigh within `thigh_limit` (a short thigh on a long
        shin, Uragaan: lifting the foot 8 px swung the 7 px thigh past 115 degrees, then it flipped to the other side: the leg "spiralled"), the swing
        target is lowered toward the ground, then drawn toward the rest foot, until one does: the foot lifts less, the leg never whips round."""
        out = self._ik(leg, target, carrier, meta, rot3)
        if leg.kind in ('lateral', 'fore3') or getattr(leg, '_valid', True):
            return out
        g = self.ground
        rz = self.rest_contact(leg)[1]
        pk = getattr(leg, '_pk', None)
        pd = dict(getattr(leg, '_prevd', {}))   # the joints' last accepted angles: a failed attempt must not move them (the paw clamp flipped -100 -> +100)
        # the least change that is valid, found by bisection on one continuous path (s 0..1 lowers the foot to the ground, 1..2 draws it halfway
        # home): fixed steps (k 0.75/0.5/0.25) jumped the thigh 28 degrees in one frame as a foot crossed from one step to the next (Tetsucabra's run)
        def attempt(sv):
            leg._pk = pk
            leg._prevd = dict(pd)
            k = max(0.0, 1.0 - sv)
            t2 = (g + (target[0] - g) * k, target[1] if sv <= 1 else target[1] + (rz - target[1]) * 0.5 * (sv - 1))
            o = self._ik(leg, t2, carrier, meta * k, rot3)
            return o, getattr(leg, '_valid', True), (leg._pk, dict(leg._prevd))
        o, ok, st = attempt(2.0)
        if ok:
            lo, hi, best = 0.0, 2.0, (o, st)
            for _ in range(10):
                mid = (lo + hi) / 2
                o, ok, st = attempt(mid)
                if ok:
                    hi, best = mid, (o, st)
                else:
                    lo = mid
            leg._pk, leg._prevd = best[1][0], dict(best[1][1])
            leg._valid = True
            return best[0]
        leg._pk = pk   # nothing within the limits (a deep crouch, a rear-up): the plain solve, on the side it was on
        leg._prevd = dict(pd)
        return self._ik(leg, target, carrier, meta, rot3)

    def _ik(self, leg, target, carrier, meta=0.0, rot3=None):
        """Rotation deltas for the leg's bones placing its paw at `target` (world y, z), the body carried by `carrier` deltas; `meta` turns
        the last segment (hock and paw) from its rest angle: the heel up at push-off, folded in the swing. Returns {bone: rot}."""
        if leg.kind == 'lateral':
            return self._lateral(leg, target, carrier, rot3 or {})
        if leg.kind == 'fore3':
            return self._fore3(leg, target, carrier, rot3 or {}, meta)
        bs = leg.bones
        rest_pos, rest_acc = self.fk(bs[-1], {})
        pos, acc = self.fk(bs[0], carrier)
        parent = self.bones[bs[0]].get('parent')
        acc_parent = acc[parent] if parent in acc else 0.0
        rest_parent = rest_acc[parent] if parent in rest_acc else 0.0
        hip = pos[bs[0]]
        # the segments: hip -> next pivot -> ... -> the paw
        pts = [rest_pos[b] for b in bs] + [self.rest_contact(leg)]
        segs = [sub(pts[i + 1], pts[i]) for i in range(len(bs))]
        want = [None] * len(bs)
        # from the paw back: every segment past the second keeps its rest direction (+ meta on the last); the first two are the 2-link solve
        end = target
        for i in range(len(bs) - 1, 1, -1):
            a = ang(segs[i]) + (meta if i == len(bs) - 1 else 0.0)   # the paw stays as the ground has it, whatever the body does
            f = getattr(leg, '_free', 0.0)
            if f > 0 and i == len(bs) - 1:   # GROID 0.265: a paw LIFTED off the ground (a swipe, a kick) does not hold itself flat against the swinging limb (it spun 150 degrees):
                a = a + wrap((ang(segs[i]) + (acc_parent - rest_parent)) - a) * f   # it rides the body's own turn instead
            want[i] = a
            end = sub(end, (length(segs[i]) * math.cos(a), length(segs[i]) * math.sin(a)))
        if len(bs) == 1:
            return {}
        L1, L2 = length(segs[0]), length(segs[1])
        d = sub(end, hip)
        dist = max(abs(L1 - L2) + 0.3 * min(L1, L2), min(length(d), 0.985 * (L1 + L2)))   # GROID 0.265: a knee cannot fold flat; 0.269: nor lock straight (the singularity)
        a_ = (L1 ** 2 - L2 ** 2 + dist ** 2) / (2 * dist)
        h = math.sqrt(max(0.0, L1 ** 2 - a_ ** 2))
        u = (d[0] / max(1e-6, length(d)), d[1] / max(1e-6, length(d)))
        mid = add(hip, (u[0] * a_, u[1] * a_))
        perp = (-u[1], u[0])
        cands = [add(mid, (perp[0] * h * s, perp[1] * h * s)) for s in (1, -1)]
        # GROID 0.269: joint limits. With no limit the hysteresis below followed the knee round the hip during a swing: Uragaan's thigh turned 9 -> 392
        # degrees each stride. A solution whose thigh leaves +-thigh_limit of its rest (relative to its parent) is dropped, if the other one is not.
        th = lambda k: abs(wrap(ang(sub(k, hip)) - ang(segs[0]) - (acc_parent - rest_parent)))
        lim = getattr(self, 'thigh_limit', math.pi)
        if getattr(leg, '_pk', None) is None:   # a clip's first key: a side within the limits if there is one
            cands = [k for k in cands if th(k) <= lim] or cands
        if leg.bend == 'rest':   # the solution nearest its own rest knee, carried with the hip (a leg clearly bent at rest)
            rk = add(rest_pos[bs[1]], sub(hip, rest_pos[bs[0]]))
            knee = min(cands, key=lambda k: length(sub(k, rk)))
        else:
            knee = min(cands, key=lambda k: k[1] * (1 if leg.bend == 'fwd' else -1) * self.facing * -1)
        # GROID 0.265 (owner: the limbs spaz): near a straight leg the two knee solutions are close and the choice can flip from key to key (the shin through
        # -169 degrees and back in 0.06 s). Hysteresis: once a clip has started, the solution nearest the PREVIOUS knee (relative to the hip) wins.
        # GROID 0.269: but a knee bends ONE way. Passing through straight, "nearest the previous" carried it over to the other side (Arzuros: -86 -> +160,
        # each key small): the knee now keeps the side of the hip-ankle line it has in the rest pose; hysteresis only for a leg straight at rest.
        side = lambda k: (d[0] * (k[1] - hip[1]) - d[1] * (k[0] - hip[0]))
        rh, rk = rest_pos[bs[0]], rest_pos[bs[1]]
        re_ = rest_pos[bs[2]] if len(bs) > 2 else self.rest_contact(leg)
        cr = (re_[0] - rh[0]) * (rk[1] - rh[1]) - (re_[1] - rh[1]) * (rk[0] - rh[0])
        s0 = (1 if cr > 0 else -1) if abs(cr) > 0.05 * L1 * L2 else getattr(leg, '_side', None)
        pk = getattr(leg, '_pk', None)
        same = [k for k in cands if side(k) * (s0 or 0) > 0]
        if s0 is not None and same:
            knee = same[0]
        elif pk is not None:
            rel = lambda k: (k[0] - hip[0], k[1] - hip[1])
            knee = min(cands, key=lambda k: length(sub(rel(k), pk)))
        if s0 is None and abs(side(knee)) > 1e-6:
            leg._side = 1 if side(knee) > 0 else -1
        leg._valid = th(knee) <= lim   # the side it is on, past its limit: ik() lifts the foot less (never the other side: that was the flip)
        if not leg._valid:   # still past it: the thigh stops AT its limit on the side it is on, the shin reaches toward the target (no flip, ever)
            base = ang(segs[0]) + (acc_parent - rest_parent)
            dlt = max(-lim, min(lim, wrap(ang(sub(knee, hip)) - base)))
            knee = add(hip, (L1 * math.cos(base + dlt), L1 * math.sin(base + dlt)))
        leg._pk = (knee[0] - hip[0], knee[1] - hip[1])
        want[0] = ang(sub(knee, hip))
        want[1] = ang(sub(end, knee))
        # 0.269: the clamped thigh's shin aimed at the target bent the knee through straight to its OTHER side (Arzuros' fore leg in a hind limp:
        # -67 -> +160 over five keys): the knee's bend sign is the rest pose's (or the last valid solve's); past straight it stays straight
        kv, sv = sub(knee, hip), sub(end, knee)
        bend = kv[0] * sv[1] - kv[1] * sv[0]
        rb = segs[0][0] * segs[1][1] - segs[0][1] * segs[1][0]
        ref = (1 if rb > 0 else -1) if abs(rb) > 0.05 * L1 * L2 else getattr(leg, '_bend', None)
        if leg._valid and ref is None and abs(bend) > 0.05 * L1 * L2:
            leg._bend = 1 if bend > 0 else -1
        elif not leg._valid and ref is not None and bend * ref < 0:
            want[1] = want[0]
        # absolute angles to per-bone deltas (each bone turns its segment; its child inherits)
        out = {}
        prev_actual, prev_rest = acc_parent, rest_parent
        for i, b in enumerate(bs):
            rest_seg = ang(segs[i])
            # the bone's cumulative angle must turn its segment from rest_seg to want[i]
            d_acc = wrap(want[i] - rest_seg)
            acc_target = rest_acc[b] + d_acc
            own_rest = rest_acc[b] - prev_rest
            out[b] = wrap(acc_target - prev_actual - own_rest)
            if i == 0:   # GROID 0.269: the thigh never jumps past 100 degrees in one key either (a clamped thigh changed side: -75 -> +60)
                pt = getattr(leg, '_prevd', {}).get(b)
                if pt is not None and abs(wrap(out[b] - pt)) > math.radians(100):
                    out[b] = pt
                if not hasattr(leg, '_prevd'):
                    leg._prevd = {}
                leg._prevd[b] = out[b]
            if i >= 1:   # GROID 0.269: joint limits past the thigh: the knee 160, the paw 100 degrees from rest against its parent (a paw counter-spun a full
                lim_i = math.radians(100 if (i == len(bs) - 1 and i >= 2) else 160)   # turn under a clamped leg; a limp wound the knee 250). At a limit it stays
                prev = getattr(leg, '_prevd', {}).get(b)
                if abs(out[b]) > lim_i:   # on the side it was on (clamping to the nearer extreme flipped -100 <-> +100 between keys)
                    sgn = (1 if out[b] > 0 else -1) if prev is None else (1 if prev > 0 else -1)
                    out[b] = sgn * lim_i
                if prev is not None and abs(wrap(out[b] - prev)) > math.radians(100):   # a jump past 100 degrees in one key is a flip, not a move: it holds
                    out[b] = prev
                if prev is not None and abs(prev) > math.radians(90) and abs(out[b]) > math.radians(90) and out[b] * prev < 0:
                    out[b] = (1 if prev > 0 else -1) * lim_i   # through 180 from rest (the shin through the thigh, a paw through its shin): it stays at its limit
                if not hasattr(leg, '_prevd'):
                    leg._prevd = {}
                leg._prevd[b] = out[b]
            prev_actual, prev_rest = acc_target, rest_acc[b]
        return out

    # -- 3D, for limbs that do not work in the side plane (a sprawled fore leg)
    def bind3(self, n):
        r = self.bones[n].get('rotation') or [0, 0, 0]
        return (-math.radians(r[0]), -math.radians(r[1]), math.radians(r[2]))

    def fk3(self, upto, rots, carrier=None):
        """4x4 world matrices of the bones from the root to `upto` (GeckoLib's order: pivot, Z, Y, X, back), rots: {bone: (x, y, z)} GeckoLib
        angles added to the binds; carrier: the side-plane carrier deltas {bone: (pitch, pos_y, pos_z)}."""
        M = _ident()
        out = {}
        for n in self.chain(upto):
            p = self.bones[n]['pivot']
            bx, by, bz = self.bind3(n)
            dx, dy, dz = rots.get(n, (0.0, 0.0, 0.0))
            if carrier and n in carrier:
                cp, cy, cz = carrier[n]
                dx += cp
                M = _mul(M, _trans(0, cy, cz))
            M = _mul(M, _trans(p[0], p[1], p[2]))
            # GeckoLib (and Blockbench) mirror x on load, so in the geo's own frame a bone turns by (gx, -gy, -gz) of its GeckoLib angles
            # (measured in Blockbench: a file (10, 30, -50) on leftarm; 0.255, the 3D solves had y and z backwards before)
            M = _mul(M, _rz(-(bz + dz)))
            M = _mul(M, _ry(-(by + dy)))
            M = _mul(M, _rx(bx + dx))
            M = _mul(M, _trans(-p[0], -p[1], -p[2]))
            out[n] = M
        return out

    def _paw3(self, leg, rots, carrier):
        M = self.fk3(leg.bones[-1], rots, carrier)[leg.bones[-1]]
        if not hasattr(leg, 'paw3'):
            R = self.fk3(leg.bones[-1], {})[leg.bones[-1]]
            rc = self.rest_contact(leg)
            x = self.bones[leg.bones[-1]]['pivot'][0]
            for c in self.bones[leg.bones[-1]].get('cubes', []):   # the paw's x: its lowest cube's middle
                if abs(c['origin'][1] - rc[0]) < 1e-3:
                    x = c['origin'][0] + c['size'][0] / 2
            leg.paw3 = _apply(_inv_rigid(R), (x, rc[0], rc[1]))
        return _apply(M, leg.paw3)

    def _fore3(self, leg, target, carrier, rot3, meta=0.0):
        """A fore leg solved in 3D: five angles (shoulder: x spin, y swing, z tuck; elbow: x and z), a damped least-squares solve that puts
        the wrist where the paw must be (under the shoulder at leg.tuck px from the middle, moved by `target` (y, z) and leg.dx) while staying
        near leg.home (the stance it is drawn to hold: Nargacuga's elbows high and back, its blade along the forearm); the hand turned so the
        paw stays flat (rolled by `meta`)."""
        sh, el, hand = leg.bones[0], leg.bones[1], leg.bones[-1]
        sx = 1 if self.bones[sh]['pivot'][0] > 0 else -1
        rc = self.rest_contact(leg)
        wp = self.bones[hand]['pivot']
        want = (sx * (leg.tuck + getattr(leg, 'dx', 0.0)), leg.wrist_y + target[0] - rc[0], wp[2] + target[1] - rc[1] + leg.reach)
        home = [leg.home[0], leg.home[1] * sx, leg.home[2] * sx, leg.home[3], leg.home[4] * sx]

        def pose(v):
            rots = dict(rot3)
            rots[sh] = (v[0], v[1], v[2])
            rots[el] = (v[3], 0.0, v[4])
            return rots

        def res(v):
            M = self.fk3(el, pose(v), carrier)[el]
            w = _apply(M, wp)
            return [w[i] - want[i] for i in range(3)] + [leg.stiff * (v[k] - home[k]) for k in range(5)]

        v = list(getattr(leg, '_g5', None) or home)
        lam = 1.0
        r = res(v)
        cost = sum(x * x for x in r)
        for _ in range(40):
            J = []
            for k in range(5):
                h = list(v)
                h[k] += 1e-4
                rk = res(h)
                J.append([(rk[i] - r[i]) / 1e-4 for i in range(len(r))])
            # (J^T J + lam I) d = -J^T r
            A = [[sum(J[a][i] * J[b][i] for i in range(len(r))) + (lam if a == b else 0.0) for b in range(5)] for a in range(5)]
            g = [-sum(J[a][i] * r[i] for i in range(len(r))) for a in range(5)]
            d = _solve_n(A, g)
            if d is None:
                break
            nv = [v[k] + max(-0.4, min(0.4, d[k])) for k in range(5)]
            # 0.269: joint bounds around its home stance. Unbounded, the solve wound the elbow round when the body flipped (Zinogre's flip_slam:
            # -180 -> -282 -> -142 in 0.2 s) and swung the shoulder 126 degrees sideways
            nv = [min(home[k] + FORE3_BOUND[k], max(home[k] - FORE3_BOUND[k], nv[k])) for k in range(5)]
            if abs(home[3]) > 0.1:   # an elbow drawn bent folds ONE way: 40 degrees past straight the other way at most (Zinogre's thunder_storm: -139 -> +89)
                f = 1 if home[3] > 0 else -1
                nv[3] = f * max(f * nv[3], -math.radians(40))
            nr = res(nv)
            nc = sum(x * x for x in nr)
            if nc < cost:
                v, r, cost, lam = nv, nr, nc, max(1e-4, lam * 0.4)
                if sum(abs(x) for x in r[:3]) < 0.05:
                    break
            else:
                lam *= 4
        pv = getattr(leg, '_g5', None)
        if pv is not None and max(abs(v[k] - pv[k]) for k in range(5)) > math.radians(100):   # a jump past 100 degrees in one key is a flip: it holds
            v = list(pv)
        leg._g5 = tuple(v)
        Mel = self.fk3(el, pose(v), carrier)[el]
        R = [[Mel[i][j] for j in range(3)] for i in range(3)]
        Rt = [[R[j][i] for j in range(3)] for i in range(3)]
        # a long fore paw: rolled toes-up while it is off the ground (the hind feet's toe-down swing would dig its toes in), flat on it
        D = [row[:3] for row in _rx(-0.6 * meta if target[0] > self.ground + 0.5 else 0.0)[:3]]
        L = _cap_turn([[sum(Rt[i][k] * D[k][j] for k in range(3)) for j in range(3)] for i in range(3)], math.radians(100))
        # 0.271: the cap is sticky. Past upside down the capped paw jumped to the other side of its limit (+100 -> -100) and the continuous Euler
        # pick turned that into a 300-degree roll of the hand (Nargacuga's flip_slam). A capped pose more than 60 degrees from the last one holds it.
        pL = getattr(leg, '_hl', None)
        if pL is not None:
            tr = sum(L[i][k] * pL[i][k] for i in range(3) for k in range(3))   # trace(L pL^T)
            if math.degrees(math.acos(max(-1.0, min(1.0, (tr - 1) / 2)))) > 60:
                L = pL
        leg._hl = L
        hx, hy, hz = _euler_zyx(L, getattr(leg, '_gh', (0.0, 0.0, 0.0)))
        leg._gh = (hx, hy, hz)
        hy, hz = -hy, -hz   # the matrix's angles to GeckoLib's (see fk3)
        leg.err = sum(abs(x) for x in r[:3])
        return {sh: v[0], sh + ':y': v[1], sh + ':z': v[2], el: v[3], el + ':z': v[4], hand: hx, hand + ':y': hy, hand + ':hz': hz}

    def _lateral(self, leg, target, carrier, rot3):
        """A sprawled fore leg: the shoulder's pitch (about x) and the elbow's splay (about z) solved together in 3D so its paw lands on
        `target` (y, z) at its own x; the hand turned back so the paw stays flat."""
        sh, el, hand = leg.bones[0], leg.bones[1], leg.bones[-1]
        side = 1 if leg.side == 'l' else -1
        x = [getattr(leg, '_guess', (0.0, 0.0))[0], getattr(leg, '_guess', (0.0, 0.0))[1]]
        carried = carrier.get(self.hips, (0.0,))[0] if carrier else 0.0

        def f(v):
            rots = dict(rot3)
            rots.update({sh: (v[0], 0.0, 0.0), el: (0.0, 0.0, v[1]), hand: (-(v[0] + carried), 0.0, -v[1])})
            p = self._paw3(leg, rots, carrier)
            return (p[1] - target[0], p[2] - target[1])
        for _ in range(12):
            r = f(x)
            if abs(r[0]) + abs(r[1]) < 0.02:
                break
            h = 1e-4
            j00 = (f([x[0] + h, x[1]])[0] - r[0]) / h
            j01 = (f([x[0], x[1] + h])[0] - r[0]) / h
            j10 = (f([x[0] + h, x[1]])[1] - r[1]) / h
            j11 = (f([x[0], x[1] + h])[1] - r[1]) / h
            det = j00 * j11 - j01 * j10
            if abs(det) < 1e-9:
                break
            x[0] -= (j11 * r[0] - j01 * r[1]) / det
            x[1] -= (-j10 * r[0] + j00 * r[1]) / det
            x[0] = max(-1.4, min(1.4, x[0]))
            x[1] = max(-1.5, min(1.5, x[1]))
        leg._guess = tuple(x)
        return {sh: x[0], el + ':z': x[1], hand: -(x[0] + carried), hand + ':hz': -x[1]}


def _solve_n(A, b):
    """A x = b (Gaussian elimination with pivoting), or None."""
    n = len(b)
    M = [list(A[i]) + [b[i]] for i in range(n)]
    for c in range(n):
        p = max(range(c, n), key=lambda i: abs(M[i][c]))
        if abs(M[p][c]) < 1e-12:
            return None
        M[c], M[p] = M[p], M[c]
        for i in range(n):
            if i != c:
                f = M[i][c] / M[c][c]
                for j in range(c, n + 1):
                    M[i][j] -= f * M[c][j]
    return [M[i][n] / M[i][i] for i in range(n)]


def _solve3(J, r):
    """J d = r for a 3x3 J (Cramer), or None."""
    def det(M):
        return (M[0][0] * (M[1][1] * M[2][2] - M[1][2] * M[2][1]) - M[0][1] * (M[1][0] * M[2][2] - M[1][2] * M[2][0])
                + M[0][2] * (M[1][0] * M[2][1] - M[1][1] * M[2][0]))
    D = det(J)
    if abs(D) < 1e-9:
        return None
    out = []
    for c in range(3):
        M = [row[:] for row in J]
        for i in range(3):
            M[i][c] = r[i]
        out.append(det(M) / D)
    return out


def _ident():
    return [[1.0 if i == j else 0.0 for j in range(4)] for i in range(4)]


def _mul(A, Bm):
    return [[sum(A[i][k] * Bm[k][j] for k in range(4)) for j in range(4)] for i in range(4)]


def _trans(x, y, z):
    M = _ident()
    M[0][3], M[1][3], M[2][3] = x, y, z
    return M


def _rx(a):
    c, s = math.cos(a), math.sin(a)
    return [[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]]


def _ry(a):
    c, s = math.cos(a), math.sin(a)
    return [[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]]


def _rz(a):
    c, s = math.cos(a), math.sin(a)
    return [[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]]


def _apply(M, p):
    return tuple(M[i][0] * p[0] + M[i][1] * p[1] + M[i][2] * p[2] + M[i][3] for i in range(3))


def _inv_rigid(M):
    R = [[M[j][i] for j in range(3)] for i in range(3)]
    t = [M[i][3] for i in range(3)]
    tt = [-sum(R[i][k] * t[k] for k in range(3)) for i in range(3)]
    return [R[0] + [tt[0]], R[1] + [tt[1]], R[2] + [tt[2]], [0, 0, 0, 1]]


# ------------------------------------------------------------------------------------------------------------------------ clips

class Clip:
    def __init__(self, length, loop=True):
        self.length, self.loop, self.bones = length, loop, {}

    def key(self, bone, ch, t, v):
        self.bones.setdefault(bone, {}).setdefault(ch, {})['%.4f' % t] = [round(x, 3) for x in v]

    def add(self, bone, ch, t, axis, val):
        """Adds to one axis of a key (creating it at 0)."""
        k = self.bones.setdefault(bone, {}).setdefault(ch, {}).setdefault('%.4f' % t, [0.0, 0.0, 0.0])
        k[axis] = round(k[axis] + val, 3)

    def unwrap(self):
        """Rotation keys continuous in time: an IK solve returns an angle in (-180, 180], so a limb passing 180 degrees jumped from -155 to 169 between two
        keys and GeckoLib turned it 324 degrees the long way round (owner, 2026-11-15: the limbs spaz). Every axis of every rotation channel is shifted by
        whole turns so no step between keys exceeds 180 degrees (our clips are dense: an intended spin is many small steps)."""
        for chs in self.bones.values():
            rot = chs.get('rotation')
            if not isinstance(rot, dict) or not all(_isnum(t) and isinstance(v, list) for t, v in rot.items()):
                continue   # a channel copied from the source (a constant {'vector': ...}, Molang): left as it is
            ts = sorted(rot, key=float)
            for a in range(3):
                off = 0.0
                prev = None
                for t in ts:
                    v = rot[t][a] + off
                    if prev is not None:
                        d = v - prev
                        if abs(d) > 180:
                            shift = -360.0 * round(d / 360.0)
                            v += shift
                            off += shift
                    rot[t][a] = round(v, 3)
                    prev = v

    LIMB_KEYS = ('arm', 'leg', 'hand', 'foot', 'toe', 'wing', 'finger', 'claw')

    def limit_limbs(self, rate=1400.0):
        """A limb bone never turns faster than `rate` degrees a second between two keys (0.265): what an IK branch flip leaves (a shin through 170 degrees in one key) becomes a quick
        swing over a few keys instead of a whip. Forward pass per channel; real swings (a walk's thigh turns ~300 degrees a second, a blow's snap ~1,200) are untouched."""
        for bone, chs in self.bones.items():
            if not any(k in bone.lower() for k in self.LIMB_KEYS) or bone.startswith('specialfx'):
                continue
            rot = chs.get('rotation')
            if not isinstance(rot, dict) or not all(_isnum(t) and isinstance(v, list) for t, v in rot.items()):
                continue
            ts = sorted(rot, key=float)
            for a in range(3):
                for i in range(1, len(ts)):
                    dt = max(1e-3, float(ts[i]) - float(ts[i - 1]))
                    lim = rate * dt
                    d = (rot[ts[i]][a] - rot[ts[i - 1]][a] + 180.0) % 360.0 - 180.0   # 0.269: the SHORTEST way to the target (it is the same pose a turn
                    rot[ts[i]][a] = round(rot[ts[i - 1]][a] + max(-lim, min(lim, d)), 3)   # away): chasing the raw number wound a full revolution (BASE_CLIPS.md)

    def json(self):
        return {'loop': True if self.loop else False, 'animation_length': round(self.length, 4),
                'bones': {b: {ch: (_sorted_keys(keys) if isinstance(keys, dict) else keys) for ch, keys in chs.items()} for b, chs in self.bones.items()}}


def _sorted_keys(keys):
    """Keyframes in time order; a channel copied from a source clip that is not keyed by time (a constant {'vector': ...}) as it is."""
    try:
        return dict(sorted(keys.items(), key=lambda kv: float(kv[0])))
    except ValueError:
        return keys


def key_leg(beast, c, leg, t, d):
    for b, r in d.items():
        if b.endswith(':z'):
            c.add(b[:-2], 'rotation', t, 2, math.degrees(r))
        elif b.endswith(':hz'):
            c.add(b[:-3], 'rotation', t, 2, math.degrees(r))
        elif b.endswith(':y'):
            c.add(b[:-2], 'rotation', t, 1, -math.degrees(r))
        else:
            c.add(b, 'rotation', t, 0, deg(r))


def rot3_of(beast, hips=(0, 0, 0), chest=(0, 0, 0), pelvis=(0, 0, 0)):
    """The hips' yaw and roll, the chest's pitch, yaw and roll, the pelvis' yaw and roll (file degrees) as GeckoLib angles, for the 3D
    limb solve (the pitches of the hips and pelvis travel in the carrier)."""
    out = {beast.hips: (0.0, -math.radians(hips[1]), math.radians(hips[2]))}
    if beast.pelvis:
        out[beast.pelvis] = (0.0, -math.radians(pelvis[1]), math.radians(pelvis[2]))
    if beast.chest:
        out[beast.chest] = (-math.radians(chest[0]), -math.radians(chest[1]), math.radians(chest[2]))
    return out


def carrier_of(beast, hb, hz=0.0, lean=0.0, pelvis=0.0):
    """The deltas that carry the legs: the hips moved (bob, shift) and pitched (lean, GeckoLib angle); the pelvis pitched (GeckoLib)."""
    out = {beast.hips: (lean, hb, hz)}
    if beast.pelvis:
        out[beast.pelvis] = (pelvis, 0.0, 0.0)
    return out


# ---- the foot path (ANIMATION_STYLE 5.1)

def foot_path(beast, leg, p, stride, duty, lift, back=False):
    """Its paw at phase p: (y, z) and the last segment's turn. Stance: on the ground, sliding back at an even speed (forward when back),
    the heel rolling up over the toes in its last fifth. Swing: up and forward on an eased arc, folded, set down a little ahead."""
    r = beast.rest_contact(leg)
    z0, sign = r[1], (-1 if back else 1)
    if p < duty:
        s = p / duty
        z = z0 - sign * stride / 2 + sign * stride * s
        roll = smooth((s - 0.8) / 0.2) if not back else 0.0
        # GROID 0.269: the heel rolls up OVER THE TOES: the ankle rises by the paw's length x sin(roll), or the roll (about the ankle) pushed the toes
        # 3-4 px into the ground at every push-off
        seg = sub(beast.rest_contact(leg), beast.piv(leg.bones[-1])) if leg.bones else (0.0, 0.0)
        return (beast.ground + length(seg) * math.sin(0.45 * roll), z), -0.45 * roll
    s = (p - duty) / (1 - duty)
    e = smooth(s)
    z = z0 + sign * stride / 2 - sign * stride * e
    # 0.269: the swing STARTS where the stance ended (heel up, ankle raised) and lets it go over its first third: it began flat on the ground, so
    # every lift-off snapped the thigh 25 degrees back in one key (Tetsucabra's walk; beast_fidelity SNAP)
    seg = sub(beast.rest_contact(leg), beast.piv(leg.bones[-1])) if leg.bones else (0.0, 0.0)
    fade = 0.0 if back else 1.0 - smooth(min(1.0, s / 0.35))
    y = beast.ground + lift * math.sin(math.pi * min(1.0, s * 1.12)) + 1.0 * math.sin(math.pi * s) + length(seg) * math.sin(0.45) * fade
    return (y, z), -0.5 * math.sin(math.pi * s) - 0.45 * fade


def speed(beast, length, stride, duty):
    return stride / 16.0 * beast.draw / (duty * length)


def stride_for(beast, bps, length, duty):
    return bps * duty * length * 16.0 / beast.draw


def leg_reach(beast):
    """The shortest leg's own length in px (its segments summed): what a stride and a lift are judged against."""
    best = None
    for leg in beast.legs:
        try:
            seg = [beast.piv(b) for b in leg.bones]
            if len(seg) == 2:   # 0.269: a thigh and shin only (the boars): the shin's own length runs to the hoof, or the leg measured 5 px of 16
                seg.append(beast.rest_contact(leg))
            r = sum(math.hypot(seg[i + 1][0] - seg[i][0], seg[i + 1][1] - seg[i][1]) for i in range(len(seg) - 1))
        except Exception:
            continue
        if r > 1:
            best = r if best is None else min(best, r)
    return best or 16.0


def _fit(beast, length, bps, duty, lift):
    """GROID 0.268: a gait fitted to the legs it is written for (BEAST_PLAYBOOK: the limb spaz). A stance that slides the foot further back than the leg can reach makes the solver swing
    the thigh through 150 degrees and flip the knee, and a lift over ~45% of a leg folds it flat: the cycle is shortened so the stance travel is at most 1.25 x the leg's length (px) and
    the lift capped at 45% of it. Every generator gets this for free; `beast.autofit = False` turns it off."""
    import sys as _s
    if not getattr(beast, 'autofit', True) or bps < 0.3:
        return length, lift
    reach = leg_reach(beast)
    maxlen = 1.25 * reach * beast.draw / (16.0 * bps * duty)
    new_len, new_lift = min(length, maxlen), min(lift, 0.45 * reach)
    if new_len < length - 1e-3 or new_lift < lift - 1e-3:
        _s.stderr.write('fit gait: cycle %.2f -> %.2f s, lift %.0f -> %.0f px (leg %.0f px, %.1f b/s)\n' % (length, new_len, lift, new_lift, reach, bps))
    return new_len, new_lift


def gait(beast, length, bps, duty, lift, offsets, *, back=False, drop=0.0, lean=0.0, bob=1.4, roll=4.0, head_low=0.0, tail_amp=5.0,
         tail_lift=0.0, flex=0.0, jaw=0.0, limp=None, extra=None, fore_duty=1.0, spine=0.0):
    """A stepping loop. offsets: {leg name: phase} (a lateral walk: LH 0, LF .25, RH .5, RF .75; a trot: LH+RF 0, RH+LF .5; a gallop: rotary).
    flex: the spine's flex at a gallop (chest and hips pitching against each other, degrees). limp: a leg's name: it spares it."""
    length, lift = _fit(beast, length, bps, duty, lift)
    c = Clip(length)
    for _lg in beast.legs:
        _lg._pk = None
        _lg._prevd = {}
        _lg._side = None   # the knee choice starts fresh each clip (hysteresis inside it)
        _lg._bend = None
        _lg._g5 = None   # 0.269: the fore3 solve starts from home each clip (its jump hold must not hold the last clip)
        _lg._hl = None
        _lg._free = 0.0
    stride = stride_for(beast, bps, length, duty)
    n = max(24, int(round(length * FPS)))   # at least 24 keys a cycle: a fast gait's short stance must fall on keys (a 0.36 s sprint had 4)
    for i in range(n + 1):
        t = length * i / n
        p = t / length
        dmax = getattr(beast, 'max_drop', 99.0)   # GROID 0.269: a gait never sinks the body past max_drop on average (drop + half the bob)
        drop_e = min(drop, max(0.0, dmax - bob * 0.5))
        hb = -drop_e - bob * (0.5 + 0.5 * math.cos(4 * math.pi * p))
        if limp:
            ph = (p + offsets[limp]) % 1.0
            hb -= 2.0 * (1.0 if ph >= duty - 0.14 else 0.0)
        pitch = lean + 1.0 * math.cos(4 * math.pi * p) + flex * math.sin(2 * math.pi * p)
        lean_rad = -math.radians(pitch)
        carrier = carrier_of(beast, hb, 0.0, lean_rad)
        hips3 = (0.0, wave(p, 2.0, 0.25), 0.0 if beast.chest else wave(p, roll))
        chest3 = (-flex * 1.6 * math.sin(2 * math.pi * p), wave(p, -1.5 - spine, 0.25), wave(p, roll)) if beast.chest else (0, 0, 0)
        pel3 = (flex * 1.2 * math.sin(2 * math.pi * p), wave(p, spine, 0.25), wave(p, -roll * 0.6)) if beast.pelvis else (0, 0, 0)
        carrier = carrier_of(beast, hb, 0.0, lean_rad, -math.radians(pel3[0]))
        r3 = rot3_of(beast, hips3, chest3, pel3)
        for leg in beast.legs:
            leg.dx = 0.0
            ph = (p + offsets.get(leg.name, 0.0)) % 1.0
            d_i, lift_i = duty * (fore_duty if leg.end == 'fore' else 1.0), lift   # fore_duty: a bounder's fore feet touch down for less
            if limp == leg.name:
                d_i, lift_i = duty - 0.14, lift * 0.55
            elif limp:
                d_i = min(0.9, duty + 0.05)
            target, meta = foot_path(beast, leg, ph, bps * d_i * length * 16.0 / beast.draw, d_i, lift_i, back)
            key_leg(beast, c, leg, t, beast.ik(leg, target, carrier, meta, r3))
            curl = 18 * math.sin(math.pi * (ph - d_i) / (1 - d_i)) if ph >= d_i else 0.0
            for toe in leg.toes:
                c.add(toe, 'rotation', t, 0, -curl)
        c.key(beast.hips, 'position', t, [0, hb, 0])
        c.add(beast.hips, 'rotation', t, 0, pitch)
        c.add(beast.hips, 'rotation', t, 1, wave(p, 2.0, 0.25))
        if beast.chest:
            c.add(beast.chest, 'rotation', t, 0, -flex * 1.6 * math.sin(2 * math.pi * p))   # the chest pitching against the hips
            c.add(beast.chest, 'rotation', t, 1, chest3[1])
            c.add(beast.chest, 'rotation', t, 2, wave(p, roll))
        if beast.pelvis:   # the pelvis against the chest: the spine's S as it walks, its flex and extension as it bounds
            for ax in range(3):
                c.add(beast.pelvis, 'rotation', t, ax, pel3[ax])
        else:
            c.add(beast.hips, 'rotation', t, 2, wave(p, roll))
        jerk = 0.0
        if limp:
            ph = (p + offsets[limp]) % 1.0
            jerk = -9 * max(0.0, math.sin(math.pi * min(1.0, ph / max(0.05, duty - 0.14)))) ** 3 if ph < duty - 0.14 else 0.0
        # the neck rides it out, the head steady
        steady = -(pitch - lean) * 0.6 - (flex * -1.6 * math.sin(2 * math.pi * p) if beast.chest else 0.0) * 0.6
        for k, b in enumerate(beast.neck):
            c.add(b, 'rotation', t, 0, (steady + head_low + jerk) * (1.0 if k == 0 else 0.5) - 0.8 * math.cos(4 * math.pi * p - 0.6 * (k + 1)) * (k > 0))
            c.add(b, 'rotation', t, 2, wave(p, -roll * 0.5 / (k + 1), 0.05 * (k + 1)))
        if beast.head:
            c.add(beast.head, 'rotation', t, 0, head_low * 0.3 - 1.0 * math.cos(4 * math.pi * p - 1.0))
        if beast.jaw and jaw:
            c.add(beast.jaw, 'rotation', t, 0, jaw * (0.6 + 0.4 * math.sin(4 * math.pi * p)))
        for k, b in enumerate(beast.tail):
            a = 1.0 + 0.25 * k
            c.add(b, 'rotation', t, 0, (tail_lift if k == 0 else tail_lift * 0.3) + 0.8 * a * math.cos(4 * math.pi * p - 0.5 * k))
            c.add(b, 'rotation', t, 1, wave(p, tail_amp * a / 2, 0.08 * k + 0.1))
        if extra:
            extra(c, t, p)
    return c


# ---- idles (ANIMATION_STYLE 5.8)

def stand(beast, c, t, crouch=0.0, shift=0.0, breathe=1.0, rate=1.0, lean=0.0, feet=None, arch=0.0, bend=0.0):
    """All paws planted at rest (or at feet[name] offsets (dy, dz) or (dy, dz, dx)); the hips lowered and shifted (shift: -1 its left legs ..
    1 its right); the spine arched (+ up) and bent (+ to its right) where it has a pelvis; breathing (the ribs swell: the back rises).
    Returns the breath (-1..1)."""
    br = math.sin(2 * math.pi * rate * t / 3.2)
    hb = -min(crouch, getattr(beast, 'max_drop', 99.0)) - getattr(beast, 'base_crouch', 0.0) + 0.5 * br * breathe   # GROID 0.269: idles stand tall (max_drop)
    a = arch + (0.8 * br * breathe if beast.pelvis else 0.0)
    chest3 = (1.2 * br * breathe + (a if beast.pelvis else 0.0), bend if beast.pelvis else 0.0, 0.0)
    pel3 = (-a, -bend, 0.0) if beast.pelvis else (0, 0, 0)
    for leg in beast.legs:
        r = beast.rest_contact(leg)
        off = (feet or {}).get(leg.name, (0.0, 0.0))
        leg.dx = off[2] if len(off) > 2 else 0.0
        load = (1 if leg.side == 'r' else -1) * shift
        tgt = (r[0] + off[0], r[1] + off[1])
        key_leg(beast, c, leg, t, beast.ik(leg, tgt, carrier_of(beast, hb - 1.2 * load, 0.0, -math.radians(lean), -math.radians(pel3[0])), -0.05 * load,
                                           rot3_of(beast, (0, 0, 2.0 * shift), chest3, (0, pel3[1], 0))))
    c.key(beast.hips, 'position', t, [0, hb, 0])
    c.add(beast.hips, 'rotation', t, 0, lean)
    c.add(beast.hips, 'rotation', t, 2, 2.0 * shift)
    if beast.chest:
        c.add(beast.chest, 'rotation', t, 0, chest3[0])
        c.add(beast.chest, 'rotation', t, 1, chest3[1])
    if beast.pelvis:
        c.add(beast.pelvis, 'rotation', t, 0, pel3[0])
        c.add(beast.pelvis, 'rotation', t, 1, pel3[1])
    return br


def look(beast, c, t, yaw, pitch, roll=0.0):
    """The head turned through the neck: yaw (+ its right), pitch (+ up), shared base to tip."""
    chain = beast.neck + ([beast.head] if beast.head else [])
    share = [i + 1 for i in range(len(chain))]
    tot = sum(share)
    for b, k in zip(chain, share):
        c.add(b, 'rotation', t, 0, -pitch * k / tot)
        c.add(b, 'rotation', t, 1, yaw * k / tot)
        c.add(b, 'rotation', t, 2, roll * k / tot)


def tail_sway(beast, c, t, amp=4.0, rate=0.18, lift=0.0, lag=0.12):
    for i, b in enumerate(beast.tail):
        a = 1.0 + 0.2 * i
        c.add(b, 'rotation', t, 0, lift * (1 if i == 0 else 0.25) + 1.2 * math.sin(2 * math.pi * 0.11 * t - i * 0.4))
        c.add(b, 'rotation', t, 1, amp * a * math.sin(2 * math.pi * rate * t - i * lag * 2 * math.pi))


def idle(beast, length, fn):
    c = Clip(length)
    for _lg in beast.legs:
        _lg._pk = None
        _lg._prevd = {}
        _lg._side = None   # the knee choice starts fresh each clip (hysteresis inside it)
        _lg._bend = None
        _lg._g5 = None   # 0.269: the fore3 solve starts from home each clip (its jump hold must not hold the last clip)
        _lg._hl = None
    n = max(2, int(round(length * FPS)))
    for i in range(n + 1):
        t = length * i / n
        fn(c, t, t / length)
    return c


# ---- actions (BEAST_PLAYBOOK 5.2)

LAG_NECK, LAG_TAIL = 0.035, 0.055


def act(beast, length, beats, loop=False, extra=None):
    """A move or reaction from beats {control: [(t, v), ...]}. Controls: crouch hipz shift lean twist roll chest neck yaw head hroll jaw
    tail tailp; per leg '<leg>_y' '<leg>_z' (paw offset px) '<leg>_r' (heel/hand roll, deg) '<leg>_j0' '<leg>_j1'.. (extra bend, deg);
    'b:<bone>:x|y|z' (any bone, degrees) and 'p:<bone>:x|y|z' (any bone's position, px); 'rootroll' 'rootpitch' 'rootx' 'rooty'."""
    c = Clip(length, loop=loop)
    for _lg in beast.legs:
        _lg._pk = None
        _lg._prevd = {}
        _lg._side = None   # the knee choice starts fresh each clip (hysteresis inside it)
        _lg._bend = None
        _lg._g5 = None   # 0.269: the fore3 solve starts from home each clip (its jump hold must not hold the last clip)
        _lg._hl = None

    def v(name, t):
        return ease_keys(beats.get(name, ()), t)

    n = max(2, int(round(length * FPS_ACT)))
    root = beast.chain(beast.hips)[0]
    crouch_cap = getattr(beast, 'act_crouch', 0.3) * leg_reach(beast)   # GROID 0.269: an action never sinks the body past 30% of the leg (Uragaan's
    # stomp asked 18 px of a 24 px leg: the knee inverted through 200 degrees; and low bodies were the owner's first complaint)
    anchors = {}
    for i in range(n + 1):
        t = length * i / n
        hb, hz, shift, lean = -min(v('crouch', t), crouch_cap) - getattr(beast, 'base_crouch', 0.0), v('hipz', t), v('shift', t), v('lean', t)   # base_crouch (px): legs never fully straight, off the IK singularity
        arch, bend, curl = v('arch', t), v('bend', t), v('curl', t)   # the spine (a pelvis): + arched up, + bent to its right, + curled to its right
        if beast.pelvis:   # a twist or a roll goes through the whole spine, not the trunk as one block
            bend += 0.6 * v('twist', t)
            curl += 0.4 * v('roll', t)
        chest3 = (v('chest', t) + arch, v('twist', t) * 0.6 + bend, v('roll', t) * 0.5 + curl)
        pel3 = (-arch + v('pelvis', t), -bend, -curl)
        # the root first (the whole body: leaps, rear-ups, flips, lunges): the legs are solved against it, planted in the world
        rooted = any(k in beats for k in ('rootroll', 'rootpitch', 'rootx', 'rooty', 'rootz', 'rootyaw', 'rear'))
        rear = v('rear', t)
        py, pz = v('rooty', t), v('rootz', t)
        if rear:   # 'rear' (degrees, + up): the whole body pitched up about its hind feet
            hind = [l for l in beast.legs if l.end == 'hind'] or beast.legs
            hp = beast.rest_contact(hind[0])
            piv = beast.piv(root)
            a = math.radians(rear)
            d = sub(hp, piv)
            rd = rot(d, a)
            py += d[0] - rd[0]
            pz += d[1] - rd[1]
        rpitch = v('rootpitch', t) - rear
        if rooted:
            c.key(root, 'rotation', t, [rpitch, v('rootyaw', t), v('rootroll', t)])
            c.key(root, 'position', t, [v('rootx', t), py, pz])
        if 'vis' in beats:   # seen (1) or gone (0): Lucent's fades, the Wild Assault's shadow passes
            s_ = max(0.0, min(1.0, v('vis', t)))
            c.key(root, 'scale', t, [s_, s_, s_])
        root_car = (-math.radians(rpitch), py, pz) if rooted and abs(v('rootroll', t)) < 45 else None
        for leg in beast.legs:
            r = beast.rest_contact(leg)
            leg.dx = v(leg.name + '_x', t)   # (fore3 legs) the paw out (+) or in (-) from its tucked place
            load = (1 if leg.side == 'r' else -1) * shift
            r3 = rot3_of(beast, (0, v('twist', t) * (0.4 if beast.chest else 1.0), v('roll', t) * (0.5 if beast.chest else 1.0) + 2.0 * shift),
                         chest3, (0, pel3[1], pel3[2]))
            car = carrier_of(beast, hb - 1.2 * load, hz, -math.radians(lean), -math.radians(pel3[0]))
            if root_car:
                car[root] = root_car
            # planted in the world: the paw keeps its ground spot while the body moves over it, the leg pushing; past its reach it leaves the
            # ground and hangs folded under the body (tucked) until it can reach down again, planting where it comes down
            hip, reach, off, turn = beast.limb(leg, car)
            az = anchors.setdefault(leg.name, r[1])
            ground = (r[0], az)
            dist = math.hypot(ground[0] - hip[0], ground[1] - hip[1])
            air = smooth((dist - 0.9 * reach) / (0.22 * reach)) if root_car else 0.0
            # 'plant' (0..1; on a beast with plant_auto, 1 for the fore legs while the root is near the ground): the paw never leaves the ground
            # for being outrun or out-reached: it slides along the ground after the body (a skid, a spin, a lunge) and reaches straight down
            # when the chest rises (a rear-up, a sit). Without it the paw tucked up under the chest (owner, 2026-11-15, Zinogre's g_trip,
            # g_break_tail_tip: "the front legs up too high")
            if 'plant' in beats:
                plant = v('plant', t)
            elif getattr(beast, 'plant_auto', False) and leg.end == 'fore':
                plant = 1.0 - smooth((v('rooty', t) - 6.0) / 12.0)
            else:
                plant = 0.0
            if plant > 0:
                air *= 1.0 - plant
                lim = 0.92 * reach
                if dist > lim:
                    dy = ground[0] - hip[0]
                    sgn = 1.0 if ground[1] >= hip[1] else -1.0
                    nz = hip[1] + sgn * math.sqrt(max(0.0, lim * lim - dy * dy))
                    az = az + (nz - az) * plant
                    anchors[leg.name] = az
                    ground = (r[0], az)
            hang = add(hip, rot((off[0] * 0.62 + 6.0, off[1] * 0.75), turn))
            if air > 0.6:
                anchors[leg.name] = hip[1] + off[1]
            base = (max(ground[0], ground[0] + (hang[0] - ground[0]) * air), ground[1] + (hang[1] - ground[1]) * air)
            oy, oz = v(leg.name + '_y', t), v(leg.name + '_z', t)
            if not hasattr(leg, '_reach'):
                pv = [beast.piv(b) for b in leg.bones]
                leg._reach = sum(math.hypot(pv[i + 1][0] - pv[i][0], pv[i + 1][1] - pv[i][1]) for i in range(len(pv) - 1)) or 16.0
            ft = max(0.0, min(1.0, (oy - 2.0) / 6.0))   # lifted more than 2 px: the paw stops holding itself flat, eased in and out (at most 0.2 a key: no pop)
            pf = getattr(leg, '_free', 0.0)
            leg._free = pf + max(-0.2, min(0.2, ft - pf))
            mag = math.hypot(oy, oz)
            if mag > 0.3 * leg._reach:   # GROID 0.265: a paw lifted or thrown further than the limb can fold or stretch makes the solver flip (the arms and legs spin): its offset is capped at 60% of the limb's own length
                oy, oz = oy * 0.3 * leg._reach / mag, oz * 0.3 * leg._reach / mag
            tgt = (base[0] + oy, base[1] + oz)
            d = beast.ik(leg, tgt, car, -math.radians(v(leg.name + '_r', t)) * 0.8, r3)
            key_leg(beast, c, leg, t, d)
            for j, b in enumerate(leg.bones):
                if leg.name + '_j%d' % j in beats:
                    c.add(b, 'rotation', t, 0, v(leg.name + '_j%d' % j, t))
            lifted = v(leg.name + '_y', t)
            for toe in leg.toes:
                c.add(toe, 'rotation', t, 0, -min(25.0, lifted * 3.0) if lifted > 0.5 else 0.0)
        c.key(beast.hips, 'position', t, [0, hb, hz])
        c.add(beast.hips, 'rotation', t, 0, lean)
        c.add(beast.hips, 'rotation', t, 1, v('twist', t) * (0.4 if beast.chest else 1.0))
        c.add(beast.hips, 'rotation', t, 2, v('roll', t) * (0.5 if beast.chest else 1.0) + 2.0 * shift)
        if beast.chest:
            for ax in range(3):
                c.add(beast.chest, 'rotation', t, ax, chest3[ax])
        if beast.pelvis:
            for ax in range(3):
                c.add(beast.pelvis, 'rotation', t, ax, pel3[ax])
        chain = beast.neck + ([beast.head] if beast.head else [])
        for k, b in enumerate(chain):
            share = 1.0 / len(chain)
            tt = t - LAG_NECK * k
            c.add(b, 'rotation', t, 0, v('neck', tt) * share + (v('head', t) if b == beast.head else 0.0))
            c.add(b, 'rotation', t, 1, v('yaw', tt) * share)
            if b == beast.head:
                c.add(b, 'rotation', t, 2, v('hroll', t))
        if beast.jaw:
            c.add(beast.jaw, 'rotation', t, 0, v('jaw', t))
        for k, b in enumerate(beast.tail):
            tt = t - LAG_TAIL * k
            a = 1.0 + 0.2 * k
            c.add(b, 'rotation', t, 0, v('tailp', tt) * (1.0 if k == 0 else 0.35))
            c.add(b, 'rotation', t, 1, v('tail', tt) * a * 0.5)
        for name in beats:
            if name.startswith('b:') or name.startswith('p:'):
                _, bone, axis = name.split(':')
                c.add(bone, 'rotation' if name[0] == 'b' else 'position', t, 'xyz'.index(axis), v(name, t))
        if extra:
            extra(c, t, v)
    return c


MIRROR_NEG = ('yaw', 'twist', 'roll', 'tail', 'hroll', 'shift', 'bend', 'curl', 'rootx', 'rootyaw', 'rootroll')


def mirror(beats, swap):
    """The other side: yaw, twist, roll, tail, head roll and weight negated; legs swapped by `swap` {left leg name: right leg name};
    'b:' controls on a bone swapped by name (left<->right) with y and z negated."""
    pairs = dict(swap)
    pairs.update({r: l for l, r in swap.items()})
    out = {}
    for k, b in beats.items():
        if k in MIRROR_NEG:
            out[k] = [(t, -x) for t, x in b]
            continue
        done = False
        for l, r in pairs.items():
            if k.startswith(l + '_'):
                out[r + k[len(l):]] = b
                done = True
                break
        if done:
            continue
        if k.startswith('b:') or k.startswith('p:'):
            kind, bone, axis = k.split(':')
            sb = bone.replace('left', '#').replace('right', 'left').replace('#', 'right')
            neg = (axis in 'yz') if kind == 'b' else (axis == 'x')
            out['%s:%s:%s' % (kind, sb, axis)] = [(t, -x) for t, x in b] if neg else b
            continue
        out[k] = b
    return out


def copy_tracks(src_clip, bones):
    """Tracks of a source clip (its painted trail bones, its effects), to lay into one of ours: {bone: channels}."""
    return {b: src_clip['bones'][b] for b in bones if b in src_clip.get('bones', {})}


# ------------------------------------------------------------------------------------------------------------------------ output

def _pfx(k):
    return k[:k.rindex('.') + 1] if k.startswith('animation.') else ''


def _bare(k):
    return k[len(_pfx(k)):]


BASE_NAMES = ('idle', 'walk', 'run', 'sprint')   # the mod's own: a generator's clips of these names are written as g_idle, g_walk, g_run, g_sprint


def write(anim_path, clips, keep='_src', keep_names=None, hidden=()):
    """Writes the clips; a source clip replaced for the first time is kept as <name><keep> (only those in keep_names, if given). `hidden`:
    bones a clip that does not move them keeps at scale 0 (the source's painted trail bones, shown only by the moves that carry them)."""
    data = json.load(open(anim_path))
    A = data['animations']
    clips = {(_pfx(k) + 'g_' + _bare(k) if _bare(k) in BASE_NAMES else k): v for k, v in clips.items()}   # GROID 0.269: the mod's base clips are never overwritten (BASE_CLIPS.md)
    for name, c in clips.items():
        if isinstance(c, Clip):
            for hb in hidden:
                if hb not in c.bones:
                    c.key(hb, 'scale', 0.0, [0, 0, 0])
                    c.key(hb, 'scale', c.length, [0, 0, 0])
        if isinstance(c, Clip):
            c.unwrap()
            c.limit_limbs()
        j = c.json() if isinstance(c, Clip) else c
        if name in A and name + keep not in A and (keep_names is None or name in keep_names) and not _bare(name).startswith('g_'):
            A[name + keep] = A[name]
        A[name] = j
    json.dump(data, open(anim_path, 'w'), separators=(',', ':'))
    return len(clips)


def check(beast, clips, names):
    """Each stepping clip: the planted paws' ground speed and the lowest paw point."""
    for name in names:
        c = clips[name]
        for leg in beast.legs[:1] + beast.legs[-1:]:
            keys = sorted(c.bones[leg.bones[0]]['rotation'], key=float)
            ys, zs, ts = [], [], []
            for k in keys:
                deltas = {}
                for b in leg.bones:
                    rr = c.bones.get(b, {}).get('rotation', {}).get(k, [0, 0, 0])
                    deltas[b] = (-math.radians(rr[0]), 0.0, 0.0)
                hp = c.bones[beast.hips]['position'][k]
                hr = c.bones[beast.hips]['rotation'][k]
                deltas[beast.hips] = (-math.radians(hr[0]), hp[1], hp[2])
                if beast.pelvis and beast.pelvis in c.bones:
                    deltas[beast.pelvis] = (-math.radians(c.bones[beast.pelvis]['rotation'][k][0]), 0.0, 0.0)
                if leg.kind in ('lateral', 'fore3'):
                    rots = {b: (-math.radians(c.bones[b]['rotation'][k][0]), -math.radians(c.bones[b]['rotation'][k][1]), math.radians(c.bones[b]['rotation'][k][2])) for b in leg.bones if b in c.bones}
                    if beast.pelvis and beast.pelvis in c.bones:
                        pk = c.bones[beast.pelvis]['rotation'][k]
                        rots[beast.pelvis] = (0.0, -math.radians(pk[1]), math.radians(pk[2]))
                    hk = c.bones[beast.hips]['rotation'][k]
                    rots[beast.hips] = (0.0, -math.radians(hk[1]), math.radians(hk[2]))
                    if beast.chest and beast.chest in c.bones:
                        ck = c.bones[beast.chest]['rotation'][k]
                        rots[beast.chest] = (-math.radians(ck[0]), -math.radians(ck[1]), math.radians(ck[2]))
                    _, y, z = beast._paw3(leg, rots, {beast.hips: deltas[beast.hips]})
                else:
                    y, z = beast.contact(leg, deltas)
                ys.append(y)
                zs.append(z)
                ts.append(float(k))
            ground = min(ys)
            v = sorted(abs(zs[i + 1] - zs[i]) / (ts[i + 1] - ts[i]) / 16 * beast.draw for i in range(len(ys) - 1)
                       if ys[i] - ground < 0.6 and ys[i + 1] - ground < 0.6 and ts[i + 1] > ts[i])
            print('%-14s %-14s ground speed %5.2f b/s, lowest %.2f (ground %.2f)' % (name, leg.name, v[len(v) // 2] if v else 0, ground, beast.ground))


# ------------------------------------------------------------------------------------------------------------------------ retargeting

def _sample_channel(keys, t):
    """A source channel's value at t (seconds): keyframes {time: vec | {pre, post, lerp_mode}}, linear between; a constant {'vector': v}."""
    if not isinstance(keys, dict):
        return [float(x) if isinstance(x, (int, float)) else 0.0 for x in keys]
    if 'vector' in keys and not any(_isnum(k) for k in keys):
        return [float(x) if isinstance(x, (int, float)) else 0.0 for x in keys['vector']]

    def vec(v, which):
        if isinstance(v, dict):
            v = v.get(which, v.get('post', v.get('pre', v.get('vector'))))
            if isinstance(v, dict):
                v = v.get('vector')
        return [float(x) if isinstance(x, (int, float)) else 0.0 for x in v]
    ks = sorted(((float(k), v) for k, v in keys.items() if _isnum(k)), key=lambda kv: kv[0])
    if not ks:
        return [0.0, 0.0, 0.0]
    if t <= ks[0][0]:
        return vec(ks[0][1], 'pre')
    for (t0, v0), (t1, v1) in zip(ks, ks[1:]):
        if t <= t1:
            a, b = vec(v0, 'post'), vec(v1, 'pre')
            k = (t - t0) / max(1e-6, t1 - t0)
            return [a[i] + (b[i] - a[i]) * k for i in range(3)]
    return vec(ks[-1][1], 'post')


def _isnum(s):
    try:
        float(s)
        return True
    except ValueError:
        return False


def _local(bones, n, src):
    """A bone's local matrix in a geo (the file's own frame, x not flipped) for a source clip's channels at a moment. GeckoLib draws in the
    x-flipped frame: translate(-px, py, pz), pivot, Z Y X with (-x, -y, z); seen in the file's frame that is translate(px, py, pz) and (-x, +y, -z)
    (0.271: this used GeckoLib's signs in the unflipped frame, so retargeted y/z turns and x shifts came out mirrored; the gate, which models GeckoLib,
    measured the mod's own run 1.2 px lower on Barroth's re-rig than drawn. Side-plane x turns were always right: the M3H beasts barely showed it)."""
    b = bones[n]
    p = b['pivot']
    br_ = b.get('rotation') or [0, 0, 0]
    r = src.get('rotation', [0, 0, 0])
    q = src.get('position', [0, 0, 0])
    x = -math.radians(br_[0] + r[0])
    y = math.radians(br_[1] + r[1])
    z = -math.radians(br_[2] + r[2])
    M = _trans(q[0], q[1], q[2])
    M = _mul(M, _trans(p[0], p[1], p[2]))
    M = _mul(M, _rz(z))
    M = _mul(M, _ry(y))
    M = _mul(M, _rx(x))
    return _mul(M, _trans(-p[0], -p[1], -p[2]))


def _world(bones, n, chans):
    chain = []
    while n is not None:
        chain.insert(0, n)
        n = bones[n].get('parent')
    M = _ident()
    for b in chain:
        M = _mul(M, _local(bones, b, chans.get(b, {})))
    return M



FORE3_BOUND = (math.radians(120), math.radians(70), math.radians(70), math.radians(150), math.radians(70))   # shoulder x y z, elbow x z: from home


def _cap_turn(L, lim):
    """GROID 0.269: a 3x3 rotation turned at most `lim` radians from rest, about its own axis. A fore paw held flat to the world while the body
    flips upside down (Barioth's whiteout) counter-spun its wrist 280 degrees; past 100 it now hangs, turned with the body."""
    tr = max(-1.0, min(3.0, L[0][0] + L[1][1] + L[2][2]))
    th = math.acos(max(-1.0, min(1.0, (tr - 1) / 2)))
    if th <= lim:
        return L
    ax = [L[2][1] - L[1][2], L[0][2] - L[2][0], L[1][0] - L[0][1]]
    n = math.sqrt(sum(a * a for a in ax))
    if n < 1e-9:   # a half turn: the axis from the symmetric part
        i = max(range(3), key=lambda k: L[k][k])
        ax = [(L[i][k] + L[k][i]) / 2 + (1 if k == i else 0) for k in range(3)]
        n = math.sqrt(sum(a * a for a in ax))
    x, y, z = [a / n for a in ax]
    c, s, C = math.cos(lim), math.sin(lim), 1 - math.cos(lim)
    return [[c + x * x * C, x * y * C - z * s, x * z * C + y * s],
            [y * x * C + z * s, c + y * y * C, y * z * C - x * s],
            [z * x * C - y * s, z * y * C + x * s, c + z * z * C]]

def _euler_zyx(R, prev):
    """R = Rz(z) Ry(y) Rx(x): the (x, y, z) nearest `prev` (spins stay continuous)."""
    sy = max(-1.0, min(1.0, -R[2][0]))
    y = math.asin(sy)
    if abs(math.cos(y)) > 1e-6:
        x = math.atan2(R[2][1], R[2][2])
        z = math.atan2(R[1][0], R[0][0])
    else:
        x, z = math.atan2(-R[1][2], R[1][1]), 0.0
    cands = [(x, y, z), (x + math.pi, math.pi - y, z + math.pi)]
    best = None
    for c in cands:
        c = tuple(prev[i] + wrap(c[i] - prev[i]) for i in range(3))
        d = sum((c[i] - prev[i]) ** 2 for i in range(3))
        if best is None or d < best[0]:
            best = (d, c)
    return best[1]


def rig_moved(src_geo, dst_geo):
    """The source bones the re-rig really moved: a new nearest source ancestor, a new pivot or a new bind rotation, or a NEW bone with a bind rotation
    between it and that ancestor. Only these need `retarget`; every other bone keeps the mod's own channels verbatim. (0.269: retargeting every bone
    re-extracted Euler angles for legs and hands too, and near gimbal lock that picked the other Euler twin: 110-180 degree flips in one key, the
    owner's "snapping".)"""
    sg = {b['name']: b for b in json.load(open(src_geo))['minecraft:geometry'][0]['bones']}
    dg = {b['name']: b for b in json.load(open(dst_geo))['minecraft:geometry'][0]['bones']}
    rot = lambda b: [float(x) for x in (b.get('rotation') or [0, 0, 0])]
    out = []
    for n in sg:
        if n not in dg:
            continue
        p, bent = dg[n].get('parent'), False
        while p is not None and p not in sg:
            bent = bent or any(abs(x) > 1e-6 for x in rot(dg[p]))
            p = dg[p].get('parent')
        if p != sg[n].get('parent') or bent or [float(x) for x in dg[n].get('pivot', [0, 0, 0])] != [float(x) for x in sg[n].get('pivot', [0, 0, 0])] or rot(dg[n]) != rot(sg[n]):
            out.append(n)
    return out


def retarget(src_geo, dst_geo, clip, fix, fps=20):
    """A source clip made to look the same on a re-rigged model: every bone in `fix` (new parent or new pivot) gets the local transform that
    puts it where it was in the world; the rest keep their channels. Returns the new clip (a dict, ready for write)."""
    sg = {b['name']: b for b in json.load(open(src_geo))['minecraft:geometry'][0]['bones']}
    dg = {b['name']: b for b in json.load(open(dst_geo))['minecraft:geometry'][0]['bones']}
    L = float(clip.get('animation_length') or 1.0)
    n = max(2, int(round(L * fps)))
    out = json.loads(json.dumps(clip))
    bones = out.setdefault('bones', {})
    prev = {f: (0.0, 0.0, 0.0) for f in fix}
    newk = {f: {'rotation': {}, 'position': {}} for f in fix}
    order = sorted(fix, key=lambda f: len([1 for _ in iter(lambda: None, 1)]) if False else 0)
    for i in range(n + 1):
        t = L * i / n
        chans = {b: {ch: _sample_channel(k, t) for ch, k in c.items() if ch in ('rotation', 'position')} for b, c in clip.get('bones', {}).items()}
        dchans = {b: dict(v) for b, v in chans.items()}
        # parents first, so a fixed child sees its fixed parent
        for f in sorted(fix, key=lambda b: len(_chain(dg, b))):
            W = _world(sg, f, chans)
            parent = dg[f].get('parent')
            P = _world(dg, parent, dchans) if parent else _ident()
            Ml = _mul(_inv_rigid(P), W)
            b = dg[f]
            p = b['pivot']
            br_ = b.get('rotation') or [0, 0, 0]
            R = [row[:3] for row in Ml[:3]]
            ex = _euler_zyx(R, prev[f])
            prev[f] = ex
            Rm = _mul(_mul(_rz(ex[2]), _ry(ex[1])), _rx(ex[0]))
            tvec = [Ml[k][3] for k in range(3)]
            Rp = [sum(Rm[k][j] * p[j] for j in range(3)) for k in range(3)]
            posv = [tvec[k] - p[k] + Rp[k] for k in range(3)]
            rx = -math.degrees(ex[0]) - br_[0]   # the inverse of _local's signs (0.271)
            ry = math.degrees(ex[1]) - br_[1]
            rz = -math.degrees(ex[2]) - br_[2]
            key = '%.4f' % t
            newk[f]['rotation'][key] = [round(rx, 3), round(ry, 3), round(rz, 3)]
            newk[f]['position'][key] = [round(posv[0], 3), round(posv[1], 3), round(posv[2], 3)]
            dchans[f] = {'rotation': newk[f]['rotation'][key], 'position': newk[f]['position'][key]}
    for f in fix:
        bones.setdefault(f, {})
        bones[f]['rotation'] = newk[f]['rotation']
        bones[f]['position'] = newk[f]['position']
    return out


def _chain(bones, n):
    c = []
    while n is not None:
        c.insert(0, n)
        n = bones[n].get('parent')
    return c


def blend_pose(src_clip, at, length, ease_in=True, loop=False):
    """A clip easing from the rest pose into `src_clip`'s pose at time `at` (or, ease_in False, out of it back to rest): lying down into a
    source's sleep, getting up out of it. Every channel the source keys, smoothstep, keyed at 20 a second."""
    c = Clip(length, loop=loop)
    pose = {b: {ch: _sample_channel(k, at) for ch, k in chs.items() if ch in ('rotation', 'position', 'scale')} for b, chs in src_clip.get('bones', {}).items()}
    n = max(2, int(round(length * FPS_ACT)))
    for i in range(n + 1):
        t = length * i / n
        k = smooth(t / length) if ease_in else 1 - smooth(t / length)
        for b, chs in pose.items():
            for ch, v in chs.items():
                base = 1.0 if ch == 'scale' else 0.0
                c.key(b, ch, t, [base + (x - base) * k for x in v])
    return c


def shift_tracks(src_clip, bones, shift, length):
    """The source's tracks for `bones` (its painted trails), moved `shift` seconds later and cut to [0, length]."""
    out = {}
    for b in bones:
        chs = src_clip.get('bones', {}).get(b)
        if not chs:
            continue
        out[b] = {}
        for ch, keys in chs.items():
            if not isinstance(keys, dict) or not any(_isnum(k) for k in keys):
                out[b][ch] = keys
                continue
            nk = {}
            for k, v in keys.items():
                if _isnum(k):
                    t = float(k) + shift
                    if -1e-6 <= t <= length + 1e-6:
                        nk['%.4f' % max(0.0, t)] = v
            out[b][ch] = nk
    return out


# ------------------------------------------------------------------------------------------------------------------------ keeping the mod's own clips
# Owner rule (2026-11-15): the originals are never replaced; ours are added beside them. A generator starts from the mod's own animation file and puts
# the originals back onto the re-rigged model (retarget), then writes its own clips. docs/beasts/BEAST_PLAYBOOK.md "The two owner rules".

def start_from_source(src_anim, anim, drop=()):
    """The output file starts as the mod's own (every original back), minus the names in `drop` (our own older generated clips)."""
    import shutil
    shutil.copy(src_anim, anim)
    data = json.load(open(anim))
    for k in [k for k in data['animations'] if k in drop or k.startswith('zz_')]:
        del data['animations'][k]
    json.dump(data, open(anim, 'w'), separators=(',', ':'))


def write_originals(anim, src_anim, src_geo, dst_geo, retarget_bones, keep, fps=40):
    """The mod's own clips in `keep`, made to look the same on the re-rigged model, written under their own names."""
    src = json.load(open(src_anim))['animations']
    retarget_bones = rig_moved(src_geo, dst_geo)   # 0.269: only what the re-rig moved (a generator's own list re-extracted legs too: flips)
    kept = {k: retarget(src_geo, dst_geo, src[k], retarget_bones, fps=fps) for k in keep if k in src}
    write(anim, kept, keep_names=[], hidden=())
    return len(kept)


def source_poses(src_anim, src_geo, dst_geo, retarget_bones, specs, fps=40):
    """Poses of the mod's own clips on the re-rigged model: specs {name: (clip, seconds)} -> {name: {(bone, channel): [x, y, z]}}. Each clip is retargeted once.
    The way to build a stand-up, a slam or a leap from what the source already does (BEAST_PLAYBOOK: copy the originals' style)."""
    src = json.load(open(src_anim))['animations']
    retarget_bones = rig_moved(src_geo, dst_geo)   # 0.269 (see write_originals)
    cache, out = {}, {}
    for name, (clip, t) in specs.items():
        if clip not in cache:
            cache[clip] = retarget(src_geo, dst_geo, src[clip], retarget_bones, fps=fps)
        P = {}
        for bone, chs in cache[clip]['bones'].items():
            if bone.startswith('specialfx'):
                continue
            for ch in ('rotation', 'position'):
                if ch in chs:
                    P[(bone, ch)] = _sample_channel(chs[ch], t)
        out[name] = P
    return out


def raw_clip(poses, length, timeline, extra=(), loop=False, fps=40):
    """A clip of blends of source poses (see source_poses). timeline: [(t, {pose: weight})], weights ease (smoothstep) between keys, 'rest' is zero.
    extra: [(bone, 'rotation'|'position', axis, [(t, delta)])] beats added on top (a jaw, a head turn, an arm's squeeze). No IK: it is the source's rig and look."""
    keys = sorted(timeline)
    c = Clip(length, loop=loop)
    bones = sorted({k for P in poses.values() for k in P} | {(b, ch) for b, ch, a, v in extra})
    n = max(2, int(round(length * fps)))
    for i in range(n + 1):
        t = length * i / n
        for (bone, ch) in bones:
            v = [0.0, 0.0, 0.0]
            for (t0, w0), (t1, w1) in zip(keys, keys[1:]):
                if t0 <= t <= t1:
                    k = smooth((t - t0) / max(1e-6, t1 - t0))
                    for nm in set(w0) | set(w1):
                        w = w0.get(nm, 0.0) + (w1.get(nm, 0.0) - w0.get(nm, 0.0)) * k
                        P = poses.get(nm)
                        if P and (bone, ch) in P:
                            v = [v[a] + P[(bone, ch)][a] * w for a in range(3)]
                    break
            for b2, ch2, ax, beats in extra:
                if (b2, ch2) == (bone, ch):
                    v[ax] += ease_keys(beats, t)
            c.key(bone, ch, t, v)
    return c


# ------------------------------------------------------------------------------------------------------------------------ the mod's Molang
# KOTM mods key their walks and idles as Molang expressions ("30+math.cos(60+query.anim_time*360)*3"). `retarget` reads numbers: it took every expression for 0, so
# a re-rig with a bind rotation turned the mod's own walk into a constant pose (Kinghog: body -30, arms +30, legs fixed). Baked to keys first, they retarget like any clip.

def _molang_value(v, t):
    """One component: a number, or an expression of math.cos/sin (degrees, as Molang) and query.anim_time, evaluated at time t."""
    if isinstance(v, (int, float)):
        return float(v)
    import types
    deg = math.radians
    m = types.SimpleNamespace(cos=lambda x: math.cos(deg(x)), sin=lambda x: math.sin(deg(x)), abs=abs, sqrt=math.sqrt, pow=pow, min=min, max=max,
                              clamp=lambda x, a, b: max(a, min(b, x)), lerp=lambda a, b, k: a + (b - a) * k, floor=math.floor, ceil=math.ceil, pi=math.pi)
    q = types.SimpleNamespace(anim_time=t)
    return float(eval(str(v).lower().replace('^', '**'), {'__builtins__': {}}, {'math': m, 'query': q}))


def _has_molang(o):
    if isinstance(o, str):
        return True
    if isinstance(o, dict):
        return any(_has_molang(v) for v in o.values())
    if isinstance(o, list):
        return any(_has_molang(v) for v in o)
    return False


def bake_molang(clip, fps=40):
    """A copy of a clip with every channel that holds a Molang expression sampled into keys (the rest untouched)."""
    out = json.loads(json.dumps(clip))
    L = float(out.get('animation_length') or 1.0)
    n = max(2, int(round(L * fps)))
    for b, chs in out.get('bones', {}).items():
        for ch, keys in list(chs.items()):
            if not _has_molang(keys):
                continue
            if isinstance(keys, list):
                keys = {'vector': keys}
            if 'vector' in keys:
                vec = lambda t, k=keys['vector']: [_molang_value(c, t) for c in k]
            else:   # keyed: each key's expression is evaluated at the playing time and blended between the keys
                ks = []
                for tk, v in keys.items():
                    if isinstance(v, dict):
                        v = v.get('post', v.get('pre', v))
                    ks.append((float(tk), v['vector'] if isinstance(v, dict) else v))
                ks.sort(key=lambda a: a[0])

                def vec(t, ks=ks):
                    if t <= ks[0][0]:
                        return [_molang_value(c, t) for c in ks[0][1]]
                    for (t0, v0), (t1, v1) in zip(ks, ks[1:]):
                        if t <= t1:
                            k = (t - t0) / (t1 - t0) if t1 > t0 else 1.0
                            return [_molang_value(a, t) * (1 - k) + _molang_value(c, t) * k for a, c in zip(v0, v1)]
                    return [_molang_value(c, t) for c in ks[-1][1]]
            chs[ch] = {'%.4f' % (L * i / n): [round(x, 4) for x in vec(L * i / n)] for i in range(n + 1)}
    return out


def bake_animation_file(data):
    """Every clip of an animation file dict, Molang baked."""
    data = json.loads(json.dumps(data))
    data['animations'] = {k: bake_molang(v) for k, v in data['animations'].items()}
    return data
