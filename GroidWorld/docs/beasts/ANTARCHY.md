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

| Boss | Brain | Moves | Assets | Animations | Watched in game |
|---|---|---|---|---|---|
| Kraken | done | done | tentacle, rupture, arc, ink, ink glob, maelstrom | reel, undertow, spin, spew, flinch; swings fixed | first runs, parked (below) |
| King | done | done | cinder lane, frost lane, steam geyser | pincer, tail flail l/r, pin, charge, skid | not yet |
| Queen | done | done | echo, hourglass shards, heavy/light halos, lens | hover cast, blink, orbit cast | not yet |
| Nightmare | done | done | cocoon, black spark | hag ride, eclipse, tail spike l/r | yes (autoshot) |

### Kraken: first in-game runs (2026-11-10), parked at Nick's call

- Fixed: the arms sweep 10 to 14 blocks off its side, and the brain only tried body turns within 35 degrees, so the swings, grab and slam never fit
  a target it faced (it used Undertow and little else). It now turns up to 120 degrees into the blow; swings and reels fire in the free fight.
- Fixed: `Mind.runs` drifted the run length upward without bound (it never broke off to reposition in long fights).
- Fixed: the dev shots (`-Pautoshot=antkraken`, `-Pantonly=a,b`): the arena's chunks load before the pool is filled, a boss without a target takes
  whoever forces a move, the player stands 12 blocks off it, chat cleared from frames.
- **Open: server lag.** The Kraken's vanilla entity tick (`super.tick()`: movement and collisions of the 11 x 39 body, its parts) costs 7 to 78 ms a
  tick on its own; the brain 0.2 to 2 ms (22 ms once, building a reach table). The server falls 10 to 55 s behind in the dev shots. Profile it
  (jstack the Server thread) before any more Kraken work.
- Not yet watched: the forced moves' frames at reach (the earlier runs fired from 30 blocks or never fired).

## The other nine (design, 2026-11-10; approved as written)

Nick's calls (2026-11-10): build as designed; the small five get the full treatment too (three or four moves, props and clips each, like the
heavies); order Nightmare, Basilisk, Emperor Scorpion, Hercules Beetle, then the small five.

Read from the code. All nine are one goal or state machine each: distance gates, one or two attacks, a fixed cooldown, `MeleeAttackGoal` or a
hand-rolled chase. None reads the player beyond distance; none has a combo. They move to the brain (`TargetRead`, `Mind`, `Reach`) with a
temperament each. Each gets a full kit; the small five's kits are built round being a pack or an ambush.

### Heavies

**Hercules Beetle** (650 hp, 3 x 4; charge, bite, flight, knocked down, rideable). *A wrestler: it does not hit you, it moves you.*
Now: one roll a tick for a 12 to 36 block charge, else a bite at 4.5. Keeps: charge (telegraphed by `charge_start`, now steers for its first second
and cannot stop), knocked down (its opening, now also earned by making it charge into a wall).
- **Horn lift**: the horn (`upper_mandibule`/`lower_mandibule`) scoops the target, lifts it overhead and throws it behind, or into a wall it faces.
- **Wingcase gale**: the cases snap open (`open_wings`), the wings roar; a cone of wind shoves you away and drags loose blocks. Answers a player who
  backs off to shoot. Asset: a modelled wind wedge with leaf and grit chunks.
- **Drop**: flies up over you and drops its whole body; the ground cracks in a star round it (`hercules_fracture`: raised slabs that sink). Answers
  pillaring and fliers.
- Brain: patient until it commits, then two moves back to back (lift into charge, gale into charge). Mounted behaviour unchanged.

**Emperor Scorpion** (420 hp, 6 x 3; claw snap, sting, venom, harden, summons). *An armoured duelist that holds you still to sting you.*
Now: snap or sting within 5 to 6 blocks by a weighted coin, venom only after 3 s unreachable.
- **Claw pin**: one claw closes on the target (`right_claw_open` to `right_claw`) and holds it 1.5 s; the sting comes down on the held target. Hitting
  the claw breaks the pin.
