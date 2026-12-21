# Directing with the Cinematic Engine

How to make a scene that is not stiff, bland or boring, and how the engine's simulator (`com.groid.cine.sim`, see
`docs/SIMULATOR.md`) checks it. Every rule here is either checked by the critic (marked **[checked]**, with its rule id) or is advice the
critic cannot see (marked **[craft]**). The numbers are where the critic draws its lines; a scene may break any of them on purpose by
saying so (`Take.tags`: `"break:<rule id>"`).

Sources are at the end. Where they disagree, the choice made here is the one that suits short, comic, game-engine scenes.

## 1. What a shot is for

A shot shows one thing: a feeling, a fact, or a reaction. Walter Murch ranks what a cut must serve: emotion (51%), story (23%),
rhythm (10%), eye trace (7%), the 2D plane of the screen (5%), 3D space (4%). If something has to give, give from the bottom of that
list. In practice:

- **[craft]** Decide what the audience must feel at each beat before deciding where the camera goes. The camera follows the feeling.
- **[craft]** Size follows importance (Hitchcock): the more something matters at this moment, the bigger it is in the frame.
- **[checked: `edit.reaction`]** A beat that lands (a punchline, a shock, a reveal) is followed by the reaction to it. Hold on the
  reaction 0.6-2.5 s; do not cut away from a punchline inside 0.4 s.

## 2. Shot sizes

The critic measures size as the subject's on-screen height as a fraction of the frame's height (its feet to the top of its head; a
face-only subject, chin to crown).

| Size | Subject fills | Use |
|---|---|---|
| `ESTABLISHING` | < 0.12 | where we are; the first shot of a place |
| `WIDE` | 0.12-0.45 | the whole action, who is where; physical comedy |
| `FULL` | 0.45-0.9 | the whole body, head to toe |
| `MEDIUM` | 0.9-1.8 (waist up) | conversation, gesture |
| `CLOSE` | 1.8-3.5 (head and shoulders) | emotion, a line that matters |
| `EXTREME` | > 3.5 (eyes, mouth) | the peak of a moment; rare |
| `INSERT` | an object fills the frame | a detail the story needs (a ticket, a photo) |

(Fractions over 1 mean the body is taller than the frame: a medium shot of someone 2 blocks tall frames about one block of them.)

- **[checked: `size.intent`]** A take that says it is `CLOSE` must measure close.
- **[checked: `edit.size_jump`]** Cutting between two shots of the same subject, change size by at least one step, or the angle by at
  least 30 degrees (the 30-degree rule; under both it is a jump cut). **[checked: `cut.jump`]**
- **[checked: `edit.variety`]** No three cuts in a row at the same size; a scene longer than 20 s uses at least three sizes.
- **[craft]** Intensify: through a scene's rising tension, step sizes closer (wide, medium, close); release with a wide.

## 3. Composition

Every frame point below is in screen units: x from -1 (left edge) to 1 (right edge), y from -1 (bottom) to 1 (top).

- **Headroom [checked: `comp.headroom`]**: on a face-visible shot the eyes sit near the upper third line (y = +0.33). Eyes above
  y = +0.56 (less than 22% of the frame above them) is too little headroom; eyes below y = +0.05 (the face dead centre or lower) is dead
  space over the head, on anything closer than `WIDE`. Extreme close-ups may crop the top of the head; the eyes still rule.
- **Look room [checked: `comp.lookroom`]**: a subject seen side-on (more than 25 degrees off the lens) sits on the side away from where
  it looks or moves: more space in front of it than behind. A profile with its nose within 0.25 of the frame's edge it faces fails.
- **Thirds and the centre [checked: `comp.centre`]**: a dead-centre subject (|x| < 0.08) is a choice (a frontal hero shot, a
  symmetrical tableau, a face straight to camera). More than 40% of a scene's shots framed dead centre reads as flat.
- **Edge tension [checked: `comp.edge`]**: a required subject's eyes never within 0.08 of a frame edge (safe area: the screen's outer
  5% is not to be trusted).
- **Two-shots [checked: `comp.balance`]**: with two subjects, both on screen, on opposite sides of centre, and neither more than 2.5
  times the other's size unless one is meant to dominate (`tags: "dominant"`).
