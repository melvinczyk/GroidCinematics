package com.groid.cinematics.added.beast.theme;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.beast.BeastParts;
import com.groid.cinematics.added.beast.Hunt;
import com.groid.cinematics.added.beast.fx.Cfx;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: one beast's signature (docs/beasts/HUNT.md, themes), built from a few verbs so every beast plays its own way on one engine:
 * <ul>
 * <li><b>Build-up</b>: a meter that fills as it lands blows (and as it is hurt, for some); it stops to <b>build</b> (a clip of its own: a howl, a
 * wallow, a feed) when its quarry keeps away, it is left alone, or it is hurt. A hard hit on its {@code interrupt} part breaks the build-up and
 * staggers it.</li>
 * <li><b>Powered</b> (full meter, for a time): its element breaks out where its blows land ({@link Burst}), it hurts whoever crowds it (an aura, with a
 * warning), it moves faster; its gated moves (its elemental ones) need the meter or the power. Its {@code weak} part opens while powered, and enough
 * damage there <b>discharges</b> it: the power is gone and it crashes down.</li>
 * <li>Optional: {@code regrow} armor it puts back on by building (mud, ice), {@code heal} on building when hurt (honey, a meal), {@code summon} its kind
 * at thresholds, {@code stealth} (unseen a moment, then strikes from a flank), and <b>reads</b> of its quarry (behind it, under it, far off).</li>
 * </ul>
 */
public final class SignatureTheme implements Hunt.Theme {
    /** What breaks out where a powered blow lands. */
    public enum Burst { BOLT, FLAME, FROST, MUD, VENOM, ROCK, WATER, SHADOW, DRAGON }

    private final String name, pre;
    private ParticleOptions fx;
    private int color = 0xFFFFFF;
    private Burst burst = Burst.FLAME;
    private String build = "g_enrage_roar", interrupt = "head", weak = "head";
    private float gainBlow = 5, gainHurt = 0, gainBuild = 50, discharge = 0.06F, speed = 0.12F;
    private int powered = 700;
    private double auraR = 2.5, burstR = 2.6;
    private Consumer<LivingEntity> touch = v -> {};
    private Set<String> gated = Set.of(), regrow = Set.of();
    private float heal;
    private Supplier<EntityType<? extends Mob>> summon;
    private int summonN;
    private boolean stealth;
    private String behind, under, far1, far2;
    private SoundEvent buildSound = SoundEvents.RAVAGER_ROAR, powerSound = SoundEvents.BLAZE_SHOOT;
    private final UUID fast;

    public SignatureTheme(String name, String pre) {
        this.name = name;
        this.pre = pre;
        this.fast = UUID.nameUUIDFromBytes(("groid hunt fast " + name).getBytes());
    }

    // ---- configuration
    public SignatureTheme fx(ParticleOptions p, int rgb) { this.fx = p; this.color = rgb; return this; }
    public SignatureTheme burst(Burst b, double r, Consumer<LivingEntity> touch) { this.burst = b; this.burstR = r; this.touch = touch; return this; }
    /** Its build-up clip (short name: {@code g_enrage_roar}, or one of its own as named in its file) and what it gives. */
    public SignatureTheme build(String clip, float gain, SoundEvent s) { this.build = clip; this.gainBuild = gain; this.buildSound = s; return this; }
    public SignatureTheme gains(float perBlow, float perHurtShare) { this.gainBlow = perBlow; this.gainHurt = perHurtShare; return this; }
    public SignatureTheme parts(String interrupt, String weak, float discharge) { this.interrupt = interrupt; this.weak = weak; this.discharge = discharge; return this; }
    public SignatureTheme power(int ticks, float speed, double aura, SoundEvent s) { this.powered = ticks; this.speed = speed; this.auraR = aura; this.powerSound = s; return this; }
    public SignatureTheme gated(String... ids) { this.gated = Set.of(ids); return this; }
    public SignatureTheme regrow(String... parts) { this.regrow = Set.of(parts); return this; }
    public SignatureTheme heal(float share) { this.heal = share; return this; }
    public SignatureTheme summon(Supplier<EntityType<? extends Mob>> t, int n) { this.summon = t; this.summonN = n; return this; }
    public SignatureTheme stealth() { this.stealth = true; return this; }
    public SignatureTheme reads(String behind, String under, String far1, String far2) { this.behind = behind; this.under = under; this.far1 = far1; this.far2 = far2; return this; }

