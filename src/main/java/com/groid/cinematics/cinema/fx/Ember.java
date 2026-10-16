package com.groid.cinematics.cinema.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A scene's own particle: any sprite off the particle atlas (vanilla's flame, lava, soul fire...), full bright, fading and
 * shrinking over its life, moving one of three ways: drifting (velocity, drag, lift), spiralling in round a centre (the
 * ember vortex), or falling in on a point. Made directly, no particle type registered.
 */
public final class Ember extends TextureSheetParticle {
    public enum Motion { DRIFT, SPIRAL, CONVERGE }

    private final Motion motion;
    @Nullable private final Vec3 center;
    private final double radius0, height0, angle0, turns, rise;
    private final float size0, alpha0;
    private final boolean grow;

    private Ember(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, Motion motion, @Nullable Vec3 center,
                  double turns, double rise, int life, float size, float r, float g, float b, float alpha, boolean grow) {
        super(level, x, y, z);
        setSprite(sprite);
        this.motion = motion;
        this.center = center;
        this.lifetime = life;
        this.size0 = size;
        this.quadSize = size;
        this.alpha0 = alpha;
        this.alpha = alpha;
        this.grow = grow;
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
        this.hasPhysics = false;
        this.gravity = 0;
        this.turns = turns;
        this.rise = rise;
        if (center != null) {
            double dx = x - center.x, dz = z - center.z;
            this.radius0 = Math.sqrt(dx * dx + dz * dz);
            this.angle0 = Math.atan2(dz, dx);
            this.height0 = y - center.y;
        } else {
            this.radius0 = this.angle0 = this.height0 = 0;
        }
    }

    public static TextureAtlasSprite sprite(String name) {
        TextureAtlas atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        TextureAtlasSprite sprite = atlas.getSprite(new ResourceLocation(name));
        // a name that is not in the particle atlas would draw as the missing texture: a plain soft dot instead
        if (sprite.contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation()))
            sprite = atlas.getSprite(new ResourceLocation("minecraft", "generic_0"));
        return sprite;
    }

    /** A drifting ember: {@code v} its velocity a tick, slowing by {@code drag}, rising {@code lift} a tick. */
    public static Ember drift(Vec3 p, Vec3 v, String sprite, int life, float size, int rgb, float alpha) {
        ClientLevel level = Minecraft.getInstance().level;
        Ember e = new Ember(level, p.x, p.y, p.z, sprite(sprite), Motion.DRIFT, null, 0, 0, life, size,
                ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F, alpha, false);
        e.xd = v.x;
        e.yd = v.y;
        e.zd = v.z;
        e.friction = 0.94F;
        Minecraft.getInstance().particleEngine.add(e);
        return e;
    }

    /** Spirals in round {@code center} over its life: {@code turns} times round, its radius shrinking to nothing, rising {@code rise}. */
    public static Ember spiral(Vec3 p, Vec3 center, double turns, double rise, String sprite, int life, float size, int rgb, float alpha) {
        ClientLevel level = Minecraft.getInstance().level;
        Ember e = new Ember(level, p.x, p.y, p.z, sprite(sprite), Motion.SPIRAL, center, turns, rise, life, size,
                ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F, alpha, false);
        Minecraft.getInstance().particleEngine.add(e);
        return e;
    }

    /** Falls in on {@code target} along a curve over its life (eased: slow, then rushing in). */
    public static Ember converge(Vec3 p, Vec3 target, String sprite, int life, float size, int rgb, float alpha) {
        ClientLevel level = Minecraft.getInstance().level;
        Ember e = new Ember(level, p.x, p.y, p.z, sprite(sprite), Motion.CONVERGE, target, 0.15, 0, life, size,
                ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F, alpha, true);
        Minecraft.getInstance().particleEngine.add(e);
        return e;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        float k = age / (float) lifetime;
        alpha = alpha0 * (k < 0.15F ? k / 0.15F : 1F - Mth.clamp((k - 0.6F) / 0.4F, 0, 1));
        quadSize = size0 * (grow ? 0.6F + 0.6F * k : 1F - 0.5F * k);
        switch (motion) {
            case DRIFT -> {
                x += xd;
                y += yd;
                z += zd;
                xd *= friction;
                yd = yd * friction + 0.004;
                zd *= friction;
            }
            case SPIRAL -> {
                double e = k * k;
                double r = radius0 * (1 - e);
                double a = angle0 + turns * Math.PI * 2 * e;
                setPos(center.x + Math.cos(a) * r, center.y + height0 + rise * k, center.z + Math.sin(a) * r);
            }
            case CONVERGE -> {
                double e = k * k * k;
                double a = angle0 + turns * Math.PI * 2 * e;
                double r = radius0 * (1 - e);
                setPos(center.x + Math.cos(a) * r, center.y + height0 * (1 - e), center.z + Math.sin(a) * r);
            }
        }
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    protected int getLightColor(float partial) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
