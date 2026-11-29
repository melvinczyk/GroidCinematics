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

## 0.374.0: the Sockets tab
The second tab is **Sockets** (`SmithScreen`, `SmithShop.sockets`): raise one tiered socket (`affix_data.tiered_socket_tiers`, the Fallen fork's) a tier for Ashes.
- **Which gear**: only pieces of Apotheosis rarity **Artifact or better** (`SmithShop.cap`, matched on the path of `affix_data.rarity`). Each rarity has a highest
  socket tier: **Artifact up to Rare, Heirloom up to Mythic, Esoteric up to Ancient** (Fabled, above Esoteric, also Ancient). Lower gear is not listed; the server
  refuses a raise past the cap (`raise`). Prices `socket_prices` (Uncommon 60 .. Ancient 900), `socket_unlock` (0 since 0.381.0: no bosses needed; the rarity cap is the only limit).
- **Screen**: the carried pieces on the left (a pip per socket in its tier's colour); the chosen piece floats over a hot anvil in a forge (coals, embers), its sockets
  set under it, one row up to five, two rows for six to eight; on the right a **tier rail** from Common to Ancient: lit up to this socket's tier, the next tier's
  price, tiers past the piece's cap locked under a ceiling mark; the Raise button under it (a lock and a bosses-beaten bar while locked).
- **A raise** plays on the screen (`SmithScreen.Raise`, carried across the server's reopen): three hammer blows (shake, flash, sparks, anvil sounds), then the
  socket bursts into its new colour with its name rising, the rail fills and the Ashes count down. A burst is cancelled if the server did not raise it.
- Each socket rides in the card's tags as `offer;tier;gem;price;gem name;all prices;highest tier`.
- Dev: `/groid memory smith sockets`, `/groid memory smith give [n] [rarity]` (a chestplate with n tiered sockets, default 4 Esoteric), `/groid memory smith pick <n>`;
  the bridge's `click x y`. Checked in game 2026-11-24 (with `socket_unlock` 0): 8 sockets, a raise on the second row, the Artifact cap on screen and on the server, a Rare piece left out.
- **Checked on real loot** (2026-11-24, `-Papoth`, `docs/AGENT_TESTING.md` "Real gear"): `/apoth lootify` Artifact, Heirloom, Esoteric and Rare chestplates; the three
  Artifact+ pieces listed with their real sockets, the Rare one left out, the caps on the ladder, an Artifact socket raised Common to Uncommon (`[0,0,0,4]` to
  `[1,0,0,4]`, 60 Ashes). Loot can roll a socket above its rarity's cap (that Mythic socket); the smith leaves it as it is and never raises it.

## 0.378.0: boss shelves, Raise All
- **Wares are shelves** (`SmithScreen.wares`): the smith's own stock ("Forge") and then one shelf per beaten Hall boss, down the left (scrolls); the chosen shelf's wares two
  across on the right (scrolls). Long names wrap to two lines.
- **Boss wares, Dark Souls style:** a boss's first win opens its shelf (`shop.json` `boss_wares`): its own gear where the mod has it (Farron Greatsword, Firelink
  Greatsword and the miracles, Dark Moon Greatsword, Minotaur Hide), else pack pieces of its kind (Simply Swords, Cataclysm, Aquamirae, EEEAB's, Twilight). The last
  ware of each shelf waits for an **Ascended** win: shown dark with a lock, refused by the server until then. Prices by the boss's orb (`boss_ware_prices`): Artifact
  150/300, Heirloom 300/600, Esoteric 600/1200. Plus its trophy and gilded trophy as before. A ware of a mod not installed is left out.
- **Raise All** (Sockets tab, over Raise): every socket below the piece's cap up one tier for the sum of their prices, all or nothing (`SmithShop.raiseAll`, pick
  index `-1000 - offer`); every socket bursts at once. The anvil is the real anvil block now.
- Dev: `/groid memory smith win` (every Hall boss beaten once), `win asc` (Ascended). Checked on a real Esoteric sword (5 sockets [0,2,5,3,1] -> [1,3,5,4,2], 900 Ashes).

## 0.380.0 polish
- **No weapons or gear**: `boss_wares` is empty; a boss's shelf holds only its trophy (and gilded trophy once Ascended).
- **Ashes are a thing in the world**: the icon (`textures/gui/smith/ashes.png`, item `groidcinematics:ashes`, 12 frames) is Apotheosis's gem dust recoloured to ash, smouldering: embers rise off it and coals in it pulse.
- **A win pays in the arena** (`Hall.spoils`): no "+N Ashes" in the title. The boss is gone and the clamp off; in the arena's middle the rewards drop (trophy, beast gem, the boss's loot) and the Ashes as smouldering heaps of 1/5/25, taken by walking over them like the Delve's Fragments. A portal home (the orb's colour) stands behind them; stepping in ends the fight. Whatever is left is taken on the way out (or after 5 minutes).
- **The smithy** (hall v15): a blast-furnace forge with lava cauldrons and a hood in the south niche, coal and a chipped anvil beside it, grindstone, barrels, smithing table and quench cauldron along the walls, lanterns.

- **0.381.0: sockets are the smith's main trade.** He opens on the Sockets tab (first, left of Wares), and raising needs no bosses beaten (`socket_unlock` 0). The anvil icon is redrawn (classic anvil, L2 Complements Eternal Anvil grain, a hot bar on the face). 0.381.1: the socket icons are redrawn (iron bezel with prongs, the tier's rim, a recessed seat) and the line over the chosen socket is gone. 0.381.2: a filled socket shows its own gem (the piece's `affix_data.gems` at the socket index, the tag's 8th field). 0.381.3: each piece on the gear rack carries the smouldering Ashes in its corner while a socket of it can still rise (dim when its cheapest raise costs more than the purse).

## Open (placeholders)
Every number above and the prices; which pack pieces stand on each boss's shelf; 
