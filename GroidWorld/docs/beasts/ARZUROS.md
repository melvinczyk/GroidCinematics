# Arzuros (M3H): the bear

Generator `tools/arzuros_anims.py` (on `tools/beastrig.py`), moves `added/m3h/ArzurosMoves.java` (helpers: `added/m3h/M3hFx.java`), kit `BeastKits`
(Arzuros). Process: `BEAST_PLAYBOOK.md` (read its "Before you start" list first); motion: `ANIMATION_STYLE.md`.

**Brief.** *Stubborn, heavy, brawling.* A tailless bruiser on four pillar limbs (the arms are straight columns: IK, not the sprawl solver), a short
thick body, a head that sits straight on the shoulders. It is **not fast**: walk 2.2 b/s, a 8 b/s lope (owner, 2026-11-15: only the agile
beasts and the T-rex types, Anjanath and Nargacuga, run fast).

## Rig (`tools/rerig.py arzuros`)
Three-piece spine (chest carries the shoulders and arms, body the waist, pelvis the hips and legs), two empty neck bones the head rides
(`neck`, `neck2`; the head had no neck at all, a sibling of the body under the root). No tail. **The short body takes small spine angles**: the
cat's ranges (20-30 degrees) lift the pelvis piece off the body (the rump floating in `g_startle`). `SPINE_K` scales every clip's arch, bend,
curl, twist, rear and crouch, and `clamp_spine` caps chest and pelvis at 9 degrees. Zones: head weak, the rest normal.

## The mod's own moves stay (owner rule, 0.260)
Its attack1-3, Wild Assault, roar, leap, sleep, spawn and death are kept and retargeted onto the re-rig (`KEEP` in the generator); its attack and
wild-assault procedures run again (`ArzurosMoves.OWNS_FIGHT = false`) and the kit keeps Bruiser Rush, Ground Pound, Rend Combo. Everything below is an ADDITION.
Stand-ups (Stomp, Double Hammer, Bear Hug) are built from the source's own slam poses (`raw_clip`), not from IK.

## Moves (one per idea)
In front: Claw Swipe (R, and L as a combo follow-up: the side is the move), Rend Pair, Maul (jaws, a head shake). Flanks and under it: Hip Check, Stomp.
Behind: Back Kick, Spin Swat. Far: Bull Rush (on its gallop), Leap Slam, Rock Heave (a boulder of real ground, `BlockProp.debris`). Hops L/R/back.
Signature (0.260): Rock Juggler (three punched lumps of ground on a lead), Rubble Cyclone (a double spin throwing three rings of rubble). Reach: see the playbook's "Reach and knockback"; the mod's claw plays 1.3x faster.
Ultras: Double Hammer (two blows, rings of flung ground), Rend Trio (three blows), Bear Hug (enraged: held, squeezed three times, thrown). Measured in game on a 120 hp player at 80% resistance: every move lands
(Back Kick only from behind), 12-53 damage after resistance.

## Checks it passed
`--check` (feet planted at the exact speed, nothing under 0), `beast_paw_scan.py` (no held paws), `beast_range_audit.py` (attacks: fore/hind/neck
ranges; its spine range is under the cat's bar on purpose: see Rig), `bb_ground_fix.py` (attacks fixed; idles and reactions measure 2-8 px under at
a foot or forearm corner, judged the foot tilt, not a sunk paw: a front sheet shows the feet on the floor line).
