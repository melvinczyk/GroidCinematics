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
    private static final int MAX_SAMPLES = 16000 * 15, PAUSE_MS = 700;                // an utterance is cut at 15 s; a pause this long ends it (Whisper)
    /**
     * Whisper, after voice chat says they stopped (it does so whenever voice activation drops, half a second into any pause): how long to wait for more before it is done. A
     * longer wait after only a word or two, since "wisp... bring me diamonds" is one thing to say, and "wisp" alone is too short for Whisper to hear at all.
     */
    private static final int STOP_GRACE_MS = 300, SHORT_GRACE_MS = 900, SHORT_SAMPLES = 16000 * 3 / 2;
    /** Silence put back between two bursts of one utterance (at most), so the words either side do not run together. */
    private static final int GAP_SAMPLES = 16000 / 4;
    /** What {@code /wisp voice status} reports: whether audio is reaching the server and what became of it. */
    private static final java.util.concurrent.atomic.AtomicInteger PACKETS = new java.util.concurrent.atomic.AtomicInteger(), HEARD = new java.util.concurrent.atomic.AtomicInteger(), BLANK = new java.util.concurrent.atomic.AtomicInteger();
    private static volatile long lastPacketAt, lastHeardAt;
    private static volatile String lastHeard = "", model = "none", whyNot = "", whisperWhy = "";

    /** One line for an operator: the model in use, packets received, utterances read, and the last thing heard. */
    public static String status() {
        long now = System.currentTimeMillis();
        return "Voice hearing: " + (ready ? model : "OFF (" + (whyNot.isEmpty() ? "no model set up" : whyNot) + ")") + ". Mic packets received: " + PACKETS.get()
                + (lastPacketAt > 0 ? " (last " + (now - lastPacketAt) / 1000 + " s ago)" : " (none yet: voice chat is not sending the server anything)")
                + ". Read as words: " + HEARD.get() + ", heard only silence or noise: " + BLANK.get()
                + (lastHeard.isEmpty() ? "." : ". Last: \"" + lastHeard + "\" " + (now - lastHeardAt) / 1000 + " s ago.");
    }

    private static volatile java.util.List<String> names = java.util.List.of();
    private static volatile long namesAt;

    /** One player's decoder, recognizer, and the samples carried between packets. All used only on the worker thread. */
    private static final class Ear {
        OpusDecoder dec;
        Vosk.Rec rec;
        ServerPlayer player;
        float[] buf = new float[16000 * 4];                                       // Whisper: the utterance so far
        int n;
        final Audio audio = new Audio(!whisper);
        long lastPacket;
        boolean stopped;                                                          // Whisper: voice chat said they stopped, waiting a moment for more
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
    /** Whisper's own thread: utterances wait here (a few at most) while the one before is turned into words. */
    private static final ThreadPoolExecutor HEAR = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(6), r -> {
        Thread t = new Thread(r, "groid-wisp-whisper");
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
        Whisper.gate = CineConfig.VOICE_GATE.get();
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
                if (!whisper) n.rec = new Vosk.Rec();
                return n;
            });
            if (whisper) {
                if (opus == null || opus.length == 0) {                            // they let go of the key, or stopped talking: wait a moment for more (see sweep)
                    ear.stopped = true;
                    ear.dec.resetState();
                    return;
                }
                if (ear.n > 0 && now - ear.lastPacket > grace(ear)) flush(ear);     // a fresh burst after a pause the sweep has not caught yet
                if (ear.n > 0 && ear.stopped)                                       // more of the same utterance after they had stopped: some silence between, as it was said
                    for (int i = Math.min(GAP_SAMPLES, (int) ((now - ear.lastPacket - 20) * 16)); i > 0 && ear.n < ear.buf.length; i--) ear.buf[ear.n++] = 0f;
                ear.lastPacket = now;
                ear.stopped = false;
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
        for (Ear ear : EARS.values()) if (ear.n > 0 && now - ear.lastPacket > grace(ear)) flush(ear);
    }

    /** How long a quiet spell ends what they are saying (Whisper): short once voice chat says they stopped, longer if they have only said a word or two. */
    private static long grace(Ear ear) {
        return !ear.stopped ? PAUSE_MS : ear.n < SHORT_SAMPLES ? SHORT_GRACE_MS : STOP_GRACE_MS;
    }

    /** Worker thread (Whisper): what they have said so far is handed to Whisper's thread to be turned into words. */
    private static void flush(Ear ear) {
        if (ear.n == 0) return;
        float[] pcm = java.util.Arrays.copyOf(ear.buf, ear.n);
        ear.n = 0;
        ear.stopped = false;
        ServerPlayer p = ear.player;
        java.util.List<String> who = names;
        HEAR.execute(() -> {
            String text = Whisper.transcribe(pcm, pcm.length, who);
            if (text.isBlank() && p != null) {
                BLANK.incrementAndGet();
                if (p.getServer() != null) p.getServer().execute(() -> Wisps.voiceNote(p, "heard nothing it could read (" + String.format(java.util.Locale.ROOT, "%.1f", pcm.length / 16000.0) + " s of audio: too quiet, too short or only noise)"));
            }
            if (!text.isBlank() && p != null) say(p, java.util.List.of(new Vosk.Alt(text, 1)));
        });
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
