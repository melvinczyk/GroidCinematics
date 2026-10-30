# Helvar endgame: Not Yet, the Echo, Entered

Built on branch `claude/helvar-boss` (merged). This is the handoff spec. Any session can pick it up from
here: read it, check the **Status** list, and carry on. Lore is in `lore/GROID_LORE_BIBLE.md` (Helvar §6.2, the scenes §II.5.1).

## The fight, start to end
1. **Ledger** (intro, unchanged).
2. **Fight, first life** (phase 0). `HelvarFight`: Muster the Kept (soul-fire rings, then his undead climb out), false life (less
   damage while his dead stand), the Tithe (deaths in his hall heal him).
3. **Not Yet** (`helvar_fall`, phase 1 → 2). He takes every soul in the hall and comes back stronger. *To redo: more intimidating.*
4. **Fight, second life** (phase 2 → BFB phase 3 revenge). War Banners added (a heavy ward while one stands; he is open for a few
   seconds when the last one falls).
5. **The Echo rises** (`helvar_death`, first death). *To redo, see below.* The same entity is never let die. Block Factory's `dead`
   state is held (`clampTimer`), then `HelvarDirector.echo()` revives him: full health, phase 2, gates spent, `GroidHelvarEcho` set,
   team `groid_helvar_echo`. The team is what clients draw him spectral by (`HelvarRenderer.echo`).
6. **Fight, the Echo** (phase 2 → 3 → dead). `HelvarFight` echo tier: bigger and faster waves, two banners from the start,
   tougher ward.
