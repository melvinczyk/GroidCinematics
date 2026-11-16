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
