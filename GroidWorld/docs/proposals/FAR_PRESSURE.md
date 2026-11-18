# Far Pressure: making the far lands dangerous, fair and worth the trip

Draft, 2026-11-14. Design; **the border, its look and the stat cap are built (0.285.0, section 9)**, the rest is not. Companions: `POST_AZAZEL.md` (tiers, orbs, the trip), `BEAST_ECOLOGY.md` (dens, calamities, cracks),
`../delve/MEMORY_HALL.md` (the Duel clamp this reuses), `../DAMAGE_CAPS.md`.

## 0. The problem, from the pack's own files

- Players do thousands of damage, so ordinary mobs die to a touch and nothing outside a boss fight feels dangerous. Death is cheap (totems), so even bosses only threaten by "you might lose a minute".
- **Far mobs only get bigger numbers.** `Auto Leveling`: 0.02375 levels per block (about level 594 at 25,000, 712 at 30,000), each level +8.5% health, +2.5% damage, +7% armor.
  A zombie at 25k has about 50x health, 15x damage, 40x armor and *no new behavior*: it is a sponge that hits harder, never a different fight.
- **Player power only goes up.** Ancient is 6 stats / 4 abilities / 5 sockets; the planned Artifact, Heirloom and Esoteric rungs add "more of everything" (a socket per rung, up to 8), Fabled sits on top,
  the skill tree is 200 points. Nothing in the pack lowers the ceiling, and bosses survive only because `damage_caps` clamps *them*.
- **Armor and pierce are the real fight.** Armor formula `a / (a + armor * (1 + toughness / 400))` with the hit's a-value capped at 750: tier-5 bosses sit near 18,000 armor with 82 toughness,
  so what matters is pierce and shred stacking, not skill.
- We already solved this once, for bosses: the **Memory Duel** clamps the player to a `player_ceiling`, fixes the boss, and the fight is about mechanics (`MEMORY_HALL.md`).
  The far lands are the one place with neither a ceiling nor mechanics.

Rule of the design: **never fix a fight with health.** A 100,000-health zombie that takes two minutes is rejected. Danger comes from what a foe *does*, and from what failing *costs*.

## 1. What the far lands are for (the purpose)

Today the only reason to go past 25,000 is the orb (it opens Memories). That is a delivery trip, not a place. The far lands need their own answer to "why go, why stay, why fight":

**Thesis: the far lands are the one place in the pack where gear does not decide the outcome and where the world still acts on you.** The Memory Realm is authored, instanced and safe to retry;
the Delve is a run. The far lands are the *open* test: the same capped band as the memories, but unscripted, with your haul at risk. You go for what only it holds, and you come back by skill.

Reasons to go (each must be something nothing else offers):

1. **The orb** (decided). The key to Memories, so to Artifact, Heirloom and Esoteric. Keep it, but a trip should yield more than one thing, so the orb is not the whole point.
2. **Beasts, hunted by name** (owner, 2026-11-14: lean on the hunt). Beasts respawn from their dens (section 6), so a hunt is something you can come back to, and you can go after one *specific* beast.
   **Beast parts that attune gear** (proposed): the parts bias reforging. Reforging is a reroll; a part from a beast pushes the next reroll toward that beast's affix family (a lightning beast toward lightning and speed, a burrower toward
   armor-break), and attunes the new rungs' primordial affixes (section 2). Hunting becomes *build crafting*: you go for the Zinogre because your build wants it. A part is the proof of the kill, not treasure:
   dens still hold no chests (owner, 2026-11-14). Open: parts accepted? (the owner is "not so sure"; kill-only stays the fallback.)
3. **Contracts** (the pack has Bountiful): a board names a beast or a ring and a time; what pays is standing and the right to be asked again, not a bigger number.
4. **Outposts** (proposed). Waystones are blocked far out, so the only anchor is one the players build: a beacon that extends the safe zone and doubles as the extraction point (section 4). Pushing a ring
   outward is a project a server can share.
