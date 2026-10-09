package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.Bearers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumSet;

/**
 * A Scroll Binder: Helvar's own reader of the scrolls he makes (souls infused into parchment; a summon is that soul's echo). A charred
 * skeleton in a long robe, its skull wound in old pages, one eye bare. It keeps back from the fight and <b>reads</b>: the scroll unrolls
 * in its hand over {@link #READ_WIND} ticks and, if it finishes, the echoes written on it stand up beside you (Summoner Scrolls' own
 * undead). The reading can be <b>torn</b>: strike it hard enough while it reads ({@link #TEAR_DAMAGE}, or any arrow) and the scroll rips,
 * the echoes are lost, and it reels, open to you. When it falls, everything it raised goes with it, and sometimes its scroll is left.
 */
public class ScrollBinder extends KeptMob {
    public static final int READ_WIND = 50, TEAR_DAMAGE = 8, ECHO_LIFE = 20 * 60;
    private static final String[] DROPS = {"zombie_summoner_scroll", "skeleton_summoner_scroll", "husk_summoner_scroll", "stray_summoner_scroll", "drowned_summoner_scroll"};
    public static final int GRASP_WARN = 34;
    private int readDone = -1, nextRead = 80, reelUntil, graspAt = -1, nextGrasp = 140;
    private net.minecraft.world.phys.Vec3 graspPos;
    private java.util.UUID graspVictim;
    private float takenWhileReading;

    public ScrollBinder(EntityType<? extends Monster> type, Level level) {
        super(type, level, "scroll_binder");
        xpReward = 30;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(70, 6, 6, 0.25);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Read());
    }

    @Override
    protected String[] moves() {
        return new String[]{"read", "tear", "attack"};
    }

    public boolean reading() {
        return readDone >= 0;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, tickCount < reelUntil ? amount * 1.5F : amount);
        if (hit && reading() && !level().isClientSide()) {
            takenWhileReading += amount;
            if (takenWhileReading >= TEAR_DAMAGE || src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) tear();
        }
        return hit;
    }

    private void tear() {
        readDone = -1;
        reelUntil = tickCount + 60;
        play("tear", 30);
        sound(SoundEvents.BOOK_PAGE_TURN, 1.5F, 0.6F);
        sound(SoundEvents.WOOL_BREAK, 1.2F, 0.7F);
        server().sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.PAPER)), getX(), getY() + 1.4, getZ(), 24, 0.4, 0.4, 0.4, 0.12);
        server().sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.4, getZ(), 10, 0.3, 0.3, 0.3, 0.05);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(4) == 0) level().addParticle(ParticleTypes.ENCHANT, getRandomX(0.6), getY() + 1.5, getRandomZ(0.6), 0, 0.2, 0);
            return;
        }
        if (graspAt >= 0 && tickCount >= graspAt) {
            graspAt = -1;
            LivingEntity v = graspVictim == null ? null : server().getEntity(graspVictim) instanceof LivingEntity le ? le : null;
            if (v != null && v.isAlive()) SoulTentacle.grab(server(), this, v, graspPos, 70, 0.07F);
        }
        if (reading()) {
            LivingEntity t = getTarget();
            int left = readDone - tickCount;
            if (left <= 0) {
                readDone = -1;
                int n = Math.min(3, 6 - Bearers.echoes(this));
                for (int i = 0; i < n; i++) {
                    Vec3 near = t != null ? t.position() : position();
                    double a = random.nextDouble() * Math.PI * 2, r = 2.5 + random.nextDouble() * 2;
                    BlockPos at = level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            BlockPos.containing(near.x + Math.cos(a) * r, 0, near.z + Math.sin(a) * r));
                    Bearers.raiseEcho(server(), this, t, random.nextInt(5), at, ECHO_LIFE);
                }
                sound(SoundEvents.EVOKER_CAST_SPELL, 1.3F, 0.5F);
                sound(SoundEvents.SOUL_ESCAPE, 1.5F, 0.6F);
            }
        }
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level().isClientSide()) return;
        Bearers.releaseEchoes(server(), this);
        if (src.getEntity() instanceof net.minecraft.world.entity.player.Player) {
            if (random.nextFloat() < 0.3F) {
                var it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("summonerscrolls", DROPS[random.nextInt(DROPS.length)]));
                if (it != null && it != Items.AIR) spawnAtLocation(new ItemStack(it));
            }
            if (random.nextFloat() < 0.04F) for (ItemStack s : com.groid.cinematics.lore.helvar.RogueSummon.bounty(random, 1, 0, 0F)) spawnAtLocation(s);
        }
    }

    private final class Read extends Goal {
        private int repath;

        Read() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            if (busy() || reading() || graspAt >= 0) {
                getNavigation().stop();
                return;
            }
            double d = distanceTo(t);
            if (--repath <= 0) {
                repath = 12;
                if (d < 10) {
                    Vec3 away = DefaultRandomPos.getPosAway(ScrollBinder.this, 12, 4, t.position());
                    if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.25);
                } else if (d > 18) getNavigation().moveTo(t, 1.0);
                else getNavigation().stop();
            }
            if (tickCount >= nextGrasp && d < 22 && d > 4 && hasLineOfSight(t) && HostMobs.TENTACLE != null) {
                // a second scroll: the one that takes. Where it will rise is drawn on the ground first.
                nextGrasp = tickCount + 20 * 11 + random.nextInt(80);
                graspAt = tickCount + GRASP_WARN;
                graspVictim = t.getUUID();
                graspPos = t.position();
                com.groid.cinematics.lore.helvar.army.SoulFx.decal(server(), graspPos, 1.7F, GRASP_WARN);
                play("read", GRASP_WARN + 6);
                sound(SoundEvents.BOOK_PAGE_TURN, 1.5F, 0.4F);
                sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 0.9F, 0.8F);
                return;
            }
            if (tickCount >= nextRead && d < 26 && Bearers.echoes(ScrollBinder.this) < 6) {
                nextRead = tickCount + 220 + random.nextInt(100);
                readDone = tickCount + READ_WIND;
                takenWhileReading = 0;
                play("read", READ_WIND + 10);
                sound(SoundEvents.BOOK_PAGE_TURN, 1.5F, 0.5F);
            }
        }
    }
}
