package com.groid.cinematics.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.client.model.entity.Maledictus_Model;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.model.geom.ModelPart;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Cataclysm's Maledictus model, posable by our scenes: after his own animation has posed him, {@link MaledictusStage} adds the
 * scene's pose on top (bowed and slumped, the head lifting, the fists, the halberd levelled and raised). Outside our scenes it
 * is his model, untouched. His parts are private fields of Maledictus_Model, found once by name.
 */
public final class MaledictusPoseModel extends Maledictus_Model {
    private final Map<String, ModelPart> parts = new HashMap<>();

    public MaledictusPoseModel(ModelPart root) {
        super(root);
        for (Field f : Maledictus_Model.class.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            try {
                f.setAccessible(true);
                parts.put(f.getName(), (ModelPart) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Maledictus part {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    @Override
    public void setupAnim(Maledictus_Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        MaledictusStage.pose(this, entity);
    }
}
