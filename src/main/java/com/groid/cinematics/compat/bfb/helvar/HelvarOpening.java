package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/**
 * Reign of Helvar's opening titles (docs/HELVAR_OPENING.md): an anime-style opening cut to Linkin Park's "Faint" (136 BPM), the song laid
 * on in the edit, never played here. Purely cinematic: every body in it is a client-only actor, nothing is spawned, nothing fights.
 * {@code /groid helvar opening <part> [here]} films one part where it is run, each part's clock starting at its own place in the song so
 * its recording drops straight into the edit at that time:
 * <pre>
 *  throne     0:00.00 - 0:15.75  Helvar on his dais in the dark, his three lines, the spiral into his visor on the drums
 *  nether     0:15.75 - 0:31.10  his host in the Nether, a cut on every beat or two   (run it in the Nether)
 *  overworld  0:15.75 - 0:31.10  his host in the Overworld, the same cut points        (run it in the Overworld, at night)
 *  players    0:31.10 - 0:51.35  the four of them: their gear on a flat colour, then each against his host, in slow motion
 *  bosses     0:51.35 - 1:18.40  the Possessed Paladin and the Hadean Enforcer, how Helvar took them, the four come for them; Azazel
 *  full       0:00.00 - 1:18.40  all of it in one place, for timing (the Nether and Overworld cuts alternate on their shared beats)
 * </pre>
 * The stage is centred on the block the operator looks at, its front turned back to them ({@code here}: at their feet, its front the way they look).
 */
public final class HelvarOpening {
    public static final String KEY = "helvar_opening_";
    /** Song times of the parts' edges (ticks at 20 a second, from the start of the song). */
    public static final int DRUMS = 315, VERSE = 622, CHORUS = 1027, BREAK1 = 1370, BREAK2 = 1441, BREAK3 = 1490, END = 1568;

    public enum Part {
        THRONE(0, DRUMS + 8), NETHER(DRUMS, VERSE + 6), OVERWORLD(DRUMS, VERSE + 6), PLAYERS(VERSE, CHORUS + 6), BOSSES(CHORUS, END), FULL(0, END);

        /** Its first and last song tick. */
        public final int from, to;

        Part(int from, int to) {
            this.from = from;
            this.to = to;
        }

        public String key() {
            return KEY + name().toLowerCase(Locale.ROOT);
        }

        public int length() {
            return to - from;
        }
    }

    /** Block Factory's seated pose: his body this far from his feet (back, up, right), his hips this far up and in (HelvarTableau's measure). */
    private static final double BODY_BACK = 20.4, BODY_UP = 7.63, BODY_RIGHT = 0.83, SEAT_FRONT = 0.8, SEAT_UP = 3.9;

    private HelvarOpening() {}

    static int play(CommandSourceStack src, Part part, boolean here) {
        ServerLevel level = src.getLevel();
        for (ActiveScene s : SceneManager.active()) {
            if (s.key.startsWith(KEY)) {
                src.sendFailure(Component.literal("The opening is already playing (/groid scene stop)."));
                return 0;
            }
        }
        Vec3 eye = src.getPosition().add(0, src.getEntity() != null ? src.getEntity().getEyeHeight() : 1.62, 0);
        float look = src.getRotation().y, pitch = src.getRotation().x;
        Vec3 at;
        float yaw;
        if (here) {
            at = src.getPosition();
            yaw = look;
        } else {
            Vec3 dir = Vec3.directionFromRotation(pitch, look);
            var hit = level.clip(new ClipContext(eye, eye.add(dir.scale(96)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, src.getEntity()));
            if (hit.getType() == HitResult.Type.BLOCK) {
                at = Vec3.atBottomCenterOf(hit.getBlockPos().above());
            } else {
                Vec3 ahead = Vec3.directionFromRotation(0, look).scale(14);
                BlockPos col = BlockPos.containing(eye.x + ahead.x, eye.y, eye.z + ahead.z);
                double y = level.hasChunkAt(col) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col.getX(), col.getZ()) : src.getPosition().y;
                at = new Vec3(col.getX() + 0.5, y, col.getZ() + 0.5);
            }
            yaw = look + 180F;
        }
        if (part == Part.THRONE || part == Part.FULL) {
            // in his hall: the stage is his own throne of bones, facing his door
            var near = level.getEntitiesOfClass(net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity.class,
                    new net.minecraft.world.phys.AABB(src.getPosition(), src.getPosition()).inflate(128));
            net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity h = null;
            for (var k : near) if (h == null || k.distanceToSqr(src.getPosition()) < h.distanceToSqr(src.getPosition())) h = k;
            if (h != null) {
                // Block Factory's seated pose draws his body this far behind his feet, on the bones of his dais: the stage's seat is there
                yaw = HelvarDirector.frontYawOf(h);
                Vec3 f = Vec3.directionFromRotation(0, yaw), r = new Vec3(-f.z, 0, f.x);
                at = h.position().subtract(f.scale(SEAT_FRONT + BODY_BACK)).add(r.scale(BODY_RIGHT)).add(0, BODY_UP - SEAT_UP, 0);
            }
        }
        SceneManager.start(level, part.key(), at, yaw, part.length(), null, null);
        GroidCinematics.LOG.info("[cine] Helvar opening {}: at {} facing {} (song {} to {})", part, at, yaw, part.from, part.to);
        src.sendSuccess(() -> Component.literal("Opening: " + part.name().toLowerCase(Locale.ROOT) + " (song " + time(part.from) + " to " + time(part.to) + ")"), true);
        return 1;
    }

    private static String time(int ticks) {
        int cs = ticks * 5;
        return String.format(Locale.ROOT, "%d:%02d.%02d", cs / 6000, (cs / 100) % 60, cs % 100);
    }
}
