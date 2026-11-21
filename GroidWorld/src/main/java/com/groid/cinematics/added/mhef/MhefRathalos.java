package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastBody;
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

/**
 * GROID: Rathalos, MHEF's model (CC0) re-rigged, with its own clips (tools/rathalos_anims.py) and a flight of its own (docs/beasts/RATHALOS.md).
 * <p>
 * On the ground its kit ({@code BeastKits} "MHEF Rathalos"). In the air ({@link BeastKit.Phased}: the engine picks nothing; this class flies it and
 * starts its air moves):
 * <ol>
 * <li><b>Takeoff</b>, every 16-24 s of a fight (sooner enraged), or at once if its quarry keeps out of reach: a downstroke that throws back whoever is
 * close, and it climbs away.</li>
 * <li><b>Air</b>, 14-22 s of manoeuvres, never parked: it <i>circles</i> its quarry at speed, gliding and banking; it <i>hovers</i> off to one side
 * and spits fireballs that burst into burning ground; it makes a <i>strafing fire run</i> (it climbs off, turns, dives low across its quarry pouring
 * fire on the ground under it, and pulls up beyond); it <i>swoops</i> in close and whips its poison tail under it.</li>
 * <li>Then a <b>talon dive</b> onto its quarry, or a <b>landing</b> beside it.</li>
 * </ol>
 * It faces where it flies, and its quarry while it attacks. Struck hard in the air (12% of its health in one flight), it falls out of the sky.
 */
public class MhefRathalos extends MhBeast implements BeastKit.Phased {
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(MhefRathalos.class, EntityDataSerializers.BOOLEAN);

    private enum Phase { GROUND, TAKEOFF, AIR, DIVE, LANDING }

    private enum Air { CIRCLE, HOVER, RUN_OUT, RUN_IN, SWOOP, GRAB, CARRY }

    private Phase phase = Phase.GROUND;
    private Air air = Air.CIRCLE;
    private int phaseTicks, airTicks, airClock = 60, airLeft, shots, airLength = 560;
    private double orbit, groundY, side = 1;
    private float hurtInFlight;
    private Vec3 diveTo, runFrom, runTo, landAt;

    public MhefRathalos(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 70;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1100.0D).add(Attributes.ARMOR, 18.0D).add(Attributes.ATTACK_DAMAGE, 26.0D)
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

