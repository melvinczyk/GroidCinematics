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
 * Hands out trophies. Every boss fight that ends in a kill ({@code boss.BossFights}) gives each of
 * its fighters the boss's trophy, theirs ({@link Owner}); the soloist's is marked ({@link Solo}). A fighter who has logged out gets theirs when they next log in
 * (kept in the world's saved data). Twilight Forest's bosses drop their own trophy: that drop is removed, so ours is the only one.
 */
public final class TrophyRewards {
    private TrophyRewards() {}

    /** A fight just ended: each fighter gets the boss's trophy, the soloist's marked with their time. */
    public static void award(MinecraftServer s, com.groid.cinematics.boss.Fight fight) {
        Trophies.Row row = Trophies.of(ResourceLocation.tryParse(fight.boss));
        if (row == null) return;
        boolean soloed = com.groid.cinematics.boss.BossRules.solo(fight);
        for (var h : com.groid.cinematics.boss.BossRules.fighters(fight))
            give(s, h.name, row.stack(soloed && h.name.equals(fight.finisher) ? new Solo(h.name, fight.ms()) : null, new Owner(h.name, h.id)));
    }

    /**
     * Trophies given before owners were kept (0.123.0) become their holder's, once per player at login: each unowned trophy in their
     * inventory or ender chest, if the ledger has them fighting its boss (a solo one is its soloist's whoever holds it). Placed ones
     * stay unowned: nothing says whose they were. Returns how many it stamped.
     */
    public static int stamp(ServerPlayer p) {
        String me = p.getGameProfile().getName();
        int n = 0;
        for (var c : List.of(p.getInventory(), p.getEnderChestInventory()))
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack st = c.getItem(i);
                Trophies.Row row = Trophies.ofItem(st.getItem());
                if (row == null || Owner.of(st) != null) continue;
                Solo solo = Solo.of(st);
                if (solo != null) new Owner(solo.name(), SoloBoard.uuid(p.server, solo.name())).mark(st);
                else if (SoloBoard.stats(p.server, row.boss().toString()).stream().anyMatch(t -> t.id().equals(p.getUUID()) || t.name().equals(me)))
                    new Owner(me, p.getUUID()).mark(st);
                else continue;
                n++;
            }
        return n;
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
        CompoundTag data = p.getPersistentData();
        if (!data.getBoolean(STAMPED)) {
            int n = stamp(p);
            data.putBoolean(STAMPED, true);
            if (n > 0) com.groid.cinematics.GroidCinematics.LOG.info("[trophies] {}'s {} unowned trophies are now theirs", p.getGameProfile().getName(), n);
        }
        for (ItemStack st : Owed.of(p.server).take(p.getGameProfile().getName())) give(p.server, p.getGameProfile().getName(), st);
    }

    private static final String STAMPED = "groidcinematics_trophies_stamped";

    /** Another mod's boss (Twilight Forest's) drops its own trophy; we give it instead, so that drop goes. */
    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        Trophies.Row row = Trophies.of(ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType()));
        if (row != null && row.item() != null) e.getDrops().removeIf((ItemEntity d) -> d.getItem().is(row.asItem()));
    }

    /** A trophy placed: its block entity took the marks from the item; the clients need them for the gold (Twilight Forest's too). */
    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        var be = level.getBlockEntity(e.getPos());
        if (Solo.of(be) != null || Owner.of(be) != null) level.sendBlockUpdated(e.getPos(), e.getPlacedBlock(), e.getPlacedBlock(), 3);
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
