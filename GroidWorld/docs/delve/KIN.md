# Delve wave 3: five new mobs for every dungeon (2026-11-13, in progress: four sets done)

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
| gibbeted | Nameless Hanged (Graveyard) | normal disruptor | 1.0 | hangs in a gibbet; whoever passes under is held fast. An arrow through the chain or a 6+ blow cuts it down: it crawls and lunges. |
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
| pressure_junction | Dwemer pipe-gear | normal hazard (ranged) | 1.4 | never walks. Builds pressure (shivers, its mains puff), then blows knee-high steam jets out of both mains while turning: the jets sweep the room. Jump them or stand in close. Plating turns a third; a 4+ blow on the gauge (from in front) while it builds or blows bursts its valves: it stalls, x1.5. Vents a ring at you when you hug it. |

## The Toxic Caves (lead and waste) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| isotope_lugger | Ghoul (Graveyard) | **elite** defender | 1.0 | hugs a lead cask before it: from the front a third gets through, arrows stop in it, and every hit charges the cask (its window flares). The third bursts it: a waste pool that burns everything in it, its own side and itself included, and it reels. Shoot the cask when its friends crowd round it. |
| rod_slinger | Slugger (Enemy Expansion) | normal ranged | 1.0 | keeps 9 blocks off and throws fuel rods (three at most): each pulses every 2 s (a ring tightens first: damage, poison). Walk over a rod between pulses to kick it over. Hops back when you close. |
| fallout_fly | Fly (Enemy Expansion) | normal flyer | 1.6 | buzzes over you, marks the floor (a tightening ring) and drops a glob there: a splash and a small pool. Keep moving. |
| sulfur_shellback | Dripper (More Critters) | normal support | 1.0 | crouches among its allies and fumes: Resistance to every foe within 5. Crouched it turns a third, but one 6+ blow cracks the vent (no fuming for 10 s, it reels). |
| fallout_incarnation | wave 2's model (Incarnation, Metus Oblita) | **miniboss** (`toxic_fallout`) | 0.9 | lobs three globs onto tightening rings (each leaves a pool), calls Fallout Flies (three at most), swipes after a tell. **Meltdown** at 70% and 35%: a ring closes on it from 7 blocks; deal it 8% of its health first and it reels open, else it detonates (16, poison, pools). |

Shared: `kin/Pools` (waste pools on the floor). The nametag rule now covers every `groidcinematics:` mob everywhere (`DelveAmbience.nameTag`; a
Soul Clone keeps its owner's name). `-Pautoshot=delvefoes` first logs every mob type of ours with no lang name (`[lang] missing ...`); the
16 it found (the Mebahel ports, the Asterion Minotaur, Azazel's Gem Copy and Mirror Chariot) are named in `tools/wire_kin.py` (`MISSING`).

## Left (wave 3)

Frozen, Copper, Stone Labyrinth, Magnetic, Sanctum, Draugr and the Tomb still need their five. Next by thinness: the Tomb (a support and a
defender: the Canopic Priest and Sarcophagus Bearer of docs/proposals/DELVE_MOB_ECOSYSTEM.md), Copper (Patina Warden), Magnetic (Degausser,
Observer Array), Stone (Wallwright).
