# The Keepers: the Dungeon Guardian, one per dungeon (design, 2026-11-20, approved with the owner's corrections below)

Branch `claude/delve-fleshout`. The floor 5 keeper of every dungeon is Zaevorath's body and fight (`added/lab/entity/mobs/zaevorath_boss`, subclass
`dungeon_guardian/DungeonGuardianEntity`), made a different creature per set: **its own skin, its own attacks, its own model pieces.** Read with
`PROGRESSION.md` (the ladder; keeper = 300 s fight), `ENCOUNTERS.md`, `docs/MOB_ART.md`. Nothing below is built: show, approve, then build.

## Owner's corrections (2026-11-20, these win over the rest)

- **The Toxic keeper is the base Zaevorath**: the Toxic Caves are his own, so it keeps his skin and **all** his attacks as they are (no weights, bans or
  replacements; his full kit). The Toxic row below is only what the delve adds round him (its arena rule), no new attacks.
- **Every other keeper has attacks of its own, in the style of the original**: Zaevorath's language (telegraphed catalytic bolts, beams, fields and
  eruptions in his ground-decal and rising-rock manner, big clips, three element phases), not a different game. Same clips, same weight, same telegraph rules.
- **The reskin keeps the base skin**, fitted to the dungeon's theme: the same Zaevorath atlas, recoloured and weathered toward the set's materials with his
  own shading and plates kept, plus the added parts. Not a repaint from scratch (this reverses the "repaint from block textures" line in "Skins" below).
- **Pilot: Frozen.**

## What it is now, and why it is not enough

- `GuardianProfile` only picks, per set, which of Zaevorath's three element pools each phase draws from (Nature, Fire, Aqua), three phase colours and
  attack **weights**. So every keeper throws the same 14 attacks in another order and another tint.
- The skins are one atlas laid on a two-colour ramp (`tools/make_guardian_skins.py`): a hue shift, which `MOB_ART.md` forbids. No new shape, no new part.
- The Delve fight on top (`encounters.json` `guardian_<set>`: a few BossKit moves and two phase events) is the same shape in every set.

## Zaevorath's kit (the base to build on)

Clips in `traveloptics/animations/zaevorath.animation.json` (all reusable): head swipe left/right (4 s), head slam (5.25), head combo (9.25),
tail stomp (7), short tail stomp (4), laser breath (4.75), catalytic strike (9.75: ten strikes), roar facing up (2.6: bolt), ground eruption (6.25),
burrow bite (15), mini ultimates (5.2: Descent of Decay, Rift of the Waning Moon), devour (11.5), basic ranged (2), phase change, intro, death.
Bones (35): `centerRoot Bodymidlast Midbody Chest Neck Head hornLeft hornRight Jaw roarBone Arms Arm Armmid Arm2 Armmid2 ...`, saliva emitters on the head.
An attack is an `AttackType` (clip, length, hit timestamps, hitboxes) plus what happens at each timestamp (`ZaevorathAttackHelper`).

## The plan, same for every keeper

1. **A skin of its own.** The base atlas repainted by hand in the set's materials (not a ramp): the set's block textures cropped onto the plates,
   its weathering in the seams, its light colour in the glow mask. Plus **kit-bashed parts on the live bones** (the `VariantAddonLayer` route the
   delve's variant minibosses use: cubes from real blocks walk the host's bones), 3 to 5 big parts per keeper that change the silhouette.
2. **Two signature attacks** (a "verse" every phase, a "finale" in phase 3 only), each a new `AttackType` on an **existing clip** (so the body
   animates properly) with a **new payload model**: a projectile, a field or a growth, modelled in 3dixel from the set's own blocks, shown in
   Blockbench before any code. Telegraphed on the floor in the set's element (BossKit rule).
