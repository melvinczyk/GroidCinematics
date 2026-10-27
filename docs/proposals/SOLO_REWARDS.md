# Solo rewards (chosen 2026-10-26, not built)

Soloing (finisher + >= 95% of the damage) is for **recognition and status only**: no extra drops, no stat buffs, no gear materials.
Already built: the Soloist's Sigil (kubejs `solo_sigil`, no use yet), the chat line, the "Soloed by" HUD, the post-fight SOLOED screen (0.104.x).

## Chosen

- **Gilded solo trophy.** (Built in 0.105.0 with trophies moved into Groid World; see docs/world_mechanics.md "Boss trophies".) A solo turns the normal boss trophy into a solo version: an enchant-style shiny glint plus a few gold particles
  (sparse: players will own many). Soloist's name and solo time in the tooltip.
- **Boss stats on trophy use.** (Built in 0.105.0.) Using any trophy (solo or not) opens a small HUD for a few seconds with that boss's stats for every
  player: kills, best time, who soloed it (same data as the fight log). Example: right click a Wither trophy, see everyone's Wither stats.
- **Auras (curio).** Each apex-and-above boss drops its own Aura item, only to its soloist. A new Curios slot "aura" holds one; it gives a
  boss-themed particle trail/aura. Cosmetic only.
- **Boss mask.** A wearable cosmetic head of the boss, soloists only. Purely visual.
- **Fireworks + server-wide title**, apex-and-above bosses only (smaller bosses keep just the chat line, so it is not spammy).
- **Wisp reacts** with a line to the soloist. Needs dialogue from `lore/GROID_LORE_BIBLE.md` and a new voice line (`tools/gen_voice.py`, padded).
- **New record callout.** Beating the boss's fastest solo time: a "NEW RECORD" banner for the player and a server announcement.

## Not chosen

Chat/tab titles, record crown, Hall of Soloists statues and solo advancements (no preference given; open later). Every gameplay reward
(Solo Core, extra loot roll, permanent buff, Sigil ability) is out.

## Open questions before building

- Apex and above = tier 4 and 5 in kubejs server_scripts/a_boss_roster.js. Auras: start from the particles each boss's own attacks use.
- What the Aura looks like per boss, and whether the mask needs the boss's own model (it must come from the boss's own geo and textures).
- Whether the Soloist's Sigil stays, or the gilded trophy replaces it.
