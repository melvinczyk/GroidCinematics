package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryRealm;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.UUID;

/** Makes a {@link Director.Spawn} real: the entity, its depth scaling, its variant, an elite's name and traits (which {@link Fight} runs) and the room's mutator. */
final class Spawner {
    /** Tags on a delve elite (any elite, a guardian, a hunt's marked one) and on one that is warded just now ({@link Trait#WARDING}). */
    static final String ELITE = "delve_elite", WARDED = "delve_warded", REFLECT = "delve_reflect", ANCHORED = "delve_anchored";
    private static final UUID DEPTH_HP = id(1), DEPTH_DMG = id(2), VARIANT = id(3), VARIANT2 = id(4), ELITE_HP = id(7), ELITE_DMG = id(8), MUT = id(9);

    private Spawner() {}

    private static UUID id(int n) {
        return UUID.nameUUIDFromBytes(("delve:mob:" + n).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** The mob, or null when its type is not there. It targets {@code p} at once. */
    @Nullable
    static Mob spawn(ServerLevel level, BlockPos at, Director.Spawn s, int depth, @Nullable Mutator mut, boolean unquiet, ServerPlayer p, int mobLevel) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(s.entity());
        Entity e = type == null ? null : type.create(level);
        if (!(e instanceof Mob m)) return null;
        at = fit(level, m, at);
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
        m.addTag(MemoryRealm.TAG);
        m.setPersistenceRequired();
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
        double hp = 1 + depth * 0.06, dmg = 1 + depth * 0.04;
        if (unquiet) {
            hp *= 1.5;
            dmg *= 1.4;
        }
        boolean leveled = mobLevel > 0 && Levels.available();                                       // an Auto Leveling level carries the depth: no second ramp on top
        if (!leveled) {
            mod(m, Attributes.MAX_HEALTH, DEPTH_HP, hp - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
            mod(m, Attributes.ATTACK_DAMAGE, DEPTH_DMG, dmg - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
        } else if (unquiet) {
            mod(m, Attributes.MAX_HEALTH, DEPTH_HP, 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
            mod(m, Attributes.ATTACK_DAMAGE, DEPTH_DMG, 0.4, AttributeModifier.Operation.MULTIPLY_TOTAL);
        }
        String prefix = "";
        switch (s.variant()) {
            case HOLLOW -> {
                mod(m, Attributes.MOVEMENT_SPEED, VARIANT, 0.35, AttributeModifier.Operation.MULTIPLY_BASE);
                mod(m, Attributes.MAX_HEALTH, VARIANT2, -0.4, AttributeModifier.Operation.MULTIPLY_TOTAL);
                m.addEffect(new MobEffectInstance(MobEffects.GLOWING, Integer.MAX_VALUE, 0, false, false));
                prefix = "Hollow ";
            }
            case BULWARK -> {
                mod(m, Attributes.MAX_HEALTH, VARIANT, 0.6, AttributeModifier.Operation.MULTIPLY_TOTAL);
                mod(m, Attributes.ARMOR, VARIANT2, 8, AttributeModifier.Operation.ADDITION);
                mod(m, Attributes.MOVEMENT_SPEED, id(10), -0.15, AttributeModifier.Operation.MULTIPLY_BASE);
                mod(m, Attributes.KNOCKBACK_RESISTANCE, id(11), 0.6, AttributeModifier.Operation.ADDITION);
                prefix = "Bulwark ";
            }
            case VEILED -> {
                m.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
                prefix = "Veiled ";
            }
            case BOMBER -> prefix = "Bomber ";
            case MENDER -> prefix = "Mender ";
            case ANCHOR -> prefix = "Anchor ";
            case CALLER -> prefix = "Caller ";
            case CONJURER -> prefix = "Conjurer ";
            case HEXER -> prefix = "Hexer ";
            default -> { }
        }
        if (s.elite()) {
            mod(m, Attributes.MAX_HEALTH, ELITE_HP, s.guardian() ? 4.5 : s.leader() ? 3.0 : 2.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
            mod(m, Attributes.ATTACK_DAMAGE, ELITE_DMG, s.guardian() ? 0.5 : 0.3, AttributeModifier.Operation.MULTIPLY_TOTAL);
            mod(m, Attributes.KNOCKBACK_RESISTANCE, id(12), 0.5, AttributeModifier.Operation.ADDITION);
            StringBuilder tag = new StringBuilder();
            for (Trait a : s.traits()) tag.append(tag.length() == 0 ? "" : ", ").append(a.label);
            m.addTag(ELITE);
            m.setCustomName(Component.literal((s.guardian() ? "Guardian " : s.leader() ? "Marked " : "Elite ") + m.getType().getDescription().getString() + (tag.length() > 0 ? " (" + tag + ")" : "")));
            m.setCustomNameVisible(true);
            if (s.leader()) m.addEffect(new MobEffectInstance(MobEffects.GLOWING, Integer.MAX_VALUE, 0, false, false));
        } else if (!prefix.isEmpty()) {
            m.setCustomName(Component.literal(prefix + m.getType().getDescription().getString()));
            if (s.variant().knack()) m.setCustomNameVisible(true);                                  // you must be able to read who to kill first
        }
        if (mut == Mutator.FRENZY) mod(m, Attributes.MOVEMENT_SPEED, MUT, 0.3, AttributeModifier.Operation.MULTIPLY_BASE);
        else if (mut == Mutator.GLASS) mod(m, Attributes.ATTACK_DAMAGE, MUT, 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
        else if (mut == Mutator.DARKNESS) m.addEffect(new MobEffectInstance(MobEffects.GLOWING, Integer.MAX_VALUE, 0, false, false));
        m.setHealth(m.getMaxHealth());
        if (!level.addFreshEntity(m)) {
            GroidCinematics.LOG.warn("[delve] {} was not added", s.entity());
            return null;
        }
        if (leveled && Levels.stamp(m, mobLevel)) m.setHealth(m.getMaxHealth());                    // after it joined: Auto Leveling stamped its own level at the join
        m.setTarget(p);
        return m;
    }

    /** A named foe ({@link Encounters.Variant}): made, kept, facing the player at {@code at}; its kit does the rest. Null when its mod is not there. */
    @Nullable
    static Mob foe(ServerLevel level, BlockPos at, net.minecraft.resources.ResourceLocation id, ServerPlayer p, int mobLevel) {
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) return null;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
        Entity e = type == null ? null : type.create(level);
        if (!(e instanceof Mob m)) return null;
        at = fit(level, m, at);
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(at.getX() - p.getX(), p.getZ() - at.getZ())), 0f);
        m.addTag(MemoryRealm.TAG);
        m.addTag(ELITE);
        m.setPersistenceRequired();
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
        if (!level.addFreshEntity(m)) return null;
        if (mobLevel > 0 && Levels.available()) Levels.stamp(m, mobLevel);                         // the orb's rating, as every delve foe (its kit adds no depth ramp then)
        return m;
    }

    /**
     * Where {@code m}'s whole body fits: {@code at} when nothing solid is in its box there, else the nearest cell (rings out to 8, two up or down) whose box is
     * clear and that has ground under it. A foe set down inside a wall suffocates and dies at once, which is how a champion was lost in a tram station.
     */
    static BlockPos fit(ServerLevel level, Mob m, BlockPos at) {
        if (clear(level, m, at)) return at;
        for (int ring = 1; ring <= 8; ring++)
            for (int dy : new int[] {0, 1, -1, 2, -2})
                for (int a = -ring; a <= ring; a++)
                    for (int b = -ring; b <= ring; b++) {
                        if (Math.max(Math.abs(a), Math.abs(b)) != ring) continue;
                        BlockPos q = at.offset(a, dy, b);
                        if (clear(level, m, q) && !level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty()) return q;
                    }
        GroidCinematics.LOG.warn("[delve] no clear ground for {} near {}", m.getType(), at);
        return at;
    }

    private static boolean clear(ServerLevel level, Mob m, BlockPos q) {
        return level.noCollision(m.getType().getAABB(q.getX() + 0.5, q.getY(), q.getZ() + 0.5));
    }

    private static void mod(Mob m, Attribute a, UUID id, double v, AttributeModifier.Operation op) {
        AttributeInstance in = m.getAttribute(a);
        if (in == null || v == 0) return;
        in.removeModifier(id);
        in.addPermanentModifier(new AttributeModifier(id, "delve", v, op));
    }
}