- **Tail sweep**: a target behind or at the flank meets the tail swept flat along the ground (jump it).
- **Burrow**: it digs into sand or dirt and comes up under you; a ring of thrown earth (`scorpion_burrow_collar`, chunks of the block it came from).
- **Harden** kept, now with a riposte: hit it while hardened and the nearest claw snaps back.
- **Venom** becomes a modelled glob that leaves a pool (`scorpion_venom_pool`: a puddle with sinking bubbles) denying ground for 6 s.

**Nightmare** (380 hp, 3.2 x 3.8; flies; two bites, swoop, roar, portals in phase two). *A thing from a bad dream: it comes from where you are not
looking.* Now: bite in reach, swoop at 8 to 20 blocks, portals only in phase two and only when unseen.
- **Night terror**: the portal attack from phase one, rebuilt on the read: it enters a portal and comes out of a second one in the player's blind side
  (behind the facing, not behind the position), mid-lunge.
- **Hag ride**: from the air it drops onto the target's back, holds it down and bites twice; jump or hit the head to throw it.
- **Eclipse**: the wings close round the target (`nightmare_cocoon`: the wing membranes as a closing shell), Darkness inside, then a bite from the
  dark. Walk out before it closes.
- **Tail spike**: a target at its flank is skewered by the tail (`spike`), a short stagger.
- Phase two: two portals at once (a feint and the real exit), Eclipse leaves a fragment of portal that bites again.

**Basilisk** (320 hp, 3 x 3.5; bite cone, gaze petrify on a hiss). *Looking at it is the mistake.* Now: a hiss when a player looks, then paralysis; a
bite cone.
- **Gaze** kept, readable: the eyes (`eye_brow_l/r`) flare as a modelled glare (`basilisk_glare`, a lens of light on the head); turn away in time.
- **Coil**: the tail (5 segments) wraps a target in front and squeezes; struggle (move keys) or hit the head to slip out.
- **Strike**: from a coiled crouch the neck (3 segments) shoots out 8 blocks in a straight lunge bite; it leads the target by its dodge memory.
- **Shed**: below half health it sheds once, leaving its skin (`basilisk_shed`: its own model, pale and translucent) where it was; it slithers off
  unseen and strikes from the side.
- Stone: blocks under its gaze crust over (stone and cobble, restored after), so where it has looked is where it was.

### The small five