    /** Its flight loop (client): a glide when it is moving fast, the hovering beats when it is not. */
    @Override
    protected String airClip() {
        if (!this.flying()) return null;
        double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
        return dx * dx + dz * dz > 0.12 ? "fly_glide" : "fly_hover";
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
                boolean far = this.distanceTo(t) > 14 || Math.abs(t.getY() - this.getY()) > 5;   // a flier: it does not run after its prey, it takes to the air
                if ((this.airClock <= 0 || far && this.airClock < 400) && this.onGround() && !BeastKit.active(this) && !this.busy()) this.takeoff(sl, t);
            }
            case TAKEOFF -> {
                if (this.phaseTicks < 8) return;   // the crouch and the downstroke (its takeoff clip)
                Vec3 away = t != null ? this.position().subtract(t.position()).multiply(1, 0, 1) : Vec3.ZERO;
                away = away.lengthSqr() < 0.01 ? Vec3.ZERO : away.normalize();
                this.steer(this.position().add(away.scale(8)).add(0, 12, 0), 0.9, 0.18);
                this.faceVelocity(8F);
                if (this.phaseTicks % 4 == 0) this.dust(sl, 1.0);
                if (this.getY() > this.groundY + 9 || this.phaseTicks > 50) this.enter(Phase.AIR);
            }
            case AIR -> {
                if (t == null) {
                    this.beginLanding(this.position());
                    return;
                }
                this.airTicks++;
                this.fly(t);
            }
            case DIVE -> {
                // the talons come down on the hit of "fly_dive" (0.7 s authored: ~8 ticks); it covers the way in that time
                Vec3 to = this.diveTo.subtract(this.position());
                double k = Math.max(1, 9 - this.phaseTicks);
                this.setDeltaMovement(to.x / k, Math.min(-0.3, to.y / k), to.z / k);
                this.face(this.diveTo, 20F);
                if (this.onGround() || this.phaseTicks > 30) {
                    this.dust(sl, 1.6);
                    if (this.random.nextFloat() < 0.6F && this.phaseTicks <= 30) {   // it does not land: a downstroke throws it back up for another pass
                        this.setDeltaMovement(this.getDeltaMovement().x * 0.3, 0.9, this.getDeltaMovement().z * 0.3);
                        this.airTicks = this.airLength / 2;
                        this.hurtInFlight = 0;
                        BeastKit.play(this, "takeoff");
                        this.air = Air.RUN_OUT;
                        this.airLeft = 60;
                        Vec3 tp = t != null ? t.position() : this.position();
                        Vec3 across = tp.subtract(this.position()).multiply(1, 0, 1);
                        across = across.lengthSqr() < 0.01 ? BeastBody.forward(this) : across.normalize();
                        this.runFrom = tp.subtract(across.scale(18)).add(0, 9, 0);
                        this.runTo = tp.add(across.scale(16));
                        this.enter(Phase.TAKEOFF);
                        this.phaseTicks = 6;
                    } else this.landNow();
                }
            }
            case LANDING -> {
                Vec3 to = this.landAt.subtract(this.position());
                double h = Math.max(0, this.getY() - this.floorUnder());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(to.x * 0.03, -Math.min(0.35, 0.05 + h * 0.04), to.z * 0.03));
                if (t != null) this.face(t.position(), 8F);
                if (this.phaseTicks == 2) BeastKit.play(this, "fly_land");
                if (this.onGround() || this.phaseTicks > 60) {
                    this.dust(sl, 1.2);
                    this.landNow();
                }
            }
        }
    }

    /** One tick of its manoeuvres in the air. */
    private void fly(LivingEntity t) {
        boolean acting = BeastKit.active(this);
        Vec3 tp = t.position();
        double alt = Math.max(tp.y, this.floorUnder());
        switch (this.air) {
            case CIRCLE -> {   // round its quarry at speed, gliding and banking, facing where it flies
                this.orbit += 6.5 * this.side;
                double a = Math.toRadians(this.orbit);
                this.steer(new Vec3(tp.x + Math.cos(a) * 16, alt + 9 + 3 * Math.sin(a * 2), tp.z + Math.sin(a) * 15), 1.8, 0.2);
                this.faceVelocity(22F);
                if (!acting && this.airLeft % 30 == 0 && this.shots > 0 && this.random.nextFloat() < 0.5F) {   // it fires on the wing while it circles
                    this.shots--;
                    BeastKit.force(this, this.random.nextBoolean() ? "Air Fireball" : "Fireball Barrage");
                }
                if (this.airLeft-- <= 0) this.nextAir(t);
            }
            case HOVER -> {   // off to one side, beating its wings, drifting; it turns on its quarry and spits fireballs
                this.orbit += 3.4 * this.side;
                double a = Math.toRadians(this.orbit);
                this.steer(new Vec3(tp.x + Math.cos(a) * 11, alt + 8, tp.z + Math.sin(a) * 11), acting ? 0.7 : 1.0, 0.14);
                this.face(tp, 12F);
                if (!acting && this.airLeft % 14 == 0 && this.shots > 0) {
                    this.shots--;
                    BeastKit.force(this, this.hoverMove(t));
                }
                if (this.airLeft-- <= 0 && !acting) this.nextAir(t);
            }
            case RUN_OUT -> {   // the strafing run: it climbs off to its start, out beyond its quarry, and turns
                this.steer(this.runFrom, 1.9, 0.22);
                this.faceVelocity(16F);
                if (this.position().distanceTo(this.runFrom) < 5 || this.airLeft-- <= 0) {
                    this.air = Air.RUN_IN;
                    this.airLeft = 70;
                    BeastKit.force(this, "Sky Scorch");
                }
            }
            case RUN_IN -> {   // low and fast straight across its quarry, pouring fire under it, and up beyond
                Vec3 span = this.runTo.subtract(this.runFrom).multiply(1, 0, 1);
                Vec3 d = span.normalize();
                double s = this.position().subtract(this.runFrom).multiply(1, 0, 1).dot(d), total = span.length();
                double low = alt + 4.5 + Math.max(0, (s / total - 0.75) * 30);   // low over its quarry, climbing at the end
                this.steer(new Vec3(this.getX() + d.x * 8, low, this.getZ() + d.z * 8), 2.0, 0.3);
                this.faceVelocity(14F);
                if (s > total || this.airLeft-- <= 0) this.nextAir(t);
            }
            case SWOOP -> {   // in close beside and above its quarry, the tail whipped under it, then away
                Vec3 off = this.position().subtract(tp).multiply(1, 0, 1);
                off = off.lengthSqr() < 0.01 ? BeastBody.forward(this) : off.normalize();
                Vec3 at = tp.add(off.scale(4)).add(0, 4.5, 0);
                this.steer(at, acting ? 0.9 : 1.7, 0.22);
                this.face(tp, 12F);
                if (!acting && this.position().distanceTo(at) < 3.5 && this.shots > 0) {
                    BeastKit.force(this, "Tail Swoop");
                    this.shots = 0;
                }
                if (this.airLeft-- <= 0 && !acting) this.nextAir(t);
            }
            case GRAB -> {   // a low, fast pass straight at its prey, talons first: if they close, it is carried up and dropped
                Vec3 d = tp.subtract(this.position()).multiply(1, 0, 1);
                double hd = d.length();
                Vec3 aim = hd < 0.5 ? this.position().add(BeastBody.forward(this).scale(6)) : tp.add(d.normalize().scale(6));
                this.steer(new Vec3(aim.x, tp.y + (hd < 10 ? 2.6 : 5), aim.z), 2.0, 0.28);
                this.faceVelocity(22F);
                if (!acting && hd < 11 && this.shots > 0) {
                    BeastKit.force(this, "Sky Grab");
                    this.shots = 0;
                }
                if (this.airLeft-- <= 0 && !acting) this.nextAir(t);
            }
            case CARRY -> {   // its prey in its talons: it climbs hard, wheeling, until it lets go
                Vec3 f = BeastBody.forward(this);
                this.steer(this.position().add(f.scale(4)).add(0, 3, 0), 0.9, 0.15);
                this.faceVelocity(6F);
                if (this.airLeft-- <= 0) this.nextAir(t);
            }
        }
        if (this.airTicks > this.airLength && !acting && this.air != Air.RUN_IN && this.air != Air.CARRY) {
            if (this.random.nextFloat() < 0.6F && BeastKit.force(this, "Talon Dive")) {
                this.diveTo = t.position();
                this.enter(Phase.DIVE);
            } else {
                Vec3 off = this.position().subtract(tp).multiply(1, 0, 1);
                this.beginLanding(tp.add(off.lengthSqr() < 0.01 ? Vec3.ZERO : off.normalize().scale(8)));
            }
        }
    }

    /** Its next manoeuvre: never the same twice in a row. */
    private void nextAir(LivingEntity t) {
        Air prev = this.air, next;
        do {
            float r = this.random.nextFloat();
            next = r < 0.08F ? Air.CIRCLE : r < 0.28F ? Air.HOVER : r < 0.55F ? Air.RUN_OUT : r < 0.78F ? Air.GRAB : Air.SWOOP;
        } while (next == prev);
        this.air = next;
        this.side = this.random.nextBoolean() ? 1 : -1;
        switch (next) {
            case CIRCLE -> {
                this.airLeft = 40 + this.random.nextInt(30);
                this.shots = 1 + this.random.nextInt(2);
            }
            case HOVER -> {
                this.airLeft = 90;
                this.shots = 3 + this.random.nextInt(2);
                this.orbit = Math.toDegrees(Math.atan2(this.getZ() - t.getZ(), this.getX() - t.getX()));
            }
            case RUN_OUT -> {
                Vec3 across = t.position().subtract(this.position()).multiply(1, 0, 1);
                across = across.lengthSqr() < 0.01 ? BeastBody.forward(this) : across.normalize();
                Vec3 sideV = new Vec3(-across.z, 0, across.x).scale(this.side * 6);
                this.runFrom = t.position().subtract(across.scale(20)).add(sideV).add(0, 9, 0);
                this.runTo = t.position().add(across.scale(16)).subtract(sideV);
                this.airLeft = 80;
            }
            case SWOOP -> {
                this.airLeft = 70;
                this.shots = 1;
            }
            case GRAB -> {
                this.airLeft = 90;
                this.shots = 1;
            }
            default -> {}
        }
    }

    /** What it does from a hover: right over its prey, a gale or fire poured straight down; further off, fireballs (enraged, the hellfire rain). */
    private String hoverMove(LivingEntity t) {
        double hd = Math.hypot(t.getX() - this.getX(), t.getZ() - this.getZ());
        float r = this.random.nextFloat();
        if (hd < 8) return r < 0.5F ? "Hover Gale" : "Blaze Down";
        if (BeastParts.enraged(this) && r < 0.3F) return "Hellfire Rain";
        return r < 0.5F ? "Fireball Barrage" : "Air Fireball";
    }

    /** Sky Grab closed on its prey ({@link RathalosMoves#grab}): it carries it up for {@code ticks}. */
    void carrying(int ticks) {
        this.air = Air.CARRY;
        this.airLeft = ticks;
    }

    /** Accelerates toward {@code to}, at most {@code max} blocks a tick, turning its velocity by {@code k} a tick. */
    private void steer(Vec3 to, double max, double k) {
        Vec3 d = to.subtract(this.position());
        Vec3 want = d.length() > max ? d.normalize().scale(max) : d;
        this.setDeltaMovement(this.getDeltaMovement().scale(1 - k).add(want.scale(k)));
    }

    private void face(Vec3 at, float rate) {
        float yaw = (float) (Mth.atan2(at.z - this.getZ(), at.x - this.getX()) * Mth.RAD_TO_DEG) - 90F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, rate));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private void faceVelocity(float rate) {
        Vec3 v = this.getDeltaMovement();
        if (v.x * v.x + v.z * v.z > 0.01) this.face(this.position().add(v), rate);
    }

    private boolean busy() {
        var slow = this.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        return slow != null && slow.getAmplifier() >= 10;
    }

    private void takeoff(ServerLevel sl, LivingEntity t) {
        this.groundY = this.getY();
        this.hurtInFlight = 0;
        this.setNoGravity(true);
        this.entityData.set(FLYING, true);
        this.getNavigation().stop();
        this.voice(sound("airborne"), 1.0F);
        BeastKit.play(this, "takeoff");   // its own takeoff: a crouch, a downstroke that throws it up, the legs tucking as it climbs
        for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(9, 3, 9))) {   // the wingbeat
            Vec3 out = p.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            p.push(out.x * 1.6, 0.5, out.z * 1.6);
            p.hurtMarked = true;
        }
        this.dust(sl, 2.0);
        this.airTicks = 0;
        this.airLength = 360 + this.random.nextInt(200);
        this.air = Air.CIRCLE;
        this.airLeft = 30;
        this.side = this.random.nextBoolean() ? 1 : -1;
        this.orbit = Math.toDegrees(Math.atan2(this.getZ() - t.getZ(), this.getX() - t.getX()));
        this.enter(Phase.TAKEOFF);
    }

    private void beginLanding(Vec3 at) {
        this.landAt = at;
        this.enter(Phase.LANDING);
    }

    private double floorUnder() {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getBlockX(), this.getBlockZ());
    }

    private void landNow() {
        this.setNoGravity(false);
        this.entityData.set(FLYING, false);
        this.airClock = 120 + this.random.nextInt(100);   // a flier: a short spell on the ground, then up again
        this.enter(Phase.GROUND);
    }

    private void enter(Phase p) {
        this.phase = p;
        this.phaseTicks = 0;
    }

    private void dust(ServerLevel sl, double k) {
        sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.groundY + 0.3, this.getZ(), (int) (30 * k), 4 * k, 0.2, 4 * k, 0.08);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)) return false;
        boolean hit = super.hurt(source, amount);
        if (hit && (this.phase == Phase.AIR || this.phase == Phase.TAKEOFF || this.phase == Phase.LANDING)) {
            this.hurtInFlight += amount;
            if (this.hurtInFlight > this.getMaxHealth() * 0.12F) {   // knocked out of the sky: it falls and lies stunned
                this.landNow();
                BeastKit.play(this, "g_knockdown");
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
            case "Fire_ball", "backstep_fireball", "crown_inferno", "breath", "inferno_breath", "fly_fire", "fly_scorch", "fly_barrage", "fly_hellfire", "fly_blaze" -> this.voice(sound("fireball"), 1.0F);
            case "bite_left", "bite_right", "g_idle_hiss", "g_idle_sway" -> this.voice(sound("hiss"), 1.1F);
            case "backflip", "sky_dive", "gale", "takeoff", "fly_tail", "fly_land", "fly_gale", "fly_grab" -> this.voice(sound("airborne"), 1.0F);
            case "fly_dive", "charge_running", "g_enrage_roar", "g_last_stand", "tail_slam" -> this.voice(sound("roar"), 1.25F);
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
