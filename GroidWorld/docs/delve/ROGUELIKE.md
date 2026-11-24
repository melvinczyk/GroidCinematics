# The Delve as a roguelike: the loop, Pacts, Remembrance, Spoils

Decided and built 2026-11-04 (0.168.0). Builds on the plan and the owner's decisions of 3 Nov,
`DELVE_ROGUELIKE_RESEARCH.md`, `DELVE_GEAR_DESIGN.md` and `docs/delve/FIGHTS.md`. Those stay the record of what was built before; this file is
the overall loop and the four systems added on top. **`UPGRADES.md` (2026-11-19) replaces the flat unlock list with class talents, ranked Hall lines and a new screen.** **The next pass, `OVERHAUL.md`, supersedes parts of this: read it first** (relics, statuses, bosses, facets, oaths, deeds; Pacts to 10; Remembrance is opened from a pedestal, classes from Prepare).

## 1. Audit: what the Delve had, and what was missing

Had (kept): orbs found far out (Overworld Artifact, Nether Heirloom, End Esoteric, a 5% Unquiet version); the Journal (own gear stripped, restored on
every exit: the anti-exploit floor); authored floors roamed door to door with door signs; a quota to open the guardian; three ways down; the
Director (threat budget by role, recent-mix memory, variants, elite traits that are behaviours, not numbers); four fight goals (purge, nest, champion
hunt, arena trial); rooms: shrine, bargain, rest, treasure vault (keys from elites), shop; 33 boons in six families with tag synergies;
Apotheosis gear from the whole pack by tier and rarity cap; Fragments as run money; a final boss.

Missing (the reasons a run felt like a chore):
1. **Nothing between runs.** No meta currency, no unlocks, no record of what you did. Run 100 = run 1.
2. **A loss paid nothing, a win paid a flat table.** How deep, how hard and how well you played did not matter. Dying on the last boss after 30
   minutes = wasted time (principle 6 broken).
3. **No difficulty dial.** Unquiet was a 5% accident, not a choice; strong players had nowhere to go.
4. **Orbs were keys.** The original intent (a far-out find, a mystery, tier = material) is good, but an orb offered no decision.
5. **Boons were mostly numbers.** "+10% damage" x3 is not a build. No duo boons, no rule-changing legendaries.
6. **No stopping point.** You either finished or died; there was no "take what I have and go" decision.

## 2. The loop

```
 overworld: travel far out -> find orbs (tier = material) -> set the orb's Pact (sneak-use)
     -> enter: the Remembrance altar in the entrance (spend Echoes on permanent unlocks)
     -> floor: choose doors (signs show kind + reward), fight goals, quiet rooms, the quota opens the guardian
     -> guardian: boon + gear pick, then THE WAYS DOWN: stair / perilous / long way / WAKE (leave with the Spoils)
     -> floor 3 boss -> full Spoils + clear bonus
 back home: Apotheosis materials into gear; Echoes into unlocks; a higher Pact unlocked by clearing the last one
```

Every stage has a decision: which orb and Pact; which unlock to buy; which door; which boon; fight on or claim (arena); a bargain or not;
descend or wake. Rhythm per floor: 3-5 fights with 1-2 quiet rooms between, a guardian, a choice.

## 3. Spoils: rewards that follow how you played (`Spoils.java`, `SpoilsTest`)

The end payout is no longer one flat roll. A run **banks** Spoils as it goes; the bank is paid out when you leave.

| Source | Banked |
|---|---|
| each fight room cleared | 1 point |
| an elite or champion slain | 2 |
| a guardian | 4 |
| a floor completed | 3 |
| the final boss | 8, plus the clear bonus (x1.5 on the whole bank) |

Points become the orb tier's materials (`rewards.json` per tier, its `min`/`max` now read *per 10 points*): a full Pact-0 clear is about 40 points,
x1.5 = 60, which pays a little more than the old flat table; a floor-1 wake pays about a fifth of that. Multipliers: **Pact** (x1 + 0.2 per level,
cap x2), **Unquiet** x2. **Loss** (decided by the owner 2026-11-04): **no materials** (an unfinished delve is never rewarded), but all Echoes earned are kept and **a quarter of your unspent Fragments carry into your next delve**, so the time still buys something.
**Wake:** a fourth "way down" after each guardian: leave now with the full bank (no clear bonus). Push on for x1.5, or walk out safe.

