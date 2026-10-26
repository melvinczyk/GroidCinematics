package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import net.unusual.block_factorys_bosses.geckolib.MatrixAnimationProcessorTwo;
import net.unusual.block_factorys_bosses.geckolib.util.CustomEntityGeoModel;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;

import java.util.Map;

/**
 * Helvar's model, as Block Factory builds it (its matrix-blending animation processor, the phase-two texture), with our
 * cutscene poses laid over his own animation after it has run ({@link #setCustomAnimations}): each bone a pose names is
 * moved from where his animation put it to where the pose wants it, by the pose's weight. Bones we film by (his visor,
 * hands, blade) have their matrices tracked so the camera can find them.
 */
public final class HelvarModel extends CustomEntityGeoModel<UnderworldKnightEntity> {
    public static final ResourceLocation MODEL = new ResourceLocation("block_factorys_bosses", "knight_boss");
    private static final ResourceLocation PHASE_2_TEXTURE = new ResourceLocation("block_factorys_bosses", "textures/entity/knight_boss_phase2.png");
    static final String[] TRACKED = {"head", "eyes", "chest", "sword", "sword6", "right_hand", "left_hand", "hips", "camera", "torso2", "sword9"};

    private final MatrixAnimationProcessorTwo<UnderworldKnightEntity> processor = new MatrixAnimationProcessorTwo<>(this);
    private BakedGeoModel current;

    public HelvarModel() {
        super(MODEL);
    }

    @Override
    public BakedGeoModel getBakedModel(ResourceLocation location) {
        BakedGeoModel model = GeckoLibCache.getBakedModels().get(location);
        if (model == null) return super.getBakedModel(location);
        if (model != current) {
            processor.setActiveModel(model);
            current = model;
        }
        return current;
    }

    @Override
    public AnimationProcessor<UnderworldKnightEntity> getAnimationProcessor() {
        return processor;
    }

    /** The Echo, or Helvar in his soul form: he wears his own body (phase 2 skin); only the drawing (HelvarRenderer) makes it a spirit. */
    static boolean soul(UnderworldKnightEntity knight) {
        return HelvarRenderer.echo(knight) || HelvarStage.soulForm(knight);
    }

    /**
     * The Echo wears Summoner Scrolls' own echo of him ({@code underworld_knight_summon}, laid out on the same 320 sheet as his body): drawn
     * under our id, so Block Factory's glow layer, which looks for {@code <texture>_emissive}, finds the summon's {@code _glow} beside it.
     */
    private static final ResourceLocation ECHO_TEXTURE = com.groid.cinematics.GroidCinematics.id("textures/entity/helvar/echo_summon.png"),
            ECHO_GLOW = com.groid.cinematics.GroidCinematics.id("textures/entity/helvar/echo_summon_emissive.png");
    private static boolean echoBound;

    @org.jetbrains.annotations.Nullable
    private static ResourceLocation echoTexture() {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("summonerscrolls")) return null;
        if (!echoBound) {
            var tm = Minecraft.getInstance().getTextureManager();
            tm.register(ECHO_TEXTURE, new net.minecraft.client.renderer.texture.SimpleTexture(
                    new ResourceLocation("summonerscrolls", "textures/entity/summon/underworld_knight_summon.png")));
            tm.register(ECHO_GLOW, new net.minecraft.client.renderer.texture.SimpleTexture(
                    new ResourceLocation("summonerscrolls", "textures/entity/summon/underworld_knight_summon_glow.png")));
            echoBound = true;
        }
        return ECHO_TEXTURE;
    }

    /** He is drawn in the summon skin now (the Echo, with Summoner Scrolls installed). */
    static boolean echoSkin(UnderworldKnightEntity knight) {
        return (HelvarRenderer.echo(knight) || HelvarStage.summonedForm(knight)) && net.minecraftforge.fml.ModList.get().isLoaded("summonerscrolls");
    }

    @Override
    public ResourceLocation getTextureResource(UnderworldKnightEntity knight) {
        if (HelvarRenderer.echo(knight) || HelvarStage.summonedForm(knight)) {
            ResourceLocation summon = echoTexture();
            if (summon != null) return summon;
        }
        if (soul(knight)) return PHASE_2_TEXTURE;
        return knight.isTransformed() ? PHASE_2_TEXTURE : super.getTextureResource(knight);
    }

    /** Props in his rig that only some of his animations show (a second sword, a dagger, a skeleton puppet...). */
    private static final java.util.Set<String> HIDDEN = java.util.Set.of("sword2", "sword9", "dagger2", "root_skeleton", "root_skeleton2",
            "sword7", "head_pieces");

    @Override
    public void setCustomAnimations(UnderworldKnightEntity e, long instanceId, AnimationState<UnderworldKnightEntity> state) {
        super.setCustomAnimations(e, instanceId, state);
        for (String name : TRACKED) getBone(name).ifPresent(b -> b.setTrackingMatrices(true));
        SceneCtx c = ClientScenes.ctx();
        HelvarAnims.Frame f = HelvarStage.echoFrame(e);
        if (f == null) {
            if (c == null || !(ClientScenes.script() instanceof HelvarStage.Acting acting) || c.subject() != e) return;
            f = acting.frame(c, e, c.time(Minecraft.getInstance().getFrameTime()));
        }
        if (f == null || f.weight <= 0) return;
        float w = Mth.clamp(f.weight, 0, 1);
        if (f.additive) {
            for (Map.Entry<String, float[]> en : f.bones.entrySet()) {
                var opt = getBone(en.getKey());
                if (opt.isEmpty()) continue;
                CoreGeoBone b = opt.get();
                float[] v = en.getValue();
                b.setRotX(b.getRotX() - w * v[0] * Mth.DEG_TO_RAD);
                b.setRotY(b.getRotY() - w * v[1] * Mth.DEG_TO_RAD);
                b.setRotZ(b.getRotZ() + w * v[2] * Mth.DEG_TO_RAD);
            }
            return;
        }
        // the whole body: every bone the frame names as it says, every other at rest (his own animation replaced)
        for (CoreGeoBone b : getAnimationProcessor().getRegisteredBones()) {
            float[] v = f.bones.get(b.getName());
            if (v == null) v = HelvarAnims.rest(b.getName());
            BoneSnapshot rest = b.getInitialSnapshot();
            // GeckoLib reads Blockbench's X and Y rotations negated
            b.setRotX(Mth.lerp(w, b.getRotX(), rest.getRotX() - v[0] * Mth.DEG_TO_RAD));
            b.setRotY(Mth.lerp(w, b.getRotY(), rest.getRotY() - v[1] * Mth.DEG_TO_RAD));
            b.setRotZ(Mth.lerp(w, b.getRotZ(), rest.getRotZ() + v[2] * Mth.DEG_TO_RAD));
            b.setPosX(Mth.lerp(w, b.getPosX(), v[3]));
            b.setPosY(Mth.lerp(w, b.getPosY(), v[4]));
            b.setPosZ(Mth.lerp(w, b.getPosZ(), v[5]));
            b.setScaleX(Mth.lerp(w, b.getScaleX(), v[6]));
            b.setScaleY(Mth.lerp(w, b.getScaleY(), v[7]));
            b.setScaleZ(Mth.lerp(w, b.getScaleZ(), v[8]));
        }
    }

    private static final float[] HIDDEN_REST = {0, 0, 0, 0, 0, 0, 0, 0, 0};
}
