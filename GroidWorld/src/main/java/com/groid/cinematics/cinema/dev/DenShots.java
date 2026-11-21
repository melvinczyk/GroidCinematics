package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.ecology.den.Dens;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Dev test for the beast dens ({@code -Pautoshot=dens}): for each den, the player is taken past the far-out line of its dimension, the nearest den is
 * found the way /locate does, the player is set over its open (south) side looking in, and it is shot from two heights; the log says where it was and
 * whether its resident is home. {@code grep denstest run/logs/latest.log}; frames {@code dens_*}.
 */
final class DenShots {
    private DenShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[denstest] {}", s);
    }

    /** Livestock and zombies set round the resident: does it hunt them, and does a mob's blow hurt it less than a player's? */
    /**
     * Never stuck: a wild beast of this type is summoned 40 blocks off the player, sealed in a pit under two blocks of dirt and a block of stone
     * (stone: only a big one can dig it), nothing to chase and no home. In 30 s it must be out (dug or moved), not in blocks.
     */
    private static void entomb(String type) {
        java.util.UUID[] id = new java.util.UUID[1];
        int[] ground = new int[1];
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                ServerLevel level = p.serverLevel();
                var t = net.minecraft.world.entity.EntityType.byString(type).orElse(null);
                if (t == null || !(t.create(level) instanceof net.minecraft.world.entity.Mob r)) { log("entomb " + type + ": no such mob"); return; }
                BlockPos at = p.blockPosition().offset(40, 0, 0);
                for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) level.getChunk((at.getX() >> 4) + cx, (at.getZ() >> 4) + cz);   // generated first
                BlockPos c = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
                if (c.getY() < level.getMinBuildHeight() + 20) { log("entomb " + type + ": no ground at " + at.toShortString()); return; }
                int w = (int) Math.ceil(r.getBbWidth() / 2) + 1, hgt = (int) Math.ceil(r.getBbHeight()) + 1;
                int floor = c.getY() - hgt - 3;
                for (int x = -w - 1; x <= w + 1; x++)
                    for (int z = -w - 1; z <= w + 1; z++)
                        for (int y = floor - 1; y <= c.getY(); y++) {
                            boolean inside = Math.abs(x) <= w && Math.abs(z) <= w && y >= floor && y < floor + hgt;
                            var st = inside ? net.minecraft.world.level.block.Blocks.AIR : y == c.getY() - 2 ? net.minecraft.world.level.block.Blocks.STONE
                                    : net.minecraft.world.level.block.Blocks.DIRT;
                            level.setBlock(c.offset(x, y - c.getY(), z), st.defaultBlockState(), 2);
                        }
                r.moveTo(c.getX() + .5, floor, c.getZ() + .5, 0, 0);
                r.setPersistenceRequired();
                r.addTag(Dens.RESIDENT_TAG);          // wild, and left alone by the roaming sweep; no home set
                level.addFreshEntity(r);
                id[0] = r.getUUID(); ground[0] = c.getY();
                log("entomb " + type + ": sealed at y " + floor + ", ground " + c.getY() + ", body " + r.getBbWidth() + "x" + r.getBbHeight());
            });
            return true;
        });
        AutoShot.wait(600);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var r = id[0] == null ? null : p.serverLevel().getEntity(id[0]);
                if (r == null) { log("entomb " + type + ": gone"); return; }
                log("entomb " + type + ": after 30 s at y " + r.getBlockY() + " (" + (r.getBlockY() >= ground[0] - 1 ? "OUT" : "STILL IN") + ")"
                        + (r.level().noCollision(r.getBoundingBox().deflate(0.15)) ? ", clear" : ", IN BLOCKS"));
                r.discard();
            });
            return true;
        });
    }

    private static void temper(String name, BlockPos[] focus) {
        java.util.List<java.util.UUID> prey = new java.util.ArrayList<>();
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                if (focus[0] == null) return;
                ServerLevel level = p.serverLevel();
                for (int i = 0; i < 8; i++) {
                    var t = i < 5 ? net.minecraft.world.entity.EntityType.COW : net.minecraft.world.entity.EntityType.ZOMBIE;
                    var m = t.create(level);
                    m.moveTo(focus[0].getX() + 8 * Math.cos(i), focus[0].getY() + 1, focus[0].getZ() + 8 * Math.sin(i), 0, 0);
                    m.setPersistenceRequired();
                    level.addFreshEntity(m);
                    prey.add(m.getUUID());
                }
                log(name + ": set 5 cows and 3 zombies round the resident");
            });
            return true;
        });
        AutoShot.wait(600);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                ServerLevel level = p.serverLevel();
                int alive = 0;
                for (var id : prey) { var e = level.getEntity(id); if (e != null && e.isAlive()) alive++; }
                var res = level.getEntities((Entity) null, new AABB(focus[0]).inflate(80, 60, 80), e -> e.getTags().contains(Dens.RESIDENT_TAG));
                if (res.isEmpty()) { log(name + ": temper: no resident"); return; }
                var r = (net.minecraft.world.entity.LivingEntity) res.get(0);
                log(name + ": temper: after 30 s " + alive + " of 8 still alive; resident " + r.blockPosition().toShortString() + " target " + (r instanceof net.minecraft.world.entity.Mob mm && mm.getTarget() != null ? mm.getTarget().getType().getDescriptionId() : "none")
                        + ", home " + (r.getPersistentData().contains("groid_home") ? BlockPos.of(r.getPersistentData().getLong("groid_home")).toShortString() : "none"));
                var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
                z.moveTo(r.getX(), r.getY(), r.getZ());
                float h0 = r.getHealth();
                r.invulnerableTime = 0;
                r.hurt(level.damageSources().mobAttack(z), 50F);
                float h1 = r.getHealth();
                r.invulnerableTime = 0;
                r.hurt(level.damageSources().playerAttack(p), 50F);
                float h2 = r.getHealth();
                log(name + ": temper: a zombie's 50 took " + (h0 - h1) + ", a player's 50 took " + (h1 - h2));
            });
            return true;
        });
        AutoShot.wait(20);
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set 6000");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            return true;
        });
        String[][] dens = {{"honey_hollow", "minecraft:overworld", "26000", "minecraft:forest"}, {"mud_wallow", "minecraft:overworld", "26000", "minecraft:badlands"},
                {"fang_cave", "minecraft:overworld", "26000", "minecraft:snowy_plains"}, {"ore_gnawings", "minecraft:the_nether", "5000", "minecraft:basalt_deltas"},
                {"under_roost", "minecraft:the_end", "9000", "minecraft:end_highlands"},
                {"tide_grotto", "minecraft:overworld", "26000", "minecraft:beach"}, {"shadow_hollow", "minecraft:overworld", "26000", "minecraft:dark_forest"},
                {"floe_hole", "minecraft:overworld", "26000", "minecraft:snowy_plains"}, {"rubbing_rock", "minecraft:overworld", "26000", "minecraft:savanna"},
                {"boulder_field", "minecraft:overworld", "26000", "minecraft:windswept_gravelly_hills"}, {"boulder_pond", "minecraft:the_nether", "5000", "minecraft:crimson_forest"},
                {"trample_clearing", "minecraft:overworld", "26000", "minecraft:jungle"}, {"mud_mire", "minecraft:overworld", "26000", "minecraft:swamp"},
                {"swallow_grove", "minecraft:overworld", "26000", "minecraft:forest"}, {"storm_crag", "minecraft:overworld", "26000", "minecraft:taiga"},
                {"girros_warren", "minecraft:overworld", "26000", "minecraft:plains"}, {"glacier_slide", "minecraft:overworld", "26000", "minecraft:snowy_slopes"},
                {"thunderhead_spire", "minecraft:overworld", "26000", "minecraft:stony_peaks"},
                {"troop_hollow", "minecraft:overworld", "26000", "minecraft:snowy_slopes"}, {"blind_drip", "minecraft:overworld", "26000", "minecraft:snowy_plains"},
                {"abyss_trench", "minecraft:overworld", "26000", "minecraft:beach"}, {"rooting_grounds", "minecraft:overworld", "26000", "minecraft:taiga"},
                {"calving_ground", "minecraft:overworld", "26000", "minecraft:snowy_plains"}, {"frost_wallow", "minecraft:overworld", "26000", "minecraft:snowy_slopes"},
                {"soul_crag", "minecraft:the_nether", "5000", "minecraft:soul_sand_valley"},
                {"sap_tree", "minecraft:overworld", "26000", "minecraft:dark_forest"}, {"bloom_ambush", "minecraft:overworld", "26000", "minecraft:flower_forest"},
                {"stone_garden", "minecraft:overworld", "26000", "minecraft:swamp"}, {"froth_bank", "minecraft:overworld", "26000", "minecraft:mangrove_swamp"},
                {"sky_stack", "minecraft:overworld", "26000", "minecraft:beach"}, {"sand_burrow", "minecraft:overworld", "26000", "minecraft:desert"},
                {"bone_gully", "minecraft:overworld", "26000", "minecraft:badlands"}, {"hanging_grotto", "minecraft:overworld", "26000", "minecraft:birch_forest"},
                {"dark_fissure", "minecraft:overworld", "26000", "minecraft:windswept_hills"}, {"thorn_ledge", "minecraft:the_nether", "5000", "minecraft:crimson_forest"},
                {"rathalos_eyrie", "minecraft:overworld", "26000", "minecraft:windswept_hills"}};
        String only = System.getProperty("groidcine.densonly", "");
        if (only.isEmpty() || only.contains("entomb"))       // never stuck: a small beast (soil only), a middling one, a big one (digs stone)
            for (String t : new String[]{"groidcinematics:m3h_basarios", "groidcinematics:m3h_arzuros", "groidcinematics:um_great_jagras"}) entomb(t);
        for (String[] d : dens) {
            String name = d[0], dim = d[1];
            if (!only.isEmpty() && !java.util.Arrays.asList(only.split(",")).contains(name)) continue;
            int from = Integer.parseInt(d[2]);
            BlockPos[] found = new BlockPos[1];
            boolean[] ready = new boolean[1];
            BlockPos[] focus = new BlockPos[1];
            net.minecraft.world.level.levelgen.structure.Structure[] st = new net.minecraft.world.level.levelgen.structure.Structure[1];
            for (int attempt = 0; attempt < 4; attempt++) {
                int o = from + attempt * 1600;
                BlockPos[] site = new BlockPos[1];
                boolean[] go = new boolean[1];
                AutoShot.step((mc, p) -> {
                    if (found[0] != null) return true;
                    AutoShot.cmd(p, "execute in " + dim + " run tp @s " + o + " 140 " + o);
                    return true;
                });
                AutoShot.wait(60);
                AutoShot.step((mc, p) -> {
                    if (found[0] != null) { go[0] = true; return true; }
                    p.getServer().execute(() -> {
                        ServerLevel level = p.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dim)));
                        var b = level.findClosestBiome3d(hb -> hb.is(new ResourceLocation(d[3])), new BlockPos(o, 64, o), 3200, 32, 64);
                        if (b == null) log(name + ": no " + d[3] + " near " + o);
                        else {
                            site[0] = b.getFirst();
                            AutoShot.cmd(p, "execute in " + dim + " run tp @s " + site[0].getX() + " 160 " + site[0].getZ());
                        }
                        go[0] = true;
                    });
                    return true;
                });
                AutoShot.step((mc, p) -> go[0]);
                AutoShot.wait(160);
                AutoShot.step((mc, p) -> {
                    if (found[0] != null || site[0] == null) return true;
                    p.getServer().execute(() -> {
                        ServerLevel level = p.serverLevel();
                        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
                        st[0] = reg.get(new ResourceLocation("groidcinematics", "den/" + name));
                        BlockPos at = site[0];
                        int ok = p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4),
                                "place structure groidcinematics:den/" + name + " " + at.getX() + " " + at.getY() + " " + at.getZ());
                        log(name + ": " + d[3] + " at " + at.toShortString() + " /place -> " + (ok > 0 ? "placed" : "refused (water, slope or no floor)"));
                        if (ok > 0) found[0] = at;
                    });
                    return true;
                });
                AutoShot.wait(20);
            }
            AutoShot.wait(200);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    if (found[0] == null) return;
                    ServerLevel level = p.serverLevel();
                    var start = level.structureManager().getStructureWithPieceAt(found[0], st[0]);
                    var res = level.getEntities((Entity) null, new AABB(found[0]).inflate(64, 128, 64), e -> e.getTags().contains(Dens.RESIDENT_TAG));
                    BlockPos c = found[0];
                    int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, c.getX(), c.getZ());
                    log(name + ": generated " + start.isValid() + (start.isValid() ? " box " + start.getBoundingBox() : "") + "; residents " + res.size()
                            + (res.isEmpty() ? "" : " (" + res.get(0).getType().getDescriptionId() + " at " + res.get(0).blockPosition().toShortString()
                            + (res.get(0).level().noCollision(res.get(0).getBoundingBox().deflate(0.15)) ? ", clear" : ", IN BLOCKS") + ")") + "; top at centre " + top);
                    int y = start.isValid() ? start.getBoundingBox().maxY() : top;
                    BlockPos f = res.isEmpty() ? c.atY(top) : res.get(0).blockPosition();
                    focus[0] = f;
                    AutoShot.cmd(p, "tp @s " + (f.getX() + 0.5) + " " + (f.getY() + 24) + " " + (f.getZ() + 40.5) + " 180 30");
                });
                return true;
            });
            AutoShot.wait(80);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "dens_" + name + "_a.png"); return true; });
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    if (found[0] == null || focus[0] == null) return;
                    BlockPos f = focus[0];
                    AutoShot.cmd(p, "tp @s " + (f.getX() + 0.5) + " " + (f.getY() + 9) + " " + (f.getZ() + 24.5) + " 180 15");
                });
                return true;
            });
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "dens_" + name + "_b.png"); return true; });
            if (name.equals("honey_hollow") || name.equals("mud_wallow")) temper(name, focus);
        }
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] done");
            mc.stop();
            return true;
        });
    }
}
