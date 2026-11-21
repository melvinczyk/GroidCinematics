# Proposal: an Optimized trophy tier (not built)

A third trophy tier above gold, for a solo under a target time. Asked about on 2026-10-28 as a hypothetical; not to be built until asked.

What is settled:

- **It needs no new trophies.** Since 0.123.0 every trophy names its owner (`trophy/Owner`) and its look is worked out live from the
  owner's record (`trophy/client/TrophyTier`, reading the projector's per-boss solo times). An Optimized tier is one more check there:
  the owner's fastest solo of the boss at or under its target. Every copy changes look at once, and lowering a target re-tiers everyone.
- **Look: prismatic.** A slowly shifting rainbow glint over the gold (its own glint texture and render type beside `TrophyGold`'s),
  chosen over platinum, gold with flames, and diamond cyan.

What is open:

- **Where each boss's target comes from.** The pack's fight log (`kubejs/exported/boss_fights.json`) is a poor guide: many solos of
  0.1 to 0.4 s (one-shots, or a clock that started late), so its records and medians cannot be used as they are. Options raised: a
  target per boss in `groid_trophies.json`, drafted from the log's median solos (sub-second fights dropped) and reviewed; or set in game
  by an operator command into world data, so it changes without a new jar.
