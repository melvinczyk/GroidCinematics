# Antarchy combat overhaul: Kraken, King, Queen

The plan for rebuilding the combat of the three Antarchy bosses (2026-11-10). Ported in 0.190.0 (`added/antarchy`, decompiled from Antarchy 2.4.0);
this doc says what is wrong with them now and what each becomes. A boss is only "done" once its moves have been watched in game (status at the bottom).

Rule carried from the KOTM overhaul: no KOTM kit (`KotmFx` rings, beams, waves, pillars, orbs, tornadoes, nukes, crescents, domes, grab-and-hurl) and no
flat drawn effects. Every new attack is its own modelled, animated entity, built from Antarchy's own models and textures where one fits.

## What is wrong now (read from the code)

### Kraken (`KrakenEntity`, 2220 lines; 1800 hp, 11.4 x 39 blocks, flies over water in a storm)
Has: grab, left and right arm swing (chained in phase two), slam, breach (a lunge), marked lightning, missile squid / octopus bomb minions in phase two,
a water anchor, a stuck lift.
- **One die every 3 s.** Every move is a 40-tick action plus an 18-tick cooldown (12 in phase two), picked by a weighted roll among the three melee moves.
  No combos besides the swing echo, no reading of the player.
- **Grab misses by one step.** It picks the spot the target stands on at tick 0 and captures at tick 12 only if the target is still within 3 blocks of
  it. The arm never travels to the player; a sidestep beats it every time.
- **Swings are half-discs.** Anyone within 11 blocks on that side is hit at tick 24 whatever the arm is doing; the arm's sweep and the hit are unrelated.
- **Slam is a 16-block disc** round its centre, at any height up to 22 above it; the splash plays at the target's height, not where the arm lands.
- **Distance is safe.** Past 11 blocks the only threats are lightning (open sky only) and a breach that needs 3 s of kiting at 14 to 30 blocks and then
  waits 15 s. Under a roof, at range, the Kraken does nothing.
