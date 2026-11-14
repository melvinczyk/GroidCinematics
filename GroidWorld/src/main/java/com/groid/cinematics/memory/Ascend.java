package com.groid.cinematics.memory;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.scores.PlayerTeam;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * A memory boss's Ascended form (docs/delve/MEMORY_HALL.md): the same boss, harder and sharper, never new moves. More health and damage (through
 * {@link Duel#begin}), quicker on its feet, and shorter gaps between its own moves: a boss that keeps its moves' cooldowns in one place scales them with
 * {@link #gap} (the Legendary Bosses); the rest have their countdown fields named as cooldowns run faster ({@link #tick}). It glows violet.
 */
public final class Ascend {
    public static final String TAG = "groid.ascended";
    public static final double HEALTH = 1.75, DAMAGE = 1.4, ARMOR = 6;
    /** Gaps between moves: this share of the original. */
    public static final double GAPS = 0.6;
    private static final UUID SPEED = UUID.fromString("5b1f3f0e-6a1c-4c0e-9a51-a5ce0d000001");
    private static final String TEAM = "groid_ascended";

    private static final Map<Class<?>, List<Field>> COOLDOWNS = new HashMap<>();
    private static final Map<LivingEntity, int[]> LAST = new WeakHashMap<>();

    private Ascend() {}

    public static boolean is(LivingEntity e) {
        return e.getTags().contains(TAG);
    }

    /** A move's cooldown for {@code e}: shortened when it is Ascended. */
    public static int gap(LivingEntity e, int ticks) {
        return is(e) ? (int) Math.round(ticks * GAPS) : ticks;
    }

    /** Makes {@code boss} Ascended: tagged, faster, glowing violet. Its health and damage are fixed by the duel. */
    public static void apply(LivingEntity boss) {
        boss.addTag(TAG);
        var speed = boss.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(SPEED, "groid ascended", 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL));
        var kb = boss.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null) kb.setBaseValue(Math.max(kb.getBaseValue(), 0.6));
        boss.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 60 * 30, 0, false, false));
        if (boss.level() instanceof ServerLevel level) {
            var board = level.getScoreboard();
            PlayerTeam team = board.getPlayerTeam(TEAM);
            if (team == null) {
                team = board.addPlayerTeam(TEAM);
                team.setColor(ChatFormatting.LIGHT_PURPLE);
            }
            board.addPlayerToTeam(boss.getStringUUID(), team);
        }
    }

    /** Every tick for an Ascended boss: its cooldown countdowns run half again as fast (one extra step every other tick). */
    static void tick(LivingEntity boss) {
        List<Field> fs = COOLDOWNS.computeIfAbsent(boss.getClass(), Ascend::cooldowns);
        if (fs.isEmpty()) return;
        int[] last = LAST.computeIfAbsent(boss, b -> new int[fs.size()]);
        boolean even = boss.tickCount % 2 == 0;
        for (int i = 0; i < fs.size(); i++) {
            try {
                Field f = fs.get(i);
                int v = f.getInt(boss);
                if (even && v > 1 && last[i] - v == 1) {                       // counting down: one step more
                    v--;
                    f.setInt(boss, v);
                }
                last[i] = v;
            } catch (IllegalAccessException ignored) {}
        }
    }

    private static List<Field> cooldowns(Class<?> c) {
        List<Field> out = new ArrayList<>();
        for (Class<?> k = c; k != null && k != LivingEntity.class; k = k.getSuperclass())
            for (Field f : k.getDeclaredFields()) {
                String n = f.getName().toLowerCase(java.util.Locale.ROOT);
                if (f.getType() != int.class || Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) continue;
                if (!(n.contains("cooldown") || n.endsWith("cd") || n.contains("cd_"))) continue;
                try {
                    f.setAccessible(true);
                    out.add(f);
                } catch (RuntimeException ignored) {}
            }
        return out;
    }
}