3. **One arena rule** the whole fight (a shifting hazard that makes the room's own floor a choice).
4. **Weights** keep a keeper's old taste, but one of Zaevorath's attacks is **banned** and one **replaced** per set so the sets differ in what they never do.

## The eleven

| set (element) | added parts (silhouette) | verse (every phase) | finale (phase 3) | arena rule |
|---|---|---|---|---|
| **Toxic** (acid) | a sump-sac of glowing waste on the back, radrock spines, uranium rods through the horns | **Sump Geyser**: three tail-stomp shocks each leave a rising acid column (melee-range area denial, bubbles tell it) | **Meltdown**: it swells (the back sac), then a ring crosses the room: jump or be inside the cleared circle; leaves pools | acid pools accumulate; they drain when you kill the adds it vomits |
| **Frozen** (frost) | an ice crown grown on the horns, a hoar mane of icicles along the spine, frozen chains hanging from the jaw | **Rime Shackle**: roar facing up, then ice lances rise round you and a chain of ice hauls you in a line to the head | **Whiteout**: the room fogs; only circles of lantern light are warm (leave them and you freeze) | the floor freezes in patches (slide, no brake) |
| **Tomb** (curse) | a gilded nemes (headdress) over the head, canopic jars hanging as saddlebags, wrapped linen on the arms | **Plague of Sand**: head slam raises a spiralling sandstorm that drags you and drops scarabs | **Weighing**: a scales sigil on the floor halves; stand on the lighter side or take the judgement beam | cursed sand tiles (wither) spread from the walls |
| **Copper** (forge) | verdigris copper plates over the flanks, a lightning-rod mast on the back, a furnace grate chest | **Rod Storm**: the mast calls bolts on marked circles (the Rod Sentry's tell) | **Overcharge**: it plates itself (weathering stages like the Patina Warden) then discharges a ring; scrape plates with melee to cancel | rods rise from the floor; bolts jump between them |
| **Stone Labyrinth** (stone) | moss and root-covered stone armour, a carved temple mask over the face, standing stones along the spine | **Wall Raise**: tail stomp lifts three-high mossy walls round you (Wallwright's tell), then it charges down the lane | **Collapse**: the ceiling drops chunks on marked tiles, walls re-form into a maze | walls rise and fall; its charge needs a lane |
| **Magnetic** (polarity) | a scarlet and an azure pole pauldron, a galena yoke, a horseshoe field coil round the neck | **Polarity Pulse**: laser breath alternates scarlet (pull) and azure (push) beams; iron armour is pulled harder | **Flux Storm**: floating galena blocks orbit it then fly at you by polarity | the floor field flips every 12 s |
| **Ancient Keep** (sculk) | sculk tendrils over the shoulders, a deepslate ribcage, a sensor crown that opens as it hears | **Shriek**: it does not see, it listens: sprinting and fighting draw its head slam to where the noise is | **Warden's Sweep**: darkness, then a sonic wave through the room with a quiet pocket | light drains; sound is the threat |
| **Asterion** (bronze) | bronze bull horns grafted on, a gold shield-plate on the chest, a Greek-fire cauldron on the back | **Gore and Fire**: head combo as a bull charge across the room trailing Greek fire | **The Maze Turns**: bronze walls drop in a ring, leaving one gap; it charges through the gap | fire lanes cross the floor on a rhythm |
| **Draugr** (frost-dead) | a barrow stone with a rune on the back, bone horns, a draugr helm | **Horn of the Barrow**: it roars up and draugr rise (three, a ghost shield while any stand) | **Wild Hunt**: spectral huntsmen ride lines across the room | frost grows from corpses |
| **Dwemer** (brass) | two copper steam stacks, a gear housing on the back, brass plates | **Steam Vent**: tail stomp opens vents in a line, steam jets sweep | **Pressure Release**: it builds pressure (gauge, shivering) and vents a room-wide jet with one shielded alcove | vents cycle; the gauge bursts if you hit it |
| **Soul Sanctum** (soul) | a candle halo over the head, soul-slate armour, a hanging reliquary lantern on the jaw | **Soul Tithe**: its roar marks you; the marked mark follows as spirits that hunt (the Soul Hunt tell) | **Candle Ward**: it puts out the candles, half damage until projectiles relight them | soul fire on the floor follows you |

(Names are working titles; effects are named for the set's own materials, no new lore.)

## Skins: how they are made

`tools/keepers/<set>_skin.py` per keeper: starts from the base atlas and keeps his shading and plates, fitting them to the set (the set's material tones in
broad calm patches, frost or rust or sand only where the base's own seams and edges are, its glow mask recoloured), writes `textures/entity/dungeon_guardian/<set>.png` and the glow mask.
Added parts: `tools/keepers/<set>_parts.py` (3dixel kit), exported as `VariantAddonLayer` cubes on named bones. Checked with `zfight.py` and `palette_check.py`.

## Build order (after approval)

1. **Pilot: Frozen** (a verse, a finale, the skin and parts), shown as Blockbench sheets first, then in game on the bridge, fights timed against the 300 s norm.
2. Toxic, Copper, Magnetic, Sanctum (the clearest elements), then the rest, each its own approved sheet.
3. `GuardianProfile` grows `verse`, `finale`, `ban`, `rule`; `encounters.json` phases follow it; a `KeeperTest` that every profile has all of them.

## Open for the owner

1. Is two signatures and an arena rule per keeper the right size, or should some keepers be reskins with one new attack?
2. The table above: keep, change or cut any row before the pilot.
3. Pilot: Frozen first?

## Pilot status: Frozen parts, sheet 1 (2026-11-20, awaiting approval)

`tools/keepers/frozen_parts.py` adds 166 cubes to Zaevorath's own geo (his bones, so every clip carries them) and a few painted tiles in the free right half of his
atlas; `tools/keepers/shoot.py` renders close-ups in Blockbench. Sheet: `docs/delve/keepers/frozen_parts_v1.png`. Shown: an **ice crown** (five pointed crystal
card-pairs on the head, three on each horn), a **hoar mane** (icicle card-pairs down the back of neck, chest and body, leaning back), **frozen chains** of iron
links from the jaw ending in an ice block and a shard. The skin underneath is his base skin as already fitted to the Frozen Prison.
Not done: the verse (Rime Shackle) and finale (Whiteout) attacks and their payload models, the chain and mane in motion (checked only in the rest pose), a hand
pass on the fitted skin, the Java side (a per-set geo in `DungeonGuardianRenderer`, `GuardianProfile` verse/finale/rule fields).

## Handoff: how another session carries this on (2026-11-20)

### State at this commit
- **Done and on master (0.320.0):** the boss ladder is read (`Delve.stage`, `ladderPool`), `guardian_<set>` is the floor 5 keeper of every dungeon, fight length by rung
  (`PROGRESSION.md` section 13). **Done, not in game yet:** the design above, the Frozen pilot's *parts sheet* (`docs/delve/keepers/frozen_parts_v1.png`).
- **Not started:** every keeper's attacks (verse, finale, arena rule), the Java hooks below, the other ten keepers' parts, the hand pass on each fitted skin, any in-game test.
- The owner has **not yet approved the Frozen sheet**. Ask (or look at the sheet with them) before building more on it; they may want the parts changed. Rule of this
  project: show a model first, get a yes, then animations and code (`MOB_ART.md`, memory "show models first").

### Facts about Zaevorath's geo you need (read from `traveloptics/geo/zaevorath.geo.json`, 1.12.0 format, 1024 atlas)
- Units are 1/16 block; the creature faces **-z**, up is +y, the spine/back is the **+z** side. The head cube is x 1.5..24.5, y 152..172, z -53..-28; the chest cube is
  36 x 49 x 36 (rotated 15 degrees about x). Bones: `centerRoot bodymainroot Bodymidlast Midbody Chest Neck Head hornLeft hornRight Jaw bone12 roarBone Arms Arm Armmid Arm2
  Armmid2 ...` plus a tail of `bone5..bone11` hanging down (y to -320). Saliva emitters and `roarBone` are particle anchors: leave them.
- The horns are zero-thickness planes (`size [0,76,92]`): a plane is how this geo draws a card. The atlas is used only in x < 512; **x 640+ is free** and
  `frozen_parts.py` uses a 160 x 64 patch at (640, 0).
- A cube added to a bone is carried by every clip on that bone (jaw chains swing with the jaw). Bedrock cube rotation is about its `pivot`; for a spike leaning **back
  and up from the back of the body, the x lean is negative** (a positive one pointed into the body: first try, wrong).

### The parts tools (all in `GroidWorld/tools/keepers/`)
- `frozen_parts.py <out_dir>`: reads Zaevorath's geo and the Frozen skin (`textures/entity/dungeon_guardian/frozen.png`), adds the crown, mane and chains (cubes plus two
  16 x 32 pointed sprite tiles, `icicle` and `shard`, painted by `paint_sprite`), writes `frozen.geo.json` and `frozen.png` (the atlas with the tiles). Helpers to reuse for
  every set: `spike(base, height, width, lean, tile)` (crossed card pair, tip up), `cube(...)`, `card_faces`, `paint_tile`, `paint_sprite`. A new set is a new file with its
  own parts and ramps, same helpers (move them into a shared `keeper_kit.py` when the second set is written).
- `shoot.py <geo> <png> <out.png>`: six Blockbench views (head front, head 3/4, head side, back mane, chest 3/4, whole). Needs Blockbench open with the MCP plugin on port 3000
  (`nc -z localhost 3000`); it calls `bb_variants.load_files`, `bb_dwemer` (`D.view`, `D.shot`, `D.grid`). The default `bb_variants.py host` framing is useless for this model
  (the 300-unit tail drives the bounds): always use `shoot.py` and aim the camera by hand.
- Mistakes already made: stacked small cubes for spikes read as stepped blocks (use card pairs); first crystals were far too small for a 25-wide head (a crown spike is 24-40 tall,
  a mane icicle 30-45); the mane leaned the wrong way (above).

### What to build next, in order
1. **Get the owner's yes on the Frozen sheet** (change what they ask).
2. **Frozen in game.** (a) Export the geo: `GeckoLib` export of `frozen.geo.json` to `assets/groidcinematics/geo/dungeon_guardian/frozen.geo.json` (it keeps Zaevorath's bone names, so
   his animation file `traveloptics:animations/zaevorath.animation.json` works unchanged) and the atlas to `textures/entity/dungeon_guardian/frozen.png` (replace; keep the plates
   and glow masks as they are). (b) `DungeonGuardianRenderer.Model` overrides `getModelResource` to return the per-set geo when it exists (the base `ZaevorathBossModel.MODEL`
   is a constant; the layers `Tint` re-render the same baked model, so they follow). (c) Check the chain and mane in the clips with `tools/bb_variants.py anims`-style posing
   or in game: spikes that clip the body in the attack clips get moved.
3. **The attacks, in his style.** Add `verse` and `finale` to `GuardianProfile` (an `AttackType` each). New `AttackType` entries in `ZaevorathAttackGoal` reuse an existing clip,
   length and hit timestamps (e.g. Rime Shackle on `zaevorath_roar_facing_up`, Whiteout on `zaevorath_mini_ultimates`); what happens at each timestamp goes in
   `ZaevorathAttackHelper` (read how `SHOOT_CATALYTIC_BOLT` and `CATALYTIC_STRIKE` spawn the `projectiles/*` entities and decals: the new payloads copy that pattern:
   telegraph decal, the entity, the damage). The payload models (an ice lance, an ice chain, a whiteout lantern circle) are modelled first in 3dixel/Blockbench and shown.
   `Toxic` gets none: base kit. Ban/replace one old attack per other set through `weights` (0 bans one). Attack numbers are normalised by `Norm`: the keeper is a fight length
   of 300 s (`Delve.fightLength("keeper")` = 2.0), do not set health or damage here.
4. **Arena rule** (frozen: ice patches on the floor): a BossKit hazard or a `FIELD`-like effect through the `phases` of `guardian_frozen` in `tools/make_encounters.py`
   (`GUARDIAN_SETS`), then `python3 tools/make_encounters.py`.
5. Test in game through the agent bridge (`docs/AGENT_TESTING.md`): `/groid memory dungeon enter <tier> frozen 3` runs Descent 3 (floor 5 = the keeper); there is a dev
   boss command in `Delve` (log line `[delve] dev boss`). Time the fight against the 300 s norm with the three build profiles of `PROGRESSION.md` section 8. Then the next sets
   (Toxic needs only its arena rule, then Copper, Magnetic, Sanctum, the rest), each with an approved parts sheet first.
6. Tests/docs: a `KeeperTest` that every `GuardianProfile` has a verse, finale and rule (Toxic exempt); update `ENCOUNTERS.md` ("The Dungeon Guardian") and `MOB_ART.md` if a pitfall
   is found; record each set in the status table below. Branch for every change, bump `mod_version`, merge, tag (`CLAUDE.md`).

### Gotchas for the next session
- `libs/` is gitignored: copy it into a worktree (`cp -R <main>/libs ./libs`), or the build cannot resolve `player-animation-lib-forge`. `JAVA_HOME` = zulu-17.
- Changing a Java string literal changes `src/test/resources/golden/literals.txt`: `./gradlew test "-Pgolden.update"` once, then plain `./gradlew test`.
- `guardian_<set>` must stay out of every roster list (`DescentTest.everyDungeonHasAKeeperAndNoRosterDrawsItEarly`); `Encounters.keeper(id)` is `id.startsWith("guardian_")`.
- Draugr and Dwemer have no Descent 3 in `themes.json` (6.3 of `PROGRESSION.md`), so their keepers are unreachable until that is added; Asterion's keeper replaces the Minotaur bout and must
  fit the small Bull Gate room, untested.
- Nothing about the Descents, the ladder or the keeper has been played in a client.

### Status at 0.322.0 (2026-11-20, second session: looks and arenas)
- **Arenas (done, all ten).** `tools/make_keeper_arenas.py` re-blocks Zaevorath's lab (`toxic/delve/zaevorath_lab.nbt`, the finished arena: the lab source pieces are not in the
  repo) in each set's stone and gives each one change on the dais (frozen ice spires + water moat, tomb obelisks + lava, copper rod masts, stone labyrinth standing stones,
  magnetic two pylons + dry channel, archaion deepslate columns, asterion braziers, draugr barrow stones + blue-ice moat, dwemer steam stacks, sanctum candle posts). Features sit in
  `slots()` (off the doorway lanes and the middle 31 x 31) so the measured `clear` stays 31-32 like the lab's. Wired as `keeper_room` in `themes.json` (a template; `DelveData` adds it as
  a weight-0 piece, `Theme.keeperRoom`, `Floor.build(..., keeper, ...)` ends the keeper floor in it; Toxic's is `zaevorath_lab`). `room_meta.json` got only the ten new rows (a
  full `room_meta.py` run here re-measured other rooms differently: do not commit that). Jar cost: ten arenas of 1.5 MB.
- **Looks (first full pass, not yet seen in game).** `keeper_skin.py` fits the ramp skins (hue-shifted three-colour ramp, his seams dark, accent patches on raised texels);
  `keeper_kit.py` + `keeper_sets.py` build every set's parts on his bones: tiles are **cut from his own skin** (his pixel density and shading, mapped through the part's ramp) and cards are
  ragged and faceted like his horn cards; `DungeonGuardianRenderer.Model` picks `geo/dungeon_guardian/<set>.geo.json` when it exists. Pipeline, in order: `make_guardian_skins.py`,
  `keeper_skin.py`, `keeper_sets.py all` (idempotent). Close-ups: `keepers/shoot.py`. The owner said the first parts looked bad next to his model; the second pass fixed the texture
  density and the worst shapes (magnetic lames and horseshoe, canopic jars). **Still to do:** a hand pass per set (stepped horns in draugr/asterion, ribs in archaion, the steam
  cards in dwemer), checking each part in the attack clips, and the in-game look (the client was stopped before a play test).
