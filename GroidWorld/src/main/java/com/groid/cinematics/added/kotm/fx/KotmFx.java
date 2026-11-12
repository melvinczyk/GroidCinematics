package com.groid.cinematics.added.kotm.fx;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.core.net.CineNetwork;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the KOTM attack kit: its entity types and what its pieces share (who may be hit, how hard, the ground thrown up, the screen shaken). A beast
 * builds its moves from these: {@link KotmBeamEntity} (a textured breath from the mouth that sweeps after its target), {@link KotmWaveEntity} (a ring
 * running out over the ground: jump it), {@link KotmBlastEntity} (a sphere going off, a mushroom cloud for the great ones), {@link KotmOrbEntity} (a thrown
 * ball of power that goes off where it lands), {@link KotmPillarEntity} (a spike of the ground's own blocks thrust up), {@link KotmSlashEntity} (a crescent
 * of force flung out), {@link KotmTelegraphEntity} (the warning on the ground before a blow), {@link KotmDebrisEntity} (a real block flung, gone when it lands)
 * and {@link KotmPortalEntity} (a gate a beast steps through).
 */
public final class KotmFx {
    public static final RegistryObject<EntityType<KotmBeamEntity>> BEAM = KotmRegistry.projectile("fx_beam", KotmBeamEntity::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<KotmWaveEntity>> WAVE = KotmRegistry.projectile("fx_wave", KotmWaveEntity::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<KotmBlastEntity>> BLAST = KotmRegistry.projectile("fx_blast", KotmBlastEntity::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<KotmOrbEntity>> ORB = KotmRegistry.projectile("fx_orb", KotmOrbEntity::new, 1.0F, 1.0F);
    public static final RegistryObject<EntityType<KotmPillarEntity>> PILLAR = KotmRegistry.projectile("fx_pillar", KotmPillarEntity::new, 1.0F, 1.0F);
    public static final RegistryObject<EntityType<KotmSlashEntity>> SLASH = KotmRegistry.projectile("fx_slash", KotmSlashEntity::new, 1.0F, 1.0F);
    public static final RegistryObject<EntityType<KotmTelegraphEntity>> TELEGRAPH = KotmRegistry.projectile("fx_telegraph", KotmTelegraphEntity::new, 0.5F, 0.1F);
    public static final RegistryObject<EntityType<KotmDebrisEntity>> DEBRIS = KotmRegistry.projectile("fx_debris", KotmDebrisEntity::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<KotmZoneEntity>> ZONE = KotmRegistry.projectile("fx_zone", KotmZoneEntity::new, 1.0F, 0.2F);
    public static final RegistryObject<EntityType<KotmVortexEntity>> VORTEX = KotmRegistry.projectile("fx_vortex", KotmVortexEntity::new, 2.0F, 4.0F);
    public static final RegistryObject<EntityType<KotmArcEntity>> ARC = KotmRegistry.projectile("fx_arc", KotmArcEntity::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<KotmShieldEntity>> SHIELD = KotmRegistry.projectile("fx_shield", KotmShieldEntity::new, 1.0F, 1.0F);
    public static final RegistryObject<EntityType<KotmPropEntity>> PROP = KotmRegistry.projectile("fx_prop", KotmPropEntity::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<KotmPortalEntity>> PORTAL = KotmRegistry.projectile("fx_portal", KotmPortalEntity::new, 1.0F, 1.0F);

    /** What the kit does on a client's screen (set by the client's init; nothing on a server). */
    public interface Screen {
        void shake(Vec3 at, float radius, float magnitude, int ticks);

        void flashNear(Vec3 at, double within, int rgb, float strength, float decay);
    }

    public static Screen screen = new Screen() {
        @Override
        public void shake(Vec3 at, float radius, float magnitude, int ticks) {}

        @Override
        public void flashNear(Vec3 at, double within, int rgb, float strength, float decay) {}
    };

    /** Touches this class, so the types register. */
    public static void init() {}

    private KotmFx() {}

    /** Never hit by the kit: the beasts themselves, their parts and helpers, and whoever cannot be hurt anyway. */
    public static boolean spared(Entity e) {
        if (e == null || !e.isAlive() || e.isSpectator()) return true;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return true;
        return e.getClass().getName().startsWith("com.groid.cinematics.added.kotm.");
    }

    public static Predicate<LivingEntity> foe(Entity by) {
        return e -> e != by && !spared(e);
    }

    /** A blow from {@code by} (75% through armour, KotmArmor); {@code pierce}: ignores the grace after the last blow (a beam's every tick lands). */
    public static boolean hit(LivingEntity by, LivingEntity v, float amount, boolean pierce) {
        if (spared(v) || v == by) return false;
        // every kit blow is a mob blow: KotmArmor takes 75% of it through armour (pierce only clears the last blow's grace, for beams)
        DamageSource s = by == null ? v.damageSources().magic() : by.damageSources().mobAttack(by);
        int iframes = v.invulnerableTime;
        if (pierce) v.invulnerableTime = 0;      // a beam's tick is not swallowed by the last melee blow's grace
        boolean done = v.hurt(s, amount);
        if (!done) v.invulnerableTime = iframes;
        // GROID: a blow that lands shows (a beam's every tick does not): a breaking disc in the beast's colour (beast/fx/Cfx)
        if (done && !pierce && v.level() instanceof net.minecraft.server.level.ServerLevel sl)
            com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.IMPACT, v.position().add(0, v.getBbHeight() * 0.6, 0),
                    by instanceof com.groid.cinematics.added.kotm.KotmBeast kb ? kb.palette().rgb : 0xFFFFFF, 2.8F, 0);
        return done;
    }

    /** Throws {@code v} away from {@code from}: {@code out} along the ground, {@code up} into the air. */
    public static void fling(LivingEntity v, Vec3 from, double out, double up) {
        Vec3 d = new Vec3(v.getX() - from.x, 0, v.getZ() - from.z);
        d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize();
        double kb = 1.0 - Mth.clamp(v.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE), 0, 1) * 0.6;
        v.setDeltaMovement(d.x * out * kb, up * kb, d.z * out * kb);
        v.hurtMarked = true;
        v.hasImpulse = true;
    }

    /** The screen of everyone near shakes, strongest at {@code at}, out to {@code radius}. */
    public static void shake(ServerLevel level, Vec3 at, float radius, float magnitude, int ticks) {
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(at) < (radius + 24) * (radius + 24)) CineNetwork.send(p, new CineNetwork.PowerShake(at, radius, magnitude, ticks));
    }

    public static boolean griefing(Level level) {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** What the kit may break: not air, fluids, the wither-proof, obsidian, nor anything harder than {@code maxHardness}. */
    public static boolean breakable(Level level, BlockPos p, BlockState s, float maxHardness) {
        if (s.isAir() || !s.getFluidState().isEmpty() || s.is(BlockTags.WITHER_IMMUNE) || s.is(Blocks.OBSIDIAN) || s.is(Blocks.CRYING_OBSIDIAN)) return false;
        float h = s.getDestroySpeed(level, p);
        return h >= 0 && h <= maxHardness;
    }

    /**
     * A bowl blown out of the ground at {@code c} (mobGriefing only): blocks within {@code r} gone (no drops), up to {@code flung} of them thrown up as
     * debris that is gone when it lands.
     */
    public static void crater(ServerLevel level, Vec3 c, double r, int flung) {
        if (!griefing(level) || r < 0.8) return;
        BlockPos o = BlockPos.containing(c);
        int ir = (int) Math.ceil(r);
        int thrown = 0;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-ir, -ir, -ir), o.offset(ir, ir / 2, ir))) {
            double dx = p.getX() + 0.5 - c.x, dy = (p.getY() + 0.5 - c.y) * 1.6, dz = p.getZ() + 0.5 - c.z;
            if (dx * dx + dy * dy + dz * dz > r * r) continue;
            BlockState s = level.getBlockState(p);
            if (!breakable(level, p, s, 30F)) continue;
            if (thrown < flung && level.random.nextFloat() < 0.35F) {
                thrown++;
                debris(level, Vec3.atCenterOf(p), s, new Vec3(dx, 0, dz).normalize().scale(0.3 + level.random.nextDouble() * 0.5).add(0, 0.6 + level.random.nextDouble() * 0.7, 0));
            }
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    /** One block flung (it is drawn as the block, spinning, and is gone when it lands: nothing is placed). */
    public static void debris(ServerLevel level, Vec3 at, BlockState s, Vec3 motion) {
        KotmDebrisEntity d = new KotmDebrisEntity(DEBRIS.get(), level);
        d.setPos(at);
        d.block(s);
        d.setDeltaMovement(motion);
        level.addFreshEntity(d);
    }

    /** The block under {@code at}, or stone: what a spike or a slam throws up. */
    public static BlockState ground(Level level, Vec3 at) {
        BlockPos p = BlockPos.containing(at.x, at.y - 0.5, at.z);
        for (int i = 0; i < 4; i++, p = p.below()) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.getFluidState().isEmpty() && s.isSolidRender(level, p) && s.getDestroySpeed(level, p) >= 0) return s;     // never bedrock and the like
        }
        return Blocks.STONE.defaultBlockState();
    }

    /** The top of the ground at x, z near {@code y} (so a spike or a telegraph sits on it). */
    public static double groundY(Level level, double x, double y, double z) {
        BlockPos p = BlockPos.containing(x, y + 3, z);
        for (int i = 0; i < 10; i++, p = p.below()) {
            BlockState s = level.getBlockState(p);
            if (!s.getCollisionShape(level, p).isEmpty()) return p.getY() + s.getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y);
        }
        return y;
    }

