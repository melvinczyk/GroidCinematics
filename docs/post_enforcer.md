# After the Enforcer: Helvar takes notice

Design proposal (branch `claude/post-enforcer`, Oct 2026). **Built in 0.53.0 (branch `claude/post-enforcer-2`): Regard, 1 (the Eye), 2, 6, 9, 11, 19, 21, 22, 24**, marked **BUILT** below; see
"What was built" at the end. Everything else is still a proposal. Canon is `lore/GROID_LORE_BIBLE.md`;
how the existing systems work is `docs/world_mechanics.md`.

## Why the world should change

The Hadean Enforcer was Helvar's own lock on Ignis's gate: kept, not killed, chained under a Treacherous Candle for a door no one would open
(bible §6.4). A player who breaks that lock has shown the clerk that the living can undo his files. So Helvar stops treating them as
"not yet entered" background and starts **reading** them. This is the pack's first real turn in the war with him.

**Note on the eye.** In the code, the huge sky eye that says *"I see all."* is the **Obliterator's** (Dragon's-death scene, `ObliteratorFreedScript`,
green/flame, Legendary Monsters). It is not Helvar's. Helvar's sigil is **a closed eye over a key** (bible §III.2.3), and he speaks aloud only five times
outside his arena. The right post-Enforcer move is therefore not a second "I see all" but **his closed eye beginning to open**: cold blue, silent, never
speaking. The two eyes should look and sound different so players can tell who is watching.

## The state: Regard

`Regard` is a world flag, set when a Hadean Enforcer dies (`LivingDeathEvent` in the `hadean` compat package), saved like `Fetching.Data`
(`groid_helvar_regard`), with a dev toggle `/groid world regard on|off|status`. Every mechanic below reads it. Per-player **heat** (already exists, capped at 400)
decides how hard *that player* is read; Regard decides how much of the world is reading at all. Peaceful difficulty is never affected.

## Mechanics

Each line: **what it is**, canon hook, what it builds on. ✔ = reuses an existing system (cheap); ★ = new art or a new mob.

### The sky and the air

1. **The Eye Opens** ★ **BUILT (changed: see below).** At night the sigil's closed eye fades into the sky over the horizon, blue and the size of the moon. It opens a slit over a minute, turns
   toward the nearest player under open sky, and closes. Rare at low heat, nightly at high heat. Silent. Client: `RenderLevelStageEvent` sky pass like `HelvarBannerRender`;
   model the sigil texture `helvar_flag.png`. (Blockbench is not needed; it is a textured quad.)
2. **Read under open sky only.** **BUILT (changed).** The Eye cannot see a player with a solid roof, deep water or thick leaves above. Heat gain and Eye attention halve under cover.
   This is the counterplay and it makes bases, tunnels and boats matter.
3. **Candle lean.** While the Eye is open, soul torches, soul lanterns and soul campfires within 32 blocks flicker toward the player and gutter for a second
   (bible §II.6.3 "soul candles gutter", now tied to the Eye). Pure effect, no block changes.
4. **The Blue Hour.** Dusk gains a slate-blue tint and a short fog pull when Regard is on, as the Eye rises. ✔ client fog hooks from `FetchingFx`.
5. **Held breath.** For ~8 s while the Eye is open, ambient sounds (birds, cave noise, crickets) are ducked and a single low drum answers from far off. ✔ drums in `army/Drums`, `CineSound`.
6. **Ledger dawn.** **BUILT.** At dawn, faint blue lines of script drift across the cloud layer for a minute, a count of the "kept" that night, never a name. Atmosphere, no gameplay.

### The host and the hounds

7. **Quickened host.** Host musters roll twice as often (`helvarHostChance` x Regard multiplier) and start one tier higher. ✔ `HostDirector`.
8. **The Fetching, widened.** `fetchingChance` x3 and cooldown halved while the Eye is open that night; more hounds per player; a Fetching can start on a night the Eye opened at dusk. ✔ `Fetching`, config only plus a multiplier.
9. **Scent trails.** **BUILT (only while the Eye is open).** At night, a player under the Eye leaves faint blue footprints that hounds track. Water, rain, or standing in a soul-fire ring breaks the trail. Gives walking-away a cost and a clever counter. ✔ `SoulHound#prey`, `SoulFx`.
10. **Kennels.** Camps (`army/Camps`) at strength 2+ gain a kennel: a few hounds on a leash around the Standard that wake when a player comes within 40 blocks. ✔ hounds exist; new camp entry.
11. **Heralds and Edicts.** **BUILT.** A Herald (an existing host unit with a scroll) walks into a village, reads an Edict aloud (subtitle), and the next night the village is on the host's march list. Killing the Herald before it finishes cancels it and drops a readable Edict. ✔ `HostEntities`; Edicts are documents (bible §II.7.2).
12. **Sworn villages.** A village taken by the host flies Helvar's banner and gets a small undead spawn bonus until the next host there is beaten (bible mechanic 2). Villagers return over a few days after. ✔ banner render exists.

