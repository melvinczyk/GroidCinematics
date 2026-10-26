package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.client.model.AzazelModel;
import com.benji.netherman.entity.AzazelEntity;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;

/**
 * The mod's Chariot model with our cutscene clips laid over it ({@link AzazelAnims}): when the entity being drawn is a scene's actor,
 * every bone is put where the scene's {@link AzazelAnims.Frame} says (bones it does not name at rest), replacing the mod's own animation
 * by the frame's weight. Any other Chariot is drawn exactly as the mod draws it.
 */
public final class AzazelCineModel extends AzazelModel {
    /** The actor being filmed and what it is doing this frame (set by the scene just before it draws it, cleared after). */
    @Nullable static AzazelEntity actor;
    @Nullable static AzazelAnims.Frame frame;

    @Override
    public void setCustomAnimations(AzazelEntity e, long instanceId, AnimationState<AzazelEntity> state) {
        super.setCustomAnimations(e, instanceId, state);
        AzazelAnims.Frame f = frame;
        if (e != actor || f == null) f = FightMoves.frame(e, state.getPartialTick());
        if (f == null || f.weight <= 0) return;
        float w = Mth.clamp(f.weight, 0, 1);
        for (CoreGeoBone b : getAnimationProcessor().getRegisteredBones()) {
            float[] v = f.bones.get(b.getName());
            if (v == null) v = AzazelAnims.rest(b.getName());
            BoneSnapshot rest = b.getInitialSnapshot();
            // GeckoLib reads Blockbench's X and Y rotations negated
            b.setRotX(Mth.lerp(w, b.getRotX(), rest.getRotX() - v[0] * Mth.DEG_TO_RAD));
            b.setRotY(Mth.lerp(w, b.getRotY(), rest.getRotY() - v[1] * Mth.DEG_TO_RAD));
            b.setRotZ(Mth.lerp(w, b.getRotZ(), rest.getRotZ() + v[2] * Mth.DEG_TO_RAD));
            b.setPosX(Mth.lerp(w, b.getPosX(), -v[3]));
            b.setPosY(Mth.lerp(w, b.getPosY(), v[4]));
            b.setPosZ(Mth.lerp(w, b.getPosZ(), v[5]));
            b.setScaleX(Mth.lerp(w, b.getScaleX(), v[6]));
            b.setScaleY(Mth.lerp(w, b.getScaleY(), v[7]));
            b.setScaleZ(Mth.lerp(w, b.getScaleZ(), v[8]));
        }
    }
}
