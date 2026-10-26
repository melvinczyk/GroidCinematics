// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import com.groid.cinematics.openhand.paimon.wop.ce.api.render.MeshBuilder;
import com.groid.cinematics.openhand.paimon.wop.ce.api.render.RenderGraph;
import com.groid.cinematics.openhand.paimon.wop.ce.api.render.RenderGraph.AttributeType;
import com.groid.cinematics.openhand.paimon.wop.ce.api.render.RenderGraph.Topology;
import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.ShaderProgram;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.List;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL33C;

public final class PaimonWorldMeshes implements AutoCloseable {
   private static final List<RenderGraph.Attribute> ATTRIBUTES = List.of(new RenderGraph.Attribute(0, 3, AttributeType.FLOAT, false, false, 0), new RenderGraph.Attribute(1, 3, AttributeType.FLOAT, false, false, 12), new RenderGraph.Attribute(2, 2, AttributeType.FLOAT, false, false, 24));
   private final EnumMap<PaimonWorldMeshes.Shape, PaimonWorldMeshes.GpuMesh> meshes = new EnumMap(PaimonWorldMeshes.Shape.class);

   public PaimonWorldMeshes(ShaderProgram program) {
      program.use();
      int id = GL33C.glGetInteger(35725);

      try {
         for(PaimonWorldMeshes.Shape shape : PaimonWorldMeshes.Shape.values()) {
            this.meshes.put(shape, new PaimonWorldMeshes.GpuMesh(geometry(shape), id));
         }

      } catch (RuntimeException var7) {
         this.close();
         throw var7;
      }
   }

   public void draw(PaimonWorldMeshes.Shape shape, int count) {
      ((PaimonWorldMeshes.GpuMesh)this.meshes.get(shape)).draw(count);
   }

   public void close() {
      this.meshes.values().forEach(PaimonWorldMeshes.GpuMesh::close);
      this.meshes.clear();
   }

   private static MeshBuilder builder() {
      return new MeshBuilder(32, ATTRIBUTES, Topology.TRIANGLES);
   }

