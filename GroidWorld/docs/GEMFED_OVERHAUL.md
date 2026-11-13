# Gem-fed beast overhaul: AI, clips, attacks (2026-11-12)

Every gem-fed beast of KOTM (17), Antarchy (12) and Unnamed Monster (9) gets a relentless brain, 20+ new clips and several new attacks of its
own. Owner's calls: pilot one beast fully (**the King**), judged before the rest; each beast's design is approved **per beast**, shown as rendered
clips (Blockbench GIFs, not client runs); clips are mixed (hand-placed poses with GeckoLib easings, generated cycles), "get creative".

Earlier passes this builds on: `docs/ANTARCHY_OVERHAUL.md` (the Antarchy brain: `TargetRead`, `Mind`, `Reach`, `Rig`), `docs/KOTM_OVERHAUL.md`,
`docs/BEAST_COMBAT.md` (Unnamed and M3H bodies, gait, contact).

## Tools

- `tools/beastanim.py`: clip authoring for any beast. Keys are offsets from the idle's first frame with GeckoLib easings; `bend` shares a total
  bend down a neck or tail (base to tip, each joint a beat later); `osc` layers a sine (breath, tremble); `plant` is two-bone leg IK in the side
  plane, so a body that dips, rears or lunges keeps its feet where they stand (`feet(t)` moves the target for steps); a clip holds every bone the
  idle animates (a clip played in place of the idle never drops bones to the bind pose); dense keys are pruned (0.25 degrees).
- `tools/gen_king_anims.py`: the King's clips (run after `gen_antarchy_anims.py king`).
- `tools/bb_antarchy.py gif <dir> <model> <clips...>` (and `bb_kotm.py gif`): one GIF per clip from Blockbench.
  **Blockbench crashes on big payloads**: the tools make Blockbench read the geo and animation files from disk, send only the clips shown,
  render small views and pause between frames. Crash reports: `~/Library/Logs/DiagnosticReports/Blockbench Helper (Renderer)-*.ips`.
- Review reels: `run/review/<beast>/` (gitignored), `index.html` there.
- `tools/fx_kit.py`: attack props built to the mob art rules (`docs/MOB_ART.md`, from the Dwemer work). **An attack's effect comes from the
  source mods' effect art, never from the beast's own skin and never from a generated painter** (owner, 2026-11-12). It reads the pack jars
  (`FX_MODS`, the test instance's mods): source parts keep their own cubes and UVs (`part`, `group`); a new cube's faces are cut, cropped and
  nine-sliced, never scaled, from that material's source faces (`cube`: magma from Cursed Fate's meteor and lava hand, rock and lava seams from
  its flame-pillar rock, ice from Antarchy's ice spike, gold from the Royal Guardian sword); flames and smoke are the sources' sprites on flat
  sheets (`plane`: the King's fire ball sheets, Cursed Fate's `fire2` flames and `whitesmoke`), drawn smaller by a bone's animated scale, not a
  smaller cube. `pair` mirrors across x = 0; `python tools/king_props.py check` fails on any cube that is neither centred nor twinned.
- `tools/king_props.py`: the King's eight props on that kit (frost lane: Antarchy's own ice spikes; crown halo: the Fallen King crown walls set
  in a ring with lucid bolts on the points; cross orb: lucid bolts and rings; fire wall: fire ball sheets stood on end over rock; cinder lane,
  crater: rock, meteor magma, `fire2` licks; steam geyser: `whitesmoke` puffs in rings; scale: Royal Guardian gold with a magma fuse).

## What SmartBrainLib taught (concepts only; it is not in the pack)

- **Sensors on a clock write memories; behaviours only read them** (`ExtendedSensor`, `HurtBySensor`, `IncomingProjectilesSensor`,
  `UnreachableTargetSensor`). Ours: `TargetRead` is the sensor; it gains *unreachable* (pillared, out of path), *incoming projectile* and
  *who hurts me most* reads, sampled every few ticks, not in each move's fit.
- **Prioritised behaviour groups per activity** (`FirstApplicableBehaviour` under CORE / FIGHT): one layer always runs (look, turn, keep the
  target), and in a fight the first applicable of REACT > ATTACK > APPROACH runs. Ours: the King's tick becomes that order explicitly, so a
  reaction (stomp a hugger, answer a pillar) never waits behind a pick, and approach never stops while nothing else applies (no idling with a target).
