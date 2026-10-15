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
 * whole utterance at a time after a short pause) is used if it is there, else Vosk ({@code config/groidcinematics_vosk/}, streaming). Whisper runs on a thread of its own, so a
 * slow transcription never holds up the packets of whoever speaks next.
 */
@ForgeVoicechatPlugin
public class VoiceEars implements VoicechatPlugin {
    private static final int MAX_QUEUE = 300;                                     // packets waiting; past it, speech is dropped rather than lagging behind

    private static volatile VoicechatServerApi api;
    private static volatile boolean ready, tried, whisper;
    /** What {@code /wisp voice status} reports: whether audio is reaching the server and what became of it. */
    private static final java.util.concurrent.atomic.AtomicInteger PACKETS = new java.util.concurrent.atomic.AtomicInteger(), HEARD = new java.util.concurrent.atomic.AtomicInteger(), BLANK = new java.util.concurrent.atomic.AtomicInteger();
    private static volatile long lastPacketAt, lastHeardAt;
    private static volatile String lastHeard = "", model = "none", whyNot = "", whisperWhy = "";
    /** Whisper: how long the last utterances took (see {@link Listener.Timing}), newest last. */
    private static final java.util.ArrayDeque<Listener.Timing> TIMES = new java.util.ArrayDeque<>();

    /** One line for an operator: the model in use, packets received, utterances read, and the last thing heard. */
    public static String status() {
        long now = System.currentTimeMillis();
        return "Voice hearing: " + (ready ? model : "OFF (" + (whyNot.isEmpty() ? "no model set up" : whyNot) + ")") + ". Mic packets received: " + PACKETS.get()
                + (lastPacketAt > 0 ? " (last " + (now - lastPacketAt) / 1000 + " s ago)" : " (none yet: voice chat is not sending the server anything)")
                + ". Read as words: " + HEARD.get() + ", heard only silence or noise: " + BLANK.get()
                + (lastHeard.isEmpty() ? "." : ". Last: \"" + lastHeard + "\" " + (now - lastHeardAt) / 1000 + " s ago.") + times();
    }

    /** Whisper: where the time goes between the end of what was said and the words, over the last utterances. */
    private static String times() {
        java.util.List<Listener.Timing> t;
        synchronized (TIMES) {
            t = java.util.List.copyOf(TIMES);
        }
        if (t.isEmpty()) return "";
        Listener.Timing l = t.get(t.size() - 1);
        return String.format(java.util.Locale.ROOT, " Speed: the last took %d ms from the end of speech (waiting for the end %d, queued %d, Whisper %d, for %.1f s of audio%s); over the last %d: %.0f ms (%.0f / %.0f / %.0f), %d read while they were still talking.",
                l.total(), l.waited(), l.queued(), l.ran(), l.seconds(), l.early() ? ", read while they were still talking" : "", t.size(),
                t.stream().mapToLong(Listener.Timing::total).average().orElse(0), t.stream().mapToLong(Listener.Timing::waited).average().orElse(0),
                t.stream().mapToLong(Listener.Timing::queued).average().orElse(0), t.stream().mapToLong(Listener.Timing::ran).average().orElse(0), t.stream().filter(Listener.Timing::early).count());
    }

    private static volatile java.util.List<String> names = java.util.List.of();
    private static volatile long namesAt;

