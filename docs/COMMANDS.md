# Commands

Three roots. Everything an operator uses lives under `/groid`; the player commands are `/wisp` and `/view`.

| Root | Who | Where in code |
|---|---|---|
| `/groid` | operators (permission 2) | `core/command/CineCommand` builds the root |
| `/wisp` | every player (some branches op-only) | `wisp/Wisps#commands` |
| `/view` | every player | `view/BattleView#commands` |

## `/groid` (operators)

Typing `/groid` (or `/groid config`) as a player opens the settings screen (`docs/SETTINGS_SCREEN.md`); from the console it prints the groups. Tab completion shows the rest.

| Group | What it does | Code |
|---|---|---|
| *(none)* / `config` | the operator's settings screen: every setting and every move's damage, changed while the game runs | `core/config/ConfigSync` (server), `core/config/client/ConfigScreen` |
| `moves set <move> <percent>` / `clear <move>` / `list [prefix]` / `reload` | move damage by command (tab completes the moves), saved to `config/groidcinematics-moves.json` | `gear/armor/power/MoveDamage` |
| `reset [boss]` / `reset auto [on\|off]` | put loaded bosses back as they first loaded; whether idle bosses do it themselves after 10 minutes | `core/command/BossReset` |
| `scene list` / `scene stop [id]` | list / stop running scenes (all, or one) | engine `command/SceneCommands`, mounted by `CineCommand` |
| `scene pause\|resume [id]`, `scene step [ticks] [id]`, `scene seek <tick> [id]` | hold a scene's clock, run it on a few ticks, jump it ahead (never back) | `SceneCommands` |
| `scene view <id> [players]` | watch a running scene from anywhere (ferried to it and home after) | `SceneCommands` |
| `scene debug [overlay\|director\|off]` | the scene overlay; the director's view (walk the set, the camera drawn with its path) | `SceneCommands`, `CineDebug` |
| `<boss> ...` | each boss's scenes and fight controls (`/groid ignis intro`, `/groid azazel quiet on`) | `compat/<mod>/*Commands`, added with `CineCommand.branch` from the compat's init, so a missing boss mod leaves no branch |
| `wisp ...` | Wisp tests: `call [warning]`, `banter`, `own <pos>`, `give`, `grave`, `read`, `reset`, `regard <-100..100>`, `feel <player> <tier>`, `name <player> <name>` | `wisp/WispTestCommands` |
| `helvar ...` | Helvar's voice and bodies: `farewell` (the Wisp's farewell after his death), `face`, `say <kind>`, `heat <n>`, `ledger`, `dream`, `banner`, `rogue`, `brand`, `hound`, `herald`, `edict`, `soulrider [near\|far]`, `palerider [near]`, `knight`, `omen`, `candle place\|lit\|done\|lost`, `host spawn [tier]\|warn\|unit <kind>\|camp`, `clone enter\|hunt\|call\|free` | `helvar/HelvarTestCommands#helvar` |
| `regard`, `eye`, `fetching`, `dawn`, `king` | world events (no `world` prefix): `regard on\|off\|status`, `eye start\|end\|status\|config` plus its live settings (`enabled`, `chance`, `seconds`, `heat`, `cover`, `banners`, `hounds`, `regardrequired`), `fetching start\|end\|status`, `dawn`, `king [preview]` | `helvar/HelvarTestCommands#world` |

Boss names: `azazel`, `hadean`, `harbinger`, `helvar`, `ignis`, `immortal`, `leviathan`, `lux`, `maledictus`, `monstrosity`, `nameless`, `obliterator`, `paladin`, `realm`, `remnant`, `roaring`, `scylla`, `tremor`, `fairkeepers`.

## `/wisp` (players)

`listen [on|off]`, `voice [on|off|status|debug]`, `junk [menu|remove <item>|clear]`, `spot [left|right|side|ahead|height <blocks>|reset]`.
Operator-only branches: bare `/wisp` (call it), `on|off|quiet|chatty`, `status`, `ask <text>`, `trace [lines]`, `resync`, `brain [setup]`, `voice setup ...`.
The Wisp's own dialogue (`qa/wisp_qa_features.txt`) names `/wisp status`, `/wisp quiet` and others, so rename those only together with its lines.

## `/view` (players): battle view

`/view <player>` puts your camera on another player (retarget by running it again); `/view stop` brings you home. Your body is parked as an unseen, unharmed spectator and
put back exactly where it was (same place, game mode and flight; kept in saved data, so a crash or logout still restores it). Key `V` (Controls, Groid Cinematics) cycles
point of view / behind / in front; in the point of view the viewed player's hotbar, offhand, held item, health, food, armor and effects are drawn. Ends when the viewed player dies or leaves; if the viewer dies mid-view they respawn as themselves (game mode restored), and an error in the view ends it the same way.
Alone: operators run `/groid view dummy` (an armed zombie with effects is made ahead of you and viewed); `./gradlew runClient -Pautoshot=battleview -Pautoshotgui` films all three angles and checks `/view stop` brings the body home (`grep "\[viewtest\]" run/logs/latest.log`).
Code: `view/BattleView` (server), `view/client/ViewClient`, messages `ViewState` and `ViewHud` in `CineNetwork`.

## Adding a command

- A boss: a `register(LiteralArgumentBuilder)` in `compat/<mod>/<Boss>Commands` that adds `Commands.literal("<boss>")`, registered from the compat's init with `CineCommand.branch(...)`.
- Anything else: a branch in the matching group (`WispTestCommands`, `HelvarTestCommands`). Do not add a new root.
- Dev scripts call commands by string (`cinema/dev/LoreShots`, `AutoShot`, `compat/*/client/*Shots`); `LiteralsTest` pins every string, so a rename shows up in `./gradlew test` (re-record with `-Pgolden.update` once the change is deliberate).

## Renamed in 0.67.0

`/groidcine X` became `/groid X` (`stop`/`list` became `/groid scene stop|list`). `/groidlore` was split into `/groid wisp|helvar|world`:
`wispreset` became `wisp reset` (and likewise for every `wisp*` command), `wisp <warning>` became `wisp call <warning>`, `soulrider[close|far]` became `helvar rider soul [near|far]`,
`palerider[close]` became `helvar rider pale [near]`, `soulknight` became `helvar rider knight`, `paleomen` became `helvar rider omen`, `kingtest` became `world king preview`.
`/wispspot` became `/wisp spot`.

## Renamed after 0.72.0

`/groid boss X` is now `/groid X`. `/groid world X` lost `world` (`eye`, `fetching`, `regard`, `dawn`, `king`). `world hand status|helvar gone|reigns` is `/groid age [status|on|off]` (`on` = post-Helvar age, his events stop). `world calling ...` is `/groid altar ...`. `helvar rider soul|pale|knight|omen` is `helvar soulrider|palerider|knight|omen`.
