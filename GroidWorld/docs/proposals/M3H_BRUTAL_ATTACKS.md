# M3H brutal attacks (built 2026-11-09: added/m3h/brutal, tools/gen_m3h_brutal.py; not yet seen in game)

Owner's brief: every M3H monster very hard, dynamic and unique; players should never face the same attacks twice or be able to predict them. Mostly **body
attacks**, with a few **crazy elemental** ones; **no shared effects recoloured** (the failure of earlier boss work: five generic attacks in different colours).

## How M3H builds an attack (the style to follow)

- One Blockbench animation per move (`<mob>attackN`), with **effect geometry inside the model**: parentless `specialfx` bones (slashes, shockwaves, ice and rock
  shapes) that the animation scales, moves and hides. Rigs carry their own props: Tetsucabra and Rhenokaika have `boulder1-3`, Zamtrios `icearmor` and
  `bodyicearmor`, Nargacuga `spikes1-4` on its tail.
- A procedure queues each blow a set number of ticks into the animation: a sound, an area of damage round the target, a knockback, and a status (bleeding, guard
  crush, terror, stun). The wild assault is a big area hit plus particles. Nothing is a generic beam or orb.
- So the new attacks are **new animations on each rig** (built in Blockbench), new `specialfx` geometry where a move needs a shape no other monster has, real
  blocks and particles for the element, and the same queued-blow style in code. Where a move needs something no animation can do (a grab, a burrow, a gas
  cloud, a falling block), it gets a small entity or a world effect of its own, unique to that monster.

## Making them unpredictable

- **Feints and branches**: each new move has a variant chosen when it starts (a cancel into a different follow-up, a delayed second hit, a turn mid-move), so
  the same wind-up can end two or three ways.
- **Combos**: after any move a monster may chain straight into a second one if the target is still in reach (the gap shrinks once enraged).
- **Reading the player**: moves are chosen by situation, not only at random: a player who backs off gets the ranged or gap-closing moves, one who stays
  under the body gets the area and grab moves, one who blocks gets the guard-breakers.
- **Enrage**: below half health every monster gets faster recoveries and its third new move unlocks (its most brutal one).

## The moves (3 per big monster, 1 to 2 for the small ones)

Elements and behaviour from the Monster Hunter games (sources at the end); Rhenokaika is M3H's own creature, so its moves follow its model (horned rock rhino).

| Monster | Move | What it does | Unique mechanic |
|---|---|---|---|
| **Arzuros** (bear, honey, frenzy) | Mauling Grapple | Lunges, pins the player under it and bites three times (bleeding); struggle (attack it) to break free sooner | grab: the player held under its body |
| | Honey Frenzy | Slams the ground: sticky honey patches round it (no jumping, slowed); then a 5-swipe flurry walking forward | honey ground |
| | Uprooting Hurl (enraged) | Tears up a slab of the ground under it and hurls it; the slab shatters into shrapnel where it lands | real blocks torn up and thrown |
| **Barioth** (ice, agile, fangs) | Glacier Pounce Chain | Three pounces, each re-aimed; the third ends in a spinning tail slide over ice it lays down | slippery ice trail |
| | Frost Wall Breath | Breathes a line of ice pillars that cuts off escape, then shatters them into flying shards | temporary ice walls |
| | Fang Execution (enraged) | Pounces, clamps its fangs on the player and drags them along the ground before flinging them | drag grab |
| **Basarios** (rock, fire, gas) | Gas Vent Sequence | Vents sleep gas, then poison, then ignites everything still lingering in a fire burst | three gases, then ignition |
| | Rock Ambush | Sinks into the ground looking like a boulder, then erupts under the player in a geyser of magma rocks | burrow and erupt |
| | Sweeping Flamethrower (enraged) | A 120-degree sweeping fire breath that leaves the ground burning | fire sweep |
| **Nargacuga** (shadow, speed, tail spikes) | Shadow Vanish | Goes dark (only its red eye trail shows), reappears behind the player and strikes | vanish and reappear |
| | Needle Barrage | Raises its tail and fires three volleys of bleeding spikes in a fan, the last aimed at where you are going | aimed needle volleys |
| | Phantom Blade Rush (enraged) | Four zig-zag wing-blade dashes through the player; each leaves a slash line that bleeds a moment later | delayed slash lines |
| **Plesioth** (water, hip check, sleep) | Pressure Beam Sweep | A high-pressure water jet swept along the ground: huge knockback, cuts soft blocks | water jet sweep |
| | Hip Check Barrage | Left, right, left hip checks with a sleep spray on the last | sleep spray |
| | Flood Dive (enraged) | Dives into the ground like water (only a fin shows), circles under the player and bursts up launching them | land swimming |
| **Rhenokaika** (horned rock rhino) | Avalanche Charge | A charge that smashes through soft blocks and re-aims twice | block-breaking charge |
| | Boulder Juggle | Flicks its two boulders (its `boulder` bones) in arcs, then kicks a third rolling along the ground | its own boulders |
| | Quake Stomp (enraged) | Rears up and stomps: fissures run outward in sequence and erupt | fissures |
| **Tetsucabra** (tusks, boulders, leaps) | Forklift Toss | Scoops the player with its tusks, tosses them high, then leaps to belly-flop where they land | toss and catch |
| | Boulder Bombard | Digs up boulders and tusk-throws three that explode on impact | its own boulders, exploding |
| | Acid Mortar (enraged) | Arcing spit globs that leave corroding pools (they wear down armour) | armour-wearing pools |
| **Uragaan** (rolling, slag, sleep gas) | Juggernaut Roll | Rolls across the field after the player, bouncing off walls and turning up to three times, crushing blocks | multi-turn roll |
| | Slag Minefield | Spits glowing ore that sits on the ground and explodes after a delay, or at once when its jaw slam lands | delayed mines, chain set off by its slam |
| | Sleep Gas Slam (enraged) | A jaw slam that leaves a sleep gas cloud; sleepers get a follow-up roll | sleep cloud plus follow-up |
| **Zamtrios** (ice armour, pufferfish, shark) | Puffer Bloat | Inflates, bounces after the player, then deflates in an air blast that throws everything | inflate and bounce |
| | Ice Burrow Shark | Dives under the ground (fin only), tracks the player and bursts up with its jaws and a ring of ice spikes | ground shark |
| | Armour Shed (enraged) | Its ice armour shatters outward as shards that home in, then grows back | its own `icearmor` bones as projectiles |
| **Bulldrome** (boar boss) | Rampage Gore | A charge that gores, turns and gores again (three times), calling Bullfangos at the end | gore chain plus herd |
| **Popo** (mammoth) | Tusk Toss | Scoops the player with its tusks and throws them | toss |
| | Stampede | A long charge that tramples everything in its path | trample |

