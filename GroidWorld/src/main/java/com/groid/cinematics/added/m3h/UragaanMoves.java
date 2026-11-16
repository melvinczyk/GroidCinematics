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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.added.m3h.M3hFx.at;
import static com.groid.cinematics.added.m3h.M3hFx.burst;
import static com.groid.cinematics.added.m3h.M3hFx.ground;
import static com.groid.cinematics.added.m3h.M3hFx.hurtNear;
import static com.groid.cinematics.added.m3h.M3hFx.thud;
import static com.groid.cinematics.added.m3h.M3hFx.toTarget;

/**
 * GROID 0.268: what Uragaan's added moves do beyond their blows (BeastKits has the moves, tools/uragaanremaster_anims.py their clips; docs/beasts/URAGAAN.md). The mod's
 * own attacks (chin quake, rock bash, boulder toss, wild assault) are kept and keep running. Uragaan lives on a volcano, so its ground attacks ARE volcanic: magma pillars,
 * basalt and blackstone thrown; every effect a real thing (BlockProp), never a particle alone.
 */
public final class UragaanMoves {
    private UragaanMoves() {}

    private static final BlockState[] SHARD = {Blocks.BASALT.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.TUFF.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState()};

    /** Magma Spine Line: a line of magma pillars erupts toward its prey, one after another, each burning what it catches. */
    public static void magmaLine(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob);
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(3.5));
        thud(level, c, 1.2F);
        for (int i = 0; i < 10; i++) {
            final int k = i;
            BeastKit.later(level, 1 + i * 2, () -> {
                if (!mob.isAlive()) return;
                Vec3 p = c.add(dir.scale(1.8 + k * 1.9));
                BlockPos g = ground(level, p.x, c.y, p.z);
                if (g != null) BlockProp.pillar(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.9F + 0.05F * k, 16);
            });
        }
    }

    /** Tail Spike Fan: plates of rock torn off its tail and flung in a fan across the arena toward and round its prey. */
    public static void tailFan(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob), side = new Vec3(-dir.z, 0, dir.x);
        for (int i = 0; i < 9; i++) {
            final int k = i;
            BeastKit.later(level, 1 + (i / 3) * 3, () -> {
                Vec3 tip = BeastKit.zone(mob, "tail");
                if (tip == null || !mob.isAlive()) return;
                double spread = (k % 3 - 1) * 0.28 + (level.random.nextDouble() - 0.5) * 0.1;
                Vec3 v = dir.scale(0.55 + 0.15 * (k / 3)).add(side.scale(spread)).add(0, 0.45, 0);
                BlockProp.debris(level, mob, SHARD[k % SHARD.length], tip, v, 1.0F + level.random.nextFloat() * 0.5F);
            });
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** Stomp Cascade: four stamps, each a quake ring, each one further on toward its prey. */
    public static void cascade(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.0, 0.5, 1.0, 1.5};
        for (int i = 0; i < 4; i++) {
            final int k = i;
            BeastKit.later(level, i == 0 ? 1 : at(when[i]), () -> {
                if (!mob.isAlive()) return;
                if (k > 0 && mob.getTarget() != null) BeastKit.push(mob, toTarget(mob).scale(0.35), 5);
                Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.5));
                thud(level, c, 0.8F + 0.25F * k);
                burst(level, mob, c, 12 + 3 * k, 1.5, 4.0 + k, 0.5);
                hurtNear(level, mob, c, 4.0 + k, BeastDamage.Move.WAVE, 0.7, 0.5);
            });
        }
    }

    /** Rock Salvo: three boulders of basalt, each on its own angle, flung from the chin at its prey. */
    public static void salvo(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.0, 0.5, 1.0};
        double[] ang = {-0.25, 0.0, 0.25};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            BeastKit.later(level, i == 0 ? 1 : at(when[i]), () -> {
                LivingEntity t = mob.getTarget();
                Vec3 head = BeastKit.zone(mob, "chin");
                if (t == null || head == null || !mob.isAlive()) return;
                Vec3 to = t.position().add(t.getDeltaMovement().scale(13)).add(0, 0.6, 0).subtract(head);
                double a = ang[k], c = Math.cos(a), s = Math.sin(a);
                Vec3 v = new Vec3((to.x * c - to.z * s) / 17.0, 0.34 + to.y / 17.0, (to.x * s + to.z * c) / 17.0);
                BlockProp.debris(level, mob, Blocks.BASALT.defaultBlockState(), head, v, 2.0F);
                level.playSound(null, mob.blockPosition(), SoundEvents.BASALT_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
            });
        }
    }

    public static void hopBack(Mob mob) {
        BeastKit.push(mob, toTarget(mob).scale(-0.5).add(0, 0.28, 0), 5);
    }
}
