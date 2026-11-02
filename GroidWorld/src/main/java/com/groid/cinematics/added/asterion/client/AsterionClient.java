package com.groid.cinematics.added.asterion.client;

import com.groid.cinematics.added.asterion.block.BarrelDoorBlockEntity;
import com.groid.cinematics.added.asterion.block.GreekFireTorchBlock;
import com.groid.cinematics.added.asterion.block.GreekFireTorchBlockEntity;
import com.groid.cinematics.added.asterion.block.LabyrinthVineBlock;
import com.groid.cinematics.added.asterion.block.LabyrinthVineBlockEntity;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlockEntity;
import com.groid.cinematics.added.asterion.block.OmegaLockBlockEntity;
import com.groid.cinematics.added.asterion.block.PillarBlockEntity;
import com.groid.cinematics.added.asterion.block.RuneBlockEntity;
import com.groid.cinematics.added.asterion.block.SkeletonBlockEntity;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.AsterionConfig;
import com.groid.cinematics.added.asterion.block.*;
import com.groid.cinematics.added.asterion.entity.MinotaurAxeEntity;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.SmokeParticle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

/**
 * GROID: the ported Asterion's client side, a reduction of its {@code port/client} (150 classes): the Minotaur and its weapons through GeckoLib, the arena's block
 * entities, and its particles as vanilla sprites. Not ported: the weapon chains and trails, body poses, cinematics, post effects, ragdolls, telegraph rings, boss bar.
 */
