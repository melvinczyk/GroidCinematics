package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

/** The six memory orbs: {@code memory_orb_<tier>} and {@code unquiet_orb_<tier>}. Assets: tools/gen_orbs.py. */
public final class Orbs {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    private static final Map<OrbTier, RegistryObject<Item>> PLAIN = new EnumMap<>(OrbTier.class);
    private static final Map<OrbTier, RegistryObject<Item>> UNQUIET = new EnumMap<>(OrbTier.class);

    static {
        for (OrbTier t : OrbTier.values()) {
            Rarity r = t == OrbTier.ARTIFACT ? Rarity.UNCOMMON : t == OrbTier.HEIRLOOM ? Rarity.RARE : Rarity.EPIC;
            PLAIN.put(t, ITEMS.register("memory_orb_" + t.id, () -> new MemoryOrb(t, false, new Item.Properties().stacksTo(16).rarity(r))));
            UNQUIET.put(t, ITEMS.register("unquiet_orb_" + t.id, () -> new MemoryOrb(t, true, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC))));
        }
    }

    private Orbs() {}

    public static void init(IEventBus bus) {
        ITEMS.register(bus);
        com.groid.cinematics.memory.delve.DelveItems.init(bus);
        Chalk.init(bus);
        com.groid.cinematics.memory.delve.TrialsBlocks.init(bus);
        OrbLoot.register(bus);
        MemoryEntities.init(bus);
        ArenaBlocks.init(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES || !com.groid.cinematics.CineConfig.ORB_CREATIVE_TAB.get()) return;
            for (OrbTier t : OrbTier.values()) {
                e.accept(PLAIN.get(t));
                e.accept(UNQUIET.get(t));
            }
        });
    }

    public static ItemStack stack(OrbTier tier, boolean unquiet) {
        return new ItemStack((unquiet ? UNQUIET : PLAIN).get(tier).get());
    }

    /** An orb of {@code tier}, Unquiet at the configured chance, a third of them with a facet (docs/delve/OVERHAUL.md section 6). */
    public static ItemStack roll(OrbTier tier, net.minecraft.util.RandomSource rnd) {
        return roll(tier, rnd, 0);
    }

    /** As {@link #roll(OrbTier, net.minecraft.util.RandomSource)}, found {@code blocks} from the origin: that distance is its rating (docs/delve/ROGUELIKE.md). */
    public static ItemStack roll(OrbTier tier, net.minecraft.util.RandomSource rnd, double blocks) {
        ItemStack s = stack(tier, rnd.nextDouble() < com.groid.cinematics.CineConfig.ORB_UNQUIET_CHANCE.get());
        com.groid.cinematics.memory.delve.Facet.roll(s, rnd);
        com.groid.cinematics.memory.delve.Rating.put(s, (int) Math.min(blocks, 10_000_000));
        return s;
    }

    /** The orb a journal owes back, as it was: its Pact and facet with it. */
    static ItemStack refund(net.minecraft.nbt.CompoundTag journal, OrbTier tier, boolean unquiet) {
        ItemStack s = stack(tier, unquiet);
        if (journal.contains("orb")) s.setTag(journal.getCompound("orb").copy());
        return s;
    }
}
