# Delve progression and balance: audit and the difficulty ladder (proposal, 2026-11-19, not built)

Branch `claude/delve-progression-balance-dc9948`. Design only: nothing here is in the code yet. Read with `ROGUELIKE.md` (loop, Pacts, Echoes), `UPGRADES.md`
(talents, Hall lines), `OVERHAUL.md` (relics, statuses), `ENCOUNTERS.md` + `FIGHTS.md` (bosses, `Norm`), `docs/proposals/DELVE_DEPTH.md` and `DELVE_BOSS_LADDER.md`
(earlier plans this one folds together).

**How this was checked.** Counts and sums come from the shipped data (`boons.json`, `gear.json`, `curios.json`, `remembrance.json`, `talents.json`, `themes.json`,
`encounters.json`) and from reading `Pact`, `Rating`, `Norm`, `Spawner`, `RunLoot`, `GearPool`, `Delve`. **Nothing was played.** Every statement about how a fight
feels, and every target number in sections 4-6, is a hypothesis for the playtest in section 8, not a measurement.

## 1. The owner's decisions (2026-11-19)

- **Three rings plus Descents.** Sets are grouped in three rings; inside a set, difficulty is a ladder of **Descents** that get longer and harder: **3 floors, then 4,
  then 5**, with different rooms and different last bosses per Descent. New dungeons will be added later, so rings and Descents are data, not code per set.
- **Headliner = the top boss of the hardest Descent.** **Zaevorath is the "Crypt Keeper" (working name)**: seen only after a player has fully maxed a dungeon.
  This supersedes `DELVE_BOSS_LADDER.md`'s "Zaevorath is Toxic's headliner" and its "Dungeon Guardian stands in any delve" (today `guardian_<set>` is in the final
  roster of Copper, Toxic, Draugr, Dwemer and Sanctum; those move to the capstone).
- **Orb tier sets difficulty** (Artifact = Ring 1, Heirloom = Ring 2, Esoteric = Ring 3). Pact stays the voluntary dial.
- **Meta power stays small.** Permanent unlocks widen options; stats are a minor part.
- This session: design document only.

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

### F1. Nothing orders the content (blocks the ladder)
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
- 42 of 49 procs have `cd` 0 (they rely on chance or radius). `OVERHAUL.md` §10 says every proc has a cooldown or a per-blow gate: check each one that fires on
  a hit or a kill with a burst or nova (Searing Echo, Worldbreaker, Endless Waltz, Glass Crown).
- Curses are all stat trades with a reward attached. Dire curses (Glass, Witch Mark, Famine) can be strictly good for a strong build; none scale with Descent.

### F4. Gear: ranged is starved, and the ladder stops at floor 3
- **Ranged weapons: 31 of 440, none above tier 3.** One gear pick in four is ranged and the pool then holds only 3 tier 1 bows. Ranger, Sharpshooter, Trapper and
  Summoner-adjacent paths depend on it.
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

## 4. The difficulty ladder

Four independent dials, each answering one question. Today two of them overlap (Pact and Rating both just inflate numbers).

| Dial | Question | Source | Changes |
|---|---|---|---|
| **Ring** | which dungeon kind? | orb tier (Artifact 1, Heirloom 2, Esoteric 3), unlocked by clears | the set list, gear tier band, foe element set, Smith ceiling |
| **Descent** (1-4) | how deep? | per set, unlocked by clearing the one before | floors (3, 4, 5, 5), rooms in the pool, minibosses, the last boss, Aspects, foe curve |
| **Pact** (0-10) | how many rules do I add? | orb, voluntary, unlocked by clears | opt-in modifiers and payout, never the structure |
| **Rating** (0-10) | how far out was the orb found? | orb | +payout and +a little foe scaling (keep) |

Facets and Unquiet stay as they are.

### 4.1 Rings (breadth)

