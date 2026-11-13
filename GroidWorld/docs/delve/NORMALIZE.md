# Delve foes fit the run: normalized stats

Decided 2026-11-13 (the owner's call: "every boss will be normalized anyway to fit the runs"; minibosses 45-75 s). Code: `memory/delve/Norm.java`.
The boss kit's moves, rules and particle telegraphs are untouched (the owner: kit work later).

## What was wrong

The delve's big foes kept whatever numbers the pack gave them. AttributeSetter tunes open-world bosses, so a Brainiac miniboss had 1,395 health, a
Kobolediator 886 and 32 damage, a Twisted Warden 100 damage, while our own variant types (new ids) got none of it: a Petrified Gladiator had the
Kobolediator's base 180. Minibosses ran from 69 health (Mutant Jungle Zombie) to 1,395; melee from 3 to 100; the kit's own moves a flat 4-15. The
same boss-grade mobs turned up as ordinary foes and as x2.5 elites (a Brainiac elite near 3,500). And the boss tracker (`BossFights` -> `BossFix`) put the
pack's numbers, Auto Leveling and the permanent Resistance and Regeneration back the first time a tracked boss was hit (the Memory Duel's bosses too).

## Big fights: a table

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

## Every other foe: a band by cost

An ordinary foe (and an elite, a patrol, a hunter, a kit's adds) keeps its own numbers, but once it has joined (the pack's are on it by then) its base
health is held within **3-9 x its family cost** and its base attack damage within **0.5-2 x cost** (cost: the lowest any set gives it, 5 for a mob in no
family). The depth ramp, the elite and guardian multipliers, knacks and mutators go on top as before. Its permanent pack buffs come off. A base of 0
(a mob whose attacks never read it) is left alone. Each clamp is logged (`[delve] ... held to its band`).

## Kept

A normalized foe is tagged `delve_norm`; `BossFix.fix` leaves it (and a Duel boss) alone, so a blow, a chunk reload or the boss watchdog never puts
the pack's numbers back.

## Checking

`NormTest` (fight lengths at every depth, the band). In game: `-Pautoshot=delvefoes -Pdelvetheme=<set>` logs `fits the run: <health>, <damage>,
<armour>` and checks the numbers hold after a blow; `-Pautoshot=delvefight` logs the clamps.
