# Obliterator cinematics: how the pieces work

Source: `com.groid.cinematics.legendary.obliterator` (optional Legendary Monsters compat).

## Posing the boss (`ObliteratorPoseModel`, `ObliteratorCineRenderer`, `ObliteratorStage.Acting`)
The Obliterator's own animations are Java `AnimationDefinition`s and cannot be edited, so a scene *acts* on top of them: the renderer
is replaced (registered after the mod's, in `LegendaryCompat`) with one whose model is a `Performance.Sink`. A script that implements
`ObliteratorStage.Acting` gets `act(...)` as the boss is posed and lays a `perform/Performance` (timeline layers keyed in scene ticks)
on the model's bones. Poses are offsets from rest, in the Java conventions (degrees, model units). The Door script does this
(`ObliteratorWakeScript.perform()`): dormant slump, eye lights, shell tears open (the eight corner cubes), arms wide, one-hand dismissal,
sweep, spread, roar (its own clip owns the body), sovereign, point.

Design poses without the game: `tools/bb_pose.py poses.json out.png` (Blockbench MCP on :3000). Hound clips: `tools/bb_pursuer.py`.

## Sound mix (`ObliteratorFx.line/at/flat`)
Every effect in these scenes goes through `ObliteratorFx` and plays at 0.62 of its written volume, 0.26 while one of its lines is
speaking. Lines are played with `ObliteratorFx.line`, which also starts the ducking. Never call `CineSound` directly from these scripts.

## The sky eye (`ObliteratorFx.eye`)
Flame tongues round a heavy slanted lid, a fibred iris and a slit pupil. It searches (snapping saccades) and periodically locks on the
camera (iris slides to the lens, pupil narrows, fire flares, rays open). `lockOverride` forces the lock while it speaks.

## The Dragon's death (`ObliteratorFreedScript`)
The Obliterator has no body here (it is at its Station): only its eye. The scout comes out over the island above the horizon
(`meet`/`scoutEnd`, 4.2 -> 2.2 blocks over the player's eyes) so the lens never looks at the ground. The hound vision is: dormant
(`hound`), its face (`face`), eyes lit (`ignite`), it stands (`wake`), the order, its stance (`hunt`), the run (`RUN`), the leap
(`LEAP`), through the portal (`GONE`). `HEAD_KNEEL/HEAD_STAND/EYE_*` place its helm and eyes for the close-up and the eye flares.

## The Dragon's death, 0.68.0
- Its eye here is `ObliteratorSkyEye` (built like Helvar's `EyeFx`: lens, sclera, veins, iris, slit; Eye-of-Ender greens), huge in the sky. The Door keeps `ObliteratorFx.eye`.
- The speaker is `???` in this scene only (`cine.groidcinematics.obliterator.unknown`); the Door names it.
- After "I see all": sky eye + beam on you (`skyLook`), the lens's own view with the scan HUD (`pov`, `weak`, `lock`, `mark`; your body is shown via `showSelf`), then the vision. In the hall a likeness of you is shown to the hound (`quarry`).
- New lines `free_scan/weak/mark/quarry` (gen_voice accepts `obliterator a,b,c`). The scout model is drawn `SCOUT_LIFT` lower so the lens centres on the eye.
