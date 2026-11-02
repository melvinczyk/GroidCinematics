/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.groid.cinematics.added.mechmonstrosity.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class MechmonstrosityModSounds {
    public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"groidcinematics");
    public static final RegistryObject<SoundEvent> A11HIT = REGISTRY.register("mech_a11hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a11hit")));
    public static final RegistryObject<SoundEvent> A11HIT02 = REGISTRY.register("mech_a11hit02", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a11hit02")));
    public static final RegistryObject<SoundEvent> A11FIRE = REGISTRY.register("mech_a11fire", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a11fire")));
    public static final RegistryObject<SoundEvent> WALK = REGISTRY.register("mech_walk", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_walk")));
    public static final RegistryObject<SoundEvent> MBHIT = REGISTRY.register("mech_mbhit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_mbhit")));
    public static final RegistryObject<SoundEvent> A13HIT = REGISTRY.register("mech_a13hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a13hit")));
    public static final RegistryObject<SoundEvent> A12FIRE = REGISTRY.register("mech_a12fire", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a12fire")));
    public static final RegistryObject<SoundEvent> A10HIT = REGISTRY.register("mech_a10hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a10hit")));
    public static final RegistryObject<SoundEvent> A10HIT02 = REGISTRY.register("mech_a10hit02", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a10hit02")));
    public static final RegistryObject<SoundEvent> A01FIRE = REGISTRY.register("mech_a01fire", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a01fire")));
    public static final RegistryObject<SoundEvent> A10KEEP = REGISTRY.register("mech_a10keep", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a10keep")));
    public static final RegistryObject<SoundEvent> A01HIT = REGISTRY.register("mech_a01hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a01hit")));
    public static final RegistryObject<SoundEvent> A01HIT02 = REGISTRY.register("mech_a01hit02", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a01hit02")));
    public static final RegistryObject<SoundEvent> A09FIRE = REGISTRY.register("mech_a09fire", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a09fire")));
    public static final RegistryObject<SoundEvent> A09HIT = REGISTRY.register("mech_a09hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a09hit")));
    public static final RegistryObject<SoundEvent> A07FIRE = REGISTRY.register("mech_a07fire", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a07fire")));
    public static final RegistryObject<SoundEvent> A07FIRE02 = REGISTRY.register("mech_a07fire02", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a07fire02")));
    public static final RegistryObject<SoundEvent> A05KEEP = REGISTRY.register("mech_a05keep", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a05keep")));
    public static final RegistryObject<SoundEvent> A09HIT02 = REGISTRY.register("mech_a09hit02", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a09hit02")));
    public static final RegistryObject<SoundEvent> A03FIRE = REGISTRY.register("mech_a03fire", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a03fire")));
    public static final RegistryObject<SoundEvent> A03FIRE02 = REGISTRY.register("mech_a03fire02", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "mech_a03fire02")));
}

