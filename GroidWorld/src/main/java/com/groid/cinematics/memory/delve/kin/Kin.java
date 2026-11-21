package com.groid.cinematics.memory.delve.kin;

import com.groid.cinematics.memory.delve.foe.Foe;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A Delve set mob of the third wave (docs/delve/MOBS.md): a {@link Foe} on a pack mob's own model, re-made for one dungeon (tools/kin_models.py).
 * Shared here: every dungeon foe is its friend (its blows spare them), the set's colour for its telegraphs, a stagger any of them can be put into
 * (blows land x1.4), a flinch on a heavy blow between moves, and a ring telegraph that tightens as it nears.
 */
public abstract class Kin extends Foe {
    private boolean introduced;
    protected int staggerUntil;

    protected Kin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 20;
    }

    @Override
    protected Class<? extends Foe> kin() {
        return Kin.class;
    }

    /** Every hostile mob of the dungeon is on its side. */
    @Override
    protected boolean friend(Entity e) {
        return super.friend(e) || e instanceof Enemy && !(e instanceof Player);
    }

    /** The set's telegraph colour (0xRRGGBB). */
    protected abstract int tint();

    protected ParticleOptions dust(float size) {
        int c = tint();
        return new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), size);
    }

    /** A ring of the set's dust round a point that tightens from r to its edge as {@code frac} goes 0 to 1: the tell before a blow lands there. */
    protected void ring(Vec3 at, double r, double frac) {
        if (!(level() instanceof ServerLevel s)) return;
        double rr = r * (1.15 - 0.15 * frac);
        int n = (int) Math.max(10, r * 8);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            s.sendParticles(dust(1.2f), at.x + Math.cos(a) * rr, at.y + 0.1, at.z + Math.sin(a) * rr, 1, 0, 0, 0, 0);
        }
    }

    protected float dmg() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    public boolean staggered() {
        return tickCount < staggerUntil;
    }

    /** Reels for {@code ticks}: blows land x1.4 (the subclass plays its own clip, if it has one). */
    protected void stagger(int ticks) {
        stopMove();
        staggerUntil = tickCount + ticks;
        if (hasClip("stagger")) start("stagger", getTarget());
    }

    /** Whether this mob has a move of that name (its clip). */
    protected boolean hasClip(String move) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (staggered()) {
            getNavigation().stop();
            if (tickCount % 8 == 0) particles(dust(1.0f), position().add(0, getBbHeight() * 0.8, 0), 4, getBbWidth() * 0.4, 0);
        }
        if (!introduced && intro() != null && getTarget() != null && !busy() && !staggered()) {
            introduced = true;
            start(intro(), getTarget());
        }
    }

    /** The intro move a miniboss plays once it first has someone to fight (null: none). */
    protected String intro() {
        return null;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (staggered()) amount *= 1.4f;
        return super.hurt(src, amount);
    }

    @Override
    protected void vanish() {
        particles(dust(1.6f), position().add(0, getBbHeight() / 2, 0), 30, getBbWidth() / 2, 0.02);
    }

    protected void play(SoundEvent s, float vol, float pitch) {
        sound(s, vol, pitch);
    }
}
