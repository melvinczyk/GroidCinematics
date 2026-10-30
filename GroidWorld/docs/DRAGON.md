# The Ender Dragon (remade)

Package `com.groid.cinematics.dragon` (base mod, no boss mod needed), config `minecraft.dragon` / `dragon_damage` /
`dragon_wake_range`, damage cap `ender_dragon` (220 a blow, 320 a second). Branch `claude/dragon-overhaul`. Wordless: no dialogue, no
on-screen text; the Wisp's own lines about the Dragon are untouched. Ender Trigon (in the pack) was the reference for the method and is
to be removed from the pack once this ships.

## Decisions

- **Still `minecraft:ender_dragon`.** Like Ender Trigon, the game's own dragon is taken over (a phase of ours, mixins), not replaced, so
  its fight, exit portal, egg, gateways, advancements, Better End Island's summoning and everything listening for its death (the
  Obliterator's waking, the Hunt) keep working.
- **bbv's mob, ported.** bbv 2.03's dragon (pinaple42, MCreator): its model, 26 clips and three textures are copied into
  `dragon/client/model` and `textures/entity/end_dragon`; its AI (a 2,600-line MCreator procedure) was read into a spec and rewritten as
  `DragonBrain` / `DragonMoves`, keeping its timings and blows and dropping its bugs (the dive shockwave that hit every player in the
  dimension, lift that never comes down, the teleporting slide). bbv's own death (its tower, no egg) is not used: the vanilla death is.
- **A body, not a model:** on the ground it walks over the terrain (`DragonBrain.stepBody`: the ground under its legs, a step of up to 3.5
  blocks, round anything taller or over the edge, turning 4° a tick), with no block collision: the game dragon's own box is 16 by 8 and
  `Entity.move` with it caught on every bump of the island (2026-10-29: "comes down, then gets stuck"). In the air it flies along its facing
  and banks. The game's flap and growl are off (`EnderDragonQuietMixin`); one flap per bbv wingbeat. Its hit parts are moved and sized onto
  the bbv body (`DragonParts`, mixins), and the game dragon's wing shove (4 blocks a tick to anyone near) and head contact damage are off
  (`EnderDragonPartsMixin`): its blows are its moves.
- **Half bbv's size** (render scale 0.75, from 1.5; 2026-10-29): at 1.5 it was 45 blocks nose to tail with a 50-block wingspan, stuck on
  everything and hard to reach. The hit parts, its reach, every blow's area and the Waking's camera were halved with it.
- **Blows land where they are drawn.** `-Pautoshot=dragonboxes` plays each attack clip on the standing dragon and logs (`[boxes]`) where
  the drawn head, claws, feet, tail tip and wingtips are every 2 ticks, against the hit parts. From it (2026-10-29): Smack and Stomp rear
  and slam 18 ticks into a 24-tick beat (played at 0.75×: 24 ticks; the slam lands 6 ahead, the claws 3 ahead); Bite's jaws come down at
  10 and 22; Tail Whip's tail sweeps from behind, round the right side, to the front, ticks 4 to 14; Ground Breath draws the head back
  until 34. The head is 8.8 ahead and 1.6 up (not 16 and 8, a guess for the old size). Before, damage came a second after the slam and
  elsewhere, and the head's hit box floated 3 blocks over the head.
- **Pace on foot:** it walks at 0.4 blocks a tick (0.43 to 0.52 at the end), faster than a sprint, turning 7° a tick; the walk loop runs
  at its ground speed (`DragonAnimState.loopTime`). Cooldowns are 30 ticks (8 in the last stand), it closes in during them and snaps at
  most once, and blows chain half the time on foot. Kept out of reach, it **Charges**: head down, then a straight run at twice its walk
  that throws aside anyone in the line (step out of it).
- **Animation:** the server names a clip (`DragonNet.Anim`); `DragonAnimState` plays it. bbv's partial clips (roar, bite, look-down, the
  fire pose, turns) and all of ours are layered over the stance loop (bbv's Groundidle/Walk/Fly carry the body), never alone (alone they
  leave the model in its rest pose). `DragonAlive` adds the living layer: head and neck follow the nearest player, tail sway and swing
  into turns, banking, wingtips trailing, breathing, walk bob, jaw.
