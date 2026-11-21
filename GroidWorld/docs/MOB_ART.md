# Mob art: models, textures and animations (read this before any mob work)

**This is the rulebook for every new mob, variant, prop or boss part.** It was written after the Dwemer constructs (2026-11-12) went
through five rejected rounds before the owner passed them. Everything that was rejected is listed under "Never do"; everything that
passed is under "Always do". Do not show the owner anything that breaks a rule here.

Tools (from `GroidWorld/`): `tools/bb_mcp.py` (talk to Blockbench), `tools/bb_dwemer.py` (build, render, export), `tools/dwemer_models.py`
(geometry, symmetry check), `tools/dwemer_paint.py` (hand-painted textures from source faces), `tools/dwemer_anims.py` (animations).
Use them as the pattern for other families: copy, rename, point at the new source mod.

**Any texture, animation or sprite work for a mob goes through the `codixel` skill first** (Skill tool; `~/.claude/skills/codixel`, linked to `~/Developer/tools/codixel`), following `docs/PIXEL_ART.md`. Start complex subjects from a reference image, preview before writing game files.

## The owner's standard, in one paragraph

A new mob must look like the artist of the mod it extends made it. That means **hand-painted** textures with soft, many-step shading and
purposeful detail (bolts, plate seams, embossed fretwork), never flat fills and never noise; **complex models** built from many small
layered cubes with real shapes (wheels look like wheels, ends of limbs are shaped); **perfect left/right symmetry** of model and texture;
and **animations** where nothing comes apart. If it would look out of place standing next to the source mod's own mobs, it is not done.

## Always do

### Before starting
1. **Check Blockbench is up** (`python tools/bb_mcp.py` or port 3000). If not, ask the owner to open it. Never guess a model blind.
2. **Study the source mod first.** Open its models and textures. Zoom textures 6x and write down:
   - palette: how many shades per material and how far apart they are (Mebahel brass: about eight, one small step apart);
   - how a face is shaded: Mebahel uses soft curved sheen bands, darker rims at the edges, embossed fretwork and glyphs;
   - how a model is built: many small offset cubes, round silhouettes from plus-shaped crossing stacks, parts layered over parts;
   - which parts can be reused (wheels, heads, armour plates, lenses, legs).
3. **Kit-bash from the source.** Build new mobs from the source model's own cubes with their original UVs on a shared atlas
   (`Kit.part`, `Kit.part_pair`, `kit_group`). A new enemy built from plain boxes was called "junk"; one built from the source's parts passed.

### Textures
4. **Hand-painted only.** Every face is either a source cube with its own UVs, or a face the source artist painted, **cropped to size
   (never scaled)** and **nine-sliced** so the painted rims survive (`dwemer_paint._pick` / `_slice`).
5. **Re-shade, don't repaint.** A part in another material (steel, iron, copper) takes a painted brass face re-mapped onto that material's
   ramp (`_reshade`). Use only the **middle six steps of an eight-step ramp**: no pure black, no pure white.
6. **Smooth transitions.** Neighbouring pixels differ by one shade step, never two or three. Few tones in between, close together.
7. **Glow is painted too.** A lens is a painted face re-lit onto a warm glow ramp, brightest in the centre, framed by a dark painted rim.
   Only lit pixels go into the `_glowmask`. Keep it in the material's family (warm aether light on brass) and use **one or two lit points
   per mob**, not one per part.
8. **Paint cloth and armour from the artist's own strips, hems kept** (`variant_kit.SWATCHES`, spec `sw/<name>[+<tone>]`). Pick a strip of the
   source texture by eye (zoom it 6x first), note how many rows at its bottom are the hem, and paint side faces with that hem along their
   bottom edge, ragged teeth and see-through gaps included: Mebahel ends every plate and cloth that way, and a straight edge reads as
   someone else's mob. Re-tone (`+shroud`, `+rime`, `+fur`, `+wood`) only onto tone ranges sampled from the same artist, middle steps only.
   Check each strip's coverage row by row before using it (a strip that starts on a transparent fringe paints invisible parts).
   *Hit:* the Draugr wave's first textures (smooth re-shades, straight edges) did not read as draugr.
   **Weapons are the mod's own item sprites** (`Variant.sprite_weapon`, sprites in `tools/refs/<mod>_items/`): one thin cube per run of
   opaque pixels in each sprite row, faces painted with exactly those pixels, the way Mebahel builds the swords in its models. Never a
   weapon from swatches or plain boxes (owner 2026-11-13). Re-tones use four middle steps: a whole mob in one re-toned colour, or teal
   teeth on near-black, read as jarring; mix the artist's materials (leather, iron, frost at the edges) as the source mob does.
9. **Detail with purpose.** Bolts at plate corners, seams where plates meet, fretwork on broad faces. Every mark should read as a part.

### Models
10. **Symmetric.** Every added cube is centred on x = 0 or has a mirrored twin (`Build.pair`, `Kit.part_pair`). A weapon or shield on one
   arm gets a twin on the other. Painted faces are mirrored about their centre line. Run `python tools/dwemer_models.py`: it prints any
   asymmetric cube and must print nothing.
11. **Real shapes.** A ball is a 10x6x10 with a 12x5x8 and an 8x5x12 crossing it, not one box. A wheel is the source's wheel (the Sphere's
    `r_wheel` group). A limb tapers in two or three pieces. The ends of things (bow tips, bolt heads, lances) are shaped: an arrowhead, a
    tapered tip, never a lone block stuck on the end.
