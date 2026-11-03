package com.groid.cinematics.memory.delve;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Dev tool: every room file of a delve set placed raw (jigsaws, markers and event blocks as authored) in a labelled grid, so they can be walked,
 * edited by hand and saved back to the exact file each came from. See docs/DELVE_ROOMS.md ("Editing rooms in game").
 *
 * <p>Rooms are read from the source tree ({@code <gameDir>/../src/main/resources/...}, or {@code -Dgroid.rooms.root=...}), not the jar, so a
 * saved edit shows up on the next {@code place} with no rebuild. Each placed room is recorded in {@code <gameDir>/delve_rooms/<set>.json} with a
 * hash of what was placed: that is how a room counts as modified, and how a save knows which file it belongs to. A save writes exactly the
 * recorded box, after copying the file to {@code <gameDir>/delve_rooms/backups/<set>/}.
 */
public final class RoomShowcase {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int ROW_WIDTH = 240, GAP = 8;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private RoomShowcase() {}

    /** One placed room. {@code file} is relative to the structures root, no extension: it is the room's identity. */
    private static final class Entry {
        String label, file, role;
        int x, y, z, sx, sy, sz, jigsaws;
        String hash;
        List<Mark> marks = new ArrayList<>();               // the spawn spots (coloured concrete): hidden while the room is shown, put back when it is saved
        boolean saved;
        BlockPos pos() { return new BlockPos(x, y, z); }
        Vec3i size() { return new Vec3i(sx, sy, sz); }
    }

    /** A spawn marker: data the floor builder reads and removes, so it is shown as nothing here and written back as it was. */
    private static final class Mark {
        int x, y, z;
        String block;
    }

    private static final class Registry {
        String set, dimension;
        List<Entry> rooms = new ArrayList<>();
    }

    // ---- paths ----

    private static Path root() {
        String p = System.getProperty("groid.rooms.root");
        return p != null ? Path.of(p) : FMLPaths.GAMEDIR.get().getParent().resolve("src/main/resources/data/groidcinematics/structures");
    }

    private static Path store() {
        return FMLPaths.GAMEDIR.get().resolve("delve_rooms");
    }

    private static Registry read(String set) {
        Path f = store().resolve(set + ".json");
        if (!Files.isRegularFile(f)) return null;
        try {
            return GSON.fromJson(Files.readString(f, StandardCharsets.UTF_8), Registry.class);
        } catch (Exception e) {
            GroidCinematics.LOG.error("[rooms] cannot read {}", f, e);
            return null;
        }
    }

    private static void write(Registry r) throws IOException {
        Files.createDirectories(store());
        Files.writeString(store().resolve(r.set + ".json"), GSON.toJson(r), StandardCharsets.UTF_8);
    }

    // ---- the set's files ----

    /** Every room file of the set: the pieces' templates and variants in the set's order, then any other file in {@code <set>/delve} (flagged UNWIRED). */
    private static List<String[]> files(String set) throws IOException {
        List<String[]> out = new ArrayList<>();   // {file, role}
        Set<String> seen = new LinkedHashSet<>();
        Theme theme = null;
        for (Theme t : DelveData.themes()) if (t.id().equals(set)) theme = t;
        if (theme != null) for (Theme.Piece p : theme.pieces()) {
            String kinds = p.kinds().isEmpty() ? role(theme, p) : p.kinds().toString().toLowerCase().replace("[", "").replace("]", "");
            if (seen.add(p.template().getPath())) out.add(new String[]{p.template().getPath(), kinds});
            for (ResourceLocation v : p.variants()) if (seen.add(v.getPath())) out.add(new String[]{v.getPath(), "variant of " + p.id()});
        }
        Path dir = root().resolve(set).resolve("delve");
        if (Files.isDirectory(dir)) try (Stream<Path> s = Files.list(dir)) {
            for (Path f : s.sorted().toList()) {
                String n = f.getFileName().toString();
                if (!n.endsWith(".nbt")) continue;
                String rel = set + "/delve/" + n.substring(0, n.length() - 4);
                if (seen.add(rel)) out.add(new String[]{rel, "UNWIRED"});
            }
        }
        return out;
    }

    private static String role(Theme t, Theme.Piece p) {
        if (p.id().equals(t.start())) return "entrance";
        if (p.id().equals(t.guardian())) return "guardian";
        if (p.id().equals(t.bossRoom())) return "boss";
        return "room";
    }

