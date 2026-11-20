# Delve progression and balance: audit and the difficulty ladder (proposal, 2026-11-19, not built)

Branch `claude/delve-progression-balance-dc9948`. Design only: nothing here is in the code yet. Read with `ROGUELIKE.md` (loop, Pacts, Echoes), `UPGRADES.md`
(talents, Hall lines), `OVERHAUL.md` (relics, statuses), `ENCOUNTERS.md` + `FIGHTS.md` (bosses, `Norm`), `docs/proposals/DELVE_DEPTH.md` and `DELVE_BOSS_LADDER.md`
(earlier plans this one folds together).

**How this was checked.** Counts and sums come from the shipped data (`boons.json`, `gear.json`, `curios.json`, `remembrance.json`, `talents.json`, `themes.json`,
`encounters.json`) and from reading `Pact`, `Rating`, `Norm`, `Spawner`, `RunLoot`, `GearPool`, `Delve`. **Nothing was played.** Every statement about how a fight
feels, and every target number in sections 4-6, is a hypothesis for the playtest in section 8, not a measurement.

## 1. The owner's decisions (2026-11-19, second round; they replace the first round's rings)

- **Dungeons unlock by what you beat, never by orb tier.** Any orb opens any dungeon you own. The first round's "ring = orb tier" is dropped.
- **You choose a dungeon only once you have beaten its floor 3 boss.** Until then it is reached only through the **Portal** in the hall: place an orb, walk in, and a random dungeon is picked from every one you own, **completed ones included**.
- **Per dungeon, a ladder of Descents.** Start with 3 floors. The **floor 3 boss is the keystone**: its first kill unlocks **a 4 floor Descent with a harder boss on floor 4** and **opens the next dungeon** in the tree. **Floor 5 is Zaevorath** (the "Crypt Keeper", working name). Killing him **masters** the dungeon and opens **Endless**, where every floor is harder.
- **A completed dungeon stays worth entering**: Zaevorath, the unlocked Descents, Endless and Pact remain there.
- **The unlock graph is a branching tree** (a few dungeons open at the start; a keystone opens one or two more; a new dungeon is a new leaf).
- **Orb tier does four jobs, none of them a gate** (4.4): its own **material** (every upgrade recipe needs all three tiers, no spill-down), an **Influence** that bends the dungeon, **scarcity and risk** (Esoteric is rare and about +20% foe strength), and a **loot lean**. Higher orbs add extras, never entry. Facets: kept as they are (assumed from the owner's "No" to replacing them, to confirm).
- **Meta power stays small.** Permanent unlocks widen options, stats are a minor part.
- **The Memory Hall becomes the complete hub for memories**: every dungeon is chosen there (an Atlas along the sunken bowl by the bonfire, locked ones shown too), every boss has a designed pedestal in an ordered gallery. Section 10.
- This session: design only, then a hub layout for approval before any building.

## 2. What the Delve has now (counts from the data)

| Area | What exists | Where |
|---|---|---|
| Sets | 11: Ancient Keep, Asterion, Toxic, Tomb, Copper, Frozen, Stone Labyrinth, Magnetic, Sanctum, Dwemer, Draugr. 10 to 19 families each, 3 to 6 elites. Rooms: Draugr 34, Dwemer 26, Magnetic 62, Stone 76, Asterion 78, Toxic 75, Frozen 87, Copper 89, Keep 100, Tomb 106, Sanctum 120 | `themes.json` |
| Run shape | 3 floors, set picked at random from all 11, depth 0-17 (`floor x 6 + rooms cleared (max 5)`, +3 per deep stair) | `Plan.FLOORS`, `Delve` ctor, `Delve.depth` |
| Weapons | 440 (melee 409, ranged 31). Tier 1: 95, tier 2: 138, tier 3: 145, tier 4: 62 (all melee). Tier 0 and 5: none | `gear.json` |
| Armour | 358: tier 1: 35, tier 2: 137, tier 3: 53, tier 4: 133 | `gear.json` |
| Curios (relics) | 207: tiers 0-4 = 28 / 78 / 50 / 36 / 15 | `curios.json` |
| Boons | 111: Edge 29, Spark 27, Mind 18, Guard 14, Tide 13, Step 10. Legendary: 11 (none in Guard). 9 duo boons, 21 behind unlocks | `boons.json` |
| Curses | 14: 6 common/rare tolls, 5 hexes, 4 edicts; severity common 4, rare 7, epic 3 | `boons.json` |
| Classes | 10 base, 30 forms (2 variants each), 3 weapon paths, 2 evolutions, 3 trials, mastery I-II | `classes.json` |
| Talents | 10 classes x 3 paths x 4 talents = 120, ranks 1-10 by class XP | `talents.json` |
| Hall unlocks | 44 unlocks, **5,310 Echoes** in all (class XP is separate). About 100 Echoes per full Pact 0 clear (my estimate from the table in `ROGUELIKE.md` §5), so roughly 50 clears to buy the list | `remembrance.json` |
| Oaths | 5 | `oaths.json` |
| Foes | ordinary: base health 3-9 x family cost, damage 0.5-2 x cost, +6% hp / +4% dmg per depth. Big fights: health = fight seconds x `10 + 1.8 x depth` (miniboss 60 s, guardian 75, optional 120, final 150), damage `(5 + 0.5 x depth)` (x1.25 for a final) | `Norm`, `Spawner` |
| Difficulty dials | Pact 0-10, orb rating 0-10 (+5% hp / +3% dmg a point), facets, Unquiet (x1.5 hp / x1.4 dmg), Aspects (one, two at Pact 8) | `Pact`, `Rating`, `Facet`, `Fight.BossRule` |

## 3. Findings

Ranked by how much each one blocks a real difficulty ladder.

### F1. Nothing orders the content (blocks any ladder)
- The set is `all.get(rnd.nextInt(all.size()))` (`Delve.java` ctor). All 11 are open from run 1; a Draugr Barrow (26 to 34 rooms, one final) and the Keep are equally likely.
- The **orb tier is not a difficulty**: Artifact, Heirloom and Esoteric runs have the same floors, foes and gear. The only effects are the payout, the Smith ceiling
  and `hard()` (Esoteric or Pact 6+, which allows tier 4 bosses). Gear tier depends on the floor alone (`RunLoot.gear`).
- A run is always 3 floors. The only way to make it harder is Pact, which is mostly prices, healing and trait counts (only Pacts 5, 7, 8, 10 change how it plays).
- Final roster depth is uneven: finals per set are Frozen 3, Tomb 3, Stone 3, Sanctum 3, Copper 2, Toxic 2, Magnetic 1, Draugr 1, Dwemer 1; Keep and Asterion are fixed.

### F2. Foes do not respond to the build (the main balance risk)
- Boss health assumes a player who deals `10 + 1.8 x depth` damage a second (10 at the start, 40.6 at depth 17). That is a guess ("tune in play", `Norm.dps`).
- Boon damage has **no hard ceiling short of a soft cap at x4**. Only 4 boons add unconditional damage (+70% if every stack is taken); **20 add damage on a condition**
  (burning, chilled, wounded, marked, crits...), +596% summed at maximum stacks. A build that keeps its conditions up multiplies them. At depth 17 a final has about
  6,100 health: a 40 DPS player takes 150 s (intended), a 120 DPS build takes 51 s, a 200 DPS build 30 s. Hypothesis: strong builds trivialise bosses while a weak
  build (no synergy found) fights a wall. Fixing this is the single most valuable balance change (section 6.2).
- Foe **damage** is a fixed number against a player whose health ranges from 20 (+4 Warrior, +8 Hall, +talents) to heavy armour. A final's basic blow is
  `(5 + 0.5 x 17) x 1.25 = 16.9` raw at depth 17; whether that is 2 hits or 6 depends on gear. Hypothesis, to check.
- An ordinary foe's armour, toughness and speed are not scaled by depth (`Spawner` ramps only health and damage); a big fight's armour is (`4 + 0.25 x depth`).
- Checked in code: damage multipliers are soft capped at x4 (`DelveEvents.softCap`, past it a third counts); **life steal is a plain sum with no cap** (`Build`, `DelveEvents` line 347).

### F3. The six boon families are not equal
- Step has 10 boons and Guard 14 against Edge 29 and Spark 27. A draft offers three different families, so a Step build is rare and a Step legendary appears once.
- **Guard has no mitigation scaling**: only two boons reduce damage taken (Warded Pact -16% at 2 stacks, Fortress Heart -10%) and no Guard legendary. Defence in the
  pool is mostly healing; life steal alone sums to **63%** at every stack of every boon (Lifedrinker 16, Blood Feast 20, Bloodletter 15, Bloodtide 6, Vampire Tooth 6).
  There is no cap on it in code.
- 42 of 49 procs have `cd` 0. **Audited (done):** of the procs on a hit or a crit with no cooldown, every one applies a status (shock, bleed, chill, ignite, mark, poison) or an effect, gated by a chance or by the crit rate; the burst, nova and chain damage procs sit on kills or on `nth_hit`, and `DelveEvents.fire` stops a proc from setting off a proc past depth 2 and the run's own magic strikes set off nothing. The one damage proc without its own gate is Tempest Coil's crit chain (50% of the blow to up to three foes): it is a legendary and crit-gated, left as is.
- Curses are all stat trades with a reward attached. Dire curses (Glass, Witch Mark, Famine) can be strictly good for a strong build; none scale with Descent.

### F4. Gear: ranged is starved, and the ladder stops at floor 3
- **Ranged weapons: 31 of 440, none above tier 3.** One gear pick in four is ranged and the pool then holds only 3 tier 1 bows. **The pack's own dump lists just 34 ranged items in all** (31 are in the pool; the rest are in mods the generator skips), so more cannot be added from the pack: the fix is a bow mod in the pack (the owner's call) and, meanwhile, tier 4 for the two strongest unused finds (Cursed Bow, Diablow).
- **Armour tier 3 has 53 pieces, tier 4 has 133**, so from floor 3 (where a third of picks reach tier 4) the pool is dominated by one wide band (Aether gravitite etc.). Weapons are balanced the other way (tier 4 has 62).
- `RunLoot.gear` caps tier 4 and rarity at **epic on floor 3**; mythic only from the Smith (orb cap) or a final's cache. **A 4th or 5th floor would add no gear progression** unless the curve is extended (section 5.3).
- The weapon evolves twice (floors 1 and 2) and armour tempers three times: nothing happens on floors 4-5.
- Tier 4 gear is not gated by anything the player earns; it is a luck roll at floor 3, in any set, with any orb.

