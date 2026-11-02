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

    final Map<String, Integer> stacks = new LinkedHashMap<>();
    final List<Boon> curses = new ArrayList<>();
    int vitality;

    // the sums the events read
    double lifesteal, thorns, killHeal, killAbsorb, critChance, critMult = 1, firstStrike, lowHealth, taken, frag;
    boolean noHeal;
    int fireSecs;
    final List<Hit> hits = new ArrayList<>();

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
        for (Boon b : DelveData.boons()) if (stack(b) < b.max()) pool.add(b);
        List<Boon> out = new ArrayList<>();
        while (out.size() < n && !pool.isEmpty()) {
            int total = 0;
            for (Boon b : pool) total += weight(b, shift);
            int x = r.nextInt(Math.max(1, total));
            for (Boon b : pool) {
                if ((x -= weight(b, shift)) < 0) {
                    out.add(b);
                    pool.remove(b);
                    break;
                }
            }
        }
        return out;
    }

    private static int weight(Boon b, int shift) {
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
        lifesteal = thorns = killHeal = killAbsorb = critChance = firstStrike = lowHealth = taken = frag = 0;
        critMult = 1;
        noHeal = false;
        fireSecs = 0;
        hits.clear();
        for (Map.Entry<String, Integer> e : stacks.entrySet()) {
            Boon b = DelveData.boon(e.getKey());
            if (b != null) fx(p, b, e.getValue());
        }
        for (Boon c : curses) fx(p, c, 1);
        if (vitality > 0) attr(p, "minecraft:generic.max_health", "add", 2.0 * vitality, "vitality");
        p.setHealth(Math.min(p.getHealth(), p.getMaxHealth()));
    }

    private void fx(ServerPlayer p, Boon b, int n) {
        int i = 0;
        for (Boon.Effect f : b.fx()) {
            double v = f.v() * n;
            switch (f.t()) {
                case "attr" -> attr(p, f.attr(), f.op(), v, b.id() + ":" + i);
                case "lifesteal" -> lifesteal += v;
                case "thorns" -> thorns += v;
                case "kill_heal" -> killHeal += v;
                case "kill_absorb" -> killAbsorb += v;
                case "crit" -> {
                    critChance += f.chance() * n;
                    critMult = Math.max(critMult, f.v());
                }
                case "first_strike" -> firstStrike += v;
                case "low_health" -> lowHealth += v;
                case "taken_mult" -> taken += v;
                case "no_heal" -> noHeal = true;
                case "frag_mult" -> frag += v;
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
