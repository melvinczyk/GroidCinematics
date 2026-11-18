#!/usr/bin/env python3
"""One-time generator: writes each KOTM beast's signature moves (KotmSig blocks) into its Entity. Re-running skips an entity that already has them."""
import os
import re

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/java/com/groid/cinematics/added/kotm')
S = 'KotmSig.'
EFF = 'net.minecraft.world.effect.'


def eff(kind, secs, amp, rng=18):
    return ('for (LivingEntity v : com.groid.cinematics.added.kotm.fx.KotmFx.around(level(), this, position(), %d)) v.addEffect(new %sMobEffectInstance(%sMobEffects.%s, %d, %d, false, true));'
            % (rng, EFF, EFF, kind, secs, amp))


# beast dir: (Entity file, [(move, clip, busy, min, max, weight, cooldown, tags, [(tick, java)...], "doc")])
SPEC = {
    'grumpzilla': ('GrumpzillaEntity', [
        ('chorus', 54, 3, 14, 4, 300, 'CROWD', [(10, S + 'slam(this, ahead(4, 0, 0), 5, 32, "chorus_ring", 0.9F, 1.0, 0.7);'), (26, S + 'slam(this, ahead(7, 0, 0), 7, 36, "chorus_ring", 1.2F, 1.2, 0.8);'),
                                              (47, S + 'slam(this, ahead(3, 0, 0), 10, 50, "chorus_ring", 1.7F, 1.6, 1.0);')],
         'Chorus: three stomps and the belly, each a ring of sound that runs further and hits harder than the last.'),
        ('deafen', 58, 6, 18, 3, 360, 'PUNISH', [(26, S + 'pull(this, 18, 0.3);'), (32, S + 'pull(this, 18, 0.35);'),
                                                (43, S + 'cone(this, 16, 55, 46, 2.2, 0.5, 0, "deafen_cone", 4, 3);' + eff('BLINDNESS', 70, 0, 16) + eff('MOVEMENT_SLOWDOWN', 70, 2, 16))],
         'Deafening Roar: the roar drags everything in, then a cone of sound that throws, blinds and slows.')]),
    'vissiyah': ('VissiyahEntity', [
        ('firestorm', 50, 3, 20, 4, 300, 'CROWD', [(10, S + 'lane(this, 0, 22, 4, 2, 0, "pyre_burst", 1.0F, 2.6, 26);'), (26, S + 'lane(this, 0.5, 20, 4, 2, 0, "pyre_burst", 1.0F, 2.6, 26);' + S + 'lane(this, -0.5, 20, 4, 2, 0, "pyre_burst", 1.0F, 2.6, 26);'),
                                                  (41, S + 'slam(this, ahead(6, 0, 0), 7, 44, "pyre_burst", 1.8F, 1.4, 0.9);')],
         'Firestorm: three lanes of pyre bursts run out from it (ahead, then both sides), and a last great pillar of fire where it lands.'),
        ('wingstorm', 50, 3, 14, 4, 300, 'CROWD', [(10, S + 'ring(this, 8, 6, 0, 1, "gale_burst", 0.9F, 3, 26);'), (26, S + 'ring(this, 12, 10, 0, 1, "gale_burst", 1.2F, 3.5, 30);'),
                                                  (41, S + 'cone(this, 14, 90, 40, 2.5, 0.6, 0, "gale_cone", 4, 3);')],
         'Wingstorm: its wings beat out two rings of gale bursts, then a cone that throws.')]),
    'jetoxuwar': ('JetOxuwarEntity', [
        ('barrage', 60, 3, 10, 4, 260, 'PUNISH', [(9, S + 'slam(this, ahead(4.5, 0, 0), 4, 24, "jet_blast", 0.9F, 1.0, 0.6);'), (24, S + 'slam(this, ahead(5.7, 0, 0), 4, 28, "jet_blast", 1.0F, 1.1, 0.6);'),
                                                (37, S + 'slam(this, ahead(6.9, 0, 0), 4.5, 32, "jet_blast", 1.1F, 1.2, 0.7);'), (53, S + 'slam(this, ahead(8, 0, 0), 6, 44, "jet_blast", 1.6F, 1.8, 0.9);')],
         'Rocket Barrage: four jet punches, each landing further out and harder, the last a full burst.'),
        ('orbital', 48, 8, 36, 3, 400, 'CROWD', [(8, 'fxOn("jet_flare", 0, 2, 0).send();'), (14, S + 'rain(this, t.position(), 8, 9, 0, 3, "rocket_mark", "rocket_burst", 1.0F, 3.5, 30);'),
                                                (38, S + 'slam(this, t.position(), 8, 40, "rocket_burst", 1.6F, 1.5, 1.0);')],
         'Orbital Drop: it lights its jets and calls down eight rockets on the quarry, marked on the ground first, then one great one.')]),
    'dragan': ('DraganEntity', [
        ('tempest', 46, 3, 10, 4, 260, 'CROWD', [(8, S + 'cone(this, 9, 70, 30, 1.2, 0.4, 0, "saber_arc", 4, 2);'), (23, S + 'cone(this, 9, 70, 34, 1.2, 0.4, 0, "saber_arc", 4, 2);' + S + 'lane(this, 0, 16, 3, 1, 0, "saber_cut", 1.0F, 2, 16);'),
                                                (37, S + 'cone(this, 11, 110, 44, 2.0, 0.6, 0, "saber_arc", 4, 2);')],
         'Saber Tempest: three cutting sweeps, the second throwing a line of cuts out ahead, the third wide.'),
        ('execution', 42, 4, 14, 3, 340, 'PUNISH', [(10, 'setDeltaMovement(Vec3.directionFromRotation(0, getYRot()).scale(1.5).add(0, 0.2, 0)); hurtMarked = true;'),
                                                   (34, S + 'slam(this, ahead(3, 0, 0), 6, 60, "guillotine_burst", 1.6F, 1.5, 1.0);')],
         'Execution: a dash in on the quarry, then the guillotine blow.')]),
    'anguirus': ('AnguirusEntity', [
        ('tectonic', 54, 3, 22, 4, 300, 'CROWD', [(10, S + 'lane(this, 0, 24, 4, 2, 0, "tremor", 0.8F, 3, 28);'), (26, S + 'lane(this, 0.45, 22, 4, 2, 0, "tremor", 0.8F, 3, 28);' + S + 'lane(this, -0.45, 22, 4, 2, 0, "tremor", 0.8F, 3, 28);'),
                                                 (45, S + 'slam(this, ahead(5, 0, 0), 9, 54, "tremor", 1.6F, 1.8, 1.0);')],
         'Tectonic Heave: fault lines run out ahead then to both sides, and the ground tears open at its feet.'),
        ('spinestorm', 40, 3, 12, 3, 300, 'CROWD', [(24, S + 'ring(this, 10, 8, 0, 1, "spine_burst", 1.0F, 3, 26);'), (33, S + 'ring(this, 6, 4, 0, 1, "spine_burst", 1.0F, 3, 30);')],
         'Spine Storm: it bristles, then its spines go up in a ring round it, wide and then close.')]),
    'titanosalmon': ('TitanosalmonEntity', [
        ('tide', 56, 3, 22, 4, 300, 'CROWD', [(10, S + 'lane(this, 0, 22, 4, 2, 0, "tidal_burst", 1.0F, 3, 26);'), (26, S + 'lane(this, 0.5, 20, 4, 2, 0, "tidal_burst", 1.0F, 3, 26);' + S + 'lane(this, -0.5, 20, 4, 2, 0, "tidal_burst", 1.0F, 3, 26);'),
                                             (47, S + 'slam(this, ahead(5, 0, 0), 8, 46, "tidal_burst", 1.7F, 1.6, 1.0);')],
         'Tidal Surge: waves break out ahead and to both sides, then the great breach.'),
        ('maelstrom', 40, 4, 16, 3, 340, 'CROWD', [(8, S + 'pull(this, 18, 0.4);'), (14, S + 'pull(this, 18, 0.4);'), (18, S + 'ring(this, 10, 5, 0, 1, "whirl_burst", 0.9F, 3, 22);'),
                                                  (34, S + 'slam(this, position(), 9, 50, "whirl_burst", 1.8F, 1.6, 1.0);')],
         'Maelstrom: it drags everything toward it, whirlpools round it, and slams down.')]),
    'anglopine': ('AnglopineEntity', [
        ('quillstorm', 76, 5, 24, 3, 380, 'CROWD', [(46, S + 'ring(this, 12, 9, 0, 0, "quill_burst", 1.0F, 3, 22);'), (52, S + 'rain(this, t.position(), 10, 10, 0, 2, "quill_mark", "quill_burst", 1.0F, 2.6, 22);'),
                                                    (68, S + 'ring(this, 16, 12, 0, 0, "quill_burst", 1.2F, 3.5, 26);')],
         'Quillstorm: it bristles, throws its quills out in a ring, rains them on the quarry and throws a last, wider ring.'),
        ('spiral', 48, 3, 14, 4, 280, 'CROWD', [(10, S + 'ring(this, 8, 5, 0, 1, "quill_burst", 0.9F, 3, 22);'), (26, S + 'ring(this, 12, 9, 0, 1, "quill_burst", 1.0F, 3, 24);'),
                                               (41, S + 'cone(this, 12, 80, 38, 1.8, 0.6, 0, "quill_burst", 4, 1);')],
         'Spiral: it spins and its quills go out in widening rings, then a cone.')]),
    'nostarion': ('NostarionEntity', [
        ('stampede', 54, 3, 22, 4, 300, 'CROWD', [(15, S + 'slam(this, ahead(4, 0, 0), 6, 34, "root_burst", 1.0F, 1.2, 0.8);'), (31, S + 'lane(this, 0, 20, 4, 2, 0, "root_burst", 1.0F, 2.6, 28);'),
                                                (46, S + 'slam(this, ahead(5, 0, 0), 9, 48, "root_burst", 1.6F, 1.6, 1.0);')],
         'Stampede: it rears and the roots answer: a burst at its feet, a lane of them tearing out ahead, and a great one under the quarry.'),
        ('groveburst', 32, 3, 16, 3, 300, 'CROWD', [(10, S + 'ring(this, 8, 4, 0, 1, "root_burst", 0.9F, 3, 26);'), (25, S + 'ring(this, 12, 8, 0, 1, "root_burst", 1.2F, 3, 30);' + S + 'rain(this, t.position(), 6, 6, 0, 2, null, "root_burst", 1.0F, 2.6, 24);')],
         'Grove Burst: roots erupt in a ring round it, then in a wider ring and under the quarry.')]),
    'nectra': ('NectraEntity', [
        ('swarm', 54, 3, 16, 4, 300, 'PUNISH', [(9, S + 'slam(this, ahead(4, 0, 0), 4, 26, "swarm_burst", 0.9F, 1.0, 0.6);'), (25, S + 'cone(this, 10, 70, 30, 1.4, 0.5, 0, "swarm_burst", 4, 2);'),
                                               (46, S + 'slam(this, ahead(5, 0, 0), 6, 44, "swarm_burst", 1.5F, 1.4, 0.9);')],
         'Swarm: a sting, a cone of the swarm and a plunge, the drones bursting at each.'),
        ('decree', 44, 6, 20, 3, 360, 'CROWD', [(32, S + 'ring(this, 10, 7, 0, 1, "drone_burst", 1.0F, 3, 24);'), (38, S + 'rain(this, t.position(), 6, 6, 0, 2, null, "drone_burst", 1.0F, 2.6, 26);')],
         'Royal Decree: the queen commands, and the drones erupt in a ring round her and over the quarry.')]),
    'fishnectra': ('FishNectraEntity', [
        ('sigilstorm', 56, 6, 22, 3, 380, 'CROWD', [(14, S + 'rain(this, t.position(), 8, 8, 0, 3, "sigil_mark", "sigil_burst", 1.0F, 3, 24);'), (26, S + 'ring(this, 8, 6, 0, 1, "sigil_burst", 1.0F, 3, 26);'),
                                                   (52, S + 'ring(this, 14, 11, 0, 0, "sigil_burst", 1.3F, 3.5, 30);')],
         'Sigil Storm: sigils flare on the ground, marked first, then in a ring and a last great ring.'),
        ('pinning', 32, 3, 12, 3, 300, 'PUNISH', [(8, S + 'slam(this, ahead(4, 0, 0), 3, 30, "pin_burst", 0.9F, 0.6, 0.5);'),
                                                  (24, S + 'slam(this, ahead(5, 0, 0), 5, 40, "pin_burst", 1.3F, 0.8, 0.6);' + eff('MOVEMENT_SLOWDOWN', 60, 3, 6))],
         'Pinning Sting: two stings, the second pinning (slowing) whatever it catches.')]),
    'lucimus': ('LucimusEntity', [
        ('comet', 22, 8, 40, 3, 400, 'PUNISH', [(14, S + 'slam(this, t.position(), 8, 56, "comet_burst", 1.8F, 1.8, 1.2);')],
         'Comet: it drops on the quarry like a falling star.'),
        ('astral', 60, 5, 30, 3, 380, 'CROWD', [(6, S + 'slam(this, ahead(4, 0, 0), 5, 30, "star_burst", 1.0F, 1.0, 0.8);'),
                                                (24, S + 'rain(this, t.position(), 12, 12, 0, 3, "star_mark", "star_burst", 1.0F, 3, 28);'), (48, S + 'ring(this, 10, 8, 0, 1, "star_burst", 1.2F, 3, 30);')],
         'Astral Fall: a blow, then twelve stars called down on the quarry, marked first, and a last ring.')]),
    'caligan': ('CaliganEntity', [
        ('sawstorm', 48, 3, 14, 4, 300, 'CROWD', [(10, S + 'cone(this, 9, 80, 34, 1.4, 0.4, 0, "saw_arc", 4, 2);'), (26, S + 'lane(this, 0, 20, 3, 1, 0, "saw_burst", 1.0F, 2.4, 22);'),
                                                (41, S + 'slam(this, ahead(5, 0, 0), 6, 46, "saw_burst", 1.5F, 1.4, 0.9);')],
         'Sawstorm: a sweep of the saw, a line of cuts torn out ahead, and a last great blow.'),
        ('scrapnel', 36, 3, 12, 3, 300, 'CROWD', [(10, S + 'ring(this, 8, 6, 0, 1, "scrap_burst", 1.0F, 3, 26);'), (30, S + 'cone(this, 12, 100, 40, 2.0, 0.5, 0, "saw_arc", 4, 2);')],
         'Scrapnel: it throws shrapnel in a ring, then a wide sweep.')]),
    'skewdan': ('SkewdanEntity', [
        ('tailstorm', 54, 3, 14, 4, 300, 'CROWD', [(9, S + 'cone(this, 12, 100, 30, 1.8, 0.5, 0, "tail_burst", 4, 1);'), (24, S + 'cone(this, 12, 100, 34, 1.8, 0.5, 0, "tail_burst", 4, 1);'),
                                                  (47, S + 'slam(this, ahead(5, 0, 0), 9, 48, "tail_burst", 1.6F, 1.6, 1.0);')],
         'Tailstorm: two sweeps of the tail and a great slam.'),
        ('wingdrop', 38, 4, 16, 3, 340, 'CROWD', [(10, S + 'pull(this, 14, 0.45);'), (32, S + 'slam(this, position(), 8, 52, "wing_burst", 1.7F, 1.6, 1.0);')],
         'Wingdrop: the wings draw everything in, then close like a hammer.')]),
    'titanoserpant': ('TitanoserpantEntity', [
        ('constrict', 76, 4, 18, 4, 340, 'PUNISH', [(10, S + 'slam(this, ahead(4, 0, 0), 4, 30, "coil_burst", 0.9F, 0.8, 0.6);'), (50, S + 'pull(this, 12, 0.5);'),
                                                   (58, S + 'ring(this, 10, 3, 0, 1, "coil_burst", 0.9F, 3, 24);'), (69, S + 'slam(this, position(), 8, 50, "coil_burst", 1.6F, 1.4, 1.0);')],
         'Constrict: a strike, then it coils, drags everything in and crushes.'),
        ('whiplash', 52, 3, 14, 4, 300, 'CROWD', [(10, S + 'cone(this, 14, 40, 30, 1.6, 0.4, 0, "coil_burst", 5, 1);'), (26, S + 'cone(this, 14, 40, 34, 1.6, 0.4, 0, "coil_burst", 5, 1);'),
                                                 (45, S + 'slam(this, ahead(5, 0, 0), 7, 46, "coil_burst", 1.5F, 1.4, 0.9);')],
         'Whiplash: the tail cracks twice, then the claw drives down.')]),
}
CLIP = {  # move -> clip name
    'chorus': 'chorus', 'deafen': 'deafen', 'firestorm': 'firestorm', 'wingstorm': 'wingstorm', 'barrage': 'barrage', 'orbital': 'orbital', 'tempest': 'tempest', 'execution': 'execution',
    'tectonic': 'tectonic', 'spinestorm': 'spinestorm', 'tide': 'tide', 'maelstrom': 'maelstrom', 'quillstorm': 'quillstorm', 'spiral': 'spiral', 'stampede': 'stampede',
    'groveburst': 'groveburst', 'swarm': 'swarm', 'decree': 'decree', 'sigilstorm': 'sigilstorm', 'pinning': 'pinning', 'comet': 'comet', 'astral': 'astral', 'sawstorm': 'sawstorm',
    'scrapnel': 'scrapnel', 'tailstorm': 'tailstorm', 'wingdrop': 'wingdrop', 'constrict': 'constrict', 'whiplash': 'whiplash'}


