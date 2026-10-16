// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import com.groid.cinematics.openhand.paimon.wop.ce.api.render.RenderContext;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public record EntropyFrame(Matrix4f view, Matrix4f projection, Matrix4f viewProjection, Matrix4f inverseViewProjection, double cameraX, double cameraY, double cameraZ, long tick, float partialTick, int width, int height, long index) implements RenderContext.Frame {
   public EntropyFrame(Matrix4f view, Matrix4f projection, double x, double y, double z, long tick, float partial, int width, int height, long index) {
      this(new Matrix4f(view), new Matrix4f(projection), (new Matrix4f(projection)).mul(view), (new Matrix4f(projection)).mul(view).invert(), x, y, z, tick, partial, width, height, index);
   }

   public Matrix4fc previousViewProjection() {
      return this.viewProjection;
   }

   public Matrix4fc previousInverseViewProjection() {
      return this.inverseViewProjection;
   }

   public double previousCameraX() {
      return this.cameraX;
   }

   public double previousCameraY() {
      return this.cameraY;
   }

   public double previousCameraZ() {
      return this.cameraZ;
   }

   public boolean historyValid() {
      return false;
   }

   public boolean visible(double x, double y, double z, float radius, double distance) {
      double dx = x - this.cameraX;
      double dy = y - this.cameraY;
      double dz = z - this.cameraZ;
      return dx * dx + dy * dy + dz * dz <= (distance + (double)radius) * (distance + (double)radius) && (new FrustumIntersection(this.viewProjection)).testSphere((float)dx, (float)dy, (float)dz, radius);
   }
}