- **Horizon [checked: `cam.roll`]**: rolled more than 3 degrees is a Dutch angle; allowed only where tagged `"dutch"` (unease).
- **Depth [craft]**: put something in the foreground (a candle, a hat, a shoulder), the action in the middle ground and the setting
  behind. Triangle blocking: three figures at the corners of a triangle with the most important at the apex.
- **Occlusion [checked: `sight.primary`, `sight.others`]**: the take's first subject is never hidden for over 0.3 s; the others are seen
  60% of the take.

## 4. Angle

The critic measures the vertical angle from the lens to the subject's eyes: above them looking down is high, below looking up is low.

| Angle | Pitch to the eyes | Reads as |
|---|---|---|
| overhead | > 55 down | god's eye: pattern, helplessness |
| high | 12-55 down | small, judged, vulnerable |
| eye | within 12 | neutral, equal |
| low | 12-45 up | powerful, heroic, threatening |
| worm | > 45 up | monumental, comic grandeur |

- **[checked: `edit.angles`]** A scene over 20 s uses at least two angle classes; more than 70% of its shots at eye level reads flat.
- **[craft]** Low for power and the showman's entrance; high for those overwhelmed; eye level to make us equal with someone.
- **[craft]** Lens: a wide field of view (60+) close to a face distorts it (comic, grotesque); a narrow one (30-40) flattens and
  isolates (tender, intimate). The engine's default 50 is neutral.

## 5. The line and screen direction

- **The 180-degree line [checked: `cont.line`]**: between two subjects facing each other, the camera stays on one side of the line
  through them across a cut. Crossing it swaps who is left and who is right. Cross it only with a moving camera (the audience sees it
  happen) or a neutral shot on the line between.
- **Screen direction [checked: `cont.direction`]**: a subject moving or facing left keeps moving or facing left across a cut.
- **Eyeline match [checked: `cont.eyeline`]**: in a shot/reverse-shot, the one on the left looks right and the one on the right looks left.
- **Motion within a shot [checked: `cam.speed`, `cam.turn`, `cam.jerk`]**: the eye moves under 0.7 blocks a tick and turns under 8 degrees
  a tick; its acceleration changes smoothly (no sudden start or stop: ease every move in and out). A still camera is a choice; the
  critic notes a scene where more than half the shots are locked off (`edit.static`).
- **Cutting on action [craft]**: cut in the middle of a movement (a turn, a fall, a sit), and let the movement finish in the next shot.
  It hides the cut.

## 6. Pacing

- **Shot length [checked: `edit.length`]**: by size, the shortest a shot may run: `INSERT` 0.6 s, `EXTREME` 1 s, `CLOSE` 1.2 s,
  `MEDIUM` 1.5 s, `FULL`/`WIDE` 2 s, `ESTABLISHING` 3 s. The longest before the critic warns: 12 s unless it moves (a long take that
  travels can run 30 s).
- **Average shot length [checked: `edit.asl`, report]**: modern films run 3-6 s on average; action 2-3 s; dialogue 4-8 s. A comic
  scene here aims at 3-5 s. The report gives the mean, the median and the spread (the coefficient of variation).
- **Rhythm [checked: `edit.rhythm`]**: shots of near-identical length in a row (four within 15% of each other) is a metronome; vary
  them. Speed up toward a climax (shots shorten), slow down after it (a held shot to breathe).
- **Lines [checked: `edit.line_cut`]**: no cut inside a spoken line, except to the listener's reaction on a line marked `"reaction cut"`.
  The speaker is on screen as the line starts, face visible (turned under 100 degrees from the lens) for most of it **[checked:
  `act.speaker`]**.
- **Establishing [checked: `edit.establish`]**: the first shot of a scene, or of a new place, is `WIDE` or `ESTABLISHING` (or the scene
  opens on an `INSERT` that is then pulled back from).

## 7. Comedy

- **[craft]** Physical comedy plays wide and lets action and reaction share a frame (Jackie Chan; Edgar Wright): don't cut a pratfall
  into pieces.
- **[craft]** Things enter and leave the frame in funny ways; a sound effect timed exactly to the frame sells the gag.
- **[craft]** Rule of three: set up, repeat, break.
- **[checked: `edit.reaction`]** The pause: before the punchline, a beat (0.3-0.8 s of nothing); after it, the reaction held.
- **[craft]** The straight face: the more absurd the moment, the more seriously the camera treats it (a real dolly-in on a potato).

