// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

public final class MeshBuilder {
   private final int stride;
   private final List<RenderGraph.Attribute> attributes;
   private final RenderGraph.Topology topology;
   private final ByteArrayOutputStream vertices = new ByteArrayOutputStream();
   private final ArrayList<Integer> indices = new ArrayList();

   public MeshBuilder(int stride, List<RenderGraph.Attribute> attributes, RenderGraph.Topology topology) {
      if (stride < 1) {
         throw new IllegalArgumentException("stride");
      } else {
         this.stride = stride;
         this.attributes = List.copyOf(attributes);
         this.topology = topology;
         new RenderGraph.Mesh(new byte[stride], stride, new int[]{0}, attributes, topology);
      }
   }

   public int vertexCount() {
      return this.vertices.size() / this.stride;
   }

   public MeshBuilder vertex(ByteBuffer packed) {
      if (packed.remaining() != this.stride) {
         throw new IllegalArgumentException("Vertex must be exactly " + this.stride + " bytes");
      } else {
         byte[] b = new byte[this.stride];
         packed.get(b);
         this.vertices.writeBytes(b);
         return this;
      }
   }

   public MeshBuilder vertex(float... values) {
      ByteBuffer b = ByteBuffer.allocate(this.stride).order(ByteOrder.nativeOrder());
      if (values.length * 4 != this.stride) {
         throw new IllegalArgumentException("Float vertex does not fill stride");
      } else {
         for(float value : values) {
            b.putFloat(value);
         }

         return this.vertex(b.flip());
      }
   }

   public MeshBuilder index(int index) {
      if (index < 0) {
         throw new IllegalArgumentException("index");
      } else {
         this.indices.add(index);
         return this;
      }
   }

   public MeshBuilder triangle(int a, int b, int c) {
      return this.index(a).index(b).index(c);
   }

   public MeshBuilder quad(int a, int b, int c, int d) {
      return this.triangle(a, b, c).triangle(a, c, d);
   }

   public RenderGraph.Mesh build() {
      if (this.vertexCount() != 0 && !this.indices.isEmpty()) {
         int[] ix = new int[this.indices.size()];

         for(int i = 0; i < ix.length; ++i) {
            ix[i] = this.indices.get(i);
         }

         return new RenderGraph.Mesh(this.vertices.toByteArray(), this.stride, ix, this.attributes, this.topology);
      } else {
         throw new IllegalStateException("Empty mesh");
      }
   }
}
