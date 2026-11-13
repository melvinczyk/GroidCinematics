# Frozen Prison wave: the Frostbound Prisoner and the Cellmaster (briefs, 2026-11-13, not built)

The first designs under the miniboss bar and colour rules in `docs/MOB_ART.md` (rules 19-27, "What a miniboss is"); the case for them is in
`docs/proposals/DELVE_MOB_ECOSYSTEM.md` (section 5: the Frozen Prison has two real minibosses and nothing that uses its prisoners). These are the
briefs MOB_ART asks for before any model: approve or change them, then Blockbench.

References: `frozen_wave/references.png` (both hosts as they ship, the Cataclysm art the new parts come from, the set palette).

**Lore** (canon, `lore/GROID_LORE_BIBLE.md`): the Frosted Prison was Maledictus's; Helvar bargained for it to store his undead, "the kept", and
filled it. The Prisoner is one of the kept still frozen in; the Cellmaster is their keeper. *The keeper is new flavour, not canon: approve it or
name another.* Neither is Maledictus (the set's boss).

**One family** (MOB_ART rule 27): both are Cataclysm draugr, the Prison's own mobs, so both keep the family's anchor: the dark iron helm with
its antler spikes, the rotted red-brown wrappings with ragged pale hems, the cyan eyes. The set palette adds black steel, rime grey and frost
at the edges.

---

## 1. Frostbound Prisoner (normal, melee; the set's "Prisoners" squad)

**Concept.** One of the kept, still half inside the block of ice it was frozen in, shuffling out of its cell.

**Host.** `cataclysm:draugr` (Java model, converted: `variant_kit` host `c_draugr`), render scale 1.0, hitbox about 1.1 x 2.0 while encased.

**Silhouette change.** Its torso and both arms are locked in a rough block of ice from hips to shoulders, arms pinned crossed inside it; the
head pokes out of the top, bowed; the legs are free. The block is not a box (rule 11): a 12x14x10 core crossed by a 14x12x8 and a 10x12x12,
with icicle teeth along its bottom edge (the hem, rule 8) and two or three shards jutting from the shoulders (mirrored). Three painted crack
stages on the block (shown by state: whole, cracked, splitting). Freed, it is the plain draugr silhouette with ice still clinging to its
forearms and shins, which tells you it was a Prisoner.

**Materials** (rules 19-21, 27). Dominant: the host's own rotted wrappings and iron, re-toned only toward the set (wrappings to a duller
red-brown, never a new hue), about half of what you see. Secondary: the ice, painted from the frost layer of Cataclysm's own
`frosted_stone_bricks` (its artist's frost: white over blue-grey, soft steps), cropped and nine-sliced onto the block, about a third.
Accent: the helm's iron. Glow: its own cyan eyes, nothing else (one point).

**Signature and answer.**
- Encased: slow (about 0.6x), takes a fifth of damage, attacks by shouldering into you with the block (a short shove, small damage).
- Fire (fire aspect, flame, burning, lava) or heavy blows (a hit of 8+) crack it: whole, cracked, splitting, then it **shatters** (shards
  burst, the ice-shard sound) and out comes a **feral** prisoner: fast (about 1.4x), fragile (what health it has left), a lunging two-swipe
  combo.
- Answer: break it when you are ready for it, or walk away from it. In a squad, the encased ones are a slow wall you can leave for last.

**Animations (12).** encased: idle (a sway, the head turning), shuffle walk, shoulder shove (wind-up, shove, recover), crack (a shudder at each
stage), shatter (the burst out, arms flung wide). Feral: idle, run, lunge combo (two swipes), hit, death; encased death (the block topples).

---

## 2. The Cellmaster, Keeper of the Kept (miniboss)

**Concept.** The gaoler of the kept, chained to the prisoners he guards: while they are kept, so is he.

**Host.** `cataclysm:royal_draugr` (Java model, converted: host `royal_draugr`; demoted from miniboss under the bar, so its body is free for
this). Render scale 1.5 (about 3 blocks tall; rule 26). The host's one-sided gold shield is hidden (rule 10).

**Silhouette change.** Taller, and longer: a black-steel coat to the shins over the Royal Draugr's frame, its hem ragged and frosted; a
collar yoke across the shoulders from which **three chains** run down his back and out across the floor (a centre one and a mirrored pair);
a ring of keys at each hip (a pair); a soul lantern hung at the centre of his belt; the antlered helm kept, with a black-steel crest
added. He walks hunched, the chains dragging behind.

**Materials.** Dominant: black steel, from Cataclysm's own `black_steel_block` faces (dark iron with its rivet border), about 60%. Secondary:
the Royal Draugr's own gold trim and red-brown wrappings, muted (rule 20: the source's gold stays as painted, but only on trims), about 30%.
Accent: frost on the coat's hem and the chains' upper edges. Glow: the lantern (soul cyan) and the eyes: two points (rule 7). Chain links
are Cataclysm's `chain_of_soul_binding` item sprite built as sprite-row cubes (rule 8), its soul purple re-toned to soul cyan and **unlit**;
the keys are its `strange_key` sprite the same way.

