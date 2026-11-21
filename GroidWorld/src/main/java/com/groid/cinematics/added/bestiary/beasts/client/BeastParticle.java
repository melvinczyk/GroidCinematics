/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleProvider
 *  net.minecraft.client.particle.ParticleRenderType
 *  net.minecraft.client.particle.SpriteSet
 *  net.minecraft.client.particle.TextureSheetParticle
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.inventory.InventoryMenu
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Glow;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Vector3f;

public class BeastParticle
extends TextureSheetParticle {
    private final Kind kind;
    private final SpriteSet sprites;
    private final float base;
    private float spin;
    private float sway;
    private final float r0;
    private final float g0;
    private final float b0;
    private int bounces;
    private int variant;
    private int frame0;
    private float phase;

    BeastParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, Glow o, Kind kind, SpriteSet sprites) {
        super(level, x, y, z);
        this.kind = kind;
        this.sprites = sprites;
        this.quadSize = this.base = o.size() * 0.25f;
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.hasPhysics = kind == Kind.SAND || kind == Kind.MAGMA || kind == Kind.SHARD || kind == Kind.SPARK || kind == Kind.FROST || kind == Kind.SPRAY;
        this.sway = this.random.nextFloat() * ((float)Math.PI * 2);
        float r = (float)(o.colour() >> 16 & 0xFF) / 255.0f;
        float g = (float)(o.colour() >> 8 & 0xFF) / 255.0f;
        float b = (float)(o.colour() & 0xFF) / 255.0f;
        float shade = 0.9f + this.random.nextFloat() * 0.2f;
        this.setColor(Math.min(1.0f, r * shade), Math.min(1.0f, g * shade), Math.min(1.0f, b * shade));
        this.r0 = this.rCol;
        this.g0 = this.gCol;
        this.b0 = this.bCol;
        this.roll = this.oRoll = this.random.nextFloat() * ((float)Math.PI * 2);
        switch (kind) {
            case SMOKE: {
                this.lifetime = 70 + this.random.nextInt(50);
                this.friction = 0.94f;
                this.gravity = -0.012f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.03f;
                this.alpha = 0.85f;
                break;
            }
            case FLAME: {
                this.lifetime = 12 + this.random.nextInt(10);
                this.friction = 0.9f;
                this.gravity = -0.025f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.06f;
                this.roll = this.oRoll = (this.random.nextFloat() - 0.5f) * 0.4f;
                break;
            }
            case FIRE: {
                float pick = this.random.nextFloat();
                this.variant = pick < 0.45f ? 0 : (pick < 0.8f ? 1 : 2);
                this.phase = this.random.nextFloat() * 6.28f;
                this.frame0 = this.random.nextInt(8);
                this.lifetime = 10 + this.random.nextInt(22);
                this.friction = 0.92f - this.random.nextFloat() * 0.06f;
                this.gravity = -0.012f;
                this.quadSize = this.base * 0.6f * (1.0f + this.random.nextFloat() * 0.5f);
                if (this.variant == 1) {
                    this.quadSize *= 0.6f;
                    this.lifetime = 8 + this.random.nextInt(12);
                    this.yd += 0.03 + (double)this.random.nextFloat() * 0.03;
                    break;
                }
                if (this.variant != 2) break;
                this.quadSize = 0.05f + this.random.nextFloat() * 0.05f;
                this.lifetime = 10 + this.random.nextInt(10);
                this.xd += (double)(this.random.nextFloat() - 0.5f) * 0.25;
                this.zd += (double)(this.random.nextFloat() - 0.5f) * 0.25;
                this.yd += 0.1 + (double)this.random.nextFloat() * 0.12;
                this.gravity = 0.04f;
                this.friction = 0.96f;
                break;
            }
            case EMBER: {
                this.lifetime = 6 + this.random.nextInt(12);
                this.friction = 0.94f;
                this.gravity = -0.05f;
                this.quadSize = 0.045f + this.random.nextFloat() * 0.05f;
                break;
            }
            case FIERY: {
                this.lifetime = 30 + this.random.nextInt(24);
                this.friction = 0.93f;
                this.gravity = -0.018f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.03f;
                break;
            }
            case THICK: {
                this.lifetime = 110 + this.random.nextInt(50);
                this.friction = 0.9f;
                this.gravity = -0.004f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.01f;
                this.alpha = 0.97f;
                break;
            }
            case SPARK: {
                this.lifetime = 18 + this.random.nextInt(16);
                this.friction = 0.96f;
                this.gravity = 0.05f;
                break;
            }
            case FROST: {
                this.lifetime = 70 + this.random.nextInt(50);
                this.friction = 0.9f;
                this.gravity = 0.012f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.08f;
                break;
            }
            case SHARD: {
                this.lifetime = 40 + this.random.nextInt(20);
                this.friction = 0.985f;
                this.gravity = 0.07f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.6f;
                break;
            }
            case SAND: {
                this.lifetime = 24 + this.random.nextInt(16);
                this.friction = 0.97f;
                this.gravity = 0.05f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.2f;
                break;
            }
            case SPRAY: {
                this.lifetime = 18 + this.random.nextInt(14);
                this.friction = 0.97f;
                this.gravity = 0.045f;
                this.alpha = 0.8f;
                break;
            }
            case INK: {
                this.lifetime = 60 + this.random.nextInt(40);
                this.friction = 0.9f;
                this.gravity = -0.002f;
                this.alpha = 0.9f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.02f;
                break;
            }
            case MAGMA: {
                this.lifetime = 30 + this.random.nextInt(20);
                this.friction = 0.97f;
                this.gravity = 0.05f;
                this.spin = (this.random.nextFloat() - 0.5f) * 0.2f;
                break;
            }
            case DUST: {
                this.lifetime = 34 + this.random.nextInt(18);
                this.friction = 0.9f;
                this.gravity = -0.001f;
                this.alpha = 0.75f;
            }
        }
        this.setSprite(sprites.get(kind == Kind.SMOKE || kind == Kind.FLAME || kind == Kind.DUST || kind == Kind.INK || kind == Kind.EMBER || kind == Kind.FIERY ? 0 : this.random.nextInt(4), 4));
        if (kind == Kind.SHARD || kind == Kind.FROST) {
            this.setSprite(sprites.get(this.random.nextInt(8), 8));
            this.quadSize *= 0.6f + this.random.nextFloat() * 0.8f;
        }
        if (kind == Kind.FIRE && this.variant != 0) {
            this.setSprite(sprites.get(this.frame0, 8));
        }
        if (kind == Kind.FIRE && this.variant == 0) {
            this.setSprite((TextureAtlasSprite)Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(new ResourceLocation(this.random.nextBoolean() ? "block/fire_0" : "block/fire_1")));
        }
        if (kind == Kind.FIRE || kind == Kind.EMBER) {
            this.oRoll = 0.0f;
            this.roll = 0.0f;
        }
        if (kind == Kind.FLAME) {
            this.setColor(1.0f, 0.96f, 0.78f);
        }
    }

    public void tick() {
        double vy0 = this.yd;
        boolean wasDown = this.onGround;
        if (this.kind == Kind.FROST && !this.onGround) {
            this.xd += (double)Mth.sin((float)((float)this.age * 0.25f + this.sway)) * 0.0035;
            this.zd += (double)Mth.cos((float)((float)this.age * 0.21f + this.sway)) * 0.0035;
            if (this.yd < -0.06) {
                this.yd = -0.06;
            }
        }
        super.tick();
        if (this.onGround && !wasDown) {
            if ((this.kind == Kind.SHARD || this.kind == Kind.SPARK || this.kind == Kind.MAGMA) && vy0 < -0.08 && this.bounces < 2) {
                this.yd = -vy0 * 0.35;
                this.xd *= 0.7;
                this.zd *= 0.7;
                this.onGround = false;
                ++this.bounces;
            } else if (this.kind == Kind.FROST || this.kind == Kind.SAND || this.kind == Kind.SPRAY) {
                this.zd = 0.0;
                this.xd = 0.0;
                this.spin = 0.0f;
                this.age = Math.max(this.age, (int)((float)this.lifetime * 0.7f));
            }
        }
        if (this.onGround && this.kind == Kind.SHARD) {
            this.xd *= 0.8;
            this.zd *= 0.8;
            this.spin *= 0.7f;
        }
        this.oRoll = this.roll;
        if (this.kind == Kind.SHARD && !this.onGround && this.xd * this.xd + this.yd * this.yd + this.zd * this.zd > 0.004) {
            Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vector3f up = cam.getUpVector();
            Vector3f left = cam.getLeftVector();
            double u = this.xd * (double)up.x() + this.yd * (double)up.y() + this.zd * (double)up.z();
            double l = this.xd * (double)left.x() + this.yd * (double)left.y() + this.zd * (double)left.z();
            float want = (float)Math.atan2(l, u);
            this.roll = this.oRoll + Mth.wrapDegrees((float)((want - this.oRoll) * 57.295776f)) * ((float)Math.PI / 180) * 0.5f;
        } else {
            this.roll += this.spin;
        }
        float life = (float)this.age / (float)this.lifetime;
        switch (this.kind) {
            case SMOKE: {
                this.quadSize = this.base * (1.0f + life * 2.4f);
                this.alpha = 0.85f * (life < 0.6f ? 1.0f : 1.0f - (life - 0.6f) / 0.4f);
                this.setSprite(this.sprites.get(Math.min(3, (int)(life * 4.0f)), 4));
                break;
            }
            case FLAME: {
                this.quadSize = this.base * (1.0f - life * 0.6f) * (0.92f + 0.16f * this.random.nextFloat());
                this.setSprite(this.sprites.get(Math.min(3, (int)(life * 4.0f)), 4));
                this.xd += (double)(this.random.nextFloat() - 0.5f) * 0.012;
                this.zd += (double)(this.random.nextFloat() - 0.5f) * 0.012;
                if (life < 0.25f) {
                    float k = life / 0.25f;
                    this.setColor(1.0f + (this.r0 - 1.0f) * k, 0.96f + (this.g0 - 0.96f) * k, 0.78f + (this.b0 - 0.78f) * k);
                } else {
                    float k = Math.min(1.0f, (life - 0.25f) / 0.75f);
                    this.setColor(this.r0 * (1.0f - 0.25f * k), this.g0 * (1.0f - 0.6f * k), this.b0 * (1.0f - 0.8f * k));
                }
                this.alpha = life > 0.75f ? 1.0f - (life - 0.75f) / 0.25f : 1.0f;
                break;
            }
            case FIRE: {
                if (this.variant == 0) {
                    this.xd += (double)Mth.cos((float)((float)this.age * 0.4f + this.phase)) * 0.004;
                    this.zd += (double)Mth.sin((float)((float)this.age * 0.35f + this.phase)) * 0.004;
                } else if (this.variant == 1) {
                    this.setSprite(this.sprites.get((this.frame0 + this.age / 2) % 8, 8));
                    this.xd += (double)Mth.cos((float)((float)this.age * 0.6f + this.phase)) * 0.014;
                    this.zd += (double)Mth.sin((float)((float)this.age * 0.6f + this.phase)) * 0.014;
                } else {
                    this.setSprite(this.sprites.get((this.frame0 + this.age % 2 * 4) % 8, 8));
                    break;
                }
                this.xd += (double)(this.random.nextFloat() - 0.5f) * 0.006;
                this.zd += (double)(this.random.nextFloat() - 0.5f) * 0.006;
                if (life > 0.75f) {
                    this.quadSize *= 0.9f;
                }
                if (!(this.random.nextFloat() < 0.18f)) break;
                this.level.addParticle((ParticleOptions)BeastFx.EMBER.get().of(0xFFFFFF, this.base * 2.2f), this.x, this.y + (double)this.quadSize * 0.6, this.z, this.xd * 0.5 + (double)(this.random.nextFloat() - 0.5f) * 0.03, 0.03 + (double)this.random.nextFloat() * 0.04, this.zd * 0.5 + (double)(this.random.nextFloat() - 0.5f) * 0.03);
                break;
            }
            case EMBER: {
                this.setSprite(this.sprites.get(Math.min(3, (int)(life * 4.0f)), 4));
                this.xd += (double)(this.random.nextFloat() - 0.5f) * 0.012;
                this.zd += (double)(this.random.nextFloat() - 0.5f) * 0.012;
                break;
            }
            case FIERY: {
                this.quadSize = this.base * (1.0f + life * 1.6f);
                this.setSprite(this.sprites.get(Math.min(5, (int)(life * 6.0f)), 6));
                this.alpha = life > 0.7f ? 1.0f - (life - 0.7f) / 0.3f : 1.0f;
                break;
            }
            case THICK: {
                this.quadSize = this.base * (1.0f + life * 1.1f);
                this.alpha = 0.97f * (life < 0.75f ? 1.0f : 1.0f - (life - 0.75f) / 0.25f);
                break;
            }
            case DUST: {
                this.quadSize = this.base * (1.0f + life * 1.6f);
                this.alpha = 0.75f * (1.0f - life);
                this.setSprite(this.sprites.get(Math.min(3, (int)(life * 4.0f)), 4));
                break;
            }
            case INK: {
                this.quadSize = this.base * (1.0f + life * 1.8f);
                this.alpha = 0.9f * (life < 0.7f ? 1.0f : 1.0f - (life - 0.7f) / 0.3f);
                this.setSprite(this.sprites.get(Math.min(3, (int)(life * 4.0f)), 4));
                break;
            }
            case FROST: 
            case SHARD: {
                if (life < 0.08f) {
                    this.alpha = life / 0.08f;
                    break;
                }
                if (life > 0.7f) {
                    this.alpha = 1.0f - (life - 0.7f) / 0.3f;
                    break;
                }
                this.alpha = 1.0f;
                break;
            }
            case SPARK: 
            case MAGMA: {
                if (life > 0.7f) {
                    this.alpha = 1.0f - (life - 0.7f) / 0.3f;
                }
                if (!this.onGround || this.kind == Kind.FROST) break;
                this.xd *= 0.6;
                this.zd *= 0.6;
                break;
            }
            case SPRAY: {
                this.alpha = 0.8f * (1.0f - life);
                break;
            }
        }
    }

    public ParticleRenderType getRenderType() {
        if (this.kind == Kind.FIRE) {
            return this.variant == 0 ? ParticleRenderType.TERRAIN_SHEET : ParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
        if (this.kind == Kind.EMBER) {
            return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    protected int getLightColor(float pt) {
        return switch (this.kind) {
            case FLAME, FIRE, EMBER, SPARK, FROST, MAGMA -> 0xF000F0;
            default -> super.getLightColor(pt);
        };
    }

    public static void batch(BeastFx.Batch b) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        for (BeastFx.Batch.One o : b.all()) {
            Object object = BuiltInRegistries.PARTICLE_TYPE.byId(o.type());
            if (!(object instanceof Glow.Type)) continue;
            Glow.Type t = (Glow.Type)(object);
            level.addParticle((ParticleOptions)t.of(o.colour(), o.size()), o.x(), o.y(), o.z(), (double)o.vx(), (double)o.vy(), (double)o.vz());
        }
    }

    public static enum Kind {
        SMOKE,
        FLAME,
        SPARK,
        FROST,
        SHARD,
        SAND,
        SPRAY,
        INK,
        MAGMA,
        DUST,
        THICK,
        FIRE,
        EMBER,
        FIERY;

    }

    public record Provider(SpriteSet sprites, Kind kind) implements ParticleProvider<Glow>
    {
        public Particle createParticle(Glow o, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new BeastParticle(level, x, y, z, vx, vy, vz, o, this.kind, this.sprites);
        }
    }
}