    /** Exactly as authored: no neighbour or shape updates (they would reconnect bars, snuff lit lamps, add empty item lists), no entities. */
    private static StructurePlaceSettings place() {
        return new StructurePlaceSettings().setIgnoreEntities(true).setKnownShape(true);
    }

    /** Placing leaves fluid and block ticks scheduled (lava spreading, lamps snuffing): drop them so the room stays as authored until it is edited. */
    private static void still(ServerLevel level, BlockPos at, Vec3i size) {
        net.minecraft.world.level.levelgen.structure.BoundingBox box = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(at, at.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1));
        level.getFluidTicks().clearArea(box);
        level.getBlockTicks().clearArea(box);
    }

    /** Spawn markers out of the world (air), remembered in {@code e}. */
    private static void hide(ServerLevel level, StructureTemplate t, BlockPos at, Entry e) {
        for (net.minecraft.world.level.block.Block m : Floor.MARKERS)
            for (StructureTemplate.StructureBlockInfo info : t.filterBlocks(at, place(), m)) {
                Mark k = new Mark();
                k.x = info.pos().getX();
                k.y = info.pos().getY();
                k.z = info.pos().getZ();
                k.block = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(m).toString();
                e.marks.add(k);
                level.setBlock(info.pos(), Blocks.AIR.defaultBlockState(), 2 | 16);
            }
    }

    private static StructureTemplate load(ServerLevel level, String file) throws IOException {
        StructureTemplate t = new StructureTemplate();
        t.load(level.holderLookup(Registries.BLOCK), NbtIo.readCompressed(root().resolve(file + ".nbt").toFile()));
        return t;
    }

    // ---- baselines: what each room was when placed or last saved, kept to say what an edit changed ----

    private static Path baseline(String set, Entry e) {
        return store().resolve("baseline").resolve(set).resolve(e.label + ".nbt");
    }

    private static void keep(String set, Entry e, CompoundTag cap) {
        try {
            Files.createDirectories(baseline(set, e).getParent());
            NbtIo.writeCompressed(cap, baseline(set, e).toFile());
        } catch (IOException ex) {
            GroidCinematics.LOG.warn("[rooms] cannot keep the baseline of {}: {}", e.label, ex.toString());
        }
    }

    /** Up to {@code max} cells that differ between two captures of a room, as text. */
    private static List<String> diff(CompoundTag a, CompoundTag b, int max) {
        java.util.Map<Long, String> ma = cells(a), mb = cells(b);
        List<String> out = new ArrayList<>();
        Set<Long> keys = new java.util.TreeSet<>(ma.keySet());
        keys.addAll(mb.keySet());
        int n = 0;
        for (long k : keys) {
            String x = ma.getOrDefault(k, "air"), y = mb.getOrDefault(k, "air");
            if (x.equals(y)) continue;
            if (n++ < max) out.add(BlockPos.of(k).toShortString() + ": " + x + " -> " + y);
        }
        if (n > max) out.add("... " + (n - max) + " more");
        return out;
    }

    private static java.util.Map<Long, String> cells(CompoundTag t) {
        ListTag pal = t.getList("palette", Tag.TAG_COMPOUND);
        java.util.Map<Long, String> m = new java.util.HashMap<>();
        ListTag blocks = t.getList("blocks", Tag.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag b = blocks.getCompound(i);
            CompoundTag st = pal.getCompound(b.getInt("state"));
            String name = st.getString("Name");
            if (name.endsWith(":air")) continue;
            ListTag p = b.getList("pos", Tag.TAG_INT);
            m.put(new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)).asLong(), name + (st.contains("Properties") ? st.getCompound("Properties").toString() : "") + (b.contains("nbt") ? " " + b.getCompound("nbt") : ""));
        }
        return m;
    }

    // ---- capture ----

    private static CompoundTag capture(ServerLevel level, Entry e) {
        StructureTemplate t = new StructureTemplate();
        t.fillFromWorld(level, e.pos(), e.size(), false, Blocks.STRUCTURE_VOID);
        CompoundTag out = t.save(new CompoundTag());
        ListTag blocks = out.getList("blocks", Tag.TAG_COMPOUND);
        ListTag pal = out.getList("palette", Tag.TAG_COMPOUND);
        for (Mark k : e.marks) {                         // a marker's cell, if still empty, written back as the marker
            BlockPos rel = new BlockPos(k.x, k.y, k.z).subtract(e.pos());
            if (!level.getBlockState(new BlockPos(k.x, k.y, k.z)).isAir()) continue;
            int idx = -1;
            for (int i = 0; i < pal.size(); i++) if (pal.getCompound(i).getString("Name").equals(k.block) && !pal.getCompound(i).contains("Properties")) idx = i;
            if (idx < 0) {
                CompoundTag st = new CompoundTag();
                st.putString("Name", k.block);
                pal.add(st);
                idx = pal.size() - 1;
            }
            int at = -1;
            for (int i = 0; i < blocks.size(); i++) {
                ListTag q = blocks.getCompound(i).getList("pos", Tag.TAG_INT);
                if (q.getInt(0) == rel.getX() && q.getInt(1) == rel.getY() && q.getInt(2) == rel.getZ()) at = i;
            }
            CompoundTag b = new CompoundTag();
            ListTag pos = new ListTag();
            pos.add(net.minecraft.nbt.IntTag.valueOf(rel.getX()));
            pos.add(net.minecraft.nbt.IntTag.valueOf(rel.getY()));
            pos.add(net.minecraft.nbt.IntTag.valueOf(rel.getZ()));
            b.put("pos", pos);
            b.putInt("state", idx);
            if (at >= 0) blocks.set(at, b);
            else blocks.add(b);
        }
        out.put("palette", pal);
        out.put("blocks", blocks);
        for (int i = 0; i < blocks.size(); i++) {      // a hopper ticks its cooldown up as the world runs: that is not an edit
            CompoundTag n = blocks.getCompound(i).contains("nbt") ? blocks.getCompound(i).getCompound("nbt") : null;
            if (n != null && n.getString("id").equals("minecraft:hopper")) n.putInt("TransferCooldown", -1);
        }
        return out;
    }

    private static String hash(CompoundTag tag) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-1").digest(tag.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder b = new StringBuilder();
            for (byte x : d) b.append(String.format("%02x", x));
            return b.toString();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** How many of the capture's blocks are {@code block} (a palette name), or, with null, how many are not air. */
    private static int count(CompoundTag tag, String block) {
        ListTag pal = tag.getList("palette", Tag.TAG_COMPOUND);
        Set<Integer> match = new LinkedHashSet<>();
        for (int i = 0; i < pal.size(); i++) {
            String n = pal.getCompound(i).getString("Name");
            if (block == null ? !n.endsWith("air") : n.equals(block)) match.add(i);
        }
        int c = 0;
        ListTag blocks = tag.getList("blocks", Tag.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) if (match.contains(blocks.getCompound(i).getInt("state"))) c++;
        return c;
    }

    // ---- commands ----

    public static int place(CommandSourceStack s, String set, boolean force) {
        ServerLevel level = s.getLevel();
        Registry old = read(set);
        if (old != null && !force) {
            int dirty = 0;
            ServerLevel ol = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(old.dimension)));
            if (ol != null) for (Entry e : old.rooms) if (!hash(capture(ol, e)).equals(e.hash)) dirty++;
            if (dirty > 0) {
                s.sendFailure(Component.literal(dirty + " placed " + set + " rooms have edits that are not saved. Save them (rooms save " + set + "), or place again with force to throw them away."));
                return 0;
            }
        }
        List<String[]> files;
        try {
            files = files(set);
        } catch (IOException e) {
            s.sendFailure(Component.literal("Cannot list the rooms of " + set + ": " + e.getMessage()));
            return 0;
        }
        if (files.isEmpty()) {
            s.sendFailure(Component.literal("No rooms found for '" + set + "' (looked in " + root().resolve(set).resolve("delve") + ")."));
            return 0;
        }
        if (old != null) clear(s.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(old.dimension))), old);
        Registry r = new Registry();
        r.set = set;
        r.dimension = level.dimension().location().toString();
        BlockPos origin = BlockPos.containing(s.getPosition());
        int x = origin.getX(), z = origin.getZ(), rowDepth = 0, y = origin.getY();
        List<String> failed = new ArrayList<>();
        for (String[] f : files) {
            StructureTemplate t;
            try {
                t = load(level, f[0]);
            } catch (Exception ex) {
                failed.add(f[0] + " (" + ex.getMessage() + ")");
                continue;
            }
            Vec3i size = t.getSize();
            if (x > origin.getX() && x + size.getX() > origin.getX() + ROW_WIDTH) {
                x = origin.getX();
                z += rowDepth + GAP;
                rowDepth = 0;
            }
            BlockPos at = new BlockPos(x, y, z);
            base(level, at, size);
            t.placeInWorld(level, at, at, place(), level.getRandom(), 2 | 16);
            still(level, at, size);
            Entry e = new Entry();
            hide(level, t, at, e);
            e.file = f[0];
            e.label = f[0].substring(f[0].lastIndexOf('/') + 1);
            e.role = f[1];
            e.x = at.getX();
            e.y = at.getY();
            e.z = at.getZ();
            e.sx = size.getX();
            e.sy = size.getY();
            e.sz = size.getZ();
            CompoundTag cap = capture(level, e);
            e.hash = hash(cap);
            e.jigsaws = count(cap, "minecraft:jigsaw");
            keep(set, e, cap);
            r.rooms.add(e);
            sign(level, e);
            x += size.getX() + GAP;
            rowDepth = Math.max(rowDepth, size.getZ());
        }
        try {
            write(r);
        } catch (IOException ex) {
            s.sendFailure(Component.literal("Placed, but could not record the rooms: " + ex.getMessage() + ". Saving will not work."));
            return 0;
        }
        int n = r.rooms.size();
        s.sendSuccess(() -> Component.literal("Placed " + n + " of " + files.size() + " " + set + " rooms from " + root().resolve(set) + ", starting at " + origin.toShortString() + "."), true);
        for (String f : failed) s.sendFailure(Component.literal("Not placed: " + f));
        return failed.isEmpty() ? n : 0;
    }

    /** A stone floor a block under the room and a block round it, so the grid reads in a void or a hillside alike. */
    private static void base(ServerLevel level, BlockPos at, Vec3i size) {
        for (int dx = -1; dx <= size.getX(); dx++)
            for (int dz = -1; dz <= size.getZ(); dz++) level.setBlock(at.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
    }

    private static void sign(ServerLevel level, Entry e) {
        BlockPos p = new BlockPos(e.x + 1, e.y, e.z - 2);
        level.setBlock(p.below(), Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
        level.setBlock(p, Blocks.OAK_SIGN.defaultBlockState().setValue(net.minecraft.world.level.block.StandingSignBlock.ROTATION, 8), 2);
        BlockEntity be = level.getBlockEntity(p);
        if (!(be instanceof SignBlockEntity sb)) return;
        List<String> lines = new ArrayList<>();
        String l = e.label;
        while (l.length() > 15) {
            lines.add(l.substring(0, 15));
            l = l.substring(15);
        }
        lines.add(l);
        lines.add(e.sx + "x" + e.sy + "x" + e.sz);
        lines.add(e.role.length() > 15 ? e.role.substring(0, 15) : e.role);
        SignText t = new SignText();
        for (int i = 0; i < 4 && i < lines.size(); i++) t = t.setMessage(i, Component.literal(lines.get(i)));
        sb.setText(t.setColor(DyeColor.BLACK), true);
        sb.setChanged();
        level.sendBlockUpdated(p, level.getBlockState(p), level.getBlockState(p), 3);
    }

    private static void clear(ServerLevel level, Registry r) {
        if (level == null) return;
        for (Entry e : r.rooms) {
            for (int dx = -2; dx <= e.sx + 1; dx++)
                for (int dz = -3; dz <= e.sz + 1; dz++)
                    for (int dy = -1; dy < e.sy; dy++) level.setBlock(e.pos().offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
        }
    }

    public static int clear(CommandSourceStack s, String set, boolean force) {
        Registry r = read(set);
        if (r == null) {
            s.sendFailure(Component.literal("No " + set + " showcase is recorded."));
            return 0;
        }
        ServerLevel level = level(s, r);
        if (level == null) return 0;
        if (!force) {
            int dirty = 0;
            for (Entry e : r.rooms) if (!hash(capture(level, e)).equals(e.hash)) dirty++;
            if (dirty > 0) {
                s.sendFailure(Component.literal(dirty + " rooms have unsaved edits; save them or clear with force."));
                return 0;
            }
        }
        clear(level, r);
        try {
            Files.deleteIfExists(store().resolve(set + ".json"));
        } catch (IOException ex) {
            s.sendFailure(Component.literal("Cleared, but could not delete the record: " + ex.getMessage()));
        }
        s.sendSuccess(() -> Component.literal("Cleared the " + set + " showcase (" + r.rooms.size() + " rooms)."), true);
        return r.rooms.size();
    }

    private static ServerLevel level(CommandSourceStack s, Registry r) {
        ServerLevel l = s.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(r.dimension)));
        if (l == null) s.sendFailure(Component.literal("The showcase is in dimension " + r.dimension + ", which is not loaded."));
        return l;
    }

    /** {@code rooms status <set>}: each room as placed (untouched since placed), modified (edited, not saved), saved (written, no edits since). */
    public static int status(CommandSourceStack s, String set) {
        Registry r = read(set);
        if (r == null) {
            s.sendFailure(Component.literal("No " + set + " showcase is recorded: run rooms place " + set + "."));
            return 0;
        }
        ServerLevel level = level(s, r);
        if (level == null) return 0;
        int placed = 0, modified = 0, saved = 0;
        for (Entry e : r.rooms) {
            CompoundTag cap = capture(level, e);
            boolean dirty = !hash(cap).equals(e.hash);
            if (dirty) {
                modified++;
                s.sendSuccess(() -> Component.literal("  modified  " + e.file + (Files.isRegularFile(root().resolve(e.file + ".nbt")) ? "" : "  (SOURCE FILE MISSING)")), false);
                try {
                    for (String d : diff(NbtIo.readCompressed(baseline(set, e).toFile()), cap, 3)) s.sendSuccess(() -> Component.literal("      " + d), false);
                } catch (IOException ex) {
                    s.sendSuccess(() -> Component.literal("      (no baseline kept to compare with)"), false);
                }
            } else if (e.saved) saved++;
            else placed++;
        }
        int pl = placed, mo = modified, sv = saved;
        s.sendSuccess(() -> Component.literal(set + ": " + r.rooms.size() + " rooms: " + pl + " placed untouched, " + mo + " modified (unsaved), " + sv + " saved."), false);
        return r.rooms.size();
    }

    /** {@code rooms save <set> [room]}: every modified room (or the one named) written to its own file, the file backed up first. Unchanged rooms are not touched. */
    public static int save(CommandSourceStack s, String set, String only, boolean force) {
        Registry r = read(set);
        if (r == null) {
            s.sendFailure(Component.literal("No " + set + " showcase is recorded: run rooms place " + set + "."));
            return 0;
        }
        ServerLevel level = level(s, r);
        if (level == null) return 0;
        boolean found = only == null;
        int wrote = 0, same = 0, bad = 0;
        List<String> report = new ArrayList<>();
        for (Entry e : r.rooms) {
            if (only != null && !(e.label.equals(only) || e.file.equals(only))) continue;
            found = true;
            try {
                CompoundTag cap = capture(level, e);
                String h = hash(cap);
                if (h.equals(e.hash)) {
                    same++;
                    if (only != null) report.add("unchanged  " + e.file);
                    continue;
                }
                Path file = root().resolve(e.file + ".nbt");
                if (!Files.isRegularFile(file)) throw new IOException("its source file is gone: " + file);
                if (count(cap, null) == 0) throw new IOException("the room is empty (all air): refusing to save it");
                int jig = count(cap, "minecraft:jigsaw");
                if (jig != e.jigsaws && !force) throw new IOException("its doorways changed (" + e.jigsaws + " jigsaws placed, " + jig + " now): add force if that is meant");
                backup(set, e, file);
                Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
                NbtIo.writeCompressed(cap, tmp.toFile());
                CompoundTag back = NbtIo.readCompressed(tmp.toFile());
                if (!back.equals(cap)) throw new IOException("read-back did not match what was written; the file was left alone");
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                e.hash = h;
                keep(set, e, cap);
                e.jigsaws = jig;
                e.saved = true;
                wrote++;
                report.add("saved      " + e.file + ".nbt");
            } catch (Exception ex) {
                bad++;
                report.add("FAILED     " + e.file + ": " + ex.getMessage());
            }
        }
        if (!found) {
            s.sendFailure(Component.literal("No room '" + only + "' in the " + set + " showcase."));
            return 0;
        }
        try {
            write(r);
        } catch (IOException ex) {
            s.sendFailure(Component.literal("Saved, but could not update the record: " + ex.getMessage()));
        }
        for (String l : report) {
            if (l.startsWith("FAILED")) s.sendFailure(Component.literal(l));
            else s.sendSuccess(() -> Component.literal(l), true);
        }
        int w = wrote, u = same, f = bad;
        s.sendSuccess(() -> Component.literal(set + ": " + w + " saved, " + u + " unchanged, " + f + " failed. Backups in " + store().resolve("backups").resolve(set) + "."), true);
        return bad == 0 ? wrote : 0;
    }

    private static void backup(String set, Entry e, Path file) throws IOException {
        Path dir = store().resolve("backups").resolve(set);
        Files.createDirectories(dir);
        Path orig = dir.resolve(e.label + ".orig.nbt");
        if (!Files.exists(orig)) Files.copy(file, orig);
        Files.copy(file, dir.resolve(e.label + "." + LocalDateTime.now().format(STAMP) + ".nbt"));
    }

    /** {@code rooms restore <set> <room> [orig]}: the room's file put back to its latest backup (or the very first one), and the room placed again from it. */
    public static int restore(CommandSourceStack s, String set, String room, boolean orig) {
        Registry r = read(set);
        if (r == null) {
            s.sendFailure(Component.literal("No " + set + " showcase is recorded: run rooms place " + set + "."));
            return 0;
        }
        ServerLevel level = level(s, r);
        if (level == null) return 0;
        for (Entry e : r.rooms) {
            if (!(e.label.equals(room) || e.file.equals(room))) continue;
            Path dir = store().resolve("backups").resolve(set);
            Path from = dir.resolve(e.label + ".orig.nbt");
            if (!orig) try (Stream<Path> st = Files.isDirectory(dir) ? Files.list(dir) : Stream.<Path>empty()) {
                from = st.filter(p -> p.getFileName().toString().matches(java.util.regex.Pattern.quote(e.label) + "\\.\\d{8}-\\d{6}\\.nbt")).max(Path::compareTo).orElse(null);
            } catch (IOException ex) {
                from = null;
            }
            if (from == null || !Files.isRegularFile(from)) {
                s.sendFailure(Component.literal("No " + (orig ? "original" : "backup") + " of " + e.label + " yet: it has not been saved."));
                return 0;
            }
            try {
                Files.copy(from, root().resolve(e.file + ".nbt"), StandardCopyOption.REPLACE_EXISTING);
                StructureTemplate t = load(level, e.file);
                base(level, e.pos(), e.size());
                t.placeInWorld(level, e.pos(), e.pos(), place(), level.getRandom(), 2 | 16);
                e.marks = new ArrayList<>();
                hide(level, t, e.pos(), e);
                still(level, e.pos(), e.size());
                CompoundTag cap = capture(level, e);
                e.hash = hash(cap);
                keep(set, e, cap);
                e.saved = false;
                write(r);
            } catch (Exception ex) {
                s.sendFailure(Component.literal("Restore failed: " + ex.getMessage()));
                return 0;
            }
            Path src = from;
            s.sendSuccess(() -> Component.literal("Restored " + e.file + ".nbt from " + src.getFileName() + " and placed it again."), true);
            return 1;
        }
        s.sendFailure(Component.literal("No room '" + room + "' in the " + set + " showcase."));
        return 0;
    }

    /** The sets with rooms to show: every theme, loaded or not, and any folder with a {@code delve} directory. */
    public static List<String> sets() {
        Set<String> out = new LinkedHashSet<>();
        for (Theme t : DelveData.themes()) out.add(t.id());
        try (Stream<Path> st = Files.isDirectory(root()) ? Files.list(root()) : Stream.<Path>empty()) {
            for (Path d : st.toList()) if (Files.isDirectory(d.resolve("delve"))) out.add(d.getFileName().toString());
        } catch (IOException ignored) {}
        return new ArrayList<>(out);
    }

    /** Where a placed room's box starts (dev tests), or null. */
    public static BlockPos origin(String set, String label) {
        Registry r = read(set);
        if (r != null) for (Entry e : r.rooms) if (e.label.equals(label)) return e.pos();
        return null;
    }

    /** Room labels of a set's showcase, for tab completion. */
    public static List<String> labels(String set) {
        Registry r = read(set);
        List<String> out = new ArrayList<>();
        if (r != null) for (Entry e : r.rooms) out.add(e.label);
        return out;
    }

    /** {@code rooms goto <set> <room>}: stand at the room's first corner, looking in. */
    public static int go(CommandSourceStack s, String set, String room) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Registry r = read(set);
        if (r == null) {
            s.sendFailure(Component.literal("No " + set + " showcase is recorded."));
            return 0;
        }
        ServerLevel level = level(s, r);
        if (level == null) return 0;
        for (Entry e : r.rooms) if (e.label.equals(room) || e.file.equals(room)) {
            s.getPlayerOrException().teleportTo(level, e.x + 1.5, e.y + 1, e.z - 1.5, 0f, 10f);
            return 1;
        }
        s.sendFailure(Component.literal("No room '" + room + "' in the " + set + " showcase."));
        return 0;
    }
}
