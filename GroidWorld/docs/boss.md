# Boss status

One block per boss worked on in a branch. Short on purpose; the lore is `lore/GROID_LORE_BIBLE.md`.

## The Divine Chariot (Azazel's mind, Cult of Azazel `netherman`)

Package `com.groid.cinematics.azazel`, config `netherman.azazel`. Redone from scratch in 0.12.0 (branch `claude/azazel-redo`). The True
Azazel (`azazel_human`, Overworld Maze) is below (0.15.0, branch `claude/true-azazel`).

### Scenes

| Scene | Key | When | Status |
|---|---|---|---|
| The Descent | `azazel_descent` | every time a Chariot comes into the world | done |
| The Mask Cracks / The Mask Falls | `azazel_phase1` / `azazel_phase2` | the mod's phase marks, 50% / 25% health | done |
| The Mind Broken | `azazel_fall` | its death (state 9), or any instant kill | done |
| Mercy offer (hand over a weapon, it leaves) | none | the mod's own, left as is | untouched |

### The fight (`AzazelFight`, branch `claude/azazel-harder`, config `netherman.azazel_hard` / `azazel_ward` / `azazel_tithe`)
The mod's Chariot prays while his statues are killed, so the fight was only that. Now he strikes himself, one move at a time, shown on the floor first,
**no on-screen text** (the Wisp talks). Health, hit caps and damage are the server's (kubejs), not ours. Judgment and the Tithe use the mod's own `AzazelSpikeEntity` (its model, texture and animation; its damage is the server's `HUMAN_SPIKE_DAMAGE`); the rings are vanilla dust, no textures of ours.
- Phase 0: Gilded Judgment (rings then pillar), Wing Wake (jump it), Kneel (glow holds you down). Statues alive 20 s feed him (heal + gold thread).
- Mask Cracks: Condense (pull then blast), Chains (statue rises beside a player, drag to him; kill it to break; 12 s then pulled and struck),
  Gilded Ground (gold fire patches, 14 s), the Tithe (armour wear; off by default).
- Mask Falls: rests 130 / 95 / 45 ticks, 2 chains, 3 judgment rings, **Apotheosis** every ~26-36 s (5 s gather fed by 3 statues; wall or >38 blocks stops it,
  killing every statue fizzles it and leaves him open x1.35 for 7 s; otherwise 60% of your max health).
- He comes for you himself (all phases; Smite from the Mask Cracks): **Wheel Rush** (a lane drawn through a player, he charges down it, slam at the end), **Smite** (the mod's spikes follow one player, five in a row), **Wing Cleave** (a gold fan, then his wings cut it; twice from the Mask Falls). Our hits are `mobAttack(Azazel)` scaled from his own attack_damage, so the datapack's armor shred/pierce (`Boss Base Armor.zip`, tier 5) applies.
- More: **Gilded Rain** (marked columns of gold all over the arena), **Wing Gale** (everything within 14 blocks thrown outward), **Orbit Blades** (the mod's `AzazelSpikesProjectileEntity` circles him in two rings, then flies at you).
- **His wrath** (`AzazelWrath`, the owner's picks, 2026-10-28, `claude/azazel-epic`; all made of what exists: the Cult of Azazel's entities, items, sounds,
  our clips, vanilla particles and display entities):
  - **Earthquake** (all phases): lanes drawn from him through each player and two beside, then the floor cracks down them (the floor's own block thrown up);
    it takes whoever is on the ground on a lane. The mod's own `AzazelEarthquakeEntity` breaks and places blocks (it would open the Lair onto its lava), so it is not used.
  - **Gaze of the Mask** (Mask Cracks on): a fan drawn, then a beam from his mask sweeps it, stopped by any block (the pillars are cover); burns.
  - **Crimson volley** (all phases): three salvos of the mod's Crimson Arrows, and his `AzazelSplashEntity` falling on marked spots, leaving burning pools.
  - **"You wear my work"** (Mask Cracks on; `reclaim`): he calls back the Apotheosis gems set in whoever carries the most (read from `affix_data.gems`;
    **the gear keeps every gem**, the owner, 2026-10-28). Their likenesses (display entities of the gems themselves) circle him for 15 s (+3 s a phase):
    the player gets Weakness and -7% attack damage and armour per gem's worth (rarity: common 1 .. ancient 2.5; at most -50%), he +6% damage and
    -4% damage taken per worth. Strike a gem (an interaction hitbox) to break it; all broken, it ends and he is open 5 s.
  - **Cult weapons** (Mask Cracks on; `arsenal`), his own item models on display entities: the **scythe** sweeps a drawn ring round him (jump it), the
    **spear** is thrown down a lane and stands in the floor, the **shield** floats before him 8 s (projectiles do nothing, blows from in front half).
  - **The congregation** (from the Mask Cracks, every 45-60 s): 4-6 Believers rise in two rows at the hall's edge and pray (the mod's `IS_PRAYING`
    pose, no AI); each heals him 0.25% a second (gold thread) until killed; a Manipulator with them, and a Gehinnom Guard from the Mask Falls.
  - **Mirror Chariots** (the Mask Falls, every 60 s while none stand; `MirrorChariot`, the mod's class with no mind, no boss bar, his model): two
    circle with him and cast Smite in turn; a blow shatters one (it gathers again 8 s later); only he bleeds gem dust when struck; every 12 s he
    trades places with one. Our scenes, fight and commands never take a mirror for the Chariot (`MirrorChariot.isMirror`).
  - **Last breath** (under 10% in the Mask Falls): a bell toll, then the hall darkens every 10 s (Darkness), rests of 10-22 ticks, Apotheosis every 15 s.
  Test: `-Pautoshot=azazelfight` forces every move at each phase it is in (three frames each, `az_fight_p<phase>_<move>_<tick>.png`), then breaks
  the called-back gems and strikes a mirror; `/groid azazel move <name> [phase]`. Run 2026-10-28 (`claude/azazel-epic`, through Paimon): every move ran
  at every phase it belongs to with no error; the called-back gems (2, worth 2.75) took the player to attack 0 and armour 8 to 6.46 with Weakness, and breaking
  them gave it all back and left him open. Found and fixed on the way: `fighting()` took the mod's own attacks (states 11-14) for "not fighting" and threw
  away every blow of ours in flight (quake, gaze, volley, reclaim fizzled whenever he used one); the test's camera spot was built before the floor was
  known (every frame faced a wall) and its health command lacked `set` (the player died on the first move).
- **Damage and hitboxes** (`AzazelDamage`, the owner, 2026-10-30, `claude/azazel-fight`): everything he deals is a share of his live attack damage
  (`AzazelFight.damage`), ours and the mod's alike. The mod's fixed numbers are put on that scale as they land: his launch/pull/wind/wheel (config over
  the launch's 8), Splash x0.8, flying spikes x0.45, fangs x0.5, his own arrows x0.25 (and the no-owner arrows he rains), lasers x0.35, the Midas ring x0.6.
  The mod's ground spike struck from tick 5 (before its chain is seen), only where the chain stood, and anything but its owner (his statues and
  congregation too): his spikes are tagged (`GroidChariotSpike`), their own strikes cancelled, and ours land when the chain is up (`SPIKE_LEAD` 12) on the
  whole ring drawn (2.2), with the mod's Wither. Every area counts a body, not its feet (`near`: + half its width); Wheel Rush hits what his body swept;
  Earthquake, the spear and the Edict lane are exact lanes (`AzazelEdicts.onSegment`); Wing Cleave's fan counts the body's width; Wing Gale 14 as drawn;
  Wing Wake's ring runs at 1.45 a tick (Paimon's ring draws it); Gilded Rain lands when its comet does (30). Apotheosis's 60% of max health is magic, so
  armour no longer takes it back to a scratch. Mirror Chariots are the Chariot's size (3 x 4.5).
  With BossScale (0.139.0+, `netherman:azazel` ALL at 8) his melee arrives already multiplied: `AzazelDamage.onHurt` divides that back out
  (0.141.0), and our own strikes run inside `BossScale.own`, so nothing of his is scaled twice.
- **On Paimon's meshes** (`AzazelPaimonFx`): the Chariot casts Paimon's ported workings' shapes (blades, sun, pillar, crescent, beams, impacts with their
  camera shake), drawn in Azazel's gold because the caster is not Paimon (`PaimonEntropyRenderer.gold`, `attack.frag` `vGem 2`). Only with GeckoLib
  (`WopBoot.active`); without it the floor warnings and every hit are the same. Redrawn: Wheel Rush (a gold trail, its impact), Wing Cleave (his crescent),
  Gaze (his beam, sparks where it lands), Gilded Rain (his comets), Earthquake (a burning fissure, bursts down it), Wing Wake (his running ring), the
  spikes' strikes, Condense, Gale, Kneel, the splash and spear impacts, Apotheosis (his sun gathering, its detonation).
- **His edicts** (`AzazelEdicts`, the owner's picks, 2026-10-30): **Halo of Swords** (Mask Cracks on: a halo opens over him, 5/7 swords stand in it and
  are thrown one by one at where each player is going, a ring marking each; they stay in the floor), **Gilded Sun** (Mask Falls: a sun gathers over
  him, its 10.5 ring follows one player, locks, and the sun comes down on it over 2.7 s; run out), **Edict Blade** (all phases: a colossal blade
  rises and is brought down a lane at one player; the lane is cut, the end bursts, a wall of gold fire stands along it), **Pillar of Heaven** (his last
  breath, at once and every 25 s: a column of light through him, then three rings out to 27.6: jump them or be behind a block). Test:
  `-Pautoshot=azazelfx` (no Paimon, no scene: the Lair, a quiet Chariot, then each edict and redrawn move forced at its phase, filmed in third person
  behind the player on the server's ticks, the pack's level/attribute datapacks loaded so the `[azazel] hit` lines are real: his attack ~500, Edict lane
  233 / burst 350, spike 317, Gilded Sun 1370; frames `az_fx_<n>_p<phase>_<move>_<tick>.png`), checked 2026-10-30; `-Pautoshot=azazeledicts` (the same moves
  after the Paimon rite); `/groid azazel move halo|sun|edict|pillar [phase]`.
- **Sky Wheel stall** (fixed 2026-10-30): `SkyWheel.mansion` runs `findNearestMapStructure` (50 chunks) on the server thread; with no Mansion near it
  retried every minute and froze the server ~50 s each time (seen mid-fight). A failed search now waits until the player has moved 800 blocks or 10 minutes.
- **Animation**: the real entity is posed by our own clips (`f_strike`, `f_charge`, `f_cast`, `f_gather`, `f_summon` in `azazel_cine.json`, from `tools/gen_azazel_anims.py`): the server sends `CineNetwork.FightMove(entity, clip, ticks)`, `client/FightMoves` plays it and `AzazelCineModel` lays it over the bones like a scene's actor. Poses reuse the cutscene poses (not yet reviewed in Blockbench).
- **Summoning**: statues *rise* (a gold ring closes for 2 s, then they stand, untouchable 1.5 s); he calls more between blows (every 15 / 12 / 9 s when 4 or fewer stand); each wave brings a **Gem-Keeper** (the Bossunit, tag `GroidGemKeeper`): while it lives his ward is 40% thicker, its death opens him (x1.35) for 5 s and breaks Apotheosis. A dead statue leaves a **sigil**: stand in it for 2 s to seal it, or it rises again once at half health (`GroidRisen`).
- A wave of statues at each phase (cap 12); x0.5 damage taken while any stand; no damage to him for 20 s and he enrages (judgment every 1.2 s).
- **The trial** (`AzazelTrial`, `GemCopy`, the owner's design, 2026-10-27, `claude/azazel-trial`): **always**, as his second phase begins (the owner,
  2026-10-28: no config switch any more; `AzazelTrial.due`: owed from phase 1 on however it is reached, a blow past both marks too, until it has run:
  `GroidTrialDone` on the Chariot, set only when it finishes, so one saved mid-trial runs it again; if no player is in range it waits). When the Mask
  Cracks scene ends, before the phase's wave, he hangs 7 over the floor, untouchable and casting nothing, and every player within 48 is drawn up into a ring 9 out and 5 up
  (a place there only if he sees it with no block between and the arena's floor is under it: never outside its walls), held by four short red
  shackle chains, wrists up and out, ankles down and out (`AzazelFx.BIND`, its param the height on the body; Levitation 255 holds them, drift is pulled back).
  **Every other creature in the arena** that would fight (his statues, the Gem-Keeper, anything `Enemy`) is chained where it stands: no AI, invulnerable,
  harmless (what it was is kept on it, `GroidTrialBound`, and restored at the end or when it loads). A player who comes in during the trial is chained
  with the rest and has their turn. One at a time, in random order, a player is let down
  5 from the middle and their **gem copy** gathers opposite (2 s of gem dust drawn down out of him). Both are set down only on a firm block that does
  nothing (`AzazelTrial.safe`: blackstone, glass...; never the Lair's `netherman:traphive`, which opens under a player into the lava below it, nor any
  block entity, fluid, fire or magma), the nearest within 5 of the spot. The copy is the player now (`GemCopy`, polished 2026-10-28, `claude/azazel-clone`):
  armour and off hand, **their best weapon** (`CloneWeapons.best`: the hardest-hitting melee weapon in their hands or inventory as they would swing it,
  Apotheosis affixes and Sharpness counted; a pickaxe/shovel/hoe only if nothing else; a bow or crossbow only with no melee weapon; a two-handed one
  (Better Combat) empties the off hand), arrows and supplies, **every attribute with all its modifiers**, **the curios and relics they wear**
  (`CloneCurios`: put on the copy, so Curios gives it their modifiers and relic code finds them on it; slots in `data/groidcinematics/curios/entities/gem_copy.json`,
  grown to the player's count; a curio whose code fails on a non-player is taken off, its stats kept), their effects; then health x10, armour x5, Resistance IV.
  **It fights as a player** (one goal, `GemCopy.Duel`): sprints and sprint-jumps at them, circles them between swings, swings only at full strength
  (20 / its attack speed), its weapon's **Better Combat attacks** in combo order with their reach, damage multiplier, upswing (the blow lands then, if
  they are still in reach and arc) and sounds, jumps into some swings for the critical (x1.5), raises a **real shield** (vanilla blocking) between
  swings and lowers it to swing, draws a bow to full and looses crit arrows while strafing. Its client plays the same Better Combat animations a
  player's swing does, and the weapon's hold pose (`client/CloneAnim`, Player Animator over the copy's player model; a left-handed player's copy mirrors).
  **Simply Swords** weapons hit through its own entity hit (`SimplySwordsAPI.applyEntityWeaponHit`: the unique's on-hit power, e.g. Tempest's elemental
  marks, implicits, gems), swings run its on-swing powers, and the right-click power is used when ready (`tryActivateWeaponAbility`, source `MOB`; e.g. Tempest's vortex).
  A copy that falls into his lava (or off the floor) bursts and gathers again on firm ground across from its player.
  It targets, hurts and is hurt by only its own player (and `/kill`); the chained neither hurt nor are hurt. Purple boss bar with its health. It ends when the
  copy dies (the player is chained again to watch the rest) or the player dies or leaves (the copy crumbles); there is no time limit (the owner, 2026-10-28:
  one of them must fall). Each player once; then all are let down (Slow Falling 5 s) and the phase's wave comes. Copies drop nothing, give no XP, are not saved; a
  Chariot saved mid-trial is restored on load (`GroidTrial` tag). Skin: the player's own skin recoloured on the client as Paimon's gem shape is
  (`GemCopyRenderer`, the `gen_paimon_assets.py gem` ramp and sparkle), sparkle lit, a periwinkle shell. He says one thing, as each copy stands, under the fight (`Bark`, his bank,
  `tr_reborn`, padded, `VOICES['azazel:tr_']` ~10 dB under his scene lines): "From dust... you are reborn." (the owner, 2026-10-27: no more than that).
  Its speed is raised so it chases as fast as its player sprints (a mob's ground speed goes as its speed attribute squared: at a player's 0.1 it crept).
  Armour x5 needs AttributeFix (in the pack) past vanilla's cap of 30. Test: `/groid azazel trial`, `-Pautoshot=azazeltrial` (checked 2026-10-28,
  through Paimon: health 200 -> copy 2000, Resistance IV on the copy though its player had V, armour 30 (the dev client has no AttributeFix: 19 x 5 capped),
  the Chariot struck for 500 mid-duel took nothing, only its own player's blows land, rechained after, released, the chained wither skeleton and blaze
  let go with their AI, and the Mask Cracks starts it on its own).
  The test builds the **whole Lair**, not its hall alone: `mansion_boss` and the five pieces the mansion's jigsaw joins to it (`mansion_cave` west,
  `mansion_entercity` east, `mansion_city4` north, `mansion_city1` south, `mansion_churchtop2` on its roof; no rotation), their jigsaw blocks cleared;
  the player is set down only on safe floor (`AzazelTrial.near`), carries a netherite pickaxe in hand, an iron sword and an awakened Tempest in the
  hotbar, a shield and two Cataclysm curios; `GemCopy.trace` logs every swing, blow, shield and power; `az_trial_swing_*` films its combo close up.
  Checked 2026-10-28 (`claude/azazel-clone`, without Simply Swords: see below): it took the sword, not the pickaxe; wore the curios; Better Combat's
  sword combo in order (slash right, slash left, stab) at 12.5 ticks a swing, blows at the upswing, crits off its jumps, its shield raised between
  swings; the second trial took the bow and loosed full-draw arrows. Simply Swords loads in the dev client again (its `-dev` jars remade with
  `tools/dev_remap_mixins.py`, CLAUDE.md); the Tempest path itself is not yet seen: in the 2026-10-28 run `CloneWeapons.best` rated the test's iron sword above the Tempest, so the copy took the sword.

### How he comes and goes (read from the mod's code, `libs/cultofazazelforge-1.1.4.12.jar`)

- **Rite:** place any block beside a Blackstone Socle (`netherman:nether_spawner`) ringed by 4 gold blocks (N/E/S/W) and 4 ancient debris
  (corners). The mod clears the 3x3 and spawns him in its spawn state (ATTACK_STATE 10).
- **Re-form:** Entity Respawner (`Boss Respawns.zip`, 36000 ticks) makes a bare one; eggs and `/summon` the same.
  Every way in is *an entity joining the world*, so there is one hook: `AzazelDirector.onJoin`.
- **Mercy** (after 5 attacks) and **death** are states of the mod's own `tick()`. Death (5% health) is state 9: a 10 s animation, his
  last line, then gold, the loot barrel and `discard()` (what Entity Respawner sees). No `LivingDeathEvent` on that path.

### How a scene holds him

New Chariot: pinned in state 10 (does nothing, cannot be hurt), unseen, and **waits** until a player is within 56 blocks, so a re-form
nobody was near for still plays when someone arrives. Then the scene plays and he is let go praying, as the mod makes him.
Phases: held the same way mid-fight, then back to state 0. Death: at the very end of the tick we catch state 9, show our scene, then put
him back at state 9 / tick 199 so the mod's own ending runs unchanged (gold, barrel, removal). `/kill` and the void are turned into the
same death. A client-only copy (`Ghost.actor`) is what is filmed; `AzazelCineRenderer` draws nothing for an invisible Chariot.

### How he is acted

The filmed Chariot is a client-only copy (`Ghost.actor`) drawn by `AzazelCineRenderer`, which is the mod's renderer (model, shadow,
glow layer) on `AzazelCineModel`: for the scene's actor every bone is set from an `AzazelAnims.Frame`, replacing the mod's animation.
The clips are ours, `assets/groidcinematics/animations/azazel_cine.json`, written by `tools/gen_azazel_anims.py` (poses in Blockbench
degrees, sampled every 0.1 s) and previewed on the mod's own model in Blockbench with `tools/bb_azazel.py sheet out.png azazel.<clip>:<s>`
(MCP plugin on :3000). Clips: `cocoon`, `unfurl`, `loom`, `tower`, `mantle`, `recoil`, `rage` (the blow at 0.62 s), `break`, `hang`.
A scene sequences them (`AzazelDescentScript.Act`: start tick, clip, crossfade) and adds touches: the mask's tilt, the mouth (the
`mouth` bone drops while letters are typed, `AzazelTalk.mouth`), the wheel spinning. The rig: `main` > `body` > `mask` > `mouth`/`nimb`,
`ring` (the red wheel), three wings a side (`wing_left`, `wing_left2` ×1.3, `wing_left3` ×0.7, each root > `wingp_p*` > `wingppp*`),
`flare` (kept at scale 0). Left wing Y+ swings forward, Z+ droops; `main` X+ leans towards the viewer. At `PHASE_STATE` 2 the mod's
low-HP model has no mask: the small face deep in the wheel (the Mask Falls and the death use it).

