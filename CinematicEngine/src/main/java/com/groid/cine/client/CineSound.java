package com.groid.cine.client;

import com.groid.cine.CinematicEngine;
import com.groid.cine.scene.VoiceBank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A scene's sounds, played on this client from its clock (heard from the camera, which is where the listener is). Any sound event by name:
 * vanilla's, another mod's, a voice line from a {@link VoiceBank}.
 * <ul>
 * <li>{@link #at}: at a point (or {@link #at(String, SceneCtx, double, double, double, float, float)} placed on the scene's own axes);</li>
 * <li>{@link #follow}: carried with an entity as it moves (a roar from a boss that is still walking);</li>
 * <li>{@link #flat}: in your head, everywhere at once (stings, heartbeats);</li>
 * <li>{@link #ramp}: a held sound whose volume and pitch follow the scene's clock (a drone swelling under a reveal), stopped with the scene;</li>
 * <li>{@link #line}: a voiced, subtitled line; {@link #lineAt} the same heard from where it is said.</li>
 * </ul>
 */
public final class CineSound {
    private static final RandomSource RANDOM = RandomSource.create();

    /** True while a scene is playing one of its own sounds: a scene that silences the world lets only these through. */
    private static boolean own;

    /** A voice is a sound at volume 1, the most a sound can be, and cloned voices are recorded quiet: every line is stacked this many deep. */
    public static final int VOICE_COPIES = 3;

    /** The lang key under a bank's subtitles for its speaker's name ({@code cine.<ns>.<bank>.<key>}): "name" unless a mod says otherwise. */
    private static final Map<String, String> SPEAKER_KEYS = new HashMap<>();

    /** The held sounds the scene is playing ({@link #ramp}), stopped when it ends. */
    private static final List<Ramp> RAMPS = new ArrayList<>();

    /** How late the cues running now are, in ticks (the game hung): their sounds start that far in. */
    private static int late;
    /** Sounds asked for late, and when they should have begun (nanoTime): taken up on the sound thread as each starts. */
    private static final Map<SoundInstance, Long> LATE = new java.util.concurrent.ConcurrentHashMap<>();

    private CineSound() {}

    static void late(int ticks) {
        late = ticks;
    }

    /** How late the cue running now is, in ticks: 0 but after the game has hung (for a scene that starts sounds of its own making). */
    public static int late() {
        return late;
    }

    /** A sound is starting, on the sound thread: one asked for late is moved on to where it would be, or stopped if it would be over. */
    static void started(SoundInstance s, com.mojang.blaze3d.audio.Channel channel) {
        Long due = LATE.isEmpty() ? null : LATE.remove(s);
        if (due == null) return;
        try {
            int source = net.minecraftforge.fml.util.ObfuscationReflectionHelper.<Integer, com.mojang.blaze3d.audio.Channel>getPrivateValue(com.mojang.blaze3d.audio.Channel.class, channel, "f_83642_");
            int buffer = AL10.alGetSourcei(source, AL10.AL_BUFFER);
            int frame = AL10.alGetBufferi(buffer, AL10.AL_CHANNELS) * AL10.alGetBufferi(buffer, AL10.AL_BITS) / 8, rate = AL10.alGetBufferi(buffer, AL10.AL_FREQUENCY);
            if (buffer == 0 || frame == 0 || rate == 0) return;
            float length = AL10.alGetBufferi(buffer, AL10.AL_SIZE) / (float) frame / rate, in = (System.nanoTime() - due) / 1e9F * AL10.alGetSourcef(source, AL10.AL_PITCH);
            if (in < length) AL10.alSourcef(source, AL11.AL_SEC_OFFSET, in);
            else channel.stop();
        } catch (Throwable e) {
            CinematicEngine.LOG.warn("[cine] a late sound could not be moved on: {}", e.toString());
        }
    }

    public static boolean isOwn() { return own; }

    /** In a fight bark, bank {@code bank}'s speaker is named by the key {@code cine.<ns>.<bank>.<key>} (default "name"). */
    public static void speakerKey(String bank, String key) {
        SPEAKER_KEYS.put(bank, key);
    }

    private static void play(SoundInstance s) {
        own = true;
        // (a tick or two is not heard; a loop has no place to be in)
        if (late > 2 && !s.isLooping()) LATE.put(s, System.nanoTime() - late * 50_000_000L);
        try {
            Minecraft.getInstance().getSoundManager().play(s);
        } finally {
            own = false;
        }
    }

    /** A sound at a point; {@code volume} above 1 carries further (16 blocks per unit). */
    public static void at(String id, Vec3 p, float volume, float pitch) {
        SoundEvent ev = SoundEvent.createVariableRangeEvent(new ResourceLocation(id));
        play(new SimpleSoundInstance(ev, SoundSource.HOSTILE, volume, pitch, RANDOM, p.x, p.y, p.z));
        CineDebug.note("sound " + id);
    }

    /** A sound at {@code front, right, up} blocks from the scene's anchor, on its own axes ({@link SceneCtx#at}). */
    public static void at(String id, SceneCtx c, double front, double right, double up, float volume, float pitch) {
        at(id, c.at(front, right, up), volume, pitch);
    }

    /** A sound carried with {@code e} wherever it goes while it plays. */
    public static void follow(String id, Entity e, float volume, float pitch) {
        SoundEvent ev = SoundEvent.createVariableRangeEvent(new ResourceLocation(id));
        play(new EntityBoundSoundInstance(ev, SoundSource.HOSTILE, volume, pitch, e, RANDOM.nextLong()));
        CineDebug.note("sound " + id + " on " + e.getName().getString());
    }

    /**
     * The sting under a boss's name as it comes up: a deep thunderclap and a low concussive boom under it, in your head. One sound for
     * every boss title, so they are all the same weight.
     */
    public static void sting() {
        flat("minecraft:item.trident.thunder", 0.9F, 0.6F);
        flat("minecraft:entity.warden.sonic_boom", 0.55F, 0.5F);
        flat("minecraft:entity.generic.explode", 0.35F, 0.45F);
    }

    /** A sound everywhere at once, in your head (stings, heartbeats). */
    public static void flat(String id, float volume, float pitch) {
        play(new SimpleSoundInstance(new ResourceLocation(id), SoundSource.HOSTILE, volume, pitch,
                RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        CineDebug.note("flat " + id);
    }

    /**
     * A looping sound held through the scene, its volume and pitch worked out each tick from the scene's time (0..1 and 0.5..2): a drone that
     * swells under a reveal and dies after it. {@code at} null: in your head. It stops when {@code volume} stays at 0 after having sounded, when
     * {@link Ramp#end} is called, or when the scene ends.
     *
     * <pre>
     * CineSound.ramp("minecraft:ambient.basalt_deltas.loop", null, t -> Cam.window(t, 20, 60, 160, 200) * 0.8F, t -> 0.6F);
     * </pre>
     */
    public static Ramp ramp(String id, @Nullable Vec3 at, Curve volume, Curve pitch) {
        Ramp r = new Ramp(SoundEvent.createVariableRangeEvent(new ResourceLocation(id)), at, volume, pitch);
        RAMPS.add(r);
        play(r);
        CineDebug.note("ramp " + id);
        return r;
    }

    /** A number worked out from the scene's time (ticks, between ticks included). */
    @FunctionalInterface
    public interface Curve {
        float at(float time);
    }

    /** All held sounds stop (the scene ended). */
    static void stopRamps() {
        LATE.clear();
        for (Ramp r : RAMPS) r.end();
        RAMPS.clear();
    }

    /** A held sound shaped by the scene's clock; see {@link #ramp}. */
    public static final class Ramp extends AbstractTickableSoundInstance {
        private final Curve volumeCurve, pitchCurve;
        private final boolean flat;
        private boolean sounded;

        Ramp(SoundEvent ev, @Nullable Vec3 at, Curve volume, Curve pitch) {
            super(ev, SoundSource.HOSTILE, RANDOM);
            this.volumeCurve = volume;
            this.pitchCurve = pitch;
            this.flat = at == null;
            this.looping = true;
            this.delay = 0;
            this.relative = flat;
            this.attenuation = flat ? Attenuation.NONE : Attenuation.LINEAR;
            if (at != null) {
                this.x = at.x;
                this.y = at.y;
                this.z = at.z;
            }
            sample();
        }

        private void sample() {
            SceneCtx c = ClientScenes.ctx();
            float time = c == null ? 0 : c.t();
            volume = Mth.clamp(volumeCurve.at(time), 0, flat ? 1 : 8);
            pitch = Mth.clamp(pitchCurve.at(time), 0.5F, 2F);
            if (volume > 0.01F) sounded = true;
        }

        @Override
        public void tick() {
            if (!ClientScenes.running()) {
                end();
                return;
            }
            sample();
            if (sounded && volume <= 0.001F) end();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        /** Stops it now (it fades no further). */
        public void end() {
            if (!isStopped()) stop();
        }
    }

    // ------------------------------------------------------------------ voices

    private static ResourceLocation voiceId(String bank, String line) {
        return new ResourceLocation(VoiceBank.namespace(bank), "voice." + VoiceBank.name(bank) + "." + line);
    }

    /** The subtitle of a bank's line: {@code cine.<ns>.<bank>.<line>}. */
    public static Component text(String bank, String line) {
        return Component.translatable("cine." + VoiceBank.namespace(bank) + "." + VoiceBank.name(bank) + "." + line);
    }

    private static void voiceCopies(String bank, String line, int copies, @Nullable Vec3 at) {
        ResourceLocation id = voiceId(bank, line);
        for (int i = 0; i < Math.max(1, copies); i++) {
            if (at == null) play(new SimpleSoundInstance(id, SoundSource.VOICE, 1.0F, 1.0F, RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
            // heard from where it is said, but never under a third of full volume (a line must carry over the scene)
            else play(new SimpleSoundInstance(id, SoundSource.VOICE, 2.5F, 1.0F, RANDOM, false, 0, SoundInstance.Attenuation.LINEAR, at.x, at.y, at.z, false));
        }
    }

    /**
     * A line from bank {@code bank}: heard at full volume wherever the camera is ({@code p} is where it is said: unused, kept for scripts),
     * subtitled in the letterbox under {@code who}.
     */
    public static void line(String bank, String line, Vec3 p, Component who, int color) {
        line(bank, line, p, who, color, VOICE_COPIES);
    }

    /**
     * As {@link #line(String, String, Vec3, Component, int)}, {@code copies} layered on the same tick: a sound's volume tops out at 1,
     * so a voice that must be heavier than that is stacked (the copies add, in phase).
     */
    public static void line(String bank, String line, Vec3 p, Component who, int color, int copies) {
        // in your head, full volume: a boss on his throne thirty blocks off must still be heard over everything
        voiceCopies(bank, line, copies, null);
        logLine("line", bank, line);
        CineHud.say(who, color, text(bank, line), VoiceBank.ticks(bank, line, 60) + 14);
    }

    /** A line heard from where it is said ({@code at}: it pans and fades with the camera), subtitled; for close, quiet exchanges. */
    public static void lineAt(String bank, String line, Vec3 at, Component who, int color) {
        voiceCopies(bank, line, VOICE_COPIES, at);
        logLine("line@", bank, line);
        CineHud.say(who, color, text(bank, line), VoiceBank.ticks(bank, line, 60) + 14);
    }

    /** A line whose subtitle is typed out as it is spoken (its letters follow the recording's length) instead of shown whole. */
    public static void lineTyped(String bank, String line, Component who, int color) {
        voiceCopies(bank, line, VOICE_COPIES, null);
        logLine("line~", bank, line);
        CineHud.sayTyped(who, color, text(bank, line), VoiceBank.ticks(bank, line, 60) + 14, VoiceBank.ticks(bank, line, 60));
    }

    /** A line with no subtitle (a clean plate for an edit): heard in your head, {@code copies} stacked. */
    public static void voice(String bank, String line, int copies) {
        voiceCopies(bank, line, copies, null);
        logLine("voice", bank, line);
    }

    private static void logLine(String kind, String bank, String line) {
        var c = ClientScenes.ctx();
        CinematicEngine.LOG.info("[cine] {} {}.{} at scene tick {}", kind.replace("@", "").replace("~", ""), bank, line, c == null ? -1 : c.t());
        CineDebug.note(kind + " " + bank + "." + line);
    }

    /** A line in the fight (outside a scene): heard in your head like a scene's, subtitled small above the hotbar. Silent in a scene. */
    public static void bark(String bank, String line) {
        if (ClientScenes.running()) return;
        // a line not recorded yet is subtitled only; quiet-cloned voices stack like their scenes do
        if (VoiceBank.ticks(bank, line, -1) > 0) {
            ResourceLocation id = voiceId(bank, line);
            for (int i = 0; i < VOICE_COPIES; i++) Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(id, SoundSource.VOICE,
                    1.0F, 1.0F, RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        }
        String ns = VoiceBank.namespace(bank), name = VoiceBank.name(bank);
        CineHud.bark(Component.translatable("cine." + ns + "." + name + "." + SPEAKER_KEYS.getOrDefault(name, "name")),
                text(bank, line), VoiceBank.ticks(bank, line, 60) + 14);
    }
}
