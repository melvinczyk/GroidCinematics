# Paimon, Azazel's lieutenant

> **2026-10-16, superseding the "Built" notes below on the body, fight and effects:** at the owner's request his own fight and effects are now **ported**
> from Wrath of Paimon and Cosmic Entropy (MIT) into `openhand/paimon/wop` (decompiled, remapped, trimmed; changes marked `GROID`), with his original model and
> clips. Our changes: two tiers (`isTruePaimon`, health 1500/700 a phase before player scaling), pauses and cooldowns shortened (x0.5 True, x0.65 Echo) while each
> working keeps its own timing, no mercy choice (the True falls and rises into phase two; an Echo dies in phase one), no boss music, no title text, the Calling's
> seal ward and altar tether, the door opens on his final death (`PaimonGate.ashed`). Registered by `wop/WopBoot` only with GeckoLib. Dev:
> `/groid paimon move <moveid>` (his twelve), `phase <1|2>`. Filmed in game (autoshot `paimon`): all his workings fire with his own effects.
> **Faster (2026-10-16):** a tempo (`PaimonEntity.TRUE_TEMPO` 1.6, `ECHO_TEMPO` 1.35) runs his combat clock, attack clips and effect ages faster together;
> walk speed x1.65; he teleports to anyone past 14 blocks (was 26), every 2 s (was 6). The effects need the world camera, taken at `AFTER_SKY` (his mod used a mixin).
> **New workings (ours, on his framework and visuals):** *Severing Steps* (at 9+ blocks: three blinks to your side, each a drawn cleave; Royal Cleave's look) and
> *Throne's Grasp* (second phase, 7-20 blocks: everyone within 20 dragged in, then a ring bursts; Kneel's look). Heavenbreaker Rush is also used at 10+ blocks.
> **Magic (2026-10-18):** his workings deal `groidcinematics:paimon_magic` (magic death message, `witch_resistant_to`), armor and toughness counting half
> (`PaimonHitboxes.hurt`); only his weapon swings, Royal Cleave, Severing Steps and Crown Breaker, stay physical. Same numbers for True and Echo.