Everything he grabs or makes in the scenes is Apotheosis's own gems and rarity materials, drawn as their plain icons (no glow); only
what his death unlocks (Apotheotic Additions' tiers, its and Fallen Gems' new gems) comes from the other mods. Particle sprites must
be names in the particle atlas (`flame`, `generic_N`, `glitter_N`...); `Ember.sprite` falls back to `generic_0` for any other.

The Descent also draws a congregation (`AzazelStage.Congregation`: client-only Believers, standing until "Kneel", then `IS_PRAYING` row by row) and Helvar as blue
soul-fire (`Ghost.draw` of Block Factory's knight) on gold strings.

### Speech

His voice is White Mask Varre's (Elden Ring; the user's pick), cloned with Qwen3-TTS on Modal: `tools/gen_voice.py azazel` (run it
with the tools venv, `tools/.cache/venv`, `PYTHONUTF8=1` on Windows). The reference is cut from the recording on disk
(`voice_clone.FILE_SOURCES`); every line is directed (`MOOD['azazel']`: silky, mocking, superior), four takes a line, all lines in one
L4 container (`voice_modal.GPU`, default L4: cheapest per line; `GROIDCINE_GPU=L40S` for speed), Whisper and speaker match pick the
take, and `treat_clone` lays the other voices of the mind behind his (`doubles`: an octave under, one a hair sharp and late) in a
cathedral. Output: `sounds/voice/azazel/<line>.ogg`, `voice/azazel.json` (each line's ticks and loudness), the lang subtitles.
The scenes' beats are laid out from those lengths (`AzazelBeats`, like Helvar's); `AzazelTalk.voiced` types each line in the box at
the pace he says it and leaves it up at least two seconds after; the mask's `mouth` bone follows the line's loudness. A line with no
recording falls back to the old blips. Nothing he says calls anyone "master" or "my lord" (the mod's own `entity.netherman.azazel.death`
is never used by the mod).

