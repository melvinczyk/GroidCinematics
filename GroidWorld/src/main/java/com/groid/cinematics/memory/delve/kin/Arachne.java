package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Arachne, the Thread-Weaver (Labyrinth of Asterion miniboss). Her signature is the web she strings across the room.
 * <ul>
 * <li><b>Spin</b>: her abdomen rises and a strand of pale silk shoots from her to a wall (four at most, each for twenty seconds). Walk
 * into a strand and it holds you fast for a second and a half.</li>
 * <li><b>Zip</b>: when you stand near a strand she runs along it at speed, biting what is in her way.</li>
 * <li><b>Burn</b> (at half health): she rears and sets her web alight: every strand burns for five seconds (fire on touch), then is gone,
 * and she fights on faster, spinning more often.</li>
 * </ul>
 * Bite and a fore-leg stomp (a ring tells it) close in. Answer: keep the floor between the strands clear in your head; fight her off them.
 */
public class Arachne extends Kin {
    private static final UUID FRENZY = UUID.fromString("3b1f6a5e-0c4d-4b77-9a51-6a1f0e2d9c31");
    private record Strand(Vec3 a, Vec3 b, int until) {}

    private final List<Strand> web = new ArrayList<>();
    private final Map<UUID, Integer> stuck = new HashMap<>();
    private int burnUntil;
    private boolean burnt;

    public Arachne(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("roar", "roar", 40, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 12) sound(SoundEvents.SPIDER_AMBIENT, 2f, 0.4f);
        });
        move("spin", "spin", 24, 90, 0, 32, 6, true, e -> web.size() < 4, (tg, t) -> {
            if (t == 12) spin(tg);
        });
        move("zip", "sprint", 20, 70, 3, 24, 6, false, this::nearStrand, (tg, t) -> zip(tg, t));
        move("bite", "bite", 14, 14, 0, 3.6, 8, false, e -> true, (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 8) {
                sound(SoundEvents.SPIDER_HURT, 1.4f, 0.5f);
                hitArc(3.6, 55, dmg(), 0.5);
            }
        });
        move("stomp", "stomp", 20, 60, 0, 4.5, 4, true, e -> true, (tg, t) -> {
            Vec3 at = position().add(facing().scale(2.5));
            if (t < 12) ring(at, 3.5, t / 12.0);
            if (t == 12) {
                sound(SoundEvents.GENERIC_EXPLODE, 0.8f, 1.4f);
                hitAround(at, 3.5, dmg() * 1.2f, 0.9);
            }
        });
        move("ignite", "ignite", 30, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 10) {
                sound(SoundEvents.FIRECHARGE_USE, 2f, 0.6f);
                burnUntil = tickCount + 100;
                for (int i = 0; i < web.size(); i++) web.set(i, new Strand(web.get(i).a(), web.get(i).b(), burnUntil));
            }
        });
        move("stagger", "stagger", 50, 0, 0, 64, 0, true, e -> true, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 230).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 11)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected int tint() {
        return 0xE0752A;
    }

    @Override
    protected String intro() {
        return "roar";
    }

    @Override
    protected boolean hasClip(String move) {
        return "stagger".equals(move);
    }

    private double height() {
        return getY() + 0.6;
    }

    /** A strand from her spinneret to the wall behind or beside her target. */
    private void spin(LivingEntity tg) {
        Vec3 from = new Vec3(getX(), height(), getZ());
        Vec3 dir = tg != null ? tg.position().subtract(position()).multiply(1, 0, 1).normalize() : facing();
        dir = dir.yRot((float) Math.toRadians(random.nextInt(81) - 40));
        Vec3 end = from.add(dir.scale(16));
        var hit = level().clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 to = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
        web.add(new Strand(from, to, tickCount + 400));
        sound(SoundEvents.SPIDER_STEP, 1.6f, 1.6f);
    }

    private static double distToSeg(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Math.max(0, Math.min(1, p.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr())));
        return p.distanceTo(a.add(ab.scale(t)));
    }

    private boolean nearStrand(LivingEntity e) {
        for (Strand s : web) if (distToSeg(e.position().add(0, 0.6, 0), s.a(), s.b()) < 3) return true;
        return false;
    }

    private Strand strandNear(LivingEntity e) {
        Strand best = null;
        double bd = 1e9;
        for (Strand s : web) {
            double d = distToSeg(e.position().add(0, 0.6, 0), s.a(), s.b());
            if (d < bd) {
                bd = d;
                best = s;
            }
        }
        return best;
    }

    /** Runs the strand nearest its target toward the target's end. */
    private void zip(LivingEntity tg, int t) {
        if (tg == null) return;
        Strand s = strandNear(tg);
        if (s == null) return;
        Vec3 goal = s.a().distanceToSqr(tg.position()) < s.b().distanceToSqr(tg.position()) ? s.a() : s.b();
        if (t == 0) sound(SoundEvents.SPIDER_STEP, 2f, 0.6f);
        Vec3 d = goal.subtract(position()).multiply(1, 0, 1);
        if (d.length() > 1.2) dashTowards(d, 0.9);
        if (t % 4 == 2) hitArc(2.8, 70, dmg() * 0.8f, 0.6);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        web.removeIf(s -> tickCount > s.until() || burnt && burnUntil > 0 && tickCount > burnUntil);
        boolean burning = tickCount < burnUntil;
        if (tickCount % 3 == 0 && level() instanceof ServerLevel sl)
            for (Strand s : web) line(burning ? ParticleTypes.FLAME : dust(0.7f), s.a(), s.b(), burning ? 0.6 : 0.45);
        for (LivingEntity e : foes(position(), 20)) {
            Strand s = strandNear(e);
            if (s == null || distToSeg(e.position().add(0, 0.6, 0), s.a(), s.b()) > 0.6 + e.getBbWidth() / 2) continue;
            if (burning) {
                e.setSecondsOnFire(3);
                if (tickCount % 10 == 0) e.hurt(damageSources().onFire(), 2f);
                continue;
            }
            if (tickCount < stuck.getOrDefault(e.getUUID(), 0)) continue;
            stuck.put(e.getUUID(), tickCount + 60);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6));
            e.setDeltaMovement(Vec3.ZERO);
            e.hurtMarked = true;
            sound(SoundEvents.SLIME_SQUISH, 1.2f, 1.4f);
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && !burnt && getHealth() < getMaxHealth() * 0.5f) {
            burnt = true;
            start("ignite", getTarget());
            var sp = getAttribute(Attributes.MOVEMENT_SPEED);
            if (sp != null && sp.getModifier(FRENZY) == null)
                sp.addPermanentModifier(new AttributeModifier(FRENZY, "burnt web", 0.3, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        return hit;
    }

    @Override
    protected void start(String name, LivingEntity target) {
        super.start(name, target);
        if (burnt && "spin".equals(name)) cool("spin", 24 + 50);
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        web.clear();
    }

    @Override
    protected double preferredRange() {
        return 3.0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? (walkAnimation.speed() > 0.6f ? "sprint" : "walk") : "idle");
    }

    @Override
    protected int deathTicks() {
        return 42;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }
}
