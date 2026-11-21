/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.gametechbc.spelllib.init.GSLAttributeRegistry
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraftforge.client.extensions.common.IClientMobEffectExtensions
 */
package com.groid.cinematics.added.lab.effects;

import com.groid.cinematics.added.lab.LabMod;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

public class LesserIrradiatedEffect
extends MobEffect {
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath((String)"alexscaves", (String)"textures/mob_effect/irradiated.png");

    public LesserIrradiatedEffect() {
        super(MobEffectCategory.HARMFUL, 7048739);
    }

    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        consumer.accept((IClientMobEffectExtensions)LabMod.PROXY.getMobEffectIconProperties(ICON));
    }
}