## Building it

1. Animations in Blockbench, per rig (MCP on port 3000), with new `specialfx` geometry only where a move needs a new shape; checked with sheets before code.
2. Code in the original's style (queued blows), as new procedures beside the ported ones (`added/m3h/brutal/`), called by the director with the selection
   rules above; small entities for grabs, burrows, mines and thrown slabs, each unique to its monster.
3. `-Pautoshot=m3hall` films every new move like the old ones.

Sources: [Gamer Guides: Nargacuga (MH3U)](https://www.gamerguides.com/monster-hunter-3-ultimate/guide/the-monsters/flying-wyvern/nargacuga),
[Fextralife: Nargacuga (Rise)](https://monsterhunterrise.wiki.fextralife.com/Nargacuga), [Monster Hunter Wiki: Barioth (MHST3)](https://monsterhunterwiki.org/wiki/Barioth_(MHST3)),
[Game8: Basarios (Rise)](https://game8.co/games/Monster-Hunter-Rise/archives/318608), [GFinity: Basarios](https://www.gfinityesports.com/monster-hunter-rise/monster-hunter-rise-basarios-weaknesses-parts-and-tips-on-beating-it/),
[Gamer Guides: Zamtrios (MH4)](https://gamerguides.com/monster-hunter-4/guide/the-monsterdex/amphibians/zamtrios), [Gamer Guides: Zamtrios (MHGen)](https://gamerguides.com/monster-hunter-generations/guide/the-bestiary/amphibians/zamtrios),
[Gamer Guides: Plesioth (MH3U)](https://earth.gamerguides.com/monster-hunter-3-ultimate/guide/the-monsters/piscine-wyvern/plesioth), [TV Tropes: Monster Hunter (H-M)](https://www.tvtropes.org/pmwiki/pmwiki.php/MonsterHunter/TropesHToM),
[Gamer Guides: Arzuros (MH3U)](https://gamerguides.com/monster-hunter-3-ultimate/guide/the-monsters/fanged-beasts/arzuros), [Gamer Guides: Tetsucabra (MHGen)](https://gamerguides.com/monster-hunter-generations/guide/the-bestiary/amphibians/tetsucabra),
[Gamer Guides: Uragaan (MHGen)](https://gamerguides.com/monster-hunter-generations/guide/the-bestiary/brute-wyverns/uragaan), [Gamer Guides: Uragaan (World)](https://www.gamerguides.com/monster-hunter-world/walkthrough/bestiary/uragaan),
[Gamer Guides: Rhenoplos (MH4)](https://www.gamerguides.com/monster-hunter-4/the-monsterdex/herbivores/rhenoplos).

## As built

- Animations: `tools/gen_m3h_brutal.py` composes each `brutal_<move>` on its own rig from that monster's own animations, re-timed and chained, with new
  poses laid over (burrows sink the root, Zamtrios swells, Arzuros hunches over its catch); `tools/port_m3h.py --assets` runs it after copying the originals.
- Moves: `added/m3h/brutal/Brutal.java` (per monster), `BrutalKit.java` (timing on the move's clock, blows, grabs, thrown blocks, temporary blocks that are
  always put back). Chosen in `M3hDirector` before the originals' own moves: by gap to the target, against a shield the guard-breakers weigh more, the third
  only enraged, rarely the same twice, a combo 40% (60% enraged), branches as each starts (2-3 pounces, behind or beside, a skipped hip check).
- `/groid m3h brutal <move>` forces one on the nearest monster; `-Pautoshot=m3hbrutal [-Pm3honly=...]` films them all (`m3hbrutal_<mob>_<move>_<n>.png`).
