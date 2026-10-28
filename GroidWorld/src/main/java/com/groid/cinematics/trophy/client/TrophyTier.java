package com.groid.cinematics.trophy.client;

import com.groid.cinematics.board.client.BoardClient;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.trophy.Owner;
import com.groid.cinematics.trophy.Solo;
import com.groid.cinematics.trophy.Trophies;
import com.groid.cinematics.trophy.TrophyBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A trophy's look, live: its owner's best against its boss, from the records every client already has (the projector's,
 * {@link BoardClient}). It is gold once its owner has soloed that boss, the solo of record or any since, so a trophy given for a shared
 * fight turns gold wherever it is (a bag, a chest, a frame, placed) the moment its owner solos, and nobody is handed a new one. A
 * trophy without an owner falls back on its own {@link Solo} mark.
 */
public final class TrophyTier {
    /** Whose solo the trophy shows and its time (ms; -1 untimed). */
    public record Gold(String name, long ms) {}

    private static CineNetwork.BoardData indexed;
    /** Per boss, each player's fastest solo (ms; Long.MAX_VALUE untimed). */
    private static final Map<String, Map<UUID, Long>> SOLOS = new HashMap<>();

    private TrophyTier() {}

    @Nullable
    public static Gold of(ItemStack stack) {
        Trophies.Row row = Trophies.ofItem(stack.getItem());
        return row == null ? null : of(row, Solo.of(stack), Owner.of(stack));
    }

    @Nullable
    public static Gold of(BlockEntity be) {
        Trophies.Row row = Trophies.ofItem(be.getBlockState().getBlock().asItem());
        Gold g = row == null ? null : of(row, Solo.of(be), Owner.of(be));
        if (g == null && be.getBlockState().hasProperty(TrophyBlock.SOLO) && be.getBlockState().getValue(TrophyBlock.SOLO)) return new Gold("", -1);
        return g;
    }

    @Nullable
    private static Gold of(Trophies.Row row, @Nullable Solo solo, @Nullable Owner owner) {
        if (owner != null) {
            Long ms = solos(row.boss().toString()).get(owner.id());
            if (ms != null) return new Gold(owner.name(), ms == Long.MAX_VALUE ? -1 : ms);
        }
        return solo == null ? null : new Gold(solo.name(), solo.ms());
    }

    private static Map<UUID, Long> solos(String boss) {
        CineNetwork.BoardData d = BoardClient.data();
        if (d != indexed) {                                                                       // a new copy of the records: index it once
            indexed = d;
            SOLOS.clear();
            for (var b : d.bosses())
                for (var r : b.rows())
                    if (r.solo() >= 0) SOLOS.computeIfAbsent(b.boss(), k -> new HashMap<>()).put(r.id(), r.solo());
        }
        return SOLOS.getOrDefault(boss, Map.of());
    }
}