   public static RenderGraph.Mesh geometry(PaimonWorldMeshes.Shape shape) {
      RenderGraph.Mesh var10000;
      switch (shape) {
         case SPHERE:
            var10000 = sphere(40, 24);
            break;
         case TUBE:
            var10000 = tube(24, 20);
            break;
         case BLADE:
            var10000 = blade();
            break;
         case BASALT:
            var10000 = basalt();
            break;
         case SEAL:
            var10000 = seal();
            break;
         case RING:
            var10000 = ring(96, 8);
            break;
         case CRESCENT:
            var10000 = crescent();
            break;
         case SHARD:
            var10000 = shard();
            break;
         case LANE:
            var10000 = lane();
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private static RenderGraph.Mesh sphere(int sides, int rows) {
      MeshBuilder b = builder();

      for(int y = 0; y <= rows; ++y) {
         for(int a = 0; a <= sides; ++a) {
            double t = (double)a * Math.PI * 2.0D / (double)sides;
            double p = (double)y * Math.PI / (double)rows;
            float x = (float)(Math.sin(p) * Math.cos(t));
            float v = (float)Math.cos(p);
            float z = (float)(Math.sin(p) * Math.sin(t));
            b.vertex(new float[]{x, v, z, x, v, z, (float)a / (float)sides, (float)y / (float)rows});
         }
      }

      for(int y = 0; y < rows; ++y) {
         for(int a = 0; a < sides; ++a) {
            int k = y * (sides + 1) + a;
            if (y > 0) {
               b.triangle(k, k + sides + 1, k + 1);
            }

            if (y < rows - 1) {
               b.triangle(k + 1, k + sides + 1, k + sides + 2);
            }
         }
      }

      return b.build();
   }

   private static RenderGraph.Mesh tube(int sides, int rows) {
      MeshBuilder b = builder();

      for(int y = 0; y <= rows; ++y) {
         for(int a = 0; a <= sides; ++a) {
            double t = (double)a * Math.PI * 2.0D / (double)sides;
            float x = (float)Math.cos(t);
            float z = (float)Math.sin(t);
            b.vertex(new float[]{x, (float)y / (float)rows * 2.0F - 1.0F, z, x, 0.0F, z, (float)a / (float)sides, (float)y / (float)rows});
         }
      }

      for(int y = 0; y < rows; ++y) {
         for(int a = 0; a < sides; ++a) {
            int k = y * (sides + 1) + a;
            b.quad(k, k + 1, k + sides + 2, k + sides + 1);
         }
      }

      for(int end = 0; end < 2; ++end) {
         int c = b.vertexCount();
         b.vertex(new float[]{0.0F, (float)(end * 2 - 1), 0.0F, 0.0F, (float)(end * 2 - 1), 0.0F, 0.5F, (float)end});
         int offset = end * rows * (sides + 1);

         for(int a = 0; a < sides; ++a) {
            if (end == 0) {
               b.triangle(c, offset + a + 1, offset + a);
            } else {
               b.triangle(c, offset + a, offset + a + 1);
            }
         }
      }

      return b.build();
   }

   private static RenderGraph.Mesh ring(int sides, int cross) {
      MeshBuilder b = builder();

      for(int a = 0; a <= sides; ++a) {
         for(int j = 0; j <= cross; ++j) {
            double t = (double)a * Math.PI * 2.0D / (double)sides;
            double p = (double)j * Math.PI * 2.0D / (double)cross;
            float x = (float)Math.cos(t);
            float y = (float)Math.sin(t);
            float c = (float)Math.cos(p);
            float s = (float)Math.sin(p);
            b.vertex(new float[]{x * (0.9F + 0.025F * c), y * (0.9F + 0.025F * c), 0.025F * s, x * c, y * c, s, (float)a / (float)sides, (float)j / (float)cross});
         }
      }

      for(int a = 0; a < sides; ++a) {
         for(int j = 0; j < cross; ++j) {
            int k = a * (cross + 1) + j;
            b.quad(k, k + cross + 1, k + cross + 2, k + 1);
         }
      }

      return b.build();
   }

   private static RenderGraph.Mesh seal() {
      MeshBuilder b = builder();
      int sides = 128;

      for(int z = 0; z < 2; ++z) {
         for(int j = 0; j < 2; ++j) {
            for(int i = 0; i <= sides; ++i) {
               double t = (double)i * Math.PI * 2.0D / (double)sides;
               float x = (float)Math.cos(t);
               float y = (float)Math.sin(t);
               float r = j == 0 ? 0.46F : 0.88F;
               b.vertex(new float[]{x * r, y * r, z == 0 ? -0.009F : 0.009F, 0.0F, 0.0F, z == 0 ? -1.0F : 1.0F, x * r, y * r});
            }
         }
      }

      int n = sides + 1;

      for(int i = 0; i < sides; ++i) {
         b.quad(i, i + 1, n + i + 1, n + i);
         b.quad(2 * n + i, 3 * n + i, 3 * n + i + 1, 2 * n + i + 1);
         b.quad(i, 2 * n + i, 2 * n + i + 1, i + 1);
         b.quad(n + i, n + i + 1, 3 * n + i + 1, 3 * n + i);
      }

      for(int i = 0; i < 8; ++i) {
         double a = (double)i * Math.PI / 4.0D;
         float x = (float)Math.cos(a);
         float y = (float)Math.sin(a);
         box(b, x * 0.72F, y * 0.72F, 0.0F, 0.025F, 0.025F, 0.045F);
      }

      return b.build();
   }

   private static RenderGraph.Mesh crescent() {
      MeshBuilder b = builder();
      int n = 72;

      for(int z = 0; z < 2; ++z) {
         for(int side = 0; side < 2; ++side) {
            for(int i = 0; i <= n; ++i) {
               double a = ((double)i / (double)n * 2.0D - 1.0D) * 1.24D;
               float taper = (float)Math.pow(Math.sin((double)i * Math.PI / (double)n), 0.6D);
               float r = 0.76F + (side == 0 ? -0.08F : 0.075F) * taper;
               b.vertex(new float[]{(float)Math.sin(a) * r, (float)Math.cos(a) * r, (float)(z == 0 ? -1 : 1) * 0.025F * taper, 0.0F, 0.0F, z == 0 ? -1.0F : 1.0F, (float)i / (float)n, (float)side});
            }
         }
      }

      int s = n + 1;

      for(int i = 0; i < n; ++i) {
         b.quad(i, i + 1, s + i + 1, s + i);
         b.quad(2 * s + i, 3 * s + i, 3 * s + i + 1, 2 * s + i + 1);
         b.quad(s + i, s + i + 1, 3 * s + i + 1, 3 * s + i);
         b.quad(i, 2 * s + i, 2 * s + i + 1, i + 1);
      }

      return b.build();
   }

   private static void tri(MeshBuilder b, float[] a, float[] c, float[] d) {
      float x1 = c[0] - a[0];
      float y1 = c[1] - a[1];
      float z1 = c[2] - a[2];
      float x2 = d[0] - a[0];
      float y2 = d[1] - a[1];
      float z2 = d[2] - a[2];
      float nx = y1 * z2 - z1 * y2;
      float ny = z1 * x2 - x1 * z2;
      float nz = x1 * y2 - y1 * x2;
      float l = (float)Math.sqrt((double)(nx * nx + ny * ny + nz * nz));
      l = Math.max(1.0E-7F, l);
      int k = b.vertexCount();

      for(float[] v : new float[][]{a, c, d}) {
         b.vertex(new float[]{v[0], v[1], v[2], nx / l, ny / l, nz / l, v[0] * 0.5F + 0.5F, v[1] * 0.5F + 0.5F});
      }

      b.triangle(k, k + 1, k + 2);
   }

   private static void box(MeshBuilder b, float x, float y, float z, float sx, float sy, float sz) {
      float[][] v = new float[8][];

      for(int i = 0; i < 8; ++i) {
         v[i] = new float[]{x + ((i & 1) == 0 ? -sx : sx), y + ((i & 2) == 0 ? -sy : sy), z + ((i & 4) == 0 ? -sz : sz)};
      }

      int[][] faces = new int[][]{{0, 2, 3, 1}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 4, 6, 2}, {1, 3, 7, 5}};

      for(int[] f : faces) {
         tri(b, v[f[0]], v[f[1]], v[f[2]]);
         tri(b, v[f[0]], v[f[2]], v[f[3]]);
      }

   }

   private static void guardFeather(MeshBuilder b, float rx, float ry, float tx, float ty) {
      float dx = tx - rx;
      float dy = ty - ry;
      float length = (float)Math.sqrt((double)(dx * dx + dy * dy));
      float sx = -dy / length * 0.045F;
      float sy = dx / length * 0.045F;
      float mx = rx + (tx - rx) * 0.4F;
      float my = ry + (ty - ry) * 0.4F;
      float[][] points = new float[][]{{rx, ry, 0.0F}, {tx, ty, 0.0F}, {mx + sx, my + sy, 0.0F}, {mx, my, 0.065F}, {mx - sx, my - sy, 0.0F}, {mx, my, -0.065F}};

      for(int i = 0; i < 4; ++i) {
         tri(b, points[0], points[2 + i], points[2 + (i + 1) % 4]);
         tri(b, points[1], points[2 + (i + 1) % 4], points[2 + i]);
      }

   }

   private static RenderGraph.Mesh blade() {
      MeshBuilder b = builder();
      float[][] lower = new float[][]{{-0.48F, -0.48F, 0.0F}, {0.0F, -0.48F, 0.18F}, {0.48F, -0.48F, 0.0F}, {0.0F, -0.48F, -0.18F}};
      float[][] upper = new float[][]{{-0.28F, 0.57F, 0.0F}, {0.0F, 0.57F, 0.1F}, {0.28F, 0.57F, 0.0F}, {0.0F, 0.57F, -0.1F}};
      float[] tip = new float[]{0.0F, 1.0F, 0.0F};
      float[] base = new float[]{0.0F, -0.5F, 0.0F};

      for(int i = 0; i < 4; ++i) {
         int j = (i + 1) % 4;
         tri(b, lower[i], upper[i], upper[j]);
         tri(b, lower[i], upper[j], lower[j]);
         tri(b, upper[i], tip, upper[j]);
         tri(b, base, lower[j], lower[i]);
      }

      for(int side = -1; side <= 1; side += 2) {
         for(int i = 0; i < 3; ++i) {
            guardFeather(b, (float)side * (0.28F + (float)i * 0.11F), -0.54F, (float)side * (0.67F + (float)i * 0.1F), -0.3F + (float)i * 0.055F);
         }
      }

      box(b, 0.0F, -0.53F, 0.0F, 0.62F, 0.038F, 0.12F);
      box(b, 0.0F, -0.73F, 0.0F, 0.065F, 0.17F, 0.065F);
      box(b, 0.0F, -0.94F, 0.0F, 0.12F, 0.045F, 0.1F);
      return b.build();
   }

   private static RenderGraph.Mesh basalt() {
      MeshBuilder b = builder();
      int sides = 9;
      int rows = 6;
      float[][][] points = new float[rows + 1][sides][3];

      for(int y = 0; y <= rows; ++y) {
         for(int i = 0; i < sides; ++i) {
            double t = (double)y / (double)rows;
            double a = (double)i * Math.PI * 2.0D / (double)sides;
            double flare = 0.52D + 0.53D * Math.pow(1.0D - t, 3.0D) + 0.025D * Math.sin((double)y * 13.4D + (double)i * 3.71D);
            double fracture = 1.0D + 0.07D * Math.sin((double)i * 2.4D + (double)y * 3.76D);
            points[y][i] = new float[]{(float)(Math.cos(a) * flare * fracture + 0.13D * t * t), (float)(t * 2.0D - 1.0D + (y == rows ? 0.12D * Math.sin((double)i * 4.1D) : 0.0D)), (float)(Math.sin(a) * flare * fracture + 0.07D * Math.sin(t * 6.0D))};
         }
      }

      for(int y = 0; y < rows; ++y) {
         for(int i = 0; i < sides; ++i) {
            int k = (i + 1) % sides;
            tri(b, points[y][i], points[y + 1][i], points[y + 1][k]);
            tri(b, points[y][i], points[y + 1][k], points[y][k]);
         }
      }

      for(int i = 0; i < sides; ++i) {
         tri(b, new float[]{0.13F, 1.0F, (float)(0.07D * Math.sin(6.0D))}, points[rows][(i + 1) % sides], points[rows][i]);
         tri(b, new float[]{0.0F, -1.0F, 0.0F}, points[0][i], points[0][(i + 1) % sides]);
      }

      return b.build();
   }

   private static RenderGraph.Mesh shard() {
      MeshBuilder b = builder();
      float[][] v = new float[][]{{0.0F, 1.0F, 0.0F}, {0.0F, -1.0F, 0.0F}, {1.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 1.0F}, {-1.0F, 0.0F, 0.0F}, {0.0F, 0.0F, -1.0F}};

      for(int i = 0; i < 4; ++i) {
         tri(b, v[0], v[2 + i], v[2 + (i + 1) % 4]);
         tri(b, v[1], v[2 + (i + 1) % 4], v[2 + i]);
      }

      return b.build();
   }

   private static RenderGraph.Mesh lane() {
      MeshBuilder b = builder();
      box(b, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.015F);
      return b.build();
   }

   private static final class GpuMesh implements AutoCloseable {
      final int vao = GL33C.glGenVertexArrays();
      final int vbo = GL33C.glGenBuffers();
      final int ebo = GL33C.glGenBuffers();
      final int count;

      GpuMesh(RenderGraph.Mesh spec, int program) {
         this.count = spec.indices().length;
         GL33C.glBindVertexArray(this.vao);
         GL33C.glBindBuffer(34962, this.vbo);
         ByteBuffer bytes = BufferUtils.createByteBuffer(spec.vertices().length);
         bytes.put(spec.vertices()).flip();
         GL33C.glBufferData(34962, bytes, 35044);
         GL33C.glBindBuffer(34963, this.ebo);
         GL33C.glBufferData(34963, spec.indices(), 35044);
         String[] names = new String[]{"aPosition", "aNormal", "aUv"};
         int[] sizes = new int[]{3, 3, 2};
         int[] offset = new int[]{0, 12, 24};

         for(int i = 0; i < 3; ++i) {
            int attribute = GL33C.glGetAttribLocation(program, names[i]);
            if (attribute >= 0) {
               GL33C.glEnableVertexAttribArray(attribute);
               GL33C.glVertexAttribPointer(attribute, sizes[i], 5126, false, 32, (long)offset[i]);
            }
         }

      }

      void draw(int instances) {
         GL33C.glBindVertexArray(this.vao);
         GL33C.glDrawElementsInstanced(4, this.count, 5125, 0L, instances);
      }

      public void close() {
         GL33C.glDeleteVertexArrays(this.vao);
         GL33C.glDeleteBuffers(this.vbo);
         GL33C.glDeleteBuffers(this.ebo);
      }
   }

   public static enum Shape {
      SPHERE,
      TUBE,
      BLADE,
      SEAL,
      RING,
      CRESCENT,
      SHARD,
      LANE,
      BASALT;

      // $FF: synthetic method
      private static PaimonWorldMeshes.Shape[] $values() {
         return new PaimonWorldMeshes.Shape[]{SPHERE, TUBE, BLADE, SEAL, RING, CRESCENT, SHARD, LANE, BASALT};
      }
   }
}