- **0.322.1 redo (owner: copper looks right, magnetic/frozen/sanctum/dwemer did not).** What made copper work, now the rule for every set: the accent lives in the skin, the added parts are the body's own materials, and one big readable accent plate sits on each flank (`on_chest`/`on_mid`), with only a few small contrast pieces (a dark mast, a lantern). No floating props in a second saturated colour. Body views: `keepers/shoot_body.py`; sheets in `docs/delve/keepers/review/`.
- **Attacks (0.323.3, first pass, played only in part).** `dungeon_guardian/KeeperAttacks.java`: twenty `AttackType`s (`<SET>_VERSE`, `<SET>_FINALE`) on his own clips (roar, head slam,
  short tail stomp, laser breath, head combo, tail stomp for the verses; the mini-ultimate clip for every finale). Picked in `ZaevorathAttackGoal.randomizeNextAttack` through `KeeperAttacks.pick`:
  a verse about every 17 s (half the rolls), the finale every 45 s once phase 3 is on; Toxic has none (base kit). The payloads are built from a few mechanics (telegraphed `Strike` that bursts and
  may leave a patch, `Ring` out or closing in with a safe gap, `Rider` lines, `Safe` circles, `Pulse` pull/push, `Storm`, `Weighing`, summoned dead) with the set's particles; every one is marked
  on the floor first in the phase colour. Per set: frozen Rime Shackle (lances ring you, a chain hauls you in) and Whiteout (only lantern circles are warm); tomb Plague of Sand (a dragging,
  withering storm) and Weighing (stand on the lighter half or the beam judges the other); copper Rod Storm (bolts on marked circles) and Overcharge (plates, then a ring: jump); stone labyrinth Wall
  Raise (ridges ring you, the lane toward it open) and Collapse (chunks on marked tiles); magnetic Polarity Pulse (scarlet pulls, azure pushes, iron armour harder) and Flux Storm (bolts, a push);
  archaion Shriek (it strikes where the noise was) and Warden's Sweep (darkness, a wave with a quiet pocket); asterion Gore and Fire (a lane of fire runs at you) and The Maze Turns (a closing
  wall with one gap); draugr Horn of the Barrow (three dead rise: a ghost shield while any stand) and Wild Hunt (five riders cross the room); dwemer Steam Vent (vents in a line) and Pressure Release
  (it builds, then vents room-wide: one alcove is shielded); sanctum Soul Tithe (a marked target hunted by spirits) and **Soul Pyre** (soul fire follows you and lingers: stands in for the design's
  Candle Ward, whose relighting needs a projectile hook not built). **No payload models yet:** the effects are particles and decals, not 3dixel models. Dev: `/tag <keeper> add keeper_verse` or
  `keeper_finale` starts it next; the log says `[keeper] <set> starts <ATTACK>`. **Checked in game:** all twenty start and log; frozen Whiteout and the strikes show and hit. **Not checked:** the
  look and the numbers of the rest, how long a fight takes against the 300 s norm, the damage (the finales hit hard: tune after a play test). Not started: the arena rules, bans.
