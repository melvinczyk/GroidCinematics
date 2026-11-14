/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.ShowcaseRules;
import com.groid.cinematics.added.exomech.client.ArrivalTypography;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE, value={Dist.CLIENT})
public final class EncounterPresentation {
    private static MechEntity encounter;
    private static MechEntity arriving;
    private static int scanCooldown;
    private static BattleTrack track;
    private static int retry;
    private static UUID quoteId;
    private static int quoteAge;
    private static SimpleSoundInstance quoteTrack;
    private static ClientLevel quoteLevel;

    private static void stopQuote(Minecraft mc) {
        if (quoteTrack != null) {
            mc.getSoundManager().stop((SoundInstance)quoteTrack);
            quoteTrack = null;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        boolean play;
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            EncounterPresentation.stopQuote(mc);
            encounter = null;
            arriving = null;
            scanCooldown = 0;
            quoteId = null;
            quoteAge = -1;
            quoteLevel = null;
            if (track != null) {
                mc.getSoundManager().stop((SoundInstance)track);
                track = null;
            }
            retry = 0;
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        if (!mc.player.isAlive() || mc.player.isSpectator()) {
            encounter = null;
            arriving = null;
        } else if (--scanCooldown <= 0 || encounter != null && (encounter.isRemoved() || encounter.level() != mc.level)) {
            scanCooldown = 10;
            List<MechEntity> group = mc.level.getEntitiesOfClass(MechEntity.class, mc.player.getBoundingBox().inflate(240.0), m -> !m.isRemoved() && m.phase() < 8 && mc.player.distanceToSqr((Entity)m) < 36864.0);
            encounter = group.stream().filter(MechEntity::isLeader).min(Comparator.comparingDouble(m -> mc.player.distanceToSqr((Entity)m))).orElse(null);
            arriving = encounter == null ? null : (MechEntity)group.stream().filter(m -> m.active() && m.arena().equals(encounter.arena()) && m.introTicks() > 12).findFirst().orElse(null);
        }
        EncounterPresentation.quoteSound(mc);
        boolean bl = play = encounter != null && ShowcaseRules.musicAllowed(encounter.preludeTicks(), encounter.phase());
        if (track != null) {
            EncounterPresentation.track.wanted = play;
            if (track.isStopped()) {
                mc.getSoundManager().stop((SoundInstance)track);
                track = null;
                retry = 20;
            }
        }
        if (retry > 0) {
            --retry;
        }
        if (false /* GROID: no music in a memory */) {
           mc.getMusicManager().stopPlaying();
            if (track == null && retry == 0 && mc.options.getSoundSourceVolume(SoundSource.RECORDS) > 0.0f) {
                track = new BattleTrack();
                mc.getSoundManager().play((SoundInstance)track);
                retry = 40;
            } else if (track != null && retry == 0 && !mc.getSoundManager().isActive((SoundInstance)track)) {
                mc.getSoundManager().stop((SoundInstance)track);
                track = null;
                retry = 20;
            }
        }
    }

    private static void quoteSound(Minecraft mc) {
        if (mc.level != quoteLevel) {
            EncounterPresentation.stopQuote(mc);
            quoteLevel = mc.level;
            quoteId = null;
            quoteAge = -1;
        }
        if (encounter == null || encounter.preludeTicks() <= 0) {
            EncounterPresentation.stopQuote(mc);
            quoteId = null;
            quoteAge = -1;
            return;
        }
        int age = 140 - encounter.preludeTicks();
        if (!encounter.getUUID().equals(quoteId)) {
            EncounterPresentation.stopQuote(mc);
            quoteId = encounter.getUUID();
            int n = quoteAge = age < 18 ? -1 : age;
        }
        if (quoteAge < 3 && age >= 3) {
            quoteTrack = SimpleSoundInstance.forUI((SoundEvent)((SoundEvent)GeneratedMod.TEXT_REVEAL.get()), (float)1.0f, (float)0.95f);
            mc.getSoundManager().play((SoundInstance)quoteTrack);
        }
        quoteAge = age;
    }

    @SubscribeEvent
    public static void overlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (encounter == null || mc.options.hideGui || encounter.isRemoved()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int width = g.guiWidth();
        int height = g.guiHeight();
        float partial = event.getPartialTick();
        if (encounter.preludeTicks() > 0) {
            float age = (float)(140 - encounter.preludeTicks()) + partial;
            ArrivalTypography.render(g, mc.font, age);
        }
    }

    static {
        quoteAge = -1;
    }

    private static final class BattleTrack
    extends AbstractTickableSoundInstance {
        boolean wanted = true;

        BattleTrack() {
            super((SoundEvent)GeneratedMod.BATTLE_MUSIC.get(), SoundSource.RECORDS, RandomSource.create());
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.01f;
            this.pitch = 1.0f;
        }

        public boolean canStartSilent() {
            return true;
        }

        public void tick() {
            this.volume = Mth.clamp((float)(this.volume + (this.wanted ? 0.04f : -0.035f)), (float)0.0f, (float)1.0f);
            if (!this.wanted && this.volume <= 0.0f) {
                this.stop();
            }
        }
    }
}

