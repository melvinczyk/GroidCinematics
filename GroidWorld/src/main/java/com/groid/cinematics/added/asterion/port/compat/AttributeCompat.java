package com.groid.cinematics.added.asterion.port.compat;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class AttributeCompat {
    public static final ResourceLocation ATTACK_DAMAGE = new ResourceLocation("minecraft", "base_attack_damage");
    public static final ResourceLocation ATTACK_SPEED = new ResourceLocation("minecraft", "base_attack_speed");

    private static UUID uuid(ResourceLocation id) {
        if (id.equals(ATTACK_DAMAGE)) {
            return UUID.fromString("cb3f55d3-645c-4f38-a497-9c13a33db5cf");
        }
        if (id.equals(ATTACK_SPEED)) {
            return UUID.fromString("fa233e1c-4180-4865-b01b-bcce9785aca3");
        }
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static AttributeModifier of(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        return new AttributeModifier(AttributeCompat.uuid(id), id.toString(), amount, operation);
    }

    public static void remove(AttributeInstance attribute, ResourceLocation id) {
        attribute.removeModifier(AttributeCompat.uuid(id));
    }
}