- **bbv's Slide clip** moves the model 2,200 units (its teleport): `DragonAnimState.tame` clamps its Body2 position keys so the Leap only keeps the crouch and lunge.
- **Our clips** (`dragon_extra.json`, written by `tools/gen_dragon_anims.py`, previewed with `tools/bb_dragon.py`): only wing_stretch is still ours. Ours
  only nudged the neck and wings (barely different from standing), so the reactions are bbv's own clips under our names
  (`DragonAnimState.alias`): flinch = Bite, land = Stomp, crouch_takeoff = Slide (tamed), collapsed = Groundfire (head to the ground),
  shake_off = Tailwip (the body twist), look_around = turn_left, sniff = Lookdown, growl = Roar. Blockbench rotation (x, y, z) = the game's (x, -y, -z).
- **Wing texture:** bbv's own texture is right in the game as it is. It only looks mirrored in Blockbench (the Java model becomes Bedrock geometry
  with x mirrored in `java_model_geo.py`), so do not "fix" the three membrane patches by what Blockbench shows: judge wings in game
  (`-Pautoshot=dragonwings`: lit close-ups from above and both sides). The flat cubes (membranes, fins) are drawn with culling, so each has
  its empty face filled with the painted one's flipped copy (`tools/dragon_flat_faces.py`).

## The pack's own effects (no beams, bolts or models of ours)

- **Beams are Evolved Dagonzilla's own** (`compat/benstitans/client/DagonBolts.drawLoaned`): its renderer draws the breath beam, the
  crystals' bolts and every pillar, with its textures and end model. A Dagonzilla that never joins the world stands in for the entity the
  renderer wants (it only reads the entity's age). `client/DragonBeamDraw` (the old beacon beam) is the fallback when Ben's Titans is missing.
- **Cataclysm's Void Rune** (`DragonPack.rune`, the Ender Guardian's ground spike with its model and rising sound) rides in the Eruption
  rings, the Void Meteors' impacts and the Rune Wall; its **Void Vortex** is the Gravity Well's look; its screen shake gathers the Void Nova.
- Not used, and why: Dagonzilla's pulse entity breaks every block under 15 blast resistance (End stone and the podium) and the pack has
  no way to turn that off for one entity; the Death Laser and Abyss Blast only follow their own bosses, so they would need to be steered by hand.

## Better End Island (the pack's End)

The pack's End is YUNG's Better End Island 2.0.6 (`libs/betterendisland-*.jar`, `libs/yungsapi-*.jar`, dev client only): no dragon exists until
its ritual runs (a player within 25 blocks of the tower: crystals round the podium, pillars rise, the dragon is called after ~30 s). The
dragon is the vanilla one, spawned by the ritual, so it is ours from `EntityJoinLevelEvent`: a dragon that was not loaded from disk and
that Better End Island's ritual called wakes at once (the Waking is its waking). Its podium tower is the dragon's home (the heightmap at the
centre), its bell still staggers the dragon (`EndIslandCompat`), its crystals' own heights are read from the crystal entities (and the
pillars are looked for again while the ritual still raises them), and its `dragon_immune` blocks (the tower, the bell) are the vanilla
dragon's to keep, since we never break blocks. `/groid dragon summon` starts the ritual for testing; `/betterendisland reset` is the mod's.

## Pace and chains

Rests are short (air 20 to 90 ticks after the middle breath, ground 35 ticks in the final phase, 10 in the last stand) and blows chain
(`DragonMoves.follow`): a quarter of the time in the opening, 30 to 45% in the air, 60% in the final phase, 85% in the last stand
(Smack into Bite, Strafe into Sky Lance, Meteors into Gravity Well into Void Nova, Eruption into Void Nova...).

## The fight

1. **Asleep** on the portal (cannot be hurt; crystals warded). A player within 20 blocks, a blow, or the bell wakes it: **the Waking**
   (the eye opens, it rises, turns, roars, steps down off the portal toward you).
2. **On the ground, one minute** (bbv phase 0): walks after the nearest player; Smack, Stomp, Tail Whip; snaps during its cooldown. Then
   it roars ("the crystals wake") and takes off.
