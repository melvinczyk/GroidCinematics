# What the Wisp knows (data files)

All under `src/main/resources/assets/groidcinematics/qa/`, parsed by `WispQA` (Q&A pools) and `WispKnow` (worn/held items, nearby mobs, dimensions). Edit text, not code.

- `wisp_qa_*.txt`: `=pool`, `?` question, `n:`/`s:`/`k:` answers (neutral / annoyed / adores). Matching is by rare shared words; every pool's subject words also get ~50 generic "tell me about X / what's the deal with X" forms at load, only for the pool named for the subject (e.g. who_is_azazel), so files do not spell those out. ~2,900 questions in ~600 pools, ~190 KB, about 65 KB gzipped, plus what the jar compresses.
- `wisp_items.txt`: `=group`, `@ wear|hold|any`, `~ id fragment`, `n:/s:/k:`. Spoken once per group per player per game hour and a half, through `remarkAs(quips)`.
- `wisp_mobs.txt`: `=group`, `~ entity id fragment`, lines. Spoken when one is within 22 blocks, once per 12 game minutes per player.
- `wisp_dims.txt`: `=group`, `~ dimension id fragment`, `e:` entering, `i:` idle, `w:` warning.
- Player toggles (stop highlighting, warnings, comments, lore hints, chatter, pickups, healing) are `WispBrain.pause` keys; `/wisp` settings readout via "what settings do you have". Favour cooldowns scale with regard (`WispFeelings.cooldownFactor`: x0.85 adored, up to x5 when it has had enough).
- Highlighting (`WispBosses`): ordinary mobs only, within 32 blocks, never bosses or minibosses, exactly as the pack lists them (entity tags groid:bosses, groid:minibosses, groid:all_bosses, plus forge:bosses).
- Stash (`WispStash` + `Wisp.Task.STASH`): it flies to the player, takes the movable stacks, carries them chest by chest (lid opens/closes), puts them in, flies back with any leftover. Only chests the player placed (or opened outside any structure), never Lootr or loot-table chests, never inside a generated structure unless the player placed it there.

## 0.35.0 additions
- Colour (`WispColor`): blue (default), green, red, yellow, orange, black, white, purple; chosen with "turn red" / "I like you green", kept on the player, synced as entity data so everyone sees it. Textures `wisp_<colour>.png` are hue-shifted copies of `wisp.png` (the glow layer is white and shared); bubble border/fill and its flame particles follow the colour. A Wisp that is HURT/FED_UP with the player refuses.
- Stats (`WispStats`): every registered attribute is found by the words of its name (plus a few aliases: armor, health, damage, dodge, crit...), read live off the player; "with this sword" adds what that item itself contributes (its attribute modifiers, Apotheosis affixes included). "What am I wearing / what enchants are on this" reads enchantments, Apotheosis rarity (`affix_data` NBT) and affixes, durability. Attribute values from `attributeslib` that are fractions (crit chance, dodge...) are shown as %, all others as the game's own number.
- Guided flights (`Wisp.Task.GUIDE`): "where is my grave / bed / my X" and "what's in this chest" send the Wisp ahead at a pace the player can follow (it waits when they lag, gives up after 40 s), and at a chest it opens the lid and says what is inside. Only chests the player owns (same safety filter as stash); grave guidance only while the items still exist.
- Shared wisps (`Wisp.Task.MEET`, `WispBanter`): two players' wisps near each other float together to the midpoint and circle face to face while they talk; two thirds of the time the talk is built from facts (matching/clashing colours, a hurt friend, what the other wears, a boss one of them just killed), otherwise one of the written scripts.

## 0.43.0: context and the brain
Corrections ("no wait, blue", "make that 10", "change back"), the optional sentence model (`/wisp brain setup`) and the parsing fixes: see `docs/wisp_understanding.md`.

## 0.44.0: companion
Sorting, deliveries between players, game knowledge from the game data, feelings, memory of what players say, moods that change what it does (refusing, silence, revenge), proactive remarks, wisp-to-wisp memories: see `docs/wisp_companion.md`.
