# Delve roguelike: design proposal (3 Nov 2026)

Status: proposal, nothing of it is built. Part 1 (room editing and saving) is built and verified (`docs/DELVE_ROOMS.md`, "Editing rooms in game").
Research behind it: `DELVE_ROGUELIKE_RESEARCH.md`. Code facts below come from reading `memory/` and `memory/delve/` (file names in brackets).

Each mechanic is marked **E** essential, **H** high value, **O** optional/later.

## 1. The Delve today

- **Not reachable.** `MemoryRealm.enter` rolls only a Labyrinth or a Trial; a delve starts only from `/groid memory enter ... delve` and the dev shots. The proposal doc already says orbs rolling a delve, merchant, forge, relics, classes and real rewards are "not built".
- **Flow.** Orb, one of eight themes at random, three floors of 7-11 spatial rooms joined by jigsaw doors (`Layout`, `Floor`), free roaming, rooms bar their doors until cleared, floor ends when *every* fight room is cleared, then a guardian, then three "way down" pedestals; floor 3 ends in the boss. 35 minute limit.
- **Rewards in a run.** Fragments (1 per kill, more for elites, spent on boon rerolls and Meditate), 17 boons in six families with four rarities and stack caps, 4 curses, picked by standing on pedestals. Door signs already show the room's reward before you enter.
- **Reward at the end.** Flat Apotheosis materials and gem dust by orb tier, the same whatever you did (`rewards.json`, marked dummy values).
- **Between runs.** Nothing persists. **Multiplayer:** none, a run is keyed to one player and one death ends it. **UI:** none: action bar text, floating text and pedestals.
- **Why it is bland:** no pull to enter; one fixed starting kit; boons are mostly stat tweaks and never combine; every fight is "kill the waves"; quiet rooms are one shrine and one rest; you always clear everything, so no room choice matters; the end reward ignores everything you did.

## 2. What we keep and what changes

