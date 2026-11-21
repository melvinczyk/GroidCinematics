/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Arrow
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.entity.projectile.SpectralArrow
 *  net.minecraft.world.entity.projectile.ThrownPotion
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.item.alchemy.PotionUtils
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraftforge.event.entity.ProjectileImpactEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechPart;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MechEffectBridge {
    private MechEffectBridge() {
    }

    public static void arrow(MechEntity mech, Entity direct, Entity owner) {
        if (direct instanceof Arrow) {
            Arrow arrow = (Arrow)direct;
            CompoundTag tag = arrow.saveWithoutId(new CompoundTag());
            for (MobEffectInstance effect : PotionUtils.getAllEffects((CompoundTag)tag)) {
                int duration = effect.isInfiniteDuration() ? -1 : Math.max(1, effect.getDuration() / 8);
                mech.addEffect(new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon()), owner);
            }
        } else if (direct instanceof SpectralArrow) {
            CompoundTag tag = direct.saveWithoutId(new CompoundTag());
            mech.addEffect(new MobEffectInstance(MobEffects.GLOWING, tag.contains("Duration") ? tag.getInt("Duration") : 200), owner);
        }
    }

    @SubscribeEvent
    public static void impact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();   // GROID: by hand (CFR reused one slot for the projectile and the hit)
        if (!(projectile instanceof ThrownPotion potion) || potion.level().isClientSide || !(event.getRayTraceResult() instanceof EntityHitResult hit)) {
            return;
        }
        Entity entity = hit.getEntity();
        MechEntity mech = entity instanceof MechPart part ? (MechEntity)part.getParent() : (entity instanceof MechEntity m ? m : null);
        if (mech == null || !mech.isAlive()) {
            return;
        }
        boolean lingering = potion.getItem().is(Items.LINGERING_POTION);
        if (potion.distanceToSqr((Entity)mech) < 16.0) {
            return;
        }
        for (MobEffectInstance effect : PotionUtils.getMobEffects((ItemStack)potion.getItem())) {
            if (effect.getEffect().isInstantenous()) {
                effect.getEffect().applyInstantenousEffect((Entity)potion, potion.getOwner(), (LivingEntity)mech, effect.getAmplifier(), lingering ? 0.5 : 1.0);
                continue;
            }
            int duration = effect.isInfiniteDuration() ? -1 : Math.max(1, effect.getDuration() / (lingering ? 4 : 1));
            mech.addEffect(new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon()), potion.getOwner());
        }
    }
}

