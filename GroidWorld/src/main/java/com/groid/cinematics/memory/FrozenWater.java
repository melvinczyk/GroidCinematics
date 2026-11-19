package com.groid.cinematics.memory;

import java.util.function.Consumer;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.sounds.SoundEvents;
import org.joml.Vector3f;

/**
 * Frozen water: a fluid that only the Frozen Prison's rooms place (delve docs: ROOM_AUDIT.md). Standing in it freezes you (the powder snow freeze, with its blue
 * overlay and, once fully frozen, its damage) and slows you hard; it is thick, so it flows slowly and not far. Textures: textures/block/frozen_water_still|flow
 * (animated, made from the vanilla water frames, see docs/PIXEL_ART.md).
 */
public final class FrozenWater {
    private static final String ID = "groidcinematics";
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, ID);
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);

    public static final RegistryObject<FluidType> TYPE = TYPES.register("frozen_water", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("block.groidcinematics.frozen_water").density(1200).viscosity(5000).temperature(230).lightLevel(0)
            .canSwim(true).canDrown(true).canPushEntity(true).supportsBoating(false).motionScale(0.0023D).fallDistanceModifier(0.5F)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                private final ResourceLocation still = new ResourceLocation(ID, "block/frozen_water_still");
                private final ResourceLocation flow = new ResourceLocation(ID, "block/frozen_water_flow");
                @Override public ResourceLocation getStillTexture() { return still; }
                @Override public ResourceLocation getFlowingTexture() { return flow; }
                @Override public ResourceLocation getOverlayTexture() { return new ResourceLocation("minecraft", "textures/misc/powder_snow_outline.png"); }
                @Override public ResourceLocation getRenderOverlayTexture(net.minecraft.client.Minecraft mc) { return new ResourceLocation("minecraft", "textures/misc/powder_snow_outline.png"); }
                @Override public int getTintColor() { return 0xFFFFFFFF; }
                @Override public Vector3f modifyFogColor(net.minecraft.client.Camera camera, float partialTick, net.minecraft.client.multiplayer.ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                    return new Vector3f(0.55F, 0.72F, 0.85F);
                }
                        });
        }
    });

    public static final RegistryObject<FlowingFluid> SOURCE = FLUIDS.register("frozen_water", () -> new ForgeFlowingFluid.Source(props()));
    public static final RegistryObject<FlowingFluid> FLOWING = FLUIDS.register("flowing_frozen_water", () -> new ForgeFlowingFluid.Flowing(props()));
    public static final RegistryObject<LiquidBlock> BLOCK = BLOCKS.register("frozen_water", () -> new FrozenWaterBlock(SOURCE, BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE).replaceable().noCollission().strength(100.0F).pushReaction(PushReaction.DESTROY).noLootTable().liquid()));

    private static ForgeFlowingFluid.Properties props() {
        return new ForgeFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);
    }

    public static void init(IEventBus bus) {
        TYPES.register(bus); FLUIDS.register(bus); BLOCKS.register(bus);
    }

    /** The block: whoever is inside freezes and is slowed. */
    public static final class FrozenWaterBlock extends LiquidBlock {
        public FrozenWaterBlock(java.util.function.Supplier<? extends FlowingFluid> fluid, BlockBehaviour.Properties props) { super(fluid, props); }

        @Override
        public void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
            if (!(e instanceof LivingEntity le) || !e.canFreeze()) return;
            // the freeze of powder snow: climbs fast while you stand in it (a full freeze is what hurts), and a hard slow
            int need = e.getTicksRequiredToFreeze();
            e.setTicksFrozen(Math.min(need + 10, e.getTicksFrozen() + 4));
            if (!level.isClientSide) le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, false, false, true));
            e.makeStuckInBlock(state, new net.minecraft.world.phys.Vec3(0.55D, 0.8D, 0.55D));
        }
    }

    @Mod.EventBusSubscriber(modid = ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void setup(FMLClientSetupEvent e) {
            e.enqueueWork(() -> {
                ItemBlockRenderTypes.setRenderLayer(SOURCE.get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(FLOWING.get(), RenderType.translucent());
            });
        }
    }
}
