package com.groid.cinematics.dragon.client;

import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.dragon.DragonWaking;
import net.minecraft.client.CameraType;

/**
 * Dev: AutoShot's {@code dragon*} modes, in the End of a normal world ({@code run/saves/dragon_end}).
 * {@code dragonclips}: every bbv clip on the sleeping dragon, from a spectator off its flank. {@code dragonwake}: walk up and wake it,
 * the Waking filmed at its beats, then the first half minute of the fight from behind the player. {@code dragonmoves}: each move in turn.
 * {@code dragonfight}: its numbers and damage, read from the log ({@code [cine]} chat lines): the pack's layers stripped, blows to the body
 * landing in full and back to back, the crystals breakable.
 */
public final class DragonShots {
    static final String[] CLIPS = {"ground_idle", "fly", "fire_fly", "go_dive", "dive", "latch", "breath_mid", "ground_fire", "stomp", "walk", "walk_up", "smack", "tower_attack", "roar", "slide", "tail", "bite", "ground_breath", "cutscene", "look_down", "walk_new", "flinch", "land", "crouch_takeoff", "collapsed", "shake_off", "look_around", "sniff", "wing_stretch", "growl"};
    static final String[] MOVES = {"smack", "stomp", "tail", "bite", "leap", "roar_volley", "ground_breath", "void_beam", "eruption", "tail_spin", "wing_gust", "takeoff", "strafe", "dive_bomb", "sky_lance", "snatch", "shulker_volley", "void_meteors", "gravity_well", "pillar_latch", "middle_breath", "final_dive", "void_nova", "rune_wall"};

    private DragonShots() {}

    public static void init() {
        if (!AutoShot.mode().startsWith("dragon")) return;
        AutoShot.world = "dragon_end";
        AutoShot.otherPlan = DragonShots::plan;
    }

