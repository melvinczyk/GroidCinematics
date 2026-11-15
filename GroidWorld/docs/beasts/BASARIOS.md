# Basarios (M3H): the rock wyvern

Generator `tools/basarios_anims.py` (on `tools/beastrig.py`, built from `khezu_anims.py`: a two-legged wyvern with wing-arms), moves
`added/m3h/BasariosMoves.java` (helpers `M3hFx`), kit `BeastKits` (Basarios). Process: `BEAST_PLAYBOOK.md` ("The two owner rules", "Before you
start", "The seamless path"); motion: `ANIMATION_STYLE.md`.

**Brief.** *Ponderous, stubborn, stony.* A heavy two-legged wyvern plated in rock, wings folded along its back like slabs, a thick neck, a stone
tail. **Slow** (owner rule: only agile beasts and T-rex types run fast): walk 1.47 b/s, run 6.5.

## Rig (`tools/rerig.py basarios`, via `Geo.carve`)
Body, neck and tail all hung off one pivot (z -28). Now: three-piece spine (chest carries the wing-arms and neck, body the waist, pelvis the legs and
tail), two-piece neck (head on `neck2`), four-piece tail (`tail`, `tail_b`, `tail2`, `tail2_b`). The head bone's jaw is `mouth` (Khezu's `jaw`).
Wings: its own folded home pose is the source's idle at t=0 (`HOME` in the generator: arm / arm2 / wing, by quaternion), measured not guessed.
Spine ranges are scaled for the body (a counterweight tail answers every twist: `_counterweight` in `mk`, since a move that leaves the tail at 0 fails the audit).

## The mod's own moves stay
Attacks 1-6, projectile, wild assault, roar, leap, sleep, death, spawn are kept and retargeted (`KEEP`); its procedures run; the kit keeps Rolling Crush,
Quake Cry, Wing Slam. Everything else is an ADDITION (Stone Bite, Wing Swat, Tail Hammer, Boulder Stomp, Rock Spit, hops) plus two signatures:
**Stalagmite Burst** (rears, drives its chest into the ground; nine spears of rock erupt in a line toward its prey, `BlockProp.stonePillar`) and
**Cliff Collapse** (enraged: wings wide, a roar, three waves of boulders fall out of the air in a tightening ring round its prey).

## Findings (what Basarios cost, for the next beast)
- **Slow gaits are harder to plant than fast ones on a heavy body.** Khezu's walk/prowl/back numbers sank the feet (`--check`: speed 0, lowest -3 to -7 px);
  the trot, gallop and run planted at once. A heavier `drop` raises the planted speed too (drop 4: 1.47 b/s). Search the drop (`--check` per value), and give
  prowl and back-step the walk's own build (length, duty, lift) at a lower speed. Set `BeastGait.m3h` to the MEASURED speeds.
- A tail that no control drives reads 0 in the audit (bar 60): a heavy beast's tail must answer the body.
- `bb_beast.py` camera: `ZOOM` is a distance multiple of the rest pose's extent; a model whose rest pose is spread (wings out, 15 blocks) needs ZOOM ~0.75.
- A second `def mk`/`def merge`/`def step` appended to a copied generator silently wins: grep for duplicates after pasting.
