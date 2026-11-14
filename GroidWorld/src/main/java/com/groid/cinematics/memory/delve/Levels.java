package com.groid.cinematics.memory.delve;

import com.groid.cinematics.memory.MemoryRealm;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/**
 * Auto Leveling is barred from the memory realm (docs/delve/ROGUELIKE.md): the delve scales its own foes by depth, orb rating and Pact, and a distance level on top
 * (the realm's plots sit thousands of blocks out) made floor 1 level 70. The datapack {@code leveling_settings/dimensions/memory.json} pins the realm to level 1;
 * this takes even that off: after Auto Leveling's join handler, every living thing that joins the realm loses its level tag and its bonus modifier.
 */
public final class Levels {
    /** Auto Leveling's tag (persistent data) and the UUID of its one bonus modifier on every attribute. */
    private static final String LEVEL = "LEVEL";
    private static final UUID BONUS = UUID.fromString("6a102cb4-d735-4cb7-8ab2-3d383219a44e");

    private Levels() {}

    public static boolean barred(Entity e) {
        return e.level().dimension() == MemoryRealm.DIM;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent ev) {
        if (!ev.getLevel().isClientSide && ev.getEntity() instanceof LivingEntity e && ev.getLevel().dimension() == MemoryRealm.DIM) strip(e);
    }

    /** Takes Auto Leveling's level and bonus off {@code e} when it is in the realm; its health kept within its new maximum. */
    public static void strip(LivingEntity e) {
        if (!barred(e)) return;
        boolean had = e.getPersistentData().contains(LEVEL);
        e.getPersistentData().remove(LEVEL);
        for (Attribute a : ForgeRegistries.ATTRIBUTES) {
            AttributeInstance in = e.getAttributes().hasAttribute(a) ? e.getAttribute(a) : null;
            if (in != null && in.getModifier(BONUS) != null) {
                in.removeModifier(BONUS);
                had = true;
            }
        }
        if (had && e.getHealth() > e.getMaxHealth()) e.setHealth(e.getMaxHealth());
    }
}
