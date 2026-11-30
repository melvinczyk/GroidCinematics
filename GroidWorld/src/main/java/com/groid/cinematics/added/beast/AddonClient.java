package com.groid.cinematics.added.beast;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

/** GROID (client): the worn-part layer's hook, and the worn parts bleeding: drops of the beast's own blood falling from each worn part. */
final class AddonClient {
    private AddonClient() {}

    private static final java.util.Map<String, Integer> BLOOD = new java.util.HashMap<>();   // beast id: its blood colour

    static void layers(EntityRenderersEvent.AddLayers e) {
        AddonLayer.layers(e);
    }

    static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) return;
        for (Player p : mc.level.players()) {
            if (p.isInvisible() || p.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) > 48 * 48) continue;
            bleed(p, EquipmentSlot.HEAD, 0, p.getBbHeight() + 0.15, 0);
            bleed(p, EquipmentSlot.CHEST, 0.38, p.getBbHeight() * 0.62, 0);
            bleed(p, EquipmentSlot.CHEST, -0.38, p.getBbHeight() * 0.62, 0);
            bleed(p, EquipmentSlot.LEGS, 0.13, p.getBbHeight() * 0.4, 0);
            bleed(p, EquipmentSlot.LEGS, -0.13, p.getBbHeight() * 0.4, 0);
            bleed(p, EquipmentSlot.FEET, 0.13, 0.15, 0);
            bleed(p, EquipmentSlot.FEET, -0.13, 0.15, 0);
        }
    }

    /** Now and then a drop at this spot (sideways and up from the player's feet, turned with the body) if that piece wears a part. */
    private static void bleed(Player p, EquipmentSlot slot, double side, double up, double back) {
        if (p.getRandom().nextInt(14) != 0) return;
        ItemStack st = p.getItemBySlot(slot);
        if (!st.hasTag() || !st.getTag().contains("beast_addon")) return;
        int c = BLOOD.computeIfAbsent(st.getTag().getCompound("beast_addon").getString("beast"), id -> {
            var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
            var ent = type == null ? null : type.create(p.level());
            Hunt.Profile pr = ent == null ? null : Hunt.profile(ent);
            return pr == null ? 0x8A0F0F : pr.blood();
        });
        Vec3 at = new Vec3(side, up, back).yRot(-p.yBodyRot * ((float) Math.PI / 180F)).add(p.position());
        var rnd = p.getRandom();
        p.level().addParticle(new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F), 0.9F),
                at.x + (rnd.nextDouble() - 0.5) * 0.15, at.y, at.z + (rnd.nextDouble() - 0.5) * 0.15, 0, -0.08, 0);
    }
}
