package com.groid.cinematics.compat.legendary.paladin;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.FallingSoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.SoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.SoulShieldEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * <b>The Possessed Paladin's armor</b>, the light of Orion, warden of the Collapsed Kingdom, robbed of him by Helvar's curse. Its wearer
 * calls up the curse's own soul blades (Legendary Monsters' own, as the Paladin calls them):
 * <ul>
 * <li><b>Soul Rend</b>: the sword driven into the ground; a line of soul blades tears out of the floor toward where they look, and blades
 * fall on what they look at.</li>
 * <li><b>Fractured Omen</b>: a backflip out of the fight; where they land, two rings of soul blades burst out round them, blades fall on
 * every foe near, and the curse hardens them a while.</li>
 * <li><b>Soul Bulwark</b> (third key): two rings of the curse's soul shields rise round the wearer and sweep outward through everything
 * near; while they stand the wearer is hard to hurt.</li>
 * <li><b>Soul Impale</b> (fourth key): his stab and grab: a dash at the aimed foe, the blade driven through it, the foe hoisted on it over
 * the head and slammed down into the ground, soul pillars bursting up round where it lands. In every look's colours.</li>
 * <li>Always: when the wearer falls low, the soul trapped in the armor rallies (once a minute).</li>
 * </ul>
 */
public final class PaladinPower extends ArmorPower {
    static final float BLADE = 12F;

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 160 : slot == Powers.ULTIMATE ? 480 : slot == Powers.THIRD ? 400 : 300;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        String look = Powers.look(p);
        boolean red = look.equals("orion"), gold = look.equals("holy");
        if (slot == Powers.PRIMARY) return red ? volley(level, p) : rend(level, p, gold);
        if (slot == Powers.FOURTH) return impale(level, p, red, gold);
        return slot == Powers.ULTIMATE ? omen(level, p, u, gold) : shields(level, p, red, gold);
    }

    /**
     * Soul Impale: a dash at the aimed foe (tick 4), the thrust at tick 8; what the blade went through is hoisted over the wearer's head (to tick 16)
     * and slammed down in front of them at tick 22, soul pillars bursting up round it. A boss too heavy to lift (a hundred hearts or more) is only struck.
     */
    private static boolean impale(ServerLevel level, ServerPlayer p, boolean red, boolean gold) {
        LivingEntity aim = Powers.aimed(p, 16);
        if (aim == null) return false;
        Powers.anim(p, "paladin_impale");
        Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 1.1F);
        Powers.at(p, 4, () -> {
            if (!aim.isAlive()) return;
            Vec3 to = aim.position().subtract(p.position()).multiply(1, 0, 1);
            if (to.lengthSqr() < 1e-4) return;
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, aim.getEyePosition());
            // the dash carries the wearer to the foe's side, however far it stands (a push alone fell short of anything past five blocks)
            Vec3 dir = to.normalize();
            double go = Math.max(0, to.length() - 2.2);
            Vec3 land = p.position().add(dir.scale(go));
            if (go > 0.5 && level.noCollision(p, p.getBoundingBox().move(dir.scale(go)))) {
                p.teleportTo(level, land.x, land.y, land.z, java.util.Set.of(), p.getYRot(), p.getXRot());
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
            } else {
                Vec3 d = dir.scale(Math.min(1.6, 0.3 + to.length() * 0.22));
                p.setDeltaMovement(d.x, 0.05, d.z);
                p.hurtMarked = true;
            }
        });
        Powers.at(p, 8, () -> {
            if (!aim.isAlive() || aim.distanceTo(p) > 6) return;
            Vec3 b = aim.getBoundingBox().getCenter();
            level.sendParticles(PaladinMoves.particle(red ? "soul_strike_red" : "soul_strike", ParticleTypes.SOUL_FIRE_FLAME), b.x, b.y, b.z, 1, 0, 0, 0, 0);
            Powers.sound(level, b, "legendary_monsters:posessed_paladin_swing", 1.2F, 0.7F);
            if (!Powers.hit(p, aim, 12F, p.position(), 0, 0)) return;
            if (aim.getMaxHealth() >= 200) return;
            // hoisted on the blade: carried over the head until the slam
            for (int t = 1; t <= 13; t++) {
                int tt = t;
                Powers.at(p, t, () -> {
                    if (!aim.isAlive()) return;
                    float k = Math.min(1F, tt / 8F);
                    Vec3 front = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(1.6 * (1 - k) + 0.4 * k));
                    aim.teleportTo(front.x, p.getY() + 0.6 + 2.2 * k, front.z);
                    aim.setDeltaMovement(Vec3.ZERO);
                    aim.fallDistance = 0;
                });
            }
        });
        Powers.at(p, 22, () -> {
            Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
            Vec3 c = p.position().add(f.scale(2.2));
            if (aim.isAlive() && aim.distanceTo(p) < 5) {
                aim.teleportTo(c.x, p.getY() + 0.2, c.z);
                Powers.hit(p, aim, 22F, p.position(), 0.3, 0.2);
            }
            Powers.sound(level, c, "legendary_monsters:powerful_sword_impact2", 1.3F, 0.9F);
            Powers.shake(level, c, 12, 0.5F, 10);
            PaladinMoves.ring(level, c, 2.4, red);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3;
                PaladinMoves.pillar(level, p, c.add(Math.cos(a) * 2.4, 0, Math.sin(a) * 2.4), i, red);
            }
            for (LivingEntity v : Powers.foes(p, c, 3, 2.5)) if (v != aim) Powers.hit(p, v, 12F, c, 0.8, 0.5);
            if (gold) light(level, c, 24, 1.2);
        });
        return true;
    }

    /** Orion's colours: the Omen's red blades, daggers and shields (his armor's look picks them, see {@link Powers#look}). */
    static boolean red(ServerPlayer p) {
        return Powers.look(p).equals("orion");
    }

    /** The Paladin of Justice's: the same moves in gold light (the mod's blades are blue; the light and the bell are ours). */
    static boolean gold(ServerPlayer p) {
        return Powers.look(p).equals("holy");
    }

    /** A burst of gold light at {@code at} with a bell, for the Paladin of Justice's moves. */
    static void light(ServerLevel level, Vec3 at, int n, double spread) {
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.6, at.z, n, spread, 0.6, spread, 0.04);
        level.sendParticles(ParticleTypes.GLOW, at.x, at.y + 0.4, at.z, n / 2, spread, 0.5, spread, 0.02);
        Powers.sound(level, at, "minecraft:block.bell.use", 1.1F, 1.5F);
    }

    /**
     * Orion's primary, in place of Soul Rend: the Omen's red Phantom Daggers, three volleys (three, four and three daggers, thrown at what they
     * look at, which come back to the hand).
     */
    private static boolean volley(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_daggers");
        LivingEntity target = Powers.aimed(p, 32);
        Powers.at(p, PaladinMoves.beat(12), () -> PaladinMoves.daggers(level, p, target, 3, 30, 8F * PaladinMoves.WEIGHT, true));
        Powers.at(p, PaladinMoves.beat(30), () -> PaladinMoves.daggers(level, p, target, 4, 30, 8F * PaladinMoves.WEIGHT, true));
        Powers.at(p, PaladinMoves.beat(32), () -> PaladinMoves.daggers(level, p, target, 3, 30, 8F * PaladinMoves.WEIGHT, true));
        return true;
    }

    /**
     * Soul Bulwark: the curse's own soul shields rise round the wearer, two rings of them, and sweep outward; while they stand the wearer is hard to
     * hurt. The rings throw back everything they pass: each foe is struck once as the nearer ring reaches it and knocked clear (the blow is the
     * move's, by default 80% of a real hit, see {@code groidcinematics-moves.json}). The shields themselves are for the eye.
     */
    private static boolean shields(ServerLevel level, ServerPlayer p, boolean red, boolean gold) {
        Powers.anim(p, "paladin_shield");
        Powers.sound(level, p.position(), "legendary_monsters:soul_shield_smash", 1.2F, 0.9F);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 4, 2));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 10, 1));
        Powers.at(p, 8, () -> {
            Vec3 c = p.position();
            Powers.shake(level, c, 8, 0.35F, 10);
            for (int ring = 0; ring < 2; ring++) {
                int n = ring == 0 ? 8 : 12;
                for (int i = 0; i < n; i++) {
                    // each shield sweeps out along its own heading (the entity turns its yaw into a heading a radian aside)
                    double out = i * Math.PI * 2 / n + ring * 0.2;
                    float yawRad = (float) (out - 1 + Math.PI / 2);
                    double r = 1.2 + ring * 0.8;
                    level.addFreshEntity(Powers.own(new SoulShieldEntity(level, c.x + Math.cos(out) * r, c.y, c.z + Math.sin(out) * r, yawRad, ring * 6, p, 0F,
                            0, 0, 0, true, red), p));
                }
            }
            level.sendParticles(red ? PaladinMoves.particle("red_soul_flame", ParticleTypes.SOUL_FIRE_FLAME) : ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 1, c.z, 30, 1.2, 0.6, 1.2, 0.05);
            if (gold) light(level, c, 24, 1.2);
            java.util.Set<java.util.UUID> struck = new java.util.HashSet<>();
            PaladinMoves.every(p, 0, 16, t -> {
                double reach = 1.8 + t * 0.55;
                for (LivingEntity v : Powers.foes(p, c, reach, 3)) {
                    if (!struck.add(v.getUUID())) continue;
                    Powers.hit(p, v, BLADE, c, 0.7, 0.35);
                }
                if (gold && t % 4 == 0) level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 0.5, c.z, 14, reach * 0.5, 0.3, reach * 0.5, 0.02);
            });
        });
        return true;
    }

    private static boolean rend(ServerLevel level, ServerPlayer p, boolean gold) {
        Powers.anim(p, "paladin_rend");
        Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 0.9F);
        LivingEntity aimed = Powers.aimed(p, 24);
        float yaw = p.getYRot();
        Vec3 dir = Vec3.directionFromRotation(0, yaw);
        Vec3 from = p.position();
        // the sword lands at 9 ticks: the line runs out from there, a blade every block and a half, each a tick behind the last
        Powers.at(p, 9, () -> {
            Powers.sound(level, p.position(), "legendary_monsters:soul_shield_smash", 1F, 1F);
            Powers.shake(level, p.position(), 6, 0.25F, 8);
            if (gold) light(level, p.position().add(dir.scale(3)), 20, 1.0);
            for (int i = 0; i < 12; i++) {
                Vec3 at = from.add(dir.scale(1.8 + i * 1.45));
                blade(level, p, at.x, at.z, p.getY() - 3, p.getY() + 2, (yaw + 90) * Mth.DEG_TO_RAD, i, false, false);
            }
            if (aimed != null && aimed.isAlive()) rain(level, p, aimed, 4, 2, false);
        });
        return true;
    }

    private static boolean omen(ServerLevel level, ServerPlayer p, Powers.Use u, boolean gold) {
        Powers.anim(p, "paladin_backflip");
        Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 1F);
        Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-0.7);
        p.setDeltaMovement(back.x, 0.62, back.z);
        p.hurtMarked = true;
        u.noFallUntil = level.getGameTime() + 60;
        u.data.put("omenAt", level.getGameTime());
        return true;
    }

    /** The backflip is done when they are down again (or after two seconds): the blades burst round where they landed. */
    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        Long at = u.get("omenAt");
        if (at == null) return;
        ServerLevel level = p.serverLevel();
        long since = level.getGameTime() - at;
        if (since < 6 || !p.onGround() && since < 40) return;
        u.data.remove("omenAt");
        land(level, p);
    }

    private static void land(ServerLevel level, ServerPlayer p) {
        Vec3 c = p.position();
        Powers.sound(level, c, "legendary_monsters:posessed_paladin_spin", 1.2F, 0.8F);
        Powers.shake(level, c, 8, 0.4F, 12);
        boolean red = red(p);
        if (gold(p)) light(level, c, 40, 2.5);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 6, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 6, 0));
        for (int ring = 0; ring < 2; ring++) {
            double r = 2.4 + ring * 2.2;
            int n = 8 + ring * 6;
            for (int i = 0; i < n; i++) {
                float a = (float) (i * Math.PI * 2 / n + ring * 0.2);
                blade(level, p, c.x + Mth.cos(a) * r, c.z + Mth.sin(a) * r, c.y - 3, c.y + 2, a, ring * 6, false, red);
            }
        }
        int k = 0;
        for (LivingEntity v : Powers.foes(p, c, 12, 6)) if (k++ < 6) rain(level, p, v, 2, 6 + k * 2, red);
        level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 0.2, c.z, 40, 2.5, 0.1, 2.5, 0.02);
    }

    /** {@code n} blades fall on and round {@code v}, starting {@code delay} ticks from now. */
    static void rain(ServerLevel level, ServerPlayer p, LivingEntity v, int n, int delay, boolean red) {
        for (int i = 0; i < n; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 0.8 + level.random.nextDouble() * 1.2;
            blade(level, p, v.getX() + Math.cos(a) * r, v.getZ() + Math.sin(a) * r, v.getY() - 4, v.getY() + 2, (float) a, delay + i * 3, true, red);
        }
    }

    /** One of the curse's blades at (x, z), on the floor between {@code minY} and {@code maxY} (none if there is no floor there). */
    static void blade(ServerLevel level, ServerPlayer p, double x, double z, double minY, double maxY, float rot, int delay, boolean falling, boolean red) {
        Double y = floorY(level, x, z, minY, maxY);
        if (y == null) return;
        if (falling) level.addFreshEntity(Powers.own(new FallingSoulBladeEntity(level, x, y, z, rot, delay, p, BLADE, red), p));
        else level.addFreshEntity(Powers.own(new SoulBladeEntity(level, x, y, z, rot, delay, p, BLADE, red), p));
    }

    /** The top of the first solid floor at (x, z) going down from {@code maxY} to {@code minY}, or null. */
    @Nullable
    static Double floorY(ServerLevel level, double x, double z, double minY, double maxY) {
        BlockPos at = BlockPos.containing(x, maxY, z);
        while (at.getY() >= Mth.floor(minY) - 1) {
            BlockPos below = at.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                var shape = level.getBlockState(at).getCollisionShape(level, at);
                return at.getY() + (shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y));
            }
            at = below;
        }
        return null;
    }

    @Override
    public float hurt(ServerPlayer p, net.minecraft.world.damagesource.DamageSource source, float amount, Powers.Use u) {
        long now = p.level().getGameTime();
        Long next = u.get("rally");
        if (p.getHealth() - amount < p.getMaxHealth() * 0.3F && (next == null || now >= next)) {
            u.data.put("rally", now + 20 * 60);
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 5, 2));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 5, 1));
            ServerLevel level = p.serverLevel();
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 30, 0.4, 0.8, 0.4, 0.05);
            Powers.sound(level, p.position(), "legendary_monsters:soul_fly", 1F, 0.7F);
            return amount * 0.5F;
        }
        return amount;
    }
}