7. **Entered** (`helvar_final`, the Echo's death). *New, see below.* Only this scene lets BFB's death through (drops, advancements,
   removal; Entity Respawner re-forms him later, waiting, fresh: no echo flag, no team).

Dev: `/groid helvar fall | death | final | wait`. Film: `./gradlew runClient -Pautoshot=helvarfall | helvardeath | helvarfinal`

## 3. Not Yet, made intimidating (client `HelvarFallScript`; beats `HelvarBeats.Fall`; lines unchanged)
Keep the existing lines and timing ("Not yet.", "O souls... become my flames once more.", "I told you. Nothing that comes to me ever
leaves."). Add:
- The pull: the souls come from the whole hall in long streams (not a few drifts), the candles bending toward him, the hall
  darkening as they leave.
- The rise: low hero camera looking up at him. A deep impact and shake as he stands. A blue-white flash, and a soul-fire
  shockwave ring along the floor.
- "Nothing that comes to me ever leaves": a slow push-in on his visor, his eyes flaring, a soul crown burning bigger over him.

## 5. The Echo rises (client `HelvarDeathScript(false)`; beats `HelvarBeats.Death(false)`)
| beat | what happens |
|---|---|
| fall | his last fall, held. The candles go out one by one back to the door |
| felt | visor close-up. "So. This is what they felt." (existing) |
| teacher | wider, alone. "Master Azazel... you swore the door would hold." (existing) |
| sink | **his body sinks into the floor** and comes apart in souls going down. The camera stays above the floor |
| dark | black. Red cracks under where he was |
| rise | **Azazel: "Rise."** Spectral but **intelligible**. The old take sounded Leviathan-low: the −7 semitone double and the long wet void buried it. Re-treated in `treat_spectral` (cached take, `--build`, no new GPU take) |
| shake | the ground shakes, building. The cracks spread and glow |
| erupt | souls burst up out of the floor in streams |
| ball | they converge into a **huge ball** of soul-light over his spot, growing and swirling |
| burst | **explosion**: flash, shockwave, shake. **Helvar stands in it, spectral blue** (the body is invisible from sink to burst) |
| speak | Helvar: **"Nothing that comes to me ever leaves. Not even me."** (`helvar.e_rise`) |
| title | HELVAR / The Echo |
| release | `HelvarDirector.echo()`: he fights |

The camera must never go under the floor. Every shot keeps the camera ≥1.6 blocks above the anchor (the old rise shot sat at +0
and clipped).

## 7. Entered (client `HelvarDeathScript(true)`; beats `HelvarBeats.Death(true)`; scene `helvar_final`)
| beat | what happens |
|---|---|
| fall | the Echo drops to his knee (revenge_to_death, held). The candles gutter |
| rage | **"No... This was supposed to be MY kingdom!"** (`helvar.d_kingdom`). He throws his head up, red flash, shake |
| ledger | quiet, head down: **"I wrote every name in that book... and not one of them was ever mine."** (`helvar.d_ledger`) |
| crack | light cracks through his body |
| burst | **he explodes into souls that go everywhere** (radial burst, flash, shake). The body is gone |
| vision | white, then **the Overworld at dawn**: a vision staged in the arena, the same trick as the Paladin's gold memory. Bright fog, sky tint and a drawn ground hide the Nether. Ghost actors (`Ghost.actor`, textured, translucent): villagers walking home in a line; Charred Knights and Kept (legionary, archer) kneel, fall, and their souls rise to the sky in streams of light |
| back | back in the dark arena |
| azazel | **Azazel's face** (`netherman:azazel` ghost, textured, red, huge, translucent) fades in high above where Helvar died. **"What a fool."** (`azazel.h_fool`) then **"He held my gate... and called it his kingdom."** (`azazel.h_gate`). He fades out |
| title | HELVAR / Entered |
| release | BFB's death let through (drops), in the dark |

Without Nether Mansion (`netherman`) the face is skipped (`Ghost.actor` returns null). Without Legendary Monsters / GeckoLib the
missing ghost actors are skipped.

## Cutscene pass 2 (2026-10-15)
- **Intro:** the thrown sword shows again (`sword2` is moved but never scaled by Block Factory's clip; the sampler now draws such props at
  full size). The dead challenger's soul is torn up into a ledger opened over his body on "Entered." (`slain`, `slainEntries`).
- **Not Yet:** impact ring as he hits the floor; near-black silence with heartbeats; close-up as his eyes relight; soul streams off the
  candles into him; soul lightning; his seal; eight pillars and a shockwave on the rise.
- **The Echo rises:** a full blackout before "Rise."; Azazel's red eyes over the place; eight soul geysers streaming into a ball
  wreathed in lightning over his seal; a white burst (fire dome, rings, bolts), every candle relit; then a lurch into his face, eyes
  burning white, for "Not even me."
- **Entered:** the real Azazel (`AzazelActor`, the Chariot with his own clips; Nether Mansion only) unfurls out of a red pillar over the
  place, and speaks: "What a fool." / "He held my gate... and called it his kingdom." / *"I gave him the craft to hold the Nether. He
  thought it made him a king."* / then to you: *"And you... you opened my door."* / *"Come down to me. Kneel... or give it back."*
  (new lines in italics, voiced 2026-10-15, wording for the user to approve), and goes in red fire.
- **The Echo's body** is his own (Block Factory's rig, phase 2 skin), drawn see-through and blue by `HelvarRenderer` (`HelvarModel.soul`).
  The earlier custom soul body (`helvar_echo.geo.json`, `tools/gen_helvar_echo.py`) was dropped in dc58c7d and its files removed.
  `/groid helvar fight echo` or `-Pautoshot=helvarecho` to look at it.
- The fight's Soul Nova no longer says "Nothing that comes to me ever leaves" (his cutscene line).

## Set dressing: the pile of bones
He sits on Block Factory's `pile_of_bones` entity. It is small, so wide shots culled it (it was missing from his intro). Rule
(2026-10-24): in every scene whose key starts `helvar` it is always drawn (`engine:client/CineVisible`, registered in `BfbClient`, applied in
`engine:mixin/HideMobsMixin`) and protected from Entity Culling. A scene that hides the world's mobs (the opening) draws its own copy at the
real pile's spot (`OpeningThrone.findPile`).

## The fight (`HelvarFight` + `HelvarAttacks`, reworked 2026-10-14, branch `claude/helvar-voice-fight`)
The user's direction (2026-10-14): too much at once and too much warning text. Now **one move of ours at a time** (a rest of 7 / 6 / 5 s
after each where only Block Factory's own blows play), **no action-bar text** (the floor shows every attack before it lands; only his
voiced/subtitled lines speak), and **each life has its own kit and its own ward**. Breaking the ward always ends the same way: Block
Factory's own knockdown, and he is open (x1.3) for 8 s.

