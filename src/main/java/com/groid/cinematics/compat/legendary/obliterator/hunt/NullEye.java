package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The <b>Null Eye</b>: a Watcher's blind lens. Hold it up for three seconds and the Obliterator's Mark on you drops by one. No longer dropped (the Mark
 * now comes down by killing Wandering Eyes and Seeker Drones); kept registered so the ones already in worlds still work.
 */
public final class NullEye extends Item {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    public static final RegistryObject<Item> ITEM = ITEMS.register("null_eye", () -> new NullEye(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    private static final int CHANNEL = 60;

    private NullEye(Properties props) {
        super(props);
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (Mark.get(p) <= 0) {
            if (!level.isClientSide) p.displayClientMessage(Component.literal("Nothing is looking for you."), true);
            return InteractionResultHolder.fail(stack);
        }
        p.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return CHANNEL;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity who, ItemStack stack, int remaining) {
        if (level.isClientSide || remaining % 10 != 0) return;
        level.playSound(null, who.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.6F, 0.6F + 0.8F * (CHANNEL - remaining) / CHANNEL);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        if (!level.isClientSide && who instanceof ServerPlayer p) {
            int now = Mark.add(p, -1);
            level.playSound(null, p.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 0.8F, 1.4F);
            p.displayClientMessage(Component.literal(now == 0 ? "The Mark is gone." : "The Mark weakens (" + now + ")."), true);
            if (!p.getAbilities().instabuild) stack.shrink(1);
        }
        return stack;
    }
}
