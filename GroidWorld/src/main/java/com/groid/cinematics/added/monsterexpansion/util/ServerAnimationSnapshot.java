package com.groid.cinematics.added.monsterexpansion.util;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import com.groid.cinematics.added.monsterexpansion.client.AnimationSystem;
import com.groid.cinematics.added.monsterexpansion.client.TransformData;
import org.joml.Vector3f;

public class ServerAnimationSnapshot {
   public ServerAnimationSnapshot() {
   }

   public static Map<String, TransformData> computeSnapshot(ResourceLocation animId, float timeInSeconds) {
      Map<String, TransformData> snapshot = new HashMap();
      AnimationSystem.AnimationClip clip = AnimationSystem.getAnimation(animId);
      if (clip == null) {
         return snapshot;
      } else {
         for(Map.Entry<String, AnimationSystem.BoneAnimation> entry : clip.bones.entrySet()) {
            String boneName = (String)entry.getKey();
            AnimationSystem.BoneAnimation boneAnim = (AnimationSystem.BoneAnimation)entry.getValue();
            Vector3f rotation = boneAnim.getRotationAt(timeInSeconds);
            Vector3f position = boneAnim.getPositionAt(timeInSeconds);
            snapshot.put(boneName, new TransformData(rotation, position));
         }

         return snapshot;
      }
   }
}
