# Antarchy beasts: combat brain, tempo, brain moves

The twelve ported Antarchy mobs (docs/THIRD_PARTY.md, `added/antarchy`) came over with their own AI unchanged, and fought as the original does: long
gaps, slow wind-ups, wide orbits. Owner's calls (2026-11-10): the **five bosses** (Kraken, King, Queen, Nightmare, Emperor Scorpion) get the KOTM
treatment (docs/KOTM_BEASTS.md): a weighted attack picker, enrage at half health, shorter gaps, and moves of ours on the KOTM attack kit; the seven
smaller mobs only get speed and cooldown tuning.

## Audit of the port (2026-11-10)

Checked against the original jar: every animation name the code plays is in the ported animation files, every model, texture and animation path
resolves, no animated bone is missing from a model, entity sizes, tracking ranges and update intervals are as the original registered them, and the
hand edits after the raw copy are decompiler fixes only. One real fault, the original's too: the Nightmare's walk cycle only played above a speed
(0.1 blocks a tick) it barely reaches, so it slid in its idle pose whenever it turned or slowed; the threshold is now 0.035.

## The brain (`added/antarchy/brain/AntBrain`)

`KotmBeast`'s brain as a part a mob holds, since these keep their own classes and state machines. A host implements `AntBrain.Host` (`brain()`,
`brainPlay(anim, ticks)`: one of its own animations as the pose of a move) and calls `brain.tick(target, free)` every server tick, `free` being "my
own machine is idle". The brain then picks a move the target's distance allows, by weight, off cooldown, never the same twice running; ranged moves
weigh four times as much when the target is up high, out of sight or far. Under half health it is enraged: blows +20%, cooldowns x0.7, gaps
halved, and the `.rage()` moves open. Moves are built from `KotmFx` (rings, blasts, waves, pillars, orbs, beams, sky beams, pools, tornadoes,
lightning); the kit spares Antarchy entities as it does KOTM ones, and the five bosses' blows go 75% through armour (`KotmArmor.pierces`).

`/groid antarchy move` lists the nearest boss's brain moves; `/groid antarchy move <name>` runs one. Dev frames: `-Pautoshot=antbrain` (every move
forced in turn, then fifteen seconds of free fight with the damage taken logged; `-Dkotm.only=kraken,king` narrows).

## Tempo (what was changed in the originals' own code, all marked `GROID`)

| Boss | Change |
|---|---|
| Kraken | gap between attacks 18/12 ticks to 8/4 (phase one/two); swings, slam and grab run 1.33x (1.5x in phase two), the animation with them; orbit radius 14/11 to 9/7 (it was outside its own swing reach), orbit rate nearly doubled, turns about more often, approach speed 1.1/1.2 to 1.55/1.9; breach every 7 s instead of 15 and after 1.25 s of kiting instead of 3; grab cooldown 5 s to 3; marked lightning strikes twice as often |
| King, Queen | every cooldown x0.55 (`ROYAL_TEMPO`: the scheduler's and the ones they count themselves), recovery windows halved, movement 0.22 to 0.3 |
| Nightmare | bite cooldown 38 ticks to 20 (14 in phase two), portal ambush every 5-8 s instead of 9-14, swoop every 4-6.5 s instead of 7-11, ground 0.28 to 0.34, flight 0.3 to 0.4 |
| Emperor Scorpion | claw cooldown 28 to 18, sting 60 to 34, venom spit 140 to 70 and after 1.25 s out of reach instead of 3, summons every 4.5 s instead of 7, movement 0.384 to 0.44 |
| Basilisk | movement 0.18 to 0.26, bite cooldown 20 to 11, hiss every 15 s instead of 30 |
| Hercules Beetle | horn cooldown 18 to 10, charge every 5.5 s instead of 10, cry every 3.5 s instead of 6 |
| Mantis | movement 0.42 to 0.5, takes off again after 4.5-7 s instead of 8-12 |
| Manticore | takes off again after 1.2 s instead of 2 |
| Spit Bug | spits every 1.6 s instead of 2.75 |
| Springbug | pounce cooldown 60 to 34, bite 40 to 22, chase jump 25 to 14 |
| Stratoshark | movement 0.34 to 0.42, flight 0.5 to 0.66, dives every 0.5-1 s instead of 1-1.7 |

## Brain moves

| Boss | Moves (`brain/*Moves`); **bold** only once enraged |
|---|---|
| Kraken (blue) | ink barrage (six to nine lobbed balls, each leaving an ink pool: darkness and withering), prismarine cage (a ring of spikes round you, then one under you), storm lance (a beam from its head that sweeps after you), thunderhead (sky beams leading you, then chain lightning), maelstrom (a waterspout that hunts you over slowing water), **tidal wave** (three rings to jump), **abyss** (three closing rings of sky beams, then one on you) |
| King (gold) | royal meteors (nine lobbed from the three heads, burning ground), frost cage (ice spikes round you on a frost pool, then a tighter ring), sky judgment (nine sky beams), quake march (three slams walking onto you), **sovereign storm** (two tornadoes and chain lightning), **crown nova** (a 30 block ring fills round him, then the mushroom cloud: run) |
| Queen (violet) | starfall (eleven sky beams), void lances (nine homing balls from the three heads), gravity well (everyone dragged to a point, then it goes off), rift cage (three closing rings of obsidian spikes), **event horizon** (three tornadoes), **collapse** (everything within 44 blocks falls toward her, then the void goes off) |
| Nightmare (red) | night terrors (five to seven homing balls), dread rift (a line of sculk spikes and a sculk pool), shadow step (a portal out and one behind you, then a slam), hellfire breath (a sweeping beam), **terror nova** (three rings and lightning), **eclipse** (ten sky beams and a tornado) |
| Emperor Scorpion (green, orange) | venom rain (lobbed from the tail, venom pools: slow and poison), sand fissure (three lanes of sandstone spikes), pounce (leaps onto you, a slam where it lands), tail sweep (all round it and a ring to jump), **burrow spikes** (three closing rings), **sandstorm** (two tornadoes) |

The royal bosses' brain moves run while their heads go on biting and firing; the other three hold their own attacks for a brain move's length.
