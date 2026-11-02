package com.groid.cinematics.added.asterion.port.forge.gecko;

import java.util.function.Consumer;
import com.groid.cinematics.added.asterion.port.forge.gecko.GeoRenderProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.core.animatable.GeoAnimatable;

public interface GeoItem
extends software.bernie.geckolib.animatable.GeoItem {
    public void createGeoRenderer(Consumer<GeoRenderProvider> var1);

    default public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        this.createGeoRenderer(consumer::accept);
    }

    public static void registerSyncedAnimatable(GeoAnimatable value) {
        software.bernie.geckolib.animatable.GeoItem.registerSyncedAnimatable((GeoAnimatable)value);
    }

    public static long getOrAssignId(ItemStack stack, ServerLevel level) {
        return software.bernie.geckolib.animatable.GeoItem.getOrAssignId((ItemStack)stack, (ServerLevel)level);
    }
}

