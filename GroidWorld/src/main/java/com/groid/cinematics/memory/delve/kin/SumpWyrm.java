package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Sump Wyrm (Toxic Caves miniboss; the 3dixel study in tools/3dixel_toxic, docs/delve/MOBS.md), after Bosses Rise's sandworm: it <b>dives</b>
 * under the floor (untouchable), <b>tunnels</b> to where you stand (a trail of churned ground, a ring marking where it will break out) and
 * <b>erupts</b> there (a launching blast, poison, pools). Surfaced it <b>strikes</b> (rear back, lunge, bite), <b>spews</b> acid onto three
 * tightening rings, and at 65% and 30% health <b>shrieks</b> (a shock ring you must jump, a ring of pools). Its sounds are Bosses Rise's
 * sandworm and Alex's Caves' acid, looked up by name (vanilla when the mod is absent).
 */
public class SumpWyrm extends Kin {
    private static final String P = "animation.sump_wyrm.";
    private final Pools pools = new Pools(this, ParticleTypes.ITEM_SLIME);
    private final List<Vec3> marks = new ArrayList<>();
    private int roars;

    /** The first registered sound of these ids (another mod's, by name), else the fallback. */
    private static SoundEvent snd(SoundEvent fallback, String... ids) {
        for (String id : ids) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            SoundEvent s = rl == null ? null : ForgeRegistries.SOUND_EVENTS.getValue(rl);
            if (s != null) return s;
        }
        return fallback;
    }

    private static final String SW = "block_factorys_bosses:";

    private SoundEvent bite() { return snd(SoundEvents.RAVAGER_ATTACK, SW + "entity.sandworm.bite", SW + "sandworm.bite"); }
    private SoundEvent screech() { return snd(SoundEvents.RAVAGER_ROAR, SW + "entity.sandworm.screech", SW + "sandworm.screech", "alexscaves:tremorzilla_roar"); }
    private SoundEvent spit() { return snd(SoundEvents.LLAMA_SPIT, SW + "entity.sandworm.poison_spit", SW + "sandworm.poison_spit", "alexscaves:acid_burn"); }
    private SoundEvent diveSnd() { return snd(SoundEvents.SAND_BREAK, SW + "entity.sandworm.dive_long", SW + "sandworm.dive_long", "alexscaves:acid_submerge"); }
    private SoundEvent emergeSnd() { return snd(SoundEvents.GENERIC_EXPLODE, SW + "entity.sandworm.emerge", SW + "sandworm.emerge", "alexscaves:acid_unsubmerge"); }
    private SoundEvent impact() { return snd(SoundEvents.GENERIC_EXPLODE, SW + "entity.sandworm.impact", SW + "sandworm.impact", "alexscaves:tremorzilla_stomp"); }
    private SoundEvent charge() { return snd(SoundEvents.RAVAGER_STUNNED, SW + "entity.sandworm.charge", SW + "sandworm.charge", "alexscaves:acid_idle"); }

    private boolean burrowed() {
        String d = doing();
        return d.equals("dive") && moveTick() > 24 || d.equals("tunnel");
    }

    public SumpWyrm(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        // ---- from under the floor, a blast: the opening move, and the end of every tunnel
        move("emerge", P + "emerge", 46, 0, 0, 99, 0, true, e -> true, (tg, t) -> {
            if (t == 2) sound(emergeSnd(), 2.0f, 0.9f);
            if (t < 24) particles(new BlockParticleOption(ParticleTypes.BLOCK, level().getBlockState(blockPosition().below())), position(), 10, 1.4, 0.15);
            if (t == 24) {
                sound(impact(), 2.2f, 0.8f);
                particles(ParticleTypes.EXPLOSION_EMITTER, position().add(0, 0.5, 0), 1, 0, 0);
                particles(ParticleTypes.ITEM_SLIME, position().add(0, 1.0, 0), 40, 1.6, 0.3);
                for (LivingEntity e : foes(position(), 5.0)) {
                    if (strike(e, 14, 1.6)) {
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                        e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0));
                        e.hurtMarked = true;
                    }
                }
                for (int i = 0; i < 5; i++) {
                    double a = Math.PI * 2 * i / 5;
                    pools.add(position().add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5), 1.5, 140, 2, e -> !friend(e) && e != this);
                }
            }
        });
        // ---- the burrow: dive, tunnel (untouchable, a trail and a marked break-out), emerge
        move("dive", P + "dive", 40, 260, 5, 40, 6, true, e -> true, (tg, t) -> {
            if (t == 2) sound(diveSnd(), 2.0f, 0.9f);
            if (t < 30) particles(new BlockParticleOption(ParticleTypes.BLOCK, level().getBlockState(blockPosition().below())), position(), 6, 1.2, 0.1);
        }, "tunnel");
        move("tunnel", P + "submerged", 64, 0, 0, 99, 0, false, e -> false, (tg, t) -> {
            LivingEntity foe = tg != null ? tg : getTarget();
            if (foe == null) return;
            Vec3 to = foe.position().subtract(position());
            double flat = Math.sqrt(to.x * to.x + to.z * to.z);
            if (t < 44 && flat > 2.0) {
                Vec3 step = new Vec3(to.x / flat, 0, to.z / flat).scale(Math.min(0.62, flat - 1.5));
                move(MoverType.SELF, step);
                setYRot((float) (Math.toDegrees(Math.atan2(-to.x, to.z))));
            }
            particles(new BlockParticleOption(ParticleTypes.BLOCK, level().getBlockState(blockPosition().below())), position(), 4, 0.9, 0.12);
            if (t % 12 == 0) sound(charge(), 1.2f, 0.7f);
            if (t >= 30 && t < 62) ring(foe.position(), 4.0, (t - 30) / 32.0);
            if (t == 63) start("emerge", foe);
        });
        // ---- surfaced
        move("windup", P + "strike", 18, 40, 0, 6.0, 9, true, e -> true, (tg, t) -> {
            track(tg);
            if (t == 2) sound(charge(), 1.4f, 0.8f);
            if (t % 3 == 0) particles(dust(1.2f), position().add(facing().scale(3.0)).add(0, 0.3, 0), 6, 1.0, 0);
        }, "bite");
        move("bite", P + "strike", 14, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 6) {
                sound(bite(), 1.8f, 0.9f);
                for (LivingEntity e : foes(position().add(facing().scale(3.0)), 3.4))
                    if (strike(e, dmg(), 1.4)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
            }
        });
        move("spew", P + "spew", 60, 130, 3, 24, 6, true, e -> true, (tg, t) -> {
            if (tg != null && t < 34) track(tg);
            if (t == 6) sound(charge(), 1.4f, 1.0f);
            if ((t == 34 || t == 40 || t == 46) && tg != null) {
                marks.add(new Vec3(tg.getX() + tg.getDeltaMovement().x * 8, tg.getY(), tg.getZ() + tg.getDeltaMovement().z * 8));
                sound(spit(), 1.8f, 0.9f + 0.1f * marks.size());
                line(ParticleTypes.ITEM_SLIME, position().add(0, 4.0, 0), marks.get(marks.size() - 1).add(0, 2.5, 0), 0.8);
            }
            for (int i = 0; i < marks.size(); i++) {
                int age = t - (34 + 6 * i);
                if (age >= 0 && age < 12) ring(marks.get(i), 2.0, age / 12.0);
                if (age == 12) splash(marks.get(i));
            }
            if (t == 59) marks.clear();
        });
        move("shriek", P + "shriek", 64, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 8) sound(screech(), 2.4f, 0.8f);
            if (t < 44) ring(position(), 8.0, t / 44.0);
            if (t == 44) {
                sound(impact(), 2.0f, 0.7f);
                for (LivingEntity e : foes(position(), 8.0))
                    if (e.onGround() && strike(e, 12, 1.2)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6;
                    pools.add(position().add(Math.cos(a) * 5, 0, Math.sin(a) * 5), 1.6, 160, 2, e -> !friend(e) && e != this);
                }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 280).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 32);
    }

    private void splash(Vec3 at) {
        sound(spit(), 1.6f, 0.6f);
        particles(ParticleTypes.ITEM_SLIME, at.add(0, 0.3, 0), 24, 1.0, 0.15);
        for (LivingEntity e : foes(at, 2.0))
            if (e.hurt(damageSources().mobAttack(this), 6)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        pools.add(at, 1.8, 120, 2, e -> !friend(e) && e != this);
    }

    @Override
    protected String intro() {
        return "emerge";
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        float frac = getHealth() / getMaxHealth();
        if (roars == 0 && frac <= 0.65f || roars == 1 && frac <= 0.30f) {
            roars++;
            start("shriek", target);
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (burrowed() && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(src, amount);
    }

    @Override
    public boolean isPushable() {
        return !burrowed() && super.isPushable();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) pools.tick();
    }

    @Override
    protected int tint() {
        return 0x6FAE3A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(P + (moving ? "crawl" : "idle"));
    }

    @Override
    protected String deathAnim() {
        return P + "death";
    }

    @Override
    protected int deathTicks() {
        return 70;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return snd(SoundEvents.RAVAGER_AMBIENT, SW + "entity.sandworm.ambient", SW + "sandworm.ambient", "alexscaves:gammaroach_idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return snd(SoundEvents.RAVAGER_HURT, SW + "entity.sandworm.hurt", SW + "sandworm.hurt", "alexscaves:gammaroach_hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return snd(SoundEvents.RAVAGER_DEATH, SW + "entity.sandworm.death", SW + "sandworm.death", "alexscaves:tremorzilla_death");
    }
}
