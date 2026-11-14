# Far Pressure: making the far lands dangerous, fair and worth the trip

Draft, 2026-11-14. Design only; nothing here is built. Companions: `POST_AZAZEL.md` (tiers, orbs, the trip), `BEAST_ECOLOGY.md` (dens, calamities, cracks),
`../delve/MEMORY_HALL.md` (the Duel clamp this reuses), `../DAMAGE_CAPS.md`.

## 0. The problem, from the pack's own files

- Players do thousands of damage, so ordinary mobs die to a touch and nothing outside a boss fight feels dangerous. Death is cheap (totems), so even bosses only threaten by "you might lose a minute".
- **Far mobs only get bigger numbers.** `Auto Leveling`: 0.02375 levels per block (about level 594 at 25,000, 712 at 30,000), each level +8.5% health, +2.5% damage, +7% armor.
  A zombie at 25k has about 50x health, 15x damage, 40x armor and *no new behavior*: it is a sponge that hits harder, never a different fight.
- **Player power only goes up.** Ancient is 6 stats / 4 abilities / 5 sockets; the planned Artifact, Heirloom and Esoteric rungs add "more of everything" (a socket per rung, up to 8), Fabled sits on top,
  the skill tree is 200 points. Nothing in the pack lowers the ceiling, and bosses survive only because `damage_caps` clamps *them*.
- **Armor and pierce are the real fight.** Armor formula `a / (a + armor * (1 + toughness / 400))` with the hit's a-value capped at 750: tier-5 bosses sit near 18,000 armor with 82 toughness,
  so what matters is pierce and shred stacking, not skill.
- We already solved this once, for bosses: the **Memory Duel** clamps the player to a `player_ceiling`, fixes the boss, and the fight is about mechanics (`MEMORY_HALL.md`).
  The far lands are the one place with neither a ceiling nor mechanics.

Rule of the design: **never fix a fight with health.** A 100,000-health zombie that takes two minutes is rejected. Danger comes from what a foe *does*, and from what failing *costs*.

## 1. What the far lands are for (the purpose)

Today the only reason to go past 25,000 is the orb (it opens Memories). That is a delivery trip, not a place. The far lands need their own answer to "why go, why stay, why fight":

**Thesis: the far lands are the one place in the pack where gear does not decide the outcome and where the world still acts on you.** The Memory Realm is authored, instanced and safe to retry;
the Delve is a run. The far lands are the *open* test: the same capped band as the memories, but unscripted, with your haul at risk. You go for what only it holds, and you come back by skill.

Reasons to go (each must be something nothing else offers):

1. **The orb** (decided). The key to Memories, so to Artifact, Heirloom and Esoteric. Keep it, but a trip should yield more than one thing, so the orb is not the whole point.
2. **Beast parts that bias reforging** (proposed). Reforging is a reroll; a part from a beast pushes the next reroll toward that beast's affix family (a lightning beast toward lightning and speed, a burrower toward
   armor-break). Hunting becomes *build crafting*: you go for the Zinogre because your build wants it. This answers "why hunt a beast" without making dens loot rooms (owner, 2026-11-14: the fight is the reward;
   a part is the proof of the kill, not treasure). Open: does the owner accept parts at all, or keep the kill itself as the only reward (trophy, ledger, website)?
3. **Contracts** (the pack has Bountiful): a board names a beast or a ring and a time; what pays is standing and the right to be asked again, not a bigger number.
4. **Outposts** (proposed). Waystones are blocked far out, so the only anchor is one the players build: a beacon that extends the safe zone and doubles as the extraction point (section 4). Pushing a ring
   outward is a project a server can share.
5. **Being first and being known**: the ledger and website already record kills; first discovery of a den, a calamity felled, a ring crossed. Server-wide, visible, never a stat.
6. **Things to see**: new structures worth finding (BEAST_ECOLOGY section on structures), weather and hazards that change a trip.

## 2. Far Pressure: the zone rule

Beyond the far border (Overworld 25,000, Nether and End by their own `orbFar*` distances) the **Far Pressure** rule applies to every player inside. It is the Duel clamp, scoped to a place instead of a fight.

**Ramp, no cliff.** From 20,000 to 25,000 the clamp fades in, so there is no line to step over and test. A veil already marks the border (POST_AZAZEL section 4); the ramp is felt before it is seen.

**Two kinds of clamp** (decision 2026-11-14):
- **Hard ceilings on the abuse stats**: lifesteal, regeneration, crit damage, damage reduction, attack speed, armor pierce and shred, dodge, invulnerability gain, and passive damage (thorns, auras, retaliation).
  These are what let a player stand still and win, or ignore a mob's attack, so they are cut to a band that cannot.
