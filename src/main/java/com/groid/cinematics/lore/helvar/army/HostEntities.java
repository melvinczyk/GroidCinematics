package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Helvar's own bodies: the Wither Steed (a Cavalier's mount) and the Soul Clerk (GeckoLib models of ours, registered with Block
 * Factory's Bosses installed: {@code bfb.host}), and the Withered Beast (Legendary Monsters' Withered Abomination in his soul
 * colours, registered with that mod: {@code legendary.host}). A missing mod only means that unit is not in the host.
 */
public final class HostEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);
    public static final ResourceLocation STEED = GroidCinematics.id("wither_steed"), BEAST = GroidCinematics.id("withered_beast"),
            CLERK = GroidCinematics.id("soul_clerk");

    private HostEntities() {}

    /** A body that plays a named move (its windup) when its ability starts; the server calls it, every client sees it. */
    public interface Acts {
        void act(String move);
    }
}