Keep: the room library and its authoring and editing tools, spatial floors with door signs, `Director` threat budgets, `RoomEvents` hazards, `Build` boon effects as data, `Journal` (the player's own gear is stripped and restored, so nothing outside can enter a run: this is the anti-exploit foundation), `MinotaurBout`.
Change: how a run is chosen and entered, what a floor asks of you, what rooms contain, what you can buy and build, and what you earn.

## 3. The loop (E)

1. **Choose a dungeon** on a screen (theme, three line description, risk, what it drops), pick a **Heat** (difficulty dial, 0 to 5) and a **loadout** (starting weapon and a passive).
2. **Floor:** a floor has more rooms than you can afford. The door signs show kind and reward tier. The guardian gate opens after a **quota** (about 60% of fight rooms plus the miniboss), not all of them. The rest is optional: that is the route choice.
3. **Rooms** pay out in **picks** (three cards, always skippable for Fragments): boon, relic or gear. Quiet rooms are a shop, forge, event, rest, gambler and secret rooms (see 5).
4. **Build**: boons (schools), relics (stack), gear (Apotheosis).
5. **Floor boss/guardian**, then **three ways down**, as now, each a stated trade.
6. **Final boss**, then a **payout** that depends on theme, floors, Heat, the build and how you played, plus Codex progress.
7. **Between runs:** unlock new things to find (not raw power), push Heat, chase leaderboard times (existing `board`).

## 4. Dungeon progression (E/H)

| Mechanic | What and why | Inspired by | Needs |
|---|---|---|---|
| Orbs roll a delve (E) | Use an orb, pick Labyrinth/Trial/Delve (screen). The entry rule is the single biggest gap. | n/a | `MemoryRealm.enter`, a packet and the select screen |
| Quota floors (E) | Skipping rooms is a real choice; time (35 min) and health are the budget. | Slay the Spire, Dead Cells | `Plan`/`Delve.checkFloor`: count cleared vs quota |
| Reward icons on doors (E) | Already there: add rarity tint and a "?" for unknown (an event or a secret). | Hades | `D:signs` |
| Branching exits (H) | Floors 1 and 2 end in three pedestals today; make each a different next floor (a theme variant, a mutator, a merchant-heavy floor), shown on the map screen. | Dead Cells, StS | `Plan.routes` |
| Floor clock (H) | After a few minutes in a floor, "Dread" rises: elites escort fights, a hunter spawns. Stops slow farming. | Risk of Rain 2 | `Director` input |
| Rush door (O) | A door that closes after N seconds unless the room is clear: more Fragments. | Dead Cells | `Floor.lock` timer |
| Secrets (H) | A cracked-stone wall in some rooms hides a small vault; found by hitting it (any weapon) after reading a hint; holds a relic or a deal. | Isaac | a `secret` marker in room templates, a break handler |

Room kinds to add (E unless marked): **Shop** (merchant), **Forge** (Apotheosis, below), **Event** (2 to 3 choices, a price, hidden risk; H), **Gambler** (O), **Challenge** (an objective room: survive a timer, defend a brazier, no-hit, kill the caster; H: this fixes "every fight is kill the waves" cheaply with `RoomEvents`).

## 5. Rewards, gear and builds

**Gear (E).** In a run you carry a *run kit*: weapons and armour that exist only inside the run (the Journal already guarantees they leave with you at the end). Found gear is made with Apotheosis: `LootController.createLootItem(stack, rarity, random)` gives an affixed item at a chosen rarity (installed: 7.3.5-groid5, six rarities common to ancient, about 100 affixes, 27 gem types and sockets, reforging and salvaging tables). Rarity is set by source: floor 1 drops up to rare, floor 2 up to epic, elites and the guardian one step higher, mythic only from the final boss and a legendary event. A chest is never "another iron sword": every chest roll is either gear, a gem, or a relic.

**Boons become schools (E).** Group the 17 boons into the six existing families and add tags and *synergy rules* (H): two Spark boons unlock a third effect; duo boons need two schools (Hades). Increase the pool to about 40 and make most boons change behaviour, not a number.

**Relics (E).** About 40 small stackable items (Risk of Rain 2): "every fifth hit ignites", "kills heal 1 per stack", "+5% crit per relic held". They stack, so a plain one becomes a build. Source: picks, shop, secrets, events.

**Forge conversion (H).** At a Forge, three relics of one tier become one of the next (RoR2 printer), shown with its requirements first (Vampire Survivors recipes).

**Build identity.** Three levers a player can lean on: school (boons), relic tags, and the gear's affixes. No single best combination: each school has a counter pressure (Guard slows you, Edge costs health, Spark overheats: stated in data).

**Apotheosis integration (E).** Three uses, all server-side and run-local:
1. **Gear from sources above**, rarity capped by source (balance, section 8).
2. **The Forge**: *Reform* (reroll affixes at the same rarity, cost rises each time: 20, 30, 45), *Temper* (raise rarity one step once per item, expensive, a chance to fail that costs the item's last affix, never destroys the item), *Socket* (add one socket) and *Set gem* (a socket plus a gem from your pack). It reuses Apotheosis's affix and gem data and the same recipes' logic, paid in Fragments, not Apotheosis materials: Apotheosis materials stay the *end payout*, so nothing leaks out.
3. **Salvage**: scrap gear at the Forge for Fragments or a gem dust to spend there.
Open point to verify when building: how to drive reforging and sockets from code in 7.3.5 (`ReforgingMenu`, `SocketHelper`, `GemItem.setGem` exist); if the menu cannot be driven, we use our own screen that calls `LootController` and the affix helpers.

## 6. Merchants and economy

**Currency:** one, Fragments (exists). **Sources:** kills (1), elites (6), room clears (about 8 to 15), treasure, selling/salvaging, events, skipping a pick (+5 and a bonus when Heat is up). **Sinks:** shop, reroll, forge, heal, bargains. **Interest (H):** at the start of each room, +1 per 10 held, capped at +3: a nudge to save, not a strategy (Balatro).

**Target flow:** a full run earns about 600 to 900; a floor-1 shop sells things for 25 to 150, so about half a run's money buys one big piece or three small ones.

| Item | Price (Heat 0) | Notes |
|---|---|---|
| Common boon/relic | 25 to 35 | |
| Rare | 60 to 80 | |
| Epic gear/relic | 120 to 160 | |
| Legendary (shop only floor 3) | 250+ | one per shop at most |
| Heal 40% | 30 | one per shop |
| Reroll shop | 8 +6 each | per merchant |
| Forge reform/temper/socket | 20+, 120, 80 | rising |
Prices rise 8% per Heat level; stock is limited (one of each), so choices are real.

**Merchants (keep three):**
- **Armoury** (E): weapons and armour via Apotheosis, four slots, a stat comparison with what you wear.
- **Relic dealer** (E): relics, boons, a reroll, and *one* hidden slot ("sold unseen", cheaper).
- **Mystic** (H): deals priced in max health or a curse (Isaac), or unknown-quality items.
The Blacksmith is the Forge room (above), not a merchant. A "general" merchant adds nothing a heal and a consumable slot do not.

## 7. UI (E)

A shared kit built from the leaderboard's look (`board/client/ProjectorScreen`, `ForgeFx`: a 480 by 270 virtual canvas scaled to the window, soot/plate/seam panels, ember for highlights and focus, steel for info, the hot-tab and anvil-drop motion). Put it in `memory/client/ui/`: `Panel`, `Button`, `Card` (item or boon with rarity border), `Pill` (Fragments), `Tooltip`, `Confirm`, `RarityColors`. Every screen is server-authoritative: the client sends a choice id, the server validates (`CineNetwork` packets).

| Screen | Content |
|---|---|
| Dungeon select | themes, description, risk, drops, Heat slider, loadout, unlock state |
| Route map | the floor's exits and the next three pedestals; icons and tint; nothing revealed past the door |
| Draft | three cards (boon, relic or gear), reroll, skip, a build summary on the side |
| Shop | stock grid, prices, your Fragments, compare against equipped, reroll |
| Forge | pick an item; list of operations with exact cost and outcome ranges, then confirm |
| Event | text, two or three options with the price visible |
| Run summary | floors, time, kills, build, Fragments, payout, Codex progress |
| Codex/unlocks | what you have found, what unlocks next |
Small interactions (a chest, a heal) stay in the world with a prompt, not a screen. A compact HUD adds the boon/relic bar and the floor quota.

## 8. Meta progression and replay (H)

Widen, do not power up: **Codex** (everything found is listed; milestones unlock new relics, rooms, merchants and loadouts), **Heat** 0 to 5 (opt-in modifiers: fewer Fragments, elites in more rooms, mutators, a stricter clock; payout up), **loadouts** (four to six starting weapons with a passive), **Keepsake** (one small start bonus from those unlocked, capped to a minor effect), **challenge runs** (O): a fixed seed or a rule set, ranked on the board. Variety without new rooms: theme x mutator x boss pool x Heat. Sticking point to decide: whether a run's best piece of gear may leave the dungeon (section 10).

## 9. Multiplayer (H, after solo works)

The run is keyed to one player today (`Run.player`, `ACTIVE` by UUID), so this is a refactor: a **Party** run object (2 to 4), invited at the Orb. Decisions:
- Wallets and drafts are **per player** (no theft or arguments); shop stock is **shared** (first buyer wins), so a shop is a conversation.
- Route choices: **vote**, ties to the party leader; "ready" gate on the guardian door.
- Death: a **downed** state, revive by standing near for 5 seconds; the party has 2 revives a run; all downed ends it.
- Scaling: threat budget x(1 + 0.6 per extra player), boss HP likewise; reward per player unchanged.
- Joining mid-run: not allowed (invite at the start only); leaving counts as abandon for that player.
Solo ships first; the data model is written per player from the start so the party layer is a later pass.

## 10. Balance and exploits

- Gear that enters a run is stripped by `Journal` (already). Run gear is flagged (`DelveItem` tag) and wiped at the end, so nothing is duplicated, dropped for a friend, or kept.
- **Open decision, recommended default:** *one* "Keepsake" Epic-or-lower item may leave with you; mythic never does; the payout materials stay the real prize. Without it the run has no gear hook beyond the payout; with it, there is a farming incentive. Heat and the one-item rule limit it.
- Rarity caps per source and per floor stop a lucky chest giving a mythic on floor 1; the Apothic Attributes caps the pack uses still apply.
- Fragments do not leave the run, cannot be traded, and interest is capped.
- A run's payout multiplier is capped (Heat 5 about x2.2) and tied to the floors cleared and the boss, not to time alone.
- `MemoryData.reward`'s "boss missing counts as a win" and "an exception ends the run as a loss" both pay or punish wrongly today: fix in Phase 1.

## 11. Technical plan

| Area | Change |
|---|---|
| Entry | `MemoryRealm.enter` picks Delve; the select screen; orb config chance |
| State | `Delve` gets a `RunState` (per player: build, relics, wallet, heat, loadout, quota); persisted to the Journal dir so a crash resumes |
| Plan | `quota`, new kinds (`SHOP`, `FORGE`, `EVENT`, `CHALLENGE`, `SECRET`), reward rarity tint, `routes` as exits |
| Content | `relics.json`, expand `boons.json`, `events.json`, `loadouts.json`, `merchants.json`, `prices.json` (all data, like `boons.json`) |
| Gear | `RunGear` (wraps `LootController`), rarity caps table, `DelveItem` tag and wipe |
| Forge | `Forge` operations over Apotheosis helpers, validated costs |
| UI | `memory/client/ui` kit, screens, packets in `CineNetwork`, a HUD overlay |
| Meta | a small `Codex` saved per player (world data), the board feed for runs |
| MP | later: `Party`, votes, downed state |
| Tests | the dev client gets a `delvecycle` autoshot that plays a floor and logs economy, plus golden tests for prices and rarity caps |

## 12. Phases

| # | Phase | Contents | Mark |
|---|---|---|---|
| 0 | Room editing | done and verified | E |
| 1 | Make it a game | orbs roll a delve; quota floors; fix win/loss bugs; per-source payout; loadout pick (4 kits); run summary line | E |
| 2 | Rewards | pick cards with skip; rarity on door signs; Apotheosis gear drops by source; relic data and 20 relics; boon schools and 10 new boons | E |
| 3 | Economy | Shop room with Armoury and Relic dealer; reroll; interest; prices | E |
| 4 | Forge | Reform, Temper, Socket on Apotheosis; salvage | E |
| 5 | UI | kit plus dungeon select, draft, shop, forge, summary, HUD | E (runs alongside 2 to 4 as screens are needed) |
| 6 | Variety | Event, Challenge, Secret rooms; branching exits; floor clock; Mystic | H |
| 7 | Meta | Codex, Heat, Keepsake, board feed | H |
| 8 | Party | multiplayer | H |
| 9 | Later | rush doors, gambler, challenge seeds, boss intros per theme | O |

## 13. Questions for you

1. **Keepsake**: may one Epic-or-lower piece of run gear leave the dungeon (recommended), or is payout materials only the reward?
2. **Entry**: should orbs roll a Delve like the Labyrinth and Trial, or should Delve have its own orb or altar with the dungeon-select screen?
3. **Order**: after Phase 1, UI-first (cards and shop as screens from the start) or mechanics-first with the existing pedestals and chat, then the UI?
4. **Multiplayer** soon (design the data per party now) or solo first and the party later?
