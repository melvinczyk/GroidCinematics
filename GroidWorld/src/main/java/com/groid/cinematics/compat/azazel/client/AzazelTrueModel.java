package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.client.model.AzazelHumanModel;
import com.benji.netherman.entity.AzazelHumanEntity;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;

/**
 * The mod's True Azazel model with our cutscene clips laid over it ({@link AzazelAnims}, tools/gen_azazel_human_anims.py): when the entity
 * being drawn is a scene's actor every bone is set from the scene's {@link AzazelAnims.Frame} (bones it does not name at rest), replacing
 * the mod's own animation. Any other True Azazel is drawn exactly as the mod draws it.
 */
public final class AzazelTrueModel extends AzazelHumanModel {
    @Nullable static AzazelHumanEntity actor;
    @Nullable static AzazelAnims.Frame frame;

    @Override
    public void setCustomAnimations(AzazelHumanEntity e, long instanceId, AnimationState<AzazelHumanEntity> state) {
        super.setCustomAnimations(e, instanceId, state);
        AzazelAnims.Frame f = frame;
        if (e != actor || f == null || f.weight <= 0) return;
        float w = Mth.clamp(f.weight, 0, 1);
        for (CoreGeoBone b : getAnimationProcessor().getRegisteredBones()) {
            float[] v = f.bones.get(b.getName());
            if (v == null) v = AzazelAnims.rest(b.getName());
            BoneSnapshot rest = b.getInitialSnapshot();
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
