# World mechanics: lore outside the cutscenes

Everything below was built on branch `claude/lore-tooltips` (Oct 2026), after every mythic and most apex bosses already had cutscenes. It puts the
story into the world itself: item text, screens, speech, mobs, an army, and land that can be captured. **Canon is `lore/GROID_LORE_BIBLE.md`**;
this file is how the *code* works. Read `CLAUDE.md` first for the project rules.

Package roots: `com.groid.cinematics.helvar.*` (Helvar's world: army, clone, eye, host; client fx in `helvar/client`), `wisp.*`, `lore.*` (tooltips, quotes, events; client in `lore/client`). Nothing here needs a boss mod to load;
other mods' content is found **by registry name** (see "Compat rules").

---

## 1. Quick map

| System | Where | Data |
|---|---|---|
| Item lore tooltips (trophies, scrolls, relics, vanilla...) | `lore/client/LoreTooltips` | `assets/groidcinematics/lore/tooltips.json` |
| Apotheosis gem lore (shown on ~45% of gems) | `lore/client/LoreTooltips#gem` | `lore/gems.json` |
| Apotheosis affix names, story-flavoured | lang override | `assets/apotheosis/lang/en_us.json` |
| Death / loading-screen quotes | `lore/client/LoreQuotes` | `lore/quotes.json` |
| Majrusz stage messages as omens | lang override | `assets/majruszsdifficulty/lang/en_us.json` |
| Eye of Ender whispers, trophy right-click inscription | `lore/LoreEvents` | tooltips.json (Deed-Mark lines) |
| Helvar speaks at Sanctum candles | `helvar/SanctumWatcher`, `HelvarVoice` | `c_*` lines in `tools/gen_voice.py` |
| Helvar's face / short phrase before a line | `helvar/client/HelvarClient` | face cut from his own texture |
| Banner-bearers (undead with Helvar's banner) | `helvar/Bearers`, `helvar/client/HelvarBannerRender` | `textures/entity/helvar_flag*.png` |
| Ledger animation when any of his fall (one ledger per battlefield) | `helvar/client/KeptFx` (reuses `compat/bfb/helvar/client/HelvarFx#ledger`) | |
| Rogue summon ("Envoy of Helvar") | `helvar/RogueSummon`, `helvar/client/KeptFx` | |
| Helvar's host (army), camps | `helvar/army/*`, `helvar/client/ClerkFx`, `HelvarScale` | |
| The host's bodies (reused mobs + his gear), War Banners | `army/HostEntities`, `helvar/host/*`, `compat/mutantmonsters/host/*`, `compat/legendary/host/*` | `tools/host_mobs/` builds their models/textures |
| The Entered (a player killed by soul-drinking becomes a clone that hunts them and is read into his battles) | `helvar/clone/Ledger`, `SoulClone`, `helvar/client/SoulCloneRenderer` | `/groid helvar clone ...` |
| Soul effects as sprites (streams, danger zones, soul fire), tentacle grabs, aggro, damage cap | `army/SoulFx`, `helvar/client/SoulFxRenderer`, `helvar/host/SoulTentacle`, `army/Aggro`, `army/SoulBlows` | art from Block Factory's Bosses / vanilla (section 7c) |
| The Wisp (friendly helper: warns, marks, shows heat) | `wisp/*`, `wisp/client/WispRenderer` | section 7h |
| The Eye, Regard, Ledger at dawn, Heralds, the King stirring (post-Enforcer) | `helvar/eye/*`, `helvar/client/EyeFx`, `LedgerDawnFx`, `DreamFx`, `KingStirFx` | `docs/post_enforcer.md` ("What was built") |
| Test commands / test films | `helvar/HelvarTestCommands` (`/groid helvar`, `/groid eye|fetching|regard|dawn|king`), `cinema/dev/LoreShots` | `-Pautoshot=lore` / `host` |

Registered in `GroidCinematics` constructor (`EVENT_BUS.register(...)`): `LoreEvents`, `SanctumWatcher`, `Bearers`, `RogueSummon`,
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

**Every one of Helvar's that dies is written back into his ledger**: host units, camp garrisons, War Banners, bearers, envoys, and the
echoes Scroll Binders and bearers raise. The server sends `LedgerWrite(mob type id, x, y, z, kind)` to players within 48 blocks; `kind` is
`KEPT` (0: "<mob>, of my host ... KEPT"), `ROGUE` (1: "... RETURNED") or `BEARER` (2: "Bearer of my banner: ... ENTERED"). Who sends it:
`Abilities#died` for everything `Abilities.helvars(e)` recognises (tags `GroidHost` / `GroidCamp` / `GroidKept`, `HostEntities.Acts`, any
`entity.groidcinematics.*`), `Bearers` for bearers, `RogueSummon` for envoys.

The client opens **the same translucent ledger as in Helvar's hall** (`HelvarFx.ledger(..., size)`) beside the corpse, draws the soul as a
glowing arc from the body into the page, flares, and writes the line. **One ledger per stretch of battlefield**: a death within `JOIN` (18)
blocks of a ledger that is still open sends its soul into *that* page and adds a line under the last (the page scrolls past `MAX_LINES`), and
the page stays open while souls keep arriving. A battle fills one book instead of flickering many. Constants are at the top of `KeptFx`.
The Soul Clerk keeps a permanent ledger floating beside it (`ClerkFx`) whose last entry is the *local player's name*, "NOT YET ENTERED".

## 6. Rogue summon (`RogueSummon`)

A player carrying any `summonerscrolls:*_summoner_scroll` is occasionally answered (night in the Overworld, or the Nether; 25-minute cooldown per
player; chance `helvarRogueChance` per second). Helvar speaks (`c_rise`, face likely), and one of the **kept** (Aptrgangr, Cerberus, our Charred Knight and Charred Revenant, the Mutant Soul Knight, the Mutant Skeleton; whichever exist) rises ~8 s: seal burns and the ground quakes (client: `KeptFx.rise` draws the seal, a
15-block soul-light pillar, six chains to the mob, a shockwave ring, camera shake) while server-side `RogueSummon#rise` cracks the stone, lifts it
out of the ground (`EMERGE_FROM=42`, `EMERGE_TO=118`, `RISE_TICKS=135`), and on standing sends a shockwave that shoves players back.
It is invulnerable and AI-less while rising; **it is only outlined (Glowing) and named ("Envoy of Helvar") once it stands.** It is a bearer of
amplifier 1 (bigger banner, raises its own five). A player kill drops `RogueSummon.bounty(random, 1 scroll, 2 focuses, 35% enhancement)`:
a random miniboss scroll, two different focuses, sometimes an enhancement scroll (Summoner Scrolls items).

### 7l. A hunting Soul Rider that is less of a wall, and a Wisp brain (Oct 2026, `claude/wisp-soul-rider-improvements`, 0.28.0)

* **Soul Rider toughness cut back** (it was 1500 / 2000 hp with a 4% hit cap and 85% frontal reduction): rider **650** hp, armour 10; knight **850** hp, armour 12; per-hit cap
  `RiderBoss#HIT_CAP` **8%**; frontal `shroud` 0.30 / 0.50; poise and drink-interrupt thresholds lowered. It still hits the same (true, soul-tearing damage).
* **Intimidation.** `SoulRiders#hunt` raises it **300-420 blocks** away (falls back to 120-200, then 46-64 if no ground that far would do). It holds its chunk (a ticket is added at once)
  and rides the soul road toward the player (`RiderBoss#soulRoad`: a hop of up to 160 blocks every 7 s once it is 110+ away). The player gets a toll, a short Darkness pulse and an
  action-bar line the moment it is sent. Hounds go ahead as before.
* **It follows through any dimension** (`SoulRiders#track`): 5 s after the player crosses (Overworld, Nether, End, a modded one) it rises 60-90 blocks from them at the same health;
  if no ground is found it retries each second and never gives up the hunt. It is only *sent* in the Overworld and Nether.
* **Wisp brain** (`wisp/WispBrain`, four ticks a second for reflexes, once a second for chores): **reflexes** act whether or not it is out and whether or not the player said anything:
  health <= 40% (or 6 hp) gives Regeneration II for 10 s (25 s rest), any harmful effect (not Bad Omen, Darkness, or Weakness near a zombie villager) is cleared (10 s rest). If it
  was resting it is raised in a blink (`Wisp#rush`: pop in 4 ticks, speak in 8), flies in, and goes straight back (`Wisp#dismiss`); if it was out it stays. Habits the player can
  switch off for a while (default 15 min, "for N minutes/an hour/forever"): *pickup* (the sweep after a kill) and *aid* (the reflexes, the fire/fall/air/dark chores).
* **Words** (`WispTalk`): `STOP` ("wisp stop", "get out of me", "stop glowing": halts any task, comes out of the player, ends the glow); `PAUSE` ("stop picking up drops", "don't heal me",
  "stop collecting for an hour"); `RESUME` ("you can pick up again", "heal me again", "resume"). While it is inside the player it hears "stop" without its name.
* **Overhearing** (`WispMind#overhear`/`implied`): it acts on needs said to nobody ("it's so dark", "I can't breathe", "I'm hurt", "I'm poisoned"), thanks after it helped, a shouted
  "HELP!!!", and plain questions it can answer (time, weather, where am I, where did I die, my health). Many more keyword remarks.
* **Faster**: leaving takes ~1-2 s (was ~5: the farewell shows at once, `Wisp#byeIn`, then 8 ticks of fade), replies skip the old 1.5 s gap, and calling it by name raises it in a blink.
* **Comes back**: if it is killed (void, `/kill`) it returns after 45 s; it follows its player through a portal after ~1 s. A reminder when their grave items are about to vanish
  (`Kind.GRAVETIME`), and warnings for a Warden and a Ghast that has picked them out.
* **Variety**: `WispMind#any` never repeats the line it said last from the same pool; many pools and dynamic answers (stats, where am I, time, weather, deaths, kills) have several
  phrasings; gift lines are pools; many more idle lines.

### 7m. A better ear for the Wisp (Oct 2026, `claude/wisp-nlp-lexicon`, 0.29.0)

No model, nothing leaves the server: the same cue matcher (`wisp/WispTalk`), made forgiving and given a much bigger phrasebook.
* **Phrasebook** `assets/groidcinematics/wisp_lexicon.txt` (about 4,900 phrases; `C|INTENT|weight|phrase` or `G|TABLE|value|phrase`), loaded by `WispLexicon`. Add a line, never code.
* **Slang and filler.** Before matching, both the cues and the sentence pass through `WispTalk#match`: shorthand put right (`u`, `rn`, `wat`, `wtf`, `gonna`, `dont`), filler dropped (`bro`, `bruh`, `dude`,
  `lowkey`, `tbh`, `fr`-style hedges, `tf`), and letters held three times or more squeezed (`heyyyy`, `ayooo`, `helppp`). A first letter must match for a typo to count (`night` is not `light`).
* **Longest phrase wins its words** (`give me a minute` is a request for room, not a fetch), several cues agreeing add at most 0.6, identical phrases count once, and the first intent to claim
  a phrase keeps it.
* **Negation.** A negator right before a request flips it: `don't shut up` -> wants company, `don't leave` -> stay, `don't come` -> go (`WispTalk#NEG_FLIP`).
* **Checks that replace reading phrases by eye:** `java -cp build/classes/java/main:build/resources/main com.groid.cinematics.wisp.WispTalk --check` parses every phrase back (0 failures
  now; `--clashes` lists the ones left out for already meaning something else), and `--cases tools/wisp_cases.txt` runs held-out sentences (169 of 169). `--count` counts, or pass a sentence to see its parse.
* **It learns from play.** What the Wisp did not understand goes (words only, once each, up to 4,000 lines) to `config/groidcinematics_wisp_unknown.log` (`wispLogUnknown`). Read it, copy the good
  lines into the lexicon under the intent they meant, run `--check` and `--cases`.

### 7n. Who is the Wisp being spoken to? (Oct 2026, `claude/wisp-addressing`, 0.29.1)

Players talk to each other in chat; the Wisp must not butt in. It stays quiet unless the message is for it:
* **Addressed, not mentioned** (`WispTalk#addressed`): its name must be how you would call someone: first or last in the message (with filler: "hey wisp", "grab that wisp pls"), or followed by a comma
  ("ok so wisp, ..."). "My wisp is cute", "the wisp keeps following me", "why does wisp...", "wisps are cool" only mention it: they never give it an order.
* **No name, no command.** While it is listening (25 s after you last spoke to it) a message without its name counts only as an answer to what it just asked ("the second one", "yes" to "did you mean...?"),
  a "stop" while it is busy or inside you, or a short "thanks" / "shut up" / "lol" within 10 s of its last line (`WispMind#followUp`). Anything else, "bro how did you get that" included, gets no reply at all:
  never "Not sure what you mean" for words that were not to it (and they are not written to the unknown-phrase log).
* **A tie is not a guess** (`WispTalk#parse`): two unrelated readings within 0.15 of each other become UNKNOWN with the leading one as the guess, so it asks "Did you mean...?" when addressed and says nothing otherwise.
* **Calmer overhearing:** the keyword quips are 45 s apart (was 15) and half as likely, the "say wisp first" nag is gone, and a question asked of nobody ("what time is it?") is only answered when the player is the only one in that dimension.
* **Feelings (0.31.0).** `WispFeelings`: one number per player, *regard* (-100..100, player data `GroidWispRegard`). Nobody has to say thanks: each request it serves lifts it a point (one per 20 s), company a point per 5 min, "please"/"thanks"/"sorry" a little (max 10/hour; a thanks counts only for work it did or help it gave unasked, and only said within 15 s of that work finishing (0.61.0), and the owed job is spent with it), an apology +20 (+10 if it is past -75). Insults sink it: `WispFeelings#severity` (1 = insult, 2 = vicious: "fuck you", "piss off", "retard", "fucking useless"...; typos fixed; "this boss is trash" is not at it) cost 6 / 14. Without its name an insult counts only if it names it ("stupid ghost") or it is listening. Negative regard heals a point every 4 minutes (0.38.0: it was a point a minute, so a hated player was forgiven in under an hour), and only up to -0.6 x *grudge* (`GroidWispGrudge`, 0..100: +4 per insult, +10 per vicious one, fades a point per 15 min; an apology takes 12-18 off, kindness/serving a little; a second "sorry" within 3 minutes does nothing). `WispFeelings#grievance` (0-3) makes it say it remembers ("we're okay now, but I haven't forgotten"), greets a player it is cold to curtly (`back`), tacks a curt line on its warnings (`warnCoda`) and colours its idle remarks (`idleMood`). Conversation context: a cold line that asks for "sorry" or "nicer/please" sets `Memory.demand` (150 s), so a following "sorry" is answered as the apology it asked for (`sorryAsked`) and a "please" as the manners it asked for (`politeOk`, and that message is not snubbed). Wisps that meet (`WispBanter#moodScript`) gossip about how their players treat them, the sorer wisp first. Tiers (`WispFeelings.Tier`), on the five states (strongly liked 76+, liked 26+, neutral -25..25, disliked -26..-75, strongly disliked below -75): adores 76, friendly 26, neutral, cool -25, hurt -50, fed up -75. Below -25 it ignores a share of requests (`ignoreChance`: (-regard-25)/70, max 95%; half the time silently, else a curt line); never a stop/pause, goodbye, go-away, apology, status or shout for help. A vicious insult at <= -40 (any at <= -70) sends it away 10/20 min; at <= -50 it stops its friendly visits. "Do you like me?" / "are you mad" answers with how it feels. `/wisp spot left|right|side|ahead|height <n>|reset` (client command, saved to `groidcinematics-client.toml`, `WispSpot`) moves where the player sees it; other players see the server default.
* **Chat listening, names, pickups (0.30.0).** `/wisp listen [on|off]` (any player) toggles whether it reads their chat (`Wisps#chat` runs at HIGHEST and receives cancelled chat events, so chat-formatting mods cannot hide a message from it). Its name is matched with typos (`WispTalk#isName`: edit distance 1 from "wisp"/"whisp", minus real words like wish/wise/wasp). Mob drops and chest fetches have no cooldown: after a kill it keeps sweeping (up to 5 min, ends after 6 s with nothing left) and an asked sweep waits up to a minute for more; it only stops when told to (`STOP`/`PAUSE pickup`) or when the player has no room (`Wisp#roomFor`, then "Your inventory's full"). A new fetch request interrupts a sweep (`Wisp#sweeping`). Plural "drops/mobs/items" count as the generic words.
* **Greeting + request = the request** ("hey wisp come" was a HELLO/COME tie, so it asked "did you mean hello?"); called while glowing inside the player (hidden), it comes out to answer. It hovers 2.6 ahead and 1.8 to the left (2.5 while they sprint, eased, so the wider view does not put it in the way), 0.3 below eye level, bobs less, bubbles wrap at 150 px, and its glowing mouth (the stem on its face, a separate model part) vanishes into the body colour and returns in quick bursts for as long as the words take (about 0.8 ticks a character); at rest it is shown (`WispRenderer.Model`). It is **held in orbit**: the server pins it to its player's side and the client draws it there every frame (`Wisp#orbitShift`, synced `ORBIT`), so walking backwards or turning never leaves it behind; it is only free while on an errand or gathering. Keyword quips (overhearing): 40 s apart, 30% likely (50% when fond). Test: `-Pautoshot=wispcall`.
* Tests: `--address tools/wisp_addressing_cases.txt` (42 of 42), `--cases tools/wisp_cases.txt` (169 of 169), `--check` (0 failures).

---

## 7. Helvar's host (the army) — `helvar/army/`

* **`HostDirector`** (saved: `groid_helvar_hosts`): a player on the Overworld surface who has summoned the Wither rolls `helvarHostChance` per
  second (one an hour, `GroidHostNext`). A host **musters ~220 blocks off** (raid horn, "Helvar's host musters to the north-east. It marches on
  ..."), and its **objective** is the nearest village to that player if there is one (his Edict: "the column will walk until it finds a
  village"), else the player. **Unwatched it is a column on the map** that moves 1.6 blocks/s and is saved across restarts; players within 320
  hear drums from its direction. Within 96 of a player it **materializes**: its units rise out of the ground in formation (Legionaries in front,
  Soul Zombies ahead of them, the Standard and the heavies in the middle, Drummer, Archers, Binder and Clerk at the back, Cavalry on the wings)
  and march for real; when nobody is within 140 for 30 s it sinks back into the column. A `ServerBossEvent` counts what is left.
* **Attention** (`Data.attention`): every host broken (+1) and camp fallen (+2) draws more of his attention; the next host is **tier 1..4**
  (`roster(tier, extraPlayers)`): Legionaries, Soul Zombies, Archers, a Binder; then the Drummer, Cavalry and a Clerk; then the Mutant Soul
  Zombie and a Charred Knight; then the Charred Revenant, the Mutant Soul Skeleton, bearers, more of everything.
* **The Standard-Bearer decides it.** Killed on the march: the host breaks (the rest go soul by soul) and he pays scrolls, focuses and XP.
  If he lives **four minutes** of fighting, the player runs (>170 blocks for 150 s), or the host reaches its village and nobody stops it
  (`SIEGE`), he **plants the standard** (`Camps`). Never within `Camps.HOME` (96) of anyone's bed or the world spawn: the host withdraws.
* **False life:** a villager killed by any of his rises as a **Soul Zombie** and joins that host or camp (`Abilities#raiseVictim`).
* **`Units`**: one factory, `unit(level, kind, at, hostId)` for every kind (`legionary archer standard drummer binder clerk cav zombie mutant
  ossuary charred revenant beast bearer banner`), by registry name with undead fallbacks only. Tags `GroidHost` / `GroidUnit`.
* **`Abilities`**: the Withered Beast's ring slam; every death of his (ledger; the Standard -> `HostDirector.broke` or `Camps.standardDied`;
  the camp's prize, which grows with its strength); villagers raised; and `joined`, which cancels units of a host that no longer exists.

### 7a. The host's own bodies (all undead; no illagers)

**Rule (user, 2026-10-09): every body is an existing mob's, reused and made his**: its model, painting and animations kept, his gear added
(or a soft recolour), never a model from scratch. Gear is painted by `tools/host_mobs/paint_soft.py` in ramps **sampled from the base mob's
own texture** (small value steps, low contrast, gentle wear: high-contrast dithered textures were rejected as "not flowing like the other
mods"). Helvar's motif is on all of them: **the soul he keeps, caged in the ribs** (`Derived.cage`: a window opened in the breastplate over
the base's own painted ribs, the gaps lit softly); on reskins the soul light follows the texture's own painted creases (`reskins.seams`).

| Body | Base | What he added | Moves |
|---|---|---|---|
| Kept Legionary | BFB Soul Knight Wither Skeleton | tower shield with the seal, soul-fire crest, court cape, caged soul | shield wall (frontal blows -85%, arrows glance; 3 abreast take no knockback), thrust over the rim, shield bash; an axe or a heavy hit staggers it |
| Kept Archer | BFB Soul Skeleton | hood and mantle, recurved bone greatbow with a soul string, quiver | keeps 10-20 away; soul arrows; the **volley** (ground marked, then arrows fall there) |
| Standard-Bearer | BFB Soul Knight (1.2x) | the great standard, crown, war-horn | steels the host (Resistance), rallies it (heal, Strength, shoves you back), plants the camp |
| Dirge Drummer | BFB Soul Knight, charred (1.35x) | war-drum worn tipped up, femur sticks, shoulder candles | beats quicken the host; the war-beat ends in every archer's volley; kill him and the host falters |
| Scroll Binder | BFB Soul Skeleton, charred | robe, deep hood, blindfold strip, scroll bandolier and case | reads a Summoner Scroll: echoes stand up (strike it while reading to tear the scroll); **the grasp**: a danger zone under you, then a soul tentacle grips and drinks you |
| Soul Clerk | BFB Soul Skeleton | robe to nothing (floats), crown, ledger, bone quill, keys | soul thread (a stream of souls; break line of sight to snap it); 3 entries = sentenced; kill it to strike your name out |
| Kept Cavalier | vanilla skeleton horse + BFB Soul Knight rider | barding with the seal, soul mane, tail and fetlocks | the **charge** down a lane drawn on the ground (walls stun it), the rear-and-cut arc |
| War Banner | (a prop, built) | | wards its camp's Standard |
| Soul Zombie | vanilla Zombie (reskin) | soul-sand flesh | slows and withers; may return once out of its own sand |
| Mutant Soul Zombie | Mutant Monsters' Mutant Zombie (retexture, drowned navy/teal + cream bone) | **grave-maul** in its fist, hung head and heavy arms (a model bearing laid over the mod's animations) | **the drowned call**: arms up, a danger zone under each of you, then the slam and a soul tentacle in each zone; slam leaves soul-fire sprites; calls Soul Zombies |
| Mutant Soul Skeleton | Mutant Monsters' Mutant Skeleton (retexture, pale grey-teal bone) | **soul crossbow** and bolts (own textures, own layer), hunched bearing | **the cage**: its rib-grab drains whoever it holds, a soul stream into it (24 damage while held breaks free); its multi-shot brings a volley; its bolts take the soul (armour-bypassing, heal it) |
| Mutant Soul Knight | Mutant More's Mutant Wither Skeleton (retexture, obsidian black + teal) | the Underworld Knight's swords (BFB `large_sword`/`knight_sword`) | blows take the soul; at 66% and 33% health it rises (the mod's intro) and tentacles come up under everyone near |
| Charred Knight / Revenant | Legendary Monsters' Beheaded / Resurrected Knight (retexture) | arms-up **draw** pose (our `AnimationDefinition`, played by a model subclass) | Builder warriors he burned into his service: **blows take the soul** (armour-bypassing, streamed, heal them); **the draw** (`SoulDraw`: danger zone, then souls pulled out of everyone in it; the Revenant drags them in; hit it for 13% of its life to break it) |
| Withered Beast | Legendary Monsters' Withered Abomination (retexture) | | ring slam |

GeckoLib bodies (`helvar.host.*`, base `KeptMob`: undead, rise out of the ground for 48 ticks, die slowly while the ledger opens, moves
on an "act" controller timed to the Java `*_AT` constants) are registered by `HostMobs` only with GeckoLib; reskins by `MutantCompat` /
`CharredHost` / `BeastHost` only with their mods. A missing mod only drops that unit. Their teams: only stand-in (vanilla) bodies are put in
`groid_standard` (HelvarBannerRender would draw a second banner on a body that carries its own); the Clerk is in `groid_clerk` for `ClerkFx`.

**Making/changing them** (`tools/host_mobs/`, needs `libs/` jars; Blockbench with the MCP plugin on :3000 to look):
```
python tools/host_mobs/build2.py                                      # every GeckoLib body: geo / texture / glowmask / animations
python tools/host_mobs/build2.py view kept_legionary rest:0 guard:0.5 # contact sheet rendered in Blockbench (CAMS, MID, W, COLS env)
python tools/host_mobs/reskins.py                                     # Soul Zombie, the two mutants, the Charred
python tools/host_mobs/build.py withered_beast                        # the Beast's retexture
```
`kept.py` / `cavalier.py` are the bodies (`derive.Derived` reads a BFB or vanilla model out of the jar's bytecode via `bfb_java`, then gear is
added; `derive.Prop` builds props), `anims2.py` the animations (the base mob's own idle/walk/attack kept, moves added), `paint_soft.py` the
gear's materials. Never hand-edit the generated files. Rotation signs, measured in Blockbench: -X lifts an arm forward, **+Y turns a raised
arm toward the mob's right**, +Z swings a hanging hand toward the mob's right; a prop on a raised arm needs the opposite X to stay level.
Keyframe keys are written "1.0", never "1" (JavaScript enumerates integer-like keys first, and Blockbench then interpolates between the wrong
keyframes). Blockbench caches textures by path: `build2.open_in_bb` loads them as data URLs.

### 7b. Camps (`Camps`, saved: `groid_helvar_camps`)

A camp places **no structure**; it only turns the natural surface of the ground (section 7d, `Warp`), recording every block so it can be restored. Entities:
* **Planted:** the Standard-Bearer drives the great standard in and kneels to it (`StandardBearer#plantStandard`, `PLANT_AT`); `Camps.plant`
  makes the record and raises **War Banners** round him at radius 9 (`helvar.host.WarBanner`: a pole with his flag, a crowned skull with soul
  fire, a soul brazier; it rises out of the ground and topples when it dies). The host that planted it stays as its garrison.
* **Warded:** while any of its banners stands, the Standard cannot be harmed ("Tear down its banners"). A struck banner turns the garrison on
  whoever struck it. When the last falls ("THE STANDARD IS OPEN"), striking the Standard makes him stand and fight; his death releases the land.
* **It grows if left alone:** strength 1..4, +1 every 2 in-game days of world time since planting (caught up when someone comes back): another
  banner, garrison cap `6 + 3 * strength`, bigger patrols (a Binder at 2, a Charred or mutant at 3, the Revenant at 4), a richer prize. At
  strength 3+ it **sends a host of its own** at the nearest village every 3 days.
* **Not a chore:** at most `MAX_CAMPS` (3) in the world, `SPACING` 200 apart, never within 96 of a bed or the spawn; nothing spawns from a camp
  with no player within 72; the garrison is leashed to 22 blocks when it has no one to fight. Camps planted by older versions (which changed
  blocks) still give their ground back when they fall.

### 7c. The second overhaul (Oct 2026, `claude/host-v2`)

User feedback that drove it: too wordy, drums must be the supplied recording, the knights' ground ring "looks awful", the army fought itself,
a few mobs a player cuts through, grabs were only particles, the two mutants looked alike and were plain reskins.

* **No captions.** The muster/drums/break/plant/ward/sentence texts are gone (`Camps.title` is a no-op); only the boss bar and the ledger
  remain. Say nothing the player can already see.
* **Drums** are the user's recording (`sounds/host/drums_full.ogg`, `boom1..5.ogg`, cut from the supplied mp3; events `host.drums`,
  `host.boom`). `HostSfx` plays them (by value, nothing registered): the march carries (`drumsFrom`), the Drummer's beats and war-beat use `boom`.
* **No particles for workings.** `SoulFx` is a small invisible entity drawn by `helvar/client/SoulFxRenderer` with sprites: a **stream** (souls
  flowing victim to caster: Block Factory's Bosses' `particle/knight/souls_*` faces and `spin_soul_*` swooping souls on a thread), a
  **decal** (BFB's `danger_zone` frame, closing in until it lands) and **flame** (vanilla `soul_fire_0` strips standing up). Without BFB the
  vanilla soul sprites stand in. `Telegraphs.fire`, the volley marks, the Drummer's pulse and the Beast's ring use them now.
* **Soul tentacle** (`helvar.host.SoulTentacle`): BFB's Kraken ghost tentacle (geo and animations copied, texture recoloured to soul-cyan,
  `soul_tentacle*`). `SoulTentacle.grab(level, caster, victim, at, hold, drain)`: it rises where the zone was drawn, grips whoever is still
  there (slowed, held), drains `drain` of their life every half second (magic: armour does not turn it) into the caster, with a stream drawn.
  Cut it down (70 life) to be let go. `HostEntities.Ephemeral` marks workings that are not units (no ledger line, no damage cap).
* **`SoulBlows`**: a mob carrying tag `GroidSoulSucker` (Charred knights, Mutant Soul Skeleton and Knight) turns every blow, and every bolt
  it fires, into the same damage as armour-bypassing magic with a stream into it and healing. Done in `LivingAttackEvent` at HIGHEST.
* **The line (`Aggro`)**: nothing of his targets or hurts another of his (`LivingChangeTargetEvent`/`LivingAttackEvent`, whatever mod the body
  is from); **no single blow takes more than max(10, 12% of max health)** from anything not his; striking one alerts its host within 42.
  **Perception** replaced "everyone targets the nearest player within 40": a unit sees within 30 (line of sight, in front of it) or hears
  within 11 (5 if sneaking); the first to notice shouts and its host within 28 turns with it; they drop a target after 14 s unseen.
* **A host is an army.** Roster roughly doubled (tier 1: 14 legionaries, 10 zombies, 7 archers, a Binder; higher tiers add Charred Knights,
  Revenants, a second Binder, the Mutant Soul Zombie and Skeleton, the **Mutant Soul Knight**, more Clerks and cavalry), every unit is
  hardened per tier (+25% health, +15% damage per tier above 1), and **while it fights the Standard-Bearer calls reinforcements** out of the
  ground every 28 s (up to 3 + tier waves) while it is below 80% strength. Kill the Standard to break it, as before.
* **Charred knights** lost the scorch ring. Their own attack is the **draw** (`legendary/host/SoulDraw`): a danger zone closes round the
  knight, it throws its arms up (a keyframed `AnimationDefinition` that the models `CharredPoses.KnightModel/RevenantModel` play over the mod's
  animations; the renderers are subclasses that swap those models in), then for 3.8 s the soul is drawn out of everyone it can see inside the
  zone. Hit it for 13% of its life during the windup or the draw and it reels.
* **Rogue summons** now use the Charred Knight, Charred Revenant and Mutant Soul Knight in place of the Beheaded/Resurrected Knight and
  the Mutant Wither Skeleton.
* **Textures** (`tools/host_mobs/reskins.py`): palettes sampled from Jaden's Nether Expansion's soul mobs (banshee, apparition, vessel) and
  BFB's soul skeleton and knight. Soul Zombie brown; Mutant Soul Zombie navy/teal with cream bone; Mutant Soul Skeleton pale grey-teal;
  Mutant Soul Knight obsidian black with teal; the Charred a lighter gunmetal with teal. The maul is `mutant_soul_maul*.png` (made in code).
* **Mutant More** is a compile dependency (`libs/mutantmore-2.0.0.jar`, `mutantmore_version`) and an optional runtime one. Its entity
  attributes read its config, which is not loaded when attributes are created (a startup crash): `MutantMoreCompat` sets its own numbers.
* Test: `/groid helvar host unit mknight|revenant|charred|binder|mutant|ossuary`; `-Pautoshot=host`.

### 7d. The third pass (Oct 2026, `claude/helvar-army-polish`)

* **Formation.** `HostDirector#slot` gives every unit a place relative to the Standard-Bearer (kept in the unit's data as `GroidSlotBack/Off`): a loose
  screen of Soul Zombies far ahead, Legionaries in ranks of nine, the heavies about the Standard, the Drummer, Archers in ranks well back,
  Binders and Clerks behind, Cavalry out on both wings (~30 blocks). On the march `field()` sends each unit to *its own* slot (re-planned once a
  second, staggered) and faces it the way the host heads (`Host.heading`), instead of everyone converging on the leader. Reinforcements get a slot behind.
* **Soul drinking is true damage** (`SoulBlows#drink`): `fraction` of the victim's **maximum** health, past armour, absorption, Resistance and
  protection (only a totem answers a lethal one). 5% by default (`GroidDrink` on the mob overrides); half a second between drinks per victim unless
  `force`. Used by `SoulBlows` (Charred, Mutant Soul Skeleton/Knight, bearers, envoys), the tentacle, the Draw, the cage, the Clerk (15%, sentence 33%).
* **The Soul-Drawn** (`helvar/Brand`): every blow of a **bearer or envoy** also keeps a piece of the victim's *max* health (2 HP a blow, 4 for an
  envoy; one mob never keeps more than half, together never below two hearts). A per-mob attribute modifier (`helvar_brand`) plus the infinite
  effect `groidcinematics:soul_drawn` (level = souls held; milk does not cure it). **Killing the holder gives it back** (`Brand#died`); dying also
  clears everything (`PlayerEvent.Clone`); a holder gone from the world for 15 minutes releases it. Data: player `GroidBrands`.
* **Banner mobs are hunters** (`Bearers#raise`): bearer +150% health, +50% damage, +10% speed, +40 follow range, 0.5 knockback resistance; envoy
  +300% health, +90% damage, +18% speed, +10 armour, 0.9 knockback resistance.
* **Camps warp the land** (`army/Warp`, client `CampSky`): the one exception to "no blocks". Round the Standard the natural surface (dirt/grass/sand/stone/
  gravel/terracotta/snow/mud, never built blocks) turns to netherrack, soul soil/sand, blackstone, basalt, a little magma and soul fire, ~70 columns
  a second at random inside `warpR`, which grows 0.35/s to `18 + 9*strength`. Plants on it wither. **Every changed block is recorded** (`Camp.changed/before`,
  saved as a palette) and `Warp#heal` gives the land back when the Standard falls. Ash, soul particles and soul-sand-valley sounds play for players inside;
  `Warp#sky` sends `CampSky(x,z,r)` and the client lerps a dark-blue dome (AFTER_SKY) plus fog colour in as you near (full inside 0.7r, fading 56 blocks past).
  Patrols are every 75 s, cap `10+5*strength`, and grow from Legionaries/Archers/Zombies to Binders, Charred, Revenants, Drummer, Mutant Soul Knight/Skeleton
  and the Withered Beast. (A 0.21.0 villager-captive mechanic was scrapped; stray captives are freed on load in `Abilities#joined`.)

### 7e. Elites and claimed ground (Oct 2026, `claude/helvar-elites`)

* **Elites** (`helvar/Elite`): banner-bearers and envoys (rogue souls) are no longer tougher zombies. No single blow takes more than 10% (bearer) /
  7% (envoy, min 12) of their life. Their workings are drawn on the ground first (`SoulFx.decal`), then land: the **grasp** (a danger zone under each
  player in reach, then a soul tentacle grips and drinks; one more zone each reckoning) and the **nova** (ring round it, 14 + 8% true damage, throws you back).
  Bearers: health x3, grasp + nova, no escort timer change. **Envoy**: health x6, boss bar, plus the **volley** and the **blink** (nothing out-runs it:
  telegraphed, it comes out of the ground behind you), and three **reckonings** at 75/50/25%: it roars, throws you off, raises 3/4/5 echoes and puts a
  **ward** on itself (blows do 15%) until the echoes are cut down; when the ward breaks it is slowed and **open** for 7 s (blows +50%). Last reckoning: +25% speed.
  Faster workings each reckoning. Prize doubled (2 miniboss scrolls, 3 focuses, enhancement 60%). Envoys no longer use the bearer's escort timer.
* **War Banners** (`Camps#duties`, `Camps#bannerFell`): health +60% per camp strength, no felling one in a stroke (22 per blow); each is linked to the
  Standard by a stream of souls; while someone is in its reach (34, line of sight) the nearest marks the ground under them for a soul-arrow volley
  (every `13 - 2*strength` s, more marks as the camp grows). A banner that falls spills its brazier (soul fire pool, radius 4.5, 7 s) and the warp
  sends a rank (4 + 2*strength) at whoever broke it.
* **Claims** (`army/Claims`, saved: `groid_helvar_claims`, config `helvarCampClaims`): camps are found, not only provoked. The Overworld is cut into 400-block
  cells; the world seed decides which hold a camp (1 in 3, none within 450 of spawn). A cell is decided when a player is 105-150 blocks from its site
  with the ground loaded (never in sight of it popping in). Strength = 1 + distance from spawn / 1100 (+1 with a village within 240: he besieges it); the camp
  arrives planted, with banners, a garrison and warp radius as if days old, then grows as any camp. A claimed camp that falls returns after 7 days;
  water or a bed nearby retries in 2. `MAX_CAMPS` is now 6.

* **Rogue summons and Soul Riders (second pass).** Envoy, riders and banner-bearers only exist in the **Overworld and the Nether**. An envoy's trigger:
  a player carrying summoner scrolls, at night (Overworld) or any time (Nether), `helvarRogueChance` per second (Nether x2.5), then a per-player cooldown
  (Overworld 30 min, Nether 15 min). It is raised **for that player** (`GroidQuarry`) and never turns from them (`Elite#quarry`). **Never in a base**
  (`RogueSummon#wild`, also used for the Soul Rider's hunt): not within 48 of the player's bed/anchor; in the Overworld only under open sky on natural
  ground; and not among three or more of a player's works (beds, doors, chests, planks, wool, glass, torches...) within 8 blocks. A **Soul Rider** now rises
  with the envoy's seal, quake, pillar and roar (`RogueSummon#rise`, drawn 1.7x; `/groid helvar soulrider near` to see it).
* **More envoy triggers**: a summoner scroll *held* (either hand) is four times as likely as one merely carried, and **entering a Sanctum** (Jaden's
  `netherexp:sanctum`, by structure piece) sends one at once; the per-player cooldown still holds, and the Sanctum's own candles and chests do not count as a base.
* **Soul-drinking has a cooldown** (`SoulBlows.COOLDOWN`, 2.5 s): after a blow that drinks, the next blows land as ordinary blows (no heal, no brand) until it
  is up. (The Soul Rider's siphon already had its own 8-13 s.)
* **The Soul-Drawn lifts when you get away** (`Brand#tick`): 100 blocks from what holds it (or another dimension, or it is gone), at once. Only our own
  modifier is ever removed, so max health from anything else is untouched; a brand modifier with no record behind it is swept off.
* **Candles**: Helvar answers one candle lit, won or lost in five (`SanctumWatcher.SPEAK_ONE_IN`). Voice lines that cut off at the end were scrapped
  (`c_start4/5/6`, `c_mid3`, `c_fail2`, `c_scorn2`; `HelvarVoice` picks from explicit line numbers).

### 7f. The Entered, and a harder host (Oct 2026, `claude/helvar-soul-clones`)

* **The Entered** (`helvar/clone/`): a player killed by his soul-drinking (a host unit, bearer, envoy, Soul Rider, the Clerk's sentence, or another
  clone) is **entered in his ledger** (`Ledger`, saved: `groid_helvar_souls`, one entry per player, refreshed with the newest gear if entered again).
  The entry is a snapshot (`SoulClone#snapshot`): armour and both hands, **every attribute** (base values and permanent modifiers via
  `AttributeMap#save`, so modded attributes come along; item-granted modifiers return by themselves when the clone wears the gear; `helvar_brand`
  is stripped), the arrows they carried and up to five foods/potions with effects. Config: `soulClones`, `soulCloneStrength` (x health and damage),
  `soulCloneFirstMinutes` (5), `soulCloneHuntMinutes` (15).
* **`SoulClone`** (`HostEntities.SOUL_CLONE`, renderer `helvar/client/SoulCloneRenderer`): a player-shaped mob wearing the player's real skin (tab list, else
  fetched by name), wide or slim body, armour layer, held items, and a faint pale-blue soul layer so it is never taken for the real player. Its attribute
  supplier is the Player's plus every registered attribute, so the snapshot loads whole. **Moveset:** swings the held weapon at the player's attack speed and
  `ENTITY_REACH`, sprints (1.3x), hops into **critical** hits (x1.5 on a falling swing), **raises a shield** (65% of frontal blows, 20-tick cooldown), draws a
  **bow/crossbow** (keeps 6-20 away, shoots the player's arrow type with the weapon's enchants), **eats/drinks** the carried supplies below 45% health, a
  totem in the offhand works (vanilla). It drops nothing (the gear is a copy; drop chances 0). It is exempt from the host's per-blow damage cap
  (`Aggro#hurt`) but still part of his side (hosts do not hurt it).
* **Two ways it comes.** *Hunter:* like an envoy (night in the Overworld, any time in the Nether, wild ground only via `RogueSummon#wild`, risen with the
  envoy's seal/quake via `RogueSummon#rise`), 5 min after being entered and then every 15 while it lives; it takes only its own player and vanishes if they are
  far/elsewhere for 2 minutes (the entry stays, it returns). *Battle:* a host's Standard-Bearer **reads the name** (`Ledger#call`, from `HostDirector#reinforce`):
  after 25 s of fighting and every 40 s, at most `1 + tier/2` clones beside the host; the engaged player's own soul first, in a tier 3+ host any name in the book.
* **Struck out:** killing a clone (anyone) removes the entry: the owner gets Regeneration II 10 s and Resistance 30 s, the killer 60 XP. Dying to it again just keeps
  the entry. Test: `/groid helvar clone enter | hunt | call | free`; `-Pautoshot=clone`.
* **The host is harder.** `HostDirector#harden`, every tier, scaled by `armyHardness`: health +30%/tier, damage +15%/tier, +2 armour/tier, speed +4.5%/tier from
  tier 3 (was 0/25/50/75% health and 0/15/30/45% damage only above tier 1). **Reinforcements** every 20 s (was 28), `8 + 5*tier` at a time (was `6 + 4*tier`), up to
  `5 + 3*tier` waves (was `4 + 2*tier`), and from tier 2 they include Charred Knights, from 3 Revenants and Binders, at 4 mutants and a Mutant Soul Knight
  (`waveKind`). **The Standard's wrath:** below half his health the whole host gets Strength and Speed for a minute (II at tier 3+), a ring of Charred
  Knights and Legionaries rises round him, and the horn sounds. (Not saved: a reload re-arms it.)

### 7g. Camps feed on death, the ledger shows ENTERED, the Rider never loses you (`claude/helvar-soul-clones`)

* **ENTERED.** The Soul Clerk's ledger page shows your name as `ENTERED` (red) while you are in the Ledger, `NOT YET ENTERED` otherwise
  (`CineNetwork.EnteredState`, sent by `Ledger` on enter, strike-out, `free` and login; `ClerkFx#setEntered`).
* **Soul Tithe** (`army/Tithe`): anything that dies (not his own) within a camp's warp (min 24 blocks) is paid to it: a soul stream to the Standard, which heals
  (player 10%, villager 6%, other 3% of its health), its banners x2.5, the garrison within 30 blocks x2, and the camp's age is advanced (player +5 min, villager
  +2, other +20 s). A **player's death** also gives the garrison Strength for 30 s. Take the banners first and fight off its ground.
* **The Rider hunt is relentless** (`SoulRiders#track`, each second, per hunted player): the rider's chunks are kept loaded wherever it is (a 60-tick region
  ticket, radius 2, refreshed), its last position is saved on the player so it is woken after a restart (lost for 30 s with nothing there = gone), it **no
  longer rides off** while its player is online in the Overworld/Nether, and the player hears it from its side every 14 s once it is 60+ away. Past 110 blocks
  it rides the **soul road** (`RiderBoss#soulRoad`): a hop of up to 120 blocks toward you every 12 s, landing ~70 off. Cross a portal and after 8 s it is
  replaced near you with the same health fraction. Still never in a base *at the start* (`wild`); once riding, it walks in.
* **New attacks.** Both use `RiderBoss#lance` (a decal closing in, then a soul-fire lance: 14-18 damage, thrown up, slowed). *Soul Lances* (mounted, 5-34
  blocks, rears): one under you, one where you are running (velocity x18 ticks), a ring of 3 (5 frenzied) round you. *Grave Wave* (knight, 4-20 blocks, faces
  you): a line of lances down the lane he faces, 2 blocks apart, 14-32 ticks after the strike (two lines +-22 degrees when enraged).
* Test: `/groid helvar soulrider far` (rider 360-400 away: watch it hop), `soulrider`, `soulriderclose`, `soulknight`; `/groid helvar clone enter` then find a Clerk.

### 7h. Soul Hounds and the Fetching (`claude/soul-hounds`)

* **The Soul Hound** (`helvar/host/SoulHound`, `HostMobs.HOUND`; `soul_hound` geo/animations/textures under `entity/host`, built by
  `tools/host_mobs/hound.py`, which writes the geo, the animations and both textures: `python3.11 tools/host_mobs/hound.py`). Drawn after a stalking
  skeleton-beast: hunched, an oversized skull with a dropped jaw of blunt teeth and sockets that burn teal, a rotted mane over the neck and shoulders only,
  bare ribs and spine behind it, long knuckled legs, stray bones through the mane, a bone-whip tail. Every face has its own UV at 4 texels per model pixel
  (the atlas is 1024x512); the model is rendered 0.8x. 30 health, 6 damage, speed 0.37, follow range 96. `Ephemeral` (no ledger line, no heat, no tithe).
  **Moves:** the run (it never loses its prey), the **pounce** (3.5-9 blocks, a clear line: coils 8 ticks, leaps, bites at once if it lands on you; 1.5x),
  the cold **bite** (slows 2.5 s), a howl when far. It dies in 18 ticks in a rush of souls and drops nothing.
* **Rider hounds** (`SoulRiders#track`, `army/Hounds`): while a Soul Rider hunts you and is 45+ blocks off, it sends two hounds ahead every 40 s
  (never more than three out for you), out of the ground 38-54 blocks from you; they hunt only you and give up after `riderHoundSeconds` (150).
* **The Fetching** (`army/Fetching`, saved: `groid_helvar_fetching`): each night, a little after dusk, a roll (`fetchingChance`, 0.08), then a cooldown of
  `fetchingCooldownDays` (5, from its start). Helvar says *Fetch me their souls.* (`c_fetch1`, cloned on Modal, one L4 container, 2 takes), the world goes
  dark over 5 s with souls rising all round (client `FetchingFx`: black-green fog 34 blocks out, a dark wash over the world under the HUD, soul particles; **no
  title or banner**), and hounds are loosed: up to `12 + 5 per player` (max 36) running at once, 3 new a second, until `fetchingHounds` (80) are slain
  or the dawn (dusk-to-dawn is time-of-day 13000 to 23000), when the rest burn away. A hound left 80 blocks from every player is put back near one.
  Overworld only; peaceful never. Test: `/groid fetching start | end | status`, `/groid helvar hound`; `-Pautoshot=hound`.

### 7i. The Wisp, and a cooler heat (Oct 2026, `claude/helvar-mechanics-spawn-rate`)

* **Heat.** A Soul Rider now needs **90** heat (`riderMinHeat`, was 20: about 80-90 kills; a Standard-Bearer is 12). Heat **cools** `heatCoolPerMinute` (1) a minute
  (`SoulRiders#cool`). Existing configs keep their old `riderMinHeat`: edit or delete it.
* **The Wisp** (`wisp/Wisp`, `Wisps`, `wisp/client/WispRenderer`; entity `groidcinematics:wisp`, **not his**: `Abilities#helvars` excludes it): a small blue light the
  ledger never wrote down, on the player's side. Canon-by-inference (confirm): it is a soul that was never *entered*. Body = the shape of Jaden's Wisp, recoloured blue.
  It hovers ahead-left of its player, speaks in a **speech bubble** over its head (synced `SAY`; never in chat), is invulnerable and nobody's target.
  **Summoning** (client particles + `size()`): a soul-ring opens on the ground, two helixes of blue flame wind in, it pops out at tick 34 (overshoot, chime). Leaving shrinks it with a puff.
* **When it comes** (`Wisps#warn`, per-kind cooldowns, non-critical kinds share a 25 s gap): a host musters (with a compass point) or materializes, a camp is planted, a Soul Rider or envoy
  rises or a rider is near, your own clone hunts you, heat reaches half and full, hounds (a rider sends them ahead, or the Fetching begins), and after you die (it points to your grave:
  distance and compass, once you respawn). `Kind.urgent` marks what is worth coming for even to a player who sent it away: host arrived, rider, rider near, envoy, clone, hounds, spark,
  creeper behind you, no air.
* **What it does for you:** it **marks** the Standard-Bearer, Binder, Clerk, Drummer and Withered Beast within 34 blocks (Glowing 10 s) with a tip each; a **spark** (Regeneration II, 6 s,
  once per 6 min) when you are nearly dead with something hunting you; a remark if you hold a Summoner Scroll; a cheer every 25 of his you kill; one idle quip now and then.
  **Senses** (`wispSenses`; `Wisps#urgentSenses`): a creeper hissing behind you and drowning (< 3 s of air): both urgent, nothing else (ore, spawner, gear and hunger nags were cut: too chatty).

### 7j. The Wisp's moods, visits and voice (Oct 2026, `claude/wisp-helper-mechanics`)

* **Moods** (`Wisps.Mood`, per player, in the player's NBT: `GroidWispMood`, `GroidWispBond`, `GroidWispOff`): *normal* (default), *fond*, *quiet*, *off*.
  * **Normal:** warns, visits now and then, stays `wispStaySeconds` x 0.4 (40 s). Each visit in which the player clicks it or speaks to it raises their *bond*; the 3rd makes it **fond**.
  * **Fond:** stays `wispStaySeconds` (100 s), chats (2-3 idle remarks a visit, 14-24 s apart, about their surroundings: biome, time, rain, depth, heat), visits twice as often, and its visits
    come with a few more remarks.
  * **Quiet:** a **sneak-click** (or "go away", `/wisp quiet`) sets it at once. Then it only comes for `Kind.urgent`, says its one line, and leaves within ~6 s (`Wisp#brief`, no goodbye, no
    chat, no tips). A click during that visit keeps it for a minute; **talking to it** (chat or `/wisp ask`) makes it normal again. `/wisp on` / `/wisp` too.
  * **Off:** `/wisp off` or "turn off": nothing until `/wisp`, or it is called by name in chat.
  * **Teaching:** the first meeting says how to keep it (click) and send it off (sneak-click); each visit that ends with the player never having interacted says so again (3 times at most,
    `GroidWispHints`; `GroidWispTaught` once they have). Clicking it shows heat and, twice, how to talk to it.
* **Visits** (`Wisps#visit`, every `wispVisitMinutes` = 20, x0.5 fond, x0.8-1.5 jitter, first one 4 minutes into play): when nothing is wrong (not in a fight, hurt in the last 10 s, asleep, swimming,
  gliding, in a cinematic, under a host, a rider or the Fetching) it drops by with one remark; never for quiet/off players. A friend within 16 blocks gets their wisp out too (see banter).
  `/groid wisp call` and the kind names still force a warning.
* **Each player has their own wisp** (`Wisps.LIVE`, owner UUID); what a player says in chat goes only to theirs. Bubbles are seen by everyone near. **Banter** (`WispBanter`): two players' wisps out within 24
  blocks, both idle, strike up a scripted exchange (12 of them, in turn, with each player's name: `{me}`, `{you}`), once per pair per 6 minutes. Test: `/groid wisp banter`.
* **Talking** (`WispTalk`, `WispMind`; **no model, nothing leaves the server**): the text is split into words and matched against cue phrases per *intent* (typos and speech-to-text slips within edit
  distance 1-2 still match, plurals are ignored), the best score wins, a structure or topic named in the sentence is its slot, and `WispMind` answers from the game. Ways in: any chat message
  naming it ("wisp, where is my grave"), any chat while it is **listening** (a small ring of light turns over its head for 25 s after a click or an answer), and `/wisp ask <text>`.
  `WispMind#hear(player, text, named)` is the single entry point, so a speech-to-text service only has to hand it a transcript.
  It does: **come back / leave**, with context (see 7k): "leave", "go away", "get lost", "scram" = it goes and **keeps out of the way until something of Helvar's makes it come, they give it a command or call it back** (mood unchanged;
  `Wisps#setAway`, saved `GroidWispAway`); "shut up", "stfu", "talk less", "only emergencies" = quiet mood (urgent only); "see ya", "gtg", "peace out" = goes for ten minutes; "don't leave" stays; "don't come back" / "forever" = off.
  **Fetch** (`Wisp#errand`, `gather`; 0.2 blocks a tick, and only within `Wisp.REACH` = 20 blocks of you; it never says it is slow): **no cooldown**, it is only fetching what they already have. One trip can be **several things with
  numbers**: "grab em 6 diamonds, 1 nether star and a netherite helmet" (`WispMind#segments`: commas/"and"; a number, "a", "a few", "a stack of", "all"; no number = a stack) from the ground **and your own storage**, nearest first, over
  as many chests as it takes; if short it brings what there is and says so. With no name it decides: "that" = the item you face, "collect", "grab the drops", "pick these up" = it sweeps up every drop near you for up to 45 s (it takes
  the ones lying together in one trip). "Help me pick up gem dust for a while" gathers just those. Names are matched by `WispItems` against registry and display words (so any modded item, typos forgiven; "cabbage" beats
  "cabbage seeds"). If several things tie it asks "which one?" and takes the answer: a name ("the diamond one"), "first"/"second", or "both". Storage (`WispOwned`, saved `groid_wisp_owned`): chests, barrels, shulker boxes and modded
  storage that the player **placed or first opened**, not locked, **not still holding an unopened loot table**; anyone else's is never touched. **WISP!!!** (two or more `!` or all capitals, with nothing else it understands, or "help me"):
  `WispGifts.aid` looks them over: falling -> Slow Falling, drowning -> Water Breathing, burning -> Fire Resistance, under 45% health -> Regeneration II (one effect a minute), and says (and marks, Glowing 8 s) what is after them;
  **where did I die** (`Wisps.grave`, saved on the player: where, when, killer or cause, coordinates, and how long their things last on the ground, 5 minutes), **how am I doing** (health, food, afflictions), **where am I**
  (dimension, biome, depth, facing), **how many times have I died / mobs killed / hours played**, **what is that**, **ping**, **is there a <mob> near me**, and the **favours** (`WispGifts`): the wisp flies into you, then
  - *glow* (Glowing 30 s, blue outline: a team-less player is put in the blue team `groid_wisp` for the duration; cd 150 s), *lantern* (Night Vision 60 s, cd 5 min), *mend* (Regeneration II 8 s, only if hurt, cd 6 min),
    *breathe* (Water Breathing 45 s, cd 8 min), *feather* (Slow Falling 20 s, cd 6 min), *swift* (Speed 25 s, cd 5 min), *cure* ("cure me", "I'm poisoned": clears Poison and Wither, only if they have one; cd 10 min; `WISP!!!` does it too). Cooldowns are per player, saved, and it says how long is left.
  It also answers **heat**, **grave**, **bed/home**, **time** (dusk/dawn), **weather**, **places** (village, ruined portal, outpost, mansion, monument, ancient city; fortress and bastion in the Nether:
  `findNearestMapStructure`, 48 chunks, direction and distance only, 45 s per player), **is it safe**, and one line on each of **Helvar's units** ("more" gives the next). It does not volunteer ore, spawner
  or inventory advice. Something it does not follow gets a "did you mean ...?". Answers are at most 3 short lines, and a bubble stays up `40 + 1.7 x characters` ticks.
  Add a thing it knows: cue lines in `WispTalk`'s static block and a case in `WispMind#answer`.
  Quick check without the game: `javac -d /tmp/wt WispTalk.java && java -cp /tmp/wt com.groid.cinematics.wisp.WispTalk "wisp, is there a creeper near me"`.
* **Voice, not built (design):** the wisp's *own* voice is best baked, not generated live: its fixed lines (about 150) go through `tools/gen_voice.py` like Helvar's, as `.ogg` sound events played at the
  wisp (zero runtime cost; numbers and compass points can be word clips). GroidVoice speaks *as a player*, so a live wisp voice would need a small `speakAt(position, preset, text)` added to
  GroidVoice. Hearing the player: SVC's server plugin API gives each player's microphone packets; only while the wisp is **listening** (after a click or "wisp" in chat) would they be decoded and
  sent as a short clip to a small speech-to-text service (whisper.cpp `tiny.en`/`base.en` on CPU beside the server, or Vosk with a vocabulary of the cue words), whose transcript goes to
  `WispMind#hear`. Nothing is recorded outside the listening window.
* **7k. Smarter, and more alive** (Oct 2026): 
  * **Context** (`WispMind.Memory`, per player): it keeps the last thing asked and its parse, so "again" / "one more time" repeats a fetch, favour, ping or joke; after "which one?" the next words answer it; after a "did you mean...?" a "yes" runs
    it; a few words after a fetch ("and 2 iron ingots too") carry on with it; a place named in a sentence is understood as the place. Three insults in two minutes and it goes off to sulk for five.
  * **Slang** (`WispTalk`): "ayo", "yo", "oi", "wsg", "heyyy"... are hellos ("AYO WISP" is **not** a shout: only `WISP!!!`, two or more `!`, or HELP in capitals is an alarm); "lol"/"lmao" laugh back; yes/no/ok/aight/bet; compliments, insults,
    smalltalk (do you sleep, are you scared, can I pet you, tell me a secret, what's your story...: 20 topics in `WispMind.CHAT`), jokes (12).
  * **Places it remembers** (`WispSpots`, saved on the player, 3 at most, 30 s between saves): "remember this spot as camp" (or "remember my base", "this is my base", with no name it is "spot 1"), "where is camp" / "how far is camp" / "take me to camp" (direction,
    distance, and above/below; or which dimension), "what places do you remember", "forget camp". A place's name beats "home" or a structure if it is named.
  * **Alive**: when it is out it **chips in on chat that is not for it** (`WispMind#overhear`: lol, rip, creeper, diamond, ugh, gg, lag, nether, Helvar, hungry, boss, bored...; at most once in 45 s; never if quiet/off), **remarks on what just happened**
    (`Wisps#remark`: a diamond or ancient debris mined, a run of six kills, a big fall, waking in the morning, an advancement; 1-5 minutes apart, only if it is out, or a fond player's wisp may come for it) and its idle talk is about what they are
    holding, wearing, carrying (a full inventory), how hungry they are, the light level, height, the time and the biome (30 idle lines and many more observations). Banter between two players' wisps has 20 scripts.
  * **Autonomy, only while it is out** (`Wisps#autonomy`, once a second; each on its own favour's rest): it still does as told ("wisp, ..."), but need not be asked: it **cleans poison/wither**, **patches them up under 40% health** (Regeneration II, the *mend* favour), gives
    **water breathing** when they are drowning, lends its eyes (**night vision**) deep in the dark with no sky and no light, **marks the nearest hostile that has picked them out** (Glowing 8 s; a line once in 90 s), gives Fire Resistance / Slow Falling when they
    burn or fall far (`WispGifts.autoAid`, once a minute), and **sweeps up the drops** a second or two after a kill (not what they threw: `Wisp#gather(.., self=true)`, silent). **Away, it sleeps**: none of this, no visits, no remarks, until it must warn, they need a heal
    (nearly dead: `Kind.SPARK`, fight or no fight), or they call it ("wisp", "come back", a click).
* Config: `wisp`, `wispStaySeconds`, `wispVisitMinutes`, `wispSenses`, `heatCoolPerMinute`. Commands (any player): `/wisp`, `/wisp on|chatty|quiet|off|status`, `/wisp ask <text>`, `/wisp trace [lines]` (dev: what it last read and said; `-Pwisptrace` also writes `run/logs/wisp_trace.log`), `/wisp resync` (op: merge `kubejs/exported/boss_kills.json` again). Test:
  `/groid wisp call [muster|host|rider|envoy|clone|warm|hot|camp|hounds|standard|binder|clerk|drummer|beast|spark|air|creeper|...]`, `/groid wisp read`,
  `/groid helvar heat <n>`; `-Pautoshot=wisp` (its comings) and `-Pautoshot=wisptalk` (asking, sending it away, the urgent visit, calling it back; world `wisp_test`) and `-Pautoshot=wisptalk2` (slang, several things from a barrel, which-one, drops, places, cure, leaving not for good).

### 7k. A deadlier Soul Rider, and a Wisp that does more on its own (Oct 2026, `claude/wisp-soul-rider-improvements`)

For players with ~400 armour, 100 health and no fear of anything. Everything the Rider (mounted) and the knight land is now **soul-tearing**
(`RiderBoss#rend` -> `SoulBlows#tear`): a share of the victim's *maximum* health as true damage (armour, Resistance, enchants do not turn it), **after all absorption
(hearts and the effect) has been destroyed**. Within 48 blocks of a rider absorption cannot be held at all (`RiderBoss#burnAbsorption`, every 4 ticks). The drink
(channel) is true damage too and strips absorption on every sip.

* **Toughness.** Rider 1500 HP, knight 2000 (were 420 / 520). **No blow takes more than 4% of a rider's health** (`RiderBoss.HIT_CAP`). Poise/interrupt thresholds scaled up;
  cooldowns shorter (frenzied below 50%). A fourth roar for the mount at 12% (shades + 20 lances), a **last stand** for the knight at 20% (roar, cooldowns x0.5).
* **Shared workings** (`RiderBoss`): **rain** (`soulRain`: 11-20 lances over ~4 s, the first on you and the second where you are running), **well** (`well`: a ring that drags
  everything in for ~2.5 s then bursts, 25% max health; be airborne when it bursts), **brand** (`brand`: 6 s, quickening heartbeat, detonates for 34% max health unless the
  rider is **staggered** first; the player is told).
* **Rider only:** the **circling** (gallops a ring of 11-16 round you for 3.6 s, soul fire in its wake, a lance marked on you every second, then breaks in as a charge),
  the **hollow** (stamp: a well on you, and one where you are going when frenzied), the **dirge** (rears, rain), the charge **doubles back** when frenzied.
* **Knight only:** the **gravefall** (crouches, leaps, lands on the ring drawn on you; airborne dodges it), the **shade step** (vanishes, invulnerable, a mark opens behind
  you, he cuts from it 0.3 s after emerging), the **backhand** (after the overhead, if you ran in to the opening, the flail comes back across), the **maw** (well at your feet), brand, and rain
  when enraged.
* **Numbers** are fractions of max health: trample 22%, reap 20%, lunge 18%, kick 6%, lances 7-12%, whirl 22%, overhead 26%, hook 8%, riposte 16%, gravefall 25%, shade cut 24%.
* **Animations** (`tools/host_mobs/anims_rider.py` / `anims_knight.py`, built by `build2.py soul_rider soul_rider_knight`): rider `brand`, `stomp`; knight `leap`, `shade`.
* **Wisp.** New kinds `BRAND`, `WELL`, `ABSORB`, `RIDERDOWN` (all urgent/critical); it keeps a hunting rider glowing within 48 blocks; `WispReactions` (new) remarks on a new dimension,
  rare crafts, a tool breaking, a totem popping, level milestones, a tame, a boss or the knight falling, soul debt, nearly-broken gear, a full pack, an empty stomach; it overhears
  more topics (rider, gapples, totems, armour, lava, villagers, raids...) every 25 s, and offers help after an unanswered question. Test: `-Pautoshot=riderfight`.

### 7o. The Pale Rider (Oct 2026, `claude/wisp-soul-rider-improvements`)

When a player's heat is at least `paleRiderMinHeat` (200; heat caps at 400) at the moment a rider is sent, it is the **Pale Rider**: the same `soul_rider`
(and, once felled, `soul_rider_knight`) body flagged pale, not a new entity. `RiderBoss#makePale` sets the persistent tag `GroidPale`, a synched flag (the
client draws it), and permanent attribute modifiers (health `paleRiderHealthMultiplier`, damage `paleRiderDamageMultiplier`, speed +12%). The flag is saved;
`tickBoss` re-applies the modifiers after a reload. The knight inherits it (`SoulRider#dismount`), and it follows its player through a portal pale.

* **Meaner:** everything it tears is x `paleRiderDrainMultiplier` (`rend`, the drink); frenzied below 70% not 50%; its moves recover 20% sooner; the roars
  also rain 6 more lances and raise 4 shades; it sends 3 hounds at a time with 5 out (Soul Rider: 2 and 3); its hitbox and model are 25% larger
  (`getDimensions`, `KeptRenderer#render`); ash and soul-light trail it; named "The Pale Rider" / "The Pale Knight" with a white bar. Cooldown after one:
  `paleRiderCooldownMinutes` (60).
* **Looks:** `textures/entity/host/soul_rider(_knight)_pale(.png|_glowmask.png)`, generated from the standard textures (lifted and cooled; glow white-green).
  `KeptRenderer#model` swaps the texture when `isPale()`.
* **The omen** (`CineNetwork.PaleOmen(strength)` to the hunted player only; `client/PaleOmenFx`): a hard screen shake, a cold flash, the fog closes to 26
  blocks and goes ash-black, a dark wash, falling ash and rising souls, heartbeats. It gathers in 2 s, holds for ~20% of its 18 s, then **lifts** (two more
  rumbles as it thins). A toll (`RiderBoss#toll`, strength 0.5, shorter and lighter) plays on each roar and when it follows a player through a portal.
  `paleRiderOmen` turns the screen effect off.
* **Wisp:** `PALEHEAT` (heat crosses the threshold: "he'll send the Pale one"), `PALE` (sent), `PALENEAR` (within 48), a different reaction when its knight
  falls, heat readout "Blazing...", threat line, and `pale` lore / `hears(...)` answers.
* **Test:** `/groid helvar palerider`, `/groid helvar palerider near`, `/groid helvar omen`; `-Pautoshot=palerider`.
* Open: a Pale Rider has no cutscene or Helvar line, and no unique drop (the knight drops what a Soul Rider's does).

## 8. Testing

```
/groid helvar face | ledger | banner | rogue | say <start|mid|win|fail|rise>
/groid helvar candle <place|lit|done|lost>           # a Treacherous Candle 3 blocks ahead, walked through its beats
/groid helvar host spawn [tier] | warn | camp         # whole army ahead | a host musters | a camp planted where you look
/groid helvar host unit <legionary|archer|standard|drummer|binder|clerk|cav|zombie|mutant|ossuary|mknight|charred|revenant|beast|bearer|banner>
./gradlew runClient -Pautoshot=lore    # face, bearer + escort, ledger, Sanctum candle, rogue rise (flat world lore_test) -> run/screenshots/lore_*.png
./gradlew runClient -Pautoshot=host    # host marching, every unit rising and fighting, one ledger taking three souls, a camp's banners and Standard (flat world host_test) -> host_*.png
```
`cinema/dev/LoreShots` is the script (steps via `AutoShot.step/wait/cmd/grab`). `-Pautoshot=hostfx` shoots one unit at a time (binder, mutant, charred, revenant, mknight, ossuary), nine frames each, to look at grasps, draws and zones (`fx_<unit>_a..i.png`).
Delete `run/saves/lore_test` or `host_test` before a run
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

* **Wisp mishearing and clicks (0.38.1).** A garbled voice line no longer loops: a "did you mean...?" guess is asked at most twice (`Memory.guessTries`), "which one?" at most twice (`pendTries`, then "name the exact item"), and after the help hint and one "I can't make that out" it stays in the conversation from an honest "I've got nothing" ladder that changes flavour as the run goes on (`WispMind.lostSays`, cycled by `lost`; it never goes silent any more, and `lost` only resets on a recognised intent). The Wisp is not pickable (ToroHealth, which lists whatever the crosshair is on, never shows it); `client.WispClicks` finds a right-click along the player's look at the wisp's drawn position and sends `WispClick`, handled by `Wisp#click`.

* **Wisp: following fast, cyan, timers/recipes/nudges (0.40.0).** The Wisp measures its player's speed (`ownerSpeed`, blocks/tick, smoothed) and scales with it: it is held in orbit out to 3 + 5 x speed blocks, flies back at up to `CATCH_MAX + 1.6 x speed`, and is put beside them if they have outrun it (> 14 + 10 x speed away at speed > 0.8), so elytra and fast mounts no longer leave it behind. Its default colour (`WispColor.BLUE`, still the saved name) is now the cyan of Jaden's Nether Expansion wisp (`textures/entity/wisp.png` is that texture; "blue"/"cyan"/"teal"/"aqua" all pick it). `WispHelp`: *timers* ("remind me in 10 minutes to eat", "set a timer for 90 seconds", "what timers do I have", "cancel my timers"; up to 6, kept in player data `GroidWispTimers` on the overworld clock, always go off, even if it was asked to be quiet), *recipes* ("how do I craft an iron pickaxe": crafting recipe with what the player has of it, or the furnace/smoker/campfire recipe), and *nudges* every 4 s checked (a tool/armour with <= ~7% durability left; hunger with and without food in the pack; each at most every 4-5 minutes and switched off by "stop warning me").

* **Wisp help is spoken (0.42.3).** "Wisp, help" no longer writes to chat: `WispGuide#talk` returns the Wisp's own bubble lines, a four-line tour, or one or two parts of it for "help fetching / favours / places / chests / bosses / timers / habits / tricks". Add a part by adding a `Section` (title, keywords, short lines).

## Boss trophies (0.105.0)

One placeable statue per boss, registered by Groid World (`trophy/Trophies`, ids `groidcinematics:<mod>_<entity>_trophy`) from
`groid_trophies.json`; `tools/gen_trophies.py` writes that table and every model (Forge OBJ), texture and loot table. Until 0.105.0 they
were KubeJS blocks (`kubejs:<id>`, startup_scripts/boss_trophies.js, built by trophy_tools/export_blocks.py from the website's model
exports): `gen_trophies.py migrate` moved those 66 over unchanged, and `Trophies.remap` turns every `kubejs:<id>` a world holds into ours.
New ones come from the boss's own model in Blockbench (`gen_trophies.py add ... --geo | --java | --citadel [--part <bone>]`): Paimon
(geo, the True Paimon's texture), Evolved Dagonzilla (Citadel) and a rebuilt Tremorzilla (Citadel) are their heads only (`--part head`);
rows built that way carry `built` and a later `migrate` leaves them alone.
- Given by boss_rewards.js on every kill. A soloist's trophy instead carries `BlockEntityTag{Soloist, SoloMs}` and is gilded: a gold
  sheen over every face and a gold glint sweeping across it (`TrophyGold`; textures/misc/trophy_gold_glint.png, drawn by gen_trophies),
  placed (`TrophyGlintRenderer`) and as an item (`TrophyItemRenderer`: every trophy item model is builtin/entity so the mod draws it),
  plus gold motes rising off a placed one. The tooltip names the soloist and time; the block entity keeps both and the loot table copies
  them back on break.
- The HUDs name a boss by its trophy ("Paimon", where his entity's own name is his Echo's: `Trophies.bossName`).
- Right-click a placed trophy (sneak places against it): the boss's sound and two particles (what trophy_effects.js did), and top right
  for 8 s every player's record against that boss (`TrophyStats` / `TrophyStatsHud`: kills from boss_kills.json, fastest fight and solo
  time from boss_fights.json; soloists first). Right-click air still wears it (kubejs trophy_heads.js).
- The pack's side (`gen_trophies.py pack <pack dir>`) must ship with the jar: boss_rewards.js gives the new ids, trophy_heads.js knows
  them, and boss_trophies.js, trophy_effects.js and the kubejs trophy assets move to kubejs/.trophies_moved/.
- Dev: `./gradlew runClient -Pautoshot=trophies`.

## Solo bosses (0.104.0)

Soloing a boss = landing the kill and dealing >= 95% of the fight's damage (`participants[name].share` and `finisher` in `kubejs/exported/boss_fights.json`).
- Reward (`kubejs/server_scripts/boss_rewards.js`, `SOLO_SHARE`): a named Soloist Sigil (`kubejs:solo_sigil`, `startup_scripts/solo_sigil.js`, NBT `SoloBoss`) and a server-wide line. Needs a full restart (startup script).
- HUD (`solo/SoloBoard` + `solo/client/SoloHud`): not up the whole fight. Within 48 blocks of a soloed boss that is being fought (`groid_last_hit` on its persistentData, stamped by boss_rewards.js, within the last 30 s), "Soloed by" slides in top left and holds 8 s; it slides in again for 6 s when the fight ends (boss dead or quiet 30 s) or the player walks out of range. Its clock stops during cutscenes. Rows: face, name, "Best time" (fastest solo, mm:ss:ms; `durationMs`, else `durationSeconds`, "--:--:---" when untimed), ranked fastest first; names shimmer gold, silver, bronze, then white (0.104.3). Since 0.104.4: faces are the players' real skins (tab list when online, else fetched by uuid from Mojang, retried a minute later on failure); the panel has a dark underlay; medal rows get a pulsing rank-colored backdrop, accent bar, framed face with a glint running round it, rank number and a bold rippling name; gold also has a rippling time and sparkles (silver fewer).
- Fight result (`SoloBoard` + `solo/client/FightResultHud`, config `fightResults`, 0.104.3): every fight newly logged in the fight log tells each of its fighters (the qualified `participants`) their fight time, and their damage share when two or more fought; a solo gets a big gold "SOLOED" punch-in (challenge sound) with time and share under it. Sent 5 s after the fight is logged, or 2 s after the player's last cutscene ends if one is playing; the first read after a restart only marks old fights as seen.
- Config `solo`: `soloHud`, `soloFile`; the 95% is fixed (`SoloBoard.SHARE`, `SOLO_SHARE` in the script); `soloFile` is the fight log path, relative to the game dir.
