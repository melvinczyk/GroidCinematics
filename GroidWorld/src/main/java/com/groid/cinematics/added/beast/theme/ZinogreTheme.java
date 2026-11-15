package com.groid.cinematics.added.beast.theme;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.beast.BeastParts;
import com.groid.cinematics.added.beast.Hunt;
import com.groid.cinematics.added.beast.fx.Cfx;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Zinogre, the thunder wolf (docs/beasts/HUNT.md, themes). It fights on a charge it gathers itself.
 * <ul>
 * <li><b>Charge</b> (the meter, 0-100): each blow it lands adds a little; when its quarry keeps its distance, after it is knocked about, or when it is
 * hurt, it stops to <b>charge up</b> (its own howl: sparks stream into its back) for a big share. A hard hit to its <b>head</b> while it charges
 * breaks the charge-up and staggers it: the answer to a beast standing still.</li>
 * <li>Uncharged it is a brawler: its lightning (Thunder Orbs) needs 40 charge, its four ultras a full charge or rage, and spends 20.</li>
 * <li><b>Supercharged</b> (100, for 40 s): its back crackles, every blow it lands calls a bolt where it lands, it zaps whoever crowds its flanks
 * (a spark warning first), it moves faster and comes again sooner, and its lightning costs nothing.</li>
 * <li>But its armored <b>back</b> opens while charged: hits there land as on a weak point and fill its stance twice over, and enough of them
 * <b>discharge</b> it: a burst of sparks, the charge gone, and it crashes down (a knockdown).</li>
 * <li>It reads its quarry: behind it, the tail; under it, the smash; far off and charged, the leap or the dash.</li>
 * </ul>
 */
public final class ZinogreTheme implements Hunt.Theme {
    private static final UUID FAST = UUID.fromString("0c9f8a52-3c4b-4b8e-9f0d-5d1c2a7b9e11");
    private static final int SUPER = 800, WARN = 12;
    private static final String CHARGE_CLIP = "charge";   // its own charge-up (animation.zinogre.charge: tools/zinogre_anims.py)

    private final String pre;

    public ZinogreTheme(String pre) {
        this.pre = pre;
    }

