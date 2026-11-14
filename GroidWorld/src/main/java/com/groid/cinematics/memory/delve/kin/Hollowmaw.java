package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.UUID;

/**
 * The Hollowmaw, Glutton of the Keep (Ancient Keep miniboss): a maw on long legs that eats its own. Its signature is the devour: it lunges
 * (jaws wide, its throat lit), and clamps on what is in front of it.
 * <ul>
 * <li>An ally: swallowed whole. It heals by what that foe had left and a tenth of its own, grows (a meal shows in its belly), and hits harder.
 * Three meals at most. Answer: thin its escort before it reaches them.</li>
 * <li>You: held in its jaws, chewed every quarter second. Hurt it by 5% of its health while held and it chokes: you are spat out and it
 * reels (blows x1.4 for three seconds). Fail and it throws you, hard.</li>
 * </ul>
 * At half health it roars and devours twice as often.
 */
public class Hollowmaw extends Kin {
    private static final EntityDataAccessor<Integer> MEALS = SynchedEntityData.defineId(Hollowmaw.class, EntityDataSerializers.INT);
    private static final UUID FED = UUID.fromString("6a0e5d1c-7b0a-4b1e-9f3e-1b2f8a6c0d11");
    private LivingEntity held;
    private float heldDamage;
    private boolean starving;

    public Hollowmaw(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("roar", "roar", 40, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 16) {
                play(SoundEvents.WARDEN_ROAR, 2f, 0.8f);
                particles(ParticleTypes.SCULK_SOUL, position().add(facing().scale(2)).add(0, 3, 0), 30, 1.0, 0.08);
            }
        });
        move("bite", "sacraphague_attack", 13, 14, 0, 4.2, 8, false, e -> true, (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 8) {
                play(SoundEvents.RAVAGER_ATTACK, 1.2f, 0.8f);
                hitArc(4.0 * growth(), 50, dmg(), 0.6);
            }
        });
        move("spit", "sacraphague_spit", 17, 60, 4, 16, 4, true, e -> true, (tg, t) -> {
            if (tg == null) return;
            if (t < 12) {
                track(tg);
                ring(tg.position(), 2.2, t / 12.0);
            }
            if (t == 12) {
                Vec3 at = tg.position();
                play(SoundEvents.SCULK_CATALYST_BLOOM, 1.5f, 0.6f);
                particles(ParticleTypes.SCULK_SOUL, at.add(0, 0.5, 0), 25, 1.0, 0.05);
                hitAround(at, 2.2, dmg() * 0.8f, 0.4);
            }
        });
        move("devour", "devour", 28, 160, 0, 5.5, 7, true, e -> true, (tg, t) -> {
            if (t < 6) track(tg);
            if (t < 9) ring(position().add(facing().scale(3 * growth())), 1.6, t / 9.0);
            if (t == 3) play(SoundEvents.WARDEN_ANGRY, 1.4f, 1.2f);
            if (t == 9) clamp();
            if (held != null) hold(t);
            if (t == 20 && held != null) release(false);
        }, "swallow");
        move("swallow", "swallow", 20, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 8) play(SoundEvents.PLAYER_BURP, 1.6f, 0.5f);
        });
        move("stagger", "stagger", 60, 0, 0, 64, 0, true, e -> true, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 240).add(Attributes.ARMOR, 8).add(Attributes.ARMOR_TOUGHNESS, 2)
                .add(Attributes.ATTACK_DAMAGE, 12).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.95)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    public int meals() {
        return entityData.get(MEALS);
    }

    /** Its size: a tenth bigger for every meal. */
    public float growth() {
        return 1f + 0.1f * meals();
    }

    @Override
    protected int tint() {
        return 0x2FB8B0;
    }

    @Override
    protected String intro() {
        return "roar";
    }

    @Override
    protected boolean hasClip(String move) {
        return "stagger".equals(move);
    }

    /** The jaws shut: an ally in front of it is eaten, else the target is held. */
    private void clamp() {
        Vec3 mouth = position().add(facing().scale(2.6 * growth())).add(0, 1, 0);
        play(SoundEvents.EVOKER_FANGS_ATTACK, 1.6f, 0.6f);
        if (meals() < 3) {
            Mob ally = level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(1).move(facing().scale(2.4 * growth())),
                    m -> m != this && m.isAlive() && friend(m) && !(m instanceof Hollowmaw) && m.getBbHeight() < 3).stream().findFirst().orElse(null);
            if (ally != null) {
                eat(ally);
                return;
            }
        }
        for (LivingEntity e : foes(mouth, 2.0 * growth())) {
            if (e instanceof Player) {
                held = e;
                heldDamage = 0;
                return;
            }
        }
        stopMove();                                                                           // nothing caught: no swallow
    }

    private void eat(Mob ally) {
        heal(ally.getHealth() + getMaxHealth() * 0.1f);
        particles(ParticleTypes.SCULK_SOUL, ally.position().add(0, 1, 0), 30, 0.6, 0.05);
        ally.discard();
        entityData.set(MEALS, meals() + 1);
        var a = getAttribute(Attributes.ATTACK_DAMAGE);
        if (a != null) {
            a.removeModifier(FED);
            a.addPermanentModifier(new AttributeModifier(FED, "meals", 0.15 * meals(), AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        refreshDimensions();
    }

    /** Holds what it caught at its jaws and chews (the player can still strike it). */
    private void hold(int t) {
        if (!held.isAlive()) {
            held = null;
            return;
        }
        Vec3 mouth = position().add(facing().scale(2.4 * growth())).add(0, 1.2 * growth(), 0);
        held.teleportTo(mouth.x, mouth.y, mouth.z);
        held.setDeltaMovement(Vec3.ZERO);
        if (held instanceof ServerPlayer sp) sp.connection.teleport(mouth.x, mouth.y, mouth.z, sp.getYRot(), sp.getXRot());
        if (t % 5 == 0) held.hurt(damageSources().mobAttack(this), dmg() * 0.3f);
    }

    /** Lets go: spat out (choked: it reels) or thrown. */
    private void release(boolean choked) {
        LivingEntity e = held;
        held = null;
        if (e == null) return;
        Vec3 f = facing();
        if (choked) {
            e.push(f.x * 0.6, 0.4, f.z * 0.6);
            e.hurtMarked = true;
            play(SoundEvents.PLAYER_BURP, 1.6f, 0.4f);
            stagger(60);
        } else {
            e.hurt(damageSources().mobAttack(this), dmg());
            e.push(f.x * 1.8, 0.7, f.z * 1.8);
            e.hurtMarked = true;
            play(SoundEvents.RAVAGER_ROAR, 1.2f, 1.2f);
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (!hit || level().isClientSide) return hit;
        if (held != null && src.getEntity() == held) {
            heldDamage += amount;
            if (heldDamage >= getMaxHealth() * 0.05f) release(true);
        }
        if (!starving && getHealth() < getMaxHealth() * 0.5f) {
            starving = true;
            start("roar", getTarget());
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && held != null && !"devour".equals(doing())) release(false);
    }

    @Override
    protected void start(String name, LivingEntity target) {
        super.start(name, target);
        if (starving && "devour".equals(name)) cool("devour", 108);                         // twice as often once it starves (28 + 80)
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(growth());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MEALS.equals(key)) refreshDimensions();
    }

    @Override
    protected double preferredRange() {
        return 3.2 * growth();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(MEALS, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Meals", meals());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(MEALS, tag.getInt("Meals"));
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "sacraphague_walk" : "sacraphague_idle");
    }

    @Override
    protected int deathTicks() {
        return 42;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