- **Stratoshark** (40 hp, flies in packs, sharknado): a pack brain. One baits in front while the rest dive from the blind side; blood (a hurt target)
  sends the pack into a short frenzy. The sharknado gets a modelled funnel (from Antarchy's `vortex`) that lifts what it catches.
- **Mantis** (50 hp, alpha packs, flight bursts): a stalker. It freezes while watched and moves when you look away; a feint (half a strike) before
  the real one; the raptorial arms catch and pull in.
- **Manticore** (60 hp, the Queen's summon): a tail volley of quills (`manticore_quill`, modelled, sticks in blocks) at range, a sting that staggers.
- **Springbug** (100 hp, ceiling ambush, pounce): ricochet leaps wall to wall before the pounce; from the ceiling it can haul a target up and drop it.
- **Spit Bug**: keeps its distance, lobs over cover; the spit becomes a modelled glob and a sticky puddle that slows.

### Assets (Blockbench, `tools/gen_antarchy_fx.py`)
`hercules_fracture`, Hercules gale wedge, `scorpion_burrow_collar`, `scorpion_venom_pool`, `nightmare_cocoon`, `basilisk_glare`, `basilisk_shed`,
the sharknado funnel, `manticore_quill`, the spit glob and puddle. Clips: Hercules `horn_lift`, `drop`; Scorpion `pin`, `tail_sweep`, `burrow`,
`emerge`; Nightmare `hag_ride`, `eclipse`, `tail_spike`; Basilisk `coil`, `strike`, `shed`; small clips per mob as their moves need.

### Nightmare: built (2026-11-11)

`NightmareBrain` beside the entity: Mind temperature 1.2 (1.6 in phase two), runs of 2 to 4 then it circles to the target's blind side and above.
Moves: bite and swoop (its own, now picked by the brain), Night terror (the portal from phase one; the exit leads the target by 1 s and its dodge
habit; phase two opens a decoy exit across the target), Hag ride (from above, or a leap from the target's level; held 2.3 s, bites at 0.75 and
1.55 s; three jumps or 6 % of its health throw it, then it takes 1.5x for 2 s), Eclipse (`nightmare_cocoon` closes round where the target will
be, 2.4 blocks; shut from 1 s, Darkness and Blindness inside, the membrane pushes back anyone at its edge, the head lunges through at 1.35 s;
shut on nothing, it is open 1.2 s), Tail spike (`tail_spike_l/_r`, it spins up to 150 degrees into the lash; hit along the tail's bones).
Close in with nothing that fits, it squares up to the target (it had stood beside players). Hits throw `antarchy_black_spark` (Cursed Fate's black
flash frames). In game (free fight, the player sidestepping): 12 picks in 40 s, all six moves. Not done: Eclipse leaving a biting portal fragment
in phase two.

### Basilisk: built (2026-11-11), stopped mid-test

`BasiliskBrain`: bite (its cone), Strike (`strike` clip, leads the target, poison, hangs open 1.1 s), Coil (`coil` clip, the tail ring pins a target
at its back or flank, three squeezes; 5 % of its health makes it let go), Shed (below half health once: `basilisk_shed` skin left behind, it goes
invisible and comes round the flank into a Strike), the gaze readable (`basilisk_glare` cone while the hiss charges; when it lands the ground under
the victim crusts to stone for 12 s, restored after, mobGriefing only). Gaze cooldown 600 -> 240, the first one 4 s into a fight. Watched: strike,
coil, shed, free fight (bite/strike/coil picked). Not yet watched: the glare (the dev shots stood the player just outside the 12-block gaze range;
moved to 10).

### The rest: built (2026-11-11)

Every one now has a brain beside its entity (`<Mob>Brain`: TargetRead + Mind, its own clips on a `brain_action` controller, `/groid antarchy move`
and `-Pautoshot=ant<mob>`). The Basilisk's gaze was finished first: the hiss starts when a player meets its eyes and it turns to stare back (it had
needed both facing at once, so it almost never fired); the glare cone and the stone crust were watched.

- **Emperor Scorpion** (`EmperorScorpionBrain`, watched): snap, sting, venom (from range when shot at, fleeing or climbing; leaves
  `scorpion_venom_pool`, poison and slow, 6 s), Claw pin (`pin`: the claw shuts, the tail stings the held target twice; 4 % of its health frees it),
  Tail sweep (`tail_sweep_l/_r`, low: jump it), Burrow (`burrow`/`emerge`, invisible and untouchable under a travelling `scorpion_burrow_collar`,
  up under where the target is going), harden riposte (hit its shell and a claw snaps back).
- **Hercules Beetle** (`HerculesBeetleBrain`, not yet watched): bite, charge, Horn lift (`horn_lift`: scoop, lift, flick it back over itself),
  Wingcase gale (`gale` + `hercules_gale`: a cone of wind, 18 blocks, that shoves and turns arrows back), Drop (rises over the target and drops
  its body; `hercules_fracture` star of slabs, then it is open 1.5 s). Tamed beetles keep no brain.
- **Stratoshark** (`StratosharkBrain`, watched with a pack of four): roles by age: the bait holds in front and throws its halo
  (`stratoshark_halo`, out and back, cuts both ways; `halo_throw`/`halo_catch` hide the halo on its head meanwhile), flankers dive from the blind
  side; Snap, Breach (`breach`, from 5+ above, a barrel-roll dive), Feeding spiral (three or more: a tightening helix and one bite together; hit
  one out of it), blood frenzy (cooldowns double speed). The sharknado now has a body: `stratoshark_funnel` stands under the orbit and lifts
  what it catches.
- **Mantis** (`MantisBrain`, watched): it holds still while watched and darts in while not; strike, Feint (`feint`, the strike follows),
  Catch (`catch`: arms out 8 blocks, the target hauled in), Display (`display` + `mantis_bloom`: an orchid of eyespotted petals; looking at it
  dazes).
- **Manticore** (`ManticoreBrain`): bite, sting, Quill volley (`volley` + `manticore_quill`, two fans of five, they stick in blocks), Pounce
  (`pounce`). It takes wing only to cover ground (past 12 blocks).
- **Springbug** (`SpringbugBrain`): its swing, pounce and ceiling drop stay; Ricochet (two hops to alternate sides, the pounce from the third),
  Stomp (`stomp`, jump it), Haul (`haul`: from the ceiling it lifts the target up and drops it; 8 % of its health makes it let go).
- **Spit Bug** (`SpitBugBrain`): spit (a modelled `spit_glob` in flight and a `spit_puddle` where it lies; the flat dragon-fireball sprite is
  gone, for the Emperor's venom too), Lob (behind cover, high over it at where it last saw the target), Spray (three small gobs and a hop back),
  keeps seven to eleven blocks off.

Dev shots in game (2026-11-11), free fight picks in 40 s: Emperor Scorpion 12 (all six but the sweep), Stratoshark pack 21 (all five), Mantis 7.

## The Hunt for the small ten (0.325.0)

The nine small beasts and the Nightmare (Stratoshark, Basilisk, Nightmare, Manticore, Mantis, Hercules Beetle, Emperor Scorpion, Spit Bug, Springbug) take part
in the Hunt (`HUNT.md`) like the M3H and Unnamed Monster beasts: hit zones on their own bones that bleed and break, wounds drawn on their skins, stance and
reactions. The Kraken, King and Queen keep their own multipart boxes (not done).
- **Parts**: `BeastParts` layouts on each beast's own geo (head, neck, body, wings, arms or claws, legs, tail and tail tip; weak, normal or armoured as the
  body suggests). A part breaks on a full rupture meter, drops its part (`BeastLoot`), and `BeastBreaks` cuts what it can no longer do. A click on a zone
  is passed on to the beast (`BeastPart.interact`: the Hercules Beetle is still ridden and tamed).
- **Wounds**: `HuntWounds` render layer added to each renderer; `Hunt.enable` in `HuntBeasts` (no theme, tempo 1.0).
- **Reactions**: `HuntActor` (an interface on the entity) plays the Hunt's one-shots on a `hunt_action` controller registered last, so a flinch beats the
  brain's move. `tools/antarchy_hunt_anims.py` writes `g_flinch_front/left/right/rear`, `g_head_toss`, `g_break_reel`, `g_stagger`, `g_knockdown` (held),
  `g_get_up`, `g_enrage_roar`, `g_last_stand` from each beast's bones; the Hercules Beetle's `knocked_down`, `get_up`, `cry`, the Nightmare's `roar` and the
  Scorpion's `agro` stand in where they exist. While the Hunt holds a beast its `Mind` picks nothing (`Mind.act`). They stand and fight: no flight to a
  den, no sleep (`Hunt.fight`).
- **Not done**: Kraken, King, Queen; the zones are posed from the idle or walk clip (not the brain's own action), so a part is a little off during a move;
  the lying poses are small (no ground check in Blockbench yet); `BeastBreaks` cuts apply to `BeastKit` moves only, not these brains' damage.
- **Stratoshark wings** (`tools/stratoshark_fix.py`): the originals' right-hand wings played the left wings' angles (swim and attack: the right wings beat the
  wrong way and hung under the body; idle: one back wing unmirrored), the swim drifted on a 4 s loop with the body pitching to 40 degrees, and the wings
  beat once every 4 s. Now: idle a hover (1.6 s beat), swim a flight beat (0.8 s, quick downstroke swept forward, outer segment trailing, back pair a beat
  behind, tail wave, head steady), attack with mirrored, shaped wings, and the idle jaw no longer gapes. Seen in Blockbench and in game.

## Hurt animations by hand (the small nine, 2026-11-20)

`tools/antarchy_hunt_anims.py` wrote one generic reaction set (body, neck, head, jaw, tail) for all ten: no legs, wings, arms or claws took part, and the
knockdown barely lowered the body. `tools/antarchy_hurt.py` now holds a hand-made set per beast (`CRAFTED`); `antarchy_hunt_anims.py` applies it last, so
`python tools/antarchy_hunt_anims.py <mob>` rebuilds generic + crafted. Eight beasts have one: Hercules Beetle, Emperor Scorpion, Nightmare, Basilisk,
Manticore, Mantis, Springbug, Spit Bug (the Stratoshark's wings were fixed earlier, `stratoshark_fix.py`, and it keeps the generic set). Each writes
`g_flinch_front/left/right/rear`, `g_head_toss`, `g_break_reel`, `g_stagger`, `g_knockdown` (held) and `g_get_up` (starts on the fall's last pose, rocks,
rises); `g_enrage_roar`/`g_last_stand` stay the generic roar, or the beast's own (Beetle `cry`, Nightmare `roar`, Scorpion `agro`). The Beetle's own
`knocked_down`/`get_up` stand in for its knockdown and get-up, as before.

What each uses, because the body asks for it (read the code before copying):
- **Hercules Beetle**: front legs lift and stamp, the wingcases pop open and clap shut, the horn dips and hooks up; the break reel rears with the front legs
  scrabbling out of step, the last stand hammers the ground with them.
- **Emperor Scorpion**: claws slam shut to guard, tail whips over the head or sideways, front legs claw the air in the break reel, legs shuffle in the stagger,
  the knockdown fans the legs and rolls onto a flank.
- **Nightmare**: the wings snap wide (front), shield (near side) or slam back (rear); the break reel shrieks with both fully open and then crumples them; the
  fall is nose-down with the wings drooping. Wing `flap` is `z` (negative droops).
- **Basilisk**: the neck recoils in an S, the tail coil tightens (front) or whips loose (rear), the break reel rears with the tail thrashing out of its coil.
- **Manticore**: its wings are SPREAD at the bind (the idle is a display pose): flap = `z` (+ up, - droop), sweep = `y`. The tail lashes and the sting flicks.
- **Mantis**: raptorial arms thrown up and apart to ward off (front), across the near side, snapping forward (rear); wings buzz open; antennae whip.
- **Springbug**: coils as if to spring (knees fold), hops forward when hit from behind, rears and rakes in the break reel, knockdown rolls it onto its back.
- **Spit Bug**: a bloated sac, so the body squashes and wobbles back (bone scale), the jaw gapes; the knockdown is a belly flop (flat and wide).

Checked in Blockbench only (contact sheets, side and front three-quarter views); the lying poses are NOT yet ground-checked (see "Not done" above): the
knockdowns roll the body onto a flank with a modest drop, measure before trusting them. Pitfalls found here: an unkeyed bone shows its bind pose in a
Blockbench render (the wings of the Beetle show as streaks, the Mantis wings splay) but in game it keeps whatever the idle/walk controller gives it, so judge
poses by the keyed bones; probe an unfamiliar bone (a ±30 test clip on a copy of the animation file, `ANIM=<file>`) before writing a pose.

### King and Queen: reactions (2026-11-20)

Their flinches, King stagger/knockdown/get-up and Queen air stagger were already hand-authored with `beastanim` (`gen_king_anims.py`, `gen_queen_anims.py`), so
they stay. Added: `flinch_rear` (struck from behind: lurch forward, heads flung up, wings snap, tail whips) and `flinch_heavy` (one blow of 8 percent of max
health or more: the King rears with three heads roaring and crashes down, the Queen is flung and rolled onto a wing and catches the air). `KingKit.flinch` and
`QueenKit.hurt` pick them by bearing and size; both are in the entities' `PLAYED` lists. In Blockbench and in game (a 20 and a 400 damage hit, 0 exceptions;
the clip choice itself was not logged). Still not done: Hunt parts and wounds for the two (they keep their multipart boxes).

### King and Queen: wounds (2026-11-20, 0.333.0)

`RoyalWounds` (beside `RoyalBossEntity`) gives the two the Hunt's idea without its engine (their multipart boxes and brains stay): `anthology$hurtMultipartPart`
is overridden to count each blow's real health loss to the box it landed on (body, left/centre/right head, left/right wing). Pools are shares of max health
(heads 6-7%, wings 7%, body 30% and never breaks); a box is fresh, hurt (25%), wounded (60%) or broken; a part left alone for 6 s mends 0.1% of its pool a tick.
- **Broken head**: its attack lane is locked for 40 s (`RoyalAttackScheduler.lock`), its running attack cancelled.
- **Broken wing**: a flier is grounded and cannot take off again (`setRoyalFlying` refuses) and is 35% slower, for 40 s.
- Either: a blast of ichor (gold for the King, violet for the Queen), a heavy flinch (`flinch_heavy`) and a 2.5 s opening (`groid$expose`: 1.5x damage). A broken part mends after 40 s but comes back wounded (35%). Saved in NBT.
- Blood is server particles (no wound texture: `HuntWounds` needs `BeastParts` zones, which the royals do not have). Dev: `/groid antarchy wounds` prints the
  boxes, `/groid antarchy wound <part> <health>` lands a blow on one.
Tested in game (broken wing and head on both, 0 exceptions); not seen: the grounding of a flying King in a fight, the locked head against a live target.
Not done: wound textures, per-part loot, a Hunt stance meter for the royals.

### King and Queen: lag, standing still, wings, messages (0.337.0)

Reported: the King lags the server, stands still, never flaps, and the royals print messages. Found and fixed:
- **Lag**: their box is 28 x 15 blocks, so every `Entity.move` scanned thousands of blocks (jstack: all in `collideBoundingBox` / `checkInsideBlocks`); the
  server ran up to 15 s behind. `RoyalBossEntity.move` is now collisionless with a ground snap (`groundYBelow`); they already smash what they are inside.
  Now 0 "can't keep up" in a 90 s fight.
- **Standing still (King)**: his ground approach held him 18 to 23 blocks off and then stopped, so he only acted when a move's cooldown fired. He now
  closes to 8 blocks (13 under a Come No Closer decree) and keeps circling at a walk (`tickKingApproach`).
- **Standing still (both, in the air)**: at their standoff `steerTowardTarget` stopped; they now orbit the target slowly and bob (direction flips every 10 s).
- **Pinned by her own moves (Queen)**: steering only ran when no move held her body and her casts chain back to back, so she hung in place; her aerial casts also
  keyed the wings, which stopped the beat dead in every attack. `driftWhileHeld` now keeps her drifting round the target while a move holds her, and the
  casts (`twelve_hours_cast`, `rewind_mark`, `blink_out`, `blink_strike`, `hour_falls_cast`) no longer key the wings, so the flap carries on underneath.
  Measured in game: moving 26 of 29 seconds, attacks included.
- **Pinned by his own moves (King)**: any move on the body lane planted him, and at range his casts chain; now a cast from beyond 16 blocks keeps him walking in
  (0.9 speed) and only a close blow plants him. Compiled, not re-measured (the display was lost before the re-run).
- **Wings**: `walk_heavy`, `run` and `idle_combat` kept the wings folded and twitching; they now open and beat with the stride (`gen_king_anims.py`). The
  Queen's flying clips already flap when she is aggressive.
- **Messages**: every action-bar line and title the King sent (decree countdown, obeyed, violated, "takes your shot", boundary warning, phase titles) is
  gone; the sounds stay. Nothing was ever sent to the chat itself.