### What his death unlocks

`AzazelLedger` (saved with the overworld) gets `chariot_dead` at `Fall.absorb` (his knowledge pours into the player); it posts
`AzazelLedger.ChariotFallen` and mirrors it as score `chariot_dead` on objective `groid_ledger`. Data reads it through
`AzazelConditions`: loot condition `{"condition":"groidcinematics:ledger","flag":"chariot_dead"}` and data/recipe condition
`{"type":"groidcinematics:ledger","flag":"chariot_dead"}` (checked at load: `/reload` after the flag). **Gating the mods' content
with these is pack data and is not done here.** The scene shows the ladder Common to Ancient, then BEYOND THE ANCIENT: Apotheotic
Additions' Artifact (Artifact Shards, #ec996b), Heirloom (Core of the Family, #bd2323) and Esoteric (Galactic Core, #551097), then a
ring of the new gems (Apotheotic Additions' boss gems and Fallen Gems'). Icons come from the pack's jars (`tools/gen_azazel_assets.py`):
Apotheosis 7.3.5-groid4 (the one the pack loads), with Apotheotic Additions' overrides winning (its Ancient material), animated strips
cut to their brightest frame.

### Lore (the pack owner, 2026-10-08; in the bible §6.3 and II.5.2 AS BUILT)

Azazel saw the power the Grown hold at the root of the world, and that they only tend it; he wanted their height, so he took it. The
gems are the world's power pressed into stone (the elements; the Titans' and great beings' blood); the materials are that power given
back as dust when gear is broken down. He gave the Builders the power to chain gods and they built him a cult; he gave Helvar the craft
of stealing and sealing souls to hold the Nether, and Helvar believes the throne is his. When the player breaks his mind, his knowledge
passes into the player: the tiers past Ancient and the new gems. What is left of the mind sinks towards his body in the Maze.

