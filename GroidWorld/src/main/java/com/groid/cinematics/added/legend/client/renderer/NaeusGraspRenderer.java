package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.entity.NaeusGraspEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class NaeusGraspRenderer extends EntityRenderer<NaeusGraspEntity> {
   private static final ResourceLocation NONE = new ResourceLocation("groidcinematics", "textures/lb/entity/naeus.png");
   private static final float[] FINGER_LENGTH = new float[]{0.85F, 1.05F, 1.0F, 0.8F};
   private static final float[] BONE_LENGTH = new float[]{4.2F, 3.2F, 2.6F};
   private static final float SPACING = 2.6F;
   private static final float PALM = 6.0F;
   private static final float WIDTH = 1.5F;
   private static final int[] BONES = new int[]{14342867, 12763834, 10526872};
   private static final int[] JOINTS = new int[]{9737356, 8421496, 7237222};
   private static final int[] CLAWS = new int[]{4860550, 4071540, 3151964};
   private static final int[] TIPS = new int[]{11563263, 10114544, 9061856};
   private static final int[] CRACK = new int[]{14199039, 11563263, 9061856};
   private static final Vector3f SUN = (new Vector3f(-0.35F, 0.8F, 0.48F)).normalize();
   private static final float UNIT = 0.053125F;
   private static final float ARM_TEXEL = 0.1F;
   private VertexConsumer out;
   private Matrix4f pose;
   private float lightLevel;
   private int seed;
   private int part;
   private final Vector3f a = new Vector3f();
   private final Vector3f du = new Vector3f();
   private final Vector3f dv = new Vector3f();
   private final Vector3f normal = new Vector3f();

   public NaeusGraspRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.shadowRadius = 0.0F;
   }

   public ResourceLocation getTextureLocation(NaeusGraspEntity entity) {
      return NONE;
   }

   public boolean shouldRender(NaeusGraspEntity entity, Frustum frustum, double camX, double camY, double camZ) {
      Entity owner = entity.owner();
      AABB box = entity.getBoundingBox();
      if (owner != null) {
         box = box.minmax(owner.getBoundingBox());
      }

      Entity victim = entity.victimEntity();
      if (victim != null && entity.gripping()) {
         box = box.minmax(victim.getBoundingBox());
      }

      return frustum.isVisible(box.inflate(1.0D));
   }

   public void render(NaeusGraspEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
      Entity owner = entity.owner();
      if (owner != null) {
         Vec3 self = lerp(entity, partialTicks);
         Vec3 ownerPos = lerp(owner, partialTicks);
         this.seed = entity.getId() * -1640531535;
         float t = (float)entity.tickCount + partialTicks;
         float rootAngle = (float)entity.getId() * 2.3999631F;
         float rootHeight = 0.75F + (float)Math.floorMod(this.seed >>> 8, 100) / 100.0F * 0.65F;
         Vec3 root = ownerPos.add(Math.cos((double)rootAngle) * 0.32D, (double)rootHeight, Math.sin((double)rootAngle) * 0.32D);
         Entity victim = entity.victimEntity();
         Vec3 hand;
         if (entity.gripping() && victim != null) {
            Vec3 at = lerp(victim, partialTicks);
            Vec3 toward = new Vec3(ownerPos.x - at.x, 0.0D, ownerPos.z - at.z);
            toward = toward.lengthSqr() < 1.0E-4D ? Vec3.ZERO : toward.normalize();
            hand = at.add(toward.scale(0.8D)).add(0.0D, 0.95D, 0.0D);
         } else {
            hand = self.add(0.0D, (double)entity.getBbHeight() * 0.5D, 0.0D);
         }

         this.out = buffers.getBuffer(RenderType.debugQuads());
         this.pose = poseStack.last().pose();
         this.lightLevel = brightness(entity, packedLight, partialTicks);
         this.part = 0;
         Vector3f r = new Vector3f((float)(root.x - self.x), (float)(root.y - self.y), (float)(root.z - self.z));
         Vector3f h = new Vector3f((float)(hand.x - self.x), (float)(hand.y - self.y), (float)(hand.z - self.z));
         Vector3f dir = (new Vector3f(h)).sub(r);
         float length = dir.length();
         if (!(length < 0.05F)) {
            dir.div(length);
            Vector3f wrist = (new Vector3f(h)).sub((new Vector3f(dir)).mul(0.25F));
            this.crack(r, dir);
            this.arm(r, wrist, t);
            this.hand(wrist, dir, entity.clench(partialTicks), t);
         }
      }
   }

   private static Vec3 lerp(Entity e, float partialTicks) {
      return new Vec3(Mth.lerp((double)partialTicks, e.xo, e.getX()), Mth.lerp((double)partialTicks, e.yo, e.getY()), Mth.lerp((double)partialTicks, e.zo, e.getZ()));
   }

   private void crack(Vector3f root, Vector3f dir) {
      Matrix4f m = (new Matrix4f()).translate(root).rotate((new Quaternionf()).rotationTo(0.0F, 1.0F, 0.0F, dir.x, dir.y, dir.z));
      this.box(m, -0.13F, -0.06F, -0.13F, 0.13F, 0.04F, 0.13F, CRACK, true, 0.0625F);
   }

   private void arm(Vector3f from, Vector3f to, float t) {
      Vector3f span = (new Vector3f(to)).sub(from);
      float length = span.length();
      int segments = Math.max(2, Mth.ceil(length / 0.38F));
      Vector3f side = (new Vector3f(span)).cross(0.0F, 1.0F, 0.0F);
      if (side.lengthSquared() < 1.0E-4F) {
         side.set(1.0F, 0.0F, 0.0F);
      }

      side.normalize();
      float arch = Math.min(1.2F, length * 0.12F);
      Vector3f prev = this.point(from, span, side, arch, 0.0F, t);

      for(int i = 1; i <= segments; ++i) {
         float s = (float)i / (float)segments;
         Vector3f next = this.point(from, span, side, arch, s, t);
         Vector3f seg = (new Vector3f(next)).sub(prev);
         float len = seg.length();
         if (len > 1.0E-4F) {
            float w = Mth.lerp(s, 0.15F, 0.11F);
            Matrix4f m = (new Matrix4f()).translate(prev).rotate((new Quaternionf()).rotationTo(0.0F, 1.0F, 0.0F, seg.x / len, seg.y / len, seg.z / len));
            this.box(m, -w * 0.5F, 0.0F, -w * 0.5F, w * 0.5F, len * 0.82F, w * 0.5F, BONES, false, 0.1F);
            float k = w * 0.75F;
            this.box(m, -k, len * 0.82F, -k * 0.8F, k, len, k * 0.8F, JOINTS, false, 0.1F);
         }

         prev = next;
      }

   }

   private Vector3f point(Vector3f from, Vector3f span, Vector3f side, float arch, float s, float t) {
      float bulge = Mth.sin(s * (float)Math.PI);
      float wave = Mth.sin(s * 9.0F - t * 0.35F + (float)this.seed) * 0.09F * bulge;
      return (new Vector3f(span)).mul(s).add(from).add(side.x * wave, arch * bulge + Mth.cos(s * 7.0F + t * 0.3F) * 0.04F * bulge, side.z * wave);
   }

   private void hand(Vector3f wrist, Vector3f dir, float clench, float t) {
      Vector3f right = (new Vector3f(dir)).cross(0.0F, 1.0F, 0.0F);
      if (right.lengthSquared() < 1.0E-4F) {
         right.set(1.0F, 0.0F, 0.0F);
      }

      right.normalize();
      Vector3f up = (new Vector3f(right)).cross(dir).normalize();
      float tremble = Mth.sin(t * 0.9F + (float)this.seed) * 0.05F;
      Matrix4f root = (new Matrix4f()).translate(wrist).mul(new Matrix4f(right.x, right.y, right.z, 0.0F, dir.x, dir.y, dir.z, 0.0F, up.x, up.y, up.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F)).rotateY(tremble).scale(0.053125F);
      float half = 4.6499996F;
      this.box(root, -half + 0.4F, 0.0F, -1.1F, half - 0.4F, 2.0F, 1.1F, JOINTS, false, 0.053125F);

      for(int i = 0; i < 4; ++i) {
         float tipX = ((float)i - 1.5F) * 2.6F;
         float baseX = tipX * 0.6F;
         float dx = tipX - baseX;
         Matrix4f palm = (new Matrix4f(root)).translate(baseX, 2.0F, 0.0F).rotateZ((float)(-Math.atan2((double)dx, 6.0D)));
         this.box(palm, -0.67499995F, 0.0F, -0.6F, 0.67499995F, Mth.sqrt(dx * dx + 36.0F), 0.6F, BONES, false, 0.053125F);
         float close = Mth.clamp(clench * 1.3F - (float)i * 0.1F, 0.0F, 1.0F);
         float curl = Mth.lerp(close, 0.1F, 0.62F) + Mth.sin(t * 0.7F + (float)i * 2.0F + (float)this.seed) * 0.06F * (1.0F - close * 0.6F);
         float spread = ((float)i - 1.5F) * -0.22F * (1.0F - close * 0.6F);
         Matrix4f joint = (new Matrix4f(root)).translate(tipX, 8.0F, 0.0F).rotateZ(spread);
         this.finger(joint, curl, Mth.lerp(close, 0.3F, 0.9F), FINGER_LENGTH[i], 3);
      }

      float thumbClose = Mth.clamp(clench * 1.2F - 0.2F, 0.0F, 1.0F);
      Matrix4f thumb = (new Matrix4f(root)).translate(-half - 0.3F, 2.4F, 0.4F).rotateZ(Mth.lerp(thumbClose, 0.9F, 0.4F));
      this.finger(thumb, Mth.lerp(thumbClose, 0.15F, 0.65F), 0.5F, 0.85F, 2);
   }

   private void finger(Matrix4f joint, float curl, float clawBend, float scale, int bones) {
      float w = 1.5F;

      for(int b = 0; b < bones; ++b) {
         float length = BONE_LENGTH[b + BONE_LENGTH.length - bones] * scale;
         joint.rotateX(curl * (1.0F + (float)b * 0.15F));
         this.box(joint, -w * 0.5F, 0.0F, -w * 0.5F, w * 0.5F, length, w * 0.5F, BONES, false, 0.053125F);
         this.box(joint, -w * 0.62F, -0.35F, -w * 0.62F, w * 0.62F, 0.35F, w * 0.62F, JOINTS, false, 0.053125F);
         joint.translate(0.0F, length, 0.0F);
         w *= 0.9F;
      }

      joint.rotateX(clawBend * 0.6F);
      float claw = 2.4F * scale;
      this.box(joint, -w * 0.42F, 0.0F, -w * 0.42F, w * 0.42F, claw, w * 0.42F, CLAWS, false, 0.053125F);
      joint.translate(0.0F, claw, 0.0F).rotateX(clawBend * 0.5F);
      this.box(joint, -w * 0.25F, 0.0F, -w * 0.25F, w * 0.25F, claw * 0.85F, w * 0.25F, TIPS, true, 0.053125F);
   }

   private void box(Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, int[] tones, boolean glow, float texel) {
      float w = x1 - x0;
      float h = y1 - y0;
      float d = z1 - z0;
      ++this.part;
      this.face(m, x0, y0, z1, w, 0.0F, 0.0F, 0.0F, h, 0.0F, 0.0F, 0.0F, 1.0F, tones, glow, 0, texel);
      this.face(m, x1, y0, z0, -w, 0.0F, 0.0F, 0.0F, h, 0.0F, 0.0F, 0.0F, -1.0F, tones, glow, 1, texel);
      this.face(m, x1, y0, z1, 0.0F, 0.0F, -d, 0.0F, h, 0.0F, 1.0F, 0.0F, 0.0F, tones, glow, 2, texel);
      this.face(m, x0, y0, z0, 0.0F, 0.0F, d, 0.0F, h, 0.0F, -1.0F, 0.0F, 0.0F, tones, glow, 3, texel);
      this.face(m, x0, y1, z1, w, 0.0F, 0.0F, 0.0F, 0.0F, -d, 0.0F, 1.0F, 0.0F, tones, glow, 4, texel);
      this.face(m, x0, y0, z0, w, 0.0F, 0.0F, 0.0F, 0.0F, d, 0.0F, -1.0F, 0.0F, tones, glow, 5, texel);
   }

   private void face(Matrix4f m, float ox, float oy, float oz, float ux, float uy, float uz, float vx, float vy, float vz, float nx, float ny, float nz, int[] tones, boolean glow, int side, float texel) {
      m.transformDirection(nx, ny, nz, this.normal).normalize();
      float shade = glow ? 1.0F : (0.62F + 0.38F * Math.max(0.0F, this.normal.dot(SUN))) * this.lightLevel;
      m.transformPosition(ox, oy, oz, this.a);
      m.transformDirection(ux, uy, uz, this.du);
      m.transformDirection(vx, vy, vz, this.dv);
      int cu = Mth.clamp(Math.round(this.du.length() / texel), 1, 12);
      int cv = Mth.clamp(Math.round(this.dv.length() / texel), 1, 12);
      this.du.div((float)cu);
      this.dv.div((float)cv);

      for(int j = 0; j < cv; ++j) {
         for(int i = 0; i < cu; ++i) {
            float n = noise(i + this.part * 37, j + side * 53, this.seed);
            int rgb = dim(tones[n < 0.6F ? 0 : (n < 0.88F ? 1 : 2)], shade);
            float x = this.a.x + this.du.x * (float)i + this.dv.x * (float)j;
            float y = this.a.y + this.du.y * (float)i + this.dv.y * (float)j;
            float z = this.a.z + this.du.z * (float)i + this.dv.z * (float)j;
            this.vertex(x, y, z, rgb);
            this.vertex(x + this.du.x, y + this.du.y, z + this.du.z, rgb);
            this.vertex(x + this.du.x + this.dv.x, y + this.du.y + this.dv.y, z + this.du.z + this.dv.z, rgb);
            this.vertex(x + this.dv.x, y + this.dv.y, z + this.dv.z, rgb);
         }
      }

   }

   private void vertex(float x, float y, float z, int rgb) {
      this.out.vertex(this.pose, x, y, z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255).endVertex();
   }

   private static float brightness(NaeusGraspEntity entity, int packedLight, float partialTicks) {
      float light = Math.max((float)LightTexture.block(packedLight), (float)LightTexture.sky(packedLight) * ((ClientLevel)entity.level()).getSkyDarken(partialTicks)) / 15.0F;
      return 0.5F + 0.5F * light;
   }

   private static int dim(int rgb, float f) {
      return (int)((float)(rgb >> 16 & 255) * f) << 16 | (int)((float)(rgb >> 8 & 255) * f) << 8 | (int)((float)(rgb & 255) * f);
   }

   private static float noise(int a, int b, int seed) {
      int h = a * 73856093 ^ b * 19349663 ^ seed * 83492791;
      h ^= h >>> 13;
      h *= 1540483477;
      h ^= h >>> 15;
      return (float)(h & 16777215) / 1.6777216E7F;
   }
}