12. **Never scale cubes in the model file.** Box UVs follow cube size; scaling stretches or crops the paint. Draw a smaller or bigger mob at
    a different scale in its renderer (`ConstructRenderer`: Arbiter 0.68, Ballista 1.3, Roller by size).
13. **One bone per moving part, pivot at the joint.** Every cube sits in the bone of the part it belongs to (a shield in the forearm bone,
    a hatch in the hatch bone), and every bone's pivot is where that part hinges. This is what keeps animations from tearing the model apart.

### Animations
**Beasts: follow `docs/beasts/ANIMATION_STYLE.md`** (the owner-approved style: planted IK feet, the body riding the legs, a steady head, a lagging tail, idles with a temper).

14. **Ten or more per mob**, each tied to a move in the entity's code (idle, walk, every attack, its telegraph, recovery, stagger, death).
15. **Animate bones that exist.** Every bone name in the animation file must exist in the geo. A misspelt bone is silently ignored in game.
16. **Mirrored twins get mirrored rotations.** If the left arm rotates (x, y, z), the right arm rotates (x, -y, -z).
17. **Loop types:** `loop` for idles and locomotion, `hold_on_last_frame` for poses held by code (wall, guard, anchored), `play_once` for
    attacks and death. Attack lengths in the animation must match the move length in ticks (ticks / 20 = seconds).
18. **Telegraph, hit, recover.** The windup must read from a distance, the strike frame must line up with the tick the code deals damage.

### Colour and value (added 2026-11-13, after the Delve wave 2 sheets)

Rules 4-9 make each face hand-painted; these make the whole mob read. `python tools/palette_check.py <id> [--sheet <sheet.png>]` measures
rules 19-21 and 23 (calibrated on the passed Dwemer and Draugr mobs) and writes a greyscale sheet; flat fills, shapes and patterns still
need the eye.

19. **Three materials.** A dominant (about 60% of the painted area), a secondary (about 30%), an accent (10% or less), plus at most two lit
    points (rule 7). Never one hue over the whole mob (the tool flags one hue other than the browns over 70%). *Hit:* the Gaol Carnager, Rime Brutehound and Fallout Incarnation, each one colour.