- **Arena rules (0.324.2, first pass).** `KeeperAttacks.rule` runs the whole fight (from the first target, round `State.home`): toxic acid pools gather (cap 8) and one drains per vomited zombie killed;
  frozen slide patches (no brake: they carry you the way you were going); tomb cursed sand spreading in from the walls (wither); copper rods that stand up with a bolt jumping between two; stone
  labyrinth walls of ridges that rise and fall; magnetic a floor field that flips between pull and push every 12 s; archaion darkness pulses and a strike where you sprint or fight; asterion fire lanes
  crossing in a rhythm; draugr frost patches where its dead fall; dwemer four vents that cycle quiet, steam, jet; sanctum soul fire that follows you (cap 7). Every patch shows a decal for a second first.
  **Seen in game:** frozen's slide patch and asterion's fire lanes; the rest ran with no errors but were not seen (the test player died to the keeper's own attacks, even with resistance:
  they take a share of max health). Not built: the dwemer gauge that bursts when hit, stone walls that block the keeper's charge.
- **Not started:** bans (the rest of the table).

### Status by set
| set | design | parts sheet | in game | attacks |
|---|---|---|---|---|
| Frozen (pilot) | yes | built, arena + skin + geo | no | no |
| Toxic | base Zaevorath, arena rule only | n/a | no | n/a |
| the other nine | table above | built (first pass), arena + skin + geo | no | no |

