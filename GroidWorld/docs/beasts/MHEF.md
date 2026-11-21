# Anjanath, Rathalos, Torvosaurus (MHEF and Dinosauria), and the KOTM beasts' movement

Three gem-fed beasts (2026-11-11, branch `claude/mhef-dino-beasts`) and the movement work on the KOTM beasts that came with them. Code: `added/mhef/`,
the beast engine `added/beast/` (shared with the M3H and Unnamed ports: `docs/beasts/COMBAT.md`), `added/kotm/KotmBeast.java`.

## The three beasts

| | Anjanath | Rathalos | Torvosaurus |
|---|---|---|---|
| id | `groidcinematics:mhef_anjanath` | `groidcinematics:mhef_rathalos` | `groidcinematics:dino_torvosaurus` |
| source | MHEF 0.0.4 (CC0): model, 25 clips, texture | MHEF (CC0): model, 22 clips, texture | Dinosauria 0.0.2 (owner's permission, private mod): model, 20 clips, 17 hides, sounds |
| drawn | 1.0 x 1.75: 28 blocks long | 0.85 x 1.75: 27 long | 1.1 x 1.75: 24 long |
| health, attack, armour | 1000, 24, 20 | 1100, 22, 18 | 800, 22, 14 |
| clips | 41 (25 own + 16 generated) | 38 (22 + 16) | 36 (20 + 16) |
| summon | `/groid mh summon anjanath` | `/groid mh summon rathalos` | `/groid mh summon torvosaurus` |

They replace the Unnamed Monster pair as the Anjanath and Rathalos to use: `um_anjanath` and `um_rathalos` stay registered so existing worlds keep theirs.
Nothing spawns any of them on its own yet (gem-fed beasts, `POST_AZAZEL.md`).

**What MHEF and Dinosauria did and what is ours.** Both reference mods drive these models with SmartBrainLib and use few of their own clips (MHEF's
Anjanath: two bites; Dinosauria's Torvosaurus: one melee attack). Every move here is one of the model's own hand-made clips, through our beast engine:
`BeastKit` picks the move (range, bearing, cooldowns, combos), the blow lands on that clip's own peak (measured from its keyframes), `BeastParts` gives
hit zones on the model's bones (weak head and tail tip, breakable parts, a flinch on the beast's own "knockout" clip), `BeastGait` plays its walk and
run at the speed its feet move (`tools/beast_gait.py`), turns, side-steps, back-steps and six idles.

### Moves (`BeastKits.mhef`)

- **Anjanath**: bites L/R (chain into each other and a headbutt), headbutts L/R, hip check into a tail swipe, back kicks L/R and tail swipes L/R for
  whoever stands behind, the full tail sweep, the body slam (a leap), fire breath (fireblight), ember sneeze (a line of fire bursts), nose blast (its
  nose flares first: the tell), scorching roar, roar. Calm, its sails lie folded ("sails_hidden" as a looping overlay); enraged, they stand, its nose
  smoulders and it roars.
- **Rathalos**: **rebuilt in 0.258: see `RATHALOS.md`** (its own clips, real fire, a flight AI that prefers the air). What follows is the 0.211 port.
  On the ground, bites L/R, the tail spin into its second spin (poison), the charge, a fireball, the roar. **Flight**
  (`MhefRathalos`): every 18-25 s of a fight, or at once when its quarry keeps out of reach, a wingbeat that throws back whoever is close and a climb of 9
  blocks; it circles 11 out and 9 up on "fly_idle" with the flap overlay, and every 2.5-3.5 s fires three fireballs, sweeps fire over the ground under
  it ("flying_blaze_around") or beats back and spits one; then the talon dive ("fly_stomp", poison) onto the spot its quarry stood on. Struck for 12%
  of its health in one flight, it falls out of the sky and is stunned. In a fight it stands and walks on its "aggro" clips.
- **Torvosaurus**: a bite that may chain into the **jaw grab** (the target is held at its jaws 2 s while it shakes its head, a hit each shake, then
  flung; a tenth of its health dealt to it breaks the hold), a claw clutch, a tail swing behind, a stomp, the charge, the **smoke spit** (its throat
  pouch swells, the cone darkens and slows, and a cloud hangs where it lands), roars; the angry roar once enraged. Its tack (saddle, chest, armour
  from Dinosauria's taming) is never drawn. One in twenty is a rare hide (golden, albino, leucistic, melanistic, erythrism).

### Checked in game (`-Pautoshot=mhall`, 2400 ticks each, player standing still)

Anjanath 52 moves (26 a minute), every move but the back kicks (they need someone behind its legs). Rathalos 38 (19 a minute): took off, flew,
fired, dove and landed; its bites never came up (fixed after the run: fireball weight 12 to 7, minimum range 6 to 9). Torvosaurus 65 (32 a minute),
every move, the grab eight times. Not judged yet: damage in a real fight, the generated clips in Blockbench.

## Generated clips (`tools/gen_beast_anims.py`, `only=REACT`)

A beast whose attacks are hand-made gets only the reactions and ways of moving: `g_alert` (a new quarry), `g_flinch` (a heavy blow), `g_hop_l/r`,
`g_trot`, `g_strafe_l/r`, `g_back`, `g_turn_l/r`, and the idles `g_idle_look/sniff/shake` (calm) and `g_idle_breathe/paw/lash` (in a fight; a tailless
beast's `g_idle_lash` is a breathing idle). The tool now takes any family path (`kotm/kom/caligan`) and any file layout, and cuts its old clips by
parsing them (re-runs are clean).

## The KOTM beasts' movement (`KotmBeast`)

The KOTM ports played one walk loop at a fixed rate whatever their bodies did (they glided at 2-4x their feet) and stood still between moves. Now
Caligan, Skewdan, Titanoserpant, Grugantuar, Grumpzilla, Kinghog, Anguirus, Nostarion, Jet Oxuwar, Dragan, Vissiyah, Anglopine and Titanosalmon:

- have a `BeastGait` (walk and run clips with their measured speeds): their walk, trot and run play at the body's speed; they turn on the spot,
  side-step, back-step, and idle on their own idle and the six generated ones (calm or in a fight);
- keep every loop of their own: `loopAnim` still decides, and only its plain walk, run and idle are handed to the gait (flight, sieges, blocks,
  rolls, swimming are played as before, at their own rate);
- snarl at a new quarry (`g_alert`, half a second rooted) and stagger under a blow of a twentieth of their health (`g_flinch`, rooted ~1 s, not more
  than every 5 s: an opening).

Lucimus and the two Nectras (fliers) are unchanged. Clips per beast now: Caligan 32, Skewdan 29, Titanoserpant 30, Grugantuar 41, Grumpzilla 32,
Kinghog 37, Anguirus 37, Nostarion 31, Jet Oxuwar 37, Dragan 45, Vissiyah 41, Anglopine 37, Titanosalmon 35.

**Skewdan's flying form** (it was not ported; it glided on its walk): every 15-22 s of a fight, or when its quarry is out of reach on foot, a wingbeat
and a climb; it circles 12 out and 8 up on its hover ("flying") and cruise ("flying2") loops, and its brain picks only its air moves: the sky breath
("flying3": three gouts of fire poured down) and the dive rake ("flying_attack": it drops on its quarry, claws, climbs again). After 10-14 s, or 10%
of its health taken in one flight, it lands. Filmed: took off, flew 203 ticks, landed.

## Not done

- The generated clips are not yet looked at in Blockbench (the Blockbench MCP was not checked this session).
- Rathalos' "limping" and "sit"/"sleep" clips, Anjanath's "sit", Torvosaurus' "misc.idle.sit" and sleep are not used (no resting state yet).

## Effects (Cursed Fate's sprites, `added/beast/fx/`)

Cursed Fate and its Kashimo addon draw their effects with Photon (.fx files), which the Groid pack does not have. Their sprite strips are plain images:
`tools/port_cursedfate_fx.py` cuts eight of them into frames and makes them white (brightness kept), and `Cfx` tints each to the beast's colour.
Eight effects, one sprite for one event, short (8-16 ticks), never a shower:

| effect | from | used for |
|---|---|---|
| `IMPACT` | punchimpact (8 frames): a disc breaking into rings | a bite or shot that lands; every KOTM blow that lands (`KotmFx.hit`, not a beam's ticks) |
| `SLASH` | sliceanim (9): a crescent cut | a claw, tail or combo blow that lands, leaning with the swing |
| `CLASH` | clash (5): a heavy blow's flash | a charge, slam, pounce or strike that lands; a charge into a wall; a KOTM blast; a part broken |
| `CROSS` | Kashimo slash2 (4): an X cut | a grab that lands; a part broken |
| `BOLT` | Kashimo lightning2 (6): a crackle | every blow of a thunder move (Zinogre's), and over its lightning strikes |
| `RING` | huring, laid flat and grown | a blast's footprint on the ground; a spreading shockwave; a KOTM blast |
| `SPARK` | whitespark (5) | a weak point struck (gold); armour struck (small, pale) |
| `PUFF` | whitesmoke (4) | a blast's dust |

Colours (`Cfx.tint`) come from the move's own particle: fire orange, soul fire cyan, frost pale blue, thunder yellow, water blue, venom and mud their dust
colour, rock its block's colour lifted halfway to white; KOTM beasts use their `FxPalette`. Breath and roars show none (they land every tick).
The photon `.fx` effects, the models (black hole, meteor, shrines) and the rest of the ~400 sprites are not used.