- **A soft curve on damage and armor**: past a knee the value grows slowly, so better gear still feels better, but a 5,000-damage build and a 600-damage build land within about 2x of each other.
  A hard cap on damage would make every item above it dead.
- Gear is never changed or removed; the clamp is an effective value, not a rewrite. Leaving the zone ends it at once.

**The mob band.** Far mobs, beasts and calamities are authored for the clamped player: a common foe dies in about 8 to 15 hits and can take roughly a third of your health in two mistakes; a miniboss
(beast-class) 3 to 5 minutes of phases; a calamity a long fight of rounds, never a health bar. No far foe scales its health with distance past the border. Distance adds **rules**, not numbers (section 5).

**Passive damage is what the clamp is for.** A player must move, aim, or trade; stand-still builds lose, and mobs also *adapt*: damage from one source repeated stacks resistance to that source on that foe, and
a mob that takes passive damage twice stops melee-ing and kites or leaves.

## 3. Foes that fight back (behavior, not health)

Every far foe rolls **one or two behaviors** from a pool, so two zombies in a pack are not the same fight (Apotheosis-affix style; the Delve statuses and reactions, `OVERHAUL.md` section 5, are the shared language):

| Behavior | What it does | The answer |
|---|---|---|
| Leaper | closes a gap with a telegraphed leap | sidestep, punish the landing |
| Grabber | holds a player for a few seconds | break free, or a friend hits it |
| Warded | front shield | go round, or break its stance |
| Splitter | divides at half health | kill order |
| Hexer | silences, or stops healing, in an area | leave the zone, or kill it first |
| Blinker | teleports behind | watch the shimmer |
| Bomber | slow area blast | read the ground |
| Berserk | enrages when a packmate dies | mind the order |
| Digger / climber | ignores a hole or a wall | no cheese |
| Anchor | stops pearls and blinks near it | kill it to travel |

- **Stagger.** Each foe has a stance meter; filling it opens a short damage window. Skill (timing, aim, an interrupt) is what gets damage, not a stat.
- **Packs have roles**: flanker, ranged, bruiser, healer; picking the target is the fight.
- **Readability.** Every strong attack is telegraphed (a death is fair when the player can name the decision that caused it); the death screen names what killed you and where.

## 4. Stakes: death and extraction

Death cannot be free, and cannot be a gear wipe. Decided direction (2026-11-14), two parts:

- **Unsecured haul.** What you pick up in the far lands (orbs, parts, drops) is *unsecured* until you extract (reach an outpost beacon or leave the border). On death it drops at your grave and a **Revenant** carries it and
  hunts you; kill it to get it back. Gear stays with you. This makes a trip a decision (how far, how long) and gives the dens and the beacons a job.
- **Totem lockout.** A totem still saves you, but leaves a **Wounded** state (reduced maximum health, no natural healing) and a shared lockout on totems for several minutes. Twenty totems are no longer twenty lives.
- Open and optional: **Breaths**, a fixed number of saves per trip, after which you are pulled home and lose the haul.

## 5. Rings: distance adds rules, not numbers

Concentric rings past the border (25k, 35k, 50k are placeholders). Each adds one rule that changes *how you pack*, so loadout matters more than raw power. Starting ideas, none chosen:
ember rain (fire resistance or shelter), null storms (no healing while one passes), a drowned ring (breathing and swimming gear), thin air (no fliers), a quiet ring (no sound cues, so the telegraphs are visual).
Pacts and curses from the Delve are the same grammar and can be borrowed outright.

## 6. Beasts and calamities in the band

The 19 den beasts, 12 roamers and 20 calamities (BEAST_ECOLOGY) are authored for the clamped player, like the memory bosses: a fixed fight, real moves, no scaling sponge.
Dens exist so there is a place to be hunted from; beasts are hostile to everything and terrorise the land round them (`Temper`). A calamity is a server event rather than a fight you walk into; how it is handled is open.

## 7. Open questions

1. Do beast parts (section 1, reason 2) fit, or is the kill the only reward?
2. How many stats are hard-clamped? The Duel clamps many; the far lands should clamp fewer, or players will feel the Memory Hall everywhere.
3. New roster or the existing leveled mobs? Reusing is cheap but the existing mobs only get behavior if we add it.
4. Does Far Pressure apply to the Nether and End far zones from day one, or Overworld first?
5. Calamities: world event, a den-like lair, or summoned?
6. Extraction: beacon only, or also a consumable (a "Recall") with a channel the Revenant can interrupt?

## 8. Implementation notes (later)

Reuse `memory/Duel` clamp and `DuelMath` for the zone clamp; the `core/caps/DamageCaps` `setHealth` mixin as the backstop; Auto Leveling is switched off past the border by a per-mob override;
a new behavior pool alongside `ecology/Temper`; the Revenant and grave belong in `ecology/` or `boss/`.