## 8. Acting (the actors, not the camera)

From the twelve principles of animation (Thomas and Johnston): anticipation, follow-through and overlapping action, secondary action,
timing, staging, arcs, exaggeration, appeal.

- **[checked: `act.statue`]** Nobody on screen holds perfectly still for over 2 s: something breathes, sways, blinks, glances
  (`perform/Life`, `perform/Gaze`).
- **[checked: `act.attention`]** Listeners look at the speaker; a crowd looks at what matters, the nearest first (`Gaze` ripples).
- **[craft]** Anticipation: before every big action, the small opposite one (a crouch before a leap, a breath before a shout).
- **[craft]** Follow-through: parts keep going after the body stops (hair, a sombrero, wings); settle with an overshoot.
- **[craft]** Staging: one clear silhouette per beat; the important action is not hidden behind someone else's.
- **[craft]** Never key a body in lockstep (the "flat and stiff" look, 2026-12-21): two arms keyed on the same frames and mirrored, every
  bone landing on a pose in the same frame, a stop dead on every key. Lead with the torso, let the arms and the head follow, the hair
  and the hat after them. An offline pass can add it to keyed clips (Papon's `tools/acting.py`: springs per bone chasing the keys,
  kicked by the parent's acceleration, the weaker arm trailing two ticks, wind-ups before fast big moves, holds that drift).
- **[craft]** Derive what moving makes, never key it (NarrativeCraft's recorded actors read alive because the game derives it from real
  motion): `perform/Motion` gives an actor on a path its lean into a start, the rock back and settle at a stop, the bank into a turn and
  the body trailing the face round it; `perform/Talk` moves a speaker's head and chest with the words (a still head with a moving mouth
  is a puppet), with a nod on the stressed beats. Both are additive, like `Life`.
