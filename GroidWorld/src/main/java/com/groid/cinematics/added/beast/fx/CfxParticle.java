package com.groid.cinematics.added.beast.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a {@link Cfx} effect on the client: its frames played once over its life, tinted, full bright, fading over its last third. A {@link Cfx.Kind#RING}
 * lies flat on the ground and grows from a third of its size; an impact and a puff grow a little; a cut keeps its roll. It does not move.
 */
public class CfxParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final Cfx.Kind kind;
    private final float full;

    CfxParticle(ClientLevel level, double x, double y, double z, CfxOptions o, Cfx.Kind kind, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.kind = kind;
        this.full = Math.max(0.1F, o.size) * 0.5F;   // quadSize is half the width
        this.quadSize = this.full;
        this.lifetime = kind.life;
        this.gravity = 0;
        this.hasPhysics = false;
        this.xd = this.yd = this.zd = 0;
        this.rCol = ((o.rgb >> 16) & 255) / 255F;
        this.gCol = ((o.rgb >> 8) & 255) / 255F;
        this.bCol = (o.rgb & 255) / 255F;
        this.roll = this.oRoll = o.roll * Mth.DEG_TO_RAD;
        this.setSpriteFromAge(sprites);
        this.grow(0);
    }

    private void grow(float t) {
        this.quadSize = switch (this.kind) {
            case RING -> this.full * (0.35F + 0.65F * t);
            case IMPACT, PUFF -> this.full * (0.8F + 0.4F * t);
            default -> this.full;
        };
        this.alpha = t < 0.66F ? 1F : 1F - (t - 0.66F) / 0.34F;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.setSpriteFromAge(this.sprites);
        this.grow(this.age / (float) this.lifetime);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;   // full bright: an effect is its own light
    }

    @Override
    public void render(VertexConsumer buf, Camera camera, float pt) {
        if (!this.kind.flat) {
            super.render(buf, camera, pt);
            return;
        }
        // laid flat on the ground (both faces: seen from above and from below a ledge)
        Vec3 cam = camera.getPosition();
        float x = (float) (Mth.lerp(pt, this.xo, this.x) - cam.x()), y = (float) (Mth.lerp(pt, this.yo, this.y) - cam.y()) + 0.06F,
                z = (float) (Mth.lerp(pt, this.zo, this.z) - cam.z());
        float s = this.getQuadSize(pt), u0 = this.getU0(), u1 = this.getU1(), v0 = this.getV0(), v1 = this.getV1();
        int light = this.getLightColor(pt);
        float[][] c = {{-s, -s, u1, v1}, {-s, s, u1, v0}, {s, s, u0, v0}, {s, -s, u0, v1}};
        for (int i = 0; i < 4; i++)
            buf.vertex(x + c[i][0], y, z + c[i][1]).uv(c[i][2], c[i][3]).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        for (int i = 3; i >= 0; i--)
            buf.vertex(x + c[i][0], y, z + c[i][1]).uv(c[i][2], c[i][3]).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
    }

    public static final class Provider implements ParticleProvider<CfxOptions> {
        private final SpriteSet sprites;
        private final Cfx.Kind kind;

        Provider(SpriteSet sprites, Cfx.Kind kind) {
            this.sprites = sprites;
            this.kind = kind;
        }

        @Override
        public Particle createParticle(CfxOptions o, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new CfxParticle(level, x, y, z, o, this.kind, this.sprites);
        }
    }
}