### F5. Meta progression is already larger than "small"
- Hall lines alone: +8 health (+40% of the 20 base), +8% damage, +6% speed, +4 armour.
- One talent path adds up to +12 health, +16% damage, +6 armour or -22% damage taken (`TalentTest` budget). Together with the Hall lines the ceiling is roughly +20 health and +24% damage.
- Class XP, trials and mastery also add small passives. It is spread over 5,310 Echoes plus class XP: a veteran is a measurably stronger player than a new one, so foe numbers have to assume a veteran or a new player; today they assume neither.

### F6. Content is thin for 4 and 5 floor runs
- A 5 floor run is about 40 to 60 rooms. Draugr (34) and Dwemer (26) cannot supply that without repeats; Magnetic (62) is borderline.
- Every final is drawn from 1 to 3 per set, one per run, avoiding the last seen. A third of the sets have one real final (Magnetic, Draugr, Dwemer) and the Dungeon Guardian is the only other one.
- Run length: the run clock is 75 minutes and the hunter clock 15 minutes a floor. A 5 floor run at the current floor size is 60 to 90 minutes.

## 4. Dungeons, the Atlas and Descents

Three dials, each answering one question. (Pact stays the voluntary dial; Rating stays the orb's distance bonus.)

| Dial | Question | Source | Changes |
|---|---|---|---|
| **Dungeon** | where? | the Atlas: unlocked by keystone kills | the set, its elements, its base power |
| **Descent** (1-3, then Endless) | how deep? | per dungeon, unlocked by clearing the one before | floors, rooms, bosses, Aspects, foe curve |
| **Orb tier** | what is it worth, and how does it bend the dungeon? | the orb | the material it pays, an Influence, a loot lean, +10% foes a step, rating bonuses |

### 4.1 The Descents of one dungeon

| Descent | Floors | Unlocked by | What is new | Boss ladder (floor: boss) |
|---|---|---|---|---|
| **1** | 3 | the dungeon is open | the set's core rooms | 1 miniboss, 2 lesser boss, **3 the keystone** (a final, tier 2-3) |
| **2** | 4 | first clear of Descent 1 | large halls, a second grand room, an elite hall, a lesser boss closing floor 2, the nemesis door on floor 3 | 1 miniboss, 2 lesser, 3 final, **4 a harder boss** (a tier 3-4 boss of the set) |
| **3** | 5 | first clear of Descent 2 | ambush halls, the nemesis on every floor from the second, tier 4 rooms, a second legendary boon pool | 1-3 as Descent 2 (stronger), **4 the headliner**, **5 Zaevorath** |
| **Endless** | no end | **Zaevorath killed** (the dungeon is *mastered*) | each floor harder (below); a boss every 5th floor, Zaevorath's forms every 10th; the deepest floor is your record | looped |

- The floor 3 keystone is a first-clear event: **the first kill opens Descent 2 and the dungeon's children**; later kills pay as normal.
- A Descent is a whole run of that many floors, not a continuation (a run is solo and ends at Wake, death or its last boss). Wake after each guardian stays, so a long run can bank.
- "Different rooms per Descent": an optional `descent` number on each room in `themes.json` (a room is used from that Descent up, default 1), and `Flow.script` takes the Descent. Descents 1 and 2 need no new rooms; Descent 3 reuses ambush and elite rooms and the sets' grand halls.
- **Endless** is the same engine looping: floor `n` uses the Descent 3 floor 5 numbers times `1.12^(n - 5)` health and `1.09^(n - 5)` damage (hypothesis), the Director's budget rising with it, the Dread starting earlier, and the gear rarity uncapped (mythic drops after floor 10). It pays Echoes per floor and a bank that grows slower than the foes, so it ends. A record row per dungeon (deepest floor, time) is the reason to return.

### 4.2 The tree

One keystone kill opens one or two dungeons. A proposal using the 11 sets (placeholder, the owner to edit; the Keep moved under Asterion so both big headliners sit on the Stone branch and the wall plan in section 10 reads left to right):

```
roots (open at the start):  Frozen Prison     Cursed Tomb      Stone Labyrinth
                               |       |         |      |          |        |
                           Copper   Toxic    Sanctum  Draugr   Asterion  Dwemer
                              |                                     |
                          Magnetic                              Ancient Keep
```

- Each dungeon has a **power** that scales its curve: roots 1.00, children 1.15, grandchildren 1.30. A dungeon deeper in the tree starts harder, so progression is the difficulty ladder and the orb tier only adds its small boost.
- Reasons: the roots are the richest sets (3 finals, 76-106 rooms); the Keep and Asterion carry the biggest headliners (Last of Deepslate, the Minotaur) and sit deeper; Draugr and Dwemer have the fewest rooms (34 and 26), so their Descent 3 waits for the room audit (6.3).
- A new dungeon is a node: `themes.json` gets `opens_from` (the parent), `power` and its Descent table. Nothing else changes.
- **How a player enters a dungeon (decided 2026-11-19):**
  - A dungeon whose **floor 3 boss you have beaten** is **attuned**: you choose it at its gate on the Atlas wall, and its Descent.
  - A dungeon that is **open but not yet beaten** is reached only through the **Portal**: you place an orb, walk in, and it picks a random dungeon from every one you own, completed ones included. So the unknown is a surprise and a mastered dungeon is a choice.
  - The Portal is the old plain orb's "mystery" made a place. A pick that lands on an attuned dungeon runs at your highest Descent of it (open question 9).

### 4.3 Why a finished dungeon stays alive

- **Zaevorath is per dungeon.** One boss with a per-dungeon move pack and element and a unique reward each (its trophy, the dungeon's own legendary boon, a Smith mythic step). He appears only on floor 5 of Descent 3.
- **Descents 2 and 3 are different runs** (more floors, rooms, bosses), not only bigger numbers.
- **Endless**, with its record row. **Pact** and **Facets** on top.
- The class trials (`ROGUELIKE.md`) already count clears per class; the Atlas can show them per dungeon.

### 4.4 Orb tier: four jobs, no gate

The point: no tier is the best orb. Each is the right orb for a different goal, and nothing is locked behind a tier.

| | Artifact (Overworld) | Heirloom (Nether) | Esoteric (End) |
|---|---|---|---|
| **Pays** | Artifact materials | Heirloom materials | Esoteric materials |
| **Influence** (the dungeon bent) | **Plain**: the dungeon as authored | **Scorched**: more fire and lava hazards, burning traits, a few Nether foes joining the pool | **Void-touched**: blink and vortex traits more common, void-edge and gravity twists, one hidden **Rift** room a floor with a mythic-rarity find |
| **Loot lean** | boon drafts and gear picks (one more free reroll a floor) | relics and curios (relic rooms likelier), the Smith | gems and sockets, the second legendary pool, Zaevorath's cache |
| **Foes** | x1.00 | x1.10 | x1.20 (health and damage) |
| **Supply** | plentiful | scarcer | rare, far out |
| **Best for** | learning, Echoes and class XP, ingredients | relic builds, forging | the top gear and the hardest runs |

- **Materials are ingredients, not rungs.** Artifact gear needs Artifact materials. Heirloom gear needs Heirloom materials plus an Artifact piece. Esoteric gear needs Esoteric materials plus an Heirloom piece (and so the Artifact before that). **An orb pays only its own material, no spill-down**, or a higher orb would retire the lower ones. Echoes and class XP are the same at every tier, so the plentiful Artifact orb is still the efficient grind.
- **The tiers stay open to every dungeon and every Descent.** Higher tiers add their Influence and extras, never entry. Endless has no cap per tier.
- **Facets** (the random third of orbs, `Facet`) stay beside the Influence, so an orb can be, say, Scorched and Warlike. Overlaps to avoid: Haunted, Warlike and Mercantile already change the room mix, so tune the Influences not to duplicate them.
- It joins `Rating.Boost` (rating 0-10 stays: +5% hp, +3% damage a point): a far Esoteric orb is the hardest and richest way into the same dungeon. `Delve.hard()` stops reading the orb tier; tier 4 bosses come from the Descent (floor 4), not the orb.
- **Blocked on the pack**: the Artifact, Heirloom and Esoteric material items and the reforging table are not in the pack yet (`DELVE_DEPTH.md` §4). `rewards.json` already lists the ids with fallbacks; the recipe change lights up the day the jars arrive.
- Influence is data: a list of mutators, trait weights and room weights per tier in `themes.json` or a new `influence.json`; the Rift room is one authored template per set reused.

### 4.5 Pact, reframed

Pact keeps its levels as the opt-in dial for players who want more rules. It stops being an early gate: Pacts 1-5 open after your first Descent 2 clear, 6-10 after your first Descent 3 clear (a clear at the highest Pact still advances it). Pact 8 (two boss rules) and Pact 10 (guardian trait, optional boss every floor) overlap the Descents' Aspect counts, so they get other rules. Existing players keep any Pact already earned.

## 5. Gear, skills, boons, curses, upgrades: what to change

### 5.1 Weapons
- **Ranged weapons**: the pack has no more to add (F4). Done: Cursed Bow and Diablow to tier 4 (`RANGED_TIER` in `tools/gen_delve_gear.py`). Still open: a bow and crossbow mod in the pack, or hand-authored ranged weapons.
- Re-tier weapons by the pack's real DPS (`tools/audit_kits.py` pattern), so tier is a power band, not a source mod. A tier 4 weapon from a pack with rebalanced stats (Hogfist 18 vs 33) is currently ranked by a jar default.
- Gear roll: the weapon tier follows the **gear band** of the dungeon's power and Descent (5.3), not floor alone.

### 5.2 Armour
- **Done (0.309.0):** re-tiered by an effective score (defence capped at 30 plus three quarters of toughness capped at 24): 35 / 154 / 86 / 83 pieces (was 35 / 137 / 53 / 133). The pack's rebalance spans 7 to 65 total defence, so the old "over 20 is tier 4" lumped Gravitite (21) with Ignitium (65).
- Keep the class kit rule: tier 1-2 start, tempering with guardians. Extend tempering to 5 steps for Descent 3 (rare, epic, mythic at the end; see 5.3).

### 5.3 Gear bands per floor, rising to 5 floors

Apotheosis rarity and base-item tier together, replacing `min(4, 1 + floor + lucky)` and the epic cap:

| Floor | Base tier | Max rarity from drops |
|---|---|---|
| 1 | 1-2 | rare |
| 2 | 2-3 | rare (epic lucky) |
| 3 | 3 | epic |
| 4 | 3-4 | epic |
| 5 | 4 | epic; mythic only from Zaevorath's cache and the Smith at an Esoteric orb (Endless: from floor 10) |

Weapon evolution: **one step per guardian**, so five-floor runs need a **4th and 5th form** per weapon (or a re-roll step: "Awakened", the same weapon at one rarity higher). The evolution path stays tier 3 at most except the Awakened step.

### 5.4 Boons
- Add **Guard and Step content**: 8 to 10 more each (target 18 and 20) so a draft of three families offers every family about equally. A Guard legendary (a rule change such as "damage over 20% of max health taken is halved once a room"), mitigation boons (not healing), and two Step boons that pay off the dash-less verbs (move speed on kills, a short dodge window after a perfect block).
- **Tighten the damage soft cap** from x4 (excess at a third) to x3 (excess at a quarter), and add a hard cap on total life steal of 25%.
- Review procs with `cd` 0 that scale with kill count (Searing Echo, Endless Waltz, Worldbreaker, Glass Crown).
- Legendaries: 11 today. Descent 3 and 4 offer a **second legendary pool** that needs the set's headliner on record, so the top is something earned, not drafted at the start.

### 5.5 Curses
- Keep 14. Add four **Descent curses**: harder rooms for rewards that only appear from Descent 2 (a curse that holds a whole floor, with a stated reward: a gem, a relic pick).
- Make the cursed reward scale with Descent: the rare and dire tables multiply their Fragments by 1.0, 1.4, 1.8, 2.2.

### 5.6 Upgrades (permanent)
**Budget rule: all permanent stat bonuses combined stay at or under about 15% of a new player's effective strength** (damage, health, armour). Today's ceiling is roughly +24% damage and +20 health (F5), so:
- Cap the Hall lines at Vitality +6 health, Might +6%, Haste +4%, Resolve +3 (one rank less on the top two).
- Cap a class path's capstone at +10% damage, +8 health, -15% taken; the tier 3-4 talents give **options** (a new rule on a proc, a verb-like effect), not another +x%.
- All new Echo sinks are **options**: dungeon and Descent unlocks (free), a codex, a second legendary pool, trophies, class cosmetics.
- Foes are balanced for a player at **half** of the permanent ceiling, so a new player is one clear below and a maxed player a half clear above; Pact is the way to put the foes back.

## 6. Mobs and bosses

### 6.1 Ordinary foes
- Keep the cost bands (3-9x hp, 0.5-2x damage). Make the **depth ramp per Descent**: a new field `curve` in `themes.json`: foe hp and damage multiplier at each floor, shared by every set, and no longer `floor x 6 + cleared`.
- Targets (multiples of Descent 1 floor 1, hypothesis; calibrate in section 8): D1 `1.0 / 1.3 / 1.7`; D2 `1.5 / 1.9 / 2.4 / 3.0`; D3 `2.2 / 2.8 / 3.5 / 4.3 / 5.2`; Endless continues from D3's last floor (4.1). All multiplied by the dungeon's `power` (4.2) and the orb's boost (4.4). Today depth 17 is x2.0 hp, x1.7 damage.
- Budget (`19 + 2.3 x depth`, `sizeMult`, `alive()` cap): keep.

### 6.2 Bosses: fight length is the target, the build is measured
- **Measure the player's real output instead of assuming it.** Replace `Norm.dps(depth)` with a rolling `playerDps` = the player's damage per second over their last three fights (floored at 60% and capped at 160% of the table), used **only** to size a big fight's health when the fight starts. A strong build gets a longer fight, a weak one a shorter; the target fight length stays in seconds. This is hidden rubber-banding: it needs the owner's yes (open question 5).
- Fight lengths: miniboss 60 s, guardian 75 s, optional boss 120 s, final 150 s (Descent 1), **180 s** (Descent 2), **240 s** (headliner), **300 s** (Zaevorath, the Crypt Keeper). Longer fights mean more phases, not more health: finals gain a third phase (25%) and Zaevorath a fourth.
- Aspects by Descent, not Pact: Descent 1 one, Descent 2 one plus a second at half health, Descent 3 two, Zaevorath three. Pact 8 stops adding a rule.
- Boss damage: express basic blows as a share of the player's **effective** health (max health after the armour and toughness the player wears), the same way health follows player damage. First target (hypothesis): a basic blow is 20-25% of effective health at Descent 1 and 30-35% at Descent 3; a telegraphed special is 40-55% and can be dodged completely.
- Fixed damage that does not read the attack attribute (spells, projectiles, explosions) stays outside `Norm`: list them and clamp them case by case.

### 6.3 Roster gaps (data work before Descent 3 ships)
- Magnetic, Draugr, Dwemer each have one final: add two each (a promoted nemesis or a retextured pack boss), so Descent 3's headliner has two company.
- The Keep and Asterion have fixed finals (Last of Deepslate, the Minotaur) that become Descent 3 headliners; their Descent 1 and 2 finals are new work (promote a miniboss form).
- Draugr and Dwemer cannot support Descent 3 on their room count (34 and 26): hold them at Descent 2 until they have 50 rooms each (the `ROOM_AUDIT.md` pipeline).

## 7. Rules for the code (when it is built)

1. New data in `themes.json`: per dungeon `opens_from` (a parent id or none), `power`, per room `descent` (default 1), per dungeon `descents` (floors, boss ladder, aspects). Zaevorath in `encounters.json` as a roster of per-dungeon move packs.
2. New keys in the player's `Remembrance.Record`: `cleared.<set>.<descent>`, `keeper.<set>`, `endless.<set>` (best floor). The tree and "mastered" are derived from them. Nothing else persists.
3. A run has `descent` and `endless`. `Plan.FLOORS` becomes a function of them; every reader (HUD, `Plan`, `Flow`, `Smith.cap`, `Spoils`, `Delve.depth`) takes the run's floor count. The orb tier stops choosing the set; the Atlas (attuned dungeons) or the Portal (random) chooses.
4. The Atlas is a hub feature (section 10): a player uses an orb on an attuned dungeon's gate (the pick screen offers Descent and Pact), or places an orb in the Portal.
5. Tests: `DescentTest` (every dungeon has a boss on every floor of every Descent, a Zaevorath pack, no orphan or cycle in the tree), `EconomySimTest` (payout grows with Descent, Endless pays slower than foes grow, a Wake never beats a clear), `NormTest` (fight lengths at every Descent), `TalentTest` (permanent budget).
6. Docs: update `ROGUELIKE.md` §4 (Pact), `ENCOUNTERS.md` (Which bosses) and `MEMORY_HALL.md` when built. This file becomes the record.

## 8. Calibration playtest (not done)

All numbers marked "hypothesis" need real runs. Plan (agent bridge, `docs/AGENT_TESTING.md`): for each of three builds (kit only; average, 6 to 8 boons, no synergy; strong, a deliberate fire+chill or marks build), per floor: damage a second, effective health, time to clear each fight, deaths, and the fight lengths against Norm's table.

Target clear rates (new / average / strong build): Descent 1 55 / 80 / 95%; Descent 2 25 / 55 / 85%; Descent 3 8 / 30 / 65%. Endless: median depth 3 / 8 / 15 floors past floor 5. A root dungeon at Descent 1 is the easy end; a grandchild at Descent 3 the hard end.

Order of work after sign-off (each its own branch, `master` after each):
1. **Data fixes with no new system**: ranged weapons, armour re-tier, Guard and Step boons, life steal cap, damage soft cap, proc cooldown audit.
2. **Measured boss health** (`Norm.playerDps`), fight lengths.
3. **Descents and floor count**, Descents 1 and 2 only, with the curve and the keystone unlock.
4. **The tree and Atlas data** (records, `opens_from`, `power`, attuned = floor 3 beaten, the Portal's pick, orb tier boost and Influence) with a dev command to unlock and enter; the hub comes after.
5. **The Memory Hub rebuild** (section 10): the bowl gates, the galleries, the pedestals.
6. **Headliners and Aspects by Descent**, Descent 3, **Zaevorath's per-dungeon packs**.
7. **Endless**.
8. Meta budget pass (5.6) once the curve is measured.

## 9. Open questions

1. **The tree** (4.2): is this the right shape and are these the roots? Draugr and Dwemer are thin on rooms.
2. **Floor 4's boss** in Descent 2: a tier 3-4 boss of the set, with the headliner kept for Descent 3?
3. **Endless**: a boss every 5 floors and Zaevorath every 10: right? A record row per dungeon (a data board, not a weekly seed)?
4. **Run length**: Descent 3 is five floors (50-65 minutes). Shorter floors as they climb?
5. **Measured boss health** (6.2): hidden adjustment of a boss's health to the player's measured damage, or fixed numbers per Descent?
6. **Names**: "Crypt Keeper", the Descents, "mastered".
7. **Existing Pact progress**: keep what is earned (recommended) or reset.
8. **The hub** (section 10): the layout, the galleries' groups, the pedestal design and the Portal's place are for approval before building.
9. **The Portal's pick (decided 2026-11-19): 60% of the weight on dungeons you have not beaten** (split evenly among them) **while any exist**, the other 40% on the ones you have (completed ones included). Still open: at which Descent a pick lands on an attuned dungeon, your highest or Descent 1.
10. **Facets**: confirmed to stay beside the Influences? (Assumed.)
11. **Influence tuning**: are Scorched and Void-touched the right flavours, and should the Overworld's Plain get a small flavour of its own?

## 10. The Memory Hub: the Hall rebuilt as the home of every memory

### What is there now (read from `MEMORY_HALL.md`, `hall.json`, `tools/memory_hall/hubedit.py`)
- The owner's Firelink-style shrine schematic (117 x 96 x 155), a **sunken, stepped bowl** with the Memory Flame (soul campfire on magma) at its bottom (`flame` 64, 9, 71), halls, galleries, the Lords' thrones (five, Soul of Cinder in the middle), two towers, a gate and a path.
- **36 shrines** in `hall.json`, each a **single lodestone** (`ALTAR`) with the boss's head floating above (shimmer, soul fire, violet = unbeaten, beaten, Ascended). `hubedit.walls()` placed each on any flat roofed wall spot, spread by its boss's difficulty; there is no grouping, no order, no nameplate, and the five thrones are the only designed altars.
- The Delve is not in the hall at all: it is reached by an orb used anywhere, which picks a set at random.
- **The source is not on this machine.** `hubedit.py` rebuilds from `memory_hub_raw.nbt` (the voxeliser's file), which is not in `~/minecraft-structures`, and `hub_plan.png` is gone. The shipped `structures/memory/hall.nbt` already holds every earlier edit, so the rebuild below **edits that file in place** (load it, rewrite regions, write it back, update `hall.json`), not rerun `hubedit.py`.

### The layout plan (rendered from the shipped `hall.nbt`)

![Memory Hub layout plan](memory_hall/hub_layout_plan.png)

Rendered from floor heights of every column of `hall.nbt` (1 block = 8 px, north up), with the 36 current altars as yellow dots. What the shipped hall gives us: the **bowl** is a circle about 32 blocks across round the Flame (64, 9, 71), stepped up to a rim at roughly 22 blocks; a cross of paths runs from the Flame; the **thrones** are a row at z 40 (x 59 to 69); the **old tower** (top left, a walled court with an inner cross, about 30 x 30) and the **far tower** (top right, a ring about 30 x 30) are two big rooms with nothing in them but a few altars; a lower **terrace** south of the bowl (z 90 to 118) is open ground; the arrival path runs south. The plan puts each part where the building already suggests it:
- **Atlas wall**: the bowl's north rim, in the three steps, so the player at the Flame sees all 11 gates against the thrones' side.
- **Portal**: on the arrival axis at the bowl's south rim.
- **Legends' Court**: the old tower. **Wardens**: the far tower. **Thrones**: as built.
- **Bestiary** (west) and **Works** (east): the two flanks south of the bowl. **The Wild and the Abyss**: the south terrace.

### The hub's four parts

**A. The Atlas wall (the Delve's dungeons), along the bowl by the bonfire.**
- The dungeons are **gates cut into the wall of the sunken bowl**, in a ring round the Flame, so a player standing at the bonfire sees the whole Atlas. **The tree is laid out on the wall**: the three roots in the lowest row at the Flame's level, their children one tier up the stepped wall, the grandchildren on the top step, with a carved line and a lit brazier chain between a parent and the gate it opens.
- **Each gate is an arch in its dungeon's own stone** (the set's `seal` and palette: ice and packed ice for Frozen, sandstone and gold for the Tomb, oxidised copper for the Works, sculk and deepslate for the Keep...), a banner, a plaque in a dark-iron frame, and a fixed **progress rail** over it:
  - three **braziers** (Descent 1, 2, 3) that are lit once that Descent is cleared;
  - a **violet flame** over the arch when Zaevorath is down (mastered);
  - a **ring of soul fire** around the arch when Endless has a record.
- **Every dungeon is shown in one of three states:**
  - **Locked**: the arch is there, **barred with chains**, dark, the plaque reads "?" with a one-line hint of what opens it ("Beat Frozen Prison's floor 3 boss"). When its parent's keystone falls it plays a chain-break and becomes unattuned.
  - **Open, unattuned**: the arch is lit but **veiled** (a hanging cloth of the set's colours), its plaque shows its name; the gate does not take an orb, a line says "Find it through the Portal". It becomes attuned the first time its floor 3 boss falls (the veil drops).
  - **Attuned**: the gate takes an orb and carries the progress rail below.
- **Using an attuned gate**: right-click with an orb, or stand on its threshold plate with an orb in the pack. The pick screen offers Descent (the unlocked ones), Pact, and the orb's tier, Influence and boost. Same two-step pattern as the boss altars.
- **The Portal**: a free-standing gateway **at the bowl's rim opposite the Atlas wall**, so the player at the bonfire sees both: a ring of the hub's grey stone, a lectern-like plinth in front of it where the orb is placed, and a swirling membrane that stays dark until an orb is laid. Placing an orb and walking in picks a random dungeon from every one the player owns, completed ones included, and enters at once. The membrane's colour is the orb tier's (Artifact orange, Heirloom red, Esoteric violet) and shows the Influence in its particles.
- 11 gates now, room for more: the wall is laid out in a plan with spare bays, and a new dungeon takes the next bay by a `bay` field.

**B. The galleries: the bosses in order.** The 36 pedestals leave the random wall spots and move into **six named galleries**, each with its own stone, light and a doorway sign. Within a gallery the order is for the player (the easiest first, but we never say the tier). Proposed groups, from the roster in `hubedit.py`:

| Gallery | Bosses |
|---|---|
| **The Thrones** (existing, kept as built) | Lothric, Abyss Watcher, Soul of Cinder (centre), Time Eraser, Nightlord |
| **The Legends' Court** | Herobrine, Null, Entity 303, Notch, Naeus, BlackBone |
| **The Bestiary** | Skarrn, Ice Colossus, The Deep Mother, The Sand Maw, The Ember Heart, The Trap Crown |
| **The Wardens** | Marble Guardian, Ice Sentinel, Fire Gargoyle, Last of Deepslate, Abyssal Warden |
| **The Works** | Copper Monstrosity, Mech Monstrosity, Slopstrocity, the Exo Mechs |
| **The Wild and the Abyss** | Draugr Overlord, Dead Horn, Minotaur of Asterion, The Cruncher, Thunder King (no entity yet), Agony Soul, Deepest Spawn, Tide Sourcer, Devourer of Gods, Zaevorath |

(5 + 6 + 6 + 5 + 4 + 10 = 36 with the Thunder King's empty slot.) Zaevorath keeps his Hall altar as the ported boss; the dungeon Keepers are a different fight.

**C. The pedestal, redesigned.** Not a lodestone on the floor. Each pedestal is an **alcove** in the gallery wall:
- a **plinth** (three steps, the gallery's stone, polished) with the **lodestone as the inset cap** (it must stay the interactive block; nothing else in the hub looks like one);
- a **niche behind it**, arched, with a banner in the boss's colours and the boss's **nameplate** (an item frame with a named plaque; no text on a sign);
- **four lights** at the plinth's corners that carry the state: not beaten (candle, cold), beaten (soul lantern, blue), Ascended (violet, set by the server);
- the boss's **head** floats over the plinth as now, turning and bobbing, lit as by day;
- a **floor inlay** in the gallery floor leads from the doorway to it, a different colour per gallery.
Built as one reusable **structure template** (`memory/pedestal`) per gallery stone, set by a loop in the build script, so all 36 are identical in shape and a new boss is one more line.

**D. The Flame stays the heart.** The bonfire and the bowl keep their look (the second pass, `MEMORY_HALL.md`). The Atlas wall sits against the bowl's rim, the galleries open off the halls, the thrones stay on their own terrace. A path of the same floor colour as each gallery's inlay runs from the Flame to its door.

### How it is built (no game client needed for the first pass)
1. **Plan**: lay the wall, the bays and the galleries on a top-down plan from the shipped `hall.nbt` (rendered with the structure tools), marked with every walkable cell; the owner approves it. **This is the next step.**
2. **Edit in place** (`tools/memory_hall/hub2.py`): clear the old altar blocks, build the wall, the gates and the galleries, place the pedestals, check every one is reachable from the Flame and back (the existing `twoway` check), write `hall.nbt` and `hall.json` (positions, galleries, gates).
3. **Code**: `Hall.java` reads the gates and the galleries, the Atlas screen and packet, the gate lights from the player's `Record`; the pedestal lights from the boss record; the chain-break on unlock.
4. **Check** in the game client with the agent bridge: a walk of the hub, a screenshot per gallery, a gate in each state, one dungeon entered from its gate.

### Not decided
- The dungeon gates' art and banner designs (a sheet for approval first, per the standing rule: no new art unseen).
- Whether the hall's music and the ashen dusk light shift as dungeons are cleared.
- Where a new player first arrives: at the Flame, facing the Atlas, as now.

## 11. Status (2026-11-19): what is built, what is not

**Built and tested** (version 0.309.0, `./gradlew test`: 127 tests, 0 failures):
- Life steal capped at 25% in total (`Build.LIFESTEAL_CAP`); the damage soft cap moved from x4 (a third counts) to x3 (a quarter counts) (`DelveEvents.softCap`, `BoonWebTest`).
- 12 new boons: Guard (Padded Coat, Brace, Immovable, Hard Lessons, Reprisal Plate, Bastion Oath legendary) and Step (Lunge, Nimble Hands, Tailwind, Chase, Evasion, Phantom Stride legendary). Guard is now 20 boons (was 14) with a legendary, Step 16 (was 10) with a second legendary. Both legendaries sit behind the "Echo of the Fallen" unlock like the other rule-breakers. **They use their family's generic stone as an icon** until `tools/icons/delve_runes.js` makes them their own (it needs a preview approved first, per `PIXEL_ART.md`).
- Gear: armour re-tiered; Cursed Bow and Diablow to tier 4; `tools/gen_delve_gear.py` updated (`RANGED_TIER`, `tier_armor`).
- Proc audit done (F3).
- The hub layout plan (section 10).

**Not built** (each its own branch; order in section 8): measured boss health and fight lengths, Descents and floor counts, the tree, attuned dungeons, the Portal, the Atlas screen, the hub rebuild, per-dungeon Zaevorath, Endless, Influences, the material recipes (blocked on the pack), the meta budget pass, ranged weapons (blocked on the pack), the calibration playtest (nothing here has been played).

## 12. Status (0.310.0): the data model and run logic (first branch, no hub art)

**Built and tested** (`DescentTest`, `EconomySimTest.payoutGrowsWithTheDescent`, `NormTest.orbTierAndDungeonPowerBoostFoes`):
- `themes.json`: per dungeon `opens_from`, `power` (1.00 / 1.15 / 1.30, the tree of 4.2 as proposed, accepted by the owner) and `descents` (floors and the boss ladder of each Descent; Draugr and Dwemer stop at Descent 2, 6.3); per room an optional `descent` (default 1; `Theme.forDescent` drops rooms of a later Descent). No room carries one yet.
- `Descents` (pure): the tree, `open`, `attuned` (the Descent 1 keystone was killed), `mastered`, `highest`, `record`, `unlock` (dev) and `portalPick`. The player's `Remembrance.Record` counters `cleared.<set>.<descent>`, `keeper.<set>`, `endless.<set>` hold everything; nothing else persists.
- `Plan.FLOORS` is gone: `Plan.floors(descent)` (3 / 4 / 5, or the dungeon's own table) and `Plan.assign` / `Plan.routes` take the run's floor count; `Delve.floors()` feeds the HUD and the floor build.
- A run starts through `Delve.resolveDungeon`: a keyed orb's set, else the one chosen (`Delve.dungeon`, used by the dev command and later the Atlas), else the **Portal**: random among the open dungeons, 60% weight on the unbeaten, played at the **highest Descent opened** (owner's answer to open question 9). A win records the clear; the first Descent 1 clear attunes the dungeon, opens its children and Descent 2, and a message names what opened. Until Zaevorath exists, the last boss of a Descent whose ladder ends in `keeper` (Descent 3) stands in for him and masters the dungeon.
- Orb tier foes x1.0 / 1.1 / 1.2 in `Rating.Boost` (`Rating.tierFoes`), the dungeon `power` scales it (`Boost.scaled`), and `Delve.hard()` no longer reads the orb tier: it is `Descent >= 2 || Pact >= 6`. `headlinerRun` still reads the Esoteric tier (headliner work is branch 6).
- Dev: `/groid memory dungeon list | unlock <set|all> [descent] | enter <tier> <set> [descent]`.

**Not done here**: the curve per Descent (6.1: foe numbers are still `floor x 6 + cleared`; only `power` and the orb tier scale them), Descent 2's extra rooms and the floor 4 boss pick (data holds the ladder, the encounter picker does not read it), Aspects by Descent, Zaevorath, Endless runs (only the `endless.<set>` record and `Descents.endless`), the Atlas screen, Pact reframing (4.5), a Portal block in the hub. Nothing was played in game.

## 13. Status (0.320.0): the boss ladder is read, the Dungeon Guardian is the keeper

**Built and tested** (`DescentTest.everyDungeonHasAKeeperAndNoRosterDrawsItEarly`, `./gradlew test`, golden re-recorded):
- `Delve.stage()` is the floor's rung of the dungeon's `descents` ladder (miniboss, lesser, final, harder, headliner, keeper). `Delve.assignFoe` draws the floor's end room's foe from the pool of that rung (`ladderPool`): a miniboss from `minibosses`, `lesser` from `guardians`, `final` and `harder` from the set's `bosses` (a boss in a guardian room on a middle floor when it fits, else the guardian pool), `headliner` from the roster's headliner-flagged bosses (none exist yet: falls back to `bosses`), `keeper` the set's `guardian_<set>`.
- **The Dungeon Guardian is the floor 5 keeper, not a headliner** (owner, 2026-11-20): `guardian_<set>` (Zaevorath's clone, one per set) left every roster's `bosses` and lost its `headliner` flag, so only the keeper rung draws it, and unlike a set's own boss room it must fit the room (`Encounters.keeper`). Asterion's keeper replaces the Minotaur bout in its boss room (`keeperFoe`).
- `Draugr` and `Dwemer` finals are their optional bosses (Barrow-King, Brass Prowler Prime) until they get a real one; they have no Descent 3 yet, so no keeper.
- **Fight length by rung** (`Delve.fightLength`, `Chamber.lenMult`, `Norm.table(..., len)`): final 150 s at Descent 1, 180 s from Descent 2, harder 180, headliner 240, keeper 300 s of the run's player damage.

**Still open**: Aspects by Descent, the headliners (Leivekilth, Promised Consort...), a per-set keeper art and attack pass (docs/proposals/DELVE_BOSS_LADDER.md), Draugr and Dwemer Descent 3, the room audit of the rest, rewards by Descent. Nothing here was played in game.
