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
 * {@code /groid helvar opening <part> [here]} films one part where it belongs, each part's clock laid on its own stretch of the song so its
 * recording drops straight into the edit at that time. The parts that fight (real mobs, staged: {@link HelvarOpeningStage}) open on
 * {@link #PREROLL} ticks of black while their cast takes its places; the picture starts on the part's first song tick.
 * <pre>
 *  throne     0:00.00 - 0:16.15  Helvar's hall (on his throne of bones)    his three lines, the spiral into his visor
 *  nether     0:15.75 - 0:31.40  the Nether, real ground                     his host on the march, a soul rider charging
 *  overworld  0:15.75 - 0:31.40  the Overworld, real ground, night           his host on the march (the same cut points: alternate them)
 *  zero mex blind melvin         each player's five seconds of the verse     their gear on their colour, then a real fight
 *       on open dry ground: zero and blind in the Nether, mex and melvin in the Overworld
 *  paladin    0:51.35 - 1:12.25  the Collapsed Kingdom, at the bottom         he cuts through Helvar's host; taken; the four; his end
 *  enforcer   0:51.35 - 1:14.70  the Nether: the Enforcer's gate (wastes)    the same for the Enforcer; the four come
 *  hall       1:02.85 - 1:15.60  Helvar's hall, dark                         his throne and his guard; his visor blazes
 *  azazel     1:15.40 - 1:18.40  the Nether, anywhere (all dark)             Azazel smiling
 * </pre>
 * Where a part's stretch of the song belongs to another place it shows black. The stage is centred on the block the operator looks at, its
 * front turned back to them ({@code here}: at their feet, its front the way they look).
 */
public final class HelvarOpening {
    public static final String KEY = "helvar_opening_";
    /** Song times of the parts' edges (ticks at 20 a second, from the start of the song). */
    public static final int DRUMS = 315, VERSE = 622, CHORUS = 1027, BREAK1 = 1370, BREAK2 = 1441, BREAK3 = 1490, END = 1568;

    /** One beat of "Faint" (135.0 BPM, fitted to the track), in ticks; beat 0 is the drums (0:15.75), 34.5 the verse, 80 the chorus. */
    public static final float BEAT = 8.891F;

    public static float beat(float n) {
        return DRUMS + n * BEAT;
    }

    /** A player's introduction, ticks into their slot: the fight starts (its blows: {@link HelvarOpeningMoves}), the hero shot. */
    public static final int INTRO_FIGHT = 36, INTRO_HERO = 84;
    /** The Paladin's and the Enforcer's last stand (song): the stand-in for the player they fight is there from ... to ... */
    public static final int P_DUEL = 1310, E_DUEL = 1319;

    /** Black ticks before a staged part's picture, while its cast spawns and settles. */
    public static final int PREROLL = 100;
    /** Where each player's introduction starts (song ticks): four equal slots of the verse. */
    public static int slot(int i) {
        return Math.round(VERSE + i * (CHORUS - VERSE) / 4F);
    }

    public enum Part {
        THRONE(0, DRUMS + 8, false), NETHER(DRUMS, VERSE + 6, true), OVERWORLD(DRUMS, VERSE + 6, true),
        ZERO(slot(0), slot(1) + 4, true), MEX(slot(1), slot(2) + 4, true), BLIND(slot(2), slot(3) + 4, true), MELVIN(slot(3), CHORUS + 4, true),
        PALADIN(CHORUS, 1445, true), ENFORCER(CHORUS, 1494, true), HALL(1257, 1512, true), AZAZEL(1508, END, false);

        /** Its first and last song tick; whether real mobs are staged for it (and so a pre-roll). */
        public final int from, to;
        public final boolean staged;

        Part(int from, int to, boolean staged) {
            this.from = from;
            this.to = to;
            this.staged = staged;
        }

        public String key() {
            return KEY + name().toLowerCase(Locale.ROOT);
        }

        /** Black ticks before its picture. */
        public int preroll() {
            return staged ? PREROLL : 0;
        }

        public int length() {
            return to - from + preroll();
        }

        /** The song tick at scene tick {@code t}. */
        public float song(float t) {
            return from - preroll() + t;
        }

        /** The player of an introduction (0..3), or -1. */
        public int player() {
            return this == ZERO ? 0 : this == MEX ? 1 : this == BLIND ? 2 : this == MELVIN ? 3 : -1;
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
        if (part == Part.THRONE || part == Part.HALL) {
            // in his hall: the stage is his own throne of bones, facing his door
            var near = level.getEntitiesOfClass(net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity.class,
                    new net.minecraft.world.phys.AABB(src.getPosition(), src.getPosition()).inflate(128));
            net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity h = null;
            for (var k : near) if (h == null || k.distanceToSqr(src.getPosition()) < h.distanceToSqr(src.getPosition())) h = k;
            if (h == null) {
                // never in the open: these parts are filmed in his own hall, its walls round him
                src.sendFailure(Component.literal("Run it in Helvar's hall (no Helvar within 128 blocks)."));
                return 0;
            }
            {
                // Block Factory's seated pose draws his body this far behind his feet, on the bones of his dais: the stage's seat is there
                yaw = HelvarDirector.frontYawOf(h);
                Vec3 f = Vec3.directionFromRotation(0, yaw), r = new Vec3(-f.z, 0, f.x);
                at = h.position().subtract(f.scale(SEAT_FRONT + BODY_BACK)).add(r.scale(BODY_RIGHT)).add(0, BODY_UP - SEAT_UP, 0);
            }
        }
        HelvarOpeningStage stage = part.staged ? new HelvarOpeningStage(level, part, at, yaw) : null;
        SceneManager.start(level, part.key(), at, yaw, part.length(), stage == null ? null : (sc, t) -> stage.tick(t), stage == null ? null : stage::end);
        GroidCinematics.LOG.info("[cine] Helvar opening {}: at {} facing {} (song {} to {})", part, at, yaw, part.from, part.to);
        src.sendSuccess(() -> Component.literal("Opening: " + part.name().toLowerCase(Locale.ROOT) + " (song " + time(part.from) + " to " + time(part.to) + ")"), true);
        return 1;
    }

    private static String time(int ticks) {
        int cs = ticks * 5;
        return String.format(Locale.ROOT, "%d:%02d.%02d", cs / 6000, (cs / 100) % 60, cs % 100);
    }
}