### Props and third attacks (0.326.0, 2026-11-20)
- **Props (models).** `KeeperProp` (+ `KeeperPropRenderer`, entity `lab_keeper_prop`): one small harmless GeoEntity whose `kind` picks `geo/keeper/<kind>.geo.json` + `textures/entity/keeper/<kind>.png`
  (glowmask `_glowmask.png`). The renderer rises it out of the floor, holds, sinks it (`life`); mode 1 tumbles (a thrown glob). Built by `tools/keepers/props.py <kind|all> [--preview]` with the
  3dixel kit (crossed cards for every point, strata/plates/glyph hand-painted faces; previews in `docs/delve/keepers/props/`). Kinds: `ice_spike` (frozen), `bone_spike` (draugr), `copper_glob`,
  `copper_pool`, `copper_rod` (copper), `pipe_vent` (dwemer), `sand_spire` (tomb), `stone_ridge`, `galena_red`/`galena_blue` (magnetic), `sculk_tendril` (archaion), `soul_candle` (sanctum),
  `greek_brazier` (asterion). Dev: `/summon groidcinematics:lab_keeper_prop ~ ~ ~ {Kind:"ice_spike",Life:4000,Scale:1.0f}`.
- **Every telegraphed `Strike` now raises its set's prop** (`KeeperAttacks.props`/`propKind`): ice spires, bone tusks, obelisks, slabs, galena, tendrils burst out when it lands; pipes, braziers and candles
  stand up with the telegraph (`leads`); copper bolts get a rod, fire a molten pool.
