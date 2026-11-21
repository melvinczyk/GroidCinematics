package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.wisp.Wisps;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedMonster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The <b>Annihilation Pursuer</b>, the Obliterator's hound, sent for a player {@link Mark}ed {@link Mark#HUNTED} or more: one at a time, and at
 * {@link Mark#MAX} it is the <b>Hunt Alpha</b> (larger, albino, and {@link #ALPHA_STAT} times the hound in life, harm and pace, counted
 * after every buff the pack gives the Pursuer; a hound already out is made the Alpha where it stands). It is the Soul Rider's hunt made harder:
 * <ul>
 * <li>It steps out of a rift 70 to 110 blocks off, and its chunks are kept loaded wherever it is: it does not get lost.</li>
 * <li>Too far off, it <b>rift-steps</b> toward its quarry every few seconds (sooner while a Seeker Drone is tagging them), and is heard from its side.</li>
 * <li>It <b>follows through every world</b>, the same hound with the same wounds, a few seconds after the crossing (sooner the higher the Mark).</li>
 * <li>Its bite <b>unmakes</b>: each one takes a heart off its quarry's maximum health until the hound is gone.</li>
 * <li>No sleeping while it hunts you.</li>
 * </ul>
 * It goes, with its own teleport, when its quarry's Mark falls to 2 or less, or when it has killed them (which wipes the Mark to 0). Killed, it buys
 * the Hunt on its quarry: their Mark is wiped to 0. All of it lasts until the Obliterator itself is dead ({@link HuntState}).
 */
public final class Pursuers {
    public static final String TAG = "GroidPursuer", OWNER = "GroidPursuerFor", ALPHA = "GroidAlpha", LEAVING = "GroidPursuerLeaving";
    private static final String NEXT = "GroidHuntNext", LAST_POS = "GroidHuntAt", LAST_DIM = "GroidHuntDim", LOST = "GroidHuntLost", ELSEWHERE = "GroidHuntElsewhere",
            LEVEL = "LEVEL", STEP = "GroidHuntStep", HASTED = "GroidHuntHasted", ANCHOR = "GroidHuntAnchor", ANCHOR_AT = "GroidHuntAnchorAt", HEARD = "GroidHuntHeard", DEBT = "GroidHuntDebt", BIT = "GroidHuntBit";
    private static final ResourceLocation ID = new ResourceLocation("legendary_monsters", "annihilation_pursuer");
    private static final ResourceLocation ALPHA_ID = new ResourceLocation(com.groid.cinematics.GroidCinematics.MOD_ID, AnnihilationAlpha.ID);
    private static final ResourceLocation OBLITERATOR = new ResourceLocation("legendary_monsters", "the_obliterator");
    /**
     * The Alpha against a plain hound: its life, the harm it does and its pace. Life and pace are total multipliers, so they scale whatever the pack
     * stacks on the Pursuer (Auto Leveling, the server's Attribute Setter, Majrusz's Difficulty, the boss-fight player scaling). Its harm is not an
     * attribute: the Pursuer's moves are fixed numbers times Legendary Monsters' damage multiplier and never read its attack damage, so the hit is
     * scaled last, as it lands ({@link #onDamage}). Its lunges and teleports move it at their own fixed speeds; only its run is faster.
     */
    public static final float ALPHA_STAT = 1F;                         // the pack's own Alpha entries make it stronger (0.138.0)
    public static final UUID ALPHA_LIFE_ID = UUID.fromString("5b0a7c11-6e1d-4d52-9a47-2c1d7a0b9e01");
    private static final AttributeModifier ALPHA_LIFE = new AttributeModifier(ALPHA_LIFE_ID, "alpha life", ALPHA_STAT - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
    /** Its old bite modifier (0.126.x and before): taken off any Alpha saved with it, as the hit is scaled now. */
    private static final UUID OLD_BITE_ID = UUID.fromString("5b0a7c11-6e1d-4d52-9a47-2c1d7a0b9e02");
    private static final AttributeModifier ALPHA_PACE = new AttributeModifier(UUID.fromString("5b0a7c11-6e1d-4d52-9a47-2c1d7a0b9e03"), "alpha pace", ALPHA_STAT - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final UUID DEBT_ID = UUID.fromString("5b0a7c11-6e1d-4d52-9a47-2c1d7a0b9e10");
    /**
     * The Pursuer's own teleport (its "teleport chase" clip), played as it goes. Its own logic jumps it onto its target 8 ticks in, so it is held
     * where it stands and taken out of the world the tick before, as it thins to a streak.
     */
    private static final int TELEPORT_STATE = 18, LEAVE_TICKS = 7;
    /** The most hearts its bites can take off. */
    private static final int MAX_DEBT = 5;
    private static final TicketType<ChunkPos> TICKET = TicketType.create("groid_pursuer", Comparator.comparingLong(ChunkPos::toLong), 60);

    /** Every tagged pursuer that is loaded (so no wide searches). */
    private static final Set<Mob> LIVE = Collections.newSetFromMap(new WeakHashMap<>());
    /** Hounds on their way out: the tick they go. */
    private static final Map<Mob, Integer> GOING = new WeakHashMap<>();
    private static final Map<Mob, Vec3> GOING_AT = new WeakHashMap<>();
    /** Respites (game time) kept in memory beside the player's data, so a relog or a respawn is not a free reset. */
    private static final Map<UUID, Long> RESPITE = new HashMap<>();

    private Pursuers() {}

    public static boolean available() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(ID);
    }

    /** The Mark has just reached the hunting level (a scan, the Dragon's death): the hound comes in {@code seconds}, unless it was already due sooner. */
    public static void arm(ServerPlayer p, int seconds) {
        long at = now(p) + 20L * seconds;
        if (next(p) == 0 || next(p) > at) setNext(p, at);
    }

    /** Dev: the next hound comes in {@code seconds}, whatever respite was due. */
    public static void due(ServerPlayer p, int seconds) {
        setNext(p, now(p) + 20L * seconds);
    }

    /** The player's next hound comes {@code ticks} sooner, and the one out rift-steps sooner (a Seeker Drone is tagging them). */
    public static void hasten(ServerPlayer p, long ticks) {
        var d = p.getPersistentData();
        if (next(p) > 0) setNext(p, next(p) - ticks);
        d.putLong(HASTED, now(p));
    }

    private static long now(ServerPlayer p) {
        return p.getServer().overworld().getGameTime();
    }

    private static long next(ServerPlayer p) {
        return Math.max(p.getPersistentData().getLong(NEXT), RESPITE.getOrDefault(p.getUUID(), 0L));
    }

    private static void setNext(ServerPlayer p, long at) {
        p.getPersistentData().putLong(NEXT, at);
        RESPITE.put(p.getUUID(), at);
    }

    // ------------------------------------------------------------------ the hunt, a second at a time

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        if (!GOING.isEmpty()) going();
        if (!available()) return;
        lasers(server);
        if (server.getTickCount() % 5 == 1) chase(server);
        if (server.getTickCount() % 20 != 3) return;
        boolean on = CineConfig.on(CineConfig.HUNT) && HuntState.on(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Mob m = hunter(server, p);
            if (!on) {
                if (m != null) leave(m);
                clearDebt(p);
                continue;
            }
            track(server, p, m);
        }
        // a hound whose quarry has gone (logged out, or the Hunt is over) goes too
        for (Mob m : new ArrayList<>(LIVE)) {
            if (m.isRemoved() || !m.isAlive() || GOING.containsKey(m)) continue;
            ServerPlayer owner = owner(server, m);
            if (owner == null || !on) leave(m);
        }
    }

