package com.groid.cinematics.added.ember;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import com.groid.cinematics.added.ember.entity.FireGargoyleEntity;
import com.groid.cinematics.added.ember.entity.ISHighspikeatkEntity;
import com.groid.cinematics.added.ember.entity.IceSentinelEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the two Ember and Icicle attributes the bosses carry. Absolute Resistance is a flat damage cut (percent, at most 80) taken off every hit before
 * after armour, as the original's DamageMitigationEvents did; CC Resistance scales the pushes and pulls of {@link EmberCCManager}. Players carry both at 0
 * (as in the original, where the mod's items raised them).
 */
public final class EiAttributes {
    static final DeferredRegister<Attribute> REGISTRY = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, "groidcinematics");
    public static final RegistryObject<Attribute> CCRESISTANCE = REGISTRY.register("ei_ccresistance", () -> new RangedAttribute("attribute.groidcinematics.ei_ccresistance", 0.0D, 0.0D, 1.5D).setSyncable(true));
    public static final RegistryObject<Attribute> ABSOLUTE_RESISTANCE = REGISTRY.register("ei_absolute_resistance", () -> new RangedAttribute("attribute.groidcinematics.ei_absolute_resistance", 0.0D, 0.0D, 80.0D).setSyncable(true));

    private EiAttributes() {}

    static void players(EntityAttributeModificationEvent e) {
        e.add(EntityType.PLAYER, CCRESISTANCE.get());
        e.add(EntityType.PLAYER, ABSOLUTE_RESISTANCE.get());
        for (EntityType<? extends LivingEntity> t : java.util.List.of(EiEntities.FIRE_GARGOYLE.get(), EiEntities.ICE_SENTINEL.get()))   // the original's EmberAttributeRegistration
            if (!e.has(t, CCRESISTANCE.get())) e.add(t, CCRESISTANCE.get());
    }

    /** The original's CCResistanceManagerProcedure, cut to the ported mobs: the bosses and the high spike shrug off crowd control, the bosses take 20% less. */
    static void join(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity l)) return;
        boolean boss = l instanceof IceSentinelEntity || l instanceof FireGargoyleEntity;
        AttributeInstance cc = l.getAttribute(CCRESISTANCE.get());
        if (cc != null && (boss || l instanceof ISHighspikeatkEntity)) cc.setBaseValue(1.5D);
        AttributeInstance abs = l.getAttribute(ABSOLUTE_RESISTANCE.get());
        if (abs != null && boss) abs.setBaseValue(20.0D);
    }

    /** The original's DamageMitigationEvents, cut to Absolute Resistance (its fire-armour half belonged to the mod's items). */
    static void hurt(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || event.getAmount() <= 0) return;
        AttributeInstance a = entity.getAttribute(ABSOLUTE_RESISTANCE.get());
        if (a != null && a.getValue() > 0) event.setAmount(Math.max(0f, event.getAmount() * (float) (1.0D - Math.min(a.getValue(), 80.0D) / 100.0D)));
    }
}
