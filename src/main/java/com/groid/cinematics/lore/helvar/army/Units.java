package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.lore.helvar.Bearers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/** Helvar's host, one unit at a time: what each is made of, how hard it hits, and the team that tells every client what it is. */
public final class Units {
    public static final String HOST = "GroidHost", KIND = "GroidUnit";
    public static final String T_CAV = "groid_cav", T_BEAST = "groid_beast", T_CLERK = "groid_clerk", T_STANDARD = "groid_standard";
    private static final String KNIGHT = "block_factorys_bosses:soul_knight_wither_skeleton", SOUL_SKELETON = "block_factorys_bosses:soul_skeleton";

    private Units() {}

    /** Puts the mob in one of Helvar's teams (members are what every client knows it by). */
    public static void team(Mob m, String name) {
        var sb = m.level().getScoreboard();
        var t = sb.getPlayerTeam(name);
        if (t == null) {
            t = sb.addPlayerTeam(name);
            t.setColor(ChatFormatting.DARK_AQUA);
        }
        if (sb.getPlayersTeam(m.getStringUUID()) != t) sb.addPlayerToTeam(m.getStringUUID(), t);
    }

    /** Multiplies an attribute (+100% is double); a fixed id per attribute so it is only ever added once. */
    public static void scale(Mob m, Attribute a, double plusFraction) {
        var inst = m.getAttribute(a);
        UUID id = new UUID(0x48454C564152L, a.getDescriptionId().hashCode());
        if (inst != null && inst.getModifier(id) == null) inst.addPermanentModifier(new AttributeModifier(id, "helvar_host", plusFraction, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    public static void add(Mob m, Attribute a, double amount) {
        var inst = m.getAttribute(a);
        UUID id = new UUID(0x48454C564153L, a.getDescriptionId().hashCode());
        if (inst != null && inst.getModifier(id) == null) inst.addPermanentModifier(new AttributeModifier(id, "helvar_host_flat", amount, AttributeModifier.Operation.ADDITION));
    }

    private static void heal(Mob m) {
        m.setHealth(m.getMaxHealth());
    }

    private static Mob make(ServerLevel level, String id, BlockPos at, MobSpawnType how) {
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
        if (type == null || !(type.create(level) instanceof Mob m)) return null;
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360F, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), how, null, null);
        m.setPersistenceRequired();
        return m;
    }

    private static void tag(Mob m, UUID host, String kind) {
        m.getPersistentData().putString(HOST, host.toString());
        m.getPersistentData().putString(KIND, kind);
        Units.scale(m, Attributes.FOLLOW_RANGE, 1.5);
    }

    /** One of his Wither Knights (Block Factory's own, Helvar's), or a wither skeleton in netherite if that mod is missing. */
    public static Mob knight(ServerLevel level, BlockPos at, UUID host) {
        Mob m = make(level, KNIGHT, at, MobSpawnType.EVENT);
        if (m == null) {
            m = make(level, "minecraft:wither_skeleton", at, MobSpawnType.EVENT);
            if (m == null) return null;
            m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            m.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        }
        scale(m, Attributes.MAX_HEALTH, 0.8);
        add(m, Attributes.ARMOR, 6);
        scale(m, Attributes.ATTACK_DAMAGE, 0.5);
        heal(m);
        tag(m, host, "knight");
        return m;
    }

    public static Mob soulSkeleton(ServerLevel level, BlockPos at, UUID host) {
        Mob m = make(level, SOUL_SKELETON, at, MobSpawnType.EVENT);
        if (m == null) m = make(level, "minecraft:skeleton", at, MobSpawnType.EVENT);
        if (m == null) return null;
        scale(m, Attributes.MAX_HEALTH, 0.8);
        heal(m);
        tag(m, host, "archer");
        return m;
    }

    /** A bearer of his banner (the same as the lone ones in the world), toughened. */
    public static Mob bearer(ServerLevel level, BlockPos at, UUID host) {
        Mob m = make(level, level.random.nextBoolean() ? "minecraft:wither_skeleton" : "minecraft:zombie", at, MobSpawnType.EVENT);
        if (m == null) return null;
        Bearers.raise(m);
        m.getPersistentData().putBoolean("GroidNoEscort", true);          // the host brings its own
        tag(m, host, "bearer");
        return m;
    }

    /** The Standard-Bearer: a Wither Knight of the line with the great banner, three times the man. Killing him breaks the host. */
    public static Mob standardBearer(ServerLevel level, BlockPos at, UUID host) {
        Mob m = knight(level, at, host);
        if (m == null) return null;
        Bearers.raise(m);
        m.getPersistentData().putBoolean("GroidNoEscort", true);
        scale(m, Attributes.MAX_HEALTH, 2.0);
        add(m, Attributes.ARMOR, 6);
        heal(m);
        m.setCustomName(net.minecraft.network.chat.Component.literal("Standard-Bearer of Helvar").withStyle(ChatFormatting.AQUA));
        m.setCustomNameVisible(true);
        tag(m, host, "standard");
        return m;
    }

    /** The Cavalier's mount: a skeleton horse made fast, hostile and unshakeable; the rider is a Wither Knight. Returns the mount (or null). */
    public static AbstractHorse cavalier(ServerLevel level, BlockPos at, UUID host) {
        return cavalier(level, at, host, null);
    }

    /** {@code camp}: the Standard's id when it is a garrison's (tagged before it joins the world, so it is never taken for a stray). */
    public static AbstractHorse cavalier(ServerLevel level, BlockPos at, UUID host, String camp) {
        var type = EntityType.SKELETON_HORSE;
        var horse = type.create(level);
        if (horse == null) return null;
        horse.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360F, 0);
        horse.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
        horse.setTamed(true);
        horse.setPersistenceRequired();
        horse.goalSelector.removeAllGoals(g -> true);                  // it goes where it is sent, and is never frightened or bucks its rider
        horse.targetSelector.removeAllGoals(g -> true);
        scale(horse, Attributes.MAX_HEALTH, 2.2);
        add(horse, Attributes.ARMOR, 8);
        scale(horse, Attributes.MOVEMENT_SPEED, 1.1);
        scale(horse, Attributes.KNOCKBACK_RESISTANCE, 0.5);
        horse.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.8);
        heal(horse);
        tag(horse, host, "cav");
        if (camp != null) horse.getPersistentData().putString("GroidCamp", camp);
        team(horse, T_CAV);
        Mob rider = knight(level, at, host);
        if (rider == null) return horse;
        rider.getPersistentData().putString(KIND, "cav_rider");
        if (camp != null) rider.getPersistentData().putString("GroidCamp", camp);
        level.addFreshEntity(horse);
        level.addFreshEntity(rider);
        rider.startRiding(horse, true);
        return horse;
    }

    /** The Withered Beast: a ravager four times over, drawn dark, that roars the wither out of the air. */
    public static Mob beast(ServerLevel level, BlockPos at, UUID host) {
        Mob m = make(level, "minecraft:ravager", at, MobSpawnType.EVENT);
        if (m == null) return null;
        scale(m, Attributes.MAX_HEALTH, 3.0);
        scale(m, Attributes.ATTACK_DAMAGE, 1.4);
        add(m, Attributes.ARMOR, 10);
        m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        heal(m);
        m.setCustomName(net.minecraft.network.chat.Component.literal("Withered Beast").withStyle(ChatFormatting.DARK_AQUA));
        tag(m, host, "beast");
        team(m, T_BEAST);
        return m;
    }

    /** The Soul Clerk: an evoker in Helvar's black, with his ledger beside it; it enters the living, and what it takes feeds the host. */
    public static Mob clerk(ServerLevel level, BlockPos at, UUID host) {
        Mob m = make(level, "minecraft:evoker", at, MobSpawnType.EVENT);
        if (m == null) return null;
        scale(m, Attributes.MAX_HEALTH, 5.0);
        add(m, Attributes.ARMOR, 6);
        heal(m);
        m.setCustomName(net.minecraft.network.chat.Component.literal("Soul Clerk").withStyle(ChatFormatting.DARK_AQUA));
        tag(m, host, "clerk");
        team(m, T_CLERK);
        return m;
    }
}