    // ---- the fight

    @Override
    public void tick(ServerLevel level, Mob mob, Hunt.State s) {
        int now = mob.tickCount;
        if (s.act == Hunt.Act.THEME) {
            if (now % 3 == 0 && this.fx != null) {   // gathering: its element drawn in
                Vec3 c = mob.position().add(0, mob.getBbHeight() * 0.6, 0);
                for (int i = 0; i < 3; i++) {
                    double a = mob.getRandom().nextDouble() * Math.PI * 2, r = 3 + mob.getRandom().nextDouble() * 3;
                    Vec3 from = c.add(Math.cos(a) * r, mob.getRandom().nextDouble() * 2, Math.sin(a) * r), v = c.subtract(from).scale(0.1);
                    level.sendParticles(this.fx, from.x, from.y, from.z, 0, v.x, v.y, v.z, 1.0);
                }
            }
            if (now >= s.actEnd - 1) finishBuild(level, mob, s);
            return;
        }
        if (!s.themeOn) {
            speed(mob, false);
            return;
        }
        if (now % 3 == 0 && this.fx != null)
            level.sendParticles(this.fx, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(), 3, mob.getBbWidth() * 0.4, 0.4, mob.getBbWidth() * 0.4, 0.02);
        speed(mob, true);
        boolean fighting = s.act == Hunt.Act.FIGHT;
        if (this.auraR > 0 && fighting && now % 50 == 38) ring(level, mob, false);
        if (this.auraR > 0 && fighting && now % 50 == 0) ring(level, mob, true);
        if (this.stealth && fighting && now % 200 == 0) {   // unseen a moment, then it comes from a flank
            mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 50, 0, false, false));
            LivingEntity t = mob.getTarget();
            if (t != null && this.behind != null) {
                Vec3 side = new Vec3(-(t.getZ() - mob.getZ()), 0, t.getX() - mob.getX()).normalize().scale(mob.getRandom().nextBoolean() ? 6 : -6);
                mob.getMoveControl().setWantedPosition(t.getX() + side.x, t.getY(), t.getZ() + side.z, 1.6);
            }
        }
        if (now - s.themeT > this.powered) {
            s.themeOn = false;
            s.meter = 25;
            level.playSound(null, mob.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.4F, 0.8F);
            Hunt.markDirty(mob);
        }
    }

    private void finishBuild(ServerLevel level, Mob mob, Hunt.State s) {
        s.meter = Math.min(100, s.meter + this.gainBuild * (mob.getHealth() < mob.getMaxHealth() * 0.4F ? 1.4F : 1F));
        if (this.heal > 0 && mob.getHealth() < mob.getMaxHealth() * 0.6F) mob.heal(mob.getMaxHealth() * this.heal);
        if (!this.regrow.isEmpty()) {   // armor back on
            var tag = mob.getPersistentData().getCompound("BeastBroken");
            for (String p : this.regrow) tag.remove(p);
            mob.getPersistentData().put("BeastBroken", tag);
        }
        if (this.summon != null && s.flees == 0) {
            for (int i = 0; i < this.summonN; i++) {
                Mob m = this.summon.get().create(level);
                if (m == null) continue;
                double a = mob.getRandom().nextDouble() * Math.PI * 2;
                m.moveTo(mob.getX() + Math.cos(a) * 4, mob.getY(), mob.getZ() + Math.sin(a) * 4, mob.getYRot(), 0);
                m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                if (mob.getTarget() != null) m.setTarget(mob.getTarget());
                level.addFreshEntity(m);
            }
        }
        if (s.meter >= 100 && !s.themeOn) {
            s.themeOn = true;
            s.themeT = mob.tickCount;
            s.healed = 0;
            Cfx.spawn(level, Cfx.Kind.RING, mob.position().add(0, 0.3, 0), this.color, mob.getBbWidth() * 2F, 0);
            level.playSound(null, mob.blockPosition(), this.powerSound, SoundSource.HOSTILE, 2.5F, 0.7F);
            BeastKit.shake(level, mob.position(), 0.6F);
        }
        Hunt.markDirty(mob);
    }

    @Override
    public boolean choose(ServerLevel level, Mob mob, Hunt.State s, LivingEntity t) {
        double d = Math.sqrt(mob.distanceToSqr(t));
        boolean quiet = mob.tickCount - s.lastHit > 90, hurt = mob.getHealth() < mob.getMaxHealth() * 0.6F;
        if (!s.themeOn && mob.tickCount > s.reactReady + 40 && mob.tickCount - s.themeT > 300 && (d > 11 || quiet || hurt && mob.getRandom().nextInt(3) == 0)
                && mob.getRandom().nextInt(d > 11 ? 2 : 4) == 0) {
            s.themeT = mob.tickCount;
            Hunt.act(level, mob, s, Hunt.Act.THEME, this.build);
            level.playSound(null, mob.blockPosition(), this.buildSound, SoundSource.HOSTILE, 2.2F, 0.8F);
            return true;
        }
        if (BeastKit.active(mob)) return false;
        Vec3 f = BeastBody.forward(mob), to = t.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
        double dot = f.dot(to);
        if (this.under != null && BeastBody.under(mob, t) && mob.getRandom().nextInt(2) == 0) return BeastKit.start(mob, this.under);
        if (this.behind != null && dot < -0.4 && d < 9 && mob.getRandom().nextInt(2) == 0) return BeastKit.start(mob, this.behind);
        if (s.themeOn && d > 9 && d < 24 && mob.getRandom().nextInt(3) == 0) {
            String m = this.far2 != null && mob.getRandom().nextBoolean() ? this.far2 : this.far1;
            if (m != null) return BeastKit.start(mob, m);
        }
        return false;
    }

    @Override
    public boolean allows(Mob mob, Hunt.State s, BeastKit.Def def) {
        return !this.gated.contains(def.id()) || s.themeOn || s.meter >= 40;
    }

    @Override
    public void impact(ServerLevel level, Mob mob, Hunt.State s, BeastKit.Def def, Vec3 spot) {
        if (!s.themeOn) {
            if (this.gated.contains(def.id())) s.meter = Math.max(0, s.meter - 20);
            else s.meter = Math.min(99, s.meter + this.gainBlow);
            Hunt.markDirty(mob);
            return;
        }
        Vec3 at = spot == null || spot.equals(Vec3.ZERO) ? mob.position().add(BeastBody.forward(mob).scale(4)) : spot;
        burst(level, mob, at);
    }

    @Override
    public float taken(Mob mob, Hunt.State s, BeastParts.Spec part, BeastParts.Zone zone) {
        if (s.themeOn && part.name().equals(this.weak)) return 1.5F / Math.max(0.3F, zone.mult);
        if (s.act == Hunt.Act.THEME && part.name().equals(this.interrupt)) return 1.25F;
        return 1F;
    }

    @Override
    public float stance(Mob mob, Hunt.State s, BeastParts.Spec part) {
        if (s.themeOn && part.name().equals(this.weak) || s.act == Hunt.Act.THEME && part.name().equals(this.interrupt)) return 2F;
        return 1F;
    }

    @Override
    public void hit(ServerLevel level, Mob mob, Hunt.State s, BeastParts.Spec part, BeastParts.Zone zone, float dealt, DamageSource src) {
        if (this.gainHurt > 0 && !s.themeOn && s.act != Hunt.Act.THEME) s.meter = Math.min(99, s.meter + dealt / mob.getMaxHealth() * 100 * this.gainHurt);
        if (part == null) return;
        if (s.act == Hunt.Act.THEME && part.name().equals(this.interrupt) && dealt >= mob.getMaxHealth() * 0.025F) {
            s.meter = Math.max(0, s.meter - 30);
            Hunt.act(level, mob, s, Hunt.Act.STAGGER, "g_stagger");
            return;
        }
        if (s.themeOn && part.name().equals(this.weak)) {
            s.healed += dealt;
            if (s.healed >= mob.getMaxHealth() * this.discharge) {
                s.healed = 0;
                s.themeOn = false;
                s.meter = 0;
                if (this.fx != null) level.sendParticles(this.fx, mob.getX(), mob.getY() + mob.getBbHeight() * 0.6, mob.getZ(), 60, 1.5, 1, 1.5, 0.3);
                Cfx.spawn(level, Cfx.Kind.CROSS, mob.position().add(0, mob.getBbHeight() * 0.6, 0), this.color, 6F, 0);
                level.playSound(null, mob.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.7F);
                BeastKit.cancel(mob);
                Hunt.act(level, mob, s, Hunt.Act.DOWN, "g_knockdown");
                s.actEnd = mob.tickCount + Hunt.ticks(mob, "g_knockdown") + 70;
            }
        }
    }

    @Override
    public int flags(Mob mob, Hunt.State s) {
        return (s.themeOn ? 1 : 0) | (s.act == Hunt.Act.THEME ? 2 : 0);
    }

    // ---- effects

    private void ring(ServerLevel level, Mob mob, boolean hurt) {
        BeastBody.Profile p = BeastBody.of(mob);
        double r = (p == null ? 3 : p.radius()) + this.auraR;
        Vec3 c = mob.position();
        if (!hurt) {
            if (this.fx != null)
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI * 2 / 24;
                    level.sendParticles(this.fx, c.x + Math.cos(a) * r, c.y + 0.2, c.z + Math.sin(a) * r, 1, 0, 0.1, 0, 0);
                }
            return;
        }
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, 3, r), e -> e != mob && e.isAlive())) {
            if (v instanceof Player pl && (pl.isCreative() || pl.isSpectator()) || v.getClass() == mob.getClass()) continue;
            if (v.distanceToSqr(c.x, v.getY(), c.z) > r * r) continue;
            BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.STRIKE);
            this.touch.accept(v);
        }
    }

    private void burst(ServerLevel level, Mob mob, Vec3 at) {
        switch (this.burst) {
            case BOLT -> ZinogreTheme.bolt(level, mob, at, 0);
            default -> {}
        }
        BlockPos g = BlockPos.containing(at);
        Cfx.Kind k = switch (this.burst) {
            case BOLT, DRAGON -> Cfx.Kind.BOLT;
            case FLAME -> Cfx.Kind.IMPACT;
            case FROST, WATER -> Cfx.Kind.RING;
            case MUD, ROCK -> Cfx.Kind.PUFF;
            case VENOM, SHADOW -> Cfx.Kind.SLASH;
        };
        Cfx.spawn(level, k, at.add(0, 0.5, 0), this.color, (float) this.burstR * 1.4F, mob.getRandom().nextFloat() * 360F);
        if (this.fx != null) level.sendParticles(this.fx, at.x, at.y + 0.4, at.z, 24, this.burstR * 0.4, 0.4, this.burstR * 0.4, 0.06);
        level.playSound(null, g, this.burst == Burst.FLAME ? SoundEvents.FIRECHARGE_USE : this.burst == Burst.FROST ? SoundEvents.GLASS_BREAK
                : this.burst == Burst.BOLT ? SoundEvents.LIGHTNING_BOLT_IMPACT : SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.2F, 0.8F);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(this.burstR, 3, this.burstR), e -> e != mob && e.isAlive())) {
            if (v instanceof Player pl && (pl.isCreative() || pl.isSpectator()) || v.getClass() == mob.getClass()) continue;
            BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.STRIKE);
            this.touch.accept(v);
        }
    }

    private void speed(Mob mob, boolean on) {
        AttributeInstance a = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        boolean has = a.getModifier(this.fast) != null;
        if (on && !has) a.addTransientModifier(new AttributeModifier(this.fast, "groid hunt " + this.name, this.speed, AttributeModifier.Operation.MULTIPLY_TOTAL));
        else if (!on && has) a.removeModifier(this.fast);
    }
}
