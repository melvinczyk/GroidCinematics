package com.groid.cinematics.geckolib.host;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The soul tentacle's door for code that must load without GeckoLib (call only when GeckoLib is present, see {@link #available()}). */
public final class Grasp {
    private Grasp() {}

    public static boolean available() {
        return net.minecraftforge.fml.ModList.get().isLoaded("geckolib") && HostMobs.TENTACLE != null;
    }

    public static Object grab(ServerLevel level, LivingEntity caster, LivingEntity victim, Vec3 at, int hold, float drain) {
        return SoulTentacle.grab(level, caster, victim, at, hold, drain);
    }
}
