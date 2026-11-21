package com.groid.cinematics.compat.simplyswords;

import com.groid.cinematics.vfx.Vfx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * The awakened tier's look: a black hole that twirls around an awakened weapon while it is held.
 *
 * The effect itself is data ({@code vfx/awakened/tempest/void.json}, docs/VFX.md): a dark core, two tilted rings turning against each
 * other, two arcs sweeping round it, and dust falling inward along the spiral. It is one server message per weapon every ten seconds, not
 * a particle per tick.
 *
 * <p>A weapon is awakened when its stack carries {@link #TAG}. That is the only thing this reads: nothing here writes to a stack, so an
 * existing weapon that is not awakened is never touched.
 */
public final class AwakenedAura {
    /** On the stack: this weapon has been through the rite. */
    public static final String TAG = "GroidAwakened";
    /** The effect file, and how long one run of it lasts (its {@code life}). */
    private static final String FX = "awakened/tempest/void";
    private static final int LIFE = 200;
    /** violet core, magenta rim */
    private static final int VIOLET = 0x9B5BE8, MAGENTA = 0xE36BD0;
    /** How far from the player's feet the hand is: forward, up, right. */
    private static final double HAND_FWD = 0.36, HAND_UP = 1.02, HAND_RIGHT = 0.42;
    /** The effect is authored a block and a half across; the weapon is about a third of that. */
    private static final double SCALE = 0.22;

    private static final Map<UUID, Integer> RENEW = new HashMap<>();

    private AwakenedAura() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(AwakenedAura.class);
    }

    /** True when {@code stack} is an awakened weapon. Reads the tag only. */
    public static boolean awakened(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean(TAG);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !p.isAlive()) return;
        if (p.level().isClientSide()) return;
        if (!awakened(p.getMainHandItem()) && !awakened(p.getOffhandItem())) {
            RENEW.remove(p.getUUID());
            return;
        }
        Integer renewAt = RENEW.get(p.getUUID());
        if (renewAt != null && p.tickCount < renewAt) return;
        // one run of the effect lasts LIFE ticks; the next is sent just before it ends, so it never stops turning while it is held
        Vfx.on(p, FX, HAND_FWD, HAND_UP, HAND_RIGHT).scale(SCALE).tint(VIOLET, MAGENTA).send();
        RENEW.put(p.getUUID(), p.tickCount + LIFE - 6);
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent e) {
        RENEW.remove(e.getEntity().getUUID());
    }
}