- **A third attack per set (`<SET>_EXTRA`, own cooldown ~19 s, dev tag `keeper_extra`), each its own mechanic (redone in 0.327.0: the first pass was ring-of-strikes with a new prop):** frozen Icicle Storm
  (icicles fall from the ceiling onto marked spots), tomb Sinking Sand (a pit drags you to the middle, an obelisk erupts there), copper Molten Lob (globs arc in and splash into burning pools), stone
  Rolling Stones (boulders roll across the room in lanes, one open), magnetic Polarity (two great horseshoe magnets either side: the field pulls toward one pole and pushes from the other, swapping every
  30 ticks; iron armour is dragged harder; slammed into a pole it hurts), archaion Stillness (three listening rounds: anything that moves, sprints, jumps or swings is struck), asterion Daedalus's Spokes
  (a brazier and three arms of Greek fire sweep round it; jump them), draugr Grave Call (bone tusks, then three skeleton archers climb out: the ghost shield applies), dwemer Pressure Lines (six pipes
  rise round the room and blast lines of steam across it), sanctum Candle Vigil (candles lit round you each send a slowly turning hunting wisp). New props: `icicle`, `boulder`, `magnet`, `soul_wisp`.
- **Checked in game (bridge, player on absorption):** every prop renders; every extra starts with no errors; seen working: magnet field (pull, poles, field lines), asterion's fire arms, archaion's sensor ring,
  frozen's spires and boulder and pit starts. **Not checked:** numbers and fight length, tomb's pit and dwemer's and sanctum's visuals up close, what iron armour does to the pull in a real run.