| life | ward (damage taken) | his moves | his blow, followed through |
|---|---|---|---|
| **Lord of the Nether** (phase 0) | Treacherous Candles burning: x0.4 | **Treacherous Candles** (first, and 30 s after they all go out): 3-5 candles 9-13 blocks out, each player chained to one ("Stay where I put you."): slowed, dragged back past 6 blocks. Three blows or a hand on the wick puts one out; all out and he falls. **Candlefall**, **Soul Pillars** | heavy blow: **fissure** |
| **Undead** (phase 2/3) | banner: x0.35; his dead standing: x0.7 | **War Banners** (whenever none stand; break the last and he falls), **Muster** (rings round him, "Rise."), **the Legion** (a rank of 5-9 rises across one player's path and charges), the **Soul Clerk** (now and then) | leap: **shockwave** |
| **The Echo** | each stolen soul circling him: -12% (max 5) | **Echoes of the Kept** (three Charred Knights tear up out of the floor round one player, already swinging, and uppercut together into the ring under them: be out of it), **Halo of Swords** (eight ghosts of his sword in a half-circle over his shoulders, loosed one by one at where you stood), **Judgement** (a ghost of his sword, larger than his own, falls point-down on a seal under you: the floor erupts and a ring rolls out, jump it), **"Hold still."** (blows worth 4% of his health in the 2.5 s wind-up break it: he falls and his souls scatter; otherwise 18% of each seen player's life, a soul each), **Grasp of the Kept** (a soul each), **Sink** (stands up behind a player in a small shockwave); under half health **Soul Nova** every 40 s (spends every soul: +25% each) | combo: **soul blades**; thrust: **lance** |

**FX** (2026-10-14, the user: "they look like normal particles"): no vanilla particles in his fight. Every effect is a `SoulFx` kind
(`SEAL`..`RISE`) drawn by `client/HelvarFxDraw` from the cutscenes' tools (`HadeanFx` flame/chain/pillar/shockwave/orb), the Underworld
Knight's own sprites in Block Factory (soul faces, swooping souls, his flame, impulse, rift, ring) and three textures of ours in
`textures/fx/`: `helvar_seal.png` (his sigil, a closed eye over a key, in rings of tally marks: every telegraph and his ward),
`crack.png` (the fissure), `soul_blade.png`. The **Treacherous Candles** are entities (`TreacherousCandle`), drawn with Jaden's Nether
Expansion's own block model (`NetherExpCandle`, as in the Enforcer's scene; a blue candle without it): three blows or a hand on the wick
put one out. Nothing in his hall is placed or broken.

**FX overhaul** (2026-10-29, the user: "the soul coming out of the ground is very bad", "the small soul things after explosions look bad"):
no drawn tubes or cylinders anywhere in the fight. Pillars, the fissure's eruptions and the meteors' impacts are **flame columns** of the
Underworld Knight's own flame sprites (crossed sheets in turning rings, `HelvarFxDraw.flameColumn`); blasts throw Block Factory's **soul
shockwave** dome and its shockwave ring art (`dome`, `SHOCK`, `SHOCK_L`); waves and the nova's edge are a **crest** of the soul shockwave's
bright foot standing round the ring. The soul blades, the Echo's phantom blades, the lance and Judgement are **his own sword**: cut out of
his model (`tools/gen_helvar_sword.py`, previewed in Blockbench, `geo/fx/helvar_sword.geo.json`, his texture) and drawn additively in
soul-light (`client/PhantomSword`). **His dead climb out of the floor** (`army/Rising`: the body starts sunk below and is lifted through it;
the Kept use their own `rise` animation) over a cracking star, a soul dome and flame round the rim (`SoulFx.RISE`); no soul faces fly out of
any blast (faces stay only on what shows a mechanic: his stolen souls, "Hold still."). Real particles ride on all of it
(`client/SoulFxParticles`): Block Factory's soul smoke, trail and impact smoke, Nether Expansion's soul embers and small soul flames, and
crumbs of the floor's own block (Block Factory's ground dust is the sandworm's orange sand: not used). Burning patches are tufts of his flame.
Fixed: the soul blades flew off the moment they were made while their hits waited out the hover (now they hang, then fly in step); the
lance's line shows 12 ticks before it strikes (was 8). Audit: `./gradlew runClient -Pautoshot=helvarfx` (every move, a watcher camera off to
the side, the test player untouchable; `run/screenshots/cine_helvarfx_*.png`).

