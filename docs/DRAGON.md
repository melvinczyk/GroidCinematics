# The Ender Dragon (remade)

Package `com.groid.cinematics.dragon` (base mod, no boss mod needed), config `minecraft.dragon` / `dragon_health` / `dragon_damage` /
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
- **A body, not a model:** on the ground it walks with gravity and collision (`Entity.move`), turning a few degrees a tick; in the air it
  flies along its facing and banks. The game's flap and growl are off (`EnderDragonQuietMixin`); one flap per bbv wingbeat. Its hit parts
  are moved and sized onto the bbv body (`DragonParts`, mixins).
- **Animation:** the server names a clip (`DragonNet.Anim`); `DragonAnimState` plays it. bbv's partial clips (roar, bite, look-down, the
  fire pose, turns) and all of ours are layered over the stance loop (bbv's Groundidle/Walk/Fly carry the body), never alone (alone they
  leave the model in its rest pose). `DragonAlive` adds the living layer: head and neck follow the nearest player, tail sway and swing
  into turns, banking, wingtips trailing, breathing, walk bob, jaw.
- **Our clips** (`dragon_extra.json`, written by `tools/gen_dragon_anims.py`, previewed with `tools/bb_dragon.py`): flinch, land,
  crouch_takeoff, collapsed, shake_off, look_around, sniff, wing_stretch, growl. Blockbench rotation (x, y, z) = the game's (x, -y, -z).
- **Wing texture:** bbv's own texture is right in the game as it is. It only looks mirrored in Blockbench (the Java model becomes Bedrock geometry
  with x mirrored in `java_model_geo.py`), so do not "fix" the three membrane patches by what Blockbench shows: judge wings in game
  (`-Pautoshot=dragonwings`: lit close-ups from above and both sides). The flat cubes (membranes, fins) are drawn with culling, so each has
  its empty face filled with the painted one's flipped copy (`tools/dragon_flat_faces.py`).

## The fight

1. **Asleep** on the portal (cannot be hurt; crystals warded). A player within 20 blocks, a blow, or the bell wakes it: **the Waking**
   (the eye opens, it rises, turns, roars, steps down off the portal toward you).
2. **On the ground, one minute** (bbv phase 0): walks after the nearest player; Smack, Stomp, Tail Whip; snaps during its cooldown. Then
   it roars ("the crystals wake") and takes off.
3. **In the air** (bbv phase 1): circuit past the pillars; Strafe Run, Dive Bomb (then blows on foot), Sky Lance, Snatch, Shulker Volley,
   Guardian Dive (someone at a sigil), Pillar Latch (a dead crystal regrowing). It regenerates and cannot go below half health until its
   crystals are down. With half the crystals down, **the Middle Breath** (hover over the portal, 15 fireballs, breath over the island:
   only cover saves you); after it, Void Meteors and Gravity Well join, and the taller pillars' sigils answer.
4. **On the ground for good** when no crystal stands (the Final Dive): Smack, Stomp, Tail Whip, Bite, Leap (a real leap), Roar Volley,
   Ground Breath, Void Beam, Eruption, Tail Spin, Wing Gust; the Void Beam or Shulker Volley at anyone keeping their distance.
   **Last Stand** below 15%: a void aura, quicker beams, hardly a rest.

## The void light (`DragonVoid`, after Evolved Dagonzilla's beam)

Drawn by us (`client.DragonBeamDraw`: beacon-beam core and violet glow), so it needs no Ben's Titans. The breath beam comes from the
posed head (`DragonAnimState.head`). **Void Beam**: charge, then raked across a player and 20 past; pillars along the line. **Eruption**:
beam into the ground, rings of pillars racing out, then pillars under everyone. **Sky Lance**: from high, dragged after a player a little
slower than a sprint. Pillars are `TitanBolts` of kind DRAGON (marked, then burst). Damage type `groidcinematics:dragon_void`.

## The crystals (`DragonCrystals`)

Warded (cannot be hurt, throw back anyone on the pillar) until the pillar's sigil (a ring at its foot, facing the portal) is held: the
ward falls for 20 s and the dragon comes for the holder. Shorter pillars answer from the air phase, taller ones after the Middle Breath.
A dead crystal regrows (Pillar Latch) unless its sigil is held again. **Turrets**: every 18 s, taking turns, a warded crystal locks on the
nearest player within 60, draws a line for 1.5 s, and fires a void bolt down it. Each standing crystal takes 7% off its damage (max 70%).

## Better End Island (`compat/betterendisland`)

Its podium bell: in the air phase, knocks the dragon down (it collapses, lies open, shakes it off; every 90 s); asleep, wakes it.

## Testing

`./gradlew runClient -Pautoshot=dragonclips|dragonwake|dragonmoves|dragonwings` (delete `run/saves/dragon_end`). Commands:
`/groid dragon state|wake|begin|sleep|move <name>|clip <name> [speed]|ground|phase <1-3>|health <share>`. Not yet tested in game.