- **A behaviour has a start condition, a stop condition and a run time** (`startCondition`, `stopIf`, `runFor`, `cooldownFor`). Ours: every
  body move gets a *commit tick*: before it, the move aborts if its target leaves the move's reach (no whiffing into air, no standing through a
  dead swing), and the brain picks again at once; after it, the move plays out.
- **Attacks delay their hit to the animation** (`AnimatableMeleeAttack`'s delay). Already done here more precisely (`Reach`: the limb's real
  position on the hit tick).
- **Stay in a distance band** (`StayWithinDistanceOfAttackTarget`). Ours: the band comes from the next move the brain wants, not a fixed standoff.
- **Smooth ground navigation for big bodies** (`SmoothGroundNavigation`). Ours: straight-line steering when the path fails (already in the KOTM and
  Unnamed chase), turning on the spot with stepping clips.

---

# The King (Antarchy) — pilot

*Identity (unchanged): an overwhelming body that comes to you. Three heads (fire on the L side, the golden crown and its lightning in the middle,
frost on the R side), four wings, two legs, a tail. Temperament: relentless and deliberate; he walks you down, flies only to cut off a runner or to
crown the field, and never retreats.*

## Audit: what is wrong now (read from the code)

- **He does not walk you down.** On the ground his movement (`selectKingGroundCombatWaypoint`) keeps a standoff of **19 to 23 blocks** (13 to 15
  under Close Quarters) and strafes. His body moves need the target inside his heads', tail's or foot's reach (`Reach.bestTurn`), so on the ground
  they rarely fit and he circles at range: the "standing idle when he should attack" problem.
- **The ground is timed, not earned.** He lands after a cooldown and takes off again after 20 to 28 s whatever is happening.
- **He slides.** One `walk` clip for every speed, no turn, start, stop or back-step clip; turning on the spot is a body rotation over still legs.
- **Body moves can whiff.** A move is chosen on fit, then runs to the end even if the target stepped out at the tell; nothing aborts it.
- **The heads and the body don't talk.** Head bites/shots run on their own lanes with their own dice; the brain's body moves don't consider what the
  heads are doing (e.g. a pincer while the centre head is mid-shot).
- **No reactions.** No flinch, no stagger, no knockdown clip; the opening after the skid is a held pose; the death is Antarchy's generic one.
- **New moves (pincer, tail flail, pin, steam rupture, rampart, ground charge) were never watched in game.**

## The brain after

Order each tick (SmartBrainLib-style priorities, our classes):
1. **CORE**: keep the target (a lost target is hunted at its last known place for 30 s, not dropped), face it with stepping turns (`turn_l`/`turn_r`
   above 25 degrees off), pick the gait clip from real body speed (`walk_heavy`, `run` over 0.35 b/t, `back_step` backing).
2. **REACT** (always first in a fight): under him or at his chest → `wing_buffet`; behind him → `tail_hammer` (else the tail flail);
   pillared or unreachable for 2 s → takes off into Coronation or Sovereign Dive (never stands under a pillar); projectiles hitting him
   repeatedly → Gilded Scales (a field the archer must leave) or the rampart; a broken pin or a charge into the rampart → stagger or knockdown
   (the openings).
