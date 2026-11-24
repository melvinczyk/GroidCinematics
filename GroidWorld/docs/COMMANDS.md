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
| *(none)* / `config` | the operator's settings screen (`docs/SETTINGS_SCREEN.md`) | `core/config/ConfigSync` (server), `core/config/client/ConfigScreen` |
| `moves set <move> <percent>` / `clear <move>` / `list [prefix]` / `reload` | move damage by command, saved to `config/groidcinematics-moves.json` | `gear/armor/power/MoveDamage` |
| `bosses` / `bosses fights` / `bosses abandon [all]` / `bosses gate [unlock\|lock <boss>]` / `bosses fixstats ...` / `bosses spawnall [gap] [noai]` / `bosses hp [radius]` | boss fight tools: the ledger, the gates, BossFix | `boss/BossCommands`, `boss/BossFix` |
| `reset [boss]` / `reset auto [on\|off]` | put loaded bosses back as they first loaded | `core/command/BossReset` |
| `scene list\|stop\|pause\|resume\|step\|seek\|view\|debug` | the engine's scene controls | engine `command/SceneCommands` |
| `<boss> ...` | each boss's scenes on demand and its fight controls (`/groid ignis intro`, `/groid azazel quiet on`) | `compat/<mod>/*Commands`, added with `CineCommand.branch` from the compat's init |
| `beastpart parts\|break <part>\|hit <part> <damage>\|audit\|selftest` | dev: the nearest beast's parts, break or hit one as you, what every beast pays on a kill, and break every part of all 51 beasts and count the drops (docs/ENDGAME.md section 4) | `added/beast/BeastLoot` |
| `<ported mod> summon <name>` (and the few `arena`, `move`, `wake`, `keep`, `fight`, `attack` the Hall and the autoshots call) | the ported bosses and beasts; the Memory Hall summons with these (`memory/hall.json`) | `added/<mod>/*Boot` |
| `memory orb\|enter\|leave\|delve ...`, `delve place\|status\|save\|restore\|goto\|clear <set>` | memories and the delve; the room editing workflow (docs/delve/ROOMS.md) | `memory/MemoryCommands` |
| `wisp give` / `reset` / `feel <player> <tier>` / `name <player> <name>` | give a Wisp, reset what it remembers, set how it feels and the name it knows | `wisp/WispOpCommands` |
| `regard on\|off\|status`, `eye start\|end\|status`, `fetching start\|end\|status`, `dawn`, `king` | Helvar's world events, switched by hand | `helvar/WorldEventCommands` |
| `age [status\|on\|off]`, `altar status\|start\|call\|rung <rung>\|end` (+ `cult`, `veil`, `raid`, `sacrifice` with Holy Hell), `paimon status\|<tier>\|move <move>\|fell\|rise`, `caravan start\|status\|end` | the Age of the Open Hand | `openhand/OpenHandCommands`, `compat/holyhell/CultCommands` |
| `hunt mark <n>\|alpha\|laser\|leave\|gate open\|shut\|end\|status` | the Obliterator's Hunt | `compat/legendary/obliterator/hunt/HuntCommands` |
| `null summon <kind> [count]` / `null crack` / `null cleanup`, `roam check` / `roam summon <beast>` | the null mobs and roaming beasts (docs/proposals/BEAST_ECOLOGY.md) | `added/saintsdragons/NullCommands`, `ecology/EcologyCommands` |

**Removed in 0.240.0** (the test and preview trees; nothing in the game called them): every `/groid helvar` voice/body test (`face`, `say`, `heat`, `ledger`, `dream`, `banner`,
`rogue`, `brand`, `hound`, `herald`, `edict`, the riders, `candle`, `host ...`, `clone ...`), `king preview`, the Eye's settings by command (they are in the settings screen),
`wisp call|banter|own|grave|read|regard`, `paimon scene|phase|ash|reborn`, `altar plant|rite|move|seal|grow|mob`, `pilgrim`, each boss's dev subcommands (arena builders,
pose labs, `anim`, `hp`, `topple`, `bare`, `look`, `state` ...), the ported mods' `cleanup` (use `/kill @e[type=...]`), `hunt watcher|pursuer|lance|drone|veil`, and the
client root `/paimonvfx`. Before adding a command, check that an operator on the server would run it; a test belongs in an autoshot plan, which can call code directly.

Boss names: `azazel`, `hadean`, `harbinger`, `helvar`, `ignis`, `immortal`, `leviathan`, `lux`, `maledictus`, `monstrosity`, `nameless`, `obliterator`, `paladin`, `realm`, `remnant`, `roaring`, `scylla`, `tremor`, `fairkeepers`.

## `/wisp` (players)

