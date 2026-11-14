/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.OwnableEntity
 *  net.minecraft.world.entity.decoration.ArmorStand
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.ability;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.ServerTickEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Casts {
    private static final List<Job> JOBS = new ArrayList<Job>();

    private Casts() {
    }

    public static void run(ServerLevel l, Running r) {
        JOBS.add(new Job(l, r));
    }

    static void tick(ServerTickEvent.Post e) {
        if (JOBS.isEmpty()) {
            return;
        }
        for (Job j : new ArrayList<Job>(JOBS)) {
            boolean done;
            try {
                done = j.run.tick(++j.t) || j.t > 1200;
            }
            catch (RuntimeException ex) {
                Beasts.LOG.error("A power failed while it lasted", (Throwable)ex);
                done = true;
            }
            if (!done) continue;
            JOBS.remove(j);
        }
    }

    public static boolean foe(Player p, LivingEntity x) {
        OwnableEntity o;
        if (x == p || !x.isAlive() || x.isSpectator() || x instanceof ArmorStand) {
            return false;
        }
        if (x instanceof OwnableEntity) {
            o = (OwnableEntity)x;
            if (p.getUUID().equals(o.getOwnerUUID())) {
                return false;
            }
        }
        if (x instanceof Player) {
            Player o2 = (Player)x;
            return !o2.isCreative() && p.canHarmPlayer(o2);
        }
        return !x.isAlliedTo((Entity)p);
    }

    public static List<LivingEntity> foes(Player p, AABB box) {
        return p.level().getEntitiesOfClass(LivingEntity.class, box, x -> Casts.foe(p, x));
    }

    public static List<LivingEntity> foes(Player p, Vec3 c, double r) {
        return p.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), x -> Casts.foe(p, x) && x.distanceToSqr(c) <= r * r);
    }

    public static Vec3 flat(Player p) {
        return Vec3.directionFromRotation((float)0.0f, (float)p.getYRot());
    }

    public static Vec3 floor(ServerLevel l, Vec3 at) {
        BlockPos b = BlockPos.containing((Position)at);
        for (int dy = 2; dy >= -4; --dy) {
            BlockPos q = b.offset(0, dy, 0);
            if (!l.getBlockState(q).isFaceSturdy((BlockGetter)l, q, Direction.UP) || !l.getBlockState(q.above()).getCollisionShape((BlockGetter)l, q.above()).isEmpty()) continue;
            return new Vec3(at.x, (double)(q.getY() + 1), at.z);
        }
        return at;
    }

    public static BlockState ground(ServerLevel l, Vec3 at) {
        BlockState s = l.getBlockState(BlockPos.containing((Position)at).below());
        return s.isAir() || !s.getFluidState().isEmpty() ? Blocks.DIRT.defaultBlockState() : s;
    }

    public static boolean hurt(ServerLevel l, Player p, LivingEntity x, float dmg, int colour) {
        x.invulnerableTime = 0;
        boolean took = x.hurt(l.damageSources().playerAttack(p), dmg);
        if (took) {
            Vec3 c = x.position().add(0.0, (double)x.getBbHeight() * 0.6, 0.0);
            BeastFx.one(l, BeastFx.SPARK, colour, 3.2f, new Vec3(c.x, c.y, c.z), Vec3.ZERO);
            BeastFx.burst(l, BeastFx.SPARK, colour, 0.7f, c, 8, 0.25, 0.3, 0.35);
            l.playSound(null, x.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.7f, 0.9f + l.random.nextFloat() * 0.2f);
        }
        return took;
    }

    public static void zap(ServerLevel l, Vec3 from, Vec3 to, int colour, int ticks) {
        BeastFx.one(l, BeastFx.BOLT, colour, 1.0f, from, to.subtract(from));
        for (int i = 0; i < 3; ++i) {
            Vec3 d = new Vec3(l.random.nextGaussian(), l.random.nextGaussian() * 0.6, l.random.nextGaussian()).normalize().scale(0.5 + l.random.nextDouble() * 0.4);
            BeastFx.one(l, BeastFx.BOLT, colour, 0.35f, to, d);
        }
    }

    public static void shove(LivingEntity x, Vec3 d, double up) {
        x.push(d.x, up, d.z);
        x.hurtMarked = true;
    }

    private static final class Job {
        final ServerLevel level;
        final Running run;
        int t;

        Job(ServerLevel level, Running run) {
            this.level = level;
            this.run = run;
        }
    }

    @FunctionalInterface
    public static interface Running {
        public boolean tick(int var1);
    }
}

