package com.groid.cinematics.core.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.TreeMap;

/**
 * {@code /groid reset [boss]}: puts loaded bosses back in their dormant state, so their cutscenes play again for the next player
 * (a fight abandoned when its player left). Each boss compat registers a resetter; a boss in an unloaded chunk is not reached.
 * A boss remembers where it first stood, with the way it faced ({@link #noteOrigin}), and is put back there: bosses that spawn in
 * their own structure, in a pose, wake in the same place and attitude.
 */
public final class BossReset {
    @FunctionalInterface
    public interface Resetter {
        /** Resets every loaded boss of this kind; returns how many. */
        int reset();
    }

    private static final String ORIGIN = "GroidCineOrigin";
    private static final Map<String, Resetter> ALL = new TreeMap<>();

    private BossReset() {}

    public static void register(String name, Resetter r) {
        ALL.put(name, r);
    }

    /** Written once, while the boss is still dormant: where it stands and which way it faces. */
    public static void noteOrigin(Entity e) {
        CompoundTag tag = e.getPersistentData();
        if (tag.contains(ORIGIN)) return;
        CompoundTag o = new CompoundTag();
        o.putDouble("x", e.getX());
        o.putDouble("y", e.getY());
        o.putDouble("z", e.getZ());
        o.putFloat("yaw", e.getYRot());
        o.putString("dim", e.level().dimension().location().toString());
        tag.put(ORIGIN, o);
    }

    /** Stops every scene whose subject is this entity (its end callback undoes the hold). */
    public static void stopScenes(Entity e) {
        for (var s : new java.util.ArrayList<>(com.groid.cinematics.cinema.scene.SceneManager.active()))
            if (s.subjectId() == e.getId() && s.level == e.level()) s.stop();
    }

    /** Back where it was first found, facing as it did. False when it never noted one (or it is in another dimension). */
    public static boolean home(Entity e) {
        CompoundTag o = e.getPersistentData().getCompound(ORIGIN);
        if (o.isEmpty() || !o.getString("dim").equals(e.level().dimension().location().toString())) return false;
        float yaw = o.getFloat("yaw");
        e.moveTo(o.getDouble("x"), o.getDouble("y"), o.getDouble("z"), yaw, 0);
        e.setDeltaMovement(Vec3.ZERO);
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setYHeadRot(yaw);
        if (e instanceof LivingEntity l) {
            l.setYBodyRot(yaw);
            l.yBodyRotO = yaw;
            l.yHeadRotO = yaw;
        }
        return true;
    }

    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("reset")
                .executes(ctx -> run(ctx.getSource(), null))
                .then(Commands.argument("boss", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ALL.keySet(), b))
                        .executes(ctx -> run(ctx.getSource(), StringArgumentType.getString(ctx, "boss")))));
    }

    private static int run(CommandSourceStack src, String only) {
        int total = 0;
        StringBuilder sb = new StringBuilder();
        for (var en : ALL.entrySet()) {
            if (only != null && !en.getKey().equals(only)) continue;
            int n = en.getValue().reset();
            total += n;
            if (n > 0) sb.append(' ').append(en.getKey()).append('x').append(n);
        }
        if (only != null && !ALL.containsKey(only)) {
            src.sendFailure(Component.literal("[cine] no boss '" + only + "'; known: " + String.join(", ", ALL.keySet())));
            return 0;
        }
        int t = total;
        src.sendSuccess(() -> Component.literal("[cine] reset " + t + " boss(es) to dormant" + (t > 0 ? ":" + sb : " (none loaded)")), true);
        return total;
    }
}