`listen [on|off]`, `voice [on|off|status|debug]`, `junk [menu|remove <item>|clear]`, `spot [left|right|side|ahead|height <blocks>|reset]`.
Operator-only branches: bare `/wisp` (call it), `on|off|quiet|chatty`, `status`, `ask <text>`, `trace [lines]`, `resync`, `brain [setup]`, `voice setup ...`.
The Wisp's own dialogue (`qa/wisp_qa_features.txt`) names `/wisp status`, `/wisp quiet` and others, so rename those only together with its lines.

## `/view` (players): battle view

`/view <player>` puts your camera on another player (retarget by running it again); `/view stop` brings you home. Your body is parked as an unseen, unharmed spectator and
put back exactly where it was (same place, game mode and flight; kept in saved data, so a crash or logout still restores it). Key `V` (Controls, Groid Cinematics) cycles
point of view / behind / in front (F5 works too). You see what they see: their own HUD in place of yours (hotbar and offhand, attack charge, crosshair, hearts with
poison/wither/frozen/absorption/hardcore and the flash when hit, armor, food with hunger and the saturation shake, air, mount health, experience, the held item's name, effect
icons, pumpkin/powder snow/spyglass overlays; survival bars only when they can be hurt), their arms and held items in the point of view (swings, eating, bow and crossbow draws,
shield, equip animation, their skin; a Better Combat swing shows as Player Animator draws it, their animated arms and weapon), the screen tilt when they are hit, fire on screen when they burn, and their blindness, darkness, night vision and nausea. Sneak, the hotbar keys and the scroll wheel are held while viewing (they would pull a spectator's camera away). The viewed player is told "X is watching you" when a view starts and "X left" when it ends, and an eye bottom right shows how many are
watching them. The viewer's own HUD is hidden (minimap, other mods' panels, scoreboard; chat, boss bars, titles and the tab list stay), the viewed
player's cutscenes play for the viewer too (they count toward its skip), nothing the viewer's carried body passes counts for their advancements,
and the body is kept with the viewed player so their client loads the world round them. Ends when the viewed player dies or leaves; if the viewer dies mid-view they respawn as themselves (game mode restored), and an error in the view ends it the same way.
Alone: operators run `/groid view dummy` (a stand-in player with a full hotbar, armor, food, experience, absorption, poison and hunger is made ahead of you and viewed; it goes when the view ends) or `/groid view dummy mob` (an armed zombie); `./gradlew runClient -Pautoshot=battleview -Pautoshotgui` films the HUD and hands (still and mid-swing), the other angles and a mob's view, and checks `/view stop` brings the body home (`grep "\[viewtest\]" run/logs/latest.log`).
Code: `view/BattleView` (server; HUD data every 2 ticks), `view/client/ViewClient` (state, input, sight effects), `ViewOverlay` (the HUD, copied from vanilla's `Gui`/`ForgeGui` since those read the local player), `ViewHands` + `view/mixin/ViewHandsMixin` (first-person arms), messages `ViewState` and `ViewHud` in `CineNetwork`.

## Adding a command

- A boss: a `register(LiteralArgumentBuilder)` in `compat/<mod>/<Boss>Commands` that adds `Commands.literal("<boss>")`, registered from the compat's init with `CineCommand.branch(...)`.
- Anything else: a branch in the matching group (`WispOpCommands`, `WorldEventCommands`, `OpenHandCommands`). Do not add a new root.
- Dev scripts call commands by string (`cinema/dev/LoreShots`, `AutoShot`, `compat/*/client/*Shots`); `LiteralsTest` pins every string, so a rename shows up in `./gradlew test` (re-record with `-Pgolden.update` once the change is deliberate).

## Renamed in 0.67.0

`/groidcine X` became `/groid X` (`stop`/`list` became `/groid scene stop|list`). `/groidlore` was split into `/groid wisp|helvar|world`:
`wispreset` became `wisp reset` (and likewise for every `wisp*` command), `wisp <warning>` became `wisp call <warning>`, `soulrider[close|far]` became `helvar rider soul [near|far]`,
`palerider[close]` became `helvar rider pale [near]`, `soulknight` became `helvar rider knight`, `paleomen` became `helvar rider omen`, `kingtest` became `world king preview`.
`/wispspot` became `/wisp spot`.

## Renamed after 0.72.0

`/groid boss X` is now `/groid X`. `/groid world X` lost `world` (`eye`, `fetching`, `regard`, `dawn`, `king`). `world hand status|helvar gone|reigns` is `/groid age [status|on|off]` (`on` = post-Helvar age, his events stop). `world calling ...` is `/groid altar ...`. `helvar rider soul|pale|knight|omen` is `helvar soulrider|palerider|knight|omen`.
