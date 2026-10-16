package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelHumanEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.AzazelTrueBeats;
import com.groid.cinematics.compat.azazel.AzazelTrueDirector;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Dev: AutoShot's {@code azaztrue*} modes. The True Azazel sits in the Maze's throne room ({@code netherman:maze_lpart2}), so that is where he
 * is filmed: the real piece, placed in the superflat dev world, his mask used on him through the mod's own state (the command does what the
 * item does), the offer answered as a click would, then the fight hurried along by health (the mod marks each phase) to its end.
 * <ul>
 * <li>{@code azaztrue}: all of it: wake, refuse, the first crack, the spear unbound, the death.</li>
 * <li>{@code azaztruebow}: wake, bow. {@code azaztruewake}: wake, refuse. {@code azaztruephase}: wake, refuse, both phases. {@code azaztruedeath}: all but the phases.</li>
 * <li>{@code azaztruescout}: the throne room from a few places.</li>
 * </ul>
 */
public final class AzazelTrueShots {
    private AzazelTrueShots() {}

    static final int X = 3000, Y = -50, Z = 3000;
    private static Vec3 boss = Vec3.ZERO;
    private static float bossYaw;

    public static void plan() {
        String mode = AutoShot.mode();
        arrive();
        if (mode.equals("azaztruescout")) {
            scout();
            return;
        }
        boolean all = mode.equals("azaztrue");
        wake(mode.equals("azaztruebow") ? 0 : 1);
        if (mode.equals("azaztruebow")) {
            finish();
            return;
        }
        if (all || mode.equals("azaztruephase")) phases();
        if (all || mode.equals("azaztruedeath")) death();
        finish();
    }

