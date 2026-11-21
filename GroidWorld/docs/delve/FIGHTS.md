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

## Bigger fights and set pieces (2026-11-12, the owner's call)

A fight was one or two foes at a time (a budget of 6 + 1.6 a depth bought two or three of the cheapest, split into waves). Now `Director.budget` is
19 + 2.3 a depth, scaled by the room (`sizeMult`: small 0.6, large 1.45, vertical 1.3): six to nine foes in a first-floor room, in up to four
overlapping waves; quiet rooms' roaming packs are three to five.

**Set pieces** (`Fight.Piece`), chosen from the room's shape (seven fights in ten where one fits):

| piece | needs | plays |
|---|---|---|
| Crossfire | 30+ cells of high ground | two to four extra shooters take the balconies while the rest press on the floor |
| Pincer | two or more doors | every wave comes through the doors, from all sides at once |
| Horde | an arena's floor | a horn, then a flood of the set's cheapest foes all at once |
| Gauntlet | a long room (2.2 to 1, 24+ long) | each wave stands further along the hall, between the player and the far door |

## Between the fights (`FloorLife`)

Laid out with each floor; one non-fight room in five is left calm (nothing but the room).

- **Breakables**: the set's urns, drums, barrels and bones against the walls (two to five a room, one or two a passage). Hit one: it breaks for a few Fragments. One in twelve is a **mimic**: an elite wakes, worth three times as much.
- **Traps** (four passages and halls in ten): a blackstone pressure plate is the tell. Darts from both walls, or a burst of fire.
- **Patrols**: one pack a floor, plus one a floor deeper, walking a round of three quiet rooms; they fight what they meet.
- **Cracked walls** (three to five a floor): a cracked block in a wall, dust falling from it. Strike it and a nook opens behind, with a candle and an uncommon or rare find.
- **Challenges** (up to two a floor, in roomy quiet rooms): four unlit braziers to light (right-click) within 30 s of the first, or a bell that, rung, calls a wave on the ringer; either pays a rare find.
- **A locked room**: a dead end barred with iron; its key lies in one cracked wall's nook (else a breakable). Right-click the bars with a key: a major find inside.
- **The tally**: the HUD's set name reads "· Found 2/5" (cracked walls, challenges, the locked room); finding all of them raises a major find in the guardian's room.

## Delve foes fit the run: normalized stats

Decided 2026-11-13 (the owner's call: "every boss will be normalized anyway to fit the runs"; minibosses 45-75 s). Code: `memory/delve/Norm.java`.
The boss kit's moves, rules and particle telegraphs are untouched (the owner: kit work later).

### What was wrong

The delve's big foes kept whatever numbers the pack gave them. AttributeSetter tunes open-world bosses, so a Brainiac miniboss had 1,395 health, a
Kobolediator 886 and 32 damage, a Twisted Warden 100 damage, while our own variant types (new ids) got none of it: a Petrified Gladiator had the
Kobolediator's base 180. Minibosses ran from 69 health (Mutant Jungle Zombie) to 1,395; melee from 3 to 100; the kit's own moves a flat 4-15. The
same boss-grade mobs turned up as ordinary foes and as x2.5 elites (a Brainiac elite near 3,500). And the boss tracker (`BossFights` -> `BossFix`) put the
pack's numbers, Auto Leveling and the permanent Resistance and Regeneration back the first time a tracked boss was hit (the Memory Duel's bosses too).

### Big fights: a table

