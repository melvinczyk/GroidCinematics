# The Memory Duel

A memory boss is fought one on one, in the player's own gear, and the fight is the same every time: the boss does not scale and the player's stats are capped.
It is its own mechanic, apart from the Delve (the roguelike, which keeps its Kit, run gear and depth scaling). Decided 2026-11-13.

## Where

A memory boss: the orb memory that opens a boss room (`MemoryRealm.Kind.TRIAL`, `trials.json`). Not the Delve, not the Labyrinth.

## The player: their own body

Nothing is taken off: inventory, armour, curios, skill tree, effects and movement stay theirs. The journal records only where they stood and the orb (`Journal.save(..., own)`),
and a restore puts nothing back, so what they spend in the fight stays spent and nothing is doubled. Win, loss, leaving or a crash: they come back where they stood, in what they
have on; a death in the memory is not a death (nothing dropped), the orb is lost.

## The boss: fixed

At the start of the duel every modifier on the boss's max health, attack damage, armor and toughness comes off, and Auto Leveling's level tag with it: no Auto Leveling or
Unquiet buff. Then:

- **Named in the file** (`bosses`): its health, damage, armor and toughness become exactly those numbers. This is the hand-tuned path: tune each boss against a player
  sitting at the ceiling.
- **Not named**: its own base numbers times its `trials.json` health/damage. Still the same fight every time.

## The player: capped

The player's own stats are clamped to `player_ceiling` while the duel lasts: a stat above its ceiling is brought down to it exactly (a MULTIPLY_TOTAL modifier applied last,
`DuelMath.clamp`), one below it is left alone. Re-applied twice a second, so changing gear mid-fight does not get past it. A ceiling of 0 takes all of that stat (overheal,
ghost health, current-health damage). The clamp is transient: it comes off when the duel ends, the run ends, or the player leaves the realm, and is never saved.

**Backstop:** what attributes miss (affix procs, armor powers, on-hit effects) is caught by the boss-side caps: at most `boss_max_per_hit` health per blow and
`boss_max_per_second` per second, through the same `setHealth` mixin as `docs/DAMAGE_CAPS.md`, regardless of that file's master switch.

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
| `bosses` | entity id -> `{health, damage, armor, toughness}`; a field left out keeps base x table. |

Default ceiling: 60 max health, 24 armor, 12 toughness, 24 attack damage, crit 50% / x2.0, life steal 10%, armor and protection pierce 10, shred 25%, dodge 25%,
fire and cold damage 4, no overheal, ghost health or current-health damage. These are starting values: tune them and each boss in play.

Code: `memory/Duel.java` (rules, boss fix, clamp, summons), `memory/DuelMath.java` (unit tested), `MemoryRealm.enter` and `Journal` (own gear),
`core/caps/DamageCaps` (backstop). In game: `./gradlew runClient -Pautoshot=duel` (own gear in, the cap, the fixed boss, the backstop, the win, nothing doubled).
