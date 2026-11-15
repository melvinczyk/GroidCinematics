package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.mhef.BlockProp;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.added.m3h.M3hFx.at;
import static com.groid.cinematics.added.m3h.M3hFx.burst;
import static com.groid.cinematics.added.m3h.M3hFx.fling;
import static com.groid.cinematics.added.m3h.M3hFx.ground;
import static com.groid.cinematics.added.m3h.M3hFx.hurtNear;
import static com.groid.cinematics.added.m3h.M3hFx.thud;
import static com.groid.cinematics.added.m3h.M3hFx.toTarget;

/**
 * GROID 0.262: what Basarios's added moves do beyond their blows (BeastKits has the moves, tools/basarios_anims.py their clips; docs/beasts/BASARIOS.md).
 * The mod's own attacks, wild assault, projectile and roar are kept and keep running; these are additions. Every effect is the body or a real thing
 * (the ground's own blocks, spears of rock), never a particle alone.
 */
public final class BasariosMoves {
    private BasariosMoves() {}

    /** Boulder Stomp: the foot comes down and the ground breaks outward in a ring. */
    public static void stomp(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.8));
        burst(level, mob, c, 14, 1.5, 5.0, 0.5);
        thud(level, c, 0.9F);
        hurtNear(level, mob, c, 4.5, BeastDamage.Move.SLAM, 1.0, 0.5);
    }

    /** Rock Spit: a lump of the real ground torn up and spat along a lead on its prey. */
    public static void rockSpit(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 head = BeastKit.zone(mob, "head");
        LivingEntity t = mob.getTarget();
        if (head == null || t == null) return;
        Vec3 to = t.position().add(t.getDeltaMovement().scale(12)).add(0, 0.8, 0).subtract(head);
        Vec3 v = new Vec3(to.x / 16.0, 0.3 + to.y / 16.0, to.z / 16.0);
        BlockPos g = ground(level, head.x, mob.getY(), head.z);
        net.minecraft.world.level.block.state.BlockState st = g == null ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : level.getBlockState(g);
        BlockProp.debris(level, mob, st, head, v, 1.8F);
        level.playSound(null, mob.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** Stalagmite Burst: from where its chest hits the ground, a line of rock spears erupts toward its prey, one after another. */
    public static void stalagmites(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob);
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(3.0));
        thud(level, c, 1.1F);
        for (int i = 0; i < 9; i++) {
            final int k = i;
            BeastKit.later(level, 1 + i * 2, () -> {
                if (!mob.isAlive()) return;
                Vec3 p = c.add(dir.scale(1.6 + k * 1.7));
                BlockPos g = ground(level, p.x, c.y, p.z);
                if (g != null) BlockProp.stonePillar(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.8F + 0.06F * k, 18);
            });
        }
    }

    /** Cliff Collapse: boulders fall out of the air in a ring round its prey, then closer and closer to where it stands. */
    public static void collapse(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        for (int wave = 0; wave < 3; wave++) {
            final int w = wave;
            BeastKit.later(level, at(0.4 + wave * 0.9), () -> {
                if (!mob.isAlive() || mob.getTarget() == null) return;
                Vec3 c = mob.getTarget().position();
                int n = 7 + 2 * w;
                for (int i = 0; i < n; i++) {
                    double a = (i + level.random.nextDouble() * 0.5) * Math.PI * 2 / n, r = 7.5 - 2.4 * w + level.random.nextDouble() * 1.5;
                    Vec3 at = new Vec3(c.x + Math.cos(a) * r, c.y + 13 + level.random.nextDouble() * 4, c.z + Math.sin(a) * r);
                    BlockPos g = ground(level, at.x, c.y, at.z);
                    net.minecraft.world.level.block.state.BlockState st = g == null ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : level.getBlockState(g);
                    BlockProp.debris(level, mob, st, at, new Vec3(0, -0.05, 0), 1.2F + level.random.nextFloat() * 0.6F);
                }
                thud(level, c, 0.5F + 0.2F * w);
            });
        }
    }

    public static void hopBack(Mob mob) {
        BeastKit.push(mob, toTarget(mob).scale(-0.6).add(0, 0.3, 0), 5);
    }
}