## 4. Pacts: the difficulty dial (`Pact.java`)

An orb carries a Pact level (0 to the highest you have unlocked). **Sneak-use** an orb to cycle it; the tooltip lists every active pact. Clearing a
run at your highest Pact unlocks the next (to 6). Each level adds **a mechanic, not just numbers**, and is cumulative:

| Lv | Pact | What changes | Answer |
|---|---|---|---|
| 1 | Hunter's Pact | every elite, guardian and champion has one more trait | learn the traits (FIGHTS.md) |
| 2 | Thin Veil | rest rooms heal half; the room heals (Reward HEAL) halved | sustain boons, play clean |
| 3 | Swarm | fight budgets +25% (more foes, not stronger foes) | area damage, positioning |
| 4 | Hard Bargains | shops, rerolls and Meditate cost +35% | spend carefully, skip picks for Fragments |
| 5 | Relentless | every fight room carries a mutator | read the door sign |
| 6 | The Forgetting | you start with no boon pick and Remembrance perks are halved | pure skill |

Payout x(1 + 0.2 x level), Echoes x(1 + 0.25 x level). Because the dial is opt-in and named, "why did I lose" always has an answer.

## 5. Remembrance: permanent progression (`Remembrance.java`, `remembrance.json`, `RemembranceTest`)

Stored per player in world data. **Echoes** are earned by every run, won or lost: 1 per fight room, 3 per elite, 5 per guardian, 10 per floor, 25
for the boss, x the Pact's Echo multiplier. Spent at the **Remembrance altar** in each delve's entrance (up to three affordable unlocks on
pedestals, cheapest first; walk past to ignore). Unlocks **widen** far more than they **strengthen** (principle: run 100 should be different,
not easier):

| Path | Unlocks (cost) | Kind |
|---|---|---|
| Insight | Second Sight (40: door signs show the reward's rarity), Keen Draft (120: every boon draft is drawn as an elite's, no commons), Codex of Echoes (200: duo boons can be drafted) | content / choice |
| Fortune | Old Coin (30: start with 20 Fragments), Purse of Memory (90: +40 more), Fortune's Favour (150: one free boon reroll per floor) | economy |
| Vigor | Second Wind (80: once per run, a killing blow leaves you at 30% instead), Mended Mind (140: rests also grant 2 absorption hearts) | safety |
| Arsenal | First Gift (60: begin the run with a boon draft), Armoury Key (160: begin with a gear pick of three) | start options |
| Pacts | Hunter's Pact .. The Forgetting: not bought, **earned** by clearing at your highest level | difficulty |
| Legend | Legendaries (100: legendary boons can be drafted; before it they never appear), Echo of the Fallen (250: rule-changing legendaries "Wrath of the Unbroken" and "Endless Waltz") | content |

Total cost about 1,800 Echoes: roughly 25-35 runs to buy all, by which time the player is pushing Pacts, which is where the long tail lives
(think about run 100: Pact 6 with a duo-boon build is a different game from Pact 0 run 1).

## 6. Builds: boons that change rules (`boons.json`, `DelveEvents`)

New effect types: `nth_hit` (every Nth blow sends a shockwave: v = share of the hit to foes within 3), `crit_effect` (an effect on you on a
crit: momentum builds), `elite_kill_heal` (v = share of max health), `mark` (blows stack a mark; at 4 the mark bursts for v x your max
health... of the foe: v share of its max health; ranged-friendly), `hurt_nova` (struck while holding absorption: lose it, blast foes within 4
for 2x what was lost). New boons use them (Echoing Blows, Rising Tempo, Trophy Hunter, Marked for Death, Shield Burst...).

