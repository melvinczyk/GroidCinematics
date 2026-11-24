# The Memory Hall smith and Ashes (owner, 2026-11-24; built 0.357.0)

Why: memory bosses paid socket items on the first win only, so a player would beat a few and never return. Now every win pays **Ashes**, spent at the Hall's smith.

## Built
- **Ashes** (`memory/Ashes.java`, saved per player, `groidcinematics_memory_ashes`): separate from the Delve's Echoes. Every win at an altar pays the orb's base
  (Artifact 20, Heirloom 35, Esoteric 55), x2 a first win (of a form), x1.5 Ascended, x2 Unquiet. Each repeat of the same boss pays x0.75 less (floor 25%), and the
  boss cools one repeat per in-game day. The orb is spent on every win. The win title shows "+N Ashes".
- **The smith** (`memory/SmithShop.java`): Dark Souls Expansion's blacksmith (`SmithNpc`, its GeckoLib model, hammering idle with an anvil clang on each strike, villager voice when spoken to, and Andre texture; the Delve's smith too) in the middle of the room at the end of the hallway south of the hall (hall 64, 10, 117), an anvil two blocks before him,
  facing up it; re-placed if missing. A right-click opens the shop on the Delve's pick screen (`PickScreen`, look `shop`: a grid of wares, price in Ashes,
  red when unaffordable; stays up after a buy; Esc leaves). Pick ids from `SmithShop.ID_BASE` up are routed to the smith (`CineNetwork.PickChoice`).
- **Stock** (`data/groidcinematics/memory/shop.json`; a missing item is left out): Reinforced Gem Slate, Sigil of Elevation, Sigils of Socketing, Enhancement and
  Rebirth, Artifact/Heirloom/Esoteric material; plus each beaten boss's trophy (60) and, once beaten Ascended, its gilded trophy (150). Socket items no longer drop on a first win.
- Dev: `/groid memory ashes [add <n>]`, `/groid memory smith`. Checked in game 2026-11-24: smith in place, pay 110 / 165 / 62 on first, first Ascended and repeat Ascended Esoteric wins, the screen.

## Open (placeholders)
Every number above and the prices; the boss's own loot in the shop (only its trophy now); the Ashes icon (Supplementaries ash, else the phoenix-ash rune).
