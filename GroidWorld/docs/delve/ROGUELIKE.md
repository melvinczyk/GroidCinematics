# The Delve as a roguelike: the loop, Pacts, Remembrance, Spoils

Decided and built 2026-11-04 (0.168.0). Builds on `docs/proposals/DELVE_ROGUELIKE_DESIGN.md` (the plan and the owner's decisions of 3 Nov),
`DELVE_ROGUELIKE_RESEARCH.md`, `DELVE_GEAR_DESIGN.md` and `docs/delve/FIGHTS.md`. Those stay the record of what was built before; this file is
the overall loop and the four systems added on top. **The next pass, `OVERHAUL.md`, supersedes parts of this: read it first** (relics, statuses, bosses, facets, oaths, deeds; Pacts to 10; Remembrance is opened from a pedestal, classes from Prepare).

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

Kept: found far out by tier, Unquiet 5%, spent on use, refunded on a crash. Added: the Pact level on the orb (the choice is made in the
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
