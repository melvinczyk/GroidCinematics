# The Delve overhaul: verbs, relics, statuses, bosses, orbs, deeds

Decided and built 2026-11-04 on `claude/delve-roguelike-overhaul`, on the owner's brief "make players want to enter". Builds on `ROGUELIKE.md` and `FIGHTS.md`, which stay the
record of what came before. Everything here is run-local or dungeon-only unless the table in section 11 says otherwise.

Kept from the owner's earlier decisions (`ROGUELIKE.md` §10, `POST_AZAZEL.md`, `DELVE_ROGUELIKE_DESIGN.md` §13): nothing but the payout leaves a run; a loss pays no materials (Echoes kept, a quarter of
Fragments carried); Pact on the orb; 4-to-1 Unquiet fusion; a plain orb's run type stays a mystery; events are lore-free; no weekly seed yet; solo first; orbs found far out, tier = material.

## 1. What the audit found

**Dead or wrong (fixed):**
1. `curios.json` was never written and `relics.json` was removed: `CurioPool` was empty and logged an error, the third card of every gear pick never appeared. The docs described a relic layer the game did not have.
2. Share-of-max-health procs (marks, kill bursts) were uncapped: 12% per four blows against a 1,400 HP boss ends a boss in seconds. Now capped by depth (`Build.shareBase`).
3. A set Pact was wasted 60% of the time: `delveChance` 0.4, and a Labyrinth or Trial ignores the Pact. An orb with a Pact or a facet now always opens a delve; a plain orb stays a mystery, its delve chance raised to 0.6.
4. A foe stuck out of reach barred the doors until the clock ran out and the run was lost: the stalemate breaker (section 4). The clock itself was invisible: it is on the HUD now, with warnings.
5. A crash refund gave back a plain orb, losing its Pact. A floor with no fight rooms never opened its gate. A Ranger out of arrows had no supply.
6. Duplicate boons (`bulwark_kill` = `scavenger`, `executioner` = half of `executioners_mark`) removed.

**Shallow (the reasons a run wore thin):**
- The player has one verb, the click. Every trait's answer is "walk". No resource to manage.
- 80% of the boons change a number. Effects fire in isolation, nothing reacts with anything.
- Bosses are a mod's mob with nothing around them. Normal foes differ only by stats and the mod's AI.
- You cannot see your build, and a run ends with one line of chat. A death does not say why.
- Run 100 differs from run 1 by Pact only. Orbs are keys with a dial on.

## 2. Research: what is actually taken, and from where

Read for this pass: gamedesign.gg's roguelike article; the Risk of Rain 2, Dead Cells and Noita wikis. **Could not be read:** the GDC talk (members only, overview read), the Hannula thesis (403), and the Slay the Spire,
Hades, Gungeon, Gunfire Reborn and Ravenswatch wiki pages (402). What is said about those comes from `proposals/DELVE_ROGUELIKE_RESEARCH.md`, which is written from memory and says so.

| Principle | Source | Where it lands |
|---|---|---|
| A death is fair when the player can name the decision that caused it: visible threat, choice, legible result | gamedesign.gg | every new attack telegraphed; the run summary names what killed you and where |
| Variety multiplies seed x build x synergy; a small interacting pool beats a large inert one | gamedesign.gg | statuses and reactions (section 5) instead of more stat boons |
| Enabling items rescue weak runs; win-more is a rare payoff | gamedesign.gg | commons enable, evolutions pay off; draft guarantees (section 6) |
| Meta is an on-ramp, not an escalator | gamedesign.gg | unlocks and deeds widen; only a few small power perks |
| Each stack has a named curve; exponential needs a hard cap | RoR2 wiki | every proc has a cooldown or cap; damage multiplier soft cap in `Build` |
| Boss cells mix numbers with rule changes, and limit flasks | Dead Cells wiki | flasks as a resource; Pact 7-10 are rule changes, one limits flasks |
| Uncapped doubling reroll costs break; decks with spacing control repetition | Noita wiki | capped reroll cost; no boon offered twice in a row |

## 3. The player's verbs (`Arts.java`, keys in `DelveKeys`)

