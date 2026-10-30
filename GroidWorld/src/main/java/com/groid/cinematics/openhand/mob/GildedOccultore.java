package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Gilded Occultore: an Occultore the cult has covered in Azazel's gold, the rite's elite. It comes once a rite is well along and now and then while the Hierophant
 * stands, never more than one at a time. Larger, slower to stagger, harder to kill; everything an Occultore does, and the <b>Gilded Cleave</b>: a gold fan is drawn
 * on the ground before it, it raises its arms, and the sweep lands on everything still inside, throwing it up and back.
 */
public final class GildedOccultore extends Occultore {
    private static final int CLEAVE_EVERY = 90, CLEAVE_WARN = 18;
    private static final double CLEAVE_R = 6.5, CLEAVE_HALF = Math.toRadians(62);
    private int nextCleave = 50, cleaveAt;
    private Vec3 cleaveDir;

    public GildedOccultore(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 120;
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(360, 20, 24, 0.31).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected boolean winding() {
        return cleaveDir != null || super.winding();
    }

    @Override
    protected void work(ServerLevel level, LivingEntity t) {
        if (cleaveDir != null) {
            getNavigation().stop();
            Vec3 c = position().add(0, 0.15, 0);
            if (tickCount < cleaveAt) {
                HandFx.fan(level, c, cleaveDir, CLEAVE_R, CLEAVE_HALF, HandFx.GOLD);
                return;
            }
            HandFx.fan(level, c.add(0, 0.6, 0), cleaveDir, CLEAVE_R, CLEAVE_HALF, HandFx.CRIMSON);
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.45F);
            sound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
            for (Player p : playersNear(position(), CLEAVE_R)) {
                Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.01 && Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(cleaveDir)))) > CLEAVE_HALF) continue;
                p.hurt(working(), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.8));
                Vec3 push = to.lengthSqr() > 0.01 ? to.normalize().scale(1.1) : cleaveDir;
                p.push(push.x, 0.75, push.z);
                p.hurtMarked = true;
            }
            cleaveDir = null;
            nextCleave = tickCount + CLEAVE_EVERY + random.nextInt(30);
            busyUntil = tickCount + 10;
            return;
        }
        if (tickCount >= nextCleave && distanceTo(t) < CLEAVE_R - 1) {
            cleaveDir = t.position().subtract(position()).multiply(1, 0, 1).normalize();
            if (cleaveDir.lengthSqr() < 0.01) cleaveDir = getLookAngle().multiply(1, 0, 1).normalize();
            cleaveAt = tickCount + CLEAVE_WARN;
            play("attack", CLEAVE_WARN + 4);
            sound(SoundEvents.EVOKER_PREPARE_WOLOLO, 1.2F, 0.5F);
            return;
        }
        super.work(level, t);
    }
}