    private static void finish() {
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] true azazel filmed");
            return true;
        });
    }

    private static void arrive() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "tp @s " + (X + 30) + " " + (Y + 40) + " " + (Z + 30) + " 0 90");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add " + (X - 16) + " " + (Z - 16) + " " + (X + 160) + " " + (Z + 160));
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss azazel true purge");
            AutoShot.cmd(p, "groid boss azazel true quiet on");
            AutoShot.cmd(p, "place template netherman:maze_lpart2 " + X + " " + Y + " " + Z);
            return true;
        });
        AutoShot.wait(240);
        AutoShot.step((mc, p) -> {
            AzazelHumanEntity found = null;
            for (var a : p.serverLevel().getEntitiesOfClass(AzazelHumanEntity.class, new AABB(X - 100, Y - 80, Z - 100, X + 260, Y + 120, Z + 260))) found = a;
            if (found == null) {
                GroidCinematics.LOG.warn("[autoshot] NO True Azazel in the placed piece");
                return false;
            }
            boss = found.position();
            bossYaw = found.getYRot();
            GroidCinematics.LOG.info("[autoshot] True Azazel found at {} yaw {} state {}", boss, bossYaw, found.getEntityData().get(AzazelHumanEntity.BOSS_STATE));
            // the structure's own people are out of the way (they tick by the hundred)
            AutoShot.cmd(p, "kill @e[type=!minecraft:player,type=!netherman:azazel_human]");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            AutoShot.cmd(p, "groid boss azazel true quiet off");
            return true;
        });
        AutoShot.wait(20);
    }

    /** In front of him, where the throne looks, {@code d} blocks off, facing him. */
    private static void stand(net.minecraft.server.level.ServerPlayer p, double d) {
        Vec3 f = Vec3.directionFromRotation(0, bossYaw);
        Vec3 at = boss.add(f.scale(d));
        float yaw = bossYaw + 180F;
        AutoShot.cmd(p, "tp @s " + at.x + " " + (boss.y + 0.5) + " " + at.z + " " + yaw + " 10");
    }

    private static void wake(int answer) {
        AzazelTrueBeats.Wake b = new AzazelTrueBeats.Wake();
        AutoShot.shots(AzazelTrueBeats.WAKE, 8, 40, b.throne + 40, b.light + 40, b.mask + 30, b.flash + 6, b.rise + 24, b.rise + 56, b.at[0] + 30, b.at[2] + 40, b.at[4] + 30,
                b.at[6] + 50, b.at[7] + 50, b.at[9] + 30, b.at[11] + 60, b.at[13] + 40, b.title + 30, b.release - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            stand(p, 22);
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss azazel true wake");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.waitScene(AzazelTrueBeats.WAKE);
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "az_true_offer_" + answer + ".png");
            return true;
        });
        if (answer == 0) {
            AzazelTrueBeats.Bow bb = new AzazelTrueBeats.Bow();
            AutoShot.shots(AzazelTrueBeats.BOW, 6, bb.b1 + 20, bb.b2 + 30, bb.b3 + 10, bb.fade + 4, bb.title + 20);
        } else {
            AzazelTrueBeats.Refuse rb = new AzazelTrueBeats.Refuse();
            AutoShot.shots(AzazelTrueBeats.REFUSE, 6, rb.r1 + 24, rb.r2 + 24, rb.slam - 18, rb.slam + 4, rb.slam + 20, rb.title + 30, rb.release - 6);
        }
        int act = answer;
        AutoShot.step((mc, p) -> {
            AzazelTrueChoice.answer(act);
            return true;
        });
        AutoShot.wait(20);
        AutoShot.waitScene(act == 0 ? AzazelTrueBeats.BOW : AzazelTrueBeats.REFUSE);
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            for (var a : AzazelTrueDirector.near(p, 200)) {
                GroidCinematics.LOG.info("[autoshot] after the answer {}: state {} invisible {} health {}", act, a.getEntityData().get(AzazelHumanEntity.BOSS_STATE), a.isInvisible(), a.getHealth());
            }
            AutoShot.grab(mc, "az_true_after_answer_" + act + ".png");
            return true;
        });
    }

    private static void phases() {
        for (int ph = 1; ph <= 2; ph++) {
            final int phase = ph;
            AzazelTrueBeats.Phase b = new AzazelTrueBeats.Phase(ph);
            AutoShot.shots(AzazelTrueBeats.PHASE[ph - 1], 4, 12, b.a + 20, b.b + 20, b.rise + 6, b.blow - 4, b.blow + 6, b.release - 6);
            AutoShot.step((mc, p) -> {
                stand(p, 24);
                AutoShot.cmd(p, "groid boss azazel true hurt " + (phase == 1 ? 66 : 26));
                return true;
            });
            AutoShot.wait(40);
            AutoShot.waitScene(AzazelTrueBeats.PHASE[phase - 1]);
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> {
                for (var a : AzazelTrueDirector.near(p, 200)) {
                    GroidCinematics.LOG.info("[autoshot] after phase {}: state {} invisible {} health {}", phase, a.getEntityData().get(AzazelHumanEntity.BOSS_STATE), a.isInvisible(), a.getHealth());
                }
                AutoShot.grab(mc, "az_true_after_phase_" + phase + ".png");
                return true;
            });
        }
    }

    private static void death() {
        AzazelTrueBeats.Death b = new AzazelTrueBeats.Death();
        AutoShot.shots(AzazelTrueBeats.DEATH, 4, 30, b.d1 + 30, b.d2 + 40, b.d3 + 20, b.d3 + 60, b.d4 + 30, b.fall + 8, b.fall + 40, b.fall + 80, b.title + 20, b.release - 6);
        AutoShot.step((mc, p) -> {
            stand(p, 24);
            AutoShot.cmd(p, "groid boss azazel true kill");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.waitScene(AzazelTrueBeats.DEATH);
        AutoShot.wait(260);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] after the death: {} True Azazel(s) left", AzazelTrueDirector.near(p, 200).size());
            AutoShot.cmd(p, "groid boss azazel ledger get");
            AutoShot.grab(mc, "az_true_after_death.png");
            return true;
        });
    }

    private static void scout() {
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "az_true_scout_0.png");
            stand(p, 22);
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "az_true_scout_1.png");
            return true;
        });
    }
}
