package com.groid.cinematics.voice;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.wisp.Wisps;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * The Wisp's ears on voice chat. Simple Voice Chat hands the server each player's microphone as Opus packets; the ones from a player who has a Wisp and has not opted out are
 * decoded, brought down to 16 kHz, and fed to a local Vosk recognizer that runs while they talk, so their words are ready a moment after they stop. The text goes where typed chat
 * goes ({@link Wisps#hearVoice}). The audio is never stored or sent anywhere. Off unless a model is set up: Whisper ({@code config/groidcinematics_whisper/}, much more accurate, a
 * whole utterance at a time after a short pause) is used if it is there, else Vosk ({@code config/groidcinematics_vosk/}, streaming).
 */
@ForgeVoicechatPlugin
public class VoiceEars implements VoicechatPlugin {
    private static final int MAX_QUEUE = 300;                                     // packets waiting; past it, speech is dropped rather than lagging behind

    private static volatile VoicechatServerApi api;
    private static volatile boolean ready, tried, whisper;
    private static final int MAX_SAMPLES = 16000 * 15, PAUSE_MS = 700;                // an utterance is cut at 15 s; a pause this long ends it (Whisper)
    /** What it is told to expect, so that Whisper spells the pack's names right. */
    private static final String PROMPT = "Wisp, Helvar, Azazel, Soul Rider, Pale Rider, Groid, Soul Clerk, Standard-Bearer, netherite, diamonds, creeper, Warden, Nether, Ender Dragon, iron ingots.";

    /** One player's decoder, recognizer, and the samples carried between packets. All used only on the worker thread. */
    private static final class Ear {
        OpusDecoder dec;
        Vosk.Rec rec;
        ServerPlayer player;
        float[] buf = new float[16000 * 4];                                       // Whisper: the utterance so far
        int n;
        final Audio audio = new Audio();
        long lastPacket;
    }

    private static final java.util.concurrent.ScheduledExecutorService SWEEP = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "groid-wisp-ears-sweep");
        t.setDaemon(true);
        return t;
    });
    private static final Map<UUID, Ear> EARS = new ConcurrentHashMap<>();
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(MAX_QUEUE), r -> {
        Thread t = new Thread(r, "groid-wisp-ears");
        t.setDaemon(true);
        return t;
    }, new ThreadPoolExecutor.DiscardPolicy());

    @Override
    public String getPluginId() {
        return "groidcinematics_ears";
    }

    @Override
    public void initialize(VoicechatApi a) {
    }

    @Override
    public void registerEvents(EventRegistration reg) {
        reg.registerEvent(VoicechatServerStartedEvent.class, e -> {
            SWEEP.scheduleWithFixedDelay(() -> WORKER.execute(VoiceEars::sweep), 300, 200, TimeUnit.MILLISECONDS);
            api = e.getVoicechat();
            start();
        });
        reg.registerEvent(VoicechatServerStoppedEvent.class, e -> {
            api = null;
            EARS.clear();
        });
        reg.registerEvent(MicrophonePacketEvent.class, this::mic);
    }

    /** After {@code /wisp voice setup}: try loading the model again, now that it is there. */
    public static synchronized void reload() {
        tried = false;
        EARS.clear();
        if (api != null) start();
    }

    private static synchronized void start() {
        if (tried || !CineConfig.WISP_VOICE.get()) return;
        tried = true;
        String[] why = {""};
        File cfg = FMLPaths.CONFIGDIR.get().toFile();
        File wdir = new File(cfg, "groidcinematics_whisper");
        whisper = Whisper.present(wdir) && Whisper.load(wdir, PROMPT, why);
        ready = whisper || Vosk.load(new File(cfg, "groidcinematics_vosk"), why);
        Wisps.voiceActive = VoiceEars::active;
        Wisps.voiceLeft = VoiceEars::left;
        Wisps.voiceReload = VoiceEars::reload;
        org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info (ready ? "The Wisp can hear voice chat (" + (whisper ? "Whisper" : "Vosk") + " model loaded)." : "The Wisp will not hear voice chat: " + why[0] + " (an operator can run /wisp voice setup).");
    }

    /** Is voice chat hearing live? (For {@code /wisp voice}.) */
    public static boolean active() {
        return ready && api != null;
    }

    private void mic(MicrophonePacketEvent e) {
        if (!ready || e.getSenderConnection() == null || !(e.getSenderConnection().getPlayer().getPlayer() instanceof ServerPlayer p)) return;
        if (!CineConfig.WISP_VOICE.get() || !Wisps.hearsVoice(p)) return;
        byte[] opus = e.getPacket().getOpusEncodedData();
        UUID id = p.getUUID();
        VoicechatServerApi a = api;
        if (a == null) return;
        WORKER.execute(() -> pump(a, p, id, opus));
    }

    /** Worker thread: one packet in. An empty one, or a pause the recognizer notices, ends an utterance. */
    private static void pump(VoicechatServerApi a, ServerPlayer p, UUID id, byte[] opus) {
        try {
            Ear ear = EARS.computeIfAbsent(id, k -> {
                Ear n = new Ear();
                n.dec = a.createDecoder();
                n.player = p;
                if (!whisper) n.rec = new Vosk.Rec();
                return n;
            });
            long now = System.currentTimeMillis();
            if (whisper) {
                if (opus == null || opus.length == 0) {                            // they let go of the key
                    flush(ear);
                    ear.dec.resetState();
                    return;
                }
                if (ear.n > 0 && now - ear.lastPacket > PAUSE_MS) flush(ear);        // a fresh burst after a pause the sweep has not caught yet
                ear.lastPacket = now;
                short[] low = ear.audio.to16k(ear.dec.decode(opus));
                if (ear.n + low.length > ear.buf.length) ear.buf = java.util.Arrays.copyOf(ear.buf, Math.min(MAX_SAMPLES, Math.max(ear.buf.length * 2, ear.n + low.length)));
                for (short x : low) if (ear.n < ear.buf.length) ear.buf[ear.n++] = x / 32768f;
                if (ear.n >= MAX_SAMPLES) flush(ear);
                return;
            }
            if (opus == null || opus.length == 0) {                                // they let go of the key: whatever is half-said is done
                say(p, ear.rec.finish());
                ear.dec.resetState();
                return;
            }
            if (now - ear.lastPacket > 1500) ear.rec.reset();                       // a fresh burst of speech: nothing carried over
            ear.lastPacket = now;
            short[] low = ear.audio.to16k(ear.dec.decode(opus));
            if (ear.rec.accept(low)) say(p, ear.rec.result());
        } catch (Throwable t) {
            EARS.remove(id);                                                       // a broken decoder or recognizer is rebuilt on the next packet
        }
    }

    /** Worker thread, every 200 ms (Whisper): an utterance is over once the speaker has been quiet for a moment. */
    private static void sweep() {
        long now = System.currentTimeMillis();
        for (Ear ear : EARS.values()) if (ear.n > 0 && now - ear.lastPacket > PAUSE_MS) flush(ear);
    }

    /** Worker thread (Whisper): what they have said so far is turned into words. */
    private static void flush(Ear ear) {
        if (ear.n == 0) return;
        float[] pcm = ear.buf;
        int n = ear.n;
        ear.n = 0;
        String text = Whisper.transcribe(pcm, n);
        if (!text.isBlank() && ear.player != null) say(ear.player, java.util.List.of(new Vosk.Alt(text, 1)));
    }

    private static void say(ServerPlayer p, java.util.List<Vosk.Alt> readings) {
        if (readings.isEmpty() || p.getServer() == null) return;
        String text = com.groid.cinematics.lore.helvar.wisp.WispHearing.pick(readings.stream().map(Vosk.Alt::text).toList());
        if (text.isBlank()) return;
        p.getServer().execute(() -> Wisps.hearVoice(p, text));
    }

    /** A player left: free their decoder and recognizer. */
    public static void left(UUID id) {
        Ear e = EARS.remove(id);
        if (e != null) WORKER.execute(() -> {
            if (e.rec != null) e.rec.close();
            e.dec.close();
        });
    }
}
