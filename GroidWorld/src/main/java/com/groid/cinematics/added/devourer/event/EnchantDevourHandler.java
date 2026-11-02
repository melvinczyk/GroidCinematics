package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.event.DogForcedTickHandler;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

public final class EnchantDevourHandler {
    private static final String DEVOURED_TAG = "DogDevoured";
    private static final float RARITY_STEPS = 3.0f;
    private static final Map<UUID, Long> NEXT_DEVOUR = new HashMap<UUID, Long>();
    private static final int SWEEP_INTERVAL_TICKS = 40;

    private EnchantDevourHandler() {
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        Player player;
        block7: {
            block6: {
                LivingEntity livingEntity;
                if (!((Boolean)DogConfig.COMMON.enchantDevourEnabled.get()).booleanValue() || !((livingEntity = event.getEntity()) instanceof Player)) break block6;
                player = (Player)livingEntity;
                if (!player.level().isClientSide) break block7;
            }
            return;
        }
        DamageSource source = event.getSource();
        if (!(source.is(ModDamageTypes.DEVOUR) || source.is(ModDamageTypes.LASER) || source.is(ModDamageTypes.FIREBALL))) {
            return;
        }
        Entity entity = source.getEntity();
        if (!(entity instanceof DevourerHeadEntity)) {
            return;
        }
        DevourerHeadEntity head = (DevourerHeadEntity)entity;
        long now = player.level().getGameTime();
        Long next = NEXT_DEVOUR.get(player.getUUID());
        if (next != null && now < next) {
            return;
        }
        NEXT_DEVOUR.put(player.getUUID(), now + (long)((Integer)DogConfig.COMMON.enchantDevourCooldownSeconds.get()).intValue() * 20L);
        EnchantDevourHandler.devour(head, player);
    }

    private static void devour(DevourerHeadEntity head, Player player) {
        RandomSource random = head.getRandom();
        ArrayList<ItemStack> candidates = new ArrayList<ItemStack>();
        for (ItemStack stack : player.getAllSlots()) {
            if (stack.isEmpty() || EnchantmentHelper.getEnchantments((ItemStack)stack).isEmpty()) continue;
            candidates.add(stack);
        }
        if (candidates.isEmpty()) {
            return;
        }
        ItemStack stack = (ItemStack)candidates.get(random.nextInt(candidates.size()));
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments((ItemStack)stack);
        ArrayList<Enchantment> takeable = new ArrayList<Enchantment>();
        for (Map.Entry<Enchantment, Integer> entry2 : enchantments.entrySet()) {
            if (((Enchantment)entry2.getKey()).isCurse() || (Integer)entry2.getValue() <= 0) continue;
            takeable.add((Enchantment)entry2.getKey());
        }
        if (takeable.isEmpty()) {
            return;
        }
        CompoundTag debt = stack.hasTag() ? stack.getTag().getCompound(DEVOURED_TAG) : new CompoundTag();
        float healPercent = 0.0f;
        Enchantment last = null;
        int taken = Math.min((Integer)DogConfig.COMMON.enchantDevourCount.get(), takeable.size());
        for (int i = 0; i < taken; ++i) {
            Enchantment enchantment = (Enchantment)takeable.remove(random.nextInt(takeable.size()));
            ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
            if (id == null) continue;
            enchantments.put(enchantment, (Integer)enchantments.get(enchantment) - 1);
            debt.putInt(id.toString(), debt.getInt(id.toString()) + 1);
            healPercent += EnchantDevourHandler.healPercentFor(enchantment);
            last = enchantment;
        }
        if (last == null) {
            return;
        }
        enchantments.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
        EnchantmentHelper.setEnchantments((Map)enchantments, (ItemStack)stack);
        if (!((Boolean)DogConfig.COMMON.enchantDevourPermanent.get()).booleanValue()) {
            stack.getOrCreateTag().put(DEVOURED_TAG, (Tag)debt);
        }
        head.heal(head.getMaxHealth() * healPercent * 0.01f);
        player.displayClientMessage((Component)Component.translatable((String)"dog.enchant_devoured", (Object[])new Object[]{Component.translatable((String)last.getDescriptionId())}), true);
    }

    private static float healPercentFor(Enchantment enchantment) {
        float min = ((Double)DogConfig.COMMON.enchantDevourHealMinPercent.get()).floatValue();
        float max = ((Double)DogConfig.COMMON.enchantDevourHealMaxPercent.get()).floatValue();
        float t = Mth.clamp((float)((float)enchantment.getRarity().ordinal() / 3.0f), (float)0.0f, (float)1.0f);
        return Mth.lerp((float)t, (float)min, (float)max);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide || ((Boolean)DogConfig.COMMON.enchantDevourPermanent.get()).booleanValue()) {
            return;
        }
        Player player = event.player;
        if (player.tickCount % 40 != 0) {
            return;
        }
        if (DogForcedTickHandler.hasLiveHead((ResourceKey<Level>)player.level().dimension())) {
            return;
        }
        EnchantDevourHandler.sweep(player);
    }

    public static void restoreAll(MinecraftServer server) {
        if (((Boolean)DogConfig.COMMON.enchantDevourPermanent.get()).booleanValue()) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            EnchantDevourHandler.sweep((Player)player);
        }
    }

    private static void sweep(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            EnchantDevourHandler.restore(stack);
        }
        for (ItemStack stack : player.getInventory().armor) {
            EnchantDevourHandler.restore(stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            EnchantDevourHandler.restore(stack);
        }
    }

    private static void restore(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(DEVOURED_TAG)) {
            return;
        }
        CompoundTag debt = tag.getCompound(DEVOURED_TAG);
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments((ItemStack)stack);
        for (String key : debt.getAllKeys()) {
            Enchantment enchantment = (Enchantment)ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(key));
            if (enchantment == null) continue;
            enchantments.merge(enchantment, debt.getInt(key), Integer::sum);
        }
        EnchantmentHelper.setEnchantments((Map)enchantments, (ItemStack)stack);
        tag.remove(DEVOURED_TAG);
        if (tag.isEmpty()) {
            stack.setTag(null);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        NEXT_DEVOUR.remove(event.getEntity().getUUID());
    }
}