A miniboss, a guardian, an optional boss and the last boss (also a trial boss standing in for either; not Asterion's Minotaur, which has its own bout) are set, once their kit is made, to:

| | health | melee damage | armour |
|---|---|---|---|
| miniboss | 60 s x player damage | 5 + 0.5 x depth | 4 + 0.25 x depth |
| guardian | 75 s x player damage | same | same |
| optional boss | 120 s x player damage | x1.25 (a boss-tier variant) | same |
| last boss | 150 s x player damage | x1.25 | same |

**Player damage** (`Norm.dps`) is 10 + 1.8 per depth step (0-17): the Kit's iron sword at the start, run gear and boons by the end. It is a starting
point: tune it in play. Then times the form (health, damage, armour), the orb rating and Pact boost (`Rating.boost`) and Unquiet (x1.5 / x1.4).
Every modifier on health, damage, armour and toughness comes off first (the pack's, the kit's own), toughness is 0, and the pack's permanent buffs
(Resistance, Regeneration, Absorption, Health Boost, Strength, Fire Resistance) come off. The variant's own health and damage multipliers in
`encounters.json` were there to make up for small bases and no longer count; its forms do.

At depth 0 a miniboss is 600 health and 5 damage; at depth 17, 2,436 and 13.5. (Since 0.218.0 the Memory Duel is the orb's boss room only; the
Delve keeps its own last boss, normalized here.)

Not covered: a mob's attacks that do not read its attack damage (spells, projectiles, explosions with fixed numbers) keep their mod's damage.

### Every other foe: a band by cost

An ordinary foe (and an elite, a patrol, a hunter, a kit's adds) keeps its own numbers, but once it has joined (the pack's are on it by then) its base
health is held within **3-9 x its family cost** and its base attack damage within **0.5-2 x cost** (cost: the lowest any set gives it, 5 for a mob in no
family). The depth ramp, the elite and guardian multipliers, knacks and mutators go on top as before. Its permanent pack buffs come off. A base of 0
(a mob whose attacks never read it) is left alone. Each clamp is logged (`[delve] ... held to its band`).

### Kept

A normalized foe is tagged `delve_norm`; `BossFix.fix` leaves it (and a Duel boss) alone, so a blow, a chunk reload or the boss watchdog never puts
the pack's numbers back.

### Checking

`NormTest` (fight lengths at every depth, the band). In game: `-Pautoshot=delvefoes -Pdelvetheme=<set>` logs `fits the run: <health>, <damage>,
<armour>` and checks the numbers hold after a blow; `-Pautoshot=delvefight` logs the clamps.

## The skill hold: a delve is fought without the Passive Skill Tree

Decided 2026-11-13 (the owner's call): a delve is balanced on what the player carries and finds in the run, so the Passive Skill Tree's bonuses are off
inside one, and must come back exactly when the player leaves. Code: `memory/delve/SkillHold.java`. Test: `-Pautoshot=delveskills`.

### What happens

- **When**: a player is in the memory realm with a delve running (`Delve.of(p)` and the `memory` dimension). Not in a Labyrinth or a boss-room memory.
- **Hold**: the learned skills' ids and the skill points are written to the player's persisted data (`PlayerPersisted.groid_skill_hold`) *first*.
  Then the points go to 0 (nothing can be learned meanwhile), every attribute bonus of every learned skill is taken off (`onSkillRemoved`), and the
  learned list is emptied, so every bonus that reads the list (damage, crit, healing, event bonuses) is off too. The client is synced.
- **Give back**: the same skills go back in the list and are re-applied with `PassiveSkill.learn(player, false)`, which is what the tree itself does
  at every login and dimension change (no first-learn effects run again). Points = held + any granted meanwhile. A skill gone from the tree's data
  since (a datapack change) refunds its point, as the tree's own reset does.

### Why it cannot be lost

- The hold is saved in the same player file as the tree, under `PlayerPersisted` (kept through death and respawn by Forge), so a death, logout
  or crash can never leave the tree empty with no record.
- Checked every second for every online player, and at once on dimension change, login, logout (after the realm ends the run, before the player file
  is saved) and respawn. Any player who is not in a delve and has a hold gets it back, whatever road they left by.
- A failed give-back is retried every second (logged once a minute). A failed hold stops further holds this session; a hold cut short is recorded,
  and the give-back does not double the points.
- Curios slot bonuses (`SlotAttribute`) are never touched: removing one would shrink the slot and spill what is in it.
- Passive Skill Tree is optional and reached by reflection; without it nothing happens.

### Checking it

`./gradlew runClient -Pautoshot=delveskills` (needs `libs/PassiveSkillTree-1.20.1-BETA-0.6.13a-mergefix-groid2.jar` and
`libs/ItemProductionLib-1.20.1-1.0.2b-all.jar`, copied from the pack's `mods/`): learns six attribute skills, then three times enters a delve
(checks: held, no skills, no points, every attribute at its unskilled value) and leaves it, by abandoning, by logging out and by dying (checks: the
same skills, the same points, every attribute back to the exact value). `grep "\[memory-test\]" GroidWorld/run/logs/latest.log`.

## 0.246.0 (2026-11-14): gear supply, secrets, hoards, twists

- **Gear audit.** Free gear picks (take one of weapon, armour, curio) came from the guardian, a miniboss (half the first floors), a rare find and a sealed cache; elites paid only a boon or relic. Now an **elite also pays a gear pick**, a plain fight room pays **Gear** one time in twenty (door label "Gear"), and a first-floor miniboss is two in three. `EconomySimTest.everyFloorPaysEnoughGearPicks` holds at least one plan pick a floor.
- **Secrets.** A third of ordinary rooms hide a cache in their furthest corner (`Delve.secretCorner`); every secret shimmers (enchant motes, a chime close) from 18 blocks and rises when stood within five. Grand rooms hide two or three of their seven finds the same way (`Delve.hunt`).
- **The hoard.** Take every find of a grand room, hidden ones too, and a major find rises on its highest ground (a toast sound).
- **Twists** (`Fight.Twist`; combat, elite and ambush rooms of purge, hunt, hold or nest, 3 in 10 before depth 6, 6 in 10 after): BLOODLUST (half the room fallen: the rest rage 12 s, foes still arriving included), LAST STAND (the last two foes go fast, hard and glowing), SIEGE (two foes left: a second smaller pack arrives with a horn). Last stand and siege need a room that held four or more at once. Dev: env `GROID_TWIST=BLOODLUST|LAST_STAND|SIEGE` forces one and turns the fight log on.