    /** Everything a hit at {@code c} out to {@code r} can reach. */
    public static java.util.List<LivingEntity> around(Level level, Entity by, Vec3 c, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), foe(by)).stream().filter(e -> e.distanceToSqr(c) <= (r + e.getBbWidth()) * (r + e.getBbWidth())).toList();
    }

    // ---- builders the beasts call ------------------------------------------------------------------------------------------------------

    /** A warning ring of radius {@code r} on the ground at {@code at}, filling over {@code ticks}. */
    public static KotmTelegraphEntity ring(LivingEntity by, Vec3 at, double r, int ticks, FxPalette p) {
        KotmTelegraphEntity t = new KotmTelegraphEntity(TELEGRAPH.get(), by.level());
        t.setPos(at.x, groundY(by.level(), at.x, at.y, at.z) + 0.05, at.z);
        t.circle((float) r);
        t.owner(by).palette(p).life(ticks);
        by.level().addFreshEntity(t);
        return t;
    }

    /** A warning lane from {@code from}, {@code yaw} degrees, {@code len} long and {@code width} wide, filling over {@code ticks}. */
    public static KotmTelegraphEntity lane(LivingEntity by, Vec3 from, float yaw, double len, double width, int ticks, FxPalette p) {
        KotmTelegraphEntity t = new KotmTelegraphEntity(TELEGRAPH.get(), by.level());
        t.setPos(from.x, groundY(by.level(), from.x, from.y, from.z) + 0.05, from.z);
        t.lane(yaw, (float) len, (float) width);
        t.owner(by).palette(p).life(ticks);
        by.level().addFreshEntity(t);
        return t;
    }

    public static KotmWaveEntity wave(LivingEntity by, Vec3 at, double maxRadius, double speed, double height, float damage, FxPalette p) {
        KotmWaveEntity w = new KotmWaveEntity(WAVE.get(), by.level());
        w.setPos(at.x, groundY(by.level(), at.x, at.y, at.z), at.z);
        w.set((float) maxRadius, (float) speed, (float) height, damage);
        w.owner(by).palette(p).life((int) Math.ceil(maxRadius / speed) + 8);
        by.level().addFreshEntity(w);
        return w;
    }

    public static KotmBlastEntity blast(LivingEntity by, Vec3 at, double radius, float damage, boolean nuke, FxPalette p) {
        KotmBlastEntity b = new KotmBlastEntity(BLAST.get(), by.level());
        b.setPos(at);
        b.set((float) radius, damage, nuke);
        b.owner(by).palette(p).life(nuke ? 140 : 24);
        by.level().addFreshEntity(b);
        if (by.level() instanceof net.minecraft.server.level.ServerLevel sl && !nuke) {   // GROID: its flash and the ring it leaves on the ground
            com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.CLASH, at.add(0, 1, 0), p.rgb, (float) Math.min(8, radius), 0);
            com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.RING, new Vec3(at.x, groundY(by.level(), at.x, at.y, at.z), at.z), p.rgb, (float) radius * 2.2F, 0);
        }
        return b;
    }

    /**
     * A beam from the mouth ({@code forward} and {@code up} blocks from the feet, turned with the body) after the target, {@code turn} degrees a tick at
     * most (outrun it), {@code charge} ticks of building light first, {@code ticks} in all, {@code dps} a second along it, out to {@code range}.
     */
    public static KotmBeamEntity beam(LivingEntity by, double forward, double up, int charge, int ticks, float width, float range, float dps, float turn, FxPalette p) {
        KotmBeamEntity b = new KotmBeamEntity(BEAM.get(), by.level());
        b.set(forward, up, charge, width, range, dps, turn);
        b.owner(by).palette(p).life(ticks);
        b.place();
        by.level().addFreshEntity(b);
        return b;
    }

    public static KotmOrbEntity orb(LivingEntity by, Vec3 from, Vec3 motion, float size, float damage, float blastRadius, FxPalette p) {
        KotmOrbEntity o = new KotmOrbEntity(ORB.get(), by.level());
        o.setPos(from);
        o.setDeltaMovement(motion);
        o.set(size, damage, blastRadius);
        o.owner(by).palette(p).life(160);
        by.level().addFreshEntity(o);
        return o;
    }

    /** A spike of the ground's own block up at {@code at} after {@code delay} ticks, {@code height} tall, hitting for {@code damage}. */
    public static KotmPillarEntity pillar(LivingEntity by, Vec3 at, float height, float radius, int delay, float damage) {
        KotmPillarEntity s = new KotmPillarEntity(PILLAR.get(), by.level());
        double y = groundY(by.level(), at.x, at.y, at.z);
        s.setPos(at.x, y, at.z);
        s.set(height, radius, delay, damage, ground(by.level(), new Vec3(at.x, y, at.z)));
        s.owner(by).life(delay + 46);
        by.level().addFreshEntity(s);
        return s;
    }

    /** A spike of a given block (sculk, amethyst, cherry log, prismarine) instead of the ground's. */
    public static KotmPillarEntity pillarOf(LivingEntity by, Vec3 at, float height, float radius, int delay, float damage, BlockState block) {
        KotmPillarEntity s = pillar(by, at, height, radius, delay, damage);
        s.set(height, radius, delay, damage, block);
        return s;
    }

    /** A crescent flung from {@code from} along {@code yaw}, {@code span} wide, tilted {@code roll} degrees, out to {@code range} at {@code speed}. */
    public static KotmSlashEntity slash(LivingEntity by, Vec3 from, float yaw, float span, float roll, float speed, float range, float damage, FxPalette p) {
        KotmSlashEntity s = new KotmSlashEntity(SLASH.get(), by.level());
        s.setPos(from);
        s.setYRot(yaw);
        s.set(span, roll, speed, damage);
        s.owner(by).palette(p).life((int) Math.ceil(range / speed));
        by.level().addFreshEntity(s);
        return s;
    }

    /** A beam straight down from {@code height} above {@code at} (a strike from the sky), after a ring warning of {@code warn} ticks. */
    public static void skyBeam(LivingEntity by, Vec3 at, double height, int warn, int ticks, float width, float dps, FxPalette p) {
        ring(by, at, width * 2.2, warn, p);
        if (by instanceof com.groid.cinematics.added.kotm.KotmBeast b) b.after(warn, () -> skyBeamNow(by, at, height, ticks, width, dps, p));
        else skyBeamNow(by, at, height, ticks, width, dps, p);
    }

    private static void skyBeamNow(LivingEntity by, Vec3 at, double height, int ticks, float width, float dps, FxPalette p) {
        KotmBeamEntity b = new KotmBeamEntity(BEAM.get(), by.level());
        b.set(0, 0, 4, width, (float) height + 4, dps, 0);
        b.owner(by).palette(p).life(ticks);
        b.fixed(new Vec3(at.x, groundY(by.level(), at.x, at.y, at.z) + height, at.z), 0, 90);
        by.level().addFreshEntity(b);
    }

    /** A pool on the ground ({@link KotmZoneEntity}: 0 gum, 1 honey, 2 sculk, 3 lava, 4 frost, 5 the tide: water that slows) of radius {@code r} for {@code ticks}, {@code dps} a second. */
    public static KotmZoneEntity zone(LivingEntity by, Vec3 at, double r, int ticks, int kind, float dps, FxPalette p) {
        KotmZoneEntity z = new KotmZoneEntity(ZONE.get(), by.level());
        z.setPos(at.x, groundY(by.level(), at.x, at.y, at.z) + 0.02, at.z);
        z.set((float) r, kind, dps);
        z.owner(by).palette(p).life(ticks);
        by.level().addFreshEntity(z);
        return z;
    }

    /** A tornado at {@code at} that drifts after the owner's target for {@code ticks}. */
    public static KotmVortexEntity vortex(LivingEntity by, Vec3 at, float radius, float height, float speed, int ticks, float dps, FxPalette p) {
        KotmVortexEntity v = new KotmVortexEntity(VORTEX.get(), by.level());
        v.setPos(at.x, groundY(by.level(), at.x, at.y, at.z), at.z);
        v.set(radius, height, speed, dps);
        v.owner(by).palette(p).life(ticks);
        by.level().addFreshEntity(v);
        return v;
    }

    /** A lightning arc from {@code from} to {@code to}, striking there, leaping on {@code chains} times. */
    public static KotmArcEntity arc(LivingEntity by, Vec3 from, Vec3 to, float damage, int chains, FxPalette p, java.util.Set<Integer> struck) {
        KotmArcEntity a = new KotmArcEntity(ARC.get(), by.level());
        a.setPos(from);
        a.set(to, damage, chains, struck);
        a.owner(by).palette(p).life(14);
        by.level().addFreshEntity(a);
        return a;
    }

    /** A shield dome round {@code by} for {@code ticks}, bursting for {@code burst} when it ends. */
    public static KotmShieldEntity shield(LivingEntity by, float radius, int ticks, float burst, FxPalette p) {
        KotmShieldEntity s = new KotmShieldEntity(SHIELD.get(), by.level());
        s.setPos(by.getX(), by.getY() + by.getBbHeight() * 0.45, by.getZ());
        s.set(radius, burst);
        s.owner(by).palette(p).life(ticks);
        by.level().addFreshEntity(s);
        return s;
    }

    public static KotmPortalEntity portal(LivingEntity by, Vec3 at, float size, int ticks, boolean blue) {
        KotmPortalEntity g = new KotmPortalEntity(PORTAL.get(), by.level());
        g.setPos(at);
        g.setYRot(by.getYRot());
        g.set(size, blue);
        g.owner(by).palette(blue ? FxPalette.BLUE : FxPalette.PINK).life(ticks);
        by.level().addFreshEntity(g);
        return g;
    }

    /** A modelled prop ({@link KotmPropEntity}) of {@code model} at {@code at}, {@code scale} times its size, living {@code ticks}: its attack gives it motion and behaviour. */
    public static KotmPropEntity prop(LivingEntity by, String model, Vec3 at, float scale, int ticks) {
        KotmPropEntity e = new KotmPropEntity(PROP.get(), by.level());
        e.setPos(at);
        e.owner(by).life(ticks);
        e.set(model, scale);
        by.level().addFreshEntity(e);
        return e;
    }
}