Bound only inside a delve, rebindable; the HUD names the keys and shows the cooldowns.

- **Dash** (Left Alt): a burst along your movement, brief invulnerability, 5 s, 1 charge. The answer to every telegraph; Step boons and relics hang off it.
- **Art** (Caps Lock): your class's active ability, 10-18 s. Each class has two; the second is earned by a deed (Hades' aspects). Scales from your hits, so bows and swords both work.
- **Flask** (`` ` ``): heals 35% over a second, slows you while you drink. 2 charges, refilled at rests and guardians. Replaces chewing beef as the plan; the resource you ration.

| Class | First art | Second art (deed) |
|---|---|---|
| Warrior | War Cry: knock back and hurt around you, gain a shield | Shield Wall: 1 s of no harm, then a blast for what you stopped |
| Ranger | Volley: a fan of seven arrows | Snare: a ring on the floor that roots what walks in |
| Berserker | Bloodleap: pay 10% health, leap, slam | Rend: a cone of bleeding |
| Duelist | Riposte: the next blow on you is stopped and answered | Phantom Step: behind your target, the next blow crits |
| Pyromancer | Flame Nova: ignite all around | Ember Wake: your dashes leave fire for 12 s |
| Bulwark | Bastion: resistance, foes drawn to you | Anchor: pull foes in, then a shockwave |
| Summoner (new, was "not built") | Call the Pack: three wolves for 30 s | Stone Friend: an iron golem for 20 s |

## 4. Combat

**Foe knacks** (`Director.Variant`), from depth 3, on some foes, shown by name and by particles: **Bomber** (dies into a telegraphed blast), **Mender** (heals foes around it, beam shown), **Anchor** (foes near it take 40% less, link shown), **Caller** (at half health, a horn: foes around it hasten). Which foe to kill first is now a question in most rooms.

**Squads** (`Director.Squad`): a fight has a shape, named when it starts: **Phalanx** (brutes in front, shooters high), **Swarm** (more, cheaper), **Snipers** (shooters and one brute), **Hunters** (skirmishers and flyers), or mixed. Thin tables (Toxic has three foes) feel wider.

**New elite traits:** **Charger** (a line on the floor, then it charges down it), **Nova** (an expanding ring: jump or dash it), **Reflecting** (shimmers for 2 s: hits in that window come back at half), **Hexing** (a ring that stops your dash for 4 s).

**New goals** (`Goal`), all on the door sign:
| Goal | How it plays |
|---|---|
| **Hold** | survive 40-60 s against waves; when the time is up the rest crumble |
| **Ritual** | stand in each of 2-3 circles until charged (progress decays when you leave) while foes press in |
| **Ward** | keep a pylon standing for 45 s; foes that reach it wear it down. If it falls the fight goes on and the room pays nothing, never a lost run |

**Bounties** on some fights, shown on the sign: **Swift** (clear within the time), **Untouched** (no blow taken): a bonus in Fragments and Spoils, never a penalty.

**The stalemate breaker:** a foe not hurt and not near you for 30 s glows; at 60 s it is pulled to the room's floor near you; at 120 s it crumbles. No room can hold you forever.

**Bosses** (`Fight` goal `BOSS`, not the Minotaur's own arena): the mod's boss keeps its AI, and the run adds traits and one **rule**, on the door: **Attended** (adds at 66% and 33%), **Warded** (at each threshold it is untouchable until two wardstones are struck apart), **Scorched** (telegraphed fire across the room), **Relentless** (a trait every phase). Pact 8 gives two rules. A boss pays a cache of its own (section 9).

**Nemesis** (`RoomKind.NEMESIS`, floors 2 and 3, roomy dead ends, sometimes): an optional door, signed plainly, a boss of the orb's tier at reduced strength. Skip it, or take the fight for a relic pick, a gem and a fat bank. The clearest risk-reward in the run.

**The Dread:** after 10 minutes on one floor a hunter elite comes each 2 minutes (warned first). Time is a budget, slow farming is not free. Pact 7 starts it at 5 minutes.

## 5. Builds: procs, statuses, reactions, relics

**Procs** (`Boon.Effect` `t: "proc"`): on `hit crit kill hurt dash art flask room_start room_clear elite_kill` do `burst nova ignite chill shock bleed heal absorb effect frag cdr dash`, conditional on `when`, with chance, cooldown and tag scaling. Data only.

**Statuses and reactions** (`Status.java`): Burning, Chilled, Poisoned (the game's own), **Shock** and **Bleed** (ours, stacking). Two statuses on one foe react, always, once per 2 s per foe, and scale from your hits, never from the foe's health:

| Reaction | Needs | Does |
|---|---|---|
| **Shatter** | Burning + Chilled | consumes both, a burst around it |
| **Overload** | Burning + Shock | a larger blast that throws foes back |
| **Stasis** | Chilled + Shock | roots it for 2 s |
| **Fester** | Poisoned + Bleed | the poison spreads to foes around it |
| **Rupture** | a mark bursts on a bleeding foe | the bleed is paid out at once |

That is the discovery engine: a fire weapon, a frost relic and a dash that chills can make a build nobody listed. Found reactions go in the codex.

**Relics** (`relics.json`, 54): unique, one each, a slot cap (3, +1 per floor, +1 from the Collector's Oath). Most change a rule and carry a cost. Taken from elite drops (a quarter), Relic rooms, vaults, shops, Nemeses, events. Full slots: choose one to drop.
**Evolutions:** a relic with `evolve` becomes a stronger one when you hold enough of its tag ("Ember Censer" with 4 fire becomes "Inferno Censer"). The recipe shows as ??? until found.

**Curios** (`curios.json`): the pack's Artifacts and Odd Accessories, picked by hand for what works without their own levelling (the Relics-mod family needs research and Blood Magic and is left out). Worn in their slots, tagged for synergies. The third card of a gear pick.

**The Forge** (`RoomKind.FORGE`): on the weapon in hand: **Reform** (reroll affixes, cost rises), **Temper** (a rarity step), **Salvage** (scrap it for Fragments); **Awaken** one relic (it counts twice).

**The Build screen** (`\`): everything you hold, tag counts, statuses you can apply, reactions you have found. **The Run Summary**: the end of every run, what you earned and, on a loss, what killed you.

**Draft rules** (`Build.draft`): three different families where it can; never the offer you just saw; capped reroll price; from the second floor a card of a family you hold is guaranteed, so a build can be pursued (the on-ramp for bad luck).

## 6. Orbs (`Facet.java`)

An orb now has three layers:
1. **Tier:** where it was found and what it pays (unchanged).
2. **Pact:** the difficulty you choose (unchanged, now to 10).
3. **Facet** (new): a third of found orbs carry one, stated on the tooltip. It changes the run:

| Facet | The run |
|---|---|
| Warlike | one more elite a floor; spoils +20% |
| Mercantile | a shop and a forge every floor; Fragments +25%; rare boon rooms become plain |
| Reliquary | starts with a relic pick; relic rooms likelier; no shrine |
| Hallowed | one more rest, one more flask; spoils -25% |
| Haunted | a Nemesis door on floors 2 and 3 for sure |
| Dust-veined / Deep-veined / Sigil-marked | changes what the payout is: dust x2, material x1.4 with no dust, or sigil rolls x3 |
| Keyed | rare: opens one named room set, so its boss can be sought |

**Attuning:** an orb and 8 gem dust at an anvil rolls a new facet: dust becomes a way to aim. An orb with a Pact or a facet always opens a delve (you asked for one); a plain orb stays a mystery. Clearing at Pact 3+ may give an orb back (10% + 5% per Pact above 3): a strong player's loop can feed itself, never a weak one's.

## 7. Permanent progression

- **Paths:** the unlock tree, with Insight, Fortune, Vigor, Arsenal, Legend, Class as before, and new unlocks: Relic Lore, Deep Pockets (flask), Ember Reserve, Oaths.
- **Oaths** (`oaths.json`, one per run, chosen at the entrance, each a trade): **Steel** (+20% damage, shops sell no heal), **Collector** (+1 relic slot, drafts offer two), **Pathfinder** (Fragments +30%, Nemesis signs show the boss, -10% health), **Ash** (no flasks; kills heal 2), **Tempest** (dash cooldown halved, art cooldown +50%). These are the specialisations: different games, not five versions of more damage.
- **Deeds** (`deeds.json`, 32): objectives with rewards: "Clear as the Bulwark" opens its second art; "Evolve a relic" opens a relic pool; "Slay a Nemesis at Pact 3"... Shown on the Remembrance screen with progress. Always something to work toward.
- **Pacts to 10:** 7 **Hunted** (the Dread at 5 minutes), 8 **Crowned** (bosses carry two rules), 9 **Parched** (flasks refill only at guardians), 10 **Last Light** (guardians gain a trait, a Nemesis on every floor from 2). Spoils x2.5 at Pact 10 (and Pact 6 now pays: it did not).

## 8. The loop, stage by stage

| Stage | The decision |
|---|---|
| Orb in hand | which tier, which facet, which Pact, attune or not |
| Entrance | class, art, oath; spend Echoes |
| Doors | signs show the kind, goal, reward, mutator, bounty; which rooms past the quota |
| Fights | who first (knacks, traits), when to dash, art, flask |
| Rewards | three different cards; skip for Fragments; keep or swap a relic |
| Quiet rooms | shop, forge, event, altar, rest: what to spend on |
| Guardian | ways down, or Wake with the bank |
| Nemesis | a boss now for a relic, or not |
| Boss | read its rule, then the cache |
| Home | materials into gear, deeds and unlocks, a higher Pact, the next orb |

## 9. Rewards

`rewards.json` is now categories: `material`, `dust`, `sigil`, each entry with an ordered item list (the first installed wins), so the planned Artifact, Heirloom and Esoteric materials take over the day their jars go in, with no code change. `minPact` gates high-difficulty items.

| Source | Pays |
|---|---|
| The bank (Spoils) | material, dust, sigils, by tier, x Pact, x Unquiet, x facet |
| **Gems** (new) | one per 30 paid points, an Apotheosis gem at the tier's rarity: socket progression in the overworld |
| **Boss cache** (new) | one more gem a step up, plus the tier's sigils |
| **Nemesis** | banks 12 points, a gem |
| **Bounties** | banks 1-2 points |
| **Orb back** | section 6 |

Values remain the owner's to tune: `rewards.json` is still marked as such, and no Artifact, Heirloom or Esoteric material exists in the pack until those mods are added.

## 10. Balance rules

- Every proc has a cooldown or a per-blow gate; bursts never set off bursts.
- Player damage multipliers from conditions are soft capped (beyond x4 they count for a third).
- Share-of-health bursts cap at 60 + 10 per depth of damage, so they cut through crowds, not bosses.
- Every relic or legendary with a big upside has a stated cost or condition. Numbers are in JSON.
- Tests: `RelicContentTest` (data well formed, every tag has an enabler and a payoff, every evolution reachable), `DraftFairnessTest`, `EconomySimTest` (Monte Carlo over `Plan` and `Spoils`: payout by route and Pact, Echoes to finish the tree, a Wake never beats a clear), `DeedsTest`, `FacetTest`.

## 11. Boundaries

| Thing | Lives |
|---|---|
| Boons, relics, curios, curses, Fragments, run gear, flasks, cooldowns, statuses | the run; the Journal strips and restores the player |
| Echoes, unlocks, deeds, Pact, codex, oaths, arts | Remembrance: dungeon only, never overworld power |
| Materials, dust, sigils, gems, orb back | the overworld: the payout, only on a clear or a Wake |

## 12. Not built, and why

- **Engineer**: needs its own mechanics; Summoner proved the pattern but turrets do not exist yet.
- **Weekly seed**: the owner set it aside.
- **Party runs**: decided solo first; `Delve` remains per player.
- **Secret rooms behind cracked walls:** need a marker in every template; the Nemesis door covers the "hidden danger" need for now.
- **Route map screen:** door signs and pedestals carry the information.

## Dev

`/groid memory delve art|dash|flask|build|relic <id>|facet <id>|deed`, plus the older `next|skip|state|grant|echoes|pact`. `-Pautoshot=delveverbs` exercises the verbs, a reaction, the new goals and the summary, frames `run/screenshots/verbs_*.png`.
