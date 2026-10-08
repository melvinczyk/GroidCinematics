# Groid Cinematics — the Groid Pack's lore, told in boss cutscenes

Forge 1.20.1 (47.4.10) mod, modid `groidcinematics`, package `com.groid.cinematics`. Repo
https://github.com/melvinczyk/GroidCinematics (main branch: `master`). Version: `mod_version` in `gradle.properties`.
Pack instance: `~/curseforge/minecraft/Instances/Groid Pack OG` (Windows) or `~/Documents/curseforge/...` (Mac); its own
`CLAUDE.md` rules it: **the server is production**, never push to it unattended. Clients need this mod: shipping it is a
pack release.

Goal: make the Groid Pack feel like a real world with a story and characters, told through extravagant cutscenes for its
bosses (the lore below is canon). Every **Mythic (T5)** boss first (`kubejs/server_scripts/boss_rewards.js`), plus the
story-critical ones. Done: **Ignis**, **Helvar**, **Scylla**, **The Harbinger** (boot only), **Netherite Monstrosity** (waking only so far), **The Immortal** (wake, stage two, death), **The Roaring Knight** (the Unsealing). Repeat fights always play the full scenes (user's choice), including after
a boss re-forms. Bosses speak in cloned voices (Helvar) or a stock TTS stand-in (Ignis) until theirs are cloned.

## Workflow (every task)
1. Branch: `git fetch origin && git switch -c claude/<task> origin/master`. Commit small and often (Co-Authored-By line).
2. Test in game (AutoShot, below) and look at the frames before calling anything done; the user often watches the dev
   client live and gives feedback mid-run.
3. **Always merge back into the main branch and release a build** when a task lands:
   ```bash
   ./gradlew build                                  # must pass first
   # bump mod_version in gradle.properties (never reuse one), commit
   git switch master && git pull --ff-only && git merge --no-ff claude/<task> && ./gradlew build && git push
   git tag -a v<ver> -m "Groid Cinematics <ver>" && git push origin v<ver>
   ```
   then a GitHub release with `build/libs/groidcinematics-<ver>.jar` and a player-facing changelog. No `gh` on the Windows
   box: use the REST API with `GH_TOKEN` from `printf 'protocol=https\nhost=github.com\n\n' | git credential fill`
   (`POST /repos/melvinczyk/GroidCinematics/releases`, then upload the jar to its `upload_url`). Give the user the URL.
4. Copying the jar into the pack instance's `mods/` is a pack change: ask first. Never push to the Groid server.
5. Keep this file current and terse; the lore section is canon, the full bible is `lore/GROID_LORE_BIBLE.md` (a copy of the
   pack's `lore/GROID_LORE_BIBLE.md`: re-copy when the pack's changes).

## The lore (canon; condensed from the bible)
**In one paragraph.** Before anything was built there were the **Titans**, each the living force of a domain, and the
**Grown** (Papons and the veggie mobs), whose oldest form is the two **World Serpents**, Quetzalcóatl and Kukulcán: day and
night, nourishment and hunger, life and death, turning the seasons and the cycle of life and death. Then the **Builders** (a
Concord of numbered cities) rose, and **Azazel** taught them to condense the world's power into crystal (Apotheosis gems);
with it they overpowered the Titans. One of their knights, **Helvar**, wanted more: he let Azazel corrupt him, learned to
reanimate the dead, cheat death and make false life, breaking the cycle the Serpents turn. The Builders fell. Helvar's dead
are in every crypt, his craft binds souls into scrolls (Summoner Scrolls), and he rules the Nether, having sealed its true
king **Ignis**. Azazel split himself in two (mind: the Divine Chariot in the Nether Mansion; body: the True Azazel in the
Overworld Maze, worshipped by Underzealots). In the End the **Obliterator** waits for its jailer, the Dragon, to die. One
Papon has kept the oldest throne in the world warm for ten thousand years, waiting for the warrior in the prophecy; the
player knocks on his door with a taco coupon.
**Theme:** life is a cycle; hoarded power and cheated death make monsters. Azazel offers false power, Helvar false life, the
Grown the cycle, Papon a chore.

**Pillars.** Hidden in plain sight (the final guardians are the commonest mobs). The mechanics are the evidence (keep a
mod's own explanation). Not a monolith (the Aether is its own world). Weight scales with tier. Not everything means
something. Sincere with a wink (Papon is a joke boss played straight). Killing things has a cost.

**Timeline.** The Beginning (Titans; the Grown and the Serpents; the oldest potatoes carve the Throne and the Prophecy) →
the Builders (condensing; Titans overpowered; golems, Wards, weapons; the Cursed Pharaoh takes the desert) → the Betrayal
(Helvar corrupted; the Paladin cursed; Maledictus sealed; the Builders fall; the Wards go dormant) → the Burning Quarrel
(~10,000 years ago: Ignis led the Nether on the Overworld's Throne; Papon met him at the door; both scarred, Ignis broken;
the Grown made the Ur-Ghast so it never happens again) → the Usurpation (Helvar takes the Nether, seals Ignis with the
Monstrosity and his Sanctums; Scylla trades her soul to Helvar to seal the Leviathan) → the Present (the Champion arrives).

**Factions.**
- *The Grown*: Papons, veggie mobs, the Serpents, the Twilight (their nursery: its bosses regrow, its curses are their locks;
  the Ur-Ghast is their Nether gatekeeper and no portal works until it dies; the Lich is a trespasser). The Throne is hidden
  in the deep jungle: front door the Temple of Duality (guarded by the Fairkeepers, stone golems mimicking the Serpents),
  back door the Taco Truck. Ordinary Papons never speak; their wisdom exists only in writing.
- *Helvar's Undying*: the largest faction. Every undead (Wither Knights, Soul Skeletons, the Collapsed Kingdom, the
  Graveyard's crypts, Majrusz's Undead Army and the Undead Version of Yourself). Victims: the Possessed Paladin (→ Orion),
  the Corrupted Champion (Lich Prison), Maledictus (Frosted Prison; remembers only him), Ignis. Apprentice: the Corpse Warlock
  (Bloody Altar), blending his craft with Azazel's cult. He holds Scylla's soul.
- *Azazel*: the Teacher; the Cult (Manipulators, Gehinnom Guards, Believers, Preachers, the Head Altar); cursed the Chaos
  Spawner; Helvar his willing student. Papon's Cortés: the god who arrives asking to be let in.
- *Ignis and the Sanctums*: the Nether's true king; Jaden's Nether Expansion Sanctums are Helvar's factories for keeping him
  sealed (Treacherous Candles; relighting one: "Rekindled Betrayal"; a Treacherous Flame is a remnant of his power).
  Loyalists: the Hadean Enforcer (sealed by Helvar), the Ignited, Ashlord.
- *The Sea*: Scylla, neutral guardian of the ocean, sealed the Leviathan with Helvar's help and paid with her soul; Captain
  Cornelia heard the Leviathan, failed to take the Acropolis, ended in the Ice Maze.
- *The End*: the Dragon jails the Obliterator (summoned by the Space Station's teleport machine; its hound the Annihilation
  Pursuer); the Ender Guardian is the Builders' Ward there.
- *Builder works*: three Great Wards (Ender Guardian, the Immortal, the Netherite Monstrosity "HOLD THE GATE"), dormant until
  every Apex has fallen; mistakes (the Harbinger, a mechanical Wither; the Roaring Knight, the first Ward of the Overworld, mad, sealed in the Dark World by a Builder blade; the
  Grave Construct); golems; Simply Swords' uniques are their weapons. Cities: Kel-Ammar (granaries), Ostrel (sea gate), Varn
  (forge city under the Soul Forge), the Third City, Hollowmere (whose dead lie in the Graveyard crypts). Names: Aldren, Coss,
  Marit, Ivo of Varn, Teodra, the warden Hesk; Maledictus's real name is scratched out of every tablet.
- Others with their own corner: the Cursed Pharaoh (worships the Ancient Remnant), the Raiders, the Piglins (the
  Unbreakable), the Deep Ones, the Three Husks (Chesed, Geburah, Malkuth), the Aether (isolated, its own story).

**Rules of the world.** Ranks Lesser/Greater/Elite/Apex/Mythic (T1-T5). The Lock: the Wards wake when every Apex has fallen
(anyone's kill counts). The Echo: Helvar's craft re-forms the dead (respawning bosses); Twilight bosses regrow (20 min vs
30); Cataclysm's bosses are sealed singletons. A trophy is a Deed-Mark (the Taco Coupon a Writ of Deeds). End Remastered's
eyes are the Seal on the End (each carries an age's legend).

**Voices (Part III).** Helvar: a clerk with a sword; few words, formal, never raises his voice, never jokes; the dead are
"kept", the living "not yet entered", the Grown "the gardeners"; his sigil a closed eye over a key; blue candles, ledgers,
keys, drums. Azazel (Chariot): many voices, commands ("Hold out your hands. Wider."); (True): the Cult mod's own speech.
Ignis: proud, tired, speaks past the player, respects only Papon. Scylla: quiet. Maledictus: one word. Titans never speak.
Storytelling rules: the world tells it, not a narrator; characters do not explain themselves (but the user asked Helvar's
intro to explain plainly, and to name Azazel: villains who matter may give one real speech); silence is a tool; rarity
makes weight; contradictions are allowed; use the mods' own words (their lines are canon); the Grown are never explained
until Papon does it.

**Open questions** (the user's to answer): which Serpent is which; the Wither's origin; "the Deep" in the Ice Maze; Realm
Warden / Nameless Guardian / Twisted Warden; the Obliterator's hunt.

## Notes found in the pack and its mods (verify before relying on them)
- **Entity Respawner** (`global_packs/required_data/Boss Respawns.zip`): `keep_nbt: false` for every boss, so a re-formed
  boss is a bare `EntityType.create` at its death spot (+1 up): no saved state, no `finalizeSpawn` (Helvar comes back with
  his attribute default 250 HP and boss phase 0, i.e. no intro of his own). Any boss scene that keys off saved state must
  handle this (Helvar's director puts him back on his dais at his configured health, waiting). Tag on re-formed entities:
  `create-from-soul-entity`. Respawn 36000 ticks.
- **Block Factory's Bosses** (Helvar): his own intro fires at 16 blocks (box 32x16x32 round y+8) when boss phase is -1; states
  are a private `state`/`timer` in `AbstractBossEntity` (driven by reflection here); fake death → resurrect needs a player
  within 20 blocks; `DATA_CINEMATIC` makes him unhurtable and always rendered; its cinematic camera is a GeckoLib bone driven
  by `cinematic_*` instruction keyframes (stop it with `BossesRiseClientCinematicCamera.stopCinematicCamera()`); its
  animations use **pre/post keyframes** (instant switches) and a matrix-blending processor; his rig carries props (a second
  sword, a dagger, a skeleton puppet) hidden by scale. Voice files `sounds/knight/{intro,resurrection,death,attack_voiceline}`
  are his only voiced lines ("The ill remains...", "O souls, become my flames once more...", "It's time for you to turn to
  ash."): the clone's reference.
- **Underworld Arena**: jigsaw from `underworld_arena_1` (start y 31); Helvar on the aisle facing the door ~42 blocks away;
  his throne high in the apse ~20 blocks behind him (his BFB waiting pose sits on it); hall ~27 wide, pillars every 8, bone
  piles before the throne; its candles generate **unlit**. Natural arenas can spawn near each other in the Nether.
- The mods folder had two copies of Jaden's Nether Expansion (`-groid1` .bak and `-groid5`): make sure only one is live.
- Cataclysm: Ignis's summon path and phases (see Ignis below). The Burning Arena: 8 templates.
- Lore bible facts marked ✔ came from the mods' own text (Temple of Duality only in jungle-temple biomes; True Azazel in the
  Cult's `maze` at Y -45..-10; the Obliterator via the Space Station teleport machine; the Graveyard's Corrupted Champion
  "escapes its prison").

## How a scene works (Papon's cutscene method, generalised)
- **Server** (`scene/SceneManager`, `ActiveScene`): a boss director starts a scene (key, anchor, front yaw, length, ticker,
  onEnd). Everyone within `range` (64) gets one `CineNetwork.Start`; late arrivals get it with the original start time.
  Viewers take no damage. `Subject` names the boss once he exists. onEnd always runs (server stop included).
- **Client** (`client/ClientScenes` + a `CineScript` per key): everything from the scene clock: `shot()` per tick (Marker
  camera `CineCamera`: cuts, easing, wall avoidance), `tick(c, t)` cues (caught up after lag), `render()` world fx after
  particles, `hud()`, `fog()`, `showSelf()`.
- `CineFx` (shake, flash, fade, tint, vignette, blur), `CineHud` (letterbox, large subtitles held 2.5 s past the line,
  Souls-style title cards), `CineSound` (sounds; voice lines full-volume non-positional with subtitles), `fx/Draw` +
  `CineRenderTypes` (additive, no depth write), `fx/Ember` (sprite particles), `fx/Ghost` (any entity drawn as light).
- `CineClientEvents`: player frozen, HUD/hand/nametags hidden, clicks cancelled (Papon's self-attack kick), fov/roll, fog,
  **no music during any scene**.
- `CullingCompat.protect(type)`: Entity Culling + Sodium Extras whitelists for filmed bosses.
- Boss mods are **optional**: compat in `com.groid.cinematics.<mod>`, loaded only with the mod (mods.toml `mandatory=false`,
  `ordering=AFTER`). Compile against pack jars copied into `libs/` (gitignored) as `<name>-<ver>.jar` (cataclysm,
  lionfishapi, curios, block_factorys_bosses, geckolib).

## Ignis (`cataclysm/ignis`)
- `IgnisBeats`: four scenes' beats from line lengths (`voice/ignis.json`). `IgnisDirector`: **Rekindling** (Burning Ashes on
  an Altar of Fire; the altar's `summoningticks` capped so Cataclysm summons him on our beat; held, lowered onto the altar),
  **Soulfire**/**No Quarter** (his PHASE_2/PHASE_3 held at tick 20), **Extinguished Fire** (death clock held). Holds written on
  him (`GroidCineHeld`), done flags `GroidCineDone`.
- Client: `IgnisCineRenderer` replaces Cataclysm's (enqueued client setup), `IgnisPoseModel` (bones by reflection), 
  `IgnisCineLayer` (white-hot pass, flares, bone positions into `IgnisStage`). Rig: front −Z, Y down; rot X > 0 tips forward.
- **The Rekindling, redone (0.4.0)**: the king returns after 10,000 years, finds Helvar dead ("it was you who killed him"),
  and has come to take his throne back from the player. Beats (`IgnisBeats.Intro`): ashes, helvar (blue candles snuffed),
  veins (Flame Strikes run down the four roads, "ten thousand years"), vortex, ignite, forged, eyes, rise, raise, king ("I am
  Ignis"), domain (18 Flame Strike pillars round the arena), reclaim, you, point ("Draw your blade"), burn ("Kneel before your
  king... or burn.": slow stoop, sigils burn into the floor, shield slam lands on "burn"), title. **Effects are Cataclysm's
  own** (`IgnisReal`: Flame Strike / Flame Jet entities and Ring / Roar / After-image particles spawned client-side; the
  Flame Jet needs `handleEntityEvent(4)`; Ring/Roar/IGNIS_EXPLODE particles look like ugly pixel discs when large: avoid).
  Nothing is hand-drawn but the ignition pillar and the slam shockwave. Camera: few cuts (`Shot.cut` only at 0, ignite, eyes,
  king, burn/slam), one long orbit dark->ignite and one king->burn, `.asFree()` so wall avoidance does not hop it, aimed at
  where he stands (not his bones, which jitter). All Ignis SFX go through `IgnisReal.at/flat` (x0.4) so his voice carries.
- Phases/death (voiced): Soulfire "THE SOUL OF A KING" (soul Flame Strikes at the burst), No Quarter "WRATH OF THE NETHER", death
  "FIRE QUENCHED" ("A kingdom. A crown. A name..." then "Visit the potato... and show him a good time."): on-screen titles are kept
  short (lang, empty subtitles).
- Burning Arena: templates `burning_arena1-8` (`AutoShot.PIECES`), altar at +42 +44 +42.
- `IgnisShackles` (Rekindling): Helvar's seal: 12 blue candles snuffed through the dark, a blue floor sigil that breaks at the
  ignition, 8 spectral chains from the ring to Ignis snapping in pairs (`snap()`, eyes..raise), geysers at ignite/raise/slam,
  a crown of fire from the raise.

## Scylla (`cataclysm/scylla`)
- Four scenes (`ScyllaBeats`, voiced, `voice/scylla.json`): **The Tide Wakes** (her spawn animation, state 24; asleep she is her **anchor**, state 23), **The Tide Rises** (Enchant 1, state 21, 2/3 health), **The Deep Stirs** (Enchant 2, state 22, 1/3), **Tide Stilled** (death, state 12, `deathtimer` 160). `ScyllaDirector` holds her state/`attackTicks` at the start (client: `Base.hold` restarts her AnimationState each tick, only until `release`),
  detects each by state + `attackTicks <= 3`, and treats freshly spawned awake ones like the Monstrosity (`FRESH`).
- The Wake: the Leviathan's whisper (chorus voice "The Deep") in dark water, Captain Cornelia's log card, a fleet's lanterns on the horizon
  sunk by lightning, her confession from the anchor (the clerk is dead; "It sleeps because I paid..."; "I sank her ships"), then the
  transformation (`Wake.TRANSFORM` 130 ticks): lightning on the anchor ever faster (`strikes`), Cataclysm Wave entities rolling in,
  a whirlpool, thunder, her unfolding. Keep dialogue short (the user: "too much long dialogue"); voice ceiling 0.5 / -12.5 LUFS (the
  first master clipped).
- Effects (`ScyllaFx`, uses `CataFx`): Bolt_strike (coloured bolts), Abyss_Mark (the Leviathan's sigil), Wave_Entity (`setState(1)`, yaw sets its
  direction), Lightning_Storm; vanilla spray/bubbles/rain. Test: `-Pautoshot=scylla` (prismarine dais at 2000 100 2000 in the sea),
  `/groidcine scylla wake|tide|deep|death`. Config `scylla`.
- Voice: cloned from the user's `~/Desktop/scylla.mp3` (Melania, Elden Ring: kept in `tools/.cache/voice/scylla/ref/`, joined clip + transcript;
  the clone leaks "I dreamt for so long..." at the start: `LEAKS_BY['scylla']`). Whisper line uses the CHORUS treatment.
- Worktrees: when another session shares the checkout, use `git worktree add ../GroidCinematics-<task> -b claude/<task>` (symlink `libs`).

## The Leviathan (`cataclysm/leviathan`)
- Three scenes (`LeviathanBeats`, voiced by the Deep's chorus whisper, `voice/leviathan.json`; a Titan does not speak, the Deep whispers for it, as in
  Scylla's wake; the voice is Scylla's reference lowered, `cdown`): **The Awakening** (an Abyssal Sacrifice on an Altar of Abyss, or it joining the world
  another way = `WAKE_SHORT`), **The Abyss Awakens** (its own Phase 2 animation, 200 ticks, held at tick 14) and **Tide Turned** (death, 210-tick animation,
  held at 170; `deathTime` held at 100). `LeviathanDirector`: holds the altar's `summoningticks` (summons at 122) until our `emerge` beat, then *flies* the
  held Titan (no AI/unhurt/no gravity; `Flight`: from far behind the rift, through it, over the altar, turning to the summoner) and plays its own animations
  (`BREAK_DIMENSION` arms wide as it settles, `PHASE2` for the roar) with `AnimationHandler.INSTANCE.sendAnimationMessage`.
- The Awakening: Helvar is dead and his half of Scylla's seal dies with him: two seals (Helvar's blue candles, Scylla's gold ring), "The clerk is dead." /
  "And his seal dies with him." / "Ten thousand tides. I counted every one." (the Titan's sigils burn in, the gold strains and breaks), a tear in the water
  (Cataclysm's abyss portal), the Titan comes through and passes broadside, "The sea was mine. It will be mine again.", its roar ("Every wave will kneel.", sonic
  booms, abyss storm), THE LEVIATHAN / Ruler of the Deep. One orbit camera, no cuts (`asFree`); the sea is the dark (fog colour, Titan a silhouette).
- Effects (`LeviathanFx`, uses `CataFx`): Cataclysm's Abyss_Portal / Dimensional_Rift / Abyss_Mark / Bolt entities (the rift and bolts barely show underwater),
  the game's SONIC_BOOM, DRAGON_BREATH, SOUL_FIRE_FLAME, WAX_ON, END_ROD, REVERSE_PORTAL, bubbles; the flat Cataclysm ring particle needs scale ~4.5x what Ignis's
  looked (radius ~ scale/12). Keep dialogue short.
- Test: `-Pautoshot=leviathan` (a drowned hall at 2000 100 2000: sea 89x44, pillars, altar; all three scenes), `leviathanlook`, `leviathananims`;
  `/groidcine leviathan wake|phase2|death|anim <name>|clear`. Config `leviathan`. `tools/.cache/voice/leviathan/ref` is a copy of Scylla's.
- Parallel sessions share the repo: each boss in its own worktree (`git worktree add ../GroidCinematics-<task>`), symlink `libs`, copy `run/options.txt`
  (pause on focus loss off). The synced folder makes conflict copies ("name 2.class", "groidcinematics 3") in `build/` that break `runClient`: clean them first.

## Netherite Monstrosity (`cataclysm/monstrosity`)
- **The Charter** (`MonstrosityBeats.Charter`, wordless but for Helvar's order): its first waking (attack state 2, AWAKE) is
  held by `MonstrosityDirector` (no AI, unhurt, `attackTicks` reset each tick; client restarts `awakeAnimationState` each tick)
  while the scene plays: rune circle drawing itself, crane round the machine, HOLD THE GATE in the air (enchanting-table
  alphabet resolving to letters), Ignis straining (fire cracks, geysers), Helvar's blue overwrite HOLD THE KING, circle spun up
  with lightning, the eye, **Helvar: "Rise, Ward of the Nether. Do your duty, and protect the gate."** (`helvar.ward_rise`),
  then its own AWAKE (the roar) with shock rings, title NETHERITE MONSTROSITY / Warden of the Nether. Release time = voice length.
- Its model is huge and hunched (hitbox 3 x 5.75, model ~8 wide): camera distances 10+. Client part positions (`headPart`) are
  0,0,0: the eye is placed by hand at `base + height/2 + front*1.6`.
- Test: `-Pautoshot=monstrosity` (blackstone floor at 2000 100 2000; kills stray item drops first: a killed Monstrosity drops
  glowing loot that shows as outlined shapes), `/groidcine monstrosity wake|death`. Config `monstrosity`.
- Cataclysm's spawner/egg/command/dispenser spawn it already awake (`finalizeSpawn` sets `isAwaken`, attack state stays 0), so it
  never enters AWAKE on its own: `MonstrosityDirector` watches fresh joins (`FRESH`, 100 ticks), forces AWAKE and starts the Charter.
- Not yet: its berserk (PHASE) and death scenes.

## The Harbinger (`cataclysm/harbinger`)
- Lore: the Builders' prototype mechanical Wither, left in their factory (Harbinger Log: PROTOTYPE 01, PATTERN: WITHER, STABILITY 3%,
  INSTRUCTION: HOLD, never answered). It is dormant (`isAct` false, `deactivateProgress` held at 40) until a Nether Star is used on it;
  Cataclysm then spends the star, sets `isAct`, fixes its home, heals it and runs a 40-tick power-up.
- **Boot** (`HarbingerBeats.Boot`, `HarbingerDirector`, `HarbingerBootScript`): the director cancels the star interaction (HIGH priority),
  spends the star itself, holds the machine (NoAI, unhurt, still asleep) and plays the scene; at the `power` beat it does Cataclysm's
  activation by hand. The trigger is the star, not the spawn, so it works for any Harbinger however made (egg, structure, the Entity
  Respawner's bare re-formed one); something else waking one plays a short Boot (`BOOT_SHORT`) from the power-up. Beats: dormant, star
  floats from your hand to its chest (the item, rendered), clang, console log (HUD, amber), **scan: the camera goes inside its head**
  (its three heads track you via the Wither's `setAlternativeTarget`), lasers and a sweeping scan plane, reticle, readouts in the vanilla
  enchanting-table font (`minecraft:alt`), THREAT, ANNIHILATE, then its old instruction HOLD fights the new one: runic gibberish, tearing,
  chromatic split, HOLD flashing through; out again: steam from every vent (vanilla CLOUD/POOF particles), sparks, alarm, then it stands
  with Cataclysm's own EM pulse rings; title THE HARBINGER / Forgotten Calamity.
- Voice: a robotic `say` voice (Zarvox) in `sounds/voice/harbinger` (`gen_voice.py harbinger`): scan, threat, annihilate, glitch.
- Test: `-Pautoshot=harbinger` (a floor at 2000 200 2000; the machine is 1.6 x 3.75), `/groidcine harbinger boot|death`. Config `harbinger`.
  Beware leftover dying Harbingers in the test world (`nearest` skips the dead).
- Not yet: its death scene.

## Helvar (`bfb/helvar`)
- **The Ledger** (`HelvarBeats.Intro`): seated on his throne (BFB `intro_animation` held at 0) he harvests a farmer's soul
  into his ledger, counts names players know (Orion, the Lich Prison's Champion, Scylla), then tells it plainly: who he is,
  his teacher Azazel (red eyes over his throne), his gift, Ignis on a throne risen from the hall floor in chains, the
  Monstrosity (HOLD THE GATE → HOLD THE KING), his kingdom (48 spectral knights and skeletons in ranks). Then BFB's own intro
  plays **whole, with its own camera** (bone `camera`, `HelvarStage.bfbCamera`): the skeleton walks in ("Another one."), the
  thrown sword, the leap, the rise, the blade levelled ("...and be entered with the rest."), title; its last second blends
  into `animation.idle1` (no snap at hand-off). The user liked BFB's original choreography: keep it whole.
- **Not Yet** (fake death: his collapse, souls pour in, a soul-fire column, the white burst into his second form) and
  **Entered** (death: candles out toward the door, "Master Azazel... you swore the door would hold.", Azazel: "Rise.", he
  sinks into the floor as souls). `HelvarDirector`: starts at 24 blocks (BFB's at 16; if it wins we take over); parks his
  private `state`/`timer` by reflection; phase 0 at the title; fall: `fake_dead` held, then made phase 2 by hand; death: `dead`
  timer held to our release. Re-formed Helvar put back on his dais (`HelvarThrones`), configured health, phase -1.
- Client: `HelvarRenderer` (subclass of BFB's, registered LOWEST) → `HelvarModel` applies a `HelvarAnims.Frame` (our seekable
  sampler of BFB's clips and ours; pre/post keys are steps; `HelvarAnims.HIDDEN` props default to scale 0). Poses/gestures:
  `tools/gen_helvar_anims.py` → `animations/helvar_cine.json` (degrees from his upright rest; GeckoLib negates X/Y); preview
  `python tools/bb_helvar.py sheet out.png helvar.regal:0` (Blockbench MCP on :3000; BFB's intro clip will not preview there).
  Rig: arm X > 0 raises forward; arm_R Z sweeps across; sword X > 0 tips the blade down; chest/head X bow forward.
- Props (`HelvarFx`): ledger (world-space text), the Fire King's throne (block models rising), seal, `Candles` (lit on the
  beats, left lit), spectres (keep alpha ~0.02-0.13: overlap adds up to white), `HelvarAura` (eye flare, wisps, a soul-fire
  crown once risen) in every fight. BFB's cinematic camera and voiced cinematic sounds are suppressed (`BfbClient`).
- Tests: `-Pautoshot=helvar|helvarintro|helvarfall|helvardeath|helvarscout|helvarvideo` builds a fresh superflat world
  `helvar_flat` (delete `run/saves/helvar_flat` first), kills every entity, places one arena at 2000 31 2000, films;
  `-Pcinedebug` logs his sword bones. `/groidcine helvar intro|fall|death|wait`.

## The Immortal (`eeeab/immortal`, EEEAB's Mobs 0.98.1; entity `eeeabsmobs:immortal`)
- Optional mod (`EeeabCompat`, mods.toml `eeeabsmobs` non-mandatory; jar in `libs/eeeabsmobs-0.98.1.jar`). Sleeps until right-clicked (SPAWN
  animation, 100 ticks); `ImmortalDirector` triggers on an animation starting (`getAnimation()` + `getAnimationTick() <= 3`): SPAWN = **the Ward
  Wakes**, SWITCH_STAGE = **the Land Held**, DIE = **the Land Taken**. Wake/stage hold the animation at tick 0 (NoAI, unhurt) until `release`;
  a re-formed Immortal wakes by right-click and plays it again.
- Wake (`ImmortalBeats.Wake`, wordless, redone 0.8.1 with the mod's own art): a dormant relic. Subsonic pulses and cracks; the mod's power circle
  (`textures/entity/effect/immortal_magic_circle/power.png`) fades in on the floor and turns; veins of light run into it; one drum and the ranks
  (the mod's real skeleton entities in their own skins, client-only actors via `Ghost.actor`, `setActive` lights their eyes) climb out of the floor;
  THE LAND SHALL NOT BE TAKEN in glyphs resolving; the core lights (client `setActive(true)` = the mod's own core glow); the circle's power pours in
  (sparks, `guardian_spark_1` arcs, columns); SPAWN plays; then **client-only gestures** (`drive()`: `setAnimation` + `setAnimationTick(age)` on the
  client entity, never on the server): SMASH_GROUND_1 (crater), SHORYUKEN (light column), UNLEASH_ENERGY (burst), title THE IMMORTAL / Ward of the
  Overworld. Server holds it (NoAI, unhurt) until the scene ends. Particle textures from the mod: big_ring, crit_ring_1, cross_flash, glow,
  guardian_spark_1; sounds `eeeabsmobs:entity.immortal.*` (subsonic, accumulating, stone_crack, shake_ground, shoryuken...). Cameras in gestures stay
  in the aisle or high: skeleton ranks block side shots. Sprite names for `Ember`: `generic_N` only (`end_rod`/`cloud` magenta, `flame` ignores tint).
  Sync-conflict copies named `X 2.java` / `build/.. 2` can appear in this folder: delete them (they break the build/resources).
- Test: `-Pautoshot=immortal` (stone floor at 2000 100 2000), `/groidcine immortal wake|stage|death`. Config `immortal`. Another Claude session may
  `pkill -f runClient`: check `pgrep -fl runClient` before starting a dev client.

## Maledictus (`cataclysm/maledictus`)
- Lore: a Builder spirit Helvar sealed in the Frosted Prison; remembers only him; his own name scratched out of every tablet. The
  scenes (his bible tier B): **the Rising** and **his death**. Voice cloned from the user's recording (`~/Desktop/maledictus.mp3`, kept
  in `tools/.cache/voice/maledictus/ref/`; a gruff Norse warrior), same pipeline as Ignis (`gen_voice.py maledictus`, per-boss
  `LEAKS_BY` for the reference phrases the clone repeats, mastered `lufs -13`).
- **Trigger**: the Cursed Tombstone (lit + redstone-powered; its block entity's `tickCount` hits 63 to summon). `MaledictusDirector`
  watches right-clicks on it, holds the entity's `tickCount` at 62 until our `emerge` beat, then holds him (NoAI, unhurt). A Maledictus
  that joins any other way (egg, boss respawner) gets the same scene without the tombstone (`RISE_SHORT`). Death: his `deathTime` held.
- **Performance**: no AI means nothing plays his animations, and his combat attacks look like a fight. So his client model is replaced
  (`MaledictusCineRenderer` / `MaledictusPoseModel`, parts by reflection, like Ignis) and the scene poses him on top of his idle
  (`MaledictusStage`: bowed rising, head shake, hand to the face, fists, halberd levelled, raised, the roar with wings flared). The one
  real animation used is his fall/landing (attack states 4, 5), set by the director as he comes down on the debt line.
- **Effects are Cataclysm's own** (`CataFx`, shared with Ignis): Phantom Halberds (need `setState` + event 4; client entities are swept by
  `CataFx.sweep`), spectral flame, After-image, ice shards (block particles), the prison's own stone raining; spectral strays (`Ghost`)
  stand in ranks as the dead of the frost. Elder Futhark runes work in the world font (the death scene's HELVAR); in the Rising they
  never showed against the crypt's dark, so that beat was dropped.
- Test: `-Pautoshot=maledictus` builds the Frosted Prison where you stand (`/groidcine maledictus prison`: place structure, find its
  tombstone, stand in front, light it), films the Rising, then kills him for the death. `/groidcine maledictus rise|death` too.

## The Obliterator (`legendary/obliterator`, Legendary Monsters mod, `legendary_monsters`)
- Lore: the End's tyrant in a sea of nothing, jailed by the Dragon; the Space Station's Teleport Machine opens a door to it (Eye Crystal).
  It is an **eye first**: its spawn animation (8 s) is a lone eye drifting out of the dark and a body built round it; its death
  animation (5 s) breaks the body and leaves the eye floating over the wreck. Its hounds are the Annihilation Pursuers. **Wordless**
  but for its mod's own lines ("Your Doom Approaches.", "." and "'...'" in phase 3). Green (its annihilation flame), not purple.
- Entity: `TheObliteratorEntity` (vanilla `AnimationState`s driven by `attackState`: 1 spawn 160 t, 2 phase 2 81 t, 48 phase 3 132 t,
  53 ultimate, 60 death 102 t = its removal at `deathTime` 102). **Its health is its own `totalDamageTaken`** (a `/kill` or
  `setHealth` does nothing): kill with `addDamage(1e9F, src)`. Machine: `TeleportMachineBlockEntity.active/activeTicks` (summons at 70).
- Scenes (`ObliteratorBeats`, `ObliteratorDirector`, no voice bank): **The Door** (Eye Crystal; the machine's `activeTicks` held at 60
  through our dark, a great eye opening in the sky, 9 hounds on the rim, the beam; then the real summon, held NoAI/unhurt through its own
  spawn animation, turned to the summoner; "Your Doom Approaches."; title), **The Watch** (state 2: portals and hounds round the arena),
  **Nothing** (state 48: the arena's light taken, its two silent lines, a ring of power), **The Eye Closes** (death: `deathTime` held at
  100 so the wreck and its eye lie there; the dark takes the screen and it is removed in it). Phases are not held (the goals set the
  phase flags themselves). A boss that joins in state 1 any other way gets the Door from its spawn (`WAKE_SHORT`).
- Client: `ObliteratorFx` (the sky eye, portals, beam, hounds as `Ghost` light, all hand-drawn, no Cataclysm dependency), `ObliteratorWakeScript`,
  `ObliteratorPhaseScript` (both forms), `ObliteratorDeathScript`. Config `obliterator`.
- Test: `-Pautoshot=obliterator` (full: Door by the real machine, then `p2`, `p3`, `death`; a purpur dais and pillars at 2000 100 2000; the
  player is creative: in survival the real boss kills them and later scenes never reach them), `obliteratordeath` (death only),
  `obliteratorlook|obliteratoranims` (model, its own animations), `/groidcine obliterator wake|p2|p3|death|state <n>|clear`;
  `-Pcinedebug` logs its state/clocks every 4 ticks.
- **Blockbench preview** (Blockbench with the MCP plugin on :3000): `python3 tools/bb_obliterator.py sheet out.png spawn:2 p2:1.5 death:4`
  decompiles its Java model/animations from the jar (ForgeFlower from the Gradle cache) into Blockbench and renders poses.
- Not yet: the Pursuer's own scenes; the Dragon's death and the Obliterator's watch (bible II.5.5, II.8).

## The Roaring Knight (`roaring`, mod `roaring` = "Roaring Knight" 0.3, MCreator, GeckoLib; entity `roaring:roaring_knight`)
- **Canon (user, 2026-10-08)**: the Knight was the **original Ward of the Overworld** (before the Immortal). It was unstable and became a mad killing
  machine, so the Builders forged **a blade** that could seal it in a dimension of its own: the **Dark World** (a prison realm). It has been sealed
  there for thousands of years. The Knife (the Dark Fountain's key) is a shard of that blade. The Knight never speaks.
- **Mod flow**: Knife opens a `roaring:dark_fountain` (must stand in a lightless, roofed place); stand within 2 blocks 60 ticks and you are sent to
  `roaring:dark_world` (flat: bedrock + 2 dark_stone, fixed night). There `RoaringKnightDarkWorldIntroSpawner` runs 100 ticks ("It knows you're here...")
  + 100 ticks of smoke at the player's arrival point, then makes a `roaring_knight_intro` entity (its own 220-tick spawn animation, then the real Knight;
  data `roaring_knight_dark_world_spawn`). A kill sets a cooldown of one Overworld day and the sequence starts again by itself. Egg/command spawn the
  real Knight directly. Its death procedure is 150 ticks. Its attack manager needs a target (held Knight: no target = harmless).
- **The Unsealing** (`RoaringBeats.Unseal`, `RoaringDirector`, `client/RoaringUnsealScript`): every way in plays it. The intro entity is replaced at once by a
  real Knight, **held** (NoAI, unhurt, invisible, no target); a **client-only copy** (`Ghost.actor`) performs: placed/turned/lifted/blinked by the scene clock,
  playing the mod's own clips by setting its public `animationprocedure` (its `spawn` clip whole). The mod's clips are held poses, so the movement is
  ours (levitation, spin, blinks with the renderer's own afterimage trail). Set: the Builders' gold seal on the floor (rings, glyphs in the alt font),
  a colossal gold blade hanging point-down over the bowed Knight (cracks, chains, rings at the hilt), the break (white column, 170 tumbling shards, waves,
  floor cracks), the mod's red SHOCKWAVE/CHARGE particles, then six blink-slashes, the rise and the cut across the floor, title THE ROARING KNIGHT / First
  Ward of the Overworld. Release hands the real Knight (visible again, target set) over where the copy stood.
- Test (`-Pautoshot=`): `roaring` (the real way: a Dark Fountain in a lightless stone room at 2000 36 2000, player in it, the mod's sequence, the scene),
  `roaringrepeat` (then a real kill, +1 Overworld day, the sequence again), `roaringegg` (a Knight summoned in the Dark World), `roaringlook` / `roaringanims`
  (the mod's own clips from the front). `/groidcine roaring unseal|death|anim <clip>|quiet on|off`. Config `roaring`. Delete `run/saves/cine_shots` between
  runs. Blockbench preview: `python tools/bb_roaring.py sheet out.png animation.roaring_knight.spawn:3.7 ...`.
- Dev traps: the mod shakes the *player's* yaw/pitch on its roar (a gamerule `screenShake`); its spawn data is saved in the Dark World, so a half-run
  sequence can leave a stage behind (delete the test world).

## Voice
- **Clone** (Helvar): `tools/.cache/venv/Scripts/python tools/gen_voice.py helvar [line] [--redo a,b] [--more a,b] [--build]
  [--lang]`. Takes on **Modal** by default (`tools/voice_modal.py`, Papon's app and model volume, profile melvinczyk: one
  container per line, a few minutes); `GROIDCINE_LOCAL=1` uses `tools/voice_clone.py` on the RTX 2080 (fp16, batch 4 fits
  8 GB, Whisper in a CPU process pool; ~10x slower). Reference: his BFB lines, music stripped by demucs (`USE`). Pick: not
  cut off, said right (Whisper), his voice (speaker similarity), "!" penalised (he never shouts); `PICKED` pins takes.
  Moods `DIRECTION`/`MOOD`, `SPOKEN`, `CHORUS` (Azazel's many voices). Mastered to -11 LUFS. Lang/sounds written first.
  Venv: `py -3.12 -m venv tools/.cache/venv` + torch cu128, qwen-tts, demucs, faster-whisper, librosa, soundfile,
  pyloudnorm, modal.
- Windows: run gen_voice with `PYTHONUTF8=1 PYTHONIOENCODING=utf-8` (Modal prints a check mark; cp1252 crashes it).
- **Ignis is cloned too** (engine clone, from the user's recording `~/Desktop/ignis.mp3`, kept with its transcript and the joined
  reference in `tools/.cache/voice/ignis/ref/`): `PYTHONUTF8=1 python3.11 tools/gen_voice.py ignis [line] [--redo a,b]` on the Mac
  (Modal; needs `pip install pyloudnorm`). The clone often begins by repeating its reference ("I see you."): `cut_leak` finds it
  with Whisper and cuts it. Mastered hot (`lufs -9.5`, `ceiling`), line lengths measured with a low tail threshold, +10 ticks
  margin in `IgnisBeats.len`. Moods in `DIRECTION` (rumble, regal, wrath, roar, menace, warm, quiet).
- Output: `sounds/voice/<boss>/<line>.ogg`, `sounds.json`, lang subtitles, `voice/<boss>.json` (ticks + loudness per tick);
  scenes re-time themselves from it. Generated JSON: never hand-edit; titles/names in `lang/en_us.json` are hand-kept.

## Build, test
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)   # Windows: "/c/Program Files/Eclipse Adoptium/jdk-17.0.17.10-hotspot"
./gradlew compileJava
./gradlew runClient -Pautoshot=helvar    # or ignis|intro|soulfire|berserk|death: run/screenshots/cine_*.png, then quits
./gradlew build                          # build/libs/groidcinematics-<ver>.jar
python tools/make_preview.py helvar_intro out.mp4   # frames from -Pautoshot=helvarvideo + the logged voice cues
```
`run/options.txt`: muted, no pause on focus loss. Config `groidcinematics-common.toml`: `enabled`, `range`, `ignis`,
`helvar`. `libs/` is a real directory (worktrees symlink it; never commit the symlink). In zsh `rm -f glob*` with no match aborts a `&&` chain: use `find ... -delete`. Never `compileJava` while a dev client is starting. Kill only the dev client's java by PID (other java may be the
user's). Textures: `python tools/gen_fx.py`.

## Rules
- Branch, then **always merge back into `master` and release a build** (tagged, GitHub release with the jar).
- Bump `mod_version` on every jar; never ship two jars with one version.
- Never push anything to the Groid server from here; installing into the pack instance needs the user's yes.
- The lore here is canon; new lore goes in the pack's bible too (and re-copy it to `lore/`).
- Keep this file current and terse.

# Context Management

This project may become large and may be worked on across many Claude Code sessions.

Treat the repository and `CLAUDE.md` as the persistent source of truth.

Do not rely on information that exists only in the current conversation when that information is important to the project's long-term architecture or behavior.

When making significant architectural decisions, document them in the appropriate project documentation.

Before making major changes, inspect the existing implementation rather than assuming how it works.

When a session becomes very large, prioritize the actual repository state and project documentation over assumptions from earlier conversation messages.

Do not unnecessarily rewrite working code simply because the current conversation lacks the history behind it.

Keep the project organized so that a new Claude Code session can understand the application by inspecting the repository and `CLAUDE.md`.
