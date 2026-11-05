package com.groid.cinematics.added.monsterexpansion.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public class AnimationMath {
   private static final float RAD = 0.017453292F;

   public AnimationMath() {
   }

   public static Vector3f bedrockToMc(Vector3f bedrockDeg) {
      Quaternionf q = (new Quaternionf()).rotationXYZ(bedrockDeg.x() * 0.017453292F, bedrockDeg.y() * 0.017453292F, bedrockDeg.z() * 0.017453292F);
      Vector3f javaEulers = new Vector3f();
      q.getEulerAnglesZYX(javaEulers);
      return new Vector3f(javaEulers.z, -javaEulers.y, -javaEulers.x);
   }

   public static Vector3f slerp(Vector3f startDeg, Vector3f endDeg, float alpha) {
      Quaternionf qStart = (new Quaternionf()).rotationXYZ(startDeg.x() * 0.017453292F, startDeg.y() * 0.017453292F, startDeg.z() * 0.017453292F);
      Quaternionf qEnd = (new Quaternionf()).rotationXYZ(endDeg.x() * 0.017453292F, endDeg.y() * 0.017453292F, endDeg.z() * 0.017453292F);
      qStart.slerp(qEnd, alpha);
      Vector3f result = new Vector3f();
      qStart.getEulerAnglesXYZ(result);
      return result.mul(57.295776F);
   }
}