    @Override
    public void tick(ServerLevel level, Mob mob, Hunt.State s) {
        int now = mob.tickCount;
        // the charge-up: sparks stream into its back; at the end, the charge
        if (s.act == Hunt.Act.THEME) {
            Vec3 back = back(mob);
            if (now % 2 == 0) {
                for (int i = 0; i < 3; i++) {
                    double a = mob.getRandom().nextDouble() * Math.PI * 2, r = 4 + mob.getRandom().nextDouble() * 4;
                    Vec3 from = back.add(Math.cos(a) * r, 1 + mob.getRandom().nextDouble() * 3, Math.sin(a) * r);
                    Vec3 v = back.subtract(from).scale(0.12);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, from.x, from.y, from.z, 0, v.x, v.y, v.z, 1.0);
                }
            }
            if (now % 10 == 0) level.playSound(null, mob.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 1.6F, 1.8F);
            if (now >= s.actEnd - 1) {
                s.meter = Math.min(100, s.meter + (mob.getHealth() < mob.getMaxHealth() * 0.4F ? 70 : 50));
                if (s.meter >= 100 && !s.themeOn) supercharge(level, mob, s);
                else level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.8F, 1.6F);
            }
            return;
        }
        if (!s.themeOn) {
            speed(mob, false);
            return;
        }
        // supercharged: the back crackles, the flanks are dangerous, the charge runs down
        Vec3 back = back(mob);
        if (now % 2 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, back.x, back.y, back.z, 4, mob.getBbWidth() * 0.35, 0.5, mob.getBbWidth() * 0.35, 0.05);
        if (now % 5 == 0) Cfx.spawn(level, Cfx.Kind.BOLT, back.add(0, 0.6, 0), 0x9FE8FF, 2.2F, mob.getRandom().nextFloat() * 360F);
        if (now % 3 == 0) {   // GROID 0.256: the aura crackles over its whole body (head, paws, tail club), arcs jumping off it
            String[] at = {"head", "front_left_leg", "front_right_leg", "tail_tip", "hind_left_leg", "hind_right_leg", "tail"};
            Vec3 z = com.groid.cinematics.added.beast.BeastKit.zone(mob, at[mob.getRandom().nextInt(at.length)]);
            if (z != null) {
                Cfx.spawn(level, Cfx.Kind.BOLT, z, 0x9FE8FF, 1.6F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 360F);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, z.x, z.y, z.z, 6, 0.6, 0.6, 0.6, 0.15);
            }
        }
        boolean fighting = s.act == Hunt.Act.FIGHT;
        if (fighting && now % 40 == 40 - WARN) aura(level, mob, false);   // the warning: sparks round its feet
        if (fighting && now % 40 == 0) aura(level, mob, true);
        speed(mob, true);
        if (now - s.themeT > SUPER) {
            s.themeOn = false;
            s.meter = 30;
            s.stance *= 0.5F;
            level.playSound(null, mob.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 1.4F);
            dirty(mob);
        }
    }

    @Override
    public boolean choose(ServerLevel level, Mob mob, Hunt.State s, LivingEntity t) {
        double d = Math.sqrt(mob.distanceToSqr(t));
        boolean hurt = mob.getHealth() < mob.getMaxHealth() * 0.6F;
        boolean quiet = mob.tickCount - s.lastHit > 80;
        // charge up: its quarry keeps away, or it has been left alone a while, or it is hurt (never twice in a row quickly, never while charged)
        if (!s.themeOn && mob.tickCount > s.reactReady + 40 && mob.tickCount - s.themeT > 260 && (d > 10 || quiet || hurt && mob.getRandom().nextInt(3) == 0)
                && mob.getRandom().nextInt(d > 10 ? 2 : 4) == 0) {
            s.themeT = mob.tickCount;
            s.meter = Math.max(0, s.meter);
            Hunt.act(level, mob, s, Hunt.Act.THEME, CHARGE_CLIP);   // its own howl, at its tempo
            level.playSound(null, mob.blockPosition(), SoundEvents.WOLF_HOWL, SoundSource.HOSTILE, 2.5F, 0.55F);
            return true;
        }
        // read the quarry: the move that answers where it stands (the kit's own pick otherwise)
        if (BeastKit.active(mob)) return false;
        Vec3 f = BeastBody.forward(mob), to = t.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
        double dot = f.dot(to);
        if (BeastBody.under(mob, t) && mob.getRandom().nextInt(2) == 0) return BeastKit.start(mob, mob.getRandom().nextBoolean() ? "Back Press" : "Ground Smash");
        if (dot < -0.4 && d < 9 && mob.getRandom().nextInt(2) == 0) return BeastKit.start(mob, mob.getRandom().nextBoolean() ? "Tail Hammer" : "Tail Spin");
        if (s.themeOn && d > 9 && d < 20 && mob.getRandom().nextInt(3) == 0) return BeastKit.start(mob, mob.getRandom().nextBoolean() ? "Static Leap" : "Shoulder Charge");
        return false;
    }

    @Override
    public boolean allows(Mob mob, Hunt.State s, BeastKit.Def def) {
        if (def.id().equals("Thunderbomb")) return s.themeOn;   // its finisher: only supercharged (MH)
        if (ULTRAS.contains(def.id())) return s.themeOn || BeastParts.enraged(mob);   // GROID 0.256: its signature, only charged or in rage
        if (lightning(def)) return s.themeOn || s.meter >= 40 || BeastParts.enraged(mob);
        return true;
    }

    @Override
    public void impact(ServerLevel level, Mob mob, Hunt.State s, BeastKit.Def def, Vec3 spot) {
        if (!s.themeOn) {
            if (lightning(def)) s.meter = Math.max(0, s.meter - 20);
            else s.meter = Math.min(99, s.meter + 4);
            dirty(mob);
            return;
        }
        // supercharged: a bolt where the blow lands
        Vec3 at = spot == null || spot.equals(Vec3.ZERO) ? mob.position().add(BeastBody.forward(mob).scale(4)) : spot;
        bolt(level, mob, at, 2.6);
    }

    @Override
    public float taken(Mob mob, Hunt.State s, BeastParts.Spec part, BeastParts.Zone zone) {
        if (s.themeOn && part.name().equals("back")) return 1.5F / Math.max(0.3F, zone.mult);   // its back open: a weak point
        if (s.act == Hunt.Act.THEME && part.name().equals("head")) return 1.25F;
        return 1F;
    }

    @Override
    public float stance(Mob mob, Hunt.State s, BeastParts.Spec part) {
        if (s.themeOn && part.name().equals("back")) return 2F;
        if (s.act == Hunt.Act.THEME && part.name().equals("head")) return 2F;
        return 1F;
    }

    @Override
    public void hit(ServerLevel level, Mob mob, Hunt.State s, BeastParts.Spec part, BeastParts.Zone zone, float dealt, DamageSource src) {
        if (part == null) return;
        // a hard blow to the head while it charges: the charge-up breaks, it reels
        if (s.act == Hunt.Act.THEME && part.name().equals("head") && dealt >= mob.getMaxHealth() * 0.025F) {
            s.meter = Math.max(0, s.meter - 30);
            Hunt.act(level, mob, s, Hunt.Act.STAGGER, "g_stagger");
            burst(level, mob, 30);
            return;
        }
        // its open back, struck enough while supercharged: discharged
        if (s.themeOn && part.name().equals("back")) {
            s.healed += dealt;   // (reused as damage to the back this charge)
            if (s.healed >= mob.getMaxHealth() * 0.06F) {
                s.healed = 0;
                s.themeOn = false;
                s.meter = 0;
                burst(level, mob, 80);
                level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 3.0F, 0.6F);
                BeastKit.cancel(mob);
                Hunt.act(level, mob, s, Hunt.Act.DOWN, "g_knockdown");
                s.actEnd = mob.tickCount + Hunt.ticks(mob, "g_knockdown") + 80;
                dirty(mob);
            }
        }
    }

    @Override
    public int flags(Mob mob, Hunt.State s) {
        return (s.themeOn ? 1 : 0) | (s.act == Hunt.Act.THEME ? 2 : 0);
    }

    // ----------------------------------------------------------------------------------------------------------------------------------------------

    private static final java.util.Set<String> ULTRAS = java.util.Set.of("Thunderfall Somersault", "Triple Thunder Slam", "Thunder Storm", "Lightning Zigzag", "Thunderbomb");

    private static boolean lightning(BeastKit.Def d) {
        return d.id().equals("Thunder Orbs") || d.id().equals("Soul Orbs") || d.id().equals("Rising Claw");
    }

    private void supercharge(ServerLevel level, Mob mob, Hunt.State s) {
        s.themeOn = true;
        s.themeT = mob.tickCount;
        s.healed = 0;
        burst(level, mob, 60);
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2 + mob.getRandom().nextDouble();
            bolt(level, mob, mob.position().add(Math.cos(a) * 6, 0, Math.sin(a) * 6), 0);
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 3.0F, 0.9F);
        BeastKit.shake(level, mob.position(), 0.7F);
        dirty(mob);
    }

    /** The flanks: a ring of warning sparks, then a zap for anyone still inside. */
    private static void aura(ServerLevel level, Mob mob, boolean zap) {
        BeastBody.Profile p = BeastBody.of(mob);
        double r = (p == null ? 3 : p.radius()) + 3.0;
        Vec3 c = mob.position();
        if (!zap) {
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2 / 24;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x + Math.cos(a) * r, c.y + 0.2, c.z + Math.sin(a) * r, 1, 0, 0.1, 0, 0);
            }
            level.playSound(null, mob.blockPosition(), SoundEvents.BEEHIVE_WORK, SoundSource.HOSTILE, 1.4F, 1.9F);
            return;
        }
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, 3, r), e -> e != mob && e.isAlive())) {
            if (v instanceof Player pl && (pl.isCreative() || pl.isSpectator())) continue;
            if (v.distanceToSqr(c.x, v.getY(), c.z) > r * r) continue;
            BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.STRIKE);
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
            Cfx.spawn(level, Cfx.Kind.BOLT, v.position().add(0, v.getBbHeight() * 0.5, 0), 0x9FE8FF, 1.6F, 0);
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.5F);
    }

    /** A bolt at {@code at} (a look only: the beast is immune), hurting anyone within {@code r} of it. */
    public static void bolt(ServerLevel level, Mob mob, Vec3 at, double r) {
        BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(at));
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(level);
        if (b != null) {
            b.moveTo(at.x, Math.min(at.y + 1, ground.getY()), at.z);
            b.setVisualOnly(true);
            level.addFreshEntity(b);
        }
        if (r <= 0) return;
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, 4, r), e -> e != mob && e.isAlive())) {
            if (v instanceof Player pl && (pl.isCreative() || pl.isSpectator())) continue;
            BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.STRIKE);
        }
    }

    private static void burst(ServerLevel level, Mob mob, int n) {
        Vec3 c = back(mob);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, n, 1.5, 1.0, 1.5, 0.6);
        Cfx.spawn(level, Cfx.Kind.RING, mob.position().add(0, 0.3, 0), 0x9FE8FF, mob.getBbWidth() * 2F, 0);
    }

    private static Vec3 back(Mob mob) {
        BeastParts bp = BeastParts.get(mob);
        Vec3 b = bp == null ? null : bp.at("back");
        return b != null ? b : mob.position().add(0, mob.getBbHeight() * 0.8, 0);
    }

    private static final UUID FAST_ID = FAST;

    private static void speed(Mob mob, boolean on) {
        AttributeInstance a = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        boolean has = a.getModifier(FAST_ID) != null;
        if (on && !has) a.addTransientModifier(new AttributeModifier(FAST_ID, "groid zinogre supercharged", 0.15, AttributeModifier.Operation.MULTIPLY_TOTAL));
        else if (!on && has) a.removeModifier(FAST_ID);
    }

    private static void dirty(Mob mob) {
        Hunt.markDirty(mob);
    }
}
