# Delve fights

Minibosses, guardians, optional bosses, bosses, variants, squads, roles and the Defend pylon: `ENCOUNTERS.md` (2026-11-04).

How a fight room plays (`memory/delve/Fight.java`). Decided 2026-11-04 after the research pass (When Dungeons Arise, dungeons2, Lost
Architects): fights were all "doors bar, every foe appears at once, kill them", and elite affixes were numbers only. The player's own kit
(actives, consumables) and hand-made per-set champions are a later pass.

## Every fight

- **Foretold spawns.** Each foe's spot shows rising soul fire for 1.5 s (a soul-escape sound) before it appears.
- **Overlapping waves.** A purge is cut into up to three waves in role order: quick foes (melee, skirmishers, flyers), then shooters and
  support, then brutes. The next wave comes when a quarter of the last one is left (at least 3 s apart), not when the room is empty.
- **Where foes come from.** Shooters and support take the high ground (floor 4+ above the room's lowest). From the second wave, half of
  the quick foes come in through a doorway at least 10 blocks from the player (the floor 3-6 blocks inside it). Then the room's own
  markers, then open floor at least 6 blocks from the player.
- Only a wave's foes drop Fragments (1, an elite 6 and a key). Nest brood, summons, splits and a hunt's returning escort drop nothing.

## Goals

Shown on the door sign (`Fight: Spawner nest`) and in the HUD. `Plan.goal` picks them by the room's part and its open floor (cells a foe
can stand on): under 120 cells a room is always a purge.

| Goal | Rooms | How it plays |
|---|---|---|
| Purge | any; ambush and guardian rooms always | waves as above. An elite room: escorts, then the elite with the rest. A guardian: escorts, then the guardian alone |
| Spawner nest | fight rooms, 120+ cells, 45% | 2-4 spawners (one per 250 cells over 2) on open floor, 8+ apart, 7+ from the player; a small first wave. Each nest foretells a foe every 5-8 s (3 of its own at most, 3 + 2 per nest in the room). Struck apart by hand (5 + depth/3 blows; arrows count), 4 Fragments each; half broken sets off the room's wave-2 events; the last one crumbles its brood |
| Champion hunt | fight rooms, 120+ cells, 20%; elite rooms half the time | a glowing "Marked" elite (x3 health, 1-3 traits) with an escort. While it lives, two escorts come back through the far doorways whenever fewer than two stand (8 s apart). Below half health it sets off wave-2 events; its death crumbles the escort and ends the fight |
| Arena trial | fight rooms, 350+ cells, 18%, one a floor | round 1 a purge; then two pedestals: **Claim** (the room's reward) or **Fight on**. Round 2 (x1.35) adds Fragments and a rare boon; round 3 (x1.7, with an elite) adds a gear pick and ends the trial |

## Elite traits

Elites, guardians and marked foes carry behaviour traits instead of stat affixes (`Trait.java`; an elite 1, 2 from depth 6; a guardian
2, 3 from depth 12; a marked foe one more from depth 12). Elites have x2.5 health (marked x3, guardian x4.5) and +0.5 knockback resistance.

| Trait | What it does | Answer |
|---|---|---|
| Shielding | every 8 s: absorption (4 + depth/2) on foes within 10 (white beams) | kill it first, or pull foes away |
| Splitting | on death: two of its kind at half health | burst damage, space |
| Summoner | every 11 s: two cheap foes beside it (4 at most) | rush it |
| Molten | burning ground where it walks (5 s, fire damage) | keep it moving away from your path |
| Blink | every 6-9 s: portal sparks behind you, then it steps there | turn at the sparks |
| Warding | no harm while another foe is within 8 (enchant link) | kill or pull the others away |
| Vortex | every 9 s: 1 s of swirling, then drags you to it (needs sight) | break line of sight |
| Jailer | every 10 s: a soul-fire ring under you; 1.25 s later, rooted 2 s if still in it | step out |
| Mortar | every 5-7 s: a flame ring where you stand; 1.5 s later a blast (5 + depth x0.4) that throws you up | keep moving |

Warding leaves out foes that fight alone (guardians).

## Dev

`./gradlew runClient -Pautoshot=delvefight -Pdelvetheme=<set> -Pautoshotgui`: stages a nest, a hunt, an arena trial (fought on to round 2,
then claimed) and an elite purge in the floor's roomiest rooms; frames `run/screenshots/fight_<goal>_<n>.png`; the log's `[delve-fight]`
and `[memory-test]` lines say what each did. Tests: `PlanTest.goalsFitTheRoom`, `DirectorTest`.
