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
supposed to do"); they were cut with the Keep's Gibbeted and the unbuilt Ka Wraith. In their place, mobs whose shape says their job:

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| sludge_slime | Crystalline Slime (Mob Compack) | normal melee | 1.4 (0.55 when small) | a cube of murky waste sludge with a rusted drum sunk in its crown, glowing eyes and core. Hops and lands hard; every landing leaves a puddle; striking it close up splashes you (poison). Dies into two small ones. |
| hazmat_trooper | Slugger (Enemy Expansion) | normal ranged | 1.0 | a hooded ochre hazmat suit, dark visor, air tank, carrying a ray rifle (finned barrel, lit emitter and power cell). Shoulders it: a thin green sight line slides after you (slower than a run), brightens, then the beam fires down it (burn, poison). Sidestep or break line of sight. Backs off when you close. |
| blistered_brute | Devolved (Metus Oblita) | **elite** brute | 1.6 | a beast broken out in three glowing waste boils (back, both flanks). Paws and charges in a line (a wall stuns it); snaps up close. An arrow pops a boil, a 5+ blow pops that flank's: the burst sprays everything near (its escort too), it rears, and it takes a third more for each boil gone. |
| fallout_fly | Fly (Enemy Expansion) | normal flyer | 1.6 | a round radrock sac hangs behind it, waste showing through its sides. Marks the floor under you (a tightening ring) and drops a glob there: a splash and a small pool. Keep moving. |
| sulfur_shellback | Dripper (More Critters) | normal support | 1.0 | crouches among its allies and fumes: Resistance to every foe within 5. Crouched it turns a third, but one 6+ blow cracks the vent (no fuming for 10 s, it reels). |
| fallout_incarnation | wave 2's model (Incarnation, Metus Oblita) | **miniboss** (`toxic_fallout`) | 0.9 | lobs three globs onto tightening rings (each leaves a pool), calls Fallout Flies (three at most), swipes after a tell. **Meltdown** at 70% and 35%: a ring closes on it from 7 blocks; deal it 8% of its health first and it reels open, else it detonates (16, poison, pools). |

## The Cursed Tomb (sandstone, linen, lapis) — done

| id | host (mod) | class / role | scale | signature and answer |
|---|---|---|---|---|
| canopic_priest | Goblin (Enemy Expansion) | normal support | 1.25 | an embalmer, face wrapped in linen under a terracotta hood, four canopic jars on a cedar yoke (lapis, gold-banded and lidded, each knob its gift's colour). Pours a gift on a fighting ally (swiftness, mending, strength, warding). An arrow or a 4+ blow knocks a jar off: it shatters into a cloud of its gift that anyone can use, you included. |
| sarcophagus_bearer | Petriman (Enemy Expansion) | normal defender | 1.1 | carries a sarcophagus lid (gold mask, lapis nemes, gold bands) as a tower shield. From the front the lid takes the blow (arrows stop) and cracks; broken, it reels and fights bare and faster. Drives the lid into you: thrown back, and pinned a moment if a wall stops you. |
| mummy_revenant | wave 2's model (Revenant, Graveyard) | **elite** melee | 1.4 | its nemes levelled and lapis now (review fixes). Slashes and lunges; at half health falls as if dead, scarab still burning: strike it three times while down and it stays dead, else it rises healed in 4 s. |
| sarcophagus_crab | wave 2's model (Giant Crab, Not So Shrimple) | **miniboss** (`tomb_crab`) | 1.0 | the lid shell turns blows from behind (60%), its face is soft (x1.25). Claw slam ahead (a ring first), side kick, cursed sand (a ring tightens on you: rooted 1.5 s, weakened). At half health it heaves the lid and throws sand twice as often. |

The Tomb has four new here (the Ka Wraith was cut before it was wired).

Shared: `kin/Pools` (waste pools on the floor). The nametag rule now covers every `groidcinematics:` mob everywhere (`DelveAmbience.nameTag`; a
Soul Clone keeps its owner's name). `-Pautoshot=delvefoes` first logs every mob type of ours with no lang name (`[lang] missing ...`); the
16 it found (the Mebahel ports, the Asterion Minotaur, Azazel's Gem Copy and Mirror Chariot) are named in `tools/wire_kin.py` (`MISSING`).

## Left (wave 3)

Frozen, Copper, Stone Labyrinth, Magnetic, Sanctum and Draugr still need their five; the Keep is at four after the Gibbeted's cut, the Tomb
at four. Next by thinness: Copper (Patina Warden), Magnetic (Degausser, Observer Array), Stone (Wallwright).

**The bar the owner set (2026-11-13):** a mob must read at a glance as what it does. Pick a host whose own shape already says the job, add
few large parts that each depict something (a drum, a rifle, a boil, a jar), and never re-shaded scraps on boxes. Compare beside the host.
