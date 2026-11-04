package com.groid.cinematics.memory.delve;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** What a run has gathered: boons (with stacks) and curses, and the effects they add up to. */
public final class Build {
    record Hit(MobEffect effect, int dur, int amp, double chance) {}

    /** Bonus damage that needs a condition ({@code when}): burning, slowed, elite, wounded or surrounded. */
    record Dmg(String when, double v) {}

    final Map<String, Integer> stacks = new LinkedHashMap<>();
    final List<Boon> curses = new ArrayList<>();
    int vitality;
    /** The player's Remembrance unlocks: what the draft may offer (legendaries, duo boons, the Fallen's boons). */
    final java.util.Set<String> unlocked = new java.util.HashSet<>();
    /** The run's class (docs/delve/ROGUELIKE.md §10): its passive is always applied; the draft leans to its family. */
    Classes.Cls cls;

    // the sums the events read
    double lifesteal, thorns, killHeal, killAbsorb, critChance, critMult = 1, firstStrike, lowHealth, taken, frag;
    boolean noHeal;
    int fireSecs;
    double killBurst, critBurst, killHealBurning;
    // rule-changing effects (docs/delve/ROGUELIKE.md §6)
    int nthHit;                     // every nth blow sends a shockwave (0: none)
    double nthShare;                // its share of the blow, to foes within 3
    boolean nthFire;                // the shockwave ignites
    double eliteKillHeal;           // share of max health healed on an elite's death
    int markAt;                     // blows that make a mark burst (0: no marks)
    double markShare;               // the burst: share of the marked foe's max health
    double hurtNova;                // struck with absorption: it is spent, and foes within 4 take this x what was lost
    final List<Hit> onCrit = new ArrayList<>();
    int blows;                      // blows landed this run, for nth_hit
    final List<Hit> hits = new ArrayList<>(), onKill = new ArrayList<>(), onHurt = new ArrayList<>();
    final List<Dmg> conds = new ArrayList<>();
    private Map<String, Integer> tagCount = Map.of();
    int gearSig;

    private final List<Object[]> applied = new ArrayList<>();           // {Attribute, UUID} currently on the player

    int stack(Boon b) {
        return stacks.getOrDefault(b.id(), 0);
    }

    void add(Boon b) {
        stacks.merge(b.id(), 1, Integer::sum);
    }

    /** Boons that can still be offered, drawn by rarity weight; {@code shift} lifts the odds (rare rooms), {@code n} distinct. */
    List<Boon> draft(int n, int shift, RandomSource r) {
        List<Boon> pool = new ArrayList<>();
        for (Boon b : DelveData.boons()) if (stack(b) < b.max() && open(b)) pool.add(b);
        List<Boon> out = new ArrayList<>();
        while (out.size() < n && !pool.isEmpty()) {
            int total = 0;
            for (Boon b : pool) total += lean(b, shift);
            int x = r.nextInt(Math.max(1, total));
            for (Boon b : pool) {
                if ((x -= lean(b, shift)) < 0) {
                    out.add(b);
                    pool.remove(b);
                    break;
                }
            }
        }
        return out;
    }

    /** The families of the boons held. */
    java.util.Set<String> families() {
        java.util.Set<String> f = new java.util.HashSet<>();
        for (String id : stacks.keySet()) {
            Boon b = DelveData.boon(id);
            if (b != null) f.add(b.family());
        }
        return f;
    }

    /** True when {@code b} may be drafted: its Remembrance gate is owned and, for a duo, both families are held. */
    boolean open(Boon b) {
        String g = b.gate();
        if (!g.isEmpty() && !unlocked.contains(g)) return false;
        return !b.duo() || families().containsAll(b.needs());
    }

    /** A boon's draft weight, doubled for the class's family. */
    private int lean(Boon b, int shift) {
        int w = weight(b, shift);
        return cls != null && cls.lean().equals(b.family()) ? w * 2 : w;
    }

    private static int weight(Boon b, int shift) {
        if (b.duo()) return 40;                                          // a duo that is open is the point of holding two families: make it likely
        int w = b.rarity().weight;
        return shift > 0 && b.rarity() == Boon.Rarity.COMMON ? 0 : shift > 0 && b.rarity() != Boon.Rarity.LEGENDARY ? w * 2 : w;
    }

