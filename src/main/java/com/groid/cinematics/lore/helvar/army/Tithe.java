package com.groid.cinematics.lore.helvar.army;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

/**
 * <b>The Soul Tithe.</b> Every living thing that dies on the ground a camp of his has turned (its warp, and a little past) is paid to the camp: a stream
 * of souls runs from the corpse to the Standard, and the camp is fed. Nothing of his own pays it (they go to the ledger), and what dies
 * far from any camp is not his to take.
 * <ul>
 * <li>The <b>Standard</b> heals a share of its life, its <b>banners</b> a larger one, its <b>garrison</b> within 30 blocks a share each.</li>
 * <li>The camp <b>grows</b> faster (the time it has stood is advanced), more for a villager than a beast and most for a player.</li>
 * <li>A <b>player's</b> death is a feast: the whole garrison is strengthened for half a minute.</li>
 * </ul>
 * Fight at a camp and every kill you make on its ground, and every one of yours that falls, feeds it: take the banners first and fight off its ground.
 */
public final class Tithe {
    private Tithe() {}

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || Abilities.helvars(dead) || dead instanceof HostEntities.Ephemeral) return;
        boolean player = dead instanceof Player, villager = dead instanceof AbstractVillager;
        double heal = player ? 0.10 : villager ? 0.06 : 0.03;           // of the Standard's life; banners x2.5, the garrison x2
        long grow = player ? 6000 : villager ? 2400 : 400;
        for (Camps.Camp k : Camps.data(level).camps) {
            if (k.dim != level.dimension()) continue;
            double r = Math.max(24, k.warpR + 8);
            if (dead.distanceToSqr(k.pos.getX() + 0.5, k.pos.getY(), k.pos.getZ() + 0.5) > r * r) continue;
            if (!(level.getEntity(k.standard) instanceof Mob standard) || !standard.isAlive()) continue;
            SoulFx.stream(level, dead, standard, 24);
            level.playSound(null, standard.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.7F);
            standard.heal((float) (standard.getMaxHealth() * heal));
            for (UUID b : k.banners) if (level.getEntity(b) instanceof LivingEntity banner && banner.isAlive()) banner.heal((float) (banner.getMaxHealth() * heal * 2.5));
            String camp = k.standard.toString();
            for (Mob m : level.getEntitiesOfClass(Mob.class, standard.getBoundingBox().inflate(30, 12, 30), m -> m.isAlive() && camp.equals(m.getPersistentData().getString("GroidCamp"))
                    && !m.getPersistentData().getBoolean("GroidStandard") && !(m instanceof HostEntities.Ephemeral))) {
                m.heal((float) (m.getMaxHealth() * heal * 2));
                if (player) m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 30, 0));
            }
            k.plantedAt -= grow;                                      // it has stood longer than the clock says
            Camps.data(level).setDirty();
        }
    }
}
