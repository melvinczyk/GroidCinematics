package com.groid.cinematics.added.soulslike;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * GROID: his two arenas, Melkor's Keep and the Tree of Light. Neither is generated with the world (no structure set): the bosses are memory bosses, so the
 * arenas are placed only on purpose, by a memory or {@code /groid soulslike arena}.
 * <p>Melkor's Keep is placed as the jigsaw structure he made (data/groidcinematics/worldgen/structure/soulslike), so his fight-bounds check finds its start.
 * The Tree of Light is cut to its crown, where the Nightlord waits: his whole tree (a 220-block trunk under it) lagged everything, and it was too big for a
 * vanilla jigsaw anyway (he needed Huge Structure Blocks). Its four crown templates are placed directly where his jigsaw would put them (unrotated, from
 * their jigsaw blocks), floor at the given height, and its bounds are kept in {@link Trees} for his protected-area check.
 */
public final class SoulsLikeArenas {
    public static final ResourceKey<Structure> MELKORS_KEEP = key("melkors_keep");
    /** The Cinder arenas (Souls Like Bosses 1.1.2), cut to the boss room: the structures are under {@code cinder/}, their markers start the fights. */
    public static final ResourceKey<Structure> CATACOMBS = cinder("catacombs_of_carthus");
    public static final ResourceKey<Structure> KILN = cinder("kiln_of_the_first_flame");
    public static final ResourceKey<Structure> LOTHRIC_CASTLE = cinder("lothric_castle");
    /** The crown's pieces and where each one's corner goes from the first's (worked out from their jigsaw blocks). */
    private static final String[] TREE_PIECES = {"tree_of_light_top/1", "tree_of_light_top/2", "tree_of_light_top/3", "tree_of_light_top/4"};
    private static final int[][] TREE_OFFSETS = {{0, 0, 0}, {-105, 0, 0}, {-105, 0, -114}, {0, 0, -114}};

    private SoulsLikeArenas() {}

    private static ResourceKey<Structure> key(String name) {
        return ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("groidcinematics", "soulslike/" + name));
    }

    private static ResourceKey<Structure> cinder(String name) {
        return ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("groidcinematics", "cinder/" + name));
    }

    /** Places {@code which} with its start at {@code at}, as {@code /place structure} does. */
    public static int place(CommandSourceStack src, ResourceKey<Structure> which, BlockPos at) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var holder = src.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(which);
        if (holder.isEmpty()) {
            src.sendFailure(Component.literal("No structure " + which.location() + "."));
            return 0;
        }
        return PlaceCommand.placeStructure(src, holder.get(), at);
    }

    /** Places the Tree of Light's crown with its first piece's corner at {@code at}; the bounds it fills, or null. */
    @org.jetbrains.annotations.Nullable
    public static net.minecraft.world.level.levelgen.structure.BoundingBox placeTree(net.minecraft.server.level.ServerLevel level, BlockPos at) {
        return placeTree(level, at, 0);
    }

    /** The crown from {@code fromY} (of its pieces' height) up only: the memory fight wants its top, not the branches under it (owner, 2026-11-14). */
    public static net.minecraft.world.level.levelgen.structure.BoundingBox placeTree(net.minecraft.server.level.ServerLevel level, BlockPos at, int fromY) {
        BlockPos base = at;
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings()
                .addProcessor(net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor.INSTANCE);
        if (fromY > 0)
            settings.setBoundingBox(new net.minecraft.world.level.levelgen.structure.BoundingBox(base.getX() - 400, base.getY() + fromY, base.getZ() - 400,
                    base.getX() + 400, base.getY() + 200, base.getZ() + 400));
        net.minecraft.world.level.levelgen.structure.BoundingBox box = null;
        for (int i = 0; i < TREE_PIECES.length; i++) {
            var template = level.getStructureManager().get(new ResourceLocation("groidcinematics", "soulslike/" + TREE_PIECES[i]));
            if (template.isEmpty()) return null;
            BlockPos corner = base.offset(TREE_OFFSETS[i][0], TREE_OFFSETS[i][1], TREE_OFFSETS[i][2]);
            template.get().placeInWorld(level, corner, corner, settings, level.random, 2);
            var piece = template.get().getBoundingBox(settings, corner);
            if (fromY > 0) piece = new net.minecraft.world.level.levelgen.structure.BoundingBox(piece.minX(), Math.max(piece.minY(), base.getY() + fromY), piece.minZ(), piece.maxX(), piece.maxY(), piece.maxZ());
            box = box == null ? piece : box.encapsulate(piece);
        }
        Trees.get(level).add(box);
        return box;
    }

    /** Whether {@code pos} is within his protected margin of a placed Tree of Light. */
    public static boolean nearTree(net.minecraft.server.level.ServerLevel level, BlockPos pos, int margin) {
        for (var b : Trees.get(level).boxes)
            if (b.inflatedBy(margin).isInside(pos)) return true;
        return false;
    }

    /** The Trees of Light placed in a level (their bounds), kept with the level. */
    public static final class Trees extends net.minecraft.world.level.saveddata.SavedData {
        final java.util.List<net.minecraft.world.level.levelgen.structure.BoundingBox> boxes = new java.util.ArrayList<>();

        static Trees get(net.minecraft.server.level.ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(Trees::load, Trees::new, "groidcinematics_soulslike_trees");
        }

        void add(net.minecraft.world.level.levelgen.structure.BoundingBox b) {
            boxes.add(b);
            setDirty();
        }

        static Trees load(net.minecraft.nbt.CompoundTag tag) {
            Trees t = new Trees();
            for (var e : tag.getList("boxes", net.minecraft.nbt.Tag.TAG_INT_ARRAY)) {
                int[] a = ((net.minecraft.nbt.IntArrayTag) e).getAsIntArray();
                if (a.length == 6) t.boxes.add(new net.minecraft.world.level.levelgen.structure.BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]));
            }
            return t;
        }

        @Override
        public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag tag) {
            var list = new net.minecraft.nbt.ListTag();
            for (var b : boxes) list.add(new net.minecraft.nbt.IntArrayTag(new int[] {b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()}));
            tag.put("boxes", list);
            return tag;
        }
    }

    static void commands(LiteralArgumentBuilder<CommandSourceStack> d) {
        d.then(Commands.literal("arena")
                .then(Commands.literal("keep").executes(ctx -> place(ctx.getSource(), MELKORS_KEEP, BlockPos.containing(ctx.getSource().getPosition()))))
                .then(Commands.literal("catacombs").executes(ctx -> place(ctx.getSource(), CATACOMBS, BlockPos.containing(ctx.getSource().getPosition()))))
                .then(Commands.literal("kiln").executes(ctx -> place(ctx.getSource(), KILN, BlockPos.containing(ctx.getSource().getPosition()))))
                .then(Commands.literal("lothric").executes(ctx -> place(ctx.getSource(), LOTHRIC_CASTLE, BlockPos.containing(ctx.getSource().getPosition()))))
                .then(Commands.literal("tree").executes(ctx -> {
                    var box = placeTree(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()));
                    if (box == null) {
                        ctx.getSource().sendFailure(Component.literal("The Tree of Light's pieces are missing."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("The Tree of Light rises: " + box), true);
                    return 1;
                })));
    }
}
