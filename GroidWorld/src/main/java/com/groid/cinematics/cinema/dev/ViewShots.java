package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.view.BattleView;
import com.groid.cinematics.view.client.ViewClient;
import net.minecraft.world.phys.Vec3;

/**
 * Dev test for battle view ({@code -Pautoshot=battleview -Pautoshotgui}): {@code /groid view dummy} makes a stand-in player (full hotbar, armor,
 * food, experience, absorption, poison, hunger) and views it; its HUD and hands are filmed still and mid-swing, then the other two angles, then
 * {@code /view stop} must bring the body back where it was and take the dummy away. The armed zombie ({@code dummy mob}) checks a mob's view and the
 * guards. The log names every check ({@code grep "\[viewtest\]"}).
 */
final class ViewShots {
    private static Vec3 home;

    private ViewShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[viewtest] {}", s);
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            home = p.position();
            AutoShot.cmd(p, "groid view dummy");
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            log("viewing " + BattleView.viewing(p) + ", spectator " + p.isSpectator() + ", camera is " + (mc.getCameraEntity() == mc.player ? "SELF" : "the dummy"));
            log("effects shown: " + ViewClient.effectCount() + ", hands drawn " + ViewClient.drawsHands() + ", viewed on this client "
                    + (ViewClient.viewed() == null ? "NONE" : ViewClient.viewed().getName().getString()));
            AutoShot.grab(mc, "view_1_pov.png");
            BattleView.dummySwing();
            return true;
        });
        AutoShot.wait(3);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "view_1b_swing.png");
            ViewClient.nextAngle();
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "view_2_behind.png");
            ViewClient.nextAngle();
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "view_3_front.png");
            AutoShot.cmd(p, "view stop");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            log("after stop: viewing " + BattleView.viewing(p) + ", spectator " + p.isSpectator() + ", " + p.gameMode.getGameModeForPlayer()
                    + ", moved " + String.format("%.2f", p.position().distanceTo(home)) + " blocks from where it started, camera is "
                    + (mc.getCameraEntity() == mc.player ? "self" : "STILL THE DUMMY") + ", dummy player "
                    + (p.serverLevel().getPlayerByUUID(java.util.UUID.nameUUIDFromBytes("groidcinematics:viewdummy".getBytes())) == null ? "gone" : "STILL THERE"));
            AutoShot.grab(mc, "view_4_home.png");
            return true;
        });
        // a mob's view: its one hand, no food or experience
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid view dummy mob");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "view_5_mob.png");
            return true;
        });
        // the viewed one dies: the view ends and the viewer is themselves again
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=zombie,name=\"View Dummy\"]");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            log("dummy killed: viewing " + BattleView.viewing(p) + ", spectator " + p.isSpectator() + ", " + p.gameMode.getGameModeForPlayer()
                    + ", camera is " + (mc.getCameraEntity() == mc.player ? "self" : "STILL THE DUMMY"));
            return true;
        });
        // the viewer dies mid-view: they respawn as themselves, not as a spectator
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid view dummy mob");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @s");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            log("viewer killed: " + (mc.player.isDeadOrDying() ? "dead, respawning" : "ALIVE?"));
            if (mc.player.isDeadOrDying()) mc.player.respawn();
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            var sp = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            log("after respawn: viewing " + BattleView.viewing(sp) + ", spectator " + sp.isSpectator() + ", " + sp.gameMode.getGameModeForPlayer()
                    + ", camera is " + (mc.getCameraEntity() == mc.player ? "self" : "STILL THE DUMMY"));
            return true;
        });
    }
}