5. **Being first and being known**: the ledger and website already record kills; first discovery of a den, a calamity felled, a ring crossed. Server-wide, visible, never a stat.
6. **Things to see**: new structures worth finding (BEAST_ECOLOGY section on structures), weather and hazards that change a trip.

## 2. Far Pressure: the zone rule

Beyond the far border (Overworld 25,000, Nether and End by their own `orbFar*` distances) the **Far Pressure** rule applies to every player inside. It is the Duel clamp, scoped to a place instead of a fight.

**Ramp, no cliff.** From 20,000 to 25,000 the clamp fades in, so there is no line to step over and test. A veil already marks the border (POST_AZAZEL section 4); the ramp is felt before it is seen.

**Two kinds of clamp** (decision 2026-11-14):
- **Hard ceilings on the abuse stats**: lifesteal, regeneration, crit damage, damage reduction, attack speed, armor pierce and shred, dodge, invulnerability gain, and passive damage (thorns, auras, retaliation).
  These are what let a player stand still and win, or ignore a mob's attack, so they are cut to a band that cannot.
- **A soft curve on damage and armor**: past a knee the value grows slowly, so better gear still feels better, but a 5,000-damage build and a 600-damage build land within about 2x of each other.
  A hard cap on damage would make every item above it dead.
- Gear is never changed or removed; the clamp is an effective value, not a rewrite. Leaving the zone ends it at once.

