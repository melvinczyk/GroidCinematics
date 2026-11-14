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
| `bosses` / `bosses fights` / `bosses abandon [all]` / `bosses gate [unlock\|lock <boss>]` / `bosses fixstats [heal\|ratio\|dry\|effects [dry]\|auto [on\|off]\|watch]` / `bosses spawnall [gap] [noai]` / `bosses hp [radius]` | boss fight tools: the ledger, the fights going on, abandon one, the progression gates, re-apply the pack's stats (the old `/fixbossstats`), every boss in a grid (`/spawnbosses`), real health (`/bosshp`) | `boss/BossCommands`, `boss/BossFix`; docs/BOSS_FIGHTS.md |
| `reset [boss]` / `reset auto [on\|off]` | put loaded bosses back as they first loaded; whether idle bosses do it themselves after 10 minutes | `core/command/BossReset` |
| `scene list` / `scene stop [id]` | list / stop running scenes (all, or one) | engine `command/SceneCommands`, mounted by `CineCommand` |
| `scene pause\|resume [id]`, `scene step [ticks] [id]`, `scene seek <tick> [id]` | hold a scene's clock, run it on a few ticks, jump it ahead (never back) | `SceneCommands` |
| `scene view <id> [players]` | watch a running scene from anywhere (ferried to it and home after) | `SceneCommands` |
| `scene debug [overlay\|director\|off]` | the scene overlay; the director's view (walk the set, the camera drawn with its path) | `SceneCommands`, `CineDebug` |
| `<boss> ...` | each boss's scenes and fight controls (`/groid ignis intro`, `/groid azazel quiet on`) | `compat/<mod>/*Commands`, added with `CineCommand.branch` from the compat's init, so a missing boss mod leaves no branch |
| `delve place\|status\|save\|restore\|goto\|clear <set> ...` | the delve room editing workflow: every room of a set placed in a labelled grid, edited in game, saved back to its own `.nbt` with backups (docs/DELVE_ROOMS.md; same as `memory rooms ...`) | `memory/MemoryCommands`, `memory/delve/RoomShowcase` |
| `wisp ...` | Wisp tests: `call [warning]`, `banter`, `own <pos>`, `give`, `grave`, `read`, `reset`, `regard <-100..100>`, `feel <player> <tier>`, `name <player> <name>` | `wisp/WispTestCommands` |
| `helvar ...` | Helvar's voice and bodies: `farewell` (the Wisp's farewell after his death), `face`, `say <kind>`, `heat <n>`, `ledger`, `dream`, `banner`, `rogue`, `brand`, `hound`, `herald`, `edict`, `soulrider [near\|far]`, `palerider [near]`, `knight`, `omen`, `candle place\|lit\|done\|lost`, `host spawn [tier]\|warn\|unit <kind>\|camp`, `clone enter\|hunt\|call\|free` | `helvar/HelvarTestCommands#helvar` |
| `regard`, `eye`, `fetching`, `dawn`, `king` | world events (no `world` prefix): `regard on\|off\|status`, `eye start\|end\|status\|config` plus its live settings (`enabled`, `chance`, `seconds`, `heat`, `cover`, `banners`, `hounds`, `regardrequired`), `fetching start\|end\|status`, `dawn`, `king [preview]` | `helvar/HelvarTestCommands#world` |
| `null summon <kind> [count]` / `null crack` / `null cleanup` | the null mobs: summon them, open a null crack near you (3-6 come through, it closes), clear them | `added/saintsdragons/NullCommands`, `NullCracks`; docs/proposals/BEAST_ECOLOGY.md |
| `roam check` / `roam summon <beast>` | roaming beasts: does every roamer's entity resolve, are you in the far-out lands; bring one (with its group) to you now | `ecology/EcologyCommands`, `ecology/Roaming`; docs/proposals/BEAST_ECOLOGY.md |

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
- Anything else: a branch in the matching group (`WispTestCommands`, `HelvarTestCommands`). Do not add a new root.
- Dev scripts call commands by string (`cinema/dev/LoreShots`, `AutoShot`, `compat/*/client/*Shots`); `LiteralsTest` pins every string, so a rename shows up in `./gradlew test` (re-record with `-Pgolden.update` once the change is deliberate).

## Renamed in 0.67.0

`/groidcine X` became `/groid X` (`stop`/`list` became `/groid scene stop|list`). `/groidlore` was split into `/groid wisp|helvar|world`:
`wispreset` became `wisp reset` (and likewise for every `wisp*` command), `wisp <warning>` became `wisp call <warning>`, `soulrider[close|far]` became `helvar rider soul [near|far]`,
`palerider[close]` became `helvar rider pale [near]`, `soulknight` became `helvar rider knight`, `paleomen` became `helvar rider omen`, `kingtest` became `world king preview`.
`/wispspot` became `/wisp spot`.

## Renamed after 0.72.0

`/groid boss X` is now `/groid X`. `/groid world X` lost `world` (`eye`, `fetching`, `regard`, `dawn`, `king`). `world hand status|helvar gone|reigns` is `/groid age [status|on|off]` (`on` = post-Helvar age, his events stop). `world calling ...` is `/groid altar ...`. `helvar rider soul|pale|knight|omen` is `helvar soulrider|palerider|knight|omen`.
