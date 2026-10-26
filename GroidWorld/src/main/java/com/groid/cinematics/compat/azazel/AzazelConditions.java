package com.groid.cinematics.compat.azazel;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegisterEvent;

/**
 * What the ledger ({@link AzazelLedger}) is read by in data, so a datapack can hold Fallen Gems and Affixes' extra rarities, gems and
 * endgame craft back until the Divine Chariot has fallen, with no code:
 * <ul>
 * <li>a <b>loot condition</b>, checked each time a table is rolled: {@code {"condition": "groidcinematics:ledger", "flag": "chariot_dead"}}
 *     in a loot table's or a global loot modifier's {@code conditions};</li>
 * <li>a <b>recipe / data condition</b> (Forge's {@code conditions}), checked when data loads, so it needs a {@code /reload} after the
 *     flag is set: {@code {"type": "groidcinematics:ledger", "flag": "chariot_dead"}}.</li>
 * </ul>
 * Unset (a new world) both are false, so gated content stays out until the Chariot dies; this mod adds none of the content itself.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AzazelConditions {
    public static final ResourceLocation ID = GroidCinematics.id("ledger");
    public static final LootItemConditionType LOOT = new LootItemConditionType(new LootSerializer());

    private AzazelConditions() {}

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.LOOT_CONDITION_TYPE, h -> h.register(ID, LOOT));
    }

    @SubscribeEvent
    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> CraftingHelper.register(new DataSerializer()));
    }

    /** {@code flag}: set in the ledger. */
    public record Loot(String flag) implements LootItemCondition {
        @Override
        public LootItemConditionType getType() {
            return LOOT;
        }

        @Override
        public boolean test(LootContext ctx) {
            var server = ctx.getLevel().getServer();
            return server != null && AzazelLedger.has(server, flag);
        }
    }

    private static final class LootSerializer implements Serializer<Loot> {
        @Override
        public void serialize(JsonObject json, Loot value, JsonSerializationContext ctx) {
            json.addProperty("flag", value.flag());
        }

        @Override
        public Loot deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return new Loot(GsonHelper.getAsString(json, "flag", AzazelLedger.CHARIOT_DEAD));
        }
    }

    public record Data(String flag) implements ICondition {
        @Override
        public ResourceLocation getID() {
            return ID;
        }

        @Override
        public boolean test(IContext context) {
            return AzazelLedger.cached(flag);
        }
    }

    private static final class DataSerializer implements IConditionSerializer<Data> {
        @Override
        public void write(JsonObject json, Data value) {
            json.addProperty("flag", value.flag());
        }

        @Override
        public Data read(JsonObject json) {
            return new Data(GsonHelper.getAsString(json, "flag", AzazelLedger.CHARIOT_DEAD));
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
