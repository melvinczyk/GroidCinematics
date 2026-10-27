package com.groid.cinematics.trophy;

import com.google.gson.JsonObject;
import com.groid.cinematics.solo.SoloBoard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hands out trophies. Every fight newly logged by the pack (kubejs/exported/boss_fights.json, read by {@link SoloBoard}) gives each of
 * its fighters the boss's trophy; the soloist's is marked ({@link Solo}). A fighter who has logged out gets theirs when they next log in
 * (kept in the world's saved data). Twilight Forest's bosses drop their own trophy: that drop is removed, so ours is the only one.
 */
public final class TrophyRewards {
    private TrophyRewards() {}

    /** A fight just logged: {@code fight} is its boss_fights.json entry (participants, finisher, durationMs). */
    public static void award(MinecraftServer s, String boss, JsonObject fight) {
        Trophies.Row row = Trophies.of(ResourceLocation.tryParse(boss));
        if (row == null || !fight.has("participants")) return;
        JsonObject p = fight.getAsJsonObject("participants");
        String fin = fight.has("finisher") && !fight.get("finisher").isJsonNull() ? fight.get("finisher").getAsString() : "";
        for (var e : p.entrySet()) {
            boolean solo = e.getKey().equals(fin) && e.getValue().getAsJsonObject().get("share").getAsDouble() >= SoloBoard.SHARE;
            give(s, e.getKey(), row.stack(solo ? new Solo(e.getKey(), SoloBoard.ms(fight)) : null));
        }
    }

    private static void give(MinecraftServer s, String name, ItemStack stack) {
        if (stack.isEmpty()) return;
        ServerPlayer p = s.getPlayerList().getPlayerByName(name);
        if (p == null) {
            Owed.of(s).add(name, stack);
            return;
        }
        if (!p.getInventory().add(stack)) p.drop(stack, false);                                       // a full bag costs nobody their trophy
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        for (ItemStack st : Owed.of(p.server).take(p.getGameProfile().getName())) give(p.server, p.getGameProfile().getName(), st);
    }

    /** Another mod's boss (Twilight Forest's) drops its own trophy; we give it instead, so that drop goes. */
    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        Trophies.Row row = Trophies.of(ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType()));
        if (row != null && row.item() != null) e.getDrops().removeIf((ItemEntity d) -> d.getItem().is(row.asItem()));
    }

    /** A solo trophy placed: its block entity took the mark from the item; the clients need it for the gold (Twilight Forest's too). */
    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        var be = level.getBlockEntity(e.getPos());
        if (Solo.of(be) != null) level.sendBlockUpdated(e.getPos(), e.getPlacedBlock(), e.getPlacedBlock(), 3);
    }

    /** Trophies waiting for fighters who were offline when they were logged. */
    static final class Owed extends SavedData {
        private final Map<String, List<ItemStack>> owed = new HashMap<>();

        static Owed of(MinecraftServer s) {
            return s.overworld().getDataStorage().computeIfAbsent(Owed::load, Owed::new, "groidcinematics_trophies_owed");
        }

        private static Owed load(CompoundTag tag) {
            Owed o = new Owed();
            for (String name : tag.getAllKeys()) {
                List<ItemStack> list = new ArrayList<>();
                for (Tag t : tag.getList(name, Tag.TAG_COMPOUND)) list.add(ItemStack.of((CompoundTag) t));
                o.owed.put(name, list);
            }
            return o;
        }

        void add(String name, ItemStack st) {
            owed.computeIfAbsent(name, k -> new ArrayList<>()).add(st);
            setDirty();
        }

        List<ItemStack> take(String name) {
            List<ItemStack> l = owed.remove(name);
            if (l != null) setDirty();
            return l == null ? List.of() : l;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            owed.forEach((name, list) -> {
                ListTag l = new ListTag();
                list.forEach(st -> l.add(st.save(new CompoundTag())));
                tag.put(name, l);
            });
            return tag;
        }
    }
}
