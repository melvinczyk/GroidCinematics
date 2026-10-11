# The Wisp as a companion (0.44.0)

No LLM. Everything the Wisp says is written: `assets/groidcinematics/wisp_lines.txt` (feelings, memory, moods) and `wisp_lines_world.txt` (errands, proactive remarks, banter), loaded by `WispLines`. Each `=section` has `n:` / `s:` / `k:` lines (neutral / cold / warm), plus the Q&A pools in `qa/` (`wisp_qa_talk.txt` is small talk). How messages are understood is in `wisp_understanding.md`.

## Abilities
- **Sort** (`WispSort`, intent SORT): "sort my inventory" tidies the backpack (slots 9-35; hotbar, armour and off hand are left alone). "Sort this chest" tidies the storage the player looks at, else the nearest of theirs within 12 blocks. Same safety rules as stash: their own, never loot or Lootr.
- **Give** (`WispGive` + `Wisp.Task.DELIVER`): "give Nate my diamond sword" / "send 5 iron to Sam". The item is taken from the giver; the Wisp flies it over (and slips ahead over long distances) and says "{from} is giving you {item}" in a bubble and in the recipient's chat. Same dimension only. If it can't hand the item over (player gone, too far, too long), it brings it back. If the recipient's inventory is full, the item lands at their feet.
- **Knowledge** (`WispAsk` reads the question, `WispKnowledge` answers from the game's own data, so modded content is covered):
  - mob drops: the loot table, rolled 40 times as if the player killed it
  - what drops an item, and which chests have it: an index rolled a few ms per tick, starting a minute after the server starts
  - where a mob spawns: biome spawn lists plus structure spawn overrides, e.g. the fortress for blazes
  - enchantments: a description mod's text if installed, else built-in vanilla lines
  - what an item is used for (recipes)
  - mob health, damage and armour
  - how to get an item: recipe, drops, chests

## Memory (`WispMemory` reads, `WispRecall` keeps, on the player as `GroidWispMem`)
- **Told:** name ("call me ..."), favourites, likes and dislikes, pets, "I'm a ...", goals. The name is used everywhere `{me}` appears. Up to 6 of each kind are kept.
- **Events:** said they love it, offences, boss kills, deaths, gifts, grief.
- "What's my name", "what's my favourite food", "do you remember my dog", "what do you know about me" recall it.
- "Forget what I told you" (or "forget my name") forgets what they told it, but keeps the events.
- Brought up unprompted at most once an hour (`mem_*` lines). When the player comes back after hours or days, it welcomes them back (`back_*`).

## Feelings (`WispAffect`)
- Emotional sentences are read as feelings, not commands: love, praise, thanks, missed, cold toward the Wisp; sad, grief, happy, proud, scared, tired, bored, angry, lonely about the player.
- "I had a really bad day" is sadness, not rudeness. "My dog died" is grief, not lore about the hound.
- Wordings the cues miss reach the brain, which has feeling prototypes in its index.
- Effects:
  - love, praise and thanks raise regard
  - sad, grief, lonely or scared make it stay close longer
  - cold words wound it

## Moods into behaviour (`WispMoods`)
Regard and grudge live in `WispFeelings`. Behaviour by tier:

| Tier | What it does |
|---|---|
| Cool | Refuses favours a quarter of the time (`refuse_cool`). |
| Hurt | Refuses most favours (`refuse_hurt`). Heals or cures only half the time. Warns once that it will stop hiding them (`revenge_warn`). |
| Fed up | Refuses everything except stop/go/sorry/feelings. Stops healing. Goes silent: no chatter or remarks, answers "..." (`silent_*`). The silence lasts until an apology or regard recovers. |

Tier changes are announced as they happen (`bond_*`, `tier_*`).

**Revenge** (config `wispRevenge`, default on). Canon: the Wisp is not in Helvar's ledger and he doesn't know it exists. A Wisp pushed this far stops dimming its player:
- It only happens while the player is fed up, the grudge is at least 50, and there was an offence in the last 10 minutes; at most once every 20 minutes.
- First step: their heat rises by 10-19 (`revenge_heat`).
- At grudge 75 or more: one of his envoys is raised against them (`RogueSummon.summon`, `revenge_envoy`), at most once every 2 hours. Overworld and Nether only, as for all of his reach.
- When things are better again, it says sorry for it (`forgive_after`).

**Offences** (only seen while its Wisp is out):

| Offence | Severity |
|---|---|
| Killing a villager | 2 |
| Killing a wandering trader | 1 |
| Killing a golem that wasn't attacking them | 1 |
| Killing a tamed pet | 2 |
| Killing a baby animal | 1 |
| Killing an allay or a named axolotl | 1 |
| Hitting a player | 1 (once per 6 s) |
| Killing a player | 2 |
| Hitting its own Wisp or another player's | 1 |
| Taking items out of another player's chest (counted on open and close) | 1 |
| Using a summoner scroll | 1 |

**Kindnesses:**
- breeding animals (+1), curing a zombie villager (+4), taming an animal (+2), giving another player something through it (+1)
- a gift held out to it: right-click it holding a flower, glow berries, a cookie, cake, glowstone, an amethyst shard, a diamond... Once every 10 minutes it takes one: +3, and it counts as an apology.

## Director (`WispDirector`)
Unprompted remarks, each with its own long cooldown, all through `Wisps.remarkAs` (so "stop commenting" and sulking silence them):
- **Time and weather:** nightfall, sunrise after the night, thunder, a dark surface night with no light in hand, 3+ nights without sleep (phantoms)
- **Places:** a biome it hasn't seen them in, a spawner nearby
- **Danger:** Bad Omen, a raid, freezing in powder snow, a worn elytra, a skeleton drawing on them, carrying lots of diamonds or netherite
- **People:** a friend badly hurt or killed nearby, being the only one online
- **Activities:** a trade, an enchantment, a brew, a catch
- **Them:** 2+ hours of play, dying 3 times in 30 minutes (`wisp_worried`)
- Occasionally something they told it.

## Wisp-to-wisp
`WispBanter.memoryScript` (40% of meetings): the wisps trade what they remember of their players (`ban_*`: likes, both like the same thing, hates, pets, goals, real names, "mine said I mean a lot to them", an offence it hasn't forgotten, a run of deaths, a boss). A wisp whose player has hurt it gets comforted (`ban_hurt`).

## Testing
- Text only: `WispTalk --cases tools/wisp_cases.txt` (201), `WispContext --cases tools/wisp_context_cases.txt`, `WispAffect "..."`, `WispMemory "..."`.
- In game: `./gradlew runClient -Pautoshot=wispcompanion` runs memory, feelings, both sorts, knowledge, a delivery, an offence, refusal and an apology. In autoshot runs every message's reading and reply is logged (`[wisp] heard ... / says ...`).
- Dev commands: `/groidlore wispreset` (forget feelings and memories for this player), `/groidlore wispgivetest` (a delivery to yourself).
- Not covered in game: a delivery between two real players (needs two clients), and revenge reaching the envoy step.
