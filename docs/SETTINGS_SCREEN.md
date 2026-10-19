# The settings screen (`/groid config`)

An operator opens it with `/groid` or `/groid config` (permission 2). It lists every setting of `CineConfig` and every move's damage, and changes them
**while the game runs**: a switch or a box per setting (Enter, or clicking away, applies), a reset to the default beside it, a search box over every
section, a tooltip with the full description and the default. The server checks the player is an operator, validates the value against the setting's range,
sets it and saves the config file; the screen shows what came of it along the foot. Nothing is cached anywhere (no setting is read into a static), so a change
holds from the next time the game asks. A setting that only takes hold after a restart is marked in yellow and the foot says so (`ConfigSync.RESTART`, or
`needsWorldRestart`; none yet).

## Tabs

Settings are placed by what they do, not by mod or boss (`ConfigSync.group`, the order in `ConfigSync.TABS` and `GROUPS`):

| Tab | Holds |
|---|---|
| Cinematics | every boss cutscene's switch, cutscene range, boss barks, Helvar's voice |
| World events | Helvar's nights (the Eye, the Fetching, Heralds, the King), his host and banners, soul riders and heat, envoys, camps, soul clones, the Calling, the Hunt, Tremorzilla's spawns |
| Stages | the thresholds and switches that decide when each stage of the story begins |
| Wisp | visits and manner, voice and brain |
| Armor & weapons | damage scaling, then every move of every armor and weapon (see below) |
| Boss fights | the apex bosses' damage caps (`docs/DAMAGE_CAPS.md`), Azazel's hardness, the Open Hand's bodies, Tremorzilla's size |
| Safety & logs | mob griefing, the death trace |

A setting a new section adds that `group` does not name lands in **Other** until it is placed.

## Move damage

Under *Armor & weapons* each move has a percent: what share of the wearer's real hit every blow of that move deals (a weapon's move: of that weapon's own
real hit; -1: the move's own written numbers). Weapon moves are listed by name (Soul Spin (right-click), ...).
The header of each group (an armor set, a weapon) sets all of its moves at once; the three at the top set every armor and weapon move, every armor move, every
weapon move. It is the same data as `config/groidcinematics-moves.json` and `/groid moves` (`docs/ARMOR_POWERS.md`).

## How it is built

`/groid config` sends the whole list in one packet (`CineNetwork.ConfigData`); the screen sends one `ConfigSet` per change and gets a `ConfigResult` back.
`moves.*<prefix>` as a path sets every move under a prefix and the server then sends the list again. Dev check: `-Pautoshot=configgui`.