3. **The crystals' phase** (bbv phase 1), mostly on foot (2026-10-29: in the air for good it was out of reach and the fight never came
   down): some 40 s of the ground blows, then a short flight (`AIR_STINT`, ~22 s: a circuit just outside the pillars at 28 above the
   portal; Strafe Run, Dive Bomb, Sky Lance, Snatch, Shulker Volley) that ends with it landing by the players (`land`), or sooner with a
   Dive Bomb. Breaking a crystal brings it at you (a Guardian Dive in the air, a Leap on foot). It cannot go below half health until its
   crystals are down: a blow it shrugs off sends a line of light from each standing crystal to it. With half the crystals down, **the Middle Breath** (hover over the portal, 15 fireballs, breath over the island:
   only cover saves you); after it, Void Meteors (three waves, each marked 40 ticks ahead, a pillar and a rune where it lands), Gravity Well (with a Void Vortex) and Void Nova join.
4. **On the ground for good** when no crystal stands (the Final Dive, or where it stands): Smack, Stomp, Tail Whip, Bite, Leap (a real leap), Roar Volley,
   Ground Breath, Void Beam, Eruption, Tail Spin, Wing Gust, **Rune Wall** (three lanes of void runes racing out) and **Void Nova** (it gathers the void, then rings of pillars race out from under it, each with one gap to run through; also in the air after the middle breath); the Void Beam or Shulker Volley at anyone keeping their distance.
   **Last Stand** below 15%: a void aura, quicker beams, hardly a rest.

## The void light (`DragonVoid`, after Evolved Dagonzilla's beam)

Drawn by us (`client.DragonBeamDraw`: beacon-beam core and violet glow), so it needs no Ben's Titans. The breath beam comes from the
posed head (`DragonAnimState.head`). **Void Beam**: charge, then raked across a player and 20 past; pillars along the line. **Eruption**:
beam into the ground, rings of pillars racing out, then pillars under everyone. **Sky Lance**: from high, dragged after a player a little
slower than a sprint. Pillars are `TitanBolts` of kind DRAGON (marked, then burst). Damage type `groidcinematics:dragon_void`.

## The crystals (`DragonCrystals`)

Plain crystals, broken the game's way, healing the dragon the game's way; the dragon comes for whoever breaks one, and a broken one stays
broken. **Turrets**: every 18 s, taking turns, a crystal locks on the nearest player within 60, draws a line for 1.5 s, and fires a void
bolt down it. A player's blow or shot on a crystal near the fight opens it first if anything warded it, and a blow another mod cancels breaks
it anyway (`GroidDragon.onSwing/onShot/onSwingRefused`, each logged as `[dragon] ... crystal`): on 0.127.0 players still met crystals that
would not break. A crystal on a pillar that the scan missed is adopted every 2 s. (Until 2026-10-29 they were warded until a sigil at the pillar's foot was held, regrew, and each took 7% off the dragon's
damage: in the first real fight nobody found the sigils, the crystals could not be broken and the fight never left the air.)

## Its numbers (the first real fight, 2026-10-29)

The pack's numbers, as every other boss (0.137.2): AttributeSetter, Auto Leveling's level and the permanent Resistance III and
Regeneration II, put on by `BossFix` the tick after it comes (the crystals, a summoner scroll or `/summon`) and healed to full. Before,
`DragonBrain.ownStats` stripped them every second to `dragon_health` (4000) and fixstats skipped it, so each new dragon had to be fixed by
hand. bbv's heal (20 hp a second after 3 s untouched) is gone.
Every part takes a blow as the head does (the game cuts the rest to a quarter), every blow lands (no half-second immunity; the damage cap
still holds it to 320 a second), and the parts reach the ground (`DragonParts`: before, they floated 5 blocks up, out of reach of a
sword). Its parts never break blocks. Walking 3 s without getting anywhere (boxed in by pillars), it leaps to its target. The log keeps
the fight's rhythm: `[dragon] phase`, `down at`, `takes off`.

## Better End Island (`compat/betterendisland`)

Its podium bell: in the air phase, knocks the dragon down (it collapses, lies open, shakes it off; every 90 s); asleep, wakes it.

## Testing

`./gradlew runClient -Pautoshot=dragonclips|dragonwake|dragonmoves|dragonwings|dragonritual|dragonreact|dragonbrawl` (delete `run/saves/dragon_end`).
`dragonboxes` measures the clips (above). `dragonbrawl` leaves the AI to fight a creative player for 3.5 minutes (crystals killed half way), its state in the log every 3 s. Commands:
`/groid dragon state|summon|wake|begin|sleep|move <name>|clip <name> [speed]|ground|phase <1-3>|health <share>`. Autoshots looked over 2026-10-24 (clips, wake, moves, wings, the ritual); a fight played through by hand is still to do.
