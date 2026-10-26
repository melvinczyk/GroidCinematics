// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.client.gpu;

import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL32C;

public final class GeneratedMesh implements AutoCloseable {
   private final int vao;
   private final int vbo;
   private final int count;

   private GeneratedMesh(FloatBuffer vertices) {
      this.count = vertices.remaining() / 2;
      this.vao = GL32C.glGenVertexArrays();
      this.vbo = GL32C.glGenBuffers();
      GL32C.glBindVertexArray(this.vao);
      GL32C.glBindBuffer(34962, this.vbo);
      GL32C.glBufferData(34962, vertices, 35044);
      GL32C.glEnableVertexAttribArray(0);
      GL32C.glVertexAttribPointer(0, 2, 5126, false, 8, 0L);
   }

   public static GeneratedMesh quad() {
      FloatBuffer f = BufferUtils.createFloatBuffer(12);
      f.put(new float[]{-1.0F, -1.0F, 1.0F, -1.0F, 1.0F, 1.0F, -1.0F, -1.0F, 1.0F, 1.0F, -1.0F, 1.0F}).flip();
      return new GeneratedMesh(f);
   }

   public static GeneratedMesh ribbon(int segments) {
      FloatBuffer f = BufferUtils.createFloatBuffer(segments * 12);

      for(int i = 0; i < segments; ++i) {
         float a = (float)i / (float)segments;
         float b = (float)(i + 1) / (float)segments;
         f.put(a).put(-1.0F).put(b).put(-1.0F).put(b).put(1.0F).put(a).put(-1.0F).put(b).put(1.0F).put(a).put(1.0F);
      }

      f.flip();
      return new GeneratedMesh(f);
   }

   public void draw(int instances) {
      GL32C.glBindVertexArray(this.vao);
      GL32C.glDrawArraysInstanced(4, 0, this.count, instances);
   }

   public void close() {
      GL32C.glDeleteBuffers(this.vbo);
      GL32C.glDeleteVertexArrays(this.vao);
   }
}