**Duo boons** (`needs`: two families, e.g. Edge + Spark) appear only once you hold a boon of both families *and* have the Codex of Echoes:
Searing Echo (Edge+Spark: shockwaves ignite), Iron Tempo (Guard+Step: speed on being struck), Bloodtide (Edge+Tide: lifesteal x2 on wounded
foes), Static Ward (Guard+Spark: hurt_nova also slows), Hunter's Mind (Mind+Step: marks burst at 3). **Legendaries** need the Legend unlock
and change rules: Wrath of the Unbroken (no natural healing, but every kill heals 15% and damage +40%), Endless Waltz (every 3rd blow a
shockwave of 60%, attack speed -15%).

Balance rules (unchanged from DELVE_GEAR_DESIGN): caps per boon (`max`), every large upside has a cost or condition, numbers in JSON only.

## 7. Orbs

Kept: found far out by tier, Unquiet 5%, spent on use (since 0.373.0: spent when the run begins, no refund for a crash or logout; every orb opens the Memory Hall first). Added: the Pact level on the orb (the choice is made in the
overworld, before you go: "do I risk a Pact 3 Heirloom run?"), and **four orbs of a tier fuse into an Unquiet orb** (crafting, shapeless):
Unquiet is now something you can aim for, not only luck. The orb's run *type* stays a mystery, as decided in POST_AZAZEL §4.

## 8. Boundaries (what is temporary and what is permanent)

