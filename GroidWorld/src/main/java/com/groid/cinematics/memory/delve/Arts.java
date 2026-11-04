package com.groid.cinematics.memory.delve;

import com.groid.cinematics.memory.MemoryRealm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The player's verbs in a delve (docs/delve/OVERHAUL.md section 3): the dash, the class's Art, the flask. The server owns every cooldown and charge; the keys only ask. An Art scales from
 * what your blows are worth lately ({@link Build#power}), so a bow and a sword both feed it; the procs on {@code dash}, {@code art} and {@code flask} are where boons and relics hang off.
 */
public final class Arts {
    /** Tags and data on what fights beside the player. */
    static final String ALLY = "delve_ally", OWNER = "groid_ally_owner";
    static final int DASH_CD = 100, DASH_GUARD = 8;
    public static final double FLASK_HEAL = 0.35;

    private record Patch(boolean fire, Vec3 at, double r, int until) {}

    private record Ally(Mob mob, int until) {}

    private final Delve d;
    @Nullable Classes.Art art;
    private int now, artReadyAt, dashRecharge, guardUntil, riposteUntil, wallUntil, hexUntil, emberUntil, anchorAt, leapCheckAt = -1, flaskTicks;
    private float wallStopped, flaskPerTick;
    private int dashes = 1, flasks;
    private int bonusFlasks, bonusDashes;
    int drunk;
    private final List<Patch> patches = new ArrayList<>();
    private final List<Ally> allies = new ArrayList<>();

    Arts(Delve d) {
        this.d = d;
    }

    /** Permanent and orb extras: flasks and dashes the build's own effects are added to. */
    void bonuses(int flaskBonus, int dashBonus) {
        bonusFlasks = flaskBonus;
        bonusDashes = dashBonus;
        flasks = flaskMax();
        dashes = dashMax();
    }

    /** Pure: how many flasks a build holds, never below none. */
    static int flaskMax(int base, int build, int oath) {
        return Math.max(0, base + build + oath);
    }

    int flaskMax() {
        Build b = d.build();
        return flaskMax(2 + bonusFlasks, b.flaskMax, b.oath == null ? 0 : b.oath.flasks());
    }

    int dashMax() {
        return Math.max(1, 1 + bonusDashes + d.build().dashCharges);
    }

    int flasks() {
        return flasks;
    }

    int dashes() {
        return dashes;
    }

    int dashPct() {
        return dashes >= dashMax() ? 100 : Math.round(100f * (1 - dashRecharge / (float) dashCooldown()));
    }

    private int dashCooldown() {
        return Math.max(20, (int) (DASH_CD * (1 + d.build().dashCd)));
    }

    int artSecs() {
        return Math.max(0, (artReadyAt - now + 19) / 20);
    }

    /** Pure: an Art's cooldown in ticks after the build's change, never under two seconds. */
    static int artCooldown(int seconds, double change) {
        return Math.max(40, (int) (seconds * 20 * (1 + change)));
    }

    int artPct() {
        if (art == null) return 0;
        int cd = artCooldown(art.cd(), d.build().artCd);
        return artReadyAt <= now ? 100 : Math.round(100f * (1 - (artReadyAt - now) / (float) cd));
    }

    /** Dev: the Art is ready now. */
    void devReady() {
        artReadyAt = 0;
    }

    /** Refills up to {@code n} flasks. */
    void refill(int n) {
        flasks = Math.min(flaskMax(), flasks + n);
    }

    /** A hex: no dash for {@code ticks}. */
    void hex(int ticks) {
        hexUntil = Math.max(hexUntil, now + ticks);
    }

    /** The proc {@code cdr}: the Art comes {@code secs} sooner. */
    void cut(float secs) {
        artReadyAt = Math.max(now, artReadyAt - Math.round(secs * 20));
    }

    /** The proc {@code dash}: a dash back. */
    void refund() {
        dashes = Math.min(dashMax(), dashes + 1);
    }

    // ---- the tick ----

    void tick(ServerPlayer p) {
        now++;
        Build b = d.build();
        b.clock = now;
        if (dashes < dashMax() && --dashRecharge <= 0) {
            dashes++;
            dashRecharge = dashCooldown();
        }
        if (dashes > dashMax()) dashes = dashMax();
        if (flasks > flaskMax()) flasks = flaskMax();
        if (flaskTicks > 0) {
            flaskTicks--;
            DelveEvents.heal(p, b, flaskPerTick);
            if (now % 4 == 0) p.serverLevel().sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.6, p.getZ(), 1, 0.3, 0.2, 0.3, 0);
        }
        if (now % 20 == 0) DelveEvents.statusTick(d, p);
        if (wallUntil > 0 && now >= wallUntil) {
            wallUntil = 0;
            float dmg = power() * Math.min(6f, 1.5f + wallStopped * 0.25f);
            DelveEvents.burst(p, p, null, dmg, 5, false);
            p.serverLevel().sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
            p.level().playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.5f, 1.4f);
            wallStopped = 0;
        }
        if (anchorAt > 0 && now >= anchorAt) {
            anchorAt = 0;
            DelveEvents.burst(p, p, null, power() * 2f, 5, false);
            p.serverLevel().sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 0.5, p.getZ(), 3, 1.5, 0.2, 1.5, 0);
            p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8f, 0.8f);
        }
        if (leapCheckAt > 0 && now >= leapCheckAt && p.onGround()) {
            leapCheckAt = -1;
            DelveEvents.burst(p, p, null, power() * 2.2f, 4, false);
            p.serverLevel().sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 0.2, p.getZ(), 2, 1, 0.1, 1, 0);
            p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8f, 0.7f);
            p.fallDistance = 0;
        }
        patches(p);
        allies(p);
    }

    private float power() {
        Build b = d.build();
        return b.power * (float) (1 + b.artPower);
    }

    private void patches(ServerPlayer p) {
        if (patches.isEmpty() || now % 5 != 0) return;
        ServerLevel lv = p.serverLevel();
        for (Iterator<Patch> it = patches.iterator(); it.hasNext(); ) {
            Patch z = it.next();
            if (now > z.until()) {
                it.remove();
                continue;
            }
            ParticleOptions fx = z.fire() ? ParticleTypes.FLAME : ParticleTypes.SNOWFLAKE;
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4 + now * 0.05;
                lv.sendParticles(fx, z.at().x + Math.cos(a) * z.r(), z.at().y + 0.15, z.at().z + Math.sin(a) * z.r(), 1, 0, 0, 0, 0);
            }
            for (Mob m : lv.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(z.at(), z.at()).inflate(z.r(), 2, z.r()), q -> q.isAlive() && !DelveEvents.ally(q))) {
                if (z.fire()) {
                    m.setSecondsOnFire(3);
                    if (now % 20 == 0) DelveEvents.strike(p, m, power() * 0.25f);
                } else {
                    m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6));
                }
                DelveEvents.react(d, p, m);
            }
        }
    }

    private void allies(ServerPlayer p) {
        if (allies.isEmpty()) return;
        for (Iterator<Ally> it = allies.iterator(); it.hasNext(); ) {
            Ally a = it.next();
            if (!a.mob().isAlive() || now > a.until()) {
                poof(a.mob());
                it.remove();
                continue;
            }
            if (now % 20 == 0) {
                Mob foe = nearest(a.mob(), 18);
                if (foe != null) a.mob().setTarget(foe);
                if (a.mob().distanceToSqr(p) > 900) a.mob().teleportTo(p.getX(), p.getY(), p.getZ());
            }
        }
    }

    @Nullable
    private Mob nearest(LivingEntity from, double r) {
        Mob best = null;
        for (Mob m : from.level().getEntitiesOfClass(Mob.class, from.getBoundingBox().inflate(r), q -> q != from && q.isAlive() && !DelveEvents.ally(q) && q.getTags().contains(MemoryRealm.TAG)))
            if (best == null || m.distanceToSqr(from) < best.distanceToSqr(from)) best = m;
        return best;
    }

    private void poof(Mob m) {
        if (m.level() instanceof ServerLevel lv) lv.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 10, 0.4, 0.5, 0.4, 0.02);
        m.discard();
    }

    /** The floor is changing or the run is over: allies and laid ground go. */
    void clearAll() {
        for (Ally a : allies) a.mob().discard();
        allies.clear();
        patches.clear();
    }

    /** True when the blow is stopped: a dash's moment, a shield wall, a riposte (which answers it). */
    boolean guarded(ServerPlayer p, DamageSource src, float amount) {
        if (src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (now < guardUntil) return true;
        if (now < wallUntil) {
            wallStopped += amount;
            p.level().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1f, 0.9f);
            return true;
        }
        if (now < riposteUntil && src.getEntity() instanceof LivingEntity by && by != p) {
            riposteUntil = 0;
            DelveEvents.strike(p, by, power() * 3f);
            p.serverLevel().sendParticles(ParticleTypes.CRIT, by.getX(), by.getY() + 1, by.getZ(), 24, 0.4, 0.5, 0.4, 0.3);
            p.level().playSound(null, by.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.2f, 0.8f);
            d.arts().refund();
            return true;
        }
        return false;
    }

    // ---- the verbs ----

    /** {@code dx, dz}: where the player is moving (world axes); none: where it looks. */
    void dash(ServerPlayer p, double dx, double dz) {
        if (now < hexUntil) {
            d.say(p, "Hexed: you cannot dash.", true);
            return;
        }
        if (dashes <= 0) return;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01) {
            Vec3 look = p.getLookAngle().multiply(1, 0, 1);
            if (look.lengthSqr() < 1e-4) return;
            look = look.normalize();
            dx = look.x;
            dz = look.z;
        } else {
            dx /= len;
            dz /= len;
        }
        if (dashes == dashMax()) dashRecharge = dashCooldown();
        dashes--;
        guardUntil = now + DASH_GUARD;
        p.setDeltaMovement(dx * 1.3, Math.max(p.getDeltaMovement().y, 0.15), dz * 1.3);
        p.hurtMarked = true;
        p.fallDistance = 0;
        ServerLevel lv = p.serverLevel();
        lv.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.3, p.getZ(), 10, 0.3, 0.1, 0.3, 0.05);
        lv.playSound(null, p.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1f, 1.5f);
        if (now < emberUntil) patches.add(new Patch(true, p.position(), 1.6, now + 80));
        DelveEvents.fire(d, p, "dash", null, d.build().power, false);
    }

    void flask(ServerPlayer p) {
        if (flasks <= 0) {
            d.say(p, flaskMax() <= 0 ? "You carry no flask." : "Your flasks are dry.", true);
            return;
        }
        if (p.getHealth() >= p.getMaxHealth() || flaskTicks > 0) return;
        flasks--;
        drunk++;
        Build b = d.build();
        flaskTicks = 20;
        flaskPerTick = p.getMaxHealth() * (float) (FLASK_HEAL + b.flaskHeal) / 20f;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
        p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1f, 1f);
        DelveEvents.fire(d, p, "flask", null, b.power, false);
    }

    void art(ServerPlayer p) {
        if (art == null || now < artReadyAt) return;
        if (!cast(p, art.id())) return;
        artReadyAt = now + artCooldown(art.cd(), d.build().artCd);
        d.say(p, art.name() + ".", true);
        DelveEvents.fire(d, p, "art", null, d.build().power, false);
    }

    /** False when it did nothing and the cooldown is not spent (no target). */
    private boolean cast(ServerPlayer p, String id) {
        ServerLevel lv = p.serverLevel();
        BlockPos at = p.blockPosition();
        float pow = power();
        switch (id) {
            case "war_cry" -> {
                DelveEvents.burst(p, p, null, pow, 5, false);
                for (Mob m : foes(p, 5)) m.knockback(1.2, p.getX() - m.getX(), p.getZ() - m.getZ());
                p.setAbsorptionAmount(Math.min(12f, p.getAbsorptionAmount() + 4));
                lv.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX(), p.getY() + 0.8, p.getZ(), 10, 2, 0.2, 2, 0);
                lv.playSound(null, at, SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            case "shield_wall" -> {
                wallUntil = now + 20;
                wallStopped = 0;
                lv.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 30, 1, 1, 1, 0.02);
                lv.playSound(null, at, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.2f, 0.6f);
            }
            case "volley" -> {
                for (int i = -3; i <= 3; i++) {
                    Arrow a = new Arrow(lv, p);
                    a.shootFromRotation(p, p.getXRot(), p.getYRot() + i * 6f, 0f, 2.6f, 0.5f);
                    a.setBaseDamage(Math.max(1, pow * 0.2));
                    a.pickup = AbstractArrow.Pickup.DISALLOWED;
                    lv.addFreshEntity(a);
                }
                lv.playSound(null, at, SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.2f, 1.1f);
            }
            case "snare" -> {
                patches.add(new Patch(false, p.position(), 2.6, now + 240));
                lv.playSound(null, at, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.2f, 0.8f);
            }
            case "bloodleap" -> {
                p.setHealth(Math.max(1f, p.getHealth() - p.getMaxHealth() * 0.1f));
                Vec3 look = p.getLookAngle();
                p.setDeltaMovement(look.x * 1.2, Math.max(0.7, look.y + 0.3), look.z * 1.2);
                p.hurtMarked = true;
                leapCheckAt = now + 5;
                guardUntil = now + 8;
                lv.playSound(null, at, SoundEvents.RAVAGER_ATTACK, SoundSource.PLAYERS, 1f, 1.2f);
            }
            case "rend" -> {
                Vec3 look = p.getLookAngle();
                for (Mob m : foes(p, 5)) {
                    Vec3 to = m.position().subtract(p.position()).normalize();
                    if (to.dot(look) < 0.3) continue;
                    DelveEvents.strike(p, m, pow);
                    DelveEvents.inflict(d, p, "bleed", m, 3);
                }
                lv.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX() + look.x * 2, p.getY() + 1, p.getZ() + look.z * 2, 6, 1, 0.3, 1, 0);
                lv.playSound(null, at, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2f, 0.7f);
            }
            case "riposte" -> {
                riposteUntil = now + 30;
                lv.sendParticles(ParticleTypes.ENCHANTED_HIT, p.getX(), p.getY() + 1, p.getZ(), 16, 0.5, 0.6, 0.5, 0.2);
                lv.playSound(null, at, SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 1.2f, 1.4f);
            }
            case "phantom_step" -> {
                Mob t = looked(p, 16);
                if (t == null) return false;
                Vec3 back = t.position().subtract(t.getLookAngle().multiply(1, 0, 1).normalize().scale(1.6));
                if (!lv.noCollision(p, p.getBoundingBox().move(back.subtract(p.position())))) back = t.position().add(1.2, 0, 0);
                lv.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 20, 0.3, 0.6, 0.3, 0.2);
                p.teleportTo(back.x, back.y, back.z);
                d.build().nextCrit = true;
                lv.playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1.4f);
            }
            case "flame_nova" -> {
                DelveEvents.burst(p, p, null, pow, 6, true);
                for (Mob m : foes(p, 6)) DelveEvents.react(d, p, m);
                lv.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 0.5, p.getZ(), 60, 3, 0.3, 3, 0.05);
                lv.playSound(null, at, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2f, 0.7f);
            }
            case "ember_wake" -> {
                emberUntil = now + 240;
                lv.sendParticles(ParticleTypes.LAVA, p.getX(), p.getY() + 0.5, p.getZ(), 12, 0.5, 0.3, 0.5, 0);
                lv.playSound(null, at, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1f, 0.8f);
                d.arts().refund();
            }
            case "bastion" -> {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1, false, true));
                for (Mob m : foes(p, 10)) m.setTarget(p);
                lv.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 30, 1.5, 1, 1.5, 0.02);
                lv.playSound(null, at, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.2f, 0.7f);
            }
            case "anchor" -> {
                for (Mob m : foes(p, 8)) {
                    Vec3 pull = p.position().subtract(m.position()).normalize().scale(1.1).add(0, 0.25, 0);
                    m.setDeltaMovement(pull);
                    m.hurtMarked = true;
                }
                anchorAt = now + 20;
                lv.playSound(null, at, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.4f, 0.6f);
            }
            case "call_pack" -> {
                for (int i = 0; i < 3; i++) {
                    Wolf w = EntityType.WOLF.create(lv);
                    if (w == null) continue;
                    w.tame(p);
                    w.setOwnerUUID(p.getUUID());
                    summon(p, w, 0.5f, 20, 600);
                }
                lv.playSound(null, at, SoundEvents.WOLF_HOWL, SoundSource.PLAYERS, 1f, 1f);
            }
            case "stone_friend" -> {
                IronGolem g = EntityType.IRON_GOLEM.create(lv);
                if (g == null) return false;
                g.setPlayerCreated(true);
                summon(p, g, 0.9f, 60, 400);
                lv.playSound(null, at, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.2f, 0.8f);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void summon(ServerPlayer p, Mob m, float blow, double health, int ticks) {
        float grow = 1 + (float) d.build().allyPower;
        Vec3 at = p.position().add(p.getRandom().nextDouble() * 2 - 1, 0.1, p.getRandom().nextDouble() * 2 - 1);
        m.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        m.addTag(ALLY);
        m.addTag(MemoryRealm.TAG);
        m.getPersistentData().putUUID(OWNER, p.getUUID());
        m.setPersistenceRequired();
        set(m, Attributes.MAX_HEALTH, health * grow);
        set(m, Attributes.ATTACK_DAMAGE, Math.max(2, d.build().power * blow * grow));
        m.setHealth(m.getMaxHealth());
        p.serverLevel().addFreshEntity(m);
        p.serverLevel().sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.5, at.z, 10, 0.3, 0.5, 0.3, 0.03);
        allies.add(new Ally(m, now + ticks));
    }

    private static void set(Mob m, net.minecraft.world.entity.ai.attributes.Attribute a, double v) {
        AttributeInstance in = m.getAttribute(a);
        if (in != null) in.setBaseValue(v);
    }

    private List<Mob> foes(ServerPlayer p, double r) {
        return p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(r), q -> q.isAlive() && !DelveEvents.ally(q));
    }

    /** The foe nearest the middle of the player's sight, within {@code r}. */
    @Nullable
    private Mob looked(ServerPlayer p, double r) {
        Vec3 look = p.getLookAngle(), eye = p.getEyePosition();
        Mob best = null;
        double bestDot = 0.8;
        for (Mob m : foes(p, r)) {
            double dot = m.getEyePosition().subtract(eye).normalize().dot(look);
            if (dot > bestDot && m.hasLineOfSight(p)) {
                best = m;
                bestDot = dot;
            }
        }
        return best;
    }
}
