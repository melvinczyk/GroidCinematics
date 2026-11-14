# KOTM beasts

The living reference first (brain, attack kit, animations), then the overhaul analysis and designs it came from.

## KOTM beasts: combat brain, attack kit, animations

The 14 ported KOTM mobs (docs/THIRD_PARTY.md, `added/kotm`) are tuned as Cataclysm-tier bosses: aggressive, fast between blows, and built on big model-drawn
effects rather than particle trails. Owner's calls (2026-11-07): all 14 in one pass, the effects as our own entities (art copied from Alex's Caves and Ben's
Titans, both open licences), Cataclysm-boss difficulty.

### The combat brain (`KotmBeast`)

- Each beast lists its attacks in `registerAttacks` as `Attack(name, min, max, weight, cooldown, busy, ranged, enraged, run)`. Every tick the brain picks one
  the target's distance allows (from the body's edge), by weight, off cooldown, and holds `busy` ticks plus a breath (`attackGap`, 22 ticks).
- **Anti-cheese**: when the target is up high (5+ blocks), in water while the beast is not, or out of path reach, ranged attacks weigh four times as much.
- **Enrage** under half health, once: a roar, a shockwave, speed +25%, blows +20% (`dmg()`), gaps and cooldowns shortened, and the `.rage()` attacks open
  (each beast's mushroom-cloud ultimate).
- The originals' fixed clocks are gated off (`legacyClock()`); their moves are brain attacks now, beside the new ones. Every attack name also works with
  `/groid kotm move <name>`.
- Shared moves: `slamAt` (telegraph ring, then blast, shockwave, crater), `spikeLine`, `spikeCage`, `spikeStar`, `lob`, `shoot`, `slashAt`, `slashFan`,
  `slashRing`, `leapAt` (arcs onto the target, slam on landing), `lungeAt`, `diveAt` (fliers), `beamAt`, `nukeAt`, `spinFor` (the body turns; the animation
  holds the pose).

### Armour

Every blow of a KOTM beast (its own moves, the originals', the kit's, King Gumborah's, their projectiles) goes **75% through armour** (`KotmArmor`, a
LivingHurtEvent hook): the victim takes 75% as if unarmoured and 25% cut by armour as usual; protection enchantments still count after.

### Signature moves (2026-11-07, second pass)

Each beast has three or four moves no other has, built on its body and theme:

| Beast | Signature moves |
|---|---|
| Grugantuar | **rail lasers** (the two rails on its back swing over its shoulders, `k_rails`, and fire twin green beams it traverses after you), **rail mortar** (rails tilted up, eight shells lobbed, `k_mortar`), boulder hurl, reactor burst (a poisoned pool round it and three shockwaves) |
| King Gumborah | **gum beams** (its three-headed beam turned gum: pink, sticks whoever it hits, leaves gum pools), **gum bombs** (six lobbed from its three mouths, each leaving a sticky pool), **gum rain** while flying; and its own (1.5.48): **eagle drop** (grabs you, climbs, lets go), **toss** (all three heads grab a mob and fling it, tumbling), **crush**, **kick laugh** |
| Grumpzilla | sculk tendrils (a line of sculk spikes), sonic roar (walls of force and darkness), sculk pools (darkness and withering), deepslate boulder |
| Vissiyah | sky fire (beams of fire falling round you while she rises on her wings), lava spit (pools that burn), flame walls |
| Jet Oxuwar | rocket fists, air raid (a high leap firing down), afterburner (three dashes leaving burning ground) |
| Kinghog | blackstone boulder hurl, chest beat (four quakes, it grows stronger), magma eruption (a cage of magma spikes on a lava pool) |
| Dragan | saber boomerang (crescents out and back again), laser grid (five fixed beams fanned across the ground), pink sky beams |
| Anglopine | lure flash (blinds, then lunges), quill rain, burrowing spikes that follow you |
| Titanosalmon | geysers (prismarine bursts round you), tidal wall, whirlpool (pulls everything in, then bursts) |
| Nostarion | cherry grove (a cage of cherry trunks), petal storm (spiral rings of crescents), mana fall |
| Anguirus | crystal rain (amethyst falling from the sky), shell bowling (three lunges), amethyst prison |
| Nectra, Nectra (fish) | royal swarm (angry bees), honey / mana pools (slow and poison), stinger rain |
| Lucimus | constellation (a ring of sky beams, then the middle), halo (a ring of light and crescents), meteor shower (burning magma meteors that leave lava) |

Kit pieces added for them: `KotmZoneEntity` (pools: gum, honey, sculk, lava), sky beams (`KotmFx.skyBeam`), side-mounted beams (`.side()`, guns and
heads), fixed beams (`.fixed()`), boulder orbs (`.boulder()`), spikes of a chosen block (`pillarOf`). Spikes are now pointed shard clusters with the
block's own texture, blasts thin out when seen from inside, crescents leave a trail.

### Third wave (2026-11-07)

Three or four more each, on new kit pieces: `KotmVortexEntity` (a tornado that drifts after the target, lifts, spins and throws), `KotmArcEntity`
(lightning: struck from the sky or between points, chaining to the next foe), `KotmShieldEntity` (a dome: the beast takes no harm while it stands, then
it bursts), spinning beams (`spinBeam`, a full circle), frost pools (zone kind 4), and the moves `grab` (seize, hold overhead, hurl), `blink` (a portal
out and one behind the target), `fissure` (a lane cracks, then erupts), `march` (slams walking at the target), brood summons. New animations: `k_grab`, `k_brace`.

| Beast | Third wave |
|---|---|
| Grugantuar | tesla burst, homing missiles from the rails, grab and slam, energy shield (enraged) |
| Grumpzilla | atomic sweep (full circle), sculk fissure, marching quake, grab and crush |
| Vissiyah | brood (three hatchlings), fire tornadoes, inferno sweep, wing buffet |
| Jet Oxuwar | missile swarm, drill spin, grab and throw, sonic boom |
| Kinghog | bull rush (three charges), grab and throw, magma fissure, marching fists |
| Dragan | portal strike (from behind), pink sweep, pink lightning storm, saber guard (enraged) |
| Anglopine | quill tornado, spike rows, grab and slam, sand fissure |
| Titanosalmon | water spouts, frost breath (ice pools), grab and dunk, tidal charge |
| Nostarion | stampede, black hole, gate blink, petal shield (enraged) |
| Anguirus | shell shield (bursts in crystal), amethyst fissure, marching quake, crystal tornado |
| Nectra, Nectra (fish) | honey / mana tornado, antenna arcs (chain lightning), dive chain, royal guard (enraged) |
| Lucimus | holy lightning, holy sweep, light blink, celestial shield (enraged), light vortex |
| King Gumborah | lightning storm (bolts chaining in its three colours), gum wall (a ring of gum pools trapping the target) |

### The attack kit (`added/kotm/fx`, renderers `client/fx`)

| Entity | What it is | Art |
|---|---|---|
| `KotmBeamEntity` | breath beam from the mouth, turns after the target at a capped rate (outrun it), burns through armour, blows the ground apart where it lands | Alex's Caves Tremorzilla beams (green, tectonic red, retro violet), Ben's Titans Dagonzilla beams (blue, evolved pink), gold and orange turned from green |
| `KotmWaveEntity` | ring running over the ground, hits once as it passes, **only on the ground: jump it**, throws up real blocks | pulse textures, `wave_band` |
| `KotmBlastEntity` | swelling sphere; `nuke` adds the flash and the mushroom cloud, a crater and a big wave | pulse textures; AC's MushroomCloudModel ported to vanilla parts |
| `KotmOrbEntity` | lobbed or homing ball of power, goes off as a blast (and a wave if big) | pulse + beam inner textures |
| `KotmPillarEntity` | spike of the ground's own block erupting after a cracking warning, flings upward | the block's own model, `crack` decal |
| `KotmSlashEntity` | flying crescent, tilted by roll, cuts soft blocks | `slash` |
| `KotmTelegraphEntity` | ground warning ring or lane that fills before the blow | `telegraph_ring`, `telegraph_fill` |
| `KotmDebrisEntity` | a real block flung, gone on landing (nothing placed or dropped) | the block |
| `KotmPortalEntity` | standing gate (not used by a beast yet) | Ben's Titans titan portals |

Block damage happens only under `mobGriefing`, never to wither-immune blocks or obsidian. Textures: `tools/port_kotm_fx.py <alexscaves jar dir> <benstitans jar dir>`.

### Animations

`tools/gen_kotm_anims.py` rebuilds every KOTM animation file from the originals (saved once in `tools/data/kotm_original/`):

- **Smoothing**: keyframed channels become a monotone cubic through their keys (no jolt at each key, no overshoot), bounce/elastic/back eases become sine,
  sampled at 20 Hz. Molang channels and full-turn spins stay as written. Controllers blend longer (movement 7 ticks, actions 4).
- **New**: `walk`/`run` for the bipeds (hips roll and twist, chest counter-turns, arms swing, knees bend, head steadied, tail follows; a run for the
  quadrupeds), and the attack poses `k_slam`, `k_swipe`, `k_breath`, `k_stomp`, `k_leap`, `k_cast`, `k_spin`, `k_lunge`, `k_dive` from bone roles (`ROLES`).
- Check in Blockbench (MCP on :3000): `python3 tools/bb_kotm.py sheet out.png kc/gumpzilla k_slam:0.6 k_breath:2` or `strip out.png kc/gumpzilla walk 8`.

### Beasts

| Beast | Palette | New attacks (besides its own) | Ultimate (enraged) |
|---|---|---|---|
| Grumpzilla | blue | claw crescent, tail sweep, slam, stomp, atomic breath, spike line, echo orbs, crushing leap | cataclysm |
| Vissiyah | red | titan slam, tail whip, eruption, atomic breath, firestorm, meteor leap | inferno |
| Grugantuar | green | ground pound, shock stomp, piston lunge, rail cannon, missile volley, rocket leap | overload |
| Jet Oxuwar | orange | jet slam, copper quake, dash strike, thruster beam, rocket leap, flak barrage | core overload |
| Kinghog | red | ground pound, magma fists, eruption line, charge lunge, leap, fireball barrage | inferno |
| Dragan | pink | saber crescents, blade storm, impale lunge, pink beam, dive bomb, homing orbs | pink nova |
| Anglopine | gold | quill slam, quill spin, claw, spike field, leap, quill volley | earthshatter |
| Titanosalmon | blue | tidal slam, jaw swipe, breach stomp, whirlpool, hydro beam, bubble barrage | tsunami |
| Nostarion | pink | rearing stomp, antler charge, mana beam, blossom rain, leap | bloom nova |
| Anguirus | violet | shell spin, crystal spikes, rolling charge, body slam, crystal volley | crystal nova |
| Nectra (fish) | blue | wing gale, mana beam, dive, homing stingers | royal nova |
| Nectra | gold | wing gale, honey beam, dive, homing stingers | royal nova |
| Lucimus | gold | wing crescents, holy beam, dive, starfall | supernova |
| Vissiyah young | red | pounce; spit fire; dive and breath | (none) |
| King Gumborah | (its own) | its head beams blow out the ground, landings send a shockwave and crater, kicks fling a crescent and a ring | (its own) |

Health went up about 1.75x (Jet Oxuwar, Anguirus and Nectra more, being small), follow range to 112.
Dev frames: `-Pautoshot=kotmall [-Pkotmonly=kinghog]` films every move each beast has (read off the live entity; frames `kall_<beast>_<move>_<1-4>.png`). `./gradlew runClient -Pautoshot=kotmfx [-Pkotmonly=grumpzilla,vissiyah]` (third person, three frames per attack; the list is the signature moves). `/groid kotm move <name>` forces any attack, King Gumborah's gum moves too.


### King Of The Mobsters mobs (0.199.0, 2026-11-11)

Caligan, Skewdan and Titanoserpant from `KOTM-CaliganBetaUpdate.jar` (modid `kom`; the owner's picks from an audit of its twelve mobs: the Nectra family, Skate Swaguar, Pygro Scientist, Shadow Bee,
Rat Minion, Nectra Baby and Psych Wall were skipped). No taming, owners, sitting, riding, items or drops, as with the others. In the original each answered the blows it took by counting down to one of its
moves (procedures `CaliganAttack2` ...); the brain picks them here, each on its animation's own tick and with the original's animation, timing and damage as the base.

| Mob | 1.75x-ish stats | Moves (brain names, `/groid kotm move <name>`) |
|---|---|---|
| Caligan (5 x 12, fire immune; wakes from the mummy, `mummy-awake`, 72 ticks) | 1050 hp, armour 10, attack 26 | claw (attack), slash (attack2), double_slash (attack3, 22 and 60), buzz_saw, twister (40 at 35), flying_saw (20 at 65, lands on a marked spot), lazer (bolts at 22, 38, 54), shotgun (30), roar_wave (enraged). Plates twice at 66% and 33% (the original's green and dark blue Caligans: new skin, +4 armour, a dome). |
| Skewdan (4.2 x 5.5; the original's Skewdan Enemy, model `edit_skewdan`) | 900 hp, armour 10, attack 24 | claw (attack), swipe (attack3, 25), rend (attack4, 47 and 53), wing_sweep (attack2, 30), fire_breath (the mounted form's two-by-two fireballs), roar_slam, fire_nova (enraged) |
| Titanoserpant (2.5 x 3.8; wakes with `awaken`, random colour skin) | 1000 hp, armour 8, attack 22 | bite, claw (34), tail_whip (25), spin (28), sonar (the rider's sonar blast, three pulses), roar_shove, quake_rush (enraged) |

Not ported: Caligan Green, Dark Blue and the sitting and mummy entities as separate mobs (plating and the rise are phases of the one), the flying and chef Skewdans, the sleeping, defeated, water and tamed
Titanoserpants and their armour set, the player-key powers (radiation, sonar keys). Dev frames: `-Pautoshot=kotmall -Pkotmonly=caligan,skewdan,titanoserpant`. Hit timings are the original's tick numbers read
against each animation's length; judge them in game.

## KOTM combat overhaul: analysis and designs

The plan that replaces the shared-kit movesets of `docs/beasts/KOTM.md` (2026-11-10). That doc still describes the brain and the kit; this one says what
each beast becomes. Status per beast is at the bottom: a beast is only "done" once its moves have been watched in game.

### What is wrong now

Read off `registerAttacks` of the 13 brain-driven beasts (King Gumborah is its own port and already bespoke: left alone).

- **One moveset, thirteen palettes.** Every beast has the same eleven helpers of `KotmBeast` in its own colour:

  | Helper | Beasts using it | What the player sees |
  |---|---|---|
  | `nukeAt` (the enraged ultimate) | all 13 | the same mushroom cloud |
  | `beamAt` / `spinBeam` | 12 | the same mouth beam |
  | `leapAt` | 9 | the same arc, ring and blast |
  | `lungeAt` | 9 | the same lane and blast |
  | `lob` / `shoot` | 12 | the same glowing ball |
  | `slamAt`, `march` | 8 | the same ring, blast, wave |
  | `spikeLine/Cage/Star`, `fissure` | 10 | the same spikes in another block |
  | `tornadoes` | 8 | the same tornado |
  | `shield` | 7 | the same dome |
  | `grab` | 6 | the same hold and hurl |
  | `slashFan/Ring` | 9 | the same crescent |

  Sixteen to twenty attacks each, of which two to four (the originals' own) belong to the beast.
- **Nothing comes from the body.** A move is an effect spawned at the target. Where the target stands relative to the beast (behind it, at its flank, under
  it, above it) never matters; tails, jaws, tongues, antlers, rails and sabers hit nothing themselves.
- **Animations are nine role templates** (`k_slam`, `k_cast`...) shared by every skeleton, so two beasts doing "different" moves strike the same pose, and
  `k_cast` covers anything without a pose of its own.
- **One brain, no temperament.** All of them walk at the target with `MeleeAttackGoal` and roll a weighted die every 22 ticks. No beast holds a range,
  circles, ambushes, retreats, punishes or can be punished. A die with eighteen faces reads as noise: no combos, the same move twice in a row is allowed.
- **No counterplay beyond "walk out of the ring".** No openings, no interrupts, no terrain to use, nothing the player does changes what the beast does.

### What the reference mods do that we do not

- **Ben's Titans** (GPL-3.0; `Titan01AttackGoal`, `DagonzillaEvolvedAttackGoal`): attacks are picked by where the target is against the body
  (`LEFT_TAIL`/`RIGHT_TAIL`, `LEFT_STOMP`/`RIGHT_STOMP`, `LEFT_SCRATCH`/`RIGHT_SCRATCH`, `BITE`), the hit lands on the animation's own tick from the limb
  that swings, the body is several part hitboxes, legs are solved onto the ground, beams are a model with an end cap, big hits flash an impact frame.
- **Angry Tremorzilla** (no licence stated: technique only, nothing copied): every ranged attack is its own projectile entity with its own model and
  flight and landing behaviour (`RockEntity`, `CadmiumMissileEntity`, `ObsidianCannonEntity`, `FlameBreathEntity`...), not one orb recoloured.

Taken from them: positional selection, limb-timed hits, one modelled prop per attack. Art still comes only from the open-licence sources in
`docs/THIRD_PARTY.md` or is made here.

### New shared pieces (small, so the beasts stay distinct)

- **Brain**: an attack may carry a condition (`when`: target behind, at the flank, airborne, in a state of the beast's own), may chain into a named
  follow-up (`then`: a combo, short gap), and the last move used is not picked again while another is ready. Moves a beast no longer lists are gone
  from it: target is **six to nine moves each**, every one its own.
- **Stance**: how a beast holds itself between moves, one per beast (close and crush, hold a range, circle in the air, siege, ambush).
- **Props** (`KotmPropEntity`): one entity type drawing any Blockbench model under `geo/kotm/prop/` with its own texture, glow mask and animation; flies,
  falls, sticks where it lands, and runs the server behaviour its attack gives it. Every new projectile, hazard and held object is a prop with its own
  model, not an orb.
- **Openings**: each beast has one state in which it takes more harm, caused by its own moves, so a fight has a rhythm to learn.

`nukeAt`, `tornadoes`, `shield`, `grab`, `leapAt`, `lungeAt`, `march`, `fissure` stay in `KotmBeast` only until the last beast using them is rebuilt.

### The beasts

Each: what it is, what it has, what goes, what it becomes. "Keeps" are the original mod's own moves (already unique). Every new move names its model and pose.

#### Grugantuar: the siege engine
*Iron golem-titan with two rail guns folded on its back, piston arms, a guard. Slow (0.22), 900 hp.*
- **Now**: smash, uppercut, push, three sweeps, guard, a six second eye-beam drawn in particles; plus tesla burst, homing missiles, grab, shield, boulder,
  reactor burst, ground pound, shock stomp, lunge, rail cannon, missile volley, rocket leap, nuke. Only the rails are its own.
- **Goes**: everything in that second list.
- **Identity**: artillery that walks. It fills the ground with ordnance, then sets it off itself. Its guns make heat, and heat is the way in.
- **Keeps**: smash, uppercut, push, sweep, guard (reworked below), rail lasers.
- **New**
  - **Rail mortar, with duds**: shells are a model (`mortar_shell`); one in three buries itself nose-down and ticks. A dud goes off when the rail lasers
    cross it, when a smash lands within reach, when the Annihilator fires, or after 12 seconds. The minefield is its own making and its own trigger.
  - **Piston fist**: the forearm drives out on its piston to three times its length (pose `k_piston`, the middle arm and hand slide): a straight
    punch down a lane 13 blocks long that carries whoever it hits to the end of the stroke.
  - **Heat and vent**: rails, mortar and Annihilator add heat. Full heat forces a vent (`k_vent`: kneels, lids open, 4 s): scalding steam out of
    its back, and every blow it takes counts half again. Enraged, the vent ends in a purge ring.
  - **Siege stance**: with the target far or out of reach it deploys (its own `deployed` pose), stops walking and shells at twice the rate until the
    target comes inside 12 blocks. Deployed, blows from the front are cut to a third: go round.
  - **Guard counter**: struck hard while guarding, it answers with the push at once.
  - **Annihilator** (enraged; its `ability` pose): the eye beam as a real beam, fixed along the line it chose when the charge began, setting off every dud.
- **Stance**: siege. **Opening**: the vent.

#### Grumpzilla: the thing that hears you
*Sculk-grown saurian: jaws, a tongue of two bones, a four-jointed tail. Stronger at night. Slow, 1250 hp.*
- **Goes**: atomic sweep, fissure, march, grab, tendrils, pools, boulder, claw crescent, spike line, leap, cataclysm nuke.
- **Identity**: the Warden as a kaiju. It does not watch, it listens.
- **Keeps**: smash, crush, shove, atomic breath (the only mouth beam left among the saurians besides Vissiyah's fire), echo beam, sculk corruption.
- **New**
  - **Tail by position**: target behind or at the flank: the tail comes round on that side (`k_tail_l`/`k_tail_r`), hitting along its four joints.
  - **Tongue lash**: the tongue shoots out (`k_tongue`, the tongue bones stretched), sticks to the target and reels it into the bite.
  - **Listening**: its corruption spreads a sculk floor (zone) round it. Sprinting, jumping or landing a blow on that floor rings a `sculk_bell` prop
    that grows there, and a sonic boom goes to the sound, through walls. Sneaking is silent.
  - **Blackout**: a roar that puts out the light; for its length it only strikes at sounds.
  - **Dorsal charge**: before the breath its back plates light front to back (glow mask): strike the lit plates to break the charge and stagger it.
- **Stance**: slow advance, never runs. **Opening**: the broken charge.

#### Vissiyah: the last of her line
*The grown destroyer: wings, spiked tail of five joints, 11 blocks tall, 1750 hp. Her young grow by killing.*
- **Goes**: fire tornadoes, inferno sweep, flame walls, titan slam, tail whip ring, eruption spikes, firestorm lob, meteor leap, inferno nuke.
- **Identity**: an air and ground fight in turns, and a mother.
- **Keeps**: sweep, slam, quake, atomic breath, sky blasts, brood, the regeneration.
- **New**
  - **Strafing run**: she takes off (`fly`), crosses the field along a line over the target breathing straight down (a burning lane left behind), banks,
    comes back across it, lands hard.
  - **Tail spines**: the spines on her tail are loosed in a fan (`tail_spine` props); they stand where they land and she calls them back through
    whatever is between.
  - **Mending**: the regeneration becomes a visible act: she folds her wings round herself and heals 8% unless 60 damage breaks it.
  - **Brood guard**: her young fight beside her; each one killed in front of her sends her straight at the killer.
  - **Wing buffet** stays, but pushes toward the burning lanes.
- **Stance**: ground, air, ground. **Opening**: the mending, broken.

#### Jet Oxuwar: the pilot
*A copper mech with a captain in it: jointed arms, jets, a `sentry` pose. Light (650 hp), quick when it wants.*
- **Goes**: drill spin, grab, sonic boom, copper quake, thruster beam, rocket leap, flak, missile swarm, core overload nuke, jet slam.
- **Identity**: hit and run. It is never where it was.
- **Keeps**: punch, kick, flurry, launch, afterburner dashes.
- **New**
  - **Rocket fist**: the fist is a prop (`oxuwar_fist`) that leaves the wrist, flies, turns and comes back; while it is out that arm has no punch.
  - **Gun run**: hovers on its jets, circles the target once at height firing down its line of flight.
  - **Sentry**: plants (`sentry` pose) and becomes a turret with a plated front, tracking fast: only its back takes full harm.
  - **Lightning rod**: copper calls a bolt onto itself and carries the charge in its next three blows; standing in water with it is worse.
  - **Eject**: under a fifth of its health the captain bails: the mech walks on alone, dumb and furious, for its last stretch.
- **Stance**: circle and dash. **Opening**: the arm that is away; the sentry's back.

#### Kinghog: the brawler
*Hog Kong. Fists, 7.5 blocks of ape, turns what is near it, weak out of the Nether.*
- **Goes**: fissure, march, boulder, magma eruption, ground pound, crescent fists, spike line, lunge, leap, fireballs, inferno nuke.
- **Identity**: a fist fight that gets worse the longer it goes.
- **Keeps**: swing, punch, fling, feral, chest beat (rage), bull rush.
- **New**
  - **Combo**: jab, cross, overhand as one chain, each a fist's own hit, the third breaking the ground.
  - **The club**: tears a pillar out of the ground (a prop built from the block there), swings it three times with twice the reach, then throws it.
  - **Bull rush into a wall**: it breaks soft walls; a hard one stops it cold and it sits stunned.
  - **Grab** stays his alone: he picks the target up, beats it on the ground twice, throws it.
  - **Rage**: every chest beat is a stack: faster, harder, and shorter-sighted (fewer choices, more charges).
- **Stance**: close and crush. **Opening**: the wall stun.

#### Dragan: the duelist
*Four sabers on four arms, mandibles, wings, a buzz saw in its tail. It blinks behind those who hurt it.*
- **Goes**: pink sweep, lightning storm, shield, laser grid, sky beams, blade storm ring, lunge blast, mouth beam, dive bomb, orbs, pink nova.
- **Identity**: it parries. Everything it does is a blade.
- **Keeps**: swipe, impale, buzzsaw, whirl, the shotgun laser, the charge, the blink behind, the guard.
- **New**
  - **Four-saber strings**: upper pair then lower pair, three strings that end differently (impale, whirl, saw).
  - **Parry**: in guard it turns arrows back and answers a melee blow with the blink and a riposte.
  - **Saw disc**: the tail saw is thrown (`saw_disc` prop), runs along the ground, bounces off walls, and has to be caught again.
  - **Saber boomerang** stays, as the two upper sabers thrown (props), not crescents.
- **Stance**: circles at blade's length. **Opening**: after a string; while the saw is away.

#### Anglopine: the lure in the dark
*A horned, quilled roller with a light on a stalk. Sand.*
- **Goes**: tornado, spike rows, grab, fissure, quill rain, slam, spin ring, claw crescent, spike cage, leap, volley, earthshatter nuke.
- **Identity**: an ambush. You follow the light.
- **Keeps**: burst, flurry, stab, the roll.
- **New**
  - **The roll sheds quills**: quill props stand in its track; its roar fires every one of them at the target.
  - **Lure**: darkness, and the only light is the lure; the target is drawn toward it; a false lure (a prop) stands somewhere else.
  - **Burrow**: goes under sand or soil and comes up beneath the target.
  - **Bristle**: quills out: blows against it cost the striker.
- **Stance**: ambush, roll through, vanish. **Opening**: on its back after the roll hits a wall.

#### Titanosalmon: the tide
*A salmon with legs and arms, a four-jointed tail. Digs. Fast in water.*
- **Goes**: spouts, frost breath, grab, tidal charge, slam ring, jaw crescent, stomp, whirlpool ring, hydro beam, bubbles, tsunami nuke.
- **Identity**: it brings the water with it, and the water is its ground.
- **Keeps**: lash, gust, slam, dig, geysers.
- **New**
  - **Flood**: a tide zone spreads from it; in it the beast swims (fast, low) and others wade.
  - **Breach**: dives into the tide, is gone, comes up under the target and falls on it.
  - **Tail slap**: the tail's own hit, sending one wall of water down a lane.
  - **Spawn**: roe (`roe` props) laid in the tide that hatch into salmon unless broken.
  - **Jet**: a stream that does not hurt: it pushes, into the roe, the geysers, off the edge.
- **Stance**: in and out of its tide. **Opening**: stranded when the tide drains.

#### Nostarion: the grove
*A cherry stag: antlers, branches on its back, a heart of mana. Grows saplings, hates axes.*
- **Goes**: stampede, black hole, blink, shield, spike cage, petal ring, sky beams, stomp, beam, lob, leap, bloom nova.
- **Identity**: it plants the fight. The grove is its health.
- **Keeps**: gore, punch, bellow, gift of life, the axe grudge.
- **New**
  - **Saplings**: plants `cherry_sapling` props that grow in 8 s into trees; each standing tree heals it and roots whoever stands under it. Axes fell them fast.
  - **Antler toss**: lowers its head, scoops, throws upward (the antlers' own hit).
  - **Root snare**: roots hold the target until struck off.
  - **Petal drift**: a slow bank of petals crossing the field that hides everything in it.
- **Stance**: stays among its trees. **Opening**: every tree felled staggers it.

#### Anguirus: the digger
*Snifferous: an armoured sniffer, asleep until struck, thorned, opens pits.*
- **Goes**: shield, fissure, march, tornado, crystal rain, bowling, prison, spin ring, spikes, charge, leap, volley, nova.
- **Identity**: armour and earth. It does not come to you; the ground does.
- **Keeps**: stomp, bash, pit, pits, thorns, the sleep.
- **New**
  - **Sniff and dig**: snuffles (its `no`/`yes` head poses), marks the target, tunnels and surfaces behind it.
  - **Carapace**: plated above: blows from above or in front are cut; its belly shows only when a pit of its own tips it.
  - **Spoil**: what it digs out is thrown (a `geode` prop that splits into amethyst shards on landing).
  - **Back spines**: target behind it: the thorns go off backward.
- **Stance**: turtle, counter. **Opening**: tipped into its own pit.

#### Nectra: the hive
*The bee queen. Honey, poison, a last laugh at whoever kills her.*
- **Goes**: tornado, arcs, dive chain, shield, pools, stinger rain, gale, beam, homing stingers, nova.
- **Identity**: she does not fight alone and she does not fight clean.
- **Keeps**: scratch, sting, spin, poison cloud, the swarm, the last laugh.
- **New**
  - **Comb cells**: seals the target in a `honey_cell` prop: struck open from inside or by friends.
  - **Sting dive**: the stinger stays in the ground (prop) and seeps poison until she comes back for it; without it she cannot sting.
  - **Drones**: the swarm becomes ordered: a ring that closes, a column that chases.
- **Stance**: circles high, dives. **Opening**: stingerless.

#### Nectra (fish): the hexer
*The Calamity Nectra: mana, a pinning hex, forty rays from her antennae. Same body as the queen, so nothing else may be the same.*
- **Goes**: tornado, arcs, dive chain, shield, swarm, pools, stinger rain, gale, beam, dive, homing, nova.
- **Keeps**: hex, sting, double hit, the rays.
- **New**
  - **Sigils**: hexes are `hex_sigil` props on the ground: stand in one and you are pinned; she draws three and fires the rays down their line.
  - **Mirror**: three false queens; the true one is the one whose antennae glow.
  - **Antenna rays** come from the two antenna tips (the model's own beam bones), crossing where she looks.
- **Stance**: keeps her distance, blinks away from blades. **Opening**: the true queen struck among the false.

#### Lucimus: the constellation
*Four wings, tentacles, feathers, 1200 hp. Stars fall for it.*
- **Goes**: lightning, sweep, blink, shield, vortex, halo ring, meteors, crescents, beam, dive, lob, supernova.
- **Keeps**: bite, shove (heals it), burst, falling stars.
- **New**
  - **Constellation**: fallen stars stay as nodes; lines of light join them into a fence, then the figure closes.
  - **Tentacles**: the front pair seize and lift; it feeds on what it holds.
  - **Gate**: the unused portal entity: it fires into one gate and the beam leaves another.
  - **Eclipse**: the sky dims; what the stars lit is safe ground, the rest burns.
- **Stance**: high and far. **Opening**: breaking a star node breaks the figure and drops it.

#### Vissiyah's young
Left as they are apart from what Brood guard needs.

### Round two (2026-11-10): one more signature move each

Each a mechanic no other beast has, with its own prop (`tools/gen_kotm_props.py`, `round_two()`) and, where the beast had no fitting pose, its own pose
(`tools/gen_kotm_anims.py`). `-Pautoshot=kotmall -Pkotmmoves=<names>` films only these.

| Beast | Move | Prop | Pose | What the player does about it |
|---|---|---|---|---|
| Grugantuar | `spotter_flare`: a parachute flare drifts after the target for 10 s; a shell lands under it every 1.5 s | `grug_flare` | `k_mortar` | keep moving, or shoot it down (any projectile) |
| Grumpzilla | `sculk_bells`: three bells round the target shriek at whoever runs, jumps or swings near them | `sculk_bell` | `k_sow` | sneak past, or break them (3 blows) |
| Vissiyah | `pyre_snatch`: spits a pyre of stakes, snatches the target, carries it over the pyre and drops it in | `vissiyah_pyre` | `k_breath`, `k_snatch` | dodge the swoop, or deal 40 harm while carried |
| Jet Oxuwar | `grapple_claw`: claw on a cable; a caught target is swung twice round and hurled; a wall hit reels the mech there | `oxuwar_claw` | `k_hook` | sidestep the straight shot |
| Kinghog | `club`: gilded club torn from the ground, forehand, backhand, overhead (splits the ground, bursts pillars), then thrown | `kinghog_club` | `k_club` | stay under its reach between swings |
| Dragan | `guillotine`: X scar under the target, rises, drops on it, then cuts run out along the X | `dragan_cross` | `k_guillotine` | stand in a quarter between the arms |
| Anglopine | `antlion_pit`: funnel drags everything to a toothed maw that snaps; it erupts out of it | `anglopine_maw` | `k_burrow`, `k_emerge` | sprint up the slope |
| Titanosalmon | `bubble_net`: a ring of bubble walls closes round the target, then it rises jaws first through the middle | `salmon_bubble` | `k_dive`, `k_breach` | leave by the gap, or break a column (2 blows) |
| Nostarion | `bramble_wall`: rears; a thorn hedge rises behind the target; it follows with the antler toss | `bramble` | `k_rear` | cut through (axe: 2 strokes) |
| Anguirus | `slab_flip`: crack to the target, the slab under it is heaved and throws it to the beast's feet (then bash) | `earth_slab` | `k_heave` | step off sideways |
| Nectra | `hive_mound`: a hive that looses darting drones and mends her nearby, 30 s | `hive_mound` | `k_build` | break it (6 blows) |
| Fish Nectra | `doom`: a closing rune over the target bursts in 3 s unless it stands in one of her sigils (which pin it for the rays) | `doom_rune` | `k_doom` | choose: the doom or the rays |
| Lucimus | `orrery`: three worlds turn round the target's spot at 5/10/15 blocks, then meet in the middle | `lucimus_planet` | `k_orrery` | cross the rings between worlds; be out before they meet |

### Order and status

All thirteen brain-driven beasts are rebuilt to the designs above (Grugantuar, Kinghog, Grumpzilla in 0.188.0; the other ten and round two in
0.189.0). Round two was filmed in game (`-Pautoshot=kotmall -Pkotmcam -Pkotmmoves=...`, 2026-11-10): every move fires; the grapple (catch, swing,
release) and the pyre snatch (pyre, snatch, carry, drop onto it) were followed through in the log as well. Not yet judged: damage numbers and pacing
in a real fight, and the round-one moves of the ten later beasts beyond compiling and their poses in Blockbench.

`-Pkotmcam` films a stand-in husk from high to one side; `-Pkotmmoves` narrows the moves. A heavily loaded machine starves the integrated server
and the frames then land early in each move (the client keeps time, the server does not).

The brain is quicker for every beast (gap between moves 22 to 10 ticks, first move after 20). `-Pautoshot=kotmall` films with the beasts' own picking off
(`KotmBeast.brainOff`), six frames a move. Run Gradle on Java 17 (`JAVA_HOME=$(/usr/libexec/java_home -v 17)`): on a newer JDK the compile is forked into a
small worker and runs out of heap.

### Round three (2026-11-11): effects, colours, the brain's read, strikes

- **Effects**: every beast's blows, blasts, deaths, rages and signature moves are its own effect files (docs/VFX.md; `tools/gen_kotm_vfx.py`), in its
  own visual language instead of vanilla particle sprays and one tinted impact disc: Grugantuar sparks off iron, shell smoke, steam and green rail
  light; Grumpzilla sound made visible (nested arcs, ripples) and sculk; Vissiyah licks of flame, rising embers, scorched lanes; Jet Oxuwar jet
  exhaust and forked lightning; Kinghog dust, ground cracks and rage haze; Dragan swept saber crescents, X cuts and glints; Anglopine sand plumes,
  quills and a cold lure; Titanosalmon droplets that fall and splash, ripples, columns of water; Nostarion petals and leaves, roots and soil;
  Anguirus rock chips and ringing amethyst; Nectra honey, comb hexes and green poison; Fish Nectra runes and mana rays; Lucimus crisp star glints
  with trails; Caligan saw sparks and bandage dust; Skewdan wing gusts and soot-black fireballs (riding its orbs); Titanoserpant clean sonar pings.
- **Colours**: each beast has its own two (`vfxTint`, `vfxTint2`); five beasts no longer share the same blue.
- **Brain**: moves carry tags (`GAP`, `ANTI_AIR`, `CROWD`, `PUNISH`, `GUARD`); at each pick the brain reads the fight (backing off, airborne, behind a
  shield, just struck it hard, several foes, harm taken lately) and favours the moves made for it; a move is best in the middle of its reach; the
  move before last is less likely (no A-B-A-B). Still a weighted pick, read only when a move is chosen.
- **Strikes** (`tools/gen_kotm_anims.py` `env`): a short, large segment accelerates into its key (the blow lands at speed), the hold after it
  overshoots slightly and settles; wind-ups and recoveries ease. Key times unchanged, so the hit ticks still match.
- **Not watched in game yet**: all of the above compiles, the files are validated (`VfxFilesTest`), effects were judged in the editor's filmstrips
  and poses in Blockbench; placement on each body (offsets), sizes against the real models, and the brain's feel in a fight need the in-game pass.

### Round four (2026-11-11): the fight itself

Watched in game after 0.204.0 (the owner): the beasts were not aggressive, slow, hung back (Jet Oxuwar and Dragan never came within 5 blocks),
could barely keep a target, missed, and nothing stopped a player standing at their legs swinging. 0.205.0, in `KotmBeast` for all of them:
- **The chase** (`Engage`, in place of vanilla's melee goal, which gave up whenever a whole path failed): always comes on, straight at the target
  with no path, hops when stuck, stops inside its own reach and turns to face. Chase speed 1.5x its walk, 1.9x from over 10 blocks, more enraged.
- **Pressure**: in reach, half the gap between moves and its own blows (claws, jaws, fists, tails) favoured four to one over ranged moves.
- **No free swings**: in under it for a third of a second, or landing three blows from its legs in three seconds, gets a stomp (`k_stomp`,
  generated for every ground beast): on the stamp everyone within its footprint plus three blocks is struck hard and thrown clear. Telegraphed
  (13 ticks), every 3.5 s (2.25 s enraged).
- Jet Oxuwar and Dragan circle only at striking distance and only part of the time; Vissiyah's sweep is a real blow.
- **Still to do**: every attack that harms through a beam, wave, orb or cloud alone becomes a physical blow or a modelled thing (the list is with
  the owner for approval first); the fliers (Lucimus, Fish Nectra) still keep their distance by design.
