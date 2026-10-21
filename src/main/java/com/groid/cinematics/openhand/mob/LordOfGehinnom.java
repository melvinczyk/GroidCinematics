package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.calling.Calling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Lord of Gehinnom.</b> The Gehinnom Guard's master, called by a rite near its full strength (7-9): RealmRPG's Demon Lord blackened, crimson and gold, Azazel's
 * wings on his back and the Guard's ring for a halo (tools/gen_ladder_bodies.py). Heavy, and still quick: Paimon's way of fighting at his own scale. His plain blow
 * throws. His workings, every one shown first:
 * <ul>
 * <li><b>The Brand</b>: rings open where you are going, one after another, and each becomes a column of Gehinnom's fire that holds whoever it catches.</li>
 * <li><b>The Fall</b>: he leaps; a ring follows you, stops, and he comes down in it.</li>
 * <li><b>The Muster</b>: rifts; a Gehinnom Guard (the Cult of Azazel's own) and the cult's soldiers climb out.</li>
 * <li><b>The Backhand</b>: a wide fan before him; whoever is in it is thrown far.</li>
 * <li><b>The Charge</b>: a gold line through you; he runs it, trampling. Twice, three times awake.</li>
 * <li><b>The Splitter</b>: he slams the ground; three lines of fire walk out from him toward you.</li>
 * <li><b>The Stomp</b>: a ring about his feet; the ground jumps.</li>
 * <li><b>Crown Breaker</b>: whoever hangs over him is met in the air and struck down.</li>
 * </ul>
 * At half his life <b>Gehinnom Opens</b>: he roars, untouchable, fire comes up about him; after it, quicker, and four more:
 * <ul>
 * <li><b>Kneel</b>: a wide ring closes about him while he roars. <b>Crouch and you are only slowed; stand and you are struck down.</b></li>
 * <li><b>The Grasp</b>: everyone near is dragged to him, then a ring bursts from his feet. Run out before it breaks.</li>
 * <li><b>Starfall</b>: he leaps out of sight; three times a column marks where you stand and fire falls on it; he comes down with the third.</li>
 * <li><b>Chains of Gehinnom</b>: gold chains to everyone near for four seconds; whoever pulls past the slack is dragged back.</li>
 * </ul>
 */
public final class LordOfGehinnom extends LadderBoss {
    private final Working opens;

    public LordOfGehinnom(EntityType<? extends Monster> type, Level level) {
        super(type, level, "lord_of_gehinnom", "rise", 40, "death", 48);
        add(new Brand());
        add(new Fall());
        add(new Muster());
        add(new Backhand());
        add(new Charge());
        add(new Splitter());
        add(new Stomp());
        add(snatch("crown", "grab"));
        add(new Kneel());
        add(new Grasp());
        add(new Starfall());
        add(new Chains());
        opens = new Opens();
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(4400, 22, 32, 0.31).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack", "cast", "slam", "sweep", "charge", "roar", "leap", "grab", "stomp"};
    }

    @Override
    protected Working awakening() {
        return opens;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            act("attack");
            Vec3 out = target.position().subtract(position()).multiply(1, 0, 1).normalize();
            target.push(out.x * 1.4, 0.5, out.z * 1.4);
            target.hurtMarked = true;
            sound(SoundEvents.ANVIL_LAND, 0.6F, 0.5F);
        }
        return hit;
    }

    /** A column of Gehinnom's fire at {@code c}: struck, set alight, held where they stand. */
    private void pillar(ServerLevel level, Vec3 c, double r, double mult) {
        HandFx.column(level, c, r * 0.8, 6);
        for (Player p : strike(c, r, mult, 0.35, 5)) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 5));
    }

    /** Rings open where you are going, one after another (four ticks apart); each becomes a column ten ticks after it opens. */
    private final class Brand extends Working {
        final List<Vec3> marks = new ArrayList<>();

        Brand() {
            super("brand", 80, false);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            marks.clear();
            act("cast");
            sound(SoundEvents.EVOKER_PREPARE_SUMMON, 2F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int count = awakened ? 9 : 6, warn = w(12);
            if (i % 4 == 0 && marks.size() < count) {
                marks.add(lead(t, 8 + marks.size() * 2));
                for (Player p : players(28)) if (p != t && marks.size() == 1) marks.add(new Vec3(p.getX(), p.getY(), p.getZ()));
            }
            for (int k = 0; k < marks.size(); k++) {
                int born = Math.min(k, count - 1) * 4, age = i - born;
                Vec3 c = marks.get(k).add(0, 0.12, 0);
                if (age >= 0 && age < warn) {
                    HandFx.ring(level, c, 2.6, 22, HandFx.CRIMSON);
                    HandFx.fill(level, c, 2.6, 3, HandFx.DEEP);
                }
                if (age == warn) {
                    pillar(level, marks.get(k), 2.6, 1.2);
                    sound(SoundEvents.BLAZE_SHOOT, 1.4F, 0.5F);
                }
            }
            return i >= (count - 1) * 4 + warn + 6;
        }
    }

    /** He leaps; a ring follows you, stops, and he comes down in it. */
    private final class Fall extends Working {
        Vec3 ring = Vec3.ZERO;

        Fall() {
            super("fall", 100, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d > 4 && d < 26;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("leap");
            sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.5F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int up = 10, follow = up + w(14), lock = follow + 6;
            if (i == up) {
                HandFx.column(level, position(), 2, 5);
                sound(SoundEvents.RAVAGER_STEP, 2F, 0.4F);
                setNoGravity(true);
                setInvisible(true);
                teleportTo(getX(), getY() + 14, getZ());
            }
            if (i >= up && i < follow) ring = lead(t, 3);
            if (i >= up && i < lock) {
                HandFx.ring(level, ring.add(0, 0.15, 0), 5, 40, i < follow ? HandFx.GOLD : HandFx.CRIMSON);
                if (i >= follow) HandFx.fill(level, ring.add(0, 0.15, 0), 5, 6, HandFx.DEEP);
            }
            if (i == lock) {
                setNoGravity(false);
                setInvisible(false);
                teleportTo(ring.x, ring.y, ring.z);
                act("slam");
                HandFx.column(level, ring, 3.5, 4);
                HandFx.ring(level, ring.add(0, 0.3, 0), 5.5, 56, HandFx.CRIMSON);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, ring.x, ring.y + 0.5, ring.z, 1, 0, 0, 0, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 2.4F, 0.5F);
                HandFx.bell(level, blockPosition(), 2F, 0.4F);
                strike(ring, 5.5, 1.6, 0.9, 4);
            }
            return i >= lock + 10;
        }

        @Override
        protected void end() {
            setNoGravity(false);
            setInvisible(false);
        }
    }

    /** Rifts about the players; a Gehinnom Guard climbs out of the first and the cult's soldiers out of the rest. */
    private final class Muster extends Working {
        final List<Vec3> marks = new ArrayList<>();

        Muster() {
            super("muster", 300, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return Calling.guardRoom(LordOfGehinnom.this);
        }

        @Override
        protected int weight() {
            return 6;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            marks.clear();
            act("cast");
            List<Player> ps = players(32);
            int n = Math.max(2, Math.min(3, ps.size() + 1));
            for (int k = 0; k < n; k++) {
                double a = random.nextDouble() * Math.PI * 2, r = 5 + random.nextDouble() * 4;
                marks.add((ps.isEmpty() ? position() : ps.get(k % ps.size()).position()).add(Math.cos(a) * r, 0, Math.sin(a) * r));
            }
            sound(SoundEvents.EVOKER_PREPARE_SUMMON, 2F, 0.3F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(28);
            for (Vec3 c : marks) {
                HandFx.ring(level, c.add(0, 0.15, 0), 2.3, 24, HandFx.CRIMSON);
                HandFx.ring(level, c.add(0, 0.15, 0), 1.2, 12, HandFx.GOLD);
            }
            if (i == warn) for (int k = 0; k < marks.size(); k++) {
                BlockPos p = BlockPos.containing(marks.get(k));
                HandFx.column(level, marks.get(k), 1.6, 4);
                Calling.summon(LordOfGehinnom.this, k == 0 ? Calling.GEHINNOM_GUARD : "occultore", p, 1.5);
                level.playSound(null, p, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.5F, 0.6F);
            }
            return i >= warn + 6;
        }
    }

    /** A wide fan before him; whoever is in it is thrown far. */
    private final class Backhand extends Working {
        Vec3 aim = Vec3.ZERO;

        Backhand() {
            super("backhand", 40, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < 7;
        }

        @Override
        protected int weight() {
            return 16;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            aim = toward(t.position());
            face(aim);
            act("sweep");
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.4F, 0.5F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(8);
            if (i < warn) HandFx.fan(level, position().add(0, 0.15, 0), aim, 6.5, Math.toRadians(100), HandFx.GOLD);
            if (i == warn) {
                HandFx.fan(level, position().add(0, 1, 0), aim, 6.5, Math.toRadians(100), HandFx.CRIMSON);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2F, 0.4F);
                for (Player p : fanHit(position(), aim, 6.5, Math.toRadians(100), 1.2)) knock(p, p.position().subtract(position()), 2.0, 0.6);
            }
            return i >= warn + 8;
        }
    }

    /** A gold line through you; he runs it in six ticks, trampling. Twice, three times awake. */
    private final class Charge extends Working {
        Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        Charge() {
            super("charge", 90, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d > 5 && d < 24;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.6F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(12), run = 6, step = warn + run + 6, k = i % step, n = i / step;
            if (n >= (awakened ? 3 : 2)) return true;
            if (k == 0) {
                from = position();
                Vec3 aim = toward(lead(t, 5));
                to = from.add(aim.scale(Math.min(20, from.distanceTo(t.position()) + 4)));
                face(aim);
            }
            if (k < warn) {
                HandFx.line(level, from.add(0, 0.15, 0), to.add(0, 0.15, 0), HandFx.GOLD);
                HandFx.line(level, from.add(0, 0.15, 0).add(aim(1.2)), to.add(0, 0.15, 0).add(aim(1.2)), HandFx.DEEP);
                HandFx.line(level, from.add(0, 0.15, 0).subtract(aim(1.2)), to.add(0, 0.15, 0).subtract(aim(1.2)), HandFx.DEEP);
            }
            if (k == warn) act("charge");
            if (k >= warn && k < warn + run) {
                Vec3 a = from.add(to.subtract(from).scale((k - warn) / (double) run)), b = from.add(to.subtract(from).scale((k - warn + 1) / (double) run));
                if (!level.noCollision(LordOfGehinnom.this, getBoundingBox().move(b.subtract(position())))) return n + 1 >= (awakened ? 3 : 2);
                teleportTo(b.x, b.y, b.z);
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, b.x, b.y + 0.2, b.z, 3, 0.6, 0.1, 0.6, 0.01);
                if (k % 2 == 0) sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.5F);
                for (Player p : lineHit(a, b, 1.6, 1.3)) knock(p, p.position().subtract(b).add(to.subtract(from).normalize()), 1.6, 0.6);
            }
            return false;
        }

        /** Sideways from the line, {@code r} blocks. */
        private Vec3 aim(double r) {
            Vec3 d = to.subtract(from).multiply(1, 0, 1);
            if (d.lengthSqr() < 1e-4) return Vec3.ZERO;
            d = d.normalize();
            return new Vec3(-d.z, 0, d.x).scale(r);
        }
    }

    /** He slams the ground; three lines of fire walk out from him toward you, a block a tick. */
    private final class Splitter extends Working {
        final Vec3[] dirs = new Vec3[3];
        Vec3 origin = Vec3.ZERO;

        Splitter() {
            super("splitter", 100, false);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            origin = position();
            Vec3 aim = toward(t.position());
            face(aim);
            for (int k = 0; k < 3; k++) dirs[k] = aim.yRot((float) Math.toRadians((k - 1) * 24));
            act("slam");
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.6F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(12), reach = 16;
            if (i < warn) for (Vec3 d : dirs) HandFx.line(level, origin.add(0, 0.12, 0), origin.add(d.scale(reach)).add(0, 0.12, 0), HandFx.DEEP);
            if (i == warn) {
                sound(SoundEvents.GENERIC_EXPLODE, 2F, 0.6F);
                HandFx.bell(level, blockPosition(), 1.6F, 0.5F);
            }
            int step = i - warn;
            if (step >= 1 && step <= reach) {
                for (Vec3 d : dirs) {
                    Vec3 c = origin.add(d.scale(step));
                    HandFx.column(level, c, 0.9, 3);
                    for (Player p : strike(c, 1.3, 1.0, 0.6, 4)) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3));
                }
                if (step % 3 == 0) sound(SoundEvents.BLAZE_SHOOT, 1.2F, 0.6F);
            }
            return step >= reach + 4;
        }
    }

    /** A ring about his feet; the ground jumps. */
    private final class Stomp extends Working {
        Stomp() {
            super("stomp", 50, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < 5.5;
        }

        @Override
        protected int weight() {
            return 14;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("stomp");
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(7);
            if (i < warn) HandFx.ring(level, position().add(0, 0.12, 0), 4.5, 36, HandFx.GOLD);
            if (i == warn) {
                HandFx.ring(level, position().add(0, 0.4, 0), 4.5, 48, HandFx.CRIMSON);
                level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 2, 1.5, 0.1, 1.5, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.8F);
                for (Player p : strike(position(), 4.5, 1.0, 0, 0)) knock(p, p.position().subtract(position()), 0.5, 1.0);
            }
            return i >= warn + 6;
        }
    }

    /** A wide ring closes about him while he roars: crouch and you are only slowed; stand and you are struck down. */
    private final class Kneel extends Working {
        static final double R = 11;

        Kneel() {
            super("kneel", 240, true);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < R;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("roar");
            sound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.4F);
            HandFx.bell(level, blockPosition(), 4F, 0.35F);
            for (Player p : players(R + 4)) p.displayClientMessage(Component.translatable("groidcinematics.ladder.kneel"), true);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(30);
            Vec3 c = position().add(0, 0.12, 0);
            if (i < warn) {
                HandFx.ring(level, c, R, 70, HandFx.GOLD);
                HandFx.ring(level, c, R * (1 - i / (double) warn), 50, HandFx.CRIMSON);
            }
            if (i == warn) {
                act("slam");
                HandFx.fill(level, c.add(0, 0.3, 0), R, 60, HandFx.CRIMSON);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 2.6F, 0.4F);
                for (Player p : playersNear(position(), R)) {
                    if (p.isCrouching()) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                        continue;
                    }
                    p.hurt(working(), dmg(2.2));
                    knock(p, p.position().subtract(position()), 0.4, 1.1);
                }
            }
            return i >= warn + 12;
        }
    }

    /** Everyone near is dragged to him; then a ring bursts from his feet. Run out of it before it breaks. */
    private final class Grasp extends Working {
        static final double REACH = 20, RING = 5.5;

        Grasp() {
            super("grasp", 170, true);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("grab");
            sound(SoundEvents.CHAIN_PLACE, 2F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int pull = 16, burst = pull + w(12);
            Vec3 c = position();
            if (i < pull) for (Player p : players(REACH)) {
                HandFx.line(level, c.add(0, getBbHeight() * 0.5, 0), p.position().add(0, 1, 0), HandFx.GOLD);
                Vec3 in = c.subtract(p.position()).multiply(1, 0, 1);
                if (in.length() > 2) p.setDeltaMovement(p.getDeltaMovement().add(in.normalize().scale(0.16)));
                p.hurtMarked = true;
            }
            if (i == pull) act("roar");
            if (i >= pull && i < burst) {
                HandFx.ring(level, c.add(0, 0.12, 0), RING, 44, HandFx.CRIMSON);
                HandFx.fill(level, c.add(0, 0.12, 0), RING, 8, HandFx.DEEP);
            }
            if (i == burst) {
                act("slam");
                HandFx.column(level, c, RING * 0.7, 5);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 2.4F, 0.5F);
                for (Player p : strike(c, RING, 1.8, 0, 5)) knock(p, p.position().subtract(c), 1.8, 0.6);
            }
            return i >= burst + 10;
        }
    }

    /** He leaps out of sight; three times a column marks where you stand and fire falls on it; he comes down with the third. */
    private final class Starfall extends Working {
        Vec3 mark = Vec3.ZERO;

        Starfall() {
            super("starfall", 200, true);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("leap");
            sound(SoundEvents.RAVAGER_ROAR, 1.8F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int up = 10, warn = w(12), step = warn + 4;
            if (i == up) {
                HandFx.column(level, position(), 2, 5);
                setNoGravity(true);
                setInvisible(true);
                teleportTo(getX(), getY() + 16, getZ());
            }
            if (i < up) return false;
            int k = (i - up) % step, n = (i - up) / step;
            if (n >= 3) return i >= up + 3 * step + 8;
            if (k == 0) {
                mark = lead(t, warn * 0.5);
                sound(SoundEvents.BEACON_POWER_SELECT, 1.4F, 0.6F + n * 0.1F);
            }
            if (k < warn) {
                HandFx.ring(level, mark.add(0, 0.12, 0), n == 2 ? 4 : 2.6, 30, HandFx.GOLD);
                HandFx.line(level, mark.add(0, 14, 0), mark.add(0, 0.5, 0), HandFx.CRIMSON);
            }
            if (k == warn) {
                if (n < 2) {
                    pillar(level, mark, 2.6, 1.3);
                    sound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.7F);
                } else {
                    setNoGravity(false);
                    setInvisible(false);
                    teleportTo(mark.x, mark.y, mark.z);
                    act("slam");
                    HandFx.column(level, mark, 3.5, 6);
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, mark.x, mark.y + 0.5, mark.z, 1, 0, 0, 0, 0);
                    sound(SoundEvents.GENERIC_EXPLODE, 2.4F, 0.5F);
                    strike(mark, 4, 1.8, 1.0, 5);
                }
            }
            return false;
        }

        @Override
        protected void end() {
            setNoGravity(false);
            setInvisible(false);
        }
    }

    /** Four seconds of chains to every player within reach; whoever pulls past the slack is dragged back, and every second the chains bite. */
    private final class Chains extends Working {
        static final double REACH = 28, SLACK = 9;

        Chains() {
            super("chains", 220, true);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d > 6;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("roar");
            sound(SoundEvents.CHAIN_PLACE, 2F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            Vec3 c = position().add(0, getBbHeight() * 0.55, 0);
            for (Player p : players(REACH)) {
                HandFx.line(level, c, p.position().add(0, 1, 0), HandFx.GOLD);
                Vec3 in = position().subtract(p.position()).multiply(1, 0, 1);
                if (in.length() > SLACK) {
                    p.setDeltaMovement(p.getDeltaMovement().add(in.normalize().scale(0.15)));
                    p.hurtMarked = true;
                }
                if (i % 20 == 0) {
                    p.hurt(working(), dmg(0.35));
                    level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.2F, 0.5F);
                }
            }
            if (i == 80) sound(SoundEvents.CHAIN_BREAK, 2F, 0.4F);
            return i >= 80;
        }
    }

    /** Gehinnom Opens: he roars, untouchable; fire comes up in a ring about him and throws everyone near off. */
    private final class Opens extends Working {
        Opens() {
            super("opens", 0, true);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("roar");
            sound(SoundEvents.RAVAGER_ROAR, 2.6F, 0.35F);
            HandFx.bell(level, blockPosition(), 5F, 0.3F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            Vec3 c = position();
            if (i < 22) HandFx.ring(level, c.add(0, 0.12, 0), 1 + i * 0.4, 36, HandFx.CRIMSON);
            if (i == 22) {
                act("slam");
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4;
                    HandFx.column(level, c.add(Math.cos(a) * 6, 0, Math.sin(a) * 6), 1.2, 6);
                }
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 2.6F, 0.4F);
                for (Player p : strike(c, 9, 1.3, 0, 5)) knock(p, p.position().subtract(c), 1.8, 0.8);
            }
            return i >= 34;
        }
    }
}