Any life: the Tithe (deaths in his hall heal him), and a player who falls there rises as their **Kept** (`SoulClone`, drops nothing).
The 12 combat barks (`b_*`) are voiced.

Dev: `/groid helvar fight start|second|echo|half|open|souls|kept|candles|candlefall|pillars|banners|muster|legion|clerk|grab|grasp|sink|phantom|rings|echoes|halo|judgement|nova|shockwave|fissure|blades|lance|status`.
Film: `./gradlew runClient -Pautoshot=helvarfight` (stills `run/screenshots/cine_helvarfight_*.png`; the fight's state and the test player's
health in the log).

**Lines waiting on the user's wording** (subtitled only, lang `cine.groidcinematics.helvar.f_*`; voice them with `gen_voice.py` once approved):
| key | when | placeholder |
|---|---|---|
| `f_candles` | the candles bind | Stay where I put you. *(after his intro's "He will stay where I put him.")* |
| `f_banner` | banners raised | Raise my standard. |
| `f_kept` | a fallen player rises | Kept. *(the bible's own word, II.6.3)* |

## Voices (`tools/gen_voice.py`; cost first: one Modal container, L4, few takes)
- Helvar (clone): `e_rise`, `d_kingdom`, `d_ledger` (moods in `MOOD['helvar']`).
- Azazel (clone, spectral prefix `h_`): `h_fool`, `h_gate`. `h_rise` is re-treated, not re-taken.
- Run from `GroidWorld/` with the tools' venv:
  `tools/.cache/venv/Scripts/python tools/gen_voice.py helvar` (new lines only), the same for `azazel`, then `--build` after any
  treatment change.
- The scenes size their beats from `assets/groidcinematics/voice/<boss>.json` (`len()` / `VoiceBank.ticks` fallbacks until then).

## Status
- [x] Fight loop + Echo on the same entity (commits 7eacd2a, b9a4d63, a084e77)
- [x] This spec
- [x] Not Yet intensified (commit 2ead4c2: soul streams 8+26k from the whole hall, quickening heartbeat, low hero camera, double shockwave, soul crown + eye flare, hall darkening as its souls leave)
- [x] Echo rise rebuilt (commit 2ead4c2: sink → red cracks → Rise → shake → erupt → ball → burst → blue spectral + `x_rise`; every camera ≥1.6 above the anchor, `SceneCtx.at(f, r, u)` up-coords audited)
- [x] Azazel h_rise re-treated (intelligible: voice leads, pale octave + faint fourth over it, −12 low double only a shadow, shorter preverb; rebuilt from the cached take, no new GPU take)
- [x] New lines voiced (Modal takes 2026-10-14, built with `gen_voice.py <boss> <line> --build`: helvar `x_rise` take 2 / 113t, `x_kingdom` take 3 / 131t, `x_ledger` take 1 / 125t; azazel re-treated `h_rise` take 2 / 93t, `h_fool` take 0 / 100t, `h_gate` take 0 / 147t; all tails ~0, subtitles + sound events auto-added)
- [x] Entered built (commit 2ead4c2: rage + ledger, crack-through, 260-soul radial burst, dawn vision with villagers walking home + Charred/Kept falling with souls rising, Azazel's red face high above with `h_fool`/`h_gate`; BFB death let through on release; skips without `netherman`/Legendary Monsters/GeckoLib)
- [ ] Autoshots reviewed: helvarfall, helvardeath, helvarfinal
- [ ] `./gradlew build`, committed. Not merged or released until the user has seen it

## Pass 3 (2026-10-26, the owner's notes)
- **Timing, every scene:** after the engine split the voice banks were not found (the engine read them through its own module) and every line
  fell back to a default length: lines overlapped, subtitles did not match. Fixed in `VoiceBank` (reads the owning mod's jar).
- **Every Helvar line is padded** (`gen_voice.PAD_ALL`): spoken with " Hmm." after it and cut in the quiet before the pad, so no line stops
  inside its last word. All his lines re-taken; check endings by spectrogram.
- **He never stands upright** (he cannot: his stance is the low crouch, a hand to the floor). Not Yet no longer blends him into the upright
  `souls`/`risen` poses: he stays down while the souls pour in, then `helvar.getup` (keyed in `gen_helvar_anims.py` from his own
  `fake_death_cinematic` end and `idle1` start; reviewed in Blockbench) takes him off his hand into his crouch, and he holds `idle1`.
  Not Yet gained a swell (drone, harder shaking, tilting camera) and a held breath (everything cut but his heart) before he rises.
- **The Echo** wears Summoner Scrolls' `underworld_knight_summon` (+ its `_glow` as the emissive; his phase-2 skin without that mod), with
  spirit particles, from the burst of his rise on. A held breath before the burst. New moves: **Phantom Blades** (ghost swords drop on
  marks: a line through you or a ring closing on you) and **Spirit Rings** (his hand to the floor, three widening rings: jump them).
- **The Ledger** now has "There you are. I have been expecting you." / "Every candle you lit in my Sanctums... I felt it." / "Every one of my
  dead you cut down came home to me... and told me your name." (your name is written into the ledger as he says it).
- **Entered:** the dying army is spaced out and fades as its souls leave (the vanilla death roll piled them on their sides); the vision's
  backdrop clears the depth and draws a solid shell first (it was depth-tested by the hall's walls, which showed through). Before Azazel,
  a long dread: the floor glows red and pulses, shaking and heartbeats grow, a drone swells, two red eyes open high in the dark, a breath of
  silence, then he comes; his lines have room to ring out.
- **Azazel's voice in Helvar's scenes (`h_*`):** spectral, heavy echo and a 5 s reverb, but nothing before the words (the old reversed-echo
  swell delayed his delivery by seconds).

## Pass 4 (2026-10-26, the owner's notes)
- **Voices:** a Modal run had re-taken all 22 of Helvar's committed lines; they were put back (no committed take had a cut-off end). Only the
  two new lines were taken: `x_freed` (the Ledger, after the owner killed Orion and the Hadean Enforcer: "The Enforcer and the Paladin... are gone
  from my ledger.", their names burn into the page struck through) and `x_release` (Not Yet). Both padded, endings checked by spectrogram.
- **Not Yet:** centred on his body where it falls (his collapse carries his chest ~4.4 blocks forward of his anchor; his `hips` bone is not
  tracked, so the chest is used): the impact ring, the seal, the column and every shot follow it, and come back to his anchor as he gets up.
  New beats `release` / `spew` / `swell`: his ledger rises over him and opens, "Every soul I have ever taken... come back to me.", it bursts and
  180 souls pour out over the hall and wind back round him into his chest. The souls are **Yazz's Dungeons' spirits** (`ydtwo:textures/misc/soul.png`
  head, its cyan palette, a wriggling ribbon tail, as its Twisted Warden's escaping souls; `client/Spirits`), with its soul sounds.
  `helvar.getup` re-keyed: 3.2 s, a key every 0.1 s, staged per part (head/chest/left arm first, hips, legs, sword arm last), smootherstep, a settle.
- **Entered, the army:** the Nether is real land now (`client/NetherVision`: the game's block textures as solid ground through the
  `cineengine` `solid` render type: netherrack, soul sand, nylium, magma, lava pools, basalt and blackstone spires with glowstone, a ring of
  netherrack cliffs with lavafalls, a nether-brick fortress bridge); each soldier lets three Yazz spirits go when struck; marching, dying and
  Nether sounds under it.
- **Entered, Azazel:** one take of each line (not three stacked), Nether Mansion's own sounds (rift, breath, whisper bed, giant bell, pray,
  flash; no dragon growl), his light dimmed so he stays in shadow; he goes in a **burst of golden dust** (Jaden's Nether Expansion's
  `gold_glimmer`, Cataclysm's `blast_dust`) that hangs and falls through the hall with chimes before the title.
- **Second round of notes (same day):** the march goes over a soul sand road with no lava within 14 blocks of it; GeckoLib bodies (the Kept)
  only walk with a velocity, so each marching ghost is given the march's; legs step once a tick (they ran when stepped every frame), the
  march is slower (0.16 blocks a tick). Azazel's entrance is a quake (flash, long shake, explosions, rock breaking, fire and ash out of the
  floor, Nether Mansion's phase/rift/bell); every sound of his is in your head (positional ones at his mask faded as the camera cut away),
  and the hush no longer stops every sound. His `h_*` voice re-treated from the cached takes: a 1.4 s room and one faint echo, -15 LUFS.
  The Echo's aura pass (a blue energy swirl over every part) is gone; he keeps the all-blue summon skin through Entered. Not Yet: he heaves
  up off the floor and reaches for the ledger (no jitter); the camera goes in on the page, a full page of names struck through one by one,
  each letting a soul out. Drawn tubes/cones/pillars replaced by real particles (`client/ModFx`: Nether Expansion's soul embers and clouds,
  red smoke). His death burst is 90 blue spirits, no fire. Every spirit is soul-blue.

**2026-10-26 (second pass).** Intro: 22 ticks of breath (`Intro.BREATH`) between his opening lines through Ignis (a bank's length stops
where the voice drops; the tails ran the sentences together). Titles: Not Yet is HELVAR / The Unburied; the Echo is ECHO OF HELVAR /
Final Memory. Music: his enraged phase (3) plays the war half (it fell silent). The Echo rises: "Rise" is one take from far under the floor;
then a dead silence; his eyes open in the black (drawn in the hud, the shot looks straight at them); the castle shakes harder and harder
(rock, chains, dust from above, the bell); 14 pillars of souls burst up through the hall, souls exploding between them; the ball; the burst
is a pillar of soul fire out of his circle as high as the hall. Entered's vision is a small soul sand valley (`client/NetherVision`: soul
sand and soil, fossil ribs, basalt, soul fires, a cold blue sky), the march shorter. Azazel's `h_you` keeps its "And you..." (the filler
cut took it: `KEEP_LEAD`). After Entered, each player there gets the Wisp's farewell (`wisp/WispFarewell`, `/groid helvar farewell`): it
thanks them, says goodbye and goes up into the dark, and comes back: it was never leaving.

**0.102.1.** The Wisp was never drawn in its farewell (its renderer hides it under every scene; now not under its own). The farewell made
dramatic: a sad face for the goodbye, it stops halfway up and looks back, a long silence alone; it pops back with its happy face, hearts,
and dances round you to a note-block tune (`WispFarewell.TUNE`). Entered's valley: lit soul sand, two fossils (spine and arching ribs),
the soul sand valley's teal haze, the land fixed where the army falls (it slid along with the march), the soldiers solid.
