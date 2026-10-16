# Paladin cinematics: how the pieces work

Source: `com.groid.cinematics.legendary.paladin` (optional Legendary Monsters compat). Four scenes: **the Cursed Oath**
(`paladin_wake`, the sleeper approached), its short stinger (`paladin_wake_short`, a Paladin joining the world awake), **Orion**
(`paladin_phase2`, his second phase) and **Released** (`paladin_death`, his death). Beats: `PaladinBeats` — ticks laid out from the
voice bank (`len()` reads `VoiceBank.ticks` with per-line fallbacks), the same numbers on the server and every client. Config:
`legendary_monsters.paladin`. Commands: `/groid boss paladin wake|short|phase|death|quiet on|off`.

## How a scene holds him (`PaladinDirector`)
Every way in is *an entity joining the world*: the join hook holds him at once (his first aiStep would otherwise start the mod's own
wakening) and plays the Cursed Oath if he sleeps (`is_Sleep`) or the stinger if he is awake; the level-tick poll catches the approach
to a sleeper nobody was near, the mod's own phase mark (`getIsSecondPhase()`), and his death (`deathTime <= 3`). Holding is NoAI +
invulnerable + position and rotation pinned each tick, turned to the nearest player; the flags live in his persistent data
(`GroidCineHeld/Woken/Phase/Dead`), and a hold left by a stopped server is released when he loads. Death is the same hold on the
mod's own death clock: `deathTime` is pinned at `Death.HOLD` (99; the mod removes him at 100) and let go at the end of the scene, in
the dark after the fade, so his removal is never seen.

## Posing the boss (`PaladinPoseModel`, `PaladinCineRenderer`, `PaladinStage.Acting`)
The mod's clips are Java `AnimationDefinition`s and cannot be edited, so the Hadean pattern is used, not the Obliterator's: the model
is cleared and our own performance is laid on it. `PaladinStage.pose` finds the acting script (the scene's own, or an echo — below),
clears the model and calls `act(...)`, which plays the mod's own clips *through* our model (`m.clip(PPAnims.sleep/Awake/death,
PossessedPaladinAnimations3.secondPhase, seconds, weight)`) with procedural touches on top (`slump`, `breathe`, `lookUp`, `armsOpen`,
`wings`, `strain`, `level`, `rot`). The renderer swap happens in `LegendaryCompat` (after the mod's own setup), and while a scene runs
`PaladinStage.light(e)` gives the subject the scene's light per tick (`PaladinCineRenderer` packs it over the mod's own light value):
the crypt's lamps guttering out, the cold of the clerk's light, his own soul lighting him at the end.

**Echo** (`PaladinStage.echo(actor, m -> ...)` + `endEcho()`): a client-only actor (`Ghost.actor`) is drawn through the *same* sink,
so anything may be posed like him — his own soul in the death scene, in the mod's `paladin_of_justice` skin (the mod's renderer draws
it for a custom name of that string).

## The curse's look (`PaladinFx`)
All effects go through `PaladinFx` (`line/at/flat` are the only sound paths — never `CineSound` directly; `line` plays the voice bank
and the subtitle bar together). The ledger is blue-black ink: `sigil` (the seal that stamps his breastplate, two counter-turning
rings), `stroke` (a line of ink drawn through the air — the lamps going out, the ink ribbons torn off him at the morph), `lamp` (the
crypt's soul-lamps, drawn as film elements with `Draw.tube` pillars under them, so the world needs no lamp blocks), `fog`/`ramp`
(the curse's blue flood), `soulColumn`/`soulEmbers`/`dust`, `strikeOut`-style ledger work in the death HUD. Titles: POSSESSED PALADIN
 / The Cursed Oath, ORION, THE FRACTURED OMEN, RELEASED.

## Scene notes
- **Wake:** four lamps die one by one (ink stroke + extinguish) while the curse reads its entries (mod's own talk 1–3, verbatim); the
  seal stamps; Orion pushes one plea out against it; he rises in the mod's own awaken clip; the curse answers, the crypt floods blue
  and the title stands. A knight of his still kneels at his post beside the sleeper (G5: a `haunted_guard` ghost, silent, unmoved).
- **Stinger:** the mod's own awaken clip run short, the turn, the title. No lines.
- **Phase:** the seal stamps again, the curse claims the entry and Orion answers it piece by piece, then the mod's own second-phase
  clip — the wings out (his own wing layer, posed through our model), ink ribbons drawn off him into the crypt, the cold ring on the
  floor — and his name back, standing over him.
- **Death:** the mod's own death animation at 1.5x with a head-start (he is prone as the scene opens), his death clock held. The head
  lifts (procedural on the clip's end pose), only Orion speaks (mod's own "I.. / ..Am Free.." verbatim, then the ✎ thanks and his two
  questions). His soul rises out of the wreck in his own true skin (`paladin_of_justice` echo, mod's awaken clip, arms open); four of
  his knights (`haunted_knight` ghosts, additive, tilted to a kneel) rise out of the dark round the wreck; the ledger stands in the
  air (HUD): the four knights' entries struck out in ink, and under them — a rule and NO ENTRY. The crypt's lamps flare back to life
  gold, the soul column rises, RELEASED, and the fade takes him before the mod removes him.

## Filming (dev)
`./gradlew runClient -Pautoshot=paladin…` — modes `paladin` (all three on one Paladin), `paladinwake`, `paladinshort`,
`paladinphase`, `paladindeath`. The crypt is built by fill commands in the `paladin_crypt` superflat (a sealed deepslate room at
6000/6000, floor block y4, standing y5, 31x31x12 inside — no light of its own; the scenes light it). The sleeper is a
`/summon legendary_monsters:posessed_paladin x y z {is_Sleep:1b}` (the join wakes him); the phase and the death are a quiet summon and
then the command, so the director's own triggers are not in the way. Screenshots land per scene tick (see `PaladinShots`).

## Voice
His voice is Brother Corhyn's (Elden Ring; the pack owner's pick), cloned with three treatments off the base `paladin` voice: the
curse (`paladin:c_`, lower and driven), Orion (`o_`, the base), and the freed man (`f_`, raw and clean). Lines and moods are in
`tools/gen_voice.py` (`LINES/VOICES/MOOD['paladin']`); generate them on Windows with the tools venv
(`tools/.cache/venv/Scripts/python tools/gen_voice.py paladin`) — the scenes run on `PaladinBeats` fallback ticks until then.
`tools/voice_clarity.py paladin` reports any line that ends weak or cut off.
