# The settings screen (`/groid config`)

An operator opens it with `/groid` or `/groid config` (permission 2). It lists the settings of `CineConfig` an operator uses and every move's damage, and changes them
**while the game runs**: a switch or a box per setting (Enter, or clicking away, applies), a reset to the default beside it, a search box over every
section, a tooltip with the full description and the default. The server checks the player is an operator, validates the value against the setting's range,
sets it and saves the config file; the screen shows what came of it along the foot. Nothing is cached anywhere (no setting is read into a static), so a change
holds from the next time the game asks. A setting that only takes hold after a restart is marked in yellow and the foot says so (`ConfigSync.RESTART`, or
`needsWorldRestart`; none yet).

## Tabs

Settings are placed by what they do, not by mod or boss: one table, `ConfigSync.PLACES` ("Tab > Group", then the settings in the order shown). Eight tabs, so
the list down the left never scrolls:

| Tab | Holds |
|---|---|
| Cinematics | the master switch, cutscene range, boss barks, every boss cutscene's switch, Helvar's voice |
| Helvar's world | his nights (the Eye, the Fetching, Heralds, the King), host and banners, soul riders, envoys, camps, soul clones |
| World events | the Open Hand (the Calling, caravans and pilgrims, Paimon and the cult), the Hunt, the titans' spawns and size, the wilds |
| Wisp | visits and manner, voice and brain |
| Memory | orbs, and what an orb opens |
| Armor & weapons | damage scaling, then every move of every armor and weapon (see below) |
| Boss fights | damage caps (`docs/DAMAGE_CAPS.md`), fight reworks, fight tracking, boss move strength |
| Server | mob griefing, the death trace |

**What is listed (0.240.0).** Every switch, and of the numbers only the ones an operator reaches for: how often (`...Chance`), how long between
(`...Cooldown...`), how hard (`...Hardness`, `...Strength`, sizes) and a few thresholds. The other 77 (multipliers, seconds, ranges, scales, lists) are tuning:
they are still in `config/groidcinematics-common.toml` and read live, but the screen does not show them. To list one, add its name to `PLACES`.
A switch nobody placed shows under **Other** until it is placed.

**Folding.** A tab with more than 14 settings opens with its groups folded (`+ Nights (12)`); click a group's header to open or fold it. A search lists
everything it finds, unfolded.

## Move damage

Under *Armor & weapons* each move has a percent: what share of the wearer's real hit every blow of that move deals (a weapon's move: of that weapon's own
real hit; -1: the move's own written numbers). Weapon moves are listed by name (Soul Spin (right-click), ...).
The header of each group (an armor set, a weapon) sets all of its moves at once; the three at the top set every armor and weapon move, every armor move, every
weapon move. It is the same data as `config/groidcinematics-moves.json` and `/groid moves` (`docs/ARMOR_POWERS.md`).

## How it is built

`/groid config` sends the whole list in one packet (`CineNetwork.ConfigData`); the screen sends one `ConfigSet` per change and gets a `ConfigResult` back.
`moves.*<prefix>` as a path sets every move under a prefix and the server then sends the list again. Dev check: `-Pautoshot=configgui`.