- Run-only: boons, curses, Fragments, run gear (Journal strip; owner's decision 1 of 3 Nov), keys.
- Permanent, dungeon-only: Echoes, unlocks, Pact levels, run counts. They never change overworld power.
- Overworld: only the Spoils (the tier's Apotheosis materials, gem dust, sigils), feeding the Artifact/Heirloom/Esoteric rungs of the gear ladder.

## 9. Not built yet (next passes, in order)

1. A select/route-map screen instead of pedestals for the Remembrance altar and the ways down.
2. More rule-changing relics and legendaries per family (target 60 boons), with the codex screen listing found ones.
3. Event rooms (2-3 options with stated prices) and secret rooms.
4. A weekly seed run on the leaderboard (`board`), with its own fixed Pact and mutators.
5. Party runs (POST_AZAZEL Phase 8).

## Dev

`/groid memory delve echoes <n>` gives Echoes; `/groid memory delve pact <n>` sets the held orb's Pact; `/groid memory delve state` lists the
bank. Tests: `SpoilsTest`, `RemembranceTest`, `BoonTagsTest` (duo boons load and need their families).

## 10. Decisions for the next pass (owner, 2026-11-04)

- Keep Spoils, Pacts, Remembrance and the new boons as built. A loss pays no materials; a quarter of unspent Fragments carry to the next delve.
- Orbs: keep the Pact on the orb and the 4-to-1 Unquiet fusion; the run type stays a mystery.
- **Classes:** a starting kit + one passive + a leaning boon family each; picked at the altar; Warrior free, the rest bought with Echoes.
- **Event rooms:** lore-free (cursed chest, gambler, wounded knight...), 2-3 choices, every price stated.
- **Remembrance screen:** the unlock tree (buy from it, replacing the altar pedestals), a codex of found boons (unfound shown as ???), run history.
- **Weekly seed:** not now.

## 11. Built (0.169.0): classes, event rooms, the Remembrance screen

- **Classes** (`Classes.java`, `classes.json`): Warrior (free; +4 health, Guard), Ranger (bow, marks burst at five, +8% speed; Mind), Berserker (axe,
  +30% damage when low, 3% life steal; Edge), Duelist (crits that quicken; Step), Pyromancer (burning blows, kills burst; Spark), Bulwark (heavy
  armour, kill shields that burst back, -10% speed; Guard). The others are Remembrance unlocks `class_<id>` (70-150 Echoes, path "Class"). The last
  class taken is remembered and equipped at the start; pedestals in the first entrance change it until the first fight room is cleared. The draft
  is twice as likely to offer the class's family.
- **Event rooms** (`Events.java`, `events.json`, RoomKind `EVENT`): most floors have one, placed in any quiet room's shape. Eight lore-free events
  (Cursed Chest, Gambler, Wounded Knight, Blood Fountain, Forgotten Armoury, Hungry Idol, Lost Pack, Shrine of Dice), shown on the pick screen:
  every option states its price and its odds, an option you cannot pay is greyed, and every event has a free way out (`DelveContentTest`).
  No event repeats within a run.
- **Remembrance screen** (`RemembranceScreen`, packets `OpenRemembrance` / `RemembranceBuy`): the pedestal in the first entrance opens it. Tabs:
  **Unlocks** (one column per path, click to buy; the server checks the price), **Codex** (every boon, found ones named and described, unfound as
  ??? with their rarity and family), **Past runs** (the last 12: set, class, Pact, end, floor, spoils, Echoes, boons). This replaces the unlock
  pedestals.
- Not built: Summoner and Engineer (they need their own mechanics), the weekly seed (set aside).

## Weapon paths, the armory and class trials: the long tail

Built 2026-11-04 on `claude/delve-branches-armory-trials` (0.176.0), on the owner's picks after the orb-rating talk (`delve/ROGUELIKE.md`): branching evolutions, an armory codex and class trials. Weekly rule sets were declined ("not yet"). Builds on `delve/ROGUELIKE.md`.
Principle (OVERHAUL.md): a long career should open **options**, not add numbers. Nothing here raises raw power except trial II's rarity step.

### Weapon paths (`classes.json` `branches`, `Delve.evolve`)

- Each base class has its own evolve line (path 0) and **two alternative paths** (a different weapon family, same kind as its signature: a bow class gets bows, a melee class melee). Variants share their class's alternatives and have their own path 0.
- At the **first guardian** the player chooses a path on the pick screen (card = first form, "then" the second); the second guardian steps along it. A class begins with **two** paths; the **third opens with the class's trial I**.
- Tier curve is the same as the kits': start 1-2, forms 2-3, checked by `KitTest`. Examples: Warrior Longsword / Katana / Warhammer; Ranger Triple Bow / Frost bow / Echo bow; Pyromancer Emberblade line / Sunfire / Immolator.

### The armory (`Remembrance.Record.armory`, `sig`)

Every weapon taken in a run (a gear pick, a shop, an evolution) is remembered per player. At the entrance, after choosing the class, a **Signature weapon** screen appears when the armory holds low-tier (1-2) weapons of the class's kind: pick any of them
to start with instead of the kit's own, or keep the kit's. The choice is stored per class. Evolving replaces whatever signature you carry, so the 440-weapon pool becomes a long collection game: a Ranger can start with any bow it has found. The kit's own weapon is always offered; strong (tier 3-4)
finds are not, so the armory widens the start without raising its ceiling. (The Remembrance screen has no armory tab yet: it is the pick screen only.)

### Class trials (`deeds.json`, `Delve.tally`)

Three goals per base class, counted per class (a variant counts toward its class), shown with the other goals:
| Trial | Condition (a clear) | Reward |
|---|---|---|
| I | no gear picks or gear bought | the **third weapon path** |
| II | difficulty 3 or higher with 2 or more curses | evolved weapons gain a **rarity step** (rare/epic become epic/mythic) |
| III | difficulty 6 or higher | 400 Points and the mark of a master; **no gameplay effect yet** (the slot for a later capstone) |

### Persistence and multiplayer

All of it is in the player's own `Remembrance.Record`; the run holds only the chosen path and signature. A run is solo, so one player's armory or trials never touch another's.

### Not verified

Unit tests (`KitTest`: paths, tiers, kinds, trials granted) only. Not tried in the game client: the Weapon path and Signature weapon pick screens (they reuse `pagedPick` and `plain` cards with an item-id icon, like the class screen), the weapon swap on the guardian,
and the trial counts. Trial I counts gear picks and shop weapons; a curio taken from a gear pick also counts as a gear pick.

## Delve curses, class mastery and the nine classes

Built 2026-11-04 on `claude/delve-curses-mastery` (0.171.0); the kits were redone in `delve/ROGUELIKE.md` (0.172.0). Builds on `OVERHAUL.md` (read it first; its owner corrections still win: no dash/Arts/flasks, plain words, no new screens without a mockup).
Audit result that started this pass: gear, boons, kits, Pacts, facets, deeds and Spoils already existed; the thin parts were **curses** (four stat trades, no severity,
no way off them but a rest) and **kits** (six classes with nothing to master). Party runs and more events were left alone by the owner's call.

### Curses (`boons.json` `curses`, `Delve.bargain`)

- **Severity** is the record's `rarity`: common = minor, rare = major, epic = dire. **Kind** is `tags[0]`: *toll* (a plain trade), *hex* (a rule bends), *edict* (a bargain for rewards).
- 14 curses. New effect `spoils_mult` (the payout, applied in `Spoils.paid` via `bonus`, floor -50%); new condition `when: per_curse` multiplies **any** effect by the curses held
  (so a curse like Spite, or a boon, scales with how cursed you are). Existing effects (`heal_mult`, `taken_mult`, `no_heal`, `frag_mult`, procs, crits) do the rest.
- **The altar** offers two curses (different severities where it can), each bound to a reward that grows with severity and is stated on the pedestal:
  minor = a boon; major = a rare-leaning boon + 20-40 Fragments (+10 a floor); dire (never on the first floor) = a relic pick + 40-80 Fragments.
- **Ways off a curse:** a rest lifts one (two with **Exorcist**), the full rest lifts all, the altar's **Cleanse** pedestal lifts the oldest for Fragments (Pact-priced). Declining is always free.
- **Exploiting curses** (unlock **Curse Lore**): Brand of Ash (+12% damage per curse), Warded Pact (take -8% per curse), Debt Collector (+20% Fragments), Hex Drinker (kills heal), Scapegoat (speed);
  with `penitents_chain`. Five curses at a clear is a goal.
- Curses, boons and curios share one rule engine, so a curse that bleeds on crits feeds a bleed build, a no-regen curse pairs with kill-heal boons, and so on.

### Classes and mastery (`classes.json`, `deeds.json`, `Classes`)

Nine classes now: Warrior (free), Ranger, Berserker, Duelist, Pyromancer, Bulwark and three new ones, all built from existing mechanics and vanilla items (kit entries not installed are skipped):
**Stormcaller** (shock on hit, shocked foes take more; lean Spark; 120 Points), **Gambler** (big crits and Fragments, take more; lean Mind; 100), **Alchemist** (consumable kit, healing +25%; lean Tide; 90).

**Mastery** is two goals per class, so a class gives a reason to replay it and **widens** rather than inflates:
- **Mastery I** (3 clears as the class): its **signature boon** can now be drafted (`unlock: mastery_<id>_1`, epic, family = the class's lean).
- **Mastery II** (8 clears): a small **second passive** (`classes.json` `mastery`, applied in `Build.apply` when `mastery_<id>_2` is owned), e.g. Ranger +15% to far foes.
Signature boons: Veteran's Stance, Longshot, Bloodrage, Riposte, Pyre Walker, Fortress Heart, Chain Storm, Loaded Dice, Second Brew.

### Persistence and multiplayer

Nothing new is stored: counters (`clears.class.<id>`, `cursed5_clears`) and grants live in the player's own `Remembrance.Record`; curses live on the run's `Build`, which the Journal already
strips and restores. The run is solo, so one player's curses or grants never touch another's record.

### Tests and not verified

`CurseMasteryTest` (every curse has a severity, a kind and an upside; every class has mastery, ranks granted by goals, and every unlock a boon waits on exists), plus `BoonWebTest`/`BoonTagsTest`
(new effect and condition names) and `DelveContentTest` (no repeated icons). **Not verified in the game client:** the altar pedestals with three severities, Cleanse, the new classes' kits,
and the mastery boons showing in a draft; they were built against the existing pedestal/relic-pick code paths and unit tests only. Walk an altar room before relying on it.

## Delve kits: pack gear, variants, evolving weapons

Built 2026-11-04 on `claude/delve-kits-variants` (0.172.0), on the owner's call to redo kits from the whole pack. Builds on `delve/ROGUELIKE.md` (mastery, classes) and `OVERHAUL.md` (no Forge room, no verbs, plain words).

### What a kit is now (`classes.json`)

- **Ten base classes** (Warrior, Ranger, Berserker, Duelist, Pyromancer, Bulwark, Stormcaller, Gambler, Alchemist, **Summoner**) and **two variants each**: 30 forms.
- **Kit:** a themed armour set (tier 1-2, from Epic Paladins, Immersive Armors, Twilight Forest, Aether or vanilla), the **signature weapon** (first item, tier 1-2) from Simply Swords, Simply Bows, Cataclysm,
  Withers Weapons, Epic Paladins, Blazegear, Twilight Forest, Opposing Force, Aether and others, consumables, and one **real accessory** (`kit.curios`: Artifacts, Relics, More Relics, Odd Accessories,
  Aether, Skill Tree) worn from the start. The accessory's tags count for synergies, so a Cryomancer's Ice Ring and a Reaver's Flaying Tool feed boons tagged ice and bleed from the first room.
- **Variants** change the weapon family, armour, accessory and passive, not just numbers: Crusader (kills heal, reflect), Vanguard (absorb, take less), Sharpshooter (far foes, crits), Trapper (poison),
  Reaver (bleed), Bloodsworn (life steal, wounded), Blade Dancer (speed on kill/crit), Assassin (opening strikes, deadly crits), Infernal Knight (burning), Cryomancer (chill, reactions),
  Stoneward (absorb, blasts when struck), Thornguard (reflect), Thunder Knight (shock chain), Coil Mage (reactions), High Roller (huge crits), Smuggler (Fragments), Herbalist (healing),
  Plague Doctor (poison), Necromancer (kills heal, bleed), Warden (golem scroll, absorb).
- **Opening a variant:** mastery II of its class (8 clears as the class **or any of its variants**: `Build`/`Delve.tally` count a variant's clears toward its base). The class screen lists open variants
  (it already pages). A variant has the base's mastery passive too; mastery boons are shared.

### Evolving weapons (no new room or screen)

Each form has two `evolve` steps. After each **guardian**, the signature weapon the player still carries becomes its next form, made Apotheosis loot (rare, then epic) so it gains affixes and sockets:
`Classes.evolve`, called from `Delve` at the guardian clear, one step per guardian (`evolveStep`). If the player swapped the weapon away, nothing happens. The curve is tier 1-2 to 3 at most (so run
gear and gear picks can still beat it), checked by `KitTest`. Examples: Warrior Iron Longsword -> Diamond Longsword -> Runic Longsword; Pyromancer Emberlash -> Nethersteel Sword -> Emberblade;
Ranger Earth Bow -> Triple Bow -> Phoenix Bow.

### Balance

Starting kits are tier 1-2 only; the pack's strong items (tier 3-4) stay as drops and shop gear. Variants trade breadth for focus (a variant has no more power than its base passive plus its own, and most
carry a cost: take-more, slower, or a narrower condition). Summoner scrolls are the pack's own mechanic, so the removed Summoner class returns without bespoke code.

### Not verified

Only data and unit tests were run (`KitTest`: every item is in gear.json/curios.json, tiers, two variants per class; plus the earlier suite). **Not tried in the game client:** the summoner scroll items
(use, cooldown and whether the scrolls need a focus are the mod's), curios equipping from `Classes.equip`, the weapon swap at a guardian, and balance by play. Use `-Pautoshot` or walk a delve as
each new form before relying on it.

## Orb rating: the further out, the harder and richer

Built 2026-11-04 on `claude/delve-orb-rating` (0.173.0), on the owner's call: an orb is stronger the further it was found, measured from the configured minimum distance, so a player short on Fragments goes further out for a higher-rated orb.

### What was wrong

The orb tier changed the boss and the payout, nothing else: `Director.budget` is the same for all three. Auto Leveling (pack config: +0.02375 levels per block from spawn, +0.05 per block of depth, random 0-4) ran on the delve's plots by accident: plots sit on a 256-block grid
(`Plots`), so a delve's foe level depended on which slot it got, and bosses were the only mobs the mod pinned (`BossFix`).

### The rating (`Rating.java`)

- Every orb that is found records **where**: `groid_found` (blocks from the origin) on the stack. Far-out chests (`OrbLoot`) and Apotheosis boss drops (`OrbBossDrops`) set it; the orb a Pact 3+ clear gives back keeps the orb's distance.
- **Rating** = whole steps beyond the tier's **configured far distance** (`orbFarOverworld` 25,000, `orbFarNether` 4,000, `orbFarEnd` 8,000): one point per `orbRatingStep` (0.25 = every extra quarter of that distance), up to `orbRatingMax` (10).
  So the configured minimum is rating 0 whatever its value, and a nearer far distance (Nether) rates on the same scale. Orbs with no distance (commands, creative, fusions, older orbs) are rating 0.
- Each point: **+12% Fragments** (`Delve.fragMult`) and **+8% rewards** (the Spoils payout, via `Spoils.bonus`). The tooltip says it: distance, rating, bonuses.

### Foe strength: no Auto Leveling in the realm (2026-11-13)

Auto Leveling is **barred from the memory realm** (`memory/delve/Levels.java`, the owner's call, for balance). The old stamped level (0.173.0-0.214.0)
is gone, with its config (`delveLevelShare`, `delveLevelPerBlock`). Two layers keep it out:

- the datapack `data/groidcinematics/leveling_settings/dimensions/memory.json` pins the realm to level 1 with no distance, depth or random bonus;
- after Auto Leveling's own join handler, every living thing that joins the realm loses its `LEVEL` tag and Auto Leveling's bonus modifier
  (`6a102cb4-...`) on every attribute, its health kept within its new maximum. `BossFix` skips its pinned level there too. No level plate shows.

Foes are scaled by the delve alone: the depth ramp (`Spawner`: +6% health, +4% damage a depth step; `BossKit`: +3% health a step for variants),
times the **boost** (`Rating.boost`): **+5% health and +3% damage per rating point** (so the top rating, 10, is x1.5 / x1.3), **+3% health and
+2% damage per Difficulty (Pact) level**. Unquiet stays x1.5 / x1.4.

### Not done

- A rating is not carried through the 4-to-1 Unquiet fusion (the result has none).
- Tests: `RatingTest` (steps from the configured distance, caps, the boost by rating and Pact).

## The blacksmith: Apotheosis reforging in the Delve 

The blacksmith lives in **a shop of his own** (`smith_shop`, one per set in the set's stone, `tools/make_smithies.py`: a vestibule, a counter, behind it his
forge, anvil, smithing table, grindstone and quench cauldron). It is a dead-end room hung off a **side path** (`Layout.branches` places it first, after a
connector or two at times), `kinds: ["smith"]`, so every floor has exactly one (`DelveFloorsTest`: 40 of 40 floors of every set) and the player has to find it.
Entering sets up `Delve.smith`: a villager armourer (no AI, invulnerable, **no name over his head**) where the room's `smith` data marker is. **Right-click
him** for the pick screen: up to six pieces you carry, each with its price.

- A piece below the ceiling is **brought up a rarity**: new Apotheosis loot of the next rarity from the same base item, affixes drawn anew (`GearPool.affix`).
- A piece **at the ceiling** is **reforged**: same rarity, affixes drawn anew, two fifths of that rarity's price.
- Prices (`Smith.UP`): uncommon 45, rare 110, epic 260, mythic 600 Fragments; helmet and boots x0.6, leggings x0.8; times the Difficulty price rise
  (Pact 4+). A full kit to epic is a run's savings; mythic is an investment.
- **Ceiling** (`Smith.cap`): the orb's (Artifact rare, Heirloom epic, Esoteric mythic, one more at Difficulty 6) and the floor's (uncommon on the first,
  a step each floor, one more in a hard run). So an Artifact run ends at rare gear whatever it saves, and mythic needs the top orb on the last floor.
- Run gear only (the Journal returns your own). Tests: `SmithTest`, `PlanTest`.

Dev: `-Pautoshot=delvesmith` (his room, his screen). The dev client has no Apotheosis, so there the pieces stay plain and an upgrade cannot be tried: check it in the pack.
Not built: rating bands raising the ceiling (DELVE_DEPTH.md), paging past six pieces.
