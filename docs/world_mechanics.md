# World mechanics: lore outside the cutscenes

Everything below was built on branch `claude/lore-tooltips` (Oct 2026), after every mythic and most apex bosses already had cutscenes. It puts the
story into the world itself: item text, screens, speech, mobs, an army, and land that can be captured. **Canon is `lore/GROID_LORE_BIBLE.md`**;
this file is how the *code* works. A shorter table lives in `lore/WORLD_TOUCHES.md`. Read `CLAUDE.md` first for the project rules.

Package roots: server/common `com.groid.cinematics.lore.*`, client `com.groid.cinematics.client.*`. Nothing here needs a boss mod to load;
other mods' content is found **by registry name** (see "Compat rules").

---

## 1. Quick map

| System | Where | Data |
|---|---|---|
| Item lore tooltips (trophies, scrolls, relics, vanilla...) | `client/LoreTooltips` | `assets/groidcinematics/lore/tooltips.json` |
| Apotheosis gem lore (shown on ~45% of gems) | `client/LoreTooltips#gem` | `lore/gems.json` |
| Apotheosis affix names, story-flavoured | lang override | `assets/apotheosis/lang/en_us.json` |
| Death / loading-screen quotes | `client/LoreQuotes` | `lore/quotes.json` |
| Majrusz stage messages as omens | lang override | `assets/majruszsdifficulty/lang/en_us.json` |
| Eye of Ender whispers, trophy right-click inscription | `lore/LoreEvents` | tooltips.json (Deed-Mark lines) |
| Helvar speaks at Sanctum candles | `lore/helvar/SanctumWatcher`, `HelvarVoice` | `c_*` lines in `tools/gen_voice.py` |
| Helvar's face / short phrase before a line | `client/HelvarClient` | face cut from his own texture |
| Banner-bearers (undead with Helvar's banner) | `lore/helvar/Bearers`, `client/HelvarBannerRender` | `textures/entity/helvar_flag*.png` |
| Ledger animation when his kept fall | `client/KeptFx` (reuses `bfb/helvar/client/HelvarFx#ledger`) | |
| Rogue summon ("Envoy of Helvar") | `lore/helvar/RogueSummon`, `client/KeptFx` | |
| Helvar's host (army), camps | `lore/helvar/army/*`, `client/ClerkFx`, `HelvarScale` | |
| The host's own mobs (Wither Steed, Soul Clerk, Withered Beast) | `army/HostEntities`, `bfb/host/*`, `legendary/host/*` | `tools/host_mobs/` builds their models/textures |
| Test command / test films | `lore/LoreCommand`, `client/dev/LoreShots` | `-Pautoshot=lore` / `host` |

Registered in `GroidCinematics` constructor (`EVENT_BUS.register(...)`): `LoreEvents`, `SanctumWatcher`, `Bearers`, `RogueSummon`, `LoreCommand`,
`HostDirector`, `Abilities`. Client classes use `@Mod.EventBusSubscriber(value = Dist.CLIENT)` except `LoreTooltips`/`LoreQuotes`, which the constructor
registers inside a `DistExecutor`.

---

## 2. Text surfaces

### Tooltips (`LoreTooltips`, `tooltips.json`)
`"namespace:item": "one dim italic line"` or `["line", "line"]`, appended last. Loaded by a client reload listener. Keys starting `_` are comments.
The file is **plain data**: add lines freely. Trophies are `kubejs:<mod>_<entity>_trophy` (the pack's KubeJS items). Ids were validated against the
pack's jars when written; a wrong id is silently ignored. Style: one line, never an instruction, never "Azazel made this". Canon voices are in the
bible Part III.

`LoreData` reads the same file from the jar on the **server**, which `LoreEvents` uses so a placed trophy prints its Deed-Mark line in chat on
right-click (the existing KubeJS `trophy_effects.js` still plays the sound).

### Apotheosis (`gems.json`, affix lang)
Gem item `apotheosis:gem` carries NBT `gem` (e.g. `apotheosis:core/lunar`) and `uuids`. A gem shows a lore line only if
`hash(uuids) % 100 < GEM_CHANCE` (45), choosing the variant from the same hash, so it is stable per stack (no flicker) and varies between stacks.
Affix names (`affix.apotheosis:<path>` + `.suffix`) are overridden in `assets/apotheosis/lang/en_us.json`. **`mods.toml` lists `apotheosis` and
`majruszsdifficulty` as optional deps with `ordering="AFTER"`**: that is what makes our lang win. If you add another lang override for a mod,
add the same dependency.

### Quotes and omens
`LoreQuotes` draws one quote (`{"t","s"}` objects, `quotes.json`) on the death screen and the "receiving level" screen, picked once per screen.
Majrusz's `stages.*.started` / `undead_army.*` strings are reworded as omens (the pack's players are past the Wither: the Expert/Master lines
read as "a candle goes out" / "the sea of nothing is no longer watched").

### Eye of Ender
`LoreEvents#eye`: 1 in 3 right-clicks send an action-bar whisper ("You feel watched.").

---

## 3. Helvar's voice outside fights

### Sanctum candles (`SanctumWatcher`)
Jaden's Nether Expansion Treacherous Candle (`netherexp:treacherous_candle`) has block-state booleans `lit`, `completed`, `broken`. The watcher reads
them **by property name** (no compile dependency). A candle is watched from the moment a player right-clicks it (or `track(...)` is called).
Every 10 ticks per watched candle: `lit` false to true = START; `completed` false to true = WIN; `lit` true to false without completion, or `broken` = FAIL;
while lit, a MID taunt every 30-60 s. Wins/fails are tallied in the player's persistent data (`GroidSanctumWins/Fails`).

### What he says (`HelvarVoice`)
Pools `c_start`, `c_mid`, `c_win`, `c_fail` (6 each), `c_respect` (after 3+ wins), `c_scorn` (after 3+ fails or many touches), `c_rise` (rogue),
`c_laugh1..3` (a short phrase said *before* the line: **not laughs**, the user disliked "ha ha"; they are "Hm. Amusing.", "How very amusing.",
"So it is written."). A line never repeats the last from its pool. His face flashes with a per-kind chance and **at most once per player per 4 minutes**
(`FACE_COOLDOWN`). Config: `helvarWatches`, `helvarFace`.

Delivery: server sends `CineNetwork.HelvarSpeak(line, laugh, face)` to players within 48 blocks. Client `HelvarClient.speak` plays the phrase,
then the line, via `CineSound.bark` (subtitle above the hotbar; the sound only plays **if the line exists in `voice/helvar.json`**, so
unrecorded lines are subtitle-only).

### The face (`HelvarClient`)
Drawn from his real texture `block_factorys_bosses:textures/entity/knight_boss(.png|_emissive.png)` (320x320): dark visor (186,165, 14x18),
crowned helm (54,179, 14x26), cold eyes (212,183, 14x7, drawn twice for a glow). If Block Factory's Bosses is absent a procedural helm is drawn.

### Recording the lines (Modal, cost first)
Voice is generated by `tools/gen_voice.py` (see its docstring). Helvar's new lines are in `BARKS['helvar']` (`c_*`). `VOICES['helvar']` is
`one_container=True, takes=3` (one L4 container, three takes a line: the user wants **cost over speed**).
```
python3.11 tools/gen_voice.py helvar 'c_*'      # lines whose text/direction changed are re-taken; others cached
python3.11 tools/gen_voice.py helvar --lang      # subtitles + sound events only, no audio
```
Gotchas learned:
* The tool normally runs on the Windows GPU box. On the Mac it works because Modal does the cloning, but it needs
  `tools/.cache/voice/helvar/ref/{intro.wav,ref.json}`. That cache is gitignored; it was rebuilt from a stray `intro_vocals.wav` (demucs output) by
  transcribing it on Modal and trimming. The reference is **one** clip (the original used two), so the voice should match but is not identical.
  If you lose it, rebuild the same way (see `voice_clone.references`) or copy it from the Windows box.
* Changing a line's text in `gen_voice.py` is enough to re-take it (the signature changes).
* `sounds.json` is hand-formatted: the tool rewrites it compactly. After a run, restore the file with `git checkout` and re-append only the new
  entries, or the diff is thousands of lines. (`lang/en_us.json` is clean.)
* Never hand-edit generated voice data (`lang` cine keys, `sounds.json`, `voice/*.json`).

---

## 4. Banner-bearers (`Bearers`, `HelvarBannerRender`)

A natural undead spawn (`MobSpawnEvent.FinalizeSpawn`; NATURAL/CHUNK_GENERATION/STRUCTURE) carries Helvar's banner with chance
`helvarBannerChance` (x2 in the Nether). `HOSTS` is the set of eligible entity ids (zombies, skeletons, wither skeletons, husk, stray, mutants,
the Legendary Monsters knights, Aptrgangr): **undead only**. A bearer gets +60% health, +25% damage, +8 armor, Helvar's knight armor (Block Factory's
Bosses `knight_*`, never dropped) and, for zombie-like and wither skeletons, a **netherite sword (not Helvar's sword: that is a boss weapon)**.

Behaviour (`Bearers#tick`, only when a player is within 28): empowers undead within 10 blocks (Strength I, Resistance I) and keeps **five
Summoner Scrolls summons** raised around it (`summonerscrolls:zombie_summon`, `skeleton_summon`, `husk_summon`, `stray_summon`; vanilla undead if the
mod is missing). Those summons are owner-bound to *players* only, so `hunt()` sets target + `NeutralMob` anger on the player each cycle, and
`retarget`/`noFriendlyFire` stop any of Helvar's from turning on each other or taking damage from non-players. Raised kept drop nothing, give no XP,
expire after ~70 s, and puff away when the bearer dies. Tags: `GroidBanner`, `GroidKept`, `GroidKeptBy`, `GroidKeptUntil`, `GroidNoEscort`.

### IMPORTANT: how the client knows (marks are scoreboard teams)
**Mob effects are NOT synced to other clients** for non-player entities. An effect-based marker silently never reaches the client (this cost
three test runs). The reliable channel is a **scoreboard team** (membership is synced). `HelvarBannerRender.mark(entity)` returns:

| team | mark | meaning |
|---|---|---|
| `groid_banner` | 1 | a bearer |
| `groid_kept` | 2 | his envoy (rogue) |
| `groid_cav` | 3 | a cavalier's mount |
| `groid_beast` | 4 | withered beast |
| `groid_clerk` | 5 | soul clerk |
| `groid_standard` | 6 | the planted Standard |

Join with `Bearers#join(mob, amp)` / `Units#team(mob, name)`. Re-joining on world load is guarded (`getTeam() == null`).

### The banner (`HelvarBannerRender`)
Drawn with the world in `RenderLevelStageEvent` `AFTER_ENTITIES` (not through the mob's renderer): a pole, crossbar, and a 7x14-quad cloth that streams,
textured `helvar_flag.png` (closed eye over a key, Helvar's seal) with a full-bright `helvar_flag_glow.png` pass, plus an `aura` (turning seal
under the feet, orbiting soul-lights). It unfurls on spawn (envoys: after standing). `flagScale(mark)` sets size. Flag + aura are drawn within 110
blocks / 48 blocks. `HelvarLayers` adds glowing eyes (`helvar_eyes_zombie/skeleton.png`; zombies/husks use the 64x64 layout, skeletons 64x32)
for bearers. `HelvarScale` enlarges the planted Standard (mark 6) in `RenderLivingEvent.Pre/Post`. Marks 3-5 are the host's own mobs (section 7a), which
draw themselves.

---

## 5. The ledger (`KeptFx`, `HelvarFx#ledger`)

When a bearer, envoy, cavalier, beast, clerk or Standard dies, the server sends `LedgerWrite(mob type id, x, y, z, rogue)` to players within 40 blocks
and spawns soul particles. The client opens **the same translucent ledger as in Helvar's hall** (`HelvarFx.ledger(..., size)`: its geometry is scalable;
nine members of `HelvarFx` were made `public` for this) beside the corpse, draws the soul as a glowing trail from the body into the page, flares, and
writes the mob's name (status ENTERED / RETURNED). Timeline constants are at the top of `KeptFx` (`ARRIVE = 60`, `LEDGER_LIFE = 200`, `SIZE`).
The Soul Clerk keeps a permanent ledger floating beside it (`ClerkFx`) whose last entry is the *local player's name*, "NOT YET ENTERED".

---

## 6. Rogue summon (`RogueSummon`)

A player carrying any `summonerscrolls:*_summoner_scroll` is occasionally answered (night in the Overworld, or the Nether; 25-minute cooldown per
player; chance `helvarRogueChance` per second). Helvar speaks (`c_rise`, face likely), and one of the **kept** (Aptrgangr, Cerberus, beheaded/resurrected
knight, mutant wither skeleton, mutant skeleton; whichever exist) rises ~8 s: seal burns and the ground quakes (client: `KeptFx.rise` draws the seal, a
15-block soul-light pillar, six chains to the mob, a shockwave ring, camera shake) while server-side `RogueSummon#rise` cracks the stone, lifts it
out of the ground (`EMERGE_FROM=42`, `EMERGE_TO=118`, `RISE_TICKS=135`), and on standing sends a shockwave that shoves players back.
It is invulnerable and AI-less while rising; **it is only outlined (Glowing) and named ("Envoy of Helvar") once it stands.** It is a bearer of
amplifier 1 (bigger banner, raises its own five). A player kill drops `RogueSummon.bounty(random, 1 scroll, 2 focuses, 35% enhancement)`:
a random miniboss scroll, two different focuses, sometimes an enhancement scroll (Summoner Scrolls items).

---

## 7. Helvar's host (the army) — `lore/helvar/army/`

* **`HostDirector`**: a player on the Overworld **surface** who has the advancement `minecraft:nether/summon_wither`, not within 140 blocks of a camp,
  survival/adventure, rolls `helvarHostChance` per second; at most one an hour (`GroidHostNext`). The warning is a raid-horn from afar + action bar; **40 s
  later** the host spawns ~108 blocks away in a column (1 Standard-Bearer, 2 bearers, 1 Withered Beast, 1 Soul Clerk, 3 Cavaliers, 6 Wither Knights
  (+2 per extra nearby player), 4 Soul Skeletons). A `ServerBossEvent` "Helvar's Host" tracks how many are left. Units march straight at the player in
  14-block waypoints (paths do not span 100 blocks) and engage when within ~46. The player leaving, or the host surviving a restart,
  dissolves it (units are `persistent`, so `Abilities#joined` cancels any host-tagged mob whose host no longer exists and that has no camp tag).
* **Standard-Bearer** decides the outcome. Killed on the march: the host breaks (the rest puff away over ~20 s, no loot) and he pays 2 scrolls, 3
  focuses, 700 XP (`Abilities#standardDrops`). If he lives four minutes into the fight (`CAPTURE_AFTER`), or the player stays >170 blocks away
  150 s (`FLEE_CAPTURE`), he **plants the Standard**.
* **`Camps`**: `plant` hardens a radius-7 disc of ground to blackstone, builds a dais, four soul campfires and four lantern poles, and turns the
  Standard-Bearer into the immobile **Standard** (NoAI, knockback-immune, huge banner, team `groid_standard`, tag `GroidStandard`). Titles are sent
  ("HELVAR'S STANDARD IS PLANTED"). State is `SavedData` `groid_helvar_camps` (position, Standard UUID, patrol count, and **the original blocks** so the ground
  is restored). Each second per loaded camp: if the Standard is gone (after a 100-tick grace for entity loading), the camp **falls** (blocks restored, garrison
  discarded, title); else if a player is within 72 and the patrol timer is up (200 s), and fewer than 9 camp mobs live, a patrol of 3 knights + 1 soul skeleton
  (a Cavalier every third) marches out (tag `GroidCamp`). Never spawns with nobody near.
* **`Units`**: factories + the `GroidHost`/`GroidUnit` tags and `scale/add` attribute helpers (fixed UUIDs so modifiers are only added once).
  Knights/soul skeletons are Block Factory's `soul_knight_wither_skeleton`/`soul_skeleton` (vanilla wither skeleton/skeleton in netherite as a fallback).
* **`Abilities`** (per-tick for registered units):
  * **Cavalier** = a **Wither Steed** + a Wither Knight rider. It is driven with navigation, kicks at <2.6 blocks, and when within 7.5 **rears**
    (`act("rear")`) and telegraphs a **cold-fire arc** (16 ticks), then cuts it: players inside the arc (radius ~5.6, +-80 deg of the yaw locked at
    windup) take 26 + Wither II and are shoved. Dodgeable by design.
  * **Withered Beast** raises both arms (`act("slam")`); ring telegraph (24 ticks, radius 9, the Abomination's slam lands on the same tick), then 15
    damage + Wither II + a heavy shove. Every ~11 s. Its own melee: arm sweeps in a 150-degree arc, landing 13 ticks in.
  * **Soul Clerk** reaches out (`act("steal")`): 30-tick visible thread to a player (<26 blocks), then 18% of their max health (magic), heals itself 6%
    and nearby host units 8% and gives them Strength (scales with `Souls`); every kill near it adds a soul. Every ~11 s. It keeps 10-18 blocks away.

### 7a. The host's own mobs (all undead; no illagers, no vanilla stand-ins)

Registered through `army/HostEntities.ENTITIES` (`groidcinematics:wither_steed`, `soul_clerk`, `withered_beast`). A missing mod only drops that unit
(`Units.make` checks `containsKey`: the entity registry is defaulted and would hand back a pig). Without Block Factory's Bosses the Cavalier rides a plain
skeleton horse.

| Mob | Registered by | Body | Moves (`HostEntities.Acts#act`) |
|---|---|---|---|
| Wither Steed | `bfb/host/HostGeo` (BFB brings GeckoLib) | GeckoLib model of ours: wither-bone horse skeleton, Helvar's plate barding with his seal, soul fire core/mane/tail/fetlocks | idle, walk, gallop (by speed), `rear`, death |
| Soul Clerk | `bfb/host/HostGeo` | GeckoLib: hooded crowned wraith, skull with cyan eyes, bone quill, keys, soul candles, three-tier robe | idle, move, `steal`, death |
| Withered Beast | `legendary/host/BeastHost` | **Legendary Monsters' Withered Abomination** (`Withered_AbominationModel.createBodyLayer` + `WitheredAbominationAnimationsNew`), our soul retexture | walk/idle, sweeps (`EV_SWEEP_*`), `slam`, 55-tick death |

The Steed/Clerk animate through GeckoLib triggerable animations (`triggerAnim("act", ...)`, synced by GeckoLib); the Beast through vanilla
`AnimationState`s started by entity events 90-92. Their entity classes hold no other mod's classes; only the Beast's renderer/model touch Legendary Monsters.

**Making/changing them** (`tools/host_mobs/`, needs `libs/` jars; Blockbench with the MCP plugin on :3000 to look):
```
python3 tools/host_mobs/build.py                                   # writes geo/animations/textures under assets/groidcinematics/*/entity/host/
python3 tools/host_mobs/build.py view wither_steed idle:0 rear:0.5 # contact sheet rendered in Blockbench (CAMS, MID, W, COLS env)
python3 tools/host_mobs/abomination.py sheet out.png slam:1.0      # the Beast (decompiled Abomination model) with our texture
```
`steed.py` / `clerk.py` are the geometry (front is -Z; +X rotation tips a bone's front down), `paint.py` the materials (painted from Jaden's Nether
Expansion's wither bone, soul magma, soul slate, soul candle, skull faces and Block Factory's Helvar plate and cloth, into a per-face UV atlas and a
`_glowmask`), `anims.py` the animations (loops as Molang, moves as keyframes timed to Abilities' windups), `beast.py` the Abomination's retexture.
Never hand-edit the generated files; change the scripts and rebuild.

---

## 8. Testing

```
/groidlore face | ledger | banner | rogue | say <start|mid|win|fail|rise>
/groidlore candle <place|lit|done|lost>           # a Treacherous Candle 3 blocks ahead, walked through its beats
/groidlore host <spawn|warn|camp>                  # whole army ahead | the horn only | plant a camp where you look
/groidlore host unit <knight|archer|cav|beast|clerk|standard|bearer>
./gradlew runClient -Pautoshot=lore    # face, bearer + escort, ledger, Sanctum candle, rogue rise (flat world lore_test) -> run/screenshots/lore_*.png
./gradlew runClient -Pautoshot=host    # army marching, cavalier slash, beast, clerk, camp planted/falls (flat world host_test) -> host_*.png
```
`client/dev/LoreShots` is the script (steps via `AutoShot.step/wait/cmd/grab`). Delete `run/saves/lore_test` or `host_test` before a run
(leftover mobs persist and will kill the player mid-run). Summoner Scrolls and Jaden's Nether Expansion are `runtimeOnly` in `build.gradle` (jars in
`libs/`, gitignored) so the dev client can show their summons and the candle; **adding another pack jar needs a `libs/` copy + a `gradle.properties`
version + a `runtimeOnly fg.deobf("local:...")` line**.

---

## 9. Compat rules and gotchas (learned the hard way)

* Other mods are touched **by registry name / block-state property name / class simple name**, never compile-linked, except the existing boss compat
  packages. A missing mod must degrade gracefully (fallbacks above).
* **Effects do not sync; teams do.** Use a team (or entity data you own) for anything the client must know about a mob that is not yours.
* **`RenderLivingEvent.Pre/Post` and a mob renderer's own pipeline were unreliable for the flag**; drawing in `RenderLevelStageEvent` worked. Use camera-relative
  translation (`pos - cam`), the same convention as `client/fx/Draw`.
* **Synced-folder conflict copies** (`X 2.class`, `groidcinematics 2`) appear inside `build/` (and occasionally `src/`) and break `reobfJar` or the game
  ("Duplicate entries", "Non [a-z0-9_.-] character in namespace"). Before building/testing: `find build -regex '.* [0-9]+\(\..*\)?$' -prune -exec rm -rf {} +`,
  and verify any in `src/` are accidental duplicates before deleting (per `CLAUDE.md`).
* `AbstractHorse` with a mob rider must be `setTamed(true)` and have its goals removed or it bucks the rider / panics.
* Summoner Scrolls' summons only recognise **player** owners and treat any `Enemy` as hostile; give them explicit player targets and block
  friendly fire (done in `Bearers`).
* Entity joins before a chunk is fully loaded: camps wait a grace period before deciding the Standard is gone.

---

## 10. Canon decided during this work (also recorded in the bible)

* The Deep is the Leviathan's reach (not a separate power): sea-dreams, whispering Dead Sea Scroll text, stranger logbook pages the deeper you
  go; **nothing at the Ice Maze entrance** (user decision).
* Maledictus made a deal: Helvar would use his prison to store the undead, in exchange Maledictus would become immortal. Helvar kept the letter
  of it, then sealed him in his own prison; he waited millennia, went mad and forgot his name ("So cold, so many winters"). Helvar filled the prison
  with the kept and used it to gather influence in the Overworld.
* Helvar's seal motif: a closed eye over a key (used on the banner).

## 11. Not built yet / ideas

* Sea dreams, whispering Dead Sea Scroll tooltip, Cornelia's logbook pages (the Deep); Maledictus's prison walls with the name scratched out.
* Builder tablets/waystones/statues in the world; Azazel occult references beyond gems and affix names; dreams, Recipe Cards, the wordless opening.
* Helvar voice for the host (horn, planting, the Standard falling) and for the camp; the planting/falling titles are text-only.
* Balance numbers (slash 26, clerk drain 18%, beast x4, host cadence) are untested guesses for a late-mid-game server; tune from play.
