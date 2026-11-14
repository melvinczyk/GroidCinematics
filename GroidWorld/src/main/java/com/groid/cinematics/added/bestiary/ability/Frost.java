/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.SnowLayerBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.ability;

import com.groid.cinematics.added.bestiary.ability.Casts;
import com.groid.cinematics.added.bestiary.ability.Craft;
import com.groid.cinematics.added.bestiary.ability.PowerBlock;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.NeoForge;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.Tags;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Frost {
    static final int SHUT = 50;
    static final int SHATTER_BONUS = 4;
    private static final Map<UUID, Shell> SHUT_IN = new HashMap<UUID, Shell>();

    private Frost() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(Frost::struck);
    }

    static boolean shut(LivingEntity x) {
        return SHUT_IN.containsKey(x.getUUID());
    }

    private static boolean tooBig(LivingEntity x) {
        return x.getBbWidth() > 1.8f || x.getBbHeight() > 3.2f || x.getType().is(Tags.EntityTypes.BOSSES) || x.getType().getDescriptionId().startsWith("entity.bestiary.");
    }

    static boolean chill(ServerLevel l, LivingEntity x, int ticks) {
        if (!x.canFreeze()) {
            return false;
        }
        int need = x.getTicksRequiredToFreeze();
        x.setTicksFrozen(Math.min(need + 60, x.getTicksFrozen() + ticks));
        if (x.getTicksFrozen() >= need && !Frost.shut(x) && !Frost.tooBig(x)) {
            Frost.encase(l, x);
            return true;
        }
        return false;
    }

    static void encase(ServerLevel l, LivingEntity x) {
        float w = x.getBbWidth() + 0.45f;
        float h = x.getBbHeight() + 0.3f;
        Vec3 at = x.position().subtract(0.0, 0.05, 0.0);
        PowerBlock ice = PowerBlock.spawn(l, Blocks.ICE.defaultBlockState(), at, 54, new Quaternionf(), new Vector3f(w * 0.7f, h * 0.35f, w * 0.7f), PowerBlock.Pivot.BOTTOM);
        PowerBlock rime = PowerBlock.spawn(l, (BlockState)Blocks.SNOW.defaultBlockState().setValue((Property)SnowLayerBlock.LAYERS, (Comparable)Integer.valueOf(2)), at.add(0.0, (double)h, 0.0), 54, new Quaternionf(), new Vector3f(w * 0.5f, 0.1f, w * 0.5f), PowerBlock.Pivot.BOTTOM);
        if (ice == null) {
            return;
        }
        SHUT_IN.put(x.getUUID(), new Shell(l, x, ice, rime));
        Craft.sound(l, x.position(), SoundEvents.GLASS_PLACE, 1.0f, 0.6f);
        Craft.sound(l, x.position(), SoundEvents.POWDER_SNOW_PLACE, 1.0f, 0.7f);
        Craft.sound(l, x.position(), SoundEvents.PLAYER_HURT_FREEZE, 0.8f, 0.8f);
        Craft.puff(l, (ParticleOptions)ParticleTypes.SNOWFLAKE, x.position().add(0.0, (double)h * 0.5, 0.0), 24, (double)w * 0.5, 0.06);
        Craft.puff(l, (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()), x.position().add(0.0, (double)h * 0.5, 0.0), 16, (double)w * 0.45, 0.1);
        x.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 50, 6, false, false));
        x.addEffect(new MobEffectInstance(V.effect(MobEffects.WEAKNESS), 50, 3, false, false));
        Casts.run(l, t -> {
            Shell s = SHUT_IN.get(x.getUUID());
            if (s == null || s.ice() != ice) {
                return true;
            }
            if (t == 1) {
                ice.pose(new Quaternionf().rotationY(0.12f), new Vector3f(w, h, w), PowerBlock.Pivot.BOTTOM, 3);
                if (rime != null) {
                    rime.pose(new Quaternionf().rotationY(0.12f), new Vector3f(w + 0.04f, 1.0f, w + 0.04f), PowerBlock.Pivot.BOTTOM, 4);
                }
            }
            if (!x.isAlive() || t >= 50 || x.level() != l) {
                Frost.shatter(l, x, false);
                return true;
            }
            x.setDeltaMovement(0.0, Math.min(0.0, x.getDeltaMovement().y), 0.0);
            x.hurtMarked = true;
            if (x instanceof Mob) {
                Mob m = (Mob)x;
                m.getNavigation().stop();
            }
            x.setTicksFrozen(Math.max(x.getTicksFrozen(), x.getTicksRequiredToFreeze() + 20));
            if (x.position().distanceToSqr(at) > 0.04) {
                ice.to(x.position().subtract(0.0, 0.05, 0.0), 1);
                if (rime != null) {
                    rime.to(x.position().add(0.0, (double)h - 0.05, 0.0), 1);
                }
            }
            if (t % 6 == 0) {
                Craft.puff(l, (ParticleOptions)ParticleTypes.SNOWFLAKE, x.position().add(0.0, (double)h * 0.6, 0.0), 2, (double)w * 0.5, 0.01);
            }
            if (t == 40) {
                Craft.sound(l, x.position(), BeastSounds.ICE_CRACK.get(), 0.6f, 1.4f);
            }
            return false;
        });
    }

    static void shatter(ServerLevel l, LivingEntity x, boolean struck) {
        Shell s = SHUT_IN.remove(x.getUUID());
        if (s == null) {
            return;
        }
        s.ice().discard();
        if (s.rime() != null) {
            s.rime().discard();
        }
        Vec3 c = x.position().add(0.0, (double)x.getBbHeight() * 0.5, 0.0);
        BeastFx.burst(l, BeastFx.CHUNK, 12, struck ? 2.2f : 1.5f, c, struck ? 16 : 9, 0.35, struck ? 0.28 : 0.14, 0.3);
        BeastFx.burst(l, BeastFx.CHUNK, 0, 1.4f, c, struck ? 8 : 4, 0.35, 0.22, 0.3);
        Craft.puff(l, (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()), c, struck ? 40 : 18, 0.4, 0.2);
        Craft.sound(l, c, SoundEvents.GLASS_BREAK, struck ? 1.3f : 0.8f, struck ? 0.7f : 1.1f);
        if (struck) {
            Craft.sound(l, c, BeastSounds.DRAKE_SHATTER.get(), 0.9f, 1.2f);
        }
        x.removeEffect(V.effect(MobEffects.MOVEMENT_SLOWDOWN));
        x.removeEffect(V.effect(MobEffects.WEAKNESS));
        x.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 40, 1));
    }

    private static void struck(LivingIncomingDamageEvent e) {
        ServerLevel l;
        LivingEntity x;
        block5: {
            block4: {
                x = e.getEntity();
                Level level = x.level();
                if (!(level instanceof ServerLevel)) break block4;
                l = (ServerLevel)level;
                if (Frost.shut(x)) break block5;
            }
            return;
        }
        if (e.getSource().is(DamageTypeTags.IS_FREEZING)) {
            return;
        }
        Frost.shatter(l, x, true);
        e.setAmount(e.getAmount() + 4.0f);
    }

    static void snow(ServerLevel l, Player p, BlockPos q, List<BlockPos> laid) {
        BlockState was = l.getBlockState(q);
        if (!was.isAir() || !p.mayInteract((Level)l, q)) {
            return;
        }
        BlockState snow = Blocks.SNOW.defaultBlockState();
        if (!snow.canSurvive((LevelReader)l, q) || !l.getBlockState(q.below()).isFaceSturdy((BlockGetter)l, q.below(), Direction.UP)) {
            return;
        }
        l.setBlockAndUpdate(q, snow);
        laid.add(q.immutable());
    }

    static void thaw(ServerLevel l, List<BlockPos> laid, int from) {
        if (laid.isEmpty()) {
            return;
        }
        ArrayList<BlockPos> left = new ArrayList<BlockPos>(laid);
        Collections.shuffle(left, new Random(l.random.nextLong()));
        Casts.run(l, t -> {
            if (t < from) {
                return false;
            }
            for (int k = 0; k < 2 && !left.isEmpty(); ++k) {
                BlockPos q = (BlockPos)left.remove(left.size() - 1);
                BlockState s = l.getBlockState(q);
                if (!s.is(Blocks.SNOW) || (Integer)s.getValue((Property)SnowLayerBlock.LAYERS) != 1) continue;
                l.removeBlock(q, false);
                l.sendParticles((ParticleOptions)ParticleTypes.FALLING_WATER, (double)q.getX() + 0.5, (double)q.getY() + 0.1, (double)q.getZ() + 0.5, 2, 0.3, 0.0, 0.3, 0.0);
            }
            return left.isEmpty();
        });
    }

    private static double gust(int b) {
        double g = Math.sin((double)b * 0.37) + 0.6 * Math.sin((double)b * 0.91 + 1.3) + 0.4 * Math.sin((double)b * 1.73 + 2.1);
        return 0.25 + 0.75 * Mth.clamp((double)((g + 2.0) / 4.0), (double)0.0, (double)1.0);
    }

    public static void tornado(ServerLevel l, Vec3 mouth, Vec3 look, int b, double reach, int make) {
        int k;
        double g = Frost.gust(b);
        if (make == 1) {
            Vec3 u = look.cross(new Vec3(0.0, 1.0, 0.0));
            if (u.lengthSqr() < 1.0E-4) {
                u = new Vec3(1.0, 0.0, 0.0);
            }
            u = u.normalize();
            Vec3 v = u.cross(look).normalize();
            int n = (int)Math.round(38.0 * g);
            for (int k2 = 0; k2 < n; ++k2) {
                double d = 0.4 + l.random.nextDouble() * reach;
                double r = 0.1 + d * 0.11;
                double a = (double)b * 0.55 + d * 1.3 + (double)(k2 % 3) * Math.PI * 2.0 / 3.0;
                Vec3 off = u.scale(Math.cos(a) * r).add(v.scale(Math.sin(a) * r));
                Vec3 tangent = u.scale(-Math.sin(a)).add(v.scale(Math.cos(a)));
                Vec3 at = mouth.add(look.scale(d)).add(off);
                Vec3 vel = look.scale(0.22 + 0.1 * g).add(tangent.scale(0.14));
                Frost.dust(l, at, vel);
            }
            if (b % 2 == 0) {
                Frost.haze(l, mouth.add(look.scale(reach * (0.4 + l.random.nextDouble() * 0.6))).add(0.0, -0.4, 0.0));
            }
            return;
        }
        Vec3 foot = Frost.foot(l, mouth, look, b, reach, make);
        double h = 4.5;
        int n = (int)Math.round(48.0 * (0.6 + 0.4 * g));
        for (k = 0; k < n; ++k) {
            double y = l.random.nextDouble() * h;
            double t = y / h;
            double r = 0.25 + t * t * 1.5;
            double a = (double)b * 0.7 + y * 1.6 + l.random.nextDouble() * 0.6 + (double)(k % 4) * Math.PI / 2.0;
            Vec3 at = foot.add(Math.cos(a) * r, y, Math.sin(a) * r);
            Vec3 vel = new Vec3(-Math.sin(a) * (0.18 + r * 0.06), 0.03 + t * 0.03, Math.cos(a) * (0.18 + r * 0.06));
            Frost.dust(l, at, vel);
        }
        for (k = 0; k < 2; ++k) {
            double a = l.random.nextDouble() * Math.PI * 2.0;
            double r = 0.6 + l.random.nextDouble() * 0.8;
            Vec3 at = foot.add(Math.cos(a) * r, 0.15, Math.sin(a) * r);
            l.sendParticles((ParticleOptions)ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 0, -Math.sin(a) * 0.2, 0.02, Math.cos(a) * 0.2, 1.0);
            Frost.haze(l, at);
        }
        if (make == 3 && b % 2 == 0) {
            BeastFx.one(l, BeastFx.SMOKE, 15267071, 0.55f, foot.add(l.random.nextGaussian() * 0.6, 0.2, l.random.nextGaussian() * 0.6), new Vec3(0.0, 0.002, 0.0));
        }
    }

    public static Vec3 foot(ServerLevel l, Vec3 mouth, Vec3 look, int b, double reach, int make) {
        Vec3 flat = look.multiply(1.0, 0.0, 1.0);
        flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : flat.normalize();
        Vec3 side = new Vec3(-flat.z, 0.0, flat.x);
        double walk = Math.min(reach + 3.0, 1.5 + (double)b * 0.32);
        double wander = make == 3 ? Math.sin((double)b * 0.21) * 1.4 + Math.sin((double)b * 0.53 + 1.0) * 0.5 : 0.0;
        Vec3 foot = mouth.add(flat.scale(walk)).add(side.scale(wander));
        return new Vec3(foot.x, Frost.ground(l, foot), foot.z);
    }

    private static void dust(ServerLevel l, Vec3 at, Vec3 vel) {
        if (l.random.nextInt(2) == 0) {
            BeastFx.one(l, BeastFx.FROST, l.random.nextBoolean() ? 12576511 : 10278143, 0.2f + l.random.nextFloat() * 0.15f, at, vel);
        } else {
            l.sendParticles((ParticleOptions)ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 0, vel.x, vel.y, vel.z, 1.0);
        }
    }

    private static void haze(ServerLevel l, Vec3 at) {
        BeastFx.one(l, BeastFx.SMOKE, 15267071, 0.45f + l.random.nextFloat() * 0.25f, at, new Vec3(l.random.nextGaussian() * 0.015, -0.008, l.random.nextGaussian() * 0.015));
    }

    private static double ground(ServerLevel l, Vec3 p) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int y = Mth.floor((double)(p.y + 1.0));
        while ((double)y > p.y - 4.0) {
            m.set(Mth.floor((double)p.x), y, Mth.floor((double)p.z));
            VoxelShape shape = l.getBlockState((BlockPos)m).getCollisionShape((BlockGetter)l, (BlockPos)m);
            if (!shape.isEmpty()) {
                return (double)y + shape.max(Direction.Axis.Y);
            }
            --y;
        }
        return p.y - 1.6;
    }

    private record Shell(ServerLevel level, LivingEntity x, PowerBlock ice, PowerBlock rime) {
    }
}

