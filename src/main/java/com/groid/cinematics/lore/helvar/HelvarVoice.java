package com.groid.cinematics.lore.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Helvar's voice outside the fights: what he says, chosen so it is rarely the same twice. A line never repeats the last one
 * from its pool; a player who keeps winning (or losing) at his candles is spoken to differently; now and then he laughs
 * first, and now and then his face shows. The voiced lines are {@code voice.helvar.c_*} (tools/gen_voice.py BARKS).
 */
public final class HelvarVoice {
    public enum Kind {
        START("c_start", 6, 0.15F, 0.20F),
        MID("c_mid", 6, 0.10F, 0.08F),
        WIN("c_win", 6, 0.20F, 0.05F),
        FAIL("c_fail", 6, 0.45F, 0.35F),
        RISE("c_rise", 3, 1.0F, 0.4F);

        final String prefix;
        final int count;
        final float laugh, face;

        Kind(String prefix, int count, float laugh, float face) {
            this.prefix = prefix;
            this.count = count;
            this.laugh = laugh;
            this.face = face;
        }
    }

    public static final String WINS = "GroidSanctumWins", FAILS = "GroidSanctumFails";
    private static final int HEARD = 48;
    private static final long FACE_COOLDOWN = 20 * 60 * 4;          // one face per player per four minutes, at most
    private static final Map<String, Integer> LAST = new HashMap<>();
    private static final Map<UUID, Long> FACED = new HashMap<>();

    private HelvarVoice() {}

    /** Says something of {@code kind} to everyone near {@code at}; {@code subject} is who it is about (may be null). */
    public static void speak(ServerLevel level, BlockPos at, ServerPlayer subject, Kind kind) {
        if (!CineConfig.ENABLED.get() || !CineConfig.HELVAR_WATCH.get()) return;
        RandomSource r = level.getRandom();
        int wins = subject == null ? 0 : subject.getPersistentData().getInt(WINS);
        int fails = subject == null ? 0 : subject.getPersistentData().getInt(FAILS);
        String prefix = kind.prefix;
        int count = kind.count;
        if (kind == Kind.WIN && wins >= 3 && r.nextFloat() < 0.5F) { prefix = "c_respect"; count = 3; }
        else if ((kind == Kind.FAIL && fails >= 3 || kind == Kind.START && wins + fails >= 4) && r.nextFloat() < 0.5F) { prefix = "c_scorn"; count = 3; }
        String line = prefix + pick(prefix, count, r);
        String laugh = r.nextFloat() < kind.laugh ? "c_laugh" + pick("c_laugh", 3, r) : "";
        long now = level.getGameTime();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.distanceToSqr(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5) > HEARD * HEARD) continue;
            boolean face = r.nextFloat() < kind.face && now - FACED.getOrDefault(p.getUUID(), -FACE_COOLDOWN) >= FACE_COOLDOWN;
            if (face) FACED.put(p.getUUID(), now);
            CineNetwork.send(p, new CineNetwork.HelvarSpeak(line, laugh, face));
        }
    }

    private static int pick(String prefix, int count, RandomSource r) {
        int last = LAST.getOrDefault(prefix, 0), n;
        do n = 1 + r.nextInt(count); while (count > 1 && n == last);
        LAST.put(prefix, n);
        return n;
    }
}
