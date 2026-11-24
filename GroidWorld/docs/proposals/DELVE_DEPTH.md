# Delve depth: final-boss variety, rating bands, the material ladder (proposal, 2026-11-14, not built)

Audit of the Delve as of 0.226.x, then three pieces the owner picked: **final-boss roster + Aspects**, **rating bands that unlock rules**, **a material ladder across the three new tiers**.
Read with `docs/delve/ENCOUNTERS.md`, `delve/ROGUELIKE.md`, `delve/FIGHTS.md`, `OVERHAUL.md`, `docs/proposals/POST_AZAZEL.md`.

## 1. Audit: what is thin

| # | Finding | Evidence |
|---|---|---|
| 1 | **Final bosses are few and repeat.** Rosters of `bosses`: Frozen 3, Tomb 3, Stone 3, Magnetic 2, Sanctum 2, **Copper 1, Toxic 1**. Asterion (Minotaur bout) and Archaion (Last of Deepslate) are fixed by design. **Draugr (Dodo Dead Horn) and Dwemer (Dwarven Centurion) have no roster, so no kit**: a plain mob under the generic rules. | `encounters.json` rosters, `themes.json` |
| 2 | **Kits are one shared vocabulary.** Every boss draws 2-3 of the same 9 moves (nova, lance, barrage, slam, field, pull, rite, storm, charge), 1-2 phases. Two finals differ by element colour and which three moves. | `encounters.json` variants |
| 3 | **Only four boss rules**, one a run (two at Pact 8): Attended, Warded, Scorched, Relentless. | `Fight.BossRule` |
| 4 | **Tier-4 "hard" finals exist for 5 sets only** (Frozen Malkuth, Tomb Sirok, Stone Ouros, Magnetic Chesed, Keep Twisted Warden). None for Copper, Toxic, Asterion, Draugr, Dwemer, Sanctum. | rosters |
| 5 | **Difficulty is numbers, capped low.** Boss health is `150 s x assumed player dps` (`Norm`); rating gives x1.05 hp / x1.03 dmg a point (x1.5 / x1.3 at 10), Pact +3% / +2% a level. Pact 10 + rating 10 is about x1.95 health. No new content appears at any rating. | `Norm`, `Rating` |
| 6 | **Orb tier changes the payout and one boss gate, nothing structural.** Artifact, Heirloom and Esoteric runs are the same three floors (`Plan.FLOORS`). `hard()` is the only tier effect on play. | `Delve.hard()` |
| 7 | **Rating has no reason to be chased.** +12% Fragments and +8% rewards a point is small against the trip. Rating 10 is 3.5x the far distance (87,500 blocks overworld; 14,000 Nether). Unless the pack's border is that wide the top bands are unreachable (**check**). | `delve/ROGUELIKE.md` |
| 8 | **Materials ladder is paper.** `rewards.json` already names `apotheotic_additions:*` ids with Apotheosis fallbacks, but the instance has only Apotheosis and `ancientreforging`; the Artifact/Heirloom/Esoteric items and the `esotericreforging` table are not in the pack yet. The three tiers share no link beyond dimension. | pack `mods/`, `rewards.json` |
| 9 | Pacts 1-10 are mostly prices, healing and trait counts; only 5, 7, 8, 10 change play. Fine as an opt-in dial, but nothing in it is a final-boss change besides Pact 8. | `Pact.java` |

What is good and stays: the Director/squads/forms, normalized fights, the room-fit logic (a foe only goes where it fits), nemesis shrine, Wake, Spoils, Remembrance.

## 2. Final bosses: roster + Aspects

