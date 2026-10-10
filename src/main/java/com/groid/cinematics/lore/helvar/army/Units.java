package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.lore.helvar.Bearers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/**
 * Helvar's host, one unit at a time. Every unit is undead: his castle's own soldiers in our bodies (geckolib.host: the Legionary, Archer,
 * Standard-Bearer, Dirge Drummer, Scroll Binder, Soul Clerk, Cavalier), soul zombies and their mutant, the Charred Knights (Builder
 * warriors he burned into his service) and the Withered Beast. Each is made by registry name, so a missing mod only drops that unit
 * (or falls back to another undead of his: never anything that is not his).
 */
public final class Units {
    public static final String HOST = "GroidHost", KIND = "GroidUnit";
    public static final String T_BEAST = "groid_beast", T_CLERK = "groid_clerk", T_STANDARD = "groid_standard";
    public static final String LEGIONARY = "groidcinematics:kept_legionary", ARCHER = "groidcinematics:kept_archer", STANDARD = "groidcinematics:standard_bearer",
            DRUMMER = "groidcinematics:dirge_drummer", BINDER = "groidcinematics:scroll_binder", CLERK = "groidcinematics:soul_clerk",
            CAVALIER = "groidcinematics:kept_cavalier", SOUL_ZOMBIE = "groidcinematics:soul_zombie", SOUL_MUTANT = "groidcinematics:mutant_soul_zombie", SOUL_SKELETON = "groidcinematics:mutant_soul_skeleton",
            MUTANT_KNIGHT = "groidcinematics:mutant_soul_knight", CHARRED_KNIGHT = "groidcinematics:charred_knight", CHARRED_REVENANT = "groidcinematics:charred_revenant", BANNER = "groidcinematics:war_banner";
    private static final String BFB_KNIGHT = "block_factorys_bosses:soul_knight_wither_skeleton", BFB_SKELETON = "block_factorys_bosses:soul_skeleton";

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

    private static final UUID PACE_ID = new UUID(0x48454C564150L, 1);
    /** Beyond this far from its quarry a unit marches at {@link #PACE_FAR} of its speed; it closes up to full speed by {@link #PACE_NEAR}. */
    public static final double PACE_FAR_DIST = 55, PACE_NEAR_DIST = 18, PACE_FAR = 0.5;

