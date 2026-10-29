# Boss fights: tracking, rewards, gates, the ledger

Everything the pack's boss KubeJS scripts used to do now lives in Groid World (`com.groid.cinematics.boss`), since 0.114. The scripts
(`a_boss_roster.js`, `boss_rewards.js`, `badge_broadcast.js`, `boss_gating.js`, `fix_boss_stats.js`, `spawn_bosses.js`, `boss_hp_probe.js`,
`watcher_boss_guard.js`, `trophy_effects.js`, `trophy_heads.js`) are retired in the pack's `kubejs/_retired_scripts/`. Running
`boss_rewards.js` beside the mod counts every kill twice; the mod logs an error at start if it finds it.

## The roster is the datapack

The **Groid Tags** datapack (`global_packs/required_data/Groid Tags.zip`) is the only list of bosses (`BossRoster`):

| tag / file | meaning |
|---|---|
| `groid:bosses_tier1..5` | a boss and its tier (Lesser, Greater, Elite, Apex, Mythic) |
| `groid:minibosses` | a miniboss (tier 0) |
| `groid:boss_phases` | a form that dies into its next one; the fight carries on into it (the Grave Construct's first phase) |
| `groid:scripted_death` | never fires a death; its statue state is watched instead (Skor) |
| `groid:stat_resetters` | overwrites its own stats after loading; watched by `BossFix` when auto fix is on |
| `groid:boss_untracked` | in a boss tag for the other mods' sake (Auto Leveling, Infernal Mobs), but no fight of theirs is kept |
| `data/<ns>/groid_bosses/*.json` | `names` (how a boss is called; missing: the game's own name) and `gates` (below) |

Adding a boss: add it to the right tier tag (and a name to `roster.json` if the game's own is wrong). `/reload` picks it up.

## A fight

A fight starts with the first health a player takes off a tracked boss and runs on the **wall clock** until the boss dies: a fighter who
leaves to heal or rest is burning fight time. Health is counted where every loss ends (`LivingEntity.setHealth`, the damage caps' mixin
calls `BossFights.health`), after armor and the caps, so the bosses whose mods skip Forge's damage events are counted too. A loss belongs to
the player who hit the boss that tick or the one before (melee, arrows, pets, their fire), else to the world if something hurt it. The
fight rides on the boss's own saved data, so it survives the chunk unloading and a restart.

**Abandoned** (`BossFights.abandon`): nobody has been near it for `goneSeconds` (30): no living player within `awayBlocks` (96) of the boss
or of where the fight started (so a boss that flies or teleports off keeps its fight), and no fighter who died in the last
`deathGraceSeconds` (300: a wipe and the run back never abandon it). Or nobody has fought it for `abandonMinutes` (5) and no fighter is
beside it; fighting is any blow or shot at the boss or its end crystals, damaging or not, and the boss hitting a fighter (2026-10-29: hurt
health alone abandoned a 4-player dragon fight twice in 10 minutes). The clocks stand still while a scene plays for anyone there. The fight is logged as abandoned (it counts for nobody),
the boss is put back with full health and the pack's stats (`BossFix.restore`: AttributeSetter, Auto Leveling, the permanent potion
effects, every effect the fight put on it gone, no target; a boss with its own reset uses `BossReset`), and every fighter online sees a red
**Fight Abandoned** title. A boss that unloads mid-fight is checked when it loads again.

**Won** (`BossFights.dying`): the kill, its line in chat, the trophies and the ledger wait until the boss is really dead, never at the killing
blow (2026-10-29: kills were given and death scenes played on deaths that did not hold). The fight's time still ends at the blow.
- The death event is read last (`LOWEST`, cancelled ones skipped), so a boss whose death another handler cancels (its own second life, a
  director turning it into its death scene) is still in its fight. Everything else that answers a boss's death does the same: the Nameless
  Guardian's and Realm Warden's death scenes, the Calling's and the Caravan's ends, the Wisp's remarks, the Hunt's end, the dragon's crystals.
- The body must be gone at 0 health. One lying dead is waited for 30 s from when its health reached 0, longer while a scene shows its death
  (the boss is its subject, or a fighter or anyone by it is watching one; 5 minutes at most). One marked dead but standing (the dragon flies
  to its portal at 1 health) is waited for 2 minutes. One that stands back up without being marked dead keeps its fight.
- A tracked boss that comes into being within 48 blocks in the moments after (5 s) is its next form and takes the fight over; a boss that
  was there already is a fight of its own, never a successor.
- After the body is gone, the kill still waits for the death scene to end.
- A tracked boss dies only when its health is gone (`BossFights.refuse`, `HIGHEST`): a death called on one still above 0 (a weapon's execute,
  or a `setHealth(0)` the damage caps held followed by `die`) is cancelled and logged (`was told to die with N hp left`). Before, Tremorzilla
  took such a death into its death scene and stood up alive after it. A boss's own scripted death sets its health `DamageCaps.uncapped` first.
- Death scenes start only on a death that went through (`BossFights.fell`, the game's `dead` flag), never on 0 health alone: Legendary
  Monsters reads a boss's health as its max less the damage taken, so the Possessed Paladin read 0 whenever his max health dipped, and his
  death scene played while he fought on. The Paladin, Ignis, Leviathan, Maledictus, Scylla and Hadean directors check it.
- A boss removed as killed at 0 health with no death event (a mod whose own `die` skips Forge's: the Chaos Spawner) is a death too.
- A server stopping with a kill still waiting gives it then.

## Who it counts for (`BossRules`)

- A **fighter** took at least 5% of the boss's max health off it (the finisher always is one).
- A fighter is **credited** with the kill when they dealt the most, or their share is at least half of an even split (25% of a pair, 10%
  of five). Any other fighter **assisted**. These are the website's long-standing rules; the mod is now the only place they are worked out.
- A **solo** is the finisher dealing at least 95% of the fight's damage (the world's included).
- **First blood** is everyone credited with the earliest kill of a boss.

A kill is announced (`[a, b] killed Boss`, in the tier's colour; "for the first time" when it is every fighter's first), a solo too, a
new record or personal best by `SoloBoard`, and each fighter gets the boss's trophy (`TrophyRewards`).

## Gates

`gates` in `groid_bosses`: `{"<boss>": {"requires": [ids], "mode": "all" | "any"}}`. A gated boss cannot be hurt by players until the
bosses it requires have been killed by anyone; the refused player is told what is left on the action bar. A boss in a cycle of gates is
left open. Today: the Underworld Knight needs the Hadean Enforcer and the Possessed Paladin; Azazel every Apex boss; the True Azazel
Azazel. The Watcher Claymore's execute is refused on every boss (`BossGates.execute`).

## The ledger (`BossLedger`)

`<server>/groid/fights.json` (every fight, compact) and `groid/stats.json` (what they add up to), written whole to a temporary file and
moved into place, the last good `fights.json` kept as `fights.json.bak`. The website syncs both (`my_website/minecraft/sync.py`) and reads
`stats.json` for every number on its cards instead of reckoning credit itself (`live.py`, `_ledger*`).

- `fights.json`: `players` [[uuid, name]], `bosses` [id], `fights` [{`b` boss index, `t` start ms, `ms` length, `k` 1 killed / 0
  abandoned, `hp` max health, `f` finisher index or -1, `w` weapon, `env` damage no player dealt, `heal` health regained, `lg` 1 for an old
  KubeJS fight, `p` [[player, damage, blows, deaths, role 2 credited / 1 assisted / 0 below the floor]]}], `legacy` {player: {boss:
  [kills, first ms, last ms]}} (the old kill counter's numbers for fights its log never held).
- `stats.json`: `rules`, `tiers` (label, colour, badge weight), `bosses` {id: name, tier, kills, abandoned, first, last, pioneer, record,
  players [{name, uuid, kills, assists, fights, bestMs, soloMs, bestShare, bestShareAt, bestShareHp, first, last}]}, `players` {uuid:
  name, rank, score, kills, assists, bosses, firsts, solos, records, stars {tier: distinct bosses}}.

The first start without `fights.json` migrates `kubejs/exported/boss_fights.json` and `boss_kills.json` once. The old log missed health
its events never saw (half its fights account for under half the boss's health, a fifth "lasted" under three seconds), so
`legacyTimes` decides which of its times count toward bests and records (and so the score): `ALL`, `PLAUSIBLE` (default: at least half the health
accounted for and three seconds or more) or `NONE`. Its kills, assists and first blood always count.

**Score and rank.** A player scores a boss only by holding its record (the fastest timed solo): the boss's tier weight (mini 1, then
4, 9, 16, 25, 36). Rank is by score, then records held, then kills. There are no medals.

**Badges** (on the plinth's player card and the site; the art is `assets/groidcinematics/textures/gui/badges/`): a star per distinct boss
a player killed or helped kill, coloured by tier; the flag for first blood; the **cuck** badge (a sad little man at a table, one tear) for
assists (winning fights where somebody else got the kill). Badges are for show and add nothing to the score.

## The champions projector (`board/`)

The `bulletin_board` block, named the Champions Projector (the registry name stays so placed ones survive): the "star core", obsidian with
stars inside and a glass eye on its front (`tools/make_projector_textures.py`). Crafted from four stone around a glass pane with a gold ingot
under it. A column of light rises from its top and throws an opaque space-themed screen above it (`ProjectorHolo`: a 9:5 page drawn with the
GUI's own fills and font into a texture once a frame while a projector is in view, drawn from 128 blocks). Sneak and right-click the block
(anything in hand) to step its size: 5×3, 7×4, 9×5 (the default) or 12×7 blocks, kept on the block and seen by everyone. The page: the
champion's name and score apart (the name shrinks to fit), records, solos, kills and first blood in a box each, the three chasing them with
how far behind each is, and a ticker of the newest entries (`BoardFeed`: a record in gold, first blood red, a new champion bright gold). The champion (rank 1, once they hold a
record) stands still in the screen's left column, scaled to the screen, in the gear they last wore (`BoardGear`, taken from everyone online
every 5 s and at logout; someone not seen since is read once from their player file), drawn by the game's player renderer.

Right-click the block or the screen to open it (`ProjectorScreen`), four tabs and as few words as it can. Standings: everyone in fixed
columns (score, records, solos, first kills, kills; re-ranked by the tier filter), your row pinned at the foot. Bosses: every boss of the
filter in wide 4×2 tiles drawn as itself (`BossModels`: a client-only copy of the mob, never added to the level); one nobody has killed is a
silhouette named ??? everywhere, its tooltip and page too. Records: the feed (first blood red, a new champion shining gold; dates as "Sep 30,
2026"). You: your own page. A boss's or a player's page fills the panel alone: a boss, its record, first blood, kills, abandoned fights,
fastest kill and everyone who has soloed it; a player, their statue, numbers, badges and the records they hold. Toasts carry no more words
than they need and are as wide as them.
The space theme (`SpaceFx`) is ported from Immersive Screens (MIT; its sprites and licence are in `textures/gui/space/`), so the pack does
not need that mod. A boss whose mod cannot be made or drawn outside the world is logged once and shown as a question mark.

## The race (`board/Rivalry`)

After each kill: a new record gives its setter a gold title (`SoloBoard` says it in chat), flashes every projector gold, and gives whoever
lost it a red toast (kept for them if offline, with a line at login); first blood is told to everyone; a fighter who passes someone in the
top 10 is told to everyone (and #2 hears how far the crown is); a new champion is a title and thunder for everyone online. During a fight
with one fighter, at a quarter, half and three quarters of the boss's health, a toast says how far ahead of or behind the record's pace they
are (the record's time, taken as even). On login: your rank, score and the gap to the player above. Titles and toasts wait until the
player's cutscenes are over. Test: `./gradlew runClient -Pautoshot=projector` (sample data on the client; `projector_*.png`).

## Commands (`/groid bosses`, operators)

`bosses` (what is tracked, the ledger), `fights` (the fights going on), `abandon [all]` (the nearest fight, or every one), `gate` /
`gate unlock|lock <boss>`, `fixstats [heal|ratio|dry|effects [dry]|auto [on|off]|watch]` (`BossFix`, the old `/fixbossstats`),
`spawnall [gap] [noai]` (the old `/spawnbosses`), `hp [radius]` (the old `/bosshp`).

## Testing

`./gradlew test` runs `BossLedgerTest` (the rules, the score and badges, the file round trip, the migration). With
`-Pgroid.export=<dir>` holding a real `boss_fights.json`, `boss_kills.json` and `Groid Tags.zip`, it also migrates them and prints the
standings, and writes the result to the temp dir as `groid_fights_migrated.json` / `groid_stats_migrated.json`.