- **Slow orbit.** Its strafe ramps at 0.0012 rad/tick toward 0.018: it drifts round the player and rarely closes.
- **Idle limbs.** Six tentacles and two arms; only the arms ever hit. `TentacleEntity` (Antarchy's erupting tentacle, model and animation ported) is never
  spawned. No hurt flinch, no roar in combat after the first.
- **Animation sync.** `swing_left` / `swing_right` are marked looping; the slam uses the generic `attack` clip; strike ticks (24, 20) were not set from
  the clips' contact frames.

### King and Queen (`RoyalBossEntity` 2521 + `KingEntity` 2878 + `QueenEntity` 2625; three-headed winged wyrms)
Has (shared): three heads with independent bites and beams on lanes (`RoyalAttackScheduler`), wing buffet for anyone under it, body crush, excavation
when the target hides, a teleport reprisal, three phases (70 % and 35 %), decrees (rules that punish a player behaviour: Do Not Run, Come No Closer,
Kneel, The Sky Is Mine...).
King adds: fireball (left head), iceball and ice spikes (right head), landing stomp, wing gust, royal muster, aerial royal charge, staggered volley,
judgment barrage. Queen adds: dream fireballs, gravity stomp, black hole, momentum lock, crushing gravity, acceleration, chronosphere, debris cyclone,
gravitic upheaval, frozen volley, manticore summon, ground charge.
- **They live in the air.** The King lands only when a decree demands it or after a ground-assault cooldown with the target on the ground; most of the
  fight is heads firing from a hover.
- **The Queen waits 9 to 25 s between abilities** (180 to 500 tick cooldowns, one at a time on the HAZARD lane), and phase one has only two of them.
- **The Queen's identity is half missing.** Gravity and time were Anthology systems not ported: `GravityApi` is a no-op, so momentum lock, crushing
  gravity, upheaval and the black hole's pull lose their effect; the time field is Slowness.
- **Same body, same moves.** Both use one animation set (`king.animation.json` and `queen.animation.json` are near copies): the same bites, shots,
  stomp and gust. Only the elements differ.
- **No body attacks.** Tail, legs and wings never hit anyone except the buffet straight below. A player at the flank or behind is answered by the heads only.

## The brain (new, shared by the three: `added/antarchy/brain`)

The Antarchy AI stays (lanes, decrees, water anchor, multipart); what picks the moves is replaced. Each boss gives it its own temperament.

- **Read of the target** (`TargetRead`, per target, sampled every tick): distance band, bearing against the body (front, flank, behind, under, above),
  airborne, swimming, under a roof, pillared up, shield raised, fleeing speed, ranged or melee (what has been hurting it).
- **Dodge memory.** For every telegraphed move the brain stores where the target went between the tell and the hit (left, right, back, in, up),
  against the move's line. After two the same, aimed moves lead to that side and area moves add a piece there. Dodging the same way stops working.
- **Choice by fit, not by die.** Each move scores its fit to the read (range, bearing, target state), its novelty (the last three moves score low),
  and combo links (`then`). The best few are drawn with a temperature per boss: high for the Kraken (erratic), low for the King (deliberate).
- **Intent.** `PRESS` (close and hit), `REPOSITION` (take a new angle or depth), `PUNISH` (the target did something the boss answers: healed, ate,
  pillared, fled, shielded), `RECOVER` (a real opening after its biggest moves, 1 to 2 s, where it takes more harm). Fights get a rhythm.
- **Hits on the frame.** Each move names its contact keyframe; the hit lands from the limb's own position (bone locators) on that tick, once.

## Kraken: the drowning storm

*Identity: an ambush predator that turns the arena into its body. Tentacles come from where you are not looking; distance and cover do not save you,
they change what it does.* Temperament: patient, then a barrage of three or four limbs at once; prefers to strike from behind the player's view.

**Keeps (fixed):**
- **Grab**: the arm (`l_arm` chain to `l_hand`) actually reaches: the hand travels to a predicted point (dodge memory), catches whoever it passes
  through, constricts (damage ticks, screen squeeze), and is broken by 6 % of its health dealt to the head or mantle. Thrown into a slam if not broken.
- **Arm swings**: the hit follows the arm's sweep (an arc swept across the clip's frames, front to back), so ducking under or jumping the sweep
  works; left then right chains whenever the first connects.
- **Slam**: the hit lands where the arm lands (a 5-block area at the hand), not a disc round its middle.
- **Breach**: used whenever the target holds 16+ blocks for 2 s, cooldown 8 s.
- **Marked lightning and minions**: kept; lightning now also strikes under cover where a tentacle has broken the roof.

**New:**
- **Undertow**: two to four tentacles (`TentacleEntity`, remodelled: suckers, a hooked tip, a collar of broken ground or foam) burst from the ground or
  water round the target, one where its dodge memory says it will go. A tentacle that erupts under you holds you for 1 s. They stay up 6 s as pillars.
- **Stormrods** (combo with Undertow): risen tentacles draw the storm. The marked strike lands on a tentacle and arcs along to every tentacle within
  12 blocks: a fence of modelled bolts (`kraken_arc`) between them. Walk out between the rods before they charge.
- **Reel**: the right arm shoots out to 30 blocks on its hooked hand (`kraken_reel` pose, the arm segments slide apart, a barbed hand model) and drags
  a hit target to its beak, straight into a bite. Its answer to kiting and to bows.
- **Maelstrom** (water only): it sinks its tentacles and spins; a whirlpool model (`kraken_maelstrom`: foam rings, a sunken funnel) pulls swimmers and
  boats toward its beak for 4 s. Swim across the current, not against it.
- **Ink pall**: it spews a mass of ink (`kraken_ink`, a modelled cloud with drips) that settles round the target: Blindness inside, and the Kraken
  submerges. The next attack comes out of the ink from a random side.
- **Uproot** (target under a roof): a tentacle drives up through the ground under the target's cover and tears it off (blocks fly as falling blocks),
  so the storm can reach.

