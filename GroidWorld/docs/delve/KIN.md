# Delve wave 3: five new mobs for every dungeon (2026-11-13, in progress)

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
