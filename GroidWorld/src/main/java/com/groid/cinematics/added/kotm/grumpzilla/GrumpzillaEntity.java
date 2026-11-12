package com.groid.cinematics.added.kotm.grumpzilla;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Grumpzilla (KOTM Kaiju Chronicles), from its hostile form BossGrumpzilla. The attack clock, the atomic breath, the echo beam, the sculk corruption and the night strength are kept,
 * every block change under mobGriefing. The rider's roar and sprint are given to the AI. Not ported: taming, riding, sitting, rival targeting, the Grumpy baby and its growth, the hide drop.
 */
public class GrumpzillaEntity extends KotmBeast {
    // the original reset at 430, so its attack_4 on 477 never ran: the clock now reaches it, one tick after the beam ends
    private static final int CYCLE = 478;
    private static final int BEAM_TICKS = 95;
    private static final int BEAM_CHARGE = 10;
    private static final double SPRINT_FROM = 32.0D;

    private int clock;
    private boolean beamActive;
    private int beamTimer;
    private int beamCharge;
    private int sprintTicks;

    public GrumpzillaEntity(EntityType<? extends GrumpzillaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1954;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(4.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1250.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 38.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 10.0D).add(Attributes.ATTACK_KNOCKBACK, 8.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("smash", this::smash);
        moves.put("crush", this::crush);
        moves.put("shove", this::shove);
        moves.put("roar", this::roar);
        moves.put("bellow", this::bellow);
        moves.put("atomic", this::atomic);
        moves.put("breath", this::breath);
        moves.put("beam", this::riderBeam);
        moves.put("sprint", () -> sprintTicks = 100);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): a claw crescent, a spinning tail sweep, a two-armed slam and a stomp up close; the atomic breath
     * (an Alex's Caves Tremorzilla beam in its sculk blue), a line of sculk-black spikes, lobbed echo orbs and a crushing leap at range; once below half
     * health, a mushroom-cloud blast called down on the target. Animations: tools/gen_kotm_anims.py (k_*).
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("sonic_boom", 4, 48, 9, 110, 44, t -> sonicBoom(t)));
        a.add(Attack.melee("jaw_crunch", 10, 8, 90, 50, t -> jawCrunch(t)));
        a.add(Attack.ranged("blind_hunt", 0, 60, 4, 400, 30, t -> blindHunt()));
        a.add(Attack.ranged("sculk_bloom", 0, 40, 6, 200, 50, t -> sculkBloom(t)));
        a.add(Attack.melee("tail_scythe", 12, 6, 80, 30, t -> tailScythe()));
        a.add(Attack.ranged("deep_dark_collapse", 0, 70, 7, 420, 96, t -> deepDarkCollapse()).rage());
        // third wave: the atomic breath swept a full circle, a sculk fissure, slams marching on the target, a grab and a body slam.
        a.add(Attack.ranged("atomic_sweep", 0, 40, 1, 260, 84, t -> { play("k_breath", 84); spinBeam(4.2, 7.6, 16, 84, 1.4F, 40, 56, 5.5F); }));
        a.add(Attack.ranged("sculk_fissure", 6, 40, 1, 140, 34, t -> move("k_stomp", 30, 6, () -> fissure(t, 32, 12, 26, net.minecraft.world.level.block.Blocks.SCULK.defaultBlockState()))));
        a.add(Attack.ranged("marching_quake", 8, 44, 1, 170, 50, t -> { play("k_stomp", 30); march(t, 5, 5.5, 6, 4, 30); }));
        a.add(Attack.melee("grab_crush", 7, 1, 160, 46, t -> { play("k_grab", 44); grab(t, 6, 8, 30, 36); }));
        // signature: the sculk. Tendrils of sculk erupt in a line, a sonic roar sends walls of force, sculk pools spread darkness and withering.
        a.add(Attack.ranged("sculk_tendrils", 6, 44, 6, 120, 32, t -> move("k_stomp", 30, 13, () -> spikeLineOf(t, 12, 2.8, 2, 7, 26, net.minecraft.world.level.block.Blocks.SCULK.defaultBlockState()))));
        a.add(Attack.ranged("sonic_roar", 4, 40, 5, 170, 60, t -> {
            faceNow(t);
            play("roar", 60);
            root(40);
            sound(net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, 6F, 0.6F);
            walls(t, 3, 8, 12, 1.1F, 26);
            after(4, () -> { for (LivingEntity v : KotmFx.around(level(), this, position(), 30)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 100, 0)); });
        }));
        a.add(Attack.ranged("sculk_pools", 8, 56, 1, 180, 50, t -> { play("k_cast", 50); for (int i = 0; i < 4; i++) after(10 + i * 9, () -> { var o = KotmFx.orb(this, ahead(3, 9, 0), Vec3.ZERO, 1.2F, dmg(14), 3.5F, palette()); lobOrb(o, t, 8); o.pool(2); }); }));
        a.add(Attack.ranged("boulder_hurl", 8, 44, 1, 150, 38, t -> { faceNow(t); play("k_throw", 38); boulderAt(t, 22, 9, 2.0F, 36, 6, net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState()); }));
        a.add(Attack.melee("claw", 9, 5, 40, 24, t -> move("k_swipe", 24, 9, () -> slashAt(t, 4.5, 11, 20, 26))));
        a.add(Attack.melee("tail_sweep", 8, 1, 90, 26, t -> {
            play("k_spin", 26);
            after(6, () -> spinFor(14));
            after(8, () -> KotmFx.wave(this, position(), 11, 1.0, 2.4, dmg(28), palette()));
        }));
        a.add(Attack.melee("slam", 12, 1, 70, 36, t -> {
            faceNow(t);
            play("k_slam", 36);
            slamAt(ahead(6.5, 0, 0), 15, 5.5, 36, 16);
        }));
        a.add(Attack.melee("stomp", 14, 1, 110, 30, t -> move("k_stomp", 30, 14, () -> {
            KotmFx.blast(this, ahead(2, 0, 2), 6, dmg(30), false, palette());
            KotmFx.wave(this, position(), 22, 1.1, 3.0, dmg(22), palette());
            KotmFx.shake(server(), position(), 40, 1.6F, 20);
        })));
        a.add(Attack.ranged("atomic_breath", 6, 56, 1, 220, 84, t -> {
            play("k_breath", 84);
            beamAt(4.2, 7.6, 16, 84, 1.6F, 64, 70, 1.5F);
            sound(GrumpzillaReg.ROAR.get(), 4F, 0.8F);
        }));
        a.add(Attack.ranged("spike_line", 6, 40, 1, 120, 32, t -> move("k_stomp", 30, 13, () -> spikeLine(t, 10, 3.0, 2, 6.5F, 24))));
        a.add(Attack.ranged("echo_orbs", 10, 60, 1, 160, 60, t -> {
            play("k_cast", 60);
            for (int i = 0; i < 3; i++) after(12 + i * 12, () -> lob(t, ahead(3, 9, 0), 3, 9, 1.3F, 20, 4.5F));
        }));
        a.add(Attack.ranged("crushing_leap", 16, 44, 1, 200, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 9, 7, 44))));
        a.add(Attack.ranged("roar", 0, 64, 1, 360, 40, t -> roar()));
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "grumpzilla";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!moving) return idleAnim();
        return isAggressive() || isSprinting() ? "run" : walkAnim();
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected BossEvent.BossBarColor barColor() {
        return BossEvent.BossBarColor.BLUE;
    }

    @Override
    protected double meleeSpeed() {
        return 1.0D;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 64.0D;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return GrumpzillaReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return GrumpzillaReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return GrumpzillaReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(GrumpzillaReg.WALK.get(), 0.15F, 1.0F);
    }

    /** The tameable form's entrance (the boss form had none): no root, it walks while it roars, as there. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        play("roar", 80);
        sound(SoundEvents.WARDEN_ROAR, 1.0F);
        return d;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        passives();
        tickSprint(target);
        tickBeam();
    }

    /** GrumpIdle and the walking procedure: regeneration, strength by night, dolphin's grace, the body clearing its way, the ground going to sculk. */
    private void passives() {
        if (tickCount % 60 == 0) addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false));
        if (level().isDay()) removeEffect(MobEffects.DAMAGE_BOOST);
        else if (tickCount % 20 == 0 || !hasEffect(MobEffects.DAMAGE_BOOST)) addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, false));
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 3, false, false));
        // the original's grumpair template: 9 wide, 10 tall of air every tick; soft blocks every half second here
        else if (tickCount % 10 == 0) carve(4, 10, 3.0F);
        if (tickCount % 25 == 0) corrupt();
    }

    private boolean griefing() {
        return level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** What none of its sculk may replace. The wither tag holds the bedrock of the original's list and the other blocks that must never go. */
    private static boolean hardened(BlockState s) {
        return s.isAir() || s.is(BlockTags.WITHER_IMMUNE) || s.is(Blocks.OBSIDIAN) || s.is(Blocks.CRYING_OBSIDIAN);
    }

    private void corrupt() {
        if (!griefing()) return;
        ServerLevel s = server();
        BlockPos base = blockPosition();
        for (int i = 0; i < 20; i++) {
            BlockPos p = base.offset(random.nextInt(17) - 8, random.nextInt(3) - 1, random.nextInt(17) - 8);
            BlockState state = s.getBlockState(p);
            if (hardened(state) || !state.getFluidState().isEmpty() || state.is(Blocks.SCULK) || state.is(Blocks.SCULK_CATALYST)) continue;
            s.setBlock(p, random.nextInt(100) < 70 ? Blocks.SCULK.defaultBlockState() : Blocks.SCULK_CATALYST.defaultBlockState(), 3);
            double px = p.getX() + 0.5D + (random.nextDouble() - 0.5D), py = p.getY() + 0.5D + (random.nextDouble() - 0.5D), pz = p.getZ() + 0.5D + (random.nextDouble() - 0.5D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, px, py, pz, 4, 0.2D, 0.2D, 0.2D, 0.02D);
            s.sendParticles(ParticleTypes.SOUL, px, py, pz, 3, 0.15D, 0.15D, 0.15D, 0.03D);
            if (random.nextFloat() < 0.3F) s.sendParticles(ParticleTypes.ASH, px, py, pz, 3, 0.25D, 0.2D, 0.25D, 0.02D);
        }
    }

    /** The rider's sprint key, given to the AI: its speed V and sprint flag, to close on a far target. */
    private void tickSprint(LivingEntity target) {
        if (target != null && target.isAlive() && isAggressive() && !hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && distanceTo(target) > SPRINT_FROM) sprintTicks = Math.max(sprintTicks, 5);
        if (sprintTicks > 0) {
            sprintTicks--;
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 1, false, false));
            setSprinting(true);
        } else if (isSprinting()) {
            setSprinting(false);
        }
    }

    private void slowed(int ticks, int amplifier) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, amplifier, false, false));
    }

    private void smash() {
        play("attack_2", 20);
        slowed(24, 6);
        server().sendParticles(ParticleTypes.ASH, getX(), getY(), getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        sound(GrumpzillaReg.HIT.get(), 1.0F, 0.5F);
    }

    private void crush() {
        play("attack_3", 25);
        slowed(30, 1);
        server().sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, getX(), getY(), getZ(), 20, 0.5D, 0.5D, 0.5D, 1.0D);
        sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F, 0.5F);
    }

    private void shove() {
        play("attack_4", 25);
        slowed(24, 6);
        double x = getX(), y = getY(), z = getZ();
        server().sendParticles(ParticleTypes.ASH, x, y, z, 20, 1.0D, 1.0D, 1.0D, 1.0D);
        sound(GrumpzillaReg.HIT.get(), 1.0F, 0.5F);
        AABB box = new AABB(x - 6.0D, y, z - 6.0D, x + 6.0D, y + 3.0D, z + 6.0D);
        for (LivingEntity t : foes(6.0D)) {
            if (!t.getBoundingBox().intersects(box)) continue;
            Vec3 knock = new Vec3(t.getX() - x, 0.5D, t.getZ() - z).normalize().scale(3.5D);
            fling(t, knock.x, knock.y, knock.z);
        }
    }

    private void roar() {
        play("roar", 80);
        sound(SoundEvents.WARDEN_ROAR, 1.0F, 0.5F);
        LivingEntity t = getTarget();
        if (t != null) {
            t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 1));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        }
    }

    /** The rider's roar key, given to the AI: it plants itself and bellows. */
    private void bellow() {
        play("roar", 80);
        sound(GrumpzillaReg.ROAR.get(), 1.0F);
        slowed(95, 8);
    }

    /** Clock tick 381: two procedures fire together, the beam at once and the breath 35 ticks in. */
    private void atomic() {
        play("roar", 80);
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.0F);
        startBeam();
        after(35, this::breath);
    }

    /** The rider's ability key: the same beam on its own, with the roar sound. The clock's atomic already fires it, so it holds no slot of its own. */
    private void riderBeam() {
        play("roar", 80);
        sound(GrumpzillaReg.ROAR.get(), 1.0F);
        startBeam();
    }

    /** One burst along the look, out to 80: a blast at every step, 15 of dragon's breath, sculk around it. */
    private void breath() {
        ServerLevel s = server();
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = getLookAngle().normalize();
        boolean grief = griefing();
        for (double d = 0.0D; d < 80.0D; d += 0.6D) {
            Vec3 at = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y, at.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 2, 0.03D, 0.03D, 0.03D, 0.0D);
            for (LivingEntity t : foes(at.x, at.y, at.z, 0.6D)) t.hurt(damageSources().dragonBreath(), 15.0F);
            blast(at.x, at.y, at.z, 1.5F);
            if (!grief) continue;
            BlockPos here = BlockPos.containing(at);
            for (int i = 0; i < 5; i++) {
                BlockPos p = here.offset(random.nextInt(9) - 4, random.nextInt(5) - 2, random.nextInt(9) - 4);
                if (hardened(s.getBlockState(p))) continue;
                int pick = random.nextInt(100);
                s.setBlock(p, (pick < 50 ? Blocks.SCULK : pick < 75 ? Blocks.SCULK_VEIN : pick < 90 ? Blocks.SCULK_SENSOR : Blocks.SCULK_CATALYST).defaultBlockState(), 3);
            }
        }
    }

    private void startBeam() {
        if (beamActive) return;
        beamActive = true;
        beamTimer = BEAM_TICKS;
        beamCharge = BEAM_CHARGE;
    }

    /** The echo beam: half a second of charge at the mouth, then 85 ticks of a line along the look, out to 90. */
    private void tickBeam() {
        if (!beamActive) return;
        ServerLevel s = server();
        Vec3 mouth = getEyePosition(1.0F).add(getLookAngle());
        if (beamTimer <= 0) {
            beamActive = false;
            s.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mouth.x, mouth.y, mouth.z, 20, 0.3D, 0.3D, 0.3D, 0.01D);
            s.sendParticles(ParticleTypes.SMOKE, mouth.x, mouth.y, mouth.z, 30, 0.4D, 0.4D, 0.4D, 0.01D);
            return;
        }
        beamTimer--;
        if (beamCharge > 0) {
            beamCharge--;
            s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, mouth.x, mouth.y, mouth.z, 12, 0.5D, 0.5D, 0.5D, 0.02D);
            s.sendParticles(ParticleTypes.SCULK_CHARGE_POP, mouth.x, mouth.y, mouth.z, 8, 0.5D, 0.5D, 0.5D, 0.02D);
            return;
        }
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = getLookAngle().normalize();
        boolean grief = griefing();
        int step = 0;
        for (double d = 0.0D; d <= 90.0D; d++) {
            step++;
            Vec3 at = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            if (step % 5 == 0) {
                for (int i = 0; i < 6; i++) {
                    double a = (Math.PI / 3.0D) * i;
                    double ox = at.x + Math.cos(a) * 0.6D, oy = at.y + (random.nextDouble() - 0.5D) * 0.3D, oz = at.z + Math.sin(a) * 0.6D;
                    s.sendParticles(ParticleTypes.SONIC_BOOM, ox, oy, oz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    s.sendParticles(ParticleTypes.SCULK_CHARGE_POP, ox, oy, oz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            for (LivingEntity t : foes(at.x, at.y, at.z, 0.5D)) t.hurt(damageSources().generic(), 15.0F);
            BlockPos here = BlockPos.containing(at);
            if (step % 2 == 0 && !s.getBlockState(here).isAir()) {
                blast(at.x, at.y, at.z, 5.0F);
                if (grief) sculkPatch(s, here);
            }
        }
    }

    /** Where the beam lands: 11 wide, 3 tall, every solid block to sculk (two in three) or vein. */
    private void sculkPatch(ServerLevel s, BlockPos centre) {
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-5, -1, -5), centre.offset(5, 1, 5))) {
            BlockState b = s.getBlockState(p);
            if (hardened(b) || b.is(Blocks.SCULK_SENSOR) || b.is(Blocks.SCULK_SHRIEKER)) continue;
            s.setBlock(p, random.nextInt(3) == 1 ? Blocks.SCULK_VEIN.defaultBlockState() : Blocks.SCULK.defaultBlockState(), 3);
        }
    }

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    private Vec3 mouth() {
        return ahead(getBbWidth() * 0.55 + 1.5, getBbHeight() * 0.72, 0);
    }

    /** The jaw drops and sound gathers in it (rings shrinking into the mouth), then the boom: rings of sound fly down the line, widening, through walls and armour. */
    private void sonicBoom(LivingEntity t) {
        faceNow(t);
        play("k_breath", 44);
        root(40);
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 6F, 0.6F);
        for (int i = 0; i < 4; i++) after(i * 5, () -> { var r = KotmFx.prop(this, "grump/sonic_ring", mouth(), 3.0F - 0.5F, getYRot(), 90, true, 12); if (r != null) r.ride(new Vec3(0, getBbHeight() * 0.72, getBbWidth() * 0.55 + 1.5)); });
        after(22, () -> {
            faceNow(t);
            Vec3 from = mouth();
            Vec3 dir = t.getEyePosition().subtract(from).normalize();
            float yaw = (float) (Math.atan2(-dir.x, dir.z) * 180 / Math.PI);
            sound(SoundEvents.WARDEN_SONIC_BOOM, 8F, 0.55F);
            KotmFx.shake(server(), position(), 40, 1.4F, 12);
            for (int i = 0; i < 12; i++) {
                int n = i;
                after(n / 2, () -> {
                    Vec3 at = from.add(dir.scale(3 + n * 3.4));
                    KotmFx.prop(this, "grump/sonic_ring", at, 1.6F + n * 0.25F, yaw, 90, true, 16);
                    for (LivingEntity v : KotmFx.around(level(), this, at, 2.6 + n * 0.15)) {
                        KotmFx.hit(this, v, dmg(26), true);
                        v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 80, 0));
                        KotmFx.fling(v, from, 1.6, 0.5);
                    }
                });
            }
        });
    }

    /** Lunges jaw-first; if the bite lands it holds the victim in its mouth, shakes it and spits it away. */
    private void jawCrunch(LivingEntity t) {
        faceNow(t);
        play("k_lunge", 24);
        lungeAt(t, 10, 1.8, 3.5, 20);
        after(16, () -> {
            if (t.isAlive() && distanceTo(t) < getBbWidth() * 0.5 + 5) {
                play("k_grab", 30);
                sound(SoundEvents.WARDEN_ATTACK_IMPACT, 4F, 0.6F);
                grab(t, 8, getBbHeight() * 0.7, 22, 34);
            }
        });
    }

    /** Darkness on everyone near; for eight seconds it hunts by sound: whoever moves (not sneaking) has a sculk tentacle burst up under them. */
    private void blindHunt() {
        play("roar", 30);
        sound(SoundEvents.WARDEN_ROAR, 6F, 0.5F);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 48))
            v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 180, 0));
        addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 160, 1, false, false));
        for (int i = 1; i <= 8; i++) after(20 * i, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position(), 48)) {
                if (Math.hypot(v.getX() - v.xo, v.getZ() - v.zo) < 0.08 || v.isCrouching()) continue;
                sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 4F, 0.7F);
                Vec3 at = onGround(v.position());
                prop("grump/sculk_tentacle", at, 2.4F, random.nextFloat() * 360, 40, false);
                after(6, () -> hitAt(at, 2.2, dmg(22), 0.2, 1.4));
            }
        });
    }

    /** Sculk floods out (pools) and a ring of sculk tentacles whips up round the target, closing in. */
    private void sculkBloom(LivingEntity t) {
        play("k_stomp", 30);
        sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 6F, 0.5F);
        for (int ring = 0; ring < 2; ring++) {
            int r = ring;
            after(6 + r * 10, () -> { int n = 8 + r * 4; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n + r; KotmFx.zone(this, position().add(Math.cos(a2) * (6 + r * 7), 0, Math.sin(a2) * (6 + r * 7)), 3.5, 160, 2, dmg(3), palette()); } });
        }
        Vec3 c = t.position();
        for (int i = 0; i < 8; i++) {
            double a2 = Math.PI / 4 * i;
            int n = i;
            after(14 + n * 2, () -> {
                Vec3 at = onGround(c.add(Math.cos(a2) * 4.5, 0, Math.sin(a2) * 4.5));
                prop("grump/sculk_tentacle", at, 2.8F, (float) (-a2 * 180 / Math.PI) + 90, 40, false);
                hitAt(at, 2.0, dmg(14), 0.4, 1.0);
            });
        }
        after(34, () -> hitAt(c, 4.5, dmg(26), 0, 1.6));
    }

    /** A full turn with the tail low: sculk tentacles burst up in a ring where it sweeps, everyone close thrown out. */
    private void tailScythe() {
        play("k_spin", 30);
        after(6, () -> spinFor(16));
        for (int i = 0; i < 10; i++) {
            double a2 = 2 * Math.PI * i / 10;
            after(8 + i, () -> prop("grump/sculk_tentacle", onGround(position().add(Math.cos(a2) * (getBbWidth() * 0.5 + 5), 0, Math.sin(a2) * (getBbWidth() * 0.5 + 5))), 2.6F, (float) (-a2 * 180 / Math.PI), 36, false));
        }
        after(10, () -> hitAt(position(), getBbWidth() * 0.5 + 7, dmg(26), 1.8, 0.6));
    }

    /** The ultimate: dark, everything pulled in, a forest of sculk tentacles rising in rings, then three rings of sound across the arena. */
    private void deepDarkCollapse() {
        play("k_cast", 90);
        root(90);
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 8F, 0.4F);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 64))
            v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 160, 0));
        pullIn(30, 50, 0);
        for (int r = 0; r < 3; r++) { int rr = r; after(rr * 14, () -> { int n = 10 + rr * 4; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n; prop("grump/sculk_tentacle", onGround(position().add(Math.cos(a2) * (9 + rr * 7), 0, Math.sin(a2) * (9 + rr * 7))), 3.2F, (float) (-a2 * 180 / Math.PI), 60, false); } }); }
        after(62, () -> {
            sound(SoundEvents.WARDEN_SONIC_BOOM, 10F, 0.35F);
            for (int i = 0; i < 3; i++) { int n = i; after(n * 5, () -> KotmFx.prop(this, "grump/sonic_ring", position().add(0, 1 + n * 2, 0), 6F + n * 2, 0, 0, true, 16)); }
            hitAt(position(), 30, dmg(55), 2.4, 1.0);
            KotmFx.crater(server(), position(), 6, 40);
            KotmFx.shake(server(), position(), 70, 2.5F, 40);
        });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"chomp", "attack_1", "1.2", "0.5", "bite"},
                {"claw_rake", "attack_2", "1.0", "0.5", "swipe"},
                {"skull_bash", "attack_3", "1.2", "0.55", "slam"},
                {"tail_lash", "attack_4", "1.2", "0.5", "around"}
        };
    }
}