    /** Four times a second: each Alpha keeps its eyes on its quarry and runs at them whenever it is idle, instead of waiting for the once-a-second check. */
    private static void chase(MinecraftServer server) {
        if (!(CineConfig.on(CineConfig.HUNT) && HuntState.on(server))) return;
        for (Mob m : new ArrayList<>(LIVE)) {
            if (!m.getPersistentData().getBoolean(ALPHA) || m.isRemoved() || !m.isAlive() || GOING.containsKey(m)) continue;
            ServerPlayer o = owner(server, m);
            if (o == null || o.level() != m.level() || !huntable(o) || busy(m) || AlphaLaser.firing(m)) continue;
            if (m.getTarget() != o) m.setTarget(o);
            if (m.distanceToSqr(o) > 9) m.getNavigation().moveTo(o, 1.3);
        }
    }

    /** Every tick: each Alpha's eye laser, while it hunts its quarry in their own world (cut short otherwise). */
    private static void lasers(MinecraftServer server) {
        boolean on = CineConfig.on(CineConfig.HUNT) && HuntState.on(server);
        for (Mob m : new ArrayList<>(LIVE)) {
            boolean alpha = m.getPersistentData().getBoolean(ALPHA);
            // quicker between moves: the pause after each is ticked down extra (the move's own clip is untouched)
            if (m instanceof IAnimatedMonster a && a.getAttackState() == 0 && a.attackCooldown > 0) a.attackCooldown = Math.max(0, a.attackCooldown - (alpha ? 2 : 1));
            if (!alpha) continue;
            ServerPlayer o = owner(server, m);
            if (!on || o == null || m.isRemoved() || !m.isAlive() || GOING.containsKey(m) || o.level() != m.level() || !huntable(o)) {
                if (AlphaLaser.firing(m)) AlphaLaser.stop(m);
                continue;
            }
            AlphaLaser.tick((ServerLevel) m.level(), m, o, !busy(m));
        }
    }

