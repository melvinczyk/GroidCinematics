// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.client.gpu;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.stream.IntStream;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.system.MemoryStack;

public final class RenderTarget implements AutoCloseable {
   public final int framebuffer;
   public final int width;
   public final int height;
   public final int depth;
   public final int depthFormat;
   public final int[] color;
   public final int[] formats;

   public RenderTarget(int width, int height, int attachments, int depthFormat) {
      this(width, height, IntStream.range(0, attachments).map((i) -> 34842).toArray(), depthFormat);
   }

   public RenderTarget(int width, int height, int[] formats, int depthFormat) {
      this.width = width;
      this.height = height;
      this.formats = (int[])formats.clone();
      this.depthFormat = depthFormat;
      int attachments = formats.length;
      this.color = new int[attachments];
      this.framebuffer = GL32C.glGenFramebuffers();
      GL32C.glBindFramebuffer(36160, this.framebuffer);
      int d = 0;

      try {
         for(int i = 0; i < attachments; ++i) {
            int internal = formats[i];
            int format = baseFormat(internal);
            int type = pixelType(internal);
            this.color[i] = texture(width, height, internal, format, type, !integer(internal));
            GL32C.glFramebufferTexture2D(36160, '賠' + i, 3553, this.color[i], 0);
         }

         if (depthFormat != 0) {
            boolean stencil = hasStencil(depthFormat);
            int format = stencil ? '蓹' : 6402;
            int type = stencil ? (depthFormat == 36013 ? '趭' : '蓺') : 5126;
            d = texture(width, height, depthFormat, format, type, false);
            GL32C.glFramebufferTexture2D(36160, stencil ? '舚' : '贀', 3553, d, 0);
         }

         MemoryStack stack = MemoryStack.stackPush();

         try {
            IntBuffer buffers = stack.mallocInt(attachments);

            for(int i = 0; i < attachments; ++i) {
               buffers.put('賠' + i);
            }

            buffers.flip();
            GL32C.glDrawBuffers(buffers);
         } catch (Throwable var13) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var12) {
                  var13.addSuppressed(var12);
               }
            }

            throw var13;
         }

         if (stack != null) {
            stack.close();
         }

         int status = GL32C.glCheckFramebufferStatus(36160);
         if (status != 36053) {
            throw new IllegalStateException("Cosmic Entropy FBO: 0x" + Integer.toHexString(status));
         }
      } catch (RuntimeException var14) {
         for(int texture : this.color) {
            if (texture != 0) {
               GL32C.glDeleteTextures(texture);
            }
         }

         if (d != 0) {
            GL32C.glDeleteTextures(d);
         }

         GL32C.glDeleteFramebuffers(this.framebuffer);
         throw var14;
      }

      this.depth = d;
   }

   public boolean hasStencil() {
      return this.depth != 0 && hasStencil(this.depthFormat);
   }

   private static boolean hasStencil(int format) {
      return format == 35056 || format == 36013;
   }

   private static boolean integer(int internal) {
      return internal == 33334;
   }

   private static int baseFormat(int internal) {
      if (internal == 33334) {
         return 36244;
      } else if (internal != 33321 && internal != 33325 && internal != 33326 && internal != 36756) {
         return internal != 33323 && internal != 33327 && internal != 33328 && internal != 36757 ? 6408 : '舧';
      } else {
         return 6403;
      }
   }

   private static int pixelType(int internal) {
      if (internal == 33334) {
         return 5125;
      } else if (internal != 33321 && internal != 33323 && internal != 32856) {
         if (internal != 36756 && internal != 36757 && internal != 36759) {
            if (internal == 32859) {
               return 5123;
            } else if (internal == 32857) {
               return 33640;
            } else {
               return internal == 35898 ? '谻' : 5126;
            }
         } else {
            return 5120;
         }
      } else {
         return 5121;
      }
   }

   private static int texture(int w, int h, int internal, int format, int type, boolean linear) {
      int id = GL32C.glGenTextures();
      GL32C.glBindTexture(3553, id);
      GL32C.glTexImage2D(3553, 0, internal, w, h, 0, format, type, (ByteBuffer)null);
      GL32C.glTexParameteri(3553, 10241, linear ? 9729 : 9728);
      GL32C.glTexParameteri(3553, 10240, linear ? 9729 : 9728);
      GL32C.glTexParameteri(3553, 10242, 33071);
      GL32C.glTexParameteri(3553, 10243, 33071);
      GL32C.glTexParameteri(3553, 34892, 0);
      return id;
   }

   public void bind() {
      GL32C.glBindFramebuffer(36160, this.framebuffer);
      GL32C.glViewport(0, 0, this.width, this.height);
   }

   public void clear() {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         FloatBuffer zero = stack.floats(0.0F, 0.0F, 0.0F, 0.0F);

         for(int i = 0; i < this.color.length; ++i) {
            if (this.formats[i] == 33334) {
               GL32C.glClearBufferuiv(6144, i, stack.ints(0, 0, 0, 0));
            } else {
               GL32C.glClearBufferfv(6144, i, zero);
            }
         }

         if (this.depth != 0) {
            if (this.hasStencil()) {
               GL32C.glClearBufferfi(34041, 0, 1.0F, 0);
            } else {
               GL32C.glClearBufferfv(6145, 0, stack.floats(1.0F));
            }
         }
      } catch (Throwable var5) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }
         }

         throw var5;
      }

      if (stack != null) {
         stack.close();
      }

   }

   public void close() {
      for(int t : this.color) {
         GL32C.glDeleteTextures(t);
      }

      if (this.depth != 0) {
         GL32C.glDeleteTextures(this.depth);
      }

      GL32C.glDeleteFramebuffers(this.framebuffer);
   }
}