    /** Re-adds up every effect and puts the attribute modifiers on {@code p}. */
    void apply(ServerPlayer p) {
        for (Object[] a : applied) {
            AttributeInstance in = p.getAttribute((Attribute) a[0]);
            if (in != null) in.removeModifier((UUID) a[1]);
        }
        applied.clear();
        lifesteal = thorns = killHeal = killAbsorb = critChance = firstStrike = lowHealth = taken = frag = killBurst = critBurst = killHealBurning = 0;
        critMult = 1;
        noHeal = false;
        fireSecs = 0;
        hits.clear();
        onKill.clear();
        onHurt.clear();
        conds.clear();
        onCrit.clear();
        nthHit = markAt = 0;
        nthShare = markShare = eliteKillHeal = hurtNova = 0;
        nthFire = false;
        tagCount = Tags.count(p, this);
        gearSig = Tags.signature(p);
        for (Map.Entry<String, Integer> e : stacks.entrySet()) {
            Boon b = DelveData.boon(e.getKey());
            if (b != null) fx(p, b, e.getValue());
        }
        for (Boon c : curses) fx(p, c, 1);
        if (cls != null) fx(p, cls.passive(), 1);
        if (vitality > 0) attr(p, "minecraft:generic.max_health", "add", 2.0 * vitality, "vitality");
        p.setHealth(Math.min(p.getHealth(), p.getMaxHealth()));
    }

    private void fx(ServerPlayer p, Boon b, int n) {
        int i = 0;
        for (Boon.Effect f : b.fx()) {
            int k = f.tag().isEmpty() ? n : tagCount.getOrDefault(f.tag(), 0);     // strength: stacks, or the items held with the effect's tag
            double v = f.v() * k;
            switch (f.t()) {
                case "attr" -> attr(p, f.attr(), f.op(), v, b.id() + ":" + i);
                case "lifesteal" -> lifesteal += v;
                case "thorns" -> thorns += v;
                case "kill_heal" -> {
                    if ("burning".equals(f.when())) killHealBurning += v;
                    else killHeal += v;
                }
                case "dmg" -> conds.add(new Dmg(f.when(), v));
                case "kill_burst" -> killBurst += v;
                case "crit_burst" -> critBurst += v;
                case "kill_effect", "hurt_effect" -> {
                    MobEffect m = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(f.effect()));
                    if (m != null) (f.t().equals("kill_effect") ? onKill : onHurt).add(new Hit(m, f.dur(), f.amp(), f.chance()));
                }
                case "kill_absorb" -> killAbsorb += v;
                case "crit" -> {
                    critChance += f.chance() * k;
                    critMult = Math.max(critMult, f.v());
                }
                case "first_strike" -> firstStrike += v;
                case "low_health" -> lowHealth += v;
                case "taken_mult" -> taken += v;
                case "no_heal" -> noHeal = true;
                case "frag_mult" -> frag += v;
                case "nth_hit" -> {
                    int every = f.amp() > 0 ? f.amp() : 3;
                    nthHit = nthHit == 0 ? every : Math.min(nthHit, every);
                    nthShare += v;
                    if ("ignite".equals(f.effect())) nthFire = true;
                }
                case "nth_fire" -> nthFire = true;
                case "elite_kill_heal" -> eliteKillHeal += v;
                case "mark" -> {
                    int at = f.amp() > 0 ? f.amp() : 4;
                    markAt = markAt == 0 ? at : Math.min(markAt, at);
                    markShare += v;
                }
                case "mark_at" -> markAt = markAt == 0 ? (int) f.v() : Math.min(markAt, (int) f.v());
                case "hurt_nova" -> hurtNova += v;
                case "crit_effect" -> {
                    MobEffect m = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(f.effect()));
                    if (m != null) onCrit.add(new Hit(m, f.dur(), f.amp(), f.chance() > 0 ? f.chance() : 1));
                }
                case "hit_fire" -> fireSecs = Math.max(fireSecs, (int) f.v());
                case "hit_effect" -> {
                    MobEffect m = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(f.effect()));
                    if (m != null) hits.add(new Hit(m, f.dur(), f.amp(), f.chance()));
                }
                default -> { }
            }
            i++;
        }
    }

    private void attr(ServerPlayer p, String id, String op, double v, String key) {
        Attribute a = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(id));
        AttributeInstance in = a == null ? null : p.getAttribute(a);
        if (in == null) return;
        UUID u = UUID.nameUUIDFromBytes(("delve:" + key).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        in.removeModifier(u);
        AttributeModifier.Operation o = switch (op) {
            case "multiply_base" -> AttributeModifier.Operation.MULTIPLY_BASE;
            case "multiply_total" -> AttributeModifier.Operation.MULTIPLY_TOTAL;
            default -> AttributeModifier.Operation.ADDITION;
        };
        in.addPermanentModifier(new AttributeModifier(u, "delve", v, o));
        applied.add(new Object[]{a, u});
    }

    /** Takes every modifier off {@code p}. */
    void strip(ServerPlayer p) {
        for (Object[] a : applied) {
            AttributeInstance in = p.getAttribute((Attribute) a[0]);
            if (in != null) in.removeModifier((UUID) a[1]);
        }
        applied.clear();
    }
}
