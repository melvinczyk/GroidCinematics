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
 * goes ({@link Wisps#hearVoice}). The audio is never stored or sent anywhere. Off unless the model is set up ({@code config/groidcinematics_vosk/}).
 */
@ForgeVoicechatPlugin
public class VoiceEars implements VoicechatPlugin {
    private static final int MAX_QUEUE = 300;                                     // packets waiting; past it, speech is dropped rather than lagging behind

    private static volatile VoicechatServerApi api;
    private static volatile boolean ready, tried;

    /** One player's decoder, recognizer, and the samples carried between packets. All used only on the worker thread. */
    private static final class Ear {
        OpusDecoder dec;
        Vosk.Rec rec;
        final Audio audio = new Audio();
        long lastPacket;
    }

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
        if (api != null) start();
    }

    private static synchronized void start() {
        if (tried || !CineConfig.WISP_VOICE.get()) return;
        tried = true;
        String[] why = {""};
        ready = Vosk.load(new File(FMLPaths.CONFIGDIR.get().toFile(), "groidcinematics_vosk"), why);
        Wisps.voiceActive = VoiceEars::active;
        Wisps.voiceLeft = VoiceEars::left;
        Wisps.voiceReload = VoiceEars::reload;
        org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info(ready ? "The Wisp can hear voice chat (Vosk model loaded)." : "The Wisp will not hear voice chat: " + why[0] + " (an operator can run /wisp voice setup).");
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
                n.rec = new Vosk.Rec();
                return n;
            });
            long now = System.currentTimeMillis();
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
            e.rec.close();
            e.dec.close();
        });
    }
}