- **Sanctum props are Nether Expansion's own art (0.327.0, owner: the generated soul ones looked bad):** `tools/keepers/ne_port.py` converts Jaden's `soul_candle/three_lit` block model element by element (its own UVs, on a slab of
  its soul slate tiles) and puts the wisp entity's own texture on a head box with a tail of rings cut from the strip at the foot of that texture. The other props are still generated by `props.py`; the owner asked for more hand
  work on them: next pass is to look at each against the source mods' models (frozen/ice from Cursed Fate or Antarchy, copper and dwemer from the pack's own mods) before more attacks.

### Props from source models (0.330.0, the owner: hand-made, not generated)
`tools/keepers/src_port.py [kind...]` builds the props from the pack's own mods' models (block models converted element by element with their UVs and textures; entity geos copied whole; the renderer's `unit()` rescales each
to a common size). Now: **frozen** `ice_spike` (Block Factory's Bosses, big), `ice_cluster` (its cluster, the shards left where an icicle lands), `icicle` (its medium spike, hung tip-down); **copper** `copper_rod` (the Rod Sentry's own geo); **dwemer**
`pipe_vent` (the Pressure Junction's geo: brass pipes, gauge, valve); **magnetic** `magnet_red` / `magnet_blue` (Alex's Caves' scarlet and azure magnets); **asterion** `greek_brazier` (Yazz's Dungeons deepslate brazier, lit); **stone** `stone_ridge`
(Dungeon Now Loading's coiling stone pillar, three high, with Spelunker's Charm rubble), `boulder` (its deepslate rock pile); **draugr** `bone_spike` (Nether Expansion's bone rods); **sanctum** `soul_candle`, `soul_wisp` (Nether Expansion,
`ne_port.py`). Still generated by `props.py`: `sand_spire` (tomb: no Egyptian model in the pack), `sculk_tendril`, `copper_glob`, `copper_pool`, galena. `steam_geyser` (Antarchy) is built but unused. Rejected after looking: Graveyard bone staffs
(thin planks), Cult of Azazel's spikes (a hanging chain sigil), the Asterion obelisk (a plain block). In-game screenshots were blank this session (the display was off): checked with the offline viewer (`geoview`) and by loading every
prop and attack in the bridge without errors; **look at them in a client before calling this done**.

