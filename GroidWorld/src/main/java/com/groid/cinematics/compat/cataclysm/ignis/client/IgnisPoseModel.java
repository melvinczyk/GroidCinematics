package com.groid.cinematics.compat.cataclysm.ignis.client;

import com.github.L_Ender.cataclysm.client.model.entity.Ignis_Model;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedModelBox;
import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Cataclysm's Ignis model, posable by our scenes: after his own animation has posed him, {@link IgnisStage} adds the scene's
 * pose on top (slumped in the pillar, the sword raised, levelled, the shield slammed down), and the whole model can be drawn
 * darker or tinted (his fire dying). Outside our scenes it is his model, untouched.
 * <p>
 * His bones are private fields of Ignis_Model; they are found once by name (Cataclysm's own names, the same in every
 * environment). A bone that is not there is skipped.
 */
public final class IgnisPoseModel extends Ignis_Model {
    private final Map<String, AdvancedModelBox> bones = new HashMap<>();
    private float tr = 1, tg = 1, tb = 1;

    public IgnisPoseModel() {
        super();
        for (Field f : Ignis_Model.class.getDeclaredFields()) {
            if (f.getType() != AdvancedModelBox.class) continue;
            try {
                f.setAccessible(true);
                bones.put(f.getName(), (AdvancedModelBox) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Ignis bone {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public AdvancedModelBox bone(String name) {
        return bones.get(name);
    }

    @Override
    public void setupAnim(Ignis_Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        tr = tg = tb = 1;
        IgnisStage.pose(this, entity);
    }

    /** Multiplies the model's colour this frame (1 1 1: as he is). */
    void tint(float r, float g, float b) {
        tr = r;
        tg = g;
        tb = b;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        super.renderToBuffer(pose, buffer, light, overlay, r * tr, g * tg, b * tb, a);
    }

    /** Draws the model again as it is posed, in another buffer and colour (the glow passes); the tint left out. */
    void renderPlain(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        super.renderToBuffer(pose, buffer, light, overlay, r, g, b, a);
    }
}
