# The skill hold: a delve is fought without the Passive Skill Tree

Decided 2026-11-13 (the owner's call): a delve is balanced on what the player carries and finds in the run, so the Passive Skill Tree's bonuses are off
inside one, and must come back exactly when the player leaves. Code: `memory/delve/SkillHold.java`. Test: `-Pautoshot=delveskills`.

## What happens

- **When**: a player is in the memory realm with a delve running (`Delve.of(p)` and the `memory` dimension). Not in a Labyrinth or a boss-room memory.
- **Hold**: the learned skills' ids and the skill points are written to the player's persisted data (`PlayerPersisted.groid_skill_hold`) *first*.
  Then the points go to 0 (nothing can be learned meanwhile), every attribute bonus of every learned skill is taken off (`onSkillRemoved`), and the
  learned list is emptied, so every bonus that reads the list (damage, crit, healing, event bonuses) is off too. The client is synced.
- **Give back**: the same skills go back in the list and are re-applied with `PassiveSkill.learn(player, false)`, which is what the tree itself does
  at every login and dimension change (no first-learn effects run again). Points = held + any granted meanwhile. A skill gone from the tree's data
  since (a datapack change) refunds its point, as the tree's own reset does.

## Why it cannot be lost

- The hold is saved in the same player file as the tree, under `PlayerPersisted` (kept through death and respawn by Forge), so a death, logout
  or crash can never leave the tree empty with no record.
- Checked every second for every online player, and at once on dimension change, login, logout (after the realm ends the run, before the player file
  is saved) and respawn. Any player who is not in a delve and has a hold gets it back, whatever road they left by.
- A failed give-back is retried every second (logged once a minute). A failed hold stops further holds this session; a hold cut short is recorded,
  and the give-back does not double the points.
- Curios slot bonuses (`SlotAttribute`) are never touched: removing one would shrink the slot and spill what is in it.
- Passive Skill Tree is optional and reached by reflection; without it nothing happens.

## Checking it

`./gradlew runClient -Pautoshot=delveskills` (needs `libs/PassiveSkillTree-1.20.1-BETA-0.6.13a-mergefix-groid2.jar` and
`libs/ItemProductionLib-1.20.1-1.0.2b-all.jar`, copied from the pack's `mods/`): learns six attribute skills, then three times enters a delve
(checks: held, no skills, no points, every attribute at its unskilled value) and leaves it, by abandoning, by logging out and by dying (checks: the
same skills, the same points, every attribute back to the exact value). `grep "\[memory-test\]" GroidWorld/run/logs/latest.log`.
