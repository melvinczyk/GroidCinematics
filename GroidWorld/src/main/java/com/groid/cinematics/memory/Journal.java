package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.fml.ModList;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The player's own body, kept on disk while they are in a memory: inventory (armour, offhand), curios, every attribute modifier (the skill tree's
 * included), the base of the big combat attributes, effects, health, food and experience, plus where they stood. The file is written <b>before</b>
 * anything is taken off them and removed only after everything is back; if the server dies in between, {@link #restore} puts it all back at their
 * next login. {@code world/groidcinematics/memory/<uuid>.nbt}.
 */
final class Journal {
    private static final Attribute[] BASES = {Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.ARMOR,
            Attributes.ARMOR_TOUGHNESS, Attributes.ATTACK_SPEED, Attributes.KNOCKBACK_RESISTANCE};

    private Journal() {}

    private static File file(MinecraftServer server, UUID id) {
        return server.getWorldPath(LevelResource.ROOT).resolve("groidcinematics/memory/" + id + ".nbt").toFile();
    }

    static boolean exists(ServerPlayer p) {
        return file(p.server, p.getUUID()).exists();
    }

    /** Writes the journal. False if it could not be written (then nothing may be taken off the player). */
    static boolean save(ServerPlayer p, OrbTier tier, boolean unquiet, @javax.annotation.Nullable CompoundTag orb) {
        return save(p, tier, unquiet, orb, false);
    }

    /**
     * {@code own}: the player keeps their own body (a memory boss, docs/delve/MEMORY_HALL.md): only where they stood and the orb are written, and {@link #restore} puts
     * nothing back, so what they spent in the fight stays spent and nothing is doubled.
     */
    static boolean save(ServerPlayer p, OrbTier tier, boolean unquiet, @javax.annotation.Nullable CompoundTag orb, boolean own) {
        CompoundTag t = new CompoundTag();
        if (own) {
            t.putBoolean("own", true);
            return where(p, t, tier, unquiet, orb);
        }
        body(p, t);
        return where(p, t, tier, unquiet, orb);
    }

    /** The player's body into {@code t}: inventory, curios, attribute modifiers and bases, effects, health, food, experience. */
    private static void body(ServerPlayer p, CompoundTag t) {
        t.put("inventory", p.getInventory().save(new ListTag()));
        t.put("curios", Curios.save(p));
        ListTag mods = new ListTag();
        for (Attribute a : BuiltInRegistries.ATTRIBUTE) {
            AttributeInstance in = p.getAttribute(a);
            if (in == null) continue;
            ListTag perm = in.save().getList("Modifiers", Tag.TAG_COMPOUND);
            for (AttributeModifier m : in.getModifiers()) {
                CompoundTag c = new CompoundTag();
                c.putString("attribute", BuiltInRegistries.ATTRIBUTE.getKey(a).toString());
                c.put("modifier", m.save());
                boolean isPerm = false;
                for (Tag x : perm) if (x instanceof CompoundTag ct && m.getId().equals(ct.hasUUID("UUID") ? ct.getUUID("UUID") : null)) isPerm = true;
                c.putBoolean("permanent", isPerm);
                mods.add(c);
            }
        }
        t.put("modifiers", mods);
        CompoundTag bases = new CompoundTag();
        for (Attribute a : BASES) {
            AttributeInstance in = p.getAttribute(a);
            if (in != null) bases.putDouble(BuiltInRegistries.ATTRIBUTE.getKey(a).toString(), in.getBaseValue());
        }
        t.put("bases", bases);
        ListTag fx = new ListTag();
        for (MobEffectInstance e : p.getActiveEffects()) fx.add(e.save(new CompoundTag()));
        t.put("effects", fx);
        t.putFloat("health", p.getHealth());
        t.putFloat("absorption", p.getAbsorptionAmount());
        t.putInt("slot", p.getInventory().selected);
        t.putInt("food", p.getFoodData().getFoodLevel());
        t.putFloat("saturation", p.getFoodData().getSaturationLevel());
        t.putInt("xpLevel", p.experienceLevel);
        t.putFloat("xpProgress", p.experienceProgress);
        t.putInt("xpTotal", p.totalExperience);
    }

    /**
     * The player leaves the Memory Hall (where they kept their own body) for a run that strips them: the hall's journal keeps where they first stood and the orb,
     * and now holds their body too, so the run's end puts everything back.
     */
    static boolean promote(ServerPlayer p) {
        File f = file(p.server, p.getUUID());
        try {
            CompoundTag t = NbtIo.readCompressed(f);
            t.remove("own");
            body(p, t);
            t.putBoolean("refund", true);
            NbtIo.writeCompressed(t, f);
            return true;
        } catch (IOException e) {
            GroidCinematics.LOG.error("[memory] cannot promote {}'s journal", p.getGameProfile().getName(), e);
            return false;
        }
    }

    /** Where they stood and what the orb was, then the file. */
    private static boolean where(ServerPlayer p, CompoundTag t, OrbTier tier, boolean unquiet, @javax.annotation.Nullable CompoundTag orb) {
        t.putString("dim", p.level().dimension().location().toString());
        t.putDouble("x", p.getX());
        t.putDouble("y", p.getY());
        t.putDouble("z", p.getZ());
        t.putFloat("yRot", p.getYRot());
        t.putFloat("xRot", p.getXRot());
        t.putString("tier", tier.id);
        t.putBoolean("unquiet", unquiet);
        if (orb != null) t.put("orb", orb.copy());                    // a refund gives the orb back with its Pact and facet
        t.putBoolean("refund", true);                                 // until the run ends well or is lost fairly, the orb is owed back
        try {
            File f = file(p.server, p.getUUID());
            f.getParentFile().mkdirs();                                   // only a run makes the folder: a world that never uses one never has it
            NbtIo.writeCompressed(t, f);
            return true;
        } catch (IOException e) {
            GroidCinematics.LOG.error("[memory] cannot write {}'s journal", p.getGameProfile().getName(), e);
            return false;
        }
    }

    /** Takes everything off the player (the journal is already written): they stand in the memory with nothing but what the kit gives. */
    static void strip(ServerPlayer p) {
        p.getInventory().clearContent();
        Curios.clear(p);
        for (Attribute a : BuiltInRegistries.ATTRIBUTE) {
            AttributeInstance in = p.getAttribute(a);
            if (in == null) continue;
            for (AttributeModifier m : new ArrayList<>(in.getModifiers())) in.removeModifier(m.getId());
        }
        var defaults = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier(net.minecraft.world.entity.EntityType.PLAYER);
        for (Attribute a : BASES) {
            AttributeInstance in = p.getAttribute(a);
            if (in != null) in.setBaseValue(defaults.hasAttribute(a) ? defaults.getBaseValue(a) : a.getDefaultValue());     // the player's own default (attack damage 1, not the attribute's 2)
        }
        p.removeAllEffects();
        p.setAbsorptionAmount(0);
        p.clearFire();
        p.fallDistance = 0;
        p.experienceLevel = 0;
        p.experienceProgress = 0;
        p.totalExperience = 0;
        p.connection.send(new ClientboundSetExperiencePacket(0, 0, 0));
    }

    /**
     * Puts everything back and removes the file. Returns the journal (for where they stood, and whether the orb is owed), or null if there is none.
     */
    static CompoundTag restore(ServerPlayer p) {
        File f = file(p.server, p.getUUID());
        if (!f.exists()) return null;
        CompoundTag t;
        try {
            t = NbtIo.readCompressed(f);
        } catch (IOException e) {
            GroidCinematics.LOG.error("[memory] cannot read {}'s journal; kept at {}", p.getGameProfile().getName(), f, e);
            return null;
        }
        if (t.getBoolean("own")) {                                                          // they kept their own body: nothing to put back
            f.delete();
            return t;
        }
        p.getInventory().clearContent();
        p.getInventory().load(t.getList("inventory", Tag.TAG_COMPOUND));
        Curios.clear(p);
        Curios.restore(p, t.getList("curios", Tag.TAG_COMPOUND));
        for (Attribute a : BuiltInRegistries.ATTRIBUTE) {
            AttributeInstance in = p.getAttribute(a);
            if (in == null) continue;
            for (AttributeModifier m : new ArrayList<>(in.getModifiers())) in.removeModifier(m.getId());
        }
        for (Tag x : t.getList("modifiers", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Attribute a = BuiltInRegistries.ATTRIBUTE.get(new ResourceLocation(c.getString("attribute")));
            AttributeInstance in = a == null ? null : p.getAttribute(a);
            AttributeModifier m = AttributeModifier.load(c.getCompound("modifier"));
            if (in == null || m == null || in.hasModifier(m)) continue;
            if (c.getBoolean("permanent")) in.addPermanentModifier(m);
            else in.addTransientModifier(m);
        }
        CompoundTag bases = t.getCompound("bases");
        for (String k : bases.getAllKeys()) {
            Attribute a = BuiltInRegistries.ATTRIBUTE.get(new ResourceLocation(k));
            AttributeInstance in = a == null ? null : p.getAttribute(a);
            if (in != null) in.setBaseValue(bases.getDouble(k));
        }
        p.removeAllEffects();
        for (Tag x : t.getList("effects", Tag.TAG_COMPOUND)) {
            MobEffectInstance e = MobEffectInstance.load((CompoundTag) x);
            if (e != null) p.addEffect(e);
        }
        p.setHealth(Math.min(t.getFloat("health"), p.getMaxHealth()));
        p.setAbsorptionAmount(t.getFloat("absorption"));
        p.getInventory().selected = Math.max(0, Math.min(8, t.getInt("slot")));
        p.getFoodData().setFoodLevel(t.getInt("food"));
        p.getFoodData().setSaturation(t.getFloat("saturation"));
        p.experienceLevel = t.getInt("xpLevel");
        p.experienceProgress = t.getFloat("xpProgress");
        p.totalExperience = t.getInt("xpTotal");
        p.connection.send(new ClientboundSetExperiencePacket(p.experienceProgress, p.totalExperience, p.experienceLevel));
        p.inventoryMenu.broadcastChanges();
        f.delete();
        return t;
    }

    /** The orb is not owed (the run was won or fairly lost): rewrites the journal's flag. */
    static void settle(ServerPlayer p) {
        File f = file(p.server, p.getUUID());
        try {
            CompoundTag t = NbtIo.readCompressed(f);
            t.putBoolean("refund", false);
            NbtIo.writeCompressed(t, f);
        } catch (IOException e) {
            GroidCinematics.LOG.warn("[memory] cannot settle {}'s journal", p.getGameProfile().getName(), e);
        }
    }

    /** An orb laid on a Memory Hall shrine: owed back (as it was) until a paying win spends it. */
    static void stake(ServerPlayer p, OrbTier tier, boolean unquiet, @javax.annotation.Nullable CompoundTag orb) {
        File f = file(p.server, p.getUUID());
        try {
            CompoundTag t = NbtIo.readCompressed(f);
            t.putString("tier", tier.id);
            t.putBoolean("unquiet", unquiet);
            t.remove("orb");
            if (orb != null) t.put("orb", orb.copy());
            t.putBoolean("refund", true);
            NbtIo.writeCompressed(t, f);
        } catch (IOException e) {
            GroidCinematics.LOG.warn("[memory] cannot stake {}'s orb", p.getGameProfile().getName(), e);
        }
    }

    static ResourceKey<Level> dim(CompoundTag t) {
        return ResourceKey.create(Registries.DIMENSION, new ResourceLocation(t.getString("dim")));
    }

    /** Curios (compile only; used only when installed): the worn and cosmetic stacks of every slot. */
    private static final class Curios {
        static final boolean ON = ModList.get().isLoaded("curios");

        static ListTag save(ServerPlayer p) {
            ListTag out = new ListTag();
            if (!ON) return out;
            try {
                var inv = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).resolve().orElse(null);
                if (inv == null) return out;
                for (var e : inv.getCurios().entrySet()) {
                    var h = e.getValue();
                    for (int i = 0; i < h.getSlots(); i++) {
                        put(out, e.getKey(), i, false, h.getStacks().getStackInSlot(i));
                        put(out, e.getKey(), i, true, h.getCosmeticStacks().getStackInSlot(i));
                    }
                }
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[memory] curios not journaled: {}", e.toString());
            }
            return out;
        }

        private static void put(ListTag out, String id, int slot, boolean cosmetic, ItemStack s) {
            if (s.isEmpty()) return;
            CompoundTag c = new CompoundTag();
            c.putString("id", id);
            c.putInt("slot", slot);
            c.putBoolean("cosmetic", cosmetic);
            c.put("stack", s.save(new CompoundTag()));
            out.add(c);
        }

        static void clear(ServerPlayer p) {
            if (!ON) return;
            try {
                var inv = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).resolve().orElse(null);
                if (inv == null) return;
                for (var e : inv.getCurios().entrySet()) {
                    var h = e.getValue();
                    for (int i = 0; i < h.getSlots(); i++) {
                        h.getStacks().setStackInSlot(i, ItemStack.EMPTY);
                        h.getCosmeticStacks().setStackInSlot(i, ItemStack.EMPTY);
                    }
                }
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[memory] curios not cleared: {}", e.toString());
            }
        }

        static void restore(ServerPlayer p, ListTag in) {
            if (!ON || in.isEmpty()) return;
            try {
                var inv = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).resolve().orElse(null);
                if (inv == null) return;
                for (Tag x : in) {
                    CompoundTag c = (CompoundTag) x;
                    var h = inv.getStacksHandler(c.getString("id")).orElse(null);
                    ItemStack s = ItemStack.of(c.getCompound("stack"));
                    if (h == null || c.getInt("slot") >= h.getSlots()) {
                        if (!p.getInventory().add(s)) p.drop(s, false);       // a slot the pack no longer has: the item is never lost
                        continue;
                    }
                    try {
                        (c.getBoolean("cosmetic") ? h.getCosmeticStacks() : h.getStacks()).setStackInSlot(c.getInt("slot"), s);
                    } catch (Throwable e) {
                        if (!p.getInventory().add(s)) p.drop(s, false);
                        throw e;
                    }
                }
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[memory] curios not restored: {}", e.toString());
            }
        }
    }
}
