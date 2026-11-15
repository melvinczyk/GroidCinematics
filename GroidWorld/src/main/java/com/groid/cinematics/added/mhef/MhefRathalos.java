package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.beast.BeastParts;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * GROID: Rathalos, MHEF's model and its 22 hand-made clips (CC0), with our beast engine's fight and a flight of its own.
 * <p>
 * On the ground (its kit, {@code BeastKits} "MHEF Rathalos"): bites left and right, the charge, a tail spin into a second spin, a fireball, the roar.
 * In the air ({@link BeastKit.Phased}: the engine picks nothing while it flies; this class starts its air moves):
 * <ol>
 * <li><b>Takeoff</b>, every 18-25 s of a fight (sooner enraged), or at once if its quarry keeps out of reach: a wingbeat that throws back whoever is close,
 * and it climbs 9 blocks.</li>
 * <li><b>Air</b>, 10-14 s: it circles its quarry 11 blocks out and 9 up on the "fly_idle" loop with the wings' flap over it, and every 2.5-3.5 s
 * fires: three fireballs ("Fire_ball"), a sweep of fire over the ground under it ("flying_blaze_around"), or it beats back away and spits one
 * ("fly_backwards").</li>
 * <li><b>Talon dive</b> ("fly_stomp"): it drops onto the spot its quarry stood on as the dive began; the talons poison and the landing throws everyone
 * near. Sidestep it, and it lands in the open: its <i>opening</i>, 2 s on the ground with its head low (the tail flinch of the parts system).</li>
 * </ol>
 * Struck hard in the air (a wing broken, or 12% of its health in one flight), it falls out of the sky and is stunned.
 */