**The ceiling ladder** (decided 2026-11-14). The clamp is not one number: it has a ceiling per rung of gear, so the new tiers are a real upgrade out there and stay bounded.
Ancient sets the base band; each rung above (Artifact, Heirloom, Esoteric) raises the ceilings a small, fixed step (starting values 10 to 15% each, so the top is at most about 1.5x the bottom).
Foes are tuned to the middle of that range and stagger is the equalizer, so an Ancient player can still fight everything and an Esoteric player is better, never untouchable.
The ceiling follows the *worn gear's* highest rung (a set bonus of sorts), not the sum, so mixing cannot stack past it.
Numbers are clamped; **verbs are not**: abilities, mobility and utility are never capped, and the new rungs are where far-only verbs live:
- **Primordial affixes** (owner's word, 2026-11-14), found only on the new rungs and working only in the far lands: break and stagger bonuses, ring-hazard resistances, tracking sense, a parry window,
  an extraction channel, gems that change a move instead of adding damage. They are what you are upgrading *for* out there.
- **Outside the far lands nothing is clamped.** The new rungs are simply stronger gear there (Delve, bosses, farming), and the Mythic boss route to Fabled is unchanged.
- **Rings gate by resistance, not damage** (section 5): ring 2 asks for a rung of resistance, so getting through takes a loadout.

**The mob band.** Far mobs, beasts and calamities are authored for the clamped player: a common foe dies in about 8 to 15 hits and can take roughly a third of your health in two mistakes; a miniboss
(beast-class) 3 to 5 minutes of phases; a calamity a long fight of rounds, never a health bar. No far foe scales its health with distance past the border. Distance adds **rules**, not numbers (section 5).

**Passive damage is what the clamp is for.** A player must move, aim, or trade; stand-still builds lose, and mobs also *adapt*: damage from one source repeated stacks resistance to that source on that foe, and
a mob that takes passive damage twice stops melee-ing and kites or leaves.

## 3. Foes that fight back (behavior, not health)

Every far foe rolls **one or two behaviors** from a pool, so two zombies in a pack are not the same fight (Apotheosis-affix style; the Delve statuses and reactions, `OVERHAUL.md` section 5, are the shared language):

| Behavior | What it does | The answer |
|---|---|---|
| Leaper | closes a gap with a telegraphed leap | sidestep, punish the landing |
| Grabber | holds a player for a few seconds | break free, or a friend hits it |
| Warded | front shield | go round, or break its stance |
| Splitter | divides at half health | kill order |
| Hexer | silences, or stops healing, in an area | leave the zone, or kill it first |
| Blinker | teleports behind | watch the shimmer |
| Bomber | slow area blast | read the ground |
| Berserk | enrages when a packmate dies | mind the order |
| Digger / climber | ignores a hole or a wall | no cheese |
| Anchor | stops pearls and blinks near it | kill it to travel |

- **Stagger.** Each foe has a stance meter; filling it opens a short damage window. Skill (timing, aim, an interrupt) is what gets damage, not a stat.
- **Packs have roles**: flanker, ranged, bruiser, healer; picking the target is the fight.
- **Readability.** Every strong attack is telegraphed (a death is fair when the player can name the decision that caused it); the death screen names what killed you and where.

## 4. Stakes: death and extraction

Death cannot be free, and cannot be a gear wipe. Decided direction (2026-11-14), two parts:

- **Unsecured haul.** What you pick up in the far lands (orbs, parts, drops) is *unsecured* until you extract (reach an outpost beacon or leave the border). On death it drops at your grave and a **Revenant** carries it and
  hunts you; kill it to get it back. Gear stays with you. This makes a trip a decision (how far, how long) and gives the dens and the beacons a job.
- **Totem lockout.** A totem still saves you, but leaves a **Wounded** state (reduced maximum health, no natural healing) and a shared lockout on totems for several minutes. Twenty totems are no longer twenty lives.
- Open and optional: **Breaths**, a fixed number of saves per trip, after which you are pulled home and lose the haul.

## 5. Rings: distance adds rules, not numbers

Concentric rings past the border (25k, 35k, 50k are placeholders). Each adds one rule that changes *how you pack*, so loadout matters more than raw power. Starting ideas, none chosen:
ember rain (fire resistance or shelter), null storms (no healing while one passes), a drowned ring (breathing and swimming gear), thin air (no fliers), a quiet ring (no sound cues, so the telegraphs are visual).
Pacts and curses from the Delve are the same grammar and can be borrowed outright.

## 6. The hunt: beasts, parts, wounds, respawn

The 19 den beasts, 12 roamers and 20 calamities (BEAST_ECOLOGY) are authored for the clamped player: fixed fights with real moves and phases, no scaling sponge. They are the *point* of the far lands, so the fight has a shape:

- **Commit and punish.** Every big move is a commitment with a recovery; the beast is hittable in the openings. Fights are 3 to 6 minutes in 3 or 4 phases, each a different pattern, not a bigger number.
- **Parts.** Built already (`BeastParts`, `BeastRig`, 0.197.0): weak (x1.5) and armored (x0.45) zones on the model's own bones, breakable zones that flinch it, remove armor and enrage it. The overhaul extends this:
  - **A visible state per part**: a damage readout the player can see on the beast itself (cracks, a shredded wing, a bleeding foreleg, a hurt bar per part on the lock-on), so a hit says what it did.
  - **A stance meter** per beast that parts feed; full means a stagger and a long opening. A broken part also removes the moves that used it (a broken tail stops the sweep, a broken head stops the breath).
  - **Wounds persist.** A broken part stays broken for that hunt, so the fight changes as you win it; the beast fights differently at the end than at the start.
- **Limp, flee, heal.** Under a threshold (or with a leg broken) the beast limps, then retreats to its den or another spot to recover; the hunt continues with a chase, tracks and blood. Not a wall of health but a second act.
- **Dens respawn** (decided 2026-11-14). A den respawns its resident on a long timer (hours, a value to tune), with signs beforehand (the remains stir, tracks return) so a returning player can read that it is back.
- **Random variants** (decided 2026-11-14). Each time a den respawns its beast, it rolls a **variant** at random: an extra move set or a changed element (an Elder, a Frenzied, a Frostbound), never more health. A hunt is never the same fight twice, and you can go after a variant by name.
- **Hunting by name.** Evidence (tracks, kills, scorch) and a den's position let you go after a specific beast; the field guide records what you have felled and which variants.
- **Calamities** are a server event rather than a walk-in fight; how they are handled is open (section 7).

### Animation scope (owner: "maybe 30+ per beast")

Thirty per beast across 51 beasts is about 1,500 clips; that is not the goal, but a beast that *reads* as alive needs about that many *states*. The way to get there: build them in layers, with `tools/beastanim.py`.
- **Authored per beast**, about 8 to 12: its attacks and its signature moves.
- **Shared kit per body type** (quadruped, biped, winged, serpent, aquatic), tuned per beast: turns, run, limp (3: left, right, hind), stagger (light, heavy), flinch (front, left, right), knockdown and get-up, roar, flee, heal and rest at the den, den entry and exit, idle variants (sniff, scratch, scan), eating a kill. Eighteen or so, generated from templates with per-beast keys.
- **Order**: the 19 den beasts first, the 12 roamers get the shared kit and a few authored, calamities are bespoke. A beast ships when its attacks and its reaction set (flinch, stagger, limp, knockdown) are done; the idle variants come last.
- Reactions come before attacks: a beast with 10 attacks and no flinch still feels like a sponge.

## 7. Open questions

1. Do beast parts (section 1, reason 2) fit, or is the kill the only reward?
2. How many stats are hard-clamped? The Duel clamps many; the far lands should clamp fewer, or players will feel the Memory Hall everywhere. How wide is the ladder (10 to 15% a rung)?
3. New roster or the existing leveled mobs? Reusing is cheap but the existing mobs only get behavior if we add it.
4. Does Far Pressure apply to the Nether and End far zones from day one, or Overworld first?
5. Calamities: world event, a den-like lair, or summoned? Respawn timer length, and which parts of a variant roll are shared across a server?
6. Extraction: beacon only, or also a consumable (a "Recall") with a channel the Revenant can interrupt?

## 8. Implementation notes (later)

Reuse `memory/Duel` clamp and `DuelMath` for the zone clamp; the `core/caps/DamageCaps` `setHealth` mixin as the backstop; Auto Leveling is switched off past the border by a per-mob override;
a new behavior pool alongside `ecology/Temper`; the Revenant and grave belong in `ecology/` or `boss/`.

## 9. Built: the border, the warp and the stat cap (0.285.0, 2026-11-18)

Package `farland/` (`FarMath` pure and unit tested, `FarPressure` server, `client/FarClient|FarVeil|FarWarp`).

- **Border.** A *square* at `farBorderOverworld` (25,000, `groidcinematics-common.toml` group `far`; the larger of |x| and |z|), Overworld only; `farBorder` turns it all off.
  The server sends the player `CineNetwork.FarBorder(dist, ramp)` when it changes (0 = none in this level); everything else the client works out from its own position.
  Orbs still use the *circle* `orbFarOverworld`; the two settings are separate on purpose.
- **Look.** `FarVeil` draws four walls (non-solid, you walk through) right after the weather, depth-tested, with the core shader `far_veil`: a violet membrane of domain-warped noise,
  rifts of cold light crawling through it, curtains rising up it, a slow swell. They fade with distance and can be seen from 320 blocks. Particles along the wall (`FarClient`): witch and dragon-breath motes,
  end rods, reverse-portal and spark arcs drawn into the wall; a portal hum near it.
- **Warp.** `FarWarp` runs `shaders/post/far_warp.json` after the world (the hud stays clean): a rippling, swelling lens, split colour, a cold violet grade and vignette, from 220 blocks out, full on
  the border, easing to a faint ripple 160 blocks inside; camera roll/shake and an FOV breath; a flash plus a sound when the border is crossed either way.
- **Cap.** `FarPressure` (twice a second, per player): a transient MULTIPLY_TOTAL modifier per attribute, eased in over `farRampBlocks` (2,000) before the border, full past it, gone on leaving.
  `config/groidcinematics-far.json` (written on first use, re-read when it changes): `hard_ceiling` (crit, lifesteal, healing, pierce, shred, dodge, fire/cold, attack speed, overheal, ghost health, current-HP damage)
  and `soft_curve` (attack damage knee 400 span 400, armor knee 400 span 300: never past knee + span, gear still ordered). Gear is never changed. Action bar says when it binds and releases.
- **Not done:** Auto Leveling is still on past the border (far mobs are still 15x damage sponges: turn it off past the border next, or the cap makes players weaker against them), max health is not capped,
  Nether and End borders, rings, the Revenant, Far-only behaviours.