def camel(n):
    return n[0].lower() + n[1:]


for d, (cls, moves) in SPEC.items():
    p = os.path.join(ROOT, d, cls + '.java')
    s = open(p).read()
    if 'KotmSig.' in s:
        continue
    s = s.replace('import com.groid.cinematics.added.kotm.KotmBeast;', 'import com.groid.cinematics.added.kotm.KotmBeast;\nimport com.groid.cinematics.added.kotm.KotmSig;', 1)
    if 'import net.minecraft.world.phys.Vec3;' not in s:
        s = s.replace('import com.groid.cinematics.added.kotm.KotmSig;', 'import com.groid.cinematics.added.kotm.KotmSig;\nimport net.minecraft.world.phys.Vec3;', 1)
    regs, atk, meths = [], [], []
    for (name, busy, mn, mx, wt, cd, tag, beats, doc) in moves:
        m = name
        regs.append('        moves.put("%s", () -> { LivingEntity t = getTarget(); if (t != null) %s(t); });' % (m, camel(m)))
        atk.append('        a.add(Attack.ranged("%s", %d, %d, %d, %d, %d, this::%s).tag(KotmBeast.%s));' % (m, mn, mx, wt, cd, busy, camel(m), tag))
        body = ''.join('        after(%d, () -> { %s });\n' % (tk, code) for tk, code in beats)
        meths.append('    /** %s (clip g_%s, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */\n    private void %s(LivingEntity t) {\n        faceNow(t);\n        play("g_%s", %d);\n        root(%d);\n%s    }\n'
                     % (doc, CLIP[m], camel(m), CLIP[m], busy, busy - 2, body))
    s = re.sub(r'(void registerMoves\(Map<String, Runnable> moves\) \{\n)', lambda mm: mm.group(1) + '\n'.join(regs) + '\n', s, 1)
    s = re.sub(r'(void registerAttacks\(List<Attack> a\) \{\n)', lambda mm: mm.group(1) + '\n'.join(atk) + '\n', s, 1)
    i = s.rstrip().rfind('}')
    s = s[:i] + '\n' + '\n'.join(meths) + '}\n'
    open(p, 'w').write(s)
    print('wrote', d)