public class MhefRathalos extends MhBeast implements BeastKit.Phased {
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(MhefRathalos.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation FLAP = RawAnimation.begin().thenLoop("flap(fly_overlay)");

    private enum Phase { GROUND, TAKEOFF, AIR, DIVE }

    private Phase phase = Phase.GROUND;
    private int phaseTicks, airClock = 200, nextShot;
    private double orbit, groundY;
    private float hurtInFlight;
    private Vec3 diveTo;

    public MhefRathalos(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 70;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1100.0D).add(Attributes.ARMOR, 18.0D).add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.9D).add(Attributes.FLYING_SPEED, 0.6D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FLYING, false);
    }

    public boolean flying() {
        return this.entityData.get(FLYING);
    }

    @Override
    public boolean kitPaused() {
        return this.phase != Phase.GROUND;
    }

    @Override
    protected boolean grounded() {
        return this.phase == Phase.GROUND;
    }

    @Override
    protected String airClip() {
        return this.flying() ? "fly_idle" : null;
    }

    @Override
    protected void extraControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "wings", 6, e -> this.flying() && !this.isDeadOrDying() ? e.setAndContinue(FLAP) : PlayState.STOP));
    }

    // ---------------------------------------------------------------------------------------------------------------- flight

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        LivingEntity t = this.quarry();
        this.phaseTicks++;
        switch (this.phase) {
            case GROUND -> {
                if (t == null) {
                    this.airClock = Math.max(this.airClock, 120);
                    return;
                }
                this.airClock -= BeastParts.enraged(this) ? 2 : 1;
                boolean far = this.distanceTo(t) > 26 || Math.abs(t.getY() - this.getY()) > 7;   // out of its reach on foot: it takes to the air
                if ((this.airClock <= 0 || far && this.airClock < 300) && this.onGround() && !BeastKit.active(this) && !this.busy()) this.takeoff(sl);
            }
            case TAKEOFF -> {
                Vec3 v = this.getDeltaMovement();
                this.setDeltaMovement(v.x * 0.8, 0.32, v.z * 0.8);
                if (this.phaseTicks % 4 == 0) this.dust(sl, 1.0);
                if (this.getY() > this.groundY + 9 || this.phaseTicks > 40) this.enter(Phase.AIR);
            }
            case AIR -> {
                if (t == null) {
                    this.land();
                    return;
                }
                this.hover(t);
                if (!BeastKit.active(this) && this.phaseTicks >= this.nextShot) {
                    String[] air = {"Air Fireballs", "Blaze Sweep", "Backwing Shot"};
                    BeastKit.force(this, air[this.random.nextInt(air.length)]);
                    this.nextShot = this.phaseTicks + 50 + this.random.nextInt(20);
                }
                if (this.phaseTicks > 200 + this.random.nextInt(80) && !BeastKit.active(this) && BeastKit.force(this, "Talon Dive")) {
                    this.diveTo = t.position();
                    this.enter(Phase.DIVE);
                }
            }
            case DIVE -> {
                // the talons come down on the hit tick of "fly_stomp" (a third of it): it covers the way in about 14 ticks
                Vec3 to = this.diveTo.subtract(this.position());
                double k = Math.max(1, 14 - this.phaseTicks);
                this.setDeltaMovement(to.x / k, Math.min(-0.25, to.y / k), to.z / k);
                if (this.onGround() || this.phaseTicks > 40) {
                    this.dust(sl, 1.6);
                    this.land();
                }
            }
        }
    }

    private boolean busy() {
        var slow = this.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        return slow != null && slow.getAmplifier() >= 10;
    }

    private void takeoff(ServerLevel sl) {
        this.groundY = this.getY();
        this.hurtInFlight = 0;
        this.setNoGravity(true);
        this.entityData.set(FLYING, true);
        this.getNavigation().stop();
        this.voice(sound("airborne"), 1.0F);
        BeastKit.play(this, "takeoff");   // GROID 0.258: its own takeoff: a crouch, a downstroke that throws it up, the legs tucking as it climbs
        for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(9, 3, 9))) {   // the wingbeat
            Vec3 out = p.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            p.push(out.x * 1.6, 0.5, out.z * 1.6);
            p.hurtMarked = true;
        }
        this.dust(sl, 2.0);
        this.enter(Phase.TAKEOFF);
    }

    /** Circles the quarry, 11 out and 9 up, facing it; holds still while a move plays. */
    private void hover(LivingEntity t) {
        this.orbit += 1.4;
        double a = Math.toRadians(this.orbit);
        Vec3 want = new Vec3(t.getX() + Math.cos(a) * 11, Math.max(t.getY(), this.floorUnder()) + 9, t.getZ() + Math.sin(a) * 11);
        Vec3 to = want.subtract(this.position());
        double max = BeastKit.active(this) ? 0.05 : 0.38;
        Vec3 v = to.length() > max ? to.normalize().scale(max) : to;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(v.scale(0.4)));
        double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 8F));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private double floorUnder() {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getBlockX(), this.getBlockZ());
    }

    private void land() {
        this.setNoGravity(false);
        this.entityData.set(FLYING, false);
        this.airClock = 360 + this.random.nextInt(140);
        this.enter(Phase.GROUND);
    }

    private void enter(Phase p) {
        this.phase = p;
        this.phaseTicks = 0;
        if (p == Phase.AIR) this.nextShot = 30;
    }

    private void dust(ServerLevel sl, double k) {
        sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.groundY + 0.3, this.getZ(), (int) (30 * k), 4 * k, 0.2, 4 * k, 0.08);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)) return false;
        boolean hit = super.hurt(source, amount);
        if (hit && this.phase == Phase.AIR || hit && this.phase == Phase.TAKEOFF) {
            this.hurtInFlight += amount;
            if (this.hurtInFlight > this.getMaxHealth() * 0.12F) {   // knocked out of the sky: it falls and lies stunned
                this.land();
                this.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 12, false, false));
                this.voice(sound("hurt"), 0.7F);
            }
        }
        return hit;
    }

    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource src) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AirClock", this.airClock);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.airClock = tag.getInt("AirClock");
        this.setNoGravity(false);   // it never loads mid-flight
    }

    // ---------------------------------------------------------------------------------------------------------------- voice and looks

    @Override
    protected void onClip(String clip) {
        switch (clip) {
            case "roar" -> this.voice(sound("roar"), 1.0F);
            case "Fire_ball", "Fire_ball_src", "backstep_fireball", "crown_inferno", "breath", "inferno_breath", "flying_blaze_around", "fly_backwards" -> this.voice(sound("fireball"), 1.0F);
            case "bite_left", "bite_right", "g_idle_hiss", "g_idle_sway" -> this.voice(sound("hiss"), 1.1F);
            case "backflip", "sky_dive", "gale", "takeoff" -> this.voice(sound("airborne"), 1.0F);
            case "fly_stomp", "charge_running", "g_enrage_roar", "g_last_stand" -> this.voice(sound("roar"), 1.25F);
            default -> {}
        }
    }

    static SoundEvent sound(String n) {
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "um_entity.rathalos." + n));
        return s != null ? s : ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "um_entity.rathalos.idle"));
    }

    @Override
    protected String deathClip() {
        return "death";
    }

    @Override
    protected int corpseTicks() {
        return 90;
    }

    @Override
    public String texture(int variant) {
        return "mhef/entities/rathalos";
    }

    @Override
    protected SoundEvent idleSound() {
        return sound("idle");
    }

    @Override
    protected SoundEvent painSound() {
        return sound("hurt");
    }

    @Override
    protected SoundEvent dieSound() {
        return sound("die");
    }
}
