package com.groid.cinematics.gear.armor.power;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.gear.armor.GroidArmorItem;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The armor powers: a full boss set (or a Fairkeeper's head) gives its wearer that boss's moves. The client sends the power keys
 * ({@link CineNetwork.PowerKey}); here each set's {@link ArmorPower} does the move, its cooldown is kept and told back
 * ({@link CineNetwork.PowerCd}), and its animation is shown to everyone near ({@link CineNetwork.PowerAnim}).
 * <p>
 * What a move strikes is decided here too ({@link #foes}): hostile things, and whatever is fighting the wearer; never the wearer, their
 * pets, the kept they raised, or other players (unless the server allows PvP). Projectiles that belong to a boss's mod and would strike
 * their own caster are marked with {@link #own} and turned aside from the wearer.
 */
public final class Powers {
    public static final int PRIMARY = 0, ULTIMATE = 1, THIRD = 2, FOURTH = 3, SLOTS = 4;
    /** How near a death must be for a set to notice it (Helvar's harvest). */
    public static final double NEAR_DEATH = 16;
    /** On what a move made: whose it is (a UUID). */
    public static final String OWN = "GroidPowerOf";

    private static final Map<String, ArmorPower> POWERS = new HashMap<>();
    /** Sets that are another mod's own armor (the Enforcer's): head, chest, legs, feet item ids. */
    private static final Map<String, net.minecraft.resources.ResourceLocation[]> FOREIGN = new HashMap<>();
    private static final Map<UUID, Use> USES = new HashMap<>();
    private static Field aboveGround;

    private Powers() {}

    /** Called by the boss mod's compat: {@code set} is the armor set's id. */
    public static void register(String set, ArmorPower power) {
        POWERS.put(set, power);
    }

    /** Another mod's own armor set gives powers too: {@code pieces} its head, chest, legs and feet item ids. */
    public static void register(String set, ArmorPower power, net.minecraft.resources.ResourceLocation... pieces) {
        POWERS.put(set, power);
        FOREIGN.put(set, pieces);
    }

    public static boolean has(String set) {
        return POWERS.containsKey(set);
    }

    @Nullable
    public static ArmorPower get(String set) {
        return POWERS.get(set);
    }

    /** The set a foreign armor piece belongs to (the Enforcer's), or null. */
    @Nullable
    public static String foreignSet(net.minecraft.world.item.Item item) {
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
        for (var e : FOREIGN.entrySet()) for (var piece : e.getValue()) if (piece.equals(id)) return e.getKey();
        return null;
    }

    /** One wearer's state: cooldowns, what is due, scratch for the set's own use. */
    public static final class Use {
        final long[] ready = new long[SLOTS];
        final List<Task> tasks = new ArrayList<>();
        /** The thrusters are lit (the client says). */
        public boolean jet;
        public int jetTicks;
        /** No fall damage before this game time (a leap, a slam, a flight). */
        public long noFallUntil;
        /** The set's own state, by name. */
        public final Map<String, Object> data = new HashMap<>();
        String wornWas = "";
        String loop = "";
        /** The move that began last, and the move whose delayed part is running now (so a blow later in a move is still that move's). */
        public String move = "";
        String running;

        @SuppressWarnings("unchecked")
        public <T> T get(String key) {
            return (T) data.get(key);
        }
    }

    private record Task(long at, Runnable run, String move) {}

    public static Use use(Player p) {
        return USES.computeIfAbsent(p.getUUID(), k -> new Use());
    }

    /** The set whose powers {@code p} has: all four pieces of one set, or a head-only set's head. Empty when none. */
    public static String worn(Player p) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        foreign:
        for (var e : FOREIGN.entrySet()) {
            for (int i = 0; i < 4; i++)
                if (!e.getValue()[i].equals(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(p.getItemBySlot(slots[i]).getItem()))) continue foreign;
            return e.getKey();
        }
        if (!(p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GroidArmorItem head)) return "";
        if (head.set().helmetOnly()) return head.set().power();
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
            if (!(p.getItemBySlot(slot).getItem() instanceof GroidArmorItem a) || a.set() != head.set()) return "";
        return head.set().power();
    }

    @Nullable
    public static ArmorPower power(Player p) {
        return POWERS.get(worn(p));
    }

    // ------------------------------------------------------------------ keys

    /** The wearer pressed a power key. */
    public static void key(ServerPlayer p, int slot) {
        if (slot < 0 || slot >= SLOTS || !p.isAlive() || p.isSpectator() || SceneManager.watching(p)) return;
        ArmorPower power = power(p);
        if (power == null || !power.has(slot)) return;
        Use u = use(p);
        long now = p.level().getGameTime();
        if (now < u.ready[slot]) return;
        String before = u.move;
        u.move = "armor." + look(p) + "." + MoveDamage.SLOTS[slot];
        if (!power.use(p, slot, u)) {
            u.move = before;
            return;
        }
        int cd = power.cooldown(slot);
        u.ready[slot] = now + cd;
        CineNetwork.send(p, new CineNetwork.PowerCd(slot, cd));
    }

    /** The client lit or cut the thrusters. */
    public static void jet(ServerPlayer p, boolean on) {
        ArmorPower power = power(p);
        Use u = use(p);
        boolean was = u.jet;
        u.jet = on && power != null && power.jetpack() && !p.onGround();
        if (u.jet == was) return;
        u.jetTicks = 0;
        if (u.jet) loop(p, power.jetLoop());
        else if (power != null && u.loop.equals(power.jetLoop())) stopLoop(p);
    }

    /** Lets a move change its own cooldown (one that ended early, one that refunds). */
    public static void cooldown(ServerPlayer p, int slot, int ticks) {
        use(p).ready[slot] = p.level().getGameTime() + ticks;
        CineNetwork.send(p, new CineNetwork.PowerCd(slot, ticks));
    }

    // ------------------------------------------------------------------ what moves share

    /** {@code r} runs {@code delay} ticks from now, if the wearer is still alive then. */
    public static void at(ServerPlayer p, int delay, Runnable r) {
        use(p).tasks.add(new Task(p.level().getGameTime() + Math.max(0, delay), r, activeMove(p)));
    }

    /** Plays {@code anim} (player_animation/*.json) on the wearer, for everyone who can see them. */
    public static void anim(ServerPlayer p, String anim) {
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new CineNetwork.PowerAnim(p.getId(), anim));
    }

    /** A looping animation that runs until {@link #stopLoop}. */
    public static void loop(ServerPlayer p, String anim) {
        use(p).loop = anim;
        anim(p, anim);
    }

    public static void stopLoop(ServerPlayer p) {
        Use u = use(p);
        if (u.loop.isEmpty()) return;
        u.loop = "";
        anim(p, "");
    }

    /** A sound by its id (a boss mod's own, "cataclysm:harbinger_laser"), at {@code at}, if the game has it. */
    public static void sound(ServerLevel level, Vec3 at, String id, float volume, float pitch) {
        var s = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation(id));
        if (s != null) level.playSound(null, at.x, at.y, at.z, s, net.minecraft.sounds.SoundSource.PLAYERS, volume, pitch);
    }

    /** A boss mod's own model shown to everyone near as a visual (see {@link CineNetwork.PowerActor}). */
    public static void actor(ServerLevel level, String type, Vec3 from, Vec3 to, float yaw, int still, int move, int life, float scale) {
        var msg = new CineNetwork.PowerActor(type, from, to, yaw, still, move, life, scale);
        for (ServerPlayer o : level.players()) if (o.distanceToSqr(from) < 96 * 96) CineNetwork.send(o, msg);
    }

    /** The ground shakes at {@code at} for everyone near. */
    public static void shake(ServerLevel level, Vec3 at, float radius, float magnitude, int ticks) {
        for (ServerPlayer o : level.players())
            if (o.distanceToSqr(at) < radius * radius * 4) CineNetwork.send(o, new CineNetwork.PowerShake(at, radius, magnitude, ticks));
    }

    /** The move the wearer is in the middle of (its delayed parts count too), by its key in {@link MoveDamage}. */
    public static String activeMove(Player p) {
        Use u = USES.get(p.getUUID());
        return u == null ? "" : u.running != null ? u.running : u.move;
    }

    /** The look of the set worn: its own name (the Paladin's armor is also Orion's and the Paladin of Justice's), else its power's. */
    public static String look(Player p) {
        return p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GroidArmorItem head && worn(p).equals(head.set().power()) ? head.set().id() : worn(p);
    }

    public static java.util.Set<String> ids() {
        return POWERS.keySet();
    }

    private static final String MOVE = "GroidPowerMove", WRITTEN = "GroidPowerWritten";

    /**
     * What a blow of {@code move} comes to for {@code p}: its share of their real hit if the config sets one (a boss weapon's move: of that weapon's real
     * hit, {@link #weaponHit}), else {@code written} as it scales.
     */
    public static float damage(Player p, String move, float written) {
        float pct = MoveDamage.percent(move);
        if (pct < 0) return written * scale(p);
        return pct / 100F * (move.startsWith("weapon.") ? weaponHit(p, move.split("\\.")[1]) : realHit(p));
    }

    /** Marks something a move made (a projectile, a beam) as the wearer's: it never strikes them, and it is that move's. */
    public static <E extends Entity> E own(E e, Player p) {
        e.getPersistentData().putUUID(OWN, p.getUUID());
        e.getPersistentData().putString(MOVE, activeMove(p));
        // what the move wrote into the entity as its damage (Legendary Monsters' blades, shields and daggers all have one): a boss mod's entity
        // deals that plus a share of the target's maximum health, which must not be what is scaled
        try {
            var m = e.getClass().getMethod("getDamage");
            if (m.getReturnType() == float.class) e.getPersistentData().putFloat(WRITTEN, (Float) m.invoke(e));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // an entity with no damage of its own to read: its blows are taken as they come
        }
        return e;
    }

    /** Whom the wearer's moves are for: not themselves, nor theirs, nor (without PvP) other players; hostile, or in a fight with them. */
    public static boolean isFoe(Player p, Entity e) {
        if (!(e instanceof LivingEntity v) || v == p || !v.isAlive() || v instanceof ArmorStand || v.isInvulnerable()) return false;
        if (isAlly(p, v)) return false;
        if (v instanceof Player o) return !o.isCreative() && !o.isSpectator() && p.getServer() != null && p.getServer().isPvpAllowed() && p.canHarmPlayer(o);
        if (v instanceof Enemy) return true;
        return v == p.getLastHurtMob() || v == p.getLastHurtByMob() || (v instanceof net.minecraft.world.entity.Mob m && m.getTarget() == p);
    }

    /** The wearer's own: pets, the kept they raised. */
    public static boolean isAlly(Player p, LivingEntity v) {
        if (v instanceof OwnableEntity o && p.getUUID().equals(o.getOwnerUUID())) return true;
        CompoundTag t = v.getPersistentData();
        return t.hasUUID(OWN) && t.getUUID(OWN).equals(p.getUUID());
    }

    /** The wearer's foes within {@code r} of {@code at} (and {@code up} above and below). */
    public static List<LivingEntity> foes(Player p, Vec3 at, double r, double up) {
        return p.level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, up, r),
                v -> isFoe(p, v) && v.position().subtract(at).horizontalDistance() <= r);
    }

    /** A blow by the wearer's move: counts as theirs (kills, loot, aggro), through the last blow's grace, pushed away from {@code from}. */
    public static boolean hit(Player p, LivingEntity v, float dmg, Vec3 from, double push, double lift) {
        v.invulnerableTime = 0;
        boolean hurt;
        MOVE_HIT = true;   // this blow is a move's, not the wearer's own swing: it must not be taken for how hard they hit
        try {
            hurt = v.hurt(p.damageSources().playerAttack(p), damage(p, activeMove(p), dmg));
        } finally {
            MOVE_HIT = false;
        }
        if (!hurt) return false;
        Vec3 away = v.position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize().scale(push);
        if (push > 0 || lift > 0) {
            v.push(away.x, lift, away.z);
            v.hurtMarked = true;
        }
        return true;
    }

    private static boolean MOVE_HIT;
    private static final String HITS = "GroidPowerHits";
    private static final int HITS_KEPT = 8, HITS_FOR = 20 * 60 * 5;

    /**
     * The wearer's real hit: what their blows actually come to, after every buff, enchantment, affix and critical, since that is what a blow is when it lands
     * (it is read last in line, see {@link #swung}). The middle one of their last few blows in the past five minutes, so one critical or one feeble tap does
     * not move it. A wearer who has struck nothing lately is taken at their attack damage and the enchantments on what they hold.
     */
    public static float realHit(Player p) {
        long now = p.level().getGameTime();
        List<Float> seen = new java.util.ArrayList<>();
        var list = p.getPersistentData().getList(HITS, net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag h = list.getCompound(i);
            if (now - h.getLong("t") < HITS_FOR) seen.add(h.getFloat("a"));
        }
        if (!seen.isEmpty()) {
            java.util.Collections.sort(seen);
            return seen.get(seen.size() / 2);
        }
        var held = p.getMainHandItem();
        return (float) (p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                + net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageBonus(held, net.minecraft.world.entity.MobType.UNDEFINED));
    }

    /**
     * The real hit of a boss weapon ({@code item} its id's path): the middle one of the wearer's last few swings with it in the past five minutes, every buff
     * in them, as {@link #realHit} is for every blow. None lately: their attack damage and the enchantments with it in hand, or their real hit if it is not.
     */
    public static float weaponHit(Player p, String item) {
        long now = p.level().getGameTime();
        List<Float> seen = new java.util.ArrayList<>();
        var list = p.getPersistentData().getList(HITS, net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag h = list.getCompound(i);
            if (now - h.getLong("t") < HITS_FOR && h.getString("w").equals(item)) seen.add(h.getFloat("a"));
        }
        if (!seen.isEmpty()) {
            java.util.Collections.sort(seen);
            return seen.get(seen.size() / 2);
        }
        var held = p.getMainHandItem();
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.getItem());
        if (id == null || !id.getPath().equals(item)) return realHit(p);
        return (float) (p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                + net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageBonus(held, net.minecraft.world.entity.MobType.UNDEFINED));
    }

    /**
     * What a move's written number is, as a share of the wearer's real hit: the numbers in the moves are the damage of a hit of
     * {@link CineConfig#POWER_REFERENCE} (8), so 8 is 100% of a real hit, 18 is 225%, 4 is 50%. A wearer whose real hit is 25 does 25 for an 8,
     * 56 for an 18. Never under a tenth or over {@link CineConfig#POWER_MAX}.
     */
    public static float scale(Player p) {
        if (!CineConfig.POWER_SCALING.get()) return 1F;
        return (float) Math.min(Math.max(0.1, realHit(p) / CineConfig.POWER_REFERENCE.get()), CineConfig.POWER_MAX.get());
    }

    private static boolean ownMove(Entity direct) {
        return direct != null && direct.getPersistentData().hasUUID(OWN);
    }

    /** The wearer's own blows (a swing, an arrow or trident of theirs), last in line so every multiplier is in them: remembered for {@link #realHit}. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void swung(LivingHurtEvent e) {
        if (MOVE_HIT || !(e.getSource().getEntity() instanceof ServerPlayer p) || e.getAmount() <= 0F || e.getEntity() == p) return;
        Entity direct = e.getSource().getDirectEntity();
        boolean swing = e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) && direct == p;
        boolean shot = direct instanceof net.minecraft.world.entity.projectile.Projectile && direct != p && !ownMove(direct);
        if (!swing && !shot) return;
        var list = p.getPersistentData().getList(HITS, net.minecraft.nbt.Tag.TAG_COMPOUND);
        CompoundTag h = new CompoundTag();
        h.putFloat("a", e.getAmount());
        h.putLong("t", p.level().getGameTime());
        // a swing with a boss weapon is also that weapon's real hit (weaponHit)
        if (swing && com.groid.cinematics.gear.weapon.Weapons.art(p.getMainHandItem()) != null) h.putString("w", com.groid.cinematics.gear.weapon.Weapons.id(p.getMainHandItem()).getPath());
        list.add(h);
        while (list.size() > HITS_KEPT) list.remove(0);
        p.getPersistentData().put(HITS, list);
    }

    /** Legendary Monsters' own damage types (its ghosts: the blades, shields, pillars and daggers). */
    private static boolean legendary(net.minecraft.world.damagesource.DamageSource src) {
        return src.typeHolder().unwrapKey().map(k -> k.location().getNamespace().equals("legendary_monsters")).orElse(false);
    }

    /**
     * The moves that are an entity's damage, not {@link #hit}'s (the Paladin's blades, the Harbinger's beams, the Nameless Guardian's blades) scale the
     * same. Legendary Monsters' entities deal their written damage plus 3% of the target's maximum health on every touch (MathUtils.entityBasedHpDamage):
     * that share is taken out, so what is scaled is the move's own number, and an entity that only exists to be seen (written damage 0: the shields,
     * which the move swings for itself) strikes nothing.
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGH)
    public static void scaled(LivingHurtEvent e) {
        if (MOVE_HIT || e.getEntity().level().isClientSide) return;
        var src = e.getSource();
        Entity direct = src.getDirectEntity();
        Player w = null;
        if (direct != null && !(direct instanceof Player) && ownMove(direct)) w = e.getEntity().level().getPlayerByUUID(direct.getPersistentData().getUUID(OWN));
        else if (src.getEntity() instanceof Player pl && !src.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) && POWERS.containsKey(worn(pl))) w = pl;
        if (w == null || !isFoe(w, e.getEntity())) return;
        String move = direct != null && direct.getPersistentData().contains(MOVE) ? direct.getPersistentData().getString(MOVE) : activeMove(w);
        float amount = e.getAmount();
        boolean boss = legendary(src);
        if (direct != null && direct.getPersistentData().contains(WRITTEN)) amount = direct.getPersistentData().getFloat(WRITTEN);
        else if (boss) amount = Math.max(0F, amount - e.getEntity().getMaxHealth() * 0.03F);
        if (boss && amount <= 0.05F) {
            e.setCanceled(true);
            return;
        }
        e.setAmount(damage(w, move, amount));
    }

    /** What the wearer is aiming at within {@code range}: a foe under the crosshair (generously), else null. */
    @Nullable
    public static LivingEntity aimed(Player p, double range) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        Vec3 end = eye.add(look.scale(range));
        HitResult block = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, new AABB(eye, end).inflate(1.5), e -> isFoe(p, e), 0);
        if (hit != null) return (LivingEntity) hit.getEntity();
        // nothing on the line: the nearest foe in a narrow cone round it
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity v : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), e -> isFoe(p, e) && p.hasLineOfSight(e))) {
            Vec3 to = v.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > range || to.normalize().dot(look) < 0.96) continue;
            if (d < bestD) {
                bestD = d;
                best = v;
            }
        }
        return best;
    }

    /** Where the wearer is aiming within {@code range}: the block (or air) under the crosshair. */
    public static Vec3 aimPoint(Player p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getViewVector(1).scale(range));
        HitResult block = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return block.getType() == HitResult.Type.MISS ? end : block.getLocation();
    }

    /** The floor at or below {@code at} (within 12 blocks), or {@code at} if there is none. */
    public static Vec3 floor(ServerLevel level, Vec3 at) {
        HitResult r = level.clip(new ClipContext(at.add(0, 1.5, 0), at.add(0, -12, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
        return r.getType() == HitResult.Type.MISS ? at : r.getLocation();
    }

    // ------------------------------------------------------------------ events

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        Use u = USES.get(p.getUUID());
        String worn = worn(p);
        ArmorPower power = POWERS.get(worn);
        if (u == null && power == null) return;
        if (u == null) u = use(p);
        long now = p.level().getGameTime();
        if (!worn.equals(u.wornWas)) {
            // took the set off (or put on another): what was running stops, and the client's cooldowns are told afresh
            u.wornWas = worn;
            u.jet = false;
            stopLoop(p);
            for (int s = 0; s < SLOTS; s++) CineNetwork.send(p, new CineNetwork.PowerCd(s, (int) Math.max(0, u.ready[s] - now)));
        }
        for (int i = 0; i < u.tasks.size(); ) {
            Task t = u.tasks.get(i);
            if (now >= t.at) {
                u.tasks.remove(i);
                if (p.isAlive()) {
                    u.running = t.move;
                    try {
                        t.run.run();
                    } finally {
                        u.running = null;
                    }
                }
            } else i++;
        }
        if (!p.isAlive()) u.tasks.clear();
        if (u.jet) {
            u.jetTicks++;
            p.fallDistance = 0;
            noKick(p);
            if (p.onGround() && u.jetTicks > 4) jet(p, false);
        }
        if (power != null && p.isAlive()) power.tick(p, u);
    }

    /** While a move holds the wearer in the air, the server must not think them a cheat. */
    public static void noKick(ServerPlayer p) {
        try {
            if (aboveGround == null) aboveGround = ObfuscationReflectionHelper.findField(net.minecraft.server.network.ServerGamePacketListenerImpl.class, "f_9737_");
            aboveGround.setInt(p.connection, 0);
        } catch (Exception ignored) {
            // a different server: it may kick for floating, nothing worse
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        for (ServerPlayer p : level.players()) {
            if (p == dead || p.distanceToSqr(dead) > NEAR_DEATH * NEAR_DEATH) continue;
            ArmorPower power = power(p);
            if (power != null) power.nearbyDeath(p, dead, use(p));
        }
    }

    /** A move's own projectiles and beams turn aside from their wearer and the wearer's allies. */
    @SubscribeEvent
    public static void attacked(LivingAttackEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide) return;
        Entity direct = e.getSource().getDirectEntity();
        UUID owner = direct != null && direct.getPersistentData().hasUUID(OWN) ? direct.getPersistentData().getUUID(OWN) : null;
        // a boss mod's working that names the wearer as its source outright (the Paladin's blades): their own are spared it
        if (owner == null && e.getSource().getEntity() instanceof Player w && !e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                && POWERS.containsKey(worn(w)) && (isAlly(w, v) || v instanceof Player && !isFoe(w, v))) {
            e.setCanceled(true);
            return;
        }
        // Legendary Monsters' moves (the blades, shields, pillars, daggers) strike for their written damage plus 3% of the target's maximum health and leave Soul
        // Fracture on it (20% off its maximum health a stack): against a boss that is a share of its health, not damage. The wearer's moves do not: the mod's
        // hit is cancelled before it lands (so it applies nothing) and the move's own written damage, scaled, is struck in its place.
        if (legendary(e.getSource()) && !MOVE_HIT) {
            Player w = e.getSource().getEntity() instanceof Player pl && (direct == pl || ownMove(direct)) ? pl
                    : direct != null && ownMove(direct) ? v.level().getPlayerByUUID(direct.getPersistentData().getUUID(OWN)) : null;
            if (w != null && POWERS.containsKey(worn(w)) && isFoe(w, v)) {
                float amount = direct != null && direct.getPersistentData().contains(WRITTEN) ? direct.getPersistentData().getFloat(WRITTEN)
                        : Math.max(0F, e.getAmount() - v.getMaxHealth() * 0.03F);
                String move = direct != null && direct.getPersistentData().contains(MOVE) ? direct.getPersistentData().getString(MOVE) : activeMove(w);
                e.setCanceled(true);
                if (amount > 0.05F) {
                    MOVE_HIT = true;
                    try {
                        v.hurt(w.damageSources().playerAttack(w), damage(w, move, amount));
                    } finally {
                        MOVE_HIT = false;
                    }
                }
                return;
            }
        }
        if (owner == null) return;
        Player p = v.level().getPlayerByUUID(owner);
        if (v.getUUID().equals(owner) || p != null && !isFoe(p, v) && (v instanceof Player || isAlly(p, v))) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ArmorPower power = power(p);
        if (power == null) return;
        float to = power.hurt(p, e.getSource(), e.getAmount(), use(p));
        if (to <= 0) e.setCanceled(true);
        else e.setAmount(to);
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Use u = USES.get(p.getUUID());
        if (u != null && (u.jet || p.level().getGameTime() < u.noFallUntil)) e.setCanceled(true);
    }

    /** What a wearer raised never turns on them, or on another of theirs. */
    @SubscribeEvent
    public static void retarget(LivingChangeTargetEvent e) {
        CompoundTag t = e.getEntity().getPersistentData();
        if (!t.hasUUID(OWN) || e.getNewTarget() == null) return;
        UUID owner = t.getUUID(OWN);
        LivingEntity to = e.getNewTarget();
        if (to.getUUID().equals(owner) || to instanceof Player || to.getPersistentData().hasUUID(OWN) && to.getPersistentData().getUUID(OWN).equals(owner))
            e.setCanceled(true);
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent e) {
        USES.remove(e.getEntity().getUUID());
    }

    /** A move that keeps a foe still for a while: no motion, no AI, until it ends. */
    public static void hold(LivingEntity v, int ticks) {
        v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, false));
    }

}