### Testing

**Paimon always comes first** (the owner, 2026-10-28): the dev world is new each run, so Paimon stands and any Chariot coming into the world
(the rite, an egg, `/summon`) is answered by him. Every mode but `azazelscout`/`azazelledger` begins as a player does: the rite raises Paimon, he is
felled (`groid paimon fell`) and his Ash runs into the Descent (`AzazelShots.paimon`; `azazelpaimon` films it). Never fake it with `paimon_ash`.
`./gradlew runClient -Pautoshot=<mode>`, always in the superflat dev world (`azazel_flat`, remade each run) and always in his real arena:
`netherman:mansion_boss` placed in the Nether, the rite built in the middle of its great hall (the upper cathedral, structure x 10, z 24,
floor at structure y 29, about 30 x 48 blocks and 19 high; not the narrow nave east of it) and its last block placed by a player, the
mod's own trigger. Every earlier Chariot is purged first (`/groid azazel purge`).
`azazel` (all of it, below), `azazeldescent`, `azazelphase`, `azazelfall`, `azazeldeath`, `azazelledger`, `azazelscout`.
Frames land in `run/screenshots/cine_azazel_*`; `python tools/sheet.py "cine_azazel_fall_*" out.png 3 640` makes a contact sheet.

Verified in game (Forge 47.4.10, Cult of Azazel 1.1.4.12): the rite (player-placed) -> Descent -> hurt to 49% -> phase 1 -> 24% -> phase 2 ->
last blow -> Mind Broken -> the mod's own ending (gold, barrel, removal) -> ledger flag set. Re-form (a bare `/summon`, what Entity
Respawner makes) -> Descent; spawn command -> Descent; second death. (see the run log in the PR / commit message for the final result.)

## The True Azazel (his body, Cult of Azazel `netherman:azazel_human`, the Maze)

Config `netherman.azazel_true`; `AzazelTrueDirector` (server), `AzazelTrueBeats` (ticks), `client/AzazelTrue*` (scripts). Voice: the Chariot's
(`azazel` bank, lines `t_*`), cloned again from his own recordings. Clips: `animations/azazel_human_cine.json`, from
`tools/gen_azazel_human_anims.py` (previewed with `tools/bb_azazel.py`, `GEO=azazel_human TEX=azazel_human ANIMJAR=azazel_human.animation.json`).

| Scene | Key | When | Length |
|---|---|---|---|
| The Sleeper Wakes | `azazel_true_wake` | his mask used on the headless body (the mod's state 1) | ~100 s |
| The Bow | `azazel_true_bow` | the offer answered Bow | ~15 s |
| The Refusal | `azazel_true_refuse` | the offer answered Refuse | ~12 s |
| The First Crack / The Spear Unbound | `azazel_true_phase1` / `_phase2` | 70% health / the mod's phase 2 (30%) | ~10 s each |
| The Hand Opens | `azazel_true_death` | his death (state 100, or any instant kill) | ~35 s |

How the mod runs him (read from `libs/cultofazazelforge-1.1.4.12.jar`): `BOSS_STATE` 0 dormant on the throne; his Azazel Trophy (the Chariot's
mask) used on him -> 1 (20 ticks) -> 2 (ten lines, `AzazelHumanCutsceneScreen`, 900 ticks) -> 3 (the offer, two buttons, 200 ticks, then the fight)
-> 4 (30 ticks) -> 5 (the fight); 100/101 death (a screen; his loot, the barrel and removal at 180 ticks). Bow (packet action 0): the mod
teleports the player home, builds a barrel of his armour and quota items, tags them `AzazelCultist` and removes him. Refuse (action 1): state 4.

How a scene holds him: as the Chariot's (invisible, unhurt, pinned in the mod's quiet state 1 with its clock kept at 0, a client-only copy
filmed), the mod's state restored after. The offer is answered on **our** screen (`AzazelTrueChoice`, which replaces the mod's own at state 3
once the Sleeper Wakes has been watched), over `CineNetwork.Choose`; the server plays the Bow or the Refusal and then calls the mod's own
`ServerPayloadHandler.handleAzazelCutscene` for that player, so its ending of each is unchanged. His death ends at state 101 / tick 170, ten
ticks before the mod's own removal; `AzazelLedger` gets `azazel_dead` when his body is let go.

The ten lines the mod prints for him are kept in order and voiced (`t_l1`..`t_l10`); between them: the Chariot was only his thought (a farce
to warm the stage), the Builders' chains and Helvar's throne were his hands, the Grown tend the root of the world and he means to close his
hand round it, every gem is a piece of him: be one of his hands. In death: the world grasped and never let go, and it will not let go of
the player either; under the maze the roots remember.

Testing: `./gradlew runClient -Pautoshot=azaztrue` (also `azaztruebow`, `azaztruewake`, `azaztruephase`, `azaztruedeath`): the Maze's
throne room (`netherman:maze_lpart2`) placed in the superflat dev world, the mask used by command (`/groid azazel true wake`), the offer
answered as a click. Dev commands: `/groid azazel true spawn|wake|hurt <percent>|kill|purge|quiet on|off`.

## The Hadean Enforcer (Hadean Breathe 0.25.5 on vzling 0.98.7)

Branch `claude/hadaen-enforcer-cutscenes-11a718`, package `com.groid.cinematics.hadean`, config `hadean_breathe.hadean`.

| Scene | Key | When | Status |
|---|---|---|---|
| The Last Oath (about 100 s) | `hadean_wake` | every time he joins the world: the Enforcer Altar (a Hadean Echo over it, 120 ticks), an egg, a command, a respawner | done, verified (altar path) |
| The Gate Holds (about 42 s) | `hadean_death` | his death | done, verified |

- **Hold:** on join he is held (no AI, unhurt, `spawned` set, spawn process off: the mod's own 290-tick spawn is his `aiStep` and does not run).
  Let go standing where the altar was, targeting the nearest player. Death: the mod runs it on `deathTime` (blast, altar remade, chest placed
  and removal at 120); the clock is held at 112 until the scene's blast beat.
- **His blast:** the mod's death blast (power 8, mob griefing) in a hall of a thousand chests stalled the server; `HadeanDirector.onExplosion`
  keeps the same blast with `ExplosionInteraction.NONE`.
- **Body:** `HadeanCineRenderer`/`HadeanPoseModel` (a `Performance.Sink`) clear his own animation and lay the scene's. His SPAWN clip keeps
  the upper body scaled away until its last seconds, so the kneel is our own (`HadeanPoseModel.kneel`, designed with `tools/bb_pose.py ... hadean`
  from `tools/bb_hadean.py`, Blockbench MCP on :3000); the rise and the arms-out stance are the clip. Dev: `/groid hadean look` scrubs his clips.
- **The nine nights:** his *echo* (a red spectre of him in his own model, posed through `HadeanStage.echo`) fights the clerk's dead (wither
  skeletons drawn as pale light) in `HadeanEchoFight`: slash, short kick, sweeps, double sweep, uppercut, guard, leap and slam, all his own clips
  (`HadeanEnforcerEntityAnimation`/`2`) cross-faded, every blow timed to a body that is there to take it (`Foe` arrive/die ticks, three styles of
  fall via `Ghost.draw(..., tilt)`). Edit the choreography in the constructor (fight ticks, 0 = "The clerk sent his dead"); `Wake.FIGHT` is its length.
