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
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.added.m3h.M3hFx.at;
import static com.groid.cinematics.added.m3h.M3hFx.burst;
import static com.groid.cinematics.added.m3h.M3hFx.ground;
import static com.groid.cinematics.added.m3h.M3hFx.hurtNear;
import static com.groid.cinematics.added.m3h.M3hFx.thud;
import static com.groid.cinematics.added.m3h.M3hFx.toTarget;

/**
 * GROID 0.267: what Tetsucabra's added moves do beyond their blows (BeastKits has the moves, tools/tetsucabraremaster_anims.py their clips; docs/beasts/TETSUCABRA.md).
 * The mod's own attacks (tusk charge, mud spit, slam quake, wild assault) are kept and keep running; these are additions made of real things (mud, the ground).
 */
public final class TetsucabraMoves {
    private TetsucabraMoves() {}

    /** Mud Bomb Barrage: three blobs of mud lobbed on a lead, one after another; where each lands it splatters and slows. */
    public static void barrage(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.0, 0.55, 1.1};
        for (int i = 0; i < 3; i++) {
            BeastKit.later(level, i == 0 ? 1 : at(when[i]), () -> {
                LivingEntity t = mob.getTarget();
                Vec3 head = BeastKit.zone(mob, "tusks");
                if (t == null || head == null || !mob.isAlive()) return;
                Vec3 to = t.position().add(t.getDeltaMovement().scale(13)).add(0, 0.5, 0).subtract(head);
                Vec3 v = new Vec3(to.x / 17.0, 0.34 + to.y / 17.0, to.z / 17.0);
                BlockProp.debris(level, mob, Blocks.MUD.defaultBlockState(), head, v, 1.5F);
                level.playSound(null, mob.blockPosition(), SoundEvents.MUD_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
            });
        }
    }

    /** Triple Hop Quake: three bounds toward its prey, each landing a quake ring (the ground thrown, the shock hurting what is under it). */
    public static void tripleHop(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] land = {1.2, 2.2, 3.2};
        double[] radius = {4.0, 5.0, 6.5};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            BeastKit.later(level, at(land[i] - 0.5), () -> {   // the push of each bound, toward where its prey is
                if (mob.isAlive() && mob.getTarget() != null) BeastKit.push(mob, toTarget(mob).scale(0.55 + 0.1 * k).add(0, 0.42, 0), 6);
            });
            BeastKit.later(level, at(land[i]), () -> {
                if (!mob.isAlive()) return;
                Vec3 c = mob.position();
                thud(level, c, 0.9F + 0.35F * k);
                burst(level, mob, c, 12 + 5 * k, 1.5, radius[k], 0.5);
                hurtNear(level, mob, c, radius[k], BeastDamage.Move.WAVE, 0.7, 0.5);
            });
        }
    }

    /** Belly Flop Crash: it springs at its prey and comes down flat: a huge ring of thrown ground and a shock. */
    public static void bellyFlopStart(Mob mob) {
        LivingEntity t = mob.getTarget();
        double d = t == null ? 8 : Math.min(18, Math.sqrt(mob.distanceToSqr(t)) - 2.5);
        BeastKit.push(mob, toTarget(mob).scale(Math.max(0.4, d / 6.5)).add(0, 0.62, 0), 8);
    }

    public static void bellyFlopLand(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position();
        thud(level, c, 1.6F);
        burst(level, mob, c, 26, 1.5, 7.5, 0.7);
        burst(level, mob, c, 14, 4.0, 6.0, 0.9);
        hurtNear(level, mob, c, 7.0, BeastDamage.Move.POUNCE, 1.4, 0.8);
    }

    /** Bog Geyser: a line of mud geysers bursts out of the ground toward its prey, one after another, each slowing whoever it catches. */
    public static void geysers(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob);
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(3.0));
        thud(level, c, 1.1F);
        for (int i = 0; i < 9; i++) {
            final int k = i;
            BeastKit.later(level, 1 + i * 2, () -> {
                if (!mob.isAlive()) return;
                Vec3 p = c.add(dir.scale(1.6 + k * 1.8));
                BlockPos g = ground(level, p.x, c.y, p.z);
                if (g != null) BlockProp.mudGeyser(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.9F + 0.05F * k, 16);
            });
        }
    }

    public static void hopBack(Mob mob) {
        BeastKit.push(mob, toTarget(mob).scale(-0.6).add(0, 0.3, 0), 5);
    }
}
