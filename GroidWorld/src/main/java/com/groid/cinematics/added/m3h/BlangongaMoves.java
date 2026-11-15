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

/**
 * GROID 0.264: what Blangonga's added moves do beyond their blows (BeastKits has the moves, tools/blangongaremaster_anims.py their clips). The mod's own
 * attacks, wild assault and roar stay and keep running; these are additions. Every effect is the body or a real thing (chunks of ice, the ground's blocks).
 */
public final class BlangongaMoves {
    private BlangongaMoves() {}

    /** Frost Stomp: both fists down; the ground breaks out in a ring and ice heaves up round it. */
    public static void stomp(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.8));
        burst(level, mob, c, 12, 1.5, 4.5, 0.5);
        thud(level, c, 0.9F);
        hurtNear(level, mob, c, 4.2, BeastDamage.Move.SLAM, 1.0, 0.5);
    }

    /** Ice Chunk Barrage: four chunks of ice hurled, one per arm in turn, each along a lead on its prey. */
    public static void barrage(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.0, 0.4, 0.8, 1.2};
        String[] hand = {"right_arm", "left_arm", "right_arm", "left_arm"};
        for (int i = 0; i < 4; i++) {
            final String h = hand[i];
            BeastKit.later(level, i == 0 ? 1 : at(when[i]), () -> {
                LivingEntity t = mob.getTarget();
                if (t == null || !mob.isAlive()) return;
                Vec3 fist = BeastKit.zone(mob, h);
                if (fist == null) return;
                Vec3 to = t.position().add(t.getDeltaMovement().scale(11)).add(0, 0.8, 0).subtract(fist);
                Vec3 v = new Vec3(to.x / 15.0, 0.3 + to.y / 15.0, to.z / 15.0);
                BlockProp.debris(level, mob, Blocks.PACKED_ICE.defaultBlockState(), fist, v, 1.6F);
                level.playSound(null, mob.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.6F, 0.6F);
            });
        }
    }

    /** Blizzard Spin: three rings of shattered ice thrown out of the spin, each wider. */
    public static void blizzard(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.2, 0.8, 1.4};
        double[] radius = {3.8, 5.6, 7.6};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            BeastKit.later(level, at(when[i]), () -> {
                if (!mob.isAlive()) return;
                Vec3 c = mob.position();
                thud(level, c, 0.8F + 0.3F * k);
                int n = 14 + 6 * k;
                for (int j = 0; j < n; j++) {
                    double a = (j + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = 1.2 + level.random.nextDouble() * (radius[k] - 1.2);
                    Vec3 at = new Vec3(c.x + Math.cos(a) * r, c.y + 1.0, c.z + Math.sin(a) * r);
                    BlockPos g = ground(level, at.x, c.y, at.z);
                    BlockProp.debris(level, mob, Blocks.PACKED_ICE.defaultBlockState(), new Vec3(at.x, g == null ? c.y + 1 : g.getY() + 1.05, at.z),
                            new Vec3(Math.cos(a) * 0.25, 0.5 + level.random.nextDouble() * 0.3, Math.sin(a) * 0.25), 0.5F + level.random.nextFloat() * 0.4F);
                }
                hurtNear(level, mob, c, radius[k], BeastDamage.Move.WAVE, 0.8, 0.5);
            });
        }
    }
}
