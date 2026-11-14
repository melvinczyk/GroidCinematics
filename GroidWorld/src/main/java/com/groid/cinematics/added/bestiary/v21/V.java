/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.MapCodec$MapCodecCodec
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.inventory.InventoryScreen
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobType
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.RangedAttribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ArmorItem$Type
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Rarity
 *  net.minecraft.world.item.enchantment.EnchantmentHelper
 *  net.minecraft.world.level.saveddata.SavedData
 *  net.minecraft.world.level.storage.DimensionDataStorage
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.groid.cinematics.added.bestiary.v21;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraftforge.registries.ForgeRegistries;

public final class V {
    private static float pendingDamage;
    private static float pendingSpeed;
    public static final DeferredRegister<Attribute> ATTRIBUTES;
    public static final DeferredHolder<Attribute, Attribute> SCALE;
    public static final TagKey<Item> MEAT;

    private V() {
    }

    public static UUID uuid(Object id) {
        if (id instanceof UUID) {
            UUID u = (UUID)id;
            return u;
        }
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static AttributeModifier modifier(ResourceLocation id, double amount, AttributeModifier.Operation op) {
        return new AttributeModifier(V.uuid(id), id.toString(), amount, op);
    }

    public static Optional<ItemStack> parseStack(Object registries, CompoundTag tag) {
        ItemStack s = ItemStack.of((CompoundTag)tag);
        return s.isEmpty() ? Optional.empty() : Optional.of(s);
    }

    public static Optional<ItemStack> parseStack(Object registries, Tag tag) {
        Optional<ItemStack> optional;
        if (tag instanceof CompoundTag) {
            CompoundTag c = (CompoundTag)tag;
            optional = V.parseStack(registries, c);
        } else {
            optional = Optional.empty();
        }
        return optional;
    }

    public static void replaceModifier(AttributeInstance a, AttributeModifier m) {
        a.removeModifier(m.getId());
        a.addPermanentModifier(m);
    }

    public static ItemStack parseOptional(Object registries, CompoundTag tag) {
        return ItemStack.of((CompoundTag)tag);
    }

    public static <T extends SavedData> T computeIfAbsent(DimensionDataStorage storage, Factory<T> f, String name) {
        return storage.computeIfAbsent(tag -> f.load().apply(tag, (HolderLookup.Provider)null), f.make(), name);
    }

    public static <T extends SavedData> T get(DimensionDataStorage storage, Factory<T> f, String name) {
        return (T)storage.get(tag -> (SavedData)f.load().apply((CompoundTag)tag, (HolderLookup.Provider)null), name);
    }

    public static Rarity pending(float damage, float speed) {
        pendingDamage = damage;
        pendingSpeed = speed;
        return Rarity.EPIC;
    }

    public static float pendingDamage() {
        return pendingDamage;
    }

    public static float pendingSpeed() {
        return pendingSpeed;
    }

    public static void renderEntity(GuiGraphics g, int x1, int y1, int x2, int y2, int scale, float yOffset, float mx, float my, LivingEntity e) {
        int cx = (x1 + x2) / 2;
        int by = y2 - Math.round(yOffset * (float)scale * e.getBbHeight());
        g.enableScissor(x1, y1, x2, y2);
        InventoryScreen.renderEntityInInventoryFollowsMouse((GuiGraphics)g, (int)cx, (int)by, (int)scale, (float)((float)cx - mx), (float)((float)by - (float)scale * e.getBbHeight() * 0.8f - my), (LivingEntity)e);
        g.disableScissor();
    }

    public static <T> MapCodec<T> mapCodec(Codec<T> c) {
        return ((MapCodec.MapCodecCodec)c).codec();
    }

    public static EquipmentSlot slotForHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    public static ResourceLocation lootKey(ResourceLocation id) {
        return id;
    }

    public static void ignite(Entity e, float seconds) {
        e.setSecondsOnFire(Math.round(seconds));
    }

    public static int durability(ArmorItem.Type type, int factor) {
        int[] base = new int[]{13, 15, 16, 11};
        return base[switch (type) {
            default -> throw new IncompatibleClassChangeError();
            case HELMET -> 3;
            case CHESTPLATE -> 2;
            case LEGGINGS -> 1;
            case BOOTS -> 0;
        }] * factor;
    }

    public static float modifyDamage(Object level, ItemStack weapon, Entity target, DamageSource src, float dmg) {
        if (target instanceof LivingEntity) {
            LivingEntity l = (LivingEntity)target;
            return dmg + EnchantmentHelper.getDamageBonus((ItemStack)weapon, (MobType)l.getMobType());
        }
        return dmg;
    }

    public static boolean effectIs(MobEffect effect, Object what) {
        if (what instanceof ResourceLocation) {
            ResourceLocation id = (ResourceLocation)what;
            return id.equals(ForgeRegistries.MOB_EFFECTS.getKey(effect));
        }
        if (what instanceof Supplier) {
            Supplier s = (Supplier)what;
            return s.get() == effect;
        }
        return what == effect;
    }

    public static MobEffect effect(MobEffect e) {
        return e;
    }

    public static MobEffect effect(Supplier<? extends MobEffect> e) {
        return e.get();
    }

    public static void consume(ItemStack stack, int n, LivingEntity who) {
        block3: {
            block2: {
                if (!(who instanceof Player)) break block2;
                Player p = (Player)who;
                if (p.getAbilities().instabuild) break block3;
            }
            stack.shrink(n);
        }
    }

    public static void updateTransient(AttributeInstance a, AttributeModifier m) {
        a.removeModifier(m.getId());
        a.addTransientModifier(m);
    }

    static {
        ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, "bestiary");
        SCALE = ATTRIBUTES.register("scale", () -> new RangedAttribute("attribute.name.generic.scale", 1.0, 0.0625, 16.0).setSyncable(true));
        MEAT = TagKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)new ResourceLocation("minecraft", "meat"));
    }

    public record Factory<T extends SavedData>(Supplier<T> make, BiFunction<CompoundTag, HolderLookup.Provider, T> load, Object fixer) {
    }

    public static final class NoRegister {
        public void register(Object bus) {
        }
    }
}

