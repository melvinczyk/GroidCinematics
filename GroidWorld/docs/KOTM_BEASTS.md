# KOTM beasts: combat brain, attack kit, animations

The 14 ported KOTM mobs (docs/THIRD_PARTY.md, `added/kotm`) are tuned as Cataclysm-tier bosses: aggressive, fast between blows, and built on big model-drawn
effects rather than particle trails. Owner's calls (2026-11-07): all 14 in one pass, the effects as our own entities (art copied from Alex's Caves and Ben's
Titans, both open licences), Cataclysm-boss difficulty.

## The combat brain (`KotmBeast`)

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

## The attack kit (`added/kotm/fx`, renderers `client/fx`)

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

## Animations

`tools/gen_kotm_anims.py` rebuilds every KOTM animation file from the originals (saved once in `tools/data/kotm_original/`):

- **Smoothing**: keyframed channels become a monotone cubic through their keys (no jolt at each key, no overshoot), bounce/elastic/back eases become sine,
  sampled at 20 Hz. Molang channels and full-turn spins stay as written. Controllers blend longer (movement 7 ticks, actions 4).
- **New**: `walk`/`run` for the bipeds (hips roll and twist, chest counter-turns, arms swing, knees bend, head steadied, tail follows; a run for the
  quadrupeds), and the attack poses `k_slam`, `k_swipe`, `k_breath`, `k_stomp`, `k_leap`, `k_cast`, `k_spin`, `k_lunge`, `k_dive` from bone roles (`ROLES`).
- Check in Blockbench (MCP on :3000): `python3 tools/bb_kotm.py sheet out.png kc/gumpzilla k_slam:0.6 k_breath:2` or `strip out.png kc/gumpzilla walk 8`.

## Beasts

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
Dev frames: `./gradlew runClient -Pautoshot=kotmfx [-Pkotmonly=grumpzilla,vissiyah]` (third person, three frames per attack).
