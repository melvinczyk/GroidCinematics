/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraftforge.registries.RegisterEvent
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.registries;

import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.attachment.AttachmentType;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredBlock;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredItem;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.NeoForgeRegistries;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegisterEvent;

public class DeferredRegister<T> {
    private static final List<DeferredRegister<?>> QUEUED = new ArrayList();
    private final ResourceKey<? extends Registry<T>> registry;
    private final String modid;
    private final List<Entry<T>> entries = new ArrayList<Entry<T>>();

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registry, String modid) {
        this.registry = registry;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registry, String modid) {
        return new DeferredRegister<T>(registry, modid);
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modid) {
        return new DeferredRegister<T>(registry.key(), modid);
    }

    public static Blocks createBlocks(String modid) {
        return new Blocks(modid);
    }

    public static Items createItems(String modid) {
        return new Items(modid);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return this.registry;
    }

    public String getNamespace() {
        return this.modid;
    }

    protected ResourceKey<T> key(String name) {
        return ResourceKey.create(this.registry, (ResourceLocation)new ResourceLocation("bestiary".equals(this.modid) ? "groidcinematics" : this.modid, ("bestiary".equals(this.modid) ? "bs_" : "") + name));
    }

    protected <I extends T, H extends DeferredHolder<T, I>> H add(H holder, Supplier<? extends I> make) {
        this.entries.add((Entry) new Entry(holder, make));
        return holder;
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> make) {
        return this.add(DeferredHolder.create(this.key(name)), make);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> make) {
        ResourceLocation id = new ResourceLocation("bestiary".equals(this.modid) ? "groidcinematics" : this.modid, ("bestiary".equals(this.modid) ? "bs_" : "") + name);
        return this.register(name, () -> make.apply(id));
    }

    public void addAlias(ResourceLocation from, ResourceLocation to) {
    }

    public void register(IEventBus bus) {
        if (QUEUED.contains(this)) {
            return;
        }
        QUEUED.add(this);
        if ((Object) this.registry == NeoForgeRegistries.ATTACHMENT_TYPES) {
            this.bindAttachments();
        }
    }

    private void bindAttachments() {
        for (Entry<T> e : this.entries) {
            T value = e.make().get();
            ((AttachmentType)value).bind(e.holder().getId());
            ((DeferredHolder) e.holder()).value = value;
        }
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return this.entries.stream().map(Entry::holder).toList();
    }

    public static void onRegister(RegisterEvent event) {
        for (DeferredRegister<?> r : QUEUED) {
            if (!event.getRegistryKey().equals(r.registry) || r.registry.equals(Registries.ITEM) || r.registry.equals(Registries.CREATIVE_MODE_TAB)) continue;   // GROID: no items
            for (Object o : r.entries) {
                Entry en = (Entry) o;
                event.register((net.minecraft.resources.ResourceKey) r.registry, en.holder().getId(), () -> {
                    Object v = en.make().get();
                    ((DeferredHolder) en.holder()).value = v;
                    return v;
                });
            }
        }
    }

    public static class Blocks
    extends DeferredRegister<Block> {
        protected Blocks(String modid) {
            super(Registries.BLOCK, modid);
        }

        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> make) {
            return this.add(new DeferredBlock((ResourceKey<Block>)this.key(name)), make);
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> make, BlockBehaviour.Properties props) {
            return this.register(name, () -> make.apply(props));
        }
    }

    public static class Items
    extends DeferredRegister<Item> {
        protected Items(String modid) {
            super(Registries.ITEM, modid);
        }

        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> make) {
            return this.add(new DeferredItem((ResourceKey<Item>)this.key(name)), make);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return this.register(name, () -> new BlockItem((Block)block.get(), new Item.Properties()));
        }

        public <B extends Block> DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, B> block, Item.Properties props) {
            return this.register(block.getId().getPath(), () -> new BlockItem((Block)block.get(), props));
        }

        public <B extends Block> DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, B> block) {
            return this.registerSimpleBlockItem(block, new Item.Properties());
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return this.register(name, () -> new Item(new Item.Properties()));
        }

        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties props) {
            return this.register(name, () -> new Item(props));
        }
    }

    private record Entry<T>(DeferredHolder<T, ? extends T> holder, Supplier<? extends T> make) {
    }
}