**Voiced, and the Socle (2026-10-17, the owner; the Door, the Ash and the voice superseded 2026-10-18, below):** his three scenes now speak (`PaimonBeats`, lines in `tools/gen_voice.py` `paimon`, voice cloned
from Morgott, Elden Ring, the owner's pick). The Door (~60 s): ash falls and gathers, he rises out of it; *"Every blade thou hast broken..."*, *"...from its ash, he made
me."*, *"I am Paimon. First of his hand. The last door to his mind."*, *"His altars call my shape..."*, *"Thou hast felled the Apex..."*, *"I will take it back from
thee. Grain... by grain."*, *"None pass. Not while I stand."* The Ash: *"Ash... falls..."*, *"But ash is what he made me from."*, *"When an altar sings at its full
strength... I will stand again."*, *"Go, then. His mind awaits thee... and it is hungry."* The Rebirth (an Echo): *"Thou hast called... and I answer."*, *"Only a
shadow of me. It will be enough."* **A Chariot called while he stands** (the Socle's rite, an egg, `/groid azazel descend`) is not let into the world: the True Paimon
rises where it would have been, with his Door (`PaimonGate.summonedInstead`, from `AzazelDirector.onJoin`). Once he is ash the same call brings the Chariot and its
Descent. Film: autoshot `paimongate`.

**The Summoning and the Ash, redone (2026-10-18, the owner; `claude/paimon-summon`):** his scenes were not cinematic enough. Now:
- **The Summoning** (`PaimonScenes.door`, ~60 s; still the rite's answer and the Mansion's door): the room goes dark (fog closes to 13 blocks, near black), ash falls
  and turns into a storm, *"Thou speakest his name into the dark... and the dark answers."* (unseen); the storm draws into a column with seven soot shapes of him spiralling
  in, and closes on him three blocks up, curled and wrapped in his wings, black as soot (`client/PaimonLook`: his renderer's colour and the shapes); he throws himself open
  (wings, arms, the halo lit, the ash blown out) and hovers on his wings while he speaks: *"Every blade thou hast broken..."*, *"He burned that dust..."*, *"I am Paimon..."*,
  *"Thou art heavy with his power. I can smell it on thee."*, *"I will take it back. Grain... by grain... from thy bones."*, *"Kneel. Or be scattered."*; his roar, the
  title, he is set down to fight.
- **New clips** (ours, `tools/gen_paimon_assets.py ours`, keyed on his ported rig, checked in Blockbench): `ash_form` (5 s: curled, the bloom at 3.4-3.75 s, into the hover)
  and `hover` (a 2 s wingbeat loop). Slots 28 and 29 (`PaimonEntity.ANIM_ASH_FORM`, `ANIM_HOVER`).
- **The Ash** (`PaimonScenes.ash`, ~25 s) **replaces his own death cutscene** for the True Paimon (`PaimonEntity.groidAsh`): he reels, goes down (*"Not... to thee..."*),
  the heat goes out of him and he comes apart into ash (*"Strike, then. Ash does not die. Ash only waits."*, *"But the door is open now... and he has heard thee knock."*,
  *"He comes."*), the dark comes down, and **the Chariot he stood in place of comes at once** where it was called (`PaimonGate.chariotComes`, from the type and point saved
  on him as `GroidChariotCalled`), straight into its Descent. One rite: Paimon, then Azazel.
- **His voice is now Dung Eater** (Elden Ring, the owner's pick; `tools/voice_clone.py`), every line retaken (the Echo's two too). The Door's and old Ash's lines are gone.
- Dev: `/groid paimon fell` (the last blow, as yours). Film: autoshot `paimongate` (the rite, the Summoning, felled, the Ash, the Descent).

**The guardian, redone again (2026-10-18, the owner; `claude/paimon-azazel-scenes`):** he is Azazel's guardian, not the last foe (never "kneel"), made of the gem
dust players pour into their gear, there to keep them from Azazel. The Summoning now shows his power: after *"I am Paimon. His guardian..."* a halo opens behind him,
five spears stand in it and are thrown into the floor before you, a crimson beam from his hand raises a pillar of fire and a ring through the hall (`PaimonScenes.Show`,
his own effects, nothing struck); then *"Thou hast come for him. Thou wilt never reach him."* and *"None pass. Not while one grain of me remains!"*. The Ash: he
falls in a fury (*"Not to a thief!"*), is pulled off the floor cracking with light (*"The dust... it will not hold!"*), cries to his master and bursts into gem dust
through the whole hall; it rains down; *"He comes."*. His live effects are cleared as it starts. Lines in the louder `pa_power/roar/rage/agony/despair` moods.
Azazel's Descent now knows what you did (Paimon, Helvar, the Titans) and his Mind Broken ends on what is unleashed (the tiers, the gems, the memories, the Mythic
ones waking). Film all of it in the real Lair: autoshot `azazelpaimon` (the rite with Paimon standing, the Summoning, felled, the Ash, the Descent, the Mind Broken).

**The Apotheosis and his second shape (2026-10-25, the owner; `claude/paimon-phase2`):** a harder second phase for the True Paimon only (an Echo still dies in
phase one); his numbers (life, damage) are unchanged, the owner's pick: harder through speed and workings.
- **The Apotheosis** (`PaimonScenes.apotheosis`, client `PaimonScripts.Apotheosis`, beats `PaimonBeats.Apotheosis`, ~41 s; every line given its silence, the owner's note) **replaces his own revival ceremony**:
  struck down in phase one he kneels (*"Thou hast broken the shape he gave me..."*), rises as the hall's gem dust streams into him (*"Then I will take another. Come
  back to me... every grain."*) and off whoever fought him (*"Even the dust in thy gear remembers whose it was."*), curls in it (`ash_form`), throws himself open in
  his second shape, and his last words in three takes with long silences between (`p_apo1..3`): *"Now see me... as he made me."* wide, *"I have
  reached..."* from below, heartbeats, then *"Apotheosis."* on his face (the owner's wording). His clips: `kneel_broken`, `dust_rise`, `apo_reveal` (slots 30-32); title **PAIMON, Gem Dust Incarnate**; boss
  bar "Paimon, Gem Dust Incarnate". Lines `p_*` in `tools/gen_voice.py` (padded). He is held (REVIVING, unhurt) until it ends, then `PaimonEntity.apotheosisDone`.
- **His second shape** (`PaimonEntity.gemForm()`: True and phase two): his own texture laid on gem dust's real colours (Apotheosis's `items/gem_dust.png`:
  indigo, periwinkle, blush; the owner's reference), its sparkle on every edge (`tools/gen_paimon_assets.py gem` -> `paimon_gem.png`, `paimon_gem_glowmask.png`,
  drawn lit), drawn x1.14, a pulsing periwinkle shell, gem dust shed as he moves; never still: `gem_idle` and `gem_fly` (fast wingbeats, spinning halo) in
  place of his idle and walk. New clips are keyed in `gen_paimon_assets.py ours` and each pose checked in Blockbench (`tools/bb_hand.py`; wing1 +z ~100 hangs it down).
- **The dust takes him and makes him** (the owner, 2026-10-25): after *"...whose it was."* his body comes apart (shells of him thrown off), a vortex of gem
  dust turns where he was, then it converges and forms him already in his second shape, curled, before the bloom; the gathering is scored with layered
  glass, wind and resonance (amethyst, riptide, elytra, respawn anchor, conduit). Three seconds after the scene he only watches (`PaimonCombatDirector.hold`).
- **His second shape's workings are gem dust, not red**: every effect he casts in it is flagged (move + 64) and `shaders/entropy/attack.frag` lays its colour on
  gem dust's ramp; his lights, the blink cubes, the sky's lines (`PaimonLook.gemRgb`) and the arena's air (indigo) follow. His Ash is played in his gem skin,
  its dust and flashes in gem dust's colours.
- **Music** (the owner, 2026-10-25, an exception to "no music": his fight only, never his scenes): "Twin Princes", its first half under his first phase, its
  climax (93.3-180.3 s) under his second shape (`client/PaimonMusic`, `tools/make_paimon_music.py`, events `music.paimon.one|two`).
- **Faster**: tempo 1.8 (was 1.6), pauses and cooldowns x0.45 (was x0.5), walk 0.46, teleport every 1.2 s, and 25% of his workings chain straight into the next (eased from 1.95, x0.38, 40%: too aggressive, the owner).
- **New workings** (second shape only, on his framework and visuals): *Shardfall* (shards fall where each player is going, 8 each, up to 4 players; keep turning),
  *Thousand-Facet Cut* (Severing Steps x5, quicker; every cut leaves a line on the floor that bursts 0.6 s later; first at 8+ blocks), *Apotheosis Nova* (ultimate, once
  under 45%: he rises under a growing sun, drags everyone in, then four shock rings run along the floor: **jump each ring**; he lands in a burst).
- Dev: `/groid paimon rise` (his first fall, as yours), `/groid paimon move shardfall|facet_cut|apotheosis_nova`. Film: autoshot `paimonrise`.

Branch `claude/paimon`. Canon: `lore/GROID_LORE_BIBLE.md` §6.3 (Paimon). The age around him: `docs/AGE_OF_THE_OPEN_HAND.md`.

## What the owner decided (2026-10-16)
- Paimon is **Azazel's lieutenant, the last gatekeeper of his mind** (the Nether Mansion). The one at the Mansion is **the real one**.
- He is **recurring**: broken, he turns to **ash** and is **reborn** when an altar is strong enough.
- The Overworld altars (the Calling's shrines) each have their own boss; a **strong enough altar summons Paimon** there, a lesser version (an **Echo**): still very strong,
  fast and wild, never the real one.
- From "Cult of Azazel: Wrath of Paimon" we take **only his body** (model, texture, animations reworked, a few sounds). None of its dialogue, story, NPCs, castle, dimension or code;
  no dependency on it or on Cosmic Entropy.

## Built
**Rig and clips (rebuilt 2026-10-16 after review).** His model as shipped had the head and arms on the root, not the torso, the torso pivoting at the neck and the legs at
mid-thigh, so any body motion left parts behind. `gen_paimon_assets.py` re-rigs it (torso about the hips; head, arms and legs hang from it) and **every clip is hand-keyed**
there (none of his are used): hover idle, flight, the cuts, the Royal chain, Horizon, rush, teleport, comet/dive, casts, Kneel, stagger, ash and ash-rise. Axes, checked in
Blockbench: Body -x leans forward; arms -x raise; legs +x trail; wing1 -z / wing2 +z lift. Review any clip with `tools/bb_hand.py` (paths must not contain `//`).

**He floats**: no gravity, flying movement, held ~1.4 above the ground with a bob, drifting after his quarry; idle is a hover, moving is flight.

**Effects** (`PaimonCast`, one packet per effect; `client/PaimonFx`): geometry, never particles: engraved sigil rings, warning lines, crimson beams, crescents of his
cuts, obsidian blades that fall and stand, impact rings with thrown shards, a black sun, columns of light. Cheap: vanilla batched render types (a handful of draw calls a
frame), no framebuffers or shader passes, frustum and distance culling, fewer segments far off, at most 96 live. Textures from `gen_paimon_assets.py` (premultiplied:
they are drawn additively). **Not his original effects**: those are a custom OpenGL pipeline (instanced meshes and GLSL shaders on Cosmic Entropy's GPU layer); porting
that code was not done (see Open).

**The body** (`tools/gen_paimon_assets.py`, never hand-edit the outputs; MIT credit in `NOTICE-paimon.txt`): `entity/hand/paimon` geo, texture, an emissive glow mask (eyes,
chest runes, halo, wing edges), 36 clips, 21 sounds (`groidcinematics:paimon.*`). His clips are resampled, **sped up** (attacks 1.2-1.45x), their big rotations **pushed**
(x1.1-1.25), and every clip gets the motion they lacked: wings and cape dragged behind the body's turns with a spring's overshoot, a halo that always turns and bobs, a head that
counters the body, breath. New clips: `idle` (full body), `walk` (a fast stalking glide), `ash`, `ash_rise`, `kneel`.

**The entity** (`openhand/paimon/Paimon`, an `OccultMob`, registered by `HandMobs` with GeckoLib): one of the Open Hand's (never hurts the cult, tagged `GroidHand`), rises out of
the ground, never strikes except through a working drawn on the ground first, no blow takes more than 6% of him, boss bar.

| | The True Paimon | An Echo |
|---|---|---|
| Where | before the Mansion's door | out of a full-strength Calling's pillar |
| Life / armour / damage (x `handHardness`) | 3200 / 22 / 28 | 1100 / 18 / 20 |
| Drawn | 2.0x, full colour | 1.6x, greyed, a little see-through, smoking |
| Phases | 3 (the ash at a third) | 2 |
| Wind-ups | x1, x0.9 (phase 2), x0.75 (phase 3) | x1.3, x1.15 (phase 2) |
| Warded | never | by the altar's seals, as the Hierophant |

**Workings.** Phase 1:
- **Royal Cleave**: slashes (a fan drawn, then a step through it); every third becomes the chain `royal_a`, `royal_b`, `royal_finisher` (throws you up).
- **Heavenbreaker Rush**: a gold line to you, then he runs it (fire). The True Paimon re-aims and runs it twice, three times in phase 3.
- **Crimson Horizon**: a half-circle nine blocks wide at the ground; it cuts whoever is standing on it. Jump it.
- **Blink**: smoke stands behind you a moment, then he is there, already cutting.

Phase 2 (`awaken`, a shockwave):
- **Seraphic Comet**: he leaps out of sight; a ring follows you, locks, and he comes down in it.
- **Imperial Halo Barrage**: rings open where you are going, one after another, and each becomes a pillar of gold fire.
- **Kneel**: a wide ring closes about him while his hand goes down. **Crouch (kneel) and you are only slowed; stand and you are struck down.**

The True Paimon at a third of his life:
- **The ash**: he falls to his knees in ash and stands up out of it, untouchable for about four seconds, mended 12%. Everything after is faster.
- **Phantom Procession** (phase 3): lines of ash cross through where you stand, and the ghosts of his cuts run them.

**The door** (`PaimonGate`, `compat/azazel/MansionSeal`). The ledger flag `paimon_ash`:
- **Standing.** Someone the Apex rule lets in is still turned away at the Mansion ("Paimon holds the door."), and the True Paimon is raised between them and the door if none of
  him is within 96.
- **Ash.** He is broken: the door opens to those the Apex rule lets in.
- **Reborn.** A Calling whose rite completes at **full strength** (`paimonStrength`, 10: all four seals standing and all six Believers praying) raises an Echo in the Hierophant's
  place, and the True Paimon is reborn: the flag is cleared and the door shuts. So leaving an altar alone has a cost far away.
- Once the Divine Chariot has fallen the door stays open and he is no longer reborn.

Config (`openHand`): `paimon`, `paimonStrength`. Dev: `/groid paimon status | true | echo | move <royal|rush|horizon|blink|comet|halo|kneel|phantoms|ash> | phase <1-3> | ash | reborn`.
Film: `./gradlew runClient -Pautoshot=paimon` (or `paimonbody`), frames in `run/screenshots/paimon_*.png`.

## Scenes and newer workings (2026-10-16, `claude/paimon-2`)
- **Scenes** (`openhand/paimon/PaimonScenes`, client `client/PaimonScripts`; wordless, title cards only): **The Door** (170 t) when the True Paimon is first raised
  before the Mansion; **Rebirth** (130 t) when a full-strength altar raises an Echo; **Ash** (150 t) at the True Paimon's final fall (not for `/kill` or the void).
  He is held still during the Door and Rebirth through `PaimonEntity.held` (read by the realm stand-in's tick hook). Dev: `/groid paimon scene door|rebirth|ash`.
- **Starfall Chain** (second phase, 6+ blocks, 1 in 3): he rises and three times a falling blade marks where you stand, then he comes down on it.
- **Crown Breaker** (any phase): whoever is 3.5+ blocks above him within 22 is met level, a blade is drawn over them, and they are struck back down.
- Film: `./gradlew runClient -Pautoshot=paimonscenes`.

## Not built / open
- **His original effects.** The look the owner wants is his mod's shader pipeline (`PaimonEntropyRenderer`, `attack.frag`, Cosmic Entropy's `ShaderProgram`/`RenderTarget`/`GlState`).
  Both mods are MIT, but copying their decompiled code into this repo was blocked by the session's safety check and needs the owner's explicit go-ahead.
- Cutscenes: his first meeting at the door, the ash (where it drifts), the rebirth at the altar. No words have been written for him; anything he says needs the owner's wording.
- He does not yet remember how he was killed (a counter per rebirth was proposed).
- Drops, his tier in `boss_rewards.js` (the Echo should never be tier 4: a tier-4 entry joins the Mansion's Apex rule), balance against players in Ancient gear.
- Flight: his flight clips are imported (`fly`) but he fights on the ground with leaps.
- The Castle Attendant and Castle Wizard bodies were looked at and not taken (the attendant is only the Cult's Welcomer).
