# Delve mobs: the waves

The mobs made for the Delve, wave by wave. The roster and where each fights: `docs/delve/ENCOUNTERS.md`.

## Delve wave 3: five new mobs for every dungeon (2026-11-13, in progress: five sets done)

The owner asked for five new mobs per dungeon (variants of normal mobs and new minibosses), on top of wave 2 and the Frozen pair, built straight
in Blockbench (no brief round). Each is a pack mob's own GeckoLib model, painting and animations, re-made for its set by `docs/MOB_ART.md`.

- Models: `tools/kin_models.py` (hosts from the pack's jars, `jar_hosts`), clips of ours: `tools/kin_anims.py` (editor values; written into the
  host's file at export). `python3 tools/bb_variants.py sheet|anims|export <id>`.
- Code: `memory/delve/kin/` (`Kin extends Foe`: friends with every dungeon foe, set-coloured ring telegraphs, stagger x1.4; `KinFoes` registry;
  `client/KinRenderer` at each mob's render scale). Wiring: `tools/wire_kin.py` (families, elites, lang), minibosses in `tools/make_encounters.py`.
- In game: `./gradlew runClient -Pautoshot=delvefoes "-Pfoesmatch=groidcinematics:(<id>|...)$" -Pdelvetheme=<set>`.

### The Ancient Keep (sculk) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| shriekwing | Shriekbat (More Critters) | normal flyer | 1.0 | hangs from the ceiling until you pass under or strike it, then dives; its shriek hastens every foe near and marks you (glowing, darkness). Shoot it while it hangs. |
| resonant_custodian | Ancient Custodian (More Critters) | advanced defender (elite) | 0.6 | soaks blows (a third gets through), the third rings a shockwave (jump it), then stands open 4 s taking double. Stop at two, or take the ring and punish. |
| echo_reliquary | Ossuary (Graveyard) | normal summoner | 1.5 | cannot move; every foe that falls near it is raised again as a glowing echo at half strength (three at most); its echoes die with it. Break it first. |
| hollowmaw | Sacraphague (Metus Oblita) | **miniboss** | 1.7 (+0.1 a meal) | the devour: jaws wide, it eats an ally in front of it (heals, grows, hits harder; three meals) or holds you and chews: hurt it by 5% while held and it chokes and reels. At half health it devours twice as often. |

### The Labyrinth of Asterion (bronze) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| aspis_twin_shield | Gladius (Enemy Expansion) | advanced defender (elite) | 0.62 | walks in behind two bronze shields: from the front a fifth of a blow, arrows glance; bashes. A heavy blow (8+) breaks the guard and it reels. Flank it. |
| stymphalian_harpy | Vampflyer (Enemy Expansion) | normal flyer | 0.75 | hangs back overhead and sheds a fan of five bronze feathers (wings rise first). Strafe across the fan. |
| bronze_cicada | Drone (Enemy Expansion) | normal support | 1.2 | a song-engine: while it sings (notes, ringing) every foe within 8 mends. Fragile; kill it first. |
| maze_scorpion | Scorpion (Enemy Expansion) | normal skirmisher | 1.2 | a lit line on the floor, then the sting comes down it (poison); three stings in 10 s and you are slowed hard. Step off the line. |
| arachne | Tarantula (Enemy Expansion) | **miniboss** | 2.2 | strings silk strands to the walls (four, 20 s each) that hold whoever walks into them; runs a strand at you when you stand near one; at half health sets the web alight (fire for 5 s) and fights faster. |

### The Dwemer Ruin (brass) — done

Hosts are Mebahel's own models in our assets (`kin_models.REPO`), so every added part is painted from that artist's faces; the Coffer Mimic grafts
Mebahel's Dwemer coffer whole onto the Dwarven Spider (`Variant.graft`).

| id | host (Mebahel) | class / role | scale | signature and answer |
|---|---|---|---|---|
| arc_spider | Dwarven Spider | normal disruptor | 1.0 | a coil mast with an arc ball. Two plant and string a crackling arc between their masts (sparks run the line for a second first); crossing it shocks and slows. Alone it sparks at you up close. Go round, or kill one end. |
| coffer_mimic | Dwarven Spider + Dwemer coffer | normal ambusher (skirmisher) | 1.3 | sits as a coffer, legs folded, silent (teeth show on the hatch rim). Wakes within 3.5 blocks, or by itself once its squad is gone (never holds a room shut); struck first, it wakes reeling. Bites, then gapes: its lit gut takes x2; shut, its plate turns 40%. Drops gold nuggets, sometimes an emerald. |
| dwarven_bellows | Dwarven Sphere | normal support | 0.85 | a forge bellows on its back; hangs back and pumps twice: hot steam mends constructs within six blocks (+3) and hastens them. Blows from behind x1.75; a 5+ one punctures it (no pumping for 10 s). Flank it. |
| crucible_guardian | Spider Guardian | **elite** brute | 1.0 | a crucible of molten brass on its back. Rears and pours a 6-block cone (smoke outlines it first) that leaves the floor burning for 5 s. Strike the crucible while it is tipped (an arrow, or 5+) and it spills on itself: burns, reels. Claws, leaps. |
| pressure_junction | Mebahel pipe works, rebuilt as a riveted boiler (Centurion brass) | normal hazard (ranged) | 1.4 | a steam boiler: brass drum, firebox glowing behind its grate, a pale gauge with a red needle, flanged mains with valve wheels. Never walks. Builds pressure (shivers, its mains puff), then blows steam jets out of both mains while turning: the jets sweep the room. Jump them or stand in close. Plating turns a third; a 4+ blow on the gauge (from in front) while it builds or blows bursts its valves: it stalls, x1.5. |

### The Dwemer redesign (0.269.0): six of our own mobs rebuilt in Mebahel's brass

Brass Roller, Bolt-Thrower, Arc Spider, Pressure Junction, Bronze Cicada and Brass Bowlder (the Bowlder is art only: no entity is registered) were
rebuilt from nothing in the Dwemer look: Mebahel's real brass ramp (read off his textures: 145,88,0 / 167,101,0 / 190,115,0 / 211,128,0 /
231,148,22 / 255,172,44 / 255,206,129 / 255,237,134), hand-painted face by face (soft sheen streaks, a lit upper-left, engraved seams,
framed plates with rivets, stepped spiral/fret/cross glyphs, verdigris only in the lowest seam), steel and dark iron as the second material,
lit amber lenses as the only glow. Bone names kept where code or the renderer reads them (the Roller's `body` rolls; `wall_l/wall_r`: the two wheels, which swing forward and grow 1.5x into the shield wall; `tools/dwemer_redesign/zcheck.py` finds z-fights
are its shield wall). Every move's clip is rebuilt (lengths and loop types as before).

Source: `tools/dwemer_redesign/` (3dixel-style models `roller.py bolt.py arc.py junction.py cicada.py bowlder.py`, the kit `dw.py`, the clips
`*_anim.py` on the helpers in `acore.py`). **The animations are Blockbench keyframes**: `python tools/dwemer_redesign/bbtool.py export <roller|bolt|arc|junction|cicada|bowlder>`
(Blockbench open with the MCP plugin) imports the model, writes every clip as catmull-rom keyframes in Blockbench's editor frame and exports geo
and animation with the GeckoLib plugin; `bbtool.py sheet` / `bbanim.py` render frames in Blockbench to check them. `build.py` only writes the first
geo/texture/glowmask (run it before `export`).

### The Copper Works redesign (0.270.0): five mobs rebuilt in cut copper

Rod Sentry, Coil Wisp, Verdigris Mite, Coppersmith and Patina Warden were vanilla models repainted; each is now a 3dixel model of its own
(14 to 31 cubes, cards for prongs, wings, crystals, legs, vines) on the **old rig** (same bone names and pivots: `build.py` asserts it), so the
animation files are untouched. Kit `tools/copper_redesign/cu.py`: hue-shifted copper ramps (plum shadows, peach lights), cut-copper courses with
a seam one tone down and rivets only in the light, verdigris only in low seams; leather, coat, iron, ceramic, deepslate, vine as second
materials; ember (furnace grate, the Warden's eyes) and electric (sparks, the Wisp's wings) as the only glow. The Warden's four weathering
textures are the same parts painted on the four stage ramps (`cu.STAGE`; `build.py` checks the atlas layouts match).
Rebuild: `python tools/copper_redesign/build.py [mob ...]`; preview `prev.py <mob> out.png [stage]`; `geoload.py` reads any delve geo back
into 3dixel parts (before/after sheets).

### The Toxic Caves (lead and waste) — done (reworked 2026-11-13)

The owner rejected the first Toxic pass (the Isotope Lugger on the Graveyard Ghoul and the Rod Slinger: "you cannot tell what they are
supposed to do"); they were cut with the Keep's Gibbeted and the unbuilt Ka Wraith. The second pass was rejected for its colours (host
paint re-hued into one muddy colour) and shapes (the slime's drum, the trooper); the third ("the same textures look lazy") asked for real
repaints: the slime is now the vanilla slime and the trooper Alex's
Caves' own suit and raygun, and every mob below is repainted with `Variant.recolor` (each colour class of the source's own shading laid on a designed hue-shifted ramp in
`variant_kit.PALETTES`: cool shadows, warm lights, full contrast, a share of the source's colour kept) and `Variant.grime` (dirt at hems
with a cause), its added parts painted with real blocks (`blk/<name>` in
`variant_kit.BLOCKS`: Alex's Caves' radrock, acid, uranium, sulfur, rusty barrel, hazard stripes; vanilla sandstone, gold, lapis), lit ones
with `blkg/`.

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| nuclear_slime | the vanilla slime (its own model) | normal melee | 2.0 (1.0 when small) | the vanilla slime, repainted from Alex's Caves' nuclear art: the gel in the acid's light greens (see-through, rendered translucent), a glowing core cut from the uranium block, dark eyes. Hops and lands hard; every landing leaves a puddle; striking it close up splashes you (poison). Dies into two small ones. |
| hazmat_trooper | Alex's Caves' hazmat suit (HazmatArmorModel, both armour layers) + Alex's Caves' raygun (RaygunModel, read by `tools/citadel_model_geo.py`) | normal ranged | 1.0 | the Toxic Caves' own hazmat suit and gas mask, in its own paint, carrying the AC raygun. Shoulders it: a thin green sight line slides after you (slower than a run), brightens, then the beam fires down it (burn, poison). Sidestep or break line of sight. Backs off when you close. |
| blistered_brute | Devolved (Metus Oblita) | **elite** brute | 1.6 | a beast broken out in three glowing waste boils (back, both flanks). Paws and charges in a line (a wall stuns it); snaps up close. An arrow pops a boil, a 5+ blow pops that flank's: the burst sprays everything near (its escort too), it rears, and it takes a third more for each boil gone. |
| fallout_fly | Fly (Enemy Expansion) | normal flyer | 1.6 | a round radrock sac hangs behind it, waste showing through its sides. Marks the floor under you (a tightening ring) and drops a glob there: a splash and a small pool. Keep moving. |
| sulfur_shellback | Dripper (More Critters) | normal support | 1.0 | crouches among its allies and fumes: Resistance to every foe within 5. Crouched it turns a third, but one 6+ blow cracks the vent (no fuming for 10 s, it reels). |
| fallout_incarnation | wave 2's model (Incarnation, Metus Oblita) | **miniboss** (`toxic_fallout`) | 0.9 | lobs three globs onto tightening rings (each leaves a pool), calls Fallout Flies (three at most), swipes after a tell. **Meltdown** at 70% and 35%: a ring closes on it from 7 blocks; deal it 8% of its health first and it reels open, else it detonates (16, poison, pools). |

### The Cursed Tomb (sandstone, linen, lapis) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| sarcophagus_bearer | Petriman (Enemy Expansion) | normal defender | 1.1 | a tomb guard turned to stone (the Petriman's own paint) carrying a sarcophagus lid of Cataclysm's glyph sandstone with gold bands, a gold mask and a lapis nemes. From the front the lid takes the blow (arrows stop) and cracks; broken, it reels and fights bare and faster. Drives the lid into you: thrown back, and pinned a moment if a wall stops you. |
| sarcophagus_crab | wave 2's model (Giant Crab, Not So Shrimple) | **miniboss** (`tomb_crab`) | 1.0 | the lid shell turns blows from behind (60%), its face is soft (x1.25). Claw slam ahead (a ring first), side kick, cursed sand (a ring tightens on you: rooted 1.5 s, weakened). At half health it heaves the lid and throws sand twice as often. |

The Tomb has two new here: the Canopic Priest and the Mummy Revenant were cut (owner 2026-11-13: the priest "awful", and no more mobs on
the Graveyard Revenant), the Ka Wraith before it was wired. The Crab keeps its own blue shell now, its lid in real gold and lapis.

Shared: `kin/Pools` (waste pools on the floor). The nametag rule now covers every `groidcinematics:` mob everywhere (`DelveAmbience.nameTag`; a
Soul Clone keeps its owner's name). `-Pautoshot=delvefoes` first logs every mob type of ours with no lang name (`[lang] missing ...`); the
16 it found (the Mebahel ports, the Asterion Minotaur, Azazel's Gem Copy and Mirror Chariot) are named in `tools/wire_kin.py` (`MISSING`).

### Left (wave 3)

Frozen, Copper, Stone Labyrinth, Magnetic, Sanctum and Draugr still need their five; the Keep is at four after the Gibbeted's cut, the Tomb
at two. Next by thinness: Copper (Patina Warden), Magnetic (Degausser, Observer Array), Stone (Wallwright).

**The bar the owner set (2026-11-13):** a mob must read at a glance as what it does. Pick a host whose own shape already says the job, add
few large parts that each depict something (a lid, a raygun, a boil), and never re-shaded scraps on boxes. Keep the host's own paint;
paint added parts with real blocks in their own colours (`blk/`); never re-hue a host into the set's colour. Use the pack's own art for
what it already has (the hazmat suit, the raygun, the vanilla slime). Compare beside the host.

**Every wave-3 mob is repainted the same way (2026-11-14):** the Keep, Asterion and Dwemer sets on their materials' hue-shifted twins
(`kin_models.repaint`, `v.p.hs`), reviewed one mob at a time over three passes (Blockbench sheets twice, then the in-game lineup);
docs/MOB_ART.md, "Repainting a host".

### The Copper Works — done (2026-11-14)

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| patina_warden | the vanilla iron golem (its model and paint) | **miniboss** (`copper_patina`) | 1.1 | a golem cast in copper, painted on the copper blocks' own four stages (four textures), its vines kept, a vanilla lightning rod on its back, a furnace grate glowing in its chest. Starts bright copper: fast, soft. Every 12 s its plates weather a stage (armour up, speed down; its slams leave patina: slowness by stage). An axe blow scrapes it back a stage (it reels). Oxidized for 6 s, it raises the rod: 2 s of gathering storm (a ring closes), then the strike on and round it (10, fire) and it is bright copper again. |

The Foundry Warden and Rivet Huntsman (wave 2) were judged below the bar on sight (a stacked head, checker mail; a plain skeleton archer) and
are not wired.

| id | host | class / role | scale | signature and answer |
|---|---|---|---|---|
| coppersmith | the vanilla vindicator (its model; grey face kept, coat repainted leather) | normal support | 1.0 | goggles, a copper apron, a cut-copper hammer. Waxes the hardest-pressed fighting ally (Resistance, 10 s; a waxed Patina Warden stops weathering a while); hammers up close. Kill it first: it is soft. |
| coil_wisp | the vanilla allay (cast in copper, wings lit electric) | normal flyer | 1.6 | flits round you, crackles a second with its arms raised, then a bolt that jumps on to one more foe close by. Fragile; keep apart. |
| verdigris_mite | the vanilla silverfish (on the oxidized copper's colours) | normal swarm (skirmisher) | 1.0 | come in threes, fast; each bite also wears every armour piece you wear. Sweep them early. |
| rod_sentry | a vanilla lightning rod on a cut-copper pedestal | normal hazard (ranged) | 1.0 | never moves: marks your spot (a ring closes for 2 s while the rod shivers), then calls a bolt there (8, fire). Keep moving; break it. |

### The Magnetic Caves (galena, scarlet and azure) — done (2026-11-14)

| id | host | class / role | scale | signature and answer |
|---|---|---|---|---|
| observer_array | three Alex's Caves Notors on a galena-brick ring (iron hub and spokes, the lower two energized) | **miniboss** (`magnetic_array`) | 3.0 | turns where it stands; from each side eye a knee-high line of lightning runs 8 blocks out across the floor and sweeps the room (jump it). The top eye aims a second and fires a bolt. Each third of its health blows out an eye (the right sweep, then the left); with one eye left it turns faster and fires twice as often. |
| degausser | Alex's Caves' Notor (a field coil hugging its body, an azure lens set in it) | normal support (flyer) | 2.5 | throws a field on one fighting ally (an azure line shows it): arrows glance off that ally and nothing knocks it back. Any blow on the drone breaks it. |
| repulsor | Alex's Caves' Teletor (a neck column joining its body to the magnet frame, a two-pole emitter) | elite disruptor | 0.85 | draws its magnets back (a ring opens round it for a second), then a repelling blast throws everyone within 6 blocks back hard. Step out as the ring opens; close in after. |
| lodestone_shulker | the vanilla shulker (galena shell, a polarity core) | normal ranged | 1.0 | shut, it turns four fifths of every blow; it lifts its lid to send a slow homing orb (3 s: stung and slowed). Strike while the lid is up. |
| ferrous_hound | the vanilla wolf (galena fur, a horseshoe-magnet collar round its neck) | normal skirmisher | 1.1 | circles and pounces; iron draws it: against iron or chain armour it runs faster and bites harder. |

Alex's Caves' own magnetic mobs convert with `tools/citadel_model_geo.py` (`kin_models.ac_host`). The owner judged the first Magnetic sheets
"not connected and not well modelled": parts were placed by guessed coordinates. Every one was then measured (`wave2_models.wbox`) and
seated: the Array's eyes on the ring line, a continuous sixteen-segment ring, spokes from hub to eye; the Degausser's coil touching its body;
the Repulsor's frame joined by a neck column; the Hound's collar round its neck.

### Wave 3c: ports (2026-11-14)

The owner scrapped the session's hand-built Jackal, Scarab, Ward and Stalker ("awful") and asked for the thin sets instead, from other mods' mobs:
both instances' mods were surveyed (renders of every candidate as shipped, `build/host_survey/`), the owner picked these, and they are ported whole
(`tools/port_kin.py`: the source's own model, painting and animations; clips of ours only where the source has none for a move). **Rule
(owner 2026-11-14): show every model before animating or coding it.**

| id | source | set, class | signature and answer |
|---|---|---|---|
| copper_reanimate | F&F Reanimated | Copper Works, elite brute | charged, it runs at you; in reach it raises its arms (a ring opens, sparks gather) and discharges a slam round it, then sags drained 3 s (x1.5) and fights on foot with plain slams for 6 s before it recharges. A bolt falling near it (a Rod Sentry's) recharges it. Step out of the ring, punish the drain, keep it off the rods. |
| banshaa | F&F Banshaa | Ancient Keep, flyer | rears a second, then wails down a 35° cone for 3 s: darkness, slow, chip damage, only where it can see you. Hide behind stone, or strike it as it rears (4+) to cut the wail. |
| shackled | F&F Shackled | Frozen Prison, melee | chained to where it rose (7 blocks; the frost chain shows when it strains); claws in reach, hurls its chain down a telegraphed line and hauls you in. Fight from beyond the chain or step off the line. |
| frost_seer | F&F Seer (snow) | Frozen Prison, ranged | lays a frost rune where you will be in 1.5 s (your velocity), ice bursts there (freeze, slow). Change direction; it is frail and keeps its distance. |
| snowflake_spider | More Critters | Frozen Prison, skirmisher (pairs) | leaps at where you stand, a ring closes while it flies, lands in rime. Step out; it is fragile. |
| prison_sentinel | E&I Ice Sentinel (our Memory Hall port's model, 0.55) | Frozen Prison, **miniboss** (`frozen_sentinel`) | hammer, stomp (ring), spin then dizzy 2 s (the opening), ice shield (front immune, back x1.5, turns slowly), under half: spike rain on five rings. |
| ghastly_general | F&F Ghastly General | Draugr Barrow, **miniboss** (`draugr_ghastly_general`) | raises two draugr (three under half); a ghost (x0.5) while any stands; soul-skull fan; blinks behind you after soul fire gathers there, then cuts. Kill the guard, turn on the soul fire. |
| magma_watcher | E&I Magma Watcher | Dwemer Ruin, hazard | never moves; heats 1.5 s, vents a fire ring out to 7 blocks (jump it), cools 3 s open (x2). |
| shock_cube | More Critters Shock Cube | Magnetic Caves, disruptor | charged (frames crackle; melee blows shock you back, half gets through) until it drifts into reach, then bursts round itself (ring first), 3 s dull (x1.5). Strike it dull; arrows are safe. |

Filmed with `-Pautoshot=kinfight "-Pfoesmatch=<regex>"` (each mob alone against a still player; `[kinfight]` move lines, `[autoshot] struck by` hits): all nine start their moves and land them (2026-11-14).

## Delve miniboss wave 2: twenty transformations on new hosts (in progress, 2026-11-13)

The owner asked for 20 more miniboss variants: full transformations (not recolours) on pack mobs no delve used before (the crab and the
lobster among them). Branch `claude/delve-miniboss-wave`.

### Done

- **Hosts** (`tools/jar_hosts.py`): GeckoLib models read straight from their mods' jars, with their own textures and animations.
- **Models** (`tools/wave2_models.py`): each host's own model and paint, re-shaded bone by bone onto its set's materials, with symmetric parts
  kit-bashed from the host's own faces. `at()`/`at2()` place parts by where they are drawn (Blockbench's convention for rotated bones: x mirrored,
  angles (-x, -y, z), ZYX; checked against Blockbench's own bounds), `top()` roots parts on a surface, `asymmetric_world()` checks symmetry.
- **Rendered** in Blockbench (`python3 tools/bb_variants.py sheets <dir> <id ...>`); sheets in `run/screenshots/wave2/`.
- **Exported** with the GeckoLib plugin: `assets/groidcinematics/{geo,animations,textures/entity}/delve/<id>`. Each keeps its host's
  animation file (bone names unchanged); every animated bone exists in the geo.

| id | host (mod) | set | render scale / hitbox (planned) | signature mechanic (planned) |
|---|---|---|---|---|
| sarcophagus_crab | Giant Crab (Not So Shrimple) | Tomb | 1.0 / 3.0x2.2 | its lid shell: hits from behind -40%, to the face +25%; a thrown sand ring roots and curses |
| mummy_revenant | Revenant (Graveyard) | Tomb | 1.4 / 0.9x3.0 | fake death at half health (fake_death), rises healed unless struck 3 times while down |
| sump_crayfish | Crayfish (Not So Shrimple) | Toxic | 0.8 / 3.0x2.4 | claws, slam leaving acid pools, acid spit (snipe) |
| fallout_incarnation | Incarnation (Metus Oblita) | Toxic | 0.9 / 1.6x4.0 | meltdown (explosion clip): break it with 8% of its health or it detonates |
| sludge_purgeraux | Purgeraux (Enemy Expansion) | Toxic | 1.0 / 1.3x3.4 | puke cone; a sludge trail below half health |
| lodestone_maneater | Maneater (Not So Shrimple) | Magnetic | 0.8 / 3.4x2.6 | magnetize: drags you in (harder in iron armour), then bites; ram |
| gaol_carnager | Carnager (Skarrier) | Frozen | 0.85 / 2.4x3.5 | shackle: tethered within 8 blocks until you hit it twice; destroyer strike |
| rime_brutehound | Brutehound (Metus Oblita) | Frozen | 1.5 / 1.6x2.4 | frost breath cone (sitting as wind-up); pounce |
| foundry_warden | Imp Guard (Realm RPG) | Copper | 1.5 / 1.3x3.0 | overheats after three landed blows: vents a fire ring and is exposed |
| rivet_huntsman | Huntsman (Enemy Expansion) | Copper | 1.3 / 0.8x3.0 | rivets pin you briefly and stay as caltrops; dodges back when you close |
| labyrinth_arataurus | Arataurus (Metus Oblita) | Stone | 1.3 / 1.6x3.0 | turns to stone (immune) until a heavy blow cracks it; fumes |
| wall_colossus | Servus Colossus (Metus Oblita) | Stone | 0.7 / 1.6x4.0 | tongue strike drags you in, then crush |
| hush_dragger | Dragger (Skarrier) | Keep | 1.5 / 1.1x3.0 | your noise fills its bell; at full it tolls (darkness, shockwave); drags |
| bronze_gorespawn | Gorespawn Knight (Metus Oblita) | Asterion | 1.5 / 1.0x3.1 | oracle: a ghost circle shows its next strike; a raised shield then staggers it |
| candle_curatrix | Curatrix (Metus Oblita) | Sanctum | 0.85 / 1.1x3.6 | candle ward (half damage) snuffed by projectiles; soul bolts |
| soul_lich | Lich (Graveyard) | Sanctum | 1.1 / 1.1x3.6 (0.6 was smaller than a player: MOB_ART rule 26) | second phase at half health (phase_two clips); summons; corpse spell |
| barrow_reaper | Reaper (Graveyard) | Draugr | 1.9 / 1.0x2.7 | blinks behind you (spawn clip); scythe sweep |
| cairn_troll | Troll (Enemy Expansion) | Draugr | 1.5 / 1.2x3.2 | stone skin (petrified) regenerating until cracked; roar |
| brass_bowlder | Bowlder (Skarrier) | Dwemer | 1.2 / 2.2x2.8 | spin, then vents steam and is exposed; rolling charge |

### Left

1. Java: a shared base (`memory/delve/wave2/Hosted extends Foe`: element status, hazard zones, tethers, telegraphed bolts, wards, stone skin), the
   20 classes on their hosts' clip names, a registry and renderer (like `draugr/DraugrFoes` and `BarrowRenderer`), registered in `GroidCinematics`.
2. Kits and rosters: a `v(...)` line each in `tools/make_encounters.py`, ids in the sets' `minibosses`; `EncountersTest` (`OURS`).
3. Credits for each host mod's art in `docs/THIRD_PARTY.md`.
4. In game: a lineup and a fight per mob (`-Pautoshot=delvefoes -Pfoesmatch=...`), screenshots, then build, version, merge, tag.

### Review (2026-11-13)

Judged against the miniboss bar (section 3): seven stay minibosses, one is on hold, twelve are
reclassified (elite, advanced or normal), and every kept one has art fixes listed there before it is wired.

#### Repainted (2026-11-13, MOB_ART rules 19-27)

The seven kept minibosses, re-shaded onto the set palettes and checked with `python3 tools/palette_check.py <id>` (all pass), sheets in
`run/screenshots/wave2/`: Sarcophagus Crab (lapis faience for the purple), Fallout Incarnation (lead and radrock body, ochre hazmat hoods, waste
green only in its rods and core), Gaol Carnager (dark hide, iron, frost only on its blades and hoar on its arms, a soul-cold lantern), Labyrinth
Arataurus (granite with moss grown in its darkest seams, pale horn, an amber-lit slab), Hush Dragger (deepslate with a pale polished face; the bell
rebuilt as its focal part, flared crown to lip in verdigris bronze), Bronze Gorespawn (a full bronze ramp over mazesteel, brick-red crest and kilt),
Soul Lich (render scale only). New ramps in `variant_kit.RAMPS`: lapis, lead, radrock, ochre, brick, mazesteel, hide, granite, deepslate, amber.
`wave2_models.seams()` grows moss (or rust, soot) in a material's darkest painted step. **Skin rules match a bone or its ancestors, first rule
wins: list heads and limbs before `body`**, or the body's rule paints them (it did, on three of these).

Still to do for the twelve reclassified ones: their art fixes (DELVE_MOB_ECOSYSTEM.md, section 3) and their wiring as elites and families.

## Frozen Prison wave: the Frostbound Prisoner and the Cellmaster (briefs, 2026-11-13, not built)

The first designs under the miniboss bar and colour rules in `docs/MOB_ART.md` (rules 19-27, "What a miniboss is"); the case for them is (section 5: the Frozen Prison has two real minibosses and nothing that uses its prisoners). These are the
briefs MOB_ART asks for before any model: approve or change them, then Blockbench.

References: `frozen_wave/references.png` (both hosts as they ship, the Cataclysm art the new parts come from, the set palette).

**Lore** (canon, `lore/GROID_LORE_BIBLE.md`): the Frosted Prison was Maledictus's; Helvar bargained for it to store his undead, "the kept", and
filled it. The Prisoner is one of the kept still frozen in; the Cellmaster is their keeper. *The keeper is new flavour, not canon: approve it or
name another.* Neither is Maledictus (the set's boss).

**One family** (MOB_ART rule 27): both are Cataclysm draugr, the Prison's own mobs, so both keep the family's anchor: the dark iron helm with
its antler spikes, the rotted red-brown wrappings with ragged pale hems, the cyan eyes. The set palette adds black steel, rime grey and frost
at the edges.

---

### 1. Frostbound Prisoner (normal, melee; the set's "Prisoners" squad)

**Concept.** One of the kept, still half inside the block of ice it was frozen in, shuffling out of its cell.

**Host.** `cataclysm:draugr` (Java model, converted: `variant_kit` host `c_draugr`), render scale 1.0, hitbox about 1.1 x 2.0 while encased.

**Silhouette change.** Its torso and both arms are locked in a rough block of ice from hips to shoulders, arms pinned crossed inside it; the
head pokes out of the top, bowed; the legs are free. The block is not a box (rule 11): a 12x14x10 core crossed by a 14x12x8 and a 10x12x12,
with icicle teeth along its bottom edge (the hem, rule 8) and two or three shards jutting from the shoulders (mirrored). Three painted crack
stages on the block (shown by state: whole, cracked, splitting). Freed, it is the plain draugr silhouette with ice still clinging to its
forearms and shins, which tells you it was a Prisoner.

**Materials** (rules 19-21, 27). Dominant: the host's own rotted wrappings and iron, re-toned only toward the set (wrappings to a duller
red-brown, never a new hue), about half of what you see. Secondary: the ice, painted from the frost layer of Cataclysm's own
`frosted_stone_bricks` (its artist's frost: white over blue-grey, soft steps), cropped and nine-sliced onto the block, about a third.
Accent: the helm's iron. Glow: its own cyan eyes, nothing else (one point).

**Signature and answer.**
- Encased: slow (about 0.6x), takes a fifth of damage, attacks by shouldering into you with the block (a short shove, small damage).
- Fire (fire aspect, flame, burning, lava) or heavy blows (a hit of 8+) crack it: whole, cracked, splitting, then it **shatters** (shards
  burst, the ice-shard sound) and out comes a **feral** prisoner: fast (about 1.4x), fragile (what health it has left), a lunging two-swipe
  combo.
- Answer: break it when you are ready for it, or walk away from it. In a squad, the encased ones are a slow wall you can leave for last.

**Animations (12).** encased: idle (a sway, the head turning), shuffle walk, shoulder shove (wind-up, shove, recover), crack (a shudder at each
stage), shatter (the burst out, arms flung wide). Feral: idle, run, lunge combo (two swipes), hit, death; encased death (the block topples).

---

### 2. The Cellmaster, Keeper of the Kept (miniboss)

**Concept.** The gaoler of the kept, chained to the prisoners he guards: while they are kept, so is he.

**Host.** `cataclysm:royal_draugr` (Java model, converted: host `royal_draugr`; demoted from miniboss under the bar, so its body is free for
this). Render scale 1.5 (about 3 blocks tall; rule 26). The host's one-sided gold shield is hidden (rule 10).

**Silhouette change.** Taller, and longer: a black-steel coat to the shins over the Royal Draugr's frame, its hem ragged and frosted; a
collar yoke across the shoulders from which **three chains** run down his back and out across the floor (a centre one and a mirrored pair);
a ring of keys at each hip (a pair); a soul lantern hung at the centre of his belt; the antlered helm kept, with a black-steel crest
added. He walks hunched, the chains dragging behind.

**Materials.** Dominant: black steel, from Cataclysm's own `black_steel_block` faces (dark iron with its rivet border), about 60%. Secondary:
the Royal Draugr's own gold trim and red-brown wrappings, muted (rule 20: the source's gold stays as painted, but only on trims), about 30%.
Accent: frost on the coat's hem and the chains' upper edges. Glow: the lantern (soul cyan) and the eyes: two points (rule 7). Chain links
are Cataclysm's `chain_of_soul_binding` item sprite built as sprite-row cubes (rule 8), its soul purple re-toned to soul cyan and **unlit**;
the keys are its `strange_key` sprite the same way.

**Signature: the chains** (rules 22: the chains and the prisoners are the focal parts).
- The fight starts with **three Frostbound Prisoners**, encased, set round the arena, each chained to his yoke (tethers drawn as chains, the
  same tether code as the Gaol Carnager's).
- While any chain holds, **three quarters of every blow on him runs down the chains** into the prisoners' ice (a pulse of soul light along the
  chain, VFX not paint): hitting him slowly cracks them, hitting them directly is faster.
- A prisoner's ice breaks: its chain snaps, **he staggers** (the Delve's stagger: 3 s, blows x1.5), and that prisoner wakes feral.
- Last chain gone: **Unkept**. He tears the chains from his yoke and fights with them as a flail: faster, longer reach, no more shield.
- Answer: free them one at a time and kill each feral before breaking the next; or pour everything into him and face three ferals at once.

**Moves** (his own; a light BossKit layer on top only rarely, like the Draugr wave's `every=160`):

| move | tell | answer |
|---|---|---|
| chain sweep | he plants and swings the chains round him low (a ring of frost dust at ankle height) | jump it |
| lantern flare | he raises the lantern; it brightens over a second | look away or leave the cone: blindness and slowness |
| key cast | he flings a key ring at you; a ring of frost under you tightens | step out or be rooted 1.5 s |
| haul (Unkept only) | he winds a chain back over his shoulder | sidestep the line; it drags you to him |

**Distinct from the Gaol Carnager** (signature register, DELVE_MOB_ECOSYSTEM section 6): the Carnager chains *you* to *it*; the Cellmaster is
chained to *others*, and you choose when to break them.

**Animations (16).** intro (he lifts the lantern and the chains go taut), idle, idle looking at a prisoner, walk with chains dragging, run
(Unkept), chain sweep, lantern flare, key cast, chain snap stagger (one each for left, centre, right chain), Unkept (tearing the chains free),
flail combo, haul, hit, death (he falls to his knees, the lantern rolls).

---

### Build order once approved

1. Models in Blockbench (`tools/frozen_models.py`, registered with `bb_variants.py`): sheets beside their hosts (rule 24), symmetry check,
   `palette_check.py`, crack stages, then animations (`frozen_anims.py`), frames at start, strike, end. **Shown before any Java.**
2. Java on the wave-2 `Hosted extends Foe` base: tethers, damage redirected along chains, the shatter state; the Prisoner as a Frozen family
   (melee, cost 2) and the Cellmaster in the set's minibosses and guardians; `EncountersTest`.
3. In game: `-Pautoshot=delvefoes -Pdelvetheme=frozen`, a fight each, screenshots.

Credits: Cataclysm (L_Ender) art for both models and their parts goes in `docs/THIRD_PARTY.md` with the wave.

### Round 1 models (2026-11-13; approved briefs: keeper lore, 75% redirect, Cataclysm frost)

`tools/frozen_models.py` (`frostbound_prisoner`, `frostbound_prisoner_freed`, `cellmaster`), sheets in `frozen_wave/models_v1.png`. Symmetry
check clean, `palette_check.py` passes both. Not exported, no animations yet: shown first.

- **Prisoner**: block = core, wider shoulder slab, narrower hip slab, shoulder chunks; faces are the helm's calmest faces re-shaded light onto a
  new pale `glacier` ramp (a new `calm` style: smooth pick, steps 3-6), because Cataclysm paints no ice body; its frost (the frosted bricks'
  cap with see-through drips) caps the block. Crack stages: Minecraft's breaking overlay (stages 2 and 5) darkened blue on the big faces.
  Freed: ice cuffs on forearms and shins. The host's antlers are unequal: the larger one mirrored on both sides.
- **Cellmaster**: Royal Draugr neutral-posed; its one-sided gold pauldron gone, black steel pauldrons with a gold rim on both; black steel
  mantle, back and side coat panels (tails on their own bones), frosted hems; three chains of bright iron links down his back; strange keys at
  both hips; a soul lantern at the belt.
- **Known weak points to judge**: from a distance the chains read as stripes more than links; the keys' teal gem is busy beside the lantern
  (rule 22); from the front he is still close to the Royal Draugr (the coat is open there to show the family's wrappings); the block is
  still boxy from straight ahead.

### Round 2 (2026-11-13): the weak points fixed

`frozen_wave/models_v2.png`. Chains are open links now (four bars round a hole, front-on and side-on in turn, `link()`), hung clear of the
coat; the keys' teal gem and glints re-toned onto the sprite's own iron greys (`refs/cataclysm/strange_key_iron.png`), so the lantern is his
only cyan besides his eyes; the coat is closed at the front but for a gold-edged strip of the family's wrappings, with front tails on their
own bones and a high collar behind the head; the block has facets turned off its front and back, crystals leaning off its sides low and high,
and a bevelled top. Both now carry the Draugr's eye layer in the glowmask (Prisoner: eyes; Cellmaster: eyes and lantern). Checks: symmetric,
`palette_check.py` ok.

### The Magnetic Caves redesign (0.272.0)

Observer Array, Lodestone Shulker, Ferrous Hound and Shock Cube rebuilt as 3dixel models on their old rigs (`tools/copper_redesign/`, kit
`mg.py` on top of `cu.py`: galena blocks, scarlet and azure pole steel, galena fur, crackle glass; `python tools/copper_redesign/build.py <mob>`).
The Array: a sixteen-block polarity ring (scarlet right, azure left), a lensed hub, three spokes, three hooded lens heads. The Shulker: a
galena shell with pole studs and a scarlet-over-azure core. The Hound: galena fur, iron filings up its back, a horseshoe magnet round its neck.
The Shock Cube: an iron cage on pole corners, glass panes, an azure core; its four crackle textures share one layout (stage 0 calm, 1..3 arcs).
The Degausser, Repulsor, Maneater and Ferrous Queen keep their source mods' art.

### Magnetic Caves, round two (0.273.0)

- **Degausser** rebuilt in the kit (galena drone, azure field coil with a lit strip, crossed rotor blades, iron claws); its rig and clips kept.
  The **Repulsor** keeps its Alex's Caves art (the owner preferred it). The **Ferrous Queen** is cut (assets and plan removed).
- **Magpie Drone** (new, skirmisher, `MagpieDrone`): dives (snatch, 3 blocks) and its magnet claw takes your main-hand item, then flies high and
  away. 6 damage on it, its death, or 6 s and the item goes straight back into your hand or inventory (never onto the floor; `giveBack`).
- **Ferro Spiker** (new, disruptor, `FerroSpiker`): sinks (invulnerable, untargetable), slides under you as a black stain, stops and spreads a
  ring for 0.9 s, then erupts (x1.5 damage, thrown up). Up again it takes x1.3 for 4 s and lashes its crown at anyone within 2.4.
- Both are in the Magnetic families (cost 3, weight 6). Models: `tools/copper_redesign/{magpie_drone,ferro_spiker}.py`; clips hand-keyed in
  `tools/copper_redesign/anims.py`.
- **Lodestone Maneater** (0.274.0, brute, `LodestoneManeater`, own blocky rig `lodestone_maneater.py`: carapace, open fanged jaw with a lure,
  magnet horns, six legs): magnetize (1.5 s pull toward its jaw, +50% per iron or chain armour piece; azure lines), then a bite if you end
  within reach; ram (a straight charge from 6 to 16 blocks, staggers itself on a wall); bite up close. Magnetic families: brute, cost 6.
- 0.274.0: the Degausser and Magpie Drone got new clips (anims.py): the Degausser's old idle had no loop flag and froze after one play; both
  rotors are solid blades now (flat cards vanished edge-on).

### The Stone Labyrinth's own three (0.275.0)

Kit `tools/copper_redesign/st.py` (mossy stone brick, cobble, moss, temple stone, coil grooves; lumen and umbra lights). Clips hand-keyed in
`anims.py`. The owner cut the Cobble Imp and the Janus Statue from the five drafts.

| id | look | role (cost) | mechanic |
|---|---|---|---|
| wallwright | (0.276.0) a four-legged beast of mossy masonry: brick shoulder hump, standing stones on its spine, a low horned head with amber eyes, pillar legs | brute (5, min 1) | **raise**: rears up (a ring tightens on you), then mossy brick walls three high rise behind you and on both sides, open toward it, for 8 s (air only, crumble back to air on time, death or removal); **swipe**: a goring head toss up close |
| rubble_mimic | heap of mossy cobble boulders; a hinged lid over a stone maw and amber eyes, boulder arms | ambush (3) | lies still and nameless until you are within 4 or hit it, then wakes; **grab** clamps you 2 s (no move, no jump) and **chomps**; chomps alone up close |
| pillar_sentinel | coiling temple pillar, carved face with violet eyes, a sweep arm with a spiked maul and a counterweight | defender (4) | never moves; the arm turns (a turn per 3 s near you), every 8 s it grinds to a stop and turns back faster for 4 s; hits whoever it passes through unless they are in the air over it. The arm angle is synced and set on the bone by `KinRenderer` (no clip touches `arm`); `armDir()` follows GeckoLib's transforms (file +x baked at model -x, bone Y turn, then 180 - body yaw), checked in game with the tip dust |

0.276.0: the Wallwright redrawn as a stone beast (owner); the Rubble Mimic's maw box (it poked through the lid boulders) became the base's top
face and the lid boulders no longer overlap; the Pillar's counterweight no longer shares the collar's planes. Check any model for coplanar
same-facing overlaps (the game z-fights them) before export: no box may share a face plane with an overlapping box.

### The Toxic Caves, round three (0.277.0)

The owner turned down the first redraw ("ugly, too contrasty"; golems and humanoids "bad and bland") and kept the Nuclear Slime and the Hazmat
Trooper as they were (Alex's Caves' own suit and raygun). The second pass is painted the 3dixel examples' way (`tools/copper_redesign/tox2.py`:
a face light, folds and soft domes as small offsets through a tight twelve-tone ramp) in Alex's Caves' toxic palette: dark olive-khaki
(Tremorzilla), moss (Gammaroach), sludge brown (Radgill), acid green only as accents.

| id | look | role (cost) | mechanic |
|---|---|---|---|
| fallout_fly | (redrawn) olive fly hauling a leaking rusted waste drum | flyer | unchanged |
| blistered_brute | (redrawn) hunched sludge-hide beast, hanging head, bone teeth, three boils sprouting acid crystals | elite brute | unchanged |
| sulfur_shellback | (redrawn) low crab-tortoise, crusted olive shell flaring to the ground, a lit sulfur crater ringed with crystals | support | unchanged |
| rad_tick | tick swollen with waste: shield plate, abdomen lit between its folds, eight arched legs | skirmisher (2) | **leap**: lands on you and clings to your back, draining 2 every 1.5 s; sprint or crouch for a second, or hit it, and it drops stunned; lets go after 8 s |
| sludge_toad | warty toad, eyes on top, a glowing throat sac, lit pustules | disruptor (3) | **inflate** (1.2 s, a closing ring) then **burst**: a gas cloud of radius 3.5 for 5 s (poison, nausea); **lick** up close |
| isotope_beetle | glossy olive beetle, wing cases parted over a glowing uranium cluster | brute (5, min 1) | a radiation meter (over the hotbar) fills while you are within 5 (double within 2.5, double again while it **flares** its wing cases); at full it bursts (8 magic, wither) and empties; out of its light it drains; **bite** up close |

Z-fighting: `python tools/copper_redesign/zfight.py <mob ...>` poses every face (rotated parts and cards too) and lists same-plane overlaps,
counting planes closer than 0.15 (a card 0.01 in front of a face flickers in game as badly as a shared plane). Every model in
`tools/copper_redesign` passes it as of 0.277.0; run it before any export.

### The Toxic Caves, round four (0.279.0)

| id | look | role (cost) | mechanic |
|---|---|---|---|
| sump_wyrm | (rebuilt, `tools/3dixel_toxic/src/wyrm/model.py`, `bb_export_wyrm.py`) a ringed waste-worm as a column out of the floor, Bosses Rise's sandworm way: the tail stays buried, 12 rings, a six-petal maw | miniboss (`toxic_sump_wyrm`) | every clip redone and dynamic: a sway climbing the column, a half-sunk ploughing crawl, coil-and-whip strike, three-jerk spew, shriek at full height, arch-over **dive** head first into the floor, **tunnel** (untouchable, churned trail, a ring where it breaks out) and burst **emerge**; dives every 7 s or so. Bending runs only through the rings above the floor (buried rings never bend), so arcs stay sane. Sounds are Bosses Rise's (`block_factorys_bosses:sandworm_*`). |
| quillback | (new, `tools/copper_redesign/quillback.py`) mutated cave porcupine: low moss hide, high haunch, a fan of moss quills with acid tips, bone incisors, a sludge club tail with acid crystals | ranged (3) | **volley**: bristles (quills stand, five lanes of acid dust draw out from it, melee hits on it prick back for 3), then quills fly down the lanes to 13 blocks (5, poison, a wall stops a lane). **swipe**: spins round with the club up close. Answer: stand between lanes; hit it from range while it bristles. |

The redesigned minibosses went into the game: Fallout Incarnation's geo carries its acid sac and shoulder growths; the Blighted Executioner and the
Containment Prowler are Java-model hosts, so only their skins change (cropped to the host's atlas: added cubes such as the Prowler's drums do
not render on a Java host), and the Prowler's lava glow layer is swapped for a recoloured acid one (`containment_prowler_layer.png`).

## Every set's variant minibosses, redesigned (0.284.0)

The eleven hue-shift placeholders are real variants now (`tools/kin_models.py`, the section of that name), each the host's own paint laid on
its set's ramps plus parts added from real blocks, drawn in game by `VariantAddonLayer` (the parts' cubes walk the host's live bones; export
with `python3 tools/variant_addons.py <id>`, which also writes the skin cropped to the host's atlas):

| variant | host | set | added |
|---|---|---|---|
| Rime Executioner | Immortal Executioner | Frozen | packed-ice pauldron spurs, blue-ice icicles down the back, a rune heart |
| Tesla Executioner | Immortal Executioner | Magnetic | two lightning-rod masts, copper coils, a tesla core |
| Soul Executioner | Immortal Executioner | Sanctum | a soul-soil reliquary with a soul flame, bone spurs, a soul heart |
| Mummified Aptrgangr | Aptrgangr | Tomb | lapis-and-gold nemes, gold scarab, linen arm wraps |
| Mossbound Aptrgangr | Aptrgangr | Stone Labyrinth | moss on pauldrons and helmet, a mossy-brick slab |
| Barrow Aptrgangr | Aptrgangr | Draugr | a carved deepslate barrow stone with a rune, bone horns |
| Petrified Gladiator | Kobolediator | Stone Labyrinth | chiseled-brick pauldrons, cracked slabs and moss on the back |
| Lodestone Gladiator | Kobolediator | Magnetic | a scarlet and an azure pole pauldron, a galena-brick yoke |
| Sculkbound Gladiator | Kobolediator | Archaion | sculk on shoulders and back, lit sensor tendrils |
| Brazen Prowler | The Prowler | Asterion | bronze bull horns, a gold shield plate (forge glow kept) |
| Brass Prowler | The Prowler | Dwemer | two copper steam stacks, a gear housing (furnace glow kept) |

Glow on added parts is lit (eyes pass). The Prowler variants keep Cataclysm's orange glow layer (fits bronze and brass).