    private static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "gamerule logAdminCommands false");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision infinite 0 true");
            AutoShot.cmd(p, "execute in minecraft:the_end run tp @s 70 90 0");
            return true;
        });
        AutoShot.wait(300);
        if (AutoShot.mode().equals("dragonritual")) {
            ritual();
            return;
        }
        // Better End Island: there is no dragon until its ritual has run
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dragon summon");
            return true;
        });
        AutoShot.wait(700);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=minecraft:enderman]");
            AutoShot.cmd(p, "groid dragon sleep");
            AutoShot.cmd(p, "groid dragon state");
            return true;
        });
        AutoShot.wait(40);
        switch (AutoShot.mode()) {
            case "dragonclips" -> clips();
            case "dragonreact" -> react();
            case "dragonwake" -> wake();
            case "dragonmoves" -> moves();
            case "dragonwings" -> wings();
            case "dragonfight" -> fight();
            case "dragonbrawl" -> brawl();
            case "dragonboxes" -> boxes();
            default -> {}
        }
    }

    private static void look(String from) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + from + " facing entity @e[type=minecraft:ender_dragon,limit=1] eyes");
            return true;
        });
        AutoShot.wait(3);
    }

    private static void clips() {
        look("34 78 22");
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "dragon_asleep.png");
            return true;
        });
        for (String c : CLIPS) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid dragon clip " + c);
                return true;
            });
            for (int i = 0; i < 4; i++) {
                final int n = i;
                AutoShot.wait(i == 0 ? 8 : 14);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "dragon_clip_" + c + "_" + n + ".png");
                    return true;
                });
            }
        }
    }

    /** Better End Island's summoning ritual, then the dragon's waking out of it, from the island's edge. */
    private static void ritual() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:night_vision infinite 0 true");
            AutoShot.cmd(p, "groid dragon summon");
            return true;
        });
        for (int i = 0; i < 24; i++) {
            final int n = i;
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s 34 82 24 facing 0 70 0");
                AutoShot.cmd(p, "groid dragon state");
                return true;
            });
            AutoShot.wait(3);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "dragon_ritual_" + n + ".png");
                return true;
            });
        }
    }

    private static void fight() {
        String d = "@e[type=minecraft:ender_dragon,limit=1]";
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback true");
            AutoShot.cmd(p, "groid dragon begin");
            // what the pack does to it: Auto Leveling's multiplier, the permanent Resistance III
            AutoShot.cmd(p, "attribute " + d + " minecraft:generic.max_health modifier add 6c1b2a4e-0000-4000-8000-00000000d001 test 30 multiply");
            AutoShot.cmd(p, "effect give " + d + " minecraft:resistance infinite 3");
            AutoShot.cmd(p, "effect give " + d + " minecraft:regeneration infinite 2");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dragon state");
            AutoShot.cmd(p, "data get entity " + d + " active_effects");
            AutoShot.cmd(p, "attribute " + d + " minecraft:generic.max_health get");
            // two blows in the same tick, both to the body (the damage command hits the body part)
            AutoShot.cmd(p, "damage " + d + " 100 minecraft:player_attack by @s");
            AutoShot.cmd(p, "damage " + d + " 100 minecraft:player_attack by @s");
            AutoShot.cmd(p, "groid dragon state");
            AutoShot.cmd(p, "data get entity @e[type=minecraft:end_crystal,limit=1] Invulnerable");
            AutoShot.cmd(p, "damage @e[type=minecraft:end_crystal,limit=1] 1 minecraft:player_attack by @s");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dragon state");
            AutoShot.cmd(p, "execute at " + d + " run tp @s ~30 ~12 ~30 facing entity " + d + " eyes");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);
            AutoShot.grab(mc, "dragon_fight_hitboxes.png");
            return true;
        });
    }

    /** The wings close up, lit, from above and both sides, on the fly and wing_stretch stances. */
    private static void wings() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:night_vision infinite 0 true");
            return true;
        });
        String[] views = {"~ ~26 ~2", "~-28 ~8 ~", "~28 ~8 ~", "~ ~-4 ~-28"};
        for (String c : new String[] {"fly", "wing_stretch", "ground_idle"}) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid dragon clip " + c);
                return true;
            });
            AutoShot.wait(30);
            for (int v = 0; v < views.length; v++) {
                final int n = v;
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "execute at @e[type=minecraft:ender_dragon,limit=1] run tp @s " + views[n] + " facing entity @e[type=minecraft:ender_dragon,limit=1] eyes");
                    return true;
                });
                AutoShot.wait(4);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "dragon_wing_" + c + "_" + n + ".png");
                    return true;
                });
            }
        }
    }

    /** The reaction clips (bbv's, under our names): six frames each. */
    private static void react() {
        look("20 86 12");
        for (String c : new String[] {"flinch", "land", "crouch_takeoff", "collapsed", "shake_off", "look_around", "sniff", "growl"}) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid dragon clip " + c);
                return true;
            });
            for (int i = 0; i < 6; i++) {
                final int n = i;
                AutoShot.wait(i == 0 ? 6 : 10);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "dragon_react_" + c + "_" + n + ".png");
                    return true;
                });
            }
            AutoShot.wait(70);
        }
    }

    private static void wake() {
        AutoShot.shots(DragonWaking.KEY, 5, 40, DragonWaking.EYES + 10, DragonWaking.EYES + 35, DragonWaking.RISE + 20, DragonWaking.RISE + 70, DragonWaking.TURN + 25,
                DragonWaking.ROAR + 10, DragonWaking.ROAR + 40, DragonWaking.STEP + 20, DragonWaking.SHOULDER + 20, DragonWaking.LEN - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "tp @s 45 75 0");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            // stand on the island 16 blocks from the portal: the ground's height there
            AutoShot.cmd(p, "spreadplayers 16 0 0 1 false @s");
            return true;
        });
        AutoShot.waitScene(DragonWaking.KEY);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return true;
        });
        for (int i = 0; i < 12; i++) {
            final int n = i;
            AutoShot.wait(50);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at @s run tp @s ~ ~ ~ facing entity @e[type=minecraft:ender_dragon,limit=1] eyes");
                return true;
            });
            AutoShot.wait(2);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "dragon_fight_" + n + ".png");
                return true;
            });
        }
    }

    /**
     * The AI left to fight: a creative player stands on the island while it wakes, fights on foot, takes off, comes down again and (its
     * crystals broken half way) fights to the end. Its state goes to the log every three seconds; a frame every six, over your shoulder.
     */
    private static void brawl() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback true");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "tp @s 45 75 0");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "spreadplayers 22 6 0 1 false @s");
            AutoShot.cmd(p, "groid dragon begin");
            AutoShot.cmd(p, "groid dragon phase 2");
            AutoShot.cmd(p, "groid dragon ground");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);
            return true;
        });
        for (int i = 0; i < 70; i++) {
            final int n = i;
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid dragon state");
                AutoShot.cmd(p, "execute as @e[type=minecraft:ender_dragon,limit=1] run tellraw @a [{\"text\":\"[brawl] dragon at \"},{\"nbt\":\"Pos\",\"entity\":\"@s\"}]");
                if (n == 40) AutoShot.cmd(p, "kill @e[type=minecraft:end_crystal]");
                if (n % 2 == 0) AutoShot.cmd(p, "execute at @s run tp @s ~ ~ ~ facing entity @e[type=minecraft:ender_dragon,limit=1] feet");
                return true;
            });
            if (n % 2 == 0) {
                AutoShot.wait(2);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "dragon_brawl_" + n + ".png");
                    return true;
                });
            }
        }
    }

    /**
     * Where its blows really land: each attack clip played on the standing dragon, the drawn head, claws, feet, tail tip and wingtips
     * logged every 2 ticks ({@code [boxes]}, blocks forward / right / up of its middle), and side and top frames with the hit parts drawn.
     */
    private static void boxes() {
        AutoShot.step((mc, p) -> {
            DragonAnimState.measure = true;
            AutoShot.cmd(p, "groid dragon begin");
            AutoShot.cmd(p, "groid dragon phase 3");
            AutoShot.cmd(p, "groid dragon ground");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at @e[type=minecraft:ender_dragon,limit=1] run tp @s ~ ~ ~ 0 0");
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);
            return true;
        });
        AutoShot.wait(10);
        for (String c : new String[] {"ground_idle", "smack", "stomp", "bite", "tail", "ground_breath", "slide"}) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid dragon clip " + c + " 1");
                return true;
            });
            for (int i = 0; i < 26; i++) {
                final int n = i;
                AutoShot.wait(2);
                AutoShot.step((mc, p) -> {
                    for (var e : mc.level.entitiesForRendering()) {
                        if (!(e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon d)) continue;
                        float yr = d.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD;
                        var f = new net.minecraft.world.phys.Vec3(net.minecraft.util.Mth.sin(yr), 0, -net.minecraft.util.Mth.cos(yr));
                        var r = new net.minecraft.world.phys.Vec3(-f.z, 0, f.x);
                        StringBuilder sb = new StringBuilder("[boxes] " + c + " t=" + (n * 2 + 2));
                        for (var b : new java.util.TreeMap<>(DragonAnimState.bones(d.getId())).entrySet()) {
                            var v = b.getValue().subtract(d.position());
                            sb.append(String.format(" %s=(%.1f %.1f %.1f)", b.getKey(), v.dot(f), v.dot(r), v.y));
                        }
                        for (var part : d.getSubEntities()) {
                            if (n > 0) break;
                            var v = part.position().subtract(d.position());
                            sb.append(String.format(" |%s (%.1f %.1f %.1f) %.1fx%.1f", part.name, v.dot(f), v.dot(r), v.y, part.getBbWidth(), part.getBbHeight()));
                        }
                        com.groid.cinematics.GroidCinematics.LOG.info(sb.toString());
                    }
                    return true;
                });
                if (n == 6 || n == 14) {
                    AutoShot.step((mc, p) -> {
                        AutoShot.cmd(p, "execute at @e[type=minecraft:ender_dragon,limit=1] run tp @s ^-22 ^4 ^2 facing entity @e[type=minecraft:ender_dragon,limit=1] feet");
                        return true;
                    });
                    AutoShot.wait(1);
                    AutoShot.step((mc, p) -> {
                        AutoShot.grab(mc, "dragon_boxes_" + c + "_" + n + ".png");
                        return true;
                    });
                }
            }
            AutoShot.wait(30);
        }
    }

    private static void moves() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "effect give @s minecraft:slow_falling infinite 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision infinite 0 true");
            AutoShot.cmd(p, "tp @s 30 78 12 facing 0 64 0");
            AutoShot.cmd(p, "groid dragon begin");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            return true;
        });
        AutoShot.wait(80);
        for (String m : MOVES) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s 30 78 12 facing 0 64 0");
                AutoShot.cmd(p, "groid dragon move " + m);
                return true;
            });
            for (int i = 0; i < 5; i++) {
                final int n = i;
                AutoShot.wait(24);
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "tp @s 30 78 12 facing entity @e[type=minecraft:ender_dragon,limit=1] eyes");
                    return true;
                });
                AutoShot.wait(2);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "dragon_move_" + m + "_" + n + ".png");
                    return true;
                });
            }
            AutoShot.wait(60);
        }
    }
}
