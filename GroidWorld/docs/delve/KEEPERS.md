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
