package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.legendary.paladin.PaladinBeats;
import net.minecraft.server.level.ServerPlayer;

/**
 * Dev: AutoShot's {@code paladin*} modes, filmed in his real boss room (Legendary Monsters' Collapsed Kingdom arena, placed whole in the
 * superflat): that is where every scene of his plays.
 * <ul>
 * <li>{@code paladin}: the full run on one Paladin — the Cursed Oath (a sleeping summon, woken by the join), Orion (his phase by
 *     command), Released (killed).</li>
 * <li>{@code paladinwake}: the Cursed Oath alone (the structure's own sleeper, woken by the approach).</li>
 * <li>{@code paladinshort}: the stinger (a Paladin summoned already awake).</li>
 * <li>{@code paladinphase}: Orion alone (a quiet awake summon, then the phase by command).</li>
 * <li>{@code paladinlate}: Orion then Released, on one Paladin (a quiet awake summon).</li>
 * <li>{@code paladindeath}: Released alone (a quiet awake summon, then killed).</li>
 * </ul>
 */
public final class PaladinShots {
    /**
     * His real boss room: Legendary Monsters' own {@code collapsed_kingdom_arena} template placed whole (its walls, its sleeping guards and
     * apostles, the sleeping Paladin where the structure puts him), its corner here. He sleeps at template (23.5, 4, 28.5), so at
     * ({@link #CX}, {@link #Y}, {@link #CZ}); the room is an oval about 40 across and 24 deep round him, its ceiling 17 over the floor.
     */
    /** A mode ending in {@code real} runs in a normal generated world, the room set down inside the stone (as a player meets it), not in open air over a superflat. */
    static final boolean REAL = AutoShot.mode().endsWith("real");
    static final int OX = 6000, OY = REAL ? 12 : 60, OZ = 6000;
    static final double CX = OX + 23.5, CZ = OZ + 28.5;
    static final int Y = OY + 4;

    private PaladinShots() {}

    private static void cmd(ServerPlayer p, String c) {
        AutoShot.cmd(p, c);
    }

    public static void plan() {
        String mode = AutoShot.mode();
        if (REAL) mode = mode.substring(0, mode.length() - 4);
        arrive();
        switch (mode) {
            case "paladinwake" -> wake();
            case "paladinshort" -> shortWake();
            case "paladinphase" -> {
                quietSummon();
                phase();
            }
            case "paladinlate" -> {
                // his second phase and his death, on one Paladin
                quietSummon();
                phase();
                death();
            }
            case "paladindeath" -> {
                quietSummon();
                death();
            }
            default -> {
                wake();
                phase();
                death();
            }
        }
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] paladin filmed");
            return true;
        });
    }

    /** The arena: gamerules, the real room placed with the director quiet, the player standing in it 8 blocks before the sleeper. */
    private static void arrive() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "groid paladin quiet on");
            AutoShot.cmd(p, "tp @s " + CX + " " + (Y + 30) + " " + CZ + " 0 90");
            return true;
        });
        AutoShot.wait(REAL ? 400 : 30);
        AutoShot.step((mc, p) -> {
            cmd(p, "forceload add " + (OX - 8) + " " + (OZ - 8) + " " + (OX + 56) + " " + (OZ + 66));
            cmd(p, "kill @e[type=!player,distance=..120]");
            return true;
        });
        AutoShot.wait(REAL ? 300 : 40);
        AutoShot.step((mc, p) -> {
            cmd(p, "place template legendary_monsters:collapsed_kingdom_arena " + OX + " " + OY + " " + OZ);
            return true;
        });
        AutoShot.wait(REAL ? 200 : 60);
        AutoShot.step((mc, p) -> {
            // inside, on the short axis before him (the tightest way into his room), facing him
            AutoShot.cmd(p, "tp @s " + CX + " " + Y + " " + (CZ - 8) + " 0 10");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "paladin_arena.png");
            return true;
        });
        AutoShot.wait(10);
    }

    /** The structure's own sleeper: the director let loose with the player standing in his room (the approach wakes him). */
    private static void wake() {
        PaladinBeats.Wake b = new PaladinBeats.Wake();
        AutoShot.shots(PaladinBeats.WAKE,
                0, 50, 110, b.gate + 30, b.memory + 30, b.kingdom + 70, b.warden + 24, b.cold + 30, b.helvar + 60, b.arrive - 20,
                b.souls + 20, b.theft + 10, b.theft + 50, b.theft + 100, b.fight - 20, b.fight + 20, b.fight + 50, b.fight + 85,
                b.fight + 120, b.leap + 30, b.sealed + 8, b.verdict + 20, b.curse + 60, b.back + 20, b.slain + 50, b.seal + 16,
                b.plea + 40, b.rise + 50, b.rise + 120, b.shadow + 18, b.title + 30, b.release - 20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid paladin quiet off");
            return true;
        });
        AutoShot.waitScene(PaladinBeats.WAKE);
        AutoShot.wait(60);
    }

    /** An awake summon: the short stinger (the mod's own join, not the arena's sleeper). */
    private static void shortWake() {
        AutoShot.shots(PaladinBeats.WAKE_SHORT, 0, 14, 30, 60, 100, 130, 160);
        AutoShot.step((mc, p) -> {
            cmd(p, "summon legendary_monsters:posessed_paladin " + CX + " " + Y + " " + CZ);
            return true;
        });
        AutoShot.waitScene(PaladinBeats.WAKE_SHORT);
        AutoShot.wait(60);
    }

    /** An awake Paladin with the director off: for the phase and the death to start from the command alone. */
    private static void quietSummon() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid paladin quiet on");
            // any Paladin already here (the arena's sleeper, or one the saved world woke into a scene) out of the way: stopped,
            // sent below the room (dying, he lingers 100 ticks) and killed
            cmd(p, "groid scene stop");
            cmd(p, "tp @e[type=legendary_monsters:posessed_paladin] " + CX + " " + (OY - 100) + " " + CZ);
            cmd(p, "kill @e[type=legendary_monsters:posessed_paladin]");
            // marked woken: his intro has passed, so only the command starts a scene on him
            cmd(p, "summon legendary_monsters:posessed_paladin " + CX + " " + Y + " " + CZ + " {ForgeData:{GroidCineWoken:1b}}");
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid paladin quiet off");
            return true;
        });
        AutoShot.wait(20);
    }

    private static void phase() {
        PaladinBeats.Phase b = new PaladinBeats.Phase();
        AutoShot.shots(PaladinBeats.PHASE2,
                10, b.stamp + 20, b.grip + 20, b.memory + 24, b.mine + 10, b.king + 30, b.morph + 20, b.morph + 60, b.torn + 10,
                b.morph + 120, b.now + 6, b.orion + 6, b.cut + 12, b.cut + 40, b.release - 20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid paladin phase");
            return true;
        });
        AutoShot.waitScene(PaladinBeats.PHASE2);
        AutoShot.wait(60);
    }

    private static void death() {
        PaladinBeats.Death b = new PaladinBeats.Death();
        AutoShot.shots(PaladinBeats.DEATH,
                20, 50, b.iAm + 4, b.free + 16, b.thanks + 30, b.thanks + 80, b.knights + 30, b.march + 40, b.rest + 10, b.rest + 40,
                b.kneel + 30, b.name + 20, b.rise + 8, b.rise + 44, b.title + 8, b.title + 44, b.release - 20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid paladin death");
            return true;
        });
        AutoShot.waitScene(PaladinBeats.DEATH);
        AutoShot.wait(80);
    }
}