public final class AsterionClient {
    private AsterionClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(AsterionClient::renderers);
        modBus.addListener(AsterionClient::particles);
    }

    /** {@code geo/asterion/<path>.geo.json}, {@code animations/asterion/<path>.animation.json}. */
    private static ResourceLocation geo(String path) { return new ResourceLocation("groidcinematics", "geo/asterion/" + path + ".geo.json"); }
    private static ResourceLocation anim(String path) { return path == null ? null : new ResourceLocation("groidcinematics", "animations/asterion/" + path + ".animation.json"); }
    /** An entity or physics texture: {@code textures/asterion/entity/minotaur.png}. */
    private static ResourceLocation tex(String path) { return new ResourceLocation("groidcinematics", "textures/asterion/" + path + ".png"); }
    /** A block texture, which the copier keeps in the atlas folder: {@code textures/block/asterion/pillar.png}. */
    private static ResourceLocation blockTex(String path) { return new ResourceLocation("groidcinematics", "textures/block/asterion/" + path + ".png"); }

    private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Asterion.MINOTAUR, MinotaurRenderer::new);
        e.registerEntityRenderer(Asterion.MINOTAUR_AXE, AxeRenderer::new);
        e.registerBlockEntityRenderer(Asterion.PILLAR_BLOCK_ENTITY, c -> new BlockGeo<PillarBlockEntity>(b -> geo("block/pillar"), b -> blockTex("pillar"), b -> anim("block/pillar")));
        e.registerBlockEntityRenderer(Asterion.MINOTAUR_DOOR_BLOCK_ENTITY, c -> new BlockGeo<MinotaurDoorBlockEntity>(b -> geo("block/minotaur_door"), b -> blockTex("minotaur_door"), b -> anim("block/minotaur_door")));
        e.registerBlockEntityRenderer(Asterion.BARREL_DOOR_BLOCK_ENTITY, c -> new BlockGeo<BarrelDoorBlockEntity>(b -> geo("block/barrel_door"), b -> blockTex("barrel_door"), b -> anim("block/barrel_door")));
        e.registerBlockEntityRenderer(Asterion.OMEGA_LOCK_BLOCK_ENTITY, c -> new BlockGeo<OmegaLockBlockEntity>(b -> geo("block/omega_lock"), b -> blockTex("omega_lock"), b -> anim("block/omega_lock")));
        e.registerBlockEntityRenderer(Asterion.SKELETON_BLOCK_ENTITY, c -> new BlockGeo<SkeletonBlockEntity>(b -> geo("block/skeleton"), b -> blockTex("skeleton"), b -> anim("block/skeleton")));
        e.registerBlockEntityRenderer(Asterion.RUNE_BLOCK_ENTITY, c -> new BlockGeo<RuneBlockEntity>(b -> geo("block/rune"), b -> blockTex("runes/" + (b.runeIndex() + 1)), b -> anim("block/rune")));
        e.registerBlockEntityRenderer(Asterion.LABYRINTH_VINE_BLOCK_ENTITY, c -> new BlockGeo<LabyrinthVineBlockEntity>(
                b -> geo(b.getBlockState().getValue(LabyrinthVineBlock.FACING) == Direction.UP ? "block/labyrinth_vine_up" : "block/labyrinth_vine"), b -> blockTex("labyrinth_vine"), b -> anim("block/labyrinth_vine")));
        e.registerBlockEntityRenderer(Asterion.GREEK_FIRE_TORCH_BLOCK_ENTITY, c -> new BlockGeo<GreekFireTorchBlockEntity>(
                b -> geo(b.getBlockState().getBlock() instanceof GreekFireTorchBlock t && t.wall ? "block/wall_torch" : "block/floor_torch"), b -> blockTex("torch_no_fire"), b -> anim("block/greek_fire_torch")));
    }

    private static void particles(RegisterParticleProvidersEvent e) {
        for (var smoke : new net.minecraft.core.particles.SimpleParticleType[] {Asterion.RUMBLE_SMOKE, Asterion.DOOR_SMOKE, Asterion.DOOR_DUST, Asterion.MINOTAUR_BELCH_SMOKE}) {
            e.registerSpriteSet(smoke, SmokeParticle.Provider::new);
        }
        for (var fire : new net.minecraft.core.particles.SimpleParticleType[] {Asterion.GREEK_FIRE, Asterion.GREEK_FIRE_SOOT, Asterion.MINOTAUR_BELCH_FIRE, Asterion.BRAZIER_FIRE}) {
            e.registerSpriteSet(fire, FlameParticle.Provider::new);
        }
        for (var bug : new net.minecraft.core.particles.SimpleParticleType[] {Asterion.FLY, Asterion.FIREFLY, Asterion.LAMENTER_TEAR}) {
            e.registerSpriteSet(bug, FlameParticle.SmallFlameProvider::new);
        }
    }

    /** One GeckoLib model whose three resources come from functions of the animatable. */
    private static final class Geo<T extends GeoAnimatable> extends GeoModel<T> {
        private final Function<T, ResourceLocation> model, texture, animation;
        Geo(Function<T, ResourceLocation> model, Function<T, ResourceLocation> texture, Function<T, ResourceLocation> animation) { this.model = model; this.texture = texture; this.animation = animation; }
        @Override public ResourceLocation getModelResource(T a) { return model.apply(a); }
        @Override public ResourceLocation getTextureResource(T a) { return texture.apply(a); }
        @Override public ResourceLocation getAnimationResource(T a) { return animation.apply(a); }
    }

    private static final class BlockGeo<T extends BlockEntity & GeoAnimatable> extends GeoBlockRenderer<T> {
        BlockGeo(Function<T, ResourceLocation> model, Function<T, ResourceLocation> texture, Function<T, ResourceLocation> animation) { super(new Geo<T>(model, texture, animation)); }
        @Override public boolean shouldRenderOffScreen(T b) { return true; }
        @Override public int getViewDistance() { return 128; }
    }

    private static final class MinotaurRenderer extends GeoEntityRenderer<MinotaurEntity> {
        MinotaurRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new Geo<MinotaurEntity>(a -> geo("entity/minotaur"), a -> tex("entity/minotaur"), a -> anim("entity/minotaur")));
            this.shadowRadius = 1.9f;
            float scale = 0.47f * AsterionConfig.INSTANCE.minotaurScale;
            this.scaleWidth = scale;
            this.scaleHeight = scale;
            addRenderLayer(new Eyes(this));
            addRenderLayer(new Weapons(this));
        }
    }

    /** The glowing eyes: the model drawn again with the eyes texture, full bright. */
    private static final class Eyes extends GeoRenderLayer<MinotaurEntity> {
        Eyes(GeoRenderer<MinotaurEntity> r) { super(r); }
        @Override
        public void render(PoseStack poses, MinotaurEntity boss, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial, int light, int overlay) {
            if (boss.isInvisible()) return;
            RenderType eyes = RenderType.eyes(tex(boss.rage() >= 8 ? "entity/minotaur_eyes_rage" : "entity/minotaur_eyes"));
            getRenderer().reRender(model, poses, buffers, boss, eyes, buffers.getBuffer(eyes), partial, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    /** Swords in the hands, the axe in the right hand or on the back: Asterion's weapon layer without its follow-through and trails. */
    private static final class Weapons extends GeoRenderLayer<MinotaurEntity> {
        private static final Weapon AXE = new Weapon(), SWORD = new Weapon();
        private static final GeoObjectRenderer<Weapon> AXE_R = new WeaponRenderer(false), SWORD_R = new WeaponRenderer(true);
        Weapons(GeoRenderer<MinotaurEntity> r) { super(r); }

        @Override
        public void renderForBone(PoseStack poses, MinotaurEntity boss, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial, int light, int overlay) {
            if (boss.isDefeatedBoss()) return;
            poses.pushPose();
            RenderUtils.translateToPivotPoint(poses, bone);
            try {
                String name = bone.getName();
                int mode = boss.renderedWeaponMode();
                if (mode == 2 && (name.equals("hand_itemR") || name.equals("hand_itemL")) && !(name.equals("hand_itemR") ? boss.thrownSwordId(1) >= 0 : boss.thrownSwordId(-1) >= 0)) {
                    poses.pushPose();
                    poses.translate(0.0, 0.375, 0.0);
                    SWORD_R.render(poses, SWORD, buffers, null, null, light);
                    poses.popPose();
                }
                if (mode != 2 && name.equals("lowerbody")) {
                    float age = boss.tickCount + partial;
                    for (int sign = -1; sign <= 1; sign += 2) {
                        float breathe = (float) Math.sin(age * 0.075f + (sign < 0 ? 0.0f : 0.65f));
                        poses.pushPose();
                        poses.translate(sign * 17.0 / 16.0, 1.0625 + breathe * 0.025, 0.1875);
                        poses.mulPose(Axis.XP.rotationDegrees(168.0f + breathe * 1.25f));
                        poses.mulPose(Axis.ZP.rotationDegrees(-sign * 6.0f));
                        poses.translate(0.0, 0.375, 0.0);
                        SWORD_R.render(poses, SWORD, buffers, null, null, light);
                        poses.popPose();
                    }
                }
                if (mode == 1 && !boss.axeInWorld() && name.equals("hand_itemR")) {
                    poses.pushPose();
                    poses.translate(0.0, -2.8125, 0.0);
                    AXE_R.render(poses, AXE, buffers, null, null, light);
                    poses.popPose();
                } else if (mode != 1 && !boss.axeInWorld() && name.equals("body")) {
                    poses.pushPose();
                    poses.translate(0.0, 0.82, 1.42);
                    poses.mulPose(Axis.ZP.rotationDegrees(45.0f));
                    poses.mulPose(Axis.YP.rotationDegrees(90.0f));
                    poses.translate(0.0, -2.8125, 0.0);
                    AXE_R.render(poses, AXE, buffers, null, null, light);
                    poses.popPose();
                }
            } finally {
                poses.popPose();
                // the weapons drew with their own texture through the one shared buffer builder; switching the body's render type back restarts it,
                // or the rest of the body is drawn with the weapon's texture
                buffers.getBuffer(type);
            }
        }
    }

    private static final class Weapon implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
        @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
        @Override public double getTick(Object related) { ClientLevel l = Minecraft.getInstance().level; return l == null ? 0.0 : l.getGameTime(); }
    }

    private static final class WeaponRenderer extends GeoObjectRenderer<Weapon> {
        WeaponRenderer(boolean sword) {
            super(new Geo<Weapon>(a -> geo("physics/" + (sword ? "sword" : "axe")), a -> tex("physics/" + (sword ? "sword" : "axe")), a -> null));
        }
        @Override
        public void preRender(PoseStack poses, Weapon o, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean rerender, float partial, int light, int overlay, float r, float g, float b, float a) {
            super.preRender(poses, o, model, buffers, buffer, rerender, partial, light, overlay, r, g, b, a);
            poses.translate(-0.5, -0.51, -0.5);
        }
    }

    /** The thrown axe or sword in flight (the chain it trails is not drawn). */
    private static final class AxeRenderer extends EntityRenderer<MinotaurAxeEntity> {
        private static final Weapon AXE = new Weapon(), SWORD = new Weapon();
        private static final GeoObjectRenderer<Weapon> AXE_R = new WeaponRenderer(false), SWORD_R = new WeaponRenderer(true);
        AxeRenderer(EntityRendererProvider.Context ctx) { super(ctx); this.shadowRadius = 0.6f; }

        @Override
        public void render(MinotaurAxeEntity e, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
            poses.pushPose();
            poses.mulPose(e.renderRotation(partial));
            poses.scale(e.modelScale(), e.modelScale(), e.modelScale());
            poses.translate(0.0, -e.modelCenterY(), 0.0);
            if (e.isSword()) {
                poses.translate(0.0, 0.375, 0.0);
                SWORD_R.render(poses, SWORD, buffers, null, null, light);
            } else {
                poses.mulPose(Axis.YP.rotationDegrees(-90.0f));
                AXE_R.render(poses, AXE, buffers, null, null, light);
            }
            poses.popPose();
            super.render(e, yaw, partial, poses, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(MinotaurAxeEntity e) { return tex(e.isSword() ? "physics/sword" : "physics/axe"); }
    }
}
