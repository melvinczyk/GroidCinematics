package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryPortal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The portal's hum: a seamless loop that follows the portal for as long as it stands, so everyone in the hall hears it (a volume of 5 on a linear fall-off:
 * audible about eighty blocks off, loud at the doorway). It swells in as the doorway opens and dies away as it closes.
 */
public final class PortalSound extends AbstractTickableSoundInstance {
    private static final float LOUD = 5F;
    private final MemoryPortal portal;

    private PortalSound(MemoryPortal portal) {
        super(SoundEvent.createVariableRangeEvent(GroidCinematics.id("memory_portal_hum")), SoundSource.AMBIENT, RandomSource.create());
        this.portal = portal;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.001F;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        place();
    }

    /** Started once by the portal's first client tick. */
    public static void start(MemoryPortal portal) {
        Minecraft.getInstance().getSoundManager().play(new PortalSound(portal));
    }

    private void place() {
        this.x = portal.getX();
        this.y = portal.getY() + MemoryPortal.HEIGHT * 0.5;
        this.z = portal.getZ();
    }

    @Override
    public void tick() {
        if (portal.isRemoved()) {
            stop();
            return;
        }
        place();
        float open = Mth.clamp(portal.tickCount / (float) MemoryPortal.ANIMATION, 0F, 1F);
        float shut = portal.closing() ? Mth.clamp(1F - (portal.tickCount - portal.closingTime()) / (float) MemoryPortal.ANIMATION, 0F, 1F) : 1F;
        this.volume = Math.max(0.001F, LOUD * open * shut);
        this.pitch = 0.96F + 0.08F * open * shut;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