**Signature: the chains** (rules 22: the chains and the prisoners are the focal parts).
- The fight starts with **three Frostbound Prisoners**, encased, set round the arena, each chained to his yoke (tethers drawn as chains, the
  same tether code as the Gaol Carnager's).
- While any chain holds, **three quarters of every blow on him runs down the chains** into the prisoners' ice (a pulse of soul light along the
  chain, VFX not paint): hitting him slowly cracks them, hitting them directly is faster.
- A prisoner's ice breaks: its chain snaps, **he staggers** (the Delve's stagger: 3 s, blows x1.5), and that prisoner wakes feral.
- Last chain gone: **Unkept**. He tears the chains from his yoke and fights with them as a flail: faster, longer reach, no more shield.
- Answer: free them one at a time and kill each feral before breaking the next; or pour everything into him and face three ferals at once.

**Moves** (his own; a light BossKit layer on top only rarely, like the Draugr wave's `every=160`):

| move | tell | answer |
|---|---|---|
| chain sweep | he plants and swings the chains round him low (a ring of frost dust at ankle height) | jump it |
| lantern flare | he raises the lantern; it brightens over a second | look away or leave the cone: blindness and slowness |
| key cast | he flings a key ring at you; a ring of frost under you tightens | step out or be rooted 1.5 s |
| haul (Unkept only) | he winds a chain back over his shoulder | sidestep the line; it drags you to him |

**Distinct from the Gaol Carnager** (signature register, DELVE_MOB_ECOSYSTEM section 6): the Carnager chains *you* to *it*; the Cellmaster is
chained to *others*, and you choose when to break them.

**Animations (16).** intro (he lifts the lantern and the chains go taut), idle, idle looking at a prisoner, walk with chains dragging, run
(Unkept), chain sweep, lantern flare, key cast, chain snap stagger (one each for left, centre, right chain), Unkept (tearing the chains free),
flail combo, haul, hit, death (he falls to his knees, the lantern rolls).

---

## Build order once approved

1. Models in Blockbench (`tools/frozen_models.py`, registered with `bb_variants.py`): sheets beside their hosts (rule 24), symmetry check,
   `palette_check.py`, crack stages, then animations (`frozen_anims.py`), frames at start, strike, end. **Shown before any Java.**
2. Java on the wave-2 `Hosted extends Foe` base: tethers, damage redirected along chains, the shatter state; the Prisoner as a Frozen family
   (melee, cost 2) and the Cellmaster in the set's minibosses and guardians; `EncountersTest`.
3. In game: `-Pautoshot=delvefoes -Pdelvetheme=frozen`, a fight each, screenshots.

Credits: Cataclysm (L_Ender) art for both models and their parts goes in `docs/THIRD_PARTY.md` with the wave.

## Round 1 models (2026-11-13; approved briefs: keeper lore, 75% redirect, Cataclysm frost)

`tools/frozen_models.py` (`frostbound_prisoner`, `frostbound_prisoner_freed`, `cellmaster`), sheets in `frozen_wave/models_v1.png`. Symmetry
check clean, `palette_check.py` passes both. Not exported, no animations yet: shown first.

- **Prisoner**: block = core, wider shoulder slab, narrower hip slab, shoulder chunks; faces are the helm's calmest faces re-shaded light onto a
  new pale `glacier` ramp (a new `calm` style: smooth pick, steps 3-6), because Cataclysm paints no ice body; its frost (the frosted bricks'
  cap with see-through drips) caps the block. Crack stages: Minecraft's breaking overlay (stages 2 and 5) darkened blue on the big faces.
  Freed: ice cuffs on forearms and shins. The host's antlers are unequal: the larger one mirrored on both sides.
- **Cellmaster**: Royal Draugr neutral-posed; its one-sided gold pauldron gone, black steel pauldrons with a gold rim on both; black steel
  mantle, back and side coat panels (tails on their own bones), frosted hems; three chains of bright iron links down his back; strange keys at
  both hips; a soul lantern at the belt.
- **Known weak points to judge**: from a distance the chains read as stripes more than links; the keys' teal gem is busy beside the lantern
  (rule 22); from the front he is still close to the Royal Draugr (the coat is open there to show the family's wrappings); the block is
  still boxy from straight ahead.

## Round 2 (2026-11-13): the weak points fixed

`frozen_wave/models_v2.png`. Chains are open links now (four bars round a hole, front-on and side-on in turn, `link()`), hung clear of the
coat; the keys' teal gem and glints re-toned onto the sprite's own iron greys (`refs/cataclysm/strange_key_iron.png`), so the lantern is his
only cyan besides his eyes; the coat is closed at the front but for a gold-edged strip of the family's wrappings, with front tails on their
own bones and a high collar behind the head; the block has facets turned off its front and back, crystals leaning off its sides low and high,
and a bevelled top. Both now carry the Draugr's eye layer in the glowmask (Prisoner: eyes; Cellmaster: eyes and lantern). Checks: symmetric,
`palette_check.py` ok.
