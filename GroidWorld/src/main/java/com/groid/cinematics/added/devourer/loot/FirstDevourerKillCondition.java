package com.groid.cinematics.added.devourer.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.groid.cinematics.added.devourer.registry.ModLoot;
import com.groid.cinematics.added.devourer.world.DevourerWorldData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public class FirstDevourerKillCondition
implements LootItemCondition {
    public static final FirstDevourerKillCondition INSTANCE = new FirstDevourerKillCondition();

    private FirstDevourerKillCondition() {
    }

    public LootItemConditionType getType() {
        return (LootItemConditionType)ModLoot.FIRST_KILL.get();
    }

    public boolean test(LootContext context) {
        ServerLevel level = context.getLevel();
        if (level.getServer() == null) {
            return false;
        }
        return !DevourerWorldData.get(level.getServer()).hasSlainDevourerBefore();
    }

    public static class Serializer
    implements net.minecraft.world.level.storage.loot.Serializer<FirstDevourerKillCondition> {
        public void serialize(JsonObject json, FirstDevourerKillCondition condition, JsonSerializationContext context) {
        }

        public FirstDevourerKillCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return INSTANCE;
        }
    }
}

