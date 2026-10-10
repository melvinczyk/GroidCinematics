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
        START("c_start", new int[]{1, 2, 3, 6}, 0.15F, 0.20F),
        MID("c_mid", new int[]{1, 2, 4, 5, 6}, 0.10F, 0.08F),
        WIN("c_win", new int[]{1, 2, 3, 4, 5, 6}, 0.20F, 0.05F),
        FAIL("c_fail", new int[]{1, 3, 4, 5, 6}, 0.45F, 0.35F),
        RISE("c_rise", new int[]{1, 2, 3}, 1.0F, 0.4F);

        final String prefix;
        final int[] lines;
        final float laugh, face;

        Kind(String prefix, int[] lines, float laugh, float face) {
            this.prefix = prefix;
            this.lines = lines;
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
        int[] lines = kind.lines;
        if (kind == Kind.WIN && wins >= 3 && r.nextFloat() < 0.5F) { prefix = "c_respect"; lines = RESPECT; }
        else if ((kind == Kind.FAIL && fails >= 3 || kind == Kind.START && wins + fails >= 4) && r.nextFloat() < 0.5F) { prefix = "c_scorn"; lines = SCORN; }
        String line = prefix + pick(prefix, lines, r);
        String laugh = r.nextFloat() < kind.laugh ? "c_laugh" + pick("c_laugh", LAUGH, r) : "";
        long now = level.getGameTime();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.distanceToSqr(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5) > HEARD * HEARD) continue;
            boolean face = r.nextFloat() < kind.face && now - FACED.getOrDefault(p.getUUID(), -FACE_COOLDOWN) >= FACE_COOLDOWN;
            if (face) FACED.put(p.getUUID(), now);
            CineNetwork.send(p, new CineNetwork.HelvarSpeak(line, laugh, face));
        }
    }

    /** Lines that were cut off at the end are scrapped (c_start4/5, c_mid3, c_fail2, c_scorn2), so the numbers are not contiguous. */
    private static final int[] RESPECT = {1, 2, 3}, SCORN = {1, 3}, LAUGH = {1, 2, 3};

    private static int pick(String prefix, int[] lines, RandomSource r) {
        int last = LAST.getOrDefault(prefix, 0), n;
        do n = lines[r.nextInt(lines.length)]; while (lines.length > 1 && n == last);
        LAST.put(prefix, n);
        return n;
    }
}
