package com.groid.cinematics.compat.eeeab;

import com.eeeab.eeeabsmobs.sever.entity.effect.EntityGuardianBlade;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityGuardianLaser;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/**
 * <b>The Nameless Guardian's armor</b>, the shell of a Builder guardian gone wrong. Its wearer fights with the guardian's own weapons
 * (EEEAB's own, which already know how to answer to a player):
 * <ul>
 * <li><b>Guardian Blades</b>: both fists brought down; the ground splits in three blades that run out ahead, twice, each striking as hard as
 * the wearer's own blow.</li>
 * <li><b>Guardian Laser</b>: the guardian's beam out of the eyes, for five seconds, where the wearer looks.</li>
 * </ul>
 */
public final class NamelessPower extends ArmorPower {
    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 100 : 500;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) {
            Powers.anim(p, "nameless_cleave");
            Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.pre_pounce", 0.9F, 1.1F);
            for (int wave = 0; wave < 2; wave++) {
                int w = wave;
                Powers.at(p, 8 + wave * 9, () -> {
                    Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.whoosh", 1F, 0.9F + w * 0.15F);
                    Powers.shake(level, p.position(), 6, 0.3F, 6);
                    for (int k = -1; k <= 1; k++) {
                        float yaw = p.getYRot() + k * (w == 0 ? 14 : 24);
                        Vec3 dir = Vec3.directionFromRotation(0, yaw);
                        Vec3 at = p.position().add(dir.scale(1.2));
                        EntityGuardianBlade blade = new EntityGuardianBlade(level, p, at.x, at.y, at.z, (yaw + 90) * Mth.DEG_TO_RAD, w == 1);
                        level.addFreshEntity(Powers.own(blade, p));
                    }
                });
            }
            return true;
        }
        if (u.get("laser") instanceof EntityGuardianLaser old && old.isAlive()) return false;
        Powers.loop(p, "nameless_laser");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.accumulating", 1F, 1F);
        Vec3 eye = p.getEyePosition();
        EntityGuardianLaser laser = new EntityGuardianLaser(level, p, eye.x, eye.y, eye.z, 100);
        level.addFreshEntity(Powers.own(laser, p));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 130, 2, false, false));
        u.data.put("laser", laser);
        u.data.put("laserEnd", level.getGameTime() + 130);
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        if (!(u.get("laser") instanceof EntityGuardianLaser laser)) return;
        Long end = u.get("laserEnd");
        if (!laser.isAlive() || end == null || p.level().getGameTime() > end) {
            u.data.remove("laser");
            Powers.stopLoop(p);
        }
    }
}