- **[craft]** Chains for anything that hangs (`perform/Chain`, after BBS2's physics chains): a tail, a cape, a braid springs after its
  base, stiffer at the root and looser at the tip (0.4 of it; damping ~0.55), with a gust and a flutter of wind. A flat stiffness reads stiff.
- **[craft]** Hands and feet that meet something reach it with `perform/Ik` (two bones, a pole, BBS2's soft reach: a limb slows into
  straight instead of snapping), faded in and out with an `Envelope`. Moves with weight: `Ease.ELASTIC`, `BOUNCE`, and `Ease.shifted`
  (BBS2's motion shift: the same move timed later or earlier, a wind-up or a long settle).
- **[craft]** Springs, not lags, for anything with weight (`perform/Spring`: pure, the same at every time, scrub-safe): a lag never
  overshoots, and a stop that does not run a little past reads as mechanical.

## 9. Camera moves and what they mean

| Move | Engine call | Meaning |
|---|---|---|
| push in | `Cam.push`, `Cam.dolly` toward | realisation, intimacy, rising tension |
| pull out | `Cam.dolly` away | isolation, reveal of context, release |
| crane up | `Cam.crane` | ending, grandeur, leaving the scene |
| orbit | `Cam.orbit`, a `Frame` with a moving `.angle` | a moment held and admired |
| follow | `Cam.follow` | travel with someone, a beat late (operated, not mechanical) |
| bank | `Cam.bank` | speed, a turn |
| punch | `Cam.punch` | a hit, a laugh line |
| float | `Cam.drift` | life; the camera never looks dead |
| handheld | `Cam.handheld` | panic, chaos; sparingly |
| dolly zoom | `Cam.dollyZoom` | the world lurching: shock |
| operated | `Cam.settle` | a follow with weight: soft start, a stop that runs past and settles (springs, not `follow`'s lag) |
| curved track | `Cam.arc` | a move round the subject, not through the middle of the room |
| look room | `Cam.lead` | a moving subject gets space ahead of it in the frame |
| jolt | `Cam.shake` | an impact: noise (two octaves), dying away, the aim thrown more than the eye; never a sine |
| ease a modifier in/out | `Cam.blend` + `perform/Envelope` | any modifier or second shot laid on by a weight, so nothing switches on |
| re-timed move | `Cam.remap` (a `Warp`'s clock) | a move ramped into slow motion, held or reversed without rewriting it |
| look where it goes | `Cam.forward` | a tracking or crane move aimed along its own travel |
| mounted | `Cam.tracker` | a camera fixed in an actor's frame: a hand-cam, a car mount, a face held through a fall |
| even speed | `CamPath.uniform(ease)` | a keyed path travelled at one eased speed end to end: no lurch where keys are unevenly spaced |
| grade | `client/Grade` (vignette, wash) + `Envelope` | a shot's mood: cold closing in, a warm memory |

**[craft]** Every move has a reason (a feeling or a reveal), starts and ends eased, and lands on a composed frame. A locked-off camera with only `drift` on it reads as a security camera: an
operated shot travels a few degrees round its subject and in a little over the take, centred on the take's middle so the composed
frame is still there when the critic measures it.


## Sources

- Walter Murch, *In the Blink of an Eye* (the rule of six), via [StudioBinder](https://www.studiobinder.com/blog/walter-murch-rule-of-six/) and
  [No Film School](https://nofilmschool.com/2016/11/6-rules-good-cutting-according-oscar-winning-editor-walter-murch).
- The 180-degree rule: [Wikipedia](https://en.wikipedia.org/wiki/180-degree_rule), [Frame.io](https://blog.frame.io/2016/08/01/180-degree-rule-and-when-to-break-it/),
  [MasterClass](https://www.masterclass.com/articles/understanding-the-180-degree-rule-in-cinematography) (eyeline match).
- The 30-degree rule and jump cuts: [Wikipedia](https://en.wikipedia.org/wiki/30-degree_rule).
- Headroom and lead room: [Headroom](https://en.wikipedia.org/wiki/Headroom_(photographic_framing)), [Lead room](https://en.wikipedia.org/wiki/Lead_room).
- Screen direction and cutting on action: [Videomaker](https://www.videomaker.com/article/12986-screen-direction).
- Camera moves and angles: [StudioBinder, push-in](https://www.studiobinder.com/camera-shots/camera-movements/push-in-shot/),
  [Panavision](https://www.panavision.com/highlights/highlights-detail/5-ways-one-camera-move-can-be-used-to-different-effect),
  [MasterClass, low angle](https://www.masterclass.com/articles/low-angle-shot-explained).
- Shot length and pacing: [Cinemetrics](https://cinemetrics.uchicago.edu/), [Wikipedia, shot](https://en.wikipedia.org/wiki/Shot_(filmmaking)).
- Comedy: [Every Frame a Painting, "How to Do Visual Comedy" (Edgar Wright)](https://www.premiumbeat.com/blog/8-comedy-techniques-edgar-wright-does-right),
  [PremiumBeat, editing comedy](https://www.premiumbeat.com/blog/how-to-edit-comedy-scenes-for-maximum-laughs), [comic timing](https://en.wikipedia.org/wiki/Comic_timing).
- Blocking and depth staging: [StudioBinder](https://www.studiobinder.com/blog/blocking-and-staging/).
- Animation: [the twelve principles](https://en.wikipedia.org/wiki/Twelve_basic_principles_of_animation).
- Tools studied for 1.6 (ideas only, both MIT): [BBS2](https://github.com/mchorse/bbs2) (keyframe interpolations and Bezier handles,
  camera modifiers on layers with envelopes, deterministic drag, physics chains stiffer at the root, soft IK) and
  [NarrativeCraft](https://modrinth.com/project/narrativecraft) (recorded actors, secondary motion from real movement, a speaker's
  head moving with the line, trauma shake with exponential decay, eased letterbox).
- Game cinematography: [Cine-AI (Evin, Hämäläinen, Guckelsberger, CHI PLAY 2022)](https://arxiv.org/abs/2208.05701): shot markers
  with drama and pace values, techniques in four layers (placement, lens, tracking, effects), placements checked for collisions and
  visibility; [GDC, Ubisoft camera theory](https://www.gamedeveloper.com/game-platforms/gdc-ubisoft-s-adam-thiery-talks-camera-theory).
- Camera placement: Lino and Christie, [the toric space](https://sites.google.com/site/christophelino/research/toric-space) (two-subject
  framing); Ronfard et al., [the Prose Storyboard Language](https://arxiv.org/abs/1508.07593) (a shot as a sentence: composition + events);
  Wu and Christie, [film editing patterns](https://hal.archives-ouvertes.fr/hal-01950718) (intensify, same-size, crossline).
