package com.groid.cinematics.azazel;

import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.StatueBossunitEntity;
import com.benji.netherman.entity.StatueEntity;
import com.groid.cinematics.CineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Divine Chariot's fight, harder (the mod's own fight is a Chariot that prays while his statues are killed). Azazel taught the
 * world to condense power and he fights with it, so he now strikes himself, one move at a time, always shown on the floor first:
 * <ul>
 * <li><b>Gilded Judgment</b>: a gold ring closes under each of you; the pillar that follows takes whoever has not moved. Two rings each
 *     from the Mask Cracks, three once it Falls.</li>
 * <li><b>Wing Wake</b>: his wings come down and a ring of gold runs out across the floor (jump it).</li>
 * <li><b>Condense</b> (the Mask Cracked): the power in the hall is drawn into him, pulling at you, and let go in a blast. Be out of it.</li>
 * </ul>
 * One move at a time with a rest between that shortens as he weakens. More health, a cap on any one blow (burst cannot melt him), a ward
 * while any of his statues stand, and harder statues. Everything is {@link CineConfig#AZAZEL_HARD}.
 */
public final class AzazelFight {
    private static final UUID HEALTH_ID = UUID.fromString("5f0b6a52-91f0-4a53-8f0a-6e2d4f1e3a01");
    private static final UUID STATUE_HP = UUID.fromString("5f0b6a52-91f0-4a53-8f0a-6e2d4f1e3a02");
    private static final UUID STATUE_DMG = UUID.fromString("5f0b6a52-91f0-4a53-8f0a-6e2d4f1e3a03");
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1F, 0.78F, 0.2F), 1.5F);
    private static final DustParticleOptions BRIGHT = new DustParticleOptions(new Vector3f(1F, 0.95F, 0.6F), 1.1F);
    /** What one blow of his takes before the config and the phase. */
    private static final float BASE = 11F;
    private static final int[] REST = {140, 110, 80};
    private static final double RANGE = 48;

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next;
        long busyUntil;
        int move;
        boolean wardUp;
        long wardCheck;
    }

    private static final Map<AzazelEntity, State> STATES = new WeakHashMap<>();

    private AzazelFight() {}

    private static boolean on() {
        return CineConfig.on(CineConfig.AZAZEL_HARD);
    }

    // ------------------------------------------------------------------ the body: more of it, harder to burst

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel) || !on()) return;
        if (event.getEntity() instanceof AzazelEntity a) {
            STATES.computeIfAbsent(a, k -> new State());
            AttributeInstance hp = a.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null && hp.getModifier(HEALTH_ID) == null) {
                double mult = CineConfig.AZAZEL_HEALTH.get();
                float share = a.getHealth() / a.getMaxHealth();
                hp.addPermanentModifier(new AttributeModifier(HEALTH_ID, "groid azazel health", mult - 1, AttributeModifier.Operation.MULTIPLY_BASE));
                a.setHealth(a.getMaxHealth() * share);
            }
        } else if (event.getEntity() instanceof StatueEntity || event.getEntity() instanceof StatueBossunitEntity) {
            LivingEntity s = (LivingEntity) event.getEntity();
            buff(s, Attributes.MAX_HEALTH, STATUE_HP, 1.0, true);
            buff(s, Attributes.ATTACK_DAMAGE, STATUE_DMG, 0.5 * CineConfig.AZAZEL_DAMAGE.get(), false);
        }
    }

    private static void buff(LivingEntity e, Attribute attr, UUID id, double extra, boolean heal) {
        AttributeInstance i = e.getAttribute(attr);
        if (i == null || i.getModifier(id) != null) return;
        i.addPermanentModifier(new AttributeModifier(id, "groid azazel statue", extra, AttributeModifier.Operation.MULTIPLY_BASE));
        if (heal) e.setHealth(e.getMaxHealth());
    }

    /** One blow takes only so much of him, and half of that while any of his statues stand. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof AzazelEntity a) || !(a.level() instanceof ServerLevel level) || !on()) return;
        if (a.getPersistentData().contains(AzazelDirector.HELD)) return;
        float cap = (float) (a.getMaxHealth() * CineConfig.AZAZEL_HIT_CAP.get());
        float dmg = Math.min(event.getAmount(), cap);
        State s = STATES.computeIfAbsent(a, k -> new State());
        if (s.wardUp) dmg *= CineConfig.AZAZEL_WARD.get().floatValue();
        event.setAmount(dmg);
        if (s.wardUp && level.getGameTime() % 4 == 0) {
            level.sendParticles(BRIGHT, a.getX(), a.getY() + 2, a.getZ(), 6, 1.2, 1.4, 1.2, 0);
        }
    }

    // ------------------------------------------------------------------ the fight

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STATES.isEmpty() || !on()) return;
        for (var e : new ArrayList<>(STATES.entrySet())) {
            AzazelEntity a = e.getKey();
            State s = e.getValue();
            if (a.isRemoved() || !a.isAlive() || !(a.level() instanceof ServerLevel level)) {
                STATES.remove(a);
                continue;
            }
            long now = level.getGameTime();
            for (int i = 0; i < s.tasks.size(); ) {
                Task t = s.tasks.get(i);
                if (now >= t.at) {
                    s.tasks.remove(i);
                    t.run.run();
                } else i++;
            }
            if (now >= s.wardCheck) {
                s.wardCheck = now + 10;
                AABB box = a.getBoundingBox().inflate(RANGE, 24, RANGE);
                s.wardUp = !level.getEntitiesOfClass(StatueEntity.class, box, LivingEntity::isAlive).isEmpty()
                        || !level.getEntitiesOfClass(StatueBossunitEntity.class, box, LivingEntity::isAlive).isEmpty();
            }
            if (!fighting(a)) {
                s.next = Math.max(s.next, now + 60);
                continue;
            }
            if (now < s.next || now < s.busyUntil) continue;
            List<Player> ps = foes(level, a);
            if (ps.isEmpty()) continue;
            int phase = Math.min(2, a.getEntityData().get(AzazelEntity.PHASE_STATE));
            int len = pick(level, a, s, ps, phase);
            s.busyUntil = now + len;
            s.next = now + len + REST[phase] + level.random.nextInt(40);
        }
    }

    /** Aggro, not in a scene, not in the mod's death / mercy / spawn states. */
    private static boolean fighting(AzazelEntity a) {
        var tag = a.getPersistentData();
        if (tag.contains(AzazelDirector.HELD) || tag.contains(AzazelDirector.WAITING) || tag.contains(AzazelDirector.DONE) || AzazelDirector.inScene(a)) return false;
        return a.getEntityData().get(AzazelEntity.IS_AGGRO) && a.getEntityData().get(AzazelEntity.ATTACK_STATE) < 9;
    }

    private static List<Player> foes(ServerLevel level, AzazelEntity a) {
        List<Player> out = new ArrayList<>();
        for (Player p : level.players()) {
            if (p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(a) < RANGE * RANGE) out.add(p);
        }
        return out;
    }

    private static float damage(int phase) {
        return (float) (BASE * (1 + 0.3 * phase) * CineConfig.AZAZEL_DAMAGE.get());
    }

    /** Chooses the next move (never the same twice running); returns how many ticks it takes. */
    private static int pick(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        int n = phase >= 1 ? 3 : 2;
        int m;
        do {
            m = level.random.nextInt(n);
        } while (m == s.move && n > 1);
        s.move = m;
        return switch (m) {
            case 0 -> judgment(level, a, s, ps, phase);
            case 1 -> wake(level, a, s, phase);
            default -> condense(level, a, s, phase);
        };
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ moves

    /** A ring closes under each of you; the pillar takes whoever has not moved. */
    private static int judgment(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int rings = 1 + phase;
        int warn = 36 - phase * 4;
        float dmg = damage(phase) * 1.1F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3F, 0.6F);
        for (Player p : ps) {
            for (int r = 0; r < rings; r++) {
                long land = now + warn + r * 22;
                // the first is under them where they stand; later ones where they were headed
                Vec3 lead = p.getDeltaMovement().multiply(1, 0, 1).scale(10);
                Vec3 at = floor(level, p.position().add(r == 0 ? Vec3.ZERO : lead.scale(r)));
                long from = land - warn;
                for (long t = 0; t < warn; t += 3) {
                    final long tt = t;
                    at(s, from + t, () -> ring(level, at, 2.6 - 1.6 * tt / warn, 14));
                }
                at(s, land, () -> pillar(level, a, at, dmg));
            }
        }
        return warn + rings * 22 + 10;
    }

    private static void pillar(ServerLevel level, AzazelEntity a, Vec3 at, float dmg) {
        level.playSound(null, BlockPos.containing(at), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.4F);
        for (int y = 0; y < 16; y++) level.sendParticles(GOLD, at.x, at.y + y * 0.5, at.z, 6, 0.5, 0.1, 0.5, 0);
        ring(level, at, 2.2, 28);
        for (LivingEntity v : near(level, a, at, 2.2, 3)) {
            hit(a, v, dmg, at, 0.5, 0.7);
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
        }
    }

    /** His wings come down; a ring of gold runs out across the floor and takes everyone standing on it. */
    private static int wake(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        int reach = 17 + phase * 2;
        float dmg = damage(phase);
        Vec3 c = floor(level, a.position());
        int warn = 34 - phase * 4;
        level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4F, 0.5F);
        for (int t = 0; t < warn; t += 4) at(s, now + t, () -> ring(level, c, reach, 48));
        Set<UUID> hit = new HashSet<>();
        at(s, now + warn, () -> level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F));
        for (int k = 0; k <= reach; k++) {
            double r = 1.5 + k * 0.9;
            if (r > reach + 1) break;
            at(s, now + warn + k, () -> {
                ring(level, c, r, 40);
                for (LivingEntity v : near(level, a, c, r + 0.8, 1.6)) {
                    if (v.position().subtract(c).horizontalDistance() < r - 0.8 || !v.onGround() || !hit.add(v.getUUID())) continue;
                    hit(a, v, dmg, c, 0.8, 0.55);
                }
            });
        }
        return warn + reach + 10;
    }

    /** The power in the hall is drawn into him, pulling at you, and let go. */
    private static int condense(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        int wind = 70 - phase * 10;
        double reach = 8 + phase;
        float dmg = damage(phase) * 1.6F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 4F, 0.5F);
        for (int t = 0; t < wind; t += 2) {
            final int tt = t;
            at(s, now + t, () -> {
                Vec3 c = a.position();
                ring(level, c, reach, 40);
                ring(level, c.add(0, 1.4, 0), reach * (1 - (double) tt / wind) + 1, 24);
                // the pull: weak at first, hard at the end; it does not hold you, it makes the run out cost
                double pull = 0.02 + 0.07 * tt / wind;
                for (LivingEntity v : near(level, a, c, reach + 7, 4)) {
                    Vec3 in = c.subtract(v.position()).multiply(1, 0, 1);
                    if (in.lengthSqr() < 4) continue;
                    v.push(in.normalize().x * pull, 0, in.normalize().z * pull);
                    v.hurtMarked = true;
                }
            });
        }
        at(s, now + wind, () -> {
            Vec3 c = a.position();
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.5F);
            for (int i = 0; i < 6; i++) ring(level, c.add(0, 0.2 + i * 0.5, 0), reach, 60);
            for (LivingEntity v : near(level, a, c, reach, 4)) hit(a, v, dmg, c, 1.4, 0.7);
        });
        return wind + 12;
    }

    // ------------------------------------------------------------------ what they share

    private static Vec3 floor(ServerLevel level, Vec3 p) {
        BlockPos b = BlockPos.containing(p);
        for (int i = 0; i < 6 && level.isEmptyBlock(b.below()); i++) b = b.below();
        return new Vec3(p.x, b.getY(), p.z);
    }

    private static void ring(ServerLevel level, Vec3 c, double r, int pts) {
        for (int i = 0; i < pts; i++) {
            double ang = Math.PI * 2 * i / pts;
            level.sendParticles(GOLD, c.x + Math.cos(ang) * r, c.y + 0.15, c.z + Math.sin(ang) * r, 1, 0, 0, 0, 0);
        }
    }

    private static List<LivingEntity> near(ServerLevel level, AzazelEntity a, Vec3 at, double r, double up) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, up, r),
                v -> v != a && v.isAlive() && !(v instanceof StatueEntity) && !(v instanceof StatueBossunitEntity)
                        && !(v instanceof Player p && (p.isCreative() || p.isSpectator())) && !a.isAlliedTo(v)
                        && !v.getType().getDescriptionId().contains("netherman") && v.position().subtract(at).horizontalDistance() <= r);
    }

    private static void hit(AzazelEntity a, LivingEntity v, float dmg, Vec3 from, double push, double lift) {
        v.invulnerableTime = 0;
        if (!v.hurt(a.damageSources().mobAttack(a), dmg)) return;
        Vec3 away = v.position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize().scale(push);
        v.push(away.x, lift, away.z);
        v.hurtMarked = true;
    }
}
