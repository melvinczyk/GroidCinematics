# The Memory Duel

A memory boss is fought one on one, and the fight is the same every time: the boss does not scale and the player is capped. Decided 2026-11-13.

## Where

- **The orb trial** (a memory that opens a boss room): always a duel.
- **The Delve's last boss** (the BOSS room of the last floor): a duel. Floor bosses before it, guardians, minibosses and elites keep the Delve's scaling.
  Asterion's Minotaur (its own catacomb arena) is not a duel yet.

## The boss: fixed

At the start of the duel every modifier on the boss's max health, attack damage, armor and toughness comes off, and Auto Leveling's level tag with it: no Auto Leveling,
depth, rating, Pact, Unquiet or trait buffs. Then:

- **Named in the file** (`bosses`): its health, damage, armor and toughness become exactly those numbers. This is the hand-tuned path: tune each boss against a player
  sitting at the ceiling.
- **Not named**: its own base numbers times its table's multipliers (`trials.json` health/damage, or the Delve variant's health/damage/armor in `encounters.json`).
  Still the same fight every time.

A Delve boss's kit fights at `kit_depth` (moves, timings and kit damage that follow depth), gets no traits, and calls no adds. The boss's own mod may still summon what its
fight summons.

## The player: capped

The player's own stats are clamped to `player_ceiling` while the duel lasts: a stat above its ceiling is brought down to it exactly (a MULTIPLY_TOTAL modifier applied last,
`DuelMath.clamp`), one below it is left alone. Re-applied twice a second, so changing gear mid-fight does not get past it. A ceiling of 0 takes all of that stat (overheal,
ghost health, current-health damage). The clamp is transient: it comes off when the duel ends, the run ends, or the player leaves the realm, and is never saved.

**Backstop:** what attributes miss (affix procs, armor powers, on-hit effects) is caught by the boss-side caps: at most `boss_max_per_hit` health per blow and
`boss_max_per_second` per second, through the same `setHealth` mixin as `docs/DAMAGE_CAPS.md`, regardless of that file's master switch.

Note: a memory run still sets the player's own gear aside for the memory's Kit (`MemoryRealm`, `Journal`); the ceiling clamps whatever they carry in the duel (Kit, Delve gear,
boons).

## Nobody else

- **Other players:** every run has its own plot; a duel is never shared.
- **Pets and summons:** anything the player owns (`OwnableEntity`) within 96 blocks is sent off when the duel begins, and nothing they own may join the realm while it lasts.
  Mod summons that do not report an owner that way are not caught.
- **The Wisp:** never in the memory realm (`Wisps`).
- **Consumables:** allowed.

## The file

`config/groidcinematics-duel.json`, written with the defaults the first time, read at the start of every duel (an edit holds from the next duel).

| Key | Meaning |
|---|---|
| `player_ceiling` | attribute id -> the most the player has of it. Leave one out to leave it alone. |
| `boss_max_per_hit` | the most health the boss loses to one blow (0: no limit). Default 40. |
| `boss_max_per_second` | the most it loses in one second (0: no limit). Default 80. |
| `kit_depth` | the depth a Delve boss's kit fights at. Default 12. |
| `bosses` | entity id -> `{health, damage, armor, toughness}`; a field left out keeps base x table. |

Default ceiling: 60 max health, 24 armor, 12 toughness, 24 attack damage, crit 50% / x2.0, life steal 10%, armor and protection pierce 10, shred 25%, dodge 25%,
fire and cold damage 4, no overheal, ghost health or current-health damage. These are starting values: tune them and each boss in play.

Code: `memory/Duel.java` (rules, boss fix, clamp, summons), `memory/DuelMath.java` (unit tested), `MemoryRealm.enter` (trial), `Delve.bossIn` (last boss),
`core/caps/DamageCaps` (backstop).
