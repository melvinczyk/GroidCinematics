# Uragaan (M3H): the volcano brute

Generator `tools/uragaanremaster_anims.py` (from `new_beast.py --template khezu --write`; the wing helpers are no-ops, a rock brute has none), moves `added/m3h/UragaanMoves.java`, kit
`BeastKits` (Uragaan). Process and rules: `BEAST_PLAYBOOK.md`; all beasts: `OVERHAUL_STATUS.md`; session state: `HANDOFF.md`.

**Brief.** *Colossal, slow, volcanic.* A rock-plated brute on short pillar legs with tiny one-bone arms, a head and chin like a hammer, a long plated tail. The slowest beast: walk 1.4 b/s, a 6.0 lumber.

## Rig (`tools/rerig.py uragaan`)
The neck was a SIBLING of the body and the head hung off the root; most cubes are rotated, so they are cut in their own frame (`carve(cut_rotated=True)`). Now: three-piece spine (chest: shoulders,
arms; body; pelvis: hips, legs, tail), the neck under the chest in two pieces (head on `neck2`), the tail in two (`tail`, `tail_b`). The arms are one bone: they are not in `LEGS` (nothing to solve).

## The mod's own moves stay
Attacks 1-5, wild assault, roar, leap (the 7 s roll), sleep, death, spawn kept and retargeted; its procedures run; the kit keeps Chin Quake, Rock Bash, Boulder Toss.

## Additions (volcano-themed: Uragaan's ground attacks ARE volcanic, so the magma column is right here)
Chin Smash, Tail Sweep, Hind Stomp, hops; signatures **Magma Spine Line** (a line of magma pillars toward its prey), **Tail Spike Fan** (nine plates of basalt, blackstone, tuff and magma torn from
the tail and fanned out), **Stomp Cascade** (four stamps, each a ring that marches toward its prey), **Rock Salvo** (three basalt boulders, each on its own angle).

## Findings
- Khezu's gallop/run numbers (7 and 11 b/s) are far too fast for a brute: set gallop 4.2, run 6.0.
- `g_back` failed to plant with the template's numbers (the Basarios fix: duty 0.62, cycle 1.4 s, `drop=3`, `WALK * 0.85`).

## It rolls everywhere (0.269, owner 2026-11-15)
"It should prefer to roll everywhere, similar to how Rathalos prefers to fly ... an unstoppable force that moves the player too and stops at nothing."
- **Why the mod's roll stayed put:** its push ran in `UragaanROARProcedure`, a `LivingChangeTargetEvent` handler (fires only when the AI re-sets its target,
  rare under our AI), and our busy guard at the top of that procedure returned before it (the roll's own Slowness 10 is what `busy` tests). Now
  `UragaanROARProcedure.roll` runs once a tick from `UragaanEntity.baseTick` (push 1/35 of a point 10 blocks ahead: ~13 b/s, was 1/14 at ~30 b/s when
  run every tick). Barioth's flying lunge had the same two faults (`BariothROARProcedure.fly`).
- **Rolling is its main way to move** (`added/m3h/UragaanRoll.java`): prey more than 6 blocks off (or now and then while wandering) -> CURL 1.5 s
  (`roll_start`) -> ROLL at 13 b/s, steering 6 deg a tick (it overshoots and curves back), climbing 2.1-block steps, its own motion set each tick (no
  knockback stops it), up to 9 s or until a wall holds it 12 ticks -> UNCURL 1 s (`roll_end`) -> 2-4 s before the next. Whatever it rolls over is
  thrown ahead of the ball (1.5 along, 0.55 up, every touch) and slammed once every 10 ticks. Slowness 10 is held while it rolls, so the kit and the
  mod's procedures wait. Client: `UragaanEntity.ownLoop` -> `roll_loop` while `DATA_groidroll`.
- **Clips** (`tools/uragaan_roll_clips.py`, from the mod's own `leap`): `roll_start` = leap 0-1.5 s, `roll_loop` = the held ball with `controlbone`
  spinning one turn per 0.55 s (the mod's ~620 deg/s) and its dust, `roll_end` = leap 6-7 s. `restore_base_clips.py` rebuilds them.
- Measured in game: curls, rolls 13-15 b/s straight at the player, carries them ~25 blocks along the roll; 0 exceptions.