**Phase two (50 %):** temperature up, two limbs per attack (a swing with an Undertow, a reel into a slam), minions, the storm doubles.
**Opening:** a broken grab or a Reel that misses leaves the arm limp for 2 s and the head down: the head takes 1.5x.

**Assets:** remodelled `tentacle` (+ erupt, hold, sink clips), `kraken_reel_hand`, `kraken_arc`, `kraken_ink`, `kraken_maelstrom`, a ground-break
collar (`kraken_breach_ring`: chunks of the block it came from). Clips: `reel`, `undertow` (tentacles plunge), `spin`, `spew`, `flinch`, `roar`, a
fixed `slam`, swings set to play once.

## King: the tyrant

*Identity: an overwhelming body that comes to you. The fight is on the ground at his feet: three heads, two legs and a tail that leave no side safe.*
Temperament: relentless and deliberate; he walks you down, flies only to cut off a runner, and never retreats.

**Keeps:** bites, fireball, iceball, ice spikes, landing stomp, wing gust, royal muster, judgment barrage, decrees (already a punish system, now fed by
the target read).

**New:**
- **Grounded by default**: he fights on foot (new heavy `walk` and `turn` clips with weight shift), takes off only when the target flees past 30
  blocks or climbs out of reach, and lands on them.
- **Three-crown pincer**: the side heads strike 50 degrees either side of the target (closing the sidesteps), then the centre head drives straight
  down. The way out is back or under.
- **Tail flail**: a target behind or at his flank meets the tail (`Tail` to `Tail4`): one raking sweep, hit along the tail's own bones.
- **Pin**: he steps on a target in front (`R_foot`), holds it 1.5 s under the claw and bites. Hitting the foot breaks the pin.
- **Steam rupture** (fire x ice): the left head scorches a lane (`king_cinder_lane`: modelled embers and cracked ground), the right head freezes a lane
  across it (`king_frost_lane`: rime crystals). Where they cross a steam geyser erupts (`king_steam_geyser`: a modelled column with ice shards).