- **Candles:** the candle is the real Treacherous Candle of Jaden's Nether Expansion (`NetherExpCandle`, found by registry name; hand-drawn
  fallback without it). On "Chained in his Sanctum" four more light in a ring round him; they are snuffed as the chains break. The dev client
  loads netherexp + Elysium API (runtimeOnly, `libs/`). Lore: the Sanctums are Helvar's factories for keeping Ignis (and the Enforcer) sealed.
- **Finale:** "Draw your weapon, stranger." (low camera creeping in, the guard stance, his legion standing up behind him as red echoes), then the
  eyes, then nine pillars of the King's fire and the title.
- **Look:** slow on purpose (long holds, silences between his lines), his lights are hand-drawn orbs (`HadeanFx.orb`), sound effects sit at
  0.3 of their written volume under his voice (0.12 while he speaks).
- **Voice:** `tools/gen_voice.py hadean`; clone of Yura (Elden Ring) from a 10.8 s reference kept in `tools/.cache/voice/hadean/ref` (not
  committed). **Modal is run for cost, not speed:** one container for all lines, an L4, Whisper small, 2 takes (`voice_modal.py`, `TAKES`).
  The Yura reference recording is gone from disk: the clone is now made from the shipped `wake_gate` take (`tools/.cache/voice/hadean/ref/ref.json`).
  Lines are one short thought each so they sit on their own beats; a reference line's words leak into the clone, so keep new lines out of its text.

