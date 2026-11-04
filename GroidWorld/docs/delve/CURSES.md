# Delve curses, class mastery and the nine classes

Built 2026-11-04 on `claude/delve-curses-mastery` (0.171.0); the kits were redone in `KITS.md` (0.172.0). Builds on `OVERHAUL.md` (read it first; its owner corrections still win: no dash/Arts/flasks, plain words, no new screens without a mockup).
Audit result that started this pass: gear, boons, kits, Pacts, facets, deeds and Spoils already existed; the thin parts were **curses** (four stat trades, no severity,
no way off them but a rest) and **kits** (six classes with nothing to master). Party runs and more events were left alone by the owner's call.

## Curses (`boons.json` `curses`, `Delve.bargain`)

- **Severity** is the record's `rarity`: common = minor, rare = major, epic = dire. **Kind** is `tags[0]`: *toll* (a plain trade), *hex* (a rule bends), *edict* (a bargain for rewards).
- 14 curses. New effect `spoils_mult` (the payout, applied in `Spoils.paid` via `bonus`, floor -50%); new condition `when: per_curse` multiplies **any** effect by the curses held
  (so a curse like Spite, or a boon, scales with how cursed you are). Existing effects (`heal_mult`, `taken_mult`, `no_heal`, `frag_mult`, procs, crits) do the rest.
- **The altar** offers two curses (different severities where it can), each bound to a reward that grows with severity and is stated on the pedestal:
  minor = a boon; major = a rare-leaning boon + 20-40 Fragments (+10 a floor); dire (never on the first floor) = a relic pick + 40-80 Fragments.
- **Ways off a curse:** a rest lifts one (two with **Exorcist**), the full rest lifts all, the altar's **Cleanse** pedestal lifts the oldest for Fragments (Pact-priced). Declining is always free.
- **Exploiting curses** (unlock **Curse Lore**): Brand of Ash (+12% damage per curse), Warded Pact (take -8% per curse), Debt Collector (+20% Fragments), Hex Drinker (kills heal), Scapegoat (speed);
  with `penitents_chain`. Five curses at a clear is a goal.
- Curses, boons and curios share one rule engine, so a curse that bleeds on crits feeds a bleed build, a no-regen curse pairs with kill-heal boons, and so on.

## Classes and mastery (`classes.json`, `deeds.json`, `Classes`)

Nine classes now: Warrior (free), Ranger, Berserker, Duelist, Pyromancer, Bulwark and three new ones, all built from existing mechanics and vanilla items (kit entries not installed are skipped):
**Stormcaller** (shock on hit, shocked foes take more; lean Spark; 120 Points), **Gambler** (big crits and Fragments, take more; lean Mind; 100), **Alchemist** (consumable kit, healing +25%; lean Tide; 90).

**Mastery** is two goals per class, so a class gives a reason to replay it and **widens** rather than inflates:
- **Mastery I** (3 clears as the class): its **signature boon** can now be drafted (`unlock: mastery_<id>_1`, epic, family = the class's lean).
- **Mastery II** (8 clears): a small **second passive** (`classes.json` `mastery`, applied in `Build.apply` when `mastery_<id>_2` is owned), e.g. Ranger +15% to far foes.
Signature boons: Veteran's Stance, Longshot, Bloodrage, Riposte, Pyre Walker, Fortress Heart, Chain Storm, Loaded Dice, Second Brew.

## Persistence and multiplayer

Nothing new is stored: counters (`clears.class.<id>`, `cursed5_clears`) and grants live in the player's own `Remembrance.Record`; curses live on the run's `Build`, which the Journal already
strips and restores. The run is solo, so one player's curses or grants never touch another's record.

## Tests and not verified

`CurseMasteryTest` (every curse has a severity, a kind and an upside; every class has mastery, ranks granted by goals, and every unlock a boon waits on exists), plus `BoonWebTest`/`BoonTagsTest`
(new effect and condition names) and `DelveContentTest` (no repeated icons). **Not verified in the game client:** the altar pedestals with three severities, Cleanse, the new classes' kits,
and the mastery boons showing in a draft; they were built against the existing pedestal/relic-pick code paths and unit tests only. Walk an altar room before relying on it.
