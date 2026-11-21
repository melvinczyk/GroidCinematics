package com.groid.cinematics.memory;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Far-out chests can hold a memory orb of their dimension's tier: Overworld past {@code orbFarOverworld} blocks from the origin, the Nether past
 * {@code orbFarNether}, the End past {@code orbFarEnd}. Only chest loot tables count. data/groidcinematics/loot_modifiers/orb_loot.json.
 */
public class OrbLoot extends LootModifier {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, GroidCinematics.MOD_ID);
    private static final Codec<OrbLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, OrbLoot::new));

    static {
        SERIALIZERS.register("orb_loot", () -> CODEC);
    }

    public OrbLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    static int far(OrbTier t) {
        return switch (t) {
            case ARTIFACT -> CineConfig.ORB_FAR_OVERWORLD.get();
            case HEIRLOOM -> CineConfig.ORB_FAR_NETHER.get();
            case ESOTERIC -> CineConfig.ORB_FAR_END.get();
        };
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!ctx.getQueriedLootTableId().getPath().startsWith("chests/")) return loot;
        Vec3 at = ctx.getParamOrNull(LootContextParams.ORIGIN);
        OrbTier tier = OrbTier.of(ctx.getLevel().dimension());
        if (at == null || tier == null) return loot;
        double d = Math.sqrt(at.x * at.x + at.z * at.z);
        if (d < far(tier) || ctx.getRandom().nextDouble() >= CineConfig.ORB_CHEST_CHANCE.get() || !Unlock.open(ctx.getLevel().getServer())) return loot;
        loot.add(Orbs.roll(tier, ctx.getRandom(), d));
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