### Testing
`./gradlew runClient -Pautoshot=hadean` (altar summon, command summon, both deaths), `hadeanwake`, `hadeandeath`, `hadeanspawn`, `hadeanlook`.
Always in the real arena (`hadean_breathe:enforcer_arena` placed in the Nether, a Hadean Echo summoned over the real altar). Delete
`run/saves/hadean_flat` between runs (the template's own mobs pile up and lag the server) and kill everything but the player after placing it.

## The Possessed Paladin / Orion (Legendary Monsters 2.2.3)

Branch `claude/paladin-cinema`, package `com.groid.cinematics.legendary.paladin`, config `legendary_monsters.paladin`.
Details: `docs/PALADIN_CINEMA.md`. Lore: the bible's ✎ fills of 2026-10-12 (Orion, warden of the Collapsed Kingdom).

| Scene | Key | When | Length |
|---|---|---|---|
| The Cursed Oath | `paladin_wake` | a sleeper (`is_Sleep`) joined or approached within 26 blocks | ~33 s |
| The stinger | `paladin_wake_short` | a Paladin joining the world awake (egg, scroll, command) | ~8 s |
| Orion | `paladin_phase2` | the mod's own phase mark (half health), once | ~22 s |
| Released | `paladin_death` | his death | ~32 s |

- **Hold:** NoAI + unhurt + position and rotation pinned, turned to the nearest player; flags in his persistent data (a hold left by a
  stopped server is released when he loads). Death: the mod's own death clock pinned at 99 (the mod removes him at 100) and let go in
  the dark after the fade, so his removal is never seen.
- **Body:** the Hadean pattern — his model is cleared and our performance laid on it through `PaladinStage.pose` (`PaladinPoseModel`,
  a `Performance.Sink`); his own clips (`PPAnims.sleep/Awake/death`, `PossessedPaladinAnimations3.secondPhase`) play *through* it with
  procedural touches on top. `PaladinStage.echo` poses a client-only `paladin_of_justice` ghost with the same sink (his soul, in the
  mod's own justice skin: the renderer draws it for that custom name).
- **Look:** a crypt lit only by the scenes — four soul-lamps drawn as film elements, guttering out one by one in strokes of ink; the
  ledger's seal (two counter-turning rings) burning on his breastplate; the curse's blue flood; at the end the soul column and the
  lamps alive again gold. The death HUD is the ledger in the air: his knights' entries struck out, and under them — NO ENTRY.
- **Voice:** Brother Corhyn (Elden Ring; the pack owner's pick) cloned in three treatments (curse / Orion / freed). `tools/gen_voice.py
  paladin` on Windows (the tools venv; the reference is cut from a Corhyn recording on disk), `tools/voice_clarity.py paladin` checks
  that no line ends weak or cut off. The scenes run on `PaladinBeats` fallback ticks until the takes exist.

Testing: `./gradlew runClient -Pautoshot=paladin` (also `paladinwake`, `paladinshort`, `paladinphase`, `paladindeath`): the crypt built
by fill commands in the `paladin_crypt` superflat (delete `run/saves/paladin_crypt` to reset), the sleeper a command summon with
`{is_Sleep:1b}`, the phase and the death by `/groid paladin …`. Dev commands: `/groid paladin wake|short|phase|death|quiet on|off`.

## The Luxtructosaurus (Alex's Caves `alexscaves`)

**Damage:** every damage is a multiplier of its live `ATTACK_DAMAGE` (`LuxFight.attack`: the pack's attribute datapack, Auto Leveling's bonus, our rage), never an
absolute number; blows are `mobAttack(boss)` (armor/protection shred apply). Primordial magma: the block's own hit skips fire protection (any magma, fight or not); the wave, geysers and thrown magma blocks
is true damage (`magmaHurt`, `trueHurt`) at the same multiplier, AC's hot-floor hit is cancelled, and its fire is always red.

Package `com.groid.cinematics.alexscaves.lux`, config `alexscaves.luxtructosaurus`. A Titan (lore: the Primordial Caves; made of primordial magma),
so it never speaks: title card is always LUXTRUCTOSAURUS (big) with an epithet (small).

| Scene | Key | When |
|---|---|---|
| The Primordial Titan (wake) | `lux_wake` | its summon animation (Ominous Catalyst in a volcano, egg, command) |
| Born of Primordial Magma (rage) | `lux_rage` | its roar animation outside a scene (the enrage roar) |
| The Magma Goes Cold (death) | `lux_fall` | its epic-death animation |

The body is the mod's own (Citadel animations: SUMMON 120, ROAR 60, EPIC_DEATH 120). `LuxDirector` holds it at the first frame (no AI, unhurt,
unseen for the wake) and lets go at `release`; at the end of the summon the server starts its ROAR. The scene's catalyst, fissures, lava
fountains, shock rings, soul light and ash are ours (`LuxScript`); the red sky and fog are the mod's own eruption status while it lives.
**The fight** (`LuxFight` the brain, `LuxMoves` the moves, `LuxGround` the ground it changes, `LuxRocks` what it throws). Between the mod's own
blows it makes one move of ours at a time, then rests (75-110 ticks, 30-55 enraged: below half health, faster and harder, and the Flood joins).
Every move is one of the mod's animations with its blow timed to that animation's frames (stomp lands at its tick 30, kick 8, tail 20-30, leap
lifts 15-25, breath 10-70) and real things, not drawings: the mod's tephra boulders, falling blocks, and the ground split, raised or turned to magma.

| Move (`/groid lux move <name>`) | What |
|---|---|
| `ash_rain` | roar; the mod's tephra flung high, arcing down on each player |
| `fissure_ring` | stomp; a shockwave rolls out, jump it |
| `magma_surge` | tail crack; the floor under each player, marked, turns to magma 8 s |
| `ember_brand` | breath; one player (two enraged) branded, blows up in 4 s |
| `meteors` | roar; a huge tephra boulder falls on each player (2 waves, 3 enraged, later ones led), the spot marked; blast 22-2d, magma crater 5.5 s, flying rock |
| `tail_sweep` | turns its back on the nearest, whips: 15/19 in a 160 (200) degree arc behind, three cracks split the ground; enraged, twice |
| `kick` | turns to you, kicks; a crack runs from the foot a block a tick for 24, flinging floor and you (15/19); enraged, a V |
| `geysers` | stomp; vents split open in lines toward the nearest 2 (3, three lines each), each erupts a column of magma falling blocks (13/17, launched) |
| `flood` (enraged) | roar; flood basalt platforms rise a block (one near each player, one spare), then the floor within 22 is magma for 5 s |
| `leap` | the mod's own leap onto a player 12-40 off; landing 16/20 within 9, stuns within 10, a ring of cracks, flying rock |
| `rock_throw` | turns, kicks: 2x2 chunks torn out of the floor (put back after 8 s) lobbed to where the nearest 3 (5) are going (12/15) |
| `magma_wave` | stomp; a one-block wall of magma rolls out to 26, a block per 2 ticks; jump it (14/18); enraged, two |
| `spit` | breath; 7 (10) tephra spat in a fan, bending toward players (8/11), each leaving a splash of magma |
| `roar_slam` | roar; everyone within 32 thrown back (harder the nearer); within 10, 8/11 and stunned once they land |

**Who moves the body.** While a move plays the boss is *held* (`LuxFight.hold`): its own MOVE and LOOK goals (the mod's melee goal, strolling,
looking) are switched off each tick with `GoalSelector.disableControlFlag` (the mob turns them back on every fifth tick, so it is redone every tick),
navigation stopped, and the move may turn it. Not NoAI: that stops `travel()`, so no gravity and no leap. A hold always runs out on its own time;
a scene (`LuxDirector.busy`) or its death drops every pending step and lets go; the `GroidLuxMove` tag that keeps our roars from playing the rage
scene is dropped whenever it is not roaring. A move that does not fit (no one to leap onto or throw at) is never picked; with nothing to pick it
looks again in a second.

**Up close** (`LuxFight.react`, between moves): a player at its feet gets its tail from behind, a stomp under it, a kick ahead (the mod's own
blow, ours throwing them with it). **Every stomp that lands stuns** players within 11 for 4 s (the mod's stomps too): no moving, jumping, mining
or striking.

**Red fire.** Players standing on primal magma or fissures, or just hurt by it, are put out (the mod sets them alight; that fire is orange), and the
fire its breath lays on the ground is removed as it lands. Its magma shows red dust instead.

**Primordial magma is true damage.** Standing on a glowing primal magma block or fissure (ours, or the mod's own volcano) takes health every 5 ticks
through `LuxFight.trueHurt` (health set directly, a lethal one through `hurt()` first so a totem can answer): 1.5, then +0.3 per bite in a row up
to 3.0 (6 to 12 HP/s). Armor, fire protection, Fire Resistance, Resistance, absorption and enchantments do nothing; nor does the Bone King's set.

**The ground.** `LuxGround` puts every block back on its own time, and only while it is still ours (mined or replaced meanwhile, it is left);
all of it goes back when the boss dies or the server stops. A crash mid-move would leave those blocks (they are not saved). Our tephra never
blasts blocks (its impact is cancelled and ours runs; one saved in an unloaded chunk comes back harmless), and our falling blocks never set down.
Autoshots: `./gradlew runClient -Pautoshot=luxmoves` (each move filmed on its own), `-Pautoshot=luxreact` (a player at its feet).
Dev: `/groid lux wake|rage|death`, `./gradlew runClient -Pautoshot=lux` (deep-flat world `lux_flat`; delete `run/saves/lux_flat` to reset).
Build jars `alexscaves-2.0.2` and `citadel-2.6.3-1.20.1` go in `libs/` (gitignored).

## The Realm Warden (EEEAB's Mobs `eeeabsmobs:realm_warden`)

Package `com.groid.cinematics.compat.eeeab.realm`, config `eeeabsmobs.realm_warden` (scene) and `eeeabsmobs.realm_warden_fight` (moves).
Lore: a Builder guardian gone wrong (the bible's ✎ row; the Wisp: "they still guard, they just don't know what"). It never speaks.

| Scene | Key | When |
|---|---|---|
| The Forgotten Construct | `realm_wake` | a dormant Warden's ACTIVATE (someone within its 12 blocks), or a Warden that joined the world awake (egg, command, re-formed) when a player first comes within 40 |
| Overload | `realm_overload` | the mod puts it in its second phase (half health); once per Warden (`GroidRealmOverloaded`) |
| Its death | `realm_death` | `LivingDeathEvent` (over its own 80-tick death animation; no hold) |

- **Hold:** NoAI + unhurt + inactive, turned to the nearest player, animation cleared (`RealmDirector`); at `release` the server plays the mod's
  ACTIVATE (90 ticks: voice at 20, left fist 45, right 54, both 70) and lets it go at the end.
- **Look (~19 s):** its hall as it is (the ruin's own lights; none drawn); its console types what it was left with (RW-01, REALM WARDEN,
  DORMANT → WAKING, POWER %, INSTRUCTION: GUARD, GUARD ... ?); the conduits crawl in, the power comes up out of the ground, arcs leap to it,
  the booster coughs and catches; the power peaks on its face and it boots; it rises in its own activation. Title REALM WARDEN / Forgotten
  Construct. No eyes are drawn in any of its scenes (it has none: the model's own glow only). No scan / target-lock section.
- **Arena gate:** the waking starts only with a player inside the Coreforge Ruins it stands in (`structureManager().getStructureWithPieceAt`
  on both, the same start, within 10 blocks up or down). Woken by someone outside (over its ruin, past its walls), its activation is called
  off and it is held dormant (`GroidRealmDormant`: NoAI, inactive) until someone comes in. A Warden outside any ruin (egg, command) needs
  someone within 24 blocks who can see it.
- **Power out of the ground** (`client/RealmArt`, other mods' art): Cataclysm's `soul_flame_strike_sigil` turning under it, Legendary Monsters'
  `soul_sigil` as the rune ring at the conduits' ends, Travel Optics' `blue_coral_bolt` geysers erupting at each conduit end (copied into ours as
  `textures/entity/realm/coral_bolt_*.png` by `tools/gen_realm_fx.py`: that mod is not on the dev classpath), Block Factory's `soul_shockwave`
  domes where it bursts out, Alex's Caves' `tremorzilla_retro_beam_inner` as a column pouring up into it, motes rising off the floor; all again,
  harder, as it rises. A missing mod falls back to EEEAB's rings and glows.
- **Overload** (~16 s, `client/RealmOverloadScript`): the blow; it shorts out (blue arcs all over it, its glow stuttering), folds to its knees
  (its ACTIVATE run backwards, client side), goes dark and smokes. The floor cracks red (EEEAB's `crimson_crack` strips, Hadean Breathe's
  `large_crack_1`), Cataclysm's `flame_strike_sigil` burns red under it, red coral bolts erupt in a ring (Legendary Monsters' `soul_pillar_explosion`
  as they burst), Alex's Caves' `tremorzilla_tectonic_beam` rises through it; its eyes come on red; it gets up in its own ACTIVATE (voice2);
  the fists come down and it bursts (`soul_explosion_red`, Cataclysm's `em_pulse`, a red dome, a wide ring of geysers, the tectonic column 30
  high); players within 12 are thrown back. Title REALM WARDEN / Overloaded. At the end: +40% attack damage and +15% speed (permanent
  modifiers, on top of the mod's own +20%).
- **Red:** from its second phase its glow and booster flame are drawn from its own textures turned red (`textures/entity/realm/realm_warden_glow_red.png`,
  `_exhaust_red.png`, `tools/gen_realm_fx.py`): `client/RealmLook` wraps its two `LayerGlow`s (`EntityRenderersEvent.AddLayers`), and a scene of
  ours (`RealmLook.Driver`) can flicker, darken or brighten either. The mod's own second-phase effect colour (`EntityRealmWarden.COLORS[1]`, cyan)
  is set red in place at load (`EeeabCompat.overloadRed`).
- **Death** (~11 s, `client/RealmDeathScript` + `client/RealmWreck`): it staggers in its death shorting out red; the core in its chest builds
  white-hot; it blows, and its own model is drawn piece by piece (head, booster, axe, pauldrons, arms, forearms, gloves, waist, torso, hips,
  thighs, shins, feet), each thrown from the core, tumbling, bouncing and skidding over the floor, arcs jumping between the lit ones; each
  goes dark at its own time, the head's eyes last; smoke; fade. Title REALM WARDEN / Powered down.

### The fight (`RealmFight`, drawn by `RealmFx` → `client/RealmFxClient`)

Combos of ours between its own blows, when it is on the floor, between animations, not leaping: two moves (three in its second phase), 3-6
ticks apart, then 55-90 ticks rest (30-55). Hits are `mobAttack(Warden)` × its live attack damage; the mod's electrified stacks. While a move
runs it has no AI of its own (`GroidRealmPin`, released on load) and can be hit.

**No particles.** Every effect is a server→client `RealmFx` message (`CineNetwork` id 41) drawn with textures: EEEAB's `guardian_laser.png`
(the beam sheet, the Cloud Golem's format), `surge_N` (lightning columns), `volt_explosion_N`, `big_ring` / `thump_ring`, `cross_flash`,
`glow`; Cataclysm's `lightning_storm_N`, `lightning_explosion_N`, `lightning_zap_N` and Legendary Monsters' `eclipse_bolt_N` when present
(EEEAB's otherwise). Bolts are jagged camera-facing ribbons, re-struck every two ticks, branching. Kinds: BOLT, BEAM, RING, BURST, LANE, DISC,
CHARGE, ARCS, LOCK, THRUST, STRIKE. Effects near the camera fade so nothing lands over your eyes. Its own entities still used: the
Earthshaker's pulsed grenade, the Annihilator's missiles.

| Move | What | Second phase |
|---|---|---|
| Booster Dash | lock + lane, 9-tick spool, 10-tick dash at 1.9 b/t, stomp | 2.3 b/t, often twice in a row |
| Arc Beam | 16-tick charge at its chest, then a 26-tick beam (laser sheet + two bolts) sweeping 64° across you | there and back |
| Chain Lightning | up to 3 locked, bolts from both arms, each jumping to 2 more within 7 | a second volley |
| EMP Bomb | pulsed grenades lobbed onto 2 spots; disc closes, three beeps, EMP: struck, electrified, Slowness III, Mining Fatigue, shields down | 4 bombs |
| Overcharge | 22-tick charge (arcs all over it), double fist slam, ring racing to 12 (jump it), lightning columns | 15, two rings of columns |
| Tesla Lines | ground pound; a lane at each of up to 3, then columns striking down it | a fan of 3 per player |
| Missile Rain | locks and closing discs round each player, the Annihilator's missiles onto them | 6 per player |
| Supernova | overloaded only: rises on its booster, a red star gathers over it 56 ticks (disc r 15), bursts: ×1.7→0.9 by distance, thrown and burning; behind cover ×0.45; then three rings of geysers | — |
| Collapsing Stars | overloaded only: 3 small stars over each of up to 4 players (aimed ahead of them), each bursts where it lands 34 ticks later (r 3.5) | — |
| Red Eruption | overloaded only: double fist slam; lines of geysers cracking out toward each player and 30° either side, then one under where they stood | — |

**Its body:** our moves have clips of its own model (`client/RealmClips`, generated by `tools/gen_realm_anims.py` from
`tools/realm_anims.json`, designed and checked in Blockbench with `tools/bb_realm.py`, which opens its decompiled model and its own
animations beside ours): beam (charge with both hands drawn in, fire thrusting them out, braced; a long one overloaded), supernova (arms up
to the star, fists down on the burst), stars (arms flung up), eruption (overhead, then into the floor), volley, dash, rain. `RealmFx.ANIM`
starts one; `client/RealmPose.Model` (put in place of the mod's model by `RealmLook`) adds it over its own pose. Overcharge, Tesla Lines and
EMP Bomb keep the mod's own DOUBLE_FIST_SLAM / GROUND_POUND / ELBOW_STRIKE.

**Damage:** every hit of ours is `RealmFight.strike`: its live `ATTACK_DAMAGE` (with every modifier on it: the pack's attribute
datapack, the mod's own +20% in its second phase, our +40% from the Overload) × the move's multiplier (×1.2 more overloaded), dealt by the
Warden itself (kill credit, its damage scaling by difficulty). Electricity (everything but the dash's body blow) is `groidcinematics:realm_shock`:
in `minecraft:bypasses_armor`, so vanilla's armor skips it and `strike` applies the target's armor and toughness at 75% instead (25% of the
armor bypassed); protection enchantments, Resistance and absorption still count, and the mod's electrified stacks on. The dash is its plain
`mobAttack`. The Annihilator's missiles and the pulsed grenades are the mod's own entities with their own damage. Missiles launch at 1.2
(was 0.5), turn onto their mark after 4-6 ticks (the mod's 10-18) and are at full speed (2/tick) at once (no 15-tick ramp).

**Overloaded, faster:** Arc Beam charge 16 → 10, Chain Lightning 13 → 9, Overcharge 22 → 14, Tesla Lines' lanes 17 → 9 before the
lightning comes down, EMP fuse 22 → 12, Collapsing Stars 22 ticks from a star over you to its burst (was 34), Red Eruption's geysers sooner.

**Overloaded** (`RealmFx.RED` or'd into the kind): every effect red (bolts, rings, the beam as Alex's Caves' tectonic beam, bursts as Legendary
Monsters' red soul explosion, strikes as red geysers), hits ×1.2 on top of its raised attack, and the three moves above in its combos.
New kinds: STAR, SUPERNOVA, GEYSER (Hadean Breathe's crack for its warning, then the coral bolt).

**Sound:** no Wither-like Harbinger sounds. Cataclysm's Prowler/Watcher `robot_hurt`, `prowler_idle`, `prowler_saw_spin_attack`, Harbinger
`harbinger_deathlaser_prepare`, `death_laser`, `harbinger_laser`, `emp_activated`, `rocket_launch`; EEEAB's `infrared_ray.target_lock`,
`relicron.active`, `relic_annihilator.active` / `.launch` / `.active_scope`, `nameless_guardian.accumulating` / `.creak`, `relic_observer.attack` /
`.electric_pulse`, `relic_earthshaker.launch_grenade`, `guardian_laser.shoot`; Alex's Caves `mine_guardian_scan`; Illage & Spillage's Engineer
`beeper.beep`. A missing mod is silent.

Dev: `/groid realm wake|phase|combo|move <dash|beam|volley|emp|nova|tesla|rain|supernova|stars|eruption>` (`phase` calls the mod's own
`setSecondPhase`, so the Overload plays; `/kill` it for its death), `./gradlew runClient -Pautoshot=realm` (`-Pautoshotgui` for the console
and scan HUD). **Always in its own arena, never superflat:** world `realm_ruins` (normal), `forceload` round 0 0, `place structure
eeeabsmobs:coreforge_ruins 0 0 0` (underground at y -20; the Warden comes from piece 2's `domain_warder_spawn` marker), the player put in
the most open line from it; waking, three moves, Overload, the overloaded moves, its death. Move frames get night vision (the ruin is dark).

## The Nameless Guardian (EEEAB's Mobs `eeeabsmobs:nameless_guardian`)

Package `com.groid.cinematics.compat.eeeab.nameless`, config `eeeabsmobs.nameless_guardian` (scenes) and `eeeabsmobs.nameless_guardian_fight`
(moves, its speed and its cooldowns). Lore: a Builder guardian gone wrong (the bible's ✎ row, the Wisp's "they still guard, they just don't
know what"; the waking's subtitle "Keeper of Nothing" is that line). It never speaks.

**Its home:** EEEAB 0.98.1 places it nowhere. The pack's datapack mod "EEEAB's Mobs - Nameless Guardian Returns" 1.0.1 (TheExiIedFeIIow,
`lowcodefml`) adds `eeeabsmobs:nameless_guardian_chamber`: one 43×24×43 jigsaw piece at y -20 (hot, cold, dry or rare overworld biomes,
spacing 108), boundary-stone brick over lava with ochre froglights; a NoAI pig tagged `namelessguardianspawnerentity` in the middle is turned
into the Guardian by the pack's `eeeabsmobs:tickper5secs` function (a `/summon`, so its rest position is set and it stands dormant).

| Scene | Key | When |
|---|---|---|
| Its waking | `nameless_wake` | a dormant Guardian when a player first comes into its chamber (or the mod's own ACTIVATE first, someone within 5); once per Guardian (`GroidNamelessWoken`): its later wakings, after it goes back to sleep at its post, are its own |
| Its madness | `nameless_madness` | its first ROAR (the mod's madness at 60% health); once per Guardian (`GroidNamelessMad`); its later madnesses are its own |
| Its death | `nameless_death` | `LivingDeathEvent`, over its own 51-tick death (the core building, the blast at 50); no hold |

- **Arena gate:** the chamber's own piece (`getStructureWithPieceAt`, the same start, within 10 up or down); never someone on the surface
  over it. A Guardian with no chamber (egg, scroll, command) wakes for someone within 16 who can see it. Creative and spectators never count.
- **Hold:** NoAI + unhurt + inactive, turned to the nearest player (`NamelessDirector`). At the waking's release it is set active and its own
  ACTIVATE (56 ticks) plays; at the end it is let go with the nearest player as its target (without one it would go straight back to sleep).
  The madness holds it through the overload, then plays its own ROAR (80 ticks; the mod makes it powered when that ends, as always).
- **Waking (~16 s, `client/NamelessScript`):** its chamber, dust coming down through the lamp light; its core stutters (a flare at the mod's
  core part, 2.6 up, 0.8 ahead) with creaks; its rune ring lights in the floor (EEEAB's `big_ring`, `crit_ring_1`, `radial_opacity_ring`,
  `glow`); the light climbs into it (a column, its guardian sparks spiralling up); its eyes open; it wakes in its own activation, the axe
  comes down (shock rings), title NAMELESS GUARDIAN / Keeper of Nothing.
- **Madness (~8 s, `client/NamelessMadnessScript`):** light breaking out through its seams (rays), its core white-hot, sparks spraying,
  the frame shaking; its own roar (its own shove throws everyone back at 32) with our rings and a column over it. Title NAMELESS GUARDIAN / Madness.
- **Death (~9.5 s, `client/NamelessDeathScript`):** the core building white; the blast (its own, ours over it: flash, rings, column);
  smoke rolling off the ash where it stood, its own drops (axe and core) in it, its last sparks, its rune ring flickering out.
  Title NAMELESS GUARDIAN / Laid to rest. The art is all EEEAB's (its rings, glows, flashes, `orb`, `guardian_spark_N`) in its glow's blue.

### The fight (`NamelessFight`)

Combos of ours between its own blows, when it is on the floor, between animations, not in its weak spell (`noConflictingTasks`: that
is the players' turn) and has a target: two moves (three mad), 5 ticks apart (2 mad), then 50-85 ticks rest (30-55). While a move runs it
has no AI of its own (`GroidNamelessPin`, released on load) and can be hit; it plays the mod's own animations for each move and ends them
before its own goals could take them up.

**Its own weapons, no particles of ours:** the mod's own `EntityGuardianBlade` (its own model and damage), `EntityGuardianLaser` (its own
beam, aimed by turning its head: the laser follows the head; its own 20-tick charge and damage), `ShockWaveUtils.doAdvShockWave` (the floor
breaking up into EEEAB's falling blocks), `EntityCameraShake`. Telegraphs are `RealmFx` lanes, locks, discs and rings (EEEAB's art, blue).
Hits of ours are `guardianHurtTarget` (its live attack damage × the move's share + its share of the target's health, the mod's way), ×1.15
mad; no life drain.

| Move | What | Mad |
|---|---|---|
| Blade Fan | its SHAKEGROUND slam (24); lanes, then a fan of 5 blades | 7, hits at 16, a second fan between them |
| Rupture | its heaviest slam (SHAKEGROUND 3, 26); the floor breaks up in lines racing out to each of up to 3 | 3 lines per player (±26°), at 18 |
| Hunting Lunge | lock + lane, its own pounce (crouch 13, spring, 9 ticks at 1.7 b/t, landing) | 2.1 b/t, crouch 8 |
| Sky Breaker | its LEAP crouch, an arc onto the furthest (disc where it lands), SMASH_DOWN: a ring of falling blocks, 8 blades all round | 12 blades |
| Searing Sweep | its laser (LASER pose), swept 76° across where you stood | there and back |
| Thousand Edges | mad only: its SMASHATTACK; three rings of blades (8, 12, 16), each turned against the last | — |
| Eye of the Storm | mad only: the laser down on the floor where you stand, turned all the way round, starting behind you (ring + disc warning). Jump it | — |
| Falling Sky | mad only: three quick leaps, onto each of you in turn | — |

**Faster:** +15% movement speed always (`Groid hunt`); its own pounce, smash, leap, laser and shake-ground cooldowns run 1.5× as fast
(2× mad). **Mad** (its powered state, each time): +25% attack damage and +10% speed (transient, gone when the madness ends).

Dev: `/groid nameless wake|madness|combo|move <fan|rupture|lunge|leap|sweep|edges|storm|sky>` (`madness` plays the scene and its roar; the
moves use the mad set when it is powered), `./gradlew runClient -Pautoshot=nameless`. **Always in its own chamber, never superflat:** world
`nameless_chamber` (normal), the datapack jar copied into `run/mods` (gitignored), `forceload` round 0 0, `place structure
eeeabsmobs:nameless_guardian_chamber 0 0 0`, the Guardian its spawner summons; the player put in the most open line from it; the gate
checked (in the chamber / on the surface over it), the waking started by the player coming in, five moves, its health set under 60% for
the madness (its own roar starts it), the mad moves, its death.

## The Twisted Warden (Yazz's Dungeons: The Sequel `ydtwo:twisted_warden`)

Package `com.groid.cinematics.compat.ydtwo.twisted`, config `ydtwo.twisted_warden` (intro) and `ydtwo.twisted_warden_fight` (moves). Lore: a Builder
guardian gone wrong (the bible's ✎ row); it never speaks, no story is invented. Commands: `/groid twisted wake|combo|move <pounce|rampage|shriek|quake|lash|barrage|pull>`.
Dev: `./gradlew runClient -Pautoshot=twisted` (the titans' flat world; frames `cine_twisted_wake_*` and `twisted_move_*`).

**Intro, Out of the Dark** (`twisted_wake`, `TwistedBeats`, `TwistedDirector`, client `TwistedScript`, ~17 s): the mod calls its private `beginIntroFrom` every
tick while it is dormant; `mixin.TwistedIntroMixin` hands that to the director, which holds it (invisible, NoAI, unhurt) until a player is within 30 blocks
and in sight, then plays the scene: tremors, rings of azure light and souls rising out of the ground, the burst, and at the release its own intro runs under
the scene (the director calls `beginIntroFrom` with `GroidTwistedWoken` set), then the title TWISTED WARDEN / Out of the Dark. Only a player ever wakes it.

**Fight** (`TwistedFight`): it only hunts players (`LivingChangeTargetEvent` refuses anything else, the nearest player within 96 blocks is always its target),
+30% speed (+25% more and +30% attack below half health, "enraged"), follow range +64, its own cooldowns capped low through reflection. Its own blows reach
further: swipes strike out to 15 blocks and 70° (was 9, 16°), the spin strikes and pulls out to 15 (was 7), the sonic boom gets two flanking beams (±24°), the roar
strikes everything within 20 (a shock and darkness). Between its skills it runs combos (two or three moves; four enraged) of seven moves of ours: Pounce (leap,
shock ring 13-16), Rampage (steering charge, double swipe), Soul Shriek (cone, twice, blinds), Seismic Quake (three waves; jump them), Tendril Lash (columns of
souls erupt down a line at each player; fans enraged), Sonic Barrage (salvos of beams at three players, led), Soul Pull (drags everything in, crush, then its own swipe).
Hits are `mobAttack` × its live attack damage.

**Look:** no particles, no ground warning lines. Effects are `TwistedFx` (network id 42) drawn by `client/TwistedFxClient` from other mods' art (Block Factory's
souls, shockwaves and rings; Legendary Monsters' ghostly and ground souls; EEEAB's soul fire strips; the game's sonic boom) in the Warden's own azure palette
(`0x1890F0`, `0x9CDCFF`, `0x0060C0`, sampled from its glow texture). **Body:** clips for our moves (`tools/twisted_anims.json`, designed in Blockbench with
`tools/bb_twisted.py`, Java by `tools/gen_twisted_anims.py` into `client/TwistedClips`), added over its own pose by `mixin.TwistedModelMixin` (its model is final).