- **Ring 1 (Artifact orb, available from the start):** Frozen Prison, Cursed Tomb, Stone Labyrinth. The three sets with the richest rosters (3 finals, 76-106 rooms).
- **Ring 2 (Heirloom orb):** Copper Works, Toxic Caves, Soul Sanctum, Draugr Barrow, Dwemer Ruin.
- **Ring 3 (Esoteric orb):** Magnetic Caves, Ancient Keep, Labyrinth of Asterion.
- Assignment is a proposal. The rule used: Ring 1 = the richest, most readable sets; Ring 3 = the ones whose headliner is the biggest named boss (Exo Stellar Mech, Last of Deepslate, the Minotaur). New dungeons join a ring by a field in `themes.json`.
- **Unlock rule:** a ring opens when you clear any set of the previous ring at Descent 1. Until then, a higher orb opens a lower-ring set (never a locked one) and still pays its own tier's materials. Within a ring the orb picks at random among the sets you own, weighted towards the ones you have cleared least, so the player learns the whole ring and the pick is never a dead end.
- A plain orb's mystery stays (the owner's earlier call): the player knows the ring, not the set or the Descent... Descent is chosen on the orb like Pact (sneak-use cycles it).

### 4.2 Descents (depth)

| Descent | Name (working) | Floors | Unlock | Rooms | Last boss | Aspects |
|---|---|---|---|---|---|---|
| 1 | Shallows | 3 | the set is open | the set's core rooms | a final from the set's pool of 3 (tier 2-3) | 1 |
| 2 | Depths | 4 | clear Descent 1 of that set | + large halls, a second grand room, an elite hall; a lesser boss closes floor 2 | final, tier 3, a form drawn | 1, a second at half health |
| 3 | The Deep | 5 | clear Descent 2 of that set | + ambush halls, the nemesis dead end on every floor from the second, the set's tier 4 rooms | the set's **headliner** | 2 |
| 4 | Sealed | 5 | clear Descent 3 of that set, then it is "maxed" | the Deep's rooms, the floors reordered, no Wake after floor 3 | **the Crypt Keeper** (Zaevorath clone, recoloured and re-moved per set) | 3 |