    private static void track(MinecraftServer server, ServerPlayer p, Mob m) {
        var data = p.getPersistentData();
        int mark = Mark.get(p);
        long now = now(p);
        applyDebt(p, m != null);
        if (m == null) {
            // not loaded (a restart, or its chunk let go): wake where it was last, and if nothing is there for half a minute, send another
            if (data.contains(LAST_DIM) && data.getInt(LOST) < 30) {
                ServerLevel at = server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(data.getString(LAST_DIM))));
                if (at != null) {
                    ChunkPos cp = new ChunkPos(BlockPos.of(data.getLong(LAST_POS)));
                    at.getChunkSource().addRegionTicket(TICKET, cp, 2, cp);
                }
                data.putInt(LOST, data.getInt(LOST) + 1);
                return;
            }
            data.remove(LAST_DIM);
            if (mark < Mark.HUNTED || !huntable(p) || now < next(p)) return;
            Mob sent = spawn((ServerLevel) p.level(), p, mark >= Mark.MAX, 70, 110);
            if (sent == null) sent = spawn((ServerLevel) p.level(), p, mark >= Mark.MAX, 36, 60);
            if (sent != null) Wisps.warn(p, mark >= Mark.MAX ? Wisps.Kind.HUNT_ALPHA : Wisps.Kind.HUNT_PURSUER);
            else setNext(p, now + 20L * 10);                                       // no ground here: it looks again shortly
            return;
        }
        data.putInt(LOST, 0);
        if (GOING.containsKey(m)) return;
        if (mark < Mark.HUNTED) {                                                  // the Mark has worn down: it has lost the scent
            leave(m);
            Wisps.warn(p, Wisps.Kind.HUNT_GONE);
            setNext(p, now + 20L * 60);
            return;
        }
        if (mark >= Mark.MAX && !(m instanceof AnnihilationAlpha)) {
            Mob a = promote(m);
            if (a != null) {
                m = a;
                Wisps.warn(p, Wisps.Kind.HUNT_ALPHA);
            }
        } else if (mark < Mark.MAX && m instanceof AnnihilationAlpha) {             // the Mark brought down: the Alpha gives way to a plain hound
            Mob d = demote(m);
            if (d != null) {
                m = d;
                com.groid.cinematics.GroidCinematics.LOG.info("[hunt] {}'s Mark fell to {}: the Alpha gave way to a Pursuer", p.getGameProfile().getName(), mark);
            }
        }
        ServerLevel ml = (ServerLevel) m.level();
        ChunkPos cp = new ChunkPos(m.blockPosition());
        ml.getChunkSource().addRegionTicket(TICKET, cp, 2, cp);
        data.putLong(LAST_POS, m.blockPosition().asLong());
        data.putString(LAST_DIM, ml.dimension().location().toString());
        if (ml != p.level()) {
            // they crossed: a few seconds later the same hound, with the same wounds, comes out of a rift in their world
            int gone = data.getInt(ELSEWHERE) + 1;
            data.putInt(ELSEWHERE, gone);
            if (gone == 1) Wisps.warn(p, Wisps.Kind.HUNT_CROSSING);
            if (gone >= Math.max(3, 13 - 2 * mark) && huntable(p)) {
                float frac = m.getHealth() / m.getMaxHealth();
                Mob n = spawn((ServerLevel) p.level(), p, m.getPersistentData().getBoolean(ALPHA), 24, 40, m);
                if (n != null) {
                    rift(ml, m.position());
                    LIVE.remove(m);
                    m.discard();
                    n.setHealth(Math.max(1F, n.getMaxHealth() * frac));
                    data.putInt(ELSEWHERE, 0);
                }
            }
            return;
        }
        data.putInt(ELSEWHERE, 0);
        if (m.getTarget() != p) m.setTarget(p);
        double d = m.distanceTo(p);
        // stuck: its own AI has found no way to them (walled in, a cave pocket, a pillar) and it has not moved 3 blocks in 8 s
        var mt = m.getPersistentData();
        if (!mt.contains(ANCHOR) || m.blockPosition().distSqr(BlockPos.of(mt.getLong(ANCHOR))) > 9 || busy(m)) {
            mt.putLong(ANCHOR, m.blockPosition().asLong());
            mt.putLong(ANCHOR_AT, now);
        }
        boolean alpha = mt.getBoolean(ALPHA);
        boolean stuck = d > 8 && now - mt.getLong(ANCHOR_AT) > 20 * (alpha ? 4 : 8);
        // too far to run, or stuck: it steps through a rift toward them, every 5 s (3 s while a Seeker Drone is tagging them)
        long gap = now - data.getLong(HASTED) < 40 ? 60 : alpha ? 60 : 100;
        if ((d > (alpha ? 32 : 44) || stuck) && now - data.getLong(STEP) >= gap && !busy(m) && !AlphaLaser.firing(m)) {
            data.putLong(STEP, now);
            if (riftStep(ml, m, p, d, stuck)) {
                mt.putLong(ANCHOR, m.blockPosition().asLong());
                mt.putLong(ANCHOR_AT, now);
            }
        }
        // and it is heard coming, from its side
        if (d > 32 && now - data.getLong(HEARD) > 20 * 10) {
            data.putLong(HEARD, now);
            Vec3 way = m.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(20);
            BlockPos at = BlockPos.containing(p.getX() + way.x, p.getY() + 2, p.getZ() + way.z);
            ml.playSound(null, at, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.4F, 0.45F);
            ml.playSound(null, at, SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 1.2F, 0.6F);
            ml.sendParticles(ParticleTypes.REVERSE_PORTAL, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 16, 1.2, 1.0, 1.2, 0.05);
        }
    }

    private static boolean huntable(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isCreative() && p.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    /** Mid-swing: its own moves are left to finish. */
    static boolean busy(Mob m) {
        return m instanceof IAnimatedMonster a && a.getAttackState() != 0;
    }

    /** Dev: its own move ended where it stands. */
    static void calm(Mob m) {
        if (m instanceof IAnimatedMonster a) a.setAttackState(0);
    }

    /** The hound hunting {@code p}, in whatever world it is loaded in; null if none. */
    public static Mob hunter(MinecraftServer server, Player p) {
        String id = p.getStringUUID();
        for (Mob m : LIVE) if (!m.isRemoved() && m.isAlive() && id.equals(m.getPersistentData().getString(OWNER))) return m;
        return null;
    }

    private static ServerPlayer owner(MinecraftServer server, Mob m) {
        try {
            return server.getPlayerList().getPlayer(UUID.fromString(m.getPersistentData().getString(OWNER)));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ coming, stepping, going

    /** A Pursuer (or, {@code alpha}, the Hunt Alpha) out of a rift {@code near} to {@code far} blocks from {@code p}. Null if no floor was found. */
    public static Mob spawn(ServerLevel level, ServerPlayer p, boolean alpha, double near, double far) {
        return spawn(level, p, alpha, near, far, null);
    }

    /**
     * As above; {@code from} is the hound this one replaces after a crossing: its Auto Leveling level is carried over (set before it joins the world, which
     * is when Auto Leveling would give it a fresh one, with the new dimension's own bonus added to the pinned level).
     */
    static Mob spawn(ServerLevel level, ServerPlayer p, boolean alpha, double near, double far, Mob from) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(alpha && ForgeRegistries.ENTITY_TYPES.containsKey(ALPHA_ID) ? ALPHA_ID : ID);
        if (type == null) return null;
        for (int tries = 0; tries < 30; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = near + level.random.nextDouble() * (far - near);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
            BlockPos at = floor(level, p, x, z);
            if (at == null || !(type.create(level) instanceof Mob m)) continue;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yawTo(at.getCenter(), p.position()), 0);
            if (!level.noCollision(m)) continue;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.TRIGGERED, null, null);
            m.setPersistenceRequired();
            var tag = m.getPersistentData();
            tag.putBoolean(TAG, true);
            tag.putString(OWNER, p.getStringUUID());
            if (alpha) crown(m);
            if (from != null && from.getPersistentData().contains(LEVEL)) m.getPersistentData().putInt(LEVEL, from.getPersistentData().getInt(LEVEL));
            m.setTarget(p);
            level.addFreshEntity(m);
            LIVE.add(m);
            ChunkPos cp = new ChunkPos(at);
            level.getChunkSource().addRegionTicket(TICKET, cp, 2, cp);
            p.getPersistentData().putLong(LAST_POS, at.asLong());
            p.getPersistentData().putString(LAST_DIM, level.dimension().location().toString());
            rift(level, m.position());
            com.groid.cinematics.GroidCinematics.LOG.info("[hunt] {} sent for {} at {} ({} blocks)", alpha ? "Alpha" : "Pursuer", p.getGameProfile().getName(), at, (int) Math.sqrt(at.distSqr(p.blockPosition())));
            level.playSound(null, at, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.6F, alpha ? 0.8F : 1.3F);
            // far off, its arrival is felt before it is seen: a low toll at the player, and the light dims for a moment
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.9F, 0.5F);
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, alpha ? 80 : 40, 0, true, false));
            return m;
        }
        return null;
    }

    /**
     * A hound that is not yet the Annihilation Alpha (a Pursuer the Mark has risen to MAX under, or an Alpha of the old kind: a tagged Pursuer) made one
     * where it stands: the Alpha comes out of a rift on the spot, with the same share of its life, and the Pursuer is gone. Null if it cannot be.
     */
    static Mob promote(Mob old) {
        return remake(old, true);
    }

    /** The other way: the Mark has fallen under {@link Mark#MAX}, so the Alpha steps back into a rift and a plain Pursuer comes out where it stood. */
    static Mob demote(Mob old) {
        return remake(old, false);
    }

    /** The hound remade as the Alpha ({@code alpha}) or a plain Pursuer, where it stands, with the same share of its life. Null if it cannot be. */
    private static Mob remake(Mob old, boolean alpha) {
        ResourceLocation id = alpha ? ALPHA_ID : ID;
        if (!(old.level() instanceof ServerLevel level) || !ForgeRegistries.ENTITY_TYPES.containsKey(id)) return null;
        if (!(ForgeRegistries.ENTITY_TYPES.getValue(id).create(level) instanceof Mob a)) return null;
        float frac = old.getHealth() / old.getMaxHealth();
        a.moveTo(old.getX(), old.getY(), old.getZ(), old.getYRot(), 0);
        a.finalizeSpawn(level, level.getCurrentDifficultyAt(old.blockPosition()), MobSpawnType.TRIGGERED, null, null);
        a.setPersistenceRequired();
        var tag = a.getPersistentData();
        tag.putBoolean(TAG, true);
        tag.putString(OWNER, old.getPersistentData().getString(OWNER));
        if (alpha) crown(a);
        a.setHealth(Math.max(1F, a.getMaxHealth() * frac));
        a.setTarget(old.getTarget());
        LIVE.remove(old);
        old.discard();
        level.addFreshEntity(a);
        LIVE.add(a);
        rift(level, a.position());
        return a;
    }

    /** Sets a hound up as the Hunt Alpha: {@link #ALPHA_STAT} times its life, harm and pace (it is drawn larger and albino by its own kind). */
    static void crown(Mob m) {
        m.getPersistentData().putBoolean(ALPHA, true);
        boost(m);
        m.setHealth(m.getMaxHealth());
        if (m.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + 1.6, m.getZ(), 50, 0.6, 1.2, 0.6, 0.12);
            level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 0.7F, 1.5F);
        }
    }

    /** The Alpha's life and pace modifiers, as they are now (an Alpha saved with older ones is brought up to them, its wounds kept in proportion). */
    private static void boost(Mob m) {
        float frac = m.getHealth() / m.getMaxHealth();
        AttributeInstance bite = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (bite != null && bite.getModifier(OLD_BITE_ID) != null) bite.removeModifier(OLD_BITE_ID);
        if (m.hasCustomName() && "Annihilation Alpha".equals(m.getCustomName().getString())) {          // it wore a nametag once
            m.setCustomName(null);
            m.setCustomNameVisible(false);
        }
        boolean changed = set(m.getAttribute(Attributes.MAX_HEALTH), ALPHA_LIFE);
        set(m.getAttribute(Attributes.MOVEMENT_SPEED), ALPHA_PACE);
        if (changed) m.setHealth(Math.max(1F, m.getMaxHealth() * frac));
    }

    /** True if the modifier had to be put on or changed. */
    private static boolean set(AttributeInstance at, AttributeModifier mod) {
        if (at == null) return false;
        AttributeModifier old = at.getModifier(mod.getId());
        if (old != null && old.getAmount() == mod.getAmount() && old.getOperation() == mod.getOperation()) return false;
        if (old != null) at.removeModifier(mod.getId());
        at.addPermanentModifier(mod);
        return true;
    }

    /** A plain hound's slash as it deals it before armour: Legendary Monsters' 18, times its configured damage multiplier (the pack's 1.5). */
    static float slash() {
        return (float) (18.0 * net.miauczel.legendary_monsters.config.ModConfig.MOB_CONFIG.AnnihilationPursuerDamageMutliplier.get());
    }

    /** A hound's live attack damage: the pack's attribute datapack and Auto Leveling are on it, as on every other boss. */
    static float attack(Mob m) {
        AttributeInstance a = m.getAttribute(Attributes.ATTACK_DAMAGE);
        return a == null ? 0F : (float) a.getValue();
    }

    /**
     * How many times its fixed numbers (Legendary Monsters' moves are written in code, never read from attack damage) a hound's hit is multiplied: its live
     * attack damage over a plain slash, so a slash lands for its attack damage and its lesser moves for their share of it, as the other bosses' do.
     * Never under 1, so a hound the pack has no entry for hits as it did.
     */
    static float scale(Mob m) {
        return Math.max(1F, attack(m) / slash());
    }

    private static boolean hound(Entity e) {
        return e instanceof HuntMob || e instanceof Mob m && m.getPersistentData().getBoolean(TAG);
    }

    /** Whatever a hound (or anything of the Hunt) does to another of them, the Alpha's laser included, does nothing. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        Entity by = event.getSource().getEntity();
        if (by != null && hound(by) && hound(event.getEntity())) event.setCanceled(true);
    }

    /** A hound's blows are its attack damage's, not fixed numbers (the laser takes its own from {@link #attack}). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurtScale(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide() || AlphaLaser.laser(event.getSource())) return;
        if (event.getSource().getEntity() instanceof Mob m && m != event.getEntity() && m.getPersistentData().getBoolean(TAG)) event.setAmount(event.getAmount() * scale(m));
    }

    /**
     * The Alpha's laser goes through {@link AlphaLaser#PIERCE} of the target's armour: the blow is raised by what the game's armour formula would take with
     * that much less armour and toughness, over what it takes with all of it, so after the game's own armour step it lands as if they wore the lesser.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLaserPierce(LivingHurtEvent event) {
        LivingEntity t = event.getEntity();
        if (t.level().isClientSide() || !AlphaLaser.laser(event.getSource())) return;
        float d = event.getAmount(), armor = (float) t.getArmorValue(), tough = (float) t.getAttributeValue(Attributes.ARMOR_TOUGHNESS), keep = 1F - AlphaLaser.PIERCE;
        float full = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(d, armor, tough);
        if (full <= 0F) return;
        event.setAmount(d * net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(d, armor * keep, tough * keep) / full);
    }

    /** Each target's absorption as an Alpha's hit reached it (before the game took the hit off it), and when an Alpha last hit it (game time). */
    private static final Map<LivingEntity, Float> SHIELD = new WeakHashMap<>();
    private static final Map<LivingEntity, Long> STRUCK = new WeakHashMap<>();
    /** The server's on-hit Harming (Configurable Mob Potion Effects) lands as sourceless magic over the next ticks: it is the Alpha's too. */
    private static final int HARM_WINDOW = 6;

    private static boolean alphaHit(LivingEntity target, DamageSource src) {
        if (src.getEntity() instanceof Mob m && m != target && m.getPersistentData().getBoolean(TAG) && m.getPersistentData().getBoolean(ALPHA)) return true;
        Long at = STRUCK.get(target);
        return src.getEntity() == null && src.is(DamageTypes.MAGIC) && at != null && target.level().getGameTime() - at <= HARM_WINDOW;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurtLast(LivingHurtEvent event) {
        if (!event.getEntity().level().isClientSide() && alphaHit(event.getEntity(), event.getSource())) SHIELD.put(event.getEntity(), event.getEntity().getAbsorptionAmount());
    }

    /**
     * The Alpha's harm, {@link #ALPHA_STAT} times what a plain hound's hit would do: scaled last, once every buff, armour and resistance has had its
     * say, so a hit the plain hound lands for 60 the Alpha lands for 90. Its own blows, anything it shot or threw, and the Harming its hit brings.
     * Absorption hearts have already taken their share by now, so the whole hit (their share and the rest) is scaled and dealt to them first again.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        LivingEntity t = event.getEntity();
        if (t.level().isClientSide() || !alphaHit(t, event.getSource())) return;
        if (event.getSource().getEntity() != null) STRUCK.put(t, t.level().getGameTime());
        Float shield = SHIELD.remove(t);
        float before = shield == null ? t.getAbsorptionAmount() : shield;
        float whole = (event.getAmount() + Math.max(0F, before - t.getAbsorptionAmount())) * ALPHA_STAT;
        t.setAbsorptionAmount(Math.max(0F, before - whole));
        event.setAmount(Math.max(0F, whole - before));
    }

    /** True for the Annihilation Alpha, on either side. */
    public static boolean isAlpha(Mob m) {
        return m instanceof AnnihilationAlpha;
    }

    /**
     * Through a rift toward its quarry: it lands 18 to 26 blocks nearer (or, very far behind, 40 to 60 off them); {@code stuck}, 8 to 16 blocks off them
     * where it can see them. It lands on open ground (under the sky, or in sight of them) before any pocket a column has. True if it stepped.
     */
    private static boolean riftStep(ServerLevel level, Mob m, ServerPlayer p, double d, boolean stuck) {
        Vec3 from = m.position();
        BlockPos at = null;
        if (stuck) for (int tries = 0; tries < 24 && at == null; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 8 + level.random.nextDouble() * 8;
            at = open(level, p, (int) Math.floor(p.getX() + Math.cos(a) * r), (int) Math.floor(p.getZ() + Math.sin(a) * r), true);
            if (at != null && tooAlike(m, at)) at = null;
        }
        for (int tries = 0; tries < 12 && at == null; tries++) {
            Vec3 to;
            if (d > 160) {
                double a = level.random.nextDouble() * Math.PI * 2, r = 40 + level.random.nextDouble() * 20;
                to = p.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            } else {
                Vec3 dir = p.position().subtract(from).multiply(1, 0, 1).normalize();
                double k = Math.min(d - 16, 18 + level.random.nextDouble() * 8);
                Vec3 side = new Vec3(-dir.z, 0, dir.x).scale((level.random.nextDouble() - 0.5) * 10);
                to = from.add(dir.scale(k)).add(side);
            }
            at = open(level, p, (int) Math.floor(to.x), (int) Math.floor(to.z), false);
            if (at != null && tooAlike(m, at)) at = null;
        }
        if (at == null) return false;
        m.getPersistentData().putLong(LANDED, at.asLong());
        com.groid.cinematics.GroidCinematics.LOG.debug("[hunt] rift-step {} -> {} ({} blocks off)", BlockPos.containing(from), at, (int) d);
        rift(level, from);
        level.playSound(null, BlockPos.containing(from), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.5F);
        m.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        m.setYRot(yawTo(m.position(), p.position()));
        rift(level, m.position());
        level.playSound(null, at, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.6F);
        return true;
    }

    private static final String LANDED = "GroidHuntLanded";

    /** A landing within 7 blocks of where its last rift-step put it (or of where it stands): it would only be stuck there again. */
    private static boolean tooAlike(Mob m, BlockPos at) {
        var t = m.getPersistentData();
        return at.distSqr(m.blockPosition()) < 49 || t.contains(LANDED) && at.distSqr(BlockPos.of(t.getLong(LANDED))) < 49;
    }

    /** It goes: still, its own teleport clip, and gone a moment later through a rift. */
    public static void leave(Mob m) {
        if (GOING.containsKey(m) || !(m.level() instanceof ServerLevel level)) return;
        m.getPersistentData().putBoolean(LEAVING, true);
        AlphaLaser.stop(m);
        com.groid.cinematics.GroidCinematics.LOG.info("[hunt] hound leaves from {}", m.blockPosition());
        m.setNoAi(true);
        m.setTarget(null);
        m.setDeltaMovement(Vec3.ZERO);
        if (m instanceof IAnimatedMonster a) a.setAttackState(TELEPORT_STATE);
        level.playSound(null, m.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 0.6F);
        GOING.put(m, m.tickCount + LEAVE_TICKS);
        GOING_AT.put(m, m.position());
    }

    private static void going() {
        for (var e : new ArrayList<>(GOING.entrySet())) {
            Mob m = e.getKey();
            if (m.isRemoved()) {
                GOING.remove(m);
                continue;
            }
            Vec3 at = GOING_AT.get(m);
            if (at != null && m.position().distanceToSqr(at) > 0.01) m.setPos(at);
            if (m.level() instanceof ServerLevel level && m.tickCount % 3 == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, m.getX(), m.getY() + 1.4, m.getZ(), 10, 0.5, 1.0, 0.5, 0.08);
            }
            if (m.tickCount >= e.getValue()) {
                if (m.level() instanceof ServerLevel level) {
                    rift(level, m.position());
                    level.playSound(null, m.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2F, 0.5F);
                }
                GOING.remove(m);
                GOING_AT.remove(m);
                LIVE.remove(m);
                m.discard();
            }
        }
    }

    private static void rift(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 1.4, at.z, 60, 0.5, 1.0, 0.5, 0.15);
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 1.4, at.z, 20, 0.4, 0.9, 0.4, 0.05);
    }

    private static float yawTo(Vec3 from, Vec3 to) {
        return (float) (Math.toDegrees(Math.atan2(to.z - from.z, to.x - from.x)) - 90);
    }

    /** Open floor at (x, z): any floor within reach of the player's height (the End's islands included). */
    static BlockPos floor(ServerLevel level, ServerPlayer p, int x, int z) {
        if (!level.hasChunk(x >> 4, z >> 4)) return null;
        for (int y = p.getBlockY() + 10; y > p.getBlockY() - 14; y--) {
            BlockPos b = new BlockPos(x, y, z);
            if (ok(level, b)) return b;
        }
        return null;
    }

    /**
     * A floor in this column where it will not be shut in: under the open sky, or in sight of {@code p}, the one nearest their height. {@code seen}: only
     * one in sight of them. Otherwise, with neither, any floor ({@link #floor}).
     */
    private static BlockPos open(ServerLevel level, ServerPlayer p, int x, int z, boolean seen) {
        if (!level.hasChunk(x >> 4, z >> 4)) return null;
        BlockPos best = null;
        for (int y = p.getBlockY() + 10; y > p.getBlockY() - 14; y--) {
            BlockPos b = new BlockPos(x, y, z);
            if (!ok(level, b)) continue;
            boolean sight = level.clip(new net.minecraft.world.level.ClipContext(Vec3.atBottomCenterOf(b).add(0, 1.6, 0), p.getEyePosition(),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
            if (!(sight || !seen && level.canSeeSky(b))) continue;
            if (best == null || Math.abs(y - p.getBlockY()) < Math.abs(best.getY() - p.getBlockY())) best = b;
        }
        return best != null || seen ? best : floor(level, p, x, z);
    }

    private static boolean ok(ServerLevel level, BlockPos b) {
        return level.getFluidState(b.below()).isEmpty() && !level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty()
                && level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()
                && level.getBlockState(b.above(2)).getCollisionShape(level, b.above(2)).isEmpty();
    }

    // ------------------------------------------------------------------ the unmaking bite

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(event.getSource().getEntity() instanceof Mob m) || !m.getPersistentData().getBoolean(TAG)) return;
        if (!p.getStringUUID().equals(m.getPersistentData().getString(OWNER))) return;
        var d = p.getPersistentData();
        long now = now(p);
        if (AlphaLaser.laser(event.getSource())) return;                               // the Alpha's eye laser burns, it does not unmake
        if (now - d.getLong(BIT) < 10) return;                                         // one bite, not each hit of a combo
        d.putLong(BIT, now);
        d.putInt(DEBT, Math.min(MAX_DEBT, d.getInt(DEBT) + 1));
        applyDebt(p, true);
        p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 0.9F, 0.5F);
        ((ServerLevel) p.level()).sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 10, 0.3, 0.5, 0.3, 0.04);
    }

    /** Keeps the player's maximum health at what the hound has taken, while it hunts; all of it back once it is gone. */
    private static void applyDebt(ServerPlayer p, boolean hunted) {
        AttributeInstance max = p.getAttribute(Attributes.MAX_HEALTH);
        if (max == null) return;
        int stacks = hunted ? p.getPersistentData().getInt(DEBT) : 0;
        if (!hunted) p.getPersistentData().putInt(DEBT, 0);
        AttributeModifier old = max.getModifier(DEBT_ID);
        double want = -2.0 * stacks;
        if (stacks == 0) {
            if (old != null) max.removeModifier(DEBT_ID);
        } else if (old == null || old.getAmount() != want) {
            if (old != null) max.removeModifier(DEBT_ID);
            max.addTransientModifier(new AttributeModifier(DEBT_ID, "obliterator_unmade", want, AttributeModifier.Operation.ADDITION));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void clearDebt(ServerPlayer p) {
        applyDebt(p, false);
    }

    // ------------------------------------------------------------------ endings

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide() || event.getEntity().getServer() == null) return;
        MinecraftServer server = event.getEntity().getServer();
        // the Obliterator itself, however it died: the Hunt is over for good
        if (OBLITERATOR.equals(ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType()))) {
            HuntState.end(server);
            endAll(server);
            return;
        }
        // its quarry, killed by it: the hound has done what it was sent for, wipes the Mark and goes
        if (event.getEntity() instanceof ServerPlayer p) {
            Entity killer = event.getSource().getEntity();
            Mob m = hunter(server, p);
            if (m != null && killer == m) {
                Mark.set(p, 0);
                clearDebt(p);
                leave(m);
                setNext(p, now(p) + 20L * 60);
            }
            return;
        }
        // the hound, killed: the Hunt on its quarry is over. The Mark is wiped and its bites are given back (the Watchers may mark them again)
        if (!(event.getEntity() instanceof Mob m) || !m.getPersistentData().getBoolean(TAG)) return;
        AlphaLaser.stop(m);                                                        // killed mid-shot: its beams go with it
        LIVE.remove(m);
        com.groid.cinematics.GroidCinematics.LOG.info("[hunt] hound killed at {} by {}", m.blockPosition(), event.getSource().getMsgId());
        ServerPlayer p = owner(server, m);
        if (p == null) return;
        Mark.set(p, 0);
        clearDebt(p);
        p.getPersistentData().remove(LAST_DIM);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 0.7F);
        Wisps.warn(p, Wisps.Kind.HUNT_FELLED);
    }

    @SubscribeEvent
    public static void onLeave(net.minecraftforge.event.entity.EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob m && m.getPersistentData().getBoolean(TAG)) {
            com.groid.cinematics.GroidCinematics.LOG.info("[hunt] hound out of the world at {}: {}", m.blockPosition(), m.getRemovalReason());
        }
    }

    @SubscribeEvent
    public static void onSleep(PlayerSleepInBedEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.getServer() != null && hunter(p.getServer(), p) != null) {
            event.setResult(Player.BedSleepingProblem.NOT_SAFE);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Mark.show(p, Mark.get(p));
        if (event.getEntity() instanceof ServerPlayer p && Mark.hunted(p)) arm(p, 45);   // back in the world: it picks up the scent in a while
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob m && !event.getLevel().isClientSide && m.getPersistentData().getBoolean(TAG)) {
            if (m.getPersistentData().getBoolean(LEAVING)) {
                m.discard();                                               // it was going when the world was saved
                return;
            }
            if (m.getPersistentData().getBoolean(ALPHA) && !(m instanceof AnnihilationAlpha) && m.level().getServer() != null) {
                m.level().getServer().execute(() -> promote(m));            // an Alpha of the old kind (a tagged Pursuer): it becomes the real one
                return;
            }
            if (m.getPersistentData().getBoolean(ALPHA)) boost(m);
            AlphaLaser.release(m);                                         // saved mid-shot: it gets its AI back
            LIVE.add(m);
        }
    }

    /** The Obliterator is dead: every hound goes, every bite is given back. */
    public static void endAll(MinecraftServer server) {
        for (Mob m : new ArrayList<>(LIVE)) leave(m);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) clearDebt(p);
    }
}
