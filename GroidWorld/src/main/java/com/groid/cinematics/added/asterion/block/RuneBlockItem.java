package com.groid.cinematics.added.asterion.block;

import java.util.function.Consumer;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.RuneBlock;
import com.groid.cinematics.added.asterion.port.forge.gecko.GeoItem;
import com.groid.cinematics.added.asterion.port.forge.gecko.GeoRenderProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class RuneBlockItem
extends BlockItem
implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private final int runeIndex;

    public RuneBlockItem(RuneBlock block, int runeIndex, Item.Properties properties) {
        super((Block)block, properties);
        this.runeIndex = runeIndex;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider(){
            private GeoItemRenderer<RuneBlockItem> renderer;

            public GeoItemRenderer<RuneBlockItem> getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new GeoItemRenderer((GeoModel)new GeoModel<RuneBlockItem>(){

                        public ResourceLocation getModelResource(RuneBlockItem item) {
                            return Asterion.id("block/rune");
                        }

                        public ResourceLocation getTextureResource(RuneBlockItem item) {
                            return Asterion.id("textures/block/runes/" + (RuneBlockItem.this.runeIndex + 1) + ".png");
                        }

                        public ResourceLocation getAnimationResource(RuneBlockItem item) {
                            return Asterion.id("block/rune");
                        }
                    });
                }
                return this.renderer;
            }
        });
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

