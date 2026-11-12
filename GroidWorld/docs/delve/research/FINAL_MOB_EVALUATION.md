# Delve: final mob evaluation and rosters

The decision document (2026-11-12) built on DUNGEON_ASSIGNMENTS.md (DA), MOB_AUDIT.md, MOD_COVERAGE.md and REJECTED_MOBS.md. Evaluation only:
`themes.json` and `encounters.json` are untouched. Every previous pick was re-judged, every reject in REJECTED_MOBS.md was reconsidered, and
mobs the audit never weighed (Antarchy's insects and 30 Special Mobs species it filed as "ported lore") were added.

## How to read this

**Classes.** Normal carries the fights. Advanced brings one mechanic you must answer. Elite is rare and dangerous by what it does, not by health.
Miniboss justifies a room of its own (distinct attacks, presence, a fight you learn). Main bosses are out: Groid Tags `bosses_tier1..5`, and
every entity `encounters.json` already uses as a set's `boss` or `nemesis`.

**Scores** (out of 10): V visual fit with the set, C combat quality, E environmental fit (its own habitat and structures), R roster value
(what it adds the set does not already have). The verdict is a judgment, not an average: a 9 in combat does not rescue a 3 in visual fit.

**Verdicts.** Strong Include, Include, Conditional (useful but has a stated blocker; not counted in the rosters), Reject.

**Evidence tags** (what this pass checked itself, beyond the earlier audit):
`[bc]` bytecode or MCreator procedures read; `[tx]` the mob's texture looked at; `[src]` our own ported source read; `[cfg]` checked against
`themes.json` / `encounters.json`; `[tag]` Groid Tags (`minibosses` or a boss tier). No tag means the row rests on the earlier audit.
"Model unseen" means neither pass saw its model or texture: look in game before it ships.

## What changed from DUNGEON_ASSIGNMENTS.md (short)

- **Three main bosses were listed as minibosses.** Dwarven Centurion is the Dwemer Ruin's `boss` [cfg]; Mutant Husk is the Tomb's `nemesis`
  [cfg]; Relic Earthshaker is the Copper Works' `nemesis` [cfg]. All three are out.
- **Two picks do not fight.** Shock Cube has no attack or targeting at all: its only behaviours are a texture cycle and "right-click it with a
  bottle for Bottle o' Electricity" [bc]. Wheel of Death has speed 0, no goals, no targeting, and dies to any hit (`DieWhenGettingHitProcedure`);
  it bounces only when the Unbreakable throws it [bc].
- **Antarchy's insects were never weighed** (the audit filed them as ported lore). Springbug and Spit Bug are now Asterion's beetles in all but
  name; the Mantis goes to the mossy Stone Labyrinth; the Hercules Beetle is a conditional Asterion miniboss [src][tx].
- **Families moved to where their own structures and bosses are**: Petrified to the Tomb (tan clay, [tx]); Beheaded Knight to Asterion (live as
  `maze_beheaded` there already [cfg]); Relic Ripper to the Copper Works (the Relic Annihilator is that set's boss [cfg]); Skeletosaurus and
  Withered Abomination to the Sanctum (their own mods spawn them in the Soul Sand Valley and the soul fortress).
- **New from Special Mobs**: Imploding Creeper (Magnetic: it pulls everything to it) and Gravel Creeper (Stone Labyrinth).
- **Inconsistencies fixed**: the Engineer (an illager) was kept while other illagers were rejected for being "living raiders"; the Soulsand Valley
  Enderman was kept while every other biome enderman was rejected as "a skin, no new attack"; the Haunted Knight went to a Nordic barrow while its
  sibling was cut from the Keep for being Collapsed Kingdom ghost armour. All three now follow the rule.
- **Trimmed for redundancy**: a third flyer here, a second light-fearing ambusher there. Rosters went from 139 to 112.

---

## 1. Ancient Keep (`archaion`)

Deepslate keep, soul-cyan light, sculk below it. Boss: Last of Deepslate (live); nemeses Warden and Twisted Warden [cfg]. Source: Archaion's
own six mobs, the Custodian (an actual Ancient City guardian), and Alex's Caves' Forlorn Hollows (the "dark under the world": a cult, what it
raises, a thing that steals your sight).

**Final roster (13):** Normal: Slated, Wight, Corrodent. Advanced: Haunter, Grimoray, Underzealot, Watcher, Dark Creeper. Elite: Brave, Custodian.
Miniboss: Deepslate Sentinel, Forsaken, Wretch.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Slated | `groidcinematics:slated` | Archaion (port) | Keep, Normal | Ancient Keep | Normal | Deepslate-plated zombie, cyan glow [tx] | Plain zombie melee, 30 hp, 10 dmg | Archaion's keep | Keep rooms (spawners) | The source mod's foot soldier | 9/5/10/8 | Strong Include | The set's own line. Plain in combat; the Keep's identity is built on it. |
| Wight | `groidcinematics:wight` | Archaion (port) | Keep, Normal | Ancient Keep | Normal | Deepslate skeleton, cyan eyes [tx] | Skeleton archer, 22 hp | Archaion's keep | Keep rooms | The keep's archer | 9/5/10/8 | Strong Include | The set's own ranged line, same palette as the Slated. |
| Corrodent | `alexscaves:corrodent` | Alex's Caves | Keep, Normal | Ancient Keep | Normal | Black and pink-red [tx]: off the deepslate/cyan palette | Digs through the floor and surfaces under you; flees light (`CorrodentDigRandomly`, `CorrodentFearLight`) | Forlorn Hollows (w90) | none | The only burrower in the pack | 5/8/7/8 | Include | Mostly underground, so its colour shows little. Makes the dark floor unsafe, which nothing else does. |
| Haunter | `groidcinematics:haunter` | Archaion (port) | Keep, Advanced | Ancient Keep | Advanced | Bright cyan spectral skeleton [tx] | DA calls it a caster; its bytecode shows only a melee goal, so any spell work is in tick code not read | Archaion's keep | Keep rooms | The source mod's support | 8/6/10/7 | Include | The source mod's own. Confirm in game what it casts before giving it the support slot. |
| Grimoray | `groidcinematics:grimoray` | Archaion (port) | Keep, Advanced | Ancient Keep | Advanced | Pale ray; harming, healing and poison skins [tx] | Flyer (`GrimorayFlightGoal`), 24 hp | Archaion's keep | Keep rooms | Variant skins by effect | 7/7/10/8 | Include | The source mod's flyer. The only flyer the set keeps. |
| Underzealot | `alexscaves:underzealot` | Alex's Caves | Keep, Advanced | Ancient Keep | Advanced | Black hooded cultist | Breaks lights, walks in procession, drags a victim to a sacrifice pit | Forlorn Hollows (w100) | Digs its own pits | A cult with a ritual | 7/9/8/9 | Strong Include | The best "underground civilisation" mob in the pack, and its ritual is what raises the Forsaken. |
| Watcher | `alexscaves:watcher` | Alex's Caves | Keep, Advanced | Ancient Keep | Advanced | Black shadow | Possesses your view and walks you about (`WatcherAttack`) | Forlorn Hollows | none | A mechanic no other mob has | 8/9/8/9 | Strong Include | Unique and frightening; fits a darkness set exactly. |
| Dark Creeper | `groidcinematics:sm_darkcreeper` | Special Mobs (port) | Keep, Advanced | Ancient Keep | Advanced | Dark creeper skin | Blast breaks every light nearby, leaves a Blindness cloud | Special Mobs: never spawns naturally in our port | none | Turns the room dark | 6/8/6/8 | Include | The exploder made for a darkness dungeon. Mind: charged, it sets the world to night (SPECIAL_MOBS.md). |
| Brave | `groidcinematics:brave` | Archaion (port) | Keep, Elite | Ancient Keep | Elite | Deepslate grey [tx] | Keeps its distance, splits attention between players (`BraveDistanceAway`, `BraveSpreadTarget`), 55 hp, 12 dmg | Archaion's keep | Keep rooms | Duelist AI | 9/7/10/8 | Include | The source mod's duelist. |
| Custodian | `more_critters:custodian` | More Critters | Keep, Elite | Ancient Keep | Elite | Deepslate and sculk teal [tx] | Wakes, opens, charges and fires a laser (`CustodianDamageProcedure`, `custodian_lazer`) [bc], 150 hp | Ancient Cities | `custodian_base` (wakes from a statue) | An Ancient City guardian | 9/8/9/9 | Strong Include | The only real Ancient City guardian in the pack. |
| Deepslate Sentinel | `groidcinematics:deepslate_sentinel` | Archaion (port) | Keep, Miniboss | Ancient Keep | Miniboss | Deepslate giant [tx] | Grabs and carries (`PickUpRidersGoal`), 100 hp, 15 dmg | Archaion's keep halls | Keep halls; live `keep_sentinel` [cfg] | The source mod's giant | 9/7/10/9 | Strong Include | Already the set's guardian. |
| Forsaken | `alexscaves:forsaken` | Alex's Caves | Keep, Miniboss | Ancient Keep | Miniboss | Pale beast of the Hollows | Leaps, sonic attack, 250 hp | Forlorn Hollows (raised by the Underzealots) | live `keep_forsaken` [cfg] | Raised by the cult in the same set | 7/9/8/9 | Strong Include | [tag] miniboss. Pairs with the Underzealot. |
| Wretch | `skarrier_mobs:wretch` | Skarrier Mobs | Keep, Miniboss | Ancient Keep | Miniboss | Umber hide, magenta flesh [tx] | Blind; hunts by smell, roars, crumbles armour, narrows your sight; 300 hp | Forlorn Hollows (Skarrier's own modifier) | none | A blind hunter: the Warden's idea without the Warden | 6/8/8/8 | Include | Not in Groid Tags: tag it a miniboss before it ships. |
| Vesper | `alexscaves:vesper` | Alex's Caves | Keep, Normal | (none) | Normal | Brown and black | Hangs from the ceiling, swoops | Forlorn Hollows (w60) | none | Ceiling ambush | 6/6/7/4 | Conditional | A second flyer beside the Grimoray. Add only if the Keep's tall halls feel empty overhead. |
| Umber Spider | `opposing_force:umber_spider` | Opposing Force | Keep, Normal | (none) | Reject | Dark maroon [tx] | Light-fearing leap, Gloom Toxin | Deep caves | none | Fears light | 5/6/6/3 | Reject | The same "fears light, ambushes in the dark" role as the Corrodent, which does it better. |
| Shriekbat | `more_critters:shriekbat` | More Critters | Keep, Normal | (none) | Reject | Dark blue, magenta | 6 hp; its tick procedure fires a shriek entity [bc] | Caves outside Alex's Caves | none | Sound attack | 6/5/5/3 | Reject | A third flyer at 6 hp. The Grimoray already holds the air. |
| Plague Zombie | `groidcinematics:sm_plaguezombie` | Special Mobs (port) | none | (none) | Reject | Dark teal, cyan lights | Random plague effect per hit | Special Mobs | none | | 6/6/5/3 | Reject | A second zombie beside the Slated, which is the set's own. |
| Withered Abomination | `legendary_monsters:withered_abomination` | Legendary Monsters | Sanctum (live: Keep miniboss `keep_abomination`) | Soul Sanctum | Miniboss | | | Nether | Soul fortress remains | | 4/8/2/5 | Reject (here) | A soul-fortress guardian: see the Sanctum. |
| Skreecher | `alexsmobs:skreecher` | Alex's Mobs | none | (none) | Reject | | Only calls a Warden | Deep Dark | none | | 7/2/9/2 | Reject | Its one move summons a tier 3 boss. |
| Blare | `skarrier_mobs:blare` | Skarrier Mobs | none | (none) | Reject | Tan [tx] | Screamer, 20 hp | Dripstone caves (w120) | none | | 3/5/4/2 | Reject | Tan, and sound is covered by the Forsaken and Wretch. |
| Haunted Guard | `legendary_monsters:haunted_guard` | Legendary Monsters | Keep (earlier), now none | (none) | Reject | White and purple ghost plate | 50 hp, ring attacks | Collapsed Kingdom | Collapsed Kingdom arena | | 3/7/2/3 | Reject | Another structure's ghost armour, not sculk. |

## 2. Labyrinth of Asterion (`asterion`)

Red ancient brick, dark mazesteel, the dead stacked in niches, Greek fire. Boss: Asterion's Minotaur (live); nemeses Minoshroom and the Better
Minoshroomtaur [cfg]. Asterion's own lesser creatures are **beetles, a centipede and a construct**, none ported. Antarchy's insects now fill that
gap far better than the Twilight Forest stand-ins: they are hostile `Monster`s with brains we wrote and watched (ANTARCHY_OVERHAUL.md), and
their rust, olive and maroon skins sit in the set's red palette [tx]. The crypt half is the EEEAB Immortal legion.

**Final roster (14):** Normal: Immortal Skeleton, Immortal Archer, Ghoul. Advanced: Springbug, Spit Bug, Fire Beetle, Minotaur, Immortal Knight,
Skeleton Ninja. Elite: Immortal Shaman, Immortal Executioner, Cave Centipede. Miniboss: Mutant Skeleton, Beheaded Knight.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Immortal Skeleton | `eeeabsmobs:immortal_skeleton` | EEEAB's Mobs | Asterion, Normal | Asterion | Normal | Black-grey legion bone | Has its own `NearestAttackableTargetGoal` as well as `CopyOwnerTarget` [bc]: works without its master | Only as The Immortal's host | The Immortal's structure | A legion with its own animations | 6/6/5/8 | Include | Rank and file of the crypt half. Habitat is a tier 5 boss's host, hence E 5. |
| Immortal Skeleton (Archer) | `eeeabsmobs:immortal_archer` | EEEAB's Mobs | Asterion, Normal | Asterion | Normal | Same legion | Archer with a ring effect; own targeting [bc] | As above | As above | | 6/6/5/8 | Include | The ranged line, same bones. |
| Ghoul | `graveyard:ghoul` | The Graveyard | Asterion, Normal | Asterion | Normal | White and blood-red [tx]: suits the red brick | Melee that patrols (`PatrolApproach`) | Graveyards (w25) | Graveyards, ruins | Flesh beside the bone | 7/5/7/6 | Include | A rotting corpse in the niches; the legion is all bone. |
| Springbug | `groidcinematics:antarchy_springbug` | Antarchy (port) | none (audit: "lore port") | Asterion | Advanced | Rust and black carapace [tx] | Hides on the ceiling half-invisible (camouflage alpha 0.18), ricochets wall to wall, pounces (12 dmg), hauls a target up and drops it; 100 hp [src] | Thoraxis (Antarchy's dimension) | none | Ceiling ambush with a haul | 8/9/6/9 | Strong Include | Asterion's beetles in all but name, with a fight we built and watched. At 100 hp it may read as an elite: tune in game. |
| Spit Bug | `groidcinematics:antarchy_spit_bug` | Antarchy (port) | none | Asterion | Advanced | Olive and tan [tx] | Keeps 7 to 11 blocks off, lobs over cover where it last saw you, spit leaves a slowing puddle, three-gob spray and hop back; 50 hp [src] | Thoraxis | none | Lobs over walls: made for a maze | 7/8/6/9 | Strong Include | Replaces the Slime Beetle in the same role, done properly. |
| Fire Beetle | `twilightforest:fire_beetle` | Twilight Forest | Asterion, Advanced | Asterion | Advanced | Model unseen | Fire-breath cone (`BreathAttackGoal`), 25 hp | Twilight Forest | The Labyrinth | Greek fire on legs | 6/7/8/7 | Include | A labyrinth native and the set's fire. Look at it in game. |
| Minotaur | `twilightforest:minotaur` | Twilight Forest | Asterion, Advanced | Asterion | Advanced | Model unseen | Telegraphed charge (`ChargeAttackGoal`), 30 hp | Twilight Forest | The Labyrinth (the Minoshroom's herd) | The boss's own kind | 7/6/9/7 | Include | Lesser minotaurs under the Minotaur. |
| Immortal Skeleton (Knight) | `eeeabsmobs:immortal_knight` | EEEAB's Mobs | Asterion, Advanced | Asterion | Advanced | Armoured legion bone | Line-holder; own targeting [bc] | The Immortal's host | The Immortal's structure | Defender for shieldwall squads | 6/6/5/7 | Include | The set's only defender. |
| Skeleton Ninja | `groidcinematics:sm_ninjaskeleton` | Special Mobs (port) | Asterion, Advanced | Asterion | Advanced | Vanilla skeleton body | Disguises itself as a nearby block, springs when you pass (slows) | Special Mobs | none | Hides in the walls | 6/8/6/8 | Include | A maze of identical brick is where a block that moves hurts most. |
| Immortal Shaman | `eeeabsmobs:immortal_shaman` | EEEAB's Mobs | Asterion, Elite | Asterion | Elite | Black-grey | Summons, bombs, turns allies (`ShamanSummon`, `ShamanBombing`, `ShamanWololo`), keeps away; 80 hp | The Immortal's host | The Immortal's structure | Elite by behaviour | 6/9/5/9 | Strong Include | Kill-it-first support that changes the fight. |
| Immortal Executioner | `eeeabsmobs:immortal_executioner` | EEEAB's Mobs | Asterion, Elite (live: Copper miniboss `forge_executioner`, and the base of `tesla_executioner` / `soul_executioner`) | Asterion | Elite | Grey | `ExecutionerCull`, `ExecutionerSharpImpact`; 120 hp | The Immortal's host | The Immortal's structure | Two named attacks | 6/8/5/7 | Include | Belongs with its legion. The live Copper miniboss entry uses this raw entity and should move with it; the reskinned variants are separate and untouched. |
| Cave Centipede | `alexsmobs:centipede_head` | Alex's Mobs | Asterion, Elite | Asterion | Elite | Model unseen | Segmented armoured body, 35 hp head, 8 dmg, armour 6 | Caves below y 0 | none | A long body in narrow halls | 6/7/6/8 | Include | The installed stand-in for Asterion's own centipede. |
| Mutant Skeleton | `mutantmonsters:mutant_skeleton` | Mutant Monsters | Asterion, Miniboss | Asterion | Miniboss | Bone giant | Multishot, rib-cage constrict, leap; 150 hp | Rare skeleton replacement | none | | 7/8/5/8 | Include | [tag] miniboss. An ossuary giant for a crypt maze. |
| Beheaded Knight | `legendary_monsters:beheaded_knight` | Legendary Monsters | Barrow, Miniboss (live: Asterion `maze_beheaded` [cfg]) | Asterion | Miniboss | Grey plate with red cloth [tx]: reads in red brick | Grab-and-throw, ghost uppercut (`BHGrabAndThrowGoal`, `GhostUppercutGoal`); 195 hp, armour 14 | Collapsed Kingdom | Collapsed Kingdom dungeon | A headless gladiator | 7/9/4/8 | Strong Include | [tag] miniboss, already live here. A labyrinth arena champion; wrong for a Nordic barrow. |
| Hercules Beetle | `groidcinematics:antarchy_hercules_beetle` | Antarchy (port) | none | Asterion | Miniboss | Maroon carapace, gold horn [tx]: the set's colours | Horn lift and flick, wingcase gale that turns arrows, body drop then 1.5 s open; 650 hp, 30 dmg, 40 on the charge [src] | Thoraxis | none | A beetle miniboss for a beetle dungeon | 9/9/6/9 | Conditional | Blockers: 650 hp and 40 dmg sit far above every tagged miniboss (needs scaling to about 200); its class is a `TamableAnimal`; it flies, so test it in a walled arena. Brain not yet watched in game. |
| Maze Slime | `twilightforest:maze_slime` | Twilight Forest | Asterion, Normal | (none) | Normal | Maze-brick skin; model unseen | Slime split | Twilight Forest | The Labyrinth | | 5/3/8/3 | Conditional | Filler only; the set has bodies enough. |
| Pinch Beetle | `twilightforest:pinch_beetle` | Twilight Forest | Asterion, Advanced | (none) | Advanced | Model unseen | Charges, pinches, carries | Twilight Forest | The Labyrinth | Carry-off | 6/7/8/4 | Conditional | Its carry overlaps the Springbug's haul. Add if the Springbug proves too rare. |
| Skeleton Creeper | `graveyard:skeleton_creeper` | The Graveyard | Asterion, Advanced | (none) | Advanced | Bone creeper | Exploder | Graveyards (w20) | Graveyards, ruins | | 6/5/6/5 | Conditional | The only exploder Asterion could have; not needed with Spit Bug and Fire Beetle area denial. |
| Slime Beetle | `twilightforest:slime_beetle` | Twilight Forest | Asterion, Normal | (none) | Reject | Model unseen | Slowing spit, backs off | Twilight Forest | The Labyrinth | | 5/5/8/2 | Reject | Superseded by the Spit Bug in the same role. |
| Revenant | `graveyard:revenant` | The Graveyard | Asterion, Normal | (none) | Reject | Grey with red [tx] | Melee, patrols | Graveyards (w25) | Graveyards, ruins | | 6/5/7/2 | Reject | A third melee undead beside the Immortal Skeleton and Ghoul. |
| Petrified | `crypticfoes:petrified` | Cryptic Foes | Asterion, Advanced | Cursed Tomb | Normal | | | | | | | Moved | See the Tomb. |
| Acolyte | `graveyard:acolyte` | The Graveyard | none (live: Asterion summoner) | (none) | Reject | Illager | Patrols | Graveyard crypts | Crypt, haunted house | | 3/4/5/3 | Reject | A living illager; the Shaman is the legion's summoner. |
| Ignited Berserker | `cataclysm:ignited_berserker` | Cataclysm | none (live: Asterion `labyrinth_berserker`) | (none) | Reject | Fire armour | 65 hp | Burning Arena (Nether) | Ignis's arena | | 3/7/2/3 | Reject | Ignis's fire guard: wrong palette and structure. |
| Immortal Skeleton (Mage) | `eeeabsmobs:immortal_mage` | EEEAB's Mobs | none | (none) | Reject | | Caster | The Immortal's host | | | 6/6/5/2 | Reject | The Shaman holds the caster slot. |
| Immortal Skeleton (Warrior) | `eeeabsmobs:immortal_warrior` | EEEAB's Mobs | none | (none) | Reject | | Melee | The Immortal's host | | | 6/5/5/2 | Reject | Same role as the Immortal Skeleton. |
| Rambler | `opposing_force:rambler` | Opposing Force | none | (none) | Reject | Cream bone cage [tx] | Flail and jab, flees sun; 60 hp | Opposing Force caves (w20) | none | | 6/7/4/3 | Reject | Good mob, but the set has bone enough and nothing ties it to a labyrinth. |
| Block and Chain Goblin, Upper/Lower Goblin Knight | `twilightforest:blockchain_goblin` and kin | Twilight Forest | earlier Asterion | (none) | Reject | | | Goblin Knight Stronghold | | | 3/6/2/2 | Reject | Armoured goblins: neither crypt dead nor maze beasts. |

## 3. Toxic Caves (`toxic`)

Radrock caves, pre-war ruins, spilled waste, acid light. Boss: the Irradiated Creeper variant; live minibosses `containment_prowler`,
`cave_brainiac`, `toxic_tank` [cfg]. The biome itself has only three hostiles (Gammaroach, Nucleeper, Brainiac); the rest are chosen for
disease or mutation as a mechanic.

**Final roster (9):** Normal: Gammaroach, Slug, Amalgam. Advanced: Nucleeper, Gadlisk, Potion Slime. Elite: Viruleon. Miniboss: Brainiac,
Mutant Zombie.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Gammaroach | `alexscaves:gammaroach` | Alex's Caves | Toxic, Normal | Toxic Caves | Normal | Irradiated roach | Fast swarm melee, 14 hp | Toxic Caves (w55) | none | The biome's vermin | 9/5/10/8 | Strong Include | Source biome, source mod. |
| Slug | `opposing_force:slug` | Opposing Force | Toxic, Normal | Toxic Caves | Normal | Slimy cave slug | Bite leaves Slug Infestation (more slugs burst out) and poison | Damp caves (w100) | none | Infestation | 7/7/6/8 | Include | Disease as a mechanic, at Normal cost. |
| Amalgam | `more_critters:amalgam` | More Critters | Toxic, Advanced | Toxic Caves | Normal | Zombie, skeleton and creeper fused in one body, grey-lime [tx] | Plain melee, 30 hp, 6 dmg [bc] | No biome spawn found | none | The mutated body | 8/4/4/6 | Include | Earns its place by look alone, so it is a Normal, not an Advanced: it has no mechanic. |
| Nucleeper | `alexscaves:nucleeper` | Alex's Caves | Toxic, Advanced | Toxic Caves | Advanced | Walking warhead | Siren, then a huge radioactive blast; 40 hp | Toxic Caves (w45) | none | Kill it or leave | 9/9/10/9 | Strong Include | The biome's signature. |
| Gadlisk | `skarrier_mobs:gadlisk` | Skarrier Mobs | Toxic, Advanced | Toxic Caves | Advanced | Lime frilled lizard [tx] | Contagion and Poison on hit, leaves a gas cloud | Any overworld (w12) | none | Contagion | 8/7/5/8 | Include | The set's plague-giver. |
| Potion Slime | `groidcinematics:sm_potionslime` | Special Mobs (port) | Toxic, Advanced | Toxic Caves | Advanced | Slime tinted by its potion | A random effect on every hit; its colour tells you which | Special Mobs | none | Readable random effect | 6/7/5/7 | Include | Chemical sludge with a tell. |
| Viruleon | `skarrier_mobs:viruleon` | Skarrier Mobs | Toxic, Elite | Toxic Caves | Elite | Black hide, green claws [tx] | Wind-up strike with a cooldown window; 100 hp, armour 8 | Any overworld (w100) | none | | 7/7/5/8 | Include | The set's only elite: a punishable heavy hitter. |
| Brainiac | `alexscaves:brainiac` | Alex's Caves | Toxic, Miniboss | Toxic Caves | Miniboss | Mutant ape | Throws waste barrels, tongue lash | Toxic Caves (w160) | live `cave_brainiac` [cfg] | | 9/8/10/9 | Strong Include | [tag] miniboss from the source biome. |
| Mutant Zombie | `mutantmonsters:mutant_zombie` | Mutant Monsters | Toxic, Miniboss | Toxic Caves | Miniboss | Grey-green giant | Roar, slam, throw; rises again unless burned | Rare zombie replacement | none | Comes back | 7/8/5/8 | Include | [tag] miniboss; a mutant in the literal sense. |
| Rotten Zombie | `dungeonsdelight:rotten_zombie` | Dungeons Delight | Toxic, Normal | (none) | Normal | Teal and purple rot [tx] | Plain zombie, armour 6 | Raised by the Monster Yam | none | | 6/4/3/4 | Conditional | A body of human size if the set needs one; the Amalgam does that with a better silhouette. |
| Venomous Spider | `groidcinematics:sm_poisonspider` | Special Mobs (port) | Toxic, Normal | (none) | Reject | Acid-green spider | Cave-spider poison at full size | Special Mobs | none | | 6/5/4/2 | Reject | A recoloured spider whose poison the Slug and Gadlisk already give. |
| Raycat | `alexscaves:raycat` | Alex's Caves | live Toxic ranged | (none) | Reject | | Tameable, hunts small animals | Toxic Caves | none | | 8/1/10/0 | Reject | Never attacks a player. |
| Mad Scientist Zombie | `groidcinematics:sm_madscientistzombie` | Special Mobs (port) | none | (none) | Reject | | Charges vanilla-class creepers | Special Mobs | none | | 6/3/5/2 | Reject | Needs vanilla creepers beside it; the Nucleeper is not one. |
| Splitting Creeper | `groidcinematics:sm_splittingcreeper` | Special Mobs (port) | none (audit: "lore port") | (none) | Reject | Creeper skin | Blast scatters mini creepers | Special Mobs | none | | 5/7/4/3 | Reject | The Nucleeper is the set's exploder. |
| Plague Zombie | `groidcinematics:sm_plaguezombie` | Special Mobs (port) | none | (none) | Reject | Teal with cyan lights (sculk, not waste) | | | | | 4/6/5/3 | Reject | Reads as the Keep; the Keep does not need it either. |
| Monster Yam, Sprinter, Mosquito Swarm | `dungeonsdelight:monster_yam`, `enemyexpansion:sprinter`, `twilightforest:mosquito_swarm` | various | none | (none) | Reject | | | Surface | | | 3/4/3/2 | Reject | Magenta plant, a fast 10 hp zombie, a surface swamp swarm. |

## 4. Magnetic Caves (`magnetic`)

Galena caverns, scarlet and azure, the ruins of a pre-war magnet works. Bosses: Polarized Prowler, Chesed; nemesis the Lodestone Golem; live
minibosses `tesla_executioner`, `cave_magnetron` [cfg]. All the biome's hostiles, electric mobs, one EEEAB relic machine (the rest of that
family goes to the Copper Works with its Annihilator), and a pull-creeper.

**Final roster (10):** Normal: Teletor, Ferrouslime, Volt, Rocky Roller. Advanced: Boundroid, Lightning Creeper, Imploding Creeper, Relic Observer.
Elite: Magnetron. Miniboss: Amethyst Crab.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Teletor | `alexscaves:teletor` | Alex's Caves | Magnetic, Normal | Magnetic Caves | Normal | Purple-blue floating magnet | Fights with a weapon it holds magnetically | Magnetic Caves (w225) | none | | 9/7/10/8 | Strong Include | The biome's commonest mob. |
| Ferrouslime | `alexscaves:ferrouslime` | Alex's Caves | Magnetic, Normal | Magnetic Caves | Normal | Iron filings | Small slimes pull together into a bigger one (`FormGoal`) | Magnetic Caves (w200) | none | Merge: kill them apart | 9/7/10/8 | Strong Include | Source biome, with a mechanic. |
| Volt | `opposing_force:volt` | Opposing Force | Magnetic, Normal | Magnetic Caves | Normal | Dark blue with cyan arcs | Leaps, fires electric charges | Caves (w60) | none | | 8/7/6/7 | Include | The set's electric ranged line. |
| Rocky Roller | `alexsmobs:rocky_roller` | Alex's Mobs | Magnetic, Normal | Magnetic Caves | Normal | Stone shell, brown-grey | Rolls into you, armour 20 | Dripstone caves | none | A tank at Normal cost | 6/6/6/6 | Include | The plain cave animal of the "caves" half. |
| Boundroid | `alexscaves:boundroid` | Alex's Caves | Magnetic, Advanced | Magnetic Caves | Advanced | Ceiling winch machine | Hangs from its winch and drops on you; armour 20 | Magnetic Caves (w350) | none | Uses the ceiling | 9/8/10/9 | Strong Include | Source biome; makes vertical caverns dangerous. |
| Lightning Creeper | `groidcinematics:sm_lightningcreeper` | Special Mobs (port) | Magnetic, Advanced | Magnetic Caves | Advanced | Pale blue creeper | Calls lightning where it blows | Special Mobs | none | | 6/7/5/7 | Include | The electric exploder. Charged, it starts a thunderstorm (SPECIAL_MOBS.md). |
| Imploding Creeper | `groidcinematics:sm_implodingcreeper` | Special Mobs (port) | none (audit: "lore port") | Magnetic Caves | Advanced | Magenta-violet [tx]: between the set's scarlet and azure, not in either | No blast: pulls everything in its radius toward it, players included | Special Mobs | none | A pull, in a set about pull | 5/8/5/9 | Include | The mechanic is magnetism itself. Nothing else in the pack drags the player. |
| Relic Observer | `eeeabsmobs:relic_observer` | EEEAB's Mobs | Magnetic, Advanced | Magnetic Caves | Advanced | Black, cyan-lit eye | Flying turret that calls lightning; 50 hp, armour 10 | Guling relic ruins | EEEAB ruins | | 8/7/6/8 | Include | The set's flyer (the Notor never attacks). A ruin machine fits a ruined magnet works. |
| Magnetron | `alexscaves:magnetron` | Alex's Caves | Magnetic, Elite (live: miniboss `cave_magnetron`) | Magnetic Caves | Elite | Loose metal blocks | Builds its body from loose metal and rolls as a wheel; 30 hp | Magnetic Caves (w80) | none | Assembles itself | 9/8/10/9 | Strong Include | An elite by mechanic. As a miniboss its 30 hp is too thin unless the variant scales it. |
| Amethyst Crab | `cataclysm:amethyst_crab` | Cataclysm | Magnetic, Miniboss | Magnetic Caves | Miniboss | Crystal-backed crab, purple and grey | Burrows and smashes; 200 hp | Underground | Amethyst nest | | 6/8/6/8 | Include | [tag] miniboss. The crystal-cave half; purple is off the scarlet/azure palette. |
| Dicer | `opposing_force:dicer` | Opposing Force | none | (none) | Advanced | Purple body with red and blue [tx] | Laser eye (`DicerLaserGoal`); 36 hp | Caves (w15) | none | Laser | 6/7/5/5 | Conditional | Its red and blue match the set's polarity, but the Volt and Teletor hold ranged. Add if a laser is wanted. |
| Jolt | `groidcinematics:sm_joltblaze` | Special Mobs (port) | none (audit: "lore port") | (none) | Advanced | Pale cyan blaze [tx] | No fireballs: teleports to you, dodges shots by teleporting | Special Mobs | none | Anti-archer | 5/7/3/5 | Conditional | Electric look and a real answer to bows, but a blaze in a cave of magnets is a stretch. |
| Shock Cube | `more_critters:shock_cube` | More Critters | Magnetic, Advanced | (none) | Reject | Hollow cyan cube | None: no target selector, no attack; right-click with a bottle gives Bottle o' Electricity [bc] | No biome spawn | none | | 7/0/3/0 | Reject | Incorrectly selected: it is a harvestable critter, not an enemy. |
| Notor | `alexscaves:notor` | Alex's Caves | live Magnetic flyer | (none) | Reject | | Scans, no attack | Magnetic Caves | none | | 9/0/10/1 | Reject | Harmless. |
| Relic Earthshaker | `eeeabsmobs:relic_earthshaker` | EEEAB's Mobs | Magnetic, Miniboss (live: Copper `forge_earthshaker`, tier boss, nemesis [cfg]) | (none) | Reject | | 150 hp, dust rings | Guling relic ruins | EEEAB ruins | | 7/8/6/0 | Reject | A main boss in our Delve (the Copper nemesis). Out of scope. |
| Relic Ripper | `eeeabsmobs:relic_ripper` | EEEAB's Mobs | Magnetic, Elite | Copper Works | Elite | | | | | | | Moved | See the Copper Works. |
| Trembler, Dripper, Crystalline Slime, Fractured | `opposing_force:trembler`, `more_critters:dripper`, `mobcompack:crystallineslime`, `legendary_monsters:fractured` | various | none | (none) | Reject | | | | | | 4/5/4/2 | Reject | A second roller, a 20 hp hopper, a magenta 4 hp slime, a Collapsed Kingdom ghost. |

## 5. Cursed Tomb (`tomb`)

A sand-buried necropolis, the trap-heavy set. Bosses: Dune Sentinel, Cursed Pharaoh, Sirok; nemesis the Mutant Husk; live minibosses
`mummified_aptrgangr`, `tomb_gladiator`, `tomb_wadjet`, `tomb_skeletosaurus` [cfg]. Cataclysm's Cursed Pyramid gives the core.

**Final roster (9):** Normal: Koboleton, Scorpion, Petrified. Advanced: Guster, Bomber, Snap, Desert Spider. Elite: none. Miniboss: Kobolediator,
Wadjet.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Koboleton | `cataclysm:koboleton` | Cataclysm | Tomb, Normal | Cursed Tomb | Normal | Tan-grey kobold skeleton | Fast; knocks your weapon away | Desert | Cursed Pyramid, desert sites | Disarm | 9/7/10/8 | Strong Include | The pyramid's own raider. |
| Scorpion | `enemyexpansion:scorpion` | Enemy Expansion | Tomb, Normal | Cursed Tomb | Normal | Brown plated scorpion | Leap, venom tail; 24 hp | Hot overworld biomes (w100) | none | | 8/6/7/7 | Include | The tomb's scorpion. |
| Petrified | `crypticfoes:petrified` | Cryptic Foes | Asterion, Advanced | Cursed Tomb | Normal | Tan clay skeleton hung from a stone [tx]: sandstone colours | Throws stones and keeps away (`PetrifiedShootStoneGoal`, `AvoidEntityGoal`); 20 hp | No biome spawn (placed) | none found | A kiting ranged unit | 8/7/4/8 | Include | Moved: its clay reads as a tomb, not red brick. Replaces the Weathered Skeleton as the ranged line. |
| Guster | `alexsmobs:guster` | Alex's Mobs | Tomb, Advanced | Cursed Tomb | Advanced | A living sandstorm | Sand shots; lifts and throws you | Deserts, badlands | none | | 8/8/8/8 | Include | Desert native with a real disruption. |
| Bomber | `legendary_monsters:bomber` | Legendary Monsters | Tomb, Advanced | Cursed Tomb | Advanced | Sandstone-coloured [tx] | Swells and bursts (`BomberSwellGoal`) | Desert (w75) | Ruined pyramid | | 8/6/9/7 | Include | The tomb's exploder, native to a pyramid. Model still unseen. |
| Snap | `skarrier_mobs:snap` | Skarrier Mobs | Tomb, Advanced | Cursed Tomb | Advanced | Buried jaws, tan | Does not move; 5 hp, 10 dmg | Desert (w20) | none | A living trap | 7/6/8/8 | Include | Belongs in the trap set. Place it, do not scatter it. |
| Desert Spider | `groidcinematics:sm_desertspider` | Special Mobs (port) | Tomb, Advanced | Cursed Tomb | Advanced | Sandy spider | Blinds, slows, nauseates, Vulnerability | Special Mobs: deserts | none | The curse-giver | 6/8/6/8 | Include | The set's "curse" element as a bite. |
| Kobolediator | `cataclysm:kobolediator` | Cataclysm | Tomb, Miniboss (live: Tomb `tomb_gladiator`; also Asterion `arena_gladiator`, Stone `petrified_gladiator`) | Cursed Tomb | Miniboss | Pyramid gladiator | Sleeps until woken; 180 hp, 14 dmg | Desert | Cursed Pyramid (own room) | | 9/8/10/9 | Strong Include | [tag] miniboss. Its Asterion entry is wrong: the Pyramid's and nowhere else's. |
| Wadjet | `cataclysm:wadjet` | Cataclysm | Tomb, Elite (live: Tomb `tomb_wadjet`, miniboss) | Cursed Tomb | Miniboss | Cobra priestess | Spear charge, sandstorm magic; 150 hp | Desert | Cursed Pyramid (own room) | | 9/8/10/8 | Strong Include | Reclassified from Elite: Groid Tags and the live config both call it a miniboss, and it guards a room of its own. |
| Emperor Scorpion | `groidcinematics:antarchy_emperor_scorpion` | Antarchy (port) | none | Cursed Tomb | Miniboss | Navy-blue plate [tx]: not sand | Claw pin with two stings, tail sweep, burrow and emerge, venom pools, harden riposte; 420 hp, 28 dmg [src] | Thoraxis | none | Burrows like the Corrodent, at boss scale | 4/9/3/7 | Conditional | A superb kit, but boss-scale numbers and a shell the wrong colour. Needs scaling and a sand retexture. |
| Trawler | `skarrier_mobs:trawler` | Skarrier Mobs | none | Cursed Tomb | Miniboss | Sand-swimmer | Swims through sand and grabs; 160 hp | Badlands (w10) | none | Sand swimming | 7/8/7/7 | Conditional | [tag] miniboss and a natural fit for a sand-buried tomb, but it needs sand floors deep enough to swim in. Test in the scarab pit. |
| Manticore | `groidcinematics:antarchy_manticore` | Antarchy (port) | none | Cursed Tomb | Advanced | Not checked | Quill volley (sticks in blocks), sting, pounce; flies past 12 blocks; 60 hp [src] | The Queen's summon / Thoraxis | none | | ?/8/3/7 | Conditional | The Tomb has no flyer and a manticore is a desert myth. Its skin was not looked at. |
| Mummy Cat, Reanimated, Scarab | `arkane_domains:mummy_cat_entity`, `:reanimated`, `:beetle` | Arkane Domains | none | Cursed Tomb | Normal | Models unseen | Thin: 10 hp, few goals; the beetle has 1 hp | Pharaoh's pyramid | Arkane temple | Real mummies | ?/3/9/6 | Conditional | The only mummies in the pack. Research gap: look in game. |
| Husk | `minecraft:husk` | Minecraft | Tomb, Normal | (none) | Reject | Vanilla | Hunger on hit | Desert | Desert pyramids | | 6/3/8/3 | Reject | Vanilla filler; the Koboleton holds the melee line with a mechanic. |
| Weathered Skeleton | `groidcinematics:sm_weatheredskeleton` | Special Mobs (port) | Tomb, Normal | (none) | Reject | Vanilla skeleton body | Fast, Hunger arrows | Special Mobs: deserts | none | | 6/5/6/3 | Reject | The Petrified is the better ranged line. |
| Desiccated Silverfish | `groidcinematics:sm_desiccatedsilverfish` | Special Mobs (port) | none | (none) | Normal | Grey-green silverfish [tx] | Undead, soaks up water, Hunger | Special Mobs | none | | 5/4/6/4 | Conditional | Scarab-pit swarm filler if wanted. |
| Mutant Husk | `mutantmore:mutant_husk` | Mutant More | Tomb, Miniboss (live: Tomb nemesis `sand_husk`, tier boss [cfg]) | (none) | Reject | | Sand geysers, boss bar | Deserts | none | | 8/8/8/0 | Reject | A main boss in our Delve. Out of scope. |
| Skeletosaurus | `legendary_monsters:skeletosaurus` | Legendary Monsters | Sanctum (live: Tomb `tomb_skeletosaurus`) | Soul Sanctum | Miniboss | | | Soul Sand Valley | Skeletosaurus nest | | | Moved | See the Sanctum: its mod spawns it there. |
| Sand Creeper, Skeloraptor, Resurrected Guard, Gargoyle | `groidcinematics:sm_sandcreeper`, `legendary_monsters:skeloraptor`, `arkane_domains:resurrected_guard`, `:gargoyle_entity` | various | earlier Tomb | (none) | Reject | | | | | | 5/3/6/2 | Reject | A second exploder, a tameable fossil, a tameable 20 hp guard, a 10 hp flyer with no behaviour. |

## 6. Copper Works (`copper`)

A buried pre-Groid workshop vault; its own doc names Cataclysm's ancient factory and EEEAB's coreforge as models. Boss: Relic Annihilator;
nemesis Relic Earthshaker; live minibosses `forge_executioner`, `forge_prowler`, `forge_golem` [cfg]. Machines only: no undead, no illagers.

**Final roster (9):** Normal: Copper Creep, Flame Construct, Beeper. Advanced: The Watcher, Chagrin Sentry. Elite: Factory, Relic Ripper.
Miniboss: The Prowler, Wrought.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Copper Creep | `dungeonnowloading:copper_creep` | Dungeon Now Loading | Copper, Normal | Copper Works | Normal | Literal copper [tx] | Sits, hates water, calls lightning | Dungeon Now Loading | none found | The only copper mob in the pack | 10/6/6/8 | Strong Include | The set's name, walking. |
| Flame Construct | `ydtwo:flame_construct` | Yazz's Dungeons | Copper, Normal | Copper Works | Normal | Stone furnace with a lava core [tx] | Fire and knockback; 20 hp, armour 5 | Yazz's dungeons | Yazz dungeon rooms | A forge on legs | 9/6/7/8 | Include | Forge machinery that walks. |
| Beeper | `illageandspillage:beeper` | Illage and Spillage | Copper, Normal | Copper Works | Normal | Small iron machine | Beeps, swells, bursts; own targeting [bc] | Built by a Factory | none | | 7/6/5/7 | Include | The set's exploder; works without its Factory. |
| The Watcher | `cataclysm:the_watcher` | Cataclysm | Copper, Advanced | Copper Works | Advanced | Grey drone, red eye | Strafes and shoots; 25 hp | Overworld | The Harbinger's laboratory | | 8/7/9/8 | Strong Include | From the very factory the set is modelled on. |
| Chagrin Sentry | `illageandspillage:chagrin_sentry` | Illage and Spillage | Copper, Advanced | Copper Works | Advanced | Iron gun turret | Rapid fire; can be stunned (`RapidFireGoal`, `StunGoal`) | Placed by Engineers | none | A turret with an answer | 7/7/5/8 | Include | A machine gun post; the set has no other fixed gun. |
| Factory | `illageandspillage:factory` | Illage and Spillage | Copper, Elite | Copper Works | Elite | Teal-grey machine | Stationary (speed 0, no goals [bc]); keeps building Pokers, Snipers and Beepers until broken; 30 hp | Thrown by an Engineer | none | An encounter objective | 7/8/5/9 | Include | Break the machine or fight its output: a room puzzle no other mob gives. |
| Relic Ripper | `eeeabsmobs:relic_ripper` | EEEAB's Mobs | Magnetic, Elite | Copper Works | Elite | Black-grey machine | Sawing combo (`RRCuttingAttack`), lightning; 75 hp | Guling relic ruins | EEEAB ruins (the coreforge) | | 8/8/8/8 | Include | Moved: the Relic Annihilator is this set's boss, and EEEAB's coreforge is its model. |
| The Prowler | `cataclysm:the_prowler` | Cataclysm | Copper, Miniboss (live `forge_prowler`) | Copper Works | Miniboss | Sawblade war machine | Sawblades, charge; 160 hp | Overworld | The Harbinger's laboratory | | 9/8/9/9 | Strong Include | [tag] miniboss from the modelled factory. |
| Wrought | `skarrier_mobs:wrought` | Skarrier Mobs | Copper, Miniboss | Copper Works | Miniboss | Dark wrought iron and stone [tx] | Shockwaves, three attack patterns; 120 hp | Any overworld outside Alex's Caves (w34) | none | | 7/7/5/8 | Include | [tag] miniboss: an iron hulk. |
| Poker | `illageandspillage:poker` | Illage and Spillage | Copper, Normal | (Factory output) | Normal | Iron machine, cyan lights | Stabs; 6 hp, 1 dmg | Built by a Factory | none | | 7/3/5/4 | Conditional | Too weak to roster alone. It comes from the Factory. |
| Sniper | `illageandspillage:sniper` | Illage and Spillage | Copper, Normal | (Factory output) | Normal | Iron machine | Long-range shot; 4 hp; only two goals [bc] | Built by a Factory | none | | 7/4/5/4 | Conditional | As the Poker. |
| Oil Engineer | `groidcinematics:mb_oil_engineer` | Lu's More Bosses (port) | Copper, Normal | (none) | Normal | Model unseen | Ranged; 8 hp | The Copper Monstrosity's crew | none | | ?/4/7/5 | Conditional | Literally copper's crew, but 8 hp and unseen. Look at it first. |
| Armored Blaze | `groidcinematics:sm_armoredblaze` | Special Mobs (port) | Copper, Elite | (none) | Elite | Blaze in iron plates; model unseen | Untouchable until melee knocks its plates off | Special Mobs: Nether | none | Plates | 5/9/3/7 | Conditional | A great mechanic on a Nether fire spirit. Fits only if the forge rooms want a "boiler". |
| Engineer | `illageandspillage:engineer` | Illage and Spillage | Copper, Advanced | (none) | Reject | Illager | Throws machines, repairs them, keeps away | Raids | none | | 3/8/3/6 | Reject | A living illager; other illagers were rejected for exactly that. The Factory can be placed directly. |
| Gatling Skeleton | `groidcinematics:sm_gatlingskeleton` | Special Mobs (port) | Copper, Advanced | (none) | Reject | Vanilla skeleton | Fires almost every tick | Special Mobs | none | | 3/7/3/4 | Reject | A skeleton, not a machine. The Chagrin Sentry is the gun. |
| Carminite Golem | `twilightforest:carminite_golem` | Twilight Forest | Copper, Advanced | (none) | Reject | Model unseen; carminite red | Plain melee; 40 hp | Twilight Forest | Dark Tower | | 4/4/3/3 | Reject | Plain melee in another structure's red. |
| Wheel of Death | `legionary:wheel_of_death` | Legionary | Copper, Advanced | (none) | Reject | Spiked wheel | None of its own: speed 0, no goals, no targeting; dies to any hit; bounces only when the Unbreakable throws it [bc] | Legionary | The Unbreakable's arena | | 6/1/2/1 | Reject | A boss's thrown projectile, not a foe. |
| Immortal Golem | `eeeabsmobs:immortal_golem` | EEEAB's Mobs | none (live Copper miniboss `forge_golem`) | (none) | Reject | Bone pile | Copies its owner's target; 12 hp | The Immortal's summon | | | 4/2/3/1 | Reject | A 12 hp summon used as a miniboss: wrong in the live config. |
| Immortal legion | `eeeabsmobs:immortal_*` | EEEAB's Mobs | live Copper families | Asterion | | | | | | | | Moved | Undead in a machine vault: see Asterion. |
| Wardling | `ancient_forgemastery:wardling` | Ancient Forgemastery | live Copper skirmisher | (none) | Reject | | 1 hp | | | | 5/1/5/1 | Reject | 1 hp. |
| Nauticrawl, Excavator | `more_critters:nauticrawl`, `ydtwo:excavator` | various | none | (none) | Reject | Brass diving crab; illager miner | | Ocean; Yazz | | | 5/4/2/2 | Reject | A swimmer that fights badly on land; an illager that breaks blocks. |

## 7. Frozen Prison (`frozen`)

An ice-locked prison fortress under a glacier. Bosses: Frost Sentinel, Alpha Yeti, Malkuth; live minibosses `rime_aptrgangr`,
`frostbitten_warden`, `frozen_mutant`, `snow_golem_mutant` [cfg]. The Frosted Prison's four inmates, then frozen things from frozen places.

**Final roster (11):** Normal: Draugr, Tortured Soul, Maw. Advanced: Elite Draugr, Freeze, Snow Creeper, Ice Witch. Elite: Royal Draugr, Icy Enderman.
Miniboss: Aptrgangr, Mutant Frozen Zombie.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Draugr | `cataclysm:draugr` | Cataclysm | Frozen, Normal | Frozen Prison | Normal | Frozen inmate | Melee; 28 hp | Frozen biomes | Frosted Prison | | 9/5/10/8 | Strong Include | The source structure's base enemy. |
| Tortured Soul | `aquamirae:tortured_soul` | Aquamirae | Frozen, Normal | Frozen Prison | Normal | Pale sailor in ice shards [tx] | Melee | Ice maze | Frozen ships | | 8/5/8/7 | Include | Frozen dead that do not look like the draugr. |
| Maw | `aquamirae:maw` | Aquamirae | Frozen, Normal | Frozen Prison | Normal | Pale teal predator [tx] | Leaps (`LeapAtTarget`) | Ice maze (w200) | none | | 8/6/8/7 | Include | The prison's vermin and its skirmisher. |
| Elite Draugr | `cataclysm:elite_draugr` | Cataclysm | Frozen, Advanced | Frozen Prison | Advanced | Frozen inmate | Crossbow with a punishable reload | Frozen biomes | Frosted Prison (own piece) | Reload window | 9/7/10/8 | Strong Include | The prison's ranged line. |
| Freeze | `skarrier_mobs:freeze` | Skarrier Mobs | Frozen, Advanced | Frozen Prison | Advanced | Living ice pillar [tx] | Freezes you solid (`setTicksFrozen`, Frostbite); 40 hp | Cold overworld (w10) | none | | 8/7/6/8 | Include | Frost as a mechanic. |
| Snow Creeper | `groidcinematics:sm_snowcreeper` | Special Mobs (port) | Frozen, Advanced | Frozen Prison | Advanced | Snowy creeper | Blast cases the room in ice and raises strays | Special Mobs: snow | none | | 7/8/6/8 | Include | The exploder with an aftermath. |
| Ice Witch | `groidcinematics:sm_icewitch` | Special Mobs (port) | Frozen, Advanced | Frozen Prison | Advanced | Witch in ice colours | Slows you, then walls you in with ice | Special Mobs: snow | none | You need a pickaxe | 6/8/6/8 | Include | The set's support. |
| Royal Draugr | `cataclysm:royal_draugr` | Cataclysm | Frozen, Elite | Frozen Prison | Elite | Shielded captain | Blocks; armour 5; 30 hp | Frozen biomes | Frosted Prison (own pieces) | | 9/7/10/8 | Strong Include | An elite by its block. |
| Icy Enderman | `groidcinematics:sm_icyenderman` | Special Mobs (port) | Frozen, Elite | Frozen Prison | Elite | Enderman in ice | Slowness V and Mining Fatigue on hit, teleports | Special Mobs: snow | none | Punishes standing still | 6/8/5/7 | Include | A real threat; an enderman's body is its weakness. |
| Aptrgangr | `cataclysm:aptrgangr` | Cataclysm | Frozen, Miniboss (live `rime_aptrgangr`) | Frozen Prison | Miniboss | Prison giant | 160 hp, 18 dmg | Frozen biomes | Frosted Prison (own room) | | 9/8/10/9 | Strong Include | [tag] miniboss. |
| Mutant Frozen Zombie | `mutantmore:mutant_frozen_zombie` | Mutant More | Frozen, Miniboss (live `frozen_mutant`) | Frozen Prison | Miniboss | Frozen giant | Icicle attacks | Frozen biomes | none | | 7/8/7/7 | Include | [tag] miniboss. |
| Winter Wolf | `twilightforest:winter_wolf` | Twilight Forest | Frozen, Advanced | (none) | Advanced | Model unseen | Frost-breath cone, leap; 30 hp | Snowy forest (w5) | none | | 6/7/4/5 | Conditional | A forest wolf in a prison; the Maw holds the skirmisher slot. |
| Stray | `minecraft:stray` | Minecraft | Frozen, Normal | (none) | Reject | Vanilla | Slowing arrows | Frozen biomes | | | 6/4/8/2 | Reject | The Elite Draugr is the ranged line, and the Snow Creeper raises strays anyway. |
| Frostbitten Golem | `legendary_monsters:frostbitten_golem` | Legendary Monsters | live Frozen miniboss and nemesis | (none) | Reject | | | | Frostbitten temple | | | Reject | A tier 2 boss [tag]: its live miniboss entry breaks the rule. |
| Mutant Snow Golem | `mutantmonsters:mutant_snow_golem` | Mutant Monsters | live Frozen miniboss | (none) | Reject | | Flees rain, moves back to a village | | | | 6/5/3/2 | Reject | A golem on the player's side by design. |
| Frozen Zombie, Frozen Slime, Snowflake Spider, Snow Guardian, Ice Cores, Yeti, Ice Spikes Enderman | various | various | some earlier Frozen | (none) | Reject | | | | | | 5/4/4/2 | Reject | Each repeats a role the roster already holds better (Tortured Soul, Freeze, Maw, Royal Draugr, Snow Creeper, Icy Enderman). |
| Maze Mother | `aquamirae:maze_mother` | Aquamirae | none | (none) | Reject | | | Ice maze waters | | | 7/6/5/3 | Reject | [tag] miniboss, but a swimmer. |

## 8. Stone Labyrinth (`stone_labyrinth`)

A buried stone maze gone green with moss; Dungeon Now Loading's labyrinth and Temple of Duality. Bosses: Ancient Guardian, Unbreakable,
Fairkeeper Ouros; nemesis Overgrown Colossus; live minibosses `petrified_gladiator`, `labyrinth_garhold`, `stone_giant` [cfg].

**Final roster (13):** Normal: Hollow, Whimper, Hanging Spider, Zombiflore. Advanced: Scuttle, Sealed Chaos, Ambusher, Mantis, Gravel Creeper.
Elite: Garhold, Ballista Golem, Spawner Carrier. Miniboss: Mutant Jungle Zombie.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Hollow | `dungeonnowloading:hollow` | Dungeon Now Loading | Stone, Normal | Stone Labyrinth | Normal | A pair of eyes | Breaks torches, charges | Dungeon Now Loading | The Labyrinth | Breaks light | 9/7/10/8 | Strong Include | The labyrinth's shade. |
| Whimper | `dungeonnowloading:whimper` | Dungeon Now Loading | Stone, Normal | Stone Labyrinth | Normal | Small flying shade | Charge; 10 hp | Dungeon Now Loading | The Labyrinth (freed from Sealed Chaos) | | 8/5/10/6 | Include | The set's flyer, and what a broken Sealed Chaos lets out. |
| Hanging Spider | `opposing_force:hanging_spider` | Opposing Force | Stone, Normal | Stone Labyrinth | Normal | Brown-black spider | Hangs on a thread, drops on you | Opposing Force (w50) | none | Ceiling drop | 7/7/5/7 | Include | Uses the vaulted ceilings. |
| Zombiflore | `skarrier_mobs:zombiflore` | Skarrier Mobs | Stone, Normal | Stone Labyrinth | Normal | Green-teal plant corpse [tx] | Two stages: kill it and the flower head (`flore_head`) keeps coming | Jungle, lush caves (w20) | none | Two-stage | 7/7/6/7 | Include | Overgrowth that fights. |
| Scuttle | `dungeonnowloading:scuttle` | Dungeon Now Loading | Stone, Advanced | Stone Labyrinth | Advanced | Stone crab statue | Wakes, sweeps a flamethrower; 50 hp, armour 20 | Dungeon Now Loading | The Labyrinth (sleeps) | | 9/8/10/8 | Strong Include | The labyrinth's own. |
| Sealed Chaos | `dungeonnowloading:sealed_chaos` | Dungeon Now Loading | Stone, Advanced | Stone Labyrinth | Advanced | A caged thing | Cannot move; throws chaos bolts; breaking it frees a Whimper | Dungeon Now Loading | The Labyrinth | | 9/7/10/7 | Include | The labyrinth's own fixed caster. |
| Ambusher | `legendary_monsters:ambusher` | Legendary Monsters | Stone, Advanced | Stone Labyrinth | Advanced | Spiked stone slab | Lies in the floor and bites; 50 hp | Legendary Monsters | Ancient stronghold | A creature that is a floor trap | 8/7/7/8 | Include | A ruin's own trap creature. |
| Mantis | `groidcinematics:antarchy_mantis` | Antarchy (port) | none | Stone Labyrinth | Advanced | Orchid green and pink [tx]: moss and flowers | Freezes while watched and darts in when you look away; feint, catch (arms reach 8 blocks and haul you in), a display that dazes; 50 hp, 9 dmg [src] | Thoraxis | none | A stalker that plays on where you look | 8/9/5/9 | Strong Include | Its colours belong in an overgrown ruin, and corridors with corners are where "only moves when you look away" works best. |
| Gravel Creeper | `groidcinematics:sm_gravelcreeper` | Special Mobs (port) | none (audit: "lore port") | Stone Labyrinth | Advanced | Grey gravel creeper [tx] | Blast throws a shower of falling gravel | Special Mobs | none | Buries you | 8/7/5/7 | Include | The set had no exploder; this one is made of its own rubble. |
| Garhold | `dungeonnowloading:garhold` | Dungeon Now Loading | Stone, Elite (live miniboss `labyrinth_garhold`) | Stone Labyrinth | Elite | Stone gargoyle | Hovers, dives, seizes and carries you; breaks into a Broken Garhold; 35 hp | Dungeon Now Loading | The Labyrinth (chained to the ceiling) | Two forms | 9/9/10/9 | Strong Include | An elite by behaviour; its 35 hp is thin for the live miniboss slot unless the variant scales it. |
| Ballista Golem | `dungeonnowloading:ballista_golem` | Dungeon Now Loading | Stone, Elite | Stone Labyrinth | Elite | Stone and timber [tx] | Explosive bolts, reload window, melee swat; 100 hp, 19 dmg | Dungeon Now Loading | The Labyrinth (sleeps) | | 9/8/10/8 | Include | Model still unseen; texture fits. |
| Spawner Carrier | `dungeonnowloading:spawner_carrier` | Dungeon Now Loading | Stone, Elite | Stone Labyrinth | Elite | Mossy stone with a spawner cage [tx] | Walks with a live spawner on its back, smashes | Dungeon Now Loading | The Labyrinth (spawn override) | A moving spawner | 9/8/10/9 | Strong Include | The set's summoner. |
| Mutant Jungle Zombie | `mutantmore:mutant_jungle_zombie` | Mutant More | Stone, Miniboss | Stone Labyrinth | Miniboss | Vine-grown giant | Choke grab | Jungles | none | | 7/8/6/8 | Include | [tag] miniboss for the overgrown half. |
| Carniflore | `skarrier_mobs:carniflore` | Skarrier Mobs | Stone, Advanced | (none) | Advanced | Red and green plant [tx] | Rooted; resistance while closed; 60 hp | Jungle, lush caves (w60) | none | | 7/6/6/4 | Conditional | A third stationary threat beside the Ambusher and Sealed Chaos. |
| Skeleton Druid | `twilightforest:skeleton_druid` | Twilight Forest | Stone, Advanced | (none) | Advanced | Model unseen | Poisoning nature bolts | Dark forest (w5) | Treehouses | | 6/6/4/5 | Conditional | The set's only caster candidate; unseen and from another world. |
| Kobold, Stone Golem, Mossy Golem, Brancher, Bowlder, Breacher, Dangle | various | various | some earlier Stone | (none) | Reject | | | | | | 4/4/3/2 | Reject | Blue-furred gnolls, two tameable golems, a thin stump, a sandstone golem, a block-breaker, an unseen bamboo mob. |
| Copper Creep | `dungeonnowloading:copper_creep` | Dungeon Now Loading | Copper | Copper Works | | | | | | | | Moved | See the Copper Works. |

## 9. Soul Sanctum (`sanctum`)

Jaden's Nether Expansion's soul-slate city. Bosses: Soul Gladiator, Spiritcaller; live minibosses `soul_executioner`, `sanctum_knight` [cfg]. The
Sanctum structure's own mobs first, then the Soul Sand Valley's natives.

**Final roster (11):** Normal: Vessel, Ecto Slab, Carcass, Wex, Wraither. Advanced: Apparition, Banshee, Corpor. Elite: Wither Skeleton Knight.
Miniboss: Withered Abomination, Skeletosaurus.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Vessel | `netherexp:vessel` | Nether Expansion | Sanctum, Normal | Soul Sanctum | Normal | Soul-sand body | Soul thrower; 24 hp | Soul Sand Valley (w30) | Sanctum | | 9/6/10/8 | Strong Include | Source structure, source biome. |
| Ecto Slab | `netherexp:ecto_slab` | Nether Expansion | Sanctum, Normal | Soul Sanctum | Normal | Soul-fire slime | Touch levitates and confuses | Nether Expansion | Sanctum | | 9/7/10/7 | Include | The Sanctum's own. |
| Carcass | `netherexp:carcass` | Nether Expansion | Sanctum, Normal | Soul Sanctum | Normal | Red flayed skeleton [tx] | Lies as a prop; reanimates after it is killed | Nether Expansion | Sanctum | Gets back up | 7/8/10/9 | Strong Include | In the Sanctum's own files and never used before. |
| Wex | `bygonenether:wex` | Bygone Nether | Sanctum, Normal | Soul Sanctum | Normal | Pale blue soul vex | Swarm flyer; 14 hp | Bygone Nether catacombs | Catacombs (Soul Sand Valley) | | 8/6/8/7 | Include | The set's swarm flyer. |
| Wraither | `bygonenether:wraither` | Bygone Nether | Sanctum, Normal | Soul Sanctum | Normal | Ragged wither skeleton [tx] | Melee; releases a Wex when it dies; 25 hp | Bygone Nether catacombs | Catacombs | Death spawns a flyer | 7/6/8/7 | Include | Pairs with the Wex. |
| Apparition | `netherexp:apparition` | Nether Expansion | Sanctum, Advanced | Soul Sanctum | Advanced | Ghost | Enters the room's gargoyle statues and fights from them (`PossessGargoyleStatueGoal`) | Soul Sand Valley (w30) | Sanctum | Uses the room's statues | 9/9/10/9 | Strong Include | The set's best mechanic, tied to its own blocks. |
| Banshee | `netherexp:banshee` | Nether Expansion | Sanctum, Advanced | Soul Sanctum | Advanced | Teal ghost | Teleports, screams: Nausea, Slowness, Weakness | Nether Expansion | Sanctum (spawn override) | | 9/7/10/8 | Include | The Sanctum's disruptor. |
| Corpor | `bygonenether:corpor` | Bygone Nether | Sanctum, Advanced | Soul Sanctum | Advanced | Heavy wither skeleton [tx] | Brute; 60 hp | Bygone Nether catacombs | Catacombs | | 7/5/8/7 | Include | The set's brute; plain, but needed. |
| Wither Skeleton Knight | `bygonenether:wither_skeleton_knight` | Bygone Nether | Sanctum, Elite | Soul Sanctum | Elite | Plated wither skeleton | A shield you break with an axe; 60 hp | Bygone Nether catacombs | Catacombs | | 7/7/8/8 | Include | The set's defender. |
| Withered Abomination | `legendary_monsters:withered_abomination` | Legendary Monsters | Sanctum, Miniboss (live: Keep `keep_abomination`) | Soul Sanctum | Miniboss | Soul-fortress horror | Rings, heavy blows; 190 hp | Nether | Soul fortress remains | | 8/8/8/9 | Strong Include | [tag] miniboss. Its live Keep entry should move here. |
| Skeletosaurus | `legendary_monsters:skeletosaurus` | Legendary Monsters | Sanctum, Miniboss (live: Tomb `tomb_skeletosaurus`) | Soul Sanctum | Miniboss | Walking fossil | 150 hp, armour 15 | Soul Sand Valley (w0.5) | Skeletosaurus nest | | 7/7/9/8 | Include | [tag] miniboss. Its own mod spawns it in the Soul Sand Valley. |
| Wisper | `skarrier_mobs:wisper` | Skarrier Mobs | none | (none) | Advanced | Dark grey [tx] | Audit says wither-skull barrages; its goals show only melee and flight [bc] | Soul Sand Valley (w4) | none | | 6/?/9/6 | Conditional | Right habitat; its ranged attack is unconfirmed. Look in game. |
| Stampede | `netherexp:stampede` | Nether Expansion | Sanctum, Elite | (none) | Elite | Brown beast [tx] | Charges, picks up items, heals; anger spreads; 80 hp | Nether Expansion | none found | | 5/7/4/6 | Conditional | Off the soul palette and tied to no Sanctum structure. |
| Soulsand Valley Enderman | `endermanoverhaul:soulsand_valley_enderman` | Enderman Overhaul | Sanctum, Advanced | (none) | Reject | Skeletal, soul fire | An enderman's moves, faster | Soul Sand Valley (w2) | none | | 8/4/9/2 | Reject | A skin with no new attack: the audit's own rule for every other biome enderman. |
| Soul Vulture | `alexsmobs:soul_vulture` | Alex's Mobs | Sanctum, Normal | (none) | Reject | Cyan and black | Perches, dives, drains health | Soul Sand Valley fossils | none | | 8/6/9/3 | Reject | A third flyer beside the Wex and Banshee. |
| Resurrected Knight | `legendary_monsters:resurrected_knight` | Legendary Monsters | live Sanctum `sanctum_knight` | (none) | Reject | Collapsed Kingdom plate | Works with the Beheaded Knight (`RSSynergy`) | Collapsed Kingdom | | | 4/8/2/3 | Reject | Another structure's knight, and half of a pair whose other half is now Asterion's. |
| Mutant Wither Skeleton | `mutantmore:mutant_wither_skeleton` | Mutant More | none | (none) | Miniboss | | | | | | 7/7/6/4 | Conditional | [tag] miniboss and on theme, but the set has two minibosses from its own biome. |
| Soul Skeleton, Wither Knight (BFB), Gatling / Ninja / Spitfire Wither Skeleton, Warphopper, Dropbear, False Carcass | various | various | some earlier Sanctum | (none) | Reject | | | | | | 5/5/4/2 | Reject | Another arena's skeletons, Special Mobs repeats of roles held (Skeleton Ninja is Asterion's), a Warped Forest animal, a red bear, the Carcass's decoy twin. |

## 10. Dwemer Ruin (`dwemer`)

Mebahel's Dwarven ruins. Boss: the Dwarven Centurion [cfg]. The source mod has four automatons, and one is the boss.

**Final roster (4):** Normal: Dwarven Spider. Advanced: Dwarven Sphere, Dwarven Spider Guardian. Elite: Automaton. Miniboss: none.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Dwarven Spider | `groidcinematics:mb_dwarven_spider` | Mebahel (port) | Dwemer, Normal | Dwemer Ruin | Normal | Brass worker | Melee | Dwemer ruins | Dwemer ruins | | 10/5/10/8 | Strong Include | The source mod's worker. |
| Dwarven Sphere | `groidcinematics:mb_dwarven_sphere` | Mebahel (port) | Dwemer, Advanced | Dwemer Ruin | Advanced | Brass sphere | Rolls as a ball, unfolds; bow mode and blade mode | Dwemer ruins | Dwemer ruins | Two modes | 10/8/10/9 | Strong Include | The source mod's best. |
| Dwarven Spider Guardian | `groidcinematics:mb_dwarven_spider_guardian` | Mebahel (port) | Dwemer, Advanced | Dwemer Ruin | Advanced | Larger brass spider | Jump attack | Dwemer ruins | Dwemer ruins | | 10/6/10/7 | Include | MEBAHEL.md calls it an elite; its kit is one jump, so Advanced. |
| Automaton | `groidcinematics:myth_automaton` | Mobs of Mythology (port) | Dwemer, Elite | Dwemer Ruin | Elite | Bronze colossus | 100 hp, 16 dmg; smokes at half and a quarter health | Mobs of Mythology | none | | 8/6/4/8 | Include | The only other brass construct. |
| Dwarven Centurion | `groidcinematics:mb_dwarven_centurion` | Mebahel (port) | Dwemer, Miniboss (live: Dwemer `boss`, also a family) | (none) | Reject | Brass giant | Steam breath, hammer and axe arms | Dwemer ruins | Dwemer ruins | | 10/9/10/0 | Reject | The set's main boss. Its live family entry (min 2) also breaks the rule. |
| Gilded Golem | `netherman:gilded_golem` | Cult of Azazel | none | (none) | Reject | Gold golem; model unseen | Melee; 100 hp, 15 dmg | Azazel's city | Mansion city | | 6/4/2/5 | Reject | Belongs to the cult's story. |
| Sentry (Aether), Tough Silverfish | `aether:sentry`, `groidcinematics:sm_toughsilverfish` | various | none | (none) | Reject | | | | | | 3/3/2/2 | Reject | A grey Aether cube; an armoured silverfish. |

## 11. Draugr Barrow (`draugr`)

Mebahel's Nordic crypts. Boss: the Dead Horn [cfg]. All of Mebahel's Draugr-mod mobs, and one flying ghost.

**Final roster (9):** Normal: Draugr, Draugr Archer, Skeleton Warrior, Wraith. Advanced: Draugr Wight, Draugr Scourge, Flame Atronach. Elite: Infernal
Draugr. Miniboss: Draugr Overlord.

| Mob | Registry ID | Source Mod | Current Assignment | Recommended Dungeon | Classification | Visual Fit | Combat Quality | Original Habitat | Structure Association | Unique Qualities | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Draugr | `groidcinematics:mb_draugr` | Mebahel (port) | Barrow, Normal | Draugr Barrow | Normal | Nordic dead | Blocks, drinks potions, melee | Nordic barrows | Barrows | | 10/7/10/8 | Strong Include | The barrow's dead. |
| Draugr Archer | `groidcinematics:mb_draugr_archer` | Mebahel (port) | Barrow, Normal | Draugr Barrow | Normal | Nordic dead | Archer; blocks, potions | Nordic barrows | Barrows | | 10/6/10/8 | Strong Include | The ranged line. |
| Skeleton Warrior | `groidcinematics:mb_skeleton_warrior` | Mebahel (port) | Barrow, Normal | Draugr Barrow | Normal | Nordic skeleton | Loses its head and fights on | Nordic barrows | Barrows | | 10/7/10/7 | Include | |
| Wraith | `graveyard:wraith` | The Graveyard | Barrow, Normal | Draugr Barrow | Normal | Grey hooded ghost | Flies, melee; 27.5 hp | Graveyards | Crypts | | 7/6/6/8 | Include | The barrow has no flyer of its own. |
| Draugr Wight | `groidcinematics:mb_draugr_wight` | Mebahel (port) | Barrow, Advanced | Draugr Barrow | Advanced | Nordic dead | Frost spells and a blade | Nordic barrows | Barrows | | 10/7/10/7 | Include | |
| Draugr Scourge | `groidcinematics:mb_draugr_scourge` | Mebahel (port) | Barrow, Advanced | Draugr Barrow | Advanced | Nordic dead | Ice-spike spell from range | Nordic barrows | Barrows | | 10/7/10/8 | Include | |
| Flame Atronach | `groidcinematics:mb_flame_atronach` | Mebahel (port) | Barrow, Advanced | Draugr Barrow | Advanced | Fire elemental | Firebolts | Conjured | Barrows | | 8/6/9/6 | Include | The Infernal Draugr's companion; fine alone too. |
| Infernal Draugr | `groidcinematics:mb_infernal_draugr` | Mebahel (port) | Barrow, Elite | Draugr Barrow | Elite | Nordic dead in fire | Fire magic, dodges, conjures Flame Atronachs | Nordic barrows | Barrows | Summoner | 10/8/10/9 | Strong Include | The set's summoner. |
| Draugr Overlord | `groidcinematics:mb_draugr_overlord` | Mebahel (port) | Barrow, Miniboss | Draugr Barrow | Miniboss | Draugr lord | Spin, block, special, falling rubble; own boss bar | Nordic barrows | The crypt's boss marker | | 10/8/10/9 | Strong Include | The source mod's lord; the Dead Horn is the set's boss, so this is its miniboss. |
| Haunted Knight | `legendary_monsters:haunted_knight` | Legendary Monsters | Barrow, Elite | (none) | Reject | Collapsed Kingdom ghost plate; no texture found | Parries (`KnightParryGoal`); 50 hp | Legendary Monsters | Collapsed Kingdom | | 4/8/2/5 | Reject | The same reason its sibling was cut from the Keep. |
| Beheaded Knight | `legendary_monsters:beheaded_knight` | Legendary Monsters | Barrow, Miniboss | Asterion | Miniboss | | | | | | | Moved | See Asterion. |
| Lich | `groidcinematics:sm_undeadwitch` | Special Mobs (port) | none | (none) | Reject | A witch | Raises skeletons | Special Mobs | none | | 3/7/3/6 | Reject | The summoner the barrow lacks, in the wrong body; the Infernal Draugr summons. |
| Cursed Armor | `majruszsdifficulty:cursed_armor` | Majrusz's Difficulty | none | Draugr Barrow | Advanced | Unresolved | Unresolved | | | Animated armour | ?/?/?/7 | Conditional | Research gap: class and model never resolved. |
| Nightmare, Twilight Wraith, Kept host | `graveyard:nightmare`, `twilightforest:wraith`, `groidcinematics:kept_*` | various | none | (none) | Reject | | | | | | 4/6/3/2 | Reject | A horror stalker, a worse wraith, Helvar's host (lore). |

---

## 12. Reconsidered and still rejected (no set)

Every entry in REJECTED_MOBS.md not covered above was reread. These stay out; the reasons stand unless noted.

| Mob | Registry ID | Source Mod | Best possible set | V/C/E/R | Final Verdict | Reasoning |
|---|---|---|---|---|---|---|
| Stratoshark | `groidcinematics:antarchy_stratoshark` | Antarchy (port) | none | 2/9/1/3 | Reject | A superb pack brain, but sky sharks need open air. |
| Scorpion (Antarchy) | `groidcinematics:antarchy_scorpion` | Antarchy (port) | Tomb | 4/6/3/2 | Reject | Teal or blue shell [tx]; the Enemy Expansion scorpion is the Tomb's. |
| Runic Enderman, Mirage Enderman, Blinding Enderman, Lightning Enderman | `groidcinematics:sm_*enderman` | Special Mobs (port) | none | 4/7/3/4 | Reject | Good mechanics (beam and levitation, illusions) on enderman bodies with no set's colours; the Icy Enderman is the one kept. |
| Witch of Shadows | `groidcinematics:sm_shadowswitch` | Special Mobs (port) | Keep | 3/7/4/4 | Reject | Blindness and Wither on a witch body; the Watcher owns "takes your sight" in the Keep. |
| Pale Spider, Weaver, Cave Weaver, Mother Spider, Mother Cave Spider, Flying Spider | `groidcinematics:sm_*spider` | Special Mobs (port) | Tomb, Stone | 5/6/4/3 | Reject | Every set already has its spider. The Weaver's webs were the nearest miss (Tomb corners). |
| Blinding Silverfish, Firebrat, Tough Silverfish | `groidcinematics:sm_*silverfish` | Special Mobs (port) | Keep | 4/5/4/2 | Reject | Tan or fire silverfish with no set. |
| Zombie Brute, Hungry Zombie, Fire Zombie, Mini Creeper, Sniper Skeleton, Spitfire / Fire Skeleton, the blazes and magma cubes | `groidcinematics:sm_*` | Special Mobs (port) | none | 3/6/2/2 | Reject | Vanilla bodies with a stat or fire twist; no fire set exists. |
| Fractured Apostle, Flameborn Guard and Warrior, Flame Drifter, Wandering Eye, Chorusling, Stratling, Hovering Hurricane | `legendary_monsters:*` | Legendary Monsters | none | 3/7/1/2 | Reject | End station, cloud temple and Collapsed Kingdom crews: themes with no set. |
| Deeplings, Lionfish, Symbiocto, Hippocamtus, Cindaria, Clawdian, Coral Golem, Coralssus, Urchinkin, Drowned Host | `cataclysm:*` | Cataclysm | none | 2/7/1/2 | Reject | Sunken City and Scylla's structure: no sea set. |
| Ender Golem, Endermaptera | `cataclysm:ender_golem`, `:endermaptera` | Cataclysm | none | 2/7/1/2 | Reject | The Ruined Citadel (End). The Ender Golem is also Magnetic's live nemesis. |
| Ignited Revenant | `cataclysm:ignited_revenant` | Cataclysm | none | 2/7/1/2 | Reject | Ignis's arena. |
| Deep One family, Mine Guardian, Hullbreaker | `alexscaves:*` | Alex's Caves | none | 2/6/1/2 | Reject | Abyssal Chasm, underwater. |
| Candy Cavity mobs, Tremorsaurus, Relicheirus | `alexscaves:*` | Alex's Caves | none | 1/6/1/1 | Reject | Other Alex's Caves biomes. |
| Murmur | `alexsmobs:murmur` | Alex's Mobs | Keep | 4/5/5/3 | Reject | Neutral by its goals (no attack target found [bc]); the Watcher owns its role. |
| Howler | `crypticfoes:howler` | Cryptic Foes | none | 4/7/3/3 | Reject | Its roar breaks blocks: no place in built rooms. |
| Illager Invasion casters, Absorber, Igniter, Corrupted Pillager / Vindicator | various | various | none | 2/7/1/2 | Reject | Living illagers; no set is an illager fort. |
| Ashlord guards, Soul Skeleton, Wither Knight, pirates | `block_factorys_bosses:*` | Block Factory's Bosses | none | 3/5/2/2 | Reject | Other bosses' arenas and ships. |
| Mutant Creeper, Enderman, Blaze, Hoglin, Phantom, Shulker | `mutantmonsters:*`, `mutantmore:*` | Mutant mods | none | 3/8/2/2 | Reject | [tag] minibosses with no set (the Mutant Creeper is Toxic's boss base). |
| Enemy Expansion surface mobs (Troll, Vampire, Huntsman, Goblin, Wasp, Tarantula, Starved, Slugger) | `enemyexpansion:*` | Enemy Expansion | none | 3/5/2/2 | Reject | Surface monsters; the Tarantula would be a second spider. |
| Biome endermen (Enderman Overhaul) | `endermanoverhaul:*` | Enderman Overhaul | none | 4/3/4/1 | Reject | Skins with no new attack. |
| Metus Oblita, RealmRPG demons, More Critters novelties, Walking Crops, Aether mobs | various | various | none | 1/4/1/1 | Reject | Their own stories, surface or comedy mobs, another dimension. |
| Latcher, Whettled, Winged | `groidcinematics:latcher`, `:whettled`, `:winged` | Groid World | none | ?/6/1/2 | Reject | A boss's swarm (lore mobs of ours). |

---

## 13. Final summary

### Totals

| | Count |
|---|---|
| Evaluation rows (each mob judged once; 6 more rows only point to where a moved mob is judged) | 210 |
| Strong Include | 43 |
| Include | 69 |
| Conditional | 24 |
| Reject | 74 rows (26 of them group several mobs that share one reason, e.g. the Sunken City crew) |
| Selected for the rosters (Strong Include + Include) | **112** (was 139) |

### Rosters by class

| Dungeon | Normal | Advanced | Elite | Miniboss | Total |
|---|---|---|---|---|---|
| Ancient Keep | 3 | 5 | 2 | 3 | 13 |
| Asterion | 3 | 6 | 3 | 2 | 14 |
| Toxic Caves | 3 | 3 | 1 | 2 | 9 |
| Magnetic Caves | 4 | 4 | 1 | 1 | 10 |
| Cursed Tomb | 3 | 4 | 0 | 2 | 9 |
| Copper Works | 3 | 2 | 2 | 2 | 9 |
| Frozen Prison | 3 | 4 | 2 | 2 | 11 |
| Stone Labyrinth | 4 | 5 | 3 | 1 | 13 |
| Soul Sanctum | 5 | 3 | 1 | 2 | 11 |
| Dwemer Ruin | 1 | 2 | 1 | 0 | 4 |
| Draugr Barrow | 4 | 3 | 1 | 1 | 9 |
| **All** | **36** | **41** | **17** | **18** | **112** |

No mob is in two sets. The per-set tables were counted from the file: every Strong Include and Include row is one roster slot.

### Best newly found

- **Springbug and Spit Bug** (Asterion): the beetles Asterion was missing, with brains we already wrote.
- **Mantis** (Stone Labyrinth): moves only while unwatched. The best new mob of the pass.
- **Imploding Creeper** (Magnetic): pulls you in, in a set about magnetism.
- **Gravel Creeper** (Stone Labyrinth): the set's first exploder, made of rubble.

### Previously overlooked, now included

Mantis, Springbug, Spit Bug, Imploding Creeper, Gravel Creeper (all filed by the audit as "ported lore" and never weighed).

### Moved

| Mob | From | To | Why |
|---|---|---|---|
| Petrified | Asterion | Cursed Tomb | Tan clay [tx] |
| Beheaded Knight | Draugr Barrow | Asterion | Red trim; already live there |
| Relic Ripper | Magnetic Caves | Copper Works | Its family's boss is Copper's |
| Wadjet | Tomb Elite | Tomb Miniboss | Groid Tags and the live config |
| Amalgam | Toxic Advanced | Toxic Normal | No mechanic |
| Withered Abomination (live) | Keep | Soul Sanctum | Its own habitat |
| Skeletosaurus (live) | Tomb | Soul Sanctum | Its own habitat |
| Immortal Executioner (live) | Copper miniboss | Asterion Elite | Its legion |
| Kobolediator (live) | also Asterion | Tomb only | The Pyramid's |

### Incorrectly selected before

- **Main bosses as minibosses**: Dwarven Centurion, Mutant Husk, Relic Earthshaker.
- **Not enemies**: Shock Cube (a harvestable critter), Wheel of Death (a boss's projectile).
- **Broke the audit's own rules**: Engineer (illager), Soulsand Valley Enderman (a skin), Haunted Knight (Collapsed Kingdom ghost).
- **Redundant**: Umber Spider, Shriekbat, Soul Vulture, Slime Beetle, Revenant, Venomous Spider, Stray, Husk, Weathered Skeleton, Gatling
  Skeleton, Carminite Golem.
- **In the live config now** (not in DA, worth fixing when rosters are wired): Frostbitten Golem (tier 2 boss) as a Frozen miniboss; Mutant Snow
  Golem (player-side) as a Frozen miniboss; Immortal Golem (12 hp summon) as a Copper miniboss; Raycat and Notor as families; Ignited Berserker and
  Acolyte in Asterion.

### Dungeons short of suitable candidates

- **Dwemer Ruin**: 4 mobs and no miniboss. Nothing else in the pack is brass. Needs new work (a variant of the Sphere or Automaton is the obvious
  start, outside this evaluation's scope).
- **Cursed Tomb**: no elite and no flyer. Conditionals that would fill it: Manticore (flyer), Trawler and Emperor Scorpion (minibosses), the
  Arkane Domains mummies.
- **Toxic Caves**: no flyer; one elite.
- **Magnetic Caves**: one elite, one miniboss (the live `tesla_executioner` variant and `cave_magnetron` carry the miniboss slot today).
- **Copper Works**: two Advanced; nothing between its Normals and its Elites but a drone and a turret.
- **Draugr Barrow, Stone Labyrinth**: one miniboss each.

### Research gaps

- **Not seen**: the Twilight Forest picks (Fire Beetle, Minotaur), the Cave Centipede, the Ballista Golem's model, the Bomber's model, the Oil
  Engineer, the Armored Blaze, the Manticore's skin, the Wisper's ranged attack, the Haunter's spells. Look in game before shipping.
- **Hercules Beetle**: its brain has not been watched in game (ANTARCHY_OVERHAUL.md), and its numbers need scaling.
- **Majrusz's Difficulty** (Cursed Armor, Tank, Giant): classes never resolved, yet Tank and Giant are live Toxic and Stone minibosses.
- **Arkane Domains mummies**: unrendered and thin.
- **Asterion's own beetles, centipede and construct**: the jar is gone; unported, uninspectable.
- **Dwarven Sphere and Centurion**: the audit read their goal classes swapped (the Sphere carries `DwarvenCenturion*` goals, the Centurion
  `DwarvenSpiderGuardian*`). Probably the decompiled mod's shared classes; worth a look when the Dwemer set is next touched.
- **Antarchy mobs' habitat**: Thoraxis only; no overworld spawning, so their E scores are low by rule, not by fit.
