package com.groid.cinematics.memory.delve.kin.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.delve.kin.Hollowmaw;
import com.groid.cinematics.memory.delve.kin.KinFoes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws the wave-3 set mobs at their render scale (the geo is never scaled: docs/MOB_ART.md rule 12), with their glowmasks. */
public final class KinRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {
    private final float scale;

    public KinRenderer(EntityRendererProvider.Context ctx, String id, float scale, float shadow, boolean glow) {
        this(ctx, new Model<>(id), scale, shadow, glow);
    }

    private KinRenderer(EntityRendererProvider.Context ctx, Model<T> model, float scale, float shadow, boolean glow) {
        super(ctx, model);
        this.scale = scale;
        shadowRadius = shadow;
        if (glow) addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buffers, int light) {
        float s = scale * (entity instanceof Hollowmaw h ? h.growth() : entity instanceof com.groid.cinematics.memory.delve.kin.NuclearSlime sl ? sl.sizeScale() : 1f);
        ps.pushPose();
        ps.scale(s, s, s);
        super.render(entity, yaw, partialTick, ps, buffers, light);
        ps.popPose();
    }

    @Override
    public net.minecraft.client.renderer.RenderType getRenderType(T animatable, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        if (animatable instanceof com.groid.cinematics.memory.delve.kin.PrisonSentinel || animatable instanceof com.groid.cinematics.memory.delve.kin.Banshaa
                || animatable instanceof com.groid.cinematics.memory.delve.kin.Shackled || animatable instanceof com.groid.cinematics.memory.delve.kin.ShockCube)
            return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);
        if (animatable instanceof com.groid.cinematics.memory.delve.kin.NuclearSlime) return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);
        return super.getRenderType(animatable, texture, buffers, partialTick);
    }

    @Override
    public void preRender(PoseStack pose, T e, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int light, int overlay, float r, float g, float b, float a) {
        if (e instanceof Hollowmaw h) model.getBone("bodyfed1").ifPresent(bone -> bone.setHidden(h.meals() == 0));
        if (e instanceof com.groid.cinematics.memory.delve.kin.SarcophagusBearer sb) model.getBone("lid").ifPresent(bone -> bone.setHidden(!sb.hasLid()));
        if (e instanceof com.groid.cinematics.memory.delve.kin.PrisonSentinel ps) model.getBone("Shield").ifPresent(bone -> bone.setHidden(!ps.shielded()));
        if (e instanceof com.groid.cinematics.memory.delve.kin.PillarSentinel ps)      // the sweep arm: its synced angle, no clip
            model.getBone("arm").ifPresent(bone -> bone.setRotY((float) Math.toRadians(ps.armAngle(partialTick))));
        if (e instanceof com.groid.cinematics.memory.delve.kin.ObserverArray oa) {
            model.getBone("eye_r").ifPresent(bone -> bone.setHidden(oa.eyes() < 3));
            model.getBone("eye_l").ifPresent(bone -> bone.setHidden(oa.eyes() < 2));
        }
        if (e instanceof com.groid.cinematics.memory.delve.kin.BlisteredBrute bb) {
            String[] boils = {"boil_back", "boil_l", "boil_r"};
            for (int i = 0; i < 3; i++) {
                boolean gone = bb.burst(i);
                model.getBone(boils[i]).ifPresent(bone -> bone.setHidden(gone));
            }
        }
        super.preRender(pose, e, model, buffers, buffer, isReRender, partialTick, light, overlay, r, g, b, a);
    }

    private static final class Model<T extends GeoEntity> extends GeoModel<T> {
        private final ResourceLocation geo, anim, tex;

        Model(String id) {
            this(GroidCinematics.id("geo/delve/" + id + ".geo.json"), GroidCinematics.id("animations/delve/" + id + ".animation.json"),
                    GroidCinematics.id("textures/entity/delve/" + id + ".png"));
        }

        /** A model shipped elsewhere in our assets (the Prison Sentinel: the Memory Hall's Ice Sentinel port). */
        Model(ResourceLocation geo, ResourceLocation anim, ResourceLocation tex) {
            this.geo = geo;
            this.anim = anim;
            this.tex = tex;
        }

        @Override
        public ResourceLocation getModelResource(T a) {
            return geo;
        }

        @Override
        public ResourceLocation getTextureResource(T a) {
            if (a instanceof com.groid.cinematics.memory.delve.kin.ShockCube sc && sc.charged()) {             // its own four crackle frames, cycling
                int f = (int) ((((net.minecraft.world.entity.Entity) a).tickCount / 2) % 4);
                if (f > 0) return new ResourceLocation(tex.getNamespace(), tex.getPath().replace(".png", "_" + f + ".png"));
            }
            if (a instanceof com.groid.cinematics.memory.delve.kin.PatinaWarden w && w.stage() > 0)        // its plates' weathering stage
                return new ResourceLocation(tex.getNamespace(), tex.getPath().replace(".png", "_" + w.stage() + ".png"));
            return tex;
        }

        @Override
        public ResourceLocation getAnimationResource(T a) {
            return anim;
        }
    }

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(KinFoes.SHRIEKWING.get(), c -> new KinRenderer<>(c, "shriekwing", 1.0f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.RESONANT_CUSTODIAN.get(), c -> new KinRenderer<>(c, "resonant_custodian", 0.6f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.ECHO_RELIQUARY.get(), c -> new KinRenderer<>(c, "echo_reliquary", 1.5f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.HOLLOWMAW.get(), c -> new KinRenderer<>(c, "hollowmaw", 1.7f, 1.4f, true));
        e.registerEntityRenderer(KinFoes.ASPIS_TWIN_SHIELD.get(), c -> new KinRenderer<>(c, "aspis_twin_shield", 0.62f, 0.6f, false));
        e.registerEntityRenderer(KinFoes.STYMPHALIAN_HARPY.get(), c -> new KinRenderer<>(c, "stymphalian_harpy", 0.75f, 0.4f, false));
        e.registerEntityRenderer(KinFoes.BRONZE_CICADA.get(), c -> new KinRenderer<>(c, "bronze_cicada", 1.0f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.MAZE_SCORPION.get(), c -> new KinRenderer<>(c, "maze_scorpion", 1.2f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.ARACHNE.get(), c -> new KinRenderer<>(c, "arachne", 2.2f, 1.6f, true));
        e.registerEntityRenderer(KinFoes.ARC_SPIDER.get(), c -> new KinRenderer<>(c, "arc_spider", 0.9f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.COFFER_MIMIC.get(), c -> new KinRenderer<>(c, "coffer_mimic", 1.3f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.DWARVEN_BELLOWS.get(), c -> new KinRenderer<>(c, "dwarven_bellows", 0.85f, 0.5f, true));
        e.registerEntityRenderer(KinFoes.CRUCIBLE_GUARDIAN.get(), c -> new KinRenderer<>(c, "crucible_guardian", 1.0f, 1.0f, true));
        e.registerEntityRenderer(KinFoes.PRESSURE_JUNCTION.get(), c -> new KinRenderer<>(c, "pressure_junction", 1.05f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.NUCLEAR_SLIME.get(), c -> new KinRenderer<>(c, "nuclear_slime", 2.0f, 0.9f, true));
        e.registerEntityRenderer(KinFoes.HAZMAT_TROOPER.get(), c -> new KinRenderer<>(c, "hazmat_trooper", 1.0f, 0.5f, true));
        e.registerEntityRenderer(KinFoes.BLISTERED_BRUTE.get(), c -> new KinRenderer<>(c, "blistered_brute", 1.6f, 1.1f, true));
        e.registerEntityRenderer(KinFoes.SARCOPHAGUS_BEARER.get(), c -> new KinRenderer<>(c, "sarcophagus_bearer", 1.1f, 0.6f, false));
        e.registerEntityRenderer(KinFoes.SARCOPHAGUS_CRAB.get(), c -> new KinRenderer<>(c, "sarcophagus_crab", 1.0f, 1.6f, true));
        e.registerEntityRenderer(KinFoes.PATINA_WARDEN.get(), c -> new KinRenderer<>(c, "patina_warden", 1.1f, 1.4f, true));
        e.registerEntityRenderer(KinFoes.COPPERSMITH.get(), c -> new KinRenderer<>(c, "coppersmith", 1.0f, 0.5f, false));
        e.registerEntityRenderer(KinFoes.COIL_WISP.get(), c -> new KinRenderer<>(c, "coil_wisp", 1.6f, 0.3f, true));
        e.registerEntityRenderer(KinFoes.VERDIGRIS_MITE.get(), c -> new KinRenderer<>(c, "verdigris_mite", 1.0f, 0.3f, false));
        e.registerEntityRenderer(KinFoes.ROD_SENTRY.get(), c -> new KinRenderer<>(c, "rod_sentry", 1.0f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.DEGAUSSER.get(), c -> new KinRenderer<>(c, "degausser", 2.5f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.REPULSOR.get(), c -> new KinRenderer<>(c, "repulsor", 0.85f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.LODESTONE_SHULKER.get(), c -> new KinRenderer<>(c, "lodestone_shulker", 1.0f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.FERROUS_HOUND.get(), c -> new KinRenderer<>(c, "ferrous_hound", 1.1f, 0.5f, false));
        e.registerEntityRenderer(KinFoes.OBSERVER_ARRAY.get(), c -> new KinRenderer<>(c, "observer_array", 3.0f, 1.4f, true));
        e.registerEntityRenderer(KinFoes.MAGPIE_DRONE.get(), c -> new KinRenderer<>(c, "magpie_drone", 1.0f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.FERRO_SPIKER.get(), c -> new KinRenderer<>(c, "ferro_spiker", 1.0f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.LODESTONE_MANEATER.get(), c -> new KinRenderer<>(c, "lodestone_maneater", 1.0f, 1.2f, true));
        e.registerEntityRenderer(KinFoes.RAD_TICK.get(), c -> new KinRenderer<>(c, "rad_tick", 1.0f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.SLUDGE_TOAD.get(), c -> new KinRenderer<>(c, "sludge_toad", 1.0f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.QUILLBACK.get(), c -> new KinRenderer<>(c, "quillback", 1.0f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.ISOTOPE_BEETLE.get(), c -> new KinRenderer<>(c, "isotope_beetle", 1.0f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.WALLWRIGHT.get(), c -> new KinRenderer<>(c, "wallwright", 1.0f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.RUBBLE_MIMIC.get(), c -> new KinRenderer<>(c, "rubble_mimic", 1.0f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.PILLAR_SENTINEL.get(), c -> new KinRenderer<>(c, "pillar_sentinel", 1.0f, 0.5f, true));
        e.registerEntityRenderer(KinFoes.FALLOUT_FLY.get(), c -> new KinRenderer<>(c, "fallout_fly", 1.6f, 0.3f, true));
        e.registerEntityRenderer(KinFoes.SULFUR_SHELLBACK.get(), c -> new KinRenderer<>(c, "sulfur_shellback", 1.0f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.COPPER_REANIMATE.get(), c -> new KinRenderer<>(c, "copper_reanimate", 0.8f, 1.0f, true));
        e.registerEntityRenderer(KinFoes.BANSHAA.get(), c -> new KinRenderer<>(c, "banshaa", 0.9f, 0.5f, false));
        e.registerEntityRenderer(KinFoes.SHACKLED.get(), c -> new KinRenderer<>(c, "shackled", 1.0f, 0.4f, false));
        e.registerEntityRenderer(KinFoes.FROST_SEER.get(), c -> new KinRenderer<>(c, "frost_seer", 0.95f, 0.5f, true));
        e.registerEntityRenderer(KinFoes.SNOWFLAKE_SPIDER.get(), c -> new KinRenderer<>(c, "snowflake_spider", 0.9f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.GHASTLY_GENERAL.get(), c -> new KinRenderer<>(c, "ghastly_general", 1.1f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.MAGMA_WATCHER.get(), c -> new KinRenderer<>(c, "magma_watcher", 0.9f, 1.0f, true));
        e.registerEntityRenderer(KinFoes.SHOCK_CUBE.get(), c -> new KinRenderer<>(c, "shock_cube", 0.9f, 0.4f, false));
        e.registerEntityRenderer(KinFoes.PRISON_SENTINEL.get(), c -> new KinRenderer<>(c, new Model<>(GroidCinematics.id("geo/ei/icesentinelr.geo.json"),
                GroidCinematics.id("animations/ei/icesentinelr.animation.json"), GroidCinematics.id("textures/ei/entities/icesentinelbosstextu.png")), 0.55f, 1.2f, false));
        e.registerEntityRenderer(KinFoes.FALLOUT_INCARNATION.get(), c -> new KinRenderer<>(c, "fallout_incarnation", 0.9f, 1.2f, true));
        e.registerEntityRenderer(KinFoes.SUMP_WYRM.get(), c -> new KinRenderer<>(c, "sump_wyrm", 0.4f, 1.6f, true));
    }
}