- **Glacier rampart**: the right head raises a curved wall of ice spikes (Antarchy's `ice_spike`) behind a target that keeps backing off, then he
  charges into it on foot.
- **Ground charge**: the royal charge on foot, head low, with momentum: he turns wide and cannot stop short.

**Opening:** after a ground charge or rampart charge he skids and stands winded 2 s: the body takes 1.5x.
**Assets:** `king_cinder_lane`, `king_frost_lane`, `king_steam_geyser`. Clips: `pincer`, `tail_flail`, `pin`, `charge`, `skid`, `roar`, heavy `walk`/`turn`.

## Queen: the sovereign of the hours

*Identity: she does not come to you; she bends where you are. Gravity and time are her weapons; she is never where you last saw her.*
Temperament: elusive controller; holds 14 to 22 blocks, answers closeness by moving, not by biting.

**Keeps:** dream fireballs, black hole, frozen volley, chronosphere, debris cyclone, manticore summon; the gravity moves get real effects back (motion
and our own fall control, not Anthology's mixins): crushing gravity pins fliers down, momentum lock stores and returns velocity, upheaval lifts.

**New:**
- **Echo**: an afterimage of her (`queen_echo`: her own model, translucent, violet) stays where she cast and repeats that attack 2 s later, aimed
  where the target went. Dodging the same way twice is how you die.
- **Blink**: a short time-skip (8 to 14 blocks) when the target closes inside 8 blocks or hits her twice in a row; a clock-face shatter model
  (`queen_hourglass_shards`) where she was. Leaves an Echo.
- **Heavy and light**: rings on the ground (`queen_gravity_ring`: rotating stone halos, purple for heavy and pale for light). Heavy: no jumping, fliers
  fall. Light: launched and floating. She then dives the heavy ring or bursts the light one.
- **Reversal**: projectiles fired at her inside her field stop, turn and fly back at their shooter. Her answer to bows and tridents.
- **Orbit**: a gravity lens (`queen_lens`: a dark sphere with turning rings) catches a target and drags it round itself in an orbit, faster each turn;
  sprint and jump outward to break it.

**Phase changes:** each one starts with a Blink and an Echo of her signature (momentum lock, then acceleration). Cooldowns roughly halved; her kit
from phase one on has five moves, not two.
**Opening:** right after a Blink she is out of phase for 1 s (cannot act) and after Orbit ends she hangs exhausted 2 s: 1.5x harm.
**Assets:** `queen_echo` (render layer), `queen_hourglass_shards`, `queen_gravity_ring`, `queen_lens`. Clips of her own: `hover_cast`, `blink_out`,
`blink_in`, `repulse`, `orbit_cast`, a gliding `idle` and `fly` distinct from the King's.

## Order and testing

Kraken first, then King, then Queen, each finished and watched in game before the next. Each gets a dev mode (`-Pautoshot=antkraken|antking|antqueen`)
that runs every move against a dummy player on its own, plus a free fight; frames checked, `[cine] clip` clean. Multiplayer: hits are server-side,
animations driven by synced state, so a second client sees the same frame.

## How it is built

- `added/antarchy/brain/`: `Rig` (the GeckoLib clips evaluated on the server the way GeckoLib 4.8 plays them, checked against Blockbench in
  `AntarchyRigTest`), `Reach` (a limb's reach through a clip, the body turn that lands it, capsule sweeps), `TargetRead` (the read and the dodge
  memory), `Mind` (fit x weight x novelty, follow-ups, temperature, runs then reposition, recover), `BrainBoss` (`/groid antarchy move <name>|list`).
- `added/antarchy/fx/AntarchyProp`: every modelled piece of an attack; models, textures and clips from `tools/gen_antarchy_fx.py`, boss clips from
  `tools/gen_antarchy_anims.py` (originals kept in `tools/data/antarchy_original/`). View them with `tools/bb_antarchy.py`.
- `KrakenBrain`, `KingBrain`, `QueenBrain` beside their entities. The Kraken's idle and actions now share one controller with a 4-tick blend (they
  snapped); the King and Queen's new clips play on a `brain_action` controller.
- In game: `-Pautoshot=antkraken|antking|antqueen` forces every move with frames (server rig points shown as end rods), then a free fight with the
  brain's picks logged as `[antbrain]`.

## Status

First watched in game 2026-11-10 (`-Pautoshot=antkraken|antking|antqueen`, `-Pantonly=<moves>|none` for the free fight alone; the brain logs every
decision's fits and the boss's state as `[antbrain]`).

| Boss | Watched | Found and fixed | Still open |
|---|---|---|---|
| Kraken | every move forced, free fights | Server crash on sourceless damage (`TargetRead.hurtBy`). Antarchy's swing, slam and grab clips passed 10 to 30 blocks over the ground, so with limb-true hits the arm moves never fitted and it used only Undertow every 5.5 s: the three clips re-made to strike at ground level (`gen_antarchy_anims.py`), the slam on its own clip (the breach keeps `attack`). It did not follow thrown prey: pursuit surge past 14 blocks. Now a move every 2 to 3 s across the whole kit. | The dev camera sits inside the fight: the props (ink, maelstrom, arcs, rupture) have not been judged for looks. Phase two not watched. |
| King | every move forced, free fights | The ground stage ran out on a timer and he spent 20 s in the air: he stays down while prey is within 30 blocks. On the ground he never walked (no clear standing box, so his waypoint was his own feet): he walks at the target, faster beyond head reach. | The faster stride is not re-watched. Pin, tail flail and rampart not seen to fit in a free fight (the dummy stands in front). Props not judged for looks. |
| Queen | every move forced, one free fight | Nothing broken: a brain move every 2 to 4 s (echo volley, heavy/light, blink, orbit), holding 14 to 28 blocks. | Gravity and time moves on our own motion effects not reviewed. Props not judged for looks. |

The other nine Antarchy mobs (Stratoshark, Nightmare, Basilisk, Manticore, Emperor Scorpion, Scorpion, Hercules Beetle, Mantis, Spit Bug, Springbug and the Kraken's two
minions) are as ported: no design or work yet.
