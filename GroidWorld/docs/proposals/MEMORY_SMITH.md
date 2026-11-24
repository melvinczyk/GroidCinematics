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

## 0.362.0: the forge (second tab)
The smith's screen has two tabs, **Wares** and **Forge** (`SmithShop.open(p, tab)`; the client sends `-100 - tab` to switch, `OpenPick.skip` carries the open tab).
- **Forge**: every piece you carry that the Delve's smith could work (up to 12: armour, hands, then the pack) is a tile with its price in Ashes. Under the ceiling it is
  **raised a rarity**; at the ceiling it is **reforged** (same rarity, affixes drawn anew). Prices are the Delve smith's (`Smith.upPrice` / `rerollPrice`: uncommon 45,
  rare 110, epic 260, mythic 600; reforge two fifths; helmet and boots x0.6, leggings x0.8), paid in Ashes instead of Fragments. The piece must still lie in the
  slot it was offered in. The result is new Apotheosis loot of that base item (as in the Delve): gems and sockets on the old piece are not carried over.
- **Ceiling** (`Ashes.ceiling`): the best orb you have won with (`Acct.best`, saved): none uncommon, Artifact rare, Heirloom epic, Esoteric mythic. So the Ashes pay for
  the Hall's own ladder: win with a higher orb to forge higher. Players with old wins get the ceiling back on their next win.
- Checked in game 2026-11-24: Wares and Forge tabs, tiles, prices, balance, ceiling line (dev command `/groid memory smith forge`). Buying work needs Apotheosis (the dev client has none: the forge would refuse plain gear with "He cannot work that"): check it in the pack.

## Open (placeholders)
Every number above and the prices; the boss's own loot in the shop (only its trophy now); the Ashes icon (Supplementaries ash, else the phoenix-ash rune).
