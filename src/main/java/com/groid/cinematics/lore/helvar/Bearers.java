package com.groid.cinematics.lore.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Helvar's standard-bearers: now and then an undead mob walks out of the dark with his banner (the closed eye) on its back. It is tougher,
 * empowers the undead near it, and raises more of the kept to fight beside it. When it falls, its soul puffs away, so does everything it
 * raised, and the fall is written in the ledger on the screen of whoever is near.
 */
public final class Bearers {
    public static final String TAG = "GroidBanner", KEPT = "GroidKept", KEPT_UNTIL = "GroidKeptUntil";
    private static final UUID HEALTH = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1101"), DAMAGE = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1102"), ARMOR = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1104"),
            SPEED = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1105"), FOLLOW = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1106"),
            KB = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1107"), ARMOR2 = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1108");
    private static final int MAX_KEPT = 6;

    /** Entity types that may carry the banner (only those installed matter). */
    private static final Set<String> HOSTS = Set.of(
            "minecraft:zombie", "minecraft:skeleton", "minecraft:wither_skeleton", "minecraft:husk", "minecraft:stray", "minecraft:zombie_villager",
            "mutantmonsters:mutant_zombie", "mutantmonsters:mutant_skeleton", "mutantmore:mutant_wither_skeleton", "mutantmore:mutant_husk",
            "mutantmore:mutant_jungle_zombie", "mutantmore:mutant_frozen_zombie", "legendary_monsters:beheaded_knight", "legendary_monsters:resurrected_knight",
            "cataclysm:aptrgangr");

    private static final Set<Mob> BEARERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Mob> KEPT_SET = Collections.newSetFromMap(new WeakHashMap<>());

    private Bearers() {}

    private static String id(LivingEntity e) {
        ResourceLocation k = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        return k == null ? "" : k.toString();
    }

    public static boolean isBearer(LivingEntity e) {
        return e.getPersistentData().getBoolean(TAG);
    }

    @SubscribeEvent
    public static void spawned(MobSpawnEvent.FinalizeSpawn e) {
        MobSpawnType t = e.getSpawnType();
        if (t != MobSpawnType.NATURAL && t != MobSpawnType.CHUNK_GENERATION && t != MobSpawnType.STRUCTURE) return;
        Mob m = e.getEntity();
        if (!CineConfig.ENABLED.get() || e.getLevel().getDifficulty() == Difficulty.PEACEFUL || !HOSTS.contains(id(m))) return;
        if (m.level().dimension() != Level.OVERWORLD && m.level().dimension() != Level.NETHER) return;          // the Overworld and the Nether only
        double chance = CineConfig.BANNER_CHANCE.get() * (m.level().dimension() == Level.NETHER ? CineConfig.BANNER_NETHER_MULT.get() : 1);
        if (chance <= 0 || m.getRandom().nextDouble() >= chance) return;
        raise(m);
    }

    /** Gives the mob the banner: tougher, and marked for the client. */
    public static void raise(Mob m) {
        raise(m, 0);
    }

    /**
     * {@code amp} 1: his envoy (a rogue soul), drawn larger. Both are <b>sent to kill</b>: they are far tougher, faster, see from far, and every
     * blow they land drinks 5% of the victim's maximum health past armour and keeps a piece of it ({@link Brand}) until they fall.
     */
    public static void raise(Mob m, int amp) {
        m.getPersistentData().putBoolean(TAG, true);
        join(m, amp);
        dress(m);
        boost(m, HEALTH, Attributes.MAX_HEALTH, amp > 0 ? CineConfig.ENVOY_HEALTH.get() - 1 : CineConfig.BANNER_HEALTH.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        boost(m, DAMAGE, Attributes.ATTACK_DAMAGE, amp > 0 ? CineConfig.ENVOY_DAMAGE.get() : CineConfig.BANNER_DAMAGE.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        boost(m, SPEED, Attributes.MOVEMENT_SPEED, amp > 0 ? CineConfig.ENVOY_SPEED.get() : 0.1, AttributeModifier.Operation.MULTIPLY_BASE);
        boost(m, FOLLOW, Attributes.FOLLOW_RANGE, 40, AttributeModifier.Operation.ADDITION);
        boost(m, KB, Attributes.KNOCKBACK_RESISTANCE, amp > 0 ? CineConfig.ENVOY_KNOCKBACK_RESIST.get() : 0.5, AttributeModifier.Operation.ADDITION);
        if (amp > 0) boost(m, ARMOR2, Attributes.ARMOR, CineConfig.ENVOY_ARMOR.get(), AttributeModifier.Operation.ADDITION);
        m.setHealth(m.getMaxHealth());
        com.groid.cinematics.lore.helvar.army.SoulBlows.mark(m);
        m.getPersistentData().putFloat(com.groid.cinematics.lore.helvar.army.SoulBlows.DRINK, amp > 0 ? CineConfig.ENVOY_DRAIN.get().floatValue() : CineConfig.HOST_DRAIN.get().floatValue());
        m.getPersistentData().putFloat("GroidBrandHp", amp > 0 ? 4F : 2F);
        if (amp > 0) m.getPersistentData().putBoolean("GroidNoEscort", true);       // an envoy raises its echoes in its reckonings (Elite), not on a timer
        BEARERS.add(m);
        Elite.track(m, amp);
    }

    private static void boost(Mob m, UUID id, net.minecraft.world.entity.ai.attributes.Attribute a, double amount, AttributeModifier.Operation op) {
        var inst = m.getAttribute(a);
        if (inst != null && inst.getModifier(id) == null) inst.addPermanentModifier(new AttributeModifier(id, "helvar_banner", amount, op));
    }

    public static final String TEAM_BEARER = "groid_banner", TEAM_ENVOY = "groid_kept";

    /**
     * Marks the mob for every client: mob effects are not sent to other clients, but a scoreboard team's members are, so the banner's
     * bearers (and his envoys, whose team also colours their glow) are told apart by team.
     */
    public static void join(Mob m, int amp) {
        var sb = m.level().getScoreboard();
        String name = amp > 0 ? TEAM_ENVOY : TEAM_BEARER;
        var t = sb.getPlayerTeam(name);
        if (t == null) {
            t = sb.addPlayerTeam(name);
            t.setColor(amp > 0 ? net.minecraft.ChatFormatting.AQUA : net.minecraft.ChatFormatting.DARK_AQUA);
        }
        if (sb.getPlayersTeam(m.getStringUUID()) != t) sb.addPlayerToTeam(m.getStringUUID(), t);
    }

    /** Helvar's own knight armour (and sword) on the vanilla zombies and skeletons that carry his banner; never dropped. */
    private static void dress(Mob m) {
        String id = id(m);
        boolean sword = id.equals("minecraft:zombie") || id.equals("minecraft:husk") || id.equals("minecraft:wither_skeleton") || id.equals("minecraft:zombie_villager");
        if (!id.startsWith("minecraft:") || id.equals("minecraft:zombie_villager")) return;
        String[] items = {"knight_helmet", "knight_chestplate", "knight_leggings", "knight_boots"};
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) equip(m, slots[i], items[i]);
        if (sword) {
            m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD));
            m.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0F);
        }
        var armor = m.getAttribute(Attributes.ARMOR);
        if (armor != null && armor.getModifier(ARMOR) == null) armor.addPermanentModifier(new AttributeModifier(ARMOR, "helvar_banner", 8, AttributeModifier.Operation.ADDITION));
    }

    private static void equip(Mob m, net.minecraft.world.entity.EquipmentSlot slot, String item) {
        var it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("block_factorys_bosses", item));
        if (it == null || it == net.minecraft.world.item.Items.AIR) return;
        m.setItemSlot(slot, new net.minecraft.world.item.ItemStack(it));
        m.setDropChance(slot, 0F);
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof Mob m)) return;
        if (isBearer(m)) {
            BEARERS.add(m);
            Elite.track(m, m.getPersistentData().getBoolean(RogueSummon.TAG) ? 1 : 0);
            if (m.getTeam() == null) join(m, m.getPersistentData().getBoolean(RogueSummon.TAG) ? 1 : 0);
        }
        if (m.getPersistentData().contains(KEPT_UNTIL)) KEPT_SET.add(m);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Mob m : new ArrayList<>(BEARERS)) {
            if (m.isRemoved() || !m.isAlive()) { BEARERS.remove(m); continue; }
            if (m.tickCount % 40 != 7 || !(m.level() instanceof ServerLevel level)) continue;
            Player p = m.getTarget() instanceof Player t && t.isAlive() ? t : level.getNearestPlayer(m, 28);
            if (p == null || p.isSpectator() || !p.isAlive()) continue;
            empower(level, m);
            long now = level.getGameTime();
            if (!m.getPersistentData().getBoolean("GroidNoEscort") && now >= m.getPersistentData().getLong("GroidNextRaise") && m.distanceToSqr(p) < 28 * 28) {
                if (raiseKept(level, m, p)) m.getPersistentData().putLong("GroidNextRaise", now + 20 * (18 + m.getRandom().nextInt(10)));
            }
            String me = m.getUUID().toString();
            for (Mob k : KEPT_SET) if (k.isAlive() && me.equals(k.getPersistentData().getString("GroidKeptBy")) && k.getTarget() == null) hunt(k, p);
        }
        for (Mob m : new ArrayList<>(KEPT_SET)) {
            if (m.isRemoved() || !m.isAlive()) { KEPT_SET.remove(m); continue; }
            if (m.level() instanceof ServerLevel level && level.getGameTime() >= m.getPersistentData().getLong(KEPT_UNTIL)) puff(level, m);
        }
    }

    /** The bearer's presence: undead near it hit harder and take less. */
    private static void empower(ServerLevel level, Mob bearer) {
        for (Mob o : level.getEntitiesOfClass(Mob.class, bearer.getBoundingBox().inflate(10, 4, 10), o -> o != bearer && o.getMobType() == MobType.UNDEAD && o.isAlive())) {
            o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, false));
            o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0, true, false));
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, bearer.getX(), bearer.getY() + bearer.getBbHeight() + 0.4, bearer.getZ(), 3, 0.2, 0.1, 0.2, 0.01);
    }

        /** Summoner Scrolls' own undead summons (their spectral look and all); vanilla undead if that mod is missing. */
    private static final String[] ESCORT_TYPES = {"summonerscrolls:zombie_summon", "summonerscrolls:skeleton_summon", "summonerscrolls:husk_summon",
            "summonerscrolls:stray_summon", "summonerscrolls:zombie_summon"};
    private static final String[] ESCORT_FALLBACK = {"minecraft:zombie", "minecraft:skeleton", "minecraft:husk", "minecraft:stray", "minecraft:zombie"};

    /** The scroll: the bearer's five (spectral undead from Summoner Scrolls) are raised round it, and raised again as they fall. */
    private static boolean raiseKept(ServerLevel level, Mob bearer, Player target) {
        UUID me = bearer.getUUID();
        long mine = KEPT_SET.stream().filter(k -> k.isAlive() && me.toString().equals(k.getPersistentData().getString("GroidKeptBy"))).count();
        int n = (int) (CineConfig.BANNER_ESCORT.get() - mine);
        if (n <= 0) return false;
        int made = 0;
        for (int i = 0; i < n; i++) {
            ResourceLocation id = new ResourceLocation(ESCORT_TYPES[(int) ((mine + i) % ESCORT_TYPES.length)]);
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.containsKey(id) ? ForgeRegistries.ENTITY_TYPES.getValue(id)
                    : ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(ESCORT_FALLBACK[(int) ((mine + i) % ESCORT_FALLBACK.length)]));
            if (type == null || !(type.create(level) instanceof Mob k)) continue;
            double a = bearer.getRandom().nextDouble() * Math.PI * 2, r = 2 + bearer.getRandom().nextDouble() * 2.5;
            BlockPos at = BlockPos.containing(bearer.getX() + Math.cos(a) * r, bearer.getY(), bearer.getZ() + Math.sin(a) * r);
            if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty() || !level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) at = bearer.blockPosition();
            k.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, bearer.getRandom().nextFloat() * 360F, 0);
            k.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null, null);
            k.getPersistentData().putBoolean(KEPT, true);
            k.getPersistentData().putString("GroidKeptBy", me.toString());
            k.getPersistentData().putLong(KEPT_UNTIL, level.getGameTime() + 20L * CineConfig.BANNER_ESCORT_SECONDS.get());
            k.setPersistenceRequired();
            level.addFreshEntity(k);
            KEPT_SET.add(k);
            hunt(k, target);
            level.sendParticles(ParticleTypes.SOUL, k.getX(), k.getY() + 0.2, k.getZ(), 14, 0.3, 0.1, 0.3, 0.06);
            made++;
        }
        if (made > 0) {
            level.playSound(null, bearer.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 0.8F, 0.6F);
            level.sendParticles(ParticleTypes.ENCHANT, bearer.getX(), bearer.getY() + 1, bearer.getZ(), 30, 0.6, 0.8, 0.6, 0.4);
        }
        return made > 0;
    }

    /**
     * One of the kept raised by {@code owner} (a Scroll Binder reading, a bearer's escort): a Summoner Scrolls undead echo (vanilla undead
     * if that mod is missing) that rises at {@code at}, hunts {@code target}, gives nothing when it falls, puffs away after {@code life}
     * ticks or when its owner dies. Returns it (already in the world), or null.
     */
    public static Mob raiseEcho(ServerLevel level, Mob owner, net.minecraft.world.entity.LivingEntity target, int which, BlockPos at, int life) {
        ResourceLocation id = new ResourceLocation(ESCORT_TYPES[Math.floorMod(which, ESCORT_TYPES.length)]);
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.containsKey(id) ? ForgeRegistries.ENTITY_TYPES.getValue(id)
                : ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(ESCORT_FALLBACK[Math.floorMod(which, ESCORT_FALLBACK.length)]));
        if (type == null || !(type.create(level) instanceof Mob k)) return null;
        k.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360F, 0);
        k.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null, null);
        k.getPersistentData().putBoolean(KEPT, true);
        k.getPersistentData().putString("GroidKeptBy", owner.getUUID().toString());
        k.getPersistentData().putLong(KEPT_UNTIL, level.getGameTime() + life);
        k.setPersistenceRequired();
        level.addFreshEntity(k);
        KEPT_SET.add(k);
        if (target instanceof Player p) hunt(k, p);
        else if (target != null) k.setTarget(target);
        level.sendParticles(ParticleTypes.SOUL, k.getX(), k.getY() + 0.2, k.getZ(), 14, 0.3, 0.1, 0.3, 0.06);
        return k;
    }

    /** Puffs away everything {@code owner} raised (its echoes go with it). */
    public static void releaseEchoes(ServerLevel level, Mob owner) {
        String me = owner.getUUID().toString();
        for (Mob k : new ArrayList<>(KEPT_SET)) if (me.equals(k.getPersistentData().getString("GroidKeptBy")) && k.isAlive()) puff(level, k);
    }

    public static int echoes(Mob owner) {
        String me = owner.getUUID().toString();
        return (int) KEPT_SET.stream().filter(k -> k.isAlive() && me.equals(k.getPersistentData().getString("GroidKeptBy"))).count();
    }

    /** Sends a raised soul at the player (Summoner Scrolls' summons are owner-bound: they are told who to hunt). */
    public static void hunt(Mob k, Player target) {
        if (target == null) return;
        k.setTarget(target);
        if (k instanceof net.minecraft.world.entity.NeutralMob nm) {
            nm.setPersistentAngerTarget(target.getUUID());
            nm.setRemainingPersistentAngerTime(600);
        }
    }

    private static void puff(ServerLevel level, Mob m) {
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 14, 0.25, 0.4, 0.25, 0.07);
        KEPT_SET.remove(m);
        m.discard();
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel level)) return;
        if (isBearer(m)) {
            var team = level.getScoreboard().getPlayersTeam(m.getStringUUID());
            if (team != null) level.getScoreboard().removePlayerFromTeam(m.getStringUUID(), team);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 28, 0.35, 0.7, 0.35, 0.09);
            level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.7F);
            String me = m.getUUID().toString();
            for (Mob k : new ArrayList<>(KEPT_SET)) if (me.equals(k.getPersistentData().getString("GroidKeptBy")) && k.isAlive()) puff(level, k);
            if (!m.getPersistentData().getBoolean(RogueSummon.TAG)) ledger(level, m, CineNetwork.LedgerWrite.BEARER);
        }
    }

    /** Writes a fall in the ledger on the screen of every player near it ({@code kind}: CineNetwork.LedgerWrite.KEPT / ROGUE / BEARER). */
    public static void ledger(ServerLevel level, LivingEntity m, int kind) {
        com.groid.cinematics.lore.helvar.eye.Dawn.kept(level);
        for (ServerPlayer p : level.players())
            if (!p.isSpectator() && p.distanceToSqr(m) < 48 * 48) CineNetwork.send(p, new CineNetwork.LedgerWrite(m.getType().getDescriptionId(), m.getX(), m.getY(), m.getZ(), kind));
    }

    /** The kept hunt players only: nothing of Helvar's turns on its own side (Summoner Scrolls' summons would take the bearer for an enemy). */
    @SubscribeEvent
    public static void retarget(net.minecraftforge.event.entity.living.LivingChangeTargetEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(KEPT) && !(e.getNewTarget() instanceof Player)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void noFriendlyFire(net.minecraftforge.event.entity.living.LivingAttackEvent e) {
        var src = e.getSource().getEntity();
        if (src == null) return;
        boolean theirs = src.getPersistentData().getBoolean(KEPT) || src.getPersistentData().getBoolean(TAG);
        if (theirs && !(e.getEntity() instanceof Player)) e.setCanceled(true);
        if (e.getEntity().getPersistentData().getBoolean(KEPT) && !(src instanceof Player)) e.setCanceled(true);
    }

    /** Raised souls leave nothing behind (no farming the banner), and no experience. */
    @SubscribeEvent
    public static void noLoot(LivingDropsEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(KEPT)) e.getDrops().clear();
    }

    @SubscribeEvent
    public static void noXp(LivingExperienceDropEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(KEPT)) e.setDroppedExperience(0);
    }
}
