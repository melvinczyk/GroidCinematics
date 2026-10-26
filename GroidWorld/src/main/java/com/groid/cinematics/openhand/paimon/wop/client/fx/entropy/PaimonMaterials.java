// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL33C;

public final class PaimonMaterials implements AutoCloseable {
   public static PaimonMaterials.Source testSource;
   private int texture;
   private int basalt;

   public PaimonMaterials() throws IOException {
      try {
         this.texture = load("textures/paimon_vfx/flow_engraving.png");
         this.basalt = load("textures/paimon_vfx/basalt_surface.png");
      } catch (RuntimeException | IOException var2) {
         this.close();
         throw var2;
      }
   }

   private static int load(String path) throws IOException {
      InputStream in = testSource != null ? testSource.open(path) : Minecraft.getInstance().getResourceManager().open(new ResourceLocation("groidcinematics", path));

      int var12;
      try {
         BufferedImage image = ImageIO.read(in);
         if (image == null) {
            throw new IOException("Invalid Paimon material texture");
         }

         int w = image.getWidth();
         int h = image.getHeight();
         ByteBuffer pixels = BufferUtils.createByteBuffer(w * h * 4);

         for(int y = 0; y < h; ++y) {
            for(int x = 0; x < w; ++x) {
               int rgba = image.getRGB(x, y);
               pixels.put((byte)(rgba >> 16)).put((byte)(rgba >> 8)).put((byte)rgba).put((byte)(rgba >> 24));
            }
         }

         pixels.flip();
         int texture = GL33C.glGenTextures();
         GL33C.glBindTexture(3553, texture);
         GL33C.glPixelStorei(3317, 4);
         GL33C.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, pixels);
         GL33C.glTexParameteri(3553, 10241, 9987);
         GL33C.glTexParameteri(3553, 10240, 9729);
         GL33C.glTexParameteri(3553, 10242, 10497);
         GL33C.glTexParameteri(3553, 10243, 10497);
         GL33C.glGenerateMipmap(3553);
         var12 = texture;
      } catch (Throwable var10) {
         if (in != null) {
            try {
               in.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (in != null) {
         in.close();
      }

      return var12;
   }

   public int texture() {
      return this.texture;
   }

   public int basalt() {
      return this.basalt;
   }

   public void close() {
      if (this.texture != 0) {
         GL33C.glDeleteTextures(this.texture);
      }

      if (this.basalt != 0) {
         GL33C.glDeleteTextures(this.basalt);
      }

      this.texture = this.basalt = 0;
   }

   @FunctionalInterface
   public interface Source {
      InputStream open(String var1) throws IOException;
   }
}