3. **ATTACK**: `Mind` picks (fit x weight x novelty, combos), now with *commit ticks* (abort and repick before them if out of reach).
4. **APPROACH**: walks you down to the band the next wanted move needs (heads' reach for the melee kit, 12 to 30 blocks for the field moves);
   runs when over 18 blocks off. No fixed standoff.

Pacing: gap between body moves 6 to 12 ticks (heads keep biting and shooting on their own lanes, now skipped while a body move uses that head);
runs of 3 to 5 moves, then a short reposition *toward* the target's flank, not away. The air is earned: he flies when the target flees past 36
blocks, pillars, or when Coronation is ready (phase two on), and lands with Sovereign Dive or the landing stomp.

## New attacks (each mechanically its own)

| Move | What happens | Counter | Look (VFX library + props) | Clips |
|---|---|---|---|---|
| **Gilded Scales** | He shudders and snaps his four wings open: 14 to 20 burning gold scales fan out and stick in the ground in a spread over the target's side of the field; 1.5 s later they detonate in the order they landed (a rolling chain), each a small blast. Area denial; punishes standing still and archers. | Read the landing pattern, stand where none fell, or move after the first pops. | `king_scale` prop (a gold scale, glowing edge, spins in flight, sticks tilted); per-scale fuse glow ramp, blast = gold sparks + ember ring. | `scales_shed` |
| **Regal Cross** | The crown head lobs a golden orb high; it lands on the target's spot and marks an X of four lightning lanes 14 blocks long; 0.8 s later the lanes strike from the centre out. Phase two: a second orb turned 45 degrees (a + after the X). | Stand in a quarter between the arms. | `king_cross_orb` prop; lane telegraph (ground glyph lines), lightning per lane (existing bolt look in gold). | `regal_cross` |
| **Wall of Succession** | He rears and slams down; a curved wall of fire 3 high rolls out from his feet in a 120-degree arc, growing as it goes (to 24 blocks), the fire head breathing into it. Leaves a burning line where it stops for 6 s. | Jump it at its low leading edge, or get behind him. | `king_fire_wall` prop (a curved sheet of modelled flame tongues, rising and rolling), embers. | `succession_wall` |
| **Triune Sweep** | All three heads breathe at once and sweep across his front from the frost side to the fire side, one after another (frost: slows and leaves rime; lightning: chains to anyone within 4 of the struck; fire: leaves burning ground). The safe place is under or behind him, where `tail_hammer` and `wing_buffet` wait. | Go under / behind, then dodge the follow-up. | Three breath streams on the existing beam/cone (`BeastBreath`-style cone sync); rime crystals, chain arcs, scorched ground. | `triune_sweep` |
| **Sovereign Dive** | From the air he folds his wings and stoops on the target; the impact craters the ground and rings out a shockwave; with Alex's Caves present, the crater's rim turns to **Primal Magma** for 8 s (vanilla magma otherwise), reverted after. | Sprint sideways at the dive's tell (the fold). | Dive trail (wing vortices), impact flash, crater ring prop, magma rim. | `dive`, `dive_impact` |
| **Coronation** (signature, phase two on) | He climbs into a high hover; the three heads turn out like the points of a crown and charge; then a bombardment: fire scales spiral down, frost spears drop on lines, and lightning strikes the marked spots, all closing on the target over 4 s; it ends in Sovereign Dive. | Keep moving out of the closing spiral; the dive is the last beat. | `king_crown_halo` prop over him while charging; reuses scale, frost lane and bolt pieces. | `takeoff`, `hover`, `coronation_cast`, `dive` |
| **Three-crown combo** | Fire, frost, crown head bite in turn while he steps in; each bite is a real head sweep (`Reach`). | Back off two steps (the last bite reaches furthest). | Bite flashes by element. | `bite_combo` |
| **Head sweep** | Fast backhand of the crown head, low and wide: answers a target at his flank. | Duck back out of the arc. | Dust arc. | `head_sweep` |
| **Tail Hammer** | Tail raised over his back, held, slammed down behind him: a crack line and a knock-up. | Leave his back when the tail rises. | Ground crack prop (`hercules_fracture`-style slabs, gold-veined). | `tail_hammer` |
| **Wing buffet** | Lower wings sweep forward low: everything at his chest and under him is shoved out. | Don't hug him. | Wind wedge, dust. | `wing_buffet` |

Kept from before: pincer, tail flail, pin, steam rupture, glacier rampart, ground charge (+ skid opening), head bites and shots, decrees, muster.

Openings: after Triune Sweep (2 s, heads hanging), after a Sovereign Dive impact (1.5 s, `dive_impact`'s rise), knocked down after charging into the
rampart (`knockdown` 3 s then `get_up`; was the skid), and stagger when a pin is broken (`stagger_heavy`).

## The 34 new clips

Rendered: `run/review/king/*.gif`. Every clip starts and ends on the idle's first frame except loops, `takeoff` (ends spread for `fly`),
`coronation_cast` and `hover` (air), `knockdown` (held: `get_up` follows) and `death_crown` (held).

- **Locomotion (11)**: `walk_heavy` (IK-planted stride, body sinks on each footfall, necks and tail counter-sway), `run`, `turn_l`, `turn_r`
  (heads lead, torso follows, feet re-step), `walk_start`, `walk_stop`, `back_step`, `takeoff` (crouch, wings up, downbeat, legs tuck), `land`
  (flare, reach, heavy crouch), `hover` (four-wing beats, lower pair half a beat behind), `dive` (wings swept back).
- **Idle and display (6)**: `idle_survey` (three heads watch three ways), `idle_preen` (fire head grooms its wing), `idle_combat` (the fighting
  idle: crouched, weight rocking, necks weaving out of step), `roar_triune` (three roars that build to one), `threat_display` (rears, fans all
  wings, crowns the heads), `alert` (snaps onto a new foe).
- **Attacks (10)**: `scales_shed`, `regal_cross`, `succession_wall`, `triune_sweep`, `dive_impact`, `coronation_cast`, `bite_combo`, `head_sweep`,
  `tail_hammer`, `wing_buffet`.
- **Reactions (7)**: `flinch_front`, `flinch_left`, `flinch_right`, `stagger_heavy` (a catching step back), `knockdown`, `get_up`, `death_crown`
  (frost head falls, then fire, the crown head roars at the sky last and falls; wings fold over him).

## Status

| Part | State |
|---|---|
| Audit | done (above) |
| Clips | 34 authored and wired (`brain_action` triggers, gait from real speed: walk_heavy, run, back_step, turns, guard, hover; death_crown) |
| Brain (CORE/REACT/ATTACK/APPROACH, commit ticks, band approach) | built: REACT (wing buffet under him, tail hammer at his back) before the pick; approach band at 18 blocks, no strafing, no timed takeoff (only a pillared target sends him up); he turns square on foot |
| New attacks | built in `KingKit` (ten moves; openings: knockdown + get_up off his own rampart, stagger on a broken pin, flinches; the phase roar). `Rig` reads GeckoLib easings so hit ticks match the eased clips |
| Props | 8 rebuilt from source effect art (`tools/fx_kit.py`), symmetric, rendered |
| Effects | 15 files (`tools/gen_king_vfx.py`) |
| In game | filmed 2026-11-12 (`-Pautoshot=antking`, all 17 moves then a free fight): every move fires and lands, the player is thrown 0.2 to 1.7 b/t. Fixed: `bite_combo` and `head_sweep` gated and timed on the wrong head (never picked; see MOB_ART pitfall 8, `KingReachTest`); now picked in the free fight. The test turns griefing off for him (his fireballs set the field alight) |

---

# The Queen (Antarchy) — built, filmed 2026-11-13

*Identity: the sovereign of gravity and the hours. Fire-side head (L) purple gravity, crown head black void, frost-side head (R) red dream fire.
Temperament (new): she still bends where you are, but now she bends it **toward her**. She pulls you into reach, cuts off your escape and
strikes with her body; her blink takes her to your back, never away from you.*

## Audit: what is wrong now (read from the code, 2026-11-12)

- **She holds 28 blocks off.** Her standoff is the beam range (22) + 6 (`QueenEntity.combatStandoffDistance`), hovering and strafing. Her heads,
  wings and tail never reach anyone: every hit she has is a projectile, a ring or a field.
- **Her blink runs away.** `QueenBrain` blinks 16 to 22 blocks *from* the target whenever it gets inside 9 blocks or lands two hits. Closing on
  her is punished by her leaving, so the fight is a long-range chase.
- **The ground is timed.** She lands on a cooldown (`queenLandingCooldownTicks`) and takes off on a timer, not because of the fight.
- **Particles do the work.** Gravity stomp, the rings' telegraphs, reversal and the landing marker are particle effects; there is no body blow.
- **One die for the old kit.** Her original abilities roll on their own director (one HAZARD at a time, 180 to 500 tick cooldowns) beside the brain's
  five moves; the two do not know about each other.
- **Animation:** 16 clips, all Antarchy's originals (the bites are 2-bone nods, `orbit_cast` keys 4 bones); no turns, banks, takeoff, landing,
  reactions or death of her own. The Echo prop plays `shoot_1`.

## The brain after (the King's order: CORE, REACT, ATTACK, APPROACH)

1. **CORE**: keep the target (hunt its last place 30 s); fly **low and close**: 6 to 10 blocks over the target's ground, 12 to 18 from her
   centre (inside her necks' and wings' reach); banking turns (`bank_l`/`bank_r`) above 30 degrees; on foot only when she chooses to.
2. **REACT**: under her → **Wing Gust** downbeat (a body blow, shoved out and pinned down); at her back or flank → **Tidal Lock**; arrows or tridents
   on her → **Reversal** (kept); closed on or hit twice → **Blink Strike** (she skips through time to the target's back at 8 to 10 blocks and
   bites on arrival). The old flee-blink is gone.
3. **ATTACK**: the picker with commit ticks and reach gates measured from her clips (the King's lesson: `KingReachTest` per melee clip).
4. **APPROACH**: always closing to the band the next wanted move needs; she lands only to fight on foot (target grounded and within 20 for 3 s)
   and lifts off when it climbs or runs past 30.

Old kit kept on her director, thinned so it does not drown the body moves: black hole, crushing gravity, momentum lock, acceleration, chronosphere,
debris cyclone, gravitic upheaval, dream fireballs, manticore summon. The gravity stomp and the flee-blink are replaced.

## New attacks (each its own mechanic; every one a body blow or a modelled thing)

| Move | What happens | Counter | Look | Clips |
|---|---|---|---|---|
| **Event Horizon** | She blinks above the target, and falls on it like a stone pulled down (wings in a high V, necks curled down). On the way the ground under the target caves into a ring (blocks lifted as debris) and anyone inside is pulled to the centre; she lands belly first in it. | Sprint out of the ring at the chime of the blink; the pull is weak at the rim. | `queen_ring_heavy` grows under the target; lifted blocks (her debris system); impact crater. | `horizon_dive`, `horizon_impact` |
| **Void Maw** | The black head rears, its jaw unhinges, and it lunges down; where the bite lands it leaves a **bite-sized black hole** (the black hole entity, small) that drags for 2 s and pops. | Step aside from the lunge, then away from the hole. | Small `RoyalBlackHoleEntity`. | `void_maw` |
| **Tidal Lock** | Her tail winds round and sweeps the whole way behind her; whatever it touches is carried round with it (held to the tail tip for the sweep) and flung out on the far side. | Leave her back when the tail winds up. | Tail only: a body blow. | `tidal_lock` |
| **Twelve Hours** | From a hover she rings the target with twelve hourglass shards on a clock face 9 blocks out; a hand (the heads, then the tail) sweeps round and each shard fires inward as the hand passes it. The safe place moves round the clock. | Run with the hand, just behind it. | `queen_hourglass_shards` (one per hour), a hand of dream fire across the face. | `twelve_hours_cast` |
| **Wing Shear** | A low pass: she banks onto her side and her fire-side wing comes down like a blade across the ground ahead of her. | Duck under her (jump the wing) or get out of her line. | Wing only; a cut scored in the ground. | `wing_shear` |
| **Rewind** | She marks the target (an hourglass over its head); 3 s later it is pulled back in time to where it stood when marked, which is where her Echo has aimed. | Break the hourglass (hit it), or stand on your mark. | `queen_hourglass` (new prop from the shards' art). | `rewind_mark` |
| **Blink Strike** (REACT) | The blink moved to the target's back, a bite on arrival (frost-side head first). | Turn around at the shatter. | Hourglass shards where she was. | `blink_out`, `blink_strike` |
| **The Hour Falls** (signature, phase two on) | She climbs high; a vast hourglass forms over the field and its sand (falling blocks) pours in a spiral that closes on the target over 5 s; when it runs out she drops in Event Horizon on the last open ground. | Keep to the open lane of the spiral; the dive is the last beat. | Hourglass prop at scale, debris sand, Event Horizon. | `hour_falls_cast`, `horizon_dive`, `horizon_impact` |

Openings: 1.5 s after `horizon_impact` (she heaves herself up), after Twelve Hours (2 s, wings frozen), stagger when a held Tidal Lock is broken.

## Clips (20+ new; signatures rendered first)

Rendered for review: `run/review/queen/` (GIFs and strips): `horizon_dive`, `horizon_impact`, `void_maw`, `tidal_lock`, `twelve_hours_cast`,
`wing_shear` (`tools/gen_queen_anims.py`). To come after approval: locomotion (`glide`, `bank_l`, `bank_r`, `hover_turn_l`, `hover_turn_r`,
`brake`, `takeoff`, `land`, `prowl` on foot), idles (`idle_hover_watch`, `idle_coil`, `roar_queen`, `threat_hourglass`), attacks (`rewind_mark`,
`blink_out`, `blink_strike`, `hour_falls_cast`, `wing_gust`), reactions (`flinch_front`, `flinch_left`, `flinch_right`, `stagger_air`,
`fall_recover`, `death_eclipse`).

## The Queen in game (filmed 2026-11-13, `-Pautoshot=antqueen`: all 13 moves, then a free fight)

Every move fires and lands on the player. Fixed: `tidal_lock` and `wing_shear` swept 6 to 10 blocks over a grounded player because she hovers
(MOB_ART pitfall 14): her body blows from the air now stoop (`QueenBrain.stoop`, gated from that height by `Reach.bestTurn(..., drop)`); the tail
sweeps at radius 4 (its girth at scale 2). The dev `/groid antarchy move` picked her nearest manticore; it now takes the nearest boss that knows
the move.
