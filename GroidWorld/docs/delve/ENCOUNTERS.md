# Delve encounters: rooms, squads, minibosses, bosses, variants

The combat overhaul of 2026-11-04 (0.172.0). Code: `memory/delve/` (`Plan`, `Director`, `Fight`, `BossKit`, `Pylon`, `Encounters`, `Element`,
`VariantTypes`), `compat/<mod>/delve/` (the variant types). Data: `data/groidcinematics/memory/delve/encounters.json` (written by
`tools/make_encounters.py`) and `themes.json` (rooms and families). Fights in general: `FIGHTS.md`.

## What was wrong (the audit)

- **No miniboss rooms.** The sets' miniboss arenas (`maze_court`, `arena_stands`, every `grand_hall`...) were plain `elite`/`combat` rooms. An
  "elite" was a set elite at x2.5 health with random traits; a guardian the same at x4.5. Nothing was named, nothing had moves of its own.
- **The optional boss was not optional.** `nemesisRoom()` turned the floor's *largest* fight room into the Nemesis, wherever it stood in the tree,
  often with rooms behind it, and its fight began the moment you walked in. Its boss was the orb tier's trial boss, not the set's (a Cataclysm boss
  in the Magnetic Caves), and on the top orb a Mythic one.
- **Toxic and Magnetic had no boss**: their arenas got a random trial boss. Frozen, Tomb and Copper ended on Mythic (tier 5) bosses.
- **Thin tables**: Toxic had 3 families, Magnetic 5; no defender, summoner or disruptor existed as a role; fights were a budget buy, never a shape.
- **Every fight looked the same**: soul fire and flame for every telegraph in every set.
- **The Defend pylon** (see below).

## Room categories

| kind | where | what |
|---|---|---|
| combat | fight rooms | a purge (often an authored squad) or a goal (`FIGHTS.md`) |
| elite | rooms that allow it | an elite with traits and a squad built round it (`elite` squads) |
| ambush | rooms that allow it | the whole fight sprung at once, from the doorways and the high ground |
| **miniboss** | the set's miniboss arenas (`kinds` has `miniboss`) | one named variant from the roster's `minibosses`, sometimes an escort; on floor 1 half the time, every floor after |
| guardian | the floor's end room | the roster's `guardians` variant with an escort (a set with none: the old guardian purge) |
| **nemesis** | a **dead end** at least two rooms from the entrance whose room allows `nemesis` (else `miniboss`) | the optional boss; floors 2 and 3, one in three (sure with Haunted, Pact 10 or the Pathfinder oath) |
| boss | the set's boss room, last floor | the roster's `bosses` variant (Asterion keeps its Minotaur bout; a set with none keeps its themes.json boss) |

