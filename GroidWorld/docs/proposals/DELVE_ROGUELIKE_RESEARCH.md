# Delve roguelike: research notes (3 Nov 2026)

What the best roguelikes do and why it works, written from the games' published mechanics and their designers' talks (no web lookups were made for
this note: figures are from memory and are marked "about"). Each entry: what it is, why it is fun, the decision it creates, what it does for
replay, how it translates to Minecraft, and how it meets the Delve we have. The design that follows from it is in `DELVE_ROGUELIKE_DESIGN.md`.

## Hades

| | |
|---|---|
| What | Each chamber's exit door shows its reward (a boon, gold, health, an armour upgrade) before you pick it. Boons come from a god, three offered, with rarity; duo boons need two gods; the Mirror and Keepsakes carry small permanent edges between runs. |
| Why it works | You choose with information, and you are chasing something visible. The god you commit to shapes the run's identity within three rooms. Rarity upgrades (Pom of Power) make a good boon better rather than adding noise. |
| Decision | "Take the boon I need now, or the gold that buys the better one later?" Which god to lean on. Whether to spend a rare upgrade on the boon I have or save it. |
| Replay | Weapons have four aspects each, boons conflict and combine, and the story gives a reason to die and return. |
| Minecraft | Door signs showing the next room's reward icon; boon choice as a three-card pick; "god" = a school of boons (Ember, Verdigris, Hush...) that tags and combines. |
| Delve today | We already have `Boon` and curses and a room kind per door. Missing: the reward preview, rarity, the combos, and the choice being a screen rather than a command. |

## Dead Cells

| | |
|---|---|
| What | Weapons and skills drop with colour (stat scrolls) and a rarity tier; mutations pick up synergies; branching biome exits (two or three each); cursed chests trade a curse for loot; timed doors reward speed. |
| Why | Gear changes the way you play every few minutes, not only the numbers. Timed doors and cursed chests are opt-in risk with a clear price. |
| Decision | Which of two exits (harder path, better loot). Take the cursed chest at low health? Spend scrolls on brutality, tactics or survival. |
| Replay | A huge weapon pool, so every run has a different weapon in the first minute; route choice changes which biomes you see. |
| Minecraft | Floor exits that branch; chests with a visible curse; a "rush door" that closes if the room is not cleared in time. |
| Delve today | Floors are a line of rooms with doors. Branching and opt-in risk are the gap. |

## Risk of Rain 2

| | |
|---|---|
| What | Simple stackable items (a chance to ignite, +attack speed, an extra jump), white/green/red/yellow rarity, 3-for-1 printers, scrappers, chance-based shrines, and a clock that makes the monsters tougher the longer you take. |
| Why | Stacking turns an ordinary item into a build: ten of a "5% chance" item is a different game. Every pickup is a small win, and the difficulty clock makes hoarding time costly. |
| Decision | Print three whites into a green? Scrap to reroll? Open the shrine and gamble? Keep what I have or chase a dream item? |
| Replay | About 200 items whose rules interact with each other, plus a clock-driven difficulty that rewards confidence. |
| Minecraft | A pool of small relics (about 40) with `stacks` and tags, a "forge" room that converts three relics into one better, a difficulty clock per floor. |
| Delve today | Boons are one-of picks. No stacking, no conversion, no clock. |

## Slay the Spire

| | |
|---|---|
| What | A map of branching paths with visible room types (fight, elite, rest, shop, event, treasure), three-card reward picks with skip, relics, and events that offer a bargain. |
| Why | Route planning is a real puzzle because the map is shown. Skipping a card is a real option, so a deck stays focused. Events are short stories with a price. |
| Decision | Elite for a relic at 60% health? Rest or smith? Take a card or keep the deck lean? |
| Replay | Ascension levels (opt-in difficulty modifiers) and several characters. |
| Minecraft | A floor map screen with node icons; reward picks with a "skip for gold" button; text events at an NPC with 2 or 3 options. |
| Delve today | We do not show the floor ahead. Rooms are picked by the layout builder, not by the player. |

## The Binding of Isaac

| | |
|---|---|
| What | Hundreds of passive items that change what tears do; secret rooms found by blowing up walls; devil and angel deals priced in health; item synergies nobody designed one by one. |
| Why | Discovery: the player learns a combination and tells others. Secrets reward attention. Health-priced deals make resources feel scarce. |
| Decision | Trade max health for a strong item, or stay safe. Bomb the suspicious wall or keep the bomb. |
| Replay | Combinatorial item rules plus unlockables that widen the pool. |
| Minecraft | Cracked walls, a pickaxe-free "loose stone" the player strikes, a hidden room tied to a Delve key item; deals priced in max health through an attribute modifier. |
| Delve today | `puzzle_vault`, `catacomb_niche` and the strongroom are secret-ish; nothing hides them. |

## Balatro

| | |
|---|---|
| What | A shop between rounds with jokers, packs and vouchers; interest on saved money; rerolls with rising cost; jokers whose order and combination multiply. |
| Why | An economy that punishes both hoarding (nothing bought) and spending everything (no interest). Rerolls turn a bad shop into a decision. |
| Decision | Buy the OK joker now, or reroll for the one I need? Keep $5 for interest? |
| Replay | Stakes (opt-in difficulty) and unlocks. |
| Minecraft | One currency (Slag? Coin? see design), a reroll button that costs more each press, interest capped so it stays a nudge. |
| Delve today | No currency at all. |

## Others worth taking from

- **Darkest Dungeon**: a stress track that turns resources (torches) into pressure; the hub (the Hamlet) is where meta progress is spent. Takeaway: a light, visible pressure meter, and a hub for unlocks.
- **Monster Train / Slice and Dice**: a draft with a few strong synergies per clan. Takeaway: pick a "clan" early (our school tags).
- **Enter the Gungeon**: shops, secret rooms and a boss pick per floor; guns as the item class. Takeaway: weapons as the headline reward, ammo-like consumables.
- **Vampire Survivors / Brotato**: evolution recipes (two items make a third). Takeaway: forge recipes with visible requirements.
- **Spelunky**: the shopkeeper you can rob at a price. Takeaway: a merchant you can wrong, with a consequence.
- **FTL**: events with 2 to 3 options where one has hidden risk. Takeaway: events with partial information.
- **Roguelite metaprogression (Hades, Rogue Legacy, Dead Cells)**: permanent unlocks that add choices rather than raw power. Takeaway: unlock new things to find, not bigger numbers.

## What these share (the principles the design uses)

1. **Information before choice.** The player sees the kind and rough value of what is behind a door.
2. **A build is a few ideas, not many stats.** Tags and stacks, with combinations that are rewarded and not forced.
3. **Opt-in risk with a visible price.** Elites, curses, deals, rush doors.
4. **A scarce currency with a leak.** Gold is useful until the run ends; interest or a cap prevents hoarding.
5. **A real skip.** Declining a reward is always allowed and pays a little.
6. **Short events with a story.** Two or three choices, a price, and a surprise.
7. **Meta progress widens the pool.** New relics, rooms, merchants and modes, not +10% damage.
8. **Difficulty is a dial the player can turn up.** Ascension-style modifiers for those who want it.