20. **Saturation follows the source.** A material the source artist painted keeps its own richness (Mebahel's brass is rich and passed).
    A re-tone onto a new hue stays at chroma 0.25 or under (chroma = max - min of r, g, b) wherever it covers a quarter of the mob or
    more; green, blue and purple read loudest. *Hit:* the Sludge Purgeraux and Sump Crayfish greens.
21. **One strong hue.** Two hues that each cover a tenth of the mob at chroma 0.25+ compete; mute one or shrink it to an accent.
    *Hit:* the Sump Crayfish (saturated orange legs on a saturated green body).
22. **The signature is the focal point.** The part a mob's mechanic lives in (weak point, bell, tank, rod, eye) holds its highest contrast
    and its glow, so a player sees where to look and where to hit. *Hit:* the Hush Dragger's bell could not be seen.
23. **Value check.** The painted luma from the 5th to the 95th percentile spans 0.40 or more (0.45 for a mob that is nearly all
    neutral): a light area, a dark area and the focal point show in a greyscale render. In a dark set a mob needs lighter values, not
    darker. *Hit:* eleven wave-2 sheets at 0.28-0.39 (the passed Draugr and Dwemer: 0.45-0.69; the Arbiter, 0.37, is carried by its fretwork).
24. **A variation differs in silhouette, not only colour.** Put host and variation side by side at 64 px tall: if they read as the same
    shape, it is a recolour. *Hit:* the Ferrous Matron (Silver Queen) and the nineteen hue-shift types.
25. **Accents have a cause.** Moss in seams, frost on edges and hems, rust where water runs, soot over vents, gold on trims. *Hit:* moss as a
    patch on the Arataurus's feet, an ice slab on the Cairn Troll's head.
26. **Presence by class.** Normal and advanced mobs near player size; elites a head taller or broader; minibosses at least 1.5x player
    height or 2x width at their render scale. *Hit:* the Soul Lich at 0.6.
27. **Set palette and family anchor.** A mob's dominant and glow come from its set's table; a
    family keeps one anchor material and one silhouette feature across all its members (Mebahel draugr: leather, iron, frost hems;
    Dwemer: brass). Draugr and Dwemer use Mebahel's own ramps.

### What a miniboss is (the Delve's bar)

Classes: **normal** (carries fights, one job), **advanced** (the family's silhouette with one visible change and one mechanic you must
answer), **elite** (dangerous by what it does, never alone), **miniboss** (its own arena). A miniboss passes all five:

1. A **signature** the player learns (a tell and an answer), not a stat and not a generic kit move.
2. A **state change** the player causes or sees (a weak point broken, a form shifted, a phase with a new rule).
3. **Presence** (rule 26) and a silhouette nothing in the set's squads has.
4. Its **own animations** for the signature.
5. It is **not one of its set's families or elites**.

Before any model, write a **brief** and show it: concept in one sentence, class against this bar, the silhouette change, three materials
and glow from the set palette, where the signature sits on the body. One owner per signature across the Delve (the register, section 6).

## Never do

| Never | What it looked like | Do instead |
|---|---|---|
| Flat or "procedural" painter (fills, gradients, generated plates and rivets) | flat panels, waffle grids, plastic | sample the source's painted faces |
| Random speckle or noise for texture | noisy, scattered, no structure | same |
| Wide shade ramps / big jumps between tones | harsh black and white stripes | middle six of eight steps, one step between neighbours |
| Solid colour blocks for lights or lenses | "solid blue everywhere" | painted face re-lit on a warm glow ramp, one or two per mob |
| One-sided parts, one-sided lighting baked in the paint | lopsided mob | mirrored twins, mirrored faces, run the checker |
| A single box for a round body | a cube, not a ball | crossing stacks, the source's own round parts |
| A wheel-less roller, a block on the end of a limb | "doesn't have wheels", "weird blocks on the ends" | reuse real wheels; taper and shape every end |
| New mobs from scratch in plain boxes | "junk" | kit-bash from the source model |
| Scaling cubes in the geo | smeared, cropped texture | scale in the renderer |
| Cubes parented to the wrong bone, pivots at the origin | parts float off or pass through the body when animated | bone per part, pivot at the joint |
| Animating a bone name that is not in the geo | the part never moves in game | check names after export |
| Big Blockbench payloads, many projects open, frame floods | Blockbench crashed | see "Using Blockbench safely" |
| Showing a design without rendering it | owner finds the problems | render, check every rule, then show |
| One ramp over the whole mob, or saturated colour on big areas | a blue blob, a gold block | rules 19-21; `palette_check.py` |
| A hue shift of a host called a variant | the same Prowler in six colours | a silhouette change (rule 24) |
| A pack mob made a miniboss by multiplying its health | a wolf at x5 health | the miniboss bar |
| Re-hueing a host's whole paint into the set's colour | washed-out desert mobs, muddy one-colour Toxic mobs (owner 2026-11-13) | repaint each colour class onto a designed hue-shifted ramp (`Variant.recolor`, `PALETTES`), never one hue; added parts from real blocks (`blk/`, `blkg/` lit). Leaving the host's paint unchanged read as lazy |
| Inventing what the pack already has | a hazmat trooper of boxes beside Alex's Caves' own hazmat suit | use the source's own model and paint (`java_model_geo.py`, `citadel_model_geo.py`) |

## Known pitfalls (systematic bugs found in practice: add every new one here)

Each of these hit a shipped mob. They will hit the next one too unless checked.

1. **Rotation signs: author in Blockbench editor values, never in file values.** Blockbench's Bedrock/GeckoLib export **negates X and Y**
   rotation (Z unchanged), and GeckoLib negates them back on load, so the game plays what the editor shows. The `.animation.json` therefore
   reads the opposite way: copying a sign from a file (or reasoning from one) into editor keys flips the move. Editor signs for a
   biped built like the Mebahel automatons (front at -Z, limbs hanging down): arm or leg forward **+X**, forearm bend **+X**, body lean
   forward **-X**, head looks up **+X**, left arm (at +X) lifts outward **+Z** (right arm **-Z**), left shoulder comes forward **+Y**.
   *Hit:* the Arbiter's lance thrusts went backwards (keyed -95 meaning "forward"). *Check:* render the strike frame in Blockbench, and
   compare with the base mod's own attack, where the arm goes forward at a **negative file** X.
   **Which way a model faces is not fixed:** most Mebahel models face -Z, but the Sphere faces +Z, and then every forward/back sign
   above flips (arm forward -X, lean forward +X). Before keying, find the model's front (the face, the lens, the crossbow's tip; the
   front camera's sign in `bb_dwemer.FRAME`) and read one of the base mod's attacks on that model. *Hit:* nearly "fixed" the Sphere's
   correct guard into a backwards one by applying the Arbiter's signs to it.
2. **Spins: never keyframe a continuous roll or turn that loops or that another animation interrupts.** GeckoLib blends 3 ticks between
   animations (the controller's transition); a bone stopped mid-turn (say at 180°) blends back to 0°, so the part visibly turns backwards.
   A loop that ends at 180° snaps back. *Hit:* the Brass Roller "rolled halfway and back". *Fix:* drive a roll from the ground the
   entity covers, in code (`BrassRoller.roll`, `ConstructRenderer.setCustomAnimations`), and key that bone only with constant or small
   swaying values so the blend never unwinds it. A one-shot spin must end on a whole turn (0, 360, 720).
3. **A bone the current animation does not key is blended back to rest by GeckoLib.** If code adds to a bone's rotation, every
   animation that can play at the time must key that bone (a hold at 0 is enough), or the code's value fights the reset.
4. **Stiff animation = too few bones.** Moving only the arm reads as a robot arm on a post. Every attack keys the wind-up against the
   strike, the forearm lagging and snapping straight, the body's twist and lean, the other arm counter-swinging, a step or lunge in the
   legs, the head on its target, and a settle after. The base mod's own attacks are the bar: match their bone count.
5. **Stale bone names in a base mod's file.** Mebahel's Spider Guardian `attack` names bones its model lacks; GeckoLib ignores them
   silently. Run the bone-name check after every export, and do not copy keys from a base animation without checking its bones.
6. **Check the base model's bone tree before animating its torso.** Mebahel's Centurion hangs its arms and pauldrons off `body`, beside
   `chest`, not under it: lean or twist the chest and the arms stay behind, so the torso passes through them, and the arms swing out
   from under their own pauldrons. *Hit:* the Arbiter ("its arms clip and move into its body"). *Fix:* reparent in the build
   (`arbiter()` in tools/dwemer_models.py: arms under `chest`, each pauldron under its arm; Bedrock pivots are absolute, so nothing
   moves at rest). Then a forward lean adds to the arms' swing: lower the arm keys by the lean. Also keep a body twist small (about 10°)
   and turn the striking arm out by as much, or a straight-ahead thrust sweeps across the chest.
7. **Scaling cubes in a geo stretches their box UVs** (see rule 12): scale in the renderer.
8. **A move's reach gate and hit ticks must name the limb and time that actually strike in its clip.** The brain picks a body move only if the
   limb's path in a time window passes the target (`Reach.bestTurn` / `fits`), and hits on the ticks it is given. Written by hand, they drift
   from the clip. *Hit:* the King (2026-11-12): `bite_combo` was gated on the crown head at 0.4 to 0.75 s (cocked back, 11 blocks up; its
   strike is at 1.25 s) and `head_sweep` on the fire head (lifted out of the way: the crown head sweeps), so neither was ever picked; the
   bites hit at 0.45 / 0.85 s against strikes at 0.40 / 0.775 s. *Fix:* measure each strike's low point from the server's own pose
   (`KingReachTest`: `Rig.pose` at the renderer's scale) and gate, aim and hit on those windows. *Check:* a reach test per melee clip, and
   in `-Pautoshot` the log's `[autoshot] struck by ... thrown ...` lines (every blow on the player and how far it moved them).
9. **Mebahel's Draugr models are posed at rest** (arms turned 32° and -15°, the head tilted) and their shoulder pivots are not mirrored
   (-4 and 5). Mirrored parts on such a rest read lopsided, and keys pile on top of the rest pose. *Hit:* the Draugr wave's first sheets.
   *Fix:* `Variant.neutral()` clears rest rotations and `_biped()` (tools/variant_models.py) sets the shoulders to ±5.5; our clips key every
   pose. *Check:* the front view of a sheet stands straight and mirrored.
10. **A part hung from a pivot swings like an arm: forward and up is +X in the editor.** A horn, lantern or flail hanging down from its top
   turns into the body at -X. *Hit:* the Draugr Jarl's horn went through his chest instead of to his mouth. *Check:* render the key frame
   from the side.
11. **Rigid gear follows the bone it rides.** A chest on the back stands straight up when the torso falls face down, and a 180° swing over
    the head lands it upside down. *Fix:* counter-rotate the gear's own bone (the Cairnbearer's pack: `DEATH_R`, `PACK_R` in
    tools/draugr_anims.py) and check the last frame against a floor (`side.py`-style render with a floor plane).
12. **Small glowing cubes render as flat colour blocks** (no room for a painted rim). A flame or wisp is a VFX effect anchored at an empty
    bone, not cubes. *Hit:* the Herald head's neck flame.
13. **A hovering mob on ground navigation never moves.** Vanilla `GroundPathNavigation` advances a path only while the mob is `onGround()`;
   one held half a block up (no gravity) plans paths and stands still. *Hit:* the Wraith Lord (2026-11-13): it floated where it was summoned
   for the whole autoshot fight. *Fix:* its own `createNavigation` with `canUpdatePath` true while hovering. *Check:* in `-Pautoshot`, a
   melee mob is next to the player within a few seconds.
14. **A flyer's reach test measures from its feet; in the fight it hovers.** A clip whose limb reaches the ground from the boss's feet misses
    a grounded target by the hover height. *Hit:* the Queen (2026-11-13): `tidal_lock` and `wing_shear` passed `QueenReachTest` and fired in
    game, but swept 6 to 10 blocks over the player (no `struck by` line). *Fix:* a body blow from the air stoops (`QueenBrain.stoop`: she
    sinks to just over the target's ground and holds through the hit window), and the gate measures reach from that height
    (`Reach.bestTurn(..., drop)`, refused past `MAX_STOOP`). *Check:* film the move with the boss airborne, not only on foot.

15. **`Variant.skin` rules match a bone or any of its ancestors, and the first rule wins.** A `('body', ...)` rule listed first paints
    every head, arm and leg hung under the body. *Hit:* the wave-2 repaint (2026-11-13): the Fallout Incarnation's hoods, the Arataurus's
    and the Dragger's heads kept the body's material. *Fix:* list the most specific bones first (heads, jaws, limbs), `body` last.
    *Check:* `palette_check.py` shows the material you meant in its share list.

16. **An added cube flush with a host face flickers (z-fighting).** A hood or plate whose face lies in the same plane as the host's head or body
    shows as hatched stripes. *Hit:* the Canopic Priest's hood (2026-11-13). *Fix:* stand it 0.1 proud of the host face (or inflate). *Check:*
    the three-quarter views of the sheet.
17. **A lens of 4 px or more gets an iron rim; small ones none.** `lens_face` frames a 4x4+ face in grey, so a lit boil or vein built from
    4-wide cubes reads as a grey square with a light in it. *Hit:* the Blistered Brute's flank boils. *Fix:* build round lit parts from
    crossing stacks under 4 px each; use a big lens only where a framed window is meant (a gauge, a visor). A lens picks its light from a host
    face: on a busy host (the Dwemer pipe block) it reads as a patchwork, so a dial is a calm face (`steel/still`) with a needle, not a lens.

18. **A generated walk must plant its feet.** A stepping loop built from a plain sine swing (`leg = -A sin(wt)`) moves the foot back during
    half the cycle and forward again during the other half while it is "down": the median stance speed is 0, so the body glides over legs that
    paddle in place. *Hit:* every `g_trot`, `g_strafe_*`, `g_back`, `g_turn_*` up to 0.246 (owner, 2026-11-14: "it slides"). *Fix:*
    `gen_beast_anims.g_gait`: each foot is planted for a share of the cycle and sweeps back at an even speed, the swing sized from the leg's
    drawn length so the planted foot moves at exactly the speed `BeastGait` plays the clip for (role `draw` = renderer scale x `BeastScale.K`,
    `walk` = the gait table's walk speed). *Check:* `python tools/beast_gait.py <model> <clip> <drawn scale>`: every foot's planted speed must
    equal the clip's played speed (Zinogre: walk 3.0, trot 5.5, prowl 1.8, circle 3.1, gallop 9.0, limp 2.5 blocks a second); a 0.0 is this bug.
19. **A gait clip that flips every few ticks is a stutter and a glide.** Each change of the movement controller's clip blended 4 ticks (legs
    frozen) and restarted the new loop at frame 0. *Hit:* Zinogre, 2026-11-14 (prowl/walk/circle/strafe chosen fresh each tick with no
    hysteresis). *Fix:* `BeastGait.Controller` carries the stride's phase from one stepping clip to the next with no blend (all are built on
    one stride), each threshold has room either side, and the turn rate is read from the synced yaw (`getYRot`, not the client's easing
    `yBodyRot`). Do **not** add a minimum hold on a gear: tried, and it kept clips the body had left (a back-step clip on a body going forward,
    its rate pinned at 0.4: 18 glide ticks in 68). A move that carried the body ends with its leftover speed damped (`BeastKit.run`), or it slid
    5-9 blocks a second for a few ticks after a leap. *Check:* `/groid beast gaitlog` on, fight it 30 s, off; in latest.log `[gaittick]` is every
    tick the legs show and `GLIDE` marks one whose clip cannot keep up (rate pinned at 0.4/2.4, or an idle while moving). Zinogre after the fix:
    1 GLIDE in 64.
20. **A giant must not strafe.** `MoveControl.strafe` pushed Zinogre sideways at 6 blocks a second on a sidestep clip that carries 1.9: the clip
    plays at its 2.4x cap and the body slides. *Fix:* the Hunt beasts circle by walking an arc (`BeastEngageGoal`: a wanted position round the
    target at walking speed, the body turned along it) on `g_circle_l/r`. *Check:* `/groid beast client` while it circles: `walk`/`circle` at
    rate ~1, never `strafe` at 2.4.
21. **A move that carries the body needs a clip that runs.** `BeastKit`'s DASH played `empty` and the beast glided 20 blocks a second on its
    idle. *Fix:* the dash plays the beast's `g_gallop`. Any new move that moves the body (a dash, a charge) names a clip whose feet travel.
22. **A flip or roll about the root turns about the feet.** The root bone's pivot is at the ground: a 360 about it swings the body through the
    floor (Zinogre's flip went 50 px under). *Fix:* add the matching offset so it turns about the body's middle (`hunt_anims.h_flip_slam`, `cy`),
    lift it clear, tuck the tail. *Check:* `python tools/bb_ground.py <model> <clip>` (lowest posed cube per sample; within ~2 px of the rest
    feet is ground, more below is a clip into the floor).
23. **Hunt one-shots are authored in real seconds.** The procedure controller plays at the family TEMPO (1.7): the generator stretches one-shots
    by it (role `tempo`), never loops (they play on the movement controller). Server-side timing uses `Hunt.ticks` (file seconds / tempo).

24. **An entity-keyed `WeakHashMap` is shared by the server and the client in single player.** `Entity.equals`/`hashCode` compare the network
    id, and the client copy has the server's id: one map entry for both sides, written from two threads. *Hit:* `BeastGait` (the client read the
    server's last position against its own lagging one: a beast walking forward measured as backing up, `g_back` pinned at 0.4, the clip
    flipping every tick: 592 clip changes in a 40 s Anjanath fight, 76 after) and `Hunt` (client sync packets rewound the server's act and its
    start tick). *Fix:* `BeastMaps.weak()` (Guava `MapMaker().weakKeys()`: identity keys, concurrent) for every per-entity map in `added/beast`.
    *Check:* any new `Map<Entity|Mob|LivingEntity, ...>` uses `BeastMaps`.
25. **A frame with no controller on the bones pops toward the rest pose.** GeckoLib eases undriven bones to rest over `getBoneResetTime()`
    (default 1 tick). *Hit:* the end of every move, the frame before the movement controller took over. *Fix:* `BeastPartsHolder`/`KotmBeast`
    return `BeastGait.BONE_RESET` (5); the blend space (27) drives movement with no controller at all.
26. **A beast's action is the server's state, start to end.** The old path sent a bare clip name the server cleared to "undefined" 3 ticks
    later; the client was never told when the server freed the body (a move's end, a cancel, a flinch), so it slid on in the attack pose, and a
    repeat inside 3 ticks was lost. *Fix:* `BeastAnim`: `action`/`stop` on the server, synced as `clip|serial` and never cleared, ended at the
    clip's own length; one `Body` controller plays it. Start every action through `BeastKit.play`/`Hunt.play` (they call `BeastAnim.action`).
27. **Movement is a blend space, not a clip switch; the look is chosen on the client.** Picking one of ~11 movement clips per tick, each at a
    rate re-read every tick, is the "animations fighting" look. *Fix:* `BeastPose` (a render layer, first in each converted renderer): every
    movement clip weighted by the smoothed body motion, eased, on one stride phase with a per-clip sync marker; the action cross-faded over it;
    the look last. Two traps it hit: (a) a bone no movement clip keys must start from its bind or the action's pose, never the bone's current
    value (that is our own last frame: the head added its look onto itself, -16 rad); (b) the synced head yaw flips on the server (the move
    engine snaps it to the body, the look control turns it to the target), so the look picks its own target on the client and wraps the angle.
    *Check:* `/groid beast gaitlog` on, fight 30 s: `[pose]` lines show `frozen 0/n`, and every `jump` over 0.6 is inside an action (`act 1.00`).
28. **Planted fore paws tucked up whenever the body moved over them.** `beastrig.act` plants paws in the world under root motion and, past
    their reach, tucks them up under the chest (right for a leap). But a rear-up, a sit, a skid (`rootz`), a spin or a lean also outruns or
    out-reaches the fore paws, so they hung 15-60 px in the air in 25 of Zinogre's clips with the hind feet on the ground (owner, 2026-11-15:
    "you put the front legs up too high", `g_trip`, `g_break_tail_tip`). *Fix:* the `plant` control (`beast.plant_auto`: on for the fore legs
    while `rooty` is under ~6 px): a paw that is outrun slides along the ground after the body, and one that is out-reached reaches straight
    down; a sit lowers the body (`rooty` -7) so its straight fore legs touch. *Check:* `python tools/beast_paw_scan.py <beast>_anims`: a fore
    paw over 12 px while both hind paws stand ('held') should be a deliberate raised paw (a slam's tell, a claw), nothing else.
29. **A winged beast's rest pose is its wings spread (a T-pose); every source clip folds them.** Rathalos round 1 (2026-11-15, owner: "way too
    stiff and doesn't take into account its wings... they are not always stretched out"). Cause: anything that leaves a wing bone at 0 shows it
    spread flat. Fix: profile every source clip's wing tracks first (Molang included: idle_normal breathes the shoulder +-6 with the elbow and finger
    lagging), build the folds from them (`rathalos_anims.FOLD`, `AGGRO`), default every clip to a fold, open only inside moves, lag each joint behind
    the last and keep a breath under them. Check: no sheet shows a flat wing outside a move that spreads it (docs/beasts/RATHALOS.md, "The wings").
30. **A bone named like another beast's hidden part vanishes in game.** Rathalos 0.258 (owner: "the body isn't rendered, just the legs"): the re-rig
    added a bone `chest`; `MhefBoot.Model` hid every bone named `chest` (Torvosaurus' saddle chest) on every MHEF beast, so the neck, head and wings
    on it disappeared, while Blockbench showed them. Fix: hiding lists apply to the beast they were written for (`instanceof DinoTorvosaurus`).
    Check: after any re-rig, look at the beast in game from three sides before anything else; grep the renderer for bone names you add.

31. **A cat's spine ranges open a seam in a stocky body (Arzuros, 2026-11-15, owner: "the back part is in the air disconnected" in `g_startle`).** The re-rig
    cuts the body into chest / body / pelvis pieces that rotate about their own pivots; 20-30 degrees of `arch`/`bend`/`curl` on a short body swings the
    pelvis (rump, hips, hind legs) away from the waist. *Fix:* scale the spine controls for the body and cap chest/pelvis rotation (`clamp_spine`,
    9 degrees), applied to EVERY clip (idles write the bones directly). *Check:* a side sheet of a rear-up, an arch (startle) and the stretch idle.
32. **Hand-keyed leg zigzags make legs spaz; parts under the ground are the standing top failure.** Keying `<leg>_y/_z` as a fast sawtooth, looped foot
    keys and a hand-built run loop fight the rig's planting (BEAST_PLAYBOOK "Before you start" 3). *Fix:* deliberate held beats only, the real gait for
    a move that travels, `beast_paw_scan.py` and `bb_ground_fix.py` after every generation. *Check:* `bb_ground_fix.py --check` lists what is still under.
33. **A beast copied from a cat inherits a cat's speed.** 13 b/s bounds on a bear. *Fix:* set the character's speed (walk, lope, chase) per beast; only
    agile and T-rex-style beasts run fast.

34. **A GeoRenderLayer's `partialTick` is garbage in GeckoLib 4.8.4** (it is `packedLight`): anything animated from it runs at 20 fps. Use
    `Minecraft.getInstance().getFrameTime()`. Hit: every converted beast's pose (BeastPose) until 0.260 (owner: "they look like 20 fps").
35. **Replacing a source's clips is wrong; add beside them.** Re-rigging moves pivots and parents, so the source's own clips must be RETARGETED
    (`beastrig.retarget`, world matrices matched per frame), not dropped, and the mod's own attack procedures keep running (BEAST_PLAYBOOK "The two
    owner rules"). Hit: Arzuros's slash and big attack were switched off by the overhaul (owner, 2026-11-15).
36. **Generated gaits sat low and spun limbs 360 degrees; the gates passed them.** `base_crouch` + each gait's `drop` sank the body 6-11 px; IK branch
    flips were kept continuous by `unwrap` and spread over ~8 keys by `limit_limbs`, so a thigh made a full turn each stride while the jerk audit (max step
    85 deg) saw ~47 deg steps. Hit: idle/walk/run of all eight re-rigged M3H beasts, 0.255-0.268 (owner, 2026-11-15, Uragaan). *Fix:* the originals are
    restored (`tools/restore_base_clips.py`) and never regenerated; *check:* `tools/beast_fidelity.py` (LOW, SPIN against the mod's own). docs/beasts/BASE_CLIPS.md.
37. **A lying pose grounded by its lowest point floats.** A leg stuck out sideways touches the ground and the body hovers 10-60 px up (`g_down_struggle`, every
    beast). *Fix:* build lying poses from the mod's own (death's last pose); *check:* `beast_fidelity.py` FLOAT measures the BODY cubes, not any cube.
38. **A head driven by blow targets goes into the floor.** Nargacuga's generated slams put the head 5-26 px under the ground; the ground fix only judged the
    feet. *Fix:* `tools/beast_head_clamp.py` (neck pitched up just enough, eased); *check:* `beast_fidelity.py` HEAD.

## Repainting a host (wave 3, 2026-11-13/14: what the owner accepted after three rejected rounds)

Rejected: a host left in its own paint ("lazy"), a host re-hued into one set colour ("washed out", "muddy"), props of plain boxes and
invented gear where the pack already has the thing (a boxy hazmat trooper beside Alex's Caves' own suit). Accepted direction:

1. **Use the pack's own art for what it has.** A slime is the vanilla slime; a hazmat trooper wears Alex's Caves' hazmat suit and carries its
   raygun. Java models convert: `tools/java_model_geo.py` (vanilla LayerDefinition), `tools/citadel_model_geo.py` (Citadel AdvancedModelBox:
   Alex's Mobs and Caves, Cataclysm). Armour with two layers goes on one atlas (`kin_models.hazmat_suit_host`).
2. **Repaint each colour class, not the whole mob.** `Variant.recolor([(bone text, test(rgb), palette)])` (or `kin_models.repaint` with v.skin's
   rule form) keeps the source's shading and lays each class (a suit's yellow, its straps; a crab's shell, legs, claws) on its own designed
   ramp in `variant_kit.PALETTES`: eight steps, shadows cooled (violet, teal), lights warmed (yellow), never one hue scaled. A share (`keep`)
   of the source's own colour wobble is mixed back so the paint stays alive. Lit pixels (the glowmask) are never repainted.
3. **Parts on the same ramps.** `v.p.hs = True` paints every added part on its material's hue-shifted twin (`bronze/soft@x` -> `bronze_hs`), so
   host and parts match. Real materials (a lid's sandstone, gold, lapis; radrock, acid, sulfur) come from the block textures as painted:
   `blk/<name>`, lit `blkg/<name>` (`variant_kit.BLOCKS`).
4. **Busy sources take a narrow span.** Mebahel's brass is already high-frequency: spread over the full ramp it turns to speckle (rule 6). Pass
   `span=(2, 5)` and a higher `keep` for such paint; a flat source (the Dwemer coffer) takes a darker span (`(1, 5)`) for depth.
5. **Grafted models repaint with their host:** `recolor(..., include_added=True)` reaches a grafted model's pasted paint.
6. **Wear has a cause.** `Variant.grime(bone, rows, palette)` darkens hems smoothly (boots in waste, sand at leg tips); never a checker or
   speckle (a per-pixel alternation read as a chessboard).
7. **Review every mob alone, in passes.** Pass 1: render all of a set (`bb_variants.py sheets`), judge each mob on its own (does each part read
   as what it is, does any one colour flood a big area, is anything flat or speckled). Fix only what failed, re-render only those, pass 2.
   Common fixes found: bone or ivory too bright on big areas (`ivory_hs`), a saturated accent flooding a torso (move it to the bone it belongs
   to), tentacles or straps in a loud accent reading as stray blocks (paint them in the body's material). Pass 3 is in game (`-Pautoshot=delvefoes`,
   daylight): broad flat faces on a ramp's top steps read bleached there though fine in Blockbench (the Crab's shell): take `span=(1, 5)`.
8. **A mob whose paint changes in the fight gets one texture per state, built from the same builder** (the Patina Warden: `patina_warden(stage)`
   for stages 0..3; identical calls keep every UV identical, so only colour differs). Write `<id>_<n>.png` (and its glowmask) beside the
   main texture and pick it in `KinRenderer.Model.getTextureResource`. Material ramps can come from a block's own colours
   (`variant_kit.block_ramp`: the copper blocks' four stages).
9. **Vanilla models are hosts too.** Write their geometry by hand from the vanilla model's boxes (the iron golem: `kin_models.golem_host`,
   the slime: `nuclear_slime_host`); textures come from the client jar in the Gradle cache.
10. **Blockbench draws translucent boxes opaque**; check a see-through mob's core with its outer bone hidden, and give it a translucent render
   type in game (`KinRenderer.getRenderType`).

## Modelling that reads as one thing (2026-11-14, after "not connected and not well modelled")

1. **Measure before placing.** Print the drawn bounds of the bones you attach to (`wave2_models.wbox(v, bone)`: rotations applied) and place
   every added part touching or overlapping them by 0.1-0.25. A part placed by guess floats (the Degausser's coil 0.3 off its body read as
   loose). A host bone with a rest rotation (the wolf's mane, turned 90°) puts unrotated coordinates somewhere else entirely.
2. **Things that hold things are joined.** A heavy part on a small body gets its joint modelled (the Repulsor's neck column, shoulder plates);
   eyes on a ring sit on the ring's line, spokes run hub to eye, a ring is a closed chain of overlapping segments (16 for radius 10, not 8).
3. **Blockbench's z turn runs clockwise in the front view**: a bar laid along a circle takes `[0, 0, +angle]`; a spoke aimed by `atan2` takes the
   negated angle. Render the front view and check before trusting a sign.
4. **A zero-thickness plane with `mirror` set can vanish** (the allay's left wing): leave mirror off on planes and spread twins by rotation.
5. **A block texture that is mostly transparent cannot paint a part** (the lightning rod's texture: the shaft vanished): paint it from an opaque
   block of the same material (cut copper) and keep the shape.
6. **Vanilla models make good hosts** (`kin_models.vanilla_host`: vindicator, allay, silverfish, shulker, wolf, iron golem, slime): write their
   boxes as Blockbench converts them (x mirrored, y flipped about 24, pivots absolute, x rotations negated).

## Using Blockbench safely

Blockbench (MCP plugin on port 3000) is shared and fragile. It crashed several times when pushed.

- **One project at a time.** Build, render, export, then close it (`close()` in `bb_dwemer.py` deletes the view and every project) before
  the next model.
- **Load from disk, not from huge strings.** Write the geo JSON to a file and import it; keep `risky_eval` scripts short.
- **Throttle.** Pause between calls (0.15 s after an eval, 0.5 s after `from_geo_json`). Never loop renders without a pause.
- **Small views.** Offscreen views at 260-380 px, deleted after use. Render a handful of frames, not a flood.
- If it stops answering (connection refused), stop, ask the owner to reopen it, and resume with smaller steps.

## Verifying in Blockbench (do every step before showing anything)

1. **Turnaround sheet:** `python tools/bb_dwemer.py sheet <id> out.png` renders front, three-quarter, side and three-quarter back. Look for:
   flat colour areas, harsh tone jumps, lopsided parts, block-shaped ends, missing details. Compare next to the source mob at the same scale.
2. **Symmetry:** `python tools/dwemer_models.py` prints nothing. Look at the front view: the left and right halves of the paint must match.
3. **Texture at 6x:** open the png zoomed. Every face is painted (no blank or default UV areas showing on a cube), no two faces share a UV area
   by accident, no pure black or white, no solid lens blocks. The `_glowmask` has only the lit pixels.
4. **Bone tree (nothing separated):** in the outliner, every cube is under the bone of the part it belongs to; select each bone and rotate it
   by hand: the whole part moves together and turns about its joint, nothing stays behind and nothing flies off.
5. **Animations:** `python tools/bb_dwemer.py anims <id> out.png [names]` renders frames from each animation. Check every one at start,
   middle, strike and end frames: no part detaches, intersects the body badly or flips sign (an arm swinging backwards, a wheel spinning
   the wrong way for the roll direction). Loops must join without a jump.
6. **Export with the GeckoLib plugin** (`python tools/bb_dwemer.py export <id>|all`: `geckolib_export_model`, `geckolib_export_animations`),
   so the files are what GeckoLib reads. Then confirm the round trip: bone and cube counts in the exported geo match the built model, and
   every animation is present (the Dwemer set: roller 14, Sphere Prime 22, Spider Queen 16, Ballista 18, Arbiter 20).
7. **Bone names:** every bone in each `.animation.json` exists in the `.geo.json` (a short Python check; a missing name fails silently in game).

## Verifying in game

- `./gradlew runClient`, summon each mob, look at it from all sides in daylight and in the dark (glowmask).
- Watch every move fire: the animation plays, its strike frame matches the damage tick, the mob faces its target.
- Check the hitbox (F3+B) matches the rendered size at the renderer's scale, and changes when the mob changes form (Roller wall).
- Check rotation signs in game: Blockbench and GeckoLib agree, but a hand-written key with the wrong sign only shows up here.
- Take screenshots and look at them before calling it done.

27. **Code-built models: Blockbench is the judge of the Bedrock file frame.** Measured in Blockbench 5.2 (2026-11-16): a cube's world matrix is
    `Rz(c)·Ry(b)·Rx(a)` of its *editor* values (x first), and the file stores `(-a, -b, c)`; the editor frame is the file with **x mirrored**
    (`from.x = -(origin.x + size.x)`), z as in the file. A model turned 180 degrees about y from a +z-facing build into the editor frame is a proper rotation,
    so write the file as `origin = (f.x, f.y, -t.z)`, pivots `(x, y, -z)`, rotation `(-a, -b, c)` with `(a,b,c)` the Z-Y-X Euler of `P R P`, `P = diag(-1,1,-1)`.
    A different Euler order, or `mx·my·mz`, leaves single-axis cubes right and every compound-rotated beam detached (legs, bows). Side faces of the
    atlas flip horizontally with the mirror. *Check:* import the file in Blockbench and compare every cube's world centre with the build (`tools/dwemer_redesign/bbtool.py`).
    Author animation keys in editor values: rotation = Z-Y-X Euler of `P R P`, position `(-x, y, -z)`, then let the GeckoLib plugin export them.
28. **A card turned about y keeps its width on one side.** `ry = +90` sends a card's +x edge to -z, `-90` to +z: the same call for both sides of a
    mob puts one card centred and the other a whole width away. Check card centres against their bone pivots.
