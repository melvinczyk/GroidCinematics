# The Wisp as a companion (0.47.0)

No LLM. Everything the Wisp says is written: `assets/groidcinematics/wisp_lines.txt` (feelings, memory, moods) and `wisp_lines_world.txt` (errands, proactive remarks, banter), loaded by `WispLines`. Each `=section` has `n:` / `s:` / `k:` lines (neutral / cold / warm), plus the Q&A pools in `qa/` (`wisp_qa_talk.txt` is small talk). How messages are understood is in `wisp_understanding.md`.

## Abilities
- **Sort / put away** (`WispStash`, intents SORT and STASH): "sort my stuff", "sort my inventory", "put my stuff away" all mean the same: the main pack (slots 9-35) goes to their own chests within 24 blocks. Each stack goes to the chest that already holds that item, else to a chest whose stacks are at least half of its kind (a shared narrow item tag, at most 300 members: logs, ores, ingots...; or the same non-vanilla mod: Apotheosis gems with gem dust). A chest needs 3+ stacks to have a theme. Items carrying data (enchanted books, gems, potions) only go where that same item already is. Hotbar, gear, food, named things and shulkers stay. "Sort this chest" still tidies the chest they look at (`WispSort`).
- **Put back** (`WispUndo` reads, `WispStash.putBack`, intent PUTBACK): every fetch from a chest is logged (15 min). "Put it back" returns it to the chest it came from; "put my gem dust back / away", "return the iron" stores that thing (from the fetch log first, then where it belongs, else the nearest chest with room). Carried by the stash trip, so "undo" takes it out again.
- **Nevermind** (`WispUndo.nevermind`, intent UNDO slot `last`): "wait nevermind", "cancel that", "scratch that", "I changed my mind" take back the last thing within 5 minutes: a junk entry comes off, a fetch goes back, a put-away comes out, a colour changes back; else the job under way stops.
- **Give** (`WispGive` + `Wisp.Task.DELIVER`): "give Nate my diamond sword" / "send 5 iron to Sam". The item is taken from the giver; the Wisp flies it over (and slips ahead, any distance) and says "{from} is giving you {item}" in a bubble and in the recipient's chat. Any distance, **same dimension only** (a message, "tell Carter...", the same). If it can't hand the item over (player gone, in another dimension, too long), it brings it back. If the recipient's inventory is full, the item lands at their feet.
- **Knowledge** (`WispAsk` reads the question, `WispKnowledge` answers from the game's own data, so modded content is covered). Only cheap lookups: nothing is indexed in the background.
  - mob drops: the loot table, rolled 40 times as if the player killed it
  - enchantments: a description mod's text if installed, else built-in vanilla lines
  - what an item is used for (recipes), how to get it (its recipe)
  - mob health, damage and armour
  - Cut in 0.45.0 for cost: "what drops X" / which chests have it (a loot index rolled every tick after start-up), "where does X spawn" (biome and structure scans), "can I beat X" and best-gear comparisons.
- **Worked out** (`WispCalc` reads, `WispReason` answers; arithmetic only): sums ("what's 27 times 64", "20% of 300", "square root of 81"), stacks ("how many stacks is 300 ender pearls": the item's own stack size), storage blocks ("how many blocks is 100 iron ingots"), Nether/Overworld coordinates ("my nether coords", "800 -1200 in the nether"), and the way to coordinates ("how far is 100 64 -300").
- **Several requests at once** (`WispContext.split`): "sort my inventory and then turn red", "where is my grave? what time is it". Split only where each side alone is a clear request; a plain "and" also needs two different requests ("bring me iron and gold" stays one fetch). The first is done now, each next one when the Wisp is free and has finished speaking (`WispMind.drain`). Anything new said drops the rest.
- **Chores it learns** (`WispRoutine`): each sort of the inventory, sort of a chest or "put my stuff away" that works is remembered by place (spots merge within 16 blocks). After 3 at a spot, walking back to it (from 24+ blocks away) with something to do makes it ask ("Sort your stuff? Yes or no"); a plain "yes" does it. A no snoozes the spot for 2 hours; three noes and it stops offering there. It only asks, never acts alone.

## Memory (`WispMemory` reads, `WispRecall` keeps, on the player as `GroidWispMem`)
- **Told:** name ("call me ..."), favourites, likes and dislikes, pets, "I'm a ...", goals. The name is used everywhere `{me}` appears. Up to 6 of each kind are kept.
- **Events:** said they love it, offences, boss kills, deaths, gifts, grief.
- "What's my name", "what's my favourite food", "do you remember my dog", "what do you know about me" recall it.
- "Forget what I told you" (or "forget my name") forgets what they told it, but keeps the events.
- Brought up unprompted at most once an hour (`mem_*` lines). When the player comes back after hours or days, it welcomes them back (`back_*`).
- **Through death:** a death very nearly wiped it: Forge copies only the vanilla player-persisted tag back on respawn, so every `GroidWisp*` key -- its memory and feelings, its colour and name, where it was following to -- is copied across by hand in `PlayerEvent.Clone`; dying does not make it forget them, nor reset its colour.

## The heart (`WispHeart`, `wisp_lines_heart.txt`)
How it feels moves slowly: every effect here is a point or two at most, so warmth and coldness build over an evening.

Regard falls in bands that shadow five states: strongly liked (76+), liked (26+), neutral (-25..25), disliked (-26..-75), strongly disliked (below -75). The wisp's own temper uses six (`WispFeelings.Tier`: adores 76+, friendly 26+, neutral -25..25, cool below -25, hurt below -50, fed up below -75), splitting the disliked stretch in two; the heart uses seven for thanks (very fond 76+, fond 50+, a little fond 26+, neutral, a little cold below -25, cold below -50, done below -75).

**Thanks.** After it does something they asked, it would like a thanks, but not every time, and less for small things. Each request weighs (`WispHeart.weight`): a real job (fetch, put away, sort, deliver, "heal me" and other favours, an emergency, a trick, a colour, a timer, a guided trip) 1; looking something up (where a thing is, a place, a recipe, the way home or to a grave, a fact) 0.5; a plain question ("is there a creeper", "what time is it", "where am I", "how am I doing") 0.25. Unthanked weight it lets build before it minds: neutral 3; a little fond, fond, very fond, a little cold 2; cold and done 1. So a neutral Wisp minds after three unthanked jobs, or a dozen unthanked questions. Done with them, it also wants a sorry for the missing ones (a thanks gets "Where's the sorry?"). When it minds, regard slips 1 (1.2 cold, 1.5 done) and it says so in its own words for that band (`nothanks_*`). A request counts as unthanked 120 s after it is finished, or as soon as another is asked for. Every thanks gets a reply for its band (`thanks_*`, 15 each), but only a thanks it earned lifts regard: work it did after being asked, or help it gave unasked (`thanks_auto`, a heal, a cure, a caught fall, and it counts most) -- and only said within **15 s** of that work finishing (since 0.61.0; it was 4 minutes for a job and 90 s for unasked help), so a thanks minutes late is a thanks for nothing. Saying thanks when nothing is owed (or too late) earns nothing and a puzzled answer (`thanks_nothing`: "For what?", "Thanks. For what, exactly?"); the owed job is spent with the thanks, so a second "thank you" does not count again.

**Treats.** Each request adds its weight to what it is owed. From 10 it hints now and then (`treat_hint_soft`: "Cookies are nice"); from 18 it grumbles (`treat_hint_hard`: "I feel like I deserve a cookie", "Helvar would have given me a cookie") and each further job costs half a point. A treat clears it. One given before it hinted is a surprise: more regard and its own reply (`treat_unprompted`).

**Repeats.** The same kind of words again and again count for less, then for nothing. Kind words ("I love you", praise): the first fully, the second half, then nothing. Rude ones: full, 0.8, 0.6, 0.4, 0.2, then nothing (it takes hurt to heart more readily than praise). Ten quiet minutes and they count fully again. Past the window it says so ("Mhm. You're very sweet. Also very repetitive", "Same words, less sting").

**Gossip.** When two wisps meet, each tells the other how its player treats it, and each takes a fifth of that in: what a wisp thinks of other players (`GroidWispRapport` on the player) is what their wisps have said. It shows when they come near ("{name}'s wisp says they never say thanks. Just saying.") and when asked "what do you think of {name}" (`op_rapport_*`).

**Its face.** Fond or very fond: happy ^ ^ eyes, and it bursts in with a big bounce, hearts, sparkles and a little fanfare. Cold or done: narrowed, lidded eyes and a small mouth, and it swells in slowly, with a low chime and a droop. Otherwise its usual face (`tools/gen_wisp_faces.py` draws the `_happy` / `_sad` textures from every colour).

## Feelings (`WispAffect`)
- Emotional sentences are read as feelings, not commands: love, praise, thanks, missed, cold toward the Wisp; sad, grief, happy, proud, scared, tired, bored, angry, lonely about the player.
- "I had a really bad day" is sadness, not rudeness. "My dog died" is grief, not lore about the hound.
- Wordings the cues miss reach the brain, which has feeling prototypes in its index.
- Effects:
  - love, praise and thanks raise regard
  - sad, grief, lonely or scared make it stay close longer
  - cold words wound it

## Opinions and "it" (`WispView` reads, `WispOpinion` answers, `op_*` lines)
- **Of the player** ("what do you think of me", "do you trust me", "am I annoying", "are you mad at me", "are we friends", "how good am I"): by its regard tier, plus one remembered reason (a boss beaten, a gift, a run of deaths, an offence it still holds, hours together, or that they are new).
- **Of "it" / "that"**: the topic is the last mob, boss, player or lore topic named in their words or fought; else the nearest boss within 64 blocks; else what they look at. A boss gets a worried answer (`op_boss`, `op_boss_beaten`), a hostile mob a wary one, a harmless one a fond one.
- **Of here** ("do you like my base", "what do you think of this place"): builds, the view, the biome, a cave, the Nether, the End.
- **Of something named** ("what do you think of Nate", "...of the Wither"): another player, or a mob; anything else goes to the written Q&A.
- The topic also lets a question lean on the last one: "what does it drop" after blazes came up is "what does a blaze drop".
- The Q&A no longer answers a question with a pool about another subject ("what do you think about me" used to match the Helvar pool): a pool question naming a subject the sentence does not is marked down.

## The moment (`WispSituation`)
- "How are you" and greetings notice the moment some of the time: hurt, fighting, hungry, the Nether, the End, a cave, night, a storm, rain, dawn (`howru_*`, `hi_*`).
- "What should I do" answers what they need most first (heal, eat, sleep at night, empty full pockets, mend nearly broken armour), then the next boss or something to try (`advice_*`).

## Moods into behaviour (`WispMoods`)
Regard and grudge live in `WispFeelings`. Behaviour by tier:

| Tier | What it does |
|---|---|
| Cool | Ignores a quarter of chatter (jokes, tricks, small talk). Sometimes mutters as it works. |
| Hurt | Turns down most chatter. Grumbles half the time as it works ("I'll do it. I'm still sore, though."). Heals or cures only half the time. Warns once that it will stop hiding them (`revenge_warn`). |
| Fed up | Turns down all chatter, and goes silent for it ("...") until an apology. Still does every request, always with a grumble. Stops healing. |

Since 0.46.0 a cold Wisp never refuses or ignores a request (errands, answers, help): an assistant that sulks was useless. Its mood shows in what it says (`WispMoods.grumble`), what chatter it answers, its healing and its cooldowns. Tier changes are announced as they happen (`bond_*`, `tier_*`).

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
| Taking items out of another player's chest (counted on open and close) | 1 |

Not offences: summoner scrolls (removed in 0.45.0). The Wisp cannot be hit at all (not pickable, not attackable, ignores explosions).

**Kindnesses:**
- breeding animals (+1), curing a zombie villager (+4), taming an animal (+2), giving another player something through it (+1)
- a gift (`WispMoods.present`): said ("here, have a cookie", "this is for you", "I brought you a flower": the thing named from their inventory, else what they hold, else what they dropped near it in the last 30 s), or tossed to it (dropped while looking at it, within 6 blocks). Flowers, glow berries, cookies, cake, glowstone, amethyst, diamonds, and any mod's treats by name (candy, sweets, pie, chocolate, honey, berries, banshee powder, glowing and soul things). Once every 10 minutes (6 when it adores them) it takes one: +3, a little dance, and it counts as an apology. A dropped thing it doesn't want: "Thanks, but I don't want that", left on the ground. (Right-clicking still works, but it floats beside them, so it rarely can be.)

## Director (`WispDirector`)
Unprompted remarks, each with its own long cooldown, all through `Wisps.remarkAs` (so "stop commenting" and sulking silence them):
- **Readiness:** a periodic "are we ready?" check, in place of remarks about the hour or the weather — they fight everywhere, at any time, so nothing about night, sunrise, storms or sleep.
- **Places:** a biome it hasn't seen them in, a spawner nearby
- **Danger:** Bad Omen, a raid, freezing in powder snow, a worn elytra, a skeleton drawing on them, carrying lots of diamonds or netherite
- **People:** a friend badly hurt or killed nearby, being the only one online
- **Activities:** a trade, an enchantment, a brew, a catch
- **Them:** 2+ hours of play, dying 3 times in 30 minutes (`wisp_worried`)
- Occasionally something they told it.

## Wisp-to-wisp
Two players near each other is enough: whatever their players have them set to -- fond, sent away, even switched off -- the wisps come out to talk, raised for the chat if they are not already out and left to drift off again when the exchange is done. A wisp mid-task or mid-sentence is not interrupted. `WispBanter.memoryScript` (40% of meetings): the wisps trade what they remember of their players (`ban_*`: likes, both like the same thing, hates, pets, goals, real names, "mine said I mean a lot to them", an offence it hasn't forgotten, a run of deaths, a boss). A wisp whose player has hurt it gets comforted (`ban_hurt`).

## Learning (`WispLearn`)
A "yes" to its "Did you mean '...'?" turns that wording into a phrasebook phrase (server-wide, `config/groidcinematics_wisp_learned.txt`), so next time it just acts. Drastic requests (stash, go away, settings...) need two yeses. A "no" means it never asks that guess about those words again. The file is plain text: an operator may edit or delete it (restart to reload).

## Body
The Nether Expansion wisp's model, texture and idle animation as its keyframes have it (a quick 1-pixel bob, the body tilting round a slow square, the tail flame stretching to 1.3x and settling); the tail does not spin. Below it sheds the Nether Expansion's own wisp motes when that mod is installed and it is its own colour, else its flame colour, drawn where the body is drawn; in battle mode it always falls back to the flame, dark red.

## What's around (`WispScanAsk` reads, `WispScan` answers)
"Is there a creeper around", "any mutant skeletons?", "how many zombies are near me", "is the Wither around", "any bosses nearby", "what mobs are around", "threat report" / "sitrep". Names are matched exactly (display name or id, modded too), or as a class: bosses, minibosses, monsters, animals, players. Count, distance and direction; the nearest few ordinary mobs are lit up. Bosses and minibosses are only named (96 blocks), never lit up. The threat report puts bosses first, then hostiles by kind, then Helvar's army.

## Junk (`WispJunkAsk` reads, `WispJunk` acts; on the player as `GroidWispJunk`)
"Stop collecting rotten flesh", "I don't want to collect seeds", "remove the dirt from my inventory", "bones are junk". What they carry of it is dropped at their feet once; after that, walking over it does not pick it up. Crouching over it does. Only ground pickups are stopped: chests, crafting, commands and the Wisp's own fetches are never affected, and its sweep after a kill leaves junk. "What's on my junk list", "bones aren't junk anymore", "clear my junk list". Saying just "junk" (or "trash") opens the junk screen: click an item to declare it junk, click it again to keep it. Every 30+ minutes at a quiet moment it checks one entry: first one they keep crouching to take ("take it off the list?"), then one not met in 3+ hours of play ("still junk?").
**"Clear my junk"** (also "dump/empty/get rid of/throw out my junk", "empty my trash") is `Act.PURGE`: it throws out whatever they carry that is on the list (dropped at their feet, held up first) and leaves the list alone. Wiping the **list** has to say so: "clear my junk list", "reset the junk list", "nothing is junk". A bare **"wisp sort"** (or "sort", "sorting") is always the inventory sort (`SORT`/inventory); "sort my chests" is still the chest sort, and "what sort of..." is not a command.

## Places (`WispPlaces`)
Home is the busiest chore spot (3+ sorts or stashes nearby), else the bed. Where a boss fell is remembered. Coming back after 3+ minutes away (64+ blocks): "Home sweet home", "This is where you beat the Wither" (per place every 2 hours, any at most every 5 minutes). "Take me home" with no bed guides to the base.

## What it can't know yet (`WispLoreGate`)
End things (the Obliterator, the Pursuer, the Ender Guardian, the Void Worm) are unknown until the player has entered the End; the Nether's old powers (Ignis, the Monstrosity, the Hadean Enforcer, the Ur-Ghast, the Sanctums) until the Nether. A beaten boss is always known. Idle chatter sometimes lets slip one line of lore (`lorewhisper_*`, from the lore bible; off with "no lore hints"): about a beaten boss, a visited dimension, or -- as it grows used to them -- about the sort of thing they keep meeting. Undead and the broken cycle come early; the Nether's own shapes and the deep, dark things after the Nether or a descent below y=0; the raiders, ruined constructs and oaths of the leftovers once a couple of bosses are down; mutants and cataclysm horrors after three; the papons and the look of somewhere tended after the End; and the deepest tellings only for one who has felled Helvar.

## Body language and tricks
Emotes (`Wisp.emote`: spin, twirl, flip, nod, shake, hop, bounce, wiggle, look about, droop) are synced and drawn by the renderer. Left idle and quiet, it fidgets every 35-95 s (droops sleepily at night). Replies gesture: a hop for hello, a nod for yes, a shake for no, a wiggle for thanks, a twirl for a laugh. Tricks: flip, spin, dance, sing, wave, bow, fireworks, jig, waltz, disco, breakdance, figure eight, hop, zoom, juggle, high five ("dance" picks one of the dances). The idle is the Nether Expansion's at half pace and gentler tilt.

## Warnings
Anything it takes from them (a fetch, a put-away, a gift, junk) is held up big over its head so everyone can see what it is. It faces them while it does a trick.

Urgent warnings (creeper, drowning, the Warden, a ghast, his riders, hosts and a host mustering: everyone within earshot of the horn...) put it right in front of the player's face with one short line (the first sentence) in red, then it goes back.

## Battle mode (`WispBattle` reads and keeps it, on the player as `GroidWispBattle*`; lines in `wisp_lines_battle.txt`)
"Wisp, battlemode" / "battle mode" / "combat mode" / "escort mode" / "guard mode" / "ready for battle" / "protect me" turns it on; "battlemode off" / "turn off battle mode" / "stand down" / "stop" turns it off (a stand-down also keeps it from taking the initiative for 5 minutes). "Is battlemode on", "battle status" says how it stands.

It takes the field on its own only when both are true: they are **in** the fight -- a blow landed on a hostile or taken from one, not merely stood next to it -- and it is a real one, a swarm (8+ hostiles inside a 10x10 footprint, a little above and below) or a boss/miniboss within 24 blocks. A quiet crowd standing nearby, or one zombie that clipped them, never brings it out. Once it is on, it stays while the fight lasts -- blows still traded, the swarm still there, the boss still alive -- and stands down soon after the odds thin out or they walk away, never merely because one hostile is somewhere nearby; and it stands down by itself even after a battle mode they called by hand, once the quiet has held (12 s after a fight, a minute after a quiet ready-up). It marks the nearest threat and calls the nearest one out when that changes -- a new nearest, or more or fewer on them -- then only every 20 s while nothing has, so a mob in its death throes is never called out again: what it is, which side (ahead/behind/left/right), and how many are on them. Between calls, every 24 s or so, it keeps up a low line of its own (`battle_banter`, or `battle_hurt` when they are below half): not a threat call, just company. While in battle it spends its aid the moment health drops below 60% and watches their food bar -- but on its ordinary cooldowns, like everything else it does, so battle mode is no endless regeneration. It does not fight: it looks, marks, calls and mends. Its look changes for the duration: the ordinary face is kept and the dark-red war body (`textures/entity/wisp_red_battle.png`) is laid over it and **cross-faded** in and out over 12 ticks with a small swell, while the glow shifts from its ordinary eyes to the red `wisp_glow_battle` face. In battle every message is taken as meant for it -- no "wisp" needed, so "food" or "heal" is enough -- and it answers with a single short line (`reply` caps it at one while the war face is on); a thank-you gets `battle_thanks` ("I appreciate it -- but we have things to do") and no job is owed or nudged. It is a lookout, not a porter: chores -- "sort my stuff", "bring me X", give-to, waypoints, tricks, a timer, tinkering with its colour or settings -- are turned down (`battle_no_time`: "Not now -- I'm watching the fight"), and the routine's own chore offers stay quiet until the war face is off.

**Reworked in 0.62.0.** *Activation:* a boss or miniboss that has **turned on them** (targeting within 28 blocks, blows or not), or a tough brute (80+ max health) after them, or 3+ hostiles after them while they trade blows or are under 70% health, or a swarm of 5+ packed round them while trading blows. *Exit:* it stays only while the fight is **live** -- blows traded in the last 8 s, a boss or 2+ hostiles still *targeting* them. A boss that has not noticed them, a sleeping crowd or a mob farm no longer holds the war face; after a real fight it relaxes 4 s after the 8 s fight window closes, and a battle mode called by hand with nothing to fight runs out after 25 s of quiet. *Marking* includes bosses in battle (`WispBosses.markInBattle`).

**Spelling and terse calls** (`WispBattleTalk`, pure text). `canon` puts battle mode right before anything reads it (applied in `WispTalk.parse`, `WispHearing`, `WispMind.hear1` and `WispBattle.answer`): "battel mood", "bottle mode", "paddle mode", "battlemoad", "batle mode", "gaurd mode", "escourt mode", "combat moed" all become "battle/combat/guard/escort mode"; a real word near it ("bottle", "battery", "battled") is left alone unless "mode" is beside it. On/off words are read through slips too ("of", "dissable", "disabel"). **In battle**, a terse call needs no name and no exact word (`WispBattleTalk.quick`, run first in `hear1`): *heal* ("heal", "heel", "hill", "health", "hurt", "need healing", "help") spends its aid now (`WispGifts.aid` at under 85% health, else "you're fine"; if on cooldown it says how many seconds); *mark* ("mark", "mock that", "park it", "ping", "target", "mark the boss") glows what they look at, else the nearest threat, bosses included, with a 3 s gap. Item swaps accept slips ("sheild", "purl", "toten", "enderpearl" misspelt; `WispSwap.fuzzy`).

**The automatic part can be turned off** (`GroidWispBattleAuto`): "auto battle mode off" / "stop auto battle mode" / "disable automatic battle mode" makes it a lantern again -- it will not take battle mode up on its own, though "battlemode" always works, and a manual battle mode keeps running as before. "Auto battle mode on" / "turn auto battle mode back on" gives it back; "is auto battle mode on" says which it is. While it is off, if a real fight starts (engaged, swarm or boss) it asks now and then (`battle_auto_ask`, its first ask about half a minute after they switch it off, then at most every 3 minutes): "yes" turns it back on and it steps in on the next tick, "no" leaves it be for a good while (`battle_auto_no`).

**Saving their life** (`WispSave`, `GroidWispSave*`): whenever their wisp is out (battle mode or not), when a blow would kill them and a totem is anywhere on them -- any slot of the pack or the hotbar, never in a hand, never asked for ("wisp totem" is still there for that) -- it spends that one totem itself, right where it lies: one off the stack, their hands untouched, and the vanilla save exactly (health back to one, the same three effects, the same pop on every client). Only a killing blow spends it: a wound leaves the totem alone, a totem already in a hand is vanilla's to use, and the damage no totem answers (`BYPASSES_INVULNERABILITY` -- the void, /kill) it does not answer either. It says so (`battle_saved`, "I just saved you, thank me later"). It remembers. Once the fight and the war face have passed, the thanks it wants is a **specific** one that names the save ("thanks for saving my life", "thanks for the totem", "thanks for keeping me alive") -- `saved_thanked`, and regard rises. A bare "thanks" does not count: it asks what for (`saved_what`, "For what? Do you remember?") and keeps the debt. In battle it waves thanks away entirely (`battle_thanks`) and the debt waits. If the quiet returns and they never name it, it takes it badly: the regard drops hard, a grudge sets in, and it says as much (`saved_spurned`). A death clears the debt rather than holding it against them.

**Quick-swap** (`WispSwap`): "wisp enderpearl", "wisp food", "wisp sword", "switch to my pickaxe" puts what they named into their hand -- always by trading places: the named stack comes to hand and whatever was in hand takes its slot (hotbar or pack alike), so nothing is ever spent or dropped. "Sword" means any hand weapon it can find (sword, blade, katana, saber, scythe, glaive, halberd, rapier, cleaver, spear, trident, mace), so a scythe comes even when asked for a sword. A totem is different: "wisp totem" puts it in the **off hand**, again by trading -- the off-hand thing takes the totem's old slot. It trades them on the spot and puffs a little `POOF` at itself to show it is done; in battle it says only `battle_swap_ok` ("{item}.") and stays out of the way. Shortcuts: food, enderpearl, water, gapple, totem, sword, pickaxe, axe, shovel, bow, shield, torch, potion, arrow, block, bucket, firework; any other carried thing can be named. A bare thing is a swap only when the sentence is short and is not a fetch ("bring me food" is still a fetch) or a question ("what is a netherite ingot" still answers).

## Where the hurt is coming from (`WispWounds`; lines in `wisp_lines_battle.txt` and `wisp_lines_care.txt`)
It keeps a short memory (two minutes, in RAM) of every blow landed on them -- what dealt it and how much -- so "what's been hitting me", "what keeps hurting me", "what's doing the most damage", "damage breakdown", "where is all this damage coming from" gets the biggest source and its share, with the runner-up named when it dealt 15% or more ("{top} leads with {pct}%, but {second} is close at {spct}%"). Mobs are named by their display name, players by theirs, and everything else by kind (falling, lava, fire, drowning, the void, explosions, hunger, magic, the cold...). The share is also folded into the death report: when more than one thing did the killing, the autopsy adds a line for it.

When a good effect that had real time left (more than 20 s seen) drops to its last 15 s, it says so once ("Your Strength is fading -- 9 seconds left"). Short pulses -- beacons, brief food buffs -- are left alone, and the whole thing follows the `warn` toggle in `WispBrain`.

## Cooldowns
Its unasked help rests between uses: a cure 90 s, a heal 60 s, an emergency aid 60 s; favours asked for have their own (`WispGifts.Gift`). All are multiplied by `WispFeelings.cooldownFactor`: x0.6 when it adores them, x0.8 friendly, x1 neutral, up to x5 when cold.

## Idle talk
Idle remarks are never repeated to a player within 45 minutes (`Wisps.idle`). Besides the dimension, their gear and the time, it remarks on who and what is about (`Wisps.company`, 20 blocks): other players by name, other wisps, their pet, villagers, an iron golem, a crowd of the dead, herds, water, lava, a high level.

## The army
"Where is the army", "is there an army nearby", "how far is the camp" (`WispScanAsk.army`, `WispScan.army`): the nearest of his hosts (distance, direction, whether it is coming for them or marching on a village, still a column or on the field), how many more, and the nearest war camp.

## Help
"Wisp, help" / "what can you do" puts every topic in their chat (once a minute at most) and says the short tour; "help sorting", "help junk"... says just that topic (`WispGuide`).

## Its spot
`/wisp spot left|right|side|ahead|height <blocks>|reset` is a server command stored on the player and carried by their Wisp: everyone sees each Wisp where its own player put it. (Before 0.45.0 it was a client setting applied to every Wisp you saw.)

## Who it is talking to
With other players within 20 blocks (32 on voice), an unnamed message only counts as said to the Wisp right after it spoke with them (20 s, 10 s with two or more others; 8 s on voice, and never among two or more others on voice), and must be a short, clear request. Its name always works. With nobody else about it stops guessing: if this player is the only one online, or they said it aloud and no other player is within earshot (32 blocks), any chat or voice message is taken as theirs (the Wisp still has to be out and listening). A message that starts like a question ("what bosses have we fought", "can you list them") is read as for the Wisp in a conversation even without a question mark.

## Following up
After it answered a count ("what minibosses have we beaten", "how many bosses have we fought"), a bare "list them / list them all / name them / which ones / the rest" re-opens it: the whole list, one line a rank, goes to your chat and a short line stays in its bubble. "List them" after a miniboss question lists the minibosses; "left"/"remaining"/"haven't" list what is left, otherwise the ones felled. "More" after "who's next" gives another hint.

## Voice
Whisper: clips shorter than 1 s used to be dropped by whisper.cpp; utterances are now padded to 1.5 s, trimmed and levelled, decoded with beam search, and primed with the pack's names, commands and online players. Pauses in voice activation within 300 ms (900 ms for a short start) join one utterance. `/wisp voice setup whisper base|small|medium|turbo` (small is the default; turbo is CPU-heavy).

## Testing
- Text only: `WispTalk --cases tools/wisp_cases.txt` (220), `WispUndo "..."` (nevermind / put back), `WispContext --cases tools/wisp_context_cases.txt`, `WispAffect "..."`, `WispMemory "..."`.
- `WispContext --splits tools/wisp_split_cases.txt` (several requests in one message), `WispView "..."` (opinion questions), `WispCalc "..."` (sums, stacks, coordinates).
- In game: `./gradlew runClient -Pautoshot=wispheart` shows the fond and cold faces and entrances, a dance facing you, thanks asked of a neutral Wisp, "I love you" wearing thin, and a treat held up. `/groid wisp regard <-100..100>` sets how it feels about you.
- In game: `./gradlew runClient -Pautoshot=wisplisten` replays a chat that went wrong (a swear, help, sort, put it back, junk and nevermind), sorting by theme, the army, a thanks and a treat.
- In game: `./gradlew runClient -Pautoshot=wispsmart` runs opinions, "it", the moment, sums, two requests in one, a gift, a learned chore offered and accepted, and close-ups of its body.
- In game: `./gradlew runClient -Pautoshot=wispcompanion` runs memory, feelings, both sorts, knowledge, a delivery, an offence, refusal and an apology. In autoshot runs every message's reading and reply is logged (`[wisp] heard ... / says ...`).
- In game: `./gradlew runClient -Pautoshot=wispminiboss` asks for minibosses and bosses ("where is the nearest miniboss near me": none in range, then the nearest few with distance and compass plus the pack's record of the closest), the miniboss roster count ("which minibosses are left", "how many minibosses have we beaten"), a bare follow-up ("can you list them all" gets the whole list to chat), a misspelling ("whayts up" is read as "what's up"), then shows `/wisp trace`. See `docs/wisp_knowledge.md` for what counts.
- Dev commands: `/wisp ask <text>` runs a message through it and prints the reading (`read '<text>' as INTENT slot='' (score)`); `/wisp trace [lines]` shows the last exchanges in chat. Add `-Pwisptrace` to a run (`./gradlew runClient -Pwisptrace`) to also write every exchange to the game log and `run/logs/wisp_trace.log`. `/wisp resync` (op) re-merges the pack's `kubejs/exported/boss_kills.json`. Also `/groid wisp reset` (forget feelings and memories for this player) and `/groid wisp give` (a delivery to yourself).
- Not covered in game: a delivery between two real players (needs two clients), and revenge reaching the envoy step.

**Names persist** (`WispNames`, world saved data `groidcinematics_wisp_names.dat`): what the Wisp calls a player ("call me Nick", `/groid wisp name <player> <name>`) is kept by UUID in the world as well as on the player, and put back onto the player at login (`WispRecall.syncName`) if their own data lost it. "Forget my name" clears both.
