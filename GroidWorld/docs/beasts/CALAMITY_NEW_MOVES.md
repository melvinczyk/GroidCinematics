# Calamity new moves: handoff (2026-11-24, for the next session)

Branch `claude/calamity-new-moves` (worktree `.claude/worktrees/compassionate-allen-95c43b`, 2 commits ahead of 0.355.0; `origin/master` has since moved to 0.357.0:
**fetch and merge/rebase first, and renumber `mod_version` above whatever master holds**; two sessions collided on 0.354.0 once). Nothing on this branch is wired into the game
yet: it holds previews, clip generators and tools only. Read `CALAMITY_REDO.md` (the owner's rules) and `PITFALLS.md` P46 to P48 first.

## The task (owner, 2026-11-24)
Give every calamity **new moves of its own**, built with our libraries: effects from the vfx library / swarm method, **solid props with 3dixel**, **sprite textures with codixel**
(invoke those skills; read `docs/MOB_ART.md`, `docs/VFX.md`, `docs/PIXEL_ART.md`). Decided with the owner:
- **Waves of 3 to 4 calamities.** 2 new moves each, fully custom: own animation, own prop (3dixel) or sprite sheet (codixel), own vfx. **Nothing may reuse the shared `KotmFx.wave/ring/crater`, `KotmSig` ring/lane/rain/pull or the shared `vfx/kotm/*` kit.** No model or texture redesign of the beasts themselves.
- **Animation:** code-keyed clips (`tools/<beast>_fk.py`, like `tools/vissiyah_fk.py`), reviewed **frame by frame** in Blockbench; `g_*` clips only, the mod's own clips stay.
- **Approval:** per move, the owner sees the Blockbench GIF, the prop render and the effect sheet **before anything is built into the game**. They are strict: they catch what a skim misses.
- The 15 calamities still to do after Vissiyah (done): Titanoserpant, Grugantuar, Anguirus, Kinghog, Caligan, Dragan, Lucimus, Nostarion, Nectra, Fish Nectra, Titanosalmon, Skewdan,
  Grumpzilla, Anglopine, Jet Oxuwar (Gumborah, Kraken, King, Queen: only if the owner asks).

## Wave 1 (approved by the owner): Titanoserpant, Grumpzilla, Nostarion. Six moves
| Calamity | Move | What the player sees | Art | Status |
|---|---|---|---|---|
| Titanoserpant | **Undertow** | rears, slams its head down, a whirlpool opens under the target (hundreds of upright water droplets on a funnel and spiral), grinds, heaves up as a geyser bursts | droplet sheet (codixel) + swarm effect | **clip and sprite sheet done and shown; swarm preview done; the owner said the clip "looks good". Not in game** |
| Titanoserpant | **Tide Cage** | slithers a circle round the target leaving a ring of modelled water-wall panels that rise one by one, close in and burst | panel model + texture (3dixel), slither-circle clip | **preview done (2026-11-24, branch `claude/tide-cage`): `tide_wall` prop (`gen_kotm_props.py tide_wall`: rise, surge, burst) and `g_tide_cage` (4.0 s, burst at 3.45 s; fk_joints 0 detached); renders in `run/tide_cage/`. Awaiting the owner. Not in game** |
| Grumpzilla | **Tuning Forks** | plants three giant modelled tuning forks round the target; they resonate and the beams between them make a triangle that hurts inside (differs from the existing bell prop) | fork model + texture, beam-between-props effect | not started |
| Grumpzilla | **Jaw Clap** | close move: jaws clamp, a cone of air-compression streaks blasts from the mouth and staggers | streak sheet (codixel) + clip | not started |
| Nostarion | **Petal Gale** | petals gather into a rotating cloud, then stream out and home onto the target | cherry-petal swarm sheet + swarm effect | not started |
| Nostarion | **Antler Gate** | lowers antlers, a modelled cherry-wood gate opens, it blinks through as a gap-closer and gores on exit | gate model + ender glow texture, blink clip | not started |
The Grumpzilla and Nostarion designs are proposals; the owner approved the wave but invited objections on lore fit. No lore is invented: moves are mechanical.
After wave 1: waves 2 to 5 for the other calamities (the research below lists each one's current kit; the thinnest and most generic first).

## What exists on the branch
- `tools/titanoserpant_fk.py`: writes `g_undertow` (2.6 s; contact times 1.0 s slam and 1.55 s heave: **copy these into the Java `after()` ticks when wiring**, they are not read from the file). Helpers: `P`, `hold`, `sweep`, `sway`, `bodyp()` (whole-body pitch about the hind feet, carries the neck), `P2`.
- `tools/vfx_art/water_swarm.py`: the droplet sheet (12x16 cells, 4 frames x 3 shades, 5-colour hue-shifted ramp); `--preview out.png`; without the flag it writes `textures/kotm/fx/swarm_water.png` (**not written yet: only after approval**).
- `tools/fk_joints.py`: **forward-kinematics joint check, run on every new clip**: `python tools/fk_joints.py geo/kotm/kom/titanoserpant.geo.json animations/kotm/kom/titanoserpant.animation.json g_undertow` must say 0 detached pairs.
- `tools/bb_kotm.py gif <outdir> <sub>/<model> <clips>` now saves a GIF **and every frame in pages** (`<clip>_pN.png`, 300x300 tiles, 4 per row); env `CAM` (1 side, 0 rear 3/4), `ZOOM`, `FPS`, `PACE`; the body framing ignores effect cubes. `tools/bb_joints.py` (Blockbench-based) does **not** work: Blockbench does not update mesh positions between calls; use `fk_joints.py`.
- `tools/kotm_anim_audit.py` and `docs/beasts/CALAMITY_ANIM_AUDIT.md`: the static clip audit (noisy; its "still" flag misreads the mod's own clips).
- Scratch scripts (not in the repo, rebuild if needed): a montage that slices the page PNGs into one all-frames image; an Undertow swarm preview (python, projects the droplet sprites on a funnel then a column).
- Already merged earlier this session: 0.350 to 0.355 (box-beast break weakening, wound skin for Kraken/Gumborah/King/Queen, signature part sets `CalamityParts`, Vissiyah's redone Lava Beam and Titan Stomp).

## How to build a move end to end (from the research pass)
All paths: `K` = `GroidWorld/src/main/java/com/groid/cinematics/added/kotm`, `R` = `GroidWorld/src/main/resources/assets/groidcinematics`.
1. **Move code.** In the beast's entity class `registerAttacks`: `Attack.ranged(name, min, max, weight, cooldown, busyTicks, this::method).tag(...)`; also add the name in `registerMoves` (for `/groid kotm move <name>`). Body: `faceNow(t); play("g_x", ticks); root(ticks); after(tick, () -> {...})` (`KotmBeast.play/after/root`). **Tick numbers are hard-coded to match the clip's contact times.** Reference: `K/vissiyah/VissiyahEntity.java` (`titan_stomp`, `ember_rain`, `wingstorm`).
2. **Swarm effects** (Undertow, Petal Gale): extend `K/client/fx/KSwarm.java` (460 upright camera-facing sprites on a track, `entityTranslucentEmissive`, sheet in `R/textures/kotm/fx/`); spawned like `KotmFx.vortex` -> `KotmVortexEntity` -> renderer in `K/client/fx/KotmFxRenderers.java` (switch on palette/kind). Undertow needs two track shapes: a funnel (radius shrinking, sinking, faster spin inward; about 640 sprites, droplets 0.8 to 1.7 blocks) then a column (rises ~8.5 blocks, widens, falls out). A preview of both is in the owner's chat.
3. **Modelled props** (Tide Cage panels, tuning forks, antler gate): no new Java. `KotmFx.prop(this, "model", pos, scale, lifeTicks)` spawns `KotmPropEntity` (GeckoLib; chain `.anim()`, `.motion()`, `.tick()`, `.end()`, hit hooks). Files per prop: `R/geo/kotm/prop/<m>.geo.json`, `R/textures/kotm/prop/<m>.png` (+ `<m>_glow.png`), `R/animations/kotm/prop/<m>.animation.json`; generated by `tools/gen_kotm_props.py` (one function per prop; box-UV, 16 px/block, nose to -z, scale in the renderer never in the geo). Preview with `tools/bb_kotm.py sheet`. Existing examples: Anguirus geode/slab, Caligan saw, Anglopine quill.
4. **vfx json** (hit flashes, beams, bursts): `tools/gen_kotm_vfx.py` (`beast('<name>', ...)` / `sig('<beast>', ...)` blocks; running it rewrites every `R/vfx/kotm/<beast>/*.json`); started with `fx(name, pos)` / `fxOn(...)`; edit visually with `tools/vfx_editor/serve.py`; `VfxFilesTest` checks every file.
5. **Clips:** `tools/<beast>_fk.py` (copy `titanoserpant_fk.py`); the animation file is shared per beast and bone names must exist in the geo.
6. **Test** on the live bridge (`docs/AGENT_TESTING.md`; `python tools/agent.py start --keep`; `cmd groid kotm move <name>` forces a move; `cmd groid kotm brain off`; summon `groidcinematics:kotm_<name> ~ ~ ~20 {NoAI:1b}` for a still camera; `GROID_AGENT_PORT=25641`; need `libs/` as a junction to the main checkout's `libs`). Then versions, merge to master, tag per `CLAUDE.md`.

## Animation rules learned the hard way (all in `PITFALLS.md`, P46 to P48)
- **Review every frame, in two views.** `bb_kotm.py gif` with `CAM=1` (side) and `CAM=0` (rear 3/4); `fk_joints.py` before looking. The owner has twice caught what a skim missed: a clip where the bottom half did not move, and a body torn in half.
- **Bone hierarchy matters.** Rotations down a chain ADD. Titanoserpant: `neck` hangs off the ROOT (not `body`); `upperbody` and `lowerbody` are siblings 100 units apart under `body`: pitch `body` as a whole, never turn the halves against each other, carry the neck by `neck.pos`. Position keys: y up, **z toward the front** (opposite the geo). A negative x key raises the front. For each new beast, print the hierarchy first (`geo.json` bones: parent, pivot) and test each limb's sign with a throwaway clip.
- **Do not use `fk_polish.polish`** when bones are carried by hand: it overshoots `body` and `body.pos`.
- **Amplitude:** a 20 degree swing on a thick limb does not read in a side view; the body (legs, hips, tail) must act, not only head and arms. Holds must live (drift plus tremble about the held pose; `shake()` trembles about zero and un-poses the brace).
- Blockbench quirks: renders ignore W/H (300x300 tiles); a hidden effect cube can wreck the framing (`bb_kotm.extent()` filters them; Nostarion's leaf cubes still shrink it: needs another rule); the plugin has crashed on renders before.

## Calamity facts that matter for design (from the research)
Every calamity has the same skeleton: a `quake` combo, a second combo, one shared `KotmBeamEntity` beam, and 2 or 3 generic `KotmSig` slam/ring/lane moves. Real identity so far: Dragan's thrown sabers, Caligan's saw, Jet Oxuwar's rocket fist and grapple, Anguirus's geode, Nostarion's bramble, Grumpzilla's sculk bells; **Titanoserpant is the thinnest** (no props, thin vfx). Full per-beast lists: Anguirus (quake, rollcrash, seismic_beam, tectonic, spinestorm, pit, back_spines, slab_flip, spoil), Grumpzilla (quake, maul, sonic_beam, chorus, deafen, tongue_lash, spike_line, sculk_bells, blackout, sculk_eruption), Nostarion (quake, gore_combo, grove_beam, stampede, groveburst, antler_toss, sapling, grove, root_snare, bramble_wall, bellow), Jet Oxuwar (quake, haymaker, jet_beam, barrage, orbital, flurry, flank_boost, jet_slam, afterburner, rocket_fist, grapple_claw), Caligan (quake, sawblender, arc_cutter, sawstorm, scrapnel, buzz_saw, twister, saw_throw, saw_frenzy), Dragan (quake, bladedance, saber_beam, tempest, execution, saber_dash, saw_disc, saber_boomerang, guillotine), Titanoserpant (maul_combo, crush_coil, venom_jet, constrict, whiplash, spin, strike_rush), Grugantuar (hammerfall, iron_march, pile_driver, siege_stride, slag_sweep, carpet_bomb, piston_fist, shoulder_charge, rail_*).
Signature parts exist per calamity (`beast/CalamityParts`): breaking a part switches off the moves it powers; **a new move's name should be added to its part's lock list** if it uses that part (e.g. Undertow uses the head: add to Titanoserpant's "Venom Fang"; Jaw Clap to Grumpzilla's "Chorus Maw").

## Next steps, in order
1. `git fetch origin && git merge origin/master` on `claude/calamity-new-moves`; rebuild `libs/` junction if the worktree is new.
2. Ask the owner whether to **wire Undertow now** (they approved the clip; the swarm look was approved in principle) or finish the other five previews first. Then: `KSwarm` funnel/column, the move method in `TitanoserpantEntity`, `water_swarm.py` without `--preview`, the contact ticks, the lock list, bridge test.
3. Do Tide Cage, Tuning Forks, Jaw Clap, Petal Gale, Antler Gate in the same loop (design, preview GIF + frames in two views + `fk_joints.py`, owner approval, build, bridge test).
4. Wave 2 onward. Update `CALAMITY_REDO.md`'s status table and `ENDGAME.md`/`HUNT.md` as moves land.

## Other open items from this session
- Frame-by-frame animation review of the other 15 calamities' existing `g_` clips (renders are in `GroidWorld/run/bb/<beast>/`, gitignored; Jet Oxuwar and Fish Nectra were never rendered: the batch regex missed them). Known real faults: Vissiyah's roars cut to 12 to 25 percent of the clip; Lucimus `i_roar` cut at 41 percent; Dragan `blocking_stop` cut at 25 percent; Anglopine `attack2` cut at 41 percent; Anguirus pit freezes 16 ticks.
- Vissiyah's other clips (Nova Beam, Ember Rain, Firestorm, Wingstorm) are not yet reviewed frame by frame or fixed.
- King and Queen head names and every `CalamityParts` lock list are my guesses: the owner should check them.