### Halls: ten hand-designed boss rooms (0.339.0, 2026-11-20)
The ten keeper arenas were the Toxic lab re-blocked (same plan, 1.5 MB each). `tools/make_keeper_halls.py` replaces them with ten rooms of their own, 81 x 44 x 81, a doorway in the middle of each wall, a flat floor at y = 8 whose middle holds nothing
(`clear` 39-49, `head` 15-26: the keeper needs 12 high and `ceil(h)+3`; `room_meta` rows for the ten are the only ones updated: a full `room_meta.py` run re-measures other rooms differently, do not commit that). Each is shaped by what its set's attacks need:
**frozen** Rime Cathedral (a dome of ice and stone, icicles hanging, ice columns and a moat at the rim), **tomb** Hall of the Weighing (a colonnaded sandstone nave, obelisks in the corners, a frieze cut into the walls), **copper** Foundry Floor
(octagon, lava channels along the arms, a high catwalk ring, rod masts), **stone_labyrinth** Overgrown Court (a forest court: a lane between low walls for the boulders, maze fragments, four great trees), **magnetic** Pole Chamber (a scarlet and an azure
horseshoe magnet either side, field lines inlaid in the floor, a crane rail), **archaion** Listening Vault (a deepslate cross under tall vaults, sculk, sensors and shriekers), **asterion** Bull Ring (a colosseum: sand pit, three rings of seats,
a bronze arcade with braziers), **draugr** Barrow Hall (a barrow chamber: burial niches, barrow stones, a rune circle), **dwemer** Boiler Hall (brass works: six pipe ports in the wall, grated vents, pipe rings, a catwalk), **sanctum**
Soul Reliquary (a gallery ring, candle rings, cyan windows, a ribbed dome). Walls are a hollow shell three thick (jar: 50-90 k blocks each, was 540 k). Dwemer and Draugr now have a Descent 3 (`descents` in `themes.json`) so their keepers are
reachable (their room audit is still open; `DescentTest.everyDungeonReachesDescentThree`). Dev: `-Pdelvefloor=5` makes a run start on floor 5 (the keeper's); then `/groid memory dungeon unlock <set> 3`, `dungeon enter artifact <set> 3`,
`delve visit 1` walks into the hall. Pitfalls found: `snow_block` counts as a low block to the room check (use calcite); anything in a doorway lane (seats, piers, a gallery) makes the floor unreachable (`clear` 4); a roof detail anywhere over the
largest floor square cuts `head` and the keeper no longer fits (the floor builder then falls back to another boss).
