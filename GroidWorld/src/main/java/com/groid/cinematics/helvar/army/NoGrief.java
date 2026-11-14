package com.groid.cinematics.helvar.army;

import com.groid.cinematics.CineConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * No mob of this mod (his host and camps, riders, clones, envoys, the bosses it adds) breaks, burns or blasts blocks unless {@code modMobGriefing} is on: it is refused the
 * mobGriefing check, denied the blocks it would break, and what its explosions would take is left standing. A mob counts as the mod's if it is one of its entity types or
 * carries one of the tags its units are marked with.
 */
public final class NoGrief {
    private static final String[] TAGS = {Units.HOST, Units.KIND, "GroidCamp", "GroidStandard", SoulBlows.TAG, "GroidEnvoy", "GroidRider", "GroidClone"};

    private static ForgeConfigSpec.ConfigValue<Boolean> off;

    private NoGrief() {}

    /** A config value that reads false, for a modded mob that asks its own config whether it may break blocks (it bypasses every event above). */
    public static synchronized ForgeConfigSpec.ConfigValue<Boolean> off() {
        if (off == null) {
            var b = new ForgeConfigSpec.Builder();
            off = b.define("off", false);
            b.build().acceptConfig(CommentedConfig.inMemory());
        }
        return off;
    }

    public static boolean ours(Entity e) {
        if (e == null) return false;
        if (e instanceof Projectile p && p.getOwner() != null) e = p.getOwner();
        if (com.groid.cinematics.ecology.Temper.wild(e)) return false;     // wild beasts always grief (Temper)
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        if (id != null && id.getNamespace().equals("groidcinematics")) return true;
        for (String t : TAGS) if (e.getPersistentData().contains(t)) return true;
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void griefing(EntityMobGriefingEvent e) {
        if (!CineConfig.MOB_GRIEFING.get() && ours(e.getEntity())) e.setResult(Event.Result.DENY);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void destroy(LivingDestroyBlockEvent e) {
        if (!CineConfig.MOB_GRIEFING.get() && ours(e.getEntity())) e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void blast(ExplosionEvent.Detonate e) {
        if (CineConfig.MOB_GRIEFING.get()) return;
        var x = e.getExplosion();
        if (ours(x.getExploder()) || ours(x.getIndirectSourceEntity())) e.getAffectedBlocks().clear();
    }
}
