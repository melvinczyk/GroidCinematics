# KOTM beast overhaul (2026-11-17): the calamities onto the beast pipeline

> **2026-11-19: the calamity redo (`CALAMITY_REDO.md`) supersedes the move and FX parts of this file**: AI fixed first, then every calamity's moves, props, effects and animations hand-crafted and unique. The shared-kit signature moves below are being replaced.

**RULES (owner, 2026-11-17, stated three times):**
1. **The mod's own animations are good and are NEVER replaced.** Idle, walk, run, roar, its attacks, sit stay exactly as shipped. We ADD clips under new `g_` names, in their style.
2. **No re-rig, no new joints, and only body, head and arms are keyed (as in the mod's own idle, roar, attack_1): legs, ears and gauntlets never move in our clips.** The models' parts are single blocks (a leg, a gauntlet, the body slab) and stay so: cutting them into joints made hands and shins move that the original never moves.
3. **No generated gaits for KOTM beasts** (no IK walk, run, trot, prowl, generated idles, Hunt limps): tried on Kinghog and rejected (head sunk into the body, joints backwards, the body splitting at the seams).

How additions are made: plain keyframes on the original bones (`tools/kinghog_fk.py`: poses with eased/snapped moves, the mod's own angle conventions: body 30 / arms -30 is its stance, arms -170
overhead), checked as large side renders next to the mod's own attack for style, then in game.

Owner's brief: the KOTM beasts get the same remaster as the M3H/UM/MHEF beasts (re-rig, planted-foot IK movement, full-body attack clips, new modelled FX),
and they are the deadliest and the most spectacular of all the beasts (the calamities). Decisions (owner, 2026-11-17): **pilot Kinghog**, then the other twelve
on the same recipe; **move onto the beast pipeline** (`beastrig`/`BeastPose`/gate), keeping `KotmBeast`'s brain; **re-rig the beasts and make new FX props**
(no new cubes on the bodies). Combat designs per beast stay in `KOTM.md` ("KOTM combat overhaul"); this file is the plan for animation, rigs and FX.

## What the KOTM beasts are now (audited)

| | KOTM today | M3H/UM beasts |
|---|---|---|
| Rig | 9-50 cubes, 9-34 bones. Kinghog: 9 bones (a one-slab body, one-bone arms and legs, legs off the ROOT) | chest/body/pelvis, 2-piece neck, solved limbs |
| Clips | the mod's own + nine role templates (`k_slam`, `k_cast`...) shared by every skeleton (`tools/gen_kotm_anims.py`), smoothed | `g_*` movement, idles, reactions, Hunt acts, 10+ own attacks, gate-checked |
| Playing | GeckoLib `movement`+`action` controllers; `BeastGait` already drives the walk rate | `BeastPose` render layer (locomotion blend, action cross-fade, look) + `BeastAnim.Body` |
| Brain | `KotmBeast` (weighted attacks, tags, enrage, props, `KotmFx`, vfx files) | `BeastKit` |
| Gate | none | `tools/beast_fidelity.py`, `regen_beast.py` |

The brain, the 8 prop kinds, the vfx library and the combat designs are already above the M3H beasts. What is missing is the body: poses and motion.

## The calamity bar (what every KOTM beast must meet)

1. **Deadliest beasts in the mod.** Armour-piercing blows stay (`KotmArmor`); a mistake costs a third of a health bar, a clean fight costs consumables.
2. **Telegraph, then punish.** Every killing blow has a readable wind-up in the clip (hold, then snap 0.04-0.2 s: ANIMATION_STYLE 10) and in a ground/body tell. The hit tick is the clip's strike frame.
3. **Four or more NEW signatures per beast** (on top of KOTM.md's), each with its own modelled prop (Blockbench, `geo/kotm/prop/`) and its own vfx file, none a recoloured shared helper. The ultimate (rage) is a set piece with counterplay, not a nuke.
4. **Phases.** At 66% / 33% the body and kit change (new moves open, new idle, new effects on the body). Enrage keeps its roar.
5. **Movement with weight**: planted-foot IK gaits at character speeds (a gorilla is slow to walk, brutal to charge), idles with temper, reactions, a death in its own style.
6. **Keep the originals**: the mod's own clips and moves stay (retargeted), ours are `g_*` additions (BASE_CLIPS.md, PITFALLS.md P26/P27).

## Pipeline work needed (shared, do once)

- `new_beast.py`, `restore_base_clips.py`, `regen_beast.py`, `beast_fidelity.py`, `unwrap_anims.py` read `geo/<fam>/<model>` and `refs/rig_src/`. KOTM lives at `geo/kotm/<sub>/<model>` with un-prefixed clip names: teach them a `kotm/<sub>/<model>` path (a family key + sub-folder).
- `BeastGait.GAITS` KOTM entries become `gen(...)` entries after each beast is regenerated; `KotmBeast.registerControllers` gets `BeastAnim.Body` and its renderer the `BeastPose.Layer` (as `BasariosRenderer`), `KotmBeast.play(name, ticks)` goes through `BeastAnim.action`.
- Hit zones (`BeastParts`) for the new bones; the kit's strikes use posed zones where the limb really hits.
- **Re-parenting legs changes the mod's own look**: Kinghog's idle/walk clips pitch `body` 30 degrees while the legs hang off the ROOT; moving the legs under `pelvis` tilts them with the body until `beastrig.retarget` compensates. So the geo is applied only together with the retargeted clips (`start_from_source` / `write_originals`), never alone.

## Per beast, in order

Rigs (bones to add) are recipes in `tools/rerig.py`. Order: Kinghog (pilot), Grugantuar, Grumpzilla, Vissiyah, Jet Oxuwar, Dragan, Anguirus, Titanosalmon, Anglopine, Nostarion, Nectra, Fish Nectra, Lucimus, then Caligan, Skewdan, Titanoserpant, Gumborah (its own baked port: last).

### Kinghog (pilot): `tools/kinghog_fk.py`

Nine bones as shipped (body, head, two ears, two arms, two legs); its stance is the mod's own (body +30, arms -30). Added clips (keyframes, new names; hit times match `KinghogEntity`'s ticks):
`g_overhand` (hit 0.75 s), `g_grab_beat` (0.5, 1.35, 2.25, throw 2.7), `g_chest_beat` (0.35 / 0.75 / 1.15 / 1.55), `g_charge_windup` (0.5), `g_hurl` (1.1), `g_club` (0.55 / 1.35 / 2.25, thrown 3.0), `g_stomp` (0.65).
They replace the shared role poses (`k_slam`, `k_grab`, `k_beat`, `k_lunge`, `k_throw`, `k_club`, `k_stomp`: ours, not the mod's, left in the file) in `KinghogEntity`. Movement stays the mod's `idle` / `walk2` / `run`.
Existing kit (KOTM.md): jab/cross/overhand, grab-beat, fling, backhand, chest beat, bull rush (wall stun), club, pillar toss, rampage. New signature proposals (each shown as a rendered prop sheet before building):

Signatures (4 new moves, all effects from our vfx library: **no prop models**: the first prop models (anvil, fissure slab, rift) were scrapped by the owner, 2026-11-17: "prefer using our FX library"):

| Move | What it is | Effects (`vfx/kotm/kinghog/`, `tools/gen_kotm_vfx.py`) |
|---|---|---|
| **Quake drum** (`g_quake_drum`) | rears onto its hind legs, three drums each open a fissure lane (middle, then each side): the ground cracks and glows, then lava bursts up along it; the last blow breaks a crater | `fissure_crack`, `lava_burst`, `quake` |
| **Anvil toss** (`g_anvil_toss`) | wrenches a forge anvil (real blocks: anvil, gilded blackstone, gold) out of the ground and hurls it at a marked spot; fire trails it, gold shrapnel on landing | `anvil_trail`, `anvil_burst` (real thrown blocks via `KotmFx.debris`) |
| **Skullcrack dive** (`g_skullcrack`) | crouches, leaps over the field, lands knuckles first (blast + crater), three aftershock rings | `quake`, existing waves |
| **Nether rend** (`g_nether_rend`) | rakes open a standing tear in front of it; lava geysers walk out along the line to the target, then it rakes again | `rift`, `fissure_crack`, `lava_burst` |

Enrage: every chest beat adds a stack (existing); at 33% the gauntlets glow (a glow-mask texture swap) and the club is swung with both fists.

### Grugantuar (0.282): `tools/grugantuar_fk.py`

A different body from Kinghog: an **upright mech**, stance = every bone at 0 (not a hunch); arms hang from `upper_body`, forearm bones `*_middle_arm`; arms x -128 are overhead (its attack2), position y/z drives them into the ground; its legs are keyed only as its own `k_stomp` keys them (x -55, z +-10); the rails and lids as `k_mortar` (rail x 24.5 z +-10, lid z +-58). Clip files store `{"vector": [...]}` keys (Kinghog's are plain arrays). Nothing of the mod's is replaced: four clips are added, the 23 shipped ones are byte-for-byte as they were.

| Move | What it does | Effects |
|---|---|---|
| **Pile Driver** (`g_pile_driver`) | both fists up (body leant back), driven into the ground three times, each blow reaching further (r 5/7/9, dmg 30/36/42), a great fourth (r 12, 60) | `smash`, `blast`, crater, dud set-off |
| **Siege Stride** (`g_siege_stride`) | three stamps, right/left/right, a step further each; heat ring and iron dust under the quarry | `stamp` (new) |
| **Slag Sweep** (`g_slag_sweep`) | the fist swung across the whole front (80 deg either side, 10 blocks), burning; seven slag pools burn on the ground 4 s | `slag_arc`, `slag_pool` (new) |
| **Carpet Bombardment** (`g_carpet_bomb`) | rails up, seven shells walk down a line from its feet through the quarry and past it (the mod's mortar shells, so duds too) | `mortar_shell` prop (existing) |

In game (bridge, survival + resistance): all four fire, 0 exceptions. Spectator players drop the target, so the move lambdas do nothing: test as a survival player.

### The others

Designs: `KOTM.md`. Rigs are cut to each beast (the leg/arm/wing/tail joints the audit lists), movement from `tools/um_base.py`-style generators or per-beast ones, attacks authored pose by pose. New prop models each, in Blockbench via the 3dixel recipe (low cube count, hand-painted textures from the mods' own art, no flat paint: MOB_ART.md).

## Process per beast (the chain)

`rerig.py` recipe -> rest-pose diff in Blockbench (`tools/bb_kotm.py sheet`) -> generator (`tools/<beast>_anims.py`, controls only, no hand-keyed leg zigzags) -> `regen_beast.py` (`GATE PASS`) -> props (3dixel / Blockbench, shown first) -> vfx files (`gen_kotm_vfx.py`) -> Java (pose layer, zones, kit, gait) -> bridge test every move (`agent.py`, hp constant, 0 exceptions) -> docs and PITFALLS.

## Status

- 2026-11-17: audit done, plan written.
- A re-rig (chest/waist/pelvis, neck, arm/forearm/hand, leg/shin; the mod's hunch baked into binds) and a generated IK gait set were tried on Kinghog and **rejected and removed** (owner: originals stay; parts are single blocks; the generated walk/run were awful). The shipped geo and the mod's clips are untouched. What the attempt left that is useful for any KOTM work: `beastrig.bake_molang` (the mod's walks are Molang: a retarget read every expression as 0; PITFALLS P42), the chain tools reading `kotm/<sub>/<model>`, `new_beast.py` snapshotting KOTM originals.
- Kinghog: 7 added clips in the animation file (`python tools/kinghog_fk.py`), `KinghogEntity` plays them. Compiles. Watched in game: `g_chest_beat` (rears, drums, effects fire). Next: watch the rest in game, the four signature moves with props, then the other beasts the same way.
- Props and effects: a modelled prop per attack was the original plan (KOTM.md round two); the owner prefers the vfx library for new moves. New effects go in `tools/gen_kotm_vfx.py`.
- Grugantuar (0.282): 4 clips + 4 signature moves, all watched firing in game (see its section). Next: Grumpzilla.
- 0.283 polish pass (owner: "you didn't make new animations or polish the ones we made"): every added clip of Kinghog and Grugantuar now goes through `tools/fk_polish.py`: the head lags the body 0.08 s, each blow is preceded by a small wind the other way (anticipation) and followed by an overshoot that settles (the body, arms and body drop ring through the contact frame; hit times unchanged). New: Grugantuar `g_enrage` (its own roar: rocks back, arms flung wide, rails and lids open, shudders, fists into the ground; it had reused its 3.25 s spawn clip). Rule for every next beast: block the poses in `<beast>_fk.py`, let `polish` add the follow-through, watch the sheet before calling a clip done.

## All the other beasts (0.285): composed from their own clips

Posing 14 different rigs by hand risks wrong geometry (the Kinghog lesson), so the rest are built from **the beast's own clips**: `tools/kotm_blend.py` slices the mod's attack clips around their strike frame (`python tools/kotm_blend.py info <beast>`), mirrors, amplifies, chains and holds them, and adds the ring-down after each contact; the geometry is right because every key is one the mod's author wrote for that rig. The recipes are in `tools/kotm_clips.py` (`python tools/kotm_blend.py build <beast>`); new clips are `g_<name>`; **no original clip changed** (checked against HEAD for every file). Two signature moves per beast, in `KotmSig` blocks (`KotmSig.java`: `slam`, `cone`, `lane`, `ring`, `rain`, `pull`: effects from the beast's own vfx folder plus direct blows, never harmful projectiles: KotmRosterTest) written into each Entity by `tools/add_sig_moves.py`. Effects in `tools/gen_kotm_vfx.py` (`sig(...)` block), each its own structure and sprites.

| Beast | Moves (clip) | What makes it its own |
|---|---|---|
| Grumpzilla | Chorus (3 stomps and the belly, rings of sound growing), Deafening Roar (pulls everything in, then a cone that throws, blinds, slows) | sound as a weapon |
| Vissiyah | Firestorm (three lanes of pyre bursts, a last pillar), Wingstorm (two gale rings, a cone) | fire and wings |
| Jet Oxuwar | Rocket Barrage (four jet punches, each further and harder), Orbital Drop (eight marked rockets, then one great) | boxing with rockets |
| Dragan | Saber Tempest (three sweeps, the second throwing cuts ahead), Execution (dash, guillotine) | blades |
| Anguirus | Tectonic Heave (fault lines ahead and to both sides, the ground tears open), Spine Storm (rings of spines) | the ground |
| Titanosalmon | Tidal Surge (waves ahead and to the sides, the breach), Maelstrom (drag in, whirlpools, slam) | water |
| Anglopine | Quillstorm (ring, rain, wider ring), Spiral (widening rings, a cone) | quills |
| Nostarion | Stampede (burst, lane of roots, great burst), Grove Burst (roots in two rings and under the quarry) | the grove |
| Nectra | Swarm (sting, cone, plunge), Royal Decree (drones in a ring and over the quarry) | the hive |
| Fish Nectra | Sigil Storm (marked sigils, a ring, a last great ring), Pinning Sting (the second slows what it catches) | sigils |
| Lucimus | Comet (drops on the quarry like a star), Astral Fall (twelve marked stars, a ring) | the sky |
| Caligan | Sawstorm (sweep, line of cuts, blow), Scrapnel (shrapnel ring, wide sweep) | the saw |
| Skewdan | Tailstorm (two sweeps, a slam), Wingdrop (wings draw in, close like a hammer) | tail and wings |
| Titanoserpant | Constrict (strike, coil, drag, crush), Whiplash (two tail cracks, the claw) | coils |

All 28 watched firing in game on a survival player (`groid kotm move <name>`; a spectator drops the target), 0 exceptions. Gumborah (its own baked port) is not done. Not yet done: a second look at the blends by eye in Blockbench (they are the mod's poses, but a few contact times are the strike-frame heuristic), and enraged variants.
