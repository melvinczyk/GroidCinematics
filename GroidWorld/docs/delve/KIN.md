# Delve wave 3: five new mobs for every dungeon (2026-11-13, in progress: five sets done)

The owner asked for five new mobs per dungeon (variants of normal mobs and new minibosses), on top of wave 2 and the Frozen pair, built straight
in Blockbench (no brief round). Each is a pack mob's own GeckoLib model, painting and animations, re-made for its set by `docs/MOB_ART.md`.

- Models: `tools/kin_models.py` (hosts from the pack's jars, `jar_hosts`), clips of ours: `tools/kin_anims.py` (editor values; written into the
  host's file at export). `python3 tools/bb_variants.py sheet|anims|export <id>`.
- Code: `memory/delve/kin/` (`Kin extends Foe`: friends with every dungeon foe, set-coloured ring telegraphs, stagger x1.4; `KinFoes` registry;
  `client/KinRenderer` at each mob's render scale). Wiring: `tools/wire_kin.py` (families, elites, lang), minibosses in `tools/make_encounters.py`.
- In game: `./gradlew runClient -Pautoshot=delvefoes "-Pfoesmatch=groidcinematics:(<id>|...)$" -Pdelvetheme=<set>`.

## The Ancient Keep (sculk) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| shriekwing | Shriekbat (More Critters) | normal flyer | 1.0 | hangs from the ceiling until you pass under or strike it, then dives; its shriek hastens every foe near and marks you (glowing, darkness). Shoot it while it hangs. |
| resonant_custodian | Ancient Custodian (More Critters) | advanced defender (elite) | 0.6 | soaks blows (a third gets through), the third rings a shockwave (jump it), then stands open 4 s taking double. Stop at two, or take the ring and punish. |
| echo_reliquary | Ossuary (Graveyard) | normal summoner | 1.5 | cannot move; every foe that falls near it is raised again as a glowing echo at half strength (three at most); its echoes die with it. Break it first. |
| hollowmaw | Sacraphague (Metus Oblita) | **miniboss** | 1.7 (+0.1 a meal) | the devour: jaws wide, it eats an ally in front of it (heals, grows, hits harder; three meals) or holds you and chews: hurt it by 5% while held and it chokes and reels. At half health it devours twice as often. |

## The Labyrinth of Asterion (bronze) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| aspis_twin_shield | Gladius (Enemy Expansion) | advanced defender (elite) | 0.62 | walks in behind two bronze shields: from the front a fifth of a blow, arrows glance; bashes. A heavy blow (8+) breaks the guard and it reels. Flank it. |
| stymphalian_harpy | Vampflyer (Enemy Expansion) | normal flyer | 0.75 | hangs back overhead and sheds a fan of five bronze feathers (wings rise first). Strafe across the fan. |
| bronze_cicada | Drone (Enemy Expansion) | normal support | 1.2 | a song-engine: while it sings (notes, ringing) every foe within 8 mends. Fragile; kill it first. |
| maze_scorpion | Scorpion (Enemy Expansion) | normal skirmisher | 1.2 | a lit line on the floor, then the sting comes down it (poison); three stings in 10 s and you are slowed hard. Step off the line. |
| arachne | Tarantula (Enemy Expansion) | **miniboss** | 2.2 | strings silk strands to the walls (four, 20 s each) that hold whoever walks into them; runs a strand at you when you stand near one; at half health sets the web alight (fire for 5 s) and fights faster. |

## The Dwemer Ruin (brass) — done

Hosts are Mebahel's own models in our assets (`kin_models.REPO`), so every added part is painted from that artist's faces; the Coffer Mimic grafts
Mebahel's Dwemer coffer whole onto the Dwarven Spider (`Variant.graft`).

| id | host (Mebahel) | class / role | scale | signature and answer |
|---|---|---|---|---|
| arc_spider | Dwarven Spider | normal disruptor | 1.0 | a coil mast with an arc ball. Two plant and string a crackling arc between their masts (sparks run the line for a second first); crossing it shocks and slows. Alone it sparks at you up close. Go round, or kill one end. |
| coffer_mimic | Dwarven Spider + Dwemer coffer | normal ambusher (skirmisher) | 1.3 | sits as a coffer, legs folded, silent (teeth show on the hatch rim). Wakes within 3.5 blocks, or by itself once its squad is gone (never holds a room shut); struck first, it wakes reeling. Bites, then gapes: its lit gut takes x2; shut, its plate turns 40%. Drops gold nuggets, sometimes an emerald. |
| dwarven_bellows | Dwarven Sphere | normal support | 0.85 | a forge bellows on its back; hangs back and pumps twice: hot steam mends constructs within six blocks (+3) and hastens them. Blows from behind x1.75; a 5+ one punctures it (no pumping for 10 s). Flank it. |
| crucible_guardian | Spider Guardian | **elite** brute | 1.0 | a crucible of molten brass on its back. Rears and pours a 6-block cone (smoke outlines it first) that leaves the floor burning for 5 s. Strike the crucible while it is tipped (an arrow, or 5+) and it spills on itself: burns, reels. Claws, leaps. |
| pressure_junction | Mebahel pipe works, rebuilt as a riveted boiler (Centurion brass) | normal hazard (ranged) | 1.4 | a steam boiler: brass drum, firebox glowing behind its grate, a pale gauge with a red needle, flanged mains with valve wheels. Never walks. Builds pressure (shivers, its mains puff), then blows steam jets out of both mains while turning: the jets sweep the room. Jump them or stand in close. Plating turns a third; a 4+ blow on the gauge (from in front) while it builds or blows bursts its valves: it stalls, x1.5. |

## The Toxic Caves (lead and waste) — done (reworked 2026-11-13)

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

## The Cursed Tomb (sandstone, linen, lapis) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| sarcophagus_bearer | Petriman (Enemy Expansion) | normal defender | 1.1 | a tomb guard turned to stone (the Petriman's own paint) carrying a sarcophagus lid of Cataclysm's glyph sandstone with gold bands, a gold mask and a lapis nemes. From the front the lid takes the blow (arrows stop) and cracks; broken, it reels and fights bare and faster. Drives the lid into you: thrown back, and pinned a moment if a wall stops you. |
| sarcophagus_crab | wave 2's model (Giant Crab, Not So Shrimple) | **miniboss** (`tomb_crab`) | 1.0 | the lid shell turns blows from behind (60%), its face is soft (x1.25). Claw slam ahead (a ring first), side kick, cursed sand (a ring tightens on you: rooted 1.5 s, weakened). At half health it heaves the lid and throws sand twice as often. |

The Tomb has two new here: the Canopic Priest and the Mummy Revenant were cut (owner 2026-11-13: the priest "awful", and no more mobs on
the Graveyard Revenant), the Ka Wraith before it was wired. The Crab keeps its own blue shell now, its lid in real gold and lapis.

Shared: `kin/Pools` (waste pools on the floor). The nametag rule now covers every `groidcinematics:` mob everywhere (`DelveAmbience.nameTag`; a
Soul Clone keeps its owner's name). `-Pautoshot=delvefoes` first logs every mob type of ours with no lang name (`[lang] missing ...`); the
16 it found (the Mebahel ports, the Asterion Minotaur, Azazel's Gem Copy and Mirror Chariot) are named in `tools/wire_kin.py` (`MISSING`).

## Left (wave 3)

Frozen, Copper, Stone Labyrinth, Magnetic, Sanctum and Draugr still need their five; the Keep is at four after the Gibbeted's cut, the Tomb
at two. Next by thinness: Copper (Patina Warden), Magnetic (Degausser, Observer Array), Stone (Wallwright).

**The bar the owner set (2026-11-13):** a mob must read at a glance as what it does. Pick a host whose own shape already says the job, add
few large parts that each depict something (a lid, a raygun, a boil), and never re-shaded scraps on boxes. Keep the host's own paint;
paint added parts with real blocks in their own colours (`blk/`); never re-hue a host into the set's colour. Use the pack's own art for
what it already has (the hazmat suit, the raygun, the vanilla slime). Compare beside the host.

**Every wave-3 mob is repainted the same way (2026-11-14):** the Keep, Asterion and Dwemer sets on their materials' hue-shifted twins
(`kin_models.repaint`, `v.p.hs`), reviewed one mob at a time over three passes (Blockbench sheets twice, then the in-game lineup);
docs/MOB_ART.md, "Repainting a host".

## The Copper Works — done (2026-11-14)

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

## The Magnetic Caves (galena, scarlet and azure) — done (2026-11-14)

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

## Wave 3c: ports (2026-11-14)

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