`tools/wire_encounters.py` marks the arenas: a room built as one (its `kinds` list `elite` first, docs/DELVE_ROOMS.md) or a grand hall, 17+ across, takes
`miniboss`; 25+ across also `nemesis`. Each floor's big rooms draw different foes (`Delve.foes`), chosen when the floor is planned so the door can name
them (an optional boss's name only with the Pathfinder oath).

**The optional boss** waits behind an open door. Walking in starts nothing: a challenge shrine stands at the far side ("Challenge / its name /
Optional. Pays a relic, a gem and Fragments. / Stand here to begin."). Standing on it bars the doors and wakes the boss at 75% of its strength. Being a
dead end, leaving it costs nothing and blocks nothing; it never counts toward the floor's quota.

## Which bosses

**No Mythic (tier 5) boss in any delve. Tier 4 only in a hard run** (the Esoteric orb, or Difficulty 6+). The rest are tier 1-3 bosses and the pack's
minibosses (`groid:minibosses`), repurposed: re-skinned, given the set's element and a kit. `Encounters.pick` enforces it at run time from the Groid
Tags (a variant type of ours goes by its base's tier), whatever the data says; the orb-trial fallback is filtered the same way; `EncountersTest` checks the
data. In a hard run a tier 4 option is drawn three times in five when the pool has one.

| set | minibosses | guardians | boss | optional boss | hard boss (tier 4) |
|---|---|---|---|---|---|
| Frozen | Rime-Bound Aptrgangr, Frostbitten Golem, Mutant Frozen Zombie, Mutant Snow Golem | Aptrgangr, Frozen Zombie | **Frost Sentinel**, Rime Yeti | Frostbitten Golem, Rime Yeti | Malkuth |
| Tomb | **Mummified Aptrgangr**, Kobolediator, Wadjet, Skeletosaurus | Mummified Aptrgangr, Kobolediator | Dune Sentinel, Cursed Pharaoh | Sand-Cursed Husk | Sirok |
| Copper | Executioner, Prowler, Immortal Golem | Golem, Executioner | Relic Annihilator | Relic Earthshaker | none |
| Stone Labyrinth | **Petrified Gladiator**, Garhold, Stone-Skinned Giant | Gladiator, Giant | Ancient Guardian, The Unbreakable | Overgrown Colossus | Fairkeeper Ouros |
| Magnetic | **Tesla Executioner**, Magnetron | Magnetron, Tesla Executioner | **Polarized Prowler** | Lodestone Golem | Chesed |
| Toxic | **Containment Prowler**, Brainiac, Hazmat Brute | Prowler, Brainiac | **Irradiated Mutant Creeper** | Breached Prowler | none (Tremorzilla does not fit indoors) |
| Ancient Keep | Deepslate Sentinel, Forsaken, Withered Abomination | Sentinel | (Last of Deepslate) | The Keep's Warden | Twisted Warden (optional boss) |
| Asterion | Kobolediator, Ignited Berserker, Beheaded Knight | Kobolediator | (the Minotaur) | Minoshroom, Minoshroomtaur | none |
| Sanctum (rosters only) | **Soul Executioner**, Resurrected Knight | Soul Executioner | **Soul Gladiator**, Spiritcaller | Spiritcaller | none |

Bold: a variant type of our own (its own id and skin, below).

## Variants

A **variant** is a boss or miniboss of a set: an entity, a tier (miniboss or boss), the set's element, a kit of **moves**, **phases**, and multipliers.
Its entity is either a pack mob as it is (kept, given the kit) or a **variant type** of ours.

**Variant types are entities of their own.** The Frost Sentinel is the Dune Sentinel's class and model registered as
`groidcinematics:frost_sentinel`, drawn with its own texture. Being its own id it is its own boss to the Groid Tags, the fight tracker, the ledger and
the website (add it to a tier tag for it to be tracked), and the base's own scenes and compat never fire for it. Nine so far:

| id | base | set |
|---|---|---|
| frost_sentinel | legendary_monsters:dune_sentinel | Frozen |
| petrified_gladiator | cataclysm:kobolediator | Stone Labyrinth |
| mummified_aptrgangr | cataclysm:aptrgangr | Tomb |
| containment_prowler | cataclysm:the_prowler | Toxic |
| polarized_prowler | cataclysm:the_prowler | Magnetic |
| soul_gladiator | cataclysm:kobolediator | Sanctum |
| tesla_executioner | eeeabsmobs:immortal_executioner | Magnetic |
| soul_executioner | eeeabsmobs:immortal_executioner | Sanctum |
| irradiated_creeper | mutantmonsters:mutant_creeper | Toxic |

### Adding a variant

**First:** a variant's art follows `docs/MOB_ART.md` (kit-bashed and painted from the host, never a hue shift), and a miniboss must pass the
miniboss bar there. The hue-shift pipeline below (`make_delve_skins.py`) made the nineteen placeholder types and is not for new work.

1. **A type of its own** (skip for a pack mob as it is): one line in the base mod's `compat/<mod>/delve/DelveVariants`
   (`VariantTypes.add("<id>", "<base id>", Base::new, Base::attributes)`), one renderer in its `DelveVariantsClient` (the base's renderer returning
   `VariantTypes.skin("<id>")`), and a texture: a line in `tools/make_delve_skins.py` (base texture, light and dark hue and saturation), run it, look at
   `--sheet`. The hitbox is copied from the base at setup. Never a tier 5 base. A new compat package needs its `init` line in `GroidCinematics`.
2. **Its kit**: a `v(...)` line in `tools/make_encounters.py` (name, title, entity, tier, element, moves, phases; `hard=True` for tier 4,
   `bar=False` when the mob shows its own bar), its id in a set's roster, then `python tools/make_encounters.py`.
3. `./gradlew test` (`EncountersTest`), and `-Pautoshot=delvefoes` to see it.

### Moves (`BossKit`)

Every move is telegraphed on the floor in the set's element (a ring of coloured dust that tightens as it nears, a line that brightens), started by the
element's charge sound, and lands as its burst and impact sound with its status (frost slows and chills, acid irradiates, the curse withers...).
One move at a time, never the same twice running, `every` ticks apart (less with depth).

| move | what | answer |
|---|---|---|
| nova | a ring grows out from the boss | jump it |
| lance | one line toward you (three after a phase), each in turn | step off |
| barrage | 3-6 circles round you, one after another | keep moving |
| slam | the ground round the boss heaves; it roots itself to do it | get out of reach (punishes hugging) |
| field | three patches of bad ground for ten seconds | fight round them |
| pull | drags you in, then slams | run before the pull ends |
| rite | it roots itself and chants (a circle, enchant glyphs) | hurt it by 6% of its health: the chant breaks and it is staggered; else aid comes |
| storm | the whole room is drawn to strike but for three shining safe circles | get into one |
| charge | marks a line, charges down it | sidestep |

**Phases** at health thresholds: the boss roars, the phase line shows as a subtitle, the bar takes a numeral; it learns moves, acts faster, calls
aid, sets the room's **hazard** going (bad ground under you every 7-10 s) or raises a **ward**: three wardstones (the element's block) round the room,
beams to the boss, which cannot be hurt; strike them apart (3 blows + depth/6) and it is staggered and loses 4%; take 30 s and the ward drinks back 8%.

**Staggered**: glowing, slowed, weakened, white bar; every blow lands x1.5 (`DelveEvents`). From a broken chant or ward.

**Intro**: the name as a title, its epithet below, its roar, its element bursting round it; it holds still 2.5 s. Its bar (`bar`) is ours when the mob
has none of its own.

## Elements

`encounters.json` "elements": telegraph, burst, linger and aura particles (an id, or `dust:#rrggbb[:size]`; telegraphs are coloured dust so they always
read), the charge, impact, roar, summon and hazard sounds, the status a blow leaves, the bar colour and the wardstone. A modded particle or sound not
installed falls back to vanilla. Every fight in a set is drawn in its element, elite traits too (mortar rings, charger lines, burning ground).

| element | set | look |
|---|---|---|
| frost | Frozen | pale blue rings, Twilight snow, Skor's ice sounds, slowness and chill |
| curse | Tomb | gold rings, Cataclysm sandstorm and the Remnant's sounds, wither |
| forge | Copper | orange rings, Forgemastery embers and steam, EEEAB's machine sounds |
| stone | Stone Labyrinth | grey rings, Block Factory dust, Legendary Monsters' impacts, a stagger slow |
| magnetic | Magnetic | azure rings, EEEAB sparks, Alex's Caves magnet sounds |
| toxic | Toxic | green rings, vent smoke and acid bubbles, Irradiated |
| sculk | Ancient Keep | teal rings, sculk souls, the Forsaken's sounds, darkness |
| bronze | Asterion | Greek-fire orange rings, flame |
| soul | Sanctum | cyan rings, Nether Expansion embers and soul cloud, the vessel's sounds |

## Squads and roles

Roles: melee, ranged, skirmisher, brute, flyer, support, **defender**, **summoner**, **disruptor**. The last four always carry their knack, whatever the
mob does by itself, shown by name: a support mends (Mender), a defender shields those near it (Anchor: x0.6 damage taken), a summoner calls one
cheap foe every 12 s (three of its own at most: Conjurer), a disruptor snares you every 8 s (a ring under you, then rooted: Hexer). A set with no mob
of a role lends one of its cheap melee or ranged mobs the knack.

**Squads** (a roster's `squads`): authored shapes by room size (SMALL under 120 cells of floor, MEDIUM under 350, LARGE, VERTICAL when a third is up
high). Six in ten purges draw one that suits the room and has not been seen in the last four fights; its line is said as the fight begins. Every set
has the same eight shapes under its own names: a shieldwall (defender before shooters), a summoner and guard, a pincer (skirmishers and shooters,
large or vertical rooms), a mended host, a snare line (disruptors and a brute), a small pack, a sniper nest (vertical), and an elite's guard.

## Defend: the pylon, rebuilt (`Pylon`)

It was janky: raiders were picked by the parity of their UUID (shooters and flyers that could never reach it among them), shoved at it by
velocity twice a second (sliding, through other mobs), it drained 1% per foe within 4 blocks with no blow to be seen, its health was floating text,
and once it fell the player waited out the clock behind barred doors for nothing.

Now: at most **two raiders** at a time, chosen from the foes that walk (melee, skirmishers, brutes, disruptors) and can path to it, nearest first;
they glow, walk there and **strike** it once a second (a swing, sparks, a clang) for 1.5-4.5% by their attack (two left alone take it in about 12 s). **Hit a raider and it turns on you**:
peeling raiders off is the job; one stuck for five seconds gives up. The pylon (lodestone under an end rod) has a **bar** (blue, yellow under 60%,
red under 30%, seconds left in its name) and a **ring** on the floor: inside it you stand under Resistance. If it falls the clock stops, nothing more
comes, and the room is an ordinary fight to finish that pays nothing.

## Rewards

| encounter | pays |
|---|---|
| normal, elite | as before (`FIGHTS.md`, `Plan.reward`) |
| miniboss | a rare boon (a relic one time in three), then a gear pick; 15 + depth Fragments, a key; 3 Points, 5 Echoes |
| guardian | a rare boon, a gear pick, the routes (as before) |
| optional boss | a relic pick, a gem, 30 + 2 x depth Fragments; 12 Points, 15 Echoes |
| boss | the run's win |
| **first kill** | the first time a player fells any variant: it goes in their Found list and the run banks 10 Echoes |

## Dev

`./gradlew runClient -Pautoshot=delvefoes -Pdelvetheme=<set> -Pautoshotgui`: every variant type of ours lined up (`foes_lineup_<n>.png`), then a
miniboss arena, the optional boss's shrine (shown, then stood on) and a Defend room (`foes_<what>_<n>.png`). `Delve.devRoom(p, kind, variant)` stages
a named one. Tests: `EncountersTest` (rosters, skins, tiers, dead ends, squads).

## Rosters from FINAL_MOB_EVALUATION (2026-11-12)

`themes.json` families and elites, and `make_encounters.py` minibosses, now follow `research/FINAL_MOB_EVALUATION.md`: its Strong Include and Include
rows are each set's families; rejects are gone (Dwemer only loses its boss from the families). New minibosses: Wretch (Keep), Mutant Skeleton
(Asterion), Mutant Zombie (Toxic), Amethyst Crab (Magnetic), Wrought (Copper), Mutant Jungle Zombie (Stone), Withered Abomination and Skeletosaurus
(Sanctum). Removed from miniboss lists: Kobolediator and Ignited Berserker (Asterion), Immortal Executioner and Golem (Copper), Frostbitten Golem and
Mutant Snow Golem (Frozen; the Golem stays a nemesis), Resurrected Knight (Sanctum). Conditional rows are not wired. Draugr and Dwemer have no encounters
roster yet (the Overlord is not a miniboss there).

## Forms, one more type per set, wider elites (2026-11-13)

**Forms** (`encounters.json` "forms", `Encounters.Form`, written by `make_encounters.py`'s `forms4`): every element has four, the same four shapes
of fight under the set's own words, so one miniboss is four different fights. A miniboss, guardian or optional boss (never the last boss) takes one
half the time on the first floor and 85% after; a form is not seen twice in a run until its element's four are spent, and only one whose moves the
room can hold is drawn. Its prefix goes before the name ("Glacial Rime-Bound Aptrgangr"), its moves and phase join the kit:

| form | stats | adds |
|---|---|---|
| bulwark (Glacial, Gilded, Riveted, Granite, Plated, Lead-Lined, Slate-Bound, Bronze-Clad, Ash-Clad) | x1.35 health, x0.9 damage, x0.88 speed, +6 armour | slam; a ward at half |
| frenzy (Ravening, Scarab-Mad, Overdriven, Shattering, Overcharged, Mutagenic, Shrieking, Bloodmad, Soul-Starved) | x0.85 health, x1.2 damage, x1.15 speed, moves 25% sooner | charge; faster still at 40% |
| caller (Wight-Calling, Grave-Calling, Foreman, Moss-Calling, Coil-Calling, Hive-Calling, Echo-Calling, Legion-Calling, Candle-Calling) | x1.1 health | rite; two adds at two thirds |
| storm (Hailborn, Sandstorm, Sparkstorm, Rockfall, Polestorm, Fallout, Deepdark, Greek-Fire, Soulstorm) | x1.05 health, moves 10% sooner | storm and barrage; bad ground from two thirds |

**A variant type of our own for every set** (ten, `compat/cataclysm|eeeab/delve/DelveVariants`, skins by `make_delve_skins.py`), each a miniboss
and a guardian of its set:

| id | base | set | name |
|---|---|---|---|
| rime_executioner | eeeabsmobs:immortal_executioner | Frozen | Rimeclad Executioner |
| gilded_gladiator | cataclysm:kobolediator | Tomb | Gilded Gladiator |
| verdigris_prowler | cataclysm:the_prowler | Copper | Verdigris Prowler |
| mossbound_aptrgangr | cataclysm:aptrgangr | Stone Labyrinth | Moss-Bound Aptrgangr |
| lodestone_gladiator | cataclysm:kobolediator | Magnetic | Lodestone Gladiator |
| blighted_executioner | eeeabsmobs:immortal_executioner | Toxic | Blighted Executioner |
| sculkbound_gladiator | cataclysm:kobolediator | Ancient Keep | Sculk-Bound Gladiator |
| brazen_prowler | cataclysm:the_prowler | Asterion | Brazen Prowler |
| barrow_aptrgangr | cataclysm:aptrgangr | Draugr | Barrow Aptrgangr; as a boss, the Barrow-King (the set's optional boss) |
| brass_prowler | cataclysm:the_prowler | Dwemer | Brass Prowler; as a boss, Brass Prowler Prime (the set's optional boss) |

Draugr and Dwemer had no optional boss; now they do.

**Elites** (`themes.json`): every set has three to five (Dwemer three), from its own families: added Reanimated and Scorpion (Tomb), Relic
Observer and Dicer (Magnetic), Corpor and Banshee (Sanctum), Brass Roller (Dwemer), Draugr Scourge and Cursed Armor (Draugr), Elite Draugr
(Frozen), Amalgam (Toxic), Flame Construct (Copper), Ambusher (Stone), Underzealot (Keep). The director never draws the same elite twice running.

**Placement fixes**: a set's fallback boss (one with no variant) and a trial boss as optional boss were set down at the room's centre with no check;
both now stand on the arena spot, fitted clear of walls (`Spawner.fit`).

## Minibosses meet a bar (2026-11-13)

Rosters cut to the minibosses that pass the bar in `docs/MOB_ART.md` ("What a miniboss is"); the review and every verdict:
`docs/proposals/DELVE_MOB_ECOSYSTEM.md`. Pack mobs that are a set's own families (Royal Draugr, Icy Stalker, Winter Wolf, Guster, Manticore,
Relic Ripper, Boiler, Factory, Ballista Golem, Spawner Carrier, Carniflore, Boundroid, Viruleon, Custodian, Brave, Watcher, Immortal
Executioner and Shaman, Centipede, Wither Knight, Corpor, Infernal Draugr, Scourge, Automaton, Spider Guardian) and the Frozen Aptrgangr are
elites or families only; the Hazmat Brute and Stone-Skinned Giant are out; Gilded Gladiator and Verdigris Prowler (a second Kobolediator and
a second Prowler in their own sets) are off the rosters. A miniboss's entity is no longer one of its set's elites (nor a family, where the set
has another of its role). Minibosses now: Frozen 2, Tomb 5, Copper 2, Stone 4, Magnetic 4, Toxic 4, Keep 4, Asterion 4, Draugr 6, Dwemer 5,
Sanctum 6; hue-shift types among them are placeholders until a set has four real ones.

## Aspects (0.229.0)

Boss rules are now Aspects (`Fight.BossRule`): Attended, Warded, Scorched, Relentless, plus **Impatient** (three minutes in, its damage ramps 2% a second) and **Last Stand** (under a tenth of its health it goes berserk). One a run, two at Pact 8; Impatient and Last Stand never come together. Frozen's finals gained the Frostbitten Colossus. Plan: `docs/proposals/DELVE_DEPTH.md`.
