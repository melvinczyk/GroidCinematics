package com.groid.cinematics.trophy;

import com.groid.cinematics.GroidCinematics;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** A broken trophy drops still marked ({@link Solo}, {@link Owner}): ours and Twilight Forest's (whose loot tables copy nothing). data/groidcinematics/loot_modifiers/trophy_solo.json. */
public class TrophySoloLoot extends LootModifier {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, GroidCinematics.MOD_ID);
    private static final Codec<TrophySoloLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, TrophySoloLoot::new));

    static {
        SERIALIZERS.register("trophy_solo", () -> CODEC);
    }

    public TrophySoloLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        BlockEntity be = ctx.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        Solo solo = Solo.of(be);
        Owner owner = Owner.of(be);
        if (solo == null && owner == null) return loot;
        for (ItemStack st : loot)
            if (st.getItem() == be.getBlockState().getBlock().asItem() && Trophies.ofItem(st.getItem()) != null) {
                if (solo != null) solo.mark(st);
                if (owner != null) owner.mark(st);
            }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
