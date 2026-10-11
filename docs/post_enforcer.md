# After the Enforcer: Helvar takes notice

Design proposal (branch `claude/post-enforcer`, Oct 2026). **Nothing below is built yet** except where marked. Canon is `lore/GROID_LORE_BIBLE.md`;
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
(`groid_helvar_regard`), with a dev toggle `/groidlore regard on|off|status`. Every mechanic below reads it. Per-player **heat** (already exists, capped at 400)
decides how hard *that player* is read; Regard decides how much of the world is reading at all. Peaceful difficulty is never affected.

## Mechanics

Each line: **what it is**, canon hook, what it builds on. ✔ = reuses an existing system (cheap); ★ = new art or a new mob.

### The sky and the air

1. **The Eye Opens** ★. At night the sigil's closed eye fades into the sky over the horizon, blue and the size of the moon. It opens a slit over a minute, turns
   toward the nearest player under open sky, and closes. Rare at low heat, nightly at high heat. Silent. Client: `RenderLevelStageEvent` sky pass like `HelvarBannerRender`;
   model the sigil texture `helvar_flag.png`. (Blockbench is not needed; it is a textured quad.)
2. **Read under open sky only.** The Eye cannot see a player with a solid roof, deep water or thick leaves above. Heat gain and Eye attention halve under cover.
   This is the counterplay and it makes bases, tunnels and boats matter.
3. **Candle lean.** While the Eye is open, soul torches, soul lanterns and soul campfires within 32 blocks flicker toward the player and gutter for a second
   (bible §II.6.3 "soul candles gutter", now tied to the Eye). Pure effect, no block changes.
4. **The Blue Hour.** Dusk gains a slate-blue tint and a short fog pull when Regard is on, as the Eye rises. ✔ client fog hooks from `FetchingFx`.
5. **Held breath.** For ~8 s while the Eye is open, ambient sounds (birds, cave noise, crickets) are ducked and a single low drum answers from far off. ✔ drums in `army/Drums`, `CineSound`.
6. **Ledger dawn.** At dawn, faint blue lines of script drift across the cloud layer for a minute, a count of the "kept" that night, never a name. Atmosphere, no gameplay.

### The host and the hounds

7. **Quickened host.** Host musters roll twice as often (`helvarHostChance` x Regard multiplier) and start one tier higher. ✔ `HostDirector`.
8. **The Fetching, widened.** `fetchingChance` x3 and cooldown halved while the Eye is open that night; more hounds per player; a Fetching can start on a night the Eye opened at dusk. ✔ `Fetching`, config only plus a multiplier.
9. **Scent trails.** At night, a player under the Eye leaves faint blue footprints that hounds track. Water, rain, or standing in a soul-fire ring breaks the trail. Gives walking-away a cost and a clever counter. ✔ `SoulHound#prey`, `SoulFx`.
10. **Kennels.** Camps (`army/Camps`) at strength 2+ gain a kennel: a few hounds on a leash around the Standard that wake when a player comes within 40 blocks. ✔ hounds exist; new camp entry.
11. **Heralds and Edicts.** A Herald (an existing host unit with a scroll) walks into a village, reads an Edict aloud (subtitle), and the next night the village is on the host's march list. Killing the Herald before it finishes cancels it and drops a readable Edict. ✔ `HostEntities`; Edicts are documents (bible §II.7.2).
12. **Sworn villages.** A village taken by the host flies Helvar's banner and gets a small undead spawn bonus until the next host there is beaten (bible mechanic 2). Villagers return over a few days after. ✔ banner render exists.

### Heat, Release and counterplay

13. **Release (the cycle's answer).** The bible's #1 mechanic, now worth building: kills with a Rooted weapon release a rising wisp and drop a Rested Soul that **cools heat** by a fixed amount and grows crops. Lets a player undo what the Eye is reading. ✔ `cool` in `SoulRiders`; Farmer's Delight Rich Soil for the coat (optional dep).
14. **Gathering souls.** Echo-bound boss respawns show souls gathering for a minute in the arena; throw a Rested Soul in to delay it (bible mechanic 4). The Enforcer's own arena is the first place this shows. ✔ Entity Respawner.
15. **The Binders.** A player carrying boss Summoner Scrolls is visited at night by a Binder in Helvar's colours, who drops Ledger Pages (bible mechanic 3). Regard raises the chance. ✔ `RogueSummon` pattern.

### Ignis, the Nether and the gate

16. **The gate has no keeper.** The Enforcer's antechamber stays empty for 7 in-game days, then Helvar "replaces the lock": a chained **Warden of the Gate** (a reskinned kept or Soul Knight, tougher, no speech) rises under the blue candle. Fighting it is optional and pays a Ledger Page. ✔ `RogueSummon#rise` pattern, ★ reskin.
17. **The legion is let go.** The Enforcer's death frees his Smashers, Blasters and Flame Guardians (canon: "his legion is let go"). Their souls drift out of the Burning Arena hall as pale lights and fade at dawn; a Rested Soul thrown at one lets it rest for good and drops a lore line. ✔ SoulFx particles, Wisp-style entity or particles only.
18. **Cold candles, harder relights.** Sanctum Treacherous Candles (`SanctumWatcher`) now start with +25% wave size while Regard is on, and Helvar's `c_*` pool gains a few lines that acknowledge the Enforcer ("The gate has a hole in it."). Lines stay subtitle-only until recorded. ✔ watcher, ★ lines.
19. **The King stirs.** Rare ash-fall and a distant red pulse in the Nether sky. Ignis is **not** awake (the Sanctums still hold him); this is only a sign the Enforcer's last word, "tell the King the gate held", has reached something. No mobs, no mechanic.

### Players, the Wisp and the record

20. **The Wisp notices.** A new `Wisps.Kind.EYE`: the Wisp warns when the Eye opens toward you ("He is looking this way.") and tells you the nearest cover. Fits a soul Helvar never wrote down. ✔ `Wisps`, `WispMind`.
21. **Second reading.** A player who dies under the open Eye has their clone (`SoulClone`) rise at the next dusk at the death site instead of an unrelated moment. ✔ existing clone, retimed.
22. **Dreams of the ledger.** On waking after an Eye night, a short wordless vignette: a page with the player's name half written. At most one a night, once per dream (bible §II.7.4). ★ scene.
23. **Documents.** New Edict set found in the Burning Arena vault and Sanctums: *Notice of Vacancy* (the lock is gone), *Muster Order*, and the Enforcer's last report. Chronicle gains a page: "The gate held." ✔ document pipeline in the bible.
24. **Quotes and tips.** Death and loading quotes (`quotes.json`) switch to a post-Enforcer pool when Regard is on. ✔ data only.
25. **Roll call.** At midnight under the Eye, a distant wordless chant of names (a drum pattern and low voices, no clear words), once a night. ✔ `HelvarVoice`/`CineSound`, ★ audio.

## What would be built first

A thin vertical slice that proves the idea without new art: **Regard flag + `/groidlore regard`**, the **Eye Opens** (1) with **read-under-open-sky** (2),
**Candle lean** (3), **Quickened host** (7), **Fetching widened** (8) and **The Wisp notices** (20). Everything else lands in later releases once the flag and the Eye exist.

Open question for the pack owner: should the Eye ever be a one-time scripted moment (a scene when the Enforcer dies) before it becomes a recurring sign? The bible
favours "felt, not heard", so the first appearance would be the only time it is shown in full.
