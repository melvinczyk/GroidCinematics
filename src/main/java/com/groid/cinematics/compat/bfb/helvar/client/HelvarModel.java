package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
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
    static final ResourceLocation ECHO_TEXTURE = com.groid.cinematics.GroidCinematics.id("textures/entity/helvar_echo.png");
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

    /** The Echo's body: his own rig with the armour taken off, his bones under it (tools/gen_helvar_echo.py). */
    static final ResourceLocation ECHO_MODEL = com.groid.cinematics.GroidCinematics.id("geo/entity/helvar_echo.geo.json");

    static boolean soul(UnderworldKnightEntity knight) {
        return HelvarRenderer.echo(knight) || HelvarStage.soulForm(knight);
    }

    @Override
    public ResourceLocation getModelResource(UnderworldKnightEntity knight) {
        return super.getModelResource(knight);            // the Echo wears his own body: only the drawing (HelvarRenderer) makes it a spirit
    }

    @Override
    public ResourceLocation getTextureResource(UnderworldKnightEntity knight) {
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
