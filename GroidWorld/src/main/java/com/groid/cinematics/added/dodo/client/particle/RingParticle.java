package com.groid.cinematics.added.dodo.client.particle;

import com.groid.cinematics.added.dodo.init.ModParticle;
import com.groid.cinematics.added.dodo.util.CMMathUtil;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RingParticle extends TextureSheetParticle {
   public float r;
   public float g;
   public float b;
   public float opacity;
   public boolean facesCamera;
   public float yaw;
   public float pitch;
   public float size;
   private final SpriteSet sprites;
   private final RingParticle.EnumRingBehavior behavior;

   public RingParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ, float yaw, float pitch, int duration, float r, float g, float b, float opacity, float size, boolean facesCamera, RingParticle.EnumRingBehavior behavior, SpriteSet sprites) {
      super(world, x, y, z);
      this.sprites = sprites;
      this.setSize(1.0F, 1.0F);
      this.setSpriteFromAge(this.sprites);
      this.size = size * 0.1F;
      this.lifetime = duration;
      this.alpha = 1.0F;
      this.r = r;
      this.g = g;
      this.b = b;
      this.opacity = opacity;
      this.yaw = yaw;
      this.pitch = pitch;
      this.facesCamera = facesCamera;
      this.xd = motionX;
      this.yd = motionY;
      this.zd = motionZ;
      this.behavior = behavior;
   }

   public int getLightColor(float delta) {
      return 240 | super.getLightColor(delta) & 16711680;
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      if (this.age >= this.lifetime) {
         this.remove();
      }

      ++this.age;
   }

   public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
      float var = ((float)this.age + partialTicks) / (float)this.lifetime;
      if (this.behavior == RingParticle.EnumRingBehavior.GROW) {
         this.quadSize = this.size * var;
      } else if (this.behavior == RingParticle.EnumRingBehavior.SHRINK) {
         this.quadSize = this.size * (1.0F - var);
      } else if (this.behavior == RingParticle.EnumRingBehavior.GROW_THEN_SHRINK) {
         this.quadSize = (float)((double)this.size * ((double)(1.0F - var) - Math.pow(2000.0D, (double)(-var))));
      } else {
         this.quadSize = this.size;
      }

      this.alpha = this.opacity * 0.95F * (1.0F - ((float)this.age + partialTicks) / (float)this.lifetime) + 0.05F;
      this.rCol = this.r;
      this.gCol = this.g;
      this.bCol = this.b;
      Vec3 Vector3d = renderInfo.getPosition();
      float f = (float)(Mth.lerp((double)partialTicks, this.xo, this.x) - Vector3d.x());
      float f1 = (float)(Mth.lerp((double)partialTicks, this.yo, this.y) - Vector3d.y());
      float f2 = (float)(Mth.lerp((double)partialTicks, this.zo, this.z) - Vector3d.z());
      Quaternionf quaternionf = new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
      if (this.facesCamera) {
         if (this.roll == 0.0F) {
            quaternionf = renderInfo.rotation();
         } else {
            quaternionf = new Quaternionf(renderInfo.rotation());
            float f3 = Mth.lerp(partialTicks, this.oRoll, this.roll);
            quaternionf.mul(Axis.ZP.rotation(f3));
         }
      } else {
         Quaternionf quatX = CMMathUtil.quatFromRotationXYZ(this.pitch, 0.0F, 0.0F, false);
         Quaternionf quatY = CMMathUtil.quatFromRotationXYZ(0.0F, this.yaw, 0.0F, false);
         quaternionf.mul(quatY);
         quaternionf.mul(quatX);
      }

      Vector3f vector3f1 = new Vector3f(-1.0F, -1.0F, 0.0F);
      quaternionf.transform(vector3f1);
      Vector3f[] avector3f = new Vector3f[]{new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)};
      float f4 = this.getQuadSize(partialTicks);

      for(int i = 0; i < 4; ++i) {
         Vector3f vector3f = avector3f[i];
         quaternionf.transform(vector3f);
         vector3f.mul(f4);
         vector3f.add(f, f1, f2);
      }

      float f7 = this.getU0();
      float f8 = this.getU1();
      float f5 = this.getV0();
      float f6 = this.getV1();
      int j = this.getLightColor(partialTicks);
      buffer.vertex((double)avector3f[0].x(), (double)avector3f[0].y(), (double)avector3f[0].z()).uv(f8, f6).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(j).endVertex();
      buffer.vertex((double)avector3f[1].x(), (double)avector3f[1].y(), (double)avector3f[1].z()).uv(f8, f5).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(j).endVertex();
      buffer.vertex((double)avector3f[2].x(), (double)avector3f[2].y(), (double)avector3f[2].z()).uv(f7, f5).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(j).endVertex();
      buffer.vertex((double)avector3f[3].x(), (double)avector3f[3].y(), (double)avector3f[3].z()).uv(f7, f6).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(j).endVertex();
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static enum EnumRingBehavior {
      SHRINK,
      GROW,
      CONSTANT,
      GROW_THEN_SHRINK;
   }

   public static class RingData implements ParticleOptions {
      public static final ParticleOptions.Deserializer<RingParticle.RingData> DESERIALIZER = new ParticleOptions.Deserializer<RingParticle.RingData>() {
         public RingParticle.RingData fromCommand(ParticleType<RingParticle.RingData> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float yaw = (float)reader.readDouble();
            reader.expect(' ');
            float pitch = (float)reader.readDouble();
            reader.expect(' ');
            float r = (float)reader.readDouble();
            reader.expect(' ');
            float g = (float)reader.readDouble();
            reader.expect(' ');
            float b = (float)reader.readDouble();
            reader.expect(' ');
            float a = (float)reader.readDouble();
            reader.expect(' ');
            float scale = (float)reader.readDouble();
            reader.expect(' ');
            int duration = reader.readInt();
            reader.expect(' ');
            boolean facesCamera = reader.readBoolean();
            return new RingParticle.RingData(yaw, pitch, duration, r, g, b, a, scale, facesCamera, RingParticle.EnumRingBehavior.GROW);
         }

         public RingParticle.RingData fromNetwork(ParticleType<RingParticle.RingData> particleTypeIn, FriendlyByteBuf buffer) {
            return new RingParticle.RingData(buffer.readFloat(), buffer.readFloat(), buffer.readInt(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readBoolean(), RingParticle.EnumRingBehavior.GROW);
         }
      };
      private final float yaw;
      private final float pitch;
      private final float r;
      private final float g;
      private final float b;
      private final float a;
      private final float scale;
      private final int duration;
      private final boolean facesCamera;
      private final RingParticle.EnumRingBehavior behavior;

      public RingData(float yaw, float pitch, int duration, float r, float g, float b, float a, float scale, boolean facesCamera, RingParticle.EnumRingBehavior behavior) {
         this.yaw = yaw;
         this.pitch = pitch;
         this.r = r;
         this.g = g;
         this.b = b;
         this.a = a;
         this.scale = scale;
         this.duration = duration;
         this.facesCamera = facesCamera;
         this.behavior = behavior;
      }

      public void writeToNetwork(FriendlyByteBuf buffer) {
         buffer.writeFloat(this.r);
         buffer.writeFloat(this.g);
         buffer.writeFloat(this.b);
         buffer.writeFloat(this.scale);
         buffer.writeInt(this.duration);
      }

      public String writeToString() {
         return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f %.2f %d %b", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.yaw, this.pitch, this.r, this.g, this.b, this.scale, this.a, this.duration, this.facesCamera);
      }

      public ParticleType<RingParticle.RingData> getType() {
         return (ParticleType)ModParticle.RING.get();
      }

      @OnlyIn(Dist.CLIENT)
      public float getYaw() {
         return this.yaw;
      }

      @OnlyIn(Dist.CLIENT)
      public float getPitch() {
         return this.pitch;
      }

      @OnlyIn(Dist.CLIENT)
      public float getR() {
         return this.r;
      }

      @OnlyIn(Dist.CLIENT)
      public float getG() {
         return this.g;
      }

      @OnlyIn(Dist.CLIENT)
      public float getB() {
         return this.b;
      }

      @OnlyIn(Dist.CLIENT)
      public float getA() {
         return this.a;
      }

      @OnlyIn(Dist.CLIENT)
      public float getScale() {
         return this.scale;
      }

      @OnlyIn(Dist.CLIENT)
      public int getDuration() {
         return this.duration;
      }

      @OnlyIn(Dist.CLIENT)
      public boolean getFacesCamera() {
         return this.facesCamera;
      }

      @OnlyIn(Dist.CLIENT)
      public RingParticle.EnumRingBehavior getBehavior() {
         return this.behavior;
      }

      public static Codec<RingParticle.RingData> CODEC(ParticleType<RingParticle.RingData> particleType) {
         return RecordCodecBuilder.create((codecBuilder) -> codecBuilder.group(Codec.FLOAT.fieldOf("yaw").forGetter(RingParticle.RingData::getYaw), Codec.FLOAT.fieldOf("pitch").forGetter(RingParticle.RingData::getPitch), Codec.FLOAT.fieldOf("r").forGetter(RingParticle.RingData::getR), Codec.FLOAT.fieldOf("g").forGetter(RingParticle.RingData::getG), Codec.FLOAT.fieldOf("b").forGetter(RingParticle.RingData::getB), Codec.FLOAT.fieldOf("a").forGetter(RingParticle.RingData::getA), Codec.FLOAT.fieldOf("scale").forGetter(RingParticle.RingData::getScale), Codec.INT.fieldOf("duration").forGetter(RingParticle.RingData::getDuration), Codec.BOOL.fieldOf("facesCamera").forGetter(RingParticle.RingData::getFacesCamera), Codec.STRING.fieldOf("behavior").forGetter((ringData) -> ringData.getBehavior().toString())).apply(codecBuilder, (yaw, pitch, r, g, b, a, scale, duration, facesCamera, behavior) -> new RingParticle.RingData(yaw, pitch, duration, r, g, b, a, scale, facesCamera, RingParticle.EnumRingBehavior.valueOf(behavior))));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static final class RingFactory implements ParticleProvider<RingParticle.RingData> {
      private final SpriteSet spriteSet;

      public RingFactory(SpriteSet sprite) {
         this.spriteSet = sprite;
      }

      public Particle createParticle(RingParticle.RingData typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new RingParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.getYaw(), typeIn.getPitch(), typeIn.getDuration(), typeIn.getR(), typeIn.getG(), typeIn.getB(), typeIn.getA(), typeIn.getScale(), typeIn.getFacesCamera(), typeIn.getBehavior(), this.spriteSet);
      }
   }
}
