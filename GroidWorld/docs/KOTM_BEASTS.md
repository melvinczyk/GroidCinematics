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

## Armour

Every blow of a KOTM beast (its own moves, the originals', the kit's, King Gumborah's, their projectiles) goes **75% through armour** (`KotmArmor`, a
LivingHurtEvent hook): the victim takes 75% as if unarmoured and 25% cut by armour as usual; protection enchantments still count after.

## Signature moves (2026-11-07, second pass)

Each beast has three or four moves no other has, built on its body and theme:

| Beast | Signature moves |
|---|---|
| Grugantuar | **rail lasers** (the two rails on its back swing over its shoulders, `k_rails`, and fire twin green beams it traverses after you), **rail mortar** (rails tilted up, eight shells lobbed, `k_mortar`), boulder hurl, reactor burst (a poisoned pool round it and three shockwaves) |
| King Gumborah | **gum beams** (its three-headed beam turned gum: pink, sticks whoever it hits, leaves gum pools), **gum bombs** (six lobbed from its three mouths, each leaving a sticky pool), **gum rain** while flying |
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

## Third wave (2026-11-07)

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
Dev frames: `-Pautoshot=kotmall [-Pkotmonly=kinghog]` films every move each beast has (read off the live entity; frames `kall_<beast>_<move>_<1-4>.png`). `./gradlew runClient -Pautoshot=kotmfx [-Pkotmonly=grumpzilla,vissiyah]` (third person, three frames per attack; the list is the signature moves). `/groid kotm move <name>` forces any attack, King Gumborah's gum moves too.

## Themed kits (2026-11-08)

Owner's call: every beast fights with moves built on its own body and theme; the shared moves (spikes, fissures, marches, grabs, slams, the old
waves) stay only as rare fillers (weight 1). The mushroom cloud is Grugantuar's alone (its reactor `overload`); every other beast has its own ultimate.

| Beast | Its kit | Ultimate (enraged) |
|---|---|---|
| Grumpzilla (Warden) | sonic boom (jaw open, rings of force down a line, darkness), jaw crunch (bite, hold, shake, spit), blind hunt (darkness; whoever moves gets a sonic burst, sneaking hides you), sculk bloom (rings of sculk pools, tendril cage), tail scythe | deep dark collapse (dark, pulled in, one arena-wide sonic shockwave) |
| Vissiyah | phoenix dive (lava ring on landing), searing wingbeat (crescents, burning lane), magma tail lash, sun breath | solar flare (magma rains, then a pillar of fire on the target) |
| Grugantuar | piston uppercut (launches you), tesla cage (four pylons arc), reactor vent (poison pools, venting blasts) | overload (the mushroom cloud) |
| Jet Oxuwar | afterburner charge (burning trail), lightning rod (chain lightning), turbine vortex | supersonic (five passes through the target, a boom each) |
| Kinghog | royal decree (three Piglin Brutes of his court), gold hurl, twin fists (lava where they land), barter bomb | nether throne (lava rings, his court, four quakes) |
| Dragan | saber dance (three fans then a lunge), rift cut (portal behind, one vertical cut) | thousand cuts (four portal-steps, sabers, pink beam down) |
| Anglopine | abyss maw (pulls in, then bites), quill barrage, sand ambush (sinks, bursts up under you) | angler's abyss (dark but the lure, sand drains in, quill star) |
| Titanosalmon | upstream leap (frost pools on landing), riptide (whirl and pull, burst), bubble prison (lifted, then slammed) | tsunami |
| Nostarion | antler toss, root snare (cherry trunks, held), spring bloom (heals, pools) | eternal spring (rings of cherry trunks, petals, pink light) |
| Anguirus | ball rush (three rolls), geode burst (amethyst ring shatters outward) | geode heart (dome, cage, chime, burst) |
| Nectra, Nectra (fish) | stinger lance (dive, poison), honey trap, hive call | queen's wrath (the hive, honey floods, stinger rain) |
| Lucimus | judgement (ring of light, then the middle), radiance (blinding flash) | dawnbreaker (a vast beam of light, rings out) |

Gaits: walk/run loops play at the rate the body moves (`strideSpeed()`, about the speed attribute; `runStride()`), a run at walking pace falls back
to the walk; lunges go off on contact (`dash`). Check: `-Pautoshot=kotmwalk` (attacks held, `KotmBeast.devNoAttacks`), `-Pautoshot=kotmall`.