### Heat, Release and counterplay

13. **Release (the cycle's answer).** The bible's #1 mechanic, now worth building: kills with a Rooted weapon release a rising wisp and drop a Rested Soul that **cools heat** by a fixed amount and grows crops. Lets a player undo what the Eye is reading. ✔ `cool` in `SoulRiders`; Farmer's Delight Rich Soil for the coat (optional dep).
14. **Gathering souls.** Echo-bound boss respawns show souls gathering for a minute in the arena; throw a Rested Soul in to delay it (bible mechanic 4). The Enforcer's own arena is the first place this shows. ✔ Entity Respawner.
15. **The Binders.** A player carrying boss Summoner Scrolls is visited at night by a Binder in Helvar's colours, who drops Ledger Pages (bible mechanic 3). Regard raises the chance. ✔ `RogueSummon` pattern.

### Ignis, the Nether and the gate

16. **The gate has no keeper.** The Enforcer's antechamber stays empty for 7 in-game days, then Helvar "replaces the lock": a chained **Warden of the Gate** (a reskinned kept or Soul Knight, tougher, no speech) rises under the blue candle. Fighting it is optional and pays a Ledger Page. ✔ `RogueSummon#rise` pattern, ★ reskin.
17. **The legion is let go.** The Enforcer's death frees his Smashers, Blasters and Flame Guardians (canon: "his legion is let go"). Their souls drift out of the Burning Arena hall as pale lights and fade at dawn; a Rested Soul thrown at one lets it rest for good and drops a lore line. ✔ SoulFx particles, Wisp-style entity or particles only.
18. **Cold candles, harder relights.** Sanctum Treacherous Candles (`SanctumWatcher`) now start with +25% wave size while Regard is on, and Helvar's `c_*` pool gains a few lines that acknowledge the Enforcer ("The gate has a hole in it."). Lines stay subtitle-only until recorded. ✔ watcher, ★ lines.
19. **The King stirs.** **BUILT.** Rare ash-fall and a distant red pulse in the Nether sky. Ignis is **not** awake (the Sanctums still hold him); this is only a sign the Enforcer's last word, "tell the King the gate held", has reached something. No mobs, no mechanic.

### Players, the Wisp and the record

20. **The Wisp notices.** A new `Wisps.Kind.EYE`: the Wisp warns when the Eye opens toward you ("He is looking this way.") and tells you the nearest cover. Fits a soul Helvar never wrote down. ✔ `Wisps`, `WispMind`.
21. **Second reading.** **BUILT.** A player who dies under the open Eye has their clone (`SoulClone`) rise at the next dusk at the death site instead of an unrelated moment. ✔ existing clone, retimed.
22. **Dreams of the ledger.** **BUILT (the bible's "The Ledger" dream).** On waking after an Eye night, a short wordless vignette: a page with the player's name half written. At most one a night, once per dream (bible §II.7.4). ★ scene.
23. **Documents.** New Edict set found in the Burning Arena vault and Sanctums: *Notice of Vacancy* (the lock is gone), *Muster Order*, and the Enforcer's last report. Chronicle gains a page: "The gate held." ✔ document pipeline in the bible.
24. **Quotes and tips.** **BUILT.** Death and loading quotes (`quotes.json`) switch to a post-Enforcer pool when Regard is on. ✔ data only.
25. **Roll call.** At midnight under the Eye, a distant wordless chant of names (a drum pattern and low voices, no clear words), once a night. ✔ `HelvarVoice`/`CineSound`, ★ audio.

## What would be built first

A thin vertical slice that proves the idea without new art: **Regard flag + `/groid world regard`**, the **Eye Opens** (1) with **read-under-open-sky** (2),
**Candle lean** (3), **Quickened host** (7), **Fetching widened** (8) and **The Wisp notices** (20). Everything else lands in later releases once the flag and the Eye exist.

Open question for the pack owner: should the Eye ever be a one-time scripted moment (a scene when the Enforcer dies) before it becomes a recurring sign? The bible
favours "felt, not heard", so the first appearance would be the only time it is shown in full.

## What was built (0.53.0)

Code: `helvar/eye/*` (server), `helvar/client/EyeFx`, `LedgerDawnFx`, `DreamFx`, `KingStirFx`, `lore/client/LoreQuotes`. Config section `postEnforcer`; every number below is also a live command.
`/groid world` (ops): `regard on|off|status`, `eye start|end|status|config|enabled <bool>|chance <0-1>|seconds|heat|cover|banners|hounds <n>|regardrequired <bool>`,
`dawn`, `king` (anyone in the Nether) / `king preview`. `/groid helvar dream|herald|edict`. Tests: `-Pautoshot=eye` (`eye_*.png`).

* **Regard.** Set by any Hadean Enforcer's death (`HadeanDirector#onDeath`; it used to be only when his death scene could start, so a far or odd kill left every mechanic below off forever), and on login for a player whose kill statistics include an Enforcer (`#onLogin`, for worlds where he fell before 0.53.0). Saved, told to clients (the quotes change). `regardRequired` (default on): off, every mechanic
  below runs without it.
* **The Eye (1, 2, 9).** Rolls once a night after dusk, `eyeChance` (0.25); open for `eyeSeconds` (240) or until dawn; silent. *Changed from the proposal*: it is not a moon-sized sigil. Client
  (`EyeFx`): the sky goes dark, dark blue, fog closes to ~46 blocks, the world dims, a constant tremor and rumbles, and over the whole sky (drawn after the sky, camera-relative, so it
  moves with the player) an eye as wide as the horizon opens over fourteen seconds: lens, pale veins, ringed iris, slit pupil, geometry only. Unseen, the iris searches; seen, it locks on,
  the pupil narrows, a heartbeat starts, and a cold light falls from above. Server (`Eye`): a player with fewer than `eyeCover` (3) solid blocks overhead (`canOcclude`: glass, leaves, water do
  not count) is **seen**: +1 heat every `eyeHeatTicks` (10), soul-lights round them, two banner-bearers (zombie/skeleton/husk, `Bearers.raise`) every `eyeBannerSeconds` (20, up to seven alive, they
  puff at the Eye's end), and a **scent-hound** every `eyeHoundSeconds` (80) set on their footprints. Footprints (blue dust) are laid while seen on dry ground; water, rain, or soul fire within 3
  blocks breaks the trail. A hound far from its prey follows the prints (`SoulHound` asks `Eye#sniffing`), within 26 blocks it hunts. Wisp: `EYE` (the panic) and `EYESEEN` (first time seen).
* **Wisp and voice around the Eye.** The Wisp panics six seconds *before* the sky opens (`EYE`), hanging 4.8 blocks out in front of the player (`Wisp#alarmScared`, so its bubble can be read) with a
  trembling `SCARED` emote; the first time the Eye sees you it says so again (`EYESEEN`, nine seconds in). Helvar says "I see you." (`c_eye1`, recorded) only when the Eye finds a player who had been
  out of sight for 10 s, and not again for 90 s. No post-Enforcer mechanic puts text on the screen except the voice's own subtitle and the dream's name: the Wisp does the telling (the Herald's Edict included).
* **Second reading (21).** A player who dies while the Eye is looking at them is entered in the ledger (`Ledger#secondReading`) and the clone rises at the next dusk where they fell (saved).
* **Ledger at dawn (6).** Every one of his that falls at night is counted (`Dawn#kept`, from `Bearers#ledger`). At the dawn after, if any fell or the Eye opened, script and a tally in fives
  drift over the clouds for a minute (`LedgerDawnFx`). A night slept through shows it on waking.
* **Dream (22).** Waking after an Eye night: the bible's "Ledger" dream, wordless: a page, the player's name half written, still wet (`DreamFx`). One a night.
* **Heralds and Edicts (11).** `Herald`: some nights (`heraldChance` 0.2) a Herald (a Kept Legionary, passive) walks to a village bell near a player and reads the bible's Edict on the Undead Army
  as subtitles (14 s). If it finishes, the village is marched on the next dusk (`HostDirector#musterAt`). Kill it first: the reading breaks and it drops the Edict as a written book.
* **The King stirs (19).** In the Nether, about every `kingStirMinutes` (25), 50 s of violent shaking, thick ash, a slow red pulse; the Wisp (`KING`) says it is only a sign (Ignis is not awake).
* **Quotes (24).** `lore/quotes_regard.json`, used on the death/loading screens while Regard is on. **The wording is new (mostly drawn from existing Edicts and the Enforcer's last word): pack owner to review.**
* Not built: 3, 4, 5, 7, 8, 10, 12-18, 20, 23, 25 (the Wisp's `EYE` lines cover the core of 20).

**Nightly rolls (0.67.1).** The Eye, the Fetching and the Herald each roll once a night, from sunset (12000), before beds work (12542). A roll is only spent once someone can be its target (a player in the Overworld; for the Herald, one under open sky with a village within 140 blocks, looked for every 10 s). A hit marks the night: the Eye opens and the Fetching begins at 13500, and until then and while they run, beds refuse ("You may not rest now"); a walking Herald does the same. So a night can no longer be slept away before it rolls. The pending night is saved (`pendingDay`).
