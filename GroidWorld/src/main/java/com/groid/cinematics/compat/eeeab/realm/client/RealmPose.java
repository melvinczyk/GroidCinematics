package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.animate.client.animation.AnimationDefinition;
import com.eeeab.animate.client.animation.KeyframeAnimations;
import com.eeeab.animate.client.model.ModHierarchicalModel;
import com.eeeab.eeeabsmobs.client.model.entity.ModelRealmWarden;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Our moves' clips ({@link RealmClips}, made in Blockbench with tools/bb_realm.py) played on the Realm Warden: the server says which
 * and when ({@code RealmFx.ANIM}); its model ({@link Model}, put in place of the mod's by {@link RealmLook}) adds the clip on top of
 * its own pose, the way it layers its own overlap animations.
 */
public final class RealmPose {
    private record Playing(int clip, float start) {}

    private static final Map<Integer, Playing> NOW = new HashMap<>();

    private RealmPose() {}

    /** Clip {@code clip} on entity {@code entity} from now, {@code skip} ticks into it. */
    public static void play(int entity, int clip, int skip) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(entity);
        if (e == null || clip < 0 || clip >= RealmClips.ALL.length) return;
        NOW.put(entity, new Playing(clip, e.tickCount - skip));
    }

    static void apply(ModelRealmWarden m, EntityRealmWarden e, float ageInTicks) {
        Playing p = NOW.get(e.getId());
        if (p == null) return;
        AnimationDefinition d = RealmClips.ALL[p.clip];
        float t = ageInTicks - p.start;
        if (t < 0 || t > d.lengthInSeconds() * 20F || !e.isAlive()) {
            NOW.remove(e.getId());
            return;
        }
        KeyframeAnimations.animate(m, d, (long) (t * 50F), 1F, ModHierarchicalModel.ANIMATION_VECTOR_CACHE);
    }

    /** The mod's model, playing our clips over its own animation. */
    static final class Model extends ModelRealmWarden {
        Model(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(EntityRealmWarden e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            apply(this, e, ageInTicks);
        }
    }
}