- "Different rooms per Descent" is implemented as an optional `descent` number on each room entry in `themes.json` (a room is used from that Descent up, default 1) plus `Flow.script` taking the Descent for its stop list. No new room is needed to ship Descents 1 and 2: the sets' existing grand halls, elite and ambush rooms are the Descent 2 and 3 additions.
- **The set's floors differ by Descent, not just length.** Descent 2 adds a lesser boss to floor 2; Descent 3 adds the headliner and one fully optional Deep Nemesis per floor; Descent 4 adds no new room but changes the order and the rules.
- **Headliners** are the existing per-set candidates (`DELVE_BOSS_LADDER.md`: Leivekilth for Frozen, Promised Consort for Tomb, Ouros for Stone, Exo Stellar Mech for Magnetic, Last of Deepslate for the Keep, the Minotaur for Asterion; Copper, Draugr, Dwemer and Sanctum still open). Rule from there: a headliner is the **last** boss of Descent 3, never a floor 3 final, and is never tier 5.
- **The Crypt Keeper** is one boss with a per-set move pack (the BOSS_LADDER's "Dungeon Guardian" decision stands for the model; its role changes). It is the capstone of every maxed set, a reason to max a favourite set, and a reason a new dungeon gets one more reward at its top. Its numbers: 300 s fight, four phases.
- "Fully maxed" = clear Descent 3. Open question 3 below: whether Descent 4 also needs a minimum Pact.

### 4.3 What each dial costs and gives

| Thing | Ring 1 D1 | Ring 2 D2 | Ring 3 D3 |
|---|---|---|---|
| Floors | 3 | 4 | 5 |
| Gear tier band (section 5.3) | 1-3 | 2-4 | 3-4, mythic via Smith and finals |
| Final tier | 2-3 | 3 | 3-4 (headliner) |
| Run length target | 20-30 min | 35-45 min | 50-65 min |

(A Ring 3 set on Descent 1 is the 3-floor version of the hardest sets; a Ring 1 set on Descent 3 is the 5-floor version of the easiest. Ring changes what you fight, Descent how long and with what rules. Both multiply the foe curve; they are not interchangeable.)

### 4.4 Pact, reframed
Pact keeps its levels but moves from a progression gate to a **post-game opt-in**: Pacts 1-5 open after your first Descent 2 clear, 6-10 after your first Descent 3 clear (clears at the highest Pact still advance it, as now). `hard()` stops reading Pact 6 and reads Descent 3 instead. Pact 8 (two rules) and Pact 10 (guardian trait and optional boss) become the Aspect counts of Descent 3 and 4, so they are removed from the Pact list (replaced by a rules pair that does not need those). Existing players: grandfather any Pact already earned.

## 5. Gear, skills, boons, curses, upgrades: what to change

### 5.1 Weapons
- Add **ranged weapons**: target 12+ per tier 1-4 (about 50 total). Source: the pack's `weapons.json` dump (`/dumpweapons`) through `tools/gen_delve_gear.py`. Today ranged is 7% of the pool.
- Re-tier weapons by the pack's real DPS (`tools/audit_kits.py` pattern), so tier is a power band, not a source mod. A tier 4 weapon from a pack with rebalanced stats (Hogfist 18 vs 33) is currently ranked by a jar default.
- Gear roll: the weapon tier follows the **gear band** of the ring and Descent (5.3), not floor alone.

### 5.2 Armour
- Re-tier 53 / 133: tier 3 needs about 90 pieces and tier 4 about 80 (move the weakest tier 4 down). Use armour value plus toughness, not material name.
- Keep the class kit rule: tier 1-2 start, tempering with guardians. Extend tempering to 5 steps for Descent 3 and 4 (rare, epic, mythic at the Deep; see 5.3).

### 5.3 Gear bands per floor, rising to 5 floors

Apotheosis rarity and base-item tier together, replacing `min(4, 1 + floor + lucky)` and the epic cap:

| Floor | Base tier | Max rarity from drops |
|---|---|---|
| 1 | 1-2 | rare |
| 2 | 2-3 | rare (epic lucky) |
| 3 | 3 | epic |
| 4 | 3-4 | epic |
| 5 | 4 | epic; mythic only from the final cache and the Smith at a Ring 3 orb |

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
- All new Echo sinks are **options**: ring and Descent unlocks (free), a codex, a second legendary pool, trophies, class cosmetics.
- Foes are balanced for a player at **half** of the permanent ceiling, so a new player is one clear below and a maxed player a half clear above; Pact is the way to put the foes back.

## 6. Mobs and bosses

### 6.1 Ordinary foes
- Keep the cost bands (3-9x hp, 0.5-2x damage). Make the **depth ramp per Descent**: a new field `curve` in `themes.json`: foe hp and damage multiplier at each floor, shared by every set, and no longer `floor x 6 + cleared`.
- Targets (multiples of Descent 1 floor 1, hypothesis; calibrate in section 8): D1 `1.0 / 1.3 / 1.7`; D2 `1.5 / 1.9 / 2.4 / 3.0`; D3 `2.2 / 2.8 / 3.5 / 4.3 / 5.2`; D4 as D3 x 1.15. Today depth 17 is x2.0 hp, x1.7 damage.
- Budget (`19 + 2.3 x depth`, `sizeMult`, `alive()` cap): keep.

### 6.2 Bosses: fight length is the target, the build is measured
- **Measure the player's real output instead of assuming it.** Replace `Norm.dps(depth)` with a rolling `playerDps` = the player's damage per second over their last three fights (floored at 60% and capped at 160% of the table), used **only** to size a big fight's health when the fight starts. A strong build gets a longer fight, a weak one a shorter; the target fight length stays in seconds. This is hidden rubber-banding: it needs the owner's yes (open question 4).
- Fight lengths: miniboss 60 s, guardian 75 s, optional boss 120 s, final 150 s (Descent 1), **180 s** (Descent 2), **240 s** (headliner), **300 s** (Crypt Keeper). Longer fights mean more phases, not more health: finals gain a third phase (25%) and the Keeper a fourth.
- Aspects by Descent, not Pact: 1, 1+1 at half, 2, 3. Pact 8 stops adding a rule.
- Boss damage: express basic blows as a share of the player's **effective** health (max health after the armour and toughness the player wears), the same way health follows player damage. First target (hypothesis): a basic blow is 20-25% of effective health at Descent 1 and 30-35% at Descent 3; a telegraphed special is 40-55% and can be dodged completely.
- Fixed damage that does not read the attack attribute (spells, projectiles, explosions) stays outside `Norm`: list them and clamp them case by case.

### 6.3 Roster gaps (data work before Descent 3 ships)
- Magnetic, Draugr, Dwemer each have one final: add two each (a promoted nemesis or a retextured pack boss), so Descent 3's headliner has two company.
- The Keep and Asterion have fixed finals (Last of Deepslate, the Minotaur) that become Descent 3 headliners; their Descent 1 and 2 finals are new work (promote a miniboss form).
- Draugr and Dwemer cannot support Descent 3 on their room count (34 and 26): hold them at Descent 2 until they have 50 rooms each (the `ROOM_AUDIT.md` pipeline).

## 7. Rules for the code (when it is built)

1. New data in `themes.json`: per set `ring` (1-3), per room `descent` (default 1), per set `descents` (list of `{floors, curve, finals, headliner, aspects}`); the Keeper in `encounters.json` as a roster of per-set move packs.
2. New per-player record keys in `Remembrance.Record`: `cleared.<set>.<descent>`, `ring` (derived), `keeper.<set>`. Nothing else persists; stored with the player's other Delve data.
3. The orb carries `descent`, next to `groid_pact` (sneak-use cycles Pact then Descent, or a Hall pedestal sets it: open question 5).
4. `Plan.FLOORS` becomes a function of Descent; every place that reads it (HUD, `Plan`, `Flow`, `Smith.cap`, `Spoils`) takes the run's floor count.
5. Tests: `DescentTest` (every set has a final per Descent and a headliner, no ring orphan), `EconomySimTest` (payout grows with Descent; a Wake never beats a clear; a Descent 4 clear pays more than a Descent 3), `NormTest` (fight lengths at every Descent), `TalentTest` (permanent budget at the new ceiling).
6. Docs: update `ROGUELIKE.md` §4 (Pact) and `ENCOUNTERS.md` (Which bosses) when built; this file becomes the record.

## 8. Calibration playtest (not done)

All numbers marked "hypothesis" need real runs. Plan (agent bridge, `docs/AGENT_TESTING.md`): for each of three builds (a new player's: kit only; an average: 6 to 8 boons, no synergy; a strong one: a deliberate fire+chill or marks build) record per floor: damage per second, effective health, time to clear each fight, deaths, and the fight lengths against Norm's table.

Targets: clear rate **new / average / strong build** = D1: 55 / 80 / 95%; D2: 25 / 55 / 85%; D3: 8 / 30 / 65%; D4: 2 / 10 / 35%. A kill takes 3-6 rooms of average-health fights per floor. These are the numbers to tune the curve to, not guesses to ship.

Order of work after sign-off (each its own branch, `master` after each):
1. **Data fixes with no new system**: ranged weapons, armour re-tier, Guard and Step boons, life steal cap, soft cap, proc cooldown audit.
2. **Measured boss health** (`Norm.playerDps`), fight lengths.
3. **Descent field and floor count** (`Plan`, `Flow`, `Delve`), Descent 1 and 2 only, with the curve.
4. **Rings and orb tier**: set pick by ring, unlock records, orb tooltip.
5. **Headliners and Aspects by Descent**, Descent 3.
6. **The Crypt Keeper** and the sealed Descent, with the capstone model per set.
7. Meta budget pass (5.6) once the curve is measured.

## 9. Open questions

1. **Ring assignment** (4.1): is Frozen / Tomb / Stone / (Copper, Toxic, Sanctum, Draugr, Dwemer) / (Magnetic, Keep, Asterion) the right split? Draugr and Dwemer are thin on rooms.
2. **Run length.** Descent 3 is five floors: is 50-65 minutes acceptable, or should floors shrink as floors increase (a smaller quota per floor)?
3. **Maxed.** Does the Keeper need only a Descent 3 clear, or Descent 3 at a minimum Pact?
4. **Measured boss health** (6.2): hidden adjustment of a boss's health to the player's measured damage. Yes, or fixed numbers per Descent?
5. **Where the Descent is set**: sneak-use on the orb with Pact, or on a Hall pedestal per set (the Hall shows the set's cleared Descents there).
6. **Naming.** "Crypt Keeper", Descent names, ring names.
7. **Existing Pact progress.** Grandfather earned Pacts (recommended) or reset.
