# What the Wisp knows (data files)

All under `src/main/resources/assets/groidcinematics/qa/`, parsed by `WispQA` (Q&A pools) and `WispKnow` (worn/held items, nearby mobs, dimensions). Edit text, not code.

- `wisp_qa_*.txt`: `=pool`, `?` question, `n:`/`s:`/`k:` answers (neutral / annoyed / adores). Matching is by rare shared words; every pool's subject words also get ~50 generic "tell me about X / what's the deal with X" forms at load, only for the pool named for the subject (e.g. who_is_azazel), so files do not spell those out. ~2,900 questions in ~600 pools, ~190 KB, about 65 KB gzipped, plus what the jar compresses.
- `wisp_items.txt`: `=group`, `@ wear|hold|any`, `~ id fragment`, `n:/s:/k:`. Spoken once per group per player per game hour and a half, through `remarkAs(quips)`.
- `wisp_mobs.txt`: `=group`, `~ entity id fragment`, lines. Spoken when one is within 22 blocks, once per 12 game minutes per player.
- `wisp_dims.txt`: `=group`, `~ dimension id fragment`, `e:` entering, `i:` idle, `w:` warning.
- Player toggles (stop highlighting, warnings, comments, lore hints, chatter, pickups, healing) are `WispBrain.pause` keys; `/wisp` settings readout via "what settings do you have". Favour cooldowns scale with regard (`WispFeelings.cooldownFactor`: x0.85 adored, up to x5 when it has had enough).
- Highlighting (`WispBosses`): ordinary mobs only, within 32 blocks, never bosses or minibosses, exactly as the pack lists them (entity tags groid:bosses, groid:minibosses, groid:all_bosses, plus forge:bosses).
- Stash (`WispStash` + `Wisp.Task.STASH`): it flies to the player, takes the movable stacks, carries them chest by chest (lid opens/closes), puts them in, flies back with any leftover. Only chests the player placed (or opened outside any structure), never Lootr or loot-table chests, never inside a generated structure unless the player placed it there.