    /** The march pace: an army comes on at a walk from afar and only breaks into its full speed when the fight is close, so it never just arrives. */
    public static void pace(Mob m, double dist) {
        var inst = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (inst == null) return;
        double f = dist >= PACE_FAR_DIST ? PACE_FAR : dist <= PACE_NEAR_DIST ? 1 : 1 - (1 - PACE_FAR) * (dist - PACE_NEAR_DIST) / (PACE_FAR_DIST - PACE_NEAR_DIST);
        var old = inst.getModifier(PACE_ID);
        if (old != null) {
            if (Math.abs(old.getAmount() - (f - 1)) < 0.02) return;
            inst.removeModifier(PACE_ID);
        }
        if (f < 0.99) inst.addTransientModifier(new AttributeModifier(PACE_ID, "helvar_pace", f - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    public static void add(Mob m, Attribute a, double amount) {
        var inst = m.getAttribute(a);
        UUID id = new UUID(0x48454C564153L, a.getDescriptionId().hashCode());
        if (inst != null && inst.getModifier(id) == null) inst.addPermanentModifier(new AttributeModifier(id, "helvar_host_flat", amount, AttributeModifier.Operation.ADDITION));
    }

    public static boolean exists(String id) {
        return ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(id));
    }

    /** A mob of this id at {@code at}, finalized as the host's (it rises out of the ground if it can). Not yet in the world. */
    public static Mob make(ServerLevel level, String id, BlockPos at) {
        var key = new ResourceLocation(id);
        // the registry is defaulted (a missing id would give a pig): only what is really there
        var type = ForgeRegistries.ENTITY_TYPES.containsKey(key) ? ForgeRegistries.ENTITY_TYPES.getValue(key) : null;
        if (type == null || !(type.create(level) instanceof Mob m)) return null;
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360F, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
        m.setPersistenceRequired();
        return m;
    }

    public static void tag(Mob m, UUID host, String kind) {
        m.getPersistentData().putString(HOST, host.toString());
        m.getPersistentData().putString(KIND, kind);
    }

    /** One unit of {@code kind} for host (or camp) {@code host}: tagged, teamed, healthy; not yet added to the world. */
    public static Mob unit(ServerLevel level, String kind, BlockPos at, UUID host) {
        Mob m = switch (kind) {
            case "legionary" -> first(level, at, LEGIONARY, BFB_KNIGHT, "minecraft:wither_skeleton");
            case "archer" -> first(level, at, ARCHER, BFB_SKELETON, "minecraft:skeleton");
            case "standard" -> first(level, at, STANDARD, BFB_KNIGHT, "minecraft:wither_skeleton");
            case "drummer" -> first(level, at, DRUMMER);
            case "binder" -> first(level, at, BINDER);
            case "clerk" -> first(level, at, CLERK);
            case "cav" -> first(level, at, CAVALIER);
            case "zombie" -> first(level, at, SOUL_ZOMBIE, "minecraft:husk");
            case "mutant" -> first(level, at, SOUL_MUTANT);
            case "mknight" -> first(level, at, MUTANT_KNIGHT, SOUL_MUTANT);
            case "ossuary" -> first(level, at, SOUL_SKELETON, SOUL_MUTANT);
            case "charred" -> first(level, at, CHARRED_KNIGHT);
            case "revenant" -> first(level, at, CHARRED_REVENANT);
            case "beast" -> first(level, at, HostEntities.BEAST.toString());
            case "bearer" -> bearer(level, at);
            case "banner" -> first(level, at, BANNER);
            default -> null;
        };
        if (m == null) return null;
        if (m.getType().getDescriptionId().startsWith("entity.minecraft.") && !kind.equals("bearer")) dressFallback(m);
        m.setHealth(m.getMaxHealth());
        tag(m, host, kind);
        switch (kind) {
            case "standard" -> {
                m.setCustomName(net.minecraft.network.chat.Component.literal("Standard-Bearer of Helvar").withStyle(ChatFormatting.AQUA));
                m.setCustomNameVisible(true);
                if (!(m instanceof HostEntities.Acts)) {                  // a stand-in body: his banner and the planted Standard's look are drawn on it
                    team(m, T_STANDARD);
                    Bearers.raise(m);
                    m.getPersistentData().putBoolean("GroidNoEscort", true);
                }
            }
            case "clerk" -> team(m, T_CLERK);                              // ClerkFx: the ledger floating beside it
            case "beast" -> team(m, T_BEAST);
            default -> {}
        }
        return m;
    }

    private static Mob first(ServerLevel level, BlockPos at, String... ids) {
        for (String id : ids) {
            Mob m = make(level, id, at);
            if (m != null) return m;
        }
        return null;
    }

    /** Without our bodies (no GeckoLib) his castle's knights stand in; without those, wither skeletons in netherite. */
    private static void dressFallback(Mob m) {
        if (m.getType() == net.minecraft.world.entity.EntityType.WITHER_SKELETON) {
            m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            m.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        }
        scale(m, Attributes.MAX_HEALTH, 0.8);
        add(m, Attributes.ARMOR, 6);
    }

    /** A bearer of his banner (the same as the lone ones in the world), toughened. */
    private static Mob bearer(ServerLevel level, BlockPos at) {
        Mob m = make(level, level.random.nextBoolean() ? "minecraft:wither_skeleton" : "minecraft:zombie", at);
        if (m == null) return null;
        Bearers.raise(m);
        m.getPersistentData().putBoolean("GroidNoEscort", true);          // the host brings its own
        return m;
    }
}