**Roster.** Every set gets **at least three finals plus one hard final**, one drawn per run, not the one the player just beat in this set (stored in Remembrance's run history).
- Fill gaps first: Copper, Toxic (1 each, no hard), Draugr and Dwemer (no roster), Sanctum and Magnetic (2).
- Sources, in order: promote the set's strongest nemesis/miniboss variant to a final form (`bosses` + x1.25, already how bosses are normalized); then pack tier 1-3 bosses re-skinned with the set's element; then new types of our own (kit-bashed per `MOB_ART.md`, never a hue shift; a model sheet is shown and approved before any code).
- Never tier 5; tier 4 only in a hard run (unchanged).
- Asterion keeps the Minotaur bout; give it a second bout form instead of a roster. Archaion gets its Warden as a hard final that already exists.

**Aspects** (replace "boss rules"; the four existing become the first four). One per run, shown on the boss door as now. Each changes a rule, not a number:

| Aspect | The fight |
|---|---|
| Attended / Warded / Scorched / Relentless | as now |
| Hollow Ring | the arena floor shrinks a ring at each threshold; stand in the lit part |
| Echo | at each threshold a shade of the boss's previous phase returns with that phase's first move |
| Twinned | at 50% a miniboss of the set joins; the boss shields it until the miniboss falls |
| Siegebound | boss is untouchable while braziers/coils (the set's block) burn; put them out, they relight on a timer |
| Hungering | heals from the set's hazard ground you leave; fight it off the ground |
| Soft Enrage | after N s its damage ramps 2% a second; makes the 150 s target a real clock |
| Last Stand | at 10% it goes berserk (faster, no telegraph slack beyond the ring); kill it fast or kite |
| Mirrored | repeats the move that last hit you, once, from the other side |

Rules: 1 Aspect by default, 2 at Pact 8 or rating 6+, 3 at Pact 10 + rating 9+; an exclusion list stops bad pairs (Soft Enrage + Last Stand, Hollow Ring + Siegebound). Finals gain a **third phase at 25%** (a new signature move, not another of the nine).

**Signature move** per final (follow-up, design shown first, per the standing rule: no KOTM fx kit reuse, real models, no flat drawn effects). Start with Frozen as the pilot set.

## 3. Rating bands: rating unlocks rules

Keep the numeric boost. Bands add content, shown on the orb tooltip ("Abyssal: ..."):

| Band | Rating | Adds |
|---|---|---|
| Shallow | 0-2 | as now |
| Deepening | 3-5 | one **floor curse** a floor from `CURSES` (pre-announced on the door); second Aspect not yet |
| Abyssal | 6-8 | tier-4 finals allowed **without** Pact 6; final gets its 3rd phase; a guaranteed optional boss on one floor; 2 Aspects; deep-found drafts open (section 5) |
| Zenith | 9-10 | 3 Aspects, Soft Enrage always, a Zenith escort (a set miniboss with the final); top reward row |

Bands are named in game ("Deepening", ...), not by number. **Open check: the reachable distance.** If the border limits overworld travel to well under 87,500 blocks, rescale `orbRatingStep` or the band cut-offs so Abyssal is reachable by a dedicated explorer and Zenith by a very dedicated one.

Pact stays the *voluntary* dial; rating is the *world's* pressure. They stack.

## 4. The material ladder (Artifact -> Heirloom -> Esoteric)

Per `POST_AZAZEL.md`: each rung is an upgrade of the one below, reforged at the `esotericreforging` table; Fabled is beyond the ladder and comes only from Mythic bosses (not the Delve). Today each orb pays only its own tier. Proposed ladder:

1. **Dimension is the gate** (unchanged). Overworld orbs pay Artifact, Nether orbs Heirloom, End orbs Esoteric. You cannot skip a rung by farming one dimension.
2. **Spill-down**: a higher orb also pays a small amount of the rung below (Heirloom orb: some Artifact; Esoteric: some Heirloom). Upgrading gear needs the lower rung's gear and materials; this keeps the climb fed without a trip home.
3. **Spill-up (a taste, rating-gated)**: from the Abyssal band an orb's final cache holds 1-2 **Seeds** of the next rung (Artifact orb: Heirloom seed; Heirloom: Esoteric seed). A seed is not enough to craft; it is the first piece and the reason to go deep. Esoteric orbs spill nothing up (Fabled stays with Mythic bosses).
4. **Rung-up item** (*not part of the economy agreed 2026-11-23, `../ENDGAME.md`: ask the owner before building it or the Orb Ascension below*): a one-off item per rung (name TBD) that the reforging table needs to turn the lower gear into the next rung. Dropped only by a **final boss at Abyssal+** of the lower rung's orb, one a clear. This is the real gate: a deep, hard Artifact clear is what opens the Heirloom upgrade.
5. **Orb Ascension (optional, decide later)**: at an anvil, a rating 6+ orb of one tier plus its rung-up item makes a rating-0 orb of the next tier, so a player who cannot go far in the Nether still has a slow route. Trade-off: it softens the dimension gate; off by default.

Counts stay in `rewards.json` and the owner's to tune; `RewardsTest`/`EconomySimTest` extended to assert (a) the rung-up item is the scarcest, (b) a Wake never beats a clear, (c) no band pays less than the one below.

**Blocked on:** the Artifact/Heirloom/Esoteric items and `esotericreforging` entering the pack; the item ids in `rewards.json` are placeholders until then. Wire the ladder's code and the Abyssal+ drops now, with the Apotheosis fallbacks, so it lights up when the jars arrive.

## 5. Deep-found rewards (what only far orbs pay)

The owner's answer was the material ladder, so that is the main one. Smaller options that fit, none decided: relics/legendary boons that only draft at Abyssal+, a rating-banded trophy for the boss you beat, and a per-set "deepest rating cleared" record in the Remembrance screen.

## 6. Order of work

1. Boss roster gaps + Aspects (data first: `make_encounters.py`, `Fight.BossRule`, tests), pilot Frozen.
2. Rating bands (code: `Rating`, `Delve.hard()`, `Plan`, tooltip), border check first.
3. Ladder wiring in `rewards.json` / `Spoils` with fallbacks; tests.
4. Signature moves per final, model sheets first.
