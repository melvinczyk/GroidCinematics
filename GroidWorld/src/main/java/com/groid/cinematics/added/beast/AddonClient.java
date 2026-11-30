package com.groid.cinematics.added.beast;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;

/** GROID (client): the worn-part layer's hook, and the worn parts bleeding: blood dripping from each worn part (the beasts' wound bleed). */
final class AddonClient {
    private AddonClient() {}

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
        if (p.getRandom().nextInt(16) != 0) return;
        ItemStack st = p.getItemBySlot(slot);
        if (!st.hasTag() || !st.getTag().contains("beast_addon")) return;
        Vec3 at = new Vec3(side, up, back).yRot(-p.yBodyRot * ((float) Math.PI / 180F)).add(p.position());
        var m = new com.groid.cinematics.vfx.Vfx.Msg();   // the beasts' own wound bleed (vfx/beast/bleed), played here: nothing crosses the network
        m.id = "beast/bleed";
        m.x = at.x;
        m.y = at.y;
        m.z = at.z;
        m.handle = -1;
        m.scale = 0.6F;
        com.groid.cinematics.vfx.client.VfxClient.play(m);
    }
}