    /** One player's decoder, recognizer, and the samples carried between packets. All used only on the worker thread. */
    private static final class Ear {
        OpusDecoder dec;
        Vosk.Rec rec;
        Listener hear;                                                            // Whisper
        ServerPlayer player;
        final Audio audio = new Audio(!whisper);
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
            SWEEP.scheduleWithFixedDelay(() -> WORKER.execute(VoiceEars::sweep), 300, 50, TimeUnit.MILLISECONDS);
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
        Whisper.gate = CineConfig.VOICE_GATE.get();
        Whisper.sense = com.groid.cinematics.lore.helvar.wisp.WispHearing::sense;
        VoiceSetup.upgradeWhisperJar(wdir);                                            // Linux: the first jar set up there needed libgomp.so.1
        boolean present = Whisper.present(wdir);
        whisper = present && Whisper.load(wdir, null, why);
        whisperWhy = present && !whisper ? why[0] : "";
        if (present && !whisper)                                                       // Whisper is installed but will not run here: say why, once, instead of quietly using the weaker Vosk
            org.apache.logging.log4j.LogManager.getLogger("groidcinematics").error("Whisper is set up in {} but would not load: {}. Voice hearing falls back to Vosk (much less accurate). The usual causes: no whisper-jni native library for this OS/CPU, a model.bin that did not finish downloading (check its size against the model's), or too little memory.", wdir, whisperWhy);
        why[0] = "";
        ready = whisper || Vosk.load(new File(cfg, "groidcinematics_vosk"), why);
        model = whisper ? "Whisper (" + Whisper.modelNameOf(wdir) + ")" : ready ? "Vosk (small, streaming: much less accurate than Whisper; " + (whisperWhy.isEmpty() ? "/wisp voice setup whisper turbo" : "Whisper is installed but would not load: " + whisperWhy) + ")" : "none";
        whyNot = ready ? "" : why[0];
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
        PACKETS.incrementAndGet();
        lastPacketAt = System.currentTimeMillis();
        UUID id = p.getUUID();
        VoicechatServerApi a = api;
        if (a == null) return;
        long now = System.currentTimeMillis();                                     // when it came, not when the worker gets to it
        if (whisper && now - namesAt > 30000) names(p);
        WORKER.execute(() -> pump(a, p, id, opus, now));
    }

    /** Who is online, every half minute: Whisper is told their names, since players say them. */
    private static void names(ServerPlayer p) {
        namesAt = System.currentTimeMillis();
        try {
            if (p.getServer() == null) return;
            java.util.List<String> out = new java.util.ArrayList<>();
            for (Object o : p.getServer().getPlayerList().getPlayers().toArray()) if (o instanceof ServerPlayer sp) out.add(sp.getGameProfile().getName());
            names = java.util.List.copyOf(out);
        } catch (RuntimeException ignored) {
        }
    }

    /** Worker thread: one packet in. An empty one, or a pause the recognizer notices, ends an utterance. */
    private static void pump(VoicechatServerApi a, ServerPlayer p, UUID id, byte[] opus, long now) {
        try {
            Ear ear = EARS.computeIfAbsent(id, k -> {
                Ear n = new Ear();
                n.dec = a.createDecoder();
                n.player = p;
                if (whisper) n.hear = listener(p);
                else n.rec = new Vosk.Rec();
                return n;
            });
            if (whisper) {
                if (opus == null || opus.length == 0) {                            // they let go of the key, or stopped talking: wait a moment for more (see sweep)
                    ear.hear.stop(now);
                    ear.dec.resetState();
                    return;
                }
                short[] low = ear.audio.to16k(ear.dec.decode(opus));
                float[] f = new float[low.length];
                for (int i = 0; i < low.length; i++) f[i] = low[i] / 32768f;
                ear.hear.packet(f, now);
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

    /** Worker thread, every 50 ms (Whisper): an utterance is over once the speaker has been quiet for a moment. */
    private static void sweep() {
        long now = System.currentTimeMillis();
        for (Ear ear : EARS.values()) if (ear.hear != null) ear.hear.sweep(now);
    }

    /** A player's Whisper ears: their words go where chat goes, on the server thread. */
    private static Listener listener(ServerPlayer p) {
        Listener l = new Listener();
        l.names = () -> names;
        l.out = (text, t) -> {
            synchronized (TIMES) {
                TIMES.addLast(t);
                while (TIMES.size() > 20) TIMES.removeFirst();
            }
            if (text.isBlank()) {
                BLANK.incrementAndGet();
                if (p.getServer() != null) p.getServer().execute(() -> Wisps.voiceNote(p, "heard nothing it could read (" + String.format(java.util.Locale.ROOT, "%.1f", t.seconds()) + " s of audio: too quiet, too short or only noise)"));
            } else say(p, java.util.List.of(new Vosk.Alt(text, 1)));
        };
        return l;
    }

    private static void say(ServerPlayer p, java.util.List<Vosk.Alt> readings) {
        if (readings.isEmpty() || p.getServer() == null) return;
        String text = com.groid.cinematics.lore.helvar.wisp.WispHearing.pick(readings.stream().map(Vosk.Alt::text).toList());
        if (text.isBlank()) return;
        String raw = readings.get(0).text();
        HEARD.incrementAndGet();
        lastHeard = text;
        lastHeardAt = System.currentTimeMillis();
        p.getServer().execute(() -> {
            Wisps.voiceDebug(p, raw, text);
            Wisps.hearVoice(p, text);
        });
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
